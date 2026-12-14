package driver;

import config.FrameworkConstants;
import listeners.EventListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.HasDevTools;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/**
 * WebDriver factory supporting local execution, Selenium Grid remote execution,
 * optional Chrome DevTools Protocol (CDP) session initialization, and {@link EventListener} decoration.
 */
public final class Driver {

    private static final Logger LOG = LogManager.getLogger(Driver.class);
    private static final ThreadLocal<DevTools> DEV_TOOLS = new ThreadLocal<>();

    private Driver() {
    }

    public static WebDriver createDriver() {
        return createDriver(
                FrameworkConstants.getBrowser(),
                FrameworkConstants.isHeadless(),
                FrameworkConstants.getExecutionMode(),
                FrameworkConstants.getGridUrl(),
                FrameworkConstants.isCdpEnabled()
        );
    }

    public static WebDriver createDriver(String browserName) {
        return createDriver(
                browserName,
                FrameworkConstants.isHeadless(),
                FrameworkConstants.getExecutionMode(),
                FrameworkConstants.getGridUrl(),
                FrameworkConstants.isCdpEnabled()
        );
    }

    public static WebDriver createDriver(
            String browserName,
            boolean headless,
            String executionMode,
            String gridUrl,
            boolean enableCdp) {

        String browser = (browserName == null || browserName.isBlank())
                ? FrameworkConstants.getBrowser()
                : browserName.trim().toLowerCase();

        WebDriver rawDriver;
        if ("grid".equalsIgnoreCase(executionMode) || "remote".equalsIgnoreCase(executionMode)) {
            rawDriver = createRemoteDriver(browser, headless, gridUrl);
        } else {
            rawDriver = createLocalDriver(browser, headless);
        }

        if (enableCdp) {
            initCdpIfSupported(rawDriver);
        }

        WebDriver decorated = new EventFiringDecorator<>(new EventListener()).decorate(rawDriver);
        decorated.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(FrameworkConstants.getPageLoadTimeoutSeconds()));
        decorated.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(FrameworkConstants.getImplicitWaitSeconds()));

        if (!headless) {
            try {
                decorated.manage().window().maximize();
            } catch (Exception e) {
                LOG.debug("Window maximize skipped: {}", e.getMessage());
            }
        }

        LOG.info("Initialized {} WebDriver (mode={}, headless={}, cdp={})",
                browser, executionMode, headless, enableCdp);
        return decorated;
    }

    private static WebDriver createLocalDriver(String browser, boolean headless) {
        return switch (browser) {
            case "firefox", "ff" -> {
                FirefoxOptions options = OptionsManager.getFirefoxOptions(headless);
                yield new FirefoxDriver(options);
            }
            case "edge", "msedge" -> {
                EdgeOptions options = OptionsManager.getEdgeOptions(headless);
                yield new EdgeDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = OptionsManager.getChromeOptions(headless);
                yield new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }

    private static WebDriver createRemoteDriver(String browser, boolean headless, String gridUrl) {
        Capabilities capabilities = switch (browser) {
            case "firefox", "ff" -> OptionsManager.getFirefoxOptions(headless);
            case "edge", "msedge" -> OptionsManager.getEdgeOptions(headless);
            case "chrome" -> OptionsManager.getChromeOptions(headless);
            default -> throw new IllegalArgumentException("Unsupported remote browser: " + browser);
        };
        try {
            return new RemoteWebDriver(URI.create(gridUrl).toURL(), capabilities);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Selenium Grid URL: " + gridUrl, e);
        }
    }

    private static void initCdpIfSupported(WebDriver driver) {
        try {
            WebDriver augmented = (driver instanceof HasDevTools) ? driver : new Augmenter().augment(driver);
            if (augmented instanceof HasDevTools hasDevTools) {
                DevTools devTools = hasDevTools.getDevTools();
                devTools.createSession();
                DEV_TOOLS.set(devTools);
                LOG.info("CDP DevTools session initialized for current thread");
            }
        } catch (Exception e) {
            LOG.warn("Unable to initialize CDP DevTools session: {}", e.getMessage());
        }
    }

    public static DevTools getDevTools() {
        return DEV_TOOLS.get();
    }

    public static void clearDevTools() {
        DevTools devTools = DEV_TOOLS.get();
        if (devTools != null) {
            try {
                devTools.close();
            } catch (Exception e) {
                LOG.debug("Error closing DevTools session: {}", e.getMessage());
            } finally {
                DEV_TOOLS.remove();
            }
        }
    }
}

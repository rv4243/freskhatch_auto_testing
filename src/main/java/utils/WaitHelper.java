package utils;

import config.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Explicit, fluent, page-load, and spinner/loader wait utilities.
 * Pure constructor: performs no WebDriver navigation or lookups during instantiation.
 */
public class WaitHelper {

    private static final Logger LOG = LogManager.getLogger(WaitHelper.class);
    private static final By COMMON_LOADER_LOCATOR = By.cssSelector(
            ".p-progress-spinner, .p-datatable-loading-overlay, .p-blockui, .loading-overlay, [data-testid='loader']"
    );

    private final WebDriver driver;
    private final int defaultTimeoutSeconds;
    private final int defaultPollingMillis;

    public WaitHelper(WebDriver driver) {
        this(driver,
                FrameworkConstants.getExplicitWaitSeconds(),
                FrameworkConstants.getPollingIntervalMillis());
    }

    public WaitHelper(WebDriver driver, int defaultTimeoutSeconds, int defaultPollingMillis) {
        this.driver = driver;
        this.defaultTimeoutSeconds = defaultTimeoutSeconds;
        this.defaultPollingMillis = defaultPollingMillis;
    }

    public WebElement waitForVisibility(By locator) {
        return waitForVisibility(locator, defaultTimeoutSeconds);
    }

    public WebElement waitForVisibility(By locator, int timeoutSeconds) {
        return createWait(timeoutSeconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForVisibility(WebElement element) {
        return createWait(defaultTimeoutSeconds).until(ExpectedConditions.visibilityOf(element));
    }

    public List<WebElement> waitForAllVisible(By locator) {
        return createWait(defaultTimeoutSeconds).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public WebElement waitForClickability(By locator) {
        return waitForClickability(locator, defaultTimeoutSeconds);
    }

    public WebElement waitForClickability(By locator, int timeoutSeconds) {
        return createWait(timeoutSeconds).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForClickability(WebElement element) {
        return createWait(defaultTimeoutSeconds).until(ExpectedConditions.elementToBeClickable(element));
    }

    public WebElement waitForPresence(By locator) {
        return createWait(defaultTimeoutSeconds).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public boolean waitForInvisibility(By locator) {
        return waitForInvisibility(locator, defaultTimeoutSeconds);
    }

    public boolean waitForInvisibility(By locator, int timeoutSeconds) {
        return createWait(timeoutSeconds).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean waitForTextPresent(By locator, String text) {
        return createWait(defaultTimeoutSeconds).until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public boolean waitForUrlContains(String urlFragment) {
        return waitForUrlContains(urlFragment, defaultTimeoutSeconds);
    }

    public boolean waitForUrlContains(String urlFragment, int timeoutSeconds) {
        return createWait(timeoutSeconds).until(ExpectedConditions.urlContains(urlFragment));
    }

    public void waitForPageLoad() {
        createWait(FrameworkConstants.getPageLoadTimeoutSeconds()).until(d ->
                "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    /**
     * Waits for PrimeVue / FreshKatch / PWA loading spinners to disappear if present.
     */
    public void waitForLoaderToDisappear() {
        waitForLoaderToDisappear(COMMON_LOADER_LOCATOR, defaultTimeoutSeconds);
    }

    public void waitForLoaderToDisappear(By loaderLocator, int timeoutSeconds) {
        try {
            List<WebElement> loaders = driver.findElements(loaderLocator);
            boolean anyDisplayed = loaders.stream().anyMatch(el -> {
                try {
                    return el.isDisplayed();
                } catch (StaleElementReferenceException e) {
                    return false;
                }
            });
            if (anyDisplayed) {
                createWait(timeoutSeconds).until(ExpectedConditions.invisibilityOfElementLocated(loaderLocator));
            }
        } catch (TimeoutException e) {
            LOG.warn("Loader {} remained visible after {}s", loaderLocator, timeoutSeconds);
        } catch (Exception e) {
            LOG.debug("Loader check ignored: {}", e.getMessage());
        }
    }

    public WebElement fluentWait(By locator, int timeoutSeconds, int pollingMillis) {
        FluentWait<WebDriver> wait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(pollingMillis))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
        return wait.until(d -> {
            WebElement el = d.findElement(locator);
            return el.isDisplayed() ? el : null;
        });
    }

    public <T> T waitForCondition(ExpectedCondition<T> condition, int timeoutSeconds) {
        return createWait(timeoutSeconds).until(condition);
    }

    private WebDriverWait createWait(int timeoutSeconds) {
        return (WebDriverWait) new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(defaultPollingMillis))
                .ignoring(StaleElementReferenceException.class);
    }
}

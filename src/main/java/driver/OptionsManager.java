package driver;

import config.FrameworkConstants;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory for browser-specific Selenium Options with download directory,
 * headless mode, and stability flags configured.
 */
public final class OptionsManager {

    private OptionsManager() {
    }

    public static ChromeOptions getChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }

        ensureDownloadsDir();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", FrameworkConstants.getDownloadsDir());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);
        prefs.put("profile.default_content_setting_values.notifications", 2);
        options.setExperimentalOption("prefs", prefs);

        return options;
    }

    public static EdgeOptions getEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }

        ensureDownloadsDir();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", FrameworkConstants.getDownloadsDir());
        prefs.put("download.prompt_for_download", false);
        options.setExperimentalOption("prefs", prefs);
        return options;
    }

    public static FirefoxOptions getFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        if (headless) {
            options.addArguments("-headless");
            options.addArguments("--width=1920");
            options.addArguments("--height=1080");
        }

        ensureDownloadsDir();
        FirefoxProfile profile = new FirefoxProfile();
        profile.setPreference("browser.download.folderList", 2);
        profile.setPreference("browser.download.dir", FrameworkConstants.getDownloadsDir());
        profile.setPreference("browser.helperApps.neverAsk.saveToDisk", "application/pdf,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        profile.setPreference("pdfjs.disabled", true);
        options.setProfile(profile);
        return options;
    }

    private static void ensureDownloadsDir() {
        File dir = new File(FrameworkConstants.getDownloadsDir());
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}

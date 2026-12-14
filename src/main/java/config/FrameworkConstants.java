package config;

import utils.PropertyUtils;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Central repository of framework paths, timeout defaults, Excel workbook schema constants,
 * and configuration lookups. All paths are constructed using {@link Path} / {@link File#separator}.
 */
public final class FrameworkConstants {

    private static final String USER_DIR = System.getProperty("user.dir");

    public static final String CONFIG_FILE_NAME = "configuration.properties";
    public static final String REPORTS_CONFIG_FILE_NAME = "ReportsConfig.xml";
    public static final String TEST_DATA_FILE_NAME = "FreshKatchTestData.xlsx";
    public static final String EXTENT_REPORT_FILE_NAME = "ExtentReport.html";
    public static final String LOG_FILE_NAME = "log4j2.log";

    public static final Path PROJECT_ROOT = Paths.get(USER_DIR);
    public static final Path CONFIG_FILE_PATH = PROJECT_ROOT.resolve(CONFIG_FILE_NAME);
    public static final Path REPORTS_CONFIG_PATH = PROJECT_ROOT.resolve(REPORTS_CONFIG_FILE_NAME);
    public static final Path RESOURCES_DIR = PROJECT_ROOT.resolve("src").resolve("main").resolve("resources");
    public static final Path MASTER_EXCEL_PATH = RESOURCES_DIR.resolve(TEST_DATA_FILE_NAME);

    public static final Path LOGS_DIR = PROJECT_ROOT.resolve("logs");
    public static final Path LOG_FILE_PATH = LOGS_DIR.resolve(LOG_FILE_NAME);

    public static final Path TEST_RESULTS_DIR = PROJECT_ROOT.resolve("Test-Results");
    public static final Path SCREENSHOTS_DIR = TEST_RESULTS_DIR.resolve("screen-shots");
    public static final Path DOWNLOADS_DIR = TEST_RESULTS_DIR.resolve("downloads");
    public static final Path CLONED_EXCEL_PATH = TEST_RESULTS_DIR.resolve(TEST_DATA_FILE_NAME);
    public static final Path EXTENT_REPORT_PATH = TEST_RESULTS_DIR.resolve(EXTENT_REPORT_FILE_NAME);
    public static final Path RESULT_LOG_FILE_PATH = TEST_RESULTS_DIR.resolve(LOG_FILE_NAME);

    public static final Path OLD_RESULTS_DIR = PROJECT_ROOT.resolve("oldResults");

    // Default waits & retry configuration
    public static final int DEFAULT_EXPLICIT_WAIT_SECONDS = 20;
    public static final int DEFAULT_PAGE_LOAD_TIMEOUT_SECONDS = 30;
    public static final int DEFAULT_IMPLICIT_WAIT_SECONDS = 0;
    public static final int DEFAULT_POLLING_MILLIS = 500;
    public static final int DEFAULT_MAX_RETRY = 1;

    // Excel workbook schema constants
    public static final String MASTER_SHEET_NAME = "TestCase";
    public static final String COL_TEST_CASE_ID = "TestCaseID";
    public static final String COL_MODULE = "Module";
    public static final String COL_TEST_METHOD = "TestMethod";
    public static final String COL_SHEET_NAME = "SheetName";
    public static final String COL_RUN_MODE = "RunMode";
    public static final String COL_DESCRIPTION = "Description";
    public static final String COL_STATUS = "Status";
    public static final String COL_EXECUTION_TIME = "ExecutionTime";
    public static final String COL_REMARKS = "Remarks";

    public static final String RUN_MODE_YES = "Y";
    public static final String RUN_MODE_NO = "N";
    public static final String FILE_SEPARATOR = File.separator;

    private FrameworkConstants() {
    }

    public static String getProjectRoot() {
        return PROJECT_ROOT.toString();
    }

    public static String getConfigFilePath() {
        return CONFIG_FILE_PATH.toString();
    }

    public static String getReportsConfigPath() {
        return REPORTS_CONFIG_PATH.toString();
    }

    public static String getMasterExcelPath() {
        return MASTER_EXCEL_PATH.toString();
    }

    public static String getClonedExcelPath() {
        return CLONED_EXCEL_PATH.toString();
    }

    public static String getLogsDir() {
        return LOGS_DIR.toString();
    }

    public static String getLogFilePath() {
        return LOG_FILE_PATH.toString();
    }

    public static String getTestResultsDir() {
        return TEST_RESULTS_DIR.toString();
    }

    public static String getScreenshotsDir() {
        return SCREENSHOTS_DIR.toString();
    }

    public static String getDownloadsDir() {
        return DOWNLOADS_DIR.toString();
    }

    public static String getExtentReportPath() {
        return EXTENT_REPORT_PATH.toString();
    }

    public static String getResultLogFilePath() {
        return RESULT_LOG_FILE_PATH.toString();
    }

    public static String getOldResultsDir() {
        return OLD_RESULTS_DIR.toString();
    }

    public static String getUiBaseUrl() {
        return PropertyUtils.get("ui.base.url", "http://localhost:5173");
    }

    public static String getApiBaseUrl() {
        return PropertyUtils.get("api.base.url", "http://localhost:8071/api/v1");
    }

    public static String getDeliveryTrackUrl() {
        return PropertyUtils.get("delivery.track.url", "http://localhost:4173");
    }

    public static String getBrowser() {
        return PropertyUtils.get("browser", "chrome");
    }

    public static boolean isHeadless() {
        return PropertyUtils.getBoolean("headless", false);
    }

    public static String getExecutionMode() {
        return PropertyUtils.get("execution.mode", "local");
    }

    public static String getGridUrl() {
        return PropertyUtils.get("grid.url", "http://localhost:4444/wd/hub");
    }

    public static boolean isCdpEnabled() {
        return PropertyUtils.getBoolean("enable.cdp", false);
    }

    public static int getExplicitWaitSeconds() {
        return PropertyUtils.getInt("explicit.wait.seconds", DEFAULT_EXPLICIT_WAIT_SECONDS);
    }

    public static int getPageLoadTimeoutSeconds() {
        return PropertyUtils.getInt("page.load.timeout.seconds", DEFAULT_PAGE_LOAD_TIMEOUT_SECONDS);
    }

    public static int getImplicitWaitSeconds() {
        return PropertyUtils.getInt("implicit.wait.seconds", DEFAULT_IMPLICIT_WAIT_SECONDS);
    }

    public static int getPollingIntervalMillis() {
        return PropertyUtils.getInt("polling.interval.millis", DEFAULT_POLLING_MILLIS);
    }
}

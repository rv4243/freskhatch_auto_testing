package testCase;

import config.FrameworkConstants;
import driver.Driver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.asserts.SoftAssert;
import utils.DataProviderUtils;
import utils.PropertyUtils;
import utils.ReportManager;
import utils.TestContext;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Base TestNG test class managing suite-level log truncation, result archiving, Excel cloning,
 * {@link ThreadLocal} {@link WebDriver} lifecycle (with {@code browser="none"/"api-only"} support
 * for pure API suites), {@link TestContext}, and ExtentReports flushing.
 */
public class Base {

    private static final Logger LOG = LogManager.getLogger(Base.class);
    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return DRIVER_THREAD_LOCAL.get();
    }

    protected TestContext getTestContext() {
        return TestContext.getContext();
    }

    protected SoftAssert getSoftAssert() {
        return TestContext.getSoftAssert();
    }

    /**
     * Override in pure-API test classes to return {@code false} and guarantee WebDriver startup
     * is skipped even if a suite passes a browser name.
     */
    protected boolean isDriverRequired() {
        return true;
    }

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        ReportManager.truncateLogFile();
        LOG.info("Starting FreshKatch Automation Suite");
        ReportManager.archivePreviousResults();
        DataProviderUtils.cloneWorkbookToResults();
        ReportManager.initReports();
    }

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    @SuppressWarnings("unchecked")
    public void beforeMethod(
            @Optional("") String browser,
            Method method,
            Object[] testArgs,
            ITestContext context) {

        TestContext.clear();
        TestContext.resetSoftAssert();
        TestContext testContext = TestContext.getContext();
        testContext.setStartTimeMillis(System.currentTimeMillis());

        String testCaseId = "";
        String sheetName = "";
        String description = "";
        boolean skipDriverFromData = false;

        if (testArgs != null && testArgs.length > 0 && testArgs[0] instanceof Map<?, ?> rawMap) {
            Map<String, String> row = (Map<String, String>) rawMap;
            testCaseId = row.getOrDefault(FrameworkConstants.COL_TEST_CASE_ID, "");
            sheetName = row.getOrDefault(FrameworkConstants.COL_SHEET_NAME, "");
            description = row.getOrDefault(FrameworkConstants.COL_DESCRIPTION, "");
            String skipFlag = row.getOrDefault("SkipDriver", "");
            skipDriverFromData = "Y".equalsIgnoreCase(skipFlag) || "true".equalsIgnoreCase(skipFlag);
        }

        testContext.setTestCaseId(testCaseId);
        testContext.setSheetName(sheetName);

        String testDisplayName = testCaseId.isBlank()
                ? method.getDeclaringClass().getSimpleName() + "." + method.getName()
                : testCaseId + " - " + method.getName();
        ReportManager.createTest(testDisplayName, description);

        String resolvedBrowser = (browser == null || browser.isBlank())
                ? FrameworkConstants.getBrowser()
                : browser.trim();

        boolean skipDriver = !isDriverRequired()
                || "none".equalsIgnoreCase(resolvedBrowser)
                || "api-only".equalsIgnoreCase(resolvedBrowser)
                || Boolean.parseBoolean(System.getProperty("skipDriver", "false"))
                || skipDriverFromData;

        if (!skipDriver) {
            WebDriver driver = Driver.createDriver(resolvedBrowser);
            DRIVER_THREAD_LOCAL.set(driver);
            ReportManager.logInfo("Initialized WebDriver (" + resolvedBrowser + ") for " + testDisplayName);
        } else {
            ReportManager.logInfo("Running in API-only mode (WebDriver skipped) for " + testDisplayName);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod(ITestResult result) {
        WebDriver driver = getDriver();
        TestContext ctx = TestContext.getContext();
        String testCaseId = ctx.getTestCaseId();
        String sheetName = ctx.getSheetName();
        long elapsedMs = System.currentTimeMillis() - ctx.getStartTimeMillis();
        String executionTime = String.format("%.2fs", elapsedMs / 1000.0);

        String statusLabel;
        String remarks = "";

        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                statusLabel = "FAIL";
                Throwable t = result.getThrowable();
                remarks = t != null && t.getMessage() != null ? t.getMessage() : "Test failed";
                if (driver != null && PropertyUtils.getBoolean("screenshot.on.fail", true)) {
                    ReportManager.logFailWithScreenshot(driver, "Test failed: " + remarks);
                } else {
                    ReportManager.logFail("Test failed: " + remarks);
                }
            } else if (result.getStatus() == ITestResult.SKIP) {
                statusLabel = "SKIP";
                Throwable t = result.getThrowable();
                remarks = t != null && t.getMessage() != null ? t.getMessage() : "Test skipped";
                ReportManager.logSkip("Test skipped: " + remarks);
            } else {
                statusLabel = "PASS";
                if (driver != null && PropertyUtils.getBoolean("screenshot.on.pass", false)) {
                    ReportManager.logPassWithScreenshot(driver, "Test passed");
                } else {
                    ReportManager.logPass("Test passed");
                }
            }

            if (testCaseId != null && !testCaseId.isBlank()) {
                DataProviderUtils.writeTestResult(sheetName, testCaseId, statusLabel, executionTime, remarks);
            }
        } finally {
            if (driver != null) {
                try {
                    Driver.clearDevTools();
                    driver.quit();
                } catch (Exception e) {
                    LOG.warn("Error quitting WebDriver: {}", e.getMessage());
                } finally {
                    DRIVER_THREAD_LOCAL.remove();
                }
            }
            ReportManager.unloadTest();
            TestContext.clear();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ReportManager.flushReports();
        ReportManager.copyLogFileToResults();
        LOG.info("Completed FreshKatch Automation Suite");
    }
}

package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import config.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

/**
 * Manages ExtentReports lifecycle, screenshot capture under {@code Test-Results/screen-shots/},
 * and archiving prior {@code Test-Results/} artifacts into {@code oldResults/<run_timestamp>/}.
 */
public final class ReportManager {

    private static final Logger LOG = LogManager.getLogger(ReportManager.class);
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final DateTimeFormatter FILE_TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final ThreadLocal<ExtentTest> EXTENT_TEST = new ThreadLocal<>();

    private static ExtentReports extentReports;

    private ReportManager() {
    }

    /**
     * Moves any existing artifacts (excluding {@code .gitkeep}) from {@code Test-Results/}
     * into {@code oldResults/Run_<timestamp>/} and ensures fresh output directories exist.
     */
    public static synchronized void archivePreviousResults() {
        Path testResultsDir = FrameworkConstants.TEST_RESULTS_DIR;
        Path oldResultsDir = FrameworkConstants.OLD_RESULTS_DIR;
        try {
            Files.createDirectories(testResultsDir);
            Files.createDirectories(oldResultsDir);

            boolean hasPriorArtifacts;
            try (Stream<Path> entries = Files.list(testResultsDir)) {
                hasPriorArtifacts = entries.anyMatch(p -> !".gitkeep".equals(p.getFileName().toString()));
            }

            if (hasPriorArtifacts) {
                String runFolderName = "Run_" + LocalDateTime.now().format(TS_FORMAT);
                Path archiveTarget = oldResultsDir.resolve(runFolderName);
                Files.createDirectories(archiveTarget);

                try (Stream<Path> entries = Files.list(testResultsDir)) {
                    for (Path entry : entries.toList()) {
                        if (".gitkeep".equals(entry.getFileName().toString())) {
                            continue;
                        }
                        Path target = archiveTarget.resolve(entry.getFileName());
                        Files.move(entry, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
                LOG.info("Archived previous Test-Results to {}", archiveTarget);
            }

            Files.createDirectories(FrameworkConstants.SCREENSHOTS_DIR);
            Files.createDirectories(FrameworkConstants.DOWNLOADS_DIR);
        } catch (IOException e) {
            LOG.error("Failed to archive previous Test-Results: {}", e.getMessage(), e);
        }
    }

    public static synchronized void initReports() {
        if (extentReports != null) {
            return;
        }
        try {
            Files.createDirectories(FrameworkConstants.TEST_RESULTS_DIR);
            Files.createDirectories(FrameworkConstants.SCREENSHOTS_DIR);
        } catch (IOException e) {
            LOG.warn("Could not ensure Test-Results directories: {}", e.getMessage());
        }

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(FrameworkConstants.getExtentReportPath());
        File reportsConfig = new File(FrameworkConstants.getReportsConfigPath());
        if (reportsConfig.exists()) {
            try {
                sparkReporter.loadXMLConfig(reportsConfig);
            } catch (IOException e) {
                LOG.warn("Failed to load ReportsConfig.xml, using default Spark config: {}", e.getMessage());
            }
        }
        sparkReporter.config().setDocumentTitle(PropertyUtils.get("report.title", "FreshKatch Automation Report"));
        sparkReporter.config().setReportName(PropertyUtils.get("report.name", "FreshKatch Unified Test Execution"));

        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("OS", System.getProperty("os.name"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("UI Base URL", FrameworkConstants.getUiBaseUrl());
        extentReports.setSystemInfo("API Base URL", FrameworkConstants.getApiBaseUrl());
        extentReports.setSystemInfo("Delivery Track URL", FrameworkConstants.getDeliveryTrackUrl());
        extentReports.setSystemInfo("Browser", FrameworkConstants.getBrowser());

        LOG.info("ExtentReports initialized at {}", FrameworkConstants.getExtentReportPath());
    }

    public static ExtentTest createTest(String testName, String description) {
        if (extentReports == null) {
            initReports();
        }
        ExtentTest test = extentReports.createTest(testName, description != null ? description : "");
        EXTENT_TEST.set(test);
        TestContext.getContext().setExtentTest(test);
        return test;
    }

    public static ExtentTest getTest() {
        ExtentTest current = EXTENT_TEST.get();
        return current != null ? current : TestContext.getContext().getExtentTest();
    }

    public static void unloadTest() {
        EXTENT_TEST.remove();
    }

    public static void logInfo(String message) {
        LOG.info(message);
        ExtentTest test = getTest();
        if (test != null) {
            test.info(message);
        }
    }

    public static void logPass(String message) {
        LOG.info("[PASS] {}", message);
        ExtentTest test = getTest();
        if (test != null) {
            test.pass(message);
        }
    }

    public static void logFail(String message) {
        LOG.error("[FAIL] {}", message);
        ExtentTest test = getTest();
        if (test != null) {
            test.fail(message);
        }
    }

    public static void logSkip(String message) {
        LOG.warn("[SKIP] {}", message);
        ExtentTest test = getTest();
        if (test != null) {
            test.skip(message);
        }
    }

    public static void logWarning(String message) {
        LOG.warn(message);
        ExtentTest test = getTest();
        if (test != null) {
            test.warning(message);
        }
    }

    /**
     * Captures a PNG screenshot into {@code Test-Results/screen-shots/} and returns
     * the path relative to {@code Test-Results/} (e.g. {@code screen-shots/name_ts.png}).
     */
    public static String captureScreenshot(WebDriver driver, String screenshotName) {
        if (driver == null) {
            return null;
        }
        try {
            Files.createDirectories(FrameworkConstants.SCREENSHOTS_DIR);
            String sanitized = (screenshotName == null || screenshotName.isBlank())
                    ? "screenshot"
                    : screenshotName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = sanitized + "_" + LocalDateTime.now().format(FILE_TS_FORMAT) + ".png";
            Path target = FrameworkConstants.SCREENSHOTS_DIR.resolve(fileName);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            return "screen-shots" + File.separator + fileName;
        } catch (Exception e) {
            LOG.warn("Failed to capture screenshot '{}': {}", screenshotName, e.getMessage());
            return null;
        }
    }

    public static void attachScreenshot(WebDriver driver, String message, Status status) {
        String relativePath = captureScreenshot(driver, status.name().toLowerCase());
        ExtentTest test = getTest();
        if (test != null && relativePath != null) {
            test.log(status, message, MediaEntityBuilder.createScreenCaptureFromPath(relativePath).build());
        } else if (test != null) {
            test.log(status, message);
        }
    }

    public static void logPassWithScreenshot(WebDriver driver, String message) {
        LOG.info("[PASS] {}", message);
        attachScreenshot(driver, message, Status.PASS);
    }

    public static void logFailWithScreenshot(WebDriver driver, String message) {
        LOG.error("[FAIL] {}", message);
        attachScreenshot(driver, message, Status.FAIL);
    }

    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            LOG.info("Flushed ExtentReports to {}", FrameworkConstants.getExtentReportPath());
        }
    }

    /**
     * Copies {@code logs/log4j2.log} into {@code Test-Results/log4j2.log}.
     */
    public static void copyLogFileToResults() {
        Path source = FrameworkConstants.LOG_FILE_PATH;
        Path dest = FrameworkConstants.RESULT_LOG_FILE_PATH;
        try {
            if (Files.exists(source)) {
                Files.createDirectories(dest.getParent());
                Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
                LOG.info("Copied execution log to {}", dest);
            }
        } catch (IOException e) {
            LOG.warn("Failed to copy log4j2.log to Test-Results: {}", e.getMessage());
        }
    }

    /**
     * Truncates {@code logs/log4j2.log} at the start of a suite run.
     */
    public static void truncateLogFile() {
        Path logPath = FrameworkConstants.LOG_FILE_PATH;
        try {
            Files.createDirectories(logPath.getParent());
            Files.write(logPath, new byte[0]);
        } catch (IOException e) {
            LOG.warn("Unable to truncate log file {}: {}", logPath, e.getMessage());
        }
    }
}

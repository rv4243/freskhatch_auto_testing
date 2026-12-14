package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.Map;

/**
 * Thin page facade delegating waits, UI actions, reporting/screenshots, PDF verification,
 * and SoftAssert access to {@link WaitHelper}, {@link UiActions}, {@link ReportManager},
 * {@link PdfUtils}, and {@link TestContext}.
 * <p>
 * Pure constructor: subclasses must not perform WebDriver navigation or element lookups in constructors.
 */
public class BasePage {

    protected final WebDriver driver;
    protected final WaitHelper waitHelper;
    protected final UiActions uiActions;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitHelper = new WaitHelper(driver);
        this.uiActions = new UiActions(driver, this.waitHelper);
    }

    public WebDriver getDriver() {
        return driver;
    }

    public WaitHelper getWaitHelper() {
        return waitHelper;
    }

    public UiActions getUiActions() {
        return uiActions;
    }

    protected TestContext getContext() {
        return TestContext.getContext();
    }

    protected SoftAssert getSoftAssert() {
        return TestContext.getSoftAssert();
    }

    // --- Navigation ---

    public void openUrl(String url) {
        uiActions.navigateTo(url);
    }

    public String getCurrentUrl() {
        return uiActions.getCurrentUrl();
    }

    public String getPageTitle() {
        return uiActions.getTitle();
    }

    public void refreshPage() {
        uiActions.refreshPage();
    }

    public boolean waitForUrlContains(String urlFragment) {
        return waitHelper.waitForUrlContains(urlFragment);
    }

    // --- Waits ---

    public WebElement waitForVisible(By locator) {
        return waitHelper.waitForVisibility(locator);
    }

    public List<WebElement> waitForAllVisible(By locator) {
        return waitHelper.waitForAllVisible(locator);
    }

    public WebElement waitForClickable(By locator) {
        return waitHelper.waitForClickability(locator);
    }

    public boolean waitForInvisible(By locator) {
        return waitHelper.waitForInvisibility(locator);
    }

    public void waitForLoader() {
        waitHelper.waitForLoaderToDisappear();
    }

    public void waitForPageLoad() {
        waitHelper.waitForPageLoad();
    }

    // --- UI Actions ---

    public void click(By locator) {
        uiActions.click(locator);
    }

    public void jsClick(By locator) {
        uiActions.jsClick(locator);
    }

    public void type(By locator, String text) {
        uiActions.type(locator, text);
    }

    public void clearAndType(By locator, String text) {
        uiActions.clearAndType(locator, text);
    }

    public void pressKey(By locator, Keys key) {
        uiActions.pressKey(locator, key);
    }

    public String getText(By locator) {
        return uiActions.getText(locator);
    }

    public String getAttribute(By locator, String attributeName) {
        return uiActions.getAttribute(locator, attributeName);
    }

    public boolean isDisplayed(By locator) {
        return uiActions.isDisplayed(locator);
    }

    public boolean isDisplayed(By locator, int timeoutSeconds) {
        return uiActions.isDisplayed(locator, timeoutSeconds);
    }

    public void scrollTo(By locator) {
        uiActions.scrollToElement(locator);
    }

    public void selectByText(By selectLocator, String visibleText) {
        uiActions.selectDropdownByVisibleText(selectLocator, visibleText);
    }

    public void selectPrimeDropdown(By triggerLocator, String optionText) {
        uiActions.selectPrimeDropdown(triggerLocator, optionText);
    }

    public void selectDate(By dateInputLocator, String dateValue) {
        uiActions.selectDate(dateInputLocator, dateValue);
    }

    public void swipeHorizontal(By handleLocator, int xOffset) {
        uiActions.swipeHorizontal(handleLocator, xOffset);
    }

    // --- Reporting & Screenshots ---

    public void logInfo(String message) {
        ReportManager.logInfo(message);
    }

    public void logPass(String message) {
        ReportManager.logPass(message);
    }

    public void logFail(String message) {
        ReportManager.logFail(message);
    }

    public void logWarning(String message) {
        ReportManager.logWarning(message);
    }

    public String captureScreenshot(String name) {
        return ReportManager.captureScreenshot(driver, name);
    }

    public void logPassWithScreenshot(String message) {
        ReportManager.logPassWithScreenshot(driver, message);
    }

    public void logFailWithScreenshot(String message) {
        ReportManager.logFailWithScreenshot(driver, message);
    }

    // --- PDF ---

    public String extractPdfText(String pdfFilePath) {
        return PdfUtils.extractText(pdfFilePath);
    }

    public List<String> reconcilePdf(String pdfFilePath, Map<String, String> expectedKeyValues) {
        return PdfUtils.reconcile(pdfFilePath, expectedKeyValues);
    }

    // --- Soft Assertions ---

    public void softAssertEquals(Object actual, Object expected, String message) {
        getSoftAssert().assertEquals(actual, expected, message);
    }

    public void softAssertTrue(boolean condition, String message) {
        getSoftAssert().assertTrue(condition, message);
    }
}

package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

import java.util.Set;

/**
 * Reusable Selenium UI interaction helpers (navigation, scroll, click, input, dropdown,
 * datepicker, swipe, and alerts). Pure constructor: no navigation or lookups during construction.
 */
public class UiActions {

    private static final Logger LOG = LogManager.getLogger(UiActions.class);

    private final WebDriver driver;
    private final WaitHelper waitHelper;

    public UiActions(WebDriver driver) {
        this(driver, new WaitHelper(driver));
    }

    public UiActions(WebDriver driver, WaitHelper waitHelper) {
        this.driver = driver;
        this.waitHelper = waitHelper;
    }

    public void navigateTo(String url) {
        driver.get(url);
        waitHelper.waitForPageLoad();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public void refreshPage() {
        driver.navigate().refresh();
        waitHelper.waitForPageLoad();
    }

    public void scrollToElement(By locator) {
        WebElement element = waitHelper.waitForPresence(locator);
        scrollToElement(element);
    }

    public void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center', inline: 'nearest'});",
                element);
    }

    public void scrollToTop() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
    }

    public void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public void click(By locator) {
        WebElement element = waitHelper.waitForClickability(locator);
        click(element);
    }

    public void click(WebElement element) {
        waitHelper.waitForClickability(element);
        scrollToElement(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            LOG.debug("Click intercepted, falling back to JS click: {}", e.getMessage());
            jsClick(element);
        }
    }

    public void jsClick(By locator) {
        WebElement element = waitHelper.waitForPresence(locator);
        jsClick(element);
    }

    public void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public void type(By locator, String text) {
        WebElement element = waitHelper.waitForVisibility(locator);
        scrollToElement(element);
        element.clear();
        if (text != null) {
            element.sendKeys(text);
        }
    }

    /**
     * Clears controlled Vue/PrimeVue inputs reliably via Ctrl+A + BackSpace before typing.
     */
    public void clearAndType(By locator, String text) {
        WebElement element = waitHelper.waitForVisibility(locator);
        scrollToElement(element);
        element.click();
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        element.sendKeys(Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    public void pressKey(By locator, Keys key) {
        WebElement element = waitHelper.waitForVisibility(locator);
        element.sendKeys(key);
    }

    public String getText(By locator) {
        return waitHelper.waitForVisibility(locator).getText().trim();
    }

    public String getAttribute(By locator, String attributeName) {
        return waitHelper.waitForPresence(locator).getAttribute(attributeName);
    }

    public boolean isDisplayed(By locator) {
        try {
            return waitHelper.waitForVisibility(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isDisplayed(By locator, int timeoutSeconds) {
        try {
            return waitHelper.waitForVisibility(locator, timeoutSeconds).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEnabled(By locator) {
        return waitHelper.waitForPresence(locator).isEnabled();
    }

    public void selectDropdownByVisibleText(By selectLocator, String visibleText) {
        WebElement element = waitHelper.waitForVisibility(selectLocator);
        Select select = new Select(element);
        select.selectByVisibleText(visibleText);
    }

    /**
     * Selects an option inside a PrimeVue / custom Vue dropdown by clicking the trigger
     * and matching the visible option label.
     */
    public void selectPrimeDropdown(By triggerLocator, String optionText) {
        click(triggerLocator);
        String escaped = optionText.replace("'", "\\'");
        By optionLocator = By.xpath(
                "//li[contains(@class,'p-select-option') or contains(@class,'p-dropdown-item') or @role='option']"
                        + "[normalize-space()='" + escaped + "' or contains(normalize-space(),'" + escaped + "')]"
        );
        click(optionLocator);
    }

    /**
     * Inputs a date value into standard HTML date inputs or PrimeVue DatePicker inputs.
     */
    public void selectDate(By dateInputLocator, String dateValue) {
        WebElement element = waitHelper.waitForVisibility(dateInputLocator);
        scrollToElement(element);
        String type = element.getAttribute("type");
        if ("date".equalsIgnoreCase(type)) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));"
                            + "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    element, dateValue);
        } else {
            clearAndType(dateInputLocator, dateValue);
            element.sendKeys(Keys.ENTER);
        }
    }

    public void hover(By locator) {
        WebElement element = waitHelper.waitForVisibility(locator);
        new Actions(driver).moveToElement(element).perform();
    }

    public void dragAndDrop(By sourceLocator, By targetLocator) {
        WebElement source = waitHelper.waitForVisibility(sourceLocator);
        WebElement target = waitHelper.waitForVisibility(targetLocator);
        new Actions(driver).dragAndDrop(source, target).perform();
    }

    /**
     * Performs a horizontal drag gesture (e.g., for Delivery Track's SwipeToConfirm slider).
     */
    public void swipeHorizontal(By handleLocator, int xOffset) {
        WebElement handle = waitHelper.waitForVisibility(handleLocator);
        scrollToElement(handle);
        new Actions(driver)
                .clickAndHold(handle)
                .moveByOffset(xOffset, 0)
                .release()
                .perform();
    }

    public boolean acceptAlertIfPresent() {
        try {
            Alert alert = driver.switchTo().alert();
            alert.accept();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean dismissAlertIfPresent() {
        try {
            Alert alert = driver.switchTo().alert();
            alert.dismiss();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void openNewTab(String url) {
        driver.switchTo().newWindow(WindowType.TAB);
        navigateTo(url);
    }

    public void switchToWindow(String titleOrUrlFragment) {
        Set<String> handles = driver.getWindowHandles();
        for (String handle : handles) {
            driver.switchTo().window(handle);
            String title = driver.getTitle();
            String url = driver.getCurrentUrl();
            if ((title != null && title.contains(titleOrUrlFragment))
                    || (url != null && url.contains(titleOrUrlFragment))) {
                return;
            }
        }
        throw new IllegalStateException("No browser window/tab matching: " + titleOrUrlFragment);
    }
}

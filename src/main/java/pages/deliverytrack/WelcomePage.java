package pages.deliverytrack;

import config.FrameworkConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Page Object for the Delivery Track PWA home / PIN-primary login screen ({@code /}, {@code WelcomeView.vue}).
 * <p>
 * Pure constructor: no WebDriver navigation or element lookups are performed during instantiation.
 */
public class WelcomePage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='Delivery']");
    private static final By SUBTITLE = By.xpath("//p[contains(normalize-space(),'Enter your PIN to open your delivery')]");

    private static final By CONTINUE_LAST_ROUTE_BTN = By.xpath("//button[.//div[normalize-space()='Continue my last route']]");
    private static final By CONTINUE_LAST_DRIVER_NAME = By.xpath("//button[.//div[normalize-space()='Continue my last route']]//div[contains(@class,'text-xs')]");

    private static final By DRIVER_NAME_INPUT = By.cssSelector("input[placeholder='Driver Name']");
    private static final By MOBILE_INPUT = By.cssSelector("input[placeholder='Mobile Number']");
    private static final By OPEN_DELIVERY_BTN = By.xpath("//button[contains(normalize-space(),'Open Delivery') or contains(normalize-space(),'Opening delivery')]");

    private static final By TOAST_MESSAGE = By.cssSelector(".toast-item span");
    private static final By ERROR_TOAST_MESSAGE = By.cssSelector(".toast-item.bg-red-600 span");
    private static final By OFFLINE_BANNER = By.cssSelector("div.bg-amber-500.fixed.top-0");

    public WelcomePage(WebDriver driver) {
        super(driver);
    }

    public WelcomePage open() {
        openUrl(FrameworkConstants.getDeliveryTrackUrl() + "/");
        waitForVisible(PAGE_HEADING);
        logInfo("Opened Delivery Track Welcome page");
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING) && isDisplayed(SUBTITLE);
    }

    public boolean isContinueLastRouteDisplayed() {
        return isDisplayed(CONTINUE_LAST_ROUTE_BTN, 3);
    }

    public String getLastDriverName() {
        return getText(CONTINUE_LAST_DRIVER_NAME);
    }

    public void clickContinueLastRoute() {
        click(CONTINUE_LAST_ROUTE_BTN);
        logInfo("Clicked Continue my last route");
    }

    public WelcomePage enterPin(String pin) {
        String sanitized = pin == null ? "" : pin.trim();
        for (int i = 0; i < 4; i++) {
            By digitLocator = pinDigitLocator(i + 1);
            String ch = i < sanitized.length() ? String.valueOf(sanitized.charAt(i)) : "";
            clearAndType(digitLocator, ch);
        }
        return this;
    }

    public WelcomePage enterDriverName(String driverName) {
        clearAndType(DRIVER_NAME_INPUT, driverName != null ? driverName : "");
        return this;
    }

    public WelcomePage enterMobileNumber(String mobileNumber) {
        clearAndType(MOBILE_INPUT, mobileNumber != null ? mobileNumber : "");
        return this;
    }

    public void clickOpenDelivery() {
        click(OPEN_DELIVERY_BTN);
        logInfo("Clicked Open Delivery button");
    }

    public void submitPinLogin(String pin, String driverName, String mobileNumber) {
        enterPin(pin);
        enterDriverName(driverName);
        enterMobileNumber(mobileNumber);
        clickOpenDelivery();
    }

    public String getToastMessage() {
        return getText(TOAST_MESSAGE);
    }

    public boolean isErrorToastDisplayed() {
        return isDisplayed(ERROR_TOAST_MESSAGE, 5);
    }

    public String getErrorToastMessage() {
        return getText(ERROR_TOAST_MESSAGE);
    }

    public boolean isOfflineBannerDisplayed() {
        return isDisplayed(OFFLINE_BANNER, 3);
    }

    public String getOfflineBannerText() {
        return getText(OFFLINE_BANNER);
    }

    public String getDriverNameValue() {
        return getAttribute(DRIVER_NAME_INPUT, "value");
    }

    public String getMobileValue() {
        return getAttribute(MOBILE_INPUT, "value");
    }

    private By pinDigitLocator(int oneBasedIndex) {
        return By.cssSelector("input[aria-label='PIN digit " + oneBasedIndex + "']");
    }
}

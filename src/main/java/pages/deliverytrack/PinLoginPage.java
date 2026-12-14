package pages.deliverytrack;

import config.FrameworkConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Page Object for the token-scoped PIN verification screen ({@code /:token}, {@code Login.vue}).
 * <p>
 * Pure constructor: no WebDriver navigation or element lookups are performed during instantiation.
 */
public class PinLoginPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[normalize-space()='Delivery Login']");
    private static final By SUBTITLE = By.xpath("//p[normalize-space()='Verify your PIN']");
    private static final By VALIDATING_MESSAGE = By.xpath("//div[contains(normalize-space(),'Validating delivery link...')]");

    private static final By DRIVER_NAME_INPUT = By.cssSelector("input[placeholder='Driver Name']");
    private static final By MOBILE_INPUT = By.cssSelector("input[placeholder='Mobile Number']");
    private static final By PIN_INPUT = By.cssSelector("input[placeholder='PIN']");
    private static final By VERIFY_PIN_BTN = By.xpath("//button[contains(normalize-space(),'Verify PIN') or contains(normalize-space(),'Verifying')]");

    private static final By TOAST_MESSAGE = By.cssSelector(".toast-item span");
    private static final By ERROR_TOAST_MESSAGE = By.cssSelector(".toast-item.bg-red-600 span");

    public PinLoginPage(WebDriver driver) {
        super(driver);
    }

    public PinLoginPage openWithToken(String token) {
        String normalizedToken = token == null ? "" : token.trim();
        openUrl(FrameworkConstants.getDeliveryTrackUrl() + "/" + normalizedToken);
        getContext().setDeliveryToken(normalizedToken);
        logInfo("Opened Delivery Track token login page for token: " + normalizedToken);
        return this;
    }

    public void waitForValidationToComplete() {
        if (isDisplayed(VALIDATING_MESSAGE, 2)) {
            waitForInvisible(VALIDATING_MESSAGE);
        }
    }

    public boolean isLoaded() {
        waitForValidationToComplete();
        return isDisplayed(PAGE_HEADING) && isDisplayed(SUBTITLE);
    }

    public PinLoginPage enterDriverName(String driverName) {
        waitForValidationToComplete();
        clearAndType(DRIVER_NAME_INPUT, driverName != null ? driverName : "");
        return this;
    }

    public PinLoginPage enterMobileNumber(String mobileNumber) {
        waitForValidationToComplete();
        clearAndType(MOBILE_INPUT, mobileNumber != null ? mobileNumber : "");
        return this;
    }

    public PinLoginPage enterPin(String pin) {
        waitForValidationToComplete();
        clearAndType(PIN_INPUT, pin != null ? pin : "");
        return this;
    }

    public void clickVerifyPin() {
        click(VERIFY_PIN_BTN);
        logInfo("Clicked Verify PIN button");
    }

    public void verifyDriverPin(String driverName, String mobileNumber, String pin) {
        enterDriverName(driverName);
        enterMobileNumber(mobileNumber);
        enterPin(pin);
        clickVerifyPin();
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

    public String getDriverNameValue() {
        return getAttribute(DRIVER_NAME_INPUT, "value");
    }

    public String getMobileValue() {
        return getAttribute(MOBILE_INPUT, "value");
    }

    public boolean isRedirectedToErrorLink() {
        return waitForUrlContains("/unavailable");
    }

    public boolean isRedirectedToMap(String token) {
        return waitForUrlContains("/map/" + token);
    }
}

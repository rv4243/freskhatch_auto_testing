package pages.common;

import config.FrameworkConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Page Object for FreshKatch {@code LoginView.vue} (/login).
 */
public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By TOGGLE_PASSWORD_BTN = By.cssSelector(
            "button[aria-label='Show password'], button[aria-label='Hide password']");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By ERROR_MESSAGE = By.cssSelector("form div.text-red-600");
    private static final By APP_HEADER = By.tagName("header");
    private static final By APP_SIDEBAR = By.tagName("aside");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        openUrl(FrameworkConstants.getUiBaseUrl() + "/login");
        waitForVisible(USERNAME_INPUT);
        return this;
    }

    public LoginPage enterUsername(String username) {
        clearAndType(USERNAME_INPUT, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        clearAndType(PASSWORD_INPUT, password);
        return this;
    }

    public LoginPage togglePasswordVisibility() {
        click(TOGGLE_PASSWORD_BTN);
        return this;
    }

    public void clickLogin() {
        click(LOGIN_BUTTON);
    }

    public HomePage loginAs(String username, String password) {
        open();
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        waitForAuthenticatedShell();
        logInfo("Logged in to FreshKatch UI as '" + username + "'");
        return new HomePage(driver);
    }

    public void waitForAuthenticatedShell() {
        waitForVisible(APP_HEADER);
        waitForVisible(APP_SIDEBAR);
        waitForLoader();
    }

    public boolean isLoginErrorDisplayed() {
        return isDisplayed(ERROR_MESSAGE, 5);
    }

    public String getLoginErrorText() {
        return isLoginErrorDisplayed() ? getText(ERROR_MESSAGE) : "";
    }

    public boolean isOnLoginPage() {
        return getCurrentUrl().contains("/login") && isDisplayed(USERNAME_INPUT, 5);
    }
}

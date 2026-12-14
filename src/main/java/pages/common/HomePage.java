package pages.common;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Authenticated shell landing page ({@code AppLayout.vue} + {@code AppHeader.vue}).
 */
public class HomePage extends BasePage {

    private static final By HEADER_TITLE = By.xpath(
            "//header//h2[contains(normalize-space(),'Marketpro Back Office Systems')]");
    private static final By PAGE_HEADING = By.cssSelector("main h1, div h1");

    private final NavigationComponent navigation;

    public HomePage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
    }

    public NavigationComponent nav() {
        return navigation;
    }

    public boolean isShellLoaded() {
        return isDisplayed(HEADER_TITLE, 10);
    }

    public String getPageHeading() {
        waitForVisible(PAGE_HEADING);
        return getText(PAGE_HEADING);
    }

    public String getTenantName() {
        return navigation.getActiveTenantName();
    }

    public LoginPage logout() {
        return navigation.logout();
    }
}

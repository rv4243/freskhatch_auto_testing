package pages.common;

import config.FrameworkConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Wrapper for {@code AppSidebar.vue}, {@code SidebarItem.vue}, and {@code AppHeader.vue}.
 */
public class NavigationComponent extends BasePage {

    private static final By SIDEBAR = By.tagName("aside");
    private static final By HEADER_PROFILE_BTN = By.cssSelector("header button[title='Profile']");
    private static final By LOGOUT_BTN = By.xpath("//header//button[normalize-space()='Logout']");
    private static final By TENANT_BADGE = By.cssSelector("header span.truncate");

    public NavigationComponent(WebDriver driver) {
        super(driver);
    }

    public void navigateToRoute(String routePath) {
        String normalized = routePath.startsWith("/") ? routePath : "/" + routePath;
        openUrl(FrameworkConstants.getUiBaseUrl() + normalized);
        waitForUrlContains(normalized);
        waitForLoader();
    }

    public void navigateViaSidebar(String parentLabel, String subLabel, String expectedRoute) {
        try {
            waitForVisible(SIDEBAR);
            uiActions.hover(SIDEBAR);
            By parentItem = By.xpath(
                    "//aside//div[contains(@class,'cursor-pointer')][.//span[normalize-space()='"
                            + parentLabel + "']]");
            if (isDisplayed(parentItem, 3)) {
                click(parentItem);
            }
            By subItem = By.xpath(
                    "//aside//a[.//span[normalize-space()='" + subLabel + "']]");
            if (isDisplayed(subItem, 3)) {
                click(subItem);
                waitForUrlContains(expectedRoute);
                waitForLoader();
                return;
            }
        } catch (Exception e) {
            logWarning("Sidebar navigation fallback to direct route '" + expectedRoute + "': " + e.getMessage());
        }
        navigateToRoute(expectedRoute);
    }

    public void goToOrdersQueue() {
        navigateViaSidebar("Orders", "Orders Queue", "/orders");
    }

    public void goToOfflineOrders() {
        navigateViaSidebar("Orders", "Offline Orders", "/orders/offline-orders");
    }

    public void goToOrdersSummary() {
        navigateViaSidebar("Orders", "Orders Summary", "/orders/order-summary");
    }

    public void goToUnverifiedQueue() {
        navigateViaSidebar("Customers", "Unverified Queue", "/customers");
    }

    public void goToVerifiedSummary() {
        navigateViaSidebar("Customers", "Verified Summary", "/customers/verified-summary");
    }

    public void goToCustomerSummary() {
        navigateViaSidebar("Customers", "Customer Summary", "/customers/customer-summary");
    }

    public void goToBeatPlanningQueue() {
        navigateViaSidebar("Beat Planning", "Planning Queue", "/beat-planning");
    }

    public void goToBeatSummary() {
        navigateViaSidebar("Beat Planning", "Beat Summary", "/beat-planning/beat-summary");
    }

    public void goToPostalQueue() {
        navigateViaSidebar("Postal Planning", "Postal Queue", "/postal");
    }

    public void goToPostalSummary() {
        navigateViaSidebar("Postal Planning", "Postal Summary", "/postal/summary");
    }

    public String getActiveTenantName() {
        return isDisplayed(TENANT_BADGE, 3) ? getText(TENANT_BADGE) : "";
    }

    public LoginPage logout() {
        click(HEADER_PROFILE_BTN);
        click(LOGOUT_BTN);
        waitForUrlContains("/login");
        return new LoginPage(driver);
    }
}

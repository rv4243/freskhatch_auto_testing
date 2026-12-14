package pages.deliverytrack;

import config.FrameworkConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Page Object for the unavailable / invalid / expired link page ({@code /:token/unavailable}, {@code ErrorLink.vue}).
 * <p>
 * Pure constructor: no WebDriver navigation or element lookups are performed during instantiation.
 */
public class ErrorLinkPage extends BasePage {

    public static final String CODE_INVALID_LINK = "INVALID_LINK";
    public static final String CODE_EXPIRED = "EXPIRED";
    public static final String CODE_OBSOLETE = "OBSOLETE";

    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Delivery Link Unavailable']");
    private static final By HEADLINE_MESSAGE = By.xpath("//h1[normalize-space()='Delivery Link Unavailable']/following-sibling::p[1]");
    private static final By STATUS_CODE_BOX = By.cssSelector("div.font-mono");
    private static final By COORDINATOR_HELP_TEXT = By.xpath("//p[contains(normalize-space(),'Please contact your delivery coordinator for a new link.')]");

    public ErrorLinkPage(WebDriver driver) {
        super(driver);
    }

    public ErrorLinkPage openUnavailable(String token) {
        String normalizedToken = token == null ? "" : token.trim();
        openUrl(FrameworkConstants.getDeliveryTrackUrl() + "/" + normalizedToken + "/unavailable");
        waitForVisible(PAGE_HEADING);
        logInfo("Opened ErrorLink page for token: " + normalizedToken);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING) && isDisplayed(COORDINATOR_HELP_TEXT);
    }

    public String getHeadlineMessage() {
        return getText(HEADLINE_MESSAGE);
    }

    public boolean isStatusCodeBoxDisplayed() {
        return isDisplayed(STATUS_CODE_BOX, 3);
    }

    public String getStatusCodeText() {
        return getText(STATUS_CODE_BOX);
    }

    public boolean hasErrorCode(String expectedCode) {
        if (expectedCode == null || expectedCode.isBlank()) {
            return false;
        }
        return isStatusCodeBoxDisplayed() && getStatusCodeText().contains(expectedCode.trim());
    }

    public String expectedHeadlineForCode(String code) {
        if (code == null) {
            return "This delivery link is unavailable.";
        }
        return switch (code.trim().toUpperCase()) {
            case CODE_EXPIRED -> "This delivery link has expired.";
            case CODE_OBSOLETE -> "This route is no longer active.";
            case CODE_INVALID_LINK -> "This delivery link is invalid.";
            default -> "This delivery link is unavailable.";
        };
    }
}

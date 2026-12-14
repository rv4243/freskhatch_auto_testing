package pages.deliverytrack;

import config.FrameworkConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.BasePage;

import java.util.List;

/**
 * Page Object for the Delivery Map, Beat Progress stepper, BottomSheet deliveries list,
 * OfflineBanner, and Logout swipe confirmation ({@code /map/:token}, {@code DeliveryMapPage.vue}).
 * <p>
 * Pure constructor: no WebDriver navigation or element lookups are performed during instantiation.
 */
public class DeliveryMapPage extends BasePage {

    private static final By LOADING_INDICATOR = By.xpath("//div[contains(normalize-space(),'Loading delivery route...')]");
    private static final By ROUTE_ERROR_TITLE = By.xpath("//div[contains(normalize-space(),'Unable to load delivery route')]");
    private static final By ROUTE_ERROR_MESSAGE = By.xpath("//div[contains(normalize-space(),'Unable to load delivery route')]/following-sibling::p[1]");
    private static final By GO_TO_HOME_BTN = By.xpath("//button[normalize-space()='Go to Home']");

    private static final By BEAT_PROGRESS_BAR = By.cssSelector("div.w-full.flex.items-center");
    private static final By BEAT_PROGRESS_STOP_DOTS = By.cssSelector("div.w-full.flex.items-center > span.rounded-full[title]");
    private static final By LOGOUT_BTN = By.cssSelector("button[aria-label='Log out']");

    private static final By DELIVERIES_TOGGLE_BTN = By.xpath("//button[.//span[normalize-space()='Deliveries']]");
    private static final By DELIVERIES_PENDING_BADGE = By.xpath("//button[.//span[normalize-space()='Deliveries']]//span[contains(@class,'bg-blue-600')]");

    private static final By BOTTOM_SHEET_CONTAINER = By.xpath("//div[contains(@class,'fixed bottom-0') and .//h2[normalize-space()='Deliveries']]");
    private static final By BOTTOM_SHEET_HANDLE = By.xpath("//div[contains(@class,'fixed bottom-0') and .//h2[normalize-space()='Deliveries']]//div[contains(@class,'cursor-pointer')]");
    private static final By BOTTOM_SHEET_COUNTS = By.xpath("//h2[normalize-space()='Deliveries']/following-sibling::span[1]");
    private static final By STOP_CARDS = By.xpath("//div[contains(@class,'fixed bottom-0')]//div[contains(@class,'rounded-2xl') and contains(@class,'cursor-pointer')]");
    private static final By NO_DELIVERIES_MSG = By.xpath("//p[normalize-space()='No deliveries in this route.']");

    private static final By MAP_FALLBACK_HEADING = By.xpath("//h2[normalize-space()='Delivery Route']");
    private static final By MAP_FALLBACK_CARDS = By.xpath("//h2[normalize-space()='Delivery Route']/following-sibling::div//div[contains(@class,'rounded-2xl') and contains(@class,'cursor-pointer')]");
    private static final By FOLLOW_ME_BTN = By.cssSelector("button[title='Follow my location'], button[title='Stop following my location']");
    private static final By RESET_NORTH_BTN = By.cssSelector("button[aria-label='Reset orientation to North']");

    private static final By LOGOUT_CONFIRM_TITLE = By.xpath("//div[normalize-space()='Log out of this delivery?']");
    private static final By LOGOUT_SWIPE_TRACK = By.cssSelector("div[role='button'][aria-label='Swipe to log out']");
    private static final By LOGOUT_SWIPE_THUMB = By.xpath("//div[@role='button' and @aria-label='Swipe to log out']//div[contains(@class,'cursor-grab')]");
    private static final By LOGOUT_CANCEL_BTN = By.xpath("//div[.//div[normalize-space()='Log out of this delivery?']]//button[normalize-space()='Cancel']");

    private static final By OFFLINE_BANNER = By.cssSelector("div.bg-amber-500.fixed.top-0");
    private static final By OFFLINE_BANNER_TEXT = By.cssSelector("div.bg-amber-500.fixed.top-0 span");
    private static final By TOAST_ITEM = By.cssSelector(".toast-item span");

    public DeliveryMapPage(WebDriver driver) {
        super(driver);
    }

    public DeliveryMapPage openForToken(String token) {
        String normalizedToken = token == null ? "" : token.trim();
        openUrl(FrameworkConstants.getDeliveryTrackUrl() + "/map/" + normalizedToken);
        getContext().setDeliveryToken(normalizedToken);
        waitForRouteLoaded();
        logInfo("Opened DeliveryMapPage for token: " + normalizedToken);
        return this;
    }

    public void waitForRouteLoaded() {
        if (isDisplayed(LOADING_INDICATOR, 2)) {
            waitForInvisible(LOADING_INDICATOR);
        }
        waitForPageLoad();
    }

    public boolean isRouteErrorDisplayed() {
        return isDisplayed(ROUTE_ERROR_TITLE, 3);
    }

    public String getRouteErrorMessage() {
        return getText(ROUTE_ERROR_MESSAGE);
    }

    public void clickGoToHome() {
        click(GO_TO_HOME_BTN);
    }

    public boolean isBeatProgressDisplayed() {
        return isDisplayed(BEAT_PROGRESS_BAR, 5);
    }

    public int getBeatProgressStopCount() {
        if (!isBeatProgressDisplayed()) {
            return 0;
        }
        List<WebElement> dots = waitForAllVisible(BEAT_PROGRESS_STOP_DOTS);
        return dots.size();
    }

    public boolean isDeliveriesToggleDisplayed() {
        return isDisplayed(DELIVERIES_TOGGLE_BTN, 5);
    }

    public int getPendingDeliveriesCount() {
        if (isDeliveriesToggleDisplayed()) {
            String raw = getText(DELIVERIES_PENDING_BADGE);
            return Integer.parseInt(raw.trim());
        }
        String summary = getBottomSheetCountsText();
        String[] parts = summary.split("queued");
        return Integer.parseInt(parts[0].trim());
    }

    public boolean isBottomSheetExpanded() {
        String cls = getAttribute(BOTTOM_SHEET_CONTAINER, "class");
        return cls != null && cls.contains("translate-y-0") && !cls.contains("translate-y-full");
    }

    public DeliveryMapPage expandDeliveriesSheet() {
        if (!isBottomSheetExpanded()) {
            if (isDisplayed(DELIVERIES_TOGGLE_BTN, 3)) {
                click(DELIVERIES_TOGGLE_BTN);
            } else {
                click(BOTTOM_SHEET_HANDLE);
            }
            getWaitHelper().waitForCondition(d -> isBottomSheetExpanded(), FrameworkConstants.getExplicitWaitSeconds());
        }
        return this;
    }

    public DeliveryMapPage collapseDeliveriesSheet() {
        if (isBottomSheetExpanded()) {
            click(BOTTOM_SHEET_HANDLE);
            getWaitHelper().waitForCondition(d -> !isBottomSheetExpanded(), FrameworkConstants.getExplicitWaitSeconds());
        }
        return this;
    }

    public String getBottomSheetCountsText() {
        expandDeliveriesSheet();
        return getText(BOTTOM_SHEET_COUNTS);
    }

    public int getStopCardCount() {
        expandDeliveriesSheet();
        if (isDisplayed(NO_DELIVERIES_MSG, 2)) {
            return 0;
        }
        return waitForAllVisible(STOP_CARDS).size();
    }

    public DeliveryDetailModalPage openStopByIndex(int oneBasedStopIndex) {
        if (isFallbackRouteDisplayed() && !isDeliveriesToggleDisplayed()) {
            List<WebElement> fallbackCards = waitForAllVisible(MAP_FALLBACK_CARDS);
            getUiActions().click(fallbackCards.get(oneBasedStopIndex - 1));
        } else {
            expandDeliveriesSheet();
            By cardLocator = By.xpath("(//div[contains(@class,'fixed bottom-0')]//div[contains(@class,'rounded-2xl') and contains(@class,'cursor-pointer')])[" + oneBasedStopIndex + "]");
            click(cardLocator);
        }
        logInfo("Opened stop #" + oneBasedStopIndex + " from deliveries list");
        return new DeliveryDetailModalPage(driver);
    }

    public DeliveryDetailModalPage openStopByOrderNumber(String orderNumber) {
        expandDeliveriesSheet();
        String escaped = orderNumber.replace("'", "\\'");
        By cardLocator = By.xpath("//div[contains(@class,'fixed bottom-0')]//div[contains(@class,'rounded-2xl') and contains(@class,'cursor-pointer') and .//span[contains(normalize-space(),'" + escaped + "')]]");
        click(cardLocator);
        logInfo("Opened stop for order: " + orderNumber);
        return new DeliveryDetailModalPage(driver);
    }

    public String getStopStatusBadge(int oneBasedStopIndex) {
        expandDeliveriesSheet();
        By badgeLocator = By.xpath("(//div[contains(@class,'fixed bottom-0')]//div[contains(@class,'rounded-2xl') and contains(@class,'cursor-pointer')])[" + oneBasedStopIndex + "]//span[contains(@class,'rounded-full')]");
        return getText(badgeLocator);
    }

    public boolean isFallbackRouteDisplayed() {
        return isDisplayed(MAP_FALLBACK_HEADING, 3);
    }

    public int getFallbackStopCount() {
        if (!isFallbackRouteDisplayed()) {
            return 0;
        }
        return waitForAllVisible(MAP_FALLBACK_CARDS).size();
    }

    public boolean isFollowMeButtonDisplayed() {
        return isDisplayed(FOLLOW_ME_BTN, 3);
    }

    public void toggleFollowMe() {
        click(FOLLOW_ME_BTN);
    }

    public boolean isResetNorthDisplayed() {
        return isDisplayed(RESET_NORTH_BTN, 2);
    }

    public void clickLogout() {
        click(LOGOUT_BTN);
        waitForVisible(LOGOUT_CONFIRM_TITLE);
    }

    public void confirmLogoutBySwipe() {
        waitForVisible(LOGOUT_SWIPE_TRACK);
        int width = waitForVisible(LOGOUT_SWIPE_TRACK).getSize().getWidth();
        int swipeOffset = Math.max(240, width - 50);
        swipeHorizontal(LOGOUT_SWIPE_THUMB, swipeOffset);
        logInfo("Swiped to confirm logout");
    }

    public void cancelLogout() {
        click(LOGOUT_CANCEL_BTN);
        waitForInvisible(LOGOUT_CONFIRM_TITLE);
    }

    public boolean isOfflineBannerDisplayed() {
        return isDisplayed(OFFLINE_BANNER, 4);
    }

    public String getOfflineBannerMessage() {
        return getText(OFFLINE_BANNER_TEXT);
    }

    public boolean isToastDisplayed() {
        return isDisplayed(TOAST_ITEM, 5);
    }

    public String getLatestToastMessage() {
        List<WebElement> toasts = waitForAllVisible(TOAST_ITEM);
        return toasts.get(toasts.size() - 1).getText().trim();
    }
}

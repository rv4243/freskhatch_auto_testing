package pages.deliverytrack;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Page Object for {@code DeliveryDetailModal.vue} and its nested {@code SwipeToConfirm.vue} confirmation dialog.
 * <p>
 * Pure constructor: no WebDriver navigation or element lookups are performed during instantiation.
 */
public class DeliveryDetailModalPage extends BasePage {

    private static final By MODAL_HEADER_ORDER = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[60]')]//div[contains(@class,'uppercase') and contains(normalize-space(),'Order')]");
    private static final By MODAL_STOP_NAME = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[60]')]//h2");
    private static final By MODAL_ADDRESS_TEXT = By.xpath("//div[normalize-space()='Delivery Address']/following-sibling::p[1]");
    private static final By CALL_LINK = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[60]')]//a[starts-with(@href,'tel:')]");

    private static final By MARK_DELIVERED_BTN = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[60]')]//button[contains(normalize-space(),'Mark as Delivered') or contains(normalize-space(),'Completed') or contains(normalize-space(),'Updating')]");
    private static final By SEQUENTIAL_GUARD_MSG = By.xpath("//p[contains(normalize-space(),'Deliver stops in order — this stop is not up yet.')]");
    private static final By FOCUS_ON_MAP_BTN = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[60]')]//button[normalize-space()='Focus on Map']");
    private static final By NAVIGATE_BTN = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[60]')]//button[normalize-space()='Navigate']");
    private static final By CLOSE_DETAIL_BTN = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[60]')]//button[normalize-space()='Close']");

    // Confirmation dialog (z-[70])
    private static final By CONFIRM_DIALOG = By.cssSelector("div.fixed.inset-0.z-\\[70\\]");
    private static final By CONFIRM_TITLE = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[70]')]//h3");
    private static final By ADDRESS_VERIFICATION_HEADING = By.xpath("//h4[normalize-space()='Correct delivery location?']");
    private static final By RADIO_YES_ADDRESS = By.xpath("//div[@role='radiogroup' and @aria-label='Delivery location verification']//button[@role='radio' and contains(normalize-space(),'Yes, address is correct')]");
    private static final By RADIO_NO_REPORT = By.xpath("//div[@role='radiogroup' and @aria-label='Delivery location verification']//button[@role='radio' and contains(normalize-space(),'No, report address issue')]");

    private static final By REPORT_CONFIRM_PROMPT = By.xpath("//p[normalize-space()='Report this address?']");
    private static final By REPORT_GO_BACK_BTN = By.xpath("//button[normalize-space()='Go Back']");
    private static final By REPORT_YES_BTN = By.xpath("//button[normalize-space()='Yes, Report']");
    private static final By REMARKS_TEXTAREA = By.id("delivery-remarks");

    private static final By GPS_ACTIVE_BANNER = By.xpath("//span[normalize-space()='GPS location active']");
    private static final By GPS_REQUIRED_BANNER = By.xpath("//p[normalize-space()='GPS is required']");
    private static final By RETRY_GPS_BTN = By.xpath("//button[contains(normalize-space(),'Retry GPS') or contains(normalize-space(),'Checking')]");
    private static final By GPS_INLINE_ALERT = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[70]')]//div[contains(@class,'bg-red-100')]//span");

    private static final By SWIPE_CONFIRM_TRACK = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[70]')]//div[@role='button']");
    private static final By SWIPE_CONFIRM_THUMB = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[70]')]//div[@role='button']//div[contains(@class,'w-16')]");
    private static final By CANCEL_CONFIRM_BTN = By.xpath("//div[contains(@class,'fixed inset-0') and contains(@class,'z-[70]')]//button[normalize-space()='Cancel']");

    public DeliveryDetailModalPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDetailModalOpen() {
        return isDisplayed(MODAL_STOP_NAME, 5);
    }

    public String getOrderHeaderText() {
        return getText(MODAL_HEADER_ORDER);
    }

    public String getStopName() {
        return getText(MODAL_STOP_NAME);
    }

    public String getDeliveryAddress() {
        return getText(MODAL_ADDRESS_TEXT);
    }

    public boolean isCallButtonDisplayed() {
        return isDisplayed(CALL_LINK, 2);
    }

    public boolean isMarkAsDeliveredEnabled() {
        return getUiActions().isEnabled(MARK_DELIVERED_BTN);
    }

    public String getMarkButtonLabel() {
        return getText(MARK_DELIVERED_BTN);
    }

    public boolean isSequentialStopGuardDisplayed() {
        return isDisplayed(SEQUENTIAL_GUARD_MSG, 3);
    }

    public String getSequentialStopGuardText() {
        return getText(SEQUENTIAL_GUARD_MSG);
    }

    public void clickFocusOnMap() {
        click(FOCUS_ON_MAP_BTN);
        waitForInvisible(MODAL_STOP_NAME);
    }

    public void clickNavigate() {
        click(NAVIGATE_BTN);
    }

    public void closeDetailModal() {
        click(CLOSE_DETAIL_BTN);
        waitForInvisible(MODAL_STOP_NAME);
    }

    public DeliveryDetailModalPage clickMarkAsDelivered() {
        click(MARK_DELIVERED_BTN);
        waitForVisible(CONFIRM_TITLE);
        logInfo("Opened delivery confirmation prompt");
        return this;
    }

    public boolean isConfirmationDialogOpen() {
        return isDisplayed(CONFIRM_DIALOG, 5);
    }

    public String getConfirmationTitle() {
        return getText(CONFIRM_TITLE);
    }

    public boolean isAddressVerificationVisible() {
        return isDisplayed(ADDRESS_VERIFICATION_HEADING, 3);
    }

    public DeliveryDetailModalPage selectAddressIsCorrect() {
        click(RADIO_YES_ADDRESS);
        return this;
    }

    public DeliveryDetailModalPage selectReportAddressIssueAndApprove(String remarks) {
        click(RADIO_NO_REPORT);
        waitForVisible(REPORT_CONFIRM_PROMPT);
        click(REPORT_YES_BTN);
        waitForVisible(REMARKS_TEXTAREA);
        if (remarks != null && !remarks.isBlank()) {
            clearAndType(REMARKS_TEXTAREA, remarks);
        }
        return this;
    }

    public DeliveryDetailModalPage selectReportAddressIssueAndGoBack() {
        click(RADIO_NO_REPORT);
        waitForVisible(REPORT_CONFIRM_PROMPT);
        click(REPORT_GO_BACK_BTN);
        waitForInvisible(REPORT_CONFIRM_PROMPT);
        return this;
    }

    public boolean isGpsActive() {
        return isDisplayed(GPS_ACTIVE_BANNER, 6);
    }

    public boolean isGpsRequiredBannerDisplayed() {
        return isDisplayed(GPS_REQUIRED_BANNER, 3);
    }

    public void clickRetryGps() {
        click(RETRY_GPS_BTN);
    }

    public boolean isGpsAlertDisplayed() {
        return isDisplayed(GPS_INLINE_ALERT, 3);
    }

    public String getGpsAlertText() {
        return getText(GPS_INLINE_ALERT);
    }

    public String getSwipeTrackLabel() {
        return getAttribute(SWIPE_CONFIRM_TRACK, "aria-label");
    }

    public void swipeToConfirmDelivery() {
        waitForVisible(SWIPE_CONFIRM_TRACK);
        getWaitHelper().waitForCondition(d -> {
            String disabled = getAttribute(SWIPE_CONFIRM_TRACK, "aria-disabled");
            return !"true".equalsIgnoreCase(disabled);
        }, 10);
        int trackWidth = waitForVisible(SWIPE_CONFIRM_TRACK).getSize().getWidth();
        int swipeOffset = Math.max(240, trackWidth - 50);
        swipeHorizontal(SWIPE_CONFIRM_THUMB, swipeOffset);
        logInfo("Performed horizontal SwipeToConfirm gesture (offset=" + swipeOffset + "px)");
    }

    public void cancelConfirmation() {
        click(CANCEL_CONFIRM_BTN);
        waitForInvisible(CONFIRM_DIALOG);
    }
}

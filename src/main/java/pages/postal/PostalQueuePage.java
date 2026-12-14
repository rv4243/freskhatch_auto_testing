package pages.postal;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.common.ActionsComponent;
import pages.common.DataTableComponent;
import pages.common.FilterPanelComponent;
import pages.common.ModalComponent;
import pages.common.NavigationComponent;
import utils.BasePage;

/**
 * Page Object for {@code PostalQueuePage.vue}, {@code ReadyForBookingTab.vue},
 * and {@code BookedShipmentsTab.vue} (/postal).
 */
public class PostalQueuePage extends BasePage {

    private static final String SEARCH_PLACEHOLDER = "Search orders";

    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Postal Queue']");
    private static final By MODAL_TITLE = By.xpath(
            "//dialog[@open]//h2[normalize-space()='Postal Order Details']");
    private static final By MODAL_SELECT_ALL_ITEMS = By.xpath(
            "//dialog[@open]//table//thead//input[@type='checkbox']");
    private static final By TRACKING_NUMBER_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='Enter Tracking Number']");
    private static final By SENDER_NAME_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='Enter Sender Name']");
    private static final By BOOKING_DATE_INPUT = By.xpath(
            "//dialog[@open]//input[@type='datetime-local']");
    private static final By BOOK_SHIPMENT_BTN = By.xpath(
            "//dialog[@open]//button[.//span[normalize-space()='Book Shipment'] or normalize-space()='Book Shipment']");
    private static final By RECORD_TRACKING_BTN = By.xpath(
            "//dialog[@open]//button[.//span[normalize-space()='Record Tracking Update'] or normalize-space()='Record Tracking Update']");
    private static final By UPDATE_TRACKING_MODAL_TITLE = By.xpath(
            "//dialog[@open]//h2[normalize-space()='Update Tracking']");
    private static final By TRACKING_STATUS_SELECT = By.xpath(
            "//dialog[@open][.//h2[normalize-space()='Update Tracking']]//select");
    private static final By TRACKING_REMARKS_TEXTAREA = By.xpath(
            "//dialog[@open][.//h2[normalize-space()='Update Tracking']]//textarea[@placeholder='Enter remarks']");
    private static final By TRACKING_SAVE_BTN = By.xpath(
            "//dialog[@open][.//h2[normalize-space()='Update Tracking']]//button[.//span[normalize-space()='Save'] or normalize-space()='Save']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final FilterPanelComponent filterPanel;
    private final DataTableComponent dataTable;
    private final ModalComponent modal;

    public PostalQueuePage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.filterPanel = new FilterPanelComponent(driver);
        this.dataTable = new DataTableComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public PostalQueuePage open() {
        navigation.goToPostalQueue();
        waitForVisible(PAGE_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING, 10);
    }

    public PostalQueuePage switchTab(String tabPrefix) {
        actions.selectTab(tabPrefix);
        dataTable.waitForTableReady();
        return this;
    }

    public PostalQueuePage search(String query) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(SEARCH_PLACEHOLDER, query);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public PostalQueuePage applyFilters(String businessName, String deliveryDate) {
        if ((businessName == null || businessName.isBlank())
                && (deliveryDate == null || deliveryDate.isBlank())) {
            return this;
        }
        filterPanel.selectBusiness(businessName)
                .setDeliveryDate(deliveryDate)
                .apply();
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isOrderVisible(String orderNumber) {
        return dataTable.hasRowContaining(orderNumber);
    }

    public PostalQueuePage bookShipmentForOrder(
            String orderNumber,
            String trackingNumber,
            String senderName,
            String bookingDateTime) {
        dataTable.clickRowAction(orderNumber, "Edit / Book");
        waitForVisible(MODAL_TITLE);
        waitForLoader();
        click(MODAL_SELECT_ALL_ITEMS);
        clearAndType(TRACKING_NUMBER_INPUT, trackingNumber);
        clearAndType(SENDER_NAME_INPUT, senderName);
        if (bookingDateTime != null && !bookingDateTime.isBlank()) {
            selectDate(BOOKING_DATE_INPUT, bookingDateTime);
        }
        click(BOOK_SHIPMENT_BTN);
        waitForLoader();
        dataTable.waitForTableReady();
        return this;
    }

    public PostalQueuePage updateBookedTracking(
            String orderNumber,
            String status,
            String remarks) {
        dataTable.clickRowAction(orderNumber, "Edit Tracking");
        waitForVisible(MODAL_TITLE);
        waitForLoader();
        click(RECORD_TRACKING_BTN);
        waitForVisible(UPDATE_TRACKING_MODAL_TITLE);
        if (status != null && !status.isBlank()) {
            selectByText(TRACKING_STATUS_SELECT, status);
        }
        clearAndType(TRACKING_REMARKS_TEXTAREA, remarks);
        click(TRACKING_SAVE_BTN);
        if ("DELIVERED".equalsIgnoreCase(status)) {
            modal.confirmBaseConfirm();
        }
        waitForLoader();
        dataTable.waitForTableReady();
        return this;
    }

    public void closeModal() {
        modal.closeModal();
    }

    public String getToastMessage() {
        return modal.waitForToastText();
    }
}

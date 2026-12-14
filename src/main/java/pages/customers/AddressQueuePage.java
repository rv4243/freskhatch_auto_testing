package pages.customers;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.common.ActionsComponent;
import pages.common.DataTableComponent;
import pages.common.FilterPanelComponent;
import pages.common.ModalComponent;
import pages.common.NavigationComponent;
import utils.BasePage;

/**
 * Page Object for {@code AddressQueuePage.vue} (/customers) and {@code AddressQueueSummaryPage.vue} (/customers/verified-summary).
 */
public class AddressQueuePage extends BasePage {

    private static final String SEARCH_PLACEHOLDER = "Search by name or phone";

    private static final By UNVERIFIED_HEADING = By.xpath("//h1[normalize-space()='Unverified Queue']");
    private static final By VERIFIED_SUMMARY_HEADING = By.xpath("//h1[normalize-space()='Verified Summary']");
    private static final By REFRESH_BTN = By.cssSelector("button[title='Refresh Queue']");
    private static final By EDIT_MODAL = By.id("edit-modal");
    private static final By LATITUDE_INPUT = By.id("latitude");
    private static final By LONGITUDE_INPUT = By.id("longitude");
    private static final By EDIT_SAVE_BTN = By.xpath(
            "//dialog[@id='edit-modal']//button[normalize-space()='Save']");
    private static final By CONFIRM_SAVE_BTN = By.xpath(
            "//div[contains(@class,'modal-overlay') or @role='dialog']//button[normalize-space()='Save' or contains(@class,'ignore')]");
    private static final By IGNORE_REASON_TEXTAREA = By.cssSelector("textarea.reason-textarea");
    private static final By IGNORE_CONFIRM_BTN = By.xpath(
            "//div[contains(@class,'modal-overlay')]//button[normalize-space()='Ignore']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final FilterPanelComponent filterPanel;
    private final DataTableComponent dataTable;
    private final ModalComponent modal;

    public AddressQueuePage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.filterPanel = new FilterPanelComponent(driver);
        this.dataTable = new DataTableComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public AddressQueuePage openUnverifiedQueue() {
        navigation.goToUnverifiedQueue();
        waitForVisible(UNVERIFIED_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public AddressQueuePage openVerifiedSummary() {
        navigation.goToVerifiedSummary();
        waitForVisible(VERIFIED_SUMMARY_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isUnverifiedQueueLoaded() {
        return isDisplayed(UNVERIFIED_HEADING, 10);
    }

    public boolean isVerifiedSummaryLoaded() {
        return isDisplayed(VERIFIED_SUMMARY_HEADING, 10);
    }

    public AddressQueuePage switchQueueTab(String tabPrefix) {
        if (tabPrefix != null && !tabPrefix.isBlank()) {
            actions.selectTab(tabPrefix);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public AddressQueuePage refreshQueue() {
        click(REFRESH_BTN);
        dataTable.waitForTableReady();
        return this;
    }

    public AddressQueuePage search(String query) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(SEARCH_PLACEHOLDER, query);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public AddressQueuePage filterByBusiness(String businessName) {
        if (businessName != null && !businessName.isBlank()) {
            filterPanel.selectBusiness(businessName).apply();
            dataTable.waitForTableReady();
        }
        return this;
    }

    public boolean isRecordVisible(String identifier) {
        return dataTable.hasRowContaining(identifier);
    }

    public int getRowCount() {
        return dataTable.getRowCount();
    }

    public AddressQueuePage openViewModal(String identifier) {
        dataTable.clickRowAction(identifier, "View");
        waitForVisible(By.cssSelector("dialog[open]"));
        return this;
    }

    public AddressQueuePage editCoordinatesAndSave(String identifier, String latitude, String longitude) {
        dataTable.clickRowAction(identifier, "Edit");
        waitForVisible(EDIT_MODAL);
        if (latitude != null && !latitude.isBlank()) {
            clearAndType(LATITUDE_INPUT, latitude);
        }
        if (longitude != null && !longitude.isBlank()) {
            clearAndType(LONGITUDE_INPUT, longitude);
        }
        click(EDIT_SAVE_BTN);
        if (isDisplayed(CONFIRM_SAVE_BTN, 3)) {
            click(CONFIRM_SAVE_BTN);
        }
        waitForInvisible(EDIT_MODAL);
        dataTable.waitForTableReady();
        return this;
    }

    public AddressQueuePage ignoreRecord(String identifier, String reason) {
        dataTable.clickRowAction(identifier, "Ignore");
        waitForVisible(IGNORE_REASON_TEXTAREA);
        clearAndType(IGNORE_REASON_TEXTAREA, reason);
        click(IGNORE_CONFIRM_BTN);
        waitForInvisible(IGNORE_REASON_TEXTAREA);
        dataTable.waitForTableReady();
        return this;
    }

    public void closeActiveModal() {
        modal.closeModal();
    }

    public String getToastMessage() {
        return modal.waitForToastText();
    }
}

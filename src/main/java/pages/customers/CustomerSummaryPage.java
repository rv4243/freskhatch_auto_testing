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
 * Page Object for {@code CustomerSummaryPage.vue} + {@code CustomerOnboardDialog.vue} (/customers/customer-summary).
 */
public class CustomerSummaryPage extends BasePage {

    private static final String SEARCH_PLACEHOLDER = "Search by name or phone";

    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Customer Summary']");
    private static final By ADD_CUSTOMER_BTN = By.xpath(
            "//button[.//span[normalize-space()='+ Add Customer'] or normalize-space()='+ Add Customer']");
    private static final By ONBOARD_MODAL_TITLE = By.xpath(
            "//dialog[@open]//h2[normalize-space()='Customer Onboarding']");
    private static final By PHONE_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='Enter 10-digit phone number']");
    private static final By CUSTOMER_NAME_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='Enter customer name']");
    private static final By SHIPPING_NAME_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='Recipient name']");
    private static final By ADDRESS_1_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='Street address, building']");
    private static final By ADDRESS_2_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='Area, landmark (optional)']");
    private static final By ZIPCODE_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='Pincode (6 digits)']");
    private static final By LATITUDE_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='e.g. 12.9716']");
    private static final By LONGITUDE_INPUT = By.xpath(
            "//dialog[@open]//input[@placeholder='e.g. 77.5946']");
    private static final By ADDRESS_TYPE_SELECT = By.xpath(
            "//dialog[@open]//div[.//label[contains(normalize-space(),'Address Type')]]//select");
    private static final By SAVE_BTN = By.xpath(
            "//dialog[@open]//button[.//span[normalize-space()='Save'] or normalize-space()='Save']");
    private static final By SIMILAR_ADD_ANYWAY_BTN = By.xpath(
            "//dialog[@open]//button[.//span[normalize-space()='Add Anyway'] or normalize-space()='Add Anyway']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final FilterPanelComponent filterPanel;
    private final DataTableComponent dataTable;
    private final ModalComponent modal;

    public CustomerSummaryPage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.filterPanel = new FilterPanelComponent(driver);
        this.dataTable = new DataTableComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public CustomerSummaryPage open() {
        navigation.goToCustomerSummary();
        waitForVisible(PAGE_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING, 10);
    }

    public CustomerSummaryPage search(String query) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(SEARCH_PLACEHOLDER, query);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public CustomerSummaryPage applyFilters(String businessName, String customerCategory) {
        if ((businessName == null || businessName.isBlank())
                && (customerCategory == null || customerCategory.isBlank())) {
            return this;
        }
        filterPanel.selectBusiness(businessName)
                .selectCustomerCategory(customerCategory)
                .apply();
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isCustomerVisible(String identifier) {
        return dataTable.hasRowContaining(identifier);
    }

    public CustomerSummaryPage openAddCustomerModal() {
        click(ADD_CUSTOMER_BTN);
        waitForVisible(ONBOARD_MODAL_TITLE);
        return this;
    }

    public CustomerSummaryPage onboardCustomer(
            String phone,
            String customerName,
            String shippingName,
            String address1,
            String address2,
            String zipCode,
            String latitude,
            String longitude,
            String addressType) {
        openAddCustomerModal();
        clearAndType(PHONE_INPUT, phone);
        waitForLoader();
        if (customerName != null && !customerName.isBlank() && uiActions.isEnabled(CUSTOMER_NAME_INPUT)) {
            String readonly = getAttribute(CUSTOMER_NAME_INPUT, "readonly");
            if (readonly == null) {
                clearAndType(CUSTOMER_NAME_INPUT, customerName);
            }
        }
        if (shippingName != null && !shippingName.isBlank()) {
            clearAndType(SHIPPING_NAME_INPUT, shippingName);
        }
        clearAndType(ADDRESS_1_INPUT, address1);
        if (address2 != null && !address2.isBlank()) {
            clearAndType(ADDRESS_2_INPUT, address2);
        }
        clearAndType(ZIPCODE_INPUT, zipCode);
        waitForLoader();
        if (latitude != null && !latitude.isBlank()) {
            clearAndType(LATITUDE_INPUT, latitude);
        }
        if (longitude != null && !longitude.isBlank()) {
            clearAndType(LONGITUDE_INPUT, longitude);
        }
        if (addressType != null && !addressType.isBlank()) {
            selectByText(ADDRESS_TYPE_SELECT, addressType);
        }
        click(SAVE_BTN);
        if (isDisplayed(SIMILAR_ADD_ANYWAY_BTN, 3)) {
            click(SIMILAR_ADD_ANYWAY_BTN);
        }
        waitForLoader();
        return this;
    }

    public CustomerSummaryPage openViewModal(String identifier) {
        dataTable.clickRowAction(identifier, "View");
        waitForVisible(By.cssSelector("dialog[open]"));
        return this;
    }

    public String getToastMessage() {
        return modal.waitForToastText();
    }
}

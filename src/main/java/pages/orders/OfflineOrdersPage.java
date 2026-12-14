package pages.orders;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.common.ActionsComponent;
import pages.common.ModalComponent;
import pages.common.NavigationComponent;
import utils.BasePage;

/**
 * Page Object for {@code OfflineHotelOrdersPage.vue} (/orders/offline-orders).
 */
public class OfflineOrdersPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Create Offline Order']");
    private static final By ADD_ITEM_BTN = By.xpath(
            "//button[.//span[normalize-space()='Add Item'] or normalize-space()='Add Item']");
    private static final By CREATE_ORDER_BTN = By.xpath(
            "//button[.//span[normalize-space()='Create Order'] or normalize-space()='Create Order']");
    private static final By QUANTITY_INPUT = By.xpath(
            "//div[.//label[contains(normalize-space(),'Quantity')]]//input");
    private static final By DELIVERY_DATE_INPUT = By.xpath(
            "//div[.//label[contains(normalize-space(),'Delivery Date')]]//input[@type='date']");
    private static final By SELECTED_CUSTOMER_BANNER = By.xpath(
            "//h3[normalize-space()='Selected Customer & Address']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final ModalComponent modal;

    public OfflineOrdersPage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public OfflineOrdersPage open() {
        navigation.goToOfflineOrders();
        waitForVisible(PAGE_HEADING);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING, 10);
    }

    public OfflineOrdersPage selectBusiness(String businessName) {
        selectVueformMultiselect("Business", businessName, false);
        return this;
    }

    public OfflineOrdersPage selectPaymentMethod(String paymentMethod) {
        selectVueformMultiselect("Payment Method", paymentMethod, false);
        return this;
    }

    public OfflineOrdersPage searchAndSelectCustomer(String customerPhoneOrName) {
        selectVueformMultiselect("Select Customer", customerPhoneOrName, true);
        waitForVisible(SELECTED_CUSTOMER_BANNER);
        return this;
    }

    public OfflineOrdersPage selectDeliveryDate(String yyyyMmDd) {
        selectDate(DELIVERY_DATE_INPUT, yyyyMmDd);
        return this;
    }

    public OfflineOrdersPage selectTimeSlot(String timeSlot) {
        selectVueformMultiselect("Delivery Time Slot", timeSlot, false);
        return this;
    }

    public OfflineOrdersPage addOrderItem(String productName, String variantName, String quantity) {
        click(ADD_ITEM_BTN);
        selectVueformMultiselect("Select Product", productName, true);
        selectVueformMultiselect("Variant", variantName, false);
        if (quantity != null && !quantity.isBlank()) {
            clearAndType(QUANTITY_INPUT, quantity);
        }
        return this;
    }

    public void submitOrder() {
        click(CREATE_ORDER_BTN);
        waitForLoader();
    }

    public boolean isCreateOrderButtonEnabled() {
        return uiActions.isEnabled(CREATE_ORDER_BTN);
    }

    public String getToastMessage() {
        return modal.waitForToastText();
    }

    private void selectVueformMultiselect(String fieldLabel, String value, boolean searchable) {
        if (value == null || value.isBlank()) {
            return;
        }
        By container = By.xpath(
                "//div[.//label[contains(normalize-space(),'" + fieldLabel + "')]]//div[contains(@class,'multiselect')]"
        );
        click(container);
        if (searchable) {
            By searchInput = By.xpath(
                    "//div[.//label[contains(normalize-space(),'" + fieldLabel
                            + "')]]//div[contains(@class,'multiselect')]//input"
            );
            if (isDisplayed(searchInput, 2)) {
                clearAndType(searchInput, value);
            }
        }
        By option = By.xpath(
                "//li[contains(@class,'multiselect-option') and contains(normalize-space(),'"
                        + value.replace("'", "\\'") + "')]"
        );
        click(option);
    }
}

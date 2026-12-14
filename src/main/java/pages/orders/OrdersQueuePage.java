package pages.orders;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.common.ActionsComponent;
import pages.common.DataTableComponent;
import pages.common.FilterPanelComponent;
import pages.common.ModalComponent;
import pages.common.NavigationComponent;
import utils.BasePage;

/**
 * Page Object for {@code AvailableOrdersPage.vue} + {@code AvailableTab.vue} + {@code ProcessOrdersModal.vue} (/orders).
 */
public class OrdersQueuePage extends BasePage {

    private static final String ROUTE = "/orders";
    private static final String SEARCH_PLACEHOLDER = "Search orders";

    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Orders Queue']");
    private static final By PROCESS_ORDERS_BTN = By.xpath(
            "//button[.//span[normalize-space()='Process Orders'] or normalize-space()='Process Orders']");
    private static final By MODAL_CREATE_PLAN_CARD = By.xpath(
            "//dialog[@open]//label[.//input[@value='createPlan']]");
    private static final By MODAL_ADD_TO_DRAFT_CARD = By.xpath(
            "//dialog[@open]//label[.//input[@value='addToDraftPlan']]");
    private static final By MODAL_MARK_POSTAL_CARD = By.xpath(
            "//dialog[@open]//label[.//input[@value='markPostal']]");
    private static final By MODAL_DELIVERY_DATE_INPUT = By.xpath(
            "//dialog[@open]//div[.//label[contains(normalize-space(),'Delivery Date')]]//input[@type='date']");
    private static final By MODAL_PLAN_NAME_INPUT = By.xpath(
            "//dialog[@open]//div[.//label[contains(normalize-space(),'Plan Name')]]//input");
    private static final By MODAL_DRAFT_PLAN_SELECT = By.xpath(
            "//dialog[@open]//div[.//label[contains(normalize-space(),'Draft Plan')]]//select");
    private static final By MODAL_CONFIRM_BTN = By.xpath(
            "//dialog[@open]//button[.//span[normalize-space()='Confirm'] or normalize-space()='Confirm']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final FilterPanelComponent filterPanel;
    private final DataTableComponent dataTable;
    private final ModalComponent modal;

    public OrdersQueuePage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.filterPanel = new FilterPanelComponent(driver);
        this.dataTable = new DataTableComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public OrdersQueuePage open() {
        navigation.goToOrdersQueue();
        waitForVisible(PAGE_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING, 10);
    }

    public OrdersQueuePage searchOrders(String query) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(SEARCH_PLACEHOLDER, query);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public OrdersQueuePage applyFilters(String businessName, String deliveryDate, boolean unresolvedDates) {
        if ((businessName == null || businessName.isBlank())
                && (deliveryDate == null || deliveryDate.isBlank())
                && !unresolvedDates) {
            return this;
        }
        filterPanel.selectBusiness(businessName)
                .setDeliveryDate(deliveryDate)
                .setUnresolvedDates(unresolvedDates)
                .apply();
        dataTable.waitForTableReady();
        return this;
    }

    public OrdersQueuePage clearFilters() {
        filterPanel.clear();
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isOrderVisible(String orderNumber) {
        return dataTable.hasRowContaining(orderNumber);
    }

    public int getVisibleOrderCount() {
        return dataTable.getRowCount();
    }

    public OrdersQueuePage selectOrder(String orderNumber) {
        dataTable.selectRow(orderNumber);
        return this;
    }

    public OrdersQueuePage openOrderDetailModal(String orderNumber) {
        dataTable.clickRowAction(orderNumber, "View Order");
        waitForVisible(By.xpath("//dialog[@open]//h2[normalize-space()='Order Details']"));
        return this;
    }

    public OrdersQueuePage closeDetailModal() {
        modal.closeModal();
        return this;
    }

    public OrdersQueuePage clickProcessOrders() {
        click(PROCESS_ORDERS_BTN);
        waitForVisible(By.xpath("//dialog[@open]//h2[normalize-space()='Process Selected Orders']"));
        return this;
    }

    public String createDeliveryPlanForSelected(String deliveryDate) {
        clickProcessOrders();
        click(MODAL_CREATE_PLAN_CARD);
        selectDate(MODAL_DELIVERY_DATE_INPUT, deliveryDate);
        String generatedPlanName = isDisplayed(MODAL_PLAN_NAME_INPUT, 2)
                ? getAttribute(MODAL_PLAN_NAME_INPUT, "value")
                : "";
        click(MODAL_CONFIRM_BTN);
        waitForLoader();
        return generatedPlanName;
    }

    public void addSelectedToDraftPlan(String draftPlanVisibleText) {
        clickProcessOrders();
        click(MODAL_ADD_TO_DRAFT_CARD);
        selectByText(MODAL_DRAFT_PLAN_SELECT, draftPlanVisibleText);
        click(MODAL_CONFIRM_BTN);
        waitForLoader();
    }

    public void markSelectedAsPostal() {
        clickProcessOrders();
        click(MODAL_MARK_POSTAL_CARD);
        click(MODAL_CONFIRM_BTN);
        modal.confirmBaseConfirm();
        waitForLoader();
    }

    public String getToastMessage() {
        return modal.waitForToastText();
    }
}

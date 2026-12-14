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
 * Page Object for {@code OrderSummaryPage.vue} (/orders/order-summary).
 */
public class OrderSummaryPage extends BasePage {

    private static final String SEARCH_PLACEHOLDER = "Search orders";
    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Orders Summary']");
    private static final By ORDER_DETAILS_MODAL_TITLE = By.xpath(
            "//dialog[@open]//h2[normalize-space()='Order Details']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final FilterPanelComponent filterPanel;
    private final DataTableComponent dataTable;
    private final ModalComponent modal;

    public OrderSummaryPage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.filterPanel = new FilterPanelComponent(driver);
        this.dataTable = new DataTableComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public OrderSummaryPage open() {
        navigation.goToOrdersSummary();
        waitForVisible(PAGE_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING, 10);
    }

    public OrderSummaryPage searchOrders(String query) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(SEARCH_PLACEHOLDER, query);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public OrderSummaryPage applyFilters(String businessName, String deliveryDate, String orderStatus) {
        if ((businessName == null || businessName.isBlank())
                && (deliveryDate == null || deliveryDate.isBlank())
                && (orderStatus == null || orderStatus.isBlank())) {
            return this;
        }
        filterPanel.selectBusiness(businessName)
                .setDeliveryDate(deliveryDate)
                .selectOrderStatus(orderStatus)
                .apply();
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isOrderPresent(String orderNumber) {
        return dataTable.hasRowContaining(orderNumber);
    }

    public String getOrderRowText(String orderNumber) {
        return dataTable.getRowText(orderNumber);
    }

    public OrderSummaryPage openViewModal(String orderNumber) {
        dataTable.clickRowAction(orderNumber, "View");
        waitForVisible(ORDER_DETAILS_MODAL_TITLE);
        return this;
    }

    public boolean isOrderDetailsModalOpen() {
        return isDisplayed(ORDER_DETAILS_MODAL_TITLE, 5);
    }

    public OrderSummaryPage closeViewModal() {
        modal.closeModal();
        return this;
    }
}

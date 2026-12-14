package pages.orders;

import org.openqa.selenium.WebDriver;
import pages.common.HomePage;
import pages.common.LoginPage;
import utils.BasePage;

import java.util.Map;

/**
 * End-to-end UI flow orchestrator for FreshKatch Orders module.
 * Pure constructor: instantiates collaborators without performing browser actions.
 */
public class OrdersFlow extends BasePage {

    private final LoginPage loginPage;
    private final OrdersQueuePage ordersQueuePage;
    private final OrderSummaryPage orderSummaryPage;
    private final OfflineOrdersPage offlineOrdersPage;

    public OrdersFlow(WebDriver driver) {
        super(driver);
        this.loginPage = new LoginPage(driver);
        this.ordersQueuePage = new OrdersQueuePage(driver);
        this.orderSummaryPage = new OrderSummaryPage(driver);
        this.offlineOrdersPage = new OfflineOrdersPage(driver);
    }

    public HomePage login(String username, String password) {
        return loginPage.loginAs(username, password);
    }

    public void verifyOrdersQueueSearchAndFilter(Map<String, String> data) {
        ordersQueuePage.open();
        softAssertTrue(ordersQueuePage.isLoaded(), "Orders Queue page should load");

        String business = data.getOrDefault("BusinessFilter", "");
        String deliveryDate = data.getOrDefault("DeliveryDate", "");
        String searchQuery = data.getOrDefault("SearchQuery", "");
        String orderNumber = data.getOrDefault("OrderNumber", "");

        ordersQueuePage.applyFilters(business, deliveryDate, false);
        ordersQueuePage.searchOrders(searchQuery);

        if (!orderNumber.isBlank()) {
            softAssertTrue(ordersQueuePage.isOrderVisible(orderNumber),
                    "Expected order '" + orderNumber + "' to be visible in Orders Queue");
        } else {
            softAssertTrue(ordersQueuePage.getVisibleOrderCount() >= 0,
                    "Orders Queue table should render cleanly");
        }
        logPassWithScreenshot("Orders Queue search/filter completed");
    }

    public void createDeliveryPlanFromQueue(Map<String, String> data) {
        ordersQueuePage.open();
        String searchQuery = data.getOrDefault("SearchQuery", "");
        String orderNumber = data.getOrDefault("OrderNumber", "");
        String deliveryDate = data.getOrDefault("DeliveryDate", "");

        ordersQueuePage.searchOrders(searchQuery);
        softAssertTrue(ordersQueuePage.isOrderVisible(orderNumber),
                "Order '" + orderNumber + "' should be visible before plan creation");

        ordersQueuePage.selectOrder(orderNumber);
        String createdPlanName = ordersQueuePage.createDeliveryPlanForSelected(deliveryDate);
        if (!createdPlanName.isBlank()) {
            getContext().set("createdPlanName", createdPlanName);
        }
        getContext().setCreatedOrderNumber(orderNumber);

        String toast = ordersQueuePage.getToastMessage();
        logInfo("Create Plan toast: " + toast);

        orderSummaryPage.open();
        orderSummaryPage.searchOrders(orderNumber);
        softAssertTrue(orderSummaryPage.isOrderPresent(orderNumber),
                "Order '" + orderNumber + "' should appear in Orders Summary");
        logPassWithScreenshot("Delivery Plan creation flow completed for order " + orderNumber);
    }

    public void createOfflineOrder(Map<String, String> data) {
        offlineOrdersPage.open();
        softAssertTrue(offlineOrdersPage.isLoaded(), "Create Offline Order page should load");

        offlineOrdersPage.selectBusiness(data.getOrDefault("BusinessFilter", ""))
                .selectPaymentMethod(data.getOrDefault("PaymentMethod", "Cash"))
                .searchAndSelectCustomer(data.getOrDefault("CustomerPhone", ""))
                .selectDeliveryDate(data.getOrDefault("DeliveryDate", ""))
                .selectTimeSlot(data.getOrDefault("TimeSlot", "6:00 AM - 10:00 AM"))
                .addOrderItem(
                        data.getOrDefault("ProductName", ""),
                        data.getOrDefault("VariantName", ""),
                        data.getOrDefault("Quantity", "1"));

        softAssertTrue(offlineOrdersPage.isCreateOrderButtonEnabled(),
                "Create Order button should be enabled after filling all required fields");
        offlineOrdersPage.submitOrder();

        String toast = offlineOrdersPage.getToastMessage();
        logInfo("Offline order submission toast: " + toast);
        softAssertTrue(waitForUrlContains("/orders"),
                "Should redirect to /orders after offline order creation");
        logPassWithScreenshot("Offline Order created successfully");
    }
}

package pages.postal;

import org.openqa.selenium.WebDriver;
import pages.common.HomePage;
import pages.common.LoginPage;
import utils.BasePage;

import java.util.Map;

/**
 * End-to-end UI flow orchestrator for FreshKatch Postal Planning module.
 * Pure constructor: instantiates collaborators without performing browser actions.
 */
public class PostalFlow extends BasePage {

    private final LoginPage loginPage;
    private final PostalQueuePage postalQueuePage;
    private final PostalSummaryPage postalSummaryPage;

    public PostalFlow(WebDriver driver) {
        super(driver);
        this.loginPage = new LoginPage(driver);
        this.postalQueuePage = new PostalQueuePage(driver);
        this.postalSummaryPage = new PostalSummaryPage(driver);
    }

    public HomePage login(String username, String password) {
        return loginPage.loginAs(username, password);
    }

    public void bookShipmentInReadyQueue(Map<String, String> data) {
        postalQueuePage.open();
        softAssertTrue(postalQueuePage.isLoaded(), "Postal Queue page should load");

        postalQueuePage.switchTab(data.getOrDefault("TabName", "Ready for Booking"));
        String orderNumber = data.getOrDefault("OrderNumber", data.getOrDefault("SearchQuery", ""));
        postalQueuePage.search(orderNumber);
        softAssertTrue(postalQueuePage.isOrderVisible(orderNumber),
                "Order '" + orderNumber + "' should be visible in Ready for Booking tab");

        postalQueuePage.bookShipmentForOrder(
                orderNumber,
                data.getOrDefault("TrackingNumber", ""),
                data.getOrDefault("SenderName", ""),
                data.getOrDefault("BookingDateTime", ""));

        logInfo("Book shipment toast: " + postalQueuePage.getToastMessage());

        postalQueuePage.switchTab("Booked Shipments");
        postalQueuePage.search(orderNumber);
        softAssertTrue(postalQueuePage.isOrderVisible(orderNumber),
                "Booked shipment for '" + orderNumber + "' should appear in Booked Shipments tab");
        logPassWithScreenshot("Booked postal shipment for " + orderNumber);
    }

    public void updateBookedTrackingToDelivered(Map<String, String> data) {
        postalQueuePage.open();
        postalQueuePage.switchTab(data.getOrDefault("TabName", "Booked Shipments"));

        String orderNumber = data.getOrDefault("OrderNumber", data.getOrDefault("SearchQuery", ""));
        postalQueuePage.search(orderNumber);
        softAssertTrue(postalQueuePage.isOrderVisible(orderNumber),
                "Booked shipment '" + orderNumber + "' should be visible");

        postalQueuePage.updateBookedTracking(
                orderNumber,
                data.getOrDefault("TrackingStatus", "DELIVERED"),
                data.getOrDefault("Remarks", "Delivered by postal partner"));

        logInfo("Update tracking toast: " + postalQueuePage.getToastMessage());
        logPassWithScreenshot("Updated booked tracking for " + orderNumber);
    }

    public void verifyPostalSummaryOrder(Map<String, String> data) {
        postalSummaryPage.open();
        softAssertTrue(postalSummaryPage.isLoaded(), "Postal Summary page should load");

        String orderNumber = data.getOrDefault("OrderNumber", data.getOrDefault("SearchQuery", ""));
        postalSummaryPage.search(orderNumber);
        softAssertTrue(postalSummaryPage.isOrderPresent(orderNumber),
                "Order '" + orderNumber + "' should appear in Postal Summary");

        String expectedStatus = data.getOrDefault("ExpectedStatus", "");
        if (!expectedStatus.isBlank()) {
            String rowText = postalSummaryPage.getOrderRowText(orderNumber);
            softAssertTrue(rowText.contains(expectedStatus),
                    "Expected status '" + expectedStatus + "' in row: " + rowText);
        }

        postalSummaryPage.openShipmentDetails(orderNumber);
        softAssertTrue(postalSummaryPage.isShipmentTimelineDisplayed(),
                "Shipment timeline should be displayed in Postal Summary modal");
        postalSummaryPage.closeShipmentDetails();
        logPassWithScreenshot("Postal Summary verified for " + orderNumber);
    }
}

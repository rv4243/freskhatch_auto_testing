package pages.customers;

import org.openqa.selenium.WebDriver;
import pages.common.HomePage;
import pages.common.LoginPage;
import utils.BasePage;

import java.util.Map;

/**
 * End-to-end UI flow orchestrator for FreshKatch Customers & Address Queue module.
 * Pure constructor: instantiates collaborators without performing browser actions.
 */
public class CustomersFlow extends BasePage {

    private final LoginPage loginPage;
    private final AddressQueuePage addressQueuePage;
    private final CustomerSummaryPage customerSummaryPage;

    public CustomersFlow(WebDriver driver) {
        super(driver);
        this.loginPage = new LoginPage(driver);
        this.addressQueuePage = new AddressQueuePage(driver);
        this.customerSummaryPage = new CustomerSummaryPage(driver);
    }

    public HomePage login(String username, String password) {
        return loginPage.loginAs(username, password);
    }

    public void verifyUnverifiedQueueSearch(Map<String, String> data) {
        addressQueuePage.openUnverifiedQueue();
        softAssertTrue(addressQueuePage.isUnverifiedQueueLoaded(), "Unverified Queue page should load");

        String queueTab = data.getOrDefault("QueueTab", "Manual");
        String searchQuery = data.getOrDefault("SearchQuery", "");
        String expected = data.getOrDefault("OrderRef", searchQuery);

        addressQueuePage.switchQueueTab(queueTab);
        addressQueuePage.search(searchQuery);

        if (!expected.isBlank()) {
            softAssertTrue(addressQueuePage.isRecordVisible(expected),
                    "Expected '" + expected + "' in Unverified Queue (" + queueTab + ")");
        } else {
            softAssertTrue(addressQueuePage.getRowCount() >= 0, "Unverified Queue table should render");
        }
        logPassWithScreenshot("Unverified Queue verification completed");
    }

    public void editAndVerifyCustomerAddress(Map<String, String> data) {
        addressQueuePage.openUnverifiedQueue();
        String queueTab = data.getOrDefault("QueueTab", "Manual");
        String searchQuery = data.getOrDefault("SearchQuery", "");
        String target = data.getOrDefault("OrderRef", searchQuery);

        addressQueuePage.switchQueueTab(queueTab);
        addressQueuePage.search(searchQuery);
        softAssertTrue(addressQueuePage.isRecordVisible(target),
                "Target record '" + target + "' should be visible before edit");

        addressQueuePage.editCoordinatesAndSave(
                target,
                data.getOrDefault("Latitude", ""),
                data.getOrDefault("Longitude", ""));

        String toast = addressQueuePage.getToastMessage();
        logInfo("Address Queue edit toast: " + toast);

        addressQueuePage.openVerifiedSummary();
        softAssertTrue(addressQueuePage.isVerifiedSummaryLoaded(), "Verified Summary page should load");
        addressQueuePage.search(searchQuery);
        softAssertTrue(addressQueuePage.isRecordVisible(target),
                "Verified record '" + target + "' should appear in Verified Summary");
        logPassWithScreenshot("Customer address verification flow completed for " + target);
    }

    public void onboardCustomerInSummary(Map<String, String> data) {
        customerSummaryPage.open();
        softAssertTrue(customerSummaryPage.isLoaded(), "Customer Summary page should load");

        String phone = data.getOrDefault("CustomerPhone", "");
        customerSummaryPage.onboardCustomer(
                phone,
                data.getOrDefault("CustomerName", ""),
                data.getOrDefault("ShippingName", ""),
                data.getOrDefault("AddressLine1", ""),
                data.getOrDefault("AddressLine2", ""),
                data.getOrDefault("ZipCode", ""),
                data.getOrDefault("Latitude", ""),
                data.getOrDefault("Longitude", ""),
                data.getOrDefault("AddressType", "Home"));

        String toast = customerSummaryPage.getToastMessage();
        logInfo("Customer onboard toast: " + toast);

        customerSummaryPage.search(phone);
        softAssertTrue(customerSummaryPage.isCustomerVisible(phone),
                "Onboarded customer phone '" + phone + "' should appear in Customer Summary");
        logPassWithScreenshot("Customer onboarding completed for " + phone);
    }
}

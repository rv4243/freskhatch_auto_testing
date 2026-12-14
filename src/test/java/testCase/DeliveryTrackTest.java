package testCase;

import org.testng.annotations.Test;
import pages.deliverytrack.DeliveryTrackFlow;
import utils.DataProviderUtils;
import utils.ReportManager;
import utils.TestContext;

import java.util.Map;

/**
 * TestNG orchestrator for Delivery Track PWA automation scenarios.
 * Consumes merged {@code TestCase} + {@code DeliveryTrack} Excel rows via {@link DataProviderUtils#dataForTest}.
 */
public class DeliveryTrackTest extends Base {

    @Test(dataProvider = "dataForTest", dataProviderClass = DataProviderUtils.class)
    public void executeDeliveryTrackTest(Map<String, String> testData) {
        String testCaseId = testData.getOrDefault("TestCaseID", "");
        String scenarioType = testData.getOrDefault("ScenarioType", "").trim().toUpperCase();
        String deliveryToken = testData.getOrDefault("DeliveryToken", "").trim();
        String driverName = testData.getOrDefault("DriverName", "").trim();
        String mobileNumber = testData.getOrDefault("MobileNumber", "").trim();
        String pin = testData.getOrDefault("Pin", "").trim();
        String expectedValidationError = testData.getOrDefault("ExpectedValidationError", "").trim();
        String errorCode = testData.getOrDefault("ErrorCode", "").trim();
        int stopIndex = parseStopIndex(testData.getOrDefault("StopIndex", "1"));
        String addressAction = testData.getOrDefault("AddressVerificationAction", "YES").trim();
        String remarks = testData.getOrDefault("Remarks", "").trim();
        boolean simulateOffline = "Y".equalsIgnoreCase(testData.getOrDefault("SimulateOffline", "N").trim());

        ReportManager.logInfo("Executing DeliveryTrack scenario [" + testCaseId + "]: " + scenarioType);
        DeliveryTrackFlow flow = new DeliveryTrackFlow(getDriver());

        switch (scenarioType) {
            case "WELCOME_LOGIN" -> flow.verifyWelcomeValidationAndLogin(
                    driverName, mobileNumber, pin, expectedValidationError);
            case "TOKEN_LOGIN" -> flow.verifyTokenLoginFlow(
                    deliveryToken, driverName, mobileNumber, pin, expectedValidationError);
            case "ERROR_LINK" -> flow.verifyErrorLinkState(deliveryToken, errorCode);
            case "MAP_STOPS" -> flow.verifyMapStopsAndSequentialGuard(
                    deliveryToken, driverName, mobileNumber, pin, stopIndex);
            case "MARK_DELIVERED" -> flow.completeDeliveryWithAddressVerification(
                    deliveryToken, driverName, mobileNumber, pin, stopIndex, addressAction, remarks);
            case "OFFLINE_OUTBOX" -> flow.verifyOfflineOutboxBanner(
                    deliveryToken, driverName, mobileNumber, pin, simulateOffline);
            default -> throw new IllegalArgumentException(
                    "Unsupported DeliveryTrack ScenarioType '" + scenarioType + "' for " + testCaseId);
        }

        TestContext.assertAll();
    }

    private int parseStopIndex(String raw) {
        if (raw == null || raw.isBlank()) {
            return 1;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}

package testCase;

import config.FrameworkConstants;
import org.testng.annotations.Test;
import pages.postal.PostalFlow;
import utils.DataProviderUtils;
import utils.PropertyUtils;
import utils.TestContext;

import java.util.Map;

/**
 * TestNG orchestrator for FreshKatch Postal Planning UI scenarios.
 */
public class PostalTest extends Base {

    @Test(dataProvider = "dataForTest", dataProviderClass = DataProviderUtils.class)
    public void runPostalScenario(Map<String, String> data) {
        String testCaseId = data.getOrDefault(FrameworkConstants.COL_TEST_CASE_ID, "");
        String rawUser = data.getOrDefault("Username", "");
        String rawPass = data.getOrDefault("Password", "");
        String username = rawUser.isBlank() ? PropertyUtils.get("auth.username", "admin@freshkatch.com") : rawUser;
        String password = rawPass.isBlank() ? PropertyUtils.get("auth.password", "Admin@123") : rawPass;
        String actionType = data.getOrDefault("ActionType", "").trim().toUpperCase();

        PostalFlow postalFlow = new PostalFlow(getDriver());
        postalFlow.login(username, password);

        if ("UPDATE_TRACKING".equals(actionType) || "TC_POST_002".equalsIgnoreCase(testCaseId)) {
            postalFlow.updateBookedTrackingToDelivered(data);
        } else if ("VERIFY_SUMMARY".equals(actionType) || "TC_POST_003".equalsIgnoreCase(testCaseId)) {
            postalFlow.verifyPostalSummaryOrder(data);
        } else {
            postalFlow.bookShipmentInReadyQueue(data);
        }

        TestContext.assertAll();
    }
}

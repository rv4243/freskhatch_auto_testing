package testCase;

import config.FrameworkConstants;
import org.testng.annotations.Test;
import pages.customers.CustomersFlow;
import utils.DataProviderUtils;
import utils.PropertyUtils;
import utils.TestContext;

import java.util.Map;

/**
 * TestNG orchestrator for FreshKatch Customers &amp; Address Queue UI scenarios.
 */
public class CustomersTest extends Base {

    @Test(dataProvider = "dataForTest", dataProviderClass = DataProviderUtils.class)
    public void runCustomerScenario(Map<String, String> data) {
        String testCaseId = data.getOrDefault(FrameworkConstants.COL_TEST_CASE_ID, "");
        String rawUser = data.getOrDefault("Username", "");
        String rawPass = data.getOrDefault("Password", "");
        String username = rawUser.isBlank() ? PropertyUtils.get("auth.username", "admin@freshkatch.com") : rawUser;
        String password = rawPass.isBlank() ? PropertyUtils.get("auth.password", "Admin@123") : rawPass;
        String actionType = data.getOrDefault("ActionType", "").trim().toUpperCase();

        CustomersFlow customersFlow = new CustomersFlow(getDriver());
        customersFlow.login(username, password);

        if ("EDIT_VERIFY".equals(actionType) || "TC_CUST_002".equalsIgnoreCase(testCaseId)) {
            customersFlow.editAndVerifyCustomerAddress(data);
        } else if ("ONBOARD_CUSTOMER".equals(actionType) || "TC_CUST_003".equalsIgnoreCase(testCaseId)) {
            customersFlow.onboardCustomerInSummary(data);
        } else {
            customersFlow.verifyUnverifiedQueueSearch(data);
        }

        TestContext.assertAll();
    }
}

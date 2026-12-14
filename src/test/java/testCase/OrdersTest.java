package testCase;

import config.FrameworkConstants;
import org.testng.annotations.Test;
import pages.orders.OrdersFlow;
import utils.DataProviderUtils;
import utils.PropertyUtils;
import utils.TestContext;

import java.util.Map;

/**
 * TestNG orchestrator for FreshKatch Orders UI scenarios.
 */
public class OrdersTest extends Base {

    @Test(dataProvider = "dataForTest", dataProviderClass = DataProviderUtils.class)
    public void runOrderScenario(Map<String, String> data) {
        String testCaseId = data.getOrDefault(FrameworkConstants.COL_TEST_CASE_ID, "");
        String rawUser = data.getOrDefault("Username", "");
        String rawPass = data.getOrDefault("Password", "");
        String username = rawUser.isBlank() ? PropertyUtils.get("auth.username", "admin@freshkatch.com") : rawUser;
        String password = rawPass.isBlank() ? PropertyUtils.get("auth.password", "Admin@123") : rawPass;
        String actionType = data.getOrDefault("ActionType", "").trim().toUpperCase();

        OrdersFlow ordersFlow = new OrdersFlow(getDriver());
        ordersFlow.login(username, password);

        if ("CREATE_PLAN".equals(actionType) || "TC_ORD_002".equalsIgnoreCase(testCaseId)) {
            ordersFlow.createDeliveryPlanFromQueue(data);
        } else if ("OFFLINE_ORDER".equals(actionType) || "TC_ORD_003".equalsIgnoreCase(testCaseId)) {
            ordersFlow.createOfflineOrder(data);
        } else {
            ordersFlow.verifyOrdersQueueSearchAndFilter(data);
        }

        TestContext.assertAll();
    }
}

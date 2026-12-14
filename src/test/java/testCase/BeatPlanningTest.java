package testCase;

import config.FrameworkConstants;
import org.testng.annotations.Test;
import pages.beatplanning.BeatPlanningFlow;
import utils.DataProviderUtils;
import utils.PropertyUtils;
import utils.TestContext;

import java.util.Map;

/**
 * TestNG orchestrator for FreshKatch Beat Planning UI scenarios.
 */
public class BeatPlanningTest extends Base {

    @Test(dataProvider = "dataForTest", dataProviderClass = DataProviderUtils.class)
    public void runBeatPlanningScenario(Map<String, String> data) {
        String testCaseId = data.getOrDefault(FrameworkConstants.COL_TEST_CASE_ID, "");
        String rawUser = data.getOrDefault("Username", "");
        String rawPass = data.getOrDefault("Password", "");
        String username = rawUser.isBlank() ? PropertyUtils.get("auth.username", "admin@freshkatch.com") : rawUser;
        String password = rawPass.isBlank() ? PropertyUtils.get("auth.password", "Admin@123") : rawPass;
        String actionType = data.getOrDefault("ActionType", "").trim().toUpperCase();

        BeatPlanningFlow beatPlanningFlow = new BeatPlanningFlow(getDriver());
        beatPlanningFlow.login(username, password);

        if ("MOVE_TO_DELIVERY".equals(actionType) || "TC_BEAT_002".equalsIgnoreCase(testCaseId)) {
            beatPlanningFlow.movePlanToDelivery(data);
        } else if ("VERIFY_REPORT_SUMMARY".equals(actionType) || "TC_BEAT_003".equalsIgnoreCase(testCaseId)) {
            beatPlanningFlow.verifyBeatDeliveryReportAndSummary(data);
        } else {
            beatPlanningFlow.generateDraftBeatsInPlanningQueue(data);
        }

        TestContext.assertAll();
    }
}

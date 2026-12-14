package verifiers;

import org.openqa.selenium.WebDriver;
import org.testng.asserts.SoftAssert;
import pages.common.DataTableComponent;
import utils.ReportManager;
import utils.TestContext;

import java.util.List;

/**
 * Verifies batch / bulk updates across FreshKatch queues (multi-order plan creation,
 * bulk postal marking, and multi-row status verification).
 */
public class BulkUpdateVerifier {

    private final DataTableComponent dataTable;

    public BulkUpdateVerifier(WebDriver driver) {
        this.dataTable = new DataTableComponent(driver);
    }

    public void verifyAllKeysPresent(List<String> expectedKeys) {
        SoftAssert softAssert = TestContext.getSoftAssert();
        for (String key : expectedKeys) {
            if (key != null && !key.isBlank()) {
                softAssert.assertTrue(dataTable.hasRowContaining(key),
                        "Bulk update verification failed: missing key '" + key + "'");
            }
        }
        ReportManager.logInfo("Verified bulk presence for " + expectedKeys.size() + " item(s)");
    }

    public void verifyNonePresent(List<String> removedKeys) {
        SoftAssert softAssert = TestContext.getSoftAssert();
        for (String key : removedKeys) {
            if (key != null && !key.isBlank()) {
                softAssert.assertFalse(dataTable.hasRowContaining(key),
                        "Expected '" + key + "' to be removed after bulk action");
            }
        }
        ReportManager.logInfo("Verified bulk removal for " + removedKeys.size() + " item(s)");
    }
}

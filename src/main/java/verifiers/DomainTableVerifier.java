package verifiers;

import org.openqa.selenium.WebDriver;
import org.testng.asserts.SoftAssert;
import pages.common.DataTableComponent;
import utils.ReportManager;
import utils.TestContext;

import java.util.List;

/**
 * Verifies {@code DataTable.vue} headers, row presence, and domain column values.
 */
public class DomainTableVerifier {

    private final DataTableComponent dataTable;

    public DomainTableVerifier(WebDriver driver) {
        this.dataTable = new DataTableComponent(driver);
    }

    public void verifyHeadersPresent(List<String> expectedHeaders) {
        List<String> actualHeaders = dataTable.getColumnHeaders();
        SoftAssert softAssert = TestContext.getSoftAssert();
        for (String expected : expectedHeaders) {
            boolean found = actualHeaders.stream()
                    .anyMatch(h -> h.equalsIgnoreCase(expected) || h.contains(expected));
            softAssert.assertTrue(found, "Expected table header '" + expected + "' in " + actualHeaders);
        }
        ReportManager.logInfo("Verified table headers: " + expectedHeaders);
    }

    public void verifyRowContainsAll(String rowKey, List<String> expectedTokens) {
        SoftAssert softAssert = TestContext.getSoftAssert();
        boolean present = dataTable.hasRowContaining(rowKey);
        softAssert.assertTrue(present, "Expected row containing '" + rowKey + "'");
        if (!present) {
            return;
        }
        String rowText = dataTable.getRowText(rowKey);
        for (String token : expectedTokens) {
            if (token != null && !token.isBlank()) {
                softAssert.assertTrue(rowText.contains(token),
                        "Expected token '" + token + "' in row '" + rowKey + "' -> " + rowText);
            }
        }
    }

    public void verifyNonEmpty() {
        int count = dataTable.getRowCount();
        TestContext.getSoftAssert().assertTrue(count > 0, "Expected non-empty DataTable, found " + count);
    }
}

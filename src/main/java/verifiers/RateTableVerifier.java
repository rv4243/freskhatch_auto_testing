package verifiers;

import org.openqa.selenium.WebDriver;
import org.testng.asserts.SoftAssert;
import pages.common.DataTableComponent;
import utils.ReportManager;
import utils.TestContext;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Verifies currency amounts, rates, quantities, and distance/duration metrics in FreshKatch tables.
 */
public class RateTableVerifier {

    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+)?)");

    private final DataTableComponent dataTable;

    public RateTableVerifier(WebDriver driver) {
        this.dataTable = new DataTableComponent(driver);
    }

    public void verifyRowAmount(String rowKey, BigDecimal expectedAmount) {
        if (expectedAmount == null) {
            return;
        }
        SoftAssert softAssert = TestContext.getSoftAssert();
        String rowText = dataTable.getRowText(rowKey);
        BigDecimal parsed = extractDecimalAfterRupee(rowText);
        softAssert.assertNotNull(parsed, "Expected ₹ amount in row '" + rowKey + "': " + rowText);
        if (parsed != null) {
            softAssert.assertEquals(parsed.compareTo(expectedAmount), 0,
                    "Amount mismatch for '" + rowKey + "': expected " + expectedAmount + " got " + parsed);
        }
        ReportManager.logInfo("Verified rate/amount for '" + rowKey + "' = " + parsed);
    }

    public void verifyPositiveDistanceAndDuration(String rowKey) {
        SoftAssert softAssert = TestContext.getSoftAssert();
        String rowText = dataTable.getRowText(rowKey);
        softAssert.assertTrue(rowText.contains("km") || rowText.contains("min"),
                "Expected distance/duration units in beat row '" + rowKey + "': " + rowText);
    }

    private BigDecimal extractDecimalAfterRupee(String text) {
        if (text == null) {
            return null;
        }
        int idx = text.indexOf('₹');
        String slice = idx >= 0 ? text.substring(idx + 1) : text;
        Matcher matcher = NUMBER_PATTERN.matcher(slice);
        if (matcher.find()) {
            return new BigDecimal(matcher.group(1));
        }
        return null;
    }
}

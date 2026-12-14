package verifiers;

import utils.PdfUtils;
import utils.ReportManager;
import utils.TestContext;

import java.util.List;
import java.util.Map;

/**
 * Sidecar verifier delegating PDF text extraction, token checks, and baseline diffing to {@link PdfUtils}.
 */
public class PdfDiffSidecar {

    public String readPdfText(String pdfPath) {
        String text = PdfUtils.extractText(pdfPath);
        ReportManager.logInfo("Extracted " + text.length() + " chars from PDF: " + pdfPath);
        return text;
    }

    public List<String> verifyContainsTokens(String pdfPath, List<String> expectedTokens) {
        List<String> missing = PdfUtils.findMissingValues(pdfPath, expectedTokens);
        if (!missing.isEmpty()) {
            ReportManager.logWarning("Missing PDF tokens in " + pdfPath + ": " + missing);
        } else {
            ReportManager.logPass("All expected tokens found in PDF: " + pdfPath);
        }
        return missing;
    }

    public void assertReconciles(String pdfPath, Map<String, String> expectedKeyValues) {
        List<String> mismatches = PdfUtils.reconcile(pdfPath, expectedKeyValues);
        TestContext.getSoftAssert().assertTrue(mismatches.isEmpty(),
                "PDF reconciliation mismatches for " + pdfPath + ": " + mismatches);
    }

    public void assertMatchesBaseline(String baselinePdfPath, String actualPdfPath) {
        List<String> diffs = PdfUtils.comparePdfText(baselinePdfPath, actualPdfPath);
        TestContext.getSoftAssert().assertTrue(diffs.isEmpty(),
                "PDF diff detected between " + baselinePdfPath + " and " + actualPdfPath + ": " + diffs);
    }
}

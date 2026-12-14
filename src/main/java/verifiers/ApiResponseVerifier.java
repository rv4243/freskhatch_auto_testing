package verifiers;

import io.restassured.response.Response;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import utils.ReportManager;
import utils.TestContext;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

/**
 * Verifier for FreshKatch REST API responses: HTTP status codes,
 * {@code CommonUtil.pageSuccess} pagination envelopes, {@code CommonUtil.success} envelopes,
 * {@code GlobalExceptionHandler} / {@code DeliveryErrorCode} payloads, JSON field assertions,
 * and Excel/PDF/ZIP binary downloads.
 */
public class ApiResponseVerifier {

    public ApiResponseVerifier() {
    }

    public void verifyStatusCode(Response response, int expectedStatus) {
        Assert.assertNotNull(response, "API Response should not be null");
        int actual = response.getStatusCode();
        if (actual != expectedStatus) {
            ReportManager.logFail("Expected HTTP " + expectedStatus + " but received " + actual
                    + " | Body: " + safeBodySnippet(response));
        } else {
            ReportManager.logPass("Verified HTTP status " + actual);
        }
        Assert.assertEquals(actual, expectedStatus, "HTTP status mismatch");
    }

    public void verifyStatusCodeIn(Response response, int... expectedStatuses) {
        Assert.assertNotNull(response, "API Response should not be null");
        int actual = response.getStatusCode();
        for (int expected : expectedStatuses) {
            if (actual == expected) {
                ReportManager.logPass("Verified HTTP status " + actual);
                return;
            }
        }
        String msg = "Unexpected HTTP status " + actual + " | Body: " + safeBodySnippet(response);
        ReportManager.logFail(msg);
        Assert.fail(msg);
    }

    /**
     * Verifies the {@code CommonUtil.pageSuccess(Page)} contract:
     * {@code { pageSize, totalPages, totalItems, page, data }}.
     */
    public void verifyPageSuccessEnvelope(Response response) {
        verifyStatusCode(response, 200);
        Map<String, Object> body = response.jsonPath().getMap("$");
        SoftAssert softAssert = TestContext.getSoftAssert();

        softAssert.assertTrue(body.containsKey("pageSize"), "Missing 'pageSize' in paginated envelope");
        softAssert.assertTrue(body.containsKey("totalPages"), "Missing 'totalPages' in paginated envelope");
        softAssert.assertTrue(body.containsKey("totalItems"), "Missing 'totalItems' in paginated envelope");
        softAssert.assertTrue(body.containsKey("page"), "Missing 'page' in paginated envelope");
        softAssert.assertTrue(body.containsKey("data"), "Missing 'data' in paginated envelope");
        softAssert.assertFalse(body.containsKey("success"),
                "pageSuccess envelope should not contain 'success' boolean");

        Object dataObj = body.get("data");
        softAssert.assertTrue(dataObj instanceof List<?>, "'data' in pageSuccess envelope must be a List");

        int pageSize = response.jsonPath().getInt("pageSize");
        int totalItems = response.jsonPath().getInt("totalItems");
        int page = response.jsonPath().getInt("page");
        softAssert.assertTrue(pageSize >= 0, "pageSize must be >= 0");
        softAssert.assertTrue(totalItems >= 0, "totalItems must be >= 0");
        softAssert.assertTrue(page >= 0, "page must be >= 0");

        ReportManager.logPass("Verified CommonUtil.pageSuccess envelope (page=" + page
                + ", pageSize=" + pageSize + ", totalItems=" + totalItems + ")");
    }

    /**
     * Verifies the {@code CommonUtil.success(message, data)} contract:
     * {@code { status: "success", message, data }}.
     */
    public void verifyCommonSuccessEnvelope(Response response, int expectedStatus) {
        verifyStatusCode(response, expectedStatus);
        SoftAssert softAssert = TestContext.getSoftAssert();
        String status = response.jsonPath().getString("status");
        softAssert.assertEquals(status, "success", "Expected status='success' in CommonUtil.success envelope");
        softAssert.assertNotNull(response.jsonPath().get("data"), "Expected 'data' in CommonUtil.success envelope");
        ReportManager.logPass("Verified CommonUtil.success envelope");
    }

    /**
     * Verifies ad-hoc controller response maps returning {@code { "success": true, ... }}.
     */
    public void verifyActionSuccessFlag(Response response, int expectedStatus) {
        verifyStatusCode(response, expectedStatus);
        Boolean success = response.jsonPath().getBoolean("success");
        TestContext.getSoftAssert().assertEquals(success, Boolean.TRUE, "Expected success=true in response");
        ReportManager.logPass("Verified success=true action response");
    }

    public void verifyDeliveryErrorCode(Response response, int expectedHttpStatus, String expectedCode) {
        verifyStatusCode(response, expectedHttpStatus);
        if (expectedCode != null && !expectedCode.isBlank()) {
            String actualCode = response.jsonPath().getString("code");
            TestContext.getSoftAssert().assertEquals(actualCode, expectedCode, "DeliveryErrorCode mismatch");
        }
        ReportManager.logPass("Verified DeliveryException response status=" + expectedHttpStatus);
    }

    public void verifyJsonFieldPresent(Response response, String jsonPath) {
        Object val = response.jsonPath().get(jsonPath);
        TestContext.getSoftAssert().assertNotNull(val, "Expected JSON field '" + jsonPath + "' to be non-null");
        if (val != null) {
            ReportManager.logPass("Verified JSON field '" + jsonPath + "' is present");
        }
    }

    public void verifyJsonFieldEquals(Response response, String jsonPath, Object expectedValue) {
        Object actual = response.jsonPath().get(jsonPath);
        TestContext.getSoftAssert().assertEquals(
                String.valueOf(actual),
                String.valueOf(expectedValue),
                "Mismatch at JSON path '" + jsonPath + "'");
        ReportManager.logPass("Verified JSON field '" + jsonPath + "' equals '" + expectedValue + "'");
    }

    public void verifyJsonListNotEmpty(Response response, String jsonPath) {
        List<?> list = response.jsonPath().getList(jsonPath);
        TestContext.getSoftAssert().assertTrue(list != null && !list.isEmpty(),
                "Expected non-empty list at '" + jsonPath + "'");
        ReportManager.logPass("Verified non-empty JSON list at '" + jsonPath + "'");
    }

    /**
     * Verifies procurement Excel / workbook binary blob responses using Apache POI.
     */
    public void verifyExcelBlobResponse(Response response, String expectedFilenameFragment) {
        verifyStatusCode(response, 200);
        SoftAssert softAssert = TestContext.getSoftAssert();

        String contentDisposition = response.getHeader("Content-Disposition");
        softAssert.assertNotNull(contentDisposition, "Missing Content-Disposition header on Excel response");
        if (contentDisposition != null && expectedFilenameFragment != null && !expectedFilenameFragment.isBlank()) {
            softAssert.assertTrue(contentDisposition.contains(expectedFilenameFragment),
                    "Content-Disposition '" + contentDisposition + "' missing '" + expectedFilenameFragment + "'");
        }

        byte[] bytes = response.asByteArray();
        Assert.assertTrue(bytes != null && bytes.length > 0, "Excel response body bytes must not be empty");

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
            int sheetCount = workbook.getNumberOfSheets();
            softAssert.assertTrue(sheetCount > 0, "Downloaded Excel workbook should contain at least 1 sheet");
            Sheet firstSheet = workbook.getSheetAt(0);
            softAssert.assertNotNull(firstSheet, "First sheet in downloaded Excel must not be null");
            ReportManager.logPass("Verified Excel blob response (" + bytes.length + " bytes, sheets=" + sheetCount + ")");
        } catch (Exception e) {
            Assert.fail("Downloaded bytes are not a valid Excel workbook: " + e.getMessage(), e);
        }
    }

    public void verifyBinaryDownloadResponse(Response response) {
        verifyStatusCode(response, 200);
        byte[] bytes = response.asByteArray();
        Assert.assertTrue(bytes != null && bytes.length > 0, "Binary download bytes must not be empty");
        ReportManager.logPass("Verified binary download response (" + bytes.length + " bytes)");
    }

    private String safeBodySnippet(Response response) {
        String body = response.asString();
        if (body == null) {
            return "";
        }
        return body.length() > 300 ? body.substring(0, 300) + "..." : body;
    }
}

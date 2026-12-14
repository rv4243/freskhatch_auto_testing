package testCase;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.api.AddressQueueApiFlow;
import pages.api.AuthApiFlow;
import pages.api.BeatPlanApiFlow;
import pages.api.DeliveryApiFlow;
import pages.api.OrdersApiFlow;
import pages.api.PostalApiFlow;
import pages.api.ReportApiFlow;
import pages.api.WebhookApiFlow;
import utils.DataProviderUtils;
import utils.PropertyUtils;
import utils.ReportManager;
import utils.TestContext;
import verifiers.ApiResponseVerifier;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Data-driven Rest-Assured API test orchestrator for FreshKatch backend endpoints.
 * Runs in API-only mode without launching a WebDriver browser.
 */
public class FreshkatchApiTest extends Base {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected boolean isDriverRequired() {
        return false;
    }

    @Test(dataProvider = "dataForTest", dataProviderClass = DataProviderUtils.class)
    public void executeApiTest(Map<String, String> data) {
        String testCaseId = val(data, "TestCaseID");
        String domain = val(data, "EndpointDomain").toUpperCase();
        String operation = val(data, "Operation").toUpperCase();
        ReportManager.logInfo("Executing API test [" + testCaseId + "] domain=" + domain + ", operation=" + operation);

        prepareAuthContext(data);

        ApiResponseVerifier verifier = new ApiResponseVerifier();
        switch (domain) {
            case "AUTH" -> runAuthOperation(data, operation, verifier);
            case "ORDERS" -> runOrdersOperation(data, operation, verifier);
            case "ADDRESS_QUEUE" -> runAddressQueueOperation(data, operation, verifier);
            case "BEAT_PLAN" -> runBeatPlanOperation(data, operation, verifier);
            case "POSTAL" -> runPostalOperation(data, operation, verifier);
            case "DELIVERY" -> runDeliveryOperation(data, operation, verifier);
            case "REPORT" -> runReportOperation(data, operation, verifier);
            case "WEBHOOK" -> runWebhookOperation(data, operation, verifier);
            default -> Assert.fail("Unsupported EndpointDomain '" + domain + "' for " + testCaseId);
        }

        TestContext.assertAll();
    }

    private void prepareAuthContext(Map<String, String> data) {
        String authMode = valOrDefault(data, "AuthMode", "BEARER").toUpperCase();
        TestContext ctx = getTestContext();

        String explicitTenant = val(data, "TenantId");
        if (!explicitTenant.isBlank()) {
            ctx.setTenantId(explicitTenant);
        }

        if ("API_KEY".equals(authMode)) {
            String apiKey = valOrDefault(data, "ApiKey", PropertyUtils.get("delivery.api.key", ""));
            ctx.set("deliveryApiKey", apiKey);
            return;
        }

        if ("BEARER".equals(authMode) && (ctx.getAuthToken() == null || ctx.getAuthToken().isBlank())) {
            String username = valOrDefault(data, "Username", PropertyUtils.get("auth.username", ""));
            String password = valOrDefault(data, "Password", PropertyUtils.get("auth.password", ""));
            AuthApiFlow authFlow = new AuthApiFlow();
            Response loginResp = authFlow.loginAndStoreContext(username, password);
            Assert.assertEquals(loginResp.getStatusCode(), 200,
                    "Pre-test Bearer login failed for user '" + username + "'");
        }
    }

    private void runAuthOperation(Map<String, String> data, String operation, ApiResponseVerifier verifier) {
        AuthApiFlow flow = new AuthApiFlow();
        String username = valOrDefault(data, "Username", PropertyUtils.get("auth.username", ""));
        String password = valOrDefault(data, "Password", PropertyUtils.get("auth.password", ""));
        int expectedStatus = intVal(data, "ExpectedStatus", 200);

        switch (operation) {
            case "LOGIN_AND_REFRESH" -> {
                Response loginResp = flow.loginAndStoreContext(username, password);
                verifier.verifyStatusCode(loginResp, expectedStatus);
                if (expectedStatus == 200) {
                    verifier.verifyJsonFieldPresent(loginResp, "token");
                    verifier.verifyJsonFieldPresent(loginResp, "tenantId");
                    Response refreshResp = flow.createToken();
                    verifier.verifyStatusCode(refreshResp, 200);
                    verifier.verifyJsonFieldPresent(refreshResp, "token");
                }
            }
            case "GET_USERS" -> {
                Response usersResp = flow.getAllUsers(
                        intVal(data, "Page", 0),
                        intVal(data, "Size", 10),
                        valOrDefault(data, "SortBy", "createdOn"),
                        valOrDefault(data, "OrderBy", "desc"),
                        valOrDefault(data, "StatusFilter", "LIMITED"),
                        val(data, "SearchQuery"));
                verifier.verifyPageSuccessEnvelope(usersResp);
            }
            default -> {
                Response loginResp = flow.login(username, password);
                verifier.verifyStatusCode(loginResp, expectedStatus);
            }
        }
    }

    private void runOrdersOperation(Map<String, String> data, String operation, ApiResponseVerifier verifier) {
        OrdersApiFlow flow = new OrdersApiFlow();
        int page = intVal(data, "Page", 0);
        int size = intVal(data, "Size", 10);
        String sortBy = valOrDefault(data, "SortBy", "createdOn");
        String orderBy = valOrDefault(data, "OrderBy", "desc");
        String query = val(data, "SearchQuery");
        String status = val(data, "StatusFilter");
        String deliveryDate = val(data, "DeliveryDate");
        String business = val(data, "BusinessId");

        switch (operation) {
            case "GET_ORDERS_AND_AVAILABLE" -> {
                Response gridResp = flow.getOrdersGrid(page, size, sortBy, orderBy, query, status, deliveryDate, business);
                verifier.verifyPageSuccessEnvelope(gridResp);

                Response availableResp = flow.getAvailableOrders(page, size, sortBy, orderBy, query, deliveryDate, business, false);
                verifier.verifyPageSuccessEnvelope(availableResp);

                String orderId = val(data, "OrderId");
                if (orderId.isBlank()) {
                    List<String> ids = availableResp.jsonPath().getList("data.id");
                    if (ids != null && !ids.isEmpty()) {
                        orderId = ids.get(0);
                    }
                }
                if (!orderId.isBlank()) {
                    Response itemsResp = flow.getAvailableOrderItems(orderId);
                    verifier.verifyStatusCode(itemsResp, 200);
                    verifier.verifyJsonFieldPresent(itemsResp, "orderStatus");
                }
            }
            case "PLAN_LIFECYCLE" -> {
                String planName = valOrDefault(data, "PlanName", "API Plan : " + deliveryDate);
                List<String> orderIds = csvList(val(data, "OrderId"));
                if (!orderIds.isEmpty()) {
                    Response createResp = flow.createDeliveryPlan(planName, deliveryDate, orderIds);
                    verifier.verifyStatusCodeIn(createResp, 200, 201);
                    List<String> createdPlanIds = createResp.jsonPath().getList("id");
                    if (createdPlanIds != null && !createdPlanIds.isEmpty()) {
                        String createdPlanId = createdPlanIds.get(0);
                        getTestContext().setCreatedPlanId(createdPlanId);
                        Response planDetail = flow.getOrderPlanById(createdPlanId, false);
                        verifier.verifyStatusCode(planDetail, 200);
                        Response cancelResp = flow.cancelPlan(createdPlanId);
                        verifier.verifyActionSuccessFlag(cancelResp, 200);
                    }
                } else {
                    Response draftsResp = flow.getDraftPlans();
                    verifier.verifyStatusCode(draftsResp, intVal(data, "ExpectedStatus", 200));
                }
            }
            case "GET_ORDER_PLANS" -> {
                Response plansResp = flow.getOrderDeliveryPlan(page, size, sortBy, orderBy, query, status, deliveryDate);
                verifier.verifyPageSuccessEnvelope(plansResp);
            }
            default -> {
                Response openResp = flow.getOpenOrders(page, size, "orderDate", orderBy, query, deliveryDate, business);
                verifier.verifyPageSuccessEnvelope(openResp);
            }
        }
    }

    private void runAddressQueueOperation(Map<String, String> data, String operation, ApiResponseVerifier verifier) {
        AddressQueueApiFlow flow = new AddressQueueApiFlow();
        int page = intVal(data, "Page", 0);
        int size = intVal(data, "Size", 10);
        String sortBy = valOrDefault(data, "SortBy", "createdOn");
        String orderBy = valOrDefault(data, "OrderBy", "desc");
        String query = val(data, "SearchQuery");
        String status = valOrDefault(data, "StatusFilter", "manual");
        String business = val(data, "BusinessId");

        switch (operation) {
            case "GET_PWA_CORRECTIONS" -> {
                Response pwaResp = flow.listPwaCorrections(page, size);
                verifier.verifyPageSuccessEnvelope(pwaResp);
            }
            default -> {
                Response queueResp = flow.getAddressQueues(page, size, sortBy, orderBy, query);
                verifier.verifyPageSuccessEnvelope(queueResp);

                Response viewResp = flow.getAddressQueueView(page, size, sortBy, orderBy, query, status, business);
                verifier.verifyPageSuccessEnvelope(viewResp);
            }
        }
    }

    private void runBeatPlanOperation(Map<String, String> data, String operation, ApiResponseVerifier verifier) {
        BeatPlanApiFlow flow = new BeatPlanApiFlow();
        int page = intVal(data, "Page", 0);
        int size = intVal(data, "Size", 10);
        String sortBy = valOrDefault(data, "SortBy", "createdOn");
        String orderBy = valOrDefault(data, "OrderBy", "desc");
        String query = val(data, "SearchQuery");
        String status = val(data, "StatusFilter");
        String date = val(data, "DeliveryDate");
        String city = val(data, "City");

        switch (operation) {
            case "GET_BEATS_BY_DATE_CITY" -> {
                Response beatsResp = flow.getBeats(date, city);
                verifier.verifyStatusCode(beatsResp, intVal(data, "ExpectedStatus", 200));
                verifier.verifyJsonFieldPresent(beatsResp, "beats");
            }
            case "DOWNLOAD_BEAT_PLAN" -> {
                String planId = val(data, "PlanId");
                Response downloadResp = flow.downloadBeatPlanByPlan(planId, city, val(data, "HubId"), "PDF");
                verifier.verifyBinaryDownloadResponse(downloadResp);
            }
            default -> {
                Response beatPlanView = flow.getBeatPlanView(page, size, sortBy, orderBy, query, status);
                verifier.verifyPageSuccessEnvelope(beatPlanView);
                if (!date.isBlank() && !city.isBlank()) {
                    Response beatsResp = flow.getBeats(date, city);
                    verifier.verifyStatusCode(beatsResp, intVal(data, "ExpectedStatus", 200));
                }
            }
        }
    }

    private void runPostalOperation(Map<String, String> data, String operation, ApiResponseVerifier verifier) {
        PostalApiFlow flow = new PostalApiFlow();
        int page = intVal(data, "Page", 0);
        int size = intVal(data, "Size", 10);
        String sortBy = valOrDefault(data, "SortBy", "createdOn");
        String orderBy = valOrDefault(data, "OrderBy", "desc");
        String query = val(data, "SearchQuery");
        String deliveryDate = val(data, "DeliveryDate");
        String business = val(data, "BusinessId");
        String status = val(data, "StatusFilter");

        switch (operation) {
            case "GET_POSTAL_DETAILS" -> {
                String orderId = val(data, "OrderId");
                Response detailsResp = flow.getPostalOrderDetails(orderId);
                verifier.verifyStatusCode(detailsResp, intVal(data, "ExpectedStatus", 200));
            }
            default -> {
                Response readyResp = flow.getReadyForBooking(page, size, sortBy, orderBy, query, deliveryDate, business);
                verifier.verifyPageSuccessEnvelope(readyResp);

                Response bookedResp = flow.getBookedShipments(page, size, sortBy, orderBy, query, deliveryDate, business);
                verifier.verifyPageSuccessEnvelope(bookedResp);

                Response summaryResp = flow.getPostalSummary(page, size, sortBy, orderBy, query, business, deliveryDate, status);
                verifier.verifyPageSuccessEnvelope(summaryResp);
            }
        }
    }

    private void runDeliveryOperation(Map<String, String> data, String operation, ApiResponseVerifier verifier) {
        DeliveryApiFlow flow = new DeliveryApiFlow();
        String apiKey = valOrDefault(data, "ApiKey", PropertyUtils.get("delivery.api.key", ""));
        String token = val(data, "DeliveryToken");
        int expectedStatus = intVal(data, "ExpectedStatus", 200);

        switch (operation) {
            case "GET_BEAT" -> {
                Response beatResp = flow.getBeat(token, apiKey);
                verifier.verifyStatusCode(beatResp, expectedStatus);
                if (expectedStatus == 200) {
                    verifier.verifyJsonFieldPresent(beatResp, "beatShareId");
                    verifier.verifyJsonFieldPresent(beatResp, "points");
                }
            }
            case "LOGIN_WITH_PIN" -> {
                Response loginResp = flow.loginWithPin(
                        val(data, "DriverName"),
                        val(data, "DriverPhone"),
                        val(data, "DriverPin"),
                        apiKey);
                verifier.verifyStatusCode(loginResp, expectedStatus);
            }
            default -> {
                Response statusResp = flow.getStatus(token, apiKey);
                verifier.verifyStatusCode(statusResp, expectedStatus);
                if (expectedStatus == 200) {
                    verifier.verifyJsonFieldPresent(statusResp, "code");
                }
                String pin = val(data, "DriverPin");
                if (!pin.isBlank()) {
                    Response pinResp = flow.verifyPin(
                            token,
                            val(data, "DriverName"),
                            val(data, "DriverPhone"),
                            pin,
                            apiKey);
                    verifier.verifyStatusCodeIn(pinResp, 200, 400, 401);
                }
            }
        }
    }

    private void runReportOperation(Map<String, String> data, String operation, ApiResponseVerifier verifier) {
        ReportApiFlow flow = new ReportApiFlow();
        String deliveryDate = val(data, "DeliveryDate");
        String planId = val(data, "PlanId");

        switch (operation) {
            case "PROCUREMENT_EXCEL_BY_PLAN" -> {
                Response excelResp = flow.downloadProcurementExcelByPlanId(planId);
                verifier.verifyExcelBlobResponse(excelResp, ".xlsx");
            }
            case "ACTIVITY_SUMMARY" -> {
                Response summaryResp = flow.getActivitySummary(deliveryDate, deliveryDate);
                verifier.verifyStatusCode(summaryResp, intVal(data, "ExpectedStatus", 200));
            }
            default -> {
                Response excelResp = flow.downloadProcurementExcelByDeliveryDate(deliveryDate);
                verifier.verifyExcelBlobResponse(excelResp, ".xlsx");
            }
        }
    }

    private void runWebhookOperation(Map<String, String> data, String operation, ApiResponseVerifier verifier) {
        WebhookApiFlow flow = new WebhookApiFlow();
        String payloadJson = val(data, "WebhookPayloadJson");
        String webhookToken = val(data, "WebhookToken");
        int expectedStatus = intVal(data, "ExpectedStatus", 200);

        switch (operation) {
            case "SINGLE_ECOMMERCE_ORDER" -> {
                Map<String, Object> body = parseJsonMap(payloadJson);
                Response resp = flow.sendSingleEcommerceOrder(body);
                verifier.verifyStatusCode(resp, expectedStatus);
            }
            case "WATI_LOCATION_RECV" -> {
                Response resp = flow.sendWatiLocationWebhook(payloadJson, webhookToken);
                verifier.verifyStatusCode(resp, expectedStatus);
            }
            default -> {
                Response resp = flow.sendShopifyOrderPaidWebhook(payloadJson, "test-hmac-signature", webhookToken);
                verifier.verifyStatusCode(resp, expectedStatus);
                String expectedPath = val(data, "ExpectedFieldPath");
                String expectedValue = val(data, "ExpectedFieldValue");
                if (!expectedPath.isBlank() && !expectedValue.isBlank()) {
                    verifier.verifyJsonFieldEquals(resp, expectedPath, expectedValue);
                }
            }
        }
    }

    private Map<String, Object> parseJsonMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return MAPPER.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            Assert.fail("Invalid JSON payload in test data: " + e.getMessage(), e);
            return Collections.emptyMap();
        }
    }

    private List<String> csvList(String csv) {
        if (csv == null || csv.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }

    private String val(Map<String, String> data, String key) {
        String v = data.get(key);
        return v == null ? "" : v.trim();
    }

    private String valOrDefault(Map<String, String> data, String key, String defaultValue) {
        String v = val(data, key);
        return v.isBlank() ? defaultValue : v;
    }

    private int intVal(Map<String, String> data, String key, int defaultValue) {
        String v = val(data, key);
        if (v.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(v);
    }
}

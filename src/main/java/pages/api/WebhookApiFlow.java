package pages.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API flow for {@code /v1/webhook} endpoints (Shopify order-paid, Wati/QuickReply location,
 * and e-commerce webhook ingestion).
 */
public class WebhookApiFlow extends ApiBaseFlow {

    private static final String BASE_PATH = "/webhook";

    public WebhookApiFlow() {
        super();
    }

    public WebhookApiFlow(String baseUri) {
        super(baseUri);
    }

    public Response sendShopifyOrderPaidWebhook(String rawPayload, String hmacHeader, String webhookToken) {
        String resolvedHmac = (hmacHeader == null || hmacHeader.isBlank()) ? "test-hmac-signature" : hmacHeader.trim();
        RequestSpecification spec = givenPublic()
                .header("X-Shopify-Hmac-Sha256", resolvedHmac);
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "token", webhookToken);
        return executePost(spec, BASE_PATH + "/shopify/order-paid", rawPayload, params);
    }

    public Response sendWatiLocationWebhook(String rawPayload, String webhookToken) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "token", webhookToken);
        return executePost(givenPublic(), BASE_PATH + "/wati/location-recv", rawPayload, params);
    }

    public Response sendQuickReplyLocationWebhook(String rawPayload, String webhookToken) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "token", webhookToken);
        return executePost(givenPublic(), BASE_PATH + "/quickreply/location-recv", rawPayload, params);
    }

    public Response sendEcommerceWebhook(String rawPayload, String requestId, String idempotencyKey) {
        RequestSpecification spec = givenAuthenticated();
        if (requestId != null && !requestId.isBlank()) {
            spec.header("X-Request-Id", requestId.trim());
        }
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            spec.header("X-Idempotency-Key", idempotencyKey.trim());
        }
        return executePost(spec, BASE_PATH + "/e-commerce", rawPayload, null);
    }

    public Response sendSingleEcommerceOrder(Map<String, Object> orderRequest) {
        return executePost(givenAuthenticated(), BASE_PATH + "/e-commerce/order", orderRequest, null);
    }

    public Response sendBulkEcommerceOrders(Map<String, Object> bulkOrderRequest) {
        return executePost(givenAuthenticated(), BASE_PATH + "/e-commerce/orders/bulk", bulkOrderRequest, null);
    }

    public Response getEcommerceOrderStatus(String orderId, String orderNumber, String id) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "orderNumber", orderNumber);
        addIfPresent(params, "id", id);
        return executeGet(givenAuthenticated(), BASE_PATH + "/e-commerce/order/" + orderId + "/status", params);
    }
}

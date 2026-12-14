package pages.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API flow for {@code /v1/delivery} endpoints secured with {@code Authorization: ApiKey <token>}.
 */
public class DeliveryApiFlow extends ApiBaseFlow {

    private static final String BASE_PATH = "/delivery";

    public DeliveryApiFlow() {
        super();
    }

    public DeliveryApiFlow(String baseUri) {
        super(baseUri);
    }

    public Response getStatus(String token) {
        return getStatus(token, null);
    }

    public Response getStatus(String token, String apiKey) {
        return executeGet(resolveSpec(apiKey), BASE_PATH + "/" + token + "/status", null);
    }

    public Response getBeat(String token) {
        return getBeat(token, null);
    }

    public Response getBeat(String token, String apiKey) {
        return executeGet(resolveSpec(apiKey), BASE_PATH + "/" + token, null);
    }

    public Response verifyPin(String token, String name, String phone, String pin) {
        return verifyPin(token, name, phone, pin, null);
    }

    public Response verifyPin(String token, String name, String phone, String pin, String apiKey) {
        Map<String, Object> payload = new LinkedHashMap<>();
        addIfPresent(payload, "token", token);
        payload.put("name", name);
        payload.put("phone", phone);
        payload.put("pin", pin);
        return executePost(resolveSpec(apiKey), BASE_PATH + "/verifyPin", payload, null);
    }

    public Response loginWithPin(String name, String phone, String pin) {
        return loginWithPin(name, phone, pin, null);
    }

    public Response loginWithPin(String name, String phone, String pin, String apiKey) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("phone", phone);
        payload.put("pin", pin);
        return executePost(resolveSpec(apiKey), BASE_PATH + "/loginWithPin", payload, null);
    }

    public Response updateDelivery(Map<String, Object> deliveryUpdatePayload, String idempotencyKeyHeader) {
        return updateDelivery(deliveryUpdatePayload, idempotencyKeyHeader, null);
    }

    public Response updateDelivery(
            Map<String, Object> deliveryUpdatePayload,
            String idempotencyKeyHeader,
            String apiKey) {
        RequestSpecification spec = resolveSpec(apiKey);
        if (idempotencyKeyHeader != null && !idempotencyKeyHeader.isBlank()) {
            spec.header("Idempotency-Key", idempotencyKeyHeader.trim());
        }
        return executePost(spec, BASE_PATH + "/update", deliveryUpdatePayload, null);
    }

    private RequestSpecification resolveSpec(String apiKey) {
        return (apiKey != null && !apiKey.isBlank()) ? givenApiKey(apiKey) : givenApiKey();
    }
}

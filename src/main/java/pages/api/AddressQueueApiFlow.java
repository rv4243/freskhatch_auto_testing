package pages.api;

import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API flow for {@code /v1/addressQueues}, {@code /v1/address-queue-view},
 * and {@code /v1/addressQueue/pwa} endpoints.
 */
public class AddressQueueApiFlow extends ApiBaseFlow {

    private static final String QUEUES_PATH = "/addressQueues";
    private static final String VIEW_PATH = "/address-queue-view";
    private static final String PWA_PATH = "/addressQueue/pwa";

    public AddressQueueApiFlow() {
        super();
    }

    public AddressQueueApiFlow(String baseUri) {
        super(baseUri);
    }

    public Response getAddressQueues(int page, int size, String sortBy, String orderBy, String query) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("page", page);
        params.put("size", size);
        addIfPresent(params, "sortBy", sortBy);
        addIfPresent(params, "orderBy", orderBy);
        addIfPresent(params, "query", query);
        return executeGet(givenAuthenticated(), QUEUES_PATH, params);
    }

    public Response getAddressQueueById(String id) {
        return executeGet(givenAuthenticated(), QUEUES_PATH + "/" + id, null);
    }

    public Response getAddressQueueView(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String status,
            String business) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("page", page);
        params.put("size", size);
        params.put("sortBy", (sortBy == null || sortBy.isBlank()) ? "createdOn" : sortBy);
        addIfPresent(params, "orderBy", orderBy);
        addIfPresent(params, "query", query);
        addIfPresent(params, "status", status);
        addIfPresent(params, "business", business);
        return executeGet(givenAuthenticated(), VIEW_PATH, params);
    }

    public Response getAddressQueueViewById(String id) {
        return executeGet(givenAuthenticated(), VIEW_PATH + "/" + id, null);
    }

    public Response updateLocation(String id, String phone, Long addressId, double[] latLong) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", id);
        payload.put("phone", phone);
        payload.put("addressId", addressId);
        payload.put("latLong", latLong);
        return executePut(givenAuthenticated(), VIEW_PATH + "/location/update", payload, null);
    }

    public Response ignoreAddressQueue(String id, String status, String reason) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", id);
        payload.put("status", status);
        payload.put("reason", reason);
        return executePut(givenAuthenticated(), VIEW_PATH + "/ignore", payload, null);
    }

    public Response listPwaCorrections(int page, int size) {
        Map<String, Object> params = Map.of("page", page, "size", size);
        return executeGet(givenAuthenticated(), PWA_PATH, params);
    }

    public Response applyPwaCorrection(String id) {
        return executePatch(givenAuthenticated(), PWA_PATH + "/" + id + "/apply", null, null);
    }

    public Response ignorePwaCorrection(String id) {
        return executePatch(givenAuthenticated(), PWA_PATH + "/" + id + "/ignore", null, null);
    }
}

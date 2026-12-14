package pages.api;

import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API flow for {@code /v1/orders} endpoints (grid, available orders, plans, line items, cancel, address).
 */
public class OrdersApiFlow extends ApiBaseFlow {

    private static final String BASE_PATH = "/orders";

    public OrdersApiFlow() {
        super();
    }

    public OrdersApiFlow(String baseUri) {
        super(baseUri);
    }

    public Response getOrdersGrid(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String status,
            String deliveryDate,
            String business) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("page", page);
        params.put("size", size);
        addIfPresent(params, "sortBy", sortBy);
        addIfPresent(params, "orderBy", orderBy);
        addIfPresent(params, "query", query);
        addIfPresent(params, "status", status);
        addIfPresent(params, "deliveryDate", deliveryDate);
        addIfPresent(params, "business", business);
        return executeGet(givenAuthenticated(), BASE_PATH, params);
    }

    public Response getOpenOrders(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String deliveryDate,
            String business) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("page", page);
        params.put("size", size);
        addIfPresent(params, "sortBy", sortBy);
        addIfPresent(params, "orderBy", orderBy);
        addIfPresent(params, "query", query);
        addIfPresent(params, "deliveryDate", deliveryDate);
        addIfPresent(params, "business", business);
        return executeGet(givenAuthenticated(), BASE_PATH + "/open-orders", params);
    }

    public Response getAvailableOrders(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String deliveryDate,
            String business,
            Boolean unresolvedDates) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("page", page);
        params.put("size", size);
        addIfPresent(params, "sortBy", sortBy);
        addIfPresent(params, "orderBy", orderBy);
        addIfPresent(params, "query", query);
        addIfPresent(params, "deliveryDate", deliveryDate);
        addIfPresent(params, "business", business);
        addIfPresent(params, "unresolvedDates", unresolvedDates);
        return executeGet(givenAuthenticated(), BASE_PATH + "/available", params);
    }

    public Response getAvailableOrderItems(String orderId) {
        return executeGet(givenAuthenticated(), BASE_PATH + "/" + orderId + "/available-items", null);
    }

    public Response getOrderById(String id) {
        return executeGet(givenAuthenticated(), BASE_PATH + "/" + id, null);
    }

    public Response createOfflineOrder(Map<String, Object> request) {
        return executePost(givenAuthenticated(), BASE_PATH + "/offline", request, null);
    }

    public Response createDeliveryPlan(String planName, String deliveryDate, List<String> orderIds) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("planName", planName);
        payload.put("deliveryDate", deliveryDate);
        payload.put("orderIds", orderIds);
        return executePost(givenAuthenticated(), BASE_PATH + "/plans", payload, null);
    }

    public Response getDraftPlans() {
        return executeGet(givenAuthenticated(), BASE_PATH + "/plans/drafts", null);
    }

    public Response getOrderPlanById(String planId, boolean deliveryReport) {
        Map<String, Object> params = Map.of("deliveryReport", deliveryReport);
        return executeGet(givenAuthenticated(), BASE_PATH + "/plans/" + planId, params);
    }

    public Response getPlanForCityById(String planId, String city, String hubId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("city", city);
        addIfPresent(params, "hubId", hubId);
        return executeGet(givenAuthenticated(), BASE_PATH + "/get-plans-for-city/" + planId, params);
    }

    public Response addOrdersToDraftPlan(String planName, String deliveryDate, List<String> orderIds) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("planName", planName);
        payload.put("deliveryDate", deliveryDate);
        payload.put("orderIds", orderIds);
        return executePost(givenAuthenticated(), BASE_PATH + "/plans/draft/orders", payload, null);
    }

    public Response confirmPlan(String planId) {
        return executePost(givenAuthenticated(), BASE_PATH + "/plans/" + planId + "/confirm", null, null);
    }

    public Response generateBeatsFromPlan(String planId) {
        return executePost(givenAuthenticated(), BASE_PATH + "/plans/" + planId + "/generate-beats", null, null);
    }

    public Response cancelPlan(String planId) {
        return executePost(givenAuthenticated(), BASE_PATH + "/plans/" + planId + "/cancel", null, null);
    }

    public Response getOrderDeliveryPlan(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String status,
            String deliveryDate) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("page", page);
        params.put("size", size);
        addIfPresent(params, "sortBy", sortBy);
        addIfPresent(params, "orderBy", orderBy);
        addIfPresent(params, "query", query);
        addIfPresent(params, "status", status);
        addIfPresent(params, "deliveryDate", deliveryDate);
        return executeGet(givenAuthenticated(), BASE_PATH + "/order-plans", params);
    }

    public Response updateOrderPlan(Map<String, Object> request) {
        return executePut(givenAuthenticated(), BASE_PATH + "/order-plans/update", request, null);
    }

    public Response updateLineItemsStatus(List<Map<String, Object>> orders, String status, String planId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("status", status);
        addIfPresent(params, "planId", planId);
        return executePost(givenAuthenticated(), BASE_PATH + "/lines/update-status", orders, params);
    }

    public Response despatchUnresolvedHub(List<Map<String, Object>> orders) {
        return executePost(givenAuthenticated(), BASE_PATH + "/lines/despatch-unresolved-hub", orders, null);
    }

    public Response updateSingleItemDeliveryDate(String lineId, String orderId, String deliveryDate) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("orderId", orderId);
        payload.put("deliveryDate", deliveryDate);
        return executePost(givenAuthenticated(), BASE_PATH + "/line/" + lineId + "/delivery-date", payload, null);
    }

    public Response bulkUpdateDeliveryDates(String orderId, List<String> lineIds, String deliveryDate) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("orderId", orderId);
        payload.put("lineIds", lineIds);
        payload.put("deliveryDate", deliveryDate);
        return executePost(givenAuthenticated(), BASE_PATH + "/lines/delivery-date", payload, null);
    }

    public Response getDeliveryDateHistory(String orderId) {
        return executeGet(givenAuthenticated(), BASE_PATH + "/" + orderId + "/delivery-date-history", null);
    }

    public Response cancelOrder(String orderId) {
        return executePut(givenAuthenticated(), BASE_PATH + "/" + orderId + "/cancel", null, null);
    }

    public Response updateOrderAddress(String orderId, Map<String, Object> addressPayload) {
        return executePut(givenAuthenticated(), BASE_PATH + "/" + orderId + "/address", addressPayload, null);
    }
}

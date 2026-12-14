package pages.api;

import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API flow for {@code /v1/postal-plan} endpoints (ready-for-booking, booked-shipments,
 * postal-summary, booking, revert, tracking, mark-postal).
 */
public class PostalApiFlow extends ApiBaseFlow {

    private static final String BASE_PATH = "/postal-plan";

    public PostalApiFlow() {
        super();
    }

    public PostalApiFlow(String baseUri) {
        super(baseUri);
    }

    public Response getReadyForBooking(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String deliveryDate,
            String business) {
        Map<String, Object> params = buildGridParams(page, size, sortBy, orderBy, query, deliveryDate, business);
        return executeGet(givenAuthenticated(), BASE_PATH + "/ready-for-booking", params);
    }

    public Response getBookedShipments(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String deliveryDate,
            String business) {
        Map<String, Object> params = buildGridParams(page, size, sortBy, orderBy, query, deliveryDate, business);
        return executeGet(givenAuthenticated(), BASE_PATH + "/booked-shipments", params);
    }

    public Response getPostalSummary(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String business,
            String deliveryDate,
            String status) {
        Map<String, Object> params = buildGridParams(page, size, sortBy, orderBy, query, deliveryDate, business);
        addIfPresent(params, "status", status);
        return executeGet(givenAuthenticated(), BASE_PATH + "/postal-summary", params);
    }

    public Response getPostalOrderDetails(String orderId) {
        return executeGet(givenAuthenticated(), BASE_PATH + "/details/" + orderId, null);
    }

    public Response updatePostalOrderDetails(
            String orderId,
            String bookingDate,
            String trackingNumber,
            String senderName,
            List<String> lineItemIds) {
        Map<String, Object> payload = new LinkedHashMap<>();
        addIfPresent(payload, "bookingDate", bookingDate);
        addIfPresent(payload, "trackingNumber", trackingNumber);
        addIfPresent(payload, "senderName", senderName);
        if (lineItemIds != null) {
            payload.put("lineItemIds", lineItemIds);
        }
        return executePut(givenAuthenticated(), BASE_PATH + "/details/" + orderId, payload, null);
    }

    public Response moveLineItemsToOrdersQueue(String orderId, List<String> lineItemIds) {
        Map<String, Object> payload = Map.of("lineItemIds", lineItemIds);
        return executePost(givenAuthenticated(), BASE_PATH + "/details/" + orderId + "/move-to-orders", payload, null);
    }

    public Response bookPostalShipment(
            String orderId,
            List<String> lineItemIds,
            String bookingDate,
            String trackingNumber,
            String senderName) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("lineItemIds", lineItemIds);
        addIfPresent(payload, "bookingDate", bookingDate);
        payload.put("trackingNumber", trackingNumber);
        payload.put("senderName", senderName);
        return executePost(givenAuthenticated(), BASE_PATH + "/bookings/" + orderId, payload, null);
    }

    public Response revertBookedShipment(String bookedShipmentId) {
        return executePost(givenAuthenticated(), BASE_PATH + "/bookings/" + bookedShipmentId + "/revert", null, null);
    }

    public Response revertPostalOrder(String orderId) {
        return executePost(givenAuthenticated(), BASE_PATH + "/details/" + orderId + "/revert", null, null);
    }

    public Response updateTracking(String postalShipmentId, String status, String remarks, String trackingDate) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("status", status);
        payload.put("remarks", remarks);
        addIfPresent(payload, "trackingDate", trackingDate);
        return executePost(givenAuthenticated(), BASE_PATH + "/" + postalShipmentId + "/tracking", payload, null);
    }

    public Response getTrackingTimeline(String postalShipmentId) {
        return executeGet(givenAuthenticated(), BASE_PATH + "/" + postalShipmentId + "/tracking", null);
    }

    public Response markOrdersPostal(List<String> orderIds) {
        return executePost(givenAuthenticated(), BASE_PATH + "/mark-postal", orderIds, null);
    }

    private Map<String, Object> buildGridParams(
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
        return params;
    }
}

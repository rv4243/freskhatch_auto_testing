package pages.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API flow for {@code /v1/report} endpoints including procurement demand Excel downloads,
 * growth reports, and activity audit reports.
 */
public class ReportApiFlow extends ApiBaseFlow {

    private static final String BASE_PATH = "/report";

    public ReportApiFlow() {
        super();
    }

    public ReportApiFlow(String baseUri) {
        super(baseUri);
    }

    public Response downloadProcurementExcelByDeliveryDate(String deliveryDate) {
        RequestSpecification spec = givenAuthenticated().accept("*/*");
        Map<String, Object> params = Map.of("deliveryDate", deliveryDate);
        return executeGet(spec, BASE_PATH + "/procurement/excel", params);
    }

    public Response downloadProcurementExcelByPlanId(String planId) {
        RequestSpecification spec = givenAuthenticated().accept("*/*");
        return executeGet(spec, BASE_PATH + "/procurement/plan/" + planId + "/excel", null);
    }

    public Response getGrowthReport(
            String type,
            String startDate,
            String endDate,
            String businessId,
            String channelId,
            String timezone,
            Integer page,
            Integer size,
            String format) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("type", type);
        addIfPresent(params, "startDate", startDate);
        addIfPresent(params, "endDate", endDate);
        addIfPresent(params, "businessId", businessId);
        addIfPresent(params, "channelId", channelId);
        addIfPresent(params, "timezone", timezone);
        addIfPresent(params, "page", page);
        addIfPresent(params, "size", size);
        addIfPresent(params, "format", format);
        RequestSpecification spec = "excel".equalsIgnoreCase(format)
                ? givenAuthenticated().accept("*/*")
                : givenAuthenticated();
        return executeGet(spec, BASE_PATH + "/growth", params);
    }

    public Response getGrowthDetailReport(
            String startDate,
            String endDate,
            String businessId,
            String channelId,
            String timezone,
            Integer page,
            Integer size,
            String format) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        addIfPresent(params, "businessId", businessId);
        addIfPresent(params, "channelId", channelId);
        addIfPresent(params, "timezone", timezone);
        addIfPresent(params, "page", page);
        addIfPresent(params, "size", size);
        addIfPresent(params, "format", format);
        RequestSpecification spec = "excel".equalsIgnoreCase(format)
                ? givenAuthenticated().accept("*/*")
                : givenAuthenticated();
        return executeGet(spec, BASE_PATH + "/growth-detail", params);
    }

    public Response getActivityReport(
            String startDate,
            String endDate,
            String collection,
            String changedBy,
            String search,
            Integer page,
            Integer size) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "startDate", startDate);
        addIfPresent(params, "endDate", endDate);
        addIfPresent(params, "collection", collection);
        addIfPresent(params, "changedBy", changedBy);
        addIfPresent(params, "search", search);
        addIfPresent(params, "page", page);
        addIfPresent(params, "size", size);
        return executeGet(givenAuthenticated(), BASE_PATH + "/activity", params);
    }

    public Response getActivitySummary(String startDate, String endDate) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "startDate", startDate);
        addIfPresent(params, "endDate", endDate);
        return executeGet(givenAuthenticated(), BASE_PATH + "/activity-summary", params);
    }

    public Response getActivityDetail(String id) {
        return executeGet(givenAuthenticated(), BASE_PATH + "/activity/" + id, null);
    }
}

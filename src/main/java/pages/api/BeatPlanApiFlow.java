package pages.api;

import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API flow for {@code /v1/beatplan} endpoints (beats lookup, beat-plans view,
 * optimize, merge, confirm/revert, manual-route, share, download).
 */
public class BeatPlanApiFlow extends ApiBaseFlow {

    private static final String BASE_PATH = "/beatplan";

    public BeatPlanApiFlow() {
        super();
    }

    public BeatPlanApiFlow(String baseUri) {
        super(baseUri);
    }

    public Response getBeats(String date, String city) {
        Map<String, Object> params = Map.of("date", date, "city", city);
        return executeGet(givenAuthenticated(), BASE_PATH, params);
    }

    public Response getBeatPlanView(
            int page,
            int size,
            String sortBy,
            String orderBy,
            String query,
            String status) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("page", page);
        params.put("size", size);
        addIfPresent(params, "sortBy", sortBy);
        addIfPresent(params, "orderBy", orderBy);
        addIfPresent(params, "query", query);
        addIfPresent(params, "status", status);
        return executeGet(givenAuthenticated(), BASE_PATH + "/beat-plans", params);
    }

    public Response updateBeat(String beatId, Map<String, Object> beatDtoPayload) {
        return executePut(givenAuthenticated(), BASE_PATH + "/" + beatId, beatDtoPayload, null);
    }

    public Response optimizeAndSaveBeats(List<Map<String, Object>> beats, String hubId) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "hubId", hubId);
        return executePost(givenAuthenticated(), BASE_PATH + "/optimize-and-save", beats, params);
    }

    public Response mergeBeats(List<Map<String, Object>> beats, String hubId) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "hubId", hubId);
        return executePost(givenAuthenticated(), BASE_PATH + "/merge", beats, params);
    }

    public Response resetBeats(String planId, String city, String hubId, String tenantId, boolean thirdPartyOnly) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("city", city);
        addIfPresent(params, "hubId", hubId);
        addIfPresent(params, "tenantId", tenantId);
        params.put("thirdPartyOnly", thirdPartyOnly);
        return executePost(givenAuthenticated(), BASE_PATH + "/" + planId + "/resetBeats", null, params);
    }

    public Response confirmBeatPlan(String planId, String city, String hubId, String confirmStatus) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("city", city);
        addIfPresent(params, "hubId", hubId);
        params.put("confirmStatus", confirmStatus);
        return executePost(givenAuthenticated(), BASE_PATH + "/orders/" + planId + "/confirm", null, params);
    }

    public Response revertBeatPlan(String planId, String city) {
        Map<String, Object> params = Map.of("city", city);
        return executePost(givenAuthenticated(), BASE_PATH + "/orders/" + planId + "/revert", null, params);
    }

    public Response shareBeat(Map<String, Object> shareBeatRequest) {
        return executePost(givenAuthenticated(), BASE_PATH + "/sharebeat", shareBeatRequest, null);
    }

    public Response shareBeatByPlan(String planId, String city, String hubId, boolean generateOldLink) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("planId", planId);
        body.put("city", city);
        addIfPresent(body, "hubId", hubId);
        Map<String, Object> params = Map.of("generateOldlink", generateOldLink);
        return executePost(givenAuthenticated(), BASE_PATH + "/sharebeat/plan", body, params);
    }

    public Response previewShareBeatByPlan(String planId, String city, String hubId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("planId", planId);
        body.put("city", city);
        addIfPresent(body, "hubId", hubId);
        return executePost(givenAuthenticated(), BASE_PATH + "/sharebeat/preview", body, null);
    }

    public Response discardShareBeatPreview(String planId, String city, String hubId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("planId", planId);
        body.put("city", city);
        addIfPresent(body, "hubId", hubId);
        return executePost(givenAuthenticated(), BASE_PATH + "/sharebeat/preview/discard", body, null);
    }

    public Response downloadBeatPlanByPlan(String planId, String city, String hubId, String format) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("city", city);
        addIfPresent(params, "hubId", hubId);
        addIfPresent(params, "format", format);
        return executeGet(givenAuthenticated(), BASE_PATH + "/plan/" + planId + "/download", params);
    }

    public Response downloadBeatPlan(String beatId, String format) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "format", format);
        return executeGet(givenAuthenticated(), BASE_PATH + "/" + beatId + "/download", params);
    }

    public Response saveManualRoute(String beatId, Map<String, Object> beatPayload, String hubId) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "hubId", hubId);
        return executePut(givenAuthenticated(), BASE_PATH + "/" + beatId + "/manual-route", beatPayload, params);
    }

    public Response resetAutoRoute(String beatId, String hubId) {
        Map<String, Object> params = new LinkedHashMap<>();
        addIfPresent(params, "hubId", hubId);
        return executePost(givenAuthenticated(), BASE_PATH + "/" + beatId + "/reset-auto-route", null, params);
    }
}

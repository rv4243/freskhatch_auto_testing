package pages.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import config.FrameworkConstants;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.PropertyUtils;
import utils.ReportManager;
import utils.TestContext;

import java.util.Map;

/**
 * Base Rest-Assured flow providing request specification builders for:
 * <ul>
 *     <li>Public endpoints (webhooks, login, signup)</li>
 *     <li>JWT Bearer + {@code X-Tenant-ID} authenticated user endpoints</li>
 *     <li>{@code ApiKey} authenticated integration/delivery endpoints</li>
 * </ul>
 * <p>Constructor is strictly pure (no network calls or I/O).</p>
 */
public class ApiBaseFlow {

    protected static final Logger LOG = LogManager.getLogger(ApiBaseFlow.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final String configuredBaseUri;

    public ApiBaseFlow() {
        this.configuredBaseUri = null;
    }

    public ApiBaseFlow(String baseUri) {
        this.configuredBaseUri = baseUri;
    }

    protected String getBaseUri() {
        String raw = (configuredBaseUri != null && !configuredBaseUri.isBlank())
                ? configuredBaseUri
                : FrameworkConstants.getApiBaseUrl();
        String trimmed = raw.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    protected String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "";
        }
        String normalized = path.trim();
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        String baseUri = getBaseUri();
        if (baseUri.endsWith("/v1") && normalized.startsWith("/v1/")) {
            normalized = normalized.substring(3);
        }
        return normalized;
    }

    protected ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    protected RequestSpecification buildPublicSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(getBaseUri())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    protected RequestSpecification buildBearerSpec(String jwtToken, String tenantId) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(getBaseUri())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON);
        if (jwtToken != null && !jwtToken.isBlank()) {
            builder.addHeader("Authorization", "Bearer " + jwtToken.trim());
        }
        if (tenantId != null && !tenantId.isBlank()) {
            builder.addHeader("X-Tenant-ID", tenantId.trim());
        }
        return builder.build();
    }

    protected RequestSpecification buildBearerSpec() {
        TestContext ctx = TestContext.getContext();
        return buildBearerSpec(ctx.getAuthToken(), ctx.getTenantId());
    }

    protected RequestSpecification buildApiKeySpec(String apiKey) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(getBaseUri())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON);
        if (apiKey != null && !apiKey.isBlank()) {
            builder.addHeader("Authorization", "ApiKey " + apiKey.trim());
        }
        return builder.build();
    }

    protected RequestSpecification buildApiKeySpec() {
        TestContext ctx = TestContext.getContext();
        String apiKey = ctx.getString("deliveryApiKey");
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = PropertyUtils.get("delivery.api.key", "");
        }
        return buildApiKeySpec(apiKey);
    }

    public RequestSpecification givenPublic() {
        return RestAssured.given().spec(buildPublicSpec());
    }

    public RequestSpecification givenAuthenticated() {
        return RestAssured.given().spec(buildBearerSpec());
    }

    public RequestSpecification givenBearer(String jwtToken, String tenantId) {
        return RestAssured.given().spec(buildBearerSpec(jwtToken, tenantId));
    }

    public RequestSpecification givenApiKey() {
        return RestAssured.given().spec(buildApiKeySpec());
    }

    public RequestSpecification givenApiKey(String apiKey) {
        return RestAssured.given().spec(buildApiKeySpec(apiKey));
    }

    protected Response executeGet(RequestSpecification spec, String path, Map<String, ?> queryParams) {
        String endpoint = normalizePath(path);
        if (queryParams != null && !queryParams.isEmpty()) {
            spec.queryParams(queryParams);
        }
        logRequest("GET", endpoint);
        Response response = spec.when().get(endpoint).then().extract().response();
        logResponse("GET", endpoint, response);
        return response;
    }

    protected Response executePost(RequestSpecification spec, String path, Object body, Map<String, ?> queryParams) {
        String endpoint = normalizePath(path);
        if (queryParams != null && !queryParams.isEmpty()) {
            spec.queryParams(queryParams);
        }
        if (body != null) {
            spec.body(body);
        }
        logRequest("POST", endpoint);
        Response response = spec.when().post(endpoint).then().extract().response();
        logResponse("POST", endpoint, response);
        return response;
    }

    protected Response executePut(RequestSpecification spec, String path, Object body, Map<String, ?> queryParams) {
        String endpoint = normalizePath(path);
        if (queryParams != null && !queryParams.isEmpty()) {
            spec.queryParams(queryParams);
        }
        if (body != null) {
            spec.body(body);
        }
        logRequest("PUT", endpoint);
        Response response = spec.when().put(endpoint).then().extract().response();
        logResponse("PUT", endpoint, response);
        return response;
    }

    protected Response executePatch(RequestSpecification spec, String path, Object body, Map<String, ?> queryParams) {
        String endpoint = normalizePath(path);
        if (queryParams != null && !queryParams.isEmpty()) {
            spec.queryParams(queryParams);
        }
        if (body != null) {
            spec.body(body);
        }
        logRequest("PATCH", endpoint);
        Response response = spec.when().patch(endpoint).then().extract().response();
        logResponse("PATCH", endpoint, response);
        return response;
    }

    protected Response executeDelete(RequestSpecification spec, String path) {
        String endpoint = normalizePath(path);
        logRequest("DELETE", endpoint);
        Response response = spec.when().delete(endpoint).then().extract().response();
        logResponse("DELETE", endpoint, response);
        return response;
    }

    protected void addIfPresent(Map<String, Object> params, String key, Object value) {
        if (value == null) {
            return;
        }
        if (value instanceof String str && str.isBlank()) {
            return;
        }
        params.put(key, value);
    }

    private void logRequest(String method, String endpoint) {
        String msg = "API Request -> " + method + " " + getBaseUri() + endpoint;
        LOG.info(msg);
        ReportManager.logInfo(msg);
    }

    private void logResponse(String method, String endpoint, Response response) {
        String msg = "API Response <- " + method + " " + endpoint + " | Status: " + response.getStatusCode();
        LOG.info(msg);
        ReportManager.logInfo(msg);
    }
}

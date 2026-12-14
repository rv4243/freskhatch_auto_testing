package pages.api;

import io.restassured.response.Response;
import utils.TestContext;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API flow for {@code /v1/users} authentication and user management endpoints.
 */
public class AuthApiFlow extends ApiBaseFlow {

    private static final String BASE_PATH = "/users";

    public AuthApiFlow() {
        super();
    }

    public AuthApiFlow(String baseUri) {
        super(baseUri);
    }

    public Response login(String userName, String password) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("userName", userName);
        payload.put("password", password);
        return executePost(givenPublic(), BASE_PATH + "/login", payload, null);
    }

    public Response loginAndStoreContext(String userName, String password) {
        Response response = login(userName, password);
        if (response.getStatusCode() == 200) {
            String token = response.jsonPath().getString("token");
            String tenantId = response.jsonPath().getString("tenantId");
            String refreshToken = response.jsonPath().getString("refreshToken");
            TestContext ctx = TestContext.getContext();
            if (token != null && !token.isBlank()) {
                ctx.setAuthToken(token);
            }
            if (tenantId != null && !tenantId.isBlank()) {
                ctx.setTenantId(tenantId);
            }
            if (refreshToken != null && !refreshToken.isBlank()) {
                ctx.set("refreshToken", refreshToken);
            }
        }
        return response;
    }

    public Response signup(Map<String, Object> signUpRequest) {
        return executePost(givenPublic(), BASE_PATH + "/signup", signUpRequest, null);
    }

    public Response createToken() {
        return executePost(givenAuthenticated(), BASE_PATH + "/token", null, null);
    }

    public Response getAllUsers(int page, int pageSize, String sortBy, String orderBy, String type, String query) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("page", page);
        params.put("pageSize", pageSize);
        addIfPresent(params, "sortBy", sortBy);
        addIfPresent(params, "orderBy", orderBy);
        addIfPresent(params, "type", type);
        addIfPresent(params, "query", query);
        return executeGet(givenAuthenticated(), BASE_PATH, params);
    }

    public Response getUserById(String userId) {
        return executeGet(givenAuthenticated(), BASE_PATH + "/" + userId, null);
    }

    public Response addUser(Map<String, Object> userPayload) {
        return executePost(givenAuthenticated(), BASE_PATH, userPayload, null);
    }

    public Response updateUser(String userId, Map<String, Object> userPayload) {
        return executePut(givenAuthenticated(), BASE_PATH + "/" + userId, userPayload, null);
    }

    public Response deleteUser(String userId) {
        return executeDelete(givenAuthenticated(), BASE_PATH + "/" + userId);
    }
}

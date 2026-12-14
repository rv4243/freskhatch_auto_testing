package utils;

import com.aventstack.extentreports.ExtentTest;
import org.testng.asserts.SoftAssert;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe per-test execution context holding {@link ThreadLocal} {@link TestContext}
 * and {@link ThreadLocal} {@link SoftAssert} instances along with cross-step test state.
 */
public class TestContext {

    private static final ThreadLocal<TestContext> CONTEXT = ThreadLocal.withInitial(TestContext::new);
    private static final ThreadLocal<SoftAssert> SOFT_ASSERT = ThreadLocal.withInitial(SoftAssert::new);

    private final Map<String, Object> attributes = new ConcurrentHashMap<>();
    private String testCaseId;
    private String sheetName;
    private long startTimeMillis;
    private ExtentTest extentTest;
    private String authToken;
    private String tenantId;
    private String deliveryToken;
    private String createdOrderNumber;
    private String createdPlanId;
    private String createdBeatId;

    public static TestContext getContext() {
        return CONTEXT.get();
    }

    public static void setContext(TestContext context) {
        if (context == null) {
            CONTEXT.remove();
        } else {
            CONTEXT.set(context);
        }
    }

    public static SoftAssert getSoftAssert() {
        return SOFT_ASSERT.get();
    }

    public static void resetSoftAssert() {
        SOFT_ASSERT.set(new SoftAssert());
    }

    public static void assertAll() {
        getSoftAssert().assertAll();
    }

    public static void clear() {
        CONTEXT.remove();
        SOFT_ASSERT.remove();
    }

    public void set(String key, Object value) {
        if (key != null && value != null) {
            attributes.put(key, value);
        } else if (key != null) {
            attributes.remove(key);
        }
    }

    public Object get(String key) {
        return key != null ? attributes.get(key) : null;
    }

    public <T> T get(String key, Class<T> type) {
        Object value = get(key);
        return type.isInstance(value) ? type.cast(value) : null;
    }

    public String getString(String key) {
        Object value = get(key);
        return value != null ? String.valueOf(value) : null;
    }

    public boolean containsKey(String key) {
        return key != null && attributes.containsKey(key);
    }

    public void remove(String key) {
        if (key != null) {
            attributes.remove(key);
        }
    }

    public String getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(String testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getSheetName() {
        return sheetName;
    }

    public void setSheetName(String sheetName) {
        this.sheetName = sheetName;
    }

    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    public void setStartTimeMillis(long startTimeMillis) {
        this.startTimeMillis = startTimeMillis;
    }

    public ExtentTest getExtentTest() {
        return extentTest;
    }

    public void setExtentTest(ExtentTest extentTest) {
        this.extentTest = extentTest;
    }

    public String getAuthToken() {
        return authToken;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getDeliveryToken() {
        return deliveryToken;
    }

    public void setDeliveryToken(String deliveryToken) {
        this.deliveryToken = deliveryToken;
    }

    public String getCreatedOrderNumber() {
        return createdOrderNumber;
    }

    public void setCreatedOrderNumber(String createdOrderNumber) {
        this.createdOrderNumber = createdOrderNumber;
    }

    public String getCreatedPlanId() {
        return createdPlanId;
    }

    public void setCreatedPlanId(String createdPlanId) {
        this.createdPlanId = createdPlanId;
    }

    public String getCreatedBeatId() {
        return createdBeatId;
    }

    public void setCreatedBeatId(String createdBeatId) {
        this.createdBeatId = createdBeatId;
    }
}

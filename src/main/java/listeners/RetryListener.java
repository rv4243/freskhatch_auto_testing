package listeners;

import config.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import utils.PropertyUtils;

/**
 * TestNG {@link IRetryAnalyzer} that retries failed tests up to {@code retry.max.count}.
 */
public class RetryListener implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryListener.class);
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (result == null || result.isSuccess()) {
            return false;
        }
        int maxRetry = PropertyUtils.getInt("retry.max.count", FrameworkConstants.DEFAULT_MAX_RETRY);
        if (retryCount < maxRetry) {
            retryCount++;
            LOG.warn("Retrying failed test '{}' (attempt {}/{})",
                    result.getMethod().getMethodName(), retryCount, maxRetry);
            return true;
        }
        return false;
    }
}

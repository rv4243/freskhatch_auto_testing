package listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Selenium 4 {@link WebDriverListener} for structured navigation, interaction, and error logging.
 */
public class EventListener implements WebDriverListener {

    private static final Logger LOG = LogManager.getLogger(EventListener.class);

    @Override
    public void beforeGet(WebDriver driver, String url) {
        LOG.info("Navigating to URL: {}", url);
    }

    @Override
    public void afterGet(WebDriver driver, String url) {
        LOG.debug("Navigation completed: {}", url);
    }

    @Override
    public void beforeClick(WebElement element) {
        LOG.debug("Clicking element: {}", describeElement(element));
    }

    @Override
    public void beforeSendKeys(WebElement element, CharSequence... keysToSend) {
        LOG.debug("Typing into element {} (length={})",
                describeElement(element),
                keysToSend == null ? 0 : Arrays.stream(keysToSend).mapToInt(CharSequence::length).sum());
    }

    @Override
    public void onError(Object target, Method method, Object[] args, InvocationTargetException e) {
        Throwable cause = e.getTargetException() != null ? e.getTargetException() : e;
        LOG.error("WebDriver error on {}.{}: {}",
                target != null ? target.getClass().getSimpleName() : "Unknown",
                method != null ? method.getName() : "unknown",
                cause.getMessage());
    }

    private String describeElement(WebElement element) {
        try {
            return element.toString();
        } catch (Exception ex) {
            return "<detached-element>";
        }
    }
}

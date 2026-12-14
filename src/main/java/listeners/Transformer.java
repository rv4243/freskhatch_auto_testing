package listeners;

import org.testng.IAnnotationTransformer;
import org.testng.IRetryAnalyzer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * TestNG {@link IAnnotationTransformer} that attaches {@link RetryListener} to test methods
 * unless an explicit retry analyzer is already declared.
 */
public class Transformer implements IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(
            ITestAnnotation annotation,
            Class testClass,
            Constructor testConstructor,
            Method testMethod) {
        Class<? extends IRetryAnalyzer> existing = annotation.getRetryAnalyzerClass();
        if (existing == null || "org.testng.internal.annotations.DisabledRetryAnalyzer".equals(existing.getName())) {
            annotation.setRetryAnalyzer(RetryListener.class);
        }
    }
}

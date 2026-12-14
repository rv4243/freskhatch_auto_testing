package pages.deliverytrack;

import driver.Driver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.devtools.Command;
import org.openqa.selenium.devtools.DevTools;
import utils.BasePage;

import java.util.HashMap;
import java.util.Map;

/**
 * Business flow orchestrator for Delivery Track PWA journeys.
 * <p>
 * Pure constructor: instantiates child Page Objects without performing navigation or lookups.
 */
public class DeliveryTrackFlow extends BasePage {

    private final WelcomePage welcomePage;
    private final PinLoginPage pinLoginPage;
    private final ErrorLinkPage errorLinkPage;
    private final DeliveryMapPage deliveryMapPage;
    private final DeliveryDetailModalPage detailModalPage;

    public DeliveryTrackFlow(WebDriver driver) {
        super(driver);
        this.welcomePage = new WelcomePage(driver);
        this.pinLoginPage = new PinLoginPage(driver);
        this.errorLinkPage = new ErrorLinkPage(driver);
        this.deliveryMapPage = new DeliveryMapPage(driver);
        this.detailModalPage = new DeliveryDetailModalPage(driver);
    }

    public WelcomePage welcomePage() {
        return welcomePage;
    }

    public PinLoginPage pinLoginPage() {
        return pinLoginPage;
    }

    public ErrorLinkPage errorLinkPage() {
        return errorLinkPage;
    }

    public DeliveryMapPage deliveryMapPage() {
        return deliveryMapPage;
    }

    public DeliveryDetailModalPage detailModalPage() {
        return detailModalPage;
    }

    /**
     * Exercises WelcomeView validation rules (name &lt; 3 chars, invalid 10-digit mobile,
     * invalid 4-digit PIN) and then performs a valid PIN-primary login.
     */
    public void verifyWelcomeValidationAndLogin(String driverName, String mobileNumber, String pin, String expectedValidationError) {
        welcomePage.open();
        softAssertTrue(welcomePage.isLoaded(), "Welcome page should be loaded");

        // 1. Validate short driver name (< 3 chars) when PIN is 4 digits
        welcomePage.submitPinLogin("1234", "Ab", mobileNumber);
        softAssertTrue(welcomePage.isErrorToastDisplayed(), "Short driver name should show error toast");
        if (welcomePage.isErrorToastDisplayed()) {
            softAssertTrue(
                    welcomePage.getErrorToastMessage().contains("at least 3 characters"),
                    "Driver name validation message should enforce >= 3 characters"
            );
        }

        // 2. Validate invalid 10-digit mobile number
        welcomePage.submitPinLogin("1234", driverName, "98765");
        softAssertTrue(welcomePage.isErrorToastDisplayed(), "Invalid mobile number should show error toast");
        if (welcomePage.isErrorToastDisplayed()) {
            softAssertTrue(
                    welcomePage.getErrorToastMessage().contains("10-digit mobile"),
                    "Mobile validation message should enforce 10 digits"
            );
        }

        // 3. Submit actual test data PIN & driver credentials
        welcomePage.submitPinLogin(pin, driverName, mobileNumber);
        if (expectedValidationError != null && !expectedValidationError.isBlank()) {
            softAssertTrue(welcomePage.isErrorToastDisplayed(), "Expected error toast for: " + expectedValidationError);
            if (welcomePage.isErrorToastDisplayed()) {
                softAssertTrue(
                        welcomePage.getErrorToastMessage().contains(expectedValidationError),
                        "Error toast should contain: " + expectedValidationError
                );
            }
        } else {
            softAssertTrue(waitForUrlContains("/map/"), "Valid PIN login should navigate to /map/:token");
            deliveryMapPage.waitForRouteLoaded();
            String currentUrl = getCurrentUrl();
            int idx = currentUrl.indexOf("/map/");
            if (idx >= 0) {
                getContext().setDeliveryToken(currentUrl.substring(idx + 5));
            }
        }
        logPassWithScreenshot("Completed Welcome PIN validation and login flow");
    }

    /**
     * Opens a token link ({@code /:token}), verifies link validation completes, checks name/mobile/PIN
     * validation rules, and authenticates to {@code /map/:token}.
     */
    public void verifyTokenLoginFlow(String token, String driverName, String mobileNumber, String pin, String expectedValidationError) {
        pinLoginPage.openWithToken(token);
        if (pinLoginPage.isLoaded()) {
            pinLoginPage.verifyDriverPin(driverName, mobileNumber, pin);
            if (expectedValidationError != null && !expectedValidationError.isBlank()) {
                softAssertTrue(pinLoginPage.isErrorToastDisplayed(), "Expected toast error on token login");
                if (pinLoginPage.isErrorToastDisplayed()) {
                    softAssertTrue(
                            pinLoginPage.getErrorToastMessage().contains(expectedValidationError),
                            "Token login toast should contain: " + expectedValidationError
                    );
                }
            } else {
                softAssertTrue(pinLoginPage.isRedirectedToMap(token), "Valid token PIN login should redirect to /map/" + token);
                deliveryMapPage.waitForRouteLoaded();
            }
        } else {
            softAssertTrue(pinLoginPage.isRedirectedToErrorLink(), "Invalid/expired token should redirect to /:token/unavailable");
        }
        logPassWithScreenshot("Completed token PIN login flow for token=" + token);
    }

    /**
     * Navigates to {@code /:token/unavailable} and verifies the {@code DeliveryErrorCode} headline and status box.
     */
    public void verifyErrorLinkState(String token, String expectedErrorCode) {
        errorLinkPage.openUnavailable(token);
        softAssertTrue(errorLinkPage.isLoaded(), "ErrorLink page should render heading and coordinator hint");

        String expectedHeadline = errorLinkPage.expectedHeadlineForCode(expectedErrorCode);
        String actualHeadline = errorLinkPage.getHeadlineMessage();
        if (errorLinkPage.hasErrorCode(expectedErrorCode)) {
            softAssertEquals(actualHeadline, expectedHeadline, "ErrorLink headline should match DeliveryErrorCode " + expectedErrorCode);
        } else {
            softAssertTrue(!actualHeadline.isBlank(), "ErrorLink should display an explanatory headline message");
        }
        logPassWithScreenshot("Verified ErrorLink state for code=" + expectedErrorCode);
    }

    /**
     * Opens {@code /map/:token}, inspects {@code BeatProgress}, expands {@code BottomSheet},
     * and checks the sequential delivery guard on out-of-order stops.
     */
    public void verifyMapStopsAndSequentialGuard(String token, String driverName, String mobileNumber, String pin, int targetStopIndex) {
        ensureAuthenticatedOnMap(token, driverName, mobileNumber, pin);
        softAssertTrue(deliveryMapPage.isBeatProgressDisplayed(), "BeatProgress stepper should be visible");

        int stopCount = deliveryMapPage.getStopCardCount();
        softAssertTrue(stopCount > 0, "Route should contain at least one customer stop");

        // Verify stop 1 (current stop) is markable, and if stop 2 exists, verify sequential guard disables marking it
        if (stopCount >= 2) {
            deliveryMapPage.openStopByIndex(2);
            softAssertTrue(detailModalPage.isDetailModalOpen(), "Detail modal should open for stop 2");
            softAssertTrue(!detailModalPage.isMarkAsDeliveredEnabled(), "Stop 2 should not be markable before stop 1");
            softAssertTrue(detailModalPage.isSequentialStopGuardDisplayed(), "Sequential stop guard prompt should be shown");
            detailModalPage.closeDetailModal();
        }

        int inspectIdx = Math.min(Math.max(targetStopIndex, 1), Math.max(stopCount, 1));
        if (stopCount >= 1) {
            deliveryMapPage.openStopByIndex(inspectIdx);
            softAssertTrue(detailModalPage.isDetailModalOpen(), "Detail modal should open for stop #" + inspectIdx);
            detailModalPage.clickFocusOnMap();
        }
        logPassWithScreenshot("Verified map stops and sequential delivery guard");
    }

    /**
     * Opens the active stop, runs address verification ({@code YES} or {@code REPORT_NO} with remarks),
     * ensures GPS override if CDP is active, performs {@code SwipeToConfirm}, and tests logout swipe.
     */
    public void completeDeliveryWithAddressVerification(
            String token,
            String driverName,
            String mobileNumber,
            String pin,
            int stopIndex,
            String addressAction,
            String remarks) {

        setGeolocationOverrideIfSupported(12.9716, 77.5946);
        ensureAuthenticatedOnMap(token, driverName, mobileNumber, pin);

        int idx = Math.max(stopIndex, 1);
        deliveryMapPage.openStopByIndex(idx);
        softAssertTrue(detailModalPage.isDetailModalOpen(), "DeliveryDetailModal should open");

        if (detailModalPage.isMarkAsDeliveredEnabled()) {
            detailModalPage.clickMarkAsDelivered();
            softAssertTrue(detailModalPage.isConfirmationDialogOpen(), "Confirmation dialog should open");

            if (detailModalPage.isAddressVerificationVisible()) {
                if ("REPORT_NO".equalsIgnoreCase(addressAction)) {
                    detailModalPage.selectReportAddressIssueAndApprove(remarks);
                    softAssertTrue(
                            detailModalPage.getConfirmationTitle().contains("Report Address Issue"),
                            "Header should update to Report Address Issue"
                    );
                } else {
                    detailModalPage.selectAddressIsCorrect();
                    softAssertTrue(
                            detailModalPage.getConfirmationTitle().contains("Confirm Delivery"),
                            "Header should show Confirm Delivery"
                    );
                }
            }

            if (detailModalPage.isGpsActive()) {
                detailModalPage.swipeToConfirmDelivery();
                softAssertTrue(deliveryMapPage.isToastDisplayed(), "Toast feedback should appear after SwipeToConfirm");
            } else {
                logWarning("GPS unavailable in browser; verifying GPS-required guard banner");
                softAssertTrue(detailModalPage.isGpsRequiredBannerDisplayed(), "GPS required banner should be shown when GPS is off");
                detailModalPage.cancelConfirmation();
                detailModalPage.closeDetailModal();
            }
        } else {
            logWarning("Target stop #" + idx + " is not currently markable (already delivered or out of order)");
            detailModalPage.closeDetailModal();
        }

        // Verify logout swipe confirmation modal can be opened and cancelled or confirmed
        deliveryMapPage.clickLogout();
        deliveryMapPage.cancelLogout();
        logPassWithScreenshot("Completed delivery detail verification & swipe flow");
    }

    /**
     * Simulates offline state (via CDP Network emulation if enabled, plus browser offline event),
     * verifies {@code OfflineBanner} visibility/text, and restores online state.
     */
    public void verifyOfflineOutboxBanner(String token, String driverName, String mobileNumber, String pin, boolean simulateOffline) {
        ensureAuthenticatedOnMap(token, driverName, mobileNumber, pin);

        if (simulateOffline) {
            setOfflineMode(true);
            softAssertTrue(deliveryMapPage.isOfflineBannerDisplayed(), "OfflineBanner should appear when offline");
            if (deliveryMapPage.isOfflineBannerDisplayed()) {
                String banner = deliveryMapPage.getOfflineBannerMessage();
                softAssertTrue(
                        banner.contains("Offline") || banner.contains("Syncing"),
                        "OfflineBanner should display offline/pending/syncing status, got: " + banner
                );
            }
            setOfflineMode(false);
        }
        logPassWithScreenshot("Verified OfflineBanner & outbox state");
    }

    private void ensureAuthenticatedOnMap(String token, String driverName, String mobileNumber, String pin) {
        String effectiveToken = (token != null && !token.isBlank()) ? token.trim() : getContext().getDeliveryToken();
        if (effectiveToken != null && !effectiveToken.isBlank()) {
            pinLoginPage.openWithToken(effectiveToken);
            if (!getCurrentUrl().contains("/map/") && pinLoginPage.isLoaded()) {
                pinLoginPage.verifyDriverPin(driverName, mobileNumber, pin);
                pinLoginPage.isRedirectedToMap(effectiveToken);
            }
            deliveryMapPage.waitForRouteLoaded();
        } else {
            welcomePage.open();
            welcomePage.submitPinLogin(pin, driverName, mobileNumber);
            waitForUrlContains("/map/");
            deliveryMapPage.waitForRouteLoaded();
        }
    }

    private void setOfflineMode(boolean offline) {
        DevTools devTools = Driver.getDevTools();
        if (devTools != null) {
            try {
                devTools.send(new Command<>("Network.enable", Map.of()));
                Map<String, Object> params = new HashMap<>();
                params.put("offline", offline);
                params.put("latency", 0);
                params.put("downloadThroughput", offline ? 0 : -1);
                params.put("uploadThroughput", offline ? 0 : -1);
                devTools.send(new Command<>("Network.emulateNetworkConditions", params));
            } catch (Exception e) {
                logWarning("CDP network emulation skipped: " + e.getMessage());
            }
        }
        if (driver instanceof JavascriptExecutor js) {
            js.executeScript("window.dispatchEvent(new Event(arguments[0]));", offline ? "offline" : "online");
        }
    }

    private void setGeolocationOverrideIfSupported(double latitude, double longitude) {
        DevTools devTools = Driver.getDevTools();
        if (devTools != null) {
            try {
                Map<String, Object> params = new HashMap<>();
                params.put("latitude", latitude);
                params.put("longitude", longitude);
                params.put("accuracy", 10);
                devTools.send(new Command<>("Emulation.setGeolocationOverride", params));
            } catch (Exception e) {
                logWarning("CDP geolocation override skipped: " + e.getMessage());
            }
        }
    }
}

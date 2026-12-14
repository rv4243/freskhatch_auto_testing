package pages.beatplanning;

import config.FrameworkConstants;
import org.openqa.selenium.WebDriver;
import pages.common.HomePage;
import pages.common.LoginPage;
import utils.BasePage;
import verifiers.PdfDiffSidecar;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * End-to-end UI flow orchestrator for FreshKatch Beat Planning module.
 * Pure constructor: instantiates collaborators without performing browser actions.
 */
public class BeatPlanningFlow extends BasePage {

    private final LoginPage loginPage;
    private final DeliveryPlanQueuePage deliveryPlanQueuePage;
    private final BeatPlanSummaryPage beatPlanSummaryPage;
    private final PdfDiffSidecar pdfDiffSidecar;

    public BeatPlanningFlow(WebDriver driver) {
        super(driver);
        this.loginPage = new LoginPage(driver);
        this.deliveryPlanQueuePage = new DeliveryPlanQueuePage(driver);
        this.beatPlanSummaryPage = new BeatPlanSummaryPage(driver);
        this.pdfDiffSidecar = new PdfDiffSidecar();
    }

    public HomePage login(String username, String password) {
        return loginPage.loginAs(username, password);
    }

    public void generateDraftBeatsInPlanningQueue(Map<String, String> data) {
        deliveryPlanQueuePage.open();
        softAssertTrue(deliveryPlanQueuePage.isLoaded(), "Beat Plan Queue page should load");

        deliveryPlanQueuePage.switchTab(data.getOrDefault("TabName", "Delivery Planning"));
        deliveryPlanQueuePage.filterDeliveryPlanning(
                data.getOrDefault("CityFilter", ""),
                data.getOrDefault("DeliveryDate", ""));
        String searchQuery = data.getOrDefault("SearchQuery", "");
        String target = data.getOrDefault("PlanName", searchQuery);
        deliveryPlanQueuePage.search(searchQuery);

        softAssertTrue(deliveryPlanQueuePage.isPlanVisible(target),
                "Draft plan '" + target + "' should be visible in Delivery Planning tab");

        deliveryPlanQueuePage.generateBeatsForPlan(target);
        String toast = deliveryPlanQueuePage.getToastMessage();
        logInfo("Generate beats toast: " + toast);

        deliveryPlanQueuePage.switchTab("Beat Plans");
        deliveryPlanQueuePage.search(searchQuery);
        softAssertTrue(deliveryPlanQueuePage.isPlanVisible(target),
                "Generated beat plan '" + target + "' should appear in Beat Plans tab");
        logPassWithScreenshot("Generated draft beats for " + target);
    }

    public void movePlanToDelivery(Map<String, String> data) {
        deliveryPlanQueuePage.open();
        deliveryPlanQueuePage.switchTab(data.getOrDefault("TabName", "Beat Plans"));

        String searchQuery = data.getOrDefault("SearchQuery", "");
        String target = data.getOrDefault("CityFilter", searchQuery);
        deliveryPlanQueuePage.search(searchQuery);

        softAssertTrue(deliveryPlanQueuePage.isPlanVisible(target),
                "Plan '" + target + "' should be visible in Beat Plans tab");
        deliveryPlanQueuePage.movePlanToDelivery(target);
        logInfo("Move to Delivery toast: " + deliveryPlanQueuePage.getToastMessage());

        deliveryPlanQueuePage.switchTab("Beat Delivery");
        deliveryPlanQueuePage.search(searchQuery);
        softAssertTrue(deliveryPlanQueuePage.isPlanVisible(target),
                "Confirmed beat plan '" + target + "' should appear in Beat Delivery tab");
        logPassWithScreenshot("Moved beat plan to Beat Delivery for " + target);
    }

    public void verifyBeatDeliveryReportAndSummary(Map<String, String> data) {
        deliveryPlanQueuePage.open();
        deliveryPlanQueuePage.switchTab(data.getOrDefault("TabName", "Beat Delivery"));

        String searchQuery = data.getOrDefault("SearchQuery", "");
        String target = data.getOrDefault("CityFilter", searchQuery);
        deliveryPlanQueuePage.search(searchQuery);

        softAssertTrue(deliveryPlanQueuePage.isPlanVisible(target),
                "Plan '" + target + "' should be visible in Beat Delivery tab");
        deliveryPlanQueuePage.downloadBeatPlanReport(target);

        String pdfPathStr = data.getOrDefault("PdfReportPath", "");
        if (!pdfPathStr.isBlank()) {
            Path pdfPath = Paths.get(pdfPathStr);
            if (!pdfPath.isAbsolute()) {
                pdfPath = Paths.get(FrameworkConstants.getDownloadsDir()).resolve(pdfPathStr);
            }
            if (Files.exists(pdfPath)) {
                List<String> missing = pdfDiffSidecar.verifyContainsTokens(
                        pdfPath.toString(),
                        List.of(target, data.getOrDefault("HubName", "")));
                softAssertTrue(missing.isEmpty(), "PDF should contain expected tokens: " + missing);
            }
        }

        beatPlanSummaryPage.open();
        softAssertTrue(beatPlanSummaryPage.isLoaded(), "Beat Plans Summary page should load");
        beatPlanSummaryPage.search(searchQuery);
        softAssertTrue(beatPlanSummaryPage.isPlanPresent(target),
                "Plan '" + target + "' should appear in Beat Plans Summary");
        String expectedStatus = data.getOrDefault("ExpectedBeatStatus", "");
        if (!expectedStatus.isBlank()) {
            String rowText = beatPlanSummaryPage.getPlanRowText(target);
            softAssertTrue(rowText.contains(expectedStatus),
                    "Expected beat status '" + expectedStatus + "' in summary row: " + rowText);
        }
        logPassWithScreenshot("Beat Delivery report and Beat Summary verified for " + target);
    }
}

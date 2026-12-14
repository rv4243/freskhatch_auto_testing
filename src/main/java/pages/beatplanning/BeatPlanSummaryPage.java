package pages.beatplanning;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.common.ActionsComponent;
import pages.common.DataTableComponent;
import pages.common.ModalComponent;
import pages.common.NavigationComponent;
import utils.BasePage;

/**
 * Page Object for {@code BeatSummaryPage.vue} (/beat-planning/beat-summary).
 */
public class BeatPlanSummaryPage extends BasePage {

    private static final String SEARCH_PLACEHOLDER = "Search beat plans";
    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Beat Plans Summary']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final DataTableComponent dataTable;
    private final ModalComponent modal;

    public BeatPlanSummaryPage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.dataTable = new DataTableComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public BeatPlanSummaryPage open() {
        navigation.goToBeatSummary();
        waitForVisible(PAGE_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING, 10);
    }

    public BeatPlanSummaryPage switchTab(String tabPrefix) {
        actions.selectTab(tabPrefix);
        dataTable.waitForTableReady();
        return this;
    }

    public BeatPlanSummaryPage search(String query) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(SEARCH_PLACEHOLDER, query);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public boolean isPlanPresent(String identifier) {
        return dataTable.hasRowContaining(identifier);
    }

    public String getPlanRowText(String identifier) {
        return dataTable.getRowText(identifier);
    }

    public BeatPlanSummaryPage expandPlanBeats(String identifier) {
        dataTable.expandRow(identifier);
        return this;
    }

    public BeatPlanSummaryPage openViewOrders(String identifier) {
        dataTable.clickRowAction(identifier, "View Orders");
        waitForVisible(By.cssSelector("dialog[open]"));
        return this;
    }

    public BeatPlanSummaryPage downloadReport(String identifier) {
        dataTable.clickRowAction(identifier, "Download Report");
        waitForLoader();
        return this;
    }

    public void closeModal() {
        modal.closeModal();
    }

    public String getToastMessage() {
        return modal.waitForToastText();
    }
}

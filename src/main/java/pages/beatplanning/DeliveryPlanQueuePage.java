package pages.beatplanning;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.common.ActionsComponent;
import pages.common.DataTableComponent;
import pages.common.FilterPanelComponent;
import pages.common.ModalComponent;
import pages.common.NavigationComponent;
import utils.BasePage;

/**
 * Page Object for {@code DeliveryPlanPage.vue} and its tabs (/beat-planning).
 */
public class DeliveryPlanQueuePage extends BasePage {

    private static final String SEARCH_PLACEHOLDER = "Search orders";

    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Beat Plan Queue']");
    private static final By SHARE_PREVIEW_SEND_BTN = By.xpath(
            "//dialog[@open]//button[.//span[normalize-space()='Send'] or normalize-space()='Send']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final FilterPanelComponent filterPanel;
    private final DataTableComponent dataTable;
    private final ModalComponent modal;

    public DeliveryPlanQueuePage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.filterPanel = new FilterPanelComponent(driver);
        this.dataTable = new DataTableComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public DeliveryPlanQueuePage open() {
        navigation.goToBeatPlanningQueue();
        waitForVisible(PAGE_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING, 10);
    }

    public DeliveryPlanQueuePage switchTab(String tabPrefix) {
        actions.selectTab(tabPrefix);
        dataTable.waitForTableReady();
        return this;
    }

    public DeliveryPlanQueuePage search(String query) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(SEARCH_PLACEHOLDER, query);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public DeliveryPlanQueuePage filterDeliveryPlanning(String city, String deliveryDate) {
        if ((city == null || city.isBlank()) && (deliveryDate == null || deliveryDate.isBlank())) {
            return this;
        }
        filterPanel.selectCity(city)
                .setDeliveryDate(deliveryDate)
                .apply();
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isPlanVisible(String identifier) {
        return dataTable.hasRowContaining(identifier);
    }

    public int getVisiblePlanCount() {
        return dataTable.getRowCount();
    }

    public DeliveryPlanQueuePage generateBeatsForPlan(String planIdentifier) {
        dataTable.clickRowAction(planIdentifier, "Generate Beats");
        if (modal.isConfirmationBoxOpen()) {
            modal.confirmBoxProceed();
        }
        dataTable.waitForTableReady();
        return this;
    }

    public DeliveryPlanQueuePage movePlanToDelivery(String planIdentifier) {
        dataTable.clickRowAction(planIdentifier, "Move to Delivery");
        if (modal.isConfirmationBoxOpen()) {
            modal.confirmBoxProceed();
        }
        dataTable.waitForTableReady();
        return this;
    }

    public DeliveryPlanQueuePage downloadBeatPlanReport(String planIdentifier) {
        dataTable.clickRowAction(planIdentifier, "Download Report");
        if (modal.isConfirmationBoxOpen()) {
            modal.confirmBoxProceed();
        }
        waitForLoader();
        return this;
    }

    public DeliveryPlanQueuePage openShareBeatsPreview(String planIdentifier) {
        dataTable.clickRowAction(planIdentifier, "Share Beats");
        if (modal.isConfirmationBoxOpen()) {
            modal.confirmBoxProceed();
        }
        waitForLoader();
        return this;
    }

    public DeliveryPlanQueuePage confirmSendSharedBeats() {
        if (isDisplayed(SHARE_PREVIEW_SEND_BTN, 3)) {
            click(SHARE_PREVIEW_SEND_BTN);
            waitForLoader();
        }
        return this;
    }

    public DeliveryPlanQueuePage markPlanAsDelivered(String planIdentifier) {
        dataTable.clickRowAction(planIdentifier, "Mark as Delivered");
        if (modal.isConfirmationBoxOpen()) {
            modal.confirmBoxProceed();
        }
        dataTable.waitForTableReady();
        return this;
    }

    public DeliveryPlanQueuePage viewPlanDetails(String planIdentifier) {
        dataTable.clickRowAction(planIdentifier, "View");
        waitForVisible(By.cssSelector("dialog[open]"));
        return this;
    }

    public DeliveryPlanQueuePage expandPlanRow(String planIdentifier) {
        dataTable.expandRow(planIdentifier);
        return this;
    }

    public void closeModal() {
        modal.closeModal();
    }

    public String getToastMessage() {
        return modal.waitForToastText();
    }
}

package pages.postal;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.common.ActionsComponent;
import pages.common.DataTableComponent;
import pages.common.FilterPanelComponent;
import pages.common.ModalComponent;
import pages.common.NavigationComponent;
import utils.BasePage;

/**
 * Page Object for {@code PostalSummaryPage.vue} (/postal/summary).
 */
public class PostalSummaryPage extends BasePage {

    private static final String SEARCH_PLACEHOLDER = "Search orders";
    private static final By PAGE_HEADING = By.xpath("//h1[normalize-space()='Postal Summary']");
    private static final By MODAL_TITLE = By.xpath(
            "//dialog[@open]//h2[normalize-space()='Postal Order Details']");
    private static final By TRACKING_TIMELINE_HEADING = By.xpath(
            "//dialog[@open]//h4[normalize-space()='Shipment Timeline']");

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final FilterPanelComponent filterPanel;
    private final DataTableComponent dataTable;
    private final ModalComponent modal;

    public PostalSummaryPage(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.filterPanel = new FilterPanelComponent(driver);
        this.dataTable = new DataTableComponent(driver);
        this.modal = new ModalComponent(driver);
    }

    public PostalSummaryPage open() {
        navigation.goToPostalSummary();
        waitForVisible(PAGE_HEADING);
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_HEADING, 10);
    }

    public PostalSummaryPage search(String query) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(SEARCH_PLACEHOLDER, query);
            dataTable.waitForTableReady();
        }
        return this;
    }

    public PostalSummaryPage applyFilters(String businessName, String deliveryDate) {
        if ((businessName == null || businessName.isBlank())
                && (deliveryDate == null || deliveryDate.isBlank())) {
            return this;
        }
        filterPanel.selectBusiness(businessName)
                .setDeliveryDate(deliveryDate)
                .apply();
        dataTable.waitForTableReady();
        return this;
    }

    public boolean isOrderPresent(String orderNumber) {
        return dataTable.hasRowContaining(orderNumber);
    }

    public String getOrderRowText(String orderNumber) {
        return dataTable.getRowText(orderNumber);
    }

    public PostalSummaryPage openShipmentDetails(String orderNumber) {
        dataTable.clickRowAction(orderNumber, "View");
        waitForVisible(MODAL_TITLE);
        return this;
    }

    public boolean isShipmentTimelineDisplayed() {
        return isDisplayed(TRACKING_TIMELINE_HEADING, 5);
    }

    public void closeShipmentDetails() {
        modal.closeModal();
    }
}

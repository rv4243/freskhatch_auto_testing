package pages.common;

import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Reusable cross-module navigation, tab switching, filtering, and grid search flow.
 */
public class FindFlow extends BasePage {

    private final NavigationComponent navigation;
    private final ActionsComponent actions;
    private final FilterPanelComponent filters;
    private final DataTableComponent table;

    public FindFlow(WebDriver driver) {
        super(driver);
        this.navigation = new NavigationComponent(driver);
        this.actions = new ActionsComponent(driver);
        this.filters = new FilterPanelComponent(driver);
        this.table = new DataTableComponent(driver);
    }

    public FindFlow openRoute(String routePath) {
        navigation.navigateToRoute(routePath);
        table.waitForTableReady();
        return this;
    }

    public FindFlow switchTab(String tabLabelPrefix) {
        actions.selectTab(tabLabelPrefix);
        table.waitForTableReady();
        return this;
    }

    public FindFlow applyStandardFilters(String business, String deliveryDate, String city, String status) {
        if ((business == null || business.isBlank())
                && (deliveryDate == null || deliveryDate.isBlank())
                && (city == null || city.isBlank())
                && (status == null || status.isBlank())) {
            return this;
        }
        filters.selectBusiness(business)
                .setDeliveryDate(deliveryDate)
                .selectCity(city)
                .selectOrderStatus(status)
                .apply();
        table.waitForTableReady();
        return this;
    }

    public boolean findInTable(String searchPlaceholder, String query, String expectedRowText) {
        if (query != null && !query.isBlank()) {
            actions.searchByPlaceholder(searchPlaceholder, query);
        }
        table.waitForTableReady();
        return expectedRowText != null && !expectedRowText.isBlank()
                ? table.hasRowContaining(expectedRowText)
                : table.getRowCount() > 0;
    }
}

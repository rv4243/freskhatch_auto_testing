package pages.common;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.BasePage;

/**
 * Reusable wrapper for {@code FilterPanel.vue}.
 */
public class FilterPanelComponent extends BasePage {

    private static final By FILTER_TOGGLE_BTN = By.cssSelector("button[title='Filters']");
    private static final By CLOSE_FILTER_BTN = By.cssSelector("button[aria-label='Close filter']");
    private static final By BUSINESS_SELECT = By.xpath(
            "//div[.//label[contains(normalize-space(),'Business')]]//select");
    private static final By DELIVERY_DATE_INPUT = By.xpath(
            "//div[.//label[contains(normalize-space(),'Delivery Date')]]//input[@type='date']");
    private static final By CITY_SELECT = By.xpath(
            "//div[.//label[contains(normalize-space(),'City')]]//select");
    private static final By ORDER_STATUS_SELECT = By.xpath(
            "//div[.//label[contains(normalize-space(),'Order Status')]]//select");
    private static final By CUSTOMER_CATEGORY_SELECT = By.xpath(
            "//div[.//label[contains(normalize-space(),'Customer Category')]]//select");
    private static final By UNRESOLVED_DATES_CHECKBOX = By.xpath(
            "//label[contains(normalize-space(),'Unresolved Dates')]//input[@type='checkbox']");
    private static final By APPLY_BTN = By.xpath(
            "//button[.//span[normalize-space()='Apply'] or normalize-space()='Apply']");
    private static final By CLEAR_BTN = By.xpath(
            "//button[.//span[normalize-space()='Clear'] or normalize-space()='Clear']");

    public FilterPanelComponent(WebDriver driver) {
        super(driver);
    }

    public FilterPanelComponent openPanel() {
        if (!isDisplayed(APPLY_BTN, 1)) {
            click(FILTER_TOGGLE_BTN);
            waitForVisible(APPLY_BTN);
        }
        return this;
    }

    public FilterPanelComponent closePanel() {
        if (isDisplayed(CLOSE_FILTER_BTN, 1)) {
            click(CLOSE_FILTER_BTN);
        }
        return this;
    }

    public FilterPanelComponent selectBusiness(String businessName) {
        if (businessName != null && !businessName.isBlank()) {
            openPanel();
            selectByText(BUSINESS_SELECT, businessName);
        }
        return this;
    }

    public FilterPanelComponent setDeliveryDate(String yyyyMmDd) {
        if (yyyyMmDd != null && !yyyyMmDd.isBlank()) {
            openPanel();
            selectDate(DELIVERY_DATE_INPUT, yyyyMmDd);
        }
        return this;
    }

    public FilterPanelComponent selectCity(String cityName) {
        if (cityName != null && !cityName.isBlank()) {
            openPanel();
            selectByText(CITY_SELECT, cityName);
        }
        return this;
    }

    public FilterPanelComponent selectOrderStatus(String status) {
        if (status != null && !status.isBlank()) {
            openPanel();
            selectByText(ORDER_STATUS_SELECT, status);
        }
        return this;
    }

    public FilterPanelComponent selectCustomerCategory(String categoryLabel) {
        if (categoryLabel != null && !categoryLabel.isBlank()) {
            openPanel();
            selectByText(CUSTOMER_CATEGORY_SELECT, categoryLabel);
        }
        return this;
    }

    public FilterPanelComponent setUnresolvedDates(boolean checked) {
        openPanel();
        WebElement checkbox = waitForVisible(UNRESOLVED_DATES_CHECKBOX);
        if (checkbox.isSelected() != checked) {
            click(UNRESOLVED_DATES_CHECKBOX);
        }
        return this;
    }

    public void apply() {
        click(APPLY_BTN);
        waitForLoader();
    }

    public void clear() {
        openPanel();
        click(CLEAR_BTN);
        waitForLoader();
    }
}

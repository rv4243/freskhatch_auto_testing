package pages.common;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.BasePage;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable wrapper for FreshKatch {@code DataTable.vue}.
 */
public class DataTableComponent extends BasePage {

    private static final By TABLE_LOADING_SPINNER = By.cssSelector("[aria-busy='true'] .animate-spin");
    private static final By HEADER_CELLS = By.cssSelector("table thead th");
    private static final By DATA_ROWS = By.xpath(
            "//table/tbody/tr[not(td[contains(normalize-space(),'No data available')])]"
    );
    private static final By EMPTY_STATE_CELL = By.xpath(
            "//table/tbody/tr/td[contains(normalize-space(),'No data available to display.')]"
    );
    private static final By HEADER_SELECT_ALL = By.cssSelector(
            "table thead input[aria-label='Select all rows on page'], table thead input[type='checkbox']"
    );
    private static final By FIRST_PAGE_BTN = By.cssSelector("button[title='First Page']");
    private static final By PREV_PAGE_BTN = By.cssSelector("button[title='Previous Page']");
    private static final By NEXT_PAGE_BTN = By.cssSelector("button[title='Next Page']");
    private static final By LAST_PAGE_BTN = By.cssSelector("button[title='Last Page']");
    private static final By PAGE_COUNTER = By.xpath(
            "//span[contains(normalize-space(),'Page ') and contains(normalize-space(),' of ')]"
    );

    public DataTableComponent(WebDriver driver) {
        super(driver);
    }

    public void waitForTableReady() {
        waitForInvisible(TABLE_LOADING_SPINNER);
        waitForLoader();
    }

    public List<String> getColumnHeaders() {
        waitForTableReady();
        List<WebElement> headers = driver.findElements(HEADER_CELLS);
        List<String> labels = new ArrayList<>();
        for (WebElement header : headers) {
            String text = header.getText().trim();
            if (!text.isEmpty()) {
                labels.add(text);
            }
        }
        return labels;
    }

    public int getRowCount() {
        waitForTableReady();
        return driver.findElements(DATA_ROWS).size();
    }

    public boolean isEmpty() {
        waitForTableReady();
        return isDisplayed(EMPTY_STATE_CELL, 2) || getRowCount() == 0;
    }

    public boolean hasRowContaining(String text) {
        waitForTableReady();
        return isDisplayed(rowByText(text), 5);
    }

    public String getRowText(String rowIdentifier) {
        waitForTableReady();
        return getText(rowByText(rowIdentifier));
    }

    public List<String> getAllRowTexts() {
        waitForTableReady();
        List<WebElement> rows = driver.findElements(DATA_ROWS);
        List<String> texts = new ArrayList<>();
        for (WebElement row : rows) {
            texts.add(row.getText().trim());
        }
        return texts;
    }

    public void selectRow(String rowIdentifier) {
        waitForTableReady();
        By checkbox = By.xpath(
                "//table/tbody/tr[contains(normalize-space(),'" + escapeXpath(rowIdentifier)
                        + "')]//input[@type='checkbox']"
        );
        WebElement el = waitForClickable(checkbox);
        if (!el.isSelected()) {
            click(checkbox);
        }
    }

    public void toggleSelectAllOnPage() {
        waitForTableReady();
        click(HEADER_SELECT_ALL);
    }

    public void expandRow(String rowIdentifier) {
        waitForTableReady();
        By expandArrow = By.xpath(
                "//table/tbody/tr[contains(normalize-space(),'" + escapeXpath(rowIdentifier)
                        + "')]//span[normalize-space()='▶']"
        );
        if (isDisplayed(expandArrow, 3)) {
            click(expandArrow);
        }
    }

    public void clickRowAction(String rowIdentifier, String actionTitle) {
        waitForTableReady();
        By actionBtn = By.xpath(
                "//table/tbody/tr[contains(normalize-space(),'" + escapeXpath(rowIdentifier)
                        + "')]//button[@title='" + escapeXpath(actionTitle) + "']"
        );
        click(actionBtn);
    }

    public String getPageIndicatorText() {
        return isDisplayed(PAGE_COUNTER, 3) ? getText(PAGE_COUNTER) : "";
    }

    public void goToNextPage() {
        click(NEXT_PAGE_BTN);
        waitForTableReady();
    }

    public void goToPreviousPage() {
        click(PREV_PAGE_BTN);
        waitForTableReady();
    }

    public void goToFirstPage() {
        click(FIRST_PAGE_BTN);
        waitForTableReady();
    }

    public void goToLastPage() {
        click(LAST_PAGE_BTN);
        waitForTableReady();
    }

    private By rowByText(String text) {
        return By.xpath(
                "//table/tbody/tr[not(td[contains(normalize-space(),'No data available')])"
                        + " and contains(normalize-space(),'" + escapeXpath(text) + "')]"
        );
    }

    private String escapeXpath(String value) {
        return value == null ? "" : value.replace("'", "\\'");
    }
}

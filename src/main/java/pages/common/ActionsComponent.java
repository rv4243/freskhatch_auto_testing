package pages.common;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Reusable page-level UI actions (tabs, search inputs, BaseButton/BaseInput/BaseInputSelect helpers).
 */
public class ActionsComponent extends BasePage {

    public ActionsComponent(WebDriver driver) {
        super(driver);
    }

    public void selectTab(String tabLabelPrefix) {
        By tabLocator = By.xpath(
                "//button[contains(normalize-space(),'" + tabLabelPrefix + "')]"
        );
        click(tabLocator);
        waitForLoader();
    }

    public boolean isTabSelected(String tabLabelPrefix) {
        By tabLocator = By.xpath(
                "//button[contains(normalize-space(),'" + tabLabelPrefix + "')]"
        );
        String classes = getAttribute(tabLocator, "class");
        return classes != null && classes.contains("border-blue-500");
    }

    public void searchByPlaceholder(String placeholder, String query) {
        By searchInput = By.cssSelector("input[placeholder='" + placeholder + "']");
        clearAndType(searchInput, query);
        pressKey(searchInput, Keys.ENTER);
        waitForLoader();
    }

    public void clickButton(String buttonLabel) {
        By button = By.xpath(
                "//button[.//span[normalize-space()='" + buttonLabel + "'] or normalize-space()='" + buttonLabel + "']"
        );
        click(button);
    }

    public boolean isButtonEnabled(String buttonLabel) {
        By button = By.xpath(
                "//button[.//span[normalize-space()='" + buttonLabel + "'] or normalize-space()='" + buttonLabel + "']"
        );
        return uiActions.isEnabled(button);
    }

    public void fillInputByLabel(String label, String value) {
        By input = By.xpath(
                "//div[.//label[contains(normalize-space(),'" + label + "')]]//input"
        );
        clearAndType(input, value);
    }

    public void selectOptionByLabel(String label, String visibleText) {
        By select = By.xpath(
                "//div[.//label[contains(normalize-space(),'" + label + "')]]//select"
        );
        selectByText(select, visibleText);
    }

    public void fillDateByLabel(String label, String yyyyMmDd) {
        By dateInput = By.xpath(
                "//div[.//label[contains(normalize-space(),'" + label + "')]]//input[@type='date']"
        );
        selectDate(dateInput, yyyyMmDd);
    }
}

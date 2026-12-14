package pages.common;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.BasePage;

/**
 * Reusable wrapper for {@code BaseModal.vue}, {@code BaseConfirm.vue}, and {@code ConfirmationBox.vue}.
 */
public class ModalComponent extends BasePage {

    private static final By ACTIVE_DIALOG = By.cssSelector("dialog[open], dialog#edit-modal");
    private static final By DIALOG_TITLE = By.cssSelector("dialog[open] h2, dialog#edit-modal h2");
    private static final By DIALOG_CLOSE_ICON = By.cssSelector(
            "dialog[open] button[aria-label='Close dialog'], dialog#edit-modal button[aria-label='Close dialog']");
    private static final By BASE_CONFIRM_PROCEED = By.xpath(
            "//dialog[@open]//button[.//span[normalize-space()='Yes, Proceed'] or normalize-space()='Yes, Proceed']");
    private static final By CONFIRM_BOX = By.cssSelector("div.modal-overlay div.modal");
    private static final By CONFIRM_BOX_PROCEED = By.cssSelector("div.modal-overlay button.btn.ignore");
    private static final By CONFIRM_BOX_CANCEL = By.cssSelector("div.modal-overlay button.btn.cancel");
    private static final By TOAST_BODY = By.cssSelector(".Toastify__toast-body");

    public ModalComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isModalOpen() {
        return isDisplayed(ACTIVE_DIALOG, 5);
    }

    public String getModalTitle() {
        waitForVisible(DIALOG_TITLE);
        return getText(DIALOG_TITLE);
    }

    public void closeModal() {
        if (isDisplayed(DIALOG_CLOSE_ICON, 2)) {
            click(DIALOG_CLOSE_ICON);
            waitForInvisible(ACTIVE_DIALOG);
        }
    }

    public void clickModalButton(String label) {
        By btn = By.xpath(
                "//dialog[@open]//button[.//span[normalize-space()='" + label + "'] or normalize-space()='" + label + "']"
        );
        click(btn);
    }

    public void confirmBaseConfirm() {
        waitForVisible(BASE_CONFIRM_PROCEED);
        click(BASE_CONFIRM_PROCEED);
        waitForLoader();
    }

    public boolean isConfirmationBoxOpen() {
        return isDisplayed(CONFIRM_BOX, 5);
    }

    public void confirmBoxProceed() {
        waitForVisible(CONFIRM_BOX_PROCEED);
        click(CONFIRM_BOX_PROCEED);
        waitForInvisible(CONFIRM_BOX);
        waitForLoader();
    }

    public void confirmBoxCancel() {
        waitForVisible(CONFIRM_BOX_CANCEL);
        click(CONFIRM_BOX_CANCEL);
        waitForInvisible(CONFIRM_BOX);
    }

    public String waitForToastText() {
        if (isDisplayed(TOAST_BODY, 8)) {
            return getText(TOAST_BODY);
        }
        return "";
    }
}

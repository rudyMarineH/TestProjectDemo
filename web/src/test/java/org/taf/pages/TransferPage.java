package org.taf.pages;

import com.microsoft.playwright.Page;

public class TransferPage {

    private final Page page;

    public TransferPage(Page page) {
        this.page = page;
    }

    private void selectFromAccount(String accountId) {
        page.getByTestId("from-account").selectOption(accountId);
    }

    private void fillToAccount(String accountId) {
        page.getByTestId("to-account").fill(accountId);
    }

    private void fillAmount(String amount) {
        page.getByTestId("transfer-amount").fill(amount);
    }

    public void submit() {
        page.getByTestId("transfer-btn").click();
    }

    public void transfer(String fromAccountId, String toAccountId, String amount) {
        selectFromAccount(fromAccountId);
        fillToAccount(toAccountId);
        fillAmount(amount);
        submit();
    }

    public boolean isSuccessVisible() {
        page.locator("[data-testid='transfer-success'],[data-testid='transfer-error']")
                .first()
                .waitFor(new com.microsoft.playwright.Locator.WaitForOptions().setTimeout(15000));
        return page.getByTestId("transfer-success").isVisible();
    }
}

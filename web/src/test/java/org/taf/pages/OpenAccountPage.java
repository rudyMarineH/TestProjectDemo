package org.taf.pages;

import com.microsoft.playwright.Page;

public class OpenAccountPage {

    private final Page page;

    public OpenAccountPage(Page page) {
        this.page = page;
    }

    private void clickOpenAccount() {
        page.getByTestId("open-account-btn").click();
    }

    private void selectAccountType(String type) {
        page.getByTestId("account-type-select").selectOption(type);
    }

    private void confirmOpen() {
        page.getByTestId("confirm-open-btn").click();
    }

    public void openAccount(String type) {
        clickOpenAccount();
        selectAccountType(type);
        confirmOpen();
    }

    public boolean isSuccessVisible() {
        return page.getByTestId("account-msg").getAttribute("class").contains("success-msg");
    }

    public boolean isErrorVisible() {
        return page.getByTestId("account-msg").getAttribute("class").contains("error-msg");
    }
}

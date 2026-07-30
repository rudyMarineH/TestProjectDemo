package org.taf.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;

public class LoginPage {

    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    public void fillCredentials(String email, String password) {
        page.getByTestId("email-input").fill(email);
        page.getByTestId("password-input").fill(password);
    }

    public void submit() {
        page.getByTestId("login-btn").click();
    }

    public void loginAs(String email, String password) {
        fillCredentials(email, password);
        submit();
        page.waitForURL(url -> !url.contains("login"));
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    public boolean isErrorDisplayed() {
        try {
            // login-error renders asynchronously after the API responds;
            // if login succeeded instead (e.g. Bug 1: auth bypass), the element never appears
            page.getByTestId("login-error").waitFor(new Locator.WaitForOptions().setTimeout(5000));
            return page.getByTestId("login-error").isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isVisible() {
        return page.getByTestId("email-input").isVisible();
    }
}

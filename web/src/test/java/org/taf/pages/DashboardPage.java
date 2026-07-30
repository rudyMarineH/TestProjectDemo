package org.taf.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class DashboardPage {

    private final Page page;

    public DashboardPage(Page page) {
        this.page = page;
    }

    public boolean hasAccountInfo() {
        return page.getByTestId("total-balance").isVisible();
    }

    // Waits for accounts to render (async API load), then filters by type text
    public boolean isAccountTypeVisible(String type) {
        page.locator("[data-testid^='account-']").first()
                .waitFor(new Locator.WaitForOptions().setTimeout(10000));
        Locator card = page.locator("[data-testid^='account-']")
                .filter(new Locator.FilterOptions().setHasText(type));
        return card.count() > 0 && card.first().isVisible();
    }

    // data-testid="balance-{accountId}" — rendered only after API returns accounts
    public boolean isBalanceVisibleForAccount(String accountId) {
        Locator loc = page.getByTestId("balance-" + accountId);
        loc.waitFor(new Locator.WaitForOptions().setTimeout(10000));
        return loc.isVisible();
    }

    // Use "nav a[href]" so we click the React Router Link element directly (client-side nav,
    // auth state preserved). Scoping to <nav> avoids matching dashboard quick-action links
    // that share the same href (e.g. two a[href='/transfer'] on the dashboard page).

    public void goToTransactions(String accountId) {
        page.getByTestId("txns-" + accountId).click();
        page.waitForURL("**/transactions");
    }

    public void goToTransfers() {
        page.locator("nav a[href='/transfer']").click();
        page.waitForURL("**/transfer");
    }

    public void goToCards() {
        page.locator("nav a[href='/cards']").click();
        page.waitForURL("**/cards");
    }

    public void goToAccounts() {
        page.locator("nav a[href='/accounts']").click();
        page.waitForURL("**/accounts");
    }

    public void clickLogout() {
        page.getByTestId("logout-btn").click();
        page.waitForURL("**/login");
    }
}

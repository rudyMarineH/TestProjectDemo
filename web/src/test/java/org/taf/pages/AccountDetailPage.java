package org.taf.pages;

import com.microsoft.playwright.Page;

import java.util.List;

public class AccountDetailPage {

    private final Page page;

    public AccountDetailPage(Page page) {
        this.page = page;
    }

    public boolean isBalanceVisible() {
        return page.getByTestId("account-balance").isVisible();
    }

    // data-testid="sort-select"
    public void selectSort(String sortValue) {
        page.getByTestId("sort-select").selectOption(sortValue);
    }

    // data-testid="type-filter"
    // Transaction rows: data-testid="txn-{id}"; date is in the first <td>
    // Locale format is "Jan 1, 2024" — compare as strings after sort
    public List<String> getTransactionDates() {
        return page.locator("[data-testid^='txn-'] td:first-child").allTextContents();
    }
}

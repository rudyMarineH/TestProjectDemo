package org.taf.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CardsPage {

    private final Page page;

    public CardsPage(Page page) {
        this.page = page;
    }

    public void waitForCardsLoaded() {
        page.locator("[data-testid^='card-']").first()
                .waitFor(new Locator.WaitForOptions().setTimeout(10000));
    }

    private String getCardStatus(String cardId) {
        return page.getByTestId("card-status-" + cardId).textContent().trim().toLowerCase();
    }

    public boolean isCardBlocked(String cardId) {
        return getCardStatus(cardId).contains("blocked");
    }

    public void waitForBlockedStatus(String cardId) {
        page.getByTestId("card-status-" + cardId)
                .filter(new Locator.FilterOptions().setHasText("blocked"))
                .waitFor(new Locator.WaitForOptions().setTimeout(10000));
    }

    public void blockCard(String cardId) {
        page.getByTestId("block-" + cardId).click();
    }

    public boolean isSpendButtonVisible(String cardId) {
        return page.getByTestId("spend-" + cardId).isVisible();
    }
}

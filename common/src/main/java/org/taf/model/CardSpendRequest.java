package org.taf.model;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class CardSpendRequest {
    private double amount;
    private String merchant;
    private String currency;
}

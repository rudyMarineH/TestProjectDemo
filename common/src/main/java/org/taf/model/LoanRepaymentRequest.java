package org.taf.model;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class LoanRepaymentRequest {
    private String accountId;
    private double amount;
}

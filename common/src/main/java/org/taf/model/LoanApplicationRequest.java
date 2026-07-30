package org.taf.model;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class LoanApplicationRequest {
    private int amount;
    private int termMonths;
}

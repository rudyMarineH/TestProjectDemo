package org.taf.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransferRequest {
    private String fromAccountId;
    private String toAccountId;
    private double amount;
    private String description;
}

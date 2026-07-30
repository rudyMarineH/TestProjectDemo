package org.taf.model;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class KycUpdateRequest {
    private String kycStatus;
}

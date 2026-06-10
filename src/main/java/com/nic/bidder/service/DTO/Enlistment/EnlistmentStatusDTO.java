package com.nic.bidder.service.DTO.Enlistment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnlistmentStatusDTO {
    private Long applicationId;
    private String applicationUUID;
    private String applicationNo;
    private String applicationStatus;
    private Long isVerified;
    private Long verifierId;
    private String verifierName;
    private LocalDateTime verifiedDate;
    private String remarks;
    private String vendorId;
}

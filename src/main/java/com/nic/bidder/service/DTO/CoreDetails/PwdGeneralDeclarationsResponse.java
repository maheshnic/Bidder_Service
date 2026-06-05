package com.nic.bidder.service.DTO.CoreDetails;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PwdGeneralDeclarationsResponse {

    private Long id;

    private Long bidderId;

    private Boolean alreadyEnlistedWithPwd;

    private Boolean nearRelativeWorkingInPwd;

    private Integer totalTechnicalStaff;

    private Integer graduateEngineers;

    private Integer diplomaEngineers;
}

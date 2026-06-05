package com.nic.bidder.service.DTO.CoreDetails;
import lombok.Data;

@Data
public class PwdGeneralDeclarationsRequest {

    private Long bidderId;

    private Boolean alreadyEnlistedWithPwd;

    private Boolean nearRelativeWorkingInPwd;

    private Integer totalTechnicalStaff;

    private Integer graduateEngineers;

    private Integer diplomaEngineers;
}

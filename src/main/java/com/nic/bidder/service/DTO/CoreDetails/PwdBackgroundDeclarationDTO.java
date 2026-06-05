package com.nic.bidder.service.DTO.CoreDetails;
import lombok.Data;



@Data
public class PwdBackgroundDeclarationDTO {
    private Long id;
    private Long applicationId;
    private String applicationUuid;
    private String applicationNo;

    private Boolean dismissedGovernmentServant;
    private String dismissedGovernmentServantRemarks;


    private Boolean removedFromApprovedContractorList;
    private String removedFromApprovedContractorListRemarks;

    private Boolean demotedToLowerClassContractor;
    private String demotedToLowerClassContractorRemarks;

    private Boolean buisnessBannedOrSuspended;
    private String buisnessBannedOrSuspendedRemarks;

    private Boolean convictedByCourt;
    private String convictedByCourtRemarks;

    private Boolean retiredEngineerWithinTwoYears;
    private String retiredEngineerWithinTwoYearsRemarks;

    private Boolean directorOrPartnerOtherEnlistedFirm;
    private String directorOrPartnerOtherEnlistedFirmRemarks;

    private Boolean memberOfParliamentOrMla;
    private String memberOfParliamentOrMlaRemarks;
}

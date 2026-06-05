package com.nic.bidder.service.Entity.Application;
import lombok.Data;
import jakarta.persistence.*;
import lombok.Data;



@Entity
@Data
@Table(
    schema = "application",
    name = "background_declaration"
)
public class PwdBackgroundDeclaration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

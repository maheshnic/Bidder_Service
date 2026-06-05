package com.nic.bidder.service.Entity.Application;
import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
import lombok.Data;
import jakarta.persistence.*;



@Entity
@Data
@Table(
    schema = "application",
    name = "background_declaration"
)
public class PwdBackgroundDeclaration extends BaseEntity{
    // @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    // private Users userId;


    

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;


    @Column(name = "dismissed_government_servant")
    private Boolean dismissedGovernmentServant;

    @Column(name = "dismissed_government_servant_remarks")
    private String dismissedGovernmentServantRemarks;

    @Column(name = "removed_from_approved_contractor_list")
    private Boolean removedFromApprovedContractorList;

    @Column(name = "removed_from_approved_contractor_list_remarks")
    private String removedFromApprovedContractorListRemarks;

    @Column(name = "demoted_to_lower_class_contractor")
    private Boolean demotedToLowerClassContractor;

    @Column(name = "demoted_to_lower_class_contractor_remarks")
    private String demotedToLowerClassContractorRemarks;

    @Column(name = "buisness_banned_or_suspended")
    private Boolean buisnessBannedOrSuspended;

    @Column(name = "buisness_banned_or_suspended_remarks")
    private String buisnessBannedOrSuspendedRemarks;

    @Column(name = "convicted_by_court")
    private Boolean convictedByCourt;

    @Column(name = "convicted_by_court_remarks")
    private String convictedByCourtRemarks;

    @Column(name = "retired_engineer_within_two_years")
    private Boolean retiredEngineerWithinTwoYears;

    @Column(name = "retired_engineer_within_two_years_remarks")
    private String retiredEngineerWithinTwoYearsRemarks;

    @Column(name = "director_or_partner_other_enlisted_firm")
    private Boolean directorOrPartnerOtherEnlistedFirm;

    @Column(name = "director_or_partner_other_enlisted_firm_remarks")
    private String directorOrPartnerOtherEnlistedFirmRemarks;

    @Column(name = "member_of_parliament_or_mla")
    private Boolean memberOfParliamentOrMla;

    @Column(name = "member_of_parliament_or_mla_remarks")
    private String memberOfParliamentOrMlaRemarks;

}

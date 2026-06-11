package com.nic.bidder.service.Entity.EBGInitiate;

import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "initiate", schema = "ebg_initiate")
public class Initiate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @Column(name = "enlist_application_id", nullable = false)
    private Long enlistApplicationId;

    @Column(name = "enlist_application_uuid", nullable = false)
    private String enlistApplicationUuid;

    @Column(name = "enlist_application_no", nullable = false)
    private String enlistApplicationNo;

    @Column(name = "initiate_uuid", nullable = false)
    private String initiateUuid;

    @Column(name = "vendor_code")
    private String vendorCode;

    @Column(name = "order_type")
    private String orderType;

    @Column(name = "order_reference")
    private String orderReference;

    @Column(name = "tender_id")
    private String tenderId;

    @Column(name = "tender_date", nullable = false)
    private LocalDate tenderDate;

    @Column(name = "nature_of_entity", nullable = false)
    private Long natureOfEntity;

    @Column(name = "guarantee_amount")
    private String guaranteeAmount;

    @Column(name = "guarantee_amount_word", columnDefinition = "TEXT")
    private String guaranteeAmountWord;

    @Column(name = "business_unit_code")
    private String businessUnitCode;

    @Column(name = "relationship")
    private String relationship;

    @Column(name = "portal_id")
    private String portalId;

    @Column(name = "ebg_challan_no")
    private String ebgChallanNo;

    @Column(name = "contact_reference_no")
    private String contactRefNo;

    @Column(name = "ebg_generated_on", nullable = false)
    private LocalDateTime ebgGeneratedOn;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "claim_expiry_date")
    private LocalDate claimExpiryDate;

    @Column(name = "ebg_challan_doc_uuid")
    private String ebgChallanDocUuid;
}

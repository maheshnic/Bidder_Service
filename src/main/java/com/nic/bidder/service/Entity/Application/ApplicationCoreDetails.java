package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "applicant_core_details", schema = "application")
public class ApplicationCoreDetails extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "class_of_contractor")
    private Long classOfContractor;

    @Column(name = "applicant_name")
    private String applicantName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "father_name")
    private String fatherName;

    @Column(name = "pan_number", length = 20)
    private String panNumber;

    @Column(name = "nature_of_entity")
    private Long natureOfEntity;

    @Column(name = "firm_name", columnDefinition = "TEXT")
    private String firmName;

    @Column(name = "applied_as")
    private Long appliedAs;

    @Column(name = "trade_licence_no", length = 20)
    private String tradeLicenceNo;

    @Column(name = "gst_number", length = 99)
    private String gstNumber;

    @Column(name = "registration_no", length = 20)
    private String registrationNo;

    @Column(name = "is_outside_tripura", nullable = false)
    private Boolean isOutsideTripura = Boolean.FALSE;

    @Column(name = "has_power_of_attorney", nullable = false)
    private Boolean hasPowerOfAttorney = Boolean.FALSE;

    @Column(name = "mobile_number")
    private String mobileNumber;

    @Column(name = "email_address")
    private String emailAddress;

    @Column(name = "is_draft")
    private Boolean isDraft = Boolean.TRUE;

    @Column(name = "final_status", length = 50)
    private String finalStatus = "DRAFT";

    @Column(name = "is_submitted", nullable = false)
    private Boolean isSubmitted = Boolean.FALSE;
}

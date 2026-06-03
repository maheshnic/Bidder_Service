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
@Table(
        name = "applicant_core_details",
        schema = "application",
        uniqueConstraints = @UniqueConstraint(name = "uk_application_core_details_pan_number", columnNames = "pan_number")
)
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

    @Column(name = "class_of_contractor", nullable = false)
    private Long classOfContractor;

    @Column(name = "applicant_name", nullable = false)
    private String applicantName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "father_name")
    private String fatherName;

    @Column(name = "pan_number", length = 20, nullable = false)
    private String panNumber;

    @Column(name = "nature_of_entity", nullable = false)
    private Long natureOfEntity;

    @Column(name = "contractor_firm_name", columnDefinition = "TEXT", nullable = false)
    private String ContractorOrFirmName;

    @Column(name = "applied_as")
    private Long appliedAs;

    @Column(name = "trade_licence_no", length = 20)
    private String tradeLicenceNo;

    @Column(name = "registration_no", length = 20)
    private String registrationNo;

    @Column(name = "gst_number", length = 99)
    private String gstNumber;

    @Column(name = "is_outside_tripura", nullable = false)
    private Boolean isOutsideTripura = Boolean.FALSE;

    @Column(name = "has_power_of_attorney")
    private Boolean hasPowerOfAttorney = Boolean.FALSE;

    @Column(name = "mobile_number", nullable = false)
    private String mobileNumber;

    @Column(name = "email_address", nullable = false)
    private String emailAddress;

    @Column(name = "final_status", length = 50)
    private String finalStatus = "DRAFT";

    @Column(name = "is_submitted", nullable = false)
    private Boolean isSubmitted = Boolean.FALSE;
}

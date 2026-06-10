package com.nic.bidder.service.Entity.Enlistment;

import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
import jakarta.persistence.*;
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
@Table(
        name = "enlistment_applicant_details",
        schema = "enlistment",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_enlistment_application_uuid", columnNames = "application_uuid"),
                @UniqueConstraint(name = "uk_enlistment_pan", columnNames = "pan_number")
        }
)
public class EnlistmentDetails extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "vendor_code")
    private String vendorCode;

    @Column(name = "class_of_contractor", nullable = false)
    private Long classOfContractor;

    @Column(name = "applicant_name", nullable = false)
    private String applicantName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "father_name")
    private String fatherName;

    @Column(name = "enlistment_number", nullable = false)
    private String enlistmentNumber;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "pan_number", length = 20, nullable = false)
    private String panNumber;

    @Column(name = "aadhaar_number", length = 20, nullable = false)
    private String aadhaarNumber;

    @Column(name = "gst_number", length = 99)
    private String gstNumber;

    @Column(name = "is_outside_tripura", nullable = false)
    private Boolean isOutsideTripura = Boolean.FALSE;

    @Column(name = "mobile_number", nullable = false)
    private String mobileNumber;

    @Column(name = "email_address", nullable = false)
    private String emailAddress;

    @Column(name = "is_submitted", nullable = false)
    private Boolean isSubmitted = Boolean.FALSE;

    @Column(name = "submitted_on")
    private LocalDateTime submittedOn;

    @Column(name = "is_verified")
    private Long isVerified;

    @Column(name = "verifier_id")
    private Long verifierId;

    @Column(name = "verifier_name")
    private String verifierName;

    @Column(name = "verified_on")
    private LocalDateTime verifiedOn;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "send_to_approver", nullable = false)
    private Boolean SendForVerification = Boolean.FALSE;

    @Column(name = "application_status", length = 50)
    private String applicationStatus = "PENDING";

    @Column(name = "department_sync_status", length = 20)
    private String departmentSyncStatus = "PENDING";

    @Column(name = "department_sync_attempts", nullable = false)
    private Long departmentSyncAttempts = 0L;

    @Column(name = "department_sync_last_error", columnDefinition = "TEXT")
    private String departmentSyncLastError;

    @Column(name = "department_synced_on")
    private LocalDateTime departmentSyncedOn;

    @Column(name = "pan_card_doc", nullable = false)
    private Boolean panCard = Boolean.FALSE;

    @Column(name = "aadhaar_card_doc", nullable = false)
    private Boolean aadhaarCard = Boolean.FALSE;

    @Column(name = "bank_passbook", nullable = false)
    private Boolean bankPassbook = Boolean.FALSE;

    @Column(name = "enlistment_doc", nullable = false)
    private Boolean enlistmentDocument = Boolean.FALSE;
}

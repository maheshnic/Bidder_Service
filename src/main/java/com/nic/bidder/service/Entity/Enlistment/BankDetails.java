package com.nic.bidder.service.Entity.Enlistment;

import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bank_details", schema = "enlistment")
public class BankDetails extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private EnlistmentDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "bank_id")
    private Long bankId;

    @Column(name = "bank_name", nullable = false)
    private String bankName;

    @Column(name = "bank_account_number", nullable = false)
    private String bankAccountNumber;

    @Column(name = "ifsc_code", nullable = false)
    private String ifscCode;

    @Column(name = "bank_branch_name", nullable = false)
    private String bankBranchName;

    @Column(name = "account_holder_name", nullable = false)
    private String accountHolderName;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = Boolean.FALSE;
}

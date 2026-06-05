package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "annexure_iv_client_certificate",
        schema = "application"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder



public class AnnexureIVClientCertificate extends BaseEntity {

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

    @Column(name = "work_name")
    private String workName;

    @Column(name = "agreement_no")
    private String agreementNo;

    @Column(name = "agreement_date")
    private LocalDate agreementDate;

    @Column(name = "agreement_amount")
    private BigDecimal agreementAmount;

    @Column(name = "commencement_date")
    private LocalDate commencementDate;

    @Column(name = "stipulated_completion_date")
    private LocalDate stipulatedCompletionDate;

    @Column(name = "actual_completion_date")
    private LocalDate actualCompletionDate;

    @Column(name = "compensation_levied", columnDefinition = "TEXT")
    private String compensationLevied;

    @Column(name = "gross_amount_completed_and_paid")
    private BigDecimal grossAmountCompletedAndPaid;

    @Column(name = "authority_name_and_address", columnDefinition = "TEXT")
    private String authorityNameAndAddress;

    @Column(name = "overall_grade")
    private String overallGrade;

    @Column(name = "internal_electrical_installation_included")
    private String internalElectricalInstallationIncluded;

    @Column(name = "em_services_included")
    private String emServicesIncluded;
}

package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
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

    @Column(name = "user_id", nullable = false)
    private Long userId;

    private String workName;

    private String agreementNo;

    private LocalDate agreementDate;

    private BigDecimal agreementAmount;

    private LocalDate commencementDate;

    private LocalDate stipulatedCompletionDate;

    private LocalDate actualCompletionDate;

    @Column(length = 1000)
    private String compensationLevied;

    private BigDecimal grossAmountCompletedAndPaid;

    @Column(length = 2000)
    private String authorityNameAndAddress;

    private String overallGrade;

    private String internalElectricalInstallationIncluded;

    private String emServicesIncluded;
}

package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(schema = "application", name = "pwd_banker_certificate")
public class PwdBankerCertificate extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "bank_certificate_no")
    private String bankCertificateNo;

    @Column(name = "issued_date")
    private LocalDate issuedDate;

    @Column(name = "certificate_amount")
    private BigDecimal certificateAmount;
}

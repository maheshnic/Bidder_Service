package com.nic.bidder.service.Entity.Application;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
@Table(
        schema = "application",
        name = "pwd_banker_certificate"
)
public class PwdBankerCertificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long applicationId;

    private String applicationUuid;

    private String applicationNo;

    private String bankName;

    private String bankCertificateNo;

    private LocalDate issuedDate;

    private BigDecimal certificateAmount;
}
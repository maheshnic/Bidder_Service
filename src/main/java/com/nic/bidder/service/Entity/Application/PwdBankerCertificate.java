package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.Users;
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
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @Column(name = "application_id")
    private Long applicationId;

    @Column(name = "application_uuid")
    private String applicationUuid;

    @Column(name = "application_no")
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

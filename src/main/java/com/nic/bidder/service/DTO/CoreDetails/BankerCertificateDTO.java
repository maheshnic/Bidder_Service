package com.nic.bidder.service.DTO.CoreDetails;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BankerCertificateDTO {

    private Long id;

    private Long applicationId;

    private String applicationUuid;

    private String applicationNo;

    private String bankName;

    private String bankCertificateNo;

    private LocalDate issuedDate;

    private BigDecimal certificateAmount;
}
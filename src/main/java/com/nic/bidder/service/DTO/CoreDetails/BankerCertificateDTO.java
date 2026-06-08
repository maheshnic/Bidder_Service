package com.nic.bidder.service.DTO.CoreDetails;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BankerCertificateDTO {

    private String applicationId;

    private String bankName;

    private String bankCertificateNo;

    private LocalDate issuedDate;

    private BigDecimal certificateAmount;
}
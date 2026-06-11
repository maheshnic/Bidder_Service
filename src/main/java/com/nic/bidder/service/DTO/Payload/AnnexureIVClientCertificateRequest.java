package com.nic.bidder.service.DTO.Payload;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AnnexureIVClientCertificateRequest {

    private Long applicationId;

    private String applicationUuid;
    private String workName;

    private String agreementNo;

    private LocalDate agreementDate;

    private BigDecimal agreementAmount;

    private LocalDate commencementDate;

    private LocalDate stipulatedCompletionDate;

    private LocalDate actualCompletionDate;

    private String compensationLevied;

    private BigDecimal grossAmountCompletedAndPaid;

    private String authorityNameAndAddress;

    private String overallGrade;

    private String internalElectricalInstallationIncluded;

    private String emServicesIncluded;
}

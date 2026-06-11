package com.nic.bidder.service.DTO.Payload;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AnnexureIIIWorkNotCompletedRequest {

    private Long applicationId;

    private String applicationUuid;

    private String workName;

    private String agreementNo;

    private LocalDate agreementDate;

    private LocalDate startDate;

    private LocalDate stipulatedCompletionDate;

    private String reasonsForDelay;

    private BigDecimal tenderAmount;

    private BigDecimal totalAmountPaid;

    private Integer percentageProgress;

    private String authorityDetails;

    private LocalDate targetCompletionDate;
}

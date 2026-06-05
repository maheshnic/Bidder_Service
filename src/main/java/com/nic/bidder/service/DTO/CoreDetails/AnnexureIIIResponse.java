package com.nic.bidder.service.DTO.CoreDetails;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class AnnexureIIIResponse {

    private Long id;

    private Long userId;

    private Long applicationId;

    private String applicationUuid;

    private String applicationNo;

    private String workName;

    private String agreementNo;

    private LocalDate agreementDate;

    private BigDecimal tenderedAmount;

    private BigDecimal completedWorkAmount;

    private Integer workDurationMonths;

    private Integer actualCompletionTimeMonths;

    private String authorityDetails;

    private Boolean arbitration;

    private Boolean litigation;

    private LocalDate startDate;

    private LocalDate stipulatedCompletionDate;

    private LocalDate actualCompletionDate;

    private String delayReason;
}

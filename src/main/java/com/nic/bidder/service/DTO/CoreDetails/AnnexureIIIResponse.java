package com.nic.bidder.service.DTO.CoreDetails;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@Builder
public class AnnexureIIIResponse {

    @NotBlank(message = "Application ID is required")
    private String applicationId;

    @NotBlank(message = "Work name is required")
    private String workName;

    @NotBlank(message = "Agreement number is required")
    private String agreementNo;

    @NotNull(message = "Agreement date is required")
    private LocalDate agreementDate;

    @NotNull(message = "Tendered amount is required")
    private BigDecimal tenderedAmount;

    @NotNull(message = "Completed work amount is required")
    private BigDecimal completedWorkAmount;

    @NotNull(message = "Work duration in months is required")
    private Integer workDurationMonths;

    @NotNull(message = "Actual completion time in months is required")
    private Integer actualCompletionTimeMonths;

    @NotBlank(message = "Authority details are required")
    private String authorityDetails;

    @NotNull(message = "Arbitration status is required")
    private Boolean arbitration;

    @NotNull(message = "Litigation status is required")
    private Boolean litigation;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "Stipulated completion date is required")
    private LocalDate stipulatedCompletionDate;

    @NotNull(message = "Actual completion date is required")
    private LocalDate actualCompletionDate;

    @Size(max = 1500, message = "Delay reason must not exceed 1500 characters")
    private String delayReason;
}
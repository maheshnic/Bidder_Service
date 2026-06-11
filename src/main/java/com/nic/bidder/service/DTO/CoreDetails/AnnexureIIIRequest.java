package com.nic.bidder.service.DTO.CoreDetails;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

@Data
public class AnnexureIIIRequest {

    @NotBlank (message = "Application ID is required")
    private Long applicationId;

    private String applicationUuid;

    @NotBlank(message = "Work name is required")
    private String workName;

    @NotBlank(message = "Agreement number is required")
    @Size(max = 100, message = "Agreement number must not exceed 100 characters")
    private String agreementNo;

    @NotNull(message = "Agreement date is required")
    private LocalDate agreementDate;

    @NotNull(message = "Tendered amount is required")
    @DecimalMin(value = "0.01", message = "Tendered amount must be a positive value")
    private BigDecimal tenderedAmount;


    @NotNull(message = "Completed work amount is required")
    @DecimalMin(value = "0.00", message = "Completed work amount must be a positive value")
    private BigDecimal completedWorkAmount;


    @NotNull(message = "Work duration in months is required")
    @Min(value = 1, message = "Work duration must be at least 1 month")
    private Integer workDurationMonths;


    @NotNull(message = "Actual completion time in months is required")
    @Min(value = 0, message = "Actual completion time cannot be negative")
    private Integer actualCompletionTimeMonths;


    @NotBlank(message = "Authority details are required")
    @Size(max = 1000, message = "Authority details must not exceed 1000 characters")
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
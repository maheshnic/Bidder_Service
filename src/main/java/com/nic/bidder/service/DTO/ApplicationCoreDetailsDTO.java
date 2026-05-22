package com.nic.bidder.service.DTO;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationCoreDetailsDTO {

    @NotNull(message = "Class of contractor is required")
    private Long classOfContractor;

    @NotBlank(message = "Applicant name is required")
    private String applicantName;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    private String fatherName;

    @NotBlank(message = "PAN number is required")
    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$", message = "PAN number format is invalid")
    private String panNumber;

    @NotNull(message = "Nature of entity is required")
    private Long natureOfEntity;

    @NotBlank(message = "Firm name is required")
    private String firmName;

    private Long appliedAs;

    @Size(max = 20, message = "Trade licence number must be at most 20 characters")
    private String tradeLicenceNo;

    @Pattern(
            regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$",
            message = "GST number format is invalid"
    )
    private String gstNumber;

    @Size(max = 20, message = "Registration number must be at most 20 characters")
    private String registrationNo;

    private Boolean isOutsideTripura;

    private Boolean hasPowerOfAttorney;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^(\\+91|0)?[6-9][0-9]{9}$", message = "Enter valid 10-digit mobile number")
    private String mobileNumber;

    @NotBlank(message = "Email address is required")
    @Email(message = "Email address format is invalid")
    @Size(max = 254, message = "Email address must be at most 254 characters")
    private String emailAddress;
}

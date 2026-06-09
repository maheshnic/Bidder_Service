package com.nic.bidder.service.Department;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnlistmentDetailsDTO {

    @NotNull(message = "Class of contractor is required")
    private Long classOfContractor;

    @NotBlank(message = "Enlistment number is required")
    private String enlistmentNumber;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    @NotBlank(message = "Applicant name is required")
    private String applicantName;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    private String fatherName;

    @NotBlank(message = "PAN number is required")
    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$", message = "PAN number format is invalid")
    private String panNumber;

    @NotBlank(message = "Aadhaar number is required")
    @Pattern(regexp = "^[0-9]{12}$", message = "Aadhaar number format is invalid")
    private String aadhaarNumber;

    @Pattern(
            regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$",
            message = "GST number format is invalid"
    )
    private String gstNumber;

    @NotNull(message = "Outside Tripura flag is required")
    private Boolean isOutsideTripura;

    @NotNull(message = "Office address is required")
    @Valid
    private OfficeAddressDTO officeAddress;

    @NotNull(message = "Bank details are required")
    @Valid
    private BankDetailsDTO bankDetails;

    @NotNull(message = "Enlistment document is required")
    @Valid
    private EnlistmentDocumentDTO enlistmentDocument;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^(\\+91|0)?[6-9][0-9]{9}$", message = "Enter valid 10-digit mobile number")
    private String mobileNumber;

    @NotBlank(message = "Email address is required")
    @Email(message = "Email address format is invalid")
    @Size(max = 254, message = "Email address must be at most 254 characters")
    private String emailAddress;

    @NotNull(message = "Submitted on is required")
    private LocalDateTime submittedOn;
}

package com.nic.bidder.service.DTO.Enlistment;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetUserEnlistmentDTO {
    private Long applicationId;
    private String applicationUuid;
    private String applicationNo;
    private Long classOfContractor;
    private String classOfContractorName;
    private String enlistmentNumber;
    private LocalDate expiryDate;
    private String applicantName;
    private LocalDate dateOfBirth;
    private String fatherName;
    private String panNumber;
    private String aadhaarNumber;
    private String gstNumber;
    private String mobileNumber;
    private String emailAddress;
    private Boolean isOutsideTripura;
    private Boolean submitted;
    private LocalDateTime submittedOn;
    private String applicationStatus;
    private Long isVerified;
    private String verifiedBy;
    private LocalDateTime verifiedOn;
    private String remarks;
    private Boolean panCard;
    private Boolean aadhaarCard;
    private Boolean bankPassbook;
    private Boolean enlistmentDocument;
    private OfficeAddressExtendDTO officeAddress;
    private GetBankDetailsDTO bankDetails;
    private GetEnlistmentDocumentDTO documents;
}

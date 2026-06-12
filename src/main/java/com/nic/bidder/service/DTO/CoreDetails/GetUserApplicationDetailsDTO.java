package com.nic.bidder.service.DTO.CoreDetails;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.nic.bidder.service.DTO.Enlistment.OfficeAddressExtendDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetUserApplicationDetailsDTO {
    private Long applicationId;
    private String applicationUuid;
    private String applicationNo;
    private String vendorCode;
    private Long classOfContractor;
    private String classOfContractorName;
    private String applicantName;
    private LocalDate dateOfBirth;
    private String fatherName;
    private String panNumber;
    private String gstNumber;
    private String mobileNumber;
    private String emailAddress;
    private Long natureOfEntity;
    private EntityDetailsDTO entityDetails;
    private Boolean isOutsideTripura;
    private OfficeAddressExtendDTO officeAddress;
    private Boolean hasPowerOfAttorney;
    private PowerOfAttorneyDTO powerOfAttorney;
}

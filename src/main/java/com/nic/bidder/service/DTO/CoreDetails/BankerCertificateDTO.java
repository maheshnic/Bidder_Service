package com.nic.bidder.service.DTO.CoreDetails;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

@Data
public class BankerCertificateDTO {

    @NotNull(message="Application ID is Required")
    private Long applicationId;

    @NotBlank(message="Application UUID is Required")
    private String applicationUuid;

    @NotBlank(message = "Application Number is Required")
    private String applicationNo;

    @NotBlank(message = "Bank Name is Required")
    private String bankName;
    
    private String bankCertificateNo;

    private LocalDate issuedDate;

    private BigDecimal certificateAmount;
}
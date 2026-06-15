package com.nic.bidder.service.DTO.CoreDetails;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BankerDetailsDTO {

    @NotBlank(message="Application Id is Required")
    private String applicationId;

    @NotBlank(message="Banker Name is Required")
    private String bankerName;

    @NotBlank(message = "EMail is Required")
    private String email;

    private String fullAddress;

    private String mobileNumber;
}
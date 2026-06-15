package com.nic.bidder.service.DTO.CoreDetails;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PartnerDirectorDTO {

    @NotNull(message="Application ID is required")
    private Long applicationId;

    @NotBlank(message="Application UUID is Required")
    private String applicationUuid;

    @NotBlank(message = "Application Number is Required")
    private String applicationNo;

    @NotBlank(message = "Partner Director name is Required")
    private String partnerDirectorName;
}

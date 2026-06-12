package com.nic.bidder.service.DTO.CoreDetails;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EntityDetailsDTO {

    @NotBlank(message = "Contractor or Firm name is required")
    private String contractorOrFirmName;

    private Long appliedAs;

    private String appliedAsName;

    @Size(max = 20, message = "Registration number must be at most 20 characters")
    private String registrationNo;

    @Size(max = 20, message = "Trade licence number must be at most 20 characters")
    private String tradeLicenceNo;
}

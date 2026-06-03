package com.nic.bidder.service.DTO.CoreDetails;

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
public class EntityDetailsDTO {

    @NotBlank(message = "Contractor or Firm name is required")
    private String ContractorOrFirmName;

    private Long appliedAs;

    @Size(max = 20, message = "Registration number must be at most 20 characters")
    private String registrationNo;

    @Size(max = 20, message = "Trade licence number must be at most 20 characters")
    private String tradeLicenceNo;
}

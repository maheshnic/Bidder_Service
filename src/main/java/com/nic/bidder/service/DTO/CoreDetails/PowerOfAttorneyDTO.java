package com.nic.bidder.service.DTO.CoreDetails;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class PowerOfAttorneyDTO {

    private Long applicationId;

    private String applicationUuid;

    private String applicationNo;

    @NotBlank(message = "Power of attorney holder name is required")
    private String powerOfAttorneyName;

    @Size(max = 1000, message = "Liabilities must not exceed 1000 characters")
    private String liabilities;

    @NotBlank(message = "Registration number is required")
    @Size(max = 100, message = "Registration number must not exceed 100 characters")
    private String registrationNumber;

    @NotBlank(message = "Nationality is required")
    @Size(max = 100, message = "Nationality must not exceed 100 characters")
    private String nationality;
}
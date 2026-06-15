package com.nic.bidder.service.DTO.CoreDetails;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassWiseDetailsDTO {
    @NotNull(message="Application ID is Required")
    private Long applicationId;

    @NotBlank(message = "Application UUID is Required")
    private String applicationUuid;

    @NotBlank(message="Application Number is required")
    private String applicationNo;
}

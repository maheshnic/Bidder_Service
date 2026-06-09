package com.nic.bidder.service.Department;

import jakarta.validation.Valid;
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
public class BasicDetailsDTO {

    @NotNull(message = "userId is required")
    private Long userId;

    @NotBlank(message = "userUUID is required")
    private String userUUID;

    @NotNull(message = "applicationId is required")
    private Long applicationId;

    @NotBlank(message = "applicationUUID is required")
    private String applicationUUID;

    @NotBlank(message = "applicationNumber is required")
    private String applicationNumber;

    @Valid
    private EnlistmentDetailsDTO enlistmentDetails;
}

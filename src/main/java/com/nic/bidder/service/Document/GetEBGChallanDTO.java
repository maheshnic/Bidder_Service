package com.nic.bidder.service.Document;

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
public class GetEBGChallanDTO {

    @NotNull(message = "user id is required")
    private Long userId;

    @NotNull(message = "application id is required")
    private Long ebgChallanId;

    @NotBlank(message = "application uuid is required")
    private String ebgChallanUUID;

    @NotBlank(message = "document uuid is required")
    private String documentUUID;
}

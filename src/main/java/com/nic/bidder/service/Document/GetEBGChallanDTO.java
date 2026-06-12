package com.nic.bidder.service.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetEBGChallanDTO {

    @NotNull(message = "user id is required")
    private Long userId;

    @NotNull(message = "application id is required")
    private Long ebgChallanId;

    @NotBlank(message = "ebg challan no is required")
    private String ebgChallanNo;

    @NotBlank(message = "application uuid is required")
    private String ebgChallanUUID;
}

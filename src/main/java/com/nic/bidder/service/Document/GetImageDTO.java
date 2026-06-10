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
public class GetImageDTO {

    @NotNull(message = "user id is required")
    private Long userId;

    @NotNull(message = "application id is required")
    private Long applicationId;

    @NotBlank(message = "application uuid is required")
    private String applicationUUID;

    @NotBlank(message = "image uuid is required")
    private String imageUUID;
}

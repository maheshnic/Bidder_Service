package com.nic.bidder.service.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyMobileDTO {

    @NotBlank(message = "Mobile number is required")
    private String mobileNumber;

    private String otp;
}

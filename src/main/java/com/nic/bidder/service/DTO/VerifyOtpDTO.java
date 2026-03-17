package com.nic.bidder.service.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOtpDTO {
    private String otp;
    private String token;
}

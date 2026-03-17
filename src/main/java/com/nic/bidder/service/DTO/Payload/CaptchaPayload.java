package com.nic.bidder.service.DTO.Payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaptchaPayload {
    private String captcha;
    private String token;
}

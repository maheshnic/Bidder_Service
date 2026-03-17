package com.nic.bidder.service.Service;

public interface CaptchaTokenService {

    String generateCaptchaToken(String captchaText);

    String validateCaptchaToken(String token);
}

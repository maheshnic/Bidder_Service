package com.nic.bidder.service.Component;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "sms")
public class SmsProperties {
    private String url;
    private String whatsappUrl;
    private String clientId;
    private String clientSecret;
    private String whatsappAppId = "WHATSAPP_001";
    private String whatsappTemplateId;
    private String brand = "Recruitment Portal Tripura";
    private int otpTtlMinutes = 5;
    private int resendCooldownSeconds = 60;
    private int maxAttempts = 5;
    private int attemptsTtlMinutes = 10;
}

package com.nic.bidder.service.Component;

import com.nic.bidder.service.Exception.OtpGatewayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SmsGatewayClient {

    private final SmsProperties props;

    @Qualifier("restTemplate")
    private final RestTemplate restTemplate;

    public void send(String appId, String templateId, String message, String mobile) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-NIC-CLIENT-ID", props.getClientId());
        headers.set("X-NIC-CLIENT-SECRET", props.getClientSecret());

        Map<String, String> body = Map.of(
                "app_id", appId,
                "templete_id", templateId,
                "message", message,
                "mobile", mobile
        );
        HttpEntity<Map<String, String>> req = new HttpEntity<>(body, headers);

        int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                ResponseEntity<String> resp = restTemplate.postForEntity(props.getUrl(), req, String.class);
                if (!resp.getStatusCode().is2xxSuccessful()) {
                    int code = resp.getStatusCode().value();
                    log.error("SMS send failed: status={} body={}", code, truncate(resp.getBody()));
                    throw new OtpGatewayException("OTP gateway error: HTTP " + code, code);
                }
                log.debug("SMS send OK: {}", truncate(resp.getBody()));
                return;
            } catch (HttpStatusCodeException e) {
                int code = e.getStatusCode().value();
                log.error("SMS HTTP error: status={} body={}", code, truncate(e.getResponseBodyAsString()), e);
                if (attempt < maxAttempts && code >= 500) {
                    try {
                        Thread.sleep(250);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    continue;
                }
                throw new OtpGatewayException("OTP gateway error: HTTP " + code, code, e);
            } catch (Exception e) {
                log.error("SMS error (network/timeout/SSL): {}", e.toString(), e);
                throw new OtpGatewayException("OTP gateway call failed", 502, e);
            }
        }
    }

    public void sendWhatsapp(String mobile, String variable) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-NIC-Client-ID", props.getClientId());
        headers.set("X-NIC-Client-Secret", props.getClientSecret());

        Map<String, String> body = Map.of(
                "appId", props.getWhatsappAppId(),
                "mobileNo", mobile,
                "variable", variable,
                "templateId", props.getWhatsappTemplateId()
        );

        HttpEntity<Map<String, String>> req = new HttpEntity<>(body, headers);

        int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                ResponseEntity<String> resp = restTemplate.postForEntity(props.getWhatsappUrl(), req, String.class);
                if (!resp.getStatusCode().is2xxSuccessful()) {
                    int code = resp.getStatusCode().value();
                    log.error("WhatsApp send failed: status={} body={}", code, truncate(resp.getBody()));
                    throw new OtpGatewayException("WhatsApp gateway error: HTTP " + code, code);
                }
                log.debug("WhatsApp send OK: {}", truncate(resp.getBody()));
                return;
            } catch (HttpStatusCodeException e) {
                int code = e.getStatusCode().value();
                log.error("WhatsApp HTTP error: status={} body={}", code, truncate(e.getResponseBodyAsString()), e);
                if (attempt < maxAttempts && code >= 500) {
                    try {
                        Thread.sleep(250);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    continue;
                }
                throw new OtpGatewayException("WhatsApp gateway error: HTTP " + code, code, e);
            } catch (Exception e) {
                log.error("WhatsApp error (network/timeout/SSL): {}", e.toString(), e);
                throw new OtpGatewayException("WhatsApp gateway call failed", 502, e);
            }
        }
    }

    private String truncate(String s){
        return s==null?null:(s.length()>800?s.substring(0,800)+"...":s);
    }
}

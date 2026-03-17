package com.nic.bidder.service.Exception;

import lombok.Getter;

@Getter
public class CaptchaException extends RuntimeException {
    private final String errorCode;

    public CaptchaException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

}

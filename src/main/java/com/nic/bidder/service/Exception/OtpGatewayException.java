package com.nic.bidder.service.Exception;

import lombok.Getter;

@Getter
public class OtpGatewayException extends RuntimeException {
    private final int upstreamStatus;

    public OtpGatewayException(String message, int upstreamStatus) {
        super(message);
        this.upstreamStatus = upstreamStatus;
    }

    public OtpGatewayException(String message, int upstreamStatus, Throwable cause) {
        super(message, cause);
        this.upstreamStatus = upstreamStatus;
    }

}

package com.nic.bidder.service.Response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Response<T> {
    private Boolean status;
    private String message;
    private T data;
    private String errorCode;
    private Long timestamp;
}

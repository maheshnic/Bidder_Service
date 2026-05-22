package com.nic.bidder.service.Util;

import com.nic.bidder.service.Exception.BadRequestException;
import com.nic.bidder.service.Exception.OtpGatewayException;
import com.nic.bidder.service.Exception.UserNotFoundException;
import com.nic.bidder.service.Response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleUserNotFound(UserNotFoundException ex) {
        log.warn("User not found: {}", ex.getMessage());
        return ApiResponse.notFound(ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage(), ex);
        return ApiResponse.badRequest(ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequest(BadRequestException ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return ApiResponse.badRequest(ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Object>> handleRuntimeException(RuntimeException ex) {
        log.error("Unhandled runtime exception: {}", ex.getMessage(), ex);
        return ApiResponse.internalServerError(
                ex.getMessage(),
                "RUNTIME_EXCEPTION"
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        return ApiResponse.internalServerError(
                "Internal server error",
                "INTERNAL_SERVER_ERROR"
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Object>> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        return ApiResponse.badRequest("Maximum upload size exceeded. Max allowed is 1MB.");
    }

    @ExceptionHandler(OtpGatewayException.class)
    public ResponseEntity<Map<String,Object>> handleOtp(OtpGatewayException ex) {
        int up = ex.getUpstreamStatus();
        HttpStatus status = (up == 429) ? HttpStatus.TOO_MANY_REQUESTS
                : (up >= 500) ? HttpStatus.INTERNAL_SERVER_ERROR
                : HttpStatus.BAD_GATEWAY;
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("status", false);
        body.put("message", ex.getMessage());
        body.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.status(status).body(body);
    }

}

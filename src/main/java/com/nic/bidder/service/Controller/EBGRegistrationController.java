package com.nic.bidder.service.Controller;

import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.EBGRegistrationService;
import com.nic.bidder.service.Util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ebg/registration")
@RequiredArgsConstructor
public class EBGRegistrationController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;
    private final EBGRegistrationService ebgRegistrationService;

    @PostMapping("/core-details")
    public ResponseEntity<ApiResponse<Object>> applicationCoreDetails(@RequestHeader("Authorization") String authorizationHeader,
                                                                      @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                                      @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgRegistrationService.applicationCoreDetails(userId, uuid, dataJson);
    }

    @PostMapping("/verify-mobile")
    public ResponseEntity<ApiResponse<Object>> verifyEbgMobile(@RequestHeader("Authorization") String authorizationHeader,
                                                               @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                               @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgRegistrationService.verifyEbgMobile(userId, uuid, dataJson);
    }

    @PostMapping("/confirm-mobile")
    public ResponseEntity<ApiResponse<Object>> confirmEbgMobile(@RequestHeader("Authorization") String authorizationHeader,
                                                                @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                                @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgRegistrationService.confirmEbgMobile(userId, uuid, dataJson);
    }

}

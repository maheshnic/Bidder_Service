package com.nic.bidder.service.Controller;

import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/authenticate")
@RequiredArgsConstructor
@Tag(name = "Bidder Auth Controller")
public class AuthController {

    private final AuthService authService;

    @PostMapping("logout")
    public ResponseEntity<ApiResponse<Object>> logout(@RequestHeader("Authorization") String authorizationHeader,
                                                      @RequestHeader(value = "X-Encrypted") String encryptedFlag) {

        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) {
            return ApiResponse.badRequest("Authorization token not found");
        }
        return authService.logout(token);
    }

    @PostMapping("refresh-token")
    public ResponseEntity<ApiResponse<Object>> refreshToken(@RequestHeader("Authorization") String authorizationHeader,
                                                            @RequestHeader(value = "X-Encrypted") String encryptedFlag) {

        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null || token.isEmpty()) {
            return ApiResponse.badRequest("Authorization token not found");
        }
        return authService.refreshToken(token);
    }
}

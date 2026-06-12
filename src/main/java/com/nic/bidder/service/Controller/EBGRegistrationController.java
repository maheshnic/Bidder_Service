package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.CoreDetails.ApplicationCoreDetailsDTO;
import com.nic.bidder.service.DTO.CoreDetails.GetUserApplicationDetailsDTO;
import com.nic.bidder.service.DTO.VerifyMobileDTO;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.EBGRegistrationService;
import com.nic.bidder.service.Util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ebg/registration")
@Tag(name = "EBG Registration APIs")
@RequiredArgsConstructor
public class EBGRegistrationController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;
    private final EBGRegistrationService ebgRegistrationService;

    @PostMapping("/core-details")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = ApplicationCoreDetailsDTO.class))))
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
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = VerifyMobileDTO.class))))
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
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = VerifyMobileDTO.class))))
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

    @GetMapping("get/i-iv-core-details")
    @Operation(summary = "Get user class I-IV details")
    public ResponseEntity<ApiResponse<List<GetUserApplicationDetailsDTO>>> getClassIIV(@RequestHeader("Authorization") String authorizationHeader,
                                                                                       @RequestHeader(value = "X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgRegistrationService.getClassIIV(userId, uuid);
    }
}

package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.Payload.AnnexureIIIWorkNotCompletedRequest;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.AnnexureIIIWorkNotCompletedService;
import com.nic.bidder.service.Util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/annexure-iii-work-not-completed")
@RequiredArgsConstructor
public class AnnexureIIIWorkNotCompletedController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;
    private final AnnexureIIIWorkNotCompletedService service;

    @PostMapping
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = AnnexureIIIWorkNotCompletedRequest.class))))
    public ResponseEntity<ApiResponse<Object>> save(@RequestHeader("Authorization") String authorizationHeader,
                                                    @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                    @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return service.save(userId, uuid, dataJson);
    }

    @PostMapping("/details")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = AnnexureIIIWorkNotCompletedRequest.class))))
    public ResponseEntity<ApiResponse<Object>> getByUserId(@RequestHeader("Authorization") String authorizationHeader,
                                                           @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                           @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return service.getByUserId(userId, uuid);
    }
}

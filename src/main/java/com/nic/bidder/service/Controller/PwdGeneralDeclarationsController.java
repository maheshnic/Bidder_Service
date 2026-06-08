package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsRequest;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.PwdGeneralDeclarationsService;
import com.nic.bidder.service.Util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pwd-general-declarations")
@RequiredArgsConstructor
@Tag(name = "PWD General Declarations APIs")
public class PwdGeneralDeclarationsController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;
    private final PwdGeneralDeclarationsService service;

    @PostMapping
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = PwdGeneralDeclarationsRequest.class))))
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
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = PwdGeneralDeclarationsRequest.class))))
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

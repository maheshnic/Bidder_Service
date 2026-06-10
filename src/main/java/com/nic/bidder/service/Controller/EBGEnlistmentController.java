package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.Enlistment.EnlistmentDetailsDTO;
import com.nic.bidder.service.DTO.Enlistment.EnlistmentDocumentUploadDTO;
import com.nic.bidder.service.DTO.Enlistment.GetEnlistmentDocumentRequestDTO;
import com.nic.bidder.service.DTO.VerifyMobileDTO;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.EBGEnlistmentService;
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
@RequestMapping("/ebg/enlistment")
@Tag(name = "EBG Enlistment APIs")
@RequiredArgsConstructor
public class EBGEnlistmentController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;
    private final EBGEnlistmentService ebgEnlistmentService;

    @PostMapping("registration")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = EnlistmentDetailsDTO.class))))
    public ResponseEntity<ApiResponse<Object>> enlistmentDetails(@RequestHeader("Authorization") String authorizationHeader,
                                                                 @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                                 @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.enlistmentDetails(userId, uuid, dataJson);
    }

    @PostMapping("verify-mobile")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = VerifyMobileDTO.class))))
    public ResponseEntity<ApiResponse<Object>> verifyEbgMobile(@RequestHeader("Authorization") String authorizationHeader,
                                                               @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                               @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.verifyEbgMobile(userId, uuid, dataJson);
    }

    @PostMapping("confirm-mobile")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = VerifyMobileDTO.class))))
    public ResponseEntity<ApiResponse<Object>> confirmEbgMobile(@RequestHeader("Authorization") String authorizationHeader,
                                                                @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                                @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.confirmEbgMobile(userId, uuid, dataJson);
    }

    @GetMapping("list")
    @Operation(summary = "Get user enlistments")
    public ResponseEntity<ApiResponse<Object>> getUserEnlistments(@RequestHeader("Authorization") String authorizationHeader,
                                                                  @RequestHeader(value = "X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.getUserEnlistments(userId, uuid);
    }

    @PostMapping("submit-documents")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = EnlistmentDocumentUploadDTO.class))))
    public ResponseEntity<ApiResponse<Object>> submitEnlistmentDocuments(@RequestHeader("Authorization") String authorizationHeader,
                                                                         @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                                         @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.submitEnlistmentDocuments(userId, uuid, dataJson);
    }

    @PostMapping("get-documents")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = GetEnlistmentDocumentRequestDTO.class))))
    public ResponseEntity<ApiResponse<Object>> getEnlistmentDoc(@RequestHeader("Authorization") String authorizationHeader,
                                                                @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                                @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.getEnlistmentDoc(userId, uuid, dataJson);
    }

    @GetMapping("get-pending-list")
    @Operation(summary = "Get user enlistment pending list")
    public ResponseEntity<ApiResponse<Object>> getEnlistmentPendingList(@RequestHeader("Authorization") String authorizationHeader,
                                                                        @RequestHeader(value = "X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.getEnlistmentPendingList(userId, uuid);
    }

    @GetMapping("get-approved-list")
    @Operation(summary = "Get user enlistment approved list")
    public ResponseEntity<ApiResponse<Object>> getEnlistmentApprovedList(@RequestHeader("Authorization") String authorizationHeader,
                                                                         @RequestHeader(value = "X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.getEnlistmentApprovedList(userId, uuid);
    }

    @GetMapping("get-rejected-list")
    @Operation(summary = "Get user enlistment rejected list")
    public ResponseEntity<ApiResponse<Object>> getEnlistmentRejectedList(@RequestHeader("Authorization") String authorizationHeader,
                                                                         @RequestHeader(value = "X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgEnlistmentService.getEnlistmentRejectedList(userId, uuid);
    }
}

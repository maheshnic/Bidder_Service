package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.EBGInitiate.OrderEntryDTO;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.EBGChallanService;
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
@RequestMapping("/initiate/ebg")
@RequiredArgsConstructor
@Tag(name = "EBG Challan")
public class EBGChallanController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;
    private final EBGChallanService ebgChallanService;

    @PostMapping("generate-challan")
    @Operation(summary = "Generate EBG Challan", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = OrderEntryDTO.class))))
    public ResponseEntity<ApiResponse<Object>> generateChallan(@RequestHeader("Authorization") String authorizationHeader,
                                                               @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                               @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgChallanService.generateChallan(userId, uuid, dataJson);
    }

    @GetMapping("get-challan-list")
    @Operation(summary = "Get EBG Challan list")
    public ResponseEntity<ApiResponse<Object>> getChallanList(@RequestHeader("Authorization") String authorizationHeader,
                                                              @RequestHeader(value = "X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgChallanService.getChallanList(userId, uuid);
    }

    @PostMapping("get-challan-doc")
    @Operation(summary = "Get EBG Challan document")
    public ResponseEntity<ApiResponse<Object>> getChallanDoc(@RequestHeader("Authorization") String authorizationHeader,
                                                             @RequestHeader(value = "X-Encrypted") String encryptedFlag,
                                                             @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return ebgChallanService.getChallanDoc(userId, uuid, dataJson);
    }
}

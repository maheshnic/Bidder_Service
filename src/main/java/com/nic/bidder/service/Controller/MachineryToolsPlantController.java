package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.Payload.MachineryToolsPlantRequest;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.MachineryToolsPlantService;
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
@RequestMapping("/machinery-tools-plant")
@RequiredArgsConstructor
@Tag(name = "Machinery Tools Plant APIs")
public class MachineryToolsPlantController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;
    private final MachineryToolsPlantService service;

    @PostMapping
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = MachineryToolsPlantRequest.class))))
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
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = MachineryToolsPlantRequest.class))))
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

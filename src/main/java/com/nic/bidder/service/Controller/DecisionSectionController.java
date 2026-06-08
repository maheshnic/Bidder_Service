package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.CoreDetails.DecisionSectionRequest;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.DecisionSectionService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/decision-section")
@RequiredArgsConstructor
@Tag(name = "Decision Section APIs")
public class DecisionSectionController {

    private final DecisionSectionService decisionSectionService;
    private final AuthService authService;

    @PostMapping("/save")
    public ResponseEntity<ApiResponse<Object>> saveDecisionSection(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader("X-Encrypted") String encryptedFlag,
            @Valid @RequestBody DecisionSectionRequest request) {

        authService.requireEncrypted(encryptedFlag);

        String token = authService.extractToken(authorizationHeader);
        if (token == null) {
            return ApiResponse.badRequest("Authorization token not found");
        }

        return decisionSectionService.saveDecisionSection(request);
    }
}
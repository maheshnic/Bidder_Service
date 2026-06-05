package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.CoreDetails.BankerCertificateDTO;
import com.nic.bidder.service.DTO.CoreDetails.PartnerDirectorDTO;
import com.nic.bidder.service.DTO.CoreDetails.PwdBackgroundDeclarationDTO;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.PwdClassVService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pwd-class-iv")
@RequiredArgsConstructor
@Tag(name = "PWD Class IV Controller")
public class PwdClassVController {

    private final PwdClassVService pwdClassVService;
    private final AuthService authService;

    @PostMapping("/partner-director")
    public ResponseEntity<ApiResponse<Object>> savePartnerDirector(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestBody PartnerDirectorDTO dto) {

        ResponseEntity<ApiResponse<Object>> tokenError = validateHeaders(authorizationHeader, encryptedFlag);
        if (tokenError != null) {
            return tokenError;
        }

        return ApiResponse.created(
                "Partner director saved",
                pwdClassVService.savePartnerDirector(dto));
    }

    @GetMapping("/partner-director/{applicationId}")
    public ResponseEntity<ApiResponse<Object>> getPartnerDirectors(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @PathVariable Long applicationId) {

        ResponseEntity<ApiResponse<Object>> tokenError = validateHeaders(authorizationHeader, encryptedFlag);
        if (tokenError != null) {
            return tokenError;
        }

        return ApiResponse.success(
                pwdClassVService.getPartnerDirecors(applicationId));
    }

    @PostMapping("/background-declaration")
    public ResponseEntity<ApiResponse<Object>> saveBackgroundDeclaration(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestBody PwdBackgroundDeclarationDTO dto) {

        ResponseEntity<ApiResponse<Object>> tokenError = validateHeaders(authorizationHeader, encryptedFlag);
        if (tokenError != null) {
            return tokenError;
        }

        return ApiResponse.created(
                "Background declaration saved",
                pwdClassVService.saveBackgroundDeclaration(dto));
    }

    @GetMapping("/background-declaration/{applicationId}")
    public ResponseEntity<ApiResponse<Object>> getBackgroundDeclaration(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @PathVariable Long applicationId) {

        ResponseEntity<ApiResponse<Object>> tokenError = validateHeaders(authorizationHeader, encryptedFlag);
        if (tokenError != null) {
            return tokenError;
        }

        return ApiResponse.success(
                pwdClassVService.getBackgroundDeclaration(applicationId));
    }

    private ResponseEntity<ApiResponse<Object>> validateHeaders(
            String authorizationHeader,
            String encryptedFlag) {

        authService.requireEncrypted(encryptedFlag);

        String token = authService.extractToken(authorizationHeader);
        if (token == null) {
            return ApiResponse.badRequest("Authorization token not found");
        }

        return null;
    }

    @PostMapping("/banker-certificate")
    public ResponseEntity<ApiResponse<Object>> saveBankerCertificate(

            @RequestHeader("Authorization") String authorizationHeader,

            @RequestHeader("X-Encrypted") String encryptedFlag,

            @RequestBody BankerCertificateDTO dto) {

        authService.requireEncrypted(encryptedFlag);

        String token = authService.extractToken(
                authorizationHeader);

        return pwdClassVService
                .saveBankerCertificate(
                        dto,
                        token);
    }

    @GetMapping("/banker-certificate/{applicationId}")
    public ResponseEntity<ApiResponse<Object>> getBankerCertificate(

            @RequestHeader("Authorization") String authorizationHeader,

            @RequestHeader("X-Encrypted") String encryptedFlag,

            @PathVariable Long applicationId) {

        authService.requireEncrypted(encryptedFlag);

        String token = authService.extractToken(
                authorizationHeader);

        return pwdClassVService
                .getBankerCertificate(
                        applicationId,
                        token);
    }


    @GetMapping("/banker-details/{applicationId}")
public ResponseEntity<ApiResponse<Object>>
getBankerDetails(

        @RequestHeader("Authorization")
        String authorizationHeader,

        @RequestHeader("X-Encrypted")
        String encryptedFlag,

        @PathVariable
        Long applicationId) {

    authService.requireEncrypted(encryptedFlag);

    String token =
            authService.extractToken(
                    authorizationHeader);

    return pwdClassVService
            .getBankerDetails(
                    applicationId,
                    token);
}
}

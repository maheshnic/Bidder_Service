package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIRequest;
import com.nic.bidder.service.DTO.CoreDetails.BankerCertificateDTO;
import com.nic.bidder.service.DTO.CoreDetails.DecisionSectionRequest;
import com.nic.bidder.service.DTO.CoreDetails.IndicateActionRequest;
import com.nic.bidder.service.DTO.CoreDetails.IndicateActionResponse;
import com.nic.bidder.service.DTO.CoreDetails.PartnerDirectorDTO;
import com.nic.bidder.service.DTO.CoreDetails.PwdBackgroundDeclarationDTO;
import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsRequest;
import com.nic.bidder.service.DTO.Payload.AnnexureIIIWorkNotCompletedRequest;
import com.nic.bidder.service.DTO.Payload.AnnexureIVClientCertificateRequest;
import com.nic.bidder.service.DTO.Payload.MachineryToolsPlantRequest;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AnnexureIIIService;
import com.nic.bidder.service.Service.AnnexureIIIWorkNotCompletedService;
import com.nic.bidder.service.Service.AnnexureIVClientCertificateService;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.DecisionSectionService;
import com.nic.bidder.service.Service.IndicateActionService;
import com.nic.bidder.service.Service.MachineryToolsPlantService;
import com.nic.bidder.service.Service.PwdClassVService;
import com.nic.bidder.service.Service.PwdGeneralDeclarationsService;
import com.nic.bidder.service.Util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Master APIs")
public class MasterController {

    private final JwtUtil jwtUtil;
    private final AuthService authService;
    private final AnnexureIIIService annexureIIIService;
    private final AnnexureIIIWorkNotCompletedService annexureIIIWorkNotCompletedService;
    private final AnnexureIVClientCertificateService annexureIVClientCertificateService;
    private final DecisionSectionService decisionSectionService;
    private final IndicateActionService indicateActionService;
    private final MachineryToolsPlantService machineryToolsPlantService;
    private final PwdClassVService pwdClassVService;
    private final PwdGeneralDeclarationsService pwdGeneralDeclarationsService;

    /// Don't Use RequestBody use only RequestPart

    @PostMapping("/annexure-iii")
    @Operation(tags = "Annexure III Completed Works APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = AnnexureIIIRequest.class))))
    public ResponseEntity<ApiResponse<Object>> saveAnnexureIII(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return annexureIIIService.save(userId, uuid, dataJson);
    }

    @Tag(name = "Annexure III Work Not Completed APIs")
    @PostMapping("/annexure-iii-work-not-completed")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = AnnexureIIIWorkNotCompletedRequest.class))))
    public ResponseEntity<ApiResponse<Object>> saveAnnexureIIIWorkNotCompleted(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return annexureIIIWorkNotCompletedService.save(userId, uuid, dataJson);
    }

    // Saves Annexure IV client certificate details for the authenticated user using
    // encrypted multipart data.
    @Tag(name = "Annexure IV Client Certificate APIs")
    @PostMapping("/annexure-iv-client-certificate")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = AnnexureIVClientCertificateRequest.class))))
    public ResponseEntity<ApiResponse<Object>> saveAnnexureIVClientCertificate(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return annexureIVClientCertificateService.save(userId, uuid, dataJson);
    }

    // Returns Annexure IV client certificate details for the authenticated user.
    @Tag(name = "Annexure IV Client Certificate APIs")
    @PostMapping("/annexure-iv-client-certificate/details")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = AnnexureIVClientCertificateRequest.class))))
    public ResponseEntity<ApiResponse<Object>> getAnnexureIVClientCertificateDetails(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return annexureIVClientCertificateService.getByUserId(userId, uuid);
    }

    // Saves the decision section after validating authorization and encrypted
    // request headers.

    @Tag(name = "Decision Section APIs")
    @PostMapping("/decision-section/save")
    public ResponseEntity<ApiResponse<Object>> saveDecisionSection(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader("X-Encrypted") String encryptedFlag,
            @Valid @RequestBody DecisionSectionRequest request) {
        ResponseEntity<ApiResponse<Object>> tokenError = validateToken(authorizationHeader, encryptedFlag);
        if (tokenError != null) {
            return tokenError;
        }
        return decisionSectionService.saveDecisionSection(request);
    }

    // Saves the indicated action request and returns the action response.
    @Tag(name = "Indicate Action APIs")
    @PostMapping("/indicate-action/save")
    public ResponseEntity<IndicateActionResponse> saveIndicateAction(@RequestBody IndicateActionRequest request) {
        return ResponseEntity.ok(indicateActionService.saveIndicateAction(request));
    }

    // Saves machinery, tools, and plant details for the authenticated user using
    // encrypted multipart data.
    @Tag(name = "Machinery Tools Plant APIs")
    @PostMapping("/machinery-tools-plant")
    @Operation(requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(schema = @Schema(implementation = MachineryToolsPlantRequest.class))))
    public ResponseEntity<ApiResponse<Object>> saveMachineryToolsPlant(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return machineryToolsPlantService.save(userId, uuid, dataJson);
    }

    // Returns machinery, tools, and plant details for the authenticated user.
    @Tag(name = "Machinery Tools Plant Details APIs")
    @PostMapping("/machinery-tools-plant/details")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = MachineryToolsPlantRequest.class))))
    public ResponseEntity<ApiResponse<Object>> getMachineryToolsPlantDetails(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return machineryToolsPlantService.getByUserId(userId, uuid);
    }

    // Saves PWD Class IV partner/director details after validating authorization
    // and encrypted request headers.
    @Tag(name = "PWD Class IV Partner Director APIs")
    @PostMapping("/pwd-class-iv/partner-director")
    public ResponseEntity<ApiResponse<Object>> savePartnerDirector(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization Token Not Found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);

        return pwdClassVService.savePartnerDirector(userId, uuid, dataJson);
    }

    // Saves PWD Class IV background declaration after validating authorization and
    // encrypted request headers.
    @Tag(name = "PWD Class IV Background Declaration APIs")
    @PostMapping("/pwd-class-iv/background-declaration")
    public ResponseEntity<ApiResponse<Object>> saveBackgroundDeclaration(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization TOken Not Found");

        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);

        return pwdClassVService.saveBackgroundDeclaration(userId, uuid, dataJson);
    }

    // Saves PWD Class IV banker certificate details using the authorization token.
    @Tag(name = "PWD Class IV Banker Certificate APIs")
    @PostMapping("/pwd-class-iv/banker-certificate")
    public ResponseEntity<ApiResponse<Object>> saveBankerCertificate(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader("X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        
                authService.requireEncrypted(encryptedFlag);

        String token = authService.extractToken(authorizationHeader);
        if (token == null) return ApiResponse.badRequest("Authorization Token is kissing");
        
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return pwdClassVService.saveBankerCertificate(userId, uuid, dataJson);
    }

    // Saves PWD general declaration details for the authenticated user using
    // encrypted multipart data.
    @Tag(name = "PWD General Declarations APIs")
    @PostMapping("/pwd-general-declarations")
    @Operation(requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(schema = @Schema(implementation = PwdGeneralDeclarationsRequest.class))))
    public ResponseEntity<ApiResponse<Object>> savePwdGeneralDeclarations(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return pwdGeneralDeclarationsService.save(userId, uuid, dataJson);
    }

    // Returns PWD general declaration details for the authenticated user.
    @Tag(name = "PWD General Declarations Details APIs")
    @PostMapping("/pwd-general-declarations/details")
    @Operation(requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = PwdGeneralDeclarationsRequest.class))))
    public ResponseEntity<ApiResponse<Object>> getPwdGeneralDeclarationsDetails(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader(value = "X-Encrypted") String encryptedFlag,
            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null)
            return ApiResponse.badRequest("Authorization token not found");
        Long userId = jwtUtil.extractUserId(token);
        String uuid = jwtUtil.extractUUID(token);
        return pwdGeneralDeclarationsService.getByUserId(userId, uuid, dataJson);
    }

    private ResponseEntity<ApiResponse<Object>> validateToken(String authorizationHeader, String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        String token = authService.extractToken(authorizationHeader);
        if (token == null) {
            return ApiResponse.badRequest("Authorization token not found");
        }
        return null;
    }
}

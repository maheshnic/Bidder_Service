package com.nic.bidder.service.Controller;

import com.nic.bidder.service.Config.Captcha;
import com.nic.bidder.service.DTO.*;
import com.nic.bidder.service.DTO.Payload.CaptchaPayload;
import com.nic.bidder.service.Entity.Master.District;
import com.nic.bidder.service.Entity.Master.Roles;
import com.nic.bidder.service.Entity.Master.States;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.CaptchaTokenService;
import com.nic.bidder.service.Service.MasterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicController {

    private final Captcha captcha;
    private final AuthService authService;
    private final MasterService masterService;
    private final CaptchaTokenService captchaTokenService;

    /// Captcha API----------------

    @GetMapping("captcha")
    @Operation(tags = "Captcha APIs")
    public ResponseEntity<ApiResponse<Object>> generateCaptcha(@RequestHeader("X-Encrypted") String encryptedFlag) {

        authService.requireEncrypted(encryptedFlag);
        String captchaText = captcha.generateCaptchaText();
        String imageBase64 = captcha.generateCaptchaImage(captchaText);

        String token = captchaTokenService.generateCaptchaToken(captchaText);

        return ApiResponse.success("SUCCESS", new CaptchaPayload(imageBase64, token));
    }

    /// Master APIs----------------

    @Operation(tags = "Role APIs")
    @GetMapping("master/roles")
    public ResponseEntity<ApiResponse<List<Roles>>> getAllRoles(@RequestHeader("X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        return ApiResponse.success("Roles fetched successfully", masterService.getAllRoles());
    }

    @Operation(tags = "State APIs")
    @GetMapping("master/states")
    public ResponseEntity<ApiResponse<List<States>>> getAllStates(@RequestHeader("X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        return ApiResponse.success("States fetched successfully", masterService.getAllStates());
    }

    @Operation(tags = "District APIs")
    @GetMapping("master/{state_lgd}/districts")
    public ResponseEntity<ApiResponse<List<District>>> getAllDistricts(@PathVariable Long state_lgd,
                                                                       @RequestHeader("X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        return ApiResponse.success("Districts fetched successfully", masterService.getDistrictList(state_lgd));
    }

    /// Bidder Registration APIs----------------

    @PostMapping("verify/mobile-number")
    @Operation(tags = "Bidder Registration APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = VerifyMobileDTO.class))))
    public ResponseEntity<ApiResponse<Object>> verifyMobile(@RequestHeader("X-Encrypted") String encryptedFlag,
                                                            @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        return authService.verifyMobile(dataJson);
    }

    @PostMapping("confirm/mobile-number")
    @Operation(tags = "Bidder Registration APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = VerifyMobileDTO.class))))
    public ResponseEntity<ApiResponse<Object>> confirmMobileOtp(@RequestHeader("X-Encrypted") String encryptedFlag,
                                                                @RequestPart("data") String dataJson) {
        authService.requireEncrypted(encryptedFlag);
        return authService.confirmMobileOtp(dataJson);
    }

    @PostMapping("register")
    @Operation(tags = "Bidder Registration APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = RegisterDTO.class))))
    public ResponseEntity<ApiResponse<Object>> register(@RequestHeader("X-Encrypted") String encryptedFlag,
                                                        @RequestPart("captcha") String userCaptcha,
                                                        @RequestPart("captchaToken") String captchaTokenFromPart,
                                                        @RequestPart("data") String dataJson) {
        authService.validateCaptchaStateless(userCaptcha, captchaTokenFromPart, encryptedFlag);
        return authService.register(dataJson);
    }

    /// Auth APIs----------------

    @PostMapping("validate")
    @Operation(tags = "Bidder Authentication APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = ValidateDTO.class))))
    public ResponseEntity<ApiResponse<Object>> validateUser(@RequestPart("data") String dataJson,
                                                            @RequestPart("captcha") String userCaptcha,
                                                            @RequestPart("captchaToken") String captchaTokenFromPart,
                                                            @RequestHeader("X-Encrypted") String encryptedFlag) {
        authService.validateCaptchaStateless(userCaptcha, captchaTokenFromPart, encryptedFlag);
        return authService.authenticate(dataJson);
    }

    @PostMapping("forgot-username")
    @Operation(tags = "Bidder Authentication APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = ForgotUsernameDTO.class))))
    public ResponseEntity<ApiResponse<Object>> forgotUsername(@RequestPart("data") String dataJson,
                                                              @RequestPart("captcha") String userCaptcha,
                                                              @RequestPart("captchaToken") String captchaTokenFromPart,
                                                              @RequestHeader("X-Encrypted") String encryptedFlag) {
        authService.validateCaptchaStateless(userCaptcha, captchaTokenFromPart, encryptedFlag);
        return authService.forgotUsername(dataJson);
    }

    @PostMapping("forgot-password")
    @Operation(tags = "Bidder Authentication APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = ForgotPasswordDTO.class))))
    public ResponseEntity<ApiResponse<Object>> forgotPassword(@RequestPart("data") String dataJson,
                                                              @RequestPart("captcha") String userCaptcha,
                                                              @RequestPart("captchaToken") String captchaTokenFromPart,
                                                              @RequestHeader("X-Encrypted") String encryptedFlag) {
        authService.validateCaptchaStateless(userCaptcha, captchaTokenFromPart, encryptedFlag);
        return authService.forgotPassword(dataJson);
    }

    @PostMapping("verify-otp")
    @Operation(tags = "Bidder Authentication APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = VerifyOtpDTO.class))))
    public ResponseEntity<ApiResponse<Object>> verifyOtp(@RequestPart("data") String dataJson,
                                                         @RequestHeader("X-Encrypted") String encryptedFlag) {
        authService.requireEncrypted(encryptedFlag);
        return authService.verifyOtp(dataJson);
    }

    @PostMapping("reset-password")
    @Operation(tags = "Bidder Authentication APIs", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = ResetPasswordDTO.class))))
    public ResponseEntity<ApiResponse<Object>> resetPassword(@RequestPart("data") String dataJson,
                                                             @RequestPart("captcha") String userCaptcha,
                                                             @RequestPart("captchaToken") String captchaTokenFromPart,
                                                             @RequestHeader("X-Encrypted") String encryptedFlag) {
        authService.validateCaptchaStateless(userCaptcha, captchaTokenFromPart, encryptedFlag);
        return authService.resetPassword(dataJson);
    }

}

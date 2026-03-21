package com.example.velabackend.controller;

import com.example.velabackend.dto.request.*;
import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.RegistrationResponse;
import com.example.velabackend.service.AuthService;
import com.example.velabackend.service.RefreshTokenService;
import com.example.velabackend.util.ApiUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final ApiUtils apiUtils;
    private final RefreshTokenService refreshTokenService;
//    private final EmailVerificationService emailVerificationService;


    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody @Valid LoginRequest request,
            HttpServletResponse response) {

        ApiResponse<UserProfileRequest> result = authService.login(request);
        Cookie authorizationCookie = ApiUtils.createAuthCookie(result.getData().getToken());
        response.addCookie(authorizationCookie);

        return ResponseEntity.ok(result);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        Long userId = Long.valueOf(apiUtils.getUserIdFromAuthentication());

        refreshTokenService.deleteByUserId(userId);

        Cookie authorizationCookie = ApiUtils.blockAuthCookie();
        response.addCookie(authorizationCookie);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/refresh/token")
    public ResponseEntity<ApiResponse<UserProfileRequest>> refreshToken(
            @RequestParam(name = "token") String refreshToken,
            HttpServletResponse response) {

        ApiResponse<UserProfileRequest> result = authService.refreshAccessToken(refreshToken);
        Cookie authorizationCookie = ApiUtils.createAuthCookie(result.getData().getToken());
        response.addCookie(authorizationCookie);

        return ResponseEntity.ok(result);
    }

    @PostMapping("/register-seller")
    public ResponseEntity<?> registerSeller(
            @RequestBody @Valid RegistrationVendorRequest request,
            HttpServletResponse response) {

        ApiResponse<RegistrationResponse> result = authService.registerSeller(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/register-buyer")
    public ResponseEntity<?> registerBuyer(
            @RequestBody @Valid RegistrationCustomerRequest request,
            HttpServletResponse response) {

        ApiResponse<RegistrationResponse> result = authService.registerBuyer(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/password/reset")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @RequestBody @Valid ChangePasswordRequest request) {

        ApiResponse<String> result = authService.changePassword(request);
        return ResponseEntity.ok(result);
    }

//    @GetMapping("/verify-email")
//    public ResponseEntity<IamResponse<String>> verifyEmail(@RequestParam("token") String token) {
//        emailVerificationService.confirmEmail(token);
//        return ResponseEntity.ok(
//                IamResponse.createSuccessful("Email has been successfully verified")
//        );
//    }
//
//    @PostMapping("/resend-verification")
//    public ResponseEntity<IamResponse<String>> resendVerification(@RequestParam("email") String email) {
//        emailVerificationService.resendVerification(email);
//        return ResponseEntity.ok(
//                IamResponse.createSuccessful("A verification email has been re-sent (if the account is not yet activated)")
//        );
//    }



}

package com.tanishka.identity.api;

import com.tanishka.common.security.CurrentUser;
import com.tanishka.common.web.ApiResponse;
import com.tanishka.identity.api.dto.AuthResponse;
import com.tanishka.identity.api.dto.LoginRequest;
import com.tanishka.identity.api.dto.OtpRequestRequest;
import com.tanishka.identity.api.dto.OtpVerifyRequest;
import com.tanishka.identity.api.dto.RefreshRequest;
import com.tanishka.identity.api.dto.UserSummary;
import com.tanishka.identity.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "OTP & password authentication, token refresh")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/otp/request")
    @Operation(summary = "Request an OTP for a mobile number")
    public ApiResponse<Map<String, String>> requestOtp(@Valid @RequestBody OtpRequestRequest body) {
        authService.requestOtp(body.mobile(), body.channelOrDefault());
        return ApiResponse.ok(Map.of("status", "sent"));
    }

    @PostMapping("/otp/verify")
    @Operation(summary = "Verify an OTP and obtain tokens (creates a customer on first login)")
    public ApiResponse<AuthResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest body,
                                               HttpServletRequest request) {
        AuthResponse res = authService.verifyOtp(body.mobile(), body.code(), body.fullName(), deviceInfo(request));
        return ApiResponse.ok(res);
    }

    @PostMapping("/login")
    @Operation(summary = "Staff/admin login with email + password")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        return ApiResponse.ok(authService.login(body.email(), body.password(), deviceInfo(request)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate the refresh token and obtain a new access token")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshRequest body, HttpServletRequest request) {
        return ApiResponse.ok(authService.refresh(body.refreshToken(), deviceInfo(request)));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke a refresh token")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest body) {
        authService.logout(body.refreshToken());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/me")
    @Operation(summary = "Current authenticated user with roles and permissions")
    public ApiResponse<UserSummary> me() {
        return ApiResponse.ok(authService.me(CurrentUser.require().userId()));
    }

    private String deviceInfo(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua == null ? "unknown" : ua.substring(0, Math.min(ua.length(), 250));
    }
}

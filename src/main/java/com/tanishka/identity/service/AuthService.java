package com.tanishka.identity.service;

import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.common.security.JwtService;
import com.tanishka.identity.api.dto.AuthResponse;
import com.tanishka.identity.api.dto.UserSummary;
import com.tanishka.identity.domain.Role;
import com.tanishka.identity.domain.User;
import com.tanishka.identity.repo.RoleRepository;
import com.tanishka.identity.repo.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * Authentication use-cases: OTP signup/login (customers), password login (staff),
 * token refresh, and logout. Issues a JWT access token + opaque refresh token.
 */
@Service
public class AuthService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final OtpService otpService;
    private final RefreshTokenService refreshTokens;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository users, RoleRepository roles, OtpService otpService,
                       RefreshTokenService refreshTokens, JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.otpService = otpService;
        this.refreshTokens = refreshTokens;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public void requestOtp(String mobile, String channel) {
        otpService.request(mobile, channel);
    }

    /** Verify OTP → create the customer on first login, then issue tokens. */
    @Transactional
    public AuthResponse verifyOtp(String mobile, String code, String fullName, String deviceInfo) {
        otpService.verify(mobile, code);
        User user = users.findByMobile(mobile).orElseGet(() -> {
            User created = User.newCustomer(
                    (fullName == null || fullName.isBlank()) ? "Customer" : fullName.trim(), mobile, "mr");
            Role customerRole = roles.findByCode("CUSTOMER")
                    .orElseThrow(() -> new IllegalStateException("CUSTOMER role missing — check seed"));
            created.addRole(customerRole);
            return users.save(created);
        });
        ensureActive(user);
        return issueTokens(user, deviceInfo);
    }

    /** Staff/admin email + password login. */
    @Transactional
    public AuthResponse login(String email, String rawPassword, String deviceInfo) {
        User user = users.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHENTICATED, "Invalid email or password"));
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED, "Invalid email or password");
        }
        ensureActive(user);
        return issueTokens(user, deviceInfo);
    }

    /** Rotate the refresh token and mint a fresh access token. */
    @Transactional
    public AuthResponse refresh(String refreshToken, String deviceInfo) {
        UUID userId = refreshTokens.consume(refreshToken);
        User user = users.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHENTICATED, "Invalid or expired token"));
        ensureActive(user);
        return issueTokens(user, deviceInfo);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokens.revoke(refreshToken);
    }

    @Transactional(readOnly = true)
    public UserSummary me(UUID userId) {
        return UserSummary.from(users.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found")));
    }

    // --- helpers ---

    private void ensureActive(User user) {
        if (!user.isActive()) {
            throw new ApiException(ErrorCode.FORBIDDEN, "Account is deactivated");
        }
    }

    private AuthResponse issueTokens(User user, String deviceInfo) {
        user.setLastLoginAt(OffsetDateTime.now(ZoneOffset.UTC));
        users.save(user);

        UserSummary summary = UserSummary.from(user);
        String access = jwtService.issueAccessToken(
                user.getId(), user.getFullName(), user.getUserType(), user.getSchoolId(),
                summary.roles(), summary.permissions(), user.getLocale());
        String refresh = refreshTokens.issue(user.getId(), deviceInfo);
        return AuthResponse.of(access, refresh, jwtService.accessTtlSeconds(), summary);
    }
}

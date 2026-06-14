package com.tanishka.identity.service;

import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.common.security.JwtProperties;
import com.tanishka.identity.domain.RefreshToken;
import com.tanishka.identity.repo.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Opaque refresh tokens: a random secret returned to the client, stored only as
 * a SHA-256 hash. Rotated on every use; the old one is revoked. See docs/11.
 */
@Service
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository repo;
    private final JwtProperties jwtProps;

    public RefreshTokenService(RefreshTokenRepository repo, JwtProperties jwtProps) {
        this.repo = repo;
        this.jwtProps = jwtProps;
    }

    /** Issue a new refresh token for the user; returns the raw secret to send to the client. */
    @Transactional
    public String issue(UUID userId, String deviceInfo) {
        String raw = randomSecret();
        OffsetDateTime expiry = OffsetDateTime.now(ZoneOffset.UTC).plusDays(jwtProps.refreshTtlDays());
        repo.save(new RefreshToken(userId, hash(raw), deviceInfo, expiry));
        return raw;
    }

    /** Validate + rotate: returns the userId, revokes the presented token, issues nothing yet. */
    @Transactional
    public UUID consume(String rawToken) {
        RefreshToken token = repo.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHENTICATED, "Invalid or expired token"));
        if (!token.isActive(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED, "Invalid or expired token");
        }
        token.revoke(OffsetDateTime.now(ZoneOffset.UTC));
        repo.save(token);
        return token.getUserId();
    }

    @Transactional
    public void revoke(String rawToken) {
        repo.findByTokenHash(hash(rawToken)).ifPresent(t -> {
            t.revoke(OffsetDateTime.now(ZoneOffset.UTC));
            repo.save(t);
        });
    }

    private String randomSecret() {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}

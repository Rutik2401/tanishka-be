package com.tanishka.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Issues and verifies HS256 JWT access tokens. Refresh tokens are opaque
 * (random) and stored hashed in the DB/Redis — they are NOT JWTs.
 * See docs/10-api-design.md §2 and docs/11-security.md.
 */
@Service
public class JwtService {

    private final JwtProperties props;
    private final SecretKey key;

    public JwtService(JwtProperties props) {
        this.props = props;
        this.key = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
    }

    /** Build a signed access token embedding roles + permissions + locale. */
    public String issueAccessToken(UUID userId, String displayName, String userType,
                                   Long schoolId, List<String> roles, List<String> permissions,
                                   String locale) {
        Instant now = Instant.now();
        Instant exp = now.plus(props.accessTtlMinutes(), ChronoUnit.MINUTES);
        return Jwts.builder()
                .issuer(props.issuer())
                .subject(userId.toString())
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(exp))
                .claims(Map.of(
                        "name", displayName == null ? "" : displayName,
                        "userType", userType == null ? "" : userType,
                        "schoolId", schoolId == null ? "" : schoolId.toString(),
                        "roles", roles,
                        "perms", permissions,
                        "locale", locale == null ? "mr" : locale))
                .signWith(key)
                .compact();
    }

    /** Parse and verify a token, returning its claims, or throw on invalid/expired. */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(props.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long accessTtlSeconds() {
        return props.accessTtlMinutes() * 60;
    }
}

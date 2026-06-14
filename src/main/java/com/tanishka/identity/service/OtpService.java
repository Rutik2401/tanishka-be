package com.tanishka.identity.service;

import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.identity.config.OtpProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

/**
 * OTP lifecycle backed by Redis (code hash + TTL + attempt counter).
 * In dev ({@code app.otp.provider=console}) the code is logged instead of sent.
 * See docs/10-api-design.md §2 and docs/11-security.md.
 */
@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final StringRedisTemplate redis;
    private final PasswordEncoder encoder;
    private final OtpProperties props;

    public OtpService(StringRedisTemplate redis, PasswordEncoder encoder, OtpProperties props) {
        this.redis = redis;
        this.encoder = encoder;
        this.props = props;
    }

    /** Generate, store (hashed, TTL), and "send" an OTP for the given mobile. */
    public void request(String mobile, String channel) {
        String code = generateCode();
        String key = codeKey(mobile);
        redis.opsForValue().set(key, encoder.encode(code), Duration.ofSeconds(props.ttlSeconds()));
        redis.delete(attemptsKey(mobile));

        if ("console".equalsIgnoreCase(props.provider())) {
            log.info("[OTP/dev] mobile={} channel={} code={}", mobile, channel, code);
        } else {
            // Phase 1: integrate MSG91 / Gupshup / WhatsApp Cloud API here.
            log.info("[OTP] sent to mobile={} via {}", mobile, channel);
        }
    }

    /** Verify a submitted code; throws on mismatch/expiry/too-many-attempts. */
    public void verify(String mobile, String code) {
        String key = codeKey(mobile);
        String storedHash = redis.opsForValue().get(key);
        if (storedHash == null) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED, "Invalid or expired OTP");
        }
        Long attempts = redis.opsForValue().increment(attemptsKey(mobile));
        redis.expire(attemptsKey(mobile), Duration.ofSeconds(props.ttlSeconds()));
        if (attempts != null && attempts > props.maxAttempts()) {
            redis.delete(key);
            throw new ApiException(ErrorCode.RATE_LIMITED, "Too many OTP attempts");
        }
        if (!encoder.matches(code, storedHash)) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED, "Invalid or expired OTP");
        }
        // Single-use: consume on success.
        redis.delete(key);
        redis.delete(attemptsKey(mobile));
    }

    private String generateCode() {
        int bound = (int) Math.pow(10, props.length());
        int min = (int) Math.pow(10, props.length() - 1);
        return String.valueOf(min + RANDOM.nextInt(bound - min));
    }

    private String codeKey(String mobile) {
        return "otp:code:" + mobile;
    }

    private String attemptsKey(String mobile) {
        return "otp:attempts:" + mobile;
    }
}

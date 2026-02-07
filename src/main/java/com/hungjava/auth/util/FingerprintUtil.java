package com.hungjava.auth.util;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.codec.digest.DigestUtils;

import java.time.ZoneId;

public final class FingerprintUtil {

    private static final String SALT = "trusted-device-v1";

    private FingerprintUtil() {}

    // ===== STABLE – dùng cho UNIQUE device =====
    public static String generateDeviceHash(
            String userAgent,
            String language,
            String platform
    ) {
        String raw = String.join("|",
                SALT,
                normalize(userAgent),
                normalize(language),
                normalize(platform)
        );
        return sha256(raw);
    }

    // ===== CONTEXT – có thể thay đổi =====
    public static String generateContextHash(
            String ip,
            String forwardedFor
    ) {
        String raw = String.join("|",
                normalize(ip),
                normalize(forwardedFor)
        );
        return sha256(raw);
    }

    public static String sha256(String input) {
        return DigestUtils.sha256Hex(input);
    }

    private static String normalize(String v) {
        return v == null ? "unknown" : v.trim().toLowerCase();
    }
}

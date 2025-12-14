package com.hungjava.common.util;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.codec.digest.DigestUtils;

import java.time.ZoneId;

public class FingerprintUtil {
    private static final String SALT = "super-secret-key-2025";

    public static String generateCoreFingerprint(HttpServletRequest request) {
        String ua = normalizeUA(request.getHeader("User-Agent"));
        String os = resolveOS(ua);
        String browser = resolveBrowser(ua);
        String arch = System.getProperty("os.arch");
        String zone = ZoneId.systemDefault().getId();

        String raw = SALT + "|" + ua + "|" + os + "|" + browser + "|" + arch + "|" + zone;

        return DigestUtils.sha256Hex(raw);
    }

    private static String normalizeUA(String ua) {
        if (ua == null) return "unknown";
        return ua.replaceAll("\\d+(\\.\\d+)*", "").toLowerCase();
    }

    private static String resolveOS(String ua) {
        if (ua.contains("windows")) return "windows";
        if (ua.contains("mac")) return "mac";
        if (ua.contains("linux")) return "linux";
        if (ua.contains("android")) return "android";
        if (ua.contains("iphone")) return "ios";
        return "unknown";
    }

    private static String resolveBrowser(String ua) {
        if (ua.contains("edg")) return "edge";
        if (ua.contains("chrome")) return "chrome";
        if (ua.contains("firefox")) return "firefox";
        if (ua.contains("safari")) return "safari";
        if (ua.contains("opera") || ua.contains("opr")) return "opera";
        return "unknown";
    }

    // Context-only
    public static String generateContextHash(HttpServletRequest request) {

        String ip = DeviceUtil.getClientIP(request);
        String lang = request.getHeader("Accept-Language");
        String tz = request.getHeader("Time-Zone");

        String raw = ip + "|" + lang + "|" + tz;

        return DigestUtils.sha256Hex(raw);
    }
}

package com.hungjava.common.util;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.codec.digest.DigestUtils;

import java.util.Optional;

public class DeviceUtil {

    public static String detectDevice(HttpServletRequest request) {
        String ua = Optional.ofNullable(request.getHeader("User-Agent")).orElse("UNKNOWN").toLowerCase();

        String os = "Unknown OS";
        String browser = "Unknown Browser";

        // OS
        if (ua.contains("android")) os = "Android";
        else if (ua.contains("iphone")) os = "iPhone";
        else if (ua.contains("ipad")) os = "iPad";
        else if (ua.contains("windows")) os = "Windows";
        else if (ua.contains("macintosh") || ua.contains("mac os")) os = "MacOS";
        else if (ua.contains("linux")) os = "Linux";

        // Browser
        if (ua.contains("edg")) browser = "Edge";
        else if (ua.contains("chrome")) browser = "Chrome";
        else if (ua.contains("firefox")) browser = "Firefox";
        else if (ua.contains("safari")) browser = "Safari";
        else if (ua.contains("opera") || ua.contains("opr")) browser = "Opera";

        return os + " - " + browser;
    }


    public static String generateDeviceHash(HttpServletRequest request) {
        String ip = getClientIP(request);
        String ua = Optional.ofNullable(request.getHeader("User-Agent")).orElse("UNKNOWN");
        String SALT = "my-secret-key";

        return DigestUtils.sha256Hex(SALT + ip + "|" + ua);
    }

    public static String getClientIP(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        return (xf == null) ? request.getRemoteAddr() : xf.split(",")[0];
    }

}

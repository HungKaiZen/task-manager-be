package com.hungjava.auth.presentation.dto;

import com.hungjava.auth.util.DeviceUtil;
import com.hungjava.auth.util.FingerprintUtil;
import com.hungjava.auth.util.TimeZoneUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Builder;
import lombok.Getter;

import java.time.ZoneId;

@Getter
@Builder
public class RequestContext {

    private String ipAddress;
    private String deviceName;
    private String deviceHash;
    private String contextHash;
    private String zone;
    private String platform;
    private String userAgent;

    public static RequestContext from(HttpServletRequest request) {

        String userAgent = request.getHeader("User-Agent");
        String language  = request.getHeader("Accept-Language");
        String platform  = defaultIfNull(request.getHeader("X-Platform"), "WEB");

        String ip = DeviceUtil.getClientIP(request);
        String xff = request.getHeader("X-Forwarded-For");

        String deviceHash = FingerprintUtil.generateDeviceHash(
                userAgent,
                language,
                platform
        );

        String contextHash = FingerprintUtil.generateContextHash(ip, xff);

        String zone = resolveZone(request.getHeader("Time-Zone"));

        return RequestContext.builder()
                .ipAddress(ip)
                .deviceName(DeviceUtil.detectDevice(request))
                .deviceHash(deviceHash)
                .contextHash(contextHash)
                .zone(zone)
                .userAgent(userAgent)
                .platform(platform)
                .build();
    }

    private static String resolveZone(String tz) {
        try {
            return tz != null ? ZoneId.of(tz).getId()
                    : ZoneId.systemDefault().getId();
        } catch (Exception e) {
            return ZoneId.systemDefault().getId();
        }
    }

    private static String defaultIfNull(String v, String def) {
        return v == null ? def : v;
    }
}


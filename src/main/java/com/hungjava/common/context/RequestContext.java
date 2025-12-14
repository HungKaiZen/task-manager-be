package com.hungjava.common.context;

import com.hungjava.common.util.DeviceUtil;
import com.hungjava.common.util.FingerprintUtil;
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

        String platform = request.getHeader("X-Platform");

        return RequestContext.builder()
                .ipAddress(DeviceUtil.getClientIP(request))
                .deviceName(DeviceUtil.detectDevice(request))
                .deviceHash(FingerprintUtil.generateCoreFingerprint(request))
                .contextHash(FingerprintUtil.generateCoreFingerprint(request))
                .zone(ZoneId.systemDefault().getId())
                .userAgent(request.getHeader("User-Agent"))
                .platform(platform != null ? platform : "UNKNOWN")
                .build();
    }

}

package com.hungjava.auth.presentation.dto;

public record DeviceInfo(String deviceName, String deviceHash, String ipAddress, String contextHash, String zone) {

    public static DeviceInfo fromContext(RequestContext context) {
        return new DeviceInfo(
                context.getDeviceName(),
                context.getDeviceHash(),
                context.getIpAddress(),
                context.getContextHash(),
                context.getZone()
        );
    }
}

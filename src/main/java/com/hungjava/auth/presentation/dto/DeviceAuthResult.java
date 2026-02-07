package com.hungjava.auth.presentation.dto;

public record DeviceAuthResult(
        boolean trusted,
        String message
) {

    public static DeviceAuthResult trustedDevice() {
        return new DeviceAuthResult(true, null);
    }

    public static DeviceAuthResult verificationRequired() {
        return new DeviceAuthResult(false, "Please verify your new device via email");
    }



}

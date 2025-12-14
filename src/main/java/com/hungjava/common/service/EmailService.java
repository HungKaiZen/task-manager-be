package com.hungjava.common.service;

import java.time.Instant;

public interface EmailService {

    void sendVerifyEmail(String email, String token);

    String reSendEmail(String email);

    void sendDeviceAlert(String toEmail, String device, String ipAddress, String zone, Instant loginTime, String appUrl);

    void sendVerifyNewDevice(String toEmail, String device, String ipAddress, String zone, Instant loginTime, String verificationLink);
}

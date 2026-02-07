package com.hungjava.mail;

import com.hungjava.auth.presentation.dto.DeviceInfo;
import jakarta.mail.MessagingException;

import java.time.Instant;

public interface EmailService {

    void sendVerifyEmail(String email, String token);

    void sendDeviceAlert(String toEmail, DeviceInfo device);

    void sendVerifyNewDevice(String toEmail, DeviceInfo device, Instant loginTime, String verificationLink);

    void sendChangeEmailVerification(String email, String code);
}

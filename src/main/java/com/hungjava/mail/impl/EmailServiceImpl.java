package com.hungjava.mail.impl;

import com.hungjava.auth.domain.enums.ExpirationType;
import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.auth.presentation.dto.TokenTime;
import com.hungjava.auth.util.ExpirationTimeProvider;
import com.hungjava.mail.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "EMAIL SERVICE")
public class EmailServiceImpl implements EmailService {
    @Value("${app.frontend-url}")
    private String appUrl;

    private final SpringTemplateEngine templateEngine;

    private final JavaMailSender mailSender;

    private final ExpirationTimeProvider expirationTimeProvider;


    /* ===================== PUBLIC APIs ===================== */

    @Override
    public void sendDeviceAlert(
            String toEmail,
            DeviceInfo device
            ) {


        Context context = deviceContext(device.deviceName(), device.ipAddress(), device.zone(), Instant.now());
        context.setVariable("logoutAllUrl", appUrl + "/auth/logout-all");

        sendHtmlMail(
                toEmail,
                "Cảnh báo đăng nhập từ thiết bị mới",
                "mail/device-alert",
                context
        );



    }


    @Override
    public void sendVerifyNewDevice(String toEmail,
                                   DeviceInfo device,
                                    Instant loginTime,
                                    String verificationCode) {

        String zone = device.zone();

        // Fallback timezone
        if (zone == null || zone.isBlank()) {
            zone = "Asia/Tokyo";
        }

        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.DEVICE_VERIFICATION);
        Context context = deviceContext(device.deviceName(), device.ipAddress(), zone, loginTime);
        context.setVariable("code", verificationCode);
        context.setVariable("expiryMinutes", tokenTime.expiresAt());

        sendHtmlMail(
                toEmail,
                "Xác minh đăng nhập từ thiết bị mới",
                "mail/verify-device",
                context
        );

    }

    @Override
    public void sendVerifyEmail(String email, String token) {
        log.info("Send email verification token");

        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.EMAIL_VERIFICATION);
        Context context = baseContext();
        context.setVariable("code", token);
        context.setVariable("expiryMinutes", tokenTime.expiresAt());

        sendHtmlMail(
                email,
                "Xác minh email đăng ký tài khoản",
                "mail/verify-email",
                context
        );


        log.info("Send email verification success");
    }

    @Override
    public void sendChangeEmailVerification(String email, String code) {
        log.info("Send change email verification to {}", email);

        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.EMAIL_VERIFICATION);
        Context context = baseContext();
        context.setVariable("code", code);
        context.setVariable("expiryMinutes", tokenTime.expiresAt());

        sendHtmlMail(
                email,
                "Xác minh thay đổi địa chỉ email",
                "mail/change-email",
                context
        );
    }





    /* ===================== CORE SEND METHOD ===================== */

    private void sendHtmlMail(
            String to,
            String subject,
            String template,
            Context context
    ) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

            String html = templateEngine.process(template, context);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Send email success to {}", to);

        } catch (MailException | MessagingException ex) {
            log.error("Send email failed to {}", to, ex);
        }
    }


    /* ===================== CONTEXT HELPERS ===================== */

    private Context baseContext() {
        Context context = new Context();
        context.setVariable("year", Year.now().getValue());
        return context;
    }

    private Context deviceContext(
            String device,
            String ipAddress,
            String zone,
            Instant loginTime
    ) {
        Context context = baseContext();

        if ("0:0:0:0:0:0:0:1".equals(ipAddress)) {
            ipAddress = "Localhost (IPv6)";
        }

        if (zone == null || zone.isBlank()) {
            zone = "Asia/Tokyo";
        }

        ZonedDateTime time = loginTime.atZone(ZoneId.of(zone));
        String formattedTime =
                time.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        context.setVariable("device", device);
        context.setVariable("ip", ipAddress);
        context.setVariable("zone", zone);
        context.setVariable("time", formattedTime);

        return context;
    }



}

package com.hungjava.common.service.impl;

import com.hungjava.common.service.EmailService;
import com.hungjava.common.util.TokenGeneratorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "EMAIL SERVICE")
public class EmailServiceImpl implements EmailService {
    @Value("${security.verification.verification-expiry-second}")
    private long verificationExpirySecond;
    private final JavaMailSender mailSender;

    @Override
    public void sendDeviceAlert(String toEmail,
                                String device,
                                String ipAddress,
                                String zone,
                                Instant loginTime,
                                String appUrl) {

        // Chuẩn hóa IP localhost IPv6
        if ("0:0:0:0:0:0:0:1".equals(ipAddress)) {
            ipAddress = "Localhost (IPv6)";
        }

        // Format thời gian theo zone cho người dùng
        ZonedDateTime zonedDateTime = loginTime.atZone(ZoneId.of(zone));
        String formattedTime = zonedDateTime
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("🔐 Cảnh báo đăng nhập từ thiết bị mới");

        String body = """
            Chúng tôi phát hiện một lần đăng nhập mới vào tài khoản của bạn:

            🖥 Thiết bị: %s
            🌐 Địa chỉ IP: %s
            📍 Múi giờ: %s
            🕒 Thời gian: %s

            ✅ Nếu đây là bạn → Không cần làm gì.

            ❌ Nếu bạn KHÔNG thực hiện đăng nhập này, hãy:
            - Đăng xuất toàn bộ thiết bị
            - Đổi mật khẩu ngay lập tức

            👉 Bảo vệ tài khoản tại đây:
            %s/auth/logout-all

            Nếu bạn cần hỗ trợ, vui lòng liên hệ bộ phận kỹ thuật.
            """.formatted(device, ipAddress, zone, formattedTime, appUrl);

        message.setText(body);
        mailSender.send(message);
    }


    @Override
    public void sendVerifyNewDevice(String toEmail,
                                    String device,
                                    String ipAddress,
                                    String zone,
                                    Instant loginTime,
                                    String verificationCode) {

        // Chuẩn hóa localhost IPv6
        if ("0:0:0:0:0:0:0:1".equals(ipAddress)) {
            ipAddress = "Localhost (IPv6)";
        }

        // Fallback timezone
        if (zone == null || zone.isBlank()) {
            zone = "Asia/Tokyo";
        }

        // Format thời gian
        ZonedDateTime zonedDateTime = loginTime.atZone(ZoneId.of(zone));
        String formattedTime = zonedDateTime
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("🔐 Xác minh thiết bị mới đăng nhập");

        String body = """
            Chúng tôi phát hiện một lần đăng nhập từ thiết bị mới vào tài khoản của bạn.

            ✅ Thông tin đăng nhập:
            🖥 Thiết bị: %s
            🌐 Địa chỉ IP: %s
            📍 Múi giờ: %s
            🕒 Thời gian: %s

            🔑 MÃ XÁC THỰC:
            %s

            Vui lòng nhập mã này để xác minh thiết bị.
            Mã có hiệu lực trong thời gian giới hạn.

            ⚠ Nếu bạn KHÔNG thực hiện đăng nhập này, hãy đổi mật khẩu ngay lập tức
            và liên hệ bộ phận hỗ trợ.

            Trân trọng.
            """.formatted(device, ipAddress, zone, formattedTime, verificationCode);

        message.setText(body);
        mailSender.send(message);
    }

    @Override
    public void sendVerifyEmail(String email, String token) {
        log.info("Send email verification token");
        // 3. Subject email
        String subject = "Xác nhận email đăng ký tài khoản";

        // 4. Nội dung email HTML
        String content = buildEmailContent(email, token, verificationExpirySecond);

        // 5. Gửi email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Xác nhận email đăng ký tài khoản");
        message.setText(content);
        mailSender.send(message);
        log.info("Send email verification success");
    }

    @Override
    public String reSendEmail(String email) {
        return "";
    }


    private String buildEmailContent(String name, String code, long expiredSeconds) {

        return """
            Xin chào.
            Cảm ơn bạn đã đăng ký tài khoản tại Dịch vụ của chúng tôi
            Để hoàn tất quá trình đăng ký, vui lòng sử dụng mã xác thực bên dưới:

            🔑 MÃ XÁC THỰC:
            %s
            
            Mã xác thực này sẽ hết hạn sau %d phút
            

            Vui lòng nhập mã này để xác minh thiết bị.
            Mã có hiệu lực trong thời gian giới hạn.

           

            Trân trọng, Đội ngũ hỗ trợ dịch vụ
            """.formatted(code, expiredSeconds/ 60);
    }



}

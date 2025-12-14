package com.hungjava.user.service.impl;

import com.hungjava.auth.entity.TrustedDeviceEntity;
import com.hungjava.auth.service.TrustedDeviceService;
import com.hungjava.common.constants.TokenStatus;
import com.hungjava.common.constants.UserStatus;
import com.hungjava.common.constants.VerificationType;
import com.hungjava.common.context.DeviceInfo;
import com.hungjava.common.context.RequestContext;
import com.hungjava.common.exception.VerificationException;
import com.hungjava.common.service.EmailService;
import com.hungjava.common.util.TokenGeneratorUtil;
import com.hungjava.common.util.TokenHashUtil;
import com.hungjava.user.entity.model.UserEntity;
import com.hungjava.user.entity.model.UserVerificationEntity;
import com.hungjava.user.repository.UserRepository;
import com.hungjava.user.repository.UserVerificationRepository;
import com.hungjava.user.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "EMAIL VERIFICATION SERVICE")
public class EmailVerificationServiceImpl implements EmailVerificationService {
    @Value("${security.verification.resend-limit}")
    private int resendLimit;
    @Value("${security.verification.verification-expiry-second}")
    private int verificationExpirySecond;
    private final Duration resendWindow = Duration.ofHours(24); // window for resend count
    private final EmailService emailService;
    private final TokenHashUtil tokenHashUtil;
    private final UserRepository userRepository;
    private final TrustedDeviceService trustedDeviceService;
    private final UserVerificationRepository userVerificationRepository;

    @Override
    @Transactional
    public void createAndSendVerificationToken(UserEntity user) {
        String plainToken = TokenGeneratorUtil.generateVerificationCode();

        String tokenHash = tokenHashUtil.hash(plainToken);

        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(verificationExpirySecond);

        UserVerificationEntity userVerificationEntity = UserVerificationEntity.builder()
                .verificationToken(tokenHash)
                .verificationType(VerificationType.EMAIL_VERIFY)
                .used(false)
                .tokenStatus(TokenStatus.ACTIVE)
                .expireAt(expireAt)
                .user(user)
                .build();
        userVerificationRepository.save(userVerificationEntity);

        // send email with plain token
        emailService.sendVerifyEmail(user.getEmail(), plainToken);

        log.info("Email verification email to {}", user.getEmail());
    }

    @Override
    @Transactional
    public void resendVerificationByEmail(String email) {
        UserEntity user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (user.getUserStatus() == UserStatus.ACTIVE) {
            throw new VerificationException("User already verified");
        }

        // rate limiting: count tokens in window
        Instant windowStart = Instant.now().minus(resendWindow);
        long recentSends = userVerificationRepository.countByUserAndCreatedAtAfter(user, windowStart);
        if (recentSends >= resendLimit) {
            throw new VerificationException("Too many resend attempts. Please try later.");
        }

        createAndSendVerificationToken(user);
    }

    @Override
    @Transactional
    public String verifyToken(String token, RequestContext requestContext) throws VerificationException {
        Instant cutoff = Instant.now().minus(30, ChronoUnit.DAYS);
        List<UserVerificationEntity> candidates = userVerificationRepository.findAll().stream()
                .filter(u -> u.getTokenStatus() == TokenStatus.ACTIVE && u.getCreatedAt().isAfter(cutoff))
                .toList();

        for(UserVerificationEntity uve : candidates) {
            if (tokenHashUtil.matches(token, uve.getVerificationToken())) {
                // check used
                if (uve.isUsed()) {
                    throw new VerificationException("Verification token already used");
                }

                if (uve.getExpireAt().isBefore(Instant.now())) {
                    createAndSendVerificationToken(uve.getUser());
                    throw new VerificationException("Verification token expired. A new verification email has been sent.");
                }

                // success: mark used, revoke other active tokens, activate user
                // revoke other active tokens for this user
                List<UserVerificationEntity> actives = userVerificationRepository.findByUserAndTokenStatus(uve.getUser(), TokenStatus.ACTIVE);
                for (UserVerificationEntity other : actives) {
                    other.setTokenStatus(TokenStatus.REVOKED);
                    userVerificationRepository.save(other);
                }

                uve.setUsed(true);
                uve.setTokenStatus(TokenStatus.USED);
                userVerificationRepository.save(uve);

                UserEntity userEntity = uve.getUser();
                userEntity.setUserStatus(UserStatus.ACTIVE);
                userRepository.save(userEntity);

                // save new device
                DeviceInfo device = DeviceInfo.fromContext(requestContext);

                TrustedDeviceEntity newDevice = new TrustedDeviceEntity(
                        device.deviceHash(),
                        device.ipAddress(),
                        device.contextHash(),
                        TokenStatus.ACTIVE,
                        null,
                        Instant.now().plus(verificationExpirySecond, ChronoUnit.SECONDS),
                        false,
                        0,
                        null,
                        null,
                        null,
                        userEntity
                );
                trustedDeviceService.saveTrustedDevice(newDevice);
                return "Email verification successful";
            }
        }

        throw new VerificationException("Invalid verification token");
    }




}

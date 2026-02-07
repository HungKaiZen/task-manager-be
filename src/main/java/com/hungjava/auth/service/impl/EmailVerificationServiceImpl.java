package com.hungjava.auth.service.impl;

import com.hungjava.auth.domain.entity.TrustedDeviceEntity;
import com.hungjava.auth.domain.enums.ExpirationType;
import com.hungjava.auth.presentation.dto.TokenTime;
import com.hungjava.auth.service.TrustedDeviceService;
import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.util.ExpirationTimeProvider;
import com.hungjava.user.domain.enums.UserStatus;
import com.hungjava.auth.domain.enums.VerificationType;
import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.auth.presentation.dto.RequestContext;
import com.hungjava.common.exception.VerificationException;
import com.hungjava.mail.EmailService;
import com.hungjava.auth.util.TokenGeneratorUtil;
import com.hungjava.auth.util.TokenHashUtil;
import com.hungjava.user.domain.entity.UserEntity;
import com.hungjava.auth.domain.entity.UserVerificationEntity;
import com.hungjava.user.repository.UserRepository;
import com.hungjava.auth.repository.UserVerificationRepository;
import com.hungjava.auth.service.EmailVerificationService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.Token;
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
    private int resendLimit = 3;

    private final EmailService emailService;
    private final TokenHashUtil tokenHashUtil;

    private final ExpirationTimeProvider expirationTimeProvider;
    private final UserRepository userRepository;
    private final TrustedDeviceService trustedDeviceService;
    private final UserVerificationRepository userVerificationRepository;

    @Override
    @Transactional
    public void createAndSendVerificationToken(UserEntity user) {
        String plainToken = TokenGeneratorUtil.generateVerificationCode();

        String tokenHash = tokenHashUtil.hash(plainToken);

        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.DEVICE_VERIFICATION);



        UserVerificationEntity userVerificationEntity = UserVerificationEntity.builder()
                .verificationToken(tokenHash)
                .verificationType(VerificationType.EMAIL_VERIFY)
                .used(false)
                .tokenStatus(TokenStatus.ACTIVE)
                .expireAt(tokenTime.expiresAt())
                .user(user)
                .build();
        userVerificationRepository.save(userVerificationEntity);

        if (user.getPendingEmail() != null) {
            emailService.sendChangeEmailVerification(user.getEmail(), plainToken);
        }else {

            // send email with plain token
            emailService.sendVerifyEmail(user.getEmail(), plainToken);
        }


        log.info("Email verification email to {}", user.getEmail());
    }

    @Override
    @Transactional
    public void resendVerificationByEmail(String email) {
        UserEntity user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (user.getUserStatus() == UserStatus.ACTIVE) {
            throw new VerificationException("User already verified");
        }

        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.RESEND_WINDOW);
        // rate limiting: count tokens in window

        long recentSends = userVerificationRepository.countByUserAndCreatedAtAfter(user, tokenTime.expiresAt());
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
                userEntity.setEmailVerifiedAt(Instant.now());

                System.out.println("result"  + userEntity.isEmailVerified());

                if (userEntity.getPendingEmail() != null) {
                    userEntity.setEmail(userEntity.getPendingEmail());
                    userEntity.setPendingEmail(null);
                }
                userEntity.setEmailVerified(true);
                userRepository.save(userEntity);

                // save new device
                DeviceInfo device = DeviceInfo.fromContext(requestContext);

                TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.DEVICE_VERIFICATION);
                TrustedDeviceEntity newDevice = new TrustedDeviceEntity(
                        device.deviceHash(),
                        device.ipAddress(),
                        device.contextHash(),
                        TokenStatus.ACTIVE,
                        null,
                        tokenTime.expiresAt(),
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

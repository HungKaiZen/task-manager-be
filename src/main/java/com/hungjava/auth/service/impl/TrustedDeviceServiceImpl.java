package com.hungjava.auth.service.impl;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.domain.entity.TrustedDeviceEntity;
import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.auth.presentation.dto.RequestContext;
import com.hungjava.common.exception.LockedException;
import com.hungjava.mail.EmailService;
import com.hungjava.user.domain.entity.UserEntity;
import com.hungjava.auth.repository.TrustedDeviceRepository;
import com.hungjava.auth.service.TrustedDeviceService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "TRUSTED DEVICE SERVICE")
public class TrustedDeviceServiceImpl implements TrustedDeviceService {
    private final EmailService emailService;
    private final TrustedDeviceRepository trustedDeviceRepository;


    @Override
    public TrustedDeviceEntity getByUserAndDeviceAndTokenStatus(UserEntity user, String device, TokenStatus tokenStatus) {
        return trustedDeviceRepository.findByUserAndDeviceHashAndTokenStatus(user, device, tokenStatus).orElse(null);
    }

    @Override
    public TrustedDeviceEntity getByUserAndDevice(UserEntity user, String deviceHash) {
        return trustedDeviceRepository.findByUserAndDeviceHash(user, deviceHash).orElseThrow(() -> new RuntimeException(
                "Device not found"
        ));
    }

    @Override
    public TrustedDeviceEntity getActiveDevice(UserEntity user, String deviceHash) {
        return trustedDeviceRepository.findActiveDevice(user, deviceHash).orElse(null);
    }

    @Override
    public TrustedDeviceEntity getTopByDeviceHashOrderByExpireAtDesc(String deviceHash) {
        return trustedDeviceRepository.findTopByDeviceHashOrderByExpireAtDesc(deviceHash).orElseThrow(() -> new RuntimeException("No trusted device found"));
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 * * * *")
    public void cleanExpiredTrustedDevices() {
        log.info("Cleaning expired trusted devices");
        Instant cutoffTime = Instant.now().minus(1, ChronoUnit.HOURS);
        Instant longTermCutoff = Instant.now().minus(90, ChronoUnit.DAYS);
        trustedDeviceRepository.cleanupTrustedDevices(cutoffTime, longTermCutoff);

    }

    @Override
    @Transactional
    public TrustedDeviceEntity save(TrustedDeviceEntity device) {
        return trustedDeviceRepository.save(device);
    }

    @Override
    public void markAlertSentIfNeeded(UserEntity user, DeviceInfo deviceInfo) {
        TrustedDeviceEntity trustedDevice = getActiveDevice(user, deviceInfo.deviceHash());

        if (trustedDevice == null || !trustedDevice.isAlertSent()) {
            emailService.sendDeviceAlert(
                    user.getEmail(),
                    deviceInfo
            );
        }

        assert trustedDevice != null;
        trustedDevice.markAlertSent();
        trustedDeviceRepository.save(trustedDevice);
    }


    @Override
    @Transactional
    public void updateAttemptAndLock(Long id, TokenStatus tokenStatus, Instant now, Instant lockedUntil, int maxAttempts) {
        trustedDeviceRepository.updateAttemptAndLock(id, tokenStatus, now, lockedUntil, maxAttempts);
    }

    @Override
    @Transactional
    public void saveTrustedDevice(TrustedDeviceEntity trustedDevice) {
        trustedDeviceRepository.save(trustedDevice);
    }

    @Override
    @Transactional
    public void revokeInactiveTokenByDeviceHash(String deviceHash) {
        trustedDeviceRepository.revokeInactiveTokenByDeviceHash(deviceHash);
    }


    @Override
    @Transactional
    public void activeDevice(TrustedDeviceEntity device) {
        device.setLockedUntil(null);
        device.setAttempts(0);
        device.setTokenStatus(TokenStatus.ACTIVE);
        device.setVerifiedAt(Instant.now());
        device.setVerificationCode(null);
        saveTrustedDevice(device);
    }






}

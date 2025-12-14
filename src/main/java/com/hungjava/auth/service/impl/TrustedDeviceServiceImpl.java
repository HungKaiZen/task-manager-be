package com.hungjava.auth.service.impl;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.auth.entity.TrustedDeviceEntity;
import com.hungjava.user.entity.model.UserEntity;
import com.hungjava.auth.repository.TrustedDeviceRepository;
import com.hungjava.auth.service.TrustedDeviceService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "TRUSTED DEVICE SERVICE")
public class TrustedDeviceServiceImpl implements TrustedDeviceService {
    private final TrustedDeviceRepository trustedDeviceRepository;


    @Override
    public TrustedDeviceEntity getByUserAndDeviceAndTokenStatus(UserEntity user, String device, TokenStatus tokenStatus) {
        return trustedDeviceRepository.findByUserAndDeviceHashAndTokenStatus(user, device, tokenStatus).orElse(null);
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


}

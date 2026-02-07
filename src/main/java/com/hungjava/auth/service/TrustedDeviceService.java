package com.hungjava.auth.service;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.domain.entity.TrustedDeviceEntity;
import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.user.domain.entity.UserEntity;

import java.time.Instant;
import java.util.Optional;

public interface TrustedDeviceService {
    TrustedDeviceEntity getByUserAndDeviceAndTokenStatus(UserEntity user, String deviceHash, TokenStatus tokenStatus);

    TrustedDeviceEntity getByUserAndDevice(UserEntity user, String deviceHash);

    TrustedDeviceEntity getActiveDevice(UserEntity user, String deviceHash);

    TrustedDeviceEntity getTopByDeviceHashOrderByExpireAtDesc(String deviceHash);

    void updateAttemptAndLock(Long id, TokenStatus tokenStatus, Instant now, Instant lockedUntil, int maxAttempts);

    void saveTrustedDevice(TrustedDeviceEntity trustedDevice);

    void revokeInactiveTokenByDeviceHash(String deviceHash);

    void activeDevice(TrustedDeviceEntity device);

    void cleanExpiredTrustedDevices();

    TrustedDeviceEntity save(TrustedDeviceEntity device);

    void markAlertSentIfNeeded(UserEntity user, DeviceInfo deviceInfo);


}

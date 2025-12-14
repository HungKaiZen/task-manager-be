package com.hungjava.auth.service;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.auth.entity.TrustedDeviceEntity;
import com.hungjava.user.entity.model.UserEntity;

import java.time.Instant;

public interface TrustedDeviceService {
    TrustedDeviceEntity getByUserAndDeviceAndTokenStatus(UserEntity user, String deviceHash, TokenStatus tokenStatus);

    TrustedDeviceEntity getTopByDeviceHashOrderByExpireAtDesc(String deviceHash);

    void cleanExpiredTrustedDevices();

    void updateAttemptAndLock(Long id, TokenStatus tokenStatus, Instant now, Instant lockedUntil, int maxAttempts);

    void saveTrustedDevice(TrustedDeviceEntity trustedDevice);

    void revokeInactiveTokenByDeviceHash(String deviceHash);
}

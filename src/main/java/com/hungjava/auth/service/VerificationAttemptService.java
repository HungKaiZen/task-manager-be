package com.hungjava.auth.service;

import com.hungjava.auth.domain.entity.TrustedDeviceEntity;
import com.hungjava.user.domain.entity.UserEntity;
import com.hungjava.auth.presentation.dto.LockStatus;

import java.time.Instant;

public interface VerificationAttemptService {

    // LOGIN
    LockStatus handleFailedLogin(String username);

    // DEVICE
    void increaseAttemptAndLock(TrustedDeviceEntity trustedDevice);

    long remainLockedMinutes(Instant expiredAt);

}

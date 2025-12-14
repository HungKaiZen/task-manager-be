package com.hungjava.auth.service;

import com.hungjava.auth.entity.TrustedDeviceEntity;
import com.hungjava.user.entity.model.UserEntity;
import com.hungjava.common.util.LockStatus;

public interface VerificationAttemptService {

    // LOGIN
    LockStatus handleFailedLogin(String username);

    void resetLoginAttempt(UserEntity user);

    boolean isLocked(UserEntity user);

    long getRemainingLockSeconds(UserEntity user);

    // DEVICE
    int lockDevice(TrustedDeviceEntity device);

    void activeDevice(TrustedDeviceEntity device);


}

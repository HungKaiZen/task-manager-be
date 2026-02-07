package com.hungjava.auth.service.impl;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.common.exception.LockedException;
import com.hungjava.auth.domain.entity.TrustedDeviceEntity;
import com.hungjava.user.domain.entity.UserEntity;
import com.hungjava.auth.presentation.dto.LockStatus;
import com.hungjava.common.exception.VerificationException;
import com.hungjava.auth.service.TrustedDeviceService;
import com.hungjava.user.service.UserService;
import com.hungjava.auth.service.VerificationAttemptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "VERIFICATION ATTEMPT SERVICE")
public class VerificationAttemptServiceImpl implements VerificationAttemptService {
    @Value("${security.login.max-attempts}")
    private int maxAttempts;
    @Value("${security.login.lock-minutes}")
    private int lockMinutes;
    private final UserService userService;
    private final TrustedDeviceService trustedDeviceService;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public LockStatus handleFailedLogin(String username) {
        UserEntity user = userService.getUserForLogin(username);
        if (user == null) {
            return LockStatus.notLocked();
        }


        user.increaseAttempts(maxAttempts, lockMinutes);
        userService.saveUser(user);

        if (user.isLocked()) {
            return LockStatus.locked(lockMinutes);
        }

        return LockStatus.notLocked();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void increaseAttemptAndLock(TrustedDeviceEntity trustedDevice) {

        trustedDevice.increaseAttempt(maxAttempts, lockMinutes);
        trustedDeviceService.save(trustedDevice);
    }

    @Override
    public long remainLockedMinutes(Instant lockedUntil) {
        if (lockedUntil == null) return 0;

        long minutes =  ChronoUnit.MINUTES.between(Instant.now(), lockedUntil);

        minutes = (long) Math.ceil(minutes);

        return Math.max(0, minutes);
    }


}

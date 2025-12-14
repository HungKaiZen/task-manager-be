package com.hungjava.auth.service.impl;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.common.exception.LockedException;
import com.hungjava.auth.entity.TrustedDeviceEntity;
import com.hungjava.user.entity.model.UserEntity;
import com.hungjava.common.util.LockStatus;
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
    @Value("${security.login.lock-seconds}")
    private int lockSeconds;
    private final UserService userService;
    private final TrustedDeviceService trustedDeviceService;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public LockStatus handleFailedLogin(String username) {
        UserEntity user = userService.getUserForLogin(username);
        if (user == null) {
            return new LockStatus(false, 0);
        }

        user.setFailAttempts(user.getFailAttempts() + 1);

        if (user.getFailAttempts() >= maxAttempts) {
            Instant lockUntil = Instant.now().plus(lockSeconds, ChronoUnit.SECONDS);
            user.setLockedUntil(lockUntil);
            user.setFailAttempts(0);
            userService.saveUser(user);
            log.warn("Account is locked. Try again in " + lockSeconds + " seconds");
            return new LockStatus(true, lockSeconds);
        }else {
            userService.saveUser(user);
            return new LockStatus(false, 0);
        }
    }

    @Override
    @Transactional
    public void resetLoginAttempt(UserEntity user) {
        if (user.getFailAttempts() == null) {
            throw new AccessDeniedException("User of attempt is null");
        }
        if (user.getFailAttempts() > 0 || user.getLockedUntil() != null) {
            user.setFailAttempts(0);
            user.setLockedUntil(null);
            userService.saveUser(user);
        }
    }

    @Override
    @Transactional
    public boolean isLocked(UserEntity user) {
        if (user.getLockedUntil() == null) {
            return false;
        }

        if (Instant.now().isAfter(user.getLockedUntil())) {
            user.setLockedUntil(null);
            userService.saveUser(user);
            return false;
        }
        return true;
    }

    @Override
    public long getRemainingLockSeconds(UserEntity user) {
        if (user.getLockedUntil() == null || Instant.now().isAfter(user.getLockedUntil())) {
            return 0;
        }
        return ChronoUnit.SECONDS.between(user.getLockedUntil(), Instant.now());
    }

    @Override
    @Transactional
    public int lockDevice(TrustedDeviceEntity device) {
        if (device == null) {
           throw new BadCredentialsException("Device is null");
        }

        Instant lockedUntil = Instant.now().plus(lockSeconds, ChronoUnit.SECONDS);
        trustedDeviceService.updateAttemptAndLock(device.getId(), TokenStatus.INACTIVE, Instant.now(), lockedUntil, maxAttempts);
        if (device.getAttempts() + 1 > maxAttempts) {
            log.error("SECURITY ALERT - DEVICE LOCKED : user={}, device={}", device.getUser(), device.getDeviceHash());
            throw new LockedException("Too many invalid attempts. Please try again in " + lockSeconds + " seconds", lockSeconds);
        }else {
            throw new VerificationException("Invalid verification code. Please try again");
        }
    }

    @Override
    @Transactional
    public void activeDevice(TrustedDeviceEntity device) {
        device.setLockedUntil(null);
        device.setAttempts(0);
        device.setTokenStatus(TokenStatus.ACTIVE);
        device.setVerifiedAt(Instant.now());
        device.setVerificationCode(null);
        trustedDeviceService.saveTrustedDevice(device);
    }



}

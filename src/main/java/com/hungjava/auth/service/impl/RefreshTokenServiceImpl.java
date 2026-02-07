package com.hungjava.auth.service.impl;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.domain.entity.RefreshTokenEntity;
import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.user.domain.entity.UserEntity;
import com.hungjava.auth.repository.RefreshTokenRepository;
import com.hungjava.auth.service.RefreshTokenService;
import com.hungjava.auth.util.TokenHashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "REFRESH TOKEN SERVICE")
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final TokenHashUtil tokenHashUtil;
    private final RefreshTokenRepository refreshTokenRepository;

    /*
    *   create refresh token save to database
    * */
    @Override
    @Transactional
    public RefreshTokenEntity createRefreshToken(UserEntity user, String rowToken, String jti, Instant expiry, DeviceInfo deviceInfo) {
        log.info("create refresh token");
        // hash token
        String tokenHash = tokenHashUtil.hash(rowToken);
        RefreshTokenEntity existing = getRefreshTokenEntityByUserAndDeviceHashAndTokenStatus(user, deviceInfo.deviceHash(), TokenStatus.ACTIVE);
        if (existing != null) {
            existing.setTokenStatus(TokenStatus.REVOKED);
            refreshTokenRepository.save(existing);
        }

        RefreshTokenEntity newRefreshToken = new RefreshTokenEntity();
        newRefreshToken.setUser(user);
        newRefreshToken.setDeviceHash(deviceInfo.deviceHash());
        newRefreshToken.setTokenHash(tokenHash);
        newRefreshToken.setExpiryDate(expiry);
        newRefreshToken.setIpAddress(deviceInfo.ipAddress());
        newRefreshToken.setTokenStatus(TokenStatus.ACTIVE);
        newRefreshToken.setJti(jti);

        return refreshTokenRepository.save(newRefreshToken);
    }

    @Override
    public RefreshTokenEntity getRefreshTokenEntityByUserAndDeviceHashAndTokenStatus(UserEntity user, String deviceHash, TokenStatus status) {
        return refreshTokenRepository.findByUserAndDeviceHashAndTokenStatus(user, deviceHash, status).orElse(null);
    }

    @Override
    public List<RefreshTokenEntity> getRefreshTokenEntityByUserAndAndStatus(UserEntity user, TokenStatus status) {
        return refreshTokenRepository.findByUserAndTokenStatus(user, status);
    }

    @Override
    public RefreshTokenEntity getRefreshTokenByJti(String jti) {
        return null;
    }


    /*
    *  validate refresh token
    * */
    @Override
    @Transactional
    public boolean validateRefreshToken(UserEntity user, String deviceHash, String tokenStatus) {
        log.info("validate refresh token");
        // find token by user and device
        RefreshTokenEntity tokenOpt = getRefreshTokenEntityByUserAndDeviceHashAndTokenStatus(user, deviceHash, TokenStatus.ACTIVE);
        if (tokenOpt == null) {
            return false;
        }

        if (tokenOpt.getExpiryDate().isBefore(Instant.now())) {
            tokenOpt.setTokenStatus(TokenStatus.EXPIRED);
            refreshTokenRepository.save(tokenOpt);
            return false;
        }

        return tokenHashUtil.matches(tokenStatus, tokenOpt.getTokenHash());
    }

    // ❗ Token rotation: revoke token cũ
    @Override
    @Transactional
    public void revokeTokenForUserAndDevice(UserEntity user, String deviceHash) {
        log.info("revoke old token");
        refreshTokenRepository.findByUserAndDeviceHashAndTokenStatus(user, deviceHash, TokenStatus.ACTIVE)
                .ifPresent(refreshToken -> {
                    refreshToken.setTokenStatus(TokenStatus.REVOKED);
                    refreshTokenRepository.save(refreshToken);
                });
        log.info("revoke old token finished");
    }

    @Override
    public void revokeAllTokenForUser(UserEntity user) {
        log.info("Revoke old token by user");
        refreshTokenRepository.findByUserAndTokenStatus(user, TokenStatus.ACTIVE)
                        .forEach(refreshToken -> {
                            refreshToken.setTokenStatus(TokenStatus.REVOKED);
                            refreshTokenRepository.save(refreshToken);
                        });
        log.info("Revoke all old tokens by user");
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 3 * * ?", zone = "${spring.task.scheduling.time-zone}")
    public void cleanOldRefreshToken() {
        log.warn("clean old refresh token");
        // Đặt cutoff lùi về 1 ngày (24 giờ) trước thời điểm hiện tại
        // Chỉ xóa những token đã EXPIRED/REVOKE HƠN 24 giờ.
        Instant cutoffTime = Instant.now().minus(1, ChronoUnit.DAYS);
        refreshTokenRepository.deleteAllExpireBefore(cutoffTime);
    }


    @Override
    public List<RefreshTokenEntity> getRefreshTokenEntities(UserEntity user) {
        return refreshTokenRepository.findByUser(user);
    }



}

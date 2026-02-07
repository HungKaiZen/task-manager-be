package com.hungjava.auth.service;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.domain.entity.RefreshTokenEntity;
import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.user.domain.entity.UserEntity;

import java.time.Instant;
import java.util.List;

public interface RefreshTokenService {
    RefreshTokenEntity createRefreshToken(UserEntity user, String rowToken, String jti, Instant expiry, DeviceInfo deviceInfo);

    RefreshTokenEntity getRefreshTokenEntityByUserAndDeviceHashAndTokenStatus(UserEntity user, String deviceHash, TokenStatus status);

    List<RefreshTokenEntity> getRefreshTokenEntityByUserAndAndStatus(UserEntity user, TokenStatus status);

    RefreshTokenEntity getRefreshTokenByJti(String jti);

    boolean validateRefreshToken(UserEntity user, String deviceHash, String tokenStatus);

    void revokeTokenForUserAndDevice(UserEntity user, String deviceHash);

    void revokeAllTokenForUser(UserEntity user);

    void cleanOldRefreshToken();

    List<RefreshTokenEntity> getRefreshTokenEntities(UserEntity user);


}

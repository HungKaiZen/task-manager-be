package com.hungjava.auth.service;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.auth.entity.RefreshTokenEntity;
import com.hungjava.user.entity.model.UserEntity;

import java.time.Instant;
import java.util.List;

public interface RefreshTokenService {
    RefreshTokenEntity createRefreshToken(UserEntity user, String deviceHash, String rowToken, Instant expiry, String ipAddress);

    RefreshTokenEntity getRefreshTokenEntityByUserAndDeviceHashAndTokenStatus(UserEntity user, String deviceHash, TokenStatus status);

    List<RefreshTokenEntity> getRefreshTokenEntityByUserAndAndStatus(UserEntity user, TokenStatus status);

    boolean validateRefreshToken(UserEntity user, String deviceHash, String tokenStatus);

    void revokeOldToken(UserEntity user, String deviceHash);

    void revokeOldToken(UserEntity user);

    void cleanOldRefreshToken();

    List<RefreshTokenEntity> getRefreshTokenEntities(UserEntity user);


}

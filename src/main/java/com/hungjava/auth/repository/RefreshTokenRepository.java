package com.hungjava.auth.repository;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.auth.entity.RefreshTokenEntity;
import com.hungjava.user.entity.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {

    List<RefreshTokenEntity> findByUser(UserEntity user);

    Optional<RefreshTokenEntity> findByUserAndDeviceHashAndTokenStatus(UserEntity user, String deviceHash, TokenStatus tokenStatus);

    List<RefreshTokenEntity> findByUserAndTokenStatus(UserEntity user, TokenStatus status);

    @Modifying
    @Query("DELETE FROM RefreshTokenEntity t " +
            "WHERE t.tokenStatus IN('REVOKE', 'EXPIRED') " +
            "AND t.expiryDate < :cutoff")
    void deleteAllExpireBefore(@Param("cutoff") Instant cutoff);

}

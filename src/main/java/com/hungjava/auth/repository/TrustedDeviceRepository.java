package com.hungjava.auth.repository;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.domain.entity.TrustedDeviceEntity;
import com.hungjava.user.domain.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

public interface TrustedDeviceRepository extends JpaRepository<TrustedDeviceEntity, Long> {

    Optional<TrustedDeviceEntity> findByUserAndDeviceHash(UserEntity user, String deviceHash);

    Optional<TrustedDeviceEntity> findTopByDeviceHashOrderByExpireAtDesc(String deviceHash);

    Optional<TrustedDeviceEntity> findByUserAndDeviceHashAndTokenStatus(
            UserEntity user,
            String deviceHash,
            TokenStatus status
    );

    default Optional<TrustedDeviceEntity> findActiveDevice(UserEntity user, String deviceHash) {
        return findByUserAndDeviceHashAndTokenStatus(user, deviceHash, TokenStatus.ACTIVE);
    }


    @Modifying
    @Query("UPDATE TrustedDeviceEntity t SET t.tokenStatus = 'REVOKED' WHERE  t.deviceHash = :deviceHash AND t.tokenStatus = 'INACTIVE'")
    void revokeInactiveTokenByDeviceHash(@Param("deviceHash") String deviceHash);


    @Modifying
    @Transactional(propagation = Propagation.REQUIRES_NEW) // Transaction này áp dụng cho query này và COMMIT nó.
    @Query("UPDATE TrustedDeviceEntity t SET t.attempts = t.attempts + 1, " +
            "t.lastAttemptAt = :now, " +
            "t.lockedUntil = CASE WHEN t.attempts + 1 >= :maxAttempts " +
            "THEN :lockedUntil ELSE t.lockedUntil END " +
            "WHERE t.id = :id AND t.tokenStatus = :status")
    void updateAttemptAndLock(
            @Param("id") Long id,
            @Param("status") TokenStatus status,
            @Param("now") Instant now,
            @Param("lockedUntil") Instant lockedUntil,
            @Param("maxAttempts") int maxAttempts
    );


    @Modifying
    @Query("DELETE FROM TrustedDeviceEntity t WHERE " +
            // 1. Xóa INACTIVE: Chỉ xóa nếu đã hết hạn và đã qua ân hạn (ví dụ: 1 giờ)
            "(t.tokenStatus = 'INACTIVE' AND t.expireAt < :cutoffTime) OR " +
            // 2. Xóa REVOKED: Xóa tất cả các token đã REVOKED, để DB sạch
            "t.tokenStatus = 'REVOKED' OR " +
            // 3. Xóa ACTIVE: Giữ lại 1 năm hoặc 6 tháng, sau đó xóa
            "(t.tokenStatus = 'ACTIVE' AND t.verifiedAt < :longTermCutoff)" )
    void cleanupTrustedDevices(
            @Param("cutoffTime") Instant cutoffTime,
            @Param("longTermCutoff") Instant longTermCutoff
    );
}

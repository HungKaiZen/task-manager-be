package com.hungjava.auth.domain.entity;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.auth.presentation.dto.RequestContext;
import com.hungjava.user.domain.entity.AbstractEntity;
import com.hungjava.user.domain.entity.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "tbl_trusted_device")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrustedDeviceEntity extends AbstractEntity<Long> implements Serializable {

    @Column(name= "device_hash", nullable = false)
    private String deviceHash;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "context_hash", nullable = false)
    private String contextHash;

    @Column(name = "token_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private TokenStatus tokenStatus;

    // HASH OTP
    @Column(name = "verification_code")
    private String verificationCode;

    @Column(name = "expire_at", nullable = false)
    private Instant expireAt;

    @Column(name = "alert_sent", nullable = false)
    private boolean alertSent = false;

    // ANTI BRUTE FORCE
    @Column(nullable = false)
    private int attempts = 0;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "last_attemp_at")
    private Instant lastAttemptAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false,
        foreignKey = @ForeignKey(name = "fk_trusted_device_user")
    )
    private UserEntity user;

    // ===== FACTORY =====
    public static TrustedDeviceEntity newInactiveDevice(
            UserEntity user,
            DeviceInfo deviceInfo,
            String tokenHash,
            Instant expireAt
    ) {
        return TrustedDeviceEntity.builder()
                .user(user)
                .deviceHash(deviceInfo.deviceHash())
                .ipAddress(deviceInfo.ipAddress())
                .contextHash(deviceInfo.contextHash())
                .tokenStatus(TokenStatus.INACTIVE)
                .verificationCode(tokenHash)
                .expireAt(expireAt)
                .alertSent(false)
                .attempts(0)
                .build();
    }



    // ===== DOMAIN LOGIC =====
    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(Instant.now());
    }

    public boolean isExpired() {
        return expireAt != null && expireAt.isBefore(Instant.now());
    }

    public void markVerified() {
        this.tokenStatus = TokenStatus.ACTIVE;
        this.verificationCode = null;
        this.expireAt = null;
        this.lastAttemptAt = Instant.now();
        this.attempts = 0;
    }


    public void increaseAttempt(int max, long lockMinutes) {
        this.attempts++;
        if (this.attempts >= max) {
            this.lockedUntil =
                    Instant.now().plus(lockMinutes, ChronoUnit.MINUTES);
            this.attempts = 0;
        }
    }



    public void markAlertSent() {
        this.alertSent = true;
    }






}

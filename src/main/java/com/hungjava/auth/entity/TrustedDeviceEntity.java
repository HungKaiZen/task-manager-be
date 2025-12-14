package com.hungjava.auth.entity;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.user.entity.model.AbstractEntity;
import com.hungjava.user.entity.model.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;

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
}

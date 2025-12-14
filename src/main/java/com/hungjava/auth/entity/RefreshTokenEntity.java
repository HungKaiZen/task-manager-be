package com.hungjava.auth.entity;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.user.entity.model.AbstractEntity;
import com.hungjava.user.entity.model.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "tbl_refresh_token")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshTokenEntity extends AbstractEntity<Long> {
    @Column(name = "device_hash", nullable = false)
    private String deviceHash;
    @Column(nullable = false)
    private String ipAddress;
    @Column(name = "token_hash", nullable = false, length = 300)
    private String tokenHash;
    @Column(name = "expiry_date", nullable = false)
    private Instant expiryDate;
    @Enumerated(EnumType.STRING)
    @Column(name = "token_status", nullable = false)
    private TokenStatus tokenStatus;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;
}

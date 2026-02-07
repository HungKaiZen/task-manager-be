package com.hungjava.auth.domain.entity;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.user.domain.entity.AbstractEntity;
import com.hungjava.user.domain.entity.UserEntity;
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
    @Column(nullable = false)
    private String jti;
    @Enumerated(EnumType.STRING)
    @Column(name = "token_status", nullable = false)
    private TokenStatus tokenStatus;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;
}

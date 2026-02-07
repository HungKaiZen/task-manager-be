package com.hungjava.auth.domain.entity;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.domain.enums.VerificationType;
import com.hungjava.user.domain.entity.AbstractEntity;
import com.hungjava.user.domain.entity.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "tbl_user_verification")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserVerificationEntity extends AbstractEntity<Long> {
    @Column(name = "verification_token")
    private String verificationToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_type", nullable = false)
    private VerificationType verificationType;

    @Column(name = "expire_at", nullable = false)
    private Instant expireAt;

    @Column(nullable = false)
    private boolean used = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "token_status", nullable = false)
    private TokenStatus tokenStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;
}

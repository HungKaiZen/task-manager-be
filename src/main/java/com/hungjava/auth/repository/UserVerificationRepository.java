package com.hungjava.auth.repository;

import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.user.domain.entity.UserEntity;
import com.hungjava.auth.domain.entity.UserVerificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserVerificationRepository extends JpaRepository<UserVerificationEntity, Long> {

    List<UserVerificationEntity> findByUserAndTokenStatus(UserEntity user, TokenStatus tokenStatus);

    Optional<UserVerificationEntity> findTopByVerificationTokenAndTokenStatusOrderByCreatedAtDesc(String verificationToken, TokenStatus tokenStatus);

    long countByUserAndCreatedAtAfter(UserEntity user, Instant createdAtAfter);
}

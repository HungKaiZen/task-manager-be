package com.hungjava.user.repository;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.user.entity.model.UserEntity;
import com.hungjava.user.entity.model.UserVerificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserVerificationRepository extends JpaRepository<UserVerificationEntity, Long> {

    List<UserVerificationEntity> findByUserAndTokenStatus(UserEntity user, TokenStatus tokenStatus);

    Optional<UserVerificationEntity> findTopByVerificationTokenAndTokenStatusOrderByCreatedAtDesc(String verificationToken, TokenStatus tokenStatus);

    long countByUserAndCreatedAtAfter(UserEntity user, Instant createdAtAfter);
}

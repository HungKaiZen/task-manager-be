package com.hungjava.auth.service;

import com.hungjava.auth.presentation.dto.RequestContext;
import com.hungjava.common.exception.VerificationException;
import com.hungjava.user.domain.entity.UserEntity;
import jakarta.mail.MessagingException;

public interface EmailVerificationService {

    void createAndSendVerificationToken(UserEntity user);

    void resendVerificationByEmail(String email);

    String verifyToken(String token, RequestContext requestContext) throws VerificationException;
}

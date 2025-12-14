package com.hungjava.user.service;

import com.hungjava.common.constants.TokenStatus;
import com.hungjava.common.context.RequestContext;
import com.hungjava.common.exception.VerificationException;
import com.hungjava.user.entity.model.UserEntity;
import com.hungjava.user.entity.model.UserVerificationEntity;

import java.util.List;

public interface EmailVerificationService {

    void createAndSendVerificationToken(UserEntity user);

    void resendVerificationByEmail(String email);

    String verifyToken(String token, RequestContext requestContext) throws VerificationException;
}

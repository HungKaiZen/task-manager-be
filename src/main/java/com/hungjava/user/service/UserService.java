package com.hungjava.user.service;

import com.hungjava.auth.presentation.dto.RequestContext;
import com.hungjava.user.presentation.dto.request.ChangeEmailRequest;
import com.hungjava.user.presentation.dto.request.ChangePasswordRequest;
import com.hungjava.user.presentation.dto.request.ChangePhoneNumberRequest;
import com.hungjava.user.presentation.dto.request.UserCreationRequest;
import com.hungjava.user.presentation.dto.response.UserDetailResponse;
import com.hungjava.user.presentation.dto.response.UserResponse;
import com.hungjava.user.domain.entity.UserEntity;
import jakarta.mail.MessagingException;

public interface UserService {

    UserEntity getUserByUsername(String username);

    UserEntity getUserForLogin(String username);

    UserEntity getUserByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    void saveUser(UserEntity user);

    UserResponse register(UserCreationRequest userDTO, RequestContext requestContext);

    void updateUser(UserEntity user);

    void deleteUser(Long userId);

    UserDetailResponse getUserDetails(Long userId);

    void changeEmail(Long userId, ChangeEmailRequest dto);

    void changePhoneNumber(Long userId, ChangePhoneNumberRequest dto);

    void changePassword(Long userId, ChangePasswordRequest dto);
}

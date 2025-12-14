package com.hungjava.user.service;

import com.hungjava.common.context.RequestContext;
import com.hungjava.user.dto.request.UserCreationRequest;
import com.hungjava.user.dto.response.UserResponse;
import com.hungjava.user.entity.model.UserEntity;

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


}

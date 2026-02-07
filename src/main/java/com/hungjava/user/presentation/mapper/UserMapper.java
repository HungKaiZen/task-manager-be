package com.hungjava.user.presentation.mapper;

import com.hungjava.user.domain.enums.Gender;
import com.hungjava.user.presentation.dto.request.UserCreationRequest;
import com.hungjava.user.presentation.dto.response.UserResponse;
import com.hungjava.user.domain.entity.UserEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

public class UserMapper {
    private static final String avatarUrl = "uploads/avatars/default-avatar.png";

    public static UserEntity toEntity(UserCreationRequest dto) {
        if (dto == null)  return null;
        return UserEntity.builder()
                .fullName(dto.getFullName())
                .gender(Gender.valueOf(dto.getGender().toUpperCase()))
                .birthDate(dto.getBirthDate())
                .phoneNumber(dto.getPhoneNumber())
                .email(dto.getEmail())
                .username(dto.getUsername())
                .password(dto.getPassword())
                .avatarUrl(avatarUrl)
                .build();
    }

    public static void updateEntity(UserEntity userEntity, UserCreationRequest dto) {
        if(dto.getEmail() != null) {
            userEntity.setEmail(dto.getEmail());
        }

    }

    public static UserResponse toResponse(UserEntity userEntity) {
        return UserResponse.builder()
                .id(userEntity.getId())
                .username(userEntity.getUsername())
                .build();
    }
}

package com.hungjava.user.mapper;

import com.hungjava.common.constants.Gender;
import com.hungjava.user.dto.request.UserCreationRequest;
import com.hungjava.user.dto.response.UserResponse;
import com.hungjava.user.entity.model.UserEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    @Value("${app.avatar-url}")
    private String avatarUrl;

    public UserEntity toEntity(UserCreationRequest dto) {
        if (dto == null)  return null;
        return UserEntity.builder()
                .fullName(dto.getFullName())
                .gender(Gender.valueOf(dto.getGender()))
                .birthDate(dto.getDateOfBirth())
                .phoneNumber(dto.getPhoneNumber())
                .email(dto.getEmail())
                .username(dto.getUsername())
                .password(dto.getPassword())
                .avatarUrl(avatarUrl)
                .build();
    }

    public void updateEntity(UserEntity userEntity, UserCreationRequest dto) {
        if(dto.getEmail() != null) {
            userEntity.setEmail(dto.getEmail());
        }

    }

    public UserResponse toResponse(UserEntity userEntity) {
        return UserResponse.builder()
                .id(userEntity.getId())
                .username(userEntity.getUsername())
                .build();
    }
}

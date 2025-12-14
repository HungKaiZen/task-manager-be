package com.hungjava.user.service.impl;

import com.hungjava.auth.entity.TrustedDeviceEntity;
import com.hungjava.auth.service.TrustedDeviceService;
import com.hungjava.common.config.PasswordConfig;
import com.hungjava.common.constants.TokenStatus;
import com.hungjava.common.constants.UserStatus;
import com.hungjava.common.constants.UserType;
import com.hungjava.common.context.RequestContext;
import com.hungjava.common.service.EmailService;
import com.hungjava.user.dto.request.UserCreationRequest;
import com.hungjava.user.dto.response.UserResponse;
import com.hungjava.user.entity.model.AddressEntity;
import com.hungjava.user.entity.model.UserEntity;
import com.hungjava.user.mapper.UserMapper;
import com.hungjava.user.repository.AddressRepository;
import com.hungjava.user.repository.UserRepository;
import com.hungjava.user.service.EmailVerificationService;
import com.hungjava.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j(topic = "USER SERVICE")
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final PasswordConfig passwordConfig;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final TrustedDeviceService trustedDeviceService;
    private final EmailVerificationService emailVerificationService;

    @Override
    public UserEntity getUserByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Override
    public UserEntity getUserForLogin(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    @Override
    public UserEntity getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void saveUser(UserEntity user) {
        userRepository.save(user);
    }

    @Override
    @Transactional
    public UserResponse register(UserCreationRequest userDTO, RequestContext requestContext) {
        log.info("Registering user");
        // check existed email
        if (existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Email address already in use");
        }

        if (existsByUsername(userDTO.getUsername())) {
            throw new IllegalArgumentException("Username already in use");
        }

        if (!userDTO.getPassword().equals(userDTO.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        UserEntity userEntity = userMapper.toEntity(userDTO);
        userEntity.setUserType(UserType.NORMAL);
        userEntity.setUserStatus(UserStatus.PENDING);
        userEntity.setFailAttempts(0);
        userEntity.setPassword(passwordConfig.passwordEncoder().encode(userDTO.getPassword()));
        userRepository.save(userEntity);

        if (userDTO.getAddresses() != null && !userDTO.getAddresses().isEmpty()) {
            List<AddressEntity> entities = userDTO.getAddresses().stream().map(address -> {
                AddressEntity addressEntity = new AddressEntity();
                addressEntity.setApartmentNumber(address.getApartmentNumber());
                addressEntity.setFloor(address.getFloor());
                addressEntity.setBuilding(address.getBuilding());
                addressEntity.setStreetNumber(address.getStreetNumber());
                addressEntity.setStreetName(address.getStreetName());
                addressEntity.setCity(address.getCity());
                addressEntity.setCountry(address.getCountry());
                addressEntity.setAddressType(address.getAddressType());
                addressEntity.setUserId(userEntity.getId());
                return addressEntity;
            }).toList();
            addressRepository.saveAll(entities);
        }

        emailVerificationService.createAndSendVerificationToken(userEntity);

        return UserResponse.builder()
                .id(userEntity.getId())
                .username(userEntity.getUsername())
                .build();
    }

    @Override
    public void updateUser(UserEntity user) {
        userRepository.save(user);
    }

    @Override
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
}

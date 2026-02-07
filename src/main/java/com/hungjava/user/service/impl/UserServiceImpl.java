package com.hungjava.user.service.impl;

import com.hungjava.config.PasswordConfig;
import com.hungjava.auth.security.current.CurrentUser;
import com.hungjava.user.domain.enums.UserStatus;
import com.hungjava.user.domain.enums.UserType;
import com.hungjava.auth.presentation.dto.RequestContext;
import com.hungjava.user.presentation.dto.request.ChangeEmailRequest;
import com.hungjava.user.presentation.dto.request.ChangePasswordRequest;
import com.hungjava.user.presentation.dto.request.ChangePhoneNumberRequest;
import com.hungjava.user.presentation.dto.request.UserCreationRequest;
import com.hungjava.user.presentation.dto.response.AddressResponse;
import com.hungjava.user.presentation.dto.response.UserDetailResponse;
import com.hungjava.user.presentation.dto.response.UserResponse;
import com.hungjava.user.domain.entity.AddressEntity;
import com.hungjava.user.domain.entity.UserEntity;
import com.hungjava.user.presentation.mapper.AddressMapper;
import com.hungjava.user.presentation.mapper.UserMapper;
import com.hungjava.user.repository.AddressRepository;
import com.hungjava.user.repository.UserRepository;
import com.hungjava.auth.service.EmailVerificationService;
import com.hungjava.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j(topic = "USER SERVICE")
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final PasswordConfig passwordConfig;
    private final UserRepository userRepository;
    private final CurrentUser currentUserProvider;
    private final AddressRepository addressRepository;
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

        UserEntity userEntity = UserMapper.toEntity(userDTO);
        userEntity.setUserType(UserType.NORMAL);
        userEntity.setUserStatus(UserStatus.PENDING);
        userEntity.setEmailVerified(false);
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

    @Override
    public UserDetailResponse getUserDetails(Long userId) {
        UserEntity userEntity = getUserEntity(userId);
        List<AddressEntity> addressEntities = addressRepository.findByUserId(userEntity.getId());
        List<AddressResponse> addressResponses = new ArrayList<>();
        addressEntities.forEach(addressEntity -> {
            AddressResponse addressResponse = AddressMapper.toResponse(addressEntity);
            addressResponses.add(addressResponse);
        });
        return UserDetailResponse.builder()
                .fullName(userEntity.getFullName())
                .username(userEntity.getUsername())
                .avatar(userEntity.getAvatarUrl())
                .email(userEntity.getEmail())
                .phoneNumber(userEntity.getPhoneNumber())
                .gender(String.valueOf(userEntity.getGender()))
                .birthday(userEntity.getBirthDate())
                .addresses(addressResponses)
                .build();
    }

    @Override
    public void changeEmail(Long userId, ChangeEmailRequest dto)  {
        log.info("change email for userId: {}", userId);

        UserEntity userEntity = getUserEntity(userId);
        userEntity.setEmailVerified(false);
        userEntity.setPendingEmail(dto.getNewEmail());

        userRepository.save(userEntity);

        emailVerificationService.createAndSendVerificationToken(userEntity);
    }

    @Override
    public void changePhoneNumber(Long userId, ChangePhoneNumberRequest dto) {
        log.info("change phone number for userId: {}", userId);

        UserEntity userEntity = getUserEntity(userId);
        userEntity.setPhoneNumber(dto.getPhoneNumber());

        userRepository.save(userEntity);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest dto) {
        log.info("change password for userId: {} ", userId);

        UserEntity userEntity = getUserEntity(userId);

        if (!passwordConfig.passwordEncoder().matches(dto.getPassword(), userEntity.getPassword())) {
            throw new BadCredentialsException("Old password is correct");
        };

        if (!dto.getConfirmPassword().equals(dto.getNewPassword())) {
            throw new BadCredentialsException("Password do not matches");
        }

        userEntity.setPassword(passwordConfig.passwordEncoder().encode(dto.getNewPassword()));

        userRepository.save(userEntity);

    }



    // =========== internal =============//
    private UserEntity getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }


}

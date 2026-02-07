package com.hungjava.user.presentation.dto.request;

import com.hungjava.common.validator.*;
import com.hungjava.user.domain.enums.Gender;
import com.hungjava.user.domain.entity.AddressEntity;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Getter
public class UserCreationRequest implements Serializable {

    @NotBlank(message = "full name must be not blank")
    private String fullName;

    @NotNull(message = "gender must be not null")
    @EnumValue(enumClass = Gender.class, ignoreCase = true)
    private String gender;

    @NotNull(message = "birth date must be not null")
    private LocalDate birthDate;

    @NotNull(message = "phone number must be not null")
    @PhoneNumber(region = "VN")
    private String phoneNumber;

    @NotNull(message = "email must be not null")
    @EmailValue
    private String email;

    @NotBlank(message = "username must be not blank")
    private String username;

    @NotBlank(message = "password must be not blank")
    @PasswordStrength(minLength = 8, requiredDigit = true, requiredSpecialChar = true, requiredUpperCase = true)
    private String password;

    @NotBlank(message = "confirm password must be not blank")
    @PasswordStrength(minLength = 8, requiredDigit = true, requiredSpecialChar = true, requiredUpperCase = true)
    private String confirmPassword;

    @NotNull(message = "gender must be not null")
    private List<AddressCreationRequest> addresses;
}

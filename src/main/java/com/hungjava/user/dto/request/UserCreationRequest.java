package com.hungjava.user.dto.request;

import com.hungjava.common.constants.Gender;
import com.hungjava.common.validator.BirthdayValidator;
import com.hungjava.common.validator.EnumValueValidator;
import com.hungjava.common.validator.PhoneValidator;
import com.hungjava.user.entity.model.AddressEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import org.springframework.boot.autoconfigure.amqp.RabbitConnectionDetails;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Getter
public class UserCreationRequest implements Serializable {

    @NotBlank(message = "full name must be not blank")
    @Min(value = 3, message = "full name must be at least 3 characters long")
    private String fullName;

    @NotNull(message = "gender must be not null")
    @EnumValueValidator(name = "gender", enumClass = Gender.class)
    private String gender;

    @NotNull(message = "gender must be not null")
    @BirthdayValidator
    private Date dateOfBirth;

    @NotNull(message = "gender must be not null")
    @PhoneValidator
    private String phoneNumber;

    @NotNull(message = "gender must be not null")
    @Email(message = "Invalid email")
    private String email;

    @NotNull(message = "gender must be not null")
    @Min(value = 6, message = "username must be at least 6 characters long")
    private String username;

    @NotBlank(message = "password must be not blank")
    @Min(value = 6, message = "password must be at least 6 characters long")
    private String password;

    private String confirmPassword;

    @NotNull(message = "gender must be not null")
    private List<AddressEntity> addresses;
}

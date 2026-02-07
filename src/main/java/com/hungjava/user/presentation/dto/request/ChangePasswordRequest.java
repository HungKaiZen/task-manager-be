package com.hungjava.user.presentation.dto.request;

import com.hungjava.common.validator.PasswordStrength;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class ChangePasswordRequest {

    @NotBlank(message = "password must be not blank")
    private String password;

    @NotBlank(message = "new password must be not blank")
    @PasswordStrength(minLength = 8, requiredUpperCase = true, requiredDigit = true, requiredSpecialChar = true)
    private String newPassword;

    @NotBlank(message = "confirm new password must be not blank")
    @PasswordStrength(minLength = 8, requiredUpperCase = true, requiredDigit = true, requiredSpecialChar = true)
    private String confirmPassword;
}

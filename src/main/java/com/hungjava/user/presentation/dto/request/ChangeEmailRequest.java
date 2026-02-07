package com.hungjava.user.presentation.dto.request;

import com.hungjava.common.validator.EmailValue;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ChangeEmailRequest {

    @NotNull(message = "email must be not null")
    @EmailValue
    private String newEmail;
}

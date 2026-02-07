package com.hungjava.user.presentation.dto.request;

import com.hungjava.common.validator.PhoneNumber;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ChangePhoneNumberRequest {

    @NotNull(message = "phone number must be not null")
    @PhoneNumber
    private String phoneNumber;


}

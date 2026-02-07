package com.hungjava.auth.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

import java.io.Serializable;

@Getter
public class LoginRequest implements Serializable {
    @NotBlank(message = "username must be not blank")
    private String username;
    @NotBlank(message = "username must be not blank")
    private String password;
    private String platform;  // web or mobile
    private String deviceToken;
    private String versionUp;
}

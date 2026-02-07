package com.hungjava.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@ConfigurationProperties(prefix = "security.expiration")
@Getter
@Setter
public class SecurityExpirationProperties {

    private Duration accessToken;

    private Duration refreshToken;

    private Duration deviceVerification;

    private Duration trustedDevice;

    private Duration emailVerification;

    private Duration resendWindow;
}

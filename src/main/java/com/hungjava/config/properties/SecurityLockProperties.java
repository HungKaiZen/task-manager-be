package com.hungjava.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Getter @Setter
@Configuration
@ConfigurationProperties(prefix = "security.login")
public class SecurityLockProperties {

    private int maxAttempts;
    private Duration lockMinutes;

}

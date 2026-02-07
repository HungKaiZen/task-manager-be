package com.hungjava.auth.util;

import com.hungjava.auth.domain.enums.ExpirationType;
import com.hungjava.auth.presentation.dto.TokenTime;
import com.hungjava.config.properties.SecurityExpirationProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class ExpirationTimeProvider {

    private final TimeProvider timeProvider;
    private final SecurityExpirationProperties properties;



    public TokenTime nowPlus(ExpirationType type) {
        Instant now = timeProvider.now();

        Duration ttl = switch (type) {
            case ACCESS_TOKEN -> properties.getAccessToken();

            case REFRESH_TOKEN -> properties.getRefreshToken();

            case DEVICE_VERIFICATION -> properties.getDeviceVerification();

            case TRUSTED_DEVICE -> properties.getTrustedDevice();

            case EMAIL_VERIFICATION -> properties.getEmailVerification();

            case RESEND_WINDOW -> properties.getResendWindow();
        };

        return new TokenTime(
                now,
                now.plus(ttl)
        );
    }




}

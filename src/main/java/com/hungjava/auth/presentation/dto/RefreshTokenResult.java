package com.hungjava.auth.presentation.dto;

import java.time.Instant;

public record RefreshTokenResult(
        String token,
        String jti,
        Instant expiry
) {

}

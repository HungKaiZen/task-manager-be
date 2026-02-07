package com.hungjava.auth.presentation.dto;

import java.time.Instant;

public record TokenTime(
        Instant issuedAt,
        Instant expiresAt
) {}

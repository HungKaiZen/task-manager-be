package com.hungjava.common.util;

import java.security.SecureRandom;

public class TokenGeneratorUtil {
    private static final SecureRandom random = new SecureRandom();

    // generate verification code 6 digit
    public static String generateVerificationCode() {
        int code = random.nextInt(900000) + 100000;
        return String.valueOf(code);
    }
}

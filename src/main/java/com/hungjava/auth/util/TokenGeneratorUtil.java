package com.hungjava.auth.util;

import java.security.SecureRandom;
import java.util.Base64;

public class TokenGeneratorUtil {
    private static final SecureRandom random = new SecureRandom();

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int CODE_LENGTH = 6;
    private static final int MAX = (int) Math.pow(10, CODE_LENGTH);

    private static final int TOKEN_BYTE_LENGTH = 32;

    private TokenGeneratorUtil() {}

    // generate verification code 6 digit
    public static String generateVerificationCode() {
        int number = SECURE_RANDOM.nextInt(MAX);
        return String.format("%0" + CODE_LENGTH + "d", number);
    }



    /**
     * Generate a cryptographically secure, URL-safe random token.
     *
     * <p>This method generates a high-entropy opaque token using {@link SecureRandom}.
     * The token contains no embedded information and cannot be validated without
     * server-side storage.</p>
     *
     * <p>Typical use cases:
     * <ul>
     *   <li>Refresh tokens</li>
     *   <li>Password reset tokens</li>
     *   <li>Email verification tokens</li>
     *   <li>CSRF tokens</li>
     *   <li>Internal API keys (non-user scoped)</li>
     * </ul>
     *
     * <p>Security notes:
     * <ul>
     *   <li>The returned token MUST be stored in hashed form (never plain text)</li>
     *   <li>The token MUST be associated with a specific user/context</li>
     *   <li>The token MUST have a limited lifetime and support revocation</li>
     *   <li>This token MUST NOT be used as a JWT or contain claims</li>
     * </ul>
     *
     * @return a cryptographically secure opaque token suitable for authentication flows
     */
    public static String generateSecureToken() {
        byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];
        SECURE_RANDOM.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }



}

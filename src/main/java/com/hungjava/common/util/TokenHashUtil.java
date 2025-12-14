package com.hungjava.common.util;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Component
public class TokenHashUtil {
    public String hash(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashedBytes);
        }catch (Exception e) {
            throw new RuntimeException("Could not hash token: ", e);
        }
    }

    public boolean matches(String token, String hashed) {
        return hash(token).equals(hashed);
    }
}

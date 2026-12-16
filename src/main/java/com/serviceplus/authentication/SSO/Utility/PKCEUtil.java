package com.serviceplus.authentication.SSO.Utility;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class PKCEUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public String generateCodeVerifier() {

        byte[] code = new byte[32];
        SECURE_RANDOM.nextBytes(code);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(code);
    }

    public String generateCodeChallenge(String codeVerifier) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);

        } catch (Exception ex) {
            throw new RuntimeException("Unable to generate PKCE Challenge", ex);
        }
    }
}

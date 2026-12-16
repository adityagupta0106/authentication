package com.serviceplus.authentication.util;

import java.security.SecureRandom;

public class KeyGenerator {

	    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$!)(*^&%";
	    private static final int DEFAULT_KEY_LENGTH = 24;
	    private static final SecureRandom secureRandom = new SecureRandom();

	    public static String generateKey(int length) {
	        StringBuilder passKey = new StringBuilder(length);
	        for (int i = 0; i < length; i++) {
	            int randomIndex = secureRandom.nextInt(CHARACTERS.length());
	            passKey.append(CHARACTERS.charAt(randomIndex));
	        }
	        return passKey.toString();
	    }

	    public static String generateKey() {
	        return generateKey(DEFAULT_KEY_LENGTH);
	    }
}

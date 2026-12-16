package com.serviceplus.authentication.util;

import java.security.SecureRandom;
import java.util.Base64;

public class GenerateLoginToken {

	public static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

	private static final int SECURE_TOKEN_LENGTH = 32;

	private static final SecureRandom random = new SecureRandom();

	private static final char[] symbols = CHARACTERS.toCharArray();

	private static final char[] buf = new char[SECURE_TOKEN_LENGTH];

	public static String getToken() {

		for (int idx = 0; idx < buf.length; ++idx)
			buf[idx] = symbols[random.nextInt(symbols.length)];

		return new String(buf);
	}

	public static String getSalt() {

		try {
			SecureRandom sr = new SecureRandom();
			byte[] salt = new byte[16];
			sr.nextBytes(salt);
            return Base64.getEncoder().encodeToString(salt);

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}

	}
}

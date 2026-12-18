package com.energy.pmu.database;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Passwords {
    static final String PREFIX = "$epms$pbkdf2-sha256$600000$";
    private static final SecureRandom RANDOM = new SecureRandom();

    static String encode(String password) {
        if (password == null || password.length() < 12 || password.isBlank())
            throw new IllegalArgumentException("Enter at least 12 characters.");
        return hash(password);
    }

    static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        Base64.Encoder enc = Base64.getEncoder();
        return PREFIX + enc.encodeToString(salt) + "$" + enc.encodeToString(derive(password, salt));
    }

    static boolean matches(String password, String record) {
        if (record == null || password == null || password.isEmpty() || !record.startsWith(PREFIX)) return false;
        String[] parts = record.substring(PREFIX.length()).split("[$]", -1);
        if (parts.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            return salt.length == 16 && MessageDigest.isEqual(
                    Base64.getDecoder().decode(parts[1]), derive(password, salt));
        } catch (IllegalArgumentException badFormat) { return false; }
    }

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally { spec.clearPassword(); }
    }
}

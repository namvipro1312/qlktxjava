package com.qlktx.service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class SessionToken {
    private static final SecureRandom RANDOM = new SecureRandom();

    private SessionToken() { }

    public static String create() {
        byte[] token = new byte[32];
        RANDOM.nextBytes(token);
        return HexFormat.of().formatHex(token);
    }

    public static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Thiếu hỗ trợ SHA-256.", ex);
        }
    }
}

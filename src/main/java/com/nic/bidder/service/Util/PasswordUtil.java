package com.nic.bidder.service.Util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {

    private static final BCryptPasswordEncoder bcryptEncoder = new BCryptPasswordEncoder(12);

    public static String hashPassword(String password) {
        return bcryptEncoder.encode(password);
    }

    public static boolean validatePassword(String rawPassword, String hashedPassword) {
        return bcryptEncoder.matches(rawPassword, hashedPassword);
    }
}

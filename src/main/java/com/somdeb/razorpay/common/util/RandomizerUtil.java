package com.somdeb.razorpay.common.util;

import java.security.SecureRandom;


public class RandomizerUtil {
    private static final SecureRandom random = new SecureRandom();
    public static String randombase64(int length) {
        byte[] bytes = new byte[length*4/3];
        random.nextBytes(bytes);
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

    }
}















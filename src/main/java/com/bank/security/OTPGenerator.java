package com.bank.security;

import java.util.Random;

public class OTPGenerator {
    private static final int OTP_LENGTH = 6;
    private static final Random random = new Random();

    public static String generateOTP() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    // Simulate OTP sending (in real application, this would send SMS or email)
    public static void sendOTP(String username, String otp) {
        System.out.println("=== OTP SIMULATION ===");
        System.out.println("OTP for user " + username + ": " + otp);
        System.out.println("This OTP will expire in 5 minutes.");
        System.out.println("======================");
    }
}


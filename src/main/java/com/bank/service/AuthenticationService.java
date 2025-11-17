package com.bank.service;

import com.bank.dao.OTPDAO;
import com.bank.dao.UserDAO;
import com.bank.model.OTP;
import com.bank.model.User;
import com.bank.security.OTPGenerator;
import com.bank.security.PasswordHasher;

public class AuthenticationService {
    private final UserDAO userDAO;
    private final OTPDAO otpDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
        this.otpDAO = new OTPDAO();
    }

    public User login(String username, String password) {
        User user = userDAO.findByUsername(username);
        if (user == null || !user.isActive()) {
            return null;
        }

        if (PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    public String generateOTP(String username) {
        User user = userDAO.findByUsername(username);
        if (user == null) {
            return null;
        }

        String otpCode = OTPGenerator.generateOTP();
        OTP otp = new OTP(otpCode, username);
        otpDAO.create(otp);
        OTPGenerator.sendOTP(username, otpCode);
        return otpCode;
    }

    public boolean verifyOTP(String username, String otpCode) {
        OTP otp = otpDAO.findValidOTP(username, otpCode);
        if (otp != null && otp.isValid()) {
            otpDAO.markAsUsed(username, otpCode);
            return true;
        }
        return false;
    }

    public boolean register(String username, String password, String fullName, String email, String phone) {
        if (userDAO.findByUsername(username) != null) {
            return false; // Username already exists
        }

        String passwordHash = PasswordHasher.hashPassword(password);
        User user = new User(username, passwordHash, "USER", fullName, email, phone);
        return userDAO.create(user);
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        User user = userDAO.findByUsername(username);
        if (user == null || !PasswordHasher.verifyPassword(oldPassword, user.getPasswordHash())) {
            return false;
        }

        String newPasswordHash = PasswordHasher.hashPassword(newPassword);
        user.setPasswordHash(newPasswordHash);
        return userDAO.update(user);
    }
}


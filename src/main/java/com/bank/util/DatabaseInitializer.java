package com.bank.util;

import java.math.BigDecimal;

import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.User;
import com.bank.security.PasswordHasher;
import com.bank.service.AccountService;
import com.bank.service.TransactionService;

public class DatabaseInitializer {
    public static void initializeSampleData() {
        UserDAO userDAO = new UserDAO();
        AccountService accountService = new AccountService();
        TransactionService transactionService = new TransactionService();

        // Create admin user
        if (userDAO.findByUsername("admin") == null) {
            String adminPasswordHash = PasswordHasher.hashPassword("admin123");
            User admin = new User("admin", adminPasswordHash, "ADMIN", "Administrator", "admin@bank.com", "0123456789");
            userDAO.create(admin);
            System.out.println("Admin user created: username=admin, password=admin123");
        }

        // Create test user
        User testUser = userDAO.findByUsername("user");
        if (testUser == null) {
            String userPasswordHash = PasswordHasher.hashPassword("user123");
            testUser = new User("user", userPasswordHash, "USER", "Test User", "user@bank.com", "0987654321");
            userDAO.create(testUser);
            testUser = userDAO.findByUsername("user");
            System.out.println("Test user created: username=user, password=user123");
        }

        // Create sample accounts for test user
        if (testUser != null) {
            java.util.List<Account> userAccounts = accountService.getUserAccounts(testUser.getId());
            if (userAccounts.isEmpty()) {
                Account savingAccount = accountService.createAccount(testUser.getId(), AccountType.SAVING);
                if (savingAccount != null) {
                    // Add initial balance
                    transactionService.deposit(savingAccount.getAccountNumber(), new BigDecimal("1000000"), "Initial deposit");
                    System.out.println("Saving account created for test user: " + savingAccount.getAccountNumber());
                }

                Account checkingAccount = accountService.createAccount(testUser.getId(), AccountType.CHECKING);
                if (checkingAccount != null) {
                    // Add initial balance
                    transactionService.deposit(checkingAccount.getAccountNumber(), new BigDecimal("500000"), "Initial deposit");
                    System.out.println("Checking account created for test user: " + checkingAccount.getAccountNumber());
                }
            }
        }
    }
}


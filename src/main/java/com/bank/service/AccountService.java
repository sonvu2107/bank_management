package com.bank.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import com.bank.model.AccountType;

public class AccountService {
    private final AccountDAO accountDAO;

    public AccountService() {
        this.accountDAO = new AccountDAO();
    }

    public Account createAccount(int userId, AccountType accountType) {
        String accountNumber = generateAccountNumber();
        Account account = new Account(accountNumber, userId, accountType);
        if (accountDAO.create(account)) {
            return accountDAO.findByAccountNumber(accountNumber);
        }
        return null;
    }

    public Account getAccountByNumber(String accountNumber) {
        return accountDAO.findByAccountNumber(accountNumber);
    }

    public Account getAccountById(int accountId) {
        return accountDAO.findById(accountId);
    }

    public List<Account> getUserAccounts(int userId) {
        return accountDAO.findByUserId(userId);
    }

    public List<Account> getAllAccounts() {
        return accountDAO.findAll();
    }

    public boolean updateAccount(Account account) {
        return accountDAO.update(account);
    }

    public boolean updateBalance(int accountId, BigDecimal newBalance) {
        return accountDAO.updateBalance(accountId, newBalance);
    }

    private String generateAccountNumber() {
        // Generate a unique 10-digit account number
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 4);
        return (timestamp.substring(timestamp.length() - 6) + random).substring(0, 10);
    }
}


package com.bank.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;

public class InterestService {
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final ScheduledExecutorService scheduler;

    public InterestService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.scheduler = Executors.newScheduledThreadPool(1);
        startInterestCalculationScheduler();
    }

    public void calculateInterest(Account account) {
        if (account == null || !account.isActive()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastCalculation = account.getLastInterestCalculation();
        long daysSinceLastCalculation = ChronoUnit.DAYS.between(lastCalculation, now);

        if (daysSinceLastCalculation < 1) {
            return; // Calculate interest daily
        }

        BigDecimal balance = account.getBalance();
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        // Calculate daily interest
        BigDecimal dailyRate = BigDecimal.valueOf(account.getAccountType().getDailyInterestRate());
        BigDecimal interest = balance.multiply(dailyRate)
                .multiply(BigDecimal.valueOf(daysSinceLastCalculation))
                .setScale(2, RoundingMode.HALF_UP);

        if (interest.compareTo(BigDecimal.ZERO) > 0) {
            // Add interest to account
            BigDecimal newBalance = balance.add(interest);
            account.setBalance(newBalance);
            account.setLastInterestCalculation(now);
            accountDAO.update(account);

            // Create interest transaction
            Transaction transaction = new Transaction();
            transaction.setTransactionId("INT" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
            transaction.setAccountId(account.getId());
            transaction.setTransactionType(TransactionType.INTEREST);
            transaction.setAmount(interest);
            transaction.setBalanceBefore(balance);
            transaction.setBalanceAfter(newBalance);
            transaction.setDescription("Interest payment for " + daysSinceLastCalculation + " days");
            transaction.setStatus("SUCCESS");
            transaction.setTransactionDate(now);
            
            transactionDAO.create(transaction);
        } else {
            // Update last calculation time even if no interest
            account.setLastInterestCalculation(now);
            accountDAO.update(account);
        }
    }

    public void calculateInterestForAllAccounts() {
        List<Account> accounts = accountDAO.findAll();
        for (Account account : accounts) {
            calculateInterest(account);
        }
    }
    
    /**
     * Calculate daily interest for a single account
     * Returns the interest amount without applying it
     */
    public BigDecimal calculateDailyInterest(Account account) {
        if (account == null || !account.isActive()) {
            return BigDecimal.ZERO;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastCalculation = account.getLastInterestCalculation();
        long daysSinceLastCalculation = ChronoUnit.DAYS.between(lastCalculation, now);

        if (daysSinceLastCalculation < 1) {
            return BigDecimal.ZERO; // Calculate interest daily
        }

        BigDecimal balance = account.getBalance();
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Calculate daily interest
        BigDecimal dailyRate = BigDecimal.valueOf(account.getAccountType().getDailyInterestRate());
        BigDecimal interest = balance.multiply(dailyRate)
                .multiply(BigDecimal.valueOf(daysSinceLastCalculation))
                .setScale(2, RoundingMode.HALF_UP);

        return interest;
    }
    
    /**
     * Apply interest to an account
     */
    public boolean applyInterest(int accountId, BigDecimal interest) {
        if (interest.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        Account account = accountDAO.findById(accountId);
        if (account == null || !account.isActive()) {
            return false;
        }
        
        BigDecimal balance = account.getBalance();
        BigDecimal newBalance = balance.add(interest);
        account.setBalance(newBalance);
        account.setLastInterestCalculation(LocalDateTime.now());
        
        if (accountDAO.update(account)) {
            // Create interest transaction
            Transaction transaction = new Transaction();
            transaction.setTransactionId("INT" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
            transaction.setAccountId(account.getId());
            transaction.setTransactionType(TransactionType.INTEREST);
            transaction.setAmount(interest);
            transaction.setBalanceBefore(balance);
            transaction.setBalanceAfter(newBalance);
            transaction.setDescription("Daily interest payment");
            transaction.setStatus("SUCCESS");
            transaction.setTransactionDate(LocalDateTime.now());
            
            transactionDAO.create(transaction);
            return true;
        }
        
        return false;
    }

    private void startInterestCalculationScheduler() {
        // Calculate interest daily at 12:00 AM
        scheduler.scheduleAtFixedRate(() -> {
            try {
                calculateInterestForAllAccounts();
            } catch (Exception e) {
                System.err.println("Error calculating interest: " + e.getMessage());
            }
        }, 0, 1, TimeUnit.DAYS);
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}


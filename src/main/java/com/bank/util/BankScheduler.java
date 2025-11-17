package com.bank.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.event.BankEvent;
import com.bank.event.EventPublisher;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.service.AccountService;
import com.bank.service.InterestService;
import com.bank.service.ScheduledTransferService;
import com.bank.service.StandingOrderService;

/**
 * Advanced Scheduler for automated bank operations
 */
public class BankScheduler {
    private static BankScheduler instance;
    private final ScheduledExecutorService scheduler;
    private final AccountService accountService;
    private final InterestService interestService;
    private final ScheduledTransferService scheduledTransferService;
    private final StandingOrderService standingOrderService;
    private final TransactionDAO transactionDAO;
    private final EventPublisher eventPublisher;
    
    private BankScheduler() {
        this.scheduler = Executors.newScheduledThreadPool(5);
        this.accountService = new AccountService();
        this.interestService = new InterestService();
        this.scheduledTransferService = new ScheduledTransferService();
        this.standingOrderService = new StandingOrderService();
        this.transactionDAO = new TransactionDAO();
        this.eventPublisher = EventPublisher.getInstance();
    }
    
    public static synchronized BankScheduler getInstance() {
        if (instance == null) {
            instance = new BankScheduler();
        }
        return instance;
    }
    
    /**
     * Start all scheduled tasks
     */
    public void start() {
        // Calculate interest daily at 00:00
        scheduleDailyInterestCalculation();
        
        // Check and execute pending transactions every minute
        schedulePendingTransactionCheck();
        
        // Execute scheduled transfers every minute
        scheduleScheduledTransfers();
        
        // Execute standing orders daily at 02:00
        scheduleStandingOrders();
        
        // Generate monthly statements on 1st of each month at 03:00
        scheduleMonthlyStatements();
        
        System.out.println("Bank Scheduler started successfully");
    }
    
    /**
     * Schedule daily interest calculation at 00:00
     */
    private void scheduleDailyInterestCalculation() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                calculateDailyInterest();
            } catch (Exception e) {
                System.err.println("Error in daily interest calculation: " + e.getMessage());
            }
        }, getInitialDelayForTime(LocalTime.of(0, 0)), 24, TimeUnit.HOURS);
    }
    
    /**
     * Schedule pending transaction check every minute
     */
    private void schedulePendingTransactionCheck() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkPendingTransactions();
            } catch (Exception e) {
                System.err.println("Error checking pending transactions: " + e.getMessage());
            }
        }, 0, 1, TimeUnit.MINUTES);
    }
    
    /**
     * Schedule scheduled transfers execution every minute
     */
    private void scheduleScheduledTransfers() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                scheduledTransferService.executePendingTransfers();
            } catch (Exception e) {
                System.err.println("Error executing scheduled transfers: " + e.getMessage());
            }
        }, 0, 1, TimeUnit.MINUTES);
    }
    
    /**
     * Schedule standing orders daily at 02:00
     */
    private void scheduleStandingOrders() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                standingOrderService.executeStandingOrdersForToday();
            } catch (Exception e) {
                System.err.println("Error executing standing orders: " + e.getMessage());
            }
        }, getInitialDelayForTime(LocalTime.of(2, 0)), 24, TimeUnit.HOURS);
    }
    
    /**
     * Schedule monthly statements on 1st of each month at 03:00
     */
    private void scheduleMonthlyStatements() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                generateMonthlyStatements();
            } catch (Exception e) {
                System.err.println("Error generating monthly statements: " + e.getMessage());
            }
        }, getInitialDelayForFirstOfMonth(LocalTime.of(3, 0)), 24 * 30, TimeUnit.HOURS); // Approximate
    }
    
    /**
     * Calculate daily interest for all accounts
     */
    private void calculateDailyInterest() {
        System.out.println("Calculating daily interest at " + LocalDateTime.now());
        
        AccountDAO accountDAO = new AccountDAO();
        List<Account> accounts = accountDAO.findAll();
        
        for (Account account : accounts) {
            if (account.isActive() && account.getAccountType() != null) {
                try {
                    // Calculate interest using InterestService
                    java.math.BigDecimal interest = interestService.calculateDailyInterest(account);
                    
                    if (interest.compareTo(java.math.BigDecimal.ZERO) > 0) {
                        // Apply interest to account
                        interestService.applyInterest(account.getId(), interest);
                        
                        // Publish event
                        eventPublisher.publish(new com.bank.event.BankEvent.InterestCalculatedEvent(account, interest));
                    }
                } catch (Exception e) {
                    System.err.println("Error calculating interest for account " + account.getAccountNumber() + 
                                     ": " + e.getMessage());
                }
            }
        }
        
        System.out.println("Daily interest calculation completed");
    }
    
    /**
     * Check for pending transactions that need attention
     */
    private void checkPendingTransactions() {
        List<Transaction> pendingTransactions = transactionDAO.findByStatus("PENDING");
        
        // Check if any pending transactions are older than 24 hours
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        for (Transaction transaction : pendingTransactions) {
            if (transaction.getTransactionDate().isBefore(twentyFourHoursAgo)) {
                // Notify admin about old pending transaction
                eventPublisher.publish(new com.bank.event.BankEvent.NotificationEvent(
                    "ADMIN",
                    "Pending transaction " + transaction.getTransactionId() + " is older than 24 hours",
                    "WARNING"
                ));
            }
        }
    }
    
    /**
     * Generate monthly statements for all accounts
     */
    private void generateMonthlyStatements() {
        System.out.println("Generating monthly statements at " + LocalDateTime.now());
        
        AccountDAO accountDAO = new AccountDAO();
        List<Account> accounts = accountDAO.findAll();
        
        LocalDate lastMonth = LocalDate.now().minusMonths(1);
        LocalDate firstDayOfMonth = lastMonth.withDayOfMonth(1);
        LocalDate lastDayOfMonth = lastMonth.withDayOfMonth(lastMonth.lengthOfMonth());
        
        for (Account account : accounts) {
            if (account.isActive()) {
                try {
                    // Generate statement (this would typically create a PDF)
                    // For now, just log it
                    System.out.println("Generated monthly statement for account " + account.getAccountNumber() + 
                                     " for " + lastMonth);
                    
                    // Publish event
                    eventPublisher.publish(new com.bank.event.BankEvent.NotificationEvent(
                        String.valueOf(account.getUserId()),
                        "Monthly statement for " + lastMonth + " is ready",
                        "INFO"
                    ));
                } catch (Exception e) {
                    System.err.println("Error generating statement for account " + account.getAccountNumber() + 
                                     ": " + e.getMessage());
                }
            }
        }
        
        System.out.println("Monthly statement generation completed");
    }
    
    /**
     * Calculate initial delay to reach specified time
     */
    private long getInitialDelayForTime(LocalTime targetTime) {
        LocalTime now = LocalTime.now();
        if (now.isBefore(targetTime)) {
            // Target time is today
            return java.time.Duration.between(now, targetTime).toMinutes();
        } else {
            // Target time is tomorrow
            return java.time.Duration.between(now, targetTime.plusHours(24)).toMinutes();
        }
    }
    
    /**
     * Calculate initial delay to reach 1st of next month at specified time
     */
    private long getInitialDelayForFirstOfMonth(LocalTime targetTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate firstOfNextMonth = now.toLocalDate().plusMonths(1).withDayOfMonth(1);
        LocalDateTime targetDateTime = LocalDateTime.of(firstOfNextMonth, targetTime);
        
        if (now.isBefore(targetDateTime)) {
            return java.time.Duration.between(now, targetDateTime).toHours();
        } else {
            // Next occurrence is next month
            LocalDate firstOfMonthAfterNext = firstOfNextMonth.plusMonths(1);
            LocalDateTime nextTargetDateTime = LocalDateTime.of(firstOfMonthAfterNext, targetTime);
            return java.time.Duration.between(now, nextTargetDateTime).toHours();
        }
    }
    
    /**
     * Shutdown the scheduler
     */
    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
    }
}


package com.bank.event;

import java.time.LocalDateTime;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;

/**
 * Base event class for all bank events
 */
public abstract class BankEvent {
    private final LocalDateTime timestamp;
    private final String eventType;
    
    protected BankEvent(String eventType) {
        this.eventType = eventType;
        this.timestamp = LocalDateTime.now();
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getEventType() {
        return eventType;
    }
    
    /**
     * Transaction events
     */
    public static class TransactionCreatedEvent extends BankEvent {
        private final Transaction transaction;
        
        public TransactionCreatedEvent(Transaction transaction) {
            super("TRANSACTION_CREATED");
            this.transaction = transaction;
        }
        
        public Transaction getTransaction() {
            return transaction;
        }
    }
    
    public static class TransactionCompletedEvent extends BankEvent {
        private final Transaction transaction;
        
        public TransactionCompletedEvent(Transaction transaction) {
            super("TRANSACTION_COMPLETED");
            this.transaction = transaction;
        }
        
        public Transaction getTransaction() {
            return transaction;
        }
    }
    
    public static class TransactionFailedEvent extends BankEvent {
        private final Transaction transaction;
        private final String reason;
        
        public TransactionFailedEvent(Transaction transaction, String reason) {
            super("TRANSACTION_FAILED");
            this.transaction = transaction;
            this.reason = reason;
        }
        
        public Transaction getTransaction() {
            return transaction;
        }
        
        public String getReason() {
            return reason;
        }
    }
    
    /**
     * Account events
     */
    public static class AccountCreatedEvent extends BankEvent {
        private final Account account;
        
        public AccountCreatedEvent(Account account) {
            super("ACCOUNT_CREATED");
            this.account = account;
        }
        
        public Account getAccount() {
            return account;
        }
    }
    
    public static class AccountBalanceUpdatedEvent extends BankEvent {
        private final Account account;
        private final java.math.BigDecimal oldBalance;
        private final java.math.BigDecimal newBalance;
        
        public AccountBalanceUpdatedEvent(Account account, java.math.BigDecimal oldBalance, 
                                         java.math.BigDecimal newBalance) {
            super("ACCOUNT_BALANCE_UPDATED");
            this.account = account;
            this.oldBalance = oldBalance;
            this.newBalance = newBalance;
        }
        
        public Account getAccount() {
            return account;
        }
        
        public java.math.BigDecimal getOldBalance() {
            return oldBalance;
        }
        
        public java.math.BigDecimal getNewBalance() {
            return newBalance;
        }
    }
    
    /**
     * User events
     */
    public static class UserLoggedInEvent extends BankEvent {
        private final User user;
        
        public UserLoggedInEvent(User user) {
            super("USER_LOGGED_IN");
            this.user = user;
        }
        
        public User getUser() {
            return user;
        }
    }
    
    public static class UserLoggedOutEvent extends BankEvent {
        private final User user;
        
        public UserLoggedOutEvent(User user) {
            super("USER_LOGGED_OUT");
            this.user = user;
        }
        
        public User getUser() {
            return user;
        }
    }
    
    /**
     * Interest calculation events
     */
    public static class InterestCalculatedEvent extends BankEvent {
        private final Account account;
        private final java.math.BigDecimal interestAmount;
        
        public InterestCalculatedEvent(Account account, java.math.BigDecimal interestAmount) {
            super("INTEREST_CALCULATED");
            this.account = account;
            this.interestAmount = interestAmount;
        }
        
        public Account getAccount() {
            return account;
        }
        
        public java.math.BigDecimal getInterestAmount() {
            return interestAmount;
        }
    }
    
    /**
     * Notification events
     */
    public static class NotificationEvent extends BankEvent {
        private final String message;
        private final String userId;
        private final String notificationType; // INFO, WARNING, ERROR, SUCCESS
        
        public NotificationEvent(String userId, String message, String notificationType) {
            super("NOTIFICATION");
            this.userId = userId;
            this.message = message;
            this.notificationType = notificationType;
        }
        
        public String getMessage() {
            return message;
        }
        
        public String getUserId() {
            return userId;
        }
        
        public String getNotificationType() {
            return notificationType;
        }
    }
}


package com.bank.util;

import java.time.LocalDateTime;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.User;

/**
 * System Health Service for monitoring system status
 */
public class SystemHealthService {
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final UserDAO userDAO;
    private final AccountCache accountCache;
    
    // Transaction count tracking for per-minute calculation
    private static long lastTransactionCount = 0;
    private static LocalDateTime lastCheckTime = LocalDateTime.now();
    
    public SystemHealthService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.userDAO = new UserDAO();
        this.accountCache = AccountCache.getInstance();
    }
    
    /**
     * Get comprehensive system health status
     */
    public SystemHealthStatus getSystemHealth() {
        SystemHealthStatus status = new SystemHealthStatus();
        
        // Account statistics
        status.setTotalAccounts(getTotalAccounts());
        status.setActiveAccounts(getActiveAccountsCount());
        status.setTotalBalance(getTotalBalance());
        
        // Transaction statistics
        status.setTotalTransactions(getTotalTransactionsCount());
        status.setPendingTransactions(getPendingTransactionsCount());
        status.setTransactionsPerMinute(calculateTransactionsPerMinute());
        
        // User statistics
        status.setTotalUsers(getTotalUsersCount());
        status.setActiveUsers(getActiveUsersCount());
        
        // Cache statistics
        AccountCache.CacheStatistics cacheStats = accountCache.getStatistics();
        status.setCacheSize(cacheStats.getTotalCacheSize());
        
        // System status
        status.setSystemStatus("HEALTHY");
        status.setLastUpdateTime(LocalDateTime.now());
        
        // Check for issues
        if (status.getPendingTransactionsCount() > 100) {
            status.setSystemStatus("WARNING");
            status.addWarning("Too many pending transactions: " + status.getPendingTransactionsCount());
        }
        
        if (status.getTransactionsPerMinute() > 1000) {
            status.setSystemStatus("WARNING");
            status.addWarning("High transaction rate: " + status.getTransactionsPerMinute() + " per minute");
        }
        
        return status;
    }
    
    private int getTotalAccounts() {
        return accountDAO.findAll().size();
    }
    
    private int getActiveAccountsCount() {
        return (int) accountDAO.findAll().stream()
                .filter(Account::isActive)
                .count();
    }
    
    private java.math.BigDecimal getTotalBalance() {
        return accountDAO.findAll().stream()
                .filter(Account::isActive)
                .map(Account::getBalance)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
    
    private int getTotalTransactionsCount() {
        return transactionDAO.findAll().size();
    }
    
    private int getPendingTransactionsCount() {
        return transactionDAO.findByStatus("PENDING").size();
    }
    
    private double calculateTransactionsPerMinute() {
        LocalDateTime now = LocalDateTime.now();
        long currentTransactionCount = getTotalTransactionsCount();
        
        long timeDiffMinutes = java.time.Duration.between(lastCheckTime, now).toMinutes();
        if (timeDiffMinutes < 1) {
            timeDiffMinutes = 1; // Minimum 1 minute
        }
        
        long newTransactions = currentTransactionCount - lastTransactionCount;
        double transactionsPerMinute = (double) newTransactions / timeDiffMinutes;
        
        // Update tracking
        lastTransactionCount = currentTransactionCount;
        lastCheckTime = now;
        
        return transactionsPerMinute;
    }
    
    private int getTotalUsersCount() {
        return userDAO.findAll().size();
    }
    
    private int getActiveUsersCount() {
        // This would typically track online users
        // For now, return active user accounts
        return (int) userDAO.findAll().stream()
                .filter(User::isActive)
                .count();
    }
    
    /**
     * Get database statistics
     */
    public DatabaseStatistics getDatabaseStatistics() {
        DatabaseStatistics stats = new DatabaseStatistics();
        stats.setTotalAccounts(getTotalAccounts());
        stats.setTotalTransactions(getTotalTransactionsCount());
        stats.setTotalUsers(getTotalUsersCount());
        stats.setLastUpdateTime(LocalDateTime.now());
        return stats;
    }
    
    public static class SystemHealthStatus {
        private int totalAccounts;
        private int activeAccounts;
        private java.math.BigDecimal totalBalance;
        private int totalTransactions;
        private int pendingTransactions;
        private double transactionsPerMinute;
        private int totalUsers;
        private int activeUsers;
        private int cacheSize;
        private String systemStatus;
        private LocalDateTime lastUpdateTime;
        private java.util.List<String> warnings = new java.util.ArrayList<>();
        
        // Getters and Setters
        public int getTotalAccounts() { return totalAccounts; }
        public void setTotalAccounts(int totalAccounts) { this.totalAccounts = totalAccounts; }
        public int getActiveAccounts() { return activeAccounts; }
        public void setActiveAccounts(int activeAccounts) { this.activeAccounts = activeAccounts; }
        public java.math.BigDecimal getTotalBalance() { return totalBalance; }
        public void setTotalBalance(java.math.BigDecimal totalBalance) { this.totalBalance = totalBalance; }
        public int getTotalTransactions() { return totalTransactions; }
        public void setTotalTransactions(int totalTransactions) { this.totalTransactions = totalTransactions; }
        public int getPendingTransactionsCount() { return pendingTransactions; }
        public void setPendingTransactions(int pendingTransactions) { this.pendingTransactions = pendingTransactions; }
        public double getTransactionsPerMinute() { return transactionsPerMinute; }
        public void setTransactionsPerMinute(double transactionsPerMinute) { this.transactionsPerMinute = transactionsPerMinute; }
        public int getTotalUsers() { return totalUsers; }
        public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }
        public int getActiveUsers() { return activeUsers; }
        public void setActiveUsers(int activeUsers) { this.activeUsers = activeUsers; }
        public int getCacheSize() { return cacheSize; }
        public void setCacheSize(int cacheSize) { this.cacheSize = cacheSize; }
        public String getSystemStatus() { return systemStatus; }
        public void setSystemStatus(String systemStatus) { this.systemStatus = systemStatus; }
        public LocalDateTime getLastUpdateTime() { return lastUpdateTime; }
        public void setLastUpdateTime(LocalDateTime lastUpdateTime) { this.lastUpdateTime = lastUpdateTime; }
        public java.util.List<String> getWarnings() { return warnings; }
        public void addWarning(String warning) { this.warnings.add(warning); }
        public boolean hasWarnings() { return !warnings.isEmpty(); }
    }
    
    public static class DatabaseStatistics {
        private int totalAccounts;
        private int totalTransactions;
        private int totalUsers;
        private LocalDateTime lastUpdateTime;
        
        // Getters and Setters
        public int getTotalAccounts() { return totalAccounts; }
        public void setTotalAccounts(int totalAccounts) { this.totalAccounts = totalAccounts; }
        public int getTotalTransactions() { return totalTransactions; }
        public void setTotalTransactions(int totalTransactions) { this.totalTransactions = totalTransactions; }
        public int getTotalUsers() { return totalUsers; }
        public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }
        public LocalDateTime getLastUpdateTime() { return lastUpdateTime; }
        public void setLastUpdateTime(LocalDateTime lastUpdateTime) { this.lastUpdateTime = lastUpdateTime; }
    }
}


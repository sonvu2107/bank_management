package com.bank.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.bank.dao.AccountDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.User;

/**
 * Caching layer for accounts and user data
 * Reduces database queries for frequently accessed data
 */
public class AccountCache {
    private static AccountCache instance;
    private final Map<Integer, Account> accountCache;
    private final Map<Integer, User> userCache;
    private final Map<String, Account> accountNumberCache;
    private final ScheduledExecutorService cleanupScheduler;
    private final AccountDAO accountDAO;
    private final UserDAO userDAO;
    
    // Cache TTL (Time To Live) in minutes
    private static final long CACHE_TTL_MINUTES = 30;
    private static final long CLEANUP_INTERVAL_MINUTES = 5;
    
    private AccountCache() {
        this.accountCache = new ConcurrentHashMap<>();
        this.userCache = new ConcurrentHashMap<>();
        this.accountNumberCache = new ConcurrentHashMap<>();
        this.accountDAO = new AccountDAO();
        this.userDAO = new UserDAO();
        this.cleanupScheduler = Executors.newScheduledThreadPool(1);
        startCleanupTask();
    }
    
    public static synchronized AccountCache getInstance() {
        if (instance == null) {
            instance = new AccountCache();
        }
        return instance;
    }
    
    /**
     * Get account by ID (from cache or database)
     */
    public Account getAccountById(int accountId) {
        Account account = accountCache.get(accountId);
        if (account != null) {
            return account;
        }
        
        // Load from database and cache
        account = accountDAO.findById(accountId);
        if (account != null) {
            cacheAccount(account);
        }
        
        return account;
    }
    
    /**
     * Get account by account number (from cache or database)
     */
    public Account getAccountByNumber(String accountNumber) {
        Account account = accountNumberCache.get(accountNumber);
        if (account != null) {
            return account;
        }
        
        // Load from database and cache
        account = accountDAO.findByAccountNumber(accountNumber);
        if (account != null) {
            cacheAccount(account);
        }
        
        return account;
    }
    
    /**
     * Get user by ID (from cache or database)
     */
    public User getUserById(int userId) {
        User user = userCache.get(userId);
        if (user != null) {
            return user;
        }
        
        // Load from database and cache
        user = userDAO.findById(userId);
        if (user != null) {
            userCache.put(userId, user);
        }
        
        return user;
    }
    
    /**
     * Cache an account
     */
    public void cacheAccount(Account account) {
        if (account != null) {
            accountCache.put(account.getId(), account);
            accountNumberCache.put(account.getAccountNumber(), account);
        }
    }
    
    /**
     * Cache a user
     */
    public void cacheUser(User user) {
        if (user != null) {
            userCache.put(user.getId(), user);
        }
    }
    
    /**
     * Invalidate account cache (remove from cache)
     */
    public void invalidateAccount(int accountId) {
        Account account = accountCache.remove(accountId);
        if (account != null) {
            accountNumberCache.remove(account.getAccountNumber());
        }
    }
    
    /**
     * Invalidate account cache by account number
     */
    public void invalidateAccountByNumber(String accountNumber) {
        Account account = accountNumberCache.remove(accountNumber);
        if (account != null) {
            accountCache.remove(account.getId());
        }
    }
    
    /**
     * Invalidate user cache
     */
    public void invalidateUser(int userId) {
        userCache.remove(userId);
    }
    
    /**
     * Clear all caches
     */
    public void clearAll() {
        accountCache.clear();
        userCache.clear();
        accountNumberCache.clear();
    }
    
    /**
     * Update account in cache (after balance update, etc.)
     */
    public void updateAccountInCache(Account account) {
        if (account != null) {
            cacheAccount(account);
        }
    }
    
    /**
     * Start cleanup task to remove old entries
     */
    private void startCleanupTask() {
        cleanupScheduler.scheduleAtFixedRate(() -> {
            try {
                // For simplicity, we clear all cache periodically
                // In production, implement TTL tracking per entry
                clearAll();
                System.out.println("Cache cleared at " + java.time.LocalDateTime.now());
            } catch (Exception e) {
                System.err.println("Error cleaning cache: " + e.getMessage());
            }
        }, CACHE_TTL_MINUTES, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
    }
    
    /**
     * Get cache statistics
     */
    public CacheStatistics getStatistics() {
        return new CacheStatistics(
            accountCache.size(),
            userCache.size(),
            accountNumberCache.size()
        );
    }
    
    /**
     * Shutdown the cache cleanup scheduler
     */
    public void shutdown() {
        cleanupScheduler.shutdown();
    }
    
    public static class CacheStatistics {
        private final int accountCacheSize;
        private final int userCacheSize;
        private final int accountNumberCacheSize;
        
        public CacheStatistics(int accountCacheSize, int userCacheSize, int accountNumberCacheSize) {
            this.accountCacheSize = accountCacheSize;
            this.userCacheSize = userCacheSize;
            this.accountNumberCacheSize = accountNumberCacheSize;
        }
        
        public int getAccountCacheSize() {
            return accountCacheSize;
        }
        
        public int getUserCacheSize() {
            return userCacheSize;
        }
        
        public int getAccountNumberCacheSize() {
            return accountNumberCacheSize;
        }
        
        public int getTotalCacheSize() {
            return accountCacheSize + userCacheSize + accountNumberCacheSize;
        }
    }
}


package com.bank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.model.Account;
import com.bank.model.Currency;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.util.CurrencyConverter;
import com.bank.util.DailyLimitService;
import com.bank.util.FraudDetectionService;

public class TransactionService {
    private final TransactionDAO transactionDAO;
    private final AccountDAO accountDAO;
    private final ExecutorService executorService;
    private final FraudDetectionService fraudDetectionService;
    private final DailyLimitService dailyLimitService;
    private static final int THREAD_POOL_SIZE = 10;
    
    // Transaction fee configuration
    private static final BigDecimal TRANSFER_FEE_RATE = new BigDecimal("0.001"); // 0.1% for external transfers
    private static final BigDecimal MIN_TRANSFER_FEE = new BigDecimal("1000"); // Minimum 1,000 VND
    private static final BigDecimal MAX_TRANSFER_FEE = new BigDecimal("50000"); // Maximum 50,000 VND

    public TransactionService() {
        this.transactionDAO = new TransactionDAO();
        this.accountDAO = new AccountDAO();
        this.executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        this.fraudDetectionService = new FraudDetectionService();
        this.dailyLimitService = new DailyLimitService();
    }

    public CompletableFuture<Transaction> depositAsync(String accountNumber, BigDecimal amount, String description) {
        return CompletableFuture.supplyAsync(() -> {
            return deposit(accountNumber, amount, description);
        }, executorService);
    }

    public CompletableFuture<Transaction> withdrawAsync(String accountNumber, BigDecimal amount, String description) {
        return CompletableFuture.supplyAsync(() -> {
            return withdraw(accountNumber, amount, description);
        }, executorService);
    }

    public CompletableFuture<Transaction> transferAsync(String fromAccountNumber, String toAccountNumber, BigDecimal amount, String description) {
        return CompletableFuture.supplyAsync(() -> {
            return transfer(fromAccountNumber, toAccountNumber, amount, description);
        }, executorService);
    }

    public Transaction deposit(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        Account account = accountDAO.findByAccountNumber(accountNumber);
        if (account == null || !account.isActive()) {
            return null;
        }

        synchronized (account) {
            BigDecimal balanceBefore = account.getBalance();
            BigDecimal balanceAfter = balanceBefore.add(amount);

            Transaction transaction = new Transaction();
            transaction.setTransactionId(generateTransactionId());
            transaction.setAccountId(account.getId());
            transaction.setTransactionType(TransactionType.DEPOSIT);
            transaction.setAmount(amount);
            transaction.setBalanceBefore(balanceBefore);
            transaction.setBalanceAfter(balanceAfter);
            transaction.setDescription(description);
            transaction.setStatus("SUCCESS");

            if (accountDAO.updateBalance(account.getId(), balanceAfter)) {
                transactionDAO.create(transaction);
                return transaction;
            }
        }

        return null;
    }

    public Transaction withdraw(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        Account account = accountDAO.findByAccountNumber(accountNumber);
        if (account == null || !account.isActive()) {
            return null;
        }

        synchronized (account) {
            BigDecimal balanceBefore = account.getBalance();
            if (balanceBefore.compareTo(amount) < 0) {
                // Insufficient balance
                Transaction transaction = new Transaction();
                transaction.setTransactionId(generateTransactionId());
                transaction.setAccountId(account.getId());
                transaction.setTransactionType(TransactionType.WITHDRAWAL);
                transaction.setAmount(amount);
                transaction.setBalanceBefore(balanceBefore);
                transaction.setBalanceAfter(balanceBefore);
                transaction.setDescription(description);
                transaction.setStatus("FAILED");
                transactionDAO.create(transaction);
                return transaction;
            }

            BigDecimal balanceAfter = balanceBefore.subtract(amount);

            Transaction transaction = new Transaction();
            transaction.setTransactionId(generateTransactionId());
            transaction.setAccountId(account.getId());
            transaction.setTransactionType(TransactionType.WITHDRAWAL);
            transaction.setAmount(amount);
            transaction.setBalanceBefore(balanceBefore);
            transaction.setBalanceAfter(balanceAfter);
            transaction.setDescription(description);
            transaction.setStatus("SUCCESS");

            if (accountDAO.updateBalance(account.getId(), balanceAfter)) {
                transactionDAO.create(transaction);
                return transaction;
            }
        }

        return null;
    }

    public Transaction transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount, String description) {
        return transfer(fromAccountNumber, toAccountNumber, amount, Currency.VND, Currency.VND, description);
    }
    
    /**
     * Transfer with currency conversion support
     */
    public Transaction transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount, 
                               Currency fromCurrency, Currency toCurrency, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        Account fromAccount = accountDAO.findByAccountNumber(fromAccountNumber);
        Account toAccount = accountDAO.findByAccountNumber(toAccountNumber);

        if (fromAccount == null || toAccount == null || !fromAccount.isActive() || !toAccount.isActive()) {
            return null;
        }

        if (fromAccount.getId() == toAccount.getId()) {
            return null; // Cannot transfer to same account
        }
        
        // Check daily transfer limit
        int userId = fromAccount.getUserId();
        DailyLimitService.LimitCheckResult limitCheck = dailyLimitService.checkLimit(userId, amount);
        if (!limitCheck.isWithinLimit()) {
            Transaction failed = new Transaction();
            failed.setTransactionId(generateTransactionId());
            failed.setAccountId(fromAccount.getId());
            failed.setToAccountNumber(toAccountNumber);
            failed.setTransactionType(TransactionType.TRANSFER);
            failed.setAmount(amount);
            failed.setBalanceBefore(fromAccount.getBalance());
            failed.setBalanceAfter(fromAccount.getBalance());
            failed.setDescription(description + " - FAILED: " + limitCheck.getMessage());
            failed.setStatus("FAILED");
            transactionDAO.create(failed);
            return failed;
        }
        
        // Fraud detection
        FraudDetectionService.FraudCheckResult fraudCheck = fraudDetectionService.checkTransaction(
            fromAccount.getId(), amount, "TRANSFER");
        if (fraudCheck.isRequiresVerification()) {
            // Mark as pending for manual review
            Transaction pending = new Transaction();
            pending.setTransactionId(generateTransactionId());
            pending.setAccountId(fromAccount.getId());
            pending.setToAccountNumber(toAccountNumber);
            pending.setTransactionType(TransactionType.TRANSFER);
            pending.setAmount(amount);
            pending.setCurrency(fromCurrency.name());
            pending.setStatus("PENDING");
            pending.setDescription(description + " - PENDING VERIFICATION: " + String.join(", ", fraudCheck.getAlerts()));
            transactionDAO.create(pending);
            return pending;
        }
        
        // Convert currency if needed
        BigDecimal amountInVND = CurrencyConverter.convertToVND(amount, fromCurrency);
        BigDecimal toAmount = CurrencyConverter.convertFromVND(amountInVND, toCurrency);
        BigDecimal exchangeRate = CurrencyConverter.getExchangeRate(fromCurrency, toCurrency);
        
        // Calculate transaction fee (for external transfers)
        BigDecimal fee = calculateTransferFee(amountInVND);
        BigDecimal totalAmount = amountInVND.add(fee);

        // Lock accounts in consistent order to avoid deadlock
        Account firstLock = fromAccount.getId() < toAccount.getId() ? fromAccount : toAccount;
        Account secondLock = fromAccount.getId() < toAccount.getId() ? toAccount : fromAccount;

        synchronized (firstLock) {
            synchronized (secondLock) {
                BigDecimal fromBalanceBefore = fromAccount.getBalance();
                if (fromBalanceBefore.compareTo(totalAmount) < 0) {
                    // Insufficient balance (including fee)
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(generateTransactionId());
                    transaction.setAccountId(fromAccount.getId());
                    transaction.setToAccountNumber(toAccountNumber);
                    transaction.setTransactionType(TransactionType.TRANSFER);
                    transaction.setAmount(amount);
                    transaction.setFee(fee);
                    transaction.setCurrency(fromCurrency.name());
                    transaction.setExchangeRate(exchangeRate);
                    transaction.setBalanceBefore(fromBalanceBefore);
                    transaction.setBalanceAfter(fromBalanceBefore);
                    transaction.setDescription(description);
                    transaction.setStatus("FAILED");
                    transactionDAO.create(transaction);
                    return transaction;
                }

                BigDecimal fromBalanceAfter = fromBalanceBefore.subtract(totalAmount);
                BigDecimal toBalanceBefore = toAccount.getBalance();
                BigDecimal toBalanceAfter = toBalanceBefore.add(toAmount);

                // Create withdrawal transaction for from account
                Transaction fromTransaction = new Transaction();
                fromTransaction.setTransactionId(generateTransactionId());
                fromTransaction.setAccountId(fromAccount.getId());
                fromTransaction.setToAccountNumber(toAccountNumber);
                fromTransaction.setTransactionType(TransactionType.TRANSFER);
                fromTransaction.setAmount(amount);
                fromTransaction.setFee(fee);
                fromTransaction.setCurrency(fromCurrency.name());
                fromTransaction.setExchangeRate(exchangeRate);
                fromTransaction.setBalanceBefore(fromBalanceBefore);
                fromTransaction.setBalanceAfter(fromBalanceAfter);
                fromTransaction.setDescription("Transfer to " + toAccountNumber + ": " + description);
                fromTransaction.setStatus("SUCCESS");

                // Create deposit transaction for to account
                Transaction toTransaction = new Transaction();
                toTransaction.setTransactionId(generateTransactionId());
                toTransaction.setAccountId(toAccount.getId());
                toTransaction.setToAccountNumber(fromAccountNumber);
                toTransaction.setTransactionType(TransactionType.TRANSFER);
                toTransaction.setAmount(toAmount);
                toTransaction.setCurrency(toCurrency.name());
                toTransaction.setExchangeRate(exchangeRate);
                toTransaction.setBalanceBefore(toBalanceBefore);
                toTransaction.setBalanceAfter(toBalanceAfter);
                toTransaction.setDescription("Transfer from " + fromAccountNumber + ": " + description);
                toTransaction.setStatus("SUCCESS");

                if (accountDAO.updateBalance(fromAccount.getId(), fromBalanceAfter) &&
                    accountDAO.updateBalance(toAccount.getId(), toBalanceAfter)) {
                    transactionDAO.create(fromTransaction);
                    transactionDAO.create(toTransaction);
                    
                    // Update daily transfer amount
                    dailyLimitService.updateDailyAmount(userId, amountInVND);
                    
                    return fromTransaction;
                }
            }
        }

        return null;
    }
    
    /**
     * Calculate transfer fee
     */
    private BigDecimal calculateTransferFee(BigDecimal amount) {
        // Fee = amount * rate, but between MIN and MAX
        BigDecimal fee = amount.multiply(TRANSFER_FEE_RATE);
        
        if (fee.compareTo(MIN_TRANSFER_FEE) < 0) {
            return MIN_TRANSFER_FEE;
        }
        if (fee.compareTo(MAX_TRANSFER_FEE) > 0) {
            return MAX_TRANSFER_FEE;
        }
        
        return fee;
    }
    
    /**
     * Reverse a transaction (Admin only)
     */
    public Transaction reverseTransaction(String transactionId, String adminUsername) {
        Transaction originalTransaction = transactionDAO.findByTransactionId(transactionId);
        
        if (originalTransaction == null || !originalTransaction.isReversible()) {
            return null;
        }
        
        if (!originalTransaction.getStatus().equals("SUCCESS")) {
            return null; // Can only reverse successful transactions
        }
        
        // Check if already reversed
        if ("REVERSED".equals(originalTransaction.getStatus())) {
            return null;
        }
        
        Account account = accountDAO.findById(originalTransaction.getAccountId());
        if (account == null) {
            return null;
        }
        
        synchronized (account) {
            BigDecimal currentBalance = account.getBalance();
            BigDecimal reversalAmount = originalTransaction.getAmount();
            
            // Determine reversal amount based on transaction type
            BigDecimal newBalance;
            if (originalTransaction.getTransactionType() == TransactionType.DEPOSIT ||
                originalTransaction.getTransactionType() == TransactionType.TRANSFER) {
                // Reverse deposit - subtract
                newBalance = currentBalance.subtract(reversalAmount);
            } else {
                // Reverse withdrawal - add back
                newBalance = currentBalance.add(reversalAmount);
            }
            
            // Create reversal transaction
            Transaction reversal = new Transaction();
            reversal.setTransactionId(generateTransactionId());
            reversal.setAccountId(account.getId());
            reversal.setTransactionType(TransactionType.REVERSAL);
            reversal.setAmount(reversalAmount);
            reversal.setCurrency(originalTransaction.getCurrency());
            reversal.setBalanceBefore(currentBalance);
            reversal.setBalanceAfter(newBalance);
            reversal.setDescription("REVERSAL of " + transactionId + " by " + adminUsername + ": " + 
                                  originalTransaction.getDescription());
            reversal.setStatus("SUCCESS");
            reversal.setOriginalTransactionId(transactionId);
            reversal.setReversible(false); // Reversals cannot be reversed again
            
            // Update account balance
            if (accountDAO.updateBalance(account.getId(), newBalance)) {
                // Mark original transaction as reversed
                originalTransaction.setStatus("REVERSED");
                originalTransaction.setReversedTransactionId(reversal.getTransactionId());
                transactionDAO.updateStatus(transactionId, "REVERSED");
                
                transactionDAO.create(reversal);
                return reversal;
            }
        }
        
        return null;
    }

    public List<Transaction> getAccountTransactions(int accountId) {
        return transactionDAO.findByAccountId(accountId);
    }

    public List<Transaction> getAccountTransactionsByDateRange(int accountId, LocalDateTime startDate, LocalDateTime endDate) {
        return transactionDAO.findByAccountIdAndDateRange(accountId, startDate, endDate);
    }

    public List<Transaction> getAllTransactions() {
        return transactionDAO.findAll();
    }
    
    public List<Transaction> getPendingTransactions() {
        return transactionDAO.findByStatus("PENDING");
    }
    
    /**
     * Approve a pending transaction (Admin only)
     */
    public boolean approvePendingTransaction(String transactionId) {
        Transaction transaction = transactionDAO.findByTransactionId(transactionId);
        
        if (transaction == null || !transaction.getStatus().equals("PENDING")) {
            return false;
        }
        
        // Execute the transaction based on its type
        if (transaction.getTransactionType() == TransactionType.TRANSFER) {
            Account fromAccount = accountDAO.findById(transaction.getAccountId());
            Account toAccount = accountDAO.findByAccountNumber(transaction.getToAccountNumber());
            
            if (fromAccount != null && toAccount != null) {
                BigDecimal amount = transaction.getAmount();
                BigDecimal fee = transaction.getFee() != null ? transaction.getFee() : BigDecimal.ZERO;
                BigDecimal totalAmount = amount.add(fee);
                
                BigDecimal fromBalance = fromAccount.getBalance();
                if (fromBalance.compareTo(totalAmount) >= 0) {
                    BigDecimal fromBalanceAfter = fromBalance.subtract(totalAmount);
                    BigDecimal toBalanceAfter = toAccount.getBalance().add(amount);
                    
                    if (accountDAO.updateBalance(fromAccount.getId(), fromBalanceAfter) &&
                        accountDAO.updateBalance(toAccount.getId(), toBalanceAfter)) {
                        transaction.setStatus("SUCCESS");
                        transaction.setBalanceAfter(fromBalanceAfter);
                        transactionDAO.updateStatus(transactionId, "SUCCESS");
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Reject a pending transaction (Admin only)
     */
    public boolean rejectPendingTransaction(String transactionId) {
        Transaction transaction = transactionDAO.findByTransactionId(transactionId);
        if (transaction != null && transaction.getStatus().equals("PENDING")) {
            transactionDAO.updateStatus(transactionId, "FAILED");
            return true;
        }
        return false;
    }

    private String generateTransactionId() {
        return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    public void shutdown() {
        executorService.shutdown();
    }
}


package com.bank.util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.bank.dao.TransactionDAO;
import com.bank.model.Transaction;

public class FraudDetectionService {
    private static final BigDecimal LARGE_TRANSACTION_THRESHOLD = new BigDecimal("100000000"); // 100 million VND
    private static final BigDecimal SUSPICIOUS_AMOUNT_THRESHOLD = new BigDecimal("10000000"); // 10 million VND
    private static final int RAPID_TRANSACTION_COUNT = 5;
    private static final int RAPID_TRANSACTION_MINUTES = 30;
    
    private final TransactionDAO transactionDAO;
    
    public FraudDetectionService() {
        this.transactionDAO = new TransactionDAO();
    }
    
    /**
     * Check if transaction is suspicious and requires verification
     */
    public FraudCheckResult checkTransaction(int accountId, BigDecimal amount, String transactionType) {
        FraudCheckResult result = new FraudCheckResult();
        result.setAmount(amount);
        
        // Check 1: Large transaction threshold
        if (amount.compareTo(LARGE_TRANSACTION_THRESHOLD) > 0) {
            result.setSuspicious(true);
            result.addAlert("Giao dịch lớn: " + amount + " VND vượt quá ngưỡng " + LARGE_TRANSACTION_THRESHOLD + " VND. Yêu cầu xác minh.");
            result.setRequiresVerification(true);
        }
        
        // Check 2: Suspicious amount patterns
        if (amount.compareTo(SUSPICIOUS_AMOUNT_THRESHOLD) > 0 && 
            amount.remainder(new BigDecimal("1000000")).compareTo(BigDecimal.ZERO) == 0) {
            result.addAlert("Số tiền có vẻ bất thường (tròn triệu lớn): " + amount + " VND");
        }
        
        // Check 3: Rapid transactions
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.minusMinutes(RAPID_TRANSACTION_MINUTES);
        List<Transaction> recentTransactions = transactionDAO.findByAccountId(accountId);
        
        long recentCount = recentTransactions.stream()
            .filter(t -> t.getTransactionDate().isAfter(startTime) && 
                        t.getStatus().equals("SUCCESS") &&
                        (t.getTransactionType().name().equals("WITHDRAWAL") || 
                         t.getTransactionType().name().equals("TRANSFER")))
            .count();
        
        if (recentCount >= RAPID_TRANSACTION_COUNT) {
            result.setSuspicious(true);
            result.addAlert("Cảnh báo: " + recentCount + " giao dịch trong vòng " + RAPID_TRANSACTION_MINUTES + " phút. Có thể là hành vi đáng ngờ.");
        }
        
        // Check 4: Unusual time (transactions at night 00:00 - 06:00)
        int hour = now.getHour();
        if (hour >= 0 && hour < 6 && amount.compareTo(SUSPICIOUS_AMOUNT_THRESHOLD) > 0) {
            result.addAlert("Cảnh báo: Giao dịch lớn vào giờ khuya (00:00-06:00). Yêu cầu xác minh.");
        }
        
        return result;
    }
    
    /**
     * Check if transaction should be flagged for manual review
     */
    public boolean requiresManualReview(FraudCheckResult result) {
        return result.isSuspicious() || result.isRequiresVerification();
    }
    
    public static class FraudCheckResult {
        private boolean suspicious = false;
        private boolean requiresVerification = false;
        private BigDecimal amount;
        private final java.util.List<String> alerts = new java.util.ArrayList<>();
        
        public boolean isSuspicious() {
            return suspicious;
        }
        
        public void setSuspicious(boolean suspicious) {
            this.suspicious = suspicious;
        }
        
        public boolean isRequiresVerification() {
            return requiresVerification;
        }
        
        public void setRequiresVerification(boolean requiresVerification) {
            this.requiresVerification = requiresVerification;
        }
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
        
        public List<String> getAlerts() {
            return alerts;
        }
        
        public void addAlert(String alert) {
            this.alerts.add(alert);
        }
        
        public boolean hasAlerts() {
            return !alerts.isEmpty();
        }
    }
}


package com.bank.util;

import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.bank.model.Account;
import com.bank.model.Transaction;

/**
 * CSV Export utility
 */
public class CSVExporter {
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Export transactions to CSV
     */
    public static void exportTransactionsToCSV(List<Transaction> transactions, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write header
            writer.append("Transaction ID,Date,Type,Amount,Fee,Currency,Exchange Rate,Balance Before,Balance After,Status,Description\n");
            
            // Write data
            for (Transaction transaction : transactions) {
                writer.append(escapeCSV(transaction.getTransactionId())).append(",");
                writer.append(escapeCSV(transaction.getTransactionDate().format(dateFormatter))).append(",");
                writer.append(escapeCSV(transaction.getTransactionType().name())).append(",");
                writer.append(transaction.getAmount() != null ? transaction.getAmount().toString() : "0").append(",");
                writer.append(transaction.getFee() != null ? transaction.getFee().toString() : "0").append(",");
                writer.append(escapeCSV(transaction.getCurrency() != null ? transaction.getCurrency() : "VND")).append(",");
                writer.append(transaction.getExchangeRate() != null ? transaction.getExchangeRate().toString() : "1").append(",");
                writer.append(transaction.getBalanceBefore() != null ? transaction.getBalanceBefore().toString() : "0").append(",");
                writer.append(transaction.getBalanceAfter() != null ? transaction.getBalanceAfter().toString() : "0").append(",");
                writer.append(escapeCSV(transaction.getStatus())).append(",");
                writer.append(escapeCSV(transaction.getDescription() != null ? transaction.getDescription() : ""));
                writer.append("\n");
            }
        }
    }
    
    /**
     * Export accounts to CSV
     */
    public static void exportAccountsToCSV(List<Account> accounts, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write header
            writer.append("Account Number,User ID,Account Type,Balance,Interest Rate,Created Date,Last Interest Calculation,Active\n");
            
            // Write data
            for (Account account : accounts) {
                writer.append(escapeCSV(account.getAccountNumber())).append(",");
                writer.append(String.valueOf(account.getUserId())).append(",");
                writer.append(escapeCSV(account.getAccountType().name())).append(",");
                writer.append(account.getBalance() != null ? account.getBalance().toString() : "0").append(",");
                writer.append(account.getInterestRate() != null ? account.getInterestRate().toString() : "0").append(",");
                writer.append(escapeCSV(account.getCreatedAt() != null ? account.getCreatedAt().format(dateFormatter) : "")).append(",");
                writer.append(escapeCSV(account.getLastInterestCalculation() != null ? account.getLastInterestCalculation().format(dateFormatter) : "")).append(",");
                writer.append(account.isActive() ? "Yes" : "No").append("\n");
            }
        }
    }
    
    /**
     * Escape CSV special characters
     */
    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}


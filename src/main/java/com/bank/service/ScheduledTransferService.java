package com.bank.service;

import java.time.LocalDateTime;
import java.util.List;
import com.bank.dao.ScheduledTransferDAO;
import com.bank.model.ScheduledTransfer;

public class ScheduledTransferService {
    private final ScheduledTransferDAO scheduledTransferDAO;
    private final TransactionService transactionService;
    
    public ScheduledTransferService() {
        this.scheduledTransferDAO = new ScheduledTransferDAO();
        this.transactionService = new TransactionService();
    }
    
    /**
     * Create a new scheduled transfer
     */
    public ScheduledTransfer createScheduledTransfer(int fromAccountId, String toAccountNumber, 
                                                     java.math.BigDecimal amount, String currency,
                                                     LocalDateTime scheduledDate, String frequency,
                                                     LocalDateTime endDate, String description) {
        ScheduledTransfer transfer = new ScheduledTransfer();
        transfer.setFromAccountId(fromAccountId);
        transfer.setToAccountNumber(toAccountNumber);
        transfer.setAmount(amount);
        transfer.setCurrency(currency);
        transfer.setScheduledDate(scheduledDate);
        transfer.setFrequency(frequency);
        transfer.setEndDate(endDate);
        transfer.setDescription(description);
        transfer.setStatus("PENDING");
        
        if (scheduledTransferDAO.create(transfer)) {
            return scheduledTransferDAO.findById(transfer.getId());
        }
        
        return null;
    }
    
    /**
     * Execute pending scheduled transfers
     */
    public void executePendingTransfers() {
        LocalDateTime now = LocalDateTime.now();
        List<ScheduledTransfer> pendingTransfers = scheduledTransferDAO.findPendingTransfers(now);
        
        for (ScheduledTransfer transfer : pendingTransfers) {
            if (transfer.shouldExecute(now)) {
                executeTransfer(transfer);
            }
        }
    }
    
    /**
     * Execute a single scheduled transfer
     */
    private void executeTransfer(ScheduledTransfer transfer) {
        com.bank.dao.AccountDAO accountDAO = new com.bank.dao.AccountDAO();
        com.bank.model.Account fromAccount = accountDAO.findById(transfer.getFromAccountId());
        
        if (fromAccount == null) {
            transfer.setStatus("FAILED");
            scheduledTransferDAO.update(transfer);
            return;
        }
        
        // Execute the transfer
        com.bank.model.Transaction transaction = transactionService.transfer(
            fromAccount.getAccountNumber(), 
            transfer.getToAccountNumber(),
            transfer.getAmount(),
            transfer.getDescription() + " (Scheduled Transfer)"
        );
        
        if (transaction != null && transaction.getStatus().equals("SUCCESS")) {
            transfer.setExecutionCount(transfer.getExecutionCount() + 1);
            transfer.setLastExecutedDate(LocalDateTime.now());
            
            // Check if should continue or complete
            if (transfer.getMaxExecutions() > 0 && 
                transfer.getExecutionCount() >= transfer.getMaxExecutions()) {
                transfer.setStatus("COMPLETED");
            } else if (transfer.getEndDate() != null && 
                       LocalDateTime.now().isAfter(transfer.getEndDate())) {
                transfer.setStatus("COMPLETED");
            } else if ("ONCE".equals(transfer.getFrequency())) {
                transfer.setStatus("COMPLETED");
            } else {
                // Schedule next execution based on frequency
                LocalDateTime nextDate = calculateNextExecutionDate(transfer);
                if (nextDate != null) {
                    transfer.setScheduledDate(nextDate);
                    transfer.setStatus("PENDING");
                } else {
                    transfer.setStatus("COMPLETED");
                }
            }
        } else {
            transfer.setStatus("FAILED");
        }
        
        scheduledTransferDAO.update(transfer);
    }
    
    /**
     * Calculate next execution date based on frequency
     */
    private LocalDateTime calculateNextExecutionDate(ScheduledTransfer transfer) {
        LocalDateTime lastExecuted = transfer.getLastExecutedDate() != null ? 
            transfer.getLastExecutedDate() : transfer.getScheduledDate();
        
        switch (transfer.getFrequency()) {
            case "DAILY":
                return lastExecuted.plusDays(1);
            case "WEEKLY":
                return lastExecuted.plusWeeks(1);
            case "MONTHLY":
                return lastExecuted.plusMonths(1);
            default:
                return null;
        }
    }
    
    /**
     * Cancel a scheduled transfer
     */
    public boolean cancelScheduledTransfer(int id) {
        ScheduledTransfer transfer = scheduledTransferDAO.findById(id);
        if (transfer != null && transfer.getStatus().equals("PENDING")) {
            transfer.setStatus("CANCELLED");
            return scheduledTransferDAO.update(transfer);
        }
        return false;
    }
    
    /**
     * Get scheduled transfers for an account
     */
    public List<ScheduledTransfer> getScheduledTransfersByAccount(int accountId) {
        return scheduledTransferDAO.findByAccountId(accountId);
    }
    
    /**
     * Get all pending scheduled transfers
     */
    public List<ScheduledTransfer> getPendingTransfers() {
        return scheduledTransferDAO.findByStatus("PENDING");
    }
}


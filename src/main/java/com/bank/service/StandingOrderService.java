package com.bank.service;

import java.time.LocalDateTime;
import java.util.List;
import com.bank.dao.StandingOrderDAO;
import com.bank.model.StandingOrder;

public class StandingOrderService {
    private final StandingOrderDAO standingOrderDAO;
    private final TransactionService transactionService;
    
    public StandingOrderService() {
        this.standingOrderDAO = new StandingOrderDAO();
        this.transactionService = new TransactionService();
    }
    
    /**
     * Create a new standing order
     */
    public StandingOrder createStandingOrder(int fromAccountId, String toAccountNumber,
                                             java.math.BigDecimal amount, String currency,
                                             String frequency, int dayOfMonth, String dayOfWeek,
                                             LocalDateTime startDate, LocalDateTime endDate,
                                             String description) {
        StandingOrder order = new StandingOrder();
        order.setFromAccountId(fromAccountId);
        order.setToAccountNumber(toAccountNumber);
        order.setAmount(amount);
        order.setCurrency(currency);
        order.setFrequency(frequency);
        order.setDayOfMonth(dayOfMonth);
        order.setDayOfWeek(dayOfWeek);
        order.setStartDate(startDate);
        order.setEndDate(endDate);
        order.setDescription(description);
        order.setStatus("ACTIVE");
        
        if (standingOrderDAO.create(order)) {
            return standingOrderDAO.findById(order.getId());
        }
        
        return null;
    }
    
    /**
     * Execute standing orders that should run today
     */
    public void executeStandingOrdersForToday() {
        LocalDateTime now = LocalDateTime.now();
        List<StandingOrder> activeOrders = standingOrderDAO.findActiveOrders();
        
        for (StandingOrder order : activeOrders) {
            if (order.shouldExecuteToday(now)) {
                // Check if already executed today
                if (order.getLastExecutedDate() != null) {
                    LocalDateTime lastExecuted = order.getLastExecutedDate();
                    if (lastExecuted.toLocalDate().equals(now.toLocalDate())) {
                        continue; // Already executed today
                    }
                }
                
                executeOrder(order);
            }
        }
    }
    
    /**
     * Execute a single standing order
     */
    private void executeOrder(StandingOrder order) {
        com.bank.dao.AccountDAO accountDAO = new com.bank.dao.AccountDAO();
        com.bank.model.Account fromAccount = accountDAO.findById(order.getFromAccountId());
        
        if (fromAccount == null) {
            order.setStatus("FAILED");
            standingOrderDAO.update(order);
            return;
        }
        
        // Execute the transfer
        com.bank.model.Transaction transaction = transactionService.transfer(
            fromAccount.getAccountNumber(),
            order.getToAccountNumber(),
            order.getAmount(),
            order.getDescription() + " (Standing Order)"
        );
        
        if (transaction != null && transaction.getStatus().equals("SUCCESS")) {
            order.setExecutionCount(order.getExecutionCount() + 1);
            order.setLastExecutedDate(LocalDateTime.now());
            
            // Check if should continue or complete
            if (order.getMaxExecutions() > 0 && 
                order.getExecutionCount() >= order.getMaxExecutions()) {
                order.setStatus("COMPLETED");
            } else if (order.getEndDate() != null && 
                       LocalDateTime.now().isAfter(order.getEndDate())) {
                order.setStatus("COMPLETED");
            } else {
                order.setStatus("ACTIVE");
            }
        } else {
            order.setStatus("FAILED");
        }
        
        standingOrderDAO.update(order);
    }
    
    /**
     * Pause a standing order
     */
    public boolean pauseStandingOrder(int id) {
        StandingOrder order = standingOrderDAO.findById(id);
        if (order != null && order.getStatus().equals("ACTIVE")) {
            order.setStatus("PAUSED");
            return standingOrderDAO.update(order);
        }
        return false;
    }
    
    /**
     * Resume a paused standing order
     */
    public boolean resumeStandingOrder(int id) {
        StandingOrder order = standingOrderDAO.findById(id);
        if (order != null && order.getStatus().equals("PAUSED")) {
            order.setStatus("ACTIVE");
            return standingOrderDAO.update(order);
        }
        return false;
    }
    
    /**
     * Cancel a standing order
     */
    public boolean cancelStandingOrder(int id) {
        StandingOrder order = standingOrderDAO.findById(id);
        if (order != null) {
            order.setStatus("CANCELLED");
            return standingOrderDAO.update(order);
        }
        return false;
    }
    
    /**
     * Get standing orders for an account
     */
    public List<StandingOrder> getStandingOrdersByAccount(int accountId) {
        return standingOrderDAO.findByAccountId(accountId);
    }
    
    /**
     * Get all active standing orders
     */
    public List<StandingOrder> getActiveStandingOrders() {
        return standingOrderDAO.findActiveOrders();
    }
}


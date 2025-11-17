package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ScheduledTransfer {
    private int id;
    private int fromAccountId;
    private String toAccountNumber;
    private BigDecimal amount;
    private String currency;
    private LocalDateTime scheduledDate; // When to execute
    private String frequency; // ONCE, DAILY, WEEKLY, MONTHLY
    private LocalDateTime endDate; // For recurring transfers
    private String description;
    private String status; // PENDING, COMPLETED, CANCELLED, FAILED
    private LocalDateTime createdAt;
    private LocalDateTime lastExecutedDate;
    private int executionCount;
    private int maxExecutions; // -1 for unlimited

    public ScheduledTransfer() {
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
        this.currency = "VND";
        this.frequency = "ONCE";
        this.executionCount = 0;
        this.maxExecutions = -1; // Unlimited by default
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(int fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public String getToAccountNumber() {
        return toAccountNumber;
    }

    public void setToAccountNumber(String toAccountNumber) {
        this.toAccountNumber = toAccountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDateTime getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDateTime scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastExecutedDate() {
        return lastExecutedDate;
    }

    public void setLastExecutedDate(LocalDateTime lastExecutedDate) {
        this.lastExecutedDate = lastExecutedDate;
    }

    public int getExecutionCount() {
        return executionCount;
    }

    public void setExecutionCount(int executionCount) {
        this.executionCount = executionCount;
    }

    public int getMaxExecutions() {
        return maxExecutions;
    }

    public void setMaxExecutions(int maxExecutions) {
        this.maxExecutions = maxExecutions;
    }

    // Check if should execute
    public boolean shouldExecute(LocalDateTime now) {
        if (!"PENDING".equals(status)) {
            return false;
        }
        if (maxExecutions > 0 && executionCount >= maxExecutions) {
            return false;
        }
        if (endDate != null && now.isAfter(endDate)) {
            return false;
        }
        return now.isAfter(scheduledDate) || now.isEqual(scheduledDate);
    }
}


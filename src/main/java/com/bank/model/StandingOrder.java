package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StandingOrder {
    private int id;
    private int fromAccountId;
    private String toAccountNumber;
    private BigDecimal amount;
    private String currency;
    private String frequency; // DAILY, WEEKLY, MONTHLY
    private int dayOfMonth; // For monthly (1-31), null for daily/weekly
    private String dayOfWeek; // For weekly (MONDAY, TUESDAY, etc.), null for daily/monthly
    private LocalDateTime startDate;
    private LocalDateTime endDate; // Optional end date
    private String description;
    private String status; // ACTIVE, PAUSED, CANCELLED, COMPLETED
    private LocalDateTime createdAt;
    private LocalDateTime lastExecutedDate;
    private int executionCount;
    private int maxExecutions; // -1 for unlimited

    public StandingOrder() {
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
        this.currency = "VND";
        this.frequency = "MONTHLY";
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

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public int getDayOfMonth() {
        return dayOfMonth;
    }

    public void setDayOfMonth(int dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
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

    // Check if should execute today
    public boolean shouldExecuteToday(LocalDateTime now) {
        if (!"ACTIVE".equals(status)) {
            return false;
        }
        if (startDate != null && now.isBefore(startDate)) {
            return false;
        }
        if (endDate != null && now.isAfter(endDate)) {
            return false;
        }
        if (maxExecutions > 0 && executionCount >= maxExecutions) {
            return false;
        }

        switch (frequency) {
            case "DAILY":
                return true;
            case "WEEKLY":
                String currentDay = now.getDayOfWeek().name();
                return currentDay.equalsIgnoreCase(dayOfWeek);
            case "MONTHLY":
                return now.getDayOfMonth() == dayOfMonth;
            default:
                return false;
        }
    }
}


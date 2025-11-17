package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class CreditAccount {
    private int id;
    private int accountId; // Reference to main account
    private BigDecimal creditLimit; // Maximum credit limit
    private BigDecimal availableCredit; // Available credit
    private BigDecimal outstandingBalance; // Current debt
    private BigDecimal interestRate; // Annual interest rate
    private LocalDate statementDate; // Monthly statement date (e.g., 15th of each month)
    private LocalDate dueDate; // Payment due date
    private BigDecimal minimumPayment; // Minimum payment amount
    private BigDecimal totalChargesThisMonth; // Charges in current billing cycle
    private String status; // ACTIVE, SUSPENDED, CLOSED
    private LocalDateTime createdAt;
    private LocalDateTime lastStatementDate;

    public CreditAccount() {
        this.availableCredit = BigDecimal.ZERO;
        this.outstandingBalance = BigDecimal.ZERO;
        this.totalChargesThisMonth = BigDecimal.ZERO;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
        updateAvailableCredit();
    }

    public BigDecimal getAvailableCredit() {
        return availableCredit;
    }

    public void setAvailableCredit(BigDecimal availableCredit) {
        this.availableCredit = availableCredit;
    }

    public BigDecimal getOutstandingBalance() {
        return outstandingBalance;
    }

    public void setOutstandingBalance(BigDecimal outstandingBalance) {
        this.outstandingBalance = outstandingBalance;
        updateAvailableCredit();
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public LocalDate getStatementDate() {
        return statementDate;
    }

    public void setStatementDate(LocalDate statementDate) {
        this.statementDate = statementDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getMinimumPayment() {
        return minimumPayment;
    }

    public void setMinimumPayment(BigDecimal minimumPayment) {
        this.minimumPayment = minimumPayment;
    }

    public BigDecimal getTotalChargesThisMonth() {
        return totalChargesThisMonth;
    }

    public void setTotalChargesThisMonth(BigDecimal totalChargesThisMonth) {
        this.totalChargesThisMonth = totalChargesThisMonth;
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

    public LocalDateTime getLastStatementDate() {
        return lastStatementDate;
    }

    public void setLastStatementDate(LocalDateTime lastStatementDate) {
        this.lastStatementDate = lastStatementDate;
    }

    private void updateAvailableCredit() {
        if (creditLimit != null && outstandingBalance != null) {
            this.availableCredit = creditLimit.subtract(outstandingBalance);
            if (this.availableCredit.compareTo(BigDecimal.ZERO) < 0) {
                this.availableCredit = BigDecimal.ZERO;
            }
        }
    }

    // Check if can charge
    public boolean canCharge(BigDecimal amount) {
        return availableCredit.compareTo(amount) >= 0 && "ACTIVE".equals(status);
    }
}


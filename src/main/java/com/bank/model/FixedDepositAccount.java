package com.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FixedDepositAccount {
    private int id;
    private int accountId; // Reference to main account
    private BigDecimal principalAmount; // Initial deposit
    private BigDecimal interestRate; // Annual interest rate
    private int termMonths; // Term in months (3, 6, 12, 24, etc.)
    private LocalDate startDate;
    private LocalDate maturityDate;
    private BigDecimal maturityAmount; // Total amount at maturity
    private BigDecimal earlyWithdrawalPenalty; // Penalty rate for early withdrawal
    private String status; // ACTIVE, MATURED, WITHDRAWN
    private LocalDateTime createdAt;
    private LocalDateTime withdrawnAt;

    public FixedDepositAccount() {
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
        this.earlyWithdrawalPenalty = BigDecimal.valueOf(0.02); // 2% penalty default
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

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }

    public void setPrincipalAmount(BigDecimal principalAmount) {
        this.principalAmount = principalAmount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public int getTermMonths() {
        return termMonths;
    }

    public void setTermMonths(int termMonths) {
        this.termMonths = termMonths;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }

    public BigDecimal getMaturityAmount() {
        return maturityAmount;
    }

    public void setMaturityAmount(BigDecimal maturityAmount) {
        this.maturityAmount = maturityAmount;
    }

    public BigDecimal getEarlyWithdrawalPenalty() {
        return earlyWithdrawalPenalty;
    }

    public void setEarlyWithdrawalPenalty(BigDecimal earlyWithdrawalPenalty) {
        this.earlyWithdrawalPenalty = earlyWithdrawalPenalty;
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

    public LocalDateTime getWithdrawnAt() {
        return withdrawnAt;
    }

    public void setWithdrawnAt(LocalDateTime withdrawnAt) {
        this.withdrawnAt = withdrawnAt;
    }

    // Check if early withdrawal
    public boolean isEarlyWithdrawal() {
        if (maturityDate == null) {
            return false;
        }
        return LocalDate.now().isBefore(maturityDate);
    }

    // Calculate penalty amount
    public BigDecimal calculatePenalty() {
        if (!isEarlyWithdrawal()) {
            return BigDecimal.ZERO;
        }
        return principalAmount.multiply(earlyWithdrawalPenalty);
    }
}


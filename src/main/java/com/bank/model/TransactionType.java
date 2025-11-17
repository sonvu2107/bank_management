package com.bank.model;

public enum TransactionType {
    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal"),
    TRANSFER("Transfer"),
    INTEREST("Interest Payment"),
    FEE("Fee"),
    REVERSAL("Transaction Reversal"),
    LOAN_PAYMENT("Loan Payment"),
    LOAN_DISBURSEMENT("Loan Disbursement"),
    CREDIT_PAYMENT("Credit Payment"),
    CREDIT_CHARGE("Credit Charge"),
    EARLY_WITHDRAWAL_PENALTY("Early Withdrawal Penalty");

    private final String description;

    TransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}


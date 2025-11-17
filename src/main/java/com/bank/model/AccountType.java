package com.bank.model;

public enum AccountType {
    SAVING("Saving Account", 0.05), // 5% annual interest
    CHECKING("Checking Account", 0.01), // 1% annual interest
    LOAN("Loan Account", 0.12), // 12% annual interest (lending rate)
    FIXED_DEPOSIT("Fixed Deposit", 0.07), // 7% annual interest
    CREDIT("Credit Card Account", 0.18), // 18% annual interest (credit card rate)
    JOINT("Joint Account", 0.03); // 3% annual interest

    private final String description;
    private final double annualInterestRate;

    AccountType(String description, double annualInterestRate) {
        this.description = description;
        this.annualInterestRate = annualInterestRate;
    }

    public String getDescription() {
        return description;
    }

    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    public double getMonthlyInterestRate() {
        return annualInterestRate / 12.0;
    }

    public double getDailyInterestRate() {
        return annualInterestRate / 365.0;
    }
}


package com.bank.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.bank.model.LoanAccount;
import com.bank.model.Transaction;

public class LoanService {
    private final TransactionService transactionService;
    
    public LoanService() {
        this.transactionService = new TransactionService();
    }
    
    /**
     * Calculate monthly payment using annuity formula
     * PMT = P * [r(1+r)^n] / [(1+r)^n - 1]
     * where P = principal, r = monthly rate, n = number of months
     */
    public BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal annualRate, int months) {
        if (months <= 0 || principal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(12), 6, RoundingMode.HALF_UP);
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal pow = onePlusR.pow(months, MathContext.DECIMAL64);
        
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(pow);
        BigDecimal denominator = pow.subtract(BigDecimal.ONE);
        
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate outstanding balance using reducing balance method
     * Balance = P * [(1+r)^n - (1+r)^p] / [(1+r)^n - 1]
     * where P = principal, r = monthly rate, n = total months, p = paid months
     */
    public BigDecimal calculateOutstandingBalance(LoanAccount loan) {
        if (loan.getPrincipalAmount() == null || loan.getInterestRate() == null || 
            loan.getTermMonths() == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal monthlyRate = loan.getInterestRate().divide(BigDecimal.valueOf(12), 6, RoundingMode.HALF_UP);
        int totalMonths = loan.getTermMonths();
        LocalDate startDate = loan.getStartDate();
        
        if (startDate == null) {
            return loan.getPrincipalAmount();
        }
        
        LocalDate today = LocalDate.now();
        long monthsPassed = java.time.temporal.ChronoUnit.MONTHS.between(startDate, today);
        
        if (monthsPassed <= 0) {
            return loan.getPrincipalAmount();
        }
        
        if (monthsPassed >= totalMonths) {
            return BigDecimal.ZERO; // Loan fully paid
        }
        
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal powTotal = onePlusR.pow(totalMonths, MathContext.DECIMAL64);
        BigDecimal powPaid = onePlusR.pow((int)monthsPassed, MathContext.DECIMAL64);
        
        BigDecimal numerator = loan.getPrincipalAmount().multiply(powTotal.subtract(powPaid));
        BigDecimal denominator = powTotal.subtract(BigDecimal.ONE);
        
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
    
    /**
     * Generate payment schedule
     */
    public List<PaymentScheduleItem> generatePaymentSchedule(LoanAccount loan) {
        List<PaymentScheduleItem> schedule = new ArrayList<>();
        
        if (loan.getStartDate() == null || loan.getPrincipalAmount() == null) {
            return schedule;
        }
        
        BigDecimal monthlyPayment = loan.getMonthlyPayment();
        BigDecimal monthlyRate = loan.getInterestRate().divide(BigDecimal.valueOf(12), 6, RoundingMode.HALF_UP);
        BigDecimal balance = loan.getPrincipalAmount();
        LocalDate paymentDate = loan.getStartDate().plusMonths(1);
        
        for (int i = 0; i < loan.getTermMonths(); i++) {
            PaymentScheduleItem item = new PaymentScheduleItem();
            item.setPaymentNumber(i + 1);
            item.setPaymentDate(paymentDate);
            
            // Interest = balance * monthly rate
            BigDecimal interest = balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            
            // Principal = monthly payment - interest
            BigDecimal principal = monthlyPayment.subtract(interest);
            
            // Adjust last payment
            if (i == loan.getTermMonths() - 1) {
                principal = balance; // Pay remaining balance
                item.setPaymentAmount(balance.add(interest));
            } else {
                item.setPaymentAmount(monthlyPayment);
            }
            
            item.setPrincipalAmount(principal);
            item.setInterestAmount(interest);
            
            balance = balance.subtract(principal);
            item.setRemainingBalance(balance);
            
            schedule.add(item);
            paymentDate = paymentDate.plusMonths(1);
        }
        
        return schedule;
    }
    
    /**
     * Process loan payment
     */
    public boolean makePayment(int loanAccountId, String accountNumber, BigDecimal amount) {
        // This would need LoanAccountDAO to get loan details
        // For now, just record the transaction
        Transaction transaction = transactionService.withdraw(accountNumber, amount, "Loan payment");
        return transaction != null && transaction.getStatus().equals("SUCCESS");
    }
    
    public static class PaymentScheduleItem {
        private int paymentNumber;
        private LocalDate paymentDate;
        private BigDecimal paymentAmount;
        private BigDecimal principalAmount;
        private BigDecimal interestAmount;
        private BigDecimal remainingBalance;
        
        // Getters and Setters
        public int getPaymentNumber() {
            return paymentNumber;
        }
        
        public void setPaymentNumber(int paymentNumber) {
            this.paymentNumber = paymentNumber;
        }
        
        public LocalDate getPaymentDate() {
            return paymentDate;
        }
        
        public void setPaymentDate(LocalDate paymentDate) {
            this.paymentDate = paymentDate;
        }
        
        public BigDecimal getPaymentAmount() {
            return paymentAmount;
        }
        
        public void setPaymentAmount(BigDecimal paymentAmount) {
            this.paymentAmount = paymentAmount;
        }
        
        public BigDecimal getPrincipalAmount() {
            return principalAmount;
        }
        
        public void setPrincipalAmount(BigDecimal principalAmount) {
            this.principalAmount = principalAmount;
        }
        
        public BigDecimal getInterestAmount() {
            return interestAmount;
        }
        
        public void setInterestAmount(BigDecimal interestAmount) {
            this.interestAmount = interestAmount;
        }
        
        public BigDecimal getRemainingBalance() {
            return remainingBalance;
        }
        
        public void setRemainingBalance(BigDecimal remainingBalance) {
            this.remainingBalance = remainingBalance;
        }
    }
}


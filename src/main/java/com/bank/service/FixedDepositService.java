package com.bank.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import com.bank.dao.AccountDAO;
import com.bank.dao.FixedDepositAccountDAO;
import com.bank.model.Account;
import com.bank.model.FixedDepositAccount;
import com.bank.model.TransactionType;

public class FixedDepositService {
    private final FixedDepositAccountDAO fixedDepositDAO;
    private final AccountDAO accountDAO;
    private final TransactionService transactionService;
    
    public FixedDepositService() {
        this.fixedDepositDAO = new FixedDepositAccountDAO();
        this.accountDAO = new AccountDAO();
        this.transactionService = new TransactionService();
    }
    
    /**
     * Create a new fixed deposit account
     */
    public FixedDepositAccount createFixedDeposit(int accountId, BigDecimal principalAmount, 
                                                   BigDecimal interestRate, int termMonths) {
        Account account = accountDAO.findById(accountId);
        if (account == null || !account.isActive()) {
            return null;
        }
        
        FixedDepositAccount fd = new FixedDepositAccount();
        fd.setAccountId(accountId);
        fd.setPrincipalAmount(principalAmount);
        fd.setInterestRate(interestRate);
        fd.setTermMonths(termMonths);
        fd.setStartDate(LocalDate.now());
        fd.setMaturityDate(LocalDate.now().plusMonths(termMonths));
        
        // Calculate maturity amount
        BigDecimal maturityAmount = calculateMaturityAmount(principalAmount, interestRate, termMonths);
        fd.setMaturityAmount(maturityAmount);
        
        // Withdraw principal from main account
        transactionService.withdraw(account.getAccountNumber(), principalAmount, 
                                   "Fixed deposit creation - " + termMonths + " months");
        
        if (fixedDepositDAO.create(fd)) {
            return fixedDepositDAO.findByAccountId(accountId);
        }
        
        return null;
    }
    
    /**
     * Calculate maturity amount with compound interest
     * A = P * (1 + r)^n
     * where P = principal, r = annual rate, n = years
     */
    public BigDecimal calculateMaturityAmount(BigDecimal principal, BigDecimal annualRate, int months) {
        if (months <= 0 || principal.compareTo(BigDecimal.ZERO) <= 0) {
            return principal;
        }
        
        double years = months / 12.0;
        BigDecimal onePlusRate = BigDecimal.ONE.add(annualRate);
        
        // Use approximation: (1+r)^n
        BigDecimal maturity = principal.multiply(
            BigDecimal.valueOf(Math.pow(onePlusRate.doubleValue(), years))
        );
        
        return maturity.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate interest earned so far
     */
    public BigDecimal calculateInterestEarned(FixedDepositAccount fd) {
        if (fd.getStartDate() == null || fd.getMaturityDate() == null) {
            return BigDecimal.ZERO;
        }
        
        LocalDate now = LocalDate.now();
        long monthsPassed = java.time.temporal.ChronoUnit.MONTHS.between(fd.getStartDate(), now);
        
        if (monthsPassed <= 0) {
            return BigDecimal.ZERO;
        }
        
        // Calculate interest for the period
        BigDecimal monthlyRate = fd.getInterestRate().divide(BigDecimal.valueOf(12), 6, RoundingMode.HALF_UP);
        BigDecimal interest = fd.getPrincipalAmount()
            .multiply(monthlyRate)
            .multiply(BigDecimal.valueOf(monthsPassed));
        
        return interest.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate early withdrawal amount (with penalty)
     */
    public BigDecimal calculateEarlyWithdrawalAmount(FixedDepositAccount fd) {
        BigDecimal principal = fd.getPrincipalAmount();
        BigDecimal interestEarned = calculateInterestEarned(fd);
        BigDecimal totalAmount = principal.add(interestEarned);
        
        // Apply penalty for early withdrawal
        if (fd.isEarlyWithdrawal()) {
            BigDecimal penalty = fd.calculatePenalty();
            totalAmount = totalAmount.subtract(penalty);
        }
        
        // Cannot withdraw less than principal
        if (totalAmount.compareTo(principal) < 0) {
            return principal;
        }
        
        return totalAmount.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Withdraw fixed deposit (mature or early)
     */
    public boolean withdrawFixedDeposit(int fdId, String toAccountNumber) {
        FixedDepositAccount fd = fixedDepositDAO.findById(fdId);
        if (fd == null || !fd.getStatus().equals("ACTIVE")) {
            return false;
        }
        
        BigDecimal withdrawalAmount;
        boolean isEarly = fd.isEarlyWithdrawal();
        
        if (isEarly) {
            // Early withdrawal with penalty
            withdrawalAmount = calculateEarlyWithdrawalAmount(fd);
        } else {
            // Mature withdrawal - full maturity amount
            withdrawalAmount = fd.getMaturityAmount();
        }
        
        // Deposit to target account
        transactionService.deposit(toAccountNumber, withdrawalAmount, 
            (isEarly ? "Early withdrawal from fixed deposit (penalty applied)" : 
                      "Matured fixed deposit withdrawal"));
        
        // Update fixed deposit status
        fd.setStatus("WITHDRAWN");
        fd.setWithdrawnAt(java.time.LocalDateTime.now());
        
        return fixedDepositDAO.update(fd);
    }
    
    /**
     * Get fixed deposit by account ID
     */
    public FixedDepositAccount getFixedDepositByAccountId(int accountId) {
        return fixedDepositDAO.findByAccountId(accountId);
    }
    
    /**
     * Get all fixed deposits by status
     */
    public List<FixedDepositAccount> getFixedDepositsByStatus(String status) {
        return fixedDepositDAO.findByStatus(status);
    }
    
    /**
     * Check if fixed deposit is mature
     */
    public boolean isMature(FixedDepositAccount fd) {
        if (fd.getMaturityDate() == null) {
            return false;
        }
        return LocalDate.now().isAfter(fd.getMaturityDate()) || 
               LocalDate.now().isEqual(fd.getMaturityDate());
    }
}


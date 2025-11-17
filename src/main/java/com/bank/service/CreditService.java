package com.bank.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.bank.dao.AccountDAO;
import com.bank.dao.CreditAccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.model.Account;
import com.bank.model.CreditAccount;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;

public class CreditService {
    private final CreditAccountDAO creditDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final TransactionService transactionService;
    
    public CreditService() {
        this.creditDAO = new CreditAccountDAO();
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.transactionService = new TransactionService();
    }
    
    /**
     * Create a new credit account
     */
    public CreditAccount createCreditAccount(int accountId, BigDecimal creditLimit, BigDecimal interestRate) {
        Account account = accountDAO.findById(accountId);
        if (account == null || !account.isActive()) {
            return null;
        }
        
        CreditAccount credit = new CreditAccount();
        credit.setAccountId(accountId);
        credit.setCreditLimit(creditLimit);
        credit.setAvailableCredit(creditLimit); // Initially full credit available
        credit.setOutstandingBalance(BigDecimal.ZERO);
        credit.setInterestRate(interestRate);
        credit.setStatementDate(LocalDate.now().withDayOfMonth(15)); // 15th of each month
        credit.setDueDate(LocalDate.now().withDayOfMonth(15).plusDays(20)); // 20 days after statement
        credit.setStatus("ACTIVE");
        
        if (creditDAO.create(credit)) {
            return creditDAO.findByAccountId(accountId);
        }
        
        return null;
    }
    
    /**
     * Charge to credit account
     */
    public Transaction charge(int creditAccountId, BigDecimal amount, String description) {
        CreditAccount credit = creditDAO.findById(creditAccountId);
        if (credit == null || !credit.canCharge(amount)) {
            return null;
        }
        
        // Check available credit
        if (credit.getAvailableCredit().compareTo(amount) < 0) {
            Transaction failed = new Transaction();
            failed.setTransactionId(generateTransactionId());
            failed.setAccountId(credit.getAccountId());
            failed.setTransactionType(TransactionType.CREDIT_CHARGE);
            failed.setAmount(amount);
            failed.setDescription(description);
            failed.setStatus("FAILED");
            transactionDAO.create(failed);
            return failed;
        }
        
        // Update credit account
        BigDecimal newOutstanding = credit.getOutstandingBalance().add(amount);
        credit.setOutstandingBalance(newOutstanding);
        credit.setAvailableCredit(credit.getCreditLimit().subtract(newOutstanding));
        credit.setTotalChargesThisMonth(credit.getTotalChargesThisMonth().add(amount));
        
        if (!creditDAO.update(credit)) {
            return null;
        }
        
        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setTransactionId(generateTransactionId());
        transaction.setAccountId(credit.getAccountId());
        transaction.setTransactionType(TransactionType.CREDIT_CHARGE);
        transaction.setAmount(amount);
        transaction.setBalanceBefore(credit.getOutstandingBalance().subtract(amount));
        transaction.setBalanceAfter(newOutstanding);
        transaction.setDescription(description);
        transaction.setStatus("SUCCESS");
        
        if (transactionDAO.create(transaction)) {
            return transaction;
        }
        
        return null;
    }
    
    /**
     * Make payment to credit account
     */
    public Transaction makePayment(int creditAccountId, String fromAccountNumber, BigDecimal amount) {
        CreditAccount credit = creditDAO.findById(creditAccountId);
        if (credit == null || !credit.getStatus().equals("ACTIVE")) {
            return null;
        }
        
        // Withdraw from source account
        Transaction withdraw = transactionService.withdraw(fromAccountNumber, amount, 
            "Credit card payment");
        
        if (withdraw == null || !withdraw.getStatus().equals("SUCCESS")) {
            return null;
        }
        
        // Update credit account
        BigDecimal newOutstanding = credit.getOutstandingBalance().subtract(amount);
        if (newOutstanding.compareTo(BigDecimal.ZERO) < 0) {
            newOutstanding = BigDecimal.ZERO;
        }
        
        credit.setOutstandingBalance(newOutstanding);
        credit.setAvailableCredit(credit.getCreditLimit().subtract(newOutstanding));
        
        if (!creditDAO.update(credit)) {
            return null;
        }
        
        // Create payment transaction
        Transaction transaction = new Transaction();
        transaction.setTransactionId(generateTransactionId());
        transaction.setAccountId(credit.getAccountId());
        transaction.setTransactionType(TransactionType.CREDIT_PAYMENT);
        transaction.setAmount(amount);
        transaction.setBalanceBefore(credit.getOutstandingBalance().add(amount));
        transaction.setBalanceAfter(newOutstanding);
        transaction.setDescription("Credit card payment");
        transaction.setStatus("SUCCESS");
        
        if (transactionDAO.create(transaction)) {
            return transaction;
        }
        
        return null;
    }
    
    /**
     * Calculate outstanding balance with interest (for statement)
     */
    public BigDecimal calculateOutstandingWithInterest(CreditAccount credit) {
        BigDecimal outstanding = credit.getOutstandingBalance();
        if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        // Calculate daily interest
        BigDecimal dailyRate = credit.getInterestRate().divide(BigDecimal.valueOf(365), 6, RoundingMode.HALF_UP);
        
        // Days since last statement or account creation
        LocalDate startDate = credit.getLastStatementDate() != null ? 
            credit.getLastStatementDate().toLocalDate() : 
            credit.getCreatedAt().toLocalDate();
        
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, LocalDate.now());
        
        if (days <= 0) {
            return outstanding;
        }
        
        // Interest = outstanding * daily_rate * days
        BigDecimal interest = outstanding.multiply(dailyRate).multiply(BigDecimal.valueOf(days));
        
        return outstanding.add(interest).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate minimum payment (usually 5% of outstanding or minimum amount)
     */
    public BigDecimal calculateMinimumPayment(CreditAccount credit) {
        BigDecimal outstanding = credit.getOutstandingBalance();
        BigDecimal minimumPercent = outstanding.multiply(BigDecimal.valueOf(0.05)); // 5%
        BigDecimal fixedMinimum = new BigDecimal("50000"); // 50,000 VND minimum
        
        BigDecimal minPayment = minimumPercent.compareTo(fixedMinimum) > 0 ? 
            minimumPercent : fixedMinimum;
        
        // Cannot exceed outstanding balance
        if (minPayment.compareTo(outstanding) > 0) {
            return outstanding;
        }
        
        return minPayment.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Generate monthly statement
     */
    public CreditStatement generateStatement(CreditAccount credit) {
        CreditStatement statement = new CreditStatement();
        statement.setCreditAccount(credit);
        statement.setStatementDate(LocalDate.now());
        statement.setPreviousBalance(credit.getOutstandingBalance().subtract(credit.getTotalChargesThisMonth()));
        statement.setCharges(credit.getTotalChargesThisMonth());
        statement.setPayments(BigDecimal.ZERO); // Calculate from transactions
        statement.setOutstandingBalance(credit.getOutstandingBalance());
        statement.setOutstandingWithInterest(calculateOutstandingWithInterest(credit));
        statement.setMinimumPayment(calculateMinimumPayment(credit));
        statement.setDueDate(credit.getDueDate());
        
        // Get transactions for this month
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        List<Transaction> transactions = transactionDAO.findByAccountId(credit.getAccountId());
        statement.setTransactions(transactions);
        
        return statement;
    }
    
    /**
     * Get credit account by account ID
     */
    public CreditAccount getCreditAccountByAccountId(int accountId) {
        return creditDAO.findByAccountId(accountId);
    }
    
    private String generateTransactionId() {
        return "CREDIT" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    public static class CreditStatement {
        private CreditAccount creditAccount;
        private LocalDate statementDate;
        private BigDecimal previousBalance;
        private BigDecimal charges;
        private BigDecimal payments;
        private BigDecimal outstandingBalance;
        private BigDecimal outstandingWithInterest;
        private BigDecimal minimumPayment;
        private LocalDate dueDate;
        private List<Transaction> transactions;
        
        // Getters and Setters
        public CreditAccount getCreditAccount() { return creditAccount; }
        public void setCreditAccount(CreditAccount creditAccount) { this.creditAccount = creditAccount; }
        public LocalDate getStatementDate() { return statementDate; }
        public void setStatementDate(LocalDate statementDate) { this.statementDate = statementDate; }
        public BigDecimal getPreviousBalance() { return previousBalance; }
        public void setPreviousBalance(BigDecimal previousBalance) { this.previousBalance = previousBalance; }
        public BigDecimal getCharges() { return charges; }
        public void setCharges(BigDecimal charges) { this.charges = charges; }
        public BigDecimal getPayments() { return payments; }
        public void setPayments(BigDecimal payments) { this.payments = payments; }
        public BigDecimal getOutstandingBalance() { return outstandingBalance; }
        public void setOutstandingBalance(BigDecimal outstandingBalance) { this.outstandingBalance = outstandingBalance; }
        public BigDecimal getOutstandingWithInterest() { return outstandingWithInterest; }
        public void setOutstandingWithInterest(BigDecimal outstandingWithInterest) { this.outstandingWithInterest = outstandingWithInterest; }
        public BigDecimal getMinimumPayment() { return minimumPayment; }
        public void setMinimumPayment(BigDecimal minimumPayment) { this.minimumPayment = minimumPayment; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
        public List<Transaction> getTransactions() { return transactions; }
        public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }
    }
}


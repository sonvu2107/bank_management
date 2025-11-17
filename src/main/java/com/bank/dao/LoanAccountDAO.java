package com.bank.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.LoanAccount;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class LoanAccountDAO extends BaseMongoDAO {
    private final MongoCollection<Document> collection;

    public LoanAccountDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("loan_accounts");
    }

    public boolean create(LoanAccount loan) {
        try {
            int nextId = generateNextId(collection);
            loan.setId(nextId);
            
            Document doc = new Document("id", loan.getId())
                    .append("account_id", loan.getAccountId())
                    .append("principal_amount", loan.getPrincipalAmount().doubleValue())
                    .append("outstanding_balance", loan.getOutstandingBalance().doubleValue())
                    .append("interest_rate", loan.getInterestRate().doubleValue())
                    .append("term_months", loan.getTermMonths())
                    .append("start_date", convertToDate(loan.getStartDate()))
                    .append("maturity_date", convertToDate(loan.getMaturityDate()))
                    .append("next_payment_date", convertToDate(loan.getNextPaymentDate()))
                    .append("monthly_payment", loan.getMonthlyPayment().doubleValue())
                    .append("total_paid", loan.getTotalPaid().doubleValue())
                    .append("status", loan.getStatus())
                    .append("created_at", convertToDate(loan.getCreatedAt()))
                    .append("last_payment_date", convertToDate(loan.getLastPaymentDate()));
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating loan account: " + e.getMessage());
            return false;
        }
    }

    public LoanAccount findByAccountId(int accountId) {
        try {
            Document doc = collection.find(Filters.eq("account_id", accountId)).first();
            if (doc != null) {
                return mapDocumentToLoan(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding loan by account id: " + e.getMessage());
        }
        return null;
    }

    public LoanAccount findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return mapDocumentToLoan(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding loan by id: " + e.getMessage());
        }
        return null;
    }

    public List<LoanAccount> findByStatus(String status) {
        List<LoanAccount> loans = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("status", status))) {
                loans.add(mapDocumentToLoan(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding loans by status: " + e.getMessage());
        }
        return loans;
    }

    public List<LoanAccount> findAll() {
        List<LoanAccount> loans = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                loans.add(mapDocumentToLoan(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all loans: " + e.getMessage());
        }
        return loans;
    }

    public boolean update(LoanAccount loan) {
        try {
            collection.updateOne(
                    Filters.eq("id", loan.getId()),
                    Updates.combine(
                            Updates.set("outstanding_balance", loan.getOutstandingBalance().doubleValue()),
                            Updates.set("next_payment_date", convertToDate(loan.getNextPaymentDate())),
                            Updates.set("total_paid", loan.getTotalPaid().doubleValue()),
                            Updates.set("status", loan.getStatus()),
                            Updates.set("last_payment_date", convertToDate(loan.getLastPaymentDate()))
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating loan account: " + e.getMessage());
            return false;
        }
    }

    public boolean updateOutstandingBalance(int id, BigDecimal newBalance) {
        try {
            collection.updateOne(
                    Filters.eq("id", id),
                    Updates.set("outstanding_balance", newBalance.doubleValue())
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating loan outstanding balance: " + e.getMessage());
            return false;
        }
    }

    private LoanAccount mapDocumentToLoan(Document doc) {
        LoanAccount loan = new LoanAccount();
        loan.setId(doc.getInteger("id"));
        loan.setAccountId(doc.getInteger("account_id"));
        loan.setPrincipalAmount(BigDecimal.valueOf(doc.getDouble("principal_amount")));
        loan.setOutstandingBalance(BigDecimal.valueOf(doc.getDouble("outstanding_balance")));
        loan.setInterestRate(BigDecimal.valueOf(doc.getDouble("interest_rate")));
        loan.setTermMonths(doc.getInteger("term_months"));
        loan.setStartDate(convertToLocalDate(doc.getDate("start_date")));
        loan.setMaturityDate(convertToLocalDate(doc.getDate("maturity_date")));
        loan.setNextPaymentDate(convertToLocalDate(doc.getDate("next_payment_date")));
        loan.setMonthlyPayment(BigDecimal.valueOf(doc.getDouble("monthly_payment")));
        loan.setTotalPaid(BigDecimal.valueOf(doc.getDouble("total_paid")));
        loan.setStatus(doc.getString("status"));
        loan.setCreatedAt(convertToLocalDateTime(doc.getDate("created_at")));
        loan.setLastPaymentDate(convertToLocalDateTime(doc.getDate("last_payment_date")));
        return loan;
    }
}

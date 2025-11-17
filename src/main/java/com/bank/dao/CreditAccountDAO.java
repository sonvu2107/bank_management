package com.bank.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.CreditAccount;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class CreditAccountDAO extends BaseMongoDAO {
    private final MongoCollection<Document> collection;

    public CreditAccountDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("credit_accounts");
    }

    public boolean create(CreditAccount credit) {
        try {
            int nextId = generateNextId(collection);
            credit.setId(nextId);
            
            Document doc = new Document("id", credit.getId())
                    .append("account_id", credit.getAccountId())
                    .append("credit_limit", credit.getCreditLimit().doubleValue())
                    .append("available_credit", credit.getAvailableCredit().doubleValue())
                    .append("outstanding_balance", credit.getOutstandingBalance().doubleValue())
                    .append("interest_rate", credit.getInterestRate().doubleValue())
                    .append("statement_date", convertToDate(credit.getStatementDate()))
                    .append("due_date", convertToDate(credit.getDueDate()))
                    .append("minimum_payment", credit.getMinimumPayment().doubleValue())
                    .append("total_charges_this_month", credit.getTotalChargesThisMonth().doubleValue())
                    .append("status", credit.getStatus())
                    .append("created_at", convertToDate(credit.getCreatedAt()))
                    .append("last_statement_date", convertToDate(credit.getLastStatementDate()));
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating credit account: " + e.getMessage());
            return false;
        }
    }

    public CreditAccount findByAccountId(int accountId) {
        try {
            Document doc = collection.find(Filters.eq("account_id", accountId)).first();
            if (doc != null) {
                return mapDocumentToCredit(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding credit by account id: " + e.getMessage());
        }
        return null;
    }

    public CreditAccount findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return mapDocumentToCredit(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding credit by id: " + e.getMessage());
        }
        return null;
    }

    public List<CreditAccount> findAll() {
        List<CreditAccount> credits = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                credits.add(mapDocumentToCredit(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all credit accounts: " + e.getMessage());
        }
        return credits;
    }

    public boolean update(CreditAccount credit) {
        try {
            collection.updateOne(
                    Filters.eq("id", credit.getId()),
                    Updates.combine(
                            Updates.set("available_credit", credit.getAvailableCredit().doubleValue()),
                            Updates.set("outstanding_balance", credit.getOutstandingBalance().doubleValue()),
                            Updates.set("total_charges_this_month", credit.getTotalChargesThisMonth().doubleValue()),
                            Updates.set("status", credit.getStatus()),
                            Updates.set("last_statement_date", convertToDate(credit.getLastStatementDate()))
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating credit account: " + e.getMessage());
            return false;
        }
    }

    public boolean updateOutstandingBalance(int id, BigDecimal newBalance) {
        try {
            // Also update available credit
            CreditAccount credit = findById(id);
            if (credit != null) {
                BigDecimal availableCredit = credit.getCreditLimit().subtract(newBalance);
                collection.updateOne(
                        Filters.eq("id", id),
                        Updates.combine(
                                Updates.set("outstanding_balance", newBalance.doubleValue()),
                                Updates.set("available_credit", availableCredit.doubleValue())
                        )
                );
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error updating credit outstanding balance: " + e.getMessage());
            return false;
        }
    }

    private CreditAccount mapDocumentToCredit(Document doc) {
        CreditAccount credit = new CreditAccount();
        credit.setId(doc.getInteger("id"));
        credit.setAccountId(doc.getInteger("account_id"));
        credit.setCreditLimit(BigDecimal.valueOf(doc.getDouble("credit_limit")));
        credit.setAvailableCredit(BigDecimal.valueOf(doc.getDouble("available_credit")));
        credit.setOutstandingBalance(BigDecimal.valueOf(doc.getDouble("outstanding_balance")));
        credit.setInterestRate(BigDecimal.valueOf(doc.getDouble("interest_rate")));
        credit.setStatementDate(convertToLocalDate(doc.getDate("statement_date")));
        credit.setDueDate(convertToLocalDate(doc.getDate("due_date")));
        credit.setMinimumPayment(BigDecimal.valueOf(doc.getDouble("minimum_payment")));
        credit.setTotalChargesThisMonth(BigDecimal.valueOf(doc.getDouble("total_charges_this_month")));
        credit.setStatus(doc.getString("status"));
        credit.setCreatedAt(convertToLocalDateTime(doc.getDate("created_at")));
        credit.setLastStatementDate(convertToLocalDateTime(doc.getDate("last_statement_date")));
        return credit;
    }
}

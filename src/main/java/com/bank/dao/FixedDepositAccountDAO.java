package com.bank.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.FixedDepositAccount;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class FixedDepositAccountDAO extends BaseMongoDAO {
    private final MongoCollection<Document> collection;

    public FixedDepositAccountDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("fixed_deposit_accounts");
    }

    public boolean create(FixedDepositAccount fd) {
        try {
            int nextId = generateNextId(collection);
            fd.setId(nextId);
            
            Document doc = new Document("id", fd.getId())
                    .append("account_id", fd.getAccountId())
                    .append("principal_amount", fd.getPrincipalAmount().doubleValue())
                    .append("interest_rate", fd.getInterestRate().doubleValue())
                    .append("term_months", fd.getTermMonths())
                    .append("start_date", convertToDate(fd.getStartDate()))
                    .append("maturity_date", convertToDate(fd.getMaturityDate()))
                    .append("maturity_amount", fd.getMaturityAmount().doubleValue())
                    .append("early_withdrawal_penalty", fd.getEarlyWithdrawalPenalty().doubleValue())
                    .append("status", fd.getStatus())
                    .append("created_at", convertToDate(fd.getCreatedAt()))
                    .append("withdrawn_at", convertToDate(fd.getWithdrawnAt()));
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating fixed deposit account: " + e.getMessage());
            return false;
        }
    }

    public FixedDepositAccount findByAccountId(int accountId) {
        try {
            Document doc = collection.find(Filters.eq("account_id", accountId)).first();
            if (doc != null) {
                return mapDocumentToFixedDeposit(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding fixed deposit by account id: " + e.getMessage());
        }
        return null;
    }

    public FixedDepositAccount findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return mapDocumentToFixedDeposit(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding fixed deposit by id: " + e.getMessage());
        }
        return null;
    }

    public List<FixedDepositAccount> findByStatus(String status) {
        List<FixedDepositAccount> fds = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("status", status))) {
                fds.add(mapDocumentToFixedDeposit(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding fixed deposits by status: " + e.getMessage());
        }
        return fds;
    }

    public List<FixedDepositAccount> findAll() {
        List<FixedDepositAccount> fds = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                fds.add(mapDocumentToFixedDeposit(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all fixed deposits: " + e.getMessage());
        }
        return fds;
    }

    public boolean update(FixedDepositAccount fd) {
        try {
            collection.updateOne(
                    Filters.eq("id", fd.getId()),
                    Updates.combine(
                            Updates.set("status", fd.getStatus()),
                            Updates.set("withdrawn_at", convertToDate(fd.getWithdrawnAt()))
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating fixed deposit account: " + e.getMessage());
            return false;
        }
    }

    private FixedDepositAccount mapDocumentToFixedDeposit(Document doc) {
        FixedDepositAccount fd = new FixedDepositAccount();
        fd.setId(doc.getInteger("id"));
        fd.setAccountId(doc.getInteger("account_id"));
        fd.setPrincipalAmount(BigDecimal.valueOf(doc.getDouble("principal_amount")));
        fd.setInterestRate(BigDecimal.valueOf(doc.getDouble("interest_rate")));
        fd.setTermMonths(doc.getInteger("term_months"));
        fd.setStartDate(convertToLocalDate(doc.getDate("start_date")));
        fd.setMaturityDate(convertToLocalDate(doc.getDate("maturity_date")));
        fd.setMaturityAmount(BigDecimal.valueOf(doc.getDouble("maturity_amount")));
        fd.setEarlyWithdrawalPenalty(BigDecimal.valueOf(doc.getDouble("early_withdrawal_penalty")));
        fd.setStatus(doc.getString("status"));
        fd.setCreatedAt(convertToLocalDateTime(doc.getDate("created_at")));
        fd.setWithdrawnAt(convertToLocalDateTime(doc.getDate("withdrawn_at")));
        return fd;
    }
}

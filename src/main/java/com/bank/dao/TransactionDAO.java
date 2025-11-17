package com.bank.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;

public class TransactionDAO {
    private final MongoCollection<Document> collection;

    public TransactionDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("transactions");
    }

    public boolean create(Transaction transaction) {
        try {
            // Tìm ID lớn nhất hiện tại để tạo ID mới
            Document maxIdDoc = collection.find()
                    .sort(new Document("id", -1))
                    .limit(1)
                    .first();
            
            int nextId = (maxIdDoc != null && maxIdDoc.containsKey("id")) 
                    ? maxIdDoc.getInteger("id") + 1 : 1;
            
            transaction.setId(nextId);
            
            Document doc = new Document("id", transaction.getId())
                    .append("transaction_id", transaction.getTransactionId())
                    .append("account_id", transaction.getAccountId())
                    .append("to_account_number", transaction.getToAccountNumber())
                    .append("transaction_type", transaction.getTransactionType().name())
                    .append("amount", transaction.getAmount().doubleValue())
                    .append("fee", transaction.getFee().doubleValue())
                    .append("currency", transaction.getCurrency())
                    .append("exchange_rate", transaction.getExchangeRate().doubleValue())
                    .append("balance_before", transaction.getBalanceBefore().doubleValue())
                    .append("balance_after", transaction.getBalanceAfter().doubleValue())
                    .append("description", transaction.getDescription())
                    .append("transaction_date", convertToDate(transaction.getTransactionDate()))
                    .append("status", transaction.getStatus())
                    .append("reversed_transaction_id", transaction.getReversedTransactionId())
                    .append("original_transaction_id", transaction.getOriginalTransactionId())
                    .append("is_reversible", transaction.isReversible());
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating transaction: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public Transaction findByTransactionId(String transactionId) {
        try {
            Document doc = collection.find(Filters.eq("transaction_id", transactionId)).first();
            if (doc != null) {
                return mapDocumentToTransaction(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding transaction by id: " + e.getMessage());
        }
        return null;
    }

    public List<Transaction> findByAccountId(int accountId) {
        List<Transaction> transactions = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("account_id", accountId))
                    .sort(Sorts.descending("transaction_date"))) {
                transactions.add(mapDocumentToTransaction(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding transactions by account id: " + e.getMessage());
        }
        return transactions;
    }

    public List<Transaction> findByAccountIdAndDateRange(int accountId, LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = new ArrayList<>();
        try {
            Bson filter = Filters.and(
                    Filters.eq("account_id", accountId),
                    Filters.gte("transaction_date", convertToDate(startDate)),
                    Filters.lte("transaction_date", convertToDate(endDate))
            );
            
            for (Document doc : collection.find(filter).sort(Sorts.descending("transaction_date"))) {
                transactions.add(mapDocumentToTransaction(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding transactions by date range: " + e.getMessage());
        }
        return transactions;
    }

    public List<Transaction> findAll() {
        List<Transaction> transactions = new ArrayList<>();
        try {
            for (Document doc : collection.find().sort(Sorts.descending("transaction_date"))) {
                transactions.add(mapDocumentToTransaction(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all transactions: " + e.getMessage());
        }
        return transactions;
    }

    public boolean updateStatus(String transactionId, String status) {
        try {
            collection.updateOne(
                    Filters.eq("transaction_id", transactionId),
                    Updates.set("status", status)
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating transaction status: " + e.getMessage());
            return false;
        }
    }

    public List<Transaction> findByStatus(String status) {
        List<Transaction> transactions = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("status", status))
                    .sort(Sorts.descending("transaction_date"))) {
                transactions.add(mapDocumentToTransaction(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding transactions by status: " + e.getMessage());
        }
        return transactions;
    }

    private Transaction mapDocumentToTransaction(Document doc) {
        Transaction transaction = new Transaction();
        transaction.setId(doc.getInteger("id"));
        transaction.setTransactionId(doc.getString("transaction_id"));
        transaction.setAccountId(doc.getInteger("account_id"));
        transaction.setToAccountNumber(doc.getString("to_account_number"));
        transaction.setTransactionType(TransactionType.valueOf(doc.getString("transaction_type")));
        transaction.setAmount(BigDecimal.valueOf(doc.getDouble("amount")));
        transaction.setFee(BigDecimal.valueOf(doc.getDouble("fee")));
        transaction.setCurrency(doc.getString("currency"));
        transaction.setExchangeRate(BigDecimal.valueOf(doc.getDouble("exchange_rate")));
        transaction.setBalanceBefore(BigDecimal.valueOf(doc.getDouble("balance_before")));
        transaction.setBalanceAfter(BigDecimal.valueOf(doc.getDouble("balance_after")));
        transaction.setDescription(doc.getString("description"));
        transaction.setTransactionDate(convertToLocalDateTime(doc.getDate("transaction_date")));
        transaction.setStatus(doc.getString("status"));
        transaction.setReversedTransactionId(doc.getString("reversed_transaction_id"));
        transaction.setOriginalTransactionId(doc.getString("original_transaction_id"));
        transaction.setReversible(doc.getBoolean("is_reversible", true));
        return transaction;
    }

    private Date convertToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}

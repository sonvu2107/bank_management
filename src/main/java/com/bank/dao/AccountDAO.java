package com.bank.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class AccountDAO {
    private final MongoCollection<Document> collection;

    public AccountDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("accounts");
    }

    public boolean create(Account account) {
        try {
            // Tìm ID lớn nhất hiện tại để tạo ID mới
            Document maxIdDoc = collection.find()
                    .sort(new Document("id", -1))
                    .limit(1)
                    .first();
            
            int nextId = (maxIdDoc != null && maxIdDoc.containsKey("id")) 
                    ? maxIdDoc.getInteger("id") + 1 : 1;
            
            account.setId(nextId);
            
            Document doc = new Document("id", account.getId())
                    .append("account_number", account.getAccountNumber())
                    .append("user_id", account.getUserId())
                    .append("account_type", account.getAccountType().name())
                    .append("balance", account.getBalance().doubleValue())
                    .append("interest_rate", account.getInterestRate().doubleValue())
                    .append("created_at", convertToDate(account.getCreatedAt()))
                    .append("last_interest_calculation", convertToDate(account.getLastInterestCalculation()))
                    .append("is_active", account.isActive());
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating account: " + e.getMessage());
            return false;
        }
    }

    public Account findByAccountNumber(String accountNumber) {
        try {
            Document doc = collection.find(Filters.eq("account_number", accountNumber)).first();
            if (doc != null) {
                return mapDocumentToAccount(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding account by number: " + e.getMessage());
        }
        return null;
    }

    public Account findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return mapDocumentToAccount(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding account by id: " + e.getMessage());
        }
        return null;
    }

    public List<Account> findByUserId(int userId) {
        List<Account> accounts = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.and(
                    Filters.eq("user_id", userId),
                    Filters.eq("is_active", true)
            ))) {
                accounts.add(mapDocumentToAccount(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding accounts by user id: " + e.getMessage());
        }
        return accounts;
    }

    public List<Account> findAll() {
        List<Account> accounts = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("is_active", true))) {
                accounts.add(mapDocumentToAccount(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all accounts: " + e.getMessage());
        }
        return accounts;
    }

    public boolean update(Account account) {
        try {
            collection.updateOne(
                    Filters.eq("id", account.getId()),
                    Updates.combine(
                            Updates.set("balance", account.getBalance().doubleValue()),
                            Updates.set("interest_rate", account.getInterestRate().doubleValue()),
                            Updates.set("last_interest_calculation", convertToDate(account.getLastInterestCalculation())),
                            Updates.set("is_active", account.isActive())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating account: " + e.getMessage());
            return false;
        }
    }

    public boolean updateBalance(int accountId, BigDecimal newBalance) {
        try {
            collection.updateOne(
                    Filters.eq("id", accountId),
                    Updates.set("balance", newBalance.doubleValue())
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating account balance: " + e.getMessage());
            return false;
        }
    }

    private Account mapDocumentToAccount(Document doc) {
        Account account = new Account();
        account.setId(doc.getInteger("id"));
        account.setAccountNumber(doc.getString("account_number"));
        account.setUserId(doc.getInteger("user_id"));
        account.setAccountType(AccountType.valueOf(doc.getString("account_type")));
        account.setBalance(BigDecimal.valueOf(doc.getDouble("balance")));
        account.setInterestRate(BigDecimal.valueOf(doc.getDouble("interest_rate")));
        account.setCreatedAt(convertToLocalDateTime(doc.getDate("created_at")));
        account.setLastInterestCalculation(convertToLocalDateTime(doc.getDate("last_interest_calculation")));
        account.setActive(doc.getBoolean("is_active", true));
        return account;
    }

    private Date convertToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}

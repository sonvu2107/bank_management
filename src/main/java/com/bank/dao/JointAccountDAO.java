package com.bank.dao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.JointAccount;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class JointAccountDAO extends BaseMongoDAO {
    private final MongoCollection<Document> collection;

    public JointAccountDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("joint_accounts");
    }

    public boolean create(JointAccount jointAccount) {
        try {
            int nextId = generateNextId(collection);
            jointAccount.setId(nextId);
            
            Document doc = new Document("id", jointAccount.getId())
                    .append("account_id", jointAccount.getAccountId())
                    .append("owner_user_ids", jointAccount.getOwnerUserIds()) // Store as array
                    .append("account_type", jointAccount.getAccountType())
                    .append("status", jointAccount.getStatus())
                    .append("created_at", convertToDate(jointAccount.getCreatedAt()));
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating joint account: " + e.getMessage());
            return false;
        }
    }

    public JointAccount findByAccountId(int accountId) {
        try {
            Document doc = collection.find(Filters.eq("account_id", accountId)).first();
            if (doc != null) {
                return mapDocumentToJointAccount(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding joint account by account id: " + e.getMessage());
        }
        return null;
    }

    public List<JointAccount> findByUserId(int userId) {
        List<JointAccount> jointAccounts = new ArrayList<>();
        try {
            // Find all joint accounts where owner_user_ids array contains userId
            for (Document doc : collection.find(Filters.in("owner_user_ids", userId))) {
                jointAccounts.add(mapDocumentToJointAccount(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding joint accounts by user id: " + e.getMessage());
        }
        return jointAccounts;
    }

    public List<JointAccount> findAll() {
        List<JointAccount> jointAccounts = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                jointAccounts.add(mapDocumentToJointAccount(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all joint accounts: " + e.getMessage());
        }
        return jointAccounts;
    }

    public boolean update(JointAccount jointAccount) {
        try {
            collection.updateOne(
                    Filters.eq("id", jointAccount.getId()),
                    Updates.combine(
                            Updates.set("owner_user_ids", jointAccount.getOwnerUserIds()),
                            Updates.set("account_type", jointAccount.getAccountType()),
                            Updates.set("status", jointAccount.getStatus())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating joint account: " + e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private JointAccount mapDocumentToJointAccount(Document doc) {
        JointAccount joint = new JointAccount();
        joint.setId(doc.getInteger("id"));
        joint.setAccountId(doc.getInteger("account_id"));
        
        // Get owner_user_ids as List<Integer>
        List<Integer> ownerIds = (List<Integer>) doc.get("owner_user_ids");
        if (ownerIds != null) {
            joint.setOwnerUserIds(ownerIds);
        }
        
        joint.setAccountType(doc.getString("account_type"));
        joint.setStatus(doc.getString("status"));
        joint.setCreatedAt(convertToLocalDateTime(doc.getDate("created_at")));
        
        return joint;
    }
}

package com.bank.dao;

import com.bank.database.MongoDBConnection;
import com.bank.model.User;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private final MongoCollection<Document> collection;

    public UserDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("users");
    }

    public boolean create(User user) {
        try {
            // Tìm ID lớn nhất hiện tại để tạo ID mới
            Document maxIdDoc = collection.find()
                    .sort(new Document("id", -1))
                    .limit(1)
                    .first();
            
            int nextId = (maxIdDoc != null && maxIdDoc.containsKey("id")) 
                    ? maxIdDoc.getInteger("id") + 1 : 1;
            
            user.setId(nextId);
            
            Document doc = new Document("id", user.getId())
                    .append("username", user.getUsername())
                    .append("password_hash", user.getPasswordHash())
                    .append("role", user.getRole())
                    .append("full_name", user.getFullName())
                    .append("email", user.getEmail())
                    .append("phone", user.getPhone())
                    .append("is_active", user.isActive())
                    .append("created_at", new java.util.Date());
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating user: " + e.getMessage());
            return false;
        }
    }

    public User findByUsername(String username) {
        try {
            Document doc = collection.find(Filters.eq("username", username)).first();
            if (doc != null) {
                return mapDocumentToUser(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding user by username: " + e.getMessage());
        }
        return null;
    }

    public User findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return mapDocumentToUser(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding user by id: " + e.getMessage());
        }
        return null;
    }

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                users.add(mapDocumentToUser(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all users: " + e.getMessage());
        }
        return users;
    }

    public boolean update(User user) {
        try {
            collection.updateOne(
                    Filters.eq("id", user.getId()),
                    Updates.combine(
                            Updates.set("password_hash", user.getPasswordHash()),
                            Updates.set("role", user.getRole()),
                            Updates.set("full_name", user.getFullName()),
                            Updates.set("email", user.getEmail()),
                            Updates.set("phone", user.getPhone()),
                            Updates.set("is_active", user.isActive())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        try {
            collection.deleteOne(Filters.eq("id", id));
            return true;
        } catch (Exception e) {
            System.err.println("Error deleting user: " + e.getMessage());
            return false;
        }
    }

    private User mapDocumentToUser(Document doc) {
        User user = new User();
        user.setId(doc.getInteger("id"));
        user.setUsername(doc.getString("username"));
        user.setPasswordHash(doc.getString("password_hash"));
        user.setRole(doc.getString("role"));
        user.setFullName(doc.getString("full_name"));
        user.setEmail(doc.getString("email"));
        user.setPhone(doc.getString("phone"));
        user.setActive(doc.getBoolean("is_active", true));
        return user;
    }
}


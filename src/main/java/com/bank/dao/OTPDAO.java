package com.bank.dao;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import com.bank.database.MongoDBConnection;
import com.bank.model.OTP;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;

public class OTPDAO {
    private final MongoCollection<Document> collection;

    public OTPDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("otps");
    }

    public boolean create(OTP otp) {
        try {
            // Tìm ID lớn nhất hiện tại để tạo ID mới
            Document maxIdDoc = collection.find()
                    .sort(new Document("id", -1))
                    .limit(1)
                    .first();
            
            int nextId = (maxIdDoc != null && maxIdDoc.containsKey("id")) 
                    ? maxIdDoc.getInteger("id") + 1 : 1;
            
            Document doc = new Document("id", nextId)
                    .append("code", otp.getCode())
                    .append("username", otp.getUsername())
                    .append("created_at", convertToDate(otp.getCreatedAt()))
                    .append("expires_at", convertToDate(otp.getExpiresAt()))
                    .append("used", otp.isUsed());
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating OTP: " + e.getMessage());
            return false;
        }
    }

    public OTP findValidOTP(String username, String code) {
        try {
            Bson filter = Filters.and(
                    Filters.eq("username", username),
                    Filters.eq("code", code),
                    Filters.eq("used", false),
                    Filters.gt("expires_at", new Date())
            );
            
            Document doc = collection.find(filter)
                    .sort(Sorts.descending("created_at"))
                    .limit(1)
                    .first();
            
            if (doc != null) {
                return mapDocumentToOTP(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding valid OTP: " + e.getMessage());
        }
        return null;
    }

    public boolean markAsUsed(String username, String code) {
        try {
            Bson filter = Filters.and(
                    Filters.eq("username", username),
                    Filters.eq("code", code)
            );
            
            collection.updateMany(filter, Updates.set("used", true));
            return true;
        } catch (Exception e) {
            System.err.println("Error marking OTP as used: " + e.getMessage());
            return false;
        }
    }

    public void cleanupExpiredOTPs() {
        try {
            collection.deleteMany(Filters.lt("expires_at", new Date()));
        } catch (Exception e) {
            System.err.println("Error cleaning up expired OTPs: " + e.getMessage());
        }
    }

    private OTP mapDocumentToOTP(Document doc) {
        OTP otp = new OTP(doc.getString("code"), doc.getString("username"));
        otp.setCreatedAt(convertToLocalDateTime(doc.getDate("created_at")));
        otp.setExpiresAt(convertToLocalDateTime(doc.getDate("expires_at")));
        otp.setUsed(doc.getBoolean("used", false));
        return otp;
    }

    private Date convertToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}

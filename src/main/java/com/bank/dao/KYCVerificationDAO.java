package com.bank.dao;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.KYCVerification;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class KYCVerificationDAO {
    private final MongoCollection<Document> collection;

    public KYCVerificationDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("kyc_verifications");
    }

    public boolean create(KYCVerification kyc) {
        try {
            // Tìm ID lớn nhất hiện tại để tạo ID mới
            Document maxIdDoc = collection.find()
                    .sort(new Document("id", -1))
                    .limit(1)
                    .first();
            
            int nextId = (maxIdDoc != null && maxIdDoc.containsKey("id")) 
                    ? maxIdDoc.getInteger("id") + 1 : 1;
            
            kyc.setId(nextId);
            
            Document doc = new Document("id", kyc.getId())
                    .append("user_id", kyc.getUserId())
                    .append("document_type", kyc.getDocumentType())
                    .append("document_number", kyc.getDocumentNumber())
                    .append("document_file_path", kyc.getDocumentFilePath())
                    .append("encrypted_file_name", kyc.getEncryptedFileName())
                    .append("uploaded_at", convertToDate(kyc.getUploadedAt()))
                    .append("verified_at", kyc.getVerifiedAt() != null ? convertToDate(kyc.getVerifiedAt()) : null)
                    .append("verified_by", kyc.getVerifiedBy())
                    .append("status", kyc.getStatus())
                    .append("notes", kyc.getNotes());
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating KYC verification: " + e.getMessage());
            return false;
        }
    }

    public KYCVerification findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return mapDocumentToKYC(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding KYC verification by id: " + e.getMessage());
        }
        return null;
    }

    public KYCVerification findByUserId(int userId) {
        try {
            Document doc = collection.find(Filters.eq("user_id", userId))
                    .sort(Sorts.descending("uploaded_at"))
                    .limit(1)
                    .first();
            
            if (doc != null) {
                return mapDocumentToKYC(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding KYC verification by user id: " + e.getMessage());
        }
        return null;
    }

    public List<KYCVerification> findByStatus(String status) {
        List<KYCVerification> kycs = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("status", status))
                    .sort(Sorts.descending("uploaded_at"))) {
                kycs.add(mapDocumentToKYC(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding KYC verifications by status: " + e.getMessage());
        }
        return kycs;
    }

    public List<KYCVerification> findAll() {
        List<KYCVerification> kycs = new ArrayList<>();
        try {
            for (Document doc : collection.find().sort(Sorts.descending("uploaded_at"))) {
                kycs.add(mapDocumentToKYC(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all KYC verifications: " + e.getMessage());
        }
        return kycs;
    }

    public boolean update(KYCVerification kyc) {
        try {
            collection.updateOne(
                    Filters.eq("id", kyc.getId()),
                    Updates.combine(
                            Updates.set("verified_at", kyc.getVerifiedAt() != null ? convertToDate(kyc.getVerifiedAt()) : null),
                            Updates.set("verified_by", kyc.getVerifiedBy()),
                            Updates.set("status", kyc.getStatus()),
                            Updates.set("notes", kyc.getNotes())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating KYC verification: " + e.getMessage());
            return false;
        }
    }

    private KYCVerification mapDocumentToKYC(Document doc) {
        KYCVerification kyc = new KYCVerification();
        kyc.setId(doc.getInteger("id"));
        kyc.setUserId(doc.getInteger("user_id"));
        kyc.setDocumentType(doc.getString("document_type"));
        kyc.setDocumentNumber(doc.getString("document_number"));
        kyc.setDocumentFilePath(doc.getString("document_file_path"));
        kyc.setEncryptedFileName(doc.getString("encrypted_file_name"));
        
        Date uploadedAt = doc.getDate("uploaded_at");
        if (uploadedAt != null) {
            kyc.setUploadedAt(convertToLocalDateTime(uploadedAt));
        }
        
        Date verifiedAt = doc.getDate("verified_at");
        if (verifiedAt != null) {
            kyc.setVerifiedAt(convertToLocalDateTime(verifiedAt));
        }
        
        kyc.setVerifiedBy(doc.getString("verified_by"));
        kyc.setStatus(doc.getString("status"));
        kyc.setNotes(doc.getString("notes"));
        
        return kyc;
    }

    private Date convertToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}

package com.bank.dao;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.AuditLog;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;

public class AuditLogDAO {
    private final MongoCollection<Document> collection;

    public AuditLogDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("audit_logs");
    }

    public boolean create(AuditLog log) {
        try {
            // Tìm ID lớn nhất hiện tại để tạo ID mới
            Document maxIdDoc = collection.find()
                    .sort(new Document("id", -1))
                    .limit(1)
                    .first();
            
            int nextId = (maxIdDoc != null && maxIdDoc.containsKey("id")) 
                    ? maxIdDoc.getInteger("id") + 1 : 1;
            
            log.setId(nextId);
            
            Document doc = new Document("id", log.getId())
                    .append("action", log.getAction())
                    .append("table_name", log.getTableName())
                    .append("record_id", log.getRecordId())
                    .append("old_value", log.getOldValue())
                    .append("new_value", log.getNewValue())
                    .append("username", log.getUsername())
                    .append("user_role", log.getUserRole())
                    .append("timestamp", convertToDate(log.getTimestamp()))
                    .append("ip_address", log.getIpAddress())
                    .append("description", log.getDescription());
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating audit log: " + e.getMessage());
            return false;
        }
    }

    public List<AuditLog> findByUsername(String username) {
        List<AuditLog> logs = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("username", username))
                    .sort(Sorts.descending("timestamp"))) {
                logs.add(mapDocumentToAuditLog(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding audit logs by username: " + e.getMessage());
        }
        return logs;
    }

    public List<AuditLog> findByAction(String action) {
        List<AuditLog> logs = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("action", action))
                    .sort(Sorts.descending("timestamp"))) {
                logs.add(mapDocumentToAuditLog(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding audit logs by action: " + e.getMessage());
        }
        return logs;
    }

    public List<AuditLog> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<AuditLog> logs = new ArrayList<>();
        try {
            Bson filter = Filters.and(
                    Filters.gte("timestamp", convertToDate(startDate)),
                    Filters.lte("timestamp", convertToDate(endDate))
            );
            
            for (Document doc : collection.find(filter).sort(Sorts.descending("timestamp"))) {
                logs.add(mapDocumentToAuditLog(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding audit logs by date range: " + e.getMessage());
        }
        return logs;
    }

    public List<AuditLog> findAll() {
        List<AuditLog> logs = new ArrayList<>();
        try {
            for (Document doc : collection.find()
                    .sort(Sorts.descending("timestamp"))
                    .limit(1000)) {
                logs.add(mapDocumentToAuditLog(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding all audit logs: " + e.getMessage());
        }
        return logs;
    }

    private AuditLog mapDocumentToAuditLog(Document doc) {
        AuditLog log = new AuditLog();
        log.setId(doc.getInteger("id"));
        log.setAction(doc.getString("action"));
        log.setTableName(doc.getString("table_name"));
        log.setRecordId(doc.getInteger("record_id", 0));
        log.setOldValue(doc.getString("old_value"));
        log.setNewValue(doc.getString("new_value"));
        log.setUsername(doc.getString("username"));
        log.setUserRole(doc.getString("user_role"));
        
        Date timestamp = doc.getDate("timestamp");
        if (timestamp != null) {
            log.setTimestamp(convertToLocalDateTime(timestamp));
        }
        
        log.setIpAddress(doc.getString("ip_address"));
        log.setDescription(doc.getString("description"));
        
        return log;
    }

    private Date convertToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime convertToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}

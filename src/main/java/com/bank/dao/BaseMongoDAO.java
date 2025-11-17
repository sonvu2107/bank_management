package com.bank.dao;

import org.bson.Document;
import com.mongodb.client.MongoCollection;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Base DAO class with common helper methods for MongoDB operations
 */
public abstract class BaseMongoDAO {
    
    /**
     * Generate next ID for a collection
     */
    protected int generateNextId(MongoCollection<Document> collection) {
        Document maxIdDoc = collection.find()
                .sort(new Document("id", -1))
                .limit(1)
                .first();
        
        return (maxIdDoc != null && maxIdDoc.containsKey("id")) 
                ? maxIdDoc.getInteger("id") + 1 : 1;
    }
    
    /**
     * Convert LocalDateTime to Date for MongoDB storage
     */
    protected Date convertToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
    
    /**
     * Convert LocalDate to Date for MongoDB storage
     */
    protected Date convertToDate(LocalDate localDate) {
        if (localDate == null) return null;
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
    
    /**
     * Convert Date to LocalDateTime
     */
    protected LocalDateTime convertToLocalDateTime(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
    
    /**
     * Convert Date to LocalDate
     */
    protected LocalDate convertToLocalDate(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}


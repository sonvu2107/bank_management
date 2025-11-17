package com.bank.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.ScheduledTransfer;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;

public class ScheduledTransferDAO extends BaseMongoDAO {
    private final MongoCollection<Document> collection;

    public ScheduledTransferDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("scheduled_transfers");
    }

    public boolean create(ScheduledTransfer transfer) {
        try {
            int nextId = generateNextId(collection);
            transfer.setId(nextId);
            
            Document doc = new Document("id", transfer.getId())
                    .append("from_account_id", transfer.getFromAccountId())
                    .append("to_account_number", transfer.getToAccountNumber())
                    .append("amount", transfer.getAmount().doubleValue())
                    .append("currency", transfer.getCurrency())
                    .append("scheduled_date", convertToDate(transfer.getScheduledDate()))
                    .append("frequency", transfer.getFrequency())
                    .append("end_date", convertToDate(transfer.getEndDate()))
                    .append("description", transfer.getDescription())
                    .append("status", transfer.getStatus())
                    .append("created_at", convertToDate(transfer.getCreatedAt()))
                    .append("last_executed_date", convertToDate(transfer.getLastExecutedDate()))
                    .append("execution_count", transfer.getExecutionCount())
                    .append("max_executions", transfer.getMaxExecutions());
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating scheduled transfer: " + e.getMessage());
            return false;
        }
    }

    public ScheduledTransfer findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return mapDocumentToScheduledTransfer(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding scheduled transfer by id: " + e.getMessage());
        }
        return null;
    }

    public List<ScheduledTransfer> findByAccountId(int accountId) {
        List<ScheduledTransfer> transfers = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("from_account_id", accountId))) {
                transfers.add(mapDocumentToScheduledTransfer(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding scheduled transfers by account id: " + e.getMessage());
        }
        return transfers;
    }

    public List<ScheduledTransfer> findByStatus(String status) {
        List<ScheduledTransfer> transfers = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("status", status))) {
                transfers.add(mapDocumentToScheduledTransfer(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding scheduled transfers by status: " + e.getMessage());
        }
        return transfers;
    }

    public List<ScheduledTransfer> findPendingTransfers(LocalDateTime now) {
        List<ScheduledTransfer> transfers = new ArrayList<>();
        try {
            Bson filter = Filters.and(
                    Filters.eq("status", "PENDING"),
                    Filters.lte("scheduled_date", convertToDate(now))
            );
            
            for (Document doc : collection.find(filter)) {
                ScheduledTransfer transfer = mapDocumentToScheduledTransfer(doc);
                if (transfer.shouldExecute(now)) {
                    transfers.add(transfer);
                }
            }
        } catch (Exception e) {
            System.err.println("Error finding pending scheduled transfers: " + e.getMessage());
        }
        return transfers;
    }

    public boolean update(ScheduledTransfer transfer) {
        try {
            collection.updateOne(
                    Filters.eq("id", transfer.getId()),
                    Updates.combine(
                            Updates.set("status", transfer.getStatus()),
                            Updates.set("last_executed_date", convertToDate(transfer.getLastExecutedDate())),
                            Updates.set("execution_count", transfer.getExecutionCount())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating scheduled transfer: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        try {
            collection.deleteOne(Filters.eq("id", id));
            return true;
        } catch (Exception e) {
            System.err.println("Error deleting scheduled transfer: " + e.getMessage());
            return false;
        }
    }

    private ScheduledTransfer mapDocumentToScheduledTransfer(Document doc) {
        ScheduledTransfer transfer = new ScheduledTransfer();
        transfer.setId(doc.getInteger("id"));
        transfer.setFromAccountId(doc.getInteger("from_account_id"));
        transfer.setToAccountNumber(doc.getString("to_account_number"));
        transfer.setAmount(BigDecimal.valueOf(doc.getDouble("amount")));
        transfer.setCurrency(doc.getString("currency"));
        transfer.setScheduledDate(convertToLocalDateTime(doc.getDate("scheduled_date")));
        transfer.setFrequency(doc.getString("frequency"));
        transfer.setEndDate(convertToLocalDateTime(doc.getDate("end_date")));
        transfer.setDescription(doc.getString("description"));
        transfer.setStatus(doc.getString("status"));
        transfer.setCreatedAt(convertToLocalDateTime(doc.getDate("created_at")));
        transfer.setLastExecutedDate(convertToLocalDateTime(doc.getDate("last_executed_date")));
        transfer.setExecutionCount(doc.getInteger("execution_count", 0));
        transfer.setMaxExecutions(doc.getInteger("max_executions", -1));
        return transfer;
    }
}

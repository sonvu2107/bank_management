package com.bank.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.bank.database.MongoDBConnection;
import com.bank.model.StandingOrder;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class StandingOrderDAO extends BaseMongoDAO {
    private final MongoCollection<Document> collection;

    public StandingOrderDAO() {
        this.collection = MongoDBConnection.getInstance().getDatabase().getCollection("standing_orders");
    }

    public boolean create(StandingOrder order) {
        try {
            int nextId = generateNextId(collection);
            order.setId(nextId);
            
            Document doc = new Document("id", order.getId())
                    .append("from_account_id", order.getFromAccountId())
                    .append("to_account_number", order.getToAccountNumber())
                    .append("amount", order.getAmount().doubleValue())
                    .append("currency", order.getCurrency())
                    .append("frequency", order.getFrequency())
                    .append("day_of_month", order.getDayOfMonth())
                    .append("day_of_week", order.getDayOfWeek())
                    .append("start_date", convertToDate(order.getStartDate()))
                    .append("end_date", convertToDate(order.getEndDate()))
                    .append("description", order.getDescription())
                    .append("status", order.getStatus())
                    .append("created_at", convertToDate(order.getCreatedAt()))
                    .append("last_executed_date", convertToDate(order.getLastExecutedDate()))
                    .append("execution_count", order.getExecutionCount())
                    .append("max_executions", order.getMaxExecutions());
            
            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating standing order: " + e.getMessage());
            return false;
        }
    }

    public StandingOrder findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return mapDocumentToStandingOrder(doc);
            }
        } catch (Exception e) {
            System.err.println("Error finding standing order by id: " + e.getMessage());
        }
        return null;
    }

    public List<StandingOrder> findByAccountId(int accountId) {
        List<StandingOrder> orders = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("from_account_id", accountId))) {
                orders.add(mapDocumentToStandingOrder(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding standing orders by account id: " + e.getMessage());
        }
        return orders;
    }

    public List<StandingOrder> findByStatus(String status) {
        List<StandingOrder> orders = new ArrayList<>();
        try {
            for (Document doc : collection.find(Filters.eq("status", status))) {
                orders.add(mapDocumentToStandingOrder(doc));
            }
        } catch (Exception e) {
            System.err.println("Error finding standing orders by status: " + e.getMessage());
        }
        return orders;
    }

    public List<StandingOrder> findActiveOrders() {
        return findByStatus("ACTIVE");
    }

    public boolean update(StandingOrder order) {
        try {
            collection.updateOne(
                    Filters.eq("id", order.getId()),
                    Updates.combine(
                            Updates.set("status", order.getStatus()),
                            Updates.set("last_executed_date", convertToDate(order.getLastExecutedDate())),
                            Updates.set("execution_count", order.getExecutionCount())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("Error updating standing order: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        try {
            collection.deleteOne(Filters.eq("id", id));
            return true;
        } catch (Exception e) {
            System.err.println("Error deleting standing order: " + e.getMessage());
            return false;
        }
    }

    private StandingOrder mapDocumentToStandingOrder(Document doc) {
        StandingOrder order = new StandingOrder();
        order.setId(doc.getInteger("id"));
        order.setFromAccountId(doc.getInteger("from_account_id"));
        order.setToAccountNumber(doc.getString("to_account_number"));
        order.setAmount(BigDecimal.valueOf(doc.getDouble("amount")));
        order.setCurrency(doc.getString("currency"));
        order.setFrequency(doc.getString("frequency"));
        order.setDayOfMonth(doc.getInteger("day_of_month", 0));
        order.setDayOfWeek(doc.getString("day_of_week"));
        order.setStartDate(convertToLocalDateTime(doc.getDate("start_date")));
        order.setEndDate(convertToLocalDateTime(doc.getDate("end_date")));
        order.setDescription(doc.getString("description"));
        order.setStatus(doc.getString("status"));
        order.setCreatedAt(convertToLocalDateTime(doc.getDate("created_at")));
        order.setLastExecutedDate(convertToLocalDateTime(doc.getDate("last_executed_date")));
        order.setExecutionCount(doc.getInteger("execution_count", 0));
        order.setMaxExecutions(doc.getInteger("max_executions", -1));
        return order;
    }
}

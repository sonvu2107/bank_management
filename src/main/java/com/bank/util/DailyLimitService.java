package com.bank.util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import com.bank.database.DatabaseConnection;

public class DailyLimitService {
    private static final BigDecimal DEFAULT_DAILY_LIMIT = new BigDecimal("100000000"); // 100 million VND
    private final Connection connection;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public DailyLimitService() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Check if user can make transfer (within daily limit)
     */
    public LimitCheckResult checkLimit(int userId, BigDecimal amount) {
        LimitCheckResult result = new LimitCheckResult();
        LocalDate today = LocalDate.now();
        
        try {
            // Get or create daily limit record
            BigDecimal dailyLimit = getDailyLimit(userId);
            BigDecimal todayAmount = getTodayAmount(userId, today);
            
            // Reset if different day
            if (!isToday(userId, today)) {
                resetDailyAmount(userId, today);
                todayAmount = BigDecimal.ZERO;
            }
            
            BigDecimal newAmount = todayAmount.add(amount);
            
            result.setDailyLimit(dailyLimit);
            result.setTodayAmount(todayAmount);
            result.setNewAmount(newAmount);
            result.setWithinLimit(newAmount.compareTo(dailyLimit) <= 0);
            result.setRemainingLimit(dailyLimit.subtract(todayAmount));
            
            if (!result.isWithinLimit()) {
                result.setMessage("Vượt quá hạn mức chuyển khoản hàng ngày. Hạn mức còn lại: " + 
                    result.getRemainingLimit() + " VND");
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking daily limit: " + e.getMessage());
            result.setWithinLimit(false);
            result.setMessage("Lỗi kiểm tra hạn mức: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Update daily amount after successful transfer
     */
    public boolean updateDailyAmount(int userId, BigDecimal amount) {
        LocalDate today = LocalDate.now();
        try {
            if (!isToday(userId, today)) {
                resetDailyAmount(userId, today);
            }
            
            String sql = "UPDATE user_daily_limits SET daily_transfer_amount = daily_transfer_amount + ? WHERE user_id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setBigDecimal(1, amount);
                pstmt.setInt(2, userId);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error updating daily amount: " + e.getMessage());
            return false;
        }
    }
    
    private BigDecimal getDailyLimit(int userId) throws SQLException {
        String sql = "SELECT daily_transfer_limit FROM user_daily_limits WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("daily_transfer_limit");
            } else {
                // Create default limit
                createDefaultLimit(userId);
                return DEFAULT_DAILY_LIMIT;
            }
        }
    }
    
    private BigDecimal getTodayAmount(int userId, @SuppressWarnings("unused") LocalDate date) throws SQLException {
        String sql = "SELECT daily_transfer_amount FROM user_daily_limits WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("daily_transfer_amount");
            }
        }
        return BigDecimal.ZERO;
    }
    
    private boolean isToday(int userId, LocalDate today) throws SQLException {
        String sql = "SELECT last_reset_date FROM user_daily_limits WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String lastReset = rs.getString("last_reset_date");
                if (lastReset != null) {
                    LocalDate lastResetDate = LocalDate.parse(lastReset, dateFormatter);
                    return lastResetDate.equals(today);
                }
            }
        }
        return false;
    }
    
    private void resetDailyAmount(int userId, LocalDate today) throws SQLException {
        String sql = "UPDATE user_daily_limits SET daily_transfer_amount = 0, last_reset_date = ? WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, today.format(dateFormatter));
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        }
    }
    
    private void createDefaultLimit(int userId) throws SQLException {
        String sql = "INSERT INTO user_daily_limits (user_id, daily_transfer_limit, daily_transfer_amount, last_reset_date) VALUES (?, ?, 0, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setBigDecimal(2, DEFAULT_DAILY_LIMIT);
            pstmt.setString(3, LocalDate.now().format(dateFormatter));
            pstmt.executeUpdate();
        }
    }
    
    public static class LimitCheckResult {
        private boolean withinLimit;
        private BigDecimal dailyLimit;
        private BigDecimal todayAmount;
        private BigDecimal newAmount;
        private BigDecimal remainingLimit;
        private String message;
        
        public boolean isWithinLimit() {
            return withinLimit;
        }
        
        public void setWithinLimit(boolean withinLimit) {
            this.withinLimit = withinLimit;
        }
        
        public BigDecimal getDailyLimit() {
            return dailyLimit;
        }
        
        public void setDailyLimit(BigDecimal dailyLimit) {
            this.dailyLimit = dailyLimit;
        }
        
        public BigDecimal getTodayAmount() {
            return todayAmount;
        }
        
        public void setTodayAmount(BigDecimal todayAmount) {
            this.todayAmount = todayAmount;
        }
        
        public BigDecimal getNewAmount() {
            return newAmount;
        }
        
        public void setNewAmount(BigDecimal newAmount) {
            this.newAmount = newAmount;
        }
        
        public BigDecimal getRemainingLimit() {
            return remainingLimit;
        }
        
        public void setRemainingLimit(BigDecimal remainingLimit) {
            this.remainingLimit = remainingLimit;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}


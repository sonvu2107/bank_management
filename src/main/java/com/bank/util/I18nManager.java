package com.bank.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Internationalization (i18n) Manager for multi-language support
 */
public class I18nManager {
    private static I18nManager instance;
    private Properties translations;
    private String currentLanguage = "vi"; // Default: Vietnamese
    
    private I18nManager() {
        translations = new Properties();
        loadLanguage(currentLanguage);
    }
    
    public static synchronized I18nManager getInstance() {
        if (instance == null) {
            instance = new I18nManager();
        }
        return instance;
    }
    
    public void setLanguage(String language) {
        this.currentLanguage = language;
        loadLanguage(language);
    }
    
    public String getCurrentLanguage() {
        return currentLanguage;
    }
    
    private void loadLanguage(String language) {
        translations.clear();
        
        // Try to load from resource file
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("i18n/" + language + ".properties")) {
            if (is != null) {
                translations.load(is);
            } else {
                // Load default translations embedded in code
                loadDefaultTranslations(language);
            }
        } catch (IOException e) {
            System.err.println("Error loading language file: " + e.getMessage());
            loadDefaultTranslations(language);
        }
    }
    
    private void loadDefaultTranslations(String language) {
        if ("vi".equals(language)) {
            loadVietnameseTranslations();
        } else if ("en".equals(language)) {
            loadEnglishTranslations();
        } else {
            // Default to Vietnamese
            loadVietnameseTranslations();
        }
    }
    
    private void loadVietnameseTranslations() {
        // Common
        translations.setProperty("app.title", "Hệ thống Quản lý Ngân hàng");
        translations.setProperty("welcome", "Chào mừng");
        translations.setProperty("login", "Đăng nhập");
        translations.setProperty("logout", "Đăng xuất");
        translations.setProperty("cancel", "Hủy");
        translations.setProperty("ok", "Xác nhận");
        translations.setProperty("close", "Đóng");
        translations.setProperty("save", "Lưu");
        translations.setProperty("delete", "Xóa");
        translations.setProperty("edit", "Sửa");
        translations.setProperty("refresh", "Làm mới");
        translations.setProperty("apply", "Áp dụng");
        translations.setProperty("success", "Thành công");
        
        // Menu
        translations.setProperty("menu.account", "Tài khoản");
        translations.setProperty("menu.transaction", "Giao dịch");
        translations.setProperty("menu.report", "Báo cáo");
        translations.setProperty("menu.user", "Người dùng");
        translations.setProperty("menu.admin", "Quản trị");
        translations.setProperty("menu.kyc", "KYC");
        translations.setProperty("menu.language", "Ngôn ngữ");
        
        // Account
        translations.setProperty("account.create", "Tạo tài khoản");
        translations.setProperty("account.deposit", "Nạp tiền");
        translations.setProperty("account.withdraw", "Rút tiền");
        translations.setProperty("account.transfer", "Chuyển tiền");
        translations.setProperty("account.balance", "Số dư");
        translations.setProperty("account.number", "Số tài khoản");
        translations.setProperty("account.type", "Loại tài khoản");
        translations.setProperty("account.myAccounts", "Tài khoản của tôi");
        
        // Transaction
        translations.setProperty("transaction.history", "Lịch sử giao dịch");
        translations.setProperty("transaction.amount", "Số tiền");
        translations.setProperty("transaction.date", "Ngày");
        translations.setProperty("transaction.status", "Trạng thái");
        translations.setProperty("transaction.success", "Thành công");
        translations.setProperty("transaction.failed", "Thất bại");
        translations.setProperty("transaction.pending", "Đang chờ");
        
        // Report
        translations.setProperty("report.pdf", "Xuất PDF");
        translations.setProperty("report.csv", "Xuất CSV");
        translations.setProperty("report.charts", "Biểu đồ");
        translations.setProperty("report.exportStatement", "Xuất sao kê PDF");
        translations.setProperty("report.financialCharts", "Biểu đồ tài chính");
        
        // User
        translations.setProperty("user.name", "Tên");
        translations.setProperty("user.email", "Email");
        translations.setProperty("user.phone", "Số điện thoại");
        translations.setProperty("user.role", "Vai trò");
        translations.setProperty("user.password", "Mật khẩu");
        translations.setProperty("user.changePassword", "Đổi mật khẩu");
        
        // Admin
        translations.setProperty("admin.users", "Quản lý người dùng");
        translations.setProperty("admin.accounts", "Quản lý tài khoản");
        translations.setProperty("admin.transactions", "Quản lý giao dịch");
        translations.setProperty("admin.systemHealth", "Trạng thái hệ thống");
        translations.setProperty("admin.auditLog", "Nhật ký kiểm toán");
        translations.setProperty("admin.backup", "Sao lưu");
        translations.setProperty("admin.restore", "Khôi phục");
        
        // Notification
        translations.setProperty("notification.title", "Thông báo");
        translations.setProperty("notification.markAllRead", "Đánh dấu đã đọc tất cả");
        
        // Theme
        translations.setProperty("theme.darkMode", "Chế độ tối");
        translations.setProperty("theme.toggle", "Chuyển chế độ");
        
        // Language
        translations.setProperty("language.vi", "Tiếng Việt");
        translations.setProperty("language.en", "English");
        translations.setProperty("language.change", "Đổi ngôn ngữ");
        translations.setProperty("language.select", "Chọn ngôn ngữ:");
        translations.setProperty("language.changeSuccess", "Đổi ngôn ngữ thành công!\nVui lòng khởi động lại ứng dụng để áp dụng đầy đủ.");
        
        // KYC
        translations.setProperty("kyc.upload", "Tải lên tài liệu KYC");
        translations.setProperty("kyc.viewStatus", "Xem trạng thái KYC");
        translations.setProperty("kyc.manage", "Quản lý KYC");
    }
    
    private void loadEnglishTranslations() {
        // Common
        translations.setProperty("app.title", "Bank Management System");
        translations.setProperty("welcome", "Welcome");
        translations.setProperty("login", "Login");
        translations.setProperty("logout", "Logout");
        translations.setProperty("cancel", "Cancel");
        translations.setProperty("ok", "OK");
        translations.setProperty("close", "Close");
        translations.setProperty("save", "Save");
        translations.setProperty("delete", "Delete");
        translations.setProperty("edit", "Edit");
        translations.setProperty("refresh", "Refresh");
        translations.setProperty("apply", "Apply");
        translations.setProperty("success", "Success");
        
        // Menu
        translations.setProperty("menu.account", "Account");
        translations.setProperty("menu.transaction", "Transaction");
        translations.setProperty("menu.report", "Report");
        translations.setProperty("menu.user", "User");
        translations.setProperty("menu.admin", "Admin");
        translations.setProperty("menu.kyc", "KYC");
        translations.setProperty("menu.language", "Language");
        
        // Account
        translations.setProperty("account.create", "Create Account");
        translations.setProperty("account.deposit", "Deposit");
        translations.setProperty("account.withdraw", "Withdraw");
        translations.setProperty("account.transfer", "Transfer");
        translations.setProperty("account.balance", "Balance");
        translations.setProperty("account.number", "Account Number");
        translations.setProperty("account.type", "Account Type");
        translations.setProperty("account.myAccounts", "My Accounts");
        
        // Transaction
        translations.setProperty("transaction.history", "Transaction History");
        translations.setProperty("transaction.amount", "Amount");
        translations.setProperty("transaction.date", "Date");
        translations.setProperty("transaction.status", "Status");
        translations.setProperty("transaction.success", "Success");
        translations.setProperty("transaction.failed", "Failed");
        translations.setProperty("transaction.pending", "Pending");
        
        // Report
        translations.setProperty("report.pdf", "Export PDF");
        translations.setProperty("report.csv", "Export CSV");
        translations.setProperty("report.charts", "Charts");
        translations.setProperty("report.exportStatement", "Export Statement to PDF");
        translations.setProperty("report.financialCharts", "Financial Charts");
        
        // User
        translations.setProperty("user.name", "Name");
        translations.setProperty("user.email", "Email");
        translations.setProperty("user.phone", "Phone");
        translations.setProperty("user.role", "Role");
        translations.setProperty("user.password", "Password");
        translations.setProperty("user.changePassword", "Change Password");
        
        // Admin
        translations.setProperty("admin.users", "Manage Users");
        translations.setProperty("admin.accounts", "Manage Accounts");
        translations.setProperty("admin.transactions", "Manage Transactions");
        translations.setProperty("admin.systemHealth", "System Health");
        translations.setProperty("admin.auditLog", "Audit Log");
        translations.setProperty("admin.backup", "Backup");
        translations.setProperty("admin.restore", "Restore");
        
        // Notification
        translations.setProperty("notification.title", "Notifications");
        translations.setProperty("notification.markAllRead", "Mark All as Read");
        
        // Theme
        translations.setProperty("theme.darkMode", "Dark Mode");
        translations.setProperty("theme.toggle", "Toggle Theme");
        
        // Language
        translations.setProperty("language.vi", "Tiếng Việt");
        translations.setProperty("language.en", "English");
        translations.setProperty("language.change", "Change Language");
        translations.setProperty("language.select", "Select Language:");
        translations.setProperty("language.changeSuccess", "Language changed successfully!\nPlease restart the application for full effect.");
        
        // KYC
        translations.setProperty("kyc.upload", "Upload KYC Document");
        translations.setProperty("kyc.viewStatus", "View KYC Status");
        translations.setProperty("kyc.manage", "Manage KYC");
    }
    
    /**
     * Get translated text by key
     */
    public String getString(String key) {
        return translations.getProperty(key, key);
    }
    
    /**
     * Get translated text by key with default value
     */
    public String getString(String key, String defaultValue) {
        return translations.getProperty(key, defaultValue);
    }
}


package com.bank.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;

public class AdminDashboardFrame extends JFrame {
    private final User user;
    private JTable userTable;
    private JTable accountTable;
    private JTable transactionTable;
    private DefaultTableModel userTableModel;
    private DefaultTableModel accountTableModel;
    private DefaultTableModel transactionTableModel;
    private final com.bank.service.AccountService accountService;
    private final com.bank.service.TransactionService transactionService;
    private final com.bank.service.AuthenticationService authService;
    private final com.bank.service.KYCService kycService;
    private final com.bank.dao.UserDAO userDAO;

    public AdminDashboardFrame(User user) {
        this.user = user;
        this.accountService = new com.bank.service.AccountService();
        this.transactionService = new com.bank.service.TransactionService();
        this.authService = new com.bank.service.AuthenticationService();
        this.kycService = new com.bank.service.KYCService();
        this.userDAO = new com.bank.dao.UserDAO();
        initializeComponents();
        setupLayout();
        loadUsers();
        loadAccounts();
        loadTransactions();
    }

    private void initializeComponents() {
        setTitle("Bank Management System - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1600, 1000);
        setLocationRelativeTo(null);

        Font tableFont = new Font("Arial", Font.PLAIN, 14);
        
        userTableModel = new DefaultTableModel(new String[]{"ID", "Username", "Full Name", "Email", "Phone", "Role", "Active"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        userTable.setFont(tableFont);
        userTable.setRowHeight(30);
        userTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        userTable.getTableHeader().setPreferredSize(new java.awt.Dimension(userTable.getTableHeader().getWidth(), 35));

        accountTableModel = new DefaultTableModel(new String[]{"Account Number", "User ID", "Account Type", "Balance", "Interest Rate", "Active"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        accountTable = new JTable(accountTableModel);
        accountTable.setFont(tableFont);
        accountTable.setRowHeight(30);
        accountTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        accountTable.getTableHeader().setPreferredSize(new java.awt.Dimension(accountTable.getTableHeader().getWidth(), 35));

        transactionTableModel = new DefaultTableModel(new String[]{"Transaction ID", "Account ID", "Type", "Amount", "Balance After", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionTable = new JTable(transactionTableModel);
        transactionTable.setFont(tableFont);
        transactionTable.setRowHeight(30);
        transactionTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        transactionTable.getTableHeader().setPreferredSize(new java.awt.Dimension(transactionTable.getTableHeader().getWidth(), 35));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Menu Bar
        Font menuFont = new Font("Arial", Font.PLAIN, 14);
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBorderPainted(false);
        JMenu userMenu = new JMenu("Users");
        userMenu.setFont(menuFont);
        userMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem refreshUsersItem = new JMenuItem("Refresh Users");
        refreshUsersItem.setFont(menuFont);
        JMenuItem createUserItem = new JMenuItem("Create User");
        createUserItem.setFont(menuFont);
        userMenu.add(createUserItem);
        userMenu.add(refreshUsersItem);
        menuBar.add(userMenu);

        JMenu accountMenu = new JMenu("Accounts");
        accountMenu.setFont(menuFont);
        accountMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem refreshAccountsItem = new JMenuItem("Refresh Accounts");
        refreshAccountsItem.setFont(menuFont);
        accountMenu.add(refreshAccountsItem);
        menuBar.add(accountMenu);

        JMenu transactionMenu = new JMenu("Transactions");
        transactionMenu.setFont(menuFont);
        transactionMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem refreshTransactionsItem = new JMenuItem("Refresh Transactions");
        refreshTransactionsItem.setFont(menuFont);
        transactionMenu.add(refreshTransactionsItem);
        menuBar.add(transactionMenu);

        JMenu reportMenu = new JMenu("Reports");
        reportMenu.setFont(menuFont);
        reportMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem exportPDFItem = new JMenuItem("Export Transaction Report to PDF");
        exportPDFItem.setFont(menuFont);
        JMenuItem exportCSVItem = new JMenuItem("Export Transactions to CSV");
        exportCSVItem.setFont(menuFont);
        JMenuItem exportAccountsCSVItem = new JMenuItem("Export Accounts to CSV");
        exportAccountsCSVItem.setFont(menuFont);
        reportMenu.add(exportPDFItem);
        reportMenu.add(exportCSVItem);
        reportMenu.add(exportAccountsCSVItem);
        menuBar.add(reportMenu);

        JMenu kycMenu = new JMenu("KYC Management");
        kycMenu.setFont(menuFont);
        kycMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem manageKYCItem = new JMenuItem("Manage KYC Verifications");
        manageKYCItem.setFont(menuFont);
        kycMenu.add(manageKYCItem);
        menuBar.add(kycMenu);

        JMenu languageMenu = new JMenu("Language");
        languageMenu.setFont(menuFont);
        languageMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem changeLanguageItem = new JMenuItem("Change Language");
        changeLanguageItem.setFont(menuFont);
        languageMenu.add(changeLanguageItem);
        menuBar.add(languageMenu);

        JMenu adminMenu = new JMenu("Admin");
        adminMenu.setFont(menuFont);
        adminMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem notificationsItem = new JMenuItem("Notifications");
        notificationsItem.setFont(menuFont);
        JMenuItem systemHealthItem = new JMenuItem("System Health Dashboard");
        systemHealthItem.setFont(menuFont);
        JMenuItem auditLogItem = new JMenuItem("Audit Log Viewer");
        auditLogItem.setFont(menuFont);
        JMenuItem backupItem = new JMenuItem("Backup Database");
        backupItem.setFont(menuFont);
        JMenuItem restoreItem = new JMenuItem("Restore Database");
        restoreItem.setFont(menuFont);
        JMenuItem changePasswordItem = new JMenuItem("Change Password");
        changePasswordItem.setFont(menuFont);
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setFont(menuFont);
        JMenuItem darkModeItem = new JMenuItem("Toggle Dark Mode");
        darkModeItem.setFont(menuFont);
        adminMenu.add(notificationsItem);
        adminMenu.add(darkModeItem);
        adminMenu.addSeparator();
        adminMenu.add(systemHealthItem);
        adminMenu.add(auditLogItem);
        adminMenu.addSeparator();
        adminMenu.add(backupItem);
        adminMenu.add(restoreItem);
        adminMenu.addSeparator();
        adminMenu.add(changePasswordItem);
        adminMenu.add(logoutItem);
        menuBar.add(adminMenu);

        // Fix menu & menu item spacing - Use custom UI to force compact height
        javax.swing.UIManager.put("MenuBar.font", new Font("Arial", Font.PLAIN, 13));
        javax.swing.UIManager.put("Menu.font", new Font("Arial", Font.PLAIN, 13));
        
        // Fix PopupMenu UI - must be set before applying UI to menus
        javax.swing.UIManager.put("PopupMenuUI", "com.bank.ui.CompactPopupMenuUI");
        javax.swing.UIManager.put("PopupMenu.border", BorderFactory.createEmptyBorder(1, 1, 1, 1));
        javax.swing.UIManager.put("MenuItem.border", BorderFactory.createEmptyBorder(2, 8, 2, 8));
        javax.swing.UIManager.put("Menu.margin", new java.awt.Insets(0, 6, 0, 6));
        
        // Fix menu bar height
        menuBar.setPreferredSize(new java.awt.Dimension(0, 28));
        
        // Apply compact UI to all menus and menu items
        for (javax.swing.MenuElement menuElement : menuBar.getSubElements()) {
            if (menuElement instanceof JMenu) {
                JMenu menu = (JMenu) menuElement;
                
                // UI cho menu cha
                menu.setUI(new CompactMenuUI());
                menu.setMargin(new java.awt.Insets(2, 8, 2, 8));
                
                for (java.awt.Component comp : menu.getMenuComponents()) {
                    if (comp instanceof JMenuItem) {
                        JMenuItem item = (JMenuItem) comp;
                        
                        // UI cho menu con
                        item.setUI(new CompactMenuItemUI());
                        item.setMargin(new java.awt.Insets(2, 12, 2, 12));
                        item.setIcon(null);
                    }
                }
            }
        }

        setJMenuBar(menuBar);

        // Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();

        // Users Tab
        Font buttonFont = new Font("Arial", Font.PLAIN, 14);
        
        JPanel userPanel = new JPanel(new BorderLayout());
        javax.swing.border.TitledBorder userBorder = BorderFactory.createTitledBorder("Users Management");
        userBorder.setTitleFont(new Font("Arial", Font.BOLD, 15));
        userPanel.setBorder(userBorder);
        userPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        
        JPanel userButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton createUserButton = new JButton("Create User");
        createUserButton.setFont(buttonFont);
        JButton deactivateUserButton = new JButton("Deactivate/Activate User");
        deactivateUserButton.setFont(buttonFont);
        
        // Set consistent margins for all buttons
        java.awt.Insets buttonInsets = new java.awt.Insets(8, 15, 8, 15);
        createUserButton.setMargin(buttonInsets);
        deactivateUserButton.setMargin(buttonInsets);
        
        userButtonPanel.add(createUserButton);
        userButtonPanel.add(deactivateUserButton);
        userPanel.add(userButtonPanel, BorderLayout.SOUTH);
        tabbedPane.addTab("Users", userPanel);

        // Accounts Tab
        JPanel accountPanel = new JPanel(new BorderLayout());
        javax.swing.border.TitledBorder accountBorder = BorderFactory.createTitledBorder("All Accounts");
        accountBorder.setTitleFont(new Font("Arial", Font.BOLD, 15));
        accountPanel.setBorder(accountBorder);
        accountPanel.add(new JScrollPane(accountTable), BorderLayout.CENTER);
        tabbedPane.addTab("Accounts", accountPanel);

        // Transactions Tab
        JPanel transactionPanel = new JPanel(new BorderLayout());
        javax.swing.border.TitledBorder transactionBorder = BorderFactory.createTitledBorder("All Transactions");
        transactionBorder.setTitleFont(new Font("Arial", Font.BOLD, 15));
        transactionPanel.setBorder(transactionBorder);
        transactionPanel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);
        tabbedPane.addTab("Transactions", transactionPanel);

        // Notifications Tab
        javax.swing.JPanel notificationPanel = NotificationManager.getInstance().getNotificationPanel();
        tabbedPane.addTab("Notifications", notificationPanel);

        // Main split pane: left = tabbed pane, right = notifications sidebar (optional)
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setLeftComponent(tabbedPane);
        mainSplitPane.setDividerLocation(1200);
        mainSplitPane.setResizeWeight(0.85);
        
        // Create a smaller notification sidebar
        javax.swing.JPanel notificationSidebar = new javax.swing.JPanel(new java.awt.BorderLayout());
        notificationSidebar.setPreferredSize(new java.awt.Dimension(250, 0));
        notificationSidebar.setBorder(BorderFactory.createTitledBorder("Recent Notifications"));
        javax.swing.JPanel smallNotificationPanel = NotificationManager.getInstance().getNotificationPanel();
        smallNotificationPanel.setPreferredSize(new java.awt.Dimension(230, 0));
        notificationSidebar.add(smallNotificationPanel, java.awt.BorderLayout.CENTER);
        mainSplitPane.setRightComponent(notificationSidebar);

        add(mainSplitPane, BorderLayout.CENTER);

        // Status Bar
        JLabel statusLabel = new JLabel("Welcome, " + user.getFullName() + " | Role: " + user.getRole() + " (Admin)");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, BorderLayout.SOUTH);

        // Events
        createUserButton.addActionListener(e -> showCreateUserDialog());
        createUserItem.addActionListener(e -> showCreateUserDialog());
        refreshUsersItem.addActionListener(e -> loadUsers());
        refreshAccountsItem.addActionListener(e -> loadAccounts());
        refreshTransactionsItem.addActionListener(e -> loadTransactions());
        deactivateUserButton.addActionListener(e -> toggleUserStatus());
        exportPDFItem.addActionListener(e -> exportTransactionReportToPDF());
        exportCSVItem.addActionListener(e -> exportTransactionsToCSV());
        exportAccountsCSVItem.addActionListener(e -> exportAccountsToCSV());
        manageKYCItem.addActionListener(e -> showKYCManagementDialog());
        changeLanguageItem.addActionListener(e -> showLanguageDialog());
        notificationsItem.addActionListener(e -> showNotificationDialog());
        darkModeItem.addActionListener(e -> {
            ThemeManager.toggleTheme();
            javax.swing.SwingUtilities.updateComponentTreeUI(this);
        });
        systemHealthItem.addActionListener(e -> showSystemHealthDialog());
        auditLogItem.addActionListener(e -> showAuditLogDialog());
        backupItem.addActionListener(e -> backupDatabase());
        restoreItem.addActionListener(e -> restoreDatabase());
        changePasswordItem.addActionListener(e -> showChangePasswordDialog());
        logoutItem.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void loadUsers() {
        userTableModel.setRowCount(0);
        List<User> users = userDAO.findAll();
        for (User u : users) {
            userTableModel.addRow(new Object[]{
                u.getId(),
                u.getUsername(),
                u.getFullName(),
                u.getEmail(),
                u.getPhone(),
                u.getRole(),
                u.isActive() ? "Yes" : "No"
            });
        }
    }

    private void loadAccounts() {
        accountTableModel.setRowCount(0);
        List<Account> accounts = accountService.getAllAccounts();
        for (Account account : accounts) {
            accountTableModel.addRow(new Object[]{
                account.getAccountNumber(),
                account.getUserId(),
                account.getAccountType().getDescription(),
                String.format("%,.2f VND", account.getBalance()),
                String.format("%.2f%%", account.getInterestRate().multiply(BigDecimal.valueOf(100))),
                account.isActive() ? "Yes" : "No"
            });
        }
    }

    private void loadTransactions() {
        transactionTableModel.setRowCount(0);
        List<Transaction> transactions = transactionService.getAllTransactions();
        for (Transaction transaction : transactions) {
            transactionTableModel.addRow(new Object[]{
                transaction.getTransactionId(),
                transaction.getAccountId(),
                transaction.getTransactionType().getDescription(),
                String.format("%,.2f", transaction.getAmount()),
                String.format("%,.2f", transaction.getBalanceAfter()),
                transaction.getTransactionDate().toString(),
                transaction.getStatus()
            });
        }
    }

    private void showCreateUserDialog() {
        JDialog dialog = new JDialog(this, "Create User", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        Font dialogLabelFont = new java.awt.Font("Arial", java.awt.Font.PLAIN, 14);
        Font dialogFieldFont = new java.awt.Font("Arial", java.awt.Font.PLAIN, 14);
        
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JTextField usernameField = new JTextField();
        usernameField.setFont(dialogFieldFont);
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(dialogFieldFont);
        JTextField fullNameField = new JTextField();
        fullNameField.setFont(dialogFieldFont);
        JTextField emailField = new JTextField();
        emailField.setFont(dialogFieldFont);
        JTextField phoneField = new JTextField();
        phoneField.setFont(dialogFieldFont);
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"USER", "ADMIN"});
        roleCombo.setFont(dialogFieldFont);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(dialogLabelFont);
        panel.add(usernameLabel);
        panel.add(usernameField);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(dialogLabelFont);
        panel.add(passwordLabel);
        panel.add(passwordField);
        JLabel fullNameLabel = new JLabel("Full Name:");
        fullNameLabel.setFont(dialogLabelFont);
        panel.add(fullNameLabel);
        panel.add(fullNameField);
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(dialogLabelFont);
        panel.add(emailLabel);
        panel.add(emailField);
        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setFont(dialogLabelFont);
        panel.add(phoneLabel);
        panel.add(phoneField);
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(dialogLabelFont);
        panel.add(roleLabel);
        panel.add(roleCombo);

        JButton createButton = new JButton("Create");
        createButton.setFont(new Font("Arial", Font.PLAIN, 14));
        createButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        createButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String role = (String) roleCombo.getSelectedItem();

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authService.register(username, password, fullName, email, phone)) {
                // Update role if admin
                User newUser = userDAO.findByUsername(username);
                if (newUser != null && "ADMIN".equals(role)) {
                    newUser.setRole("ADMIN");
                    userDAO.update(newUser);
                }
                JOptionPane.showMessageDialog(dialog, "User created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to create user. Username may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel());
        panel.add(createButton);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void toggleUserStatus() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int userId = (Integer) userTableModel.getValueAt(selectedRow, 0);
        User selectedUser = userDAO.findById(userId);
        if (selectedUser != null) {
            selectedUser.setActive(!selectedUser.isActive());
            if (userDAO.update(selectedUser)) {
                JOptionPane.showMessageDialog(this, "User status updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update user status", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportTransactionReportToPDF() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF Report");
        fileChooser.setSelectedFile(new File("transaction_report.pdf"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                List<Transaction> transactions = transactionService.getAllTransactions();
                com.bank.util.PDFReportGenerator.generateTransactionReport(transactions, file.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "PDF report generated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error generating PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportTransactionsToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save CSV File");
        fileChooser.setSelectedFile(new File("transactions.csv"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try {
                List<Transaction> transactions = transactionService.getAllTransactions();
                com.bank.util.CSVExporter.exportTransactionsToCSV(transactions, file.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "CSV file exported successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error exporting CSV: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportAccountsToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save CSV File");
        fileChooser.setSelectedFile(new File("accounts.csv"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try {
                List<Account> accounts = accountService.getAllAccounts();
                com.bank.util.CSVExporter.exportAccountsToCSV(accounts, file.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "CSV file exported successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error exporting CSV: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "Change Password", true);
        dialog.setSize(450, 250);
        dialog.setLocationRelativeTo(this);

        Font dialogLabelFont = new Font("Arial", Font.PLAIN, 14);
        Font dialogFieldFont = new Font("Arial", Font.PLAIN, 14);
        Font dialogButtonFont = new Font("Arial", Font.PLAIN, 14);
        
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPasswordField oldPasswordField = new JPasswordField();
        oldPasswordField.setFont(dialogFieldFont);
        JPasswordField newPasswordField = new JPasswordField();
        newPasswordField.setFont(dialogFieldFont);
        JPasswordField confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(dialogFieldFont);

        JLabel oldPasswordLabel = new JLabel("Old Password:");
        oldPasswordLabel.setFont(dialogLabelFont);
        panel.add(oldPasswordLabel);
        panel.add(oldPasswordField);
        JLabel newPasswordLabel = new JLabel("New Password:");
        newPasswordLabel.setFont(dialogLabelFont);
        panel.add(newPasswordLabel);
        panel.add(newPasswordField);
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setFont(dialogLabelFont);
        panel.add(confirmPasswordLabel);
        panel.add(confirmPasswordField);

        JButton changeButton = new JButton("Change");
        changeButton.setFont(dialogButtonFont);
        changeButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        changeButton.addActionListener(e -> {
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog, "New passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authService.changePassword(user.getUsername(), oldPassword, newPassword)) {
                JOptionPane.showMessageDialog(dialog, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to change password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel());
        panel.add(changeButton);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showSystemHealthDialog() {
        SystemHealthDialog dialog = new SystemHealthDialog(this);
        dialog.setVisible(true);
    }

    private void showAuditLogDialog() {
        AuditLogDialog dialog = new AuditLogDialog(this);
        dialog.setVisible(true);
    }

    private void backupDatabase() {
        try {
            String backupPath = com.bank.util.DatabaseBackup.backup();
            JOptionPane.showMessageDialog(this,
                "Database backed up successfully!\nLocation: " + backupPath,
                "Backup Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error backing up database: " + e.getMessage(),
                "Backup Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void restoreDatabase() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to restore the database?\nThis will overwrite the current database.",
            "Confirm Restore", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        JFileChooser fileChooser = new JFileChooser("backups");
        fileChooser.setDialogTitle("Select Backup File to Restore");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Database Files", "db"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File backupFile = fileChooser.getSelectedFile();
            try {
                com.bank.util.DatabaseBackup.restore(backupFile.getAbsolutePath());
                JOptionPane.showMessageDialog(this,
                    "Database restored successfully!\nPlease restart the application for changes to take effect.",
                    "Restore Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error restoring database: " + e.getMessage(),
                    "Restore Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showNotificationDialog() {
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Notifications", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        
        javax.swing.JPanel mainPanel = new javax.swing.JPanel(new java.awt.BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Notification panel
        javax.swing.JPanel notificationPanel = NotificationManager.getInstance().getNotificationPanel();
        mainPanel.add(notificationPanel, java.awt.BorderLayout.CENTER);
        
        // Button panel
        javax.swing.JPanel buttonPanel = new javax.swing.JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        javax.swing.JButton markAllReadButton = new javax.swing.JButton("Mark All as Read");
        markAllReadButton.addActionListener(e -> {
            NotificationManager.getInstance().markAllAsRead();
        });
        javax.swing.JButton closeButton = new javax.swing.JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(markAllReadButton);
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, java.awt.BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void showKYCManagementDialog() {
        JDialog dialog = new JDialog(this, "KYC Management", false);
        dialog.setSize(1200, 700);
        dialog.setLocationRelativeTo(this);

        Font tableFont = new Font("Arial", Font.PLAIN, 14);
        Font buttonFont = new Font("Arial", Font.PLAIN, 14);
        
        DefaultTableModel kycTableModel = new DefaultTableModel(
            new String[]{"ID", "User ID", "Username", "Document Type", "Document Number", "Status", "Uploaded At", "Verified At", "Verified By"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable kycTable = new JTable(kycTableModel);
        kycTable.setFont(tableFont);
        kycTable.setRowHeight(30);
        kycTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        kycTable.getTableHeader().setPreferredSize(new java.awt.Dimension(kycTable.getTableHeader().getWidth(), 35));
        kycTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "VERIFIED", "REJECTED"});
        statusFilter.setFont(buttonFont);
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(buttonFont);
        refreshButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        filterPanel.add(new JLabel("Filter by Status:"));
        filterPanel.add(statusFilter);
        filterPanel.add(refreshButton);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton viewDocumentButton = new JButton("View Document");
        viewDocumentButton.setFont(buttonFont);
        JButton verifyButton = new JButton("Verify");
        verifyButton.setFont(buttonFont);
        JButton rejectButton = new JButton("Reject");
        rejectButton.setFont(buttonFont);
        JButton viewDetailsButton = new JButton("View Details");
        viewDetailsButton.setFont(buttonFont);
        
        java.awt.Insets buttonInsets = new java.awt.Insets(8, 15, 8, 15);
        viewDocumentButton.setMargin(buttonInsets);
        verifyButton.setMargin(buttonInsets);
        rejectButton.setMargin(buttonInsets);
        viewDetailsButton.setMargin(buttonInsets);
        
        buttonPanel.add(viewDocumentButton);
        buttonPanel.add(verifyButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(viewDetailsButton);

        mainPanel.add(filterPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(kycTable), BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Load KYC data
        java.util.function.Supplier<java.util.List<com.bank.model.KYCVerification>> loadKYCs = () -> {
            String selectedStatus = (String) statusFilter.getSelectedItem();
            if ("ALL".equals(selectedStatus)) {
                return kycService.getAllVerifications();
            } else {
                return kycService.getAllVerifications().stream()
                    .filter(k -> selectedStatus.equals(k.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
            }
        };

        java.util.function.Consumer<Void> refreshTable = (v) -> {
            kycTableModel.setRowCount(0);
            java.util.List<com.bank.model.KYCVerification> kycs = loadKYCs.get();
            for (com.bank.model.KYCVerification kyc : kycs) {
                com.bank.model.User kycUser = userDAO.findById(kyc.getUserId());
                String username = kycUser != null ? kycUser.getUsername() : "N/A";
                kycTableModel.addRow(new Object[]{
                    kyc.getId(),
                    kyc.getUserId(),
                    username,
                    kyc.getDocumentType(),
                    kyc.getDocumentNumber(),
                    kyc.getStatus(),
                    kyc.getUploadedAt() != null ? kyc.getUploadedAt().toString() : "N/A",
                    kyc.getVerifiedAt() != null ? kyc.getVerifiedAt().toString() : "N/A",
                    kyc.getVerifiedBy() != null ? kyc.getVerifiedBy() : "N/A"
                });
            }
        };

        refreshTable.accept(null);

        refreshButton.addActionListener(e -> refreshTable.accept(null));
        statusFilter.addActionListener(e -> refreshTable.accept(null));

        viewDocumentButton.addActionListener(e -> {
            int selectedRow = kycTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, "Please select a KYC record", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int kycId = (Integer) kycTableModel.getValueAt(selectedRow, 0);
            try {
                byte[] documentData = kycService.downloadDocument(kycId);
                if (documentData == null) {
                    JOptionPane.showMessageDialog(dialog, "Document not found or cannot be decrypted", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Save to temp file and open
                File tempFile = File.createTempFile("kyc_document_", ".pdf");
                java.nio.file.Files.write(tempFile.toPath(), documentData);
                
                // Try to open file
                if (java.awt.Desktop.isDesktopSupported()) {
                    java.awt.Desktop.getDesktop().open(tempFile);
                } else {
                    JOptionPane.showMessageDialog(dialog, 
                        "Document downloaded to: " + tempFile.getAbsolutePath(), 
                        "Document Location", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error viewing document: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        verifyButton.addActionListener(e -> {
            int selectedRow = kycTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, "Please select a KYC record", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int kycId = (Integer) kycTableModel.getValueAt(selectedRow, 0);
            String notes = JOptionPane.showInputDialog(dialog, "Enter verification notes (optional):", "Verify KYC", JOptionPane.QUESTION_MESSAGE);
            if (notes == null) {
                return; // User cancelled
            }
            if (kycService.verifyDocument(kycId, user.getUsername(), "VERIFIED", notes != null ? notes : "")) {
                JOptionPane.showMessageDialog(dialog, "KYC verified successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable.accept(null);
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to verify KYC", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        rejectButton.addActionListener(e -> {
            int selectedRow = kycTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, "Please select a KYC record", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int kycId = (Integer) kycTableModel.getValueAt(selectedRow, 0);
            String notes = JOptionPane.showInputDialog(dialog, "Enter rejection reason (required):", "Reject KYC", JOptionPane.QUESTION_MESSAGE);
            if (notes == null || notes.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Rejection reason is required", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (kycService.verifyDocument(kycId, user.getUsername(), "REJECTED", notes)) {
                JOptionPane.showMessageDialog(dialog, "KYC rejected", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable.accept(null);
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to reject KYC", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        viewDetailsButton.addActionListener(e -> {
            int selectedRow = kycTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog, "Please select a KYC record", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int kycId = (Integer) kycTableModel.getValueAt(selectedRow, 0);
            com.bank.model.KYCVerification kyc = kycService.getAllVerifications().stream()
                .filter(k -> k.getId() == kycId)
                .findFirst()
                .orElse(null);
            
            if (kyc == null) {
                JOptionPane.showMessageDialog(dialog, "KYC record not found", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            showKYCDetailsDialog(kyc);
        });

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void showKYCDetailsDialog(com.bank.model.KYCVerification kyc) {
        JDialog dialog = new JDialog(this, "KYC Details", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        Font dialogLabelFont = new Font("Arial", Font.PLAIN, 14);
        Font dialogValueFont = new Font("Arial", Font.BOLD, 14);
        
        JPanel panel = new JPanel(new GridLayout(10, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        com.bank.model.User kycUser = userDAO.findById(kyc.getUserId());
        
        panel.add(new JLabel("KYC ID:"));
        panel.add(new JLabel(String.valueOf(kyc.getId())));
        
        panel.add(new JLabel("User ID:"));
        panel.add(new JLabel(String.valueOf(kyc.getUserId())));
        
        panel.add(new JLabel("Username:"));
        panel.add(new JLabel(kycUser != null ? kycUser.getUsername() : "N/A"));
        
        panel.add(new JLabel("Full Name:"));
        panel.add(new JLabel(kycUser != null ? kycUser.getFullName() : "N/A"));
        
        panel.add(new JLabel("Document Type:"));
        panel.add(new JLabel(kyc.getDocumentType()));
        
        panel.add(new JLabel("Document Number:"));
        panel.add(new JLabel(kyc.getDocumentNumber()));
        
        panel.add(new JLabel("Status:"));
        JLabel statusLabel = new JLabel(kyc.getStatus());
        statusLabel.setFont(dialogValueFont);
        if ("VERIFIED".equals(kyc.getStatus())) {
            statusLabel.setForeground(java.awt.Color.GREEN);
        } else if ("REJECTED".equals(kyc.getStatus())) {
            statusLabel.setForeground(java.awt.Color.RED);
        } else {
            statusLabel.setForeground(java.awt.Color.ORANGE);
        }
        panel.add(statusLabel);
        
        panel.add(new JLabel("Uploaded At:"));
        panel.add(new JLabel(kyc.getUploadedAt() != null ? kyc.getUploadedAt().toString() : "N/A"));
        
        panel.add(new JLabel("Verified At:"));
        panel.add(new JLabel(kyc.getVerifiedAt() != null ? kyc.getVerifiedAt().toString() : "N/A"));
        
        panel.add(new JLabel("Verified By:"));
        panel.add(new JLabel(kyc.getVerifiedBy() != null ? kyc.getVerifiedBy() : "N/A"));
        
        panel.add(new JLabel("Notes:"));
        JTextArea notesArea = new JTextArea(kyc.getNotes() != null ? kyc.getNotes() : "N/A");
        notesArea.setEditable(false);
        notesArea.setFont(dialogLabelFont);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(notesArea));

        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.PLAIN, 14));
        closeButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        closeButton.addActionListener(e -> dialog.dispose());

        panel.add(new JLabel());
        panel.add(closeButton);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showLanguageDialog() {
        com.bank.util.I18nManager i18n = com.bank.util.I18nManager.getInstance();
        
        JDialog dialog = new JDialog(this, i18n.getString("language.change"), true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);

        Font dialogLabelFont = new Font("Arial", Font.PLAIN, 14);
        Font dialogButtonFont = new Font("Arial", Font.PLAIN, 14);
        
        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        String currentLang = i18n.getCurrentLanguage();
        
        JLabel label = new JLabel(i18n.getString("language.select"));
        label.setFont(dialogLabelFont);
        panel.add(label);
        
        JComboBox<String> languageCombo = new JComboBox<>(new String[]{
            i18n.getString("language.vi"), 
            i18n.getString("language.en")
        });
        languageCombo.setFont(dialogLabelFont);
        languageCombo.setSelectedIndex("vi".equals(currentLang) ? 0 : 1);
        panel.add(languageCombo);

        JButton applyButton = new JButton(i18n.getString("apply"));
        applyButton.setFont(dialogButtonFont);
        applyButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        applyButton.addActionListener(e -> {
            String selectedLang = languageCombo.getSelectedIndex() == 0 ? "vi" : "en";
            if (!selectedLang.equals(currentLang)) {
                i18n.setLanguage(selectedLang);
                dialog.dispose();
                JOptionPane.showMessageDialog(this, 
                    i18n.getString("language.changeSuccess"), 
                    i18n.getString("success"), 
                    JOptionPane.INFORMATION_MESSAGE);
                // Reload frame with new language
                this.dispose();
                new AdminDashboardFrame(user).setVisible(true);
            } else {
                dialog.dispose();
            }
        });

        panel.add(applyButton);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}


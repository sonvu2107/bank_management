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
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;

public class UserDashboardFrame extends JFrame {
    private final User user;
    private JTable accountTable;
    private JTable transactionTable;
    private DefaultTableModel accountTableModel;
    private DefaultTableModel transactionTableModel;
    private JComboBox<Account> accountComboBox;
    private final com.bank.service.AccountService accountService;
    private final com.bank.service.TransactionService transactionService;
    private final com.bank.service.AuthenticationService authService;
    private final com.bank.service.KYCService kycService;

    public UserDashboardFrame(User user) {
        this.user = user;
        this.accountService = new com.bank.service.AccountService();
        this.transactionService = new com.bank.service.TransactionService();
        this.authService = new com.bank.service.AuthenticationService();
        this.kycService = new com.bank.service.KYCService();
        initializeComponents();
        setupLayout();
        loadAccounts();
    }

    private void initializeComponents() {
        setTitle("Bank Management System - User Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);

        Font tableFont = new Font("Arial", Font.PLAIN, 14);
        
        accountTableModel = new DefaultTableModel(new String[]{"Account Number", "Account Type", "Balance", "Interest Rate"}, 0) {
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

        transactionTableModel = new DefaultTableModel(new String[]{"Date", "Type", "Amount", "Balance After", "Status"}, 0) {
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

        accountComboBox = new JComboBox<>();
        accountComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // i18n Manager
        com.bank.util.I18nManager i18n = com.bank.util.I18nManager.getInstance();

        // Menu Bar
        Font menuFont = new Font("Arial", Font.PLAIN, 14);
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBorderPainted(false);
        JMenu accountMenu = new JMenu(i18n.getString("menu.account"));
        accountMenu.setFont(menuFont);
        accountMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem createAccountItem = new JMenuItem(i18n.getString("account.create"));
        createAccountItem.setFont(menuFont);
        JMenuItem refreshItem = new JMenuItem(i18n.getString("refresh"));
        refreshItem.setFont(menuFont);
        accountMenu.add(createAccountItem);
        accountMenu.add(refreshItem);
        menuBar.add(accountMenu);

        JMenu transactionMenu = new JMenu(i18n.getString("menu.transaction"));
        transactionMenu.setFont(menuFont);
        transactionMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem depositItem = new JMenuItem(i18n.getString("account.deposit"));
        depositItem.setFont(menuFont);
        JMenuItem withdrawItem = new JMenuItem(i18n.getString("account.withdraw"));
        withdrawItem.setFont(menuFont);
        JMenuItem transferItem = new JMenuItem(i18n.getString("account.transfer"));
        transferItem.setFont(menuFont);
        transactionMenu.add(depositItem);
        transactionMenu.add(withdrawItem);
        transactionMenu.add(transferItem);
        menuBar.add(transactionMenu);

        JMenu reportMenu = new JMenu(i18n.getString("menu.report"));
        reportMenu.setFont(menuFont);
        reportMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem exportPDFItem = new JMenuItem(i18n.getString("report.exportStatement"));
        exportPDFItem.setFont(menuFont);
        JMenuItem financialChartsItem = new JMenuItem(i18n.getString("report.financialCharts"));
        financialChartsItem.setFont(menuFont);
        reportMenu.add(exportPDFItem);
        reportMenu.add(financialChartsItem);
        menuBar.add(reportMenu);

        JMenu kycMenu = new JMenu(i18n.getString("menu.kyc"));
        kycMenu.setFont(menuFont);
        kycMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem uploadKYCItem = new JMenuItem(i18n.getString("kyc.upload"));
        uploadKYCItem.setFont(menuFont);
        JMenuItem viewKYCStatusItem = new JMenuItem(i18n.getString("kyc.viewStatus"));
        viewKYCStatusItem.setFont(menuFont);
        kycMenu.add(uploadKYCItem);
        kycMenu.add(viewKYCStatusItem);
        menuBar.add(kycMenu);

        JMenu languageMenu = new JMenu(i18n.getString("menu.language"));
        languageMenu.setFont(menuFont);
        languageMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem changeLanguageItem = new JMenuItem(i18n.getString("language.change"));
        changeLanguageItem.setFont(menuFont);
        languageMenu.add(changeLanguageItem);
        menuBar.add(languageMenu);

        JMenu userMenu = new JMenu(i18n.getString("menu.user"));
        userMenu.setFont(menuFont);
        userMenu.setMargin(new java.awt.Insets(5, 8, 5, 8));
        JMenuItem notificationsItem = new JMenuItem(i18n.getString("notification.title"));
        notificationsItem.setFont(menuFont);
        JMenuItem darkModeItem = new JMenuItem(i18n.getString("theme.toggle"));
        darkModeItem.setFont(menuFont);
        JMenuItem changePasswordItem = new JMenuItem(i18n.getString("user.changePassword"));
        changePasswordItem.setFont(menuFont);
        JMenuItem logoutItem = new JMenuItem(i18n.getString("logout"));
        logoutItem.setFont(menuFont);
        userMenu.add(notificationsItem);
        userMenu.add(darkModeItem);
        userMenu.addSeparator();
        userMenu.add(changePasswordItem);
        userMenu.add(logoutItem);
        menuBar.add(userMenu);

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

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Account Panel
        Font labelFont = new Font("Arial", Font.PLAIN, 14);
        Font buttonFont = new Font("Arial", Font.PLAIN, 14);
        
        JPanel accountPanel = new JPanel(new BorderLayout());
        javax.swing.border.TitledBorder accountBorder = BorderFactory.createTitledBorder("My Accounts");
        accountBorder.setTitleFont(new Font("Arial", Font.BOLD, 15));
        accountPanel.setBorder(accountBorder);
        accountPanel.add(new JScrollPane(accountTable), BorderLayout.CENTER);
        
        JPanel accountButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton createAccountButton = new JButton("Create New Account");
        createAccountButton.setFont(buttonFont);
        createAccountButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        accountButtonPanel.add(createAccountButton);
        accountPanel.add(accountButtonPanel, BorderLayout.SOUTH);

        // Transaction Panel
        JPanel transactionPanel = new JPanel(new BorderLayout());
        javax.swing.border.TitledBorder transactionBorder = BorderFactory.createTitledBorder("Transaction History");
        transactionBorder.setTitleFont(new Font("Arial", Font.BOLD, 15));
        transactionPanel.setBorder(transactionBorder);

        JPanel transactionFilterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JLabel selectAccountLabel = new JLabel("Select Account:");
        selectAccountLabel.setFont(labelFont);
        transactionFilterPanel.add(selectAccountLabel);
        transactionFilterPanel.add(accountComboBox);
        JButton refreshTransactionButton = new JButton("Refresh Transactions");
        refreshTransactionButton.setFont(buttonFont);
        refreshTransactionButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        transactionFilterPanel.add(refreshTransactionButton);
        transactionPanel.add(transactionFilterPanel, BorderLayout.NORTH);
        transactionPanel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);

        // Transaction Buttons
        JPanel transactionButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton depositButton = new JButton("Deposit");
        depositButton.setFont(buttonFont);
        JButton withdrawButton = new JButton("Withdraw");
        withdrawButton.setFont(buttonFont);
        JButton transferButton = new JButton("Transfer");
        transferButton.setFont(buttonFont);
        JButton viewChartsButton = new JButton("View Financial Charts");
        viewChartsButton.setFont(buttonFont);
        
        // Set consistent margins for all buttons
        java.awt.Insets buttonInsets = new java.awt.Insets(8, 15, 8, 15);
        depositButton.setMargin(buttonInsets);
        withdrawButton.setMargin(buttonInsets);
        transferButton.setMargin(buttonInsets);
        viewChartsButton.setMargin(buttonInsets);
        
        transactionButtonPanel.add(depositButton);
        transactionButtonPanel.add(withdrawButton);
        transactionButtonPanel.add(transferButton);
        transactionButtonPanel.add(viewChartsButton);
        transactionPanel.add(transactionButtonPanel, BorderLayout.SOUTH);

        // Split Pane for Account and Transaction
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, accountPanel, transactionPanel);
        splitPane.setDividerLocation(250);
        splitPane.setResizeWeight(0.5);

        // Notification Panel
        javax.swing.JPanel notificationPanel = NotificationManager.getInstance().getNotificationPanel();
        notificationPanel.setPreferredSize(new java.awt.Dimension(300, 0));
        
        // Main split pane: left = main content, right = notifications
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, splitPane, notificationPanel);
        mainSplitPane.setDividerLocation(1100);
        mainSplitPane.setResizeWeight(0.8);

        mainPanel.add(mainSplitPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // Status Bar
        JLabel statusLabel = new JLabel("Welcome, " + user.getFullName() + " | Role: " + user.getRole());
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, BorderLayout.SOUTH);

        // Events
        createAccountButton.addActionListener(e -> showCreateAccountDialog());
        createAccountItem.addActionListener(e -> showCreateAccountDialog());
        refreshItem.addActionListener(e -> loadAccounts());
        depositButton.addActionListener(e -> showDepositDialog());
        depositItem.addActionListener(e -> showDepositDialog());
        withdrawButton.addActionListener(e -> showWithdrawDialog());
        withdrawItem.addActionListener(e -> showWithdrawDialog());
        transferButton.addActionListener(e -> showTransferDialog());
        transferItem.addActionListener(e -> showTransferDialog());
        refreshTransactionButton.addActionListener(e -> loadTransactions());
        accountComboBox.addActionListener(e -> loadTransactions());
        exportPDFItem.addActionListener(e -> exportToPDF());
        financialChartsItem.addActionListener(e -> showFinancialCharts());
        viewChartsButton.addActionListener(e -> showFinancialCharts());
        uploadKYCItem.addActionListener(e -> showUploadKYCDialog());
        viewKYCStatusItem.addActionListener(e -> showKYCStatusDialog());
        changeLanguageItem.addActionListener(e -> showLanguageDialog());
        notificationsItem.addActionListener(e -> showNotificationDialog());
        darkModeItem.addActionListener(e -> {
            ThemeManager.toggleTheme();
            javax.swing.SwingUtilities.updateComponentTreeUI(this);
        });
        changePasswordItem.addActionListener(e -> showChangePasswordDialog());
        logoutItem.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void loadAccounts() {
        accountTableModel.setRowCount(0);
        accountComboBox.removeAllItems();
        
        List<Account> accounts = accountService.getUserAccounts(user.getId());
        for (Account account : accounts) {
            accountTableModel.addRow(new Object[]{
                account.getAccountNumber(),
                account.getAccountType().getDescription(),
                String.format("%,.2f VND", account.getBalance()),
                String.format("%.2f%%", account.getInterestRate().multiply(BigDecimal.valueOf(100)))
            });
            accountComboBox.addItem(account);
        }
    }

    private void loadTransactions() {
        transactionTableModel.setRowCount(0);
        Account selectedAccount = (Account) accountComboBox.getSelectedItem();
        if (selectedAccount == null) {
            return;
        }

        List<Transaction> transactions = transactionService.getAccountTransactions(selectedAccount.getId());
        for (Transaction transaction : transactions) {
            String amountStr = transaction.getTransactionType().name().equals("DEPOSIT") || 
                              transaction.getTransactionType().name().equals("INTEREST") ?
                    "+" + String.format("%,.2f", transaction.getAmount()) :
                    "-" + String.format("%,.2f", transaction.getAmount());
            
            transactionTableModel.addRow(new Object[]{
                transaction.getTransactionDate().toString(),
                transaction.getTransactionType().getDescription(),
                amountStr,
                String.format("%,.2f", transaction.getBalanceAfter()),
                transaction.getStatus()
            });
        }
    }

    private void showCreateAccountDialog() {
        JDialog dialog = new JDialog(this, "Create Account", true);
        dialog.setSize(450, 250);
        dialog.setLocationRelativeTo(this);

        Font dialogLabelFont = new Font("Arial", Font.PLAIN, 14);
        Font dialogButtonFont = new Font("Arial", Font.PLAIN, 14);
        
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JComboBox<com.bank.model.AccountType> accountTypeCombo = new JComboBox<>(com.bank.model.AccountType.values());
        accountTypeCombo.setFont(dialogLabelFont);
        JLabel accountTypeLabel = new JLabel("Account Type:");
        accountTypeLabel.setFont(dialogLabelFont);
        panel.add(accountTypeLabel);
        panel.add(accountTypeCombo);

        JButton createButton = new JButton("Create");
        createButton.setFont(dialogButtonFont);
        createButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        createButton.addActionListener(e -> {
            com.bank.model.AccountType accountType = (com.bank.model.AccountType) accountTypeCombo.getSelectedItem();
            Account account = accountService.createAccount(user.getId(), accountType);
            if (account != null) {
                JOptionPane.showMessageDialog(dialog, "Account created successfully!\nAccount Number: " + account.getAccountNumber(), "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAccounts();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to create account", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel());
        panel.add(createButton);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showDepositDialog() {
        Account account = (Account) accountComboBox.getSelectedItem();
        if (account == null) {
            JOptionPane.showMessageDialog(this, "Please select an account", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String amountStr = JOptionPane.showInputDialog(this, "Enter amount to deposit:", "Deposit", JOptionPane.QUESTION_MESSAGE);
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountStr);
            String description = JOptionPane.showInputDialog(this, "Enter description (optional):", "Deposit", JOptionPane.QUESTION_MESSAGE);
            
            Transaction transaction = transactionService.deposit(account.getAccountNumber(), amount, description != null ? description : "Deposit");
            if (transaction != null && "SUCCESS".equals(transaction.getStatus())) {
                JOptionPane.showMessageDialog(this, "Deposit successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAccounts();
                loadTransactions();
            } else {
                JOptionPane.showMessageDialog(this, "Deposit failed", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid amount", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showWithdrawDialog() {
        Account account = (Account) accountComboBox.getSelectedItem();
        if (account == null) {
            JOptionPane.showMessageDialog(this, "Please select an account", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String amountStr = JOptionPane.showInputDialog(this, "Enter amount to withdraw:", "Withdraw", JOptionPane.QUESTION_MESSAGE);
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountStr);
            String description = JOptionPane.showInputDialog(this, "Enter description (optional):", "Withdraw", JOptionPane.QUESTION_MESSAGE);
            
            Transaction transaction = transactionService.withdraw(account.getAccountNumber(), amount, description != null ? description : "Withdraw");
            if (transaction != null && "SUCCESS".equals(transaction.getStatus())) {
                JOptionPane.showMessageDialog(this, "Withdrawal successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAccounts();
                loadTransactions();
            } else {
                JOptionPane.showMessageDialog(this, "Withdrawal failed. Insufficient balance.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid amount", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showTransferDialog() {
        Account fromAccount = (Account) accountComboBox.getSelectedItem();
        if (fromAccount == null) {
            JOptionPane.showMessageDialog(this, "Please select an account", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String toAccountNumber = JOptionPane.showInputDialog(this, "Enter destination account number:", "Transfer", JOptionPane.QUESTION_MESSAGE);
        if (toAccountNumber == null || toAccountNumber.trim().isEmpty()) {
            return;
        }

        String amountStr = JOptionPane.showInputDialog(this, "Enter amount to transfer:", "Transfer", JOptionPane.QUESTION_MESSAGE);
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountStr);
            String description = JOptionPane.showInputDialog(this, "Enter description (optional):", "Transfer", JOptionPane.QUESTION_MESSAGE);
            
            Transaction transaction = transactionService.transfer(fromAccount.getAccountNumber(), toAccountNumber, amount, description != null ? description : "Transfer");
            if (transaction != null && "SUCCESS".equals(transaction.getStatus())) {
                JOptionPane.showMessageDialog(this, "Transfer successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAccounts();
                loadTransactions();
            } else {
                JOptionPane.showMessageDialog(this, "Transfer failed. Check account number and balance.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid amount", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportToPDF() {
        Account account = (Account) accountComboBox.getSelectedItem();
        if (account == null) {
            JOptionPane.showMessageDialog(this, "Please select an account", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF Report");
        fileChooser.setSelectedFile(new File("account_statement_" + account.getAccountNumber() + ".pdf"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                List<Transaction> transactions = transactionService.getAccountTransactions(account.getId());
                com.bank.util.PDFReportGenerator.generateAccountStatement(account, user, transactions, file.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "PDF report generated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error generating PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    private void showFinancialCharts() {
        javax.swing.JFrame chartsFrame = new javax.swing.JFrame("Financial Charts Dashboard");
        chartsFrame.setSize(1400, 900);
        chartsFrame.setLocationRelativeTo(this);
        chartsFrame.setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        
        ChartDashboardPanel chartsPanel = new ChartDashboardPanel(user.getId());
        chartsFrame.add(chartsPanel);
        
        chartsFrame.setVisible(true);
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

    private void showUploadKYCDialog() {
        JDialog dialog = new JDialog(this, "Upload KYC Document", true);
        dialog.setSize(550, 350);
        dialog.setLocationRelativeTo(this);

        Font dialogLabelFont = new Font("Arial", Font.PLAIN, 14);
        Font dialogFieldFont = new Font("Arial", Font.PLAIN, 14);
        Font dialogButtonFont = new Font("Arial", Font.PLAIN, 14);
        
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JComboBox<String> documentTypeCombo = new JComboBox<>(new String[]{"CMND", "CCCD", "PASSPORT"});
        documentTypeCombo.setFont(dialogFieldFont);
        JTextField documentNumberField = new JTextField();
        documentNumberField.setFont(dialogFieldFont);
        JLabel fileLabel = new JLabel("No file selected");
        fileLabel.setFont(dialogLabelFont);
        fileLabel.setForeground(java.awt.Color.GRAY);
        JButton browseButton = new JButton("Browse...");
        browseButton.setFont(dialogButtonFont);
        
        final File[] selectedFile = new File[1];

        browseButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select KYC Document");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image Files", "jpg", "jpeg", "png", "pdf"));
            if (fileChooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                selectedFile[0] = fileChooser.getSelectedFile();
                fileLabel.setText(selectedFile[0].getName());
                fileLabel.setForeground(java.awt.Color.BLACK);
            }
        });

        JLabel documentTypeLabel = new JLabel("Document Type:");
        documentTypeLabel.setFont(dialogLabelFont);
        panel.add(documentTypeLabel);
        panel.add(documentTypeCombo);
        
        JLabel documentNumberLabel = new JLabel("Document Number:");
        documentNumberLabel.setFont(dialogLabelFont);
        panel.add(documentNumberLabel);
        panel.add(documentNumberField);
        
        JLabel fileSelectLabel = new JLabel("Select File:");
        fileSelectLabel.setFont(dialogLabelFont);
        panel.add(fileSelectLabel);
        panel.add(browseButton);
        
        panel.add(new JLabel("Selected File:"));
        panel.add(fileLabel);

        JButton uploadButton = new JButton("Upload");
        uploadButton.setFont(dialogButtonFont);
        uploadButton.setMargin(new java.awt.Insets(8, 15, 8, 15));
        uploadButton.addActionListener(e -> {
            String documentType = (String) documentTypeCombo.getSelectedItem();
            String documentNumber = documentNumberField.getText().trim();
            
            if (documentNumber.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter document number", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (selectedFile[0] == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a file", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                com.bank.model.KYCVerification kyc = kycService.uploadDocument(
                    user.getId(), documentType, documentNumber, selectedFile[0]);
                if (kyc != null) {
                    JOptionPane.showMessageDialog(dialog, 
                        "KYC document uploaded successfully!\nStatus: " + kyc.getStatus() + 
                        "\nPlease wait for admin verification.", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to upload KYC document", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error uploading file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel());
        panel.add(uploadButton);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showKYCStatusDialog() {
        com.bank.model.KYCVerification kyc = kycService.getKYCByUserId(user.getId());
        
        JDialog dialog = new JDialog(this, "KYC Status", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        Font dialogLabelFont = new Font("Arial", Font.PLAIN, 14);
        Font dialogValueFont = new Font("Arial", Font.BOLD, 14);
        
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        if (kyc == null) {
            JLabel noKYCLabel = new JLabel("No KYC document uploaded yet.");
            noKYCLabel.setFont(dialogLabelFont);
            noKYCLabel.setForeground(java.awt.Color.RED);
            panel.add(noKYCLabel);
            panel.add(new JLabel());
        } else {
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
        }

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
                new UserDashboardFrame(user).setVisible(true);
            } else {
                dialog.dispose();
            }
        });

        panel.add(applyButton);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}


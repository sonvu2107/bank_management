package com.bank.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.DecimalFormat;
import java.text.NumberFormat;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

import com.bank.util.SystemHealthService;

/**
 * System Health Dashboard Dialog
 */
public class SystemHealthDialog extends JDialog {
    private final SystemHealthService healthService;
    private JLabel totalAccountsLabel;
    private JLabel activeAccountsLabel;
    private JLabel totalBalanceLabel;
    private JLabel totalTransactionsLabel;
    private JLabel pendingTransactionsLabel;
    private JLabel transactionsPerMinuteLabel;
    private JLabel totalUsersLabel;
    private JLabel cacheSizeLabel;
    private JLabel systemStatusLabel;
    private JTextArea warningsArea;
    private JButton refreshButton;
    private JButton closeButton;
    private Timer refreshTimer;
    private final NumberFormat currencyFormatter = new DecimalFormat("#,###");
    private final NumberFormat numberFormatter = new DecimalFormat("#,###");
    
    public SystemHealthDialog(JFrame parent) {
        super(parent, "System Health Dashboard", true);
        this.healthService = new SystemHealthService();
        initializeComponents();
        setupLayout();
        refreshData();
        startAutoRefresh();
    }
    
    private void initializeComponents() {
        setSize(800, 600);
        setLocationRelativeTo(getParent());
        
        Font titleFont = new Font("Arial", Font.BOLD, 16);
        Font labelFont = new Font("Arial", Font.PLAIN, 14);
        Font statusFont = new Font("Arial", Font.BOLD, 20);
        
        // Status labels
        totalAccountsLabel = new JLabel("Total Accounts: 0");
        totalAccountsLabel.setFont(labelFont);
        
        activeAccountsLabel = new JLabel("Active Accounts: 0");
        activeAccountsLabel.setFont(labelFont);
        
        totalBalanceLabel = new JLabel("Total Balance: 0 VND");
        totalBalanceLabel.setFont(labelFont);
        
        totalTransactionsLabel = new JLabel("Total Transactions: 0");
        totalTransactionsLabel.setFont(labelFont);
        
        pendingTransactionsLabel = new JLabel("Pending Transactions: 0");
        pendingTransactionsLabel.setFont(labelFont);
        
        transactionsPerMinuteLabel = new JLabel("Transactions/Minute: 0.0");
        transactionsPerMinuteLabel.setFont(labelFont);
        
        totalUsersLabel = new JLabel("Total Users: 0");
        totalUsersLabel.setFont(labelFont);
        
        cacheSizeLabel = new JLabel("Cache Size: 0");
        cacheSizeLabel.setFont(labelFont);
        
        systemStatusLabel = new JLabel("HEALTHY");
        systemStatusLabel.setFont(statusFont);
        systemStatusLabel.setForeground(Color.GREEN);
        
        warningsArea = new JTextArea(5, 40);
        warningsArea.setEditable(false);
        warningsArea.setBorder(BorderFactory.createTitledBorder("Warnings"));
        warningsArea.setFont(new Font("Arial", Font.PLAIN, 12));
        
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshData());
        
        closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
    }
    
    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Statistics panel
        JPanel statsPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("System Statistics"));
        
        statsPanel.add(new JLabel("Total Accounts:"));
        statsPanel.add(totalAccountsLabel);
        statsPanel.add(new JLabel("Active Accounts:"));
        statsPanel.add(activeAccountsLabel);
        statsPanel.add(new JLabel("Total Balance:"));
        statsPanel.add(totalBalanceLabel);
        statsPanel.add(new JLabel("Total Transactions:"));
        statsPanel.add(totalTransactionsLabel);
        statsPanel.add(new JLabel("Pending Transactions:"));
        statsPanel.add(pendingTransactionsLabel);
        
        // Performance panel
        JPanel perfPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        perfPanel.setBorder(BorderFactory.createTitledBorder("Performance"));
        
        perfPanel.add(new JLabel("Transactions/Minute:"));
        perfPanel.add(transactionsPerMinuteLabel);
        perfPanel.add(new JLabel("Total Users:"));
        perfPanel.add(totalUsersLabel);
        perfPanel.add(new JLabel("Cache Size:"));
        perfPanel.add(cacheSizeLabel);
        
        // Status panel
        JPanel statusPanel = new JPanel(new BorderLayout(10, 10));
        statusPanel.setBorder(BorderFactory.createTitledBorder("System Status"));
        statusPanel.add(systemStatusLabel, BorderLayout.CENTER);
        
        // Warnings panel
        JPanel warningsPanel = new JPanel(new BorderLayout());
        warningsPanel.add(new JScrollPane(warningsArea), BorderLayout.CENTER);
        
        // Combine panels
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.add(statsPanel);
        centerPanel.add(perfPanel);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(statusPanel, BorderLayout.NORTH);
        mainPanel.add(warningsPanel, BorderLayout.SOUTH);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new java.awt.FlowLayout());
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void refreshData() {
        SystemHealthService.SystemHealthStatus status = healthService.getSystemHealth();
        
        totalAccountsLabel.setText("Total Accounts: " + numberFormatter.format(status.getTotalAccounts()));
        activeAccountsLabel.setText("Active Accounts: " + numberFormatter.format(status.getActiveAccounts()));
        totalBalanceLabel.setText("Total Balance: " + currencyFormatter.format(status.getTotalBalance()) + " VND");
        totalTransactionsLabel.setText("Total Transactions: " + numberFormatter.format(status.getTotalTransactions()));
        pendingTransactionsLabel.setText("Pending Transactions: " + numberFormatter.format(status.getPendingTransactionsCount()));
        transactionsPerMinuteLabel.setText(String.format("Transactions/Minute: %.2f", status.getTransactionsPerMinute()));
        totalUsersLabel.setText("Total Users: " + numberFormatter.format(status.getTotalUsers()));
        cacheSizeLabel.setText("Cache Size: " + numberFormatter.format(status.getCacheSize()));
        
        // Update system status
        String statusText = status.getSystemStatus();
        systemStatusLabel.setText(statusText);
        if ("HEALTHY".equals(statusText)) {
            systemStatusLabel.setForeground(Color.GREEN);
        } else if ("WARNING".equals(statusText)) {
            systemStatusLabel.setForeground(Color.ORANGE);
        } else {
            systemStatusLabel.setForeground(Color.RED);
        }
        
        // Update warnings
        if (status.hasWarnings()) {
            warningsArea.setText(String.join("\n", status.getWarnings()));
            warningsArea.setForeground(Color.RED);
        } else {
            warningsArea.setText("No warnings");
            warningsArea.setForeground(Color.GREEN);
        }
    }
    
    private void startAutoRefresh() {
        refreshTimer = new Timer(30000, e -> refreshData()); // Refresh every 30 seconds
        refreshTimer.start();
    }
    
    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.dispose();
    }
}


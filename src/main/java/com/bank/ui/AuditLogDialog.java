package com.bank.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.bank.dao.AuditLogDAO;
import com.bank.model.AuditLog;

/**
 * Audit Log Viewer Dialog
 */
public class AuditLogDialog extends JDialog {
    private final AuditLogDAO auditLogDAO;
    private JTable auditLogTable;
    private DefaultTableModel tableModel;
    private JTextField usernameFilterField;
    private JTextField actionFilterField;
    private JButton filterButton;
    private JButton refreshButton;
    private JButton exportButton;
    private JButton closeButton;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public AuditLogDialog(JFrame parent) {
        super(parent, "Audit Log Viewer", true);
        this.auditLogDAO = new AuditLogDAO();
        initializeComponents();
        setupLayout();
        loadAuditLogs();
    }
    
    private void initializeComponents() {
        setSize(1200, 700);
        setLocationRelativeTo(getParent());
        
        Font tableFont = new Font("Arial", Font.PLAIN, 12);
        
        tableModel = new DefaultTableModel(new String[]{
            "ID", "Timestamp", "Action", "Table", "Record ID", "Username", 
            "Role", "Description", "IP Address"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        auditLogTable = new JTable(tableModel);
        auditLogTable.setFont(tableFont);
        auditLogTable.setRowHeight(25);
        auditLogTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        auditLogTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        // Filter components
        usernameFilterField = new JTextField(15);
        usernameFilterField.setToolTipText("Filter by username");
        
        actionFilterField = new JTextField(15);
        actionFilterField.setToolTipText("Filter by action (CREATE, UPDATE, DELETE, etc.)");
        
        filterButton = new JButton("Filter");
        filterButton.addActionListener(e -> filterLogs());
        
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadAuditLogs());
        
        exportButton = new JButton("Export CSV");
        exportButton.addActionListener(e -> exportToCSV());
        
        closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
    }
    
    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Filter panel
        JPanel filterPanel = new JPanel(new java.awt.FlowLayout());
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filters"));
        filterPanel.add(new JLabel("Username:"));
        filterPanel.add(usernameFilterField);
        filterPanel.add(new JLabel("Action:"));
        filterPanel.add(actionFilterField);
        filterPanel.add(filterButton);
        filterPanel.add(refreshButton);
        
        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Audit Logs"));
        tablePanel.add(new JScrollPane(auditLogTable), BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new java.awt.FlowLayout());
        buttonPanel.add(exportButton);
        buttonPanel.add(closeButton);
        
        mainPanel.add(filterPanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadAuditLogs() {
        loadAuditLogs(null, null);
    }
    
    private void loadAuditLogs(String usernameFilter, String actionFilter) {
        tableModel.setRowCount(0);
        
        List<AuditLog> logs;
        if (usernameFilter != null && !usernameFilter.trim().isEmpty()) {
            logs = auditLogDAO.findByUsername(usernameFilter.trim());
        } else if (actionFilter != null && !actionFilter.trim().isEmpty()) {
            logs = auditLogDAO.findByAction(actionFilter.trim().toUpperCase());
        } else {
            logs = auditLogDAO.findAll();
        }
        
        for (AuditLog log : logs) {
            Object[] row = {
                log.getId(),
                log.getTimestamp() != null ? log.getTimestamp().format(formatter) : "",
                log.getAction(),
                log.getTableName(),
                log.getRecordId(),
                log.getUsername(),
                log.getUserRole(),
                log.getDescription() != null ? log.getDescription() : "",
                log.getIpAddress() != null ? log.getIpAddress() : ""
            };
            tableModel.addRow(row);
        }
    }
    
    private void filterLogs() {
        String usernameFilter = usernameFilterField.getText().trim();
        String actionFilter = actionFilterField.getText().trim();
        
        if (!usernameFilter.isEmpty() && !actionFilter.isEmpty()) {
            // Filter by both
            loadAuditLogs();
            // Filter table
            filterTable(usernameFilter, actionFilter);
        } else if (!usernameFilter.isEmpty()) {
            loadAuditLogs(usernameFilter, null);
        } else if (!actionFilter.isEmpty()) {
            loadAuditLogs(null, actionFilter);
        } else {
            loadAuditLogs();
        }
    }
    
    private void filterTable(String usernameFilter, String actionFilter) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String username = (String) tableModel.getValueAt(i, 5);
            String action = (String) tableModel.getValueAt(i, 2);
            
            boolean match = true;
            if (!usernameFilter.isEmpty() && !username.toLowerCase().contains(usernameFilter.toLowerCase())) {
                match = false;
            }
            if (!actionFilter.isEmpty() && !action.equalsIgnoreCase(actionFilter)) {
                match = false;
            }
            
            // Hide row if doesn't match
            if (!match) {
                ((javax.swing.table.DefaultTableModel) auditLogTable.getModel()).removeRow(i);
                i--;
            }
        }
    }
    
    private void exportToCSV() {
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Export Audit Logs to CSV");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        
        if (fileChooser.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".csv")) {
                file = new java.io.File(file.getAbsolutePath() + ".csv");
            }
            
            try {
                exportTableToCSV(file);
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "Audit logs exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Error exporting to CSV: " + e.getMessage(),
                    "Export Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportTableToCSV(java.io.File file) throws java.io.IOException {
        try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
            // Write header
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                writer.append(tableModel.getColumnName(i));
                if (i < tableModel.getColumnCount() - 1) {
                    writer.append(",");
                }
            }
            writer.append("\n");
            
            // Write data
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    Object value = tableModel.getValueAt(i, j);
                    writer.append(value != null ? value.toString() : "");
                    if (j < tableModel.getColumnCount() - 1) {
                        writer.append(",");
                    }
                }
                writer.append("\n");
            }
        }
    }
}


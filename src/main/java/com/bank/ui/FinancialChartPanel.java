package com.bank.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;

public class FinancialChartPanel extends JPanel {
    private JComboBox<Account> accountComboBox;
    private JComboBox<String> chartTypeCombo;
    private ChartPanel chartPanel;
    private final com.bank.service.TransactionService transactionService;
    private final com.bank.service.AccountService accountService;
    private final int userId;

    public FinancialChartPanel(int userId) {
        this.userId = userId;
        this.transactionService = new com.bank.service.TransactionService();
        this.accountService = new com.bank.service.AccountService();
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        Font comboFont = new Font("Arial", Font.PLAIN, 14);

        // Account selector
        accountComboBox = new JComboBox<>();
        accountComboBox.setFont(comboFont);
        loadAccounts();

        // Chart type selector
        chartTypeCombo = new JComboBox<>(new String[]{
            "Balance Over Time",
            "Income vs Expense",
            "Transaction Types Distribution"
        });
        chartTypeCombo.setFont(comboFont);
        chartTypeCombo.setSelectedIndex(0);

        // Initial chart
        chartPanel = createEmptyChart();
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Control panel
        JPanel controlPanel = new JPanel(new java.awt.FlowLayout());
        controlPanel.add(new JLabel("Select Account:"));
        controlPanel.add(accountComboBox);
        controlPanel.add(new JLabel("  Chart Type:"));
        controlPanel.add(chartTypeCombo);

        add(controlPanel, BorderLayout.NORTH);
        add(chartPanel, BorderLayout.CENTER);

        // Events
        accountComboBox.addActionListener(e -> updateChart());
        chartTypeCombo.addActionListener(e -> updateChart());
    }

    private void loadAccounts() {
        accountComboBox.removeAllItems();
        List<Account> accounts = accountService.getUserAccounts(userId);
        for (Account account : accounts) {
            accountComboBox.addItem(account);
        }
        if (!accounts.isEmpty()) {
            updateChart();
        }
    }

    private void updateChart() {
        Account selectedAccount = (Account) accountComboBox.getSelectedItem();
        if (selectedAccount == null) {
            chartPanel.setChart(createEmptyChart().getChart());
            return;
        }

        String chartType = (String) chartTypeCombo.getSelectedItem();
        JFreeChart chart;

        switch (chartType) {
            case "Balance Over Time":
                chart = createBalanceChart(selectedAccount);
                break;
            case "Income vs Expense":
                chart = createIncomeExpenseChart(selectedAccount);
                break;
            case "Transaction Types Distribution":
                chart = createTransactionTypesChart(selectedAccount);
                break;
            default:
                chart = createEmptyChart().getChart();
        }

        chartPanel.setChart(chart);
    }

    private JFreeChart createBalanceChart(Account account) {
        List<Transaction> transactions = transactionService.getAccountTransactions(account.getId());
        
        if (transactions.isEmpty()) {
            return createEmptyChart("No transaction data available").getChart();
        }

        // Sort by date
        Collections.sort(transactions, (t1, t2) -> 
            t1.getTransactionDate().compareTo(t2.getTransactionDate()));

        TimeSeries series = new TimeSeries("Balance");
        
        // Use balanceBefore and balanceAfter from transactions for accuracy
        for (Transaction transaction : transactions) {
            if (transaction.getStatus().equals("SUCCESS")) {
                LocalDateTime date = transaction.getTransactionDate();
                Day day = new Day(date.getDayOfMonth(), date.getMonthValue(), date.getYear());
                
                // Add balance before transaction
                if (transaction.getBalanceBefore() != null) {
                    series.add(day, transaction.getBalanceBefore().doubleValue());
                }
                
                // Also add balance after for the same day (if different)
                if (transaction.getBalanceAfter() != null && 
                    transaction.getBalanceBefore() != null &&
                    transaction.getBalanceAfter().compareTo(transaction.getBalanceBefore()) != 0) {
                    // Add a point slightly later in the day to show the change
                    series.add(day, transaction.getBalanceAfter().doubleValue());
                }
            }
        }
        
        // Add current balance point
        if (!transactions.isEmpty()) {
            Transaction lastTransaction = transactions.get(transactions.size() - 1);
            if (lastTransaction.getStatus().equals("SUCCESS") && lastTransaction.getBalanceAfter() != null) {
                LocalDateTime now = LocalDateTime.now();
                Day today = new Day(now.getDayOfMonth(), now.getMonthValue(), now.getYear());
                series.add(today, account.getBalance().doubleValue());
            }
        }

        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
            "Balance Over Time - " + account.getAccountNumber(),
            "Date",
            "Balance (VND)",
            dataset,
            true,
            true,
            false
        );

        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 16));
        XYPlot plot = (XYPlot) chart.getPlot();
        plot.getDomainAxis().setLabelFont(new Font("Arial", Font.PLAIN, 12));
        plot.getRangeAxis().setLabelFont(new Font("Arial", Font.PLAIN, 12));
        
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, false);
        renderer.setSeriesPaint(0, new Color(0, 102, 204));
        renderer.setSeriesStroke(0, new java.awt.BasicStroke(2.0f));
        plot.setRenderer(renderer);
        
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        return chart;
    }

    private JFreeChart createIncomeExpenseChart(Account account) {
        List<Transaction> transactions = transactionService.getAccountTransactions(account.getId());
        
        if (transactions.isEmpty()) {
            return createEmptyChart("No transaction data available").getChart();
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getStatus().equals("SUCCESS")) {
                BigDecimal amount = transaction.getAmount();
                if (transaction.getTransactionType() == TransactionType.DEPOSIT || 
                    transaction.getTransactionType() == TransactionType.INTEREST) {
                    totalIncome = totalIncome.add(amount);
                } else {
                    totalExpense = totalExpense.add(amount);
                }
            }
        }

        dataset.addValue(totalIncome.doubleValue(), "Income", "Total");
        dataset.addValue(totalExpense.doubleValue(), "Expense", "Total");

        JFreeChart chart = ChartFactory.createBarChart(
            "Income vs Expense - " + account.getAccountNumber(),
            "Category",
            "Amount (VND)",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );

        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 16));
        org.jfree.chart.plot.CategoryPlot plot = chart.getCategoryPlot();
        plot.getDomainAxis().setLabelFont(new Font("Arial", Font.PLAIN, 12));
        plot.getRangeAxis().setLabelFont(new Font("Arial", Font.PLAIN, 12));
        
        org.jfree.chart.renderer.category.BarRenderer renderer = 
            (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(46, 125, 50)); // Green for income
        renderer.setSeriesPaint(1, new Color(198, 40, 40)); // Red for expense
        
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        return chart;
    }

    private JFreeChart createTransactionTypesChart(Account account) {
        List<Transaction> transactions = transactionService.getAccountTransactions(account.getId());
        
        if (transactions.isEmpty()) {
            return createEmptyChart("No transaction data available").getChart();
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        Map<String, Integer> typeCount = new TreeMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getStatus().equals("SUCCESS")) {
                String type = transaction.getTransactionType().getDescription();
                typeCount.put(type, typeCount.getOrDefault(type, 0) + 1);
            }
        }

        for (Map.Entry<String, Integer> entry : typeCount.entrySet()) {
            dataset.addValue(entry.getValue(), "Count", entry.getKey());
        }

        JFreeChart chart = ChartFactory.createBarChart(
            "Transaction Types Distribution - " + account.getAccountNumber(),
            "Transaction Type",
            "Count",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );

        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 16));
        org.jfree.chart.plot.CategoryPlot plot = chart.getCategoryPlot();
        plot.getDomainAxis().setLabelFont(new Font("Arial", Font.PLAIN, 12));
        plot.getRangeAxis().setLabelFont(new Font("Arial", Font.PLAIN, 12));
        
        org.jfree.chart.renderer.category.BarRenderer renderer = 
            (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(33, 150, 243));
        
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        return chart;
    }

    private ChartPanel createEmptyChart() {
        return createEmptyChart("Select an account to view charts");
    }

    private ChartPanel createEmptyChart(String message) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(0, "No Data", message);

        JFreeChart chart = ChartFactory.createBarChart(
            "Financial Overview",
            "",
            "",
            dataset,
            PlotOrientation.VERTICAL,
            false,
            false,
            false
        );

        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 16));
        chart.getTitle().setText(message);

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new java.awt.Dimension(800, 500));
        return panel;
    }

    public void refresh() {
        loadAccounts();
    }
}


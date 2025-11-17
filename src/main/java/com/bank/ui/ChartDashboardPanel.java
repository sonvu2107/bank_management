package com.bank.ui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.Transaction;

/**
 * Chart Dashboard Panel using JFreeChart
 */
public class ChartDashboardPanel extends JPanel {
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final int userId;
    
    public ChartDashboardPanel(int userId) {
        this.userId = userId;
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        setLayout(new java.awt.GridLayout(2, 2, 10, 10));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        createCharts();
    }
    
    private void createCharts() {
        // Balance Over Time Chart (Line Chart)
        JFreeChart balanceChart = createBalanceOverTimeChart();
        ChartPanel balanceChartPanel = new ChartPanel(balanceChart);
        balanceChartPanel.setPreferredSize(new java.awt.Dimension(600, 400));
        add(balanceChartPanel);
        
        // Account Distribution Chart (Pie Chart)
        JFreeChart accountChart = createAccountDistributionChart();
        ChartPanel accountChartPanel = new ChartPanel(accountChart);
        accountChartPanel.setPreferredSize(new java.awt.Dimension(600, 400));
        add(accountChartPanel);
        
        // Transaction Type Distribution (Pie Chart)
        JFreeChart transactionChart = createTransactionTypeChart();
        ChartPanel transactionChartPanel = new ChartPanel(transactionChart);
        transactionChartPanel.setPreferredSize(new java.awt.Dimension(600, 400));
        add(transactionChartPanel);
        
        // Monthly Spending Chart (Bar Chart)
        JFreeChart spendingChart = createMonthlySpendingChart();
        ChartPanel spendingChartPanel = new ChartPanel(spendingChart);
        spendingChartPanel.setPreferredSize(new java.awt.Dimension(600, 400));
        add(spendingChartPanel);
    }
    
    /**
     * Create balance over time line chart
     */
    private JFreeChart createBalanceOverTimeChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        List<Account> accounts = accountDAO.findByUserId(userId);
        List<Transaction> allTransactions = new ArrayList<>();
        
        for (Account account : accounts) {
            List<Transaction> transactions = transactionDAO.findByAccountId(account.getId());
            allTransactions.addAll(transactions);
        }
        
        // Group transactions by date and calculate cumulative balance
        Map<String, BigDecimal> dailyBalance = allTransactions.stream()
            .filter(t -> "SUCCESS".equals(t.getStatus()))
            .collect(Collectors.groupingBy(
                t -> t.getTransactionDate().toLocalDate().toString(),
                Collectors.mapping(
                    Transaction::getBalanceAfter,
                    Collectors.reducing(BigDecimal.ZERO, (b1, b2) -> b2) // Get latest balance for each day
                )
            ));
        
        // Sort by date and add to dataset
        dailyBalance.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .limit(30) // Last 30 days
            .forEach(entry -> {
                dataset.addValue(entry.getValue().doubleValue(), "Balance", entry.getKey());
            });
        
        JFreeChart chart = ChartFactory.createLineChart(
            "Balance Over Time",
            "Date",
            "Balance (VND)",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        chart.setTitle(new org.jfree.chart.title.TextTitle("Balance Over Time (Last 30 Days)", 
            new java.awt.Font("Arial", java.awt.Font.BOLD, 16)));
        
        return chart;
    }
    
    /**
     * Create account distribution pie chart
     */
    private JFreeChart createAccountDistributionChart() {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        
        List<Account> accounts = accountDAO.findByUserId(userId);
        
        Map<AccountType, BigDecimal> balanceByType = accounts.stream()
            .filter(Account::isActive)
            .collect(Collectors.groupingBy(
                Account::getAccountType,
                Collectors.mapping(
                    Account::getBalance,
                    Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                )
            ));
        
        balanceByType.forEach((type, balance) -> {
            dataset.setValue(type.getDescription(), balance.doubleValue());
        });
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Account Distribution by Type",
            dataset,
            true,
            true,
            false
        );
        
        chart.setTitle(new org.jfree.chart.title.TextTitle("Account Distribution by Type", 
            new java.awt.Font("Arial", java.awt.Font.BOLD, 16)));
        
        return chart;
    }
    
    /**
     * Create transaction type distribution pie chart
     */
    private JFreeChart createTransactionTypeChart() {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        
        List<Account> accounts = accountDAO.findByUserId(userId);
        List<Transaction> allTransactions = new ArrayList<>();
        
        for (Account account : accounts) {
            List<Transaction> transactions = transactionDAO.findByAccountId(account.getId());
            allTransactions.addAll(transactions);
        }
        
        Map<String, Long> transactionCounts = allTransactions.stream()
            .filter(t -> "SUCCESS".equals(t.getStatus()))
            .collect(Collectors.groupingBy(
                t -> t.getTransactionType().getDescription(),
                Collectors.counting()
            ));
        
        transactionCounts.forEach((type, count) -> {
            dataset.setValue(type, count);
        });
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Transaction Type Distribution",
            dataset,
            true,
            true,
            false
        );
        
        chart.setTitle(new org.jfree.chart.title.TextTitle("Transaction Type Distribution", 
            new java.awt.Font("Arial", java.awt.Font.BOLD, 16)));
        
        return chart;
    }
    
    /**
     * Create monthly spending bar chart
     */
    private JFreeChart createMonthlySpendingChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        List<Account> accounts = accountDAO.findByUserId(userId);
        List<Transaction> allTransactions = new ArrayList<>();
        
        for (Account account : accounts) {
            List<Transaction> transactions = transactionDAO.findByAccountId(account.getId());
            allTransactions.addAll(transactions);
        }
        
        // Group by month and calculate total withdrawals/transfers
        Map<String, BigDecimal> monthlySpending = allTransactions.stream()
            .filter(t -> "SUCCESS".equals(t.getStatus()))
            .filter(t -> t.getTransactionType().name().equals("WITHDRAWAL") || 
                        t.getTransactionType().name().equals("TRANSFER"))
            .collect(Collectors.groupingBy(
                t -> t.getTransactionDate().toLocalDate().format(
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM")),
                Collectors.mapping(
                    Transaction::getAmount,
                    Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                )
            ));
        
        monthlySpending.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .limit(12) // Last 12 months
            .forEach(entry -> {
                dataset.addValue(entry.getValue().doubleValue(), "Spending", entry.getKey());
            });
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Monthly Spending",
            "Month",
            "Amount (VND)",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        chart.setTitle(new org.jfree.chart.title.TextTitle("Monthly Spending (Last 12 Months)", 
            new java.awt.Font("Arial", java.awt.Font.BOLD, 16)));
        
        return chart;
    }
    
    public void refreshCharts() {
        removeAll();
        createCharts();
        revalidate();
        repaint();
    }
}


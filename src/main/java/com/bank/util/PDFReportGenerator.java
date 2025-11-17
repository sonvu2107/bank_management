package com.bank.util;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

public class PDFReportGenerator {
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void generateAccountStatement(Account account, User user, List<Transaction> transactions, String filePath) throws IOException {
        try (PdfWriter writer = new PdfWriter(filePath);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

        // Header
        Paragraph title = new Paragraph("BANK STATEMENT")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);

        // Account Information
        Paragraph accountInfo = new Paragraph("Account Information")
                .setFontSize(14)
                .setBold()
                .setMarginBottom(10);
        document.add(accountInfo);

        Table infoTable = new Table(2);
        infoTable.setWidth(UnitValue.createPercentValue(100));
        
        addInfoRow(infoTable, "Account Number:", account.getAccountNumber());
        addInfoRow(infoTable, "Account Type:", account.getAccountType().getDescription());
        addInfoRow(infoTable, "Account Holder:", user.getFullName());
        addInfoRow(infoTable, "Email:", user.getEmail());
        addInfoRow(infoTable, "Phone:", user.getPhone());
        addInfoRow(infoTable, "Balance:", formatCurrency(account.getBalance()));
        addInfoRow(infoTable, "Interest Rate:", formatPercent(account.getInterestRate()));
        addInfoRow(infoTable, "Statement Date:", LocalDateTime.now().format(dateFormatter));
        
        document.add(infoTable);
        document.add(new Paragraph("\n"));

        // Transactions
        Paragraph transactionsTitle = new Paragraph("Transaction History")
                .setFontSize(14)
                .setBold()
                .setMarginBottom(10);
        document.add(transactionsTitle);

        if (transactions.isEmpty()) {
            document.add(new Paragraph("No transactions found."));
        } else {
            Table transactionTable = new Table(6);
            transactionTable.setWidth(UnitValue.createPercentValue(100));

            // Header row
            addTableHeader(transactionTable, "Date");
            addTableHeader(transactionTable, "Type");
            addTableHeader(transactionTable, "Amount");
            addTableHeader(transactionTable, "Balance Before");
            addTableHeader(transactionTable, "Balance After");
            addTableHeader(transactionTable, "Status");

            // Data rows
            BigDecimal totalDeposits = BigDecimal.ZERO;
            BigDecimal totalWithdrawals = BigDecimal.ZERO;

            for (Transaction transaction : transactions) {
                addTableCell(transactionTable, transaction.getTransactionDate().format(dateFormatter));
                addTableCell(transactionTable, transaction.getTransactionType().getDescription());
                
                BigDecimal amount = transaction.getAmount();
                if (transaction.getTransactionType().name().equals("DEPOSIT") || 
                    transaction.getTransactionType().name().equals("INTEREST")) {
                    addTableCell(transactionTable, "+" + formatCurrency(amount), ColorConstants.GREEN);
                    totalDeposits = totalDeposits.add(amount);
                } else if (transaction.getTransactionType().name().equals("WITHDRAWAL") || 
                           transaction.getTransactionType().name().equals("TRANSFER")) {
                    addTableCell(transactionTable, "-" + formatCurrency(amount), ColorConstants.RED);
                    totalWithdrawals = totalWithdrawals.add(amount);
                } else {
                    addTableCell(transactionTable, formatCurrency(amount));
                }
                
                addTableCell(transactionTable, formatCurrency(transaction.getBalanceBefore()));
                addTableCell(transactionTable, formatCurrency(transaction.getBalanceAfter()));
                
                String status = transaction.getStatus();
                if ("SUCCESS".equals(status)) {
                    addTableCell(transactionTable, status, ColorConstants.GREEN);
                } else if ("FAILED".equals(status)) {
                    addTableCell(transactionTable, status, ColorConstants.RED);
                } else {
                    addTableCell(transactionTable, status);
                }
            }

            document.add(transactionTable);
            document.add(new Paragraph("\n"));

            // Summary
            Table summaryTable = new Table(2);
            summaryTable.setWidth(UnitValue.createPercentValue(50));
            summaryTable.setMarginTop(10);
            
            addInfoRow(summaryTable, "Total Deposits:", formatCurrency(totalDeposits));
            addInfoRow(summaryTable, "Total Withdrawals:", formatCurrency(totalWithdrawals));
            addInfoRow(summaryTable, "Current Balance:", formatCurrency(account.getBalance()));
            addInfoRow(summaryTable, "Number of Transactions:", String.valueOf(transactions.size()));
            
            document.add(summaryTable);
            
            // Add Charts if there are transactions
            if (!transactions.isEmpty()) {
                document.add(new Paragraph("\n\n"));
                
                // Balance Over Time Chart
                try {
                    org.jfree.chart.JFreeChart balanceChart = ChartPDFHelper.createBalanceOverTimeChart(
                        transactions, "Balance Over Time (Last 30 Days)");
                    Image balanceImage = ChartPDFHelper.chartToImage(balanceChart, 600, 400);
                    balanceImage.setHorizontalAlignment(HorizontalAlignment.CENTER);
                    document.add(balanceImage);
                    
                    document.add(new Paragraph("\n"));
                    
                    // Transaction Type Distribution Chart
                    org.jfree.chart.JFreeChart typeChart = ChartPDFHelper.createTransactionTypeChart(
                        transactions, "Transaction Type Distribution");
                    Image typeImage = ChartPDFHelper.chartToImage(typeChart, 500, 400);
                    typeImage.setHorizontalAlignment(HorizontalAlignment.CENTER);
                    document.add(typeImage);
                } catch (Exception e) {
                    // If chart generation fails, continue without charts
                    System.err.println("Error generating charts: " + e.getMessage());
                }
            }
        }
        }
    }

    public static void generateTransactionReport(List<Transaction> transactions, String filePath) throws IOException {
        try (PdfWriter writer = new PdfWriter(filePath);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

        // Header
        Paragraph title = new Paragraph("TRANSACTION REPORT")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);

        Paragraph dateInfo = new Paragraph("Generated on: " + LocalDateTime.now().format(dateFormatter))
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(dateInfo);

        if (transactions.isEmpty()) {
            document.add(new Paragraph("No transactions found."));
        } else {
            Table table = new Table(7);
            table.setWidth(UnitValue.createPercentValue(100));

            // Header row
            addTableHeader(table, "Transaction ID");
            addTableHeader(table, "Date");
            addTableHeader(table, "Type");
            addTableHeader(table, "Amount");
            addTableHeader(table, "Balance Before");
            addTableHeader(table, "Balance After");
            addTableHeader(table, "Status");

            // Data rows
            for (Transaction transaction : transactions) {
                addTableCell(table, transaction.getTransactionId());
                addTableCell(table, transaction.getTransactionDate().format(dateFormatter));
                addTableCell(table, transaction.getTransactionType().getDescription());
                addTableCell(table, formatCurrency(transaction.getAmount()));
                addTableCell(table, formatCurrency(transaction.getBalanceBefore()));
                addTableCell(table, formatCurrency(transaction.getBalanceAfter()));
                
                String status = transaction.getStatus();
                if ("SUCCESS".equals(status)) {
                    addTableCell(table, status, ColorConstants.GREEN);
                } else if ("FAILED".equals(status)) {
                    addTableCell(table, status, ColorConstants.RED);
                } else {
                    addTableCell(table, status);
                }
            }

            document.add(table);
            
            // Add Charts if there are transactions
            if (!transactions.isEmpty()) {
                document.add(new Paragraph("\n\n"));
                
                try {
                    // Transaction Type Distribution Chart
                    org.jfree.chart.JFreeChart typeChart = ChartPDFHelper.createTransactionTypeChart(
                        transactions, "Transaction Type Distribution");
                    Image typeImage = ChartPDFHelper.chartToImage(typeChart, 500, 400);
                    typeImage.setHorizontalAlignment(HorizontalAlignment.CENTER);
                    document.add(typeImage);
                    
                    document.add(new Paragraph("\n"));
                    
                    // Monthly Spending Chart
                    org.jfree.chart.JFreeChart spendingChart = ChartPDFHelper.createMonthlySpendingChart(
                        transactions, "Monthly Spending (Last 12 Months)");
                    Image spendingImage = ChartPDFHelper.chartToImage(spendingChart, 600, 400);
                    spendingImage.setHorizontalAlignment(HorizontalAlignment.CENTER);
                    document.add(spendingImage);
                } catch (Exception e) {
                    // If chart generation fails, continue without charts
                    System.err.println("Error generating charts: " + e.getMessage());
                }
            }
        }
        }
    }

    private static void addInfoRow(Table table, String label, String value) {
        Cell labelCell = new Cell().add(new Paragraph(label).setBold());
        Cell valueCell = new Cell().add(new Paragraph(value));
        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private static void addTableHeader(Table table, String text) {
        Cell cell = new Cell().add(new Paragraph(text).setBold());
        cell.setBackgroundColor(ColorConstants.LIGHT_GRAY);
        cell.setTextAlignment(TextAlignment.CENTER);
        table.addHeaderCell(cell);
    }

    private static void addTableCell(Table table, String text) {
        Cell cell = new Cell().add(new Paragraph(text));
        cell.setTextAlignment(TextAlignment.CENTER);
        table.addCell(cell);
    }

    private static void addTableCell(Table table, String text, com.itextpdf.kernel.colors.Color color) {
        Cell cell = new Cell().add(new Paragraph(text).setFontColor(color));
        cell.setTextAlignment(TextAlignment.CENTER);
        table.addCell(cell);
    }

    private static String formatCurrency(BigDecimal amount) {
        return String.format("%,.2f", amount) + " VND";
    }

    private static String formatPercent(BigDecimal rate) {
        return String.format("%.2f%%", rate.multiply(BigDecimal.valueOf(100)));
    }
}


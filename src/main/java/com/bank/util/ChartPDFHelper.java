package com.bank.util;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import com.bank.dao.AccountDAO;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.Transaction;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.layout.element.Image;

/**
 * Helper class to convert JFreeChart to PDF images
 */
public class ChartPDFHelper {
    
    /**
     * Convert JFreeChart to iText Image
     */
    public static Image chartToImage(JFreeChart chart, int width, int height) throws IOException {
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = bufferedImage.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setPaint(Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        
        chart.draw(graphics, new java.awt.geom.Rectangle2D.Double(0, 0, width, height));
        graphics.dispose();
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", baos);
        byte[] imageBytes = baos.toByteArray();
        
        ImageData imageData = ImageDataFactory.create(imageBytes);
        return new Image(imageData);
    }
    
    /**
     * Create balance over time line chart for PDF
     */
    public static JFreeChart createBalanceOverTimeChart(List<Transaction> transactions, String title) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        // Group transactions by date
        Map<String, BigDecimal> dailyBalance = transactions.stream()
            .filter(t -> "SUCCESS".equals(t.getStatus()))
            .sorted((t1, t2) -> t1.getTransactionDate().compareTo(t2.getTransactionDate()))
            .collect(Collectors.toMap(
                t -> t.getTransactionDate().toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                Transaction::getBalanceAfter,
                (b1, b2) -> b2, // Keep latest balance for each day
                java.util.LinkedHashMap::new
            ));
        
        // Add to dataset
        dailyBalance.entrySet().stream()
            .limit(30) // Last 30 days
            .forEach(entry -> {
                dataset.addValue(entry.getValue().doubleValue(), "Balance", entry.getKey());
            });
        
        return org.jfree.chart.ChartFactory.createLineChart(
            title,
            "Date",
            "Balance (VND)",
            dataset,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        );
    }
    
    /**
     * Create account distribution pie chart for PDF
     */
    public static JFreeChart createAccountDistributionChart(int userId, String title) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        
        AccountDAO accountDAO = new AccountDAO();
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
        
        return org.jfree.chart.ChartFactory.createPieChart(
            title,
            dataset,
            true,
            true,
            false
        );
    }
    
    /**
     * Create transaction type distribution pie chart for PDF
     */
    public static JFreeChart createTransactionTypeChart(List<Transaction> transactions, String title) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        
        Map<String, Long> transactionCounts = transactions.stream()
            .filter(t -> "SUCCESS".equals(t.getStatus()))
            .collect(Collectors.groupingBy(
                t -> t.getTransactionType().getDescription(),
                Collectors.counting()
            ));
        
        transactionCounts.forEach((type, count) -> {
            dataset.setValue(type, count);
        });
        
        return org.jfree.chart.ChartFactory.createPieChart(
            title,
            dataset,
            true,
            true,
            false
        );
    }
    
    /**
     * Create monthly spending bar chart for PDF
     */
    public static JFreeChart createMonthlySpendingChart(List<Transaction> transactions, String title) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        // Group by month and calculate total withdrawals/transfers
        Map<String, BigDecimal> monthlySpending = transactions.stream()
            .filter(t -> "SUCCESS".equals(t.getStatus()))
            .filter(t -> t.getTransactionType().name().equals("WITHDRAWAL") || 
                        t.getTransactionType().name().equals("TRANSFER"))
            .collect(Collectors.groupingBy(
                t -> t.getTransactionDate().toLocalDate().format(
                    DateTimeFormatter.ofPattern("yyyy-MM")),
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
        
        return org.jfree.chart.ChartFactory.createBarChart(
            title,
            "Month",
            "Amount (VND)",
            dataset,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        );
    }
}


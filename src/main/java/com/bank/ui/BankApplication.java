package com.bank.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.bank.event.EventPublisher;
import com.bank.service.InterestService;
import com.bank.util.AccountCache;
import com.bank.util.BankScheduler;
import com.bank.util.DatabaseInitializer;

public class BankApplication {
    private static InterestService interestService;
    private static BankScheduler bankScheduler;
    private static AccountCache accountCache;

    public static void main(String[] args) {
        // Initialize sample data
        DatabaseInitializer.initializeSampleData();

        // Initialize interest service (runs in background)
        interestService = new InterestService();
        
        // Initialize and start bank scheduler
        bankScheduler = BankScheduler.getInstance();
        bankScheduler.start();
        
        // Initialize account cache
        accountCache = AccountCache.getInstance();

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Start application
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });

        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down bank application...");
            
            if (interestService != null) {
                interestService.shutdown();
            }
            
            if (bankScheduler != null) {
                bankScheduler.shutdown();
            }
            
            if (accountCache != null) {
                accountCache.shutdown();
            }
            
            EventPublisher.getInstance().shutdown();
            
            System.out.println("Application shutdown complete.");
        }));
    }
}


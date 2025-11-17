package com.bank.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.bank.event.BankEvent;
import com.bank.event.BankEventListener;
import com.bank.event.EventPublisher;

/**
 * Notification Manager for displaying notifications
 */
public class NotificationManager implements BankEventListener {
    private static NotificationManager instance;
    private final List<Notification> notifications;
    private NotificationPanel notificationPanel;
    private final EventPublisher eventPublisher;
    private static final int MAX_NOTIFICATIONS = 50;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    private NotificationManager() {
        this.notifications = new ArrayList<>();
        this.eventPublisher = EventPublisher.getInstance();
        this.eventPublisher.subscribe(this);
    }
    
    public static synchronized NotificationManager getInstance() {
        if (instance == null) {
            instance = new NotificationManager();
        }
        return instance;
    }
    
    @Override
    public void onEvent(BankEvent event) {
        if (event instanceof BankEvent.NotificationEvent) {
            BankEvent.NotificationEvent notifEvent = (BankEvent.NotificationEvent) event;
            addNotification(notifEvent.getMessage(), notifEvent.getNotificationType());
        } else if (event instanceof BankEvent.TransactionCompletedEvent) {
            BankEvent.TransactionCompletedEvent txEvent = (BankEvent.TransactionCompletedEvent) event;
            addNotification("Giao dịch thành công: " + txEvent.getTransaction().getAmount() + " VND", "SUCCESS");
        } else if (event instanceof BankEvent.TransactionFailedEvent) {
            BankEvent.TransactionFailedEvent txEvent = (BankEvent.TransactionFailedEvent) event;
            addNotification("Giao dịch thất bại: " + txEvent.getReason(), "ERROR");
        } else if (event instanceof BankEvent.AccountBalanceUpdatedEvent) {
            BankEvent.AccountBalanceUpdatedEvent accEvent = (BankEvent.AccountBalanceUpdatedEvent) event;
            addNotification("Số dư tài khoản " + accEvent.getAccount().getAccountNumber() + " đã được cập nhật", "INFO");
        }
    }
    
    public void addNotification(String message, String type) {
        Notification notification = new Notification(message, type, LocalDateTime.now());
        notifications.add(0, notification); // Add to front
        
        // Keep only recent notifications
        if (notifications.size() > MAX_NOTIFICATIONS) {
            notifications.remove(notifications.size() - 1);
        }
        
        // Update UI if panel exists
        if (notificationPanel != null) {
            notificationPanel.refreshNotifications();
        }
    }
    
    public JPanel getNotificationPanel() {
        if (notificationPanel == null) {
            notificationPanel = new NotificationPanel();
        }
        return notificationPanel;
    }
    
    public List<Notification> getNotifications() {
        return new ArrayList<>(notifications);
    }
    
    public int getUnreadCount() {
        return (int) notifications.stream()
                .filter(n -> !n.isRead())
                .count();
    }
    
    public void markAllAsRead() {
        notifications.forEach(n -> n.setRead(true));
        if (notificationPanel != null) {
            notificationPanel.refreshNotifications();
        }
    }
    
    public static class Notification {
        private final String message;
        private final String type; // INFO, SUCCESS, WARNING, ERROR
        private final LocalDateTime timestamp;
        private boolean read;
        
        public Notification(String message, String type, LocalDateTime timestamp) {
            this.message = message;
            this.type = type;
            this.timestamp = timestamp;
            this.read = false;
        }
        
        public String getMessage() {
            return message;
        }
        
        public String getType() {
            return type;
        }
        
        public LocalDateTime getTimestamp() {
            return timestamp;
        }
        
        public boolean isRead() {
            return read;
        }
        
        public void setRead(boolean read) {
            this.read = read;
        }
        
        public Color getColor() {
            switch (type) {
                case "SUCCESS":
                    return Color.GREEN.darker();
                case "ERROR":
                    return Color.RED.darker();
                case "WARNING":
                    return Color.ORANGE.darker();
                default:
                    return Color.BLUE.darker();
            }
        }
    }
    
    private class NotificationPanel extends JPanel {
        private final JPanel notificationListPanel;
        
        public NotificationPanel() {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createTitledBorder("Notifications"));
            
            notificationListPanel = new JPanel();
            notificationListPanel.setLayout(new GridLayout(0, 1, 5, 5));
            
            JScrollPane scrollPane = new JScrollPane(notificationListPanel);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            
            add(scrollPane, BorderLayout.CENTER);
            
            refreshNotifications();
        }
        
        public void refreshNotifications() {
            notificationListPanel.removeAll();
            
            List<Notification> recentNotifications = notifications.size() > 10 ? 
                notifications.subList(0, 10) : notifications;
            
            for (Notification notification : recentNotifications) {
                JPanel notifPanel = createNotificationItem(notification);
                notificationListPanel.add(notifPanel);
            }
            
            notificationListPanel.revalidate();
            notificationListPanel.repaint();
        }
        
        private JPanel createNotificationItem(Notification notification) {
            JPanel panel = new JPanel(new BorderLayout(5, 5));
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(notification.getColor(), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
            panel.setBackground(notification.isRead() ? Color.WHITE : new Color(240, 248, 255));
            
            JLabel messageLabel = new JLabel(notification.getMessage());
            messageLabel.setFont(new Font("Arial", notification.isRead() ? Font.PLAIN : Font.BOLD, 12));
            
            JLabel timeLabel = new JLabel(notification.getTimestamp().format(formatter));
            timeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
            timeLabel.setForeground(Color.GRAY);
            
            panel.add(messageLabel, BorderLayout.CENTER);
            panel.add(timeLabel, BorderLayout.EAST);
            
            return panel;
        }
    }
}


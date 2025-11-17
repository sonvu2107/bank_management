package com.bank.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.bank.model.User;
import com.bank.service.AuthenticationService;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField otpField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton requestOTPButton;
    private JLabel otpLabel;
    private final AuthenticationService authService;
    private boolean otpRequired = false;

    public LoginFrame() {
        authService = new AuthenticationService();
        initializeComponents();
        setupLayout();
        setupEvents();
    }

    private void initializeComponents() {
        setTitle("Bank Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 550);
        setLocationRelativeTo(null);
        setResizable(false);

        // Set larger font for text fields
        Font textFieldFont = new Font("Arial", Font.PLAIN, 14);
        usernameField = new JTextField(20);
        usernameField.setFont(textFieldFont);
        passwordField = new JPasswordField(20);
        passwordField.setFont(textFieldFont);
        otpField = new JTextField(20);
        otpField.setFont(textFieldFont);
        
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        requestOTPButton = new JButton("Request OTP");
        
        // Set larger font for buttons
        Font buttonFont = new Font("Arial", Font.PLAIN, 14);
        loginButton.setFont(buttonFont);
        registerButton.setFont(buttonFont);
        requestOTPButton.setFont(buttonFont);
        
        otpLabel = new JLabel("OTP Code (Optional):");
        otpLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        
        // OTP field ban đầu được enable nhưng không bắt buộc
        otpField.setEnabled(false);
        otpField.setToolTipText("Click 'Request OTP' to receive OTP code");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Title
        JLabel titleLabel = new JLabel("Bank Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 20, 10);
        mainPanel.add(titleLabel, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(usernameLabel, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(usernameField, gbc);

        // Password
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(passwordLabel, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(passwordField, gbc);

        // Separator line
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 5, 10);
        JSeparator separator = new JSeparator();
        mainPanel.add(separator, gbc);

        // OTP Section
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(otpLabel, gbc);
        
        // OTP Field and Request Button in a panel
        JPanel otpPanel = new JPanel(new BorderLayout(5, 0));
        otpPanel.add(otpField, BorderLayout.CENTER);
        otpPanel.add(requestOTPButton, BorderLayout.EAST);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(otpPanel, gbc);

        // Help text for OTP
        JLabel otpHelpLabel = new JLabel("<html><small><i>OTP is optional. Request OTP for additional security.</i></small></html>");
        otpHelpLabel.setForeground(java.awt.Color.GRAY);
        otpHelpLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 10, 10, 10);
        mainPanel.add(otpHelpLabel, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        // Set consistent margins for all buttons
        java.awt.Insets buttonInsets = new java.awt.Insets(8, 20, 8, 20);
        loginButton.setMargin(buttonInsets);
        registerButton.setMargin(buttonInsets);
        requestOTPButton.setMargin(new java.awt.Insets(6, 12, 6, 12));
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 10, 10, 10);
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void setupEvents() {
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> showRegisterDialog());
        requestOTPButton.addActionListener(e -> requestOTP());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Nếu OTP field được enable và có giá trị, thì verify OTP
        if (otpField.isEnabled() && otpRequired) {
            String otp = otpField.getText().trim();
            if (otp.isEmpty()) {
                int option = JOptionPane.showConfirmDialog(this, 
                    "OTP field is enabled but empty. Do you want to login without OTP?", 
                    "OTP Verification", 
                    JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.NO_OPTION) {
                    return;
                }
            } else {
                if (!authService.verifyOTP(username, otp)) {
                    JOptionPane.showMessageDialog(this, "Invalid OTP code", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        }

        User user = authService.login(username, password);
        if (user != null) {
            if (user.isAdmin()) {
                new AdminDashboardFrame(user).setVisible(true);
            } else {
                new UserDashboardFrame(user).setVisible(true);
            }
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void requestOTP() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username first", "Error", JOptionPane.ERROR_MESSAGE);
            usernameField.requestFocus();
            return;
        }

        String otp = authService.generateOTP(username);
        if (otp != null) {
            otpRequired = true;
            otpField.setEnabled(true);
            otpField.setText("");
            otpField.requestFocus();
            otpLabel.setText("OTP Code:");
            otpLabel.setForeground(java.awt.Color.BLACK);
            requestOTPButton.setText("Resend OTP");
            requestOTPButton.setToolTipText("Click to resend OTP code");
            
            // Show OTP in a dialog for easy access (since it's simulated)
            String message = "OTP has been generated!\n\n" +
                           "OTP Code: " + otp + "\n\n" +
                           "This OTP will expire in 5 minutes.\n" +
                           "Check console for OTP code as well.";
            JOptionPane.showMessageDialog(this, message, "OTP Generated", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to generate OTP. User may not exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRegisterDialog() {
        JDialog registerDialog = new JDialog(this, "Register", true);
        registerDialog.setSize(550, 450);
        registerDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        Font labelFont = new Font("Arial", Font.PLAIN, 14);
        Font fieldFont = new Font("Arial", Font.PLAIN, 14);
        
        JTextField regUsernameField = new JTextField();
        regUsernameField.setFont(fieldFont);
        JPasswordField regPasswordField = new JPasswordField();
        regPasswordField.setFont(fieldFont);
        JTextField fullNameField = new JTextField();
        fullNameField.setFont(fieldFont);
        JTextField emailField = new JTextField();
        emailField.setFont(fieldFont);
        JTextField phoneField = new JTextField();
        phoneField.setFont(fieldFont);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(labelFont);
        panel.add(usernameLabel);
        panel.add(regUsernameField);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(labelFont);
        panel.add(passwordLabel);
        panel.add(regPasswordField);
        JLabel fullNameLabel = new JLabel("Full Name:");
        fullNameLabel.setFont(labelFont);
        panel.add(fullNameLabel);
        panel.add(fullNameField);
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(labelFont);
        panel.add(emailLabel);
        panel.add(emailField);
        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setFont(labelFont);
        panel.add(phoneLabel);
        panel.add(phoneField);

        JButton registerBtn = new JButton("Register");
        registerBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        registerBtn.setMargin(new java.awt.Insets(10, 20, 10, 20));
        registerBtn.addActionListener(e -> {
            String username = regUsernameField.getText().trim();
            String password = new String(regPasswordField.getPassword());
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(registerDialog, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authService.register(username, password, fullName, email, phone)) {
                JOptionPane.showMessageDialog(registerDialog, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                registerDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(registerDialog, "Registration failed. Username may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel());
        panel.add(registerBtn);

        registerDialog.add(panel);
        registerDialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}


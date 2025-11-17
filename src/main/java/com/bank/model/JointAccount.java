package com.bank.model;

import java.time.LocalDateTime;
import java.util.List;

public class JointAccount {
    private int id;
    private int accountId; // Reference to main account
    private List<Integer> ownerUserIds; // List of user IDs who own this account
    private String accountType; // PRIMARY, SECONDARY (who can withdraw)
    private LocalDateTime createdAt;
    private String status; // ACTIVE, CLOSED

    public JointAccount() {
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public List<Integer> getOwnerUserIds() {
        return ownerUserIds;
    }

    public void setOwnerUserIds(List<Integer> ownerUserIds) {
        this.ownerUserIds = ownerUserIds;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Check if user is owner
    public boolean isOwner(int userId) {
        return ownerUserIds != null && ownerUserIds.contains(userId);
    }
}


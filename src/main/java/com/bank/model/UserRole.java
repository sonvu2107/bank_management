package com.bank.model;

public enum UserRole {
    ADMIN("Administrator"),
    USER("Customer"),
    TELLER("Teller"),
    AUDITOR("Auditor"),
    BRANCH_MANAGER("Branch Manager");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static UserRole fromString(String role) {
        for (UserRole r : UserRole.values()) {
            if (r.name().equalsIgnoreCase(role)) {
                return r;
            }
        }
        return USER; // Default to USER
    }
}


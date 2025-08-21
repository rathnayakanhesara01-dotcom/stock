package com.pahanaedu.billing.entity;

public enum UserRole {
    ADMIN("Administrator"),
    CLERK("Billing Clerk"),
    MANAGER("Manager");
    
    private final String displayName;
    
    UserRole(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}
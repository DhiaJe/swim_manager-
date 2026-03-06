package com.swimmanager.model;


public enum Role {
    ADMIN("Administrator"),
    TRAINER("Trainer"),
    SWIMMER("Swimmer");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

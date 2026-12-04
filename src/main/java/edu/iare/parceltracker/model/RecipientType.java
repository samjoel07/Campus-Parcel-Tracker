package edu.iare.parceltracker.model;

public enum RecipientType {
    STUDENT("Student"),
    STAFF("Staff");

    private final String displayName;

    RecipientType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

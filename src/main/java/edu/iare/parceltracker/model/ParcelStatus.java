package edu.iare.parceltracker.model;

import java.util.Arrays;
import java.util.List;

/**
 * Represents the lifecycle status of a campus parcel.
 * Transitions are strictly forward-only:
 * RECEIVED -> NOTIFIED -> OUT_FOR_DELIVERY -> DELIVERED
 */
public enum ParcelStatus {
    RECEIVED("Received", "badge-received", 0),
    NOTIFIED("Notified", "badge-notified", 1),
    OUT_FOR_DELIVERY("Out for Delivery", "badge-out", 2),
    DELIVERED("Delivered", "badge-delivered", 3);

    private final String displayName;
    private final String cssClass;
    private final int order;

    ParcelStatus(String displayName, String cssClass, int order) {
        this.displayName = displayName;
        this.cssClass = cssClass;
        this.order = order;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCssClass() {
        return cssClass;
    }

    public int getOrder() {
        return order;
    }

    /**
     * Enforces forward-only status progression.
     * Prevents moving backwards, staying on the same status, or changing once DELIVERED.
     */
    public boolean canTransitionTo(ParcelStatus nextStatus) {
        if (nextStatus == null || this == DELIVERED) {
            return false;
        }
        return nextStatus.order > this.order;
    }

    /**
     * Returns all valid statuses that this status can transition to.
     */
    public List<ParcelStatus> getAllowedNextStatuses() {
        return Arrays.stream(ParcelStatus.values())
                .filter(this::canTransitionTo)
                .toList();
    }
}

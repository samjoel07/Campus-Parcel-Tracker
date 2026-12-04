package edu.iare.parceltracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "status_history")
public class StatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parcel_id", nullable = false)
    private Parcel parcel;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ParcelStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ParcelStatus newStatus;

    @Column(length = 300)
    private String note;

    @Column(nullable = false, length = 80)
    private String changedBy;

    @Column(nullable = false)
    private LocalDateTime changedAt;

    public StatusHistory() {
    }

    public StatusHistory(ParcelStatus oldStatus, ParcelStatus newStatus, String note, String changedBy, LocalDateTime changedAt) {
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.note = note;
        this.changedBy = changedBy;
        this.changedAt = changedAt != null ? changedAt : LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Parcel getParcel() {
        return parcel;
    }

    public void setParcel(Parcel parcel) {
        this.parcel = parcel;
    }

    public ParcelStatus getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(ParcelStatus oldStatus) {
        this.oldStatus = oldStatus;
    }

    public ParcelStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(ParcelStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}

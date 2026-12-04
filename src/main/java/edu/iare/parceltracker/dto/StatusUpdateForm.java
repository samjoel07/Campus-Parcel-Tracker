package edu.iare.parceltracker.dto;

import edu.iare.parceltracker.model.ParcelStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StatusUpdateForm {

    @NotNull(message = "Please select a new status.")
    private ParcelStatus newStatus;

    @Size(max = 300, message = "Note must be 300 characters or fewer.")
    private String note;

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
}

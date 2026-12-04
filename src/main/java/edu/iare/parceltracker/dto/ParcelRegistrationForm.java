package edu.iare.parceltracker.dto;

import edu.iare.parceltracker.model.RecipientType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class ParcelRegistrationForm {

    @NotBlank(message = "Recipient name is required.")
    @Size(max = 120, message = "Recipient name must be 120 characters or fewer.")
    private String recipientName;

    @NotBlank(message = "Recipient ID (Roll No. or Staff ID) is required.")
    @Size(max = 50, message = "Recipient ID must be 50 characters or fewer.")
    private String recipientId;

    @NotNull(message = "Please select whether the recipient is a Student or Staff.")
    private RecipientType recipientType;

    @Email(message = "Please enter a valid email address.")
    @Size(max = 150, message = "Email must be 150 characters or fewer.")
    private String recipientEmail;

    @NotBlank(message = "Sender or courier name is required.")
    @Size(max = 120, message = "Sender/courier must be 120 characters or fewer.")
    private String senderCourier;

    @NotBlank(message = "Parcel description is required.")
    @Size(max = 500, message = "Description must be 500 characters or fewer.")
    private String description;

    @NotNull(message = "Date received is required.")
    @PastOrPresent(message = "Date received cannot be in the future.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateReceived = LocalDate.now();

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public RecipientType getRecipientType() {
        return recipientType;
    }

    public void setRecipientType(RecipientType recipientType) {
        this.recipientType = recipientType;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getSenderCourier() {
        return senderCourier;
    }

    public void setSenderCourier(String senderCourier) {
        this.senderCourier = senderCourier;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateReceived() {
        return dateReceived;
    }

    public void setDateReceived(LocalDate dateReceived) {
        this.dateReceived = dateReceived;
    }
}

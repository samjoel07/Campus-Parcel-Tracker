package edu.iare.parceltracker.service;

import edu.iare.parceltracker.dto.ParcelRegistrationForm;
import edu.iare.parceltracker.model.Parcel;
import edu.iare.parceltracker.model.ParcelStatus;
import edu.iare.parceltracker.model.StatusHistory;
import edu.iare.parceltracker.repository.ParcelRepository;
import edu.iare.parceltracker.repository.StatusHistoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ParcelService {

    private final ParcelRepository parcelRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final TrackingNumberGenerator trackingNumberGenerator;

    public ParcelService(ParcelRepository parcelRepository,
                         StatusHistoryRepository statusHistoryRepository,
                         TrackingNumberGenerator trackingNumberGenerator) {
        this.parcelRepository = parcelRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.trackingNumberGenerator = trackingNumberGenerator;
    }

    @Transactional
    public Parcel registerParcel(ParcelRegistrationForm form, String staffUsername) {
        LocalDate dateReceived = form.getDateReceived() != null ? form.getDateReceived() : LocalDate.now();
        String trackingNumber = trackingNumberGenerator.generateNext(dateReceived);

        Parcel parcel = new Parcel();
        parcel.setTrackingNumber(trackingNumber);
        parcel.setRecipientName(form.getRecipientName().trim());
        parcel.setRecipientId(form.getRecipientId().trim());
        parcel.setRecipientType(form.getRecipientType());

        String email = form.getRecipientEmail();
        parcel.setRecipientEmail((email != null && !email.isBlank()) ? email.trim() : null);

        parcel.setSenderCourier(form.getSenderCourier().trim());
        parcel.setDescription(form.getDescription().trim());
        parcel.setDateReceived(dateReceived);
        parcel.setStatus(ParcelStatus.RECEIVED);
        parcel.setCreatedAt(LocalDateTime.now());

        StatusHistory initialEntry = new StatusHistory(
                null,
                ParcelStatus.RECEIVED,
                "Parcel registered at IARE Campus Mailroom.",
                staffUsername,
                LocalDateTime.now()
        );
        parcel.addHistoryEntry(initialEntry);

        return parcelRepository.save(parcel);
    }

    @Transactional
    public Parcel updateStatus(String trackingNumber, ParcelStatus newStatus, String note, String staffUsername) {
        Parcel parcel = parcelRepository.findByTrackingNumberIgnoreCase(trackingNumber)
                .orElseThrow(() -> new IllegalArgumentException("Parcel not found: " + trackingNumber));

        ParcelStatus currentStatus = parcel.getStatus();

        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    String.format("Invalid status transition from %s to %s. Status can only move forward and cannot be changed once Delivered.",
                            currentStatus.getDisplayName(),
                            newStatus != null ? newStatus.getDisplayName() : "None")
            );
        }

        parcel.setStatus(newStatus);

        String cleanNote = (note != null && !note.isBlank()) ? note.trim() : null;
        StatusHistory entry = new StatusHistory(
                currentStatus,
                newStatus,
                cleanNote,
                staffUsername,
                LocalDateTime.now()
        );
        parcel.addHistoryEntry(entry);

        return parcelRepository.save(parcel);
    }

    @Transactional(readOnly = true)
    public Optional<Parcel> findByTrackingNumber(String trackingNumber) {
        if (trackingNumber == null || trackingNumber.isBlank()) {
            return Optional.empty();
        }
        return parcelRepository.findByTrackingNumberIgnoreCase(trackingNumber.trim());
    }

    @Transactional(readOnly = true)
    public List<StatusHistory> getHistoryForParcel(Long parcelId) {
        return statusHistoryRepository.findByParcelIdOrderByChangedAtDesc(parcelId);
    }

    @Transactional(readOnly = true)
    public List<Parcel> searchPublic(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return parcelRepository.searchPublic(query.trim());
    }

    @Transactional(readOnly = true)
    public Page<Parcel> listParcels(ParcelStatus statusFilter, Pageable pageable) {
        if (statusFilter != null) {
            return parcelRepository.findByStatus(statusFilter, pageable);
        }
        return parcelRepository.findAll(pageable);
    }
}

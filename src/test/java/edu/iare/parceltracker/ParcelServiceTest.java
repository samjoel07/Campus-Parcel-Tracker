package edu.iare.parceltracker;

import edu.iare.parceltracker.dto.ParcelRegistrationForm;
import edu.iare.parceltracker.model.Parcel;
import edu.iare.parceltracker.model.ParcelStatus;
import edu.iare.parceltracker.model.RecipientType;
import edu.iare.parceltracker.service.ParcelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class ParcelServiceTest {

    @Autowired
    private ParcelService parcelService;

    @Test
    void enforcesForwardOnlyStatusTransitions() {
        ParcelRegistrationForm form = new ParcelRegistrationForm();
        form.setRecipientName("Test Student");
        form.setRecipientId("25951A9999");
        form.setRecipientType(RecipientType.STUDENT);
        form.setSenderCourier("Blue Dart");
        form.setDescription("Lab Manual");
        form.setDateReceived(LocalDate.now());

        Parcel parcel = parcelService.registerParcel(form, "admin");
        assertThat(parcel.getStatus()).isEqualTo(ParcelStatus.RECEIVED);

        parcel = parcelService.updateStatus(parcel.getTrackingNumber(), ParcelStatus.NOTIFIED, "Notified via email", "admin");
        assertThat(parcel.getStatus()).isEqualTo(ParcelStatus.NOTIFIED);

        String tracking = parcel.getTrackingNumber();
        assertThatThrownBy(() -> parcelService.updateStatus(tracking, ParcelStatus.RECEIVED, "Going back", "admin"))
                .isInstanceOf(IllegalStateException.class);

        parcel = parcelService.updateStatus(tracking, ParcelStatus.DELIVERED, "Handed over", "admin");
        assertThat(parcel.getStatus()).isEqualTo(ParcelStatus.DELIVERED);

        assertThatThrownBy(() -> parcelService.updateStatus(tracking, ParcelStatus.OUT_FOR_DELIVERY, "Retry", "admin"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void publicSearchFindsByTrackingNameAndId() {
        ParcelRegistrationForm form = new ParcelRegistrationForm();
        form.setRecipientName("Vikramaditya Rao");
        form.setRecipientId("25951A1299");
        form.setRecipientType(RecipientType.STUDENT);
        form.setSenderCourier("DTDC");
        form.setDescription("Project Kit");
        form.setDateReceived(LocalDate.now());

        Parcel parcel = parcelService.registerParcel(form, "admin");

        List<Parcel> byTracking = parcelService.searchPublic(parcel.getTrackingNumber());
        List<Parcel> byPartialName = parcelService.searchPublic("vikram");
        List<Parcel> byId = parcelService.searchPublic("25951A1299");

        assertThat(byTracking).extracting(Parcel::getTrackingNumber).contains(parcel.getTrackingNumber());
        assertThat(byPartialName).extracting(Parcel::getTrackingNumber).contains(parcel.getTrackingNumber());
        assertThat(byId).extracting(Parcel::getTrackingNumber).contains(parcel.getTrackingNumber());
    }
}

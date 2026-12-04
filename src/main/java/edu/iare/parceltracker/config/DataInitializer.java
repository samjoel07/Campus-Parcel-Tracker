package edu.iare.parceltracker.config;

import edu.iare.parceltracker.dto.ParcelRegistrationForm;
import edu.iare.parceltracker.model.Parcel;
import edu.iare.parceltracker.model.ParcelStatus;
import edu.iare.parceltracker.model.RecipientType;
import edu.iare.parceltracker.model.StaffUser;
import edu.iare.parceltracker.repository.ParcelRepository;
import edu.iare.parceltracker.repository.StaffUserRepository;
import edu.iare.parceltracker.service.ParcelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final StaffUserRepository staffUserRepository;
    private final ParcelRepository parcelRepository;
    private final ParcelService parcelService;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    public DataInitializer(StaffUserRepository staffUserRepository,
                           ParcelRepository parcelRepository,
                           ParcelService parcelService,
                           PasswordEncoder passwordEncoder,
                           Environment environment) {
        this.staffUserRepository = staffUserRepository;
        this.parcelRepository = parcelRepository;
        this.parcelService = parcelService;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(String... args) {
        seedAdminUser();

        boolean isDevProfile = Arrays.asList(environment.getActiveProfiles()).contains("dev")
                || environment.getActiveProfiles().length == 0;

        if (isDevProfile && parcelRepository.count() == 0) {
            seedDemoParcels();
        }
    }

    private void seedAdminUser() {
        if (staffUserRepository.findByUsername(adminUsername).isEmpty()) {
            StaffUser admin = new StaffUser(
                    adminUsername,
                    passwordEncoder.encode(adminPassword),
                    "ROLE_ADMIN"
            );
            staffUserRepository.save(admin);
            log.info("Seeded admin staff user: {}", adminUsername);
        }
    }

    private void seedDemoParcels() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate twoDaysAgo = today.minusDays(2);

        createDemoParcel("Aarav Sharma", "24951A0501", RecipientType.STUDENT, "aarav.sharma@iare.ac.in",
                "Amazon Logistics", "Java Programming Textbooks (Box of 2)", today, ParcelStatus.RECEIVED, null);

        createDemoParcel("Dr. Meera Nair", "IARE-FAC-104", RecipientType.STAFF, "meera.nair@iare.ac.in",
                "Blue Dart", "Aeronautical Lab Calibration Kit", today, ParcelStatus.RECEIVED, null);

        createDemoParcel("Priya Reddy", "24951A1244", RecipientType.STUDENT, "priya.reddy@iare.ac.in",
                "DTDC Courier", "Electronics Prototyping Components", today, ParcelStatus.NOTIFIED,
                "SMS and email notification sent to student.");

        createDemoParcel("Rohan Kulkarni", "23951A0418", RecipientType.STUDENT, null,
                "Delhivery", "Laptop Cooling Pad and USB-C Hub", yesterday, ParcelStatus.NOTIFIED,
                "Ready for pickup at Block 2 Mailroom.");

        createDemoParcel("Prof. Suresh Babu", "IARE-FAC-209", RecipientType.STAFF, "suresh.babu@iare.ac.in",
                "India Post Speed Post", "Exam Committee Sealed Documents", yesterday, ParcelStatus.OUT_FOR_DELIVERY,
                "Dispatched with campus runner to Block 1 Faculty Room.");

        createDemoParcel("Ananya Verma", "25951A6612", RecipientType.STUDENT, "ananya.verma@iare.ac.in",
                "Flipkart Ekart", "Scientific Calculator & Drawing Instruments", yesterday, ParcelStatus.OUT_FOR_DELIVERY,
                "Out for delivery to Student Activity Centre.");

        createDemoParcel("Karthik Rao", "24951A0109", RecipientType.STUDENT, "karthik.rao@iare.ac.in",
                "FedEx", "Robotics Competition Sensor Module", twoDaysAgo, ParcelStatus.DELIVERED,
                "Collected in person with valid IARE Student ID.");

        createDemoParcel("Dr. Lakshmi Prasad", "IARE-FAC-052", RecipientType.STAFF, "lakshmi.prasad@iare.ac.in",
                "DHL Express", "IEEE Journal Hardcopies", twoDaysAgo, ParcelStatus.DELIVERED,
                "Signed and received at Central Library Desk.");

        log.info("Seeded 8 demo parcels for dev profile.");
    }

    private void createDemoParcel(String name, String id, RecipientType type, String email,
                                  String courier, String description, LocalDate dateReceived,
                                  ParcelStatus targetStatus, String finalNote) {
        ParcelRegistrationForm form = new ParcelRegistrationForm();
        form.setRecipientName(name);
        form.setRecipientId(id);
        form.setRecipientType(type);
        form.setRecipientEmail(email);
        form.setSenderCourier(courier);
        form.setDescription(description);
        form.setDateReceived(dateReceived);

        Parcel parcel = parcelService.registerParcel(form, adminUsername);

        if (targetStatus == ParcelStatus.NOTIFIED) {
            parcelService.updateStatus(parcel.getTrackingNumber(), ParcelStatus.NOTIFIED, finalNote, adminUsername);
        } else if (targetStatus == ParcelStatus.OUT_FOR_DELIVERY) {
            parcelService.updateStatus(parcel.getTrackingNumber(), ParcelStatus.NOTIFIED, "Recipient notified.", adminUsername);
            parcelService.updateStatus(parcel.getTrackingNumber(), ParcelStatus.OUT_FOR_DELIVERY, finalNote, adminUsername);
        } else if (targetStatus == ParcelStatus.DELIVERED) {
            parcelService.updateStatus(parcel.getTrackingNumber(), ParcelStatus.NOTIFIED, "Recipient notified.", adminUsername);
            parcelService.updateStatus(parcel.getTrackingNumber(), ParcelStatus.OUT_FOR_DELIVERY, "Assigned to campus courier.", adminUsername);
            parcelService.updateStatus(parcel.getTrackingNumber(), ParcelStatus.DELIVERED, finalNote, adminUsername);
        }
    }
}

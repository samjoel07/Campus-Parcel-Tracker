package edu.iare.parceltracker.repository;

import edu.iare.parceltracker.model.Parcel;
import edu.iare.parceltracker.model.ParcelStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParcelRepository extends JpaRepository<Parcel, Long> {

    Optional<Parcel> findByTrackingNumberIgnoreCase(String trackingNumber);

    @Query("""
            SELECT p FROM Parcel p
            WHERE LOWER(p.trackingNumber) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p.recipientName) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p.recipientId) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY p.createdAt DESC
            """)
    List<Parcel> searchPublic(@Param("query") String query);

    Page<Parcel> findByStatus(ParcelStatus status, Pageable pageable);
}

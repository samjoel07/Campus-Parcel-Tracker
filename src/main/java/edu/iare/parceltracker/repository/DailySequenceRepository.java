package edu.iare.parceltracker.repository;

import edu.iare.parceltracker.model.DailySequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface DailySequenceRepository extends JpaRepository<DailySequence, LocalDate> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DailySequence d WHERE d.sequenceDate = :date")
    Optional<DailySequence> findByDateForUpdate(@Param("date") LocalDate date);
}

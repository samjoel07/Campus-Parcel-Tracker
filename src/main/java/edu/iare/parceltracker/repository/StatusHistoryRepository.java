package edu.iare.parceltracker.repository;

import edu.iare.parceltracker.model.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByParcelIdOrderByChangedAtDesc(Long parcelId);
}

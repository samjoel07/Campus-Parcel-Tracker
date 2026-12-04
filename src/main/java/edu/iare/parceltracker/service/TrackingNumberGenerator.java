package edu.iare.parceltracker.service;

import edu.iare.parceltracker.model.DailySequence;
import edu.iare.parceltracker.repository.DailySequenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class TrackingNumberGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final DailySequenceRepository dailySequenceRepository;

    public TrackingNumberGenerator(DailySequenceRepository dailySequenceRepository) {
        this.dailySequenceRepository = dailySequenceRepository;
    }

    @Transactional
    public synchronized String generateNext(LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();

        DailySequence sequence = dailySequenceRepository.findByDateForUpdate(targetDate)
                .orElseGet(() -> new DailySequence(targetDate, 0));

        int nextValue = sequence.getLastValue() + 1;
        sequence.setLastValue(nextValue);
        dailySequenceRepository.saveAndFlush(sequence);

        return String.format("PKG-%s-%04d", targetDate.format(DATE_FORMAT), nextValue);
    }
}

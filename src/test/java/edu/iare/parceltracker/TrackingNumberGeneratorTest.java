package edu.iare.parceltracker;

import edu.iare.parceltracker.service.TrackingNumberGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("dev")
class TrackingNumberGeneratorTest {

    @Autowired
    private TrackingNumberGenerator generator;

    @Test
    void generatesSequentialNumbersAndResetsDaily() {
        LocalDate dayOne = LocalDate.of(2026, 1, 15);
        LocalDate dayTwo = LocalDate.of(2026, 1, 16);

        String first = generator.generateNext(dayOne);
        String second = generator.generateNext(dayOne);
        String nextDayFirst = generator.generateNext(dayTwo);

        assertThat(first).isEqualTo("PKG-20260115-0001");
        assertThat(second).isEqualTo("PKG-20260115-0002");
        assertThat(nextDayFirst).isEqualTo("PKG-20260116-0001");
    }

    @Test
    void generatesUniqueNumbersUnderConcurrency() throws Exception {
        LocalDate concurrentDate = LocalDate.of(2026, 2, 20);
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);

        Set<Future<String>> futures = new HashSet<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                latch.await();
                return generator.generateNext(concurrentDate);
            }));
        }

        latch.countDown();
        Set<String> results = new HashSet<>();
        for (Future<String> f : futures) {
            results.add(f.get(5, TimeUnit.SECONDS));
        }
        executor.shutdown();

        assertThat(results).hasSize(threadCount);
    }
}

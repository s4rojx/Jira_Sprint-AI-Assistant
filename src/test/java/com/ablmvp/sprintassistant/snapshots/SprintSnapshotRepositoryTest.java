package com.ablmvp.sprintassistant.snapshots;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SprintSnapshotRepositoryTest {

    private SprintSnapshotRepository repository;

    @BeforeEach
    void setUp() {
        var dataSource = new DriverManagerDataSource("jdbc:h2:mem:snapshots;DB_CLOSE_DELAY=-1", "sa", "");
        repository = new SprintSnapshotRepository(new JdbcTemplate(dataSource));
    }

    @Test
    void saveAndReadHistory_returnsNewestSnapshotFirst() {
        var older = snapshot(LocalDateTime.of(2026, 12, 1, 10, 0), 40, 50);
        var newer = snapshot(LocalDateTime.of(2026, 12, 2, 10, 0), 60, 50);

        repository.save(older);
        repository.save(newer);

        var history = repository.findBySprintId("42", 10);
        assertThat(history).hasSize(2);
        assertThat(history.get(0).capturedAt()).isEqualTo(newer.capturedAt());
        assertThat(repository.latestCapture("42")).isEqualTo(newer.capturedAt());
    }

    private SprintSnapshot snapshot(LocalDateTime time, int completed, int total) {
        return new SprintSnapshot(null, "42", "Sprint 7", time, total, completed, 2, 1, 1,
                BigDecimal.valueOf(55), BigDecimal.valueOf(completed),
                BigDecimal.valueOf(completed * 100.0 / total), "WATCH",
                BigDecimal.valueOf(.74), "ON_TRACK");
    }
}

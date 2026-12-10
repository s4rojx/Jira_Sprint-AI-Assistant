package com.ablmvp.sprintassistant.snapshots;

import com.ablmvp.sprintassistant.domain.Sprint;
import com.ablmvp.sprintassistant.metrics.SprintAIAnalyzer;
import com.ablmvp.sprintassistant.metrics.SprintMetricsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SprintSnapshotService {
    private final SprintSnapshotRepository repository;
    private final SprintMetricsService metrics;
    private final SprintAIAnalyzer ai;

    public SprintSnapshotService(SprintSnapshotRepository repository, SprintMetricsService metrics, SprintAIAnalyzer ai) {
        this.repository = repository;
        this.metrics = metrics;
        this.ai = ai;
    }

    public SprintSnapshot capture(Sprint sprint) {
        var analysis = metrics.analyze(sprint);
        var health = metrics.health(sprint);
        var prediction = ai.predict(sprint);
        return repository.save(new SprintSnapshot(null, sprint.id(), sprint.name(), LocalDateTime.now(),
                analysis.totalIssues(), analysis.completedIssues(), analysis.inProgressIssues(), analysis.blockedIssues(),
                analysis.unassignedActiveIssues(), analysis.totalStoryPoints(), analysis.completedStoryPoints(),
                analysis.completionRate().setScale(2, RoundingMode.HALF_UP), health.status(),
                BigDecimal.valueOf(prediction.completionProbability()).setScale(4, RoundingMode.HALF_UP), prediction.trend()));
    }

    public SprintSnapshot captureIfDue(Sprint sprint) {
        LocalDateTime latest = repository.latestCapture(sprint.id());
        if (latest != null && latest.isAfter(LocalDateTime.now().minusMinutes(5))) {
            return history(sprint.id(), 1).get(0);
        }
        return capture(sprint);
    }

    public List<SprintSnapshot> history(String sprintId, int limit) {
        return repository.findBySprintId(sprintId, Math.max(1, Math.min(limit, 100)));
    }
}

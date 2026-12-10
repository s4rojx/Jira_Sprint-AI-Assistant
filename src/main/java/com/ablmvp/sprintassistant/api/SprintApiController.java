package com.ablmvp.sprintassistant.api;

import com.ablmvp.sprintassistant.api.dto.*;
import com.ablmvp.sprintassistant.domain.Sprint;
import com.ablmvp.sprintassistant.jira.JiraDataService;
import com.ablmvp.sprintassistant.metrics.SprintAIAnalyzer;
import com.ablmvp.sprintassistant.metrics.SprintMetricsService;
import com.ablmvp.sprintassistant.snapshots.SprintSnapshot;
import com.ablmvp.sprintassistant.snapshots.SprintSnapshotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sprints")
@Tag(name = "Sprints", description = "Live JIRA sprint operations")
public class SprintApiController {

    private final JiraDataService jiraDataService;
    private final SprintMetricsService metricsService;
    private final SprintAIAnalyzer aiAnalyzer;
    private final SprintSnapshotService snapshotService;

    public SprintApiController(JiraDataService jiraDataService,
                               SprintMetricsService metricsService,
                               SprintAIAnalyzer aiAnalyzer,
                               SprintSnapshotService snapshotService) {
        this.jiraDataService = jiraDataService;
        this.metricsService = metricsService;
        this.aiAnalyzer = aiAnalyzer;
        this.snapshotService = snapshotService;
    }

    @GetMapping
    @Operation(summary = "List all sprints from the configured JIRA board")
    public List<SprintSummaryResponse> listSprints() {
        return jiraDataService.listSprints().stream().map(this::toSummary).toList();
    }

    @GetMapping("/active")
    @Operation(summary = "Get the currently active sprint with issues")
    public SprintDetailResponse getActiveSprint() {
        Sprint sprint = jiraDataService.getActiveSprint();
        snapshotService.captureIfDue(sprint);
        return toDetail(sprint);
    }

    @GetMapping("/{sprintId}")
    @Operation(summary = "Get sprint details by ID")
    public ResponseEntity<SprintDetailResponse> getSprint(@PathVariable String sprintId) {
        if (sprintId == null || sprintId.isBlank()) throw new InvalidSprintIdException();
        Sprint sprint = jiraDataService.getSprint(sprintId);
        snapshotService.captureIfDue(sprint);
        return ResponseEntity.ok(toDetail(sprint));
    }

    @GetMapping("/{sprintId}/analysis")
    @Operation(summary = "Full sprint analysis with story-point metrics")
    public ResponseEntity<SprintAnalysisResponse> analyze(@PathVariable String sprintId) {
        if (sprintId == null || sprintId.isBlank()) throw new InvalidSprintIdException();
        return ResponseEntity.ok(metricsService.analyze(jiraDataService.getSprint(sprintId)));
    }

    @GetMapping("/{sprintId}/health")
    @Operation(summary = "Sprint health status with recommendations")
    public ResponseEntity<SprintHealthResponse> health(@PathVariable String sprintId) {
        if (sprintId == null || sprintId.isBlank()) throw new InvalidSprintIdException();
        return ResponseEntity.ok(metricsService.health(jiraDataService.getSprint(sprintId)));
    }

    @GetMapping("/{sprintId}/prediction")
    @Operation(summary = "AI-powered sprint completion prediction")
    public ResponseEntity<SprintPredictionResponse> predict(@PathVariable String sprintId) {
        if (sprintId == null || sprintId.isBlank()) throw new InvalidSprintIdException();
        return ResponseEntity.ok(aiAnalyzer.predict(jiraDataService.getSprint(sprintId)));
    }

    @GetMapping("/{sprintId}/risks")
    @Operation(summary = "Identify at-risk issues with explanations")
    public ResponseEntity<List<RiskItemResponse>> risks(@PathVariable String sprintId) {
        if (sprintId == null || sprintId.isBlank()) throw new InvalidSprintIdException();
        return ResponseEntity.ok(aiAnalyzer.identifyRisks(jiraDataService.getSprint(sprintId)));
    }

    @GetMapping("/{sprintId}/recommendations")
    @Operation(summary = "Task assignment recommendations for unassigned issues")
    public ResponseEntity<List<AssignmentRecommendationResponse>> recommendations(
            @PathVariable String sprintId) {
        if (sprintId == null || sprintId.isBlank()) throw new InvalidSprintIdException();
        return ResponseEntity.ok(
                aiAnalyzer.recommendAssignments(jiraDataService.getSprint(sprintId)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Clear the data cache and force a refresh from JIRA")
    public ResponseEntity<Void> refresh() {
        jiraDataService.invalidateCache();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{sprintId}/snapshots")
    @Operation(summary = "Get historical sprint snapshots")
    public ResponseEntity<List<SprintSnapshotResponse>> snapshots(@PathVariable String sprintId) {
        if (sprintId == null || sprintId.isBlank()) throw new InvalidSprintIdException();
        jiraDataService.getSprint(sprintId);
        return ResponseEntity.ok(snapshotService.history(sprintId, 30).stream().map(this::toSnapshot).toList());
    }

    @PostMapping("/{sprintId}/snapshots")
    @Operation(summary = "Capture a sprint snapshot")
    public ResponseEntity<SprintSnapshotResponse> captureSnapshot(@PathVariable String sprintId) {
        if (sprintId == null || sprintId.isBlank()) throw new InvalidSprintIdException();
        return ResponseEntity.ok(toSnapshot(snapshotService.capture(jiraDataService.getSprint(sprintId))));
    }

    private SprintSnapshotResponse toSnapshot(SprintSnapshot s) {
        return new SprintSnapshotResponse(s.id(), s.sprintId(), s.sprintName(), s.capturedAt(), s.totalIssues(),
                s.completedIssues(), s.inProgressIssues(), s.blockedIssues(), s.unassignedIssues(),
                s.totalStoryPoints(), s.completedStoryPoints(), s.completionRate(), s.healthStatus(),
                s.completionProbability(), s.trend());
    }

    private SprintSummaryResponse toSummary(Sprint s) {
        return new SprintSummaryResponse(s.id(), s.name(), s.state(), s.goal(),
                s.startDate(), s.endDate(), s.totalIssues(), s.completedIssues());
    }

    private SprintDetailResponse toDetail(Sprint s) {
        return new SprintDetailResponse(s.id(), s.name(), s.state(), s.goal(),
                s.startDate(), s.endDate(), s.completeDate(),
                s.totalIssues(), s.completedIssues(), s.inProgressIssues(),
                s.blockedIssues(), s.issues());
    }
}

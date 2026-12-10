package com.ablmvp.sprintassistant.snapshots;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SprintSnapshot(
        Long id,
        String sprintId,
        String sprintName,
        LocalDateTime capturedAt,
        int totalIssues,
        int completedIssues,
        int inProgressIssues,
        int blockedIssues,
        int unassignedIssues,
        BigDecimal totalStoryPoints,
        BigDecimal completedStoryPoints,
        BigDecimal completionRate,
        String healthStatus,
        BigDecimal completionProbability,
        String trend) {
}

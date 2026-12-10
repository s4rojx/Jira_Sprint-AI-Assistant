package com.ablmvp.sprintassistant.api.dto;

public record PredictionSignals(
        double paceRatio,
        double elapsedFraction,
        double blockedPenalty,
        double unassignedPenalty,
        String model,
        String explanation) {
}

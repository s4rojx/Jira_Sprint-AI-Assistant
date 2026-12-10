# Test Strategy and Viva Guide

## Test pyramid

1. **Unit tests:** mappers, pagination, metric calculations, prediction rules, snapshot repository.
2. **Integration tests:** WireMock Jira responses, HTTP status mapping, pagination, malformed data, and cache behavior.
3. **Frontend tests:** API recovery messages, metrics and chart fixtures, risk expansion, filters, drawer, snapshots, theme, navigation, accessible names, and recovery actions.
4. **System smoke tests:** health, SPA routes, Jira data loading, Docker health check, Kubernetes rollout, and NodePort response.
5. **Visual verification:** light/dark at 1440x900, 1024x768, 820x1180, 768x1024, 390x844, and 320px.

## Required evidence matrix

| Evidence | Capture |
|---|---|
| Jira board | Board with sprint, statuses, assignees, points, blocker |
| Overview | Live sprint telemetry and health |
| Analysis | Filters, workload, issue drawer |
| AI Insights | Forecast signals, risks, actions |
| Trends | Two or more snapshots and delta trajectory |
| Tests | Maven and frontend terminal output |
| CI/CD | Jenkins successful stages |
| Container | Docker image tag and health |
| Kubernetes | Pod, service, rollout, and NodePort |
| Collaboration | GitHub branches, commits, PR review, contribution history |

## Viva questions and explainable answers

**Why is Jira not duplicated in H2?** Jira is the system of record for current work. H2 is only for timestamped observations so history can be compared even when current Jira data changes.

**Why is the AI explainable?** The forecast exposes pace, elapsed fraction, blocker penalty, and unassigned penalty. A reviewer can reproduce the direction of the result instead of trusting an opaque label.

**Why a modular monolith?** It keeps the deployment small and reproducible for the ABL scope while preserving separable boundaries for testing and future extraction.

**How are credentials protected?** They are supplied through local `.env` or Kubernetes Secrets, never bundled in React, committed to Git, or copied into Docker build layers.

**What happens when Jira is unavailable?** The backend returns a structured 502-class error, the UI shows a recovery state, and existing snapshot history remains available for historical review.

**How does CI prevent broken delivery?** Jenkins validates tools, runs backend and frontend tests, builds the JAR and image, scans dependencies, deploys, waits for rollout, and performs API/UI smoke checks.

## Individual contribution record

Before submission, replace this table with real names, USNs, commits, and reviewed pull requests.

| Member | Responsibility | Evidence |
|---|---|---|
| Name and USN | Backend/Jira integration | commits, tests, API demo |
| Name and USN | Frontend/UX | components, screenshots, accessibility test |
| Name and USN | CI/CD/Docker/Kubernetes | Jenkins, image, rollout evidence |
| Name and USN | Documentation/testing | SRS/SDS, test matrix, report |

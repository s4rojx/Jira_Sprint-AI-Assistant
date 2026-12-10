# Software Design Specification

## 1 Backend component design

| Component | Responsibility |
|---|---|
| `JiraAgileApiClient` | Performs Jira Agile REST calls, pagination, URL encoding, status handling, timeout policy, and safe retries. |
| `JiraDataService` | Coordinates live data and cache invalidation. |
| Mappers | Convert Jira JSON into stable domain records and tolerate optional date fields. |
| `SprintMetricsService` | Derives counts, points, completion rate, workload, and health inputs. |
| `SprintAIAnalyzer` | Produces deterministic forecast, risk items, and assignment suggestions. |
| `SprintSnapshotService` | Captures and queries historical observations. |
| Controllers | Expose documented REST resources and validate identifiers. |
| `ApiExceptionHandler` | Maps integration and validation failures to structured responses. |

## 2 Frontend component design

The shell owns navigation, theme state, sprint selection, loading, error, and refresh behavior. Pages compose official shadcn primitives from `src/components/ui/`, a shared chart wrapper, and domain-specific composites. Domain data is loaded through `useSprintWorkspace`, which prevents stale responses from overwriting current selection state.

## 3 Data model

Core records are `SprintSummary`, `SprintDetail`, `Issue`, `SprintAnalysis`, `SprintHealth`, `SprintPrediction`, `PredictionSignals`, `RiskItem`, `AssignmentRecommendation`, and `SprintSnapshot`. The frontend TypeScript types mirror the Java response records so the API boundary remains explicit.

## 4 API contract summary

| Method | Resource | Purpose |
|---|---|---|
| GET | `/api/v1/sprints` | List configured-board sprints |
| GET | `/api/v1/sprints/active` | Resolve the active sprint |
| GET | `/api/v1/sprints/{id}` | Load sprint detail and issues |
| GET | `/api/v1/sprints/{id}/analysis` | Load derived metrics |
| GET | `/api/v1/sprints/{id}/health` | Load health and recommendations |
| GET | `/api/v1/sprints/{id}/prediction` | Load forecast and signals |
| GET | `/api/v1/sprints/{id}/risks` | Load risk records |
| GET | `/api/v1/sprints/{id}/recommendations` | Load assignment suggestions |
| POST | `/api/v1/sprints/refresh` | Clear current Jira cache |
| GET | `/api/v1/sprints/{id}/snapshots` | Load newest-first history |
| POST | `/api/v1/sprints/{id}/snapshots` | Capture one observation |

## 5 Prediction approach

The prediction is a transparent heuristic. It compares completed work with elapsed sprint time, applies penalties for blockers and unassigned active work, and emits the component signals used to reach the probability and health classification. This is intentionally safer for a classroom demo than an unexplained black-box score.

## 6 Failure handling

Integration failures preserve the upstream HTTP class where possible and become structured API errors. The frontend distinguishes network, not-found, and server-side failures and provides a retry path. No page substitutes invented Jira records for a failed request.

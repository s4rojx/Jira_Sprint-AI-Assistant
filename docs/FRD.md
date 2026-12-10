# Functional Requirements and User Flows

## 1 Primary user journey

1. The team creates or selects a Jira Scrum board.
2. Sprintmate receives the site URL, email, API token, project key, and board ID through environment configuration.
3. The user opens the Overview route.
4. Sprintmate lists sprints, selects the active sprint, and loads the workspace data.
5. The user reviews health, completion, blockers, pace, and focus recommendations.
6. The user opens Sprint Analysis to filter and inspect specific issues.
7. The user opens AI Insights to understand the prediction and risk causes.
8. The user opens Delivery Trends to compare snapshots and capture another observation.

## 2 Feature behavior

### Overview

The page displays the current sprint name, goal, state, date range, health status, completion, issue KPIs, story-point progress, delivery burn-up, focus signals, and top assignment suggestions. If Jira is unavailable, the page keeps the error understandable and offers recovery; historical snapshot routes remain conceptually separate from live Jira state.

### Sprint Analysis

The page displays workload by owner, identified risks, and an issue explorer. Search matches issue key, summary, or assignee. Status and priority filters are composable. Each issue row is keyboard focusable and opens a detail drawer showing issue facts and labels.

### AI Insights

The page displays completion probability, trend, days remaining, model/signal explanation, severity-grouped risks, suggested actions, and assignment confidence. The feature is heuristic and deterministic; the UI must never imply a trained model when the backend used a rule-based analysis.

### Delivery Trends

The page displays latest-versus-previous deltas, completion/confidence trajectory, issue flow composition, and a reverse chronological snapshot timeline. Capture must surface a recoverable error rather than silently failing.

## 3 Error behavior

| Condition | User-visible behavior |
|---|---|
| Invalid Jira credentials | Connection issue banner with actionable configuration message |
| Jira rate limit or server error | Retryable error; no fabricated metrics |
| Empty sprint list | Empty state explaining that a board/sprint is required |
| Null story points or dates | Safe fallback values and no broken chart geometry |
| Snapshot capture failure | Inline error with retry action |
| Mobile navigation open | Focusable drawer with explicit open/close labels |

## 4 Roles and permissions

Sprintmate uses the permissions of the configured Jira account. The account needs permission to browse the project and board and read sprint and issue data. Credentials are never stored in frontend code, Dockerfile layers, Git, or screenshots.

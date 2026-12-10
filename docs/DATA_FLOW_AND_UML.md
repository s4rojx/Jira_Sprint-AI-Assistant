# Data Flow and UML Design

## Context diagram

```mermaid
flowchart LR
  Team[Student team] -->|credentials and browser actions| Sprintmate[Sprintmate]
  Sprintmate -->|REST read requests| Jira[Jira Cloud]
  Jira -->|sprints and issues| Sprintmate
  Sprintmate -->|health, forecast, risks, trends| Team
  Sprintmate -->|build and deployment status| DevOps[Jenkins Docker Kubernetes]
```

## Level one data flow

```mermaid
flowchart TD
  A[Browser] --> B[SPA shell]
  B --> C[REST controller]
  C --> D[Jira data service]
  D --> E{Cache hit?}
  E -->|yes| F[Cached domain data]
  E -->|no| G[Jira API client]
  G --> H[Jira Cloud]
  H --> I[Jira mapper]
  I --> J[Domain sprint]
  J --> K[Metrics and AI analysis]
  K --> L[API DTOs]
  L --> A
  J --> M[Snapshot service]
  M --> N[H2 repository]
```

## Sequence: overview load

```mermaid
sequenceDiagram
  actor User
  participant UI as React shell
  participant API as Sprint API
  participant Service as Jira data service
  participant Jira as Jira Cloud
  participant DB as H2 snapshots
  User->>UI: Open Overview
  UI->>API: GET /sprints
  API->>Service: listSprints()
  Service->>Jira: list board sprints
  Jira-->>Service: paginated sprint JSON
  Service-->>API: SprintSummary list
  API-->>UI: sprint list
  UI->>API: GET sprint, analysis, health, prediction, risks, recommendations
  API->>Service: getSprint(id)
  Service->>Jira: sprint and issue requests
  Jira-->>Service: issue JSON
  Service->>DB: capture snapshot if due
  API-->>UI: workspace DTOs
  UI-->>User: overview telemetry
```

## Deployment diagram

```mermaid
flowchart LR
  Browser --> Svc[NodePort service]
  Svc --> Pod[Spring Boot pod]
  Pod --> PVC[H2 PVC]
  Pod --> Jira[Jira Cloud]
  Jenkins --> Deploy[Kubernetes API]
  Deploy --> Pod
```

## Traceability matrix

| Requirement | Design element | Implementation evidence | Verification |
|---|---|---|---|
| FR-01 | Jira client and sprint API | `JiraAgileApiClient`, `SprintApiController` | Jira integration tests and live sprint load |
| FR-04 | Metrics service | `SprintMetricsService`, Overview/Analysis | unit tests and UI review |
| FR-06 | Analyzer | `SprintAIAnalyzer`, AI Insights | analyzer tests and signal display |
| FR-12 | Snapshot service/repository | `snapshots` package, Trends | repository tests and repeated capture |
| NFR-01 | env/Secret configuration | `.env.example`, Kubernetes Secret template | secret scan and review |
| NFR-06 | responsive shell | `styles.css`, mobile nav | viewport matrix |
| NFR-08 | Maven frontend plugin | `pom.xml`, Dockerfile | Maven package and Docker build |

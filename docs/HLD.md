# High Level Design

## 1 Architecture overview

Sprintmate is a modular monolith with a React single-page frontend packaged inside a Spring Boot executable JAR. The design keeps deployment simple for an ABL project while maintaining explicit boundaries that can be explained and tested.

```mermaid
flowchart LR
  User[Team member or evaluator] --> UI[React Sprintmate frontend]
  UI --> API[Spring Boot REST API]
  API --> Cache[Caffeine live-data cache]
  API --> Jira[Jira Cloud REST API]
  API --> Metrics[Metrics and health services]
  API --> AI[Explainable prediction and risk services]
  API --> Snap[Snapshot service]
  Snap --> H2[(File-backed H2)]
  API --> Act[Actuator and OpenAPI]
```

## 2 Logical layers

| Layer | Responsibility |
|---|---|
| Presentation | React routes, shadcn primitives, charts, filters, recovery states |
| API | REST contracts, validation, error mapping, SPA serving |
| Application | Jira orchestration, metrics, health, prediction, recommendation, snapshot use cases |
| Integration | Jira HTTP client, pagination, authentication, date mapping, retries |
| Persistence | H2 snapshot repository and schema |
| Delivery | Maven, Jenkins, Docker, Kubernetes |

## 3 Major design decisions

1. **Jira remains authoritative.** Sprintmate does not duplicate Jira as a transactional database.
2. **Snapshots are append-oriented.** They preserve historical evidence without pretending to be live Jira state.
3. **Prediction is explainable.** Signals such as pace, elapsed fraction, blockers, and unassigned work are visible.
4. **Modular monolith over microservices.** The project size and classroom deployment benefit from one artifact and one runtime.
5. **Source-owned UI primitives.** shadcn/ui components are copied into the repository and styled through shared tokens.
6. **Deployment is reproducible.** Maven controls the frontend build; Docker and Jenkins repeat the same package path.

## 4 Deployment topology

```mermaid
flowchart TB
  Git[GitHub repository] --> Jenkins[Jenkins pipeline]
  Jenkins --> Maven[Maven tests and package]
  Jenkins --> Frontend[npm test and Vite build]
  Jenkins --> Image[Versioned Docker image]
  Image --> K8s[Kubernetes Deployment]
  K8s --> Pod[Spring Boot pod UID 1001]
  Pod --> PVC[(H2 snapshot PVC)]
  Pod --> Jira[Jira Cloud]
  User --> NodePort[NodePort service]
  NodePort --> Pod
```

## 5 Trust boundaries

- Browser to backend: local or cluster network; browser never sees Jira secrets.
- Backend to Jira: authenticated outbound REST calls.
- Jenkins to Kubernetes: protected pipeline credentials and cluster context.
- Pod to snapshot storage: mounted PVC with non-root filesystem permissions.

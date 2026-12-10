# Software Requirements Specification

## 1 Introduction

Sprintmate is a web application that converts Jira sprint data into an explainable delivery view for student software teams, project mentors, and sprint facilitators. It reduces the effort required to inspect sprint scope, ownership, blockers, delivery pace, risk, and historical change. Jira remains the system of record; Sprintmate adds analysis, prediction, recommendations, and persisted snapshots.

This specification is written for the ABL activity and covers the demonstrable product baseline, not a hypothetical enterprise platform.

## 2 Problem statement

Jira contains the raw sprint information, but a team still has to manually assemble answers to practical questions: Are we on pace? Which work is blocked? Who owns too much or too little work? Which issues are stale? What changed since the last review? Sprintmate provides one evidence-led workspace for those decisions while preserving a direct link to Jira data.

## 3 Objectives

| ID | Objective | Measure of success |
|---|---|---|
| O1 | Connect to Jira Cloud securely | Valid Jira credentials return sprint and issue data without exposing the token |
| O2 | Explain current sprint health | Overview shows scope, completion, blockers, pace, and recommendations |
| O3 | Support issue-level investigation | Analysis page filters issues and opens accessible detail inspection |
| O4 | Provide explainable AI assistance | Prediction exposes probability, trend, signals, risks, and actions |
| O5 | Preserve historical context | Snapshot capture and trend views compare repeated observations |
| O6 | Demonstrate DevOps practice | Git, Jenkins, Maven, frontend build, Docker, and Kubernetes are documented and repeatable |

## 4 Stakeholders and users

| Stakeholder | Need |
|---|---|
| Student development team | Shared understanding of sprint progress and ownership |
| Scrum facilitator | Fast stand-up and review signals |
| Faculty evaluator | Explainable design, evidence, and technical understanding |
| Project maintainer | Repeatable build, test, deploy, and recovery workflow |
| Jira administrator | Safe, read-oriented integration using scoped account permissions |

## 5 Scope

### In scope

- Jira Cloud authentication using email plus API token.
- Sprint listing, active sprint fallback, sprint detail, and issue retrieval.
- Pagination, URL encoding, timeouts, retries, malformed-response handling, and structured errors.
- Sprint metrics: issue counts, story points, completion, workload, blockers, unassigned work, and risk.
- Explainable heuristic prediction and assignment recommendations.
- Snapshot persistence in H2 and historical trends.
- Responsive light/dark frontend with four routes: Overview, Sprint Analysis, AI Insights, Delivery Trends.
- Automated Maven/JUnit/WireMock testing, frontend type-check/build/test, Docker packaging, and Kubernetes deployment.

### Out of scope

- Replacing Jira issue editing or workflow administration.
- Training or serving a machine-learning model from private team data.
- Multi-tenant identity management, billing, and enterprise SSO.
- Real-time WebSocket synchronization; refresh and cache invalidation are used instead.

## 6 Functional requirements

| ID | Requirement |
|---|---|
| FR-01 | The system shall load a list of sprints from the configured Jira board. |
| FR-02 | The system shall select the active sprint when available and otherwise use a safe fallback. |
| FR-03 | The system shall retrieve sprint issues with pagination and preserve issue fields needed for analysis. |
| FR-04 | The system shall calculate completion, workload, blocker, unassigned, and story-point metrics. |
| FR-05 | The system shall classify sprint health as healthy, watch, or at risk with a reason. |
| FR-06 | The system shall expose an explainable completion prediction with signals and trend. |
| FR-07 | The system shall identify risks with severity, score, explanation, and affected issue. |
| FR-08 | The system shall propose assignments for suitable unassigned issues and explain each suggestion. |
| FR-09 | The system shall show an overview with four semantic KPIs and a delivery trajectory. |
| FR-10 | The system shall provide issue search and filters for status and priority and support keyboard detail inspection. |
| FR-11 | The system shall provide an AI insights view with signals, risks, actions, and confidence. |
| FR-12 | The system shall capture, persist, list, and compare timestamped sprint snapshots. |
| FR-13 | The system shall show understandable loading, empty, connection-error, and recovery states. |
| FR-14 | The system shall support light/dark theme switching and responsive navigation. |
| FR-15 | The system shall expose health and API documentation suitable for deployment verification. |

## 7 External interfaces

- Jira Cloud REST APIs for boards, sprints, issues, and project data.
- Browser interface through Spring Boot static resources.
- REST API under `/api/v1` for the frontend.
- Actuator health endpoint under `/actuator/health`.
- OpenAPI documentation under the configured Swagger route.
- Docker and Kubernetes runtime interfaces.

## 8 Acceptance criteria

The product is acceptable when a reviewer can configure a free Jira Cloud site, start the application, load real sprints, inspect all four routes, demonstrate an API failure and recovery, capture snapshots, run the test/build/package sequence, and explain the architecture and trade-offs without relying on undocumented behavior.

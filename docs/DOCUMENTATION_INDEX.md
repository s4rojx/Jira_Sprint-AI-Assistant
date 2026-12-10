# Sprintmate Project Documentation

This documentation set describes Sprintmate, an explainable Jira sprint operations assistant built for the Software Engineering and Project Management ABL activity. It maps the project to the brief's expectations: requirements analysis, system design, implementation, Jira-based planning, AI-assisted development, Git/GitHub collaboration, Jenkins CI, Docker, Kubernetes, testing, deployment, evidence, and viva explanation.

## Reading order

1. `SRS_COMPLETE.md` — problem, scope, users, functional requirements, and acceptance criteria.
2. `FRD.md` — user journeys, feature behavior, workflows, and UI-to-API behavior.
3. `NFR.md` — quality attributes, security, reliability, performance, accessibility, and operational constraints.
4. `HLD.md` — architecture, boundaries, deployment topology, and major design decisions.
5. `SDS_COMPLETE.md` — component design, data model, API contracts, algorithms, and error handling.
6. `DATA_FLOW_AND_UML.md` — context, data-flow, sequence, class, component, and deployment diagrams.
7. `TEST_AND_VIVA.md` — verification strategy, evidence plan, traceability, viva questions, and contribution proof.
8. `REPORT_20_PAGE_PLAN.md` — hard-copy report structure aligned to the faculty brief.

## Project facts

- Product: Sprintmate — Jira Sprint AI Assistant.
- Backend: Spring Boot, Java, REST, H2 snapshot persistence, Caffeine caching, WireMock tests.
- Frontend: React 18, TypeScript, Vite, Axios, Recharts, official Radix-based shadcn/ui primitives.
- Delivery: Maven package, Docker multi-stage image, Jenkins pipeline, Kubernetes Deployment, PVC, Secret, probes, and NodePort service.
- Source of truth: Jira Cloud for current work; Sprintmate's H2 snapshots for historical trend analysis.

## Evidence discipline

Replace every marked evidence placeholder before submission: team member names and USNs, repository URL, branch/PR references, Jenkins build number, Docker image digest, Kubernetes pod output, Jira screenshots, and final test screenshots. Do not present example output as actual evidence.

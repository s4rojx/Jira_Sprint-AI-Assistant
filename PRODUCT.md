# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Stack

Existing Spring Boot application with a React + TypeScript + Vite frontend, packaged as a single-origin application and deployed through Maven, Docker, Kubernetes, and Jenkins.

## Users

Primary users are Scrum Masters, project leads, and software-engineering students demonstrating project-management practice. They review a sprint during stand-up, inspect delivery risk, and prepare evidence for a project viva or assessment.

## Product Purpose

Sprintmate turns a Jira Scrum board into an explainable sprint-operations workspace. It helps a team see sprint health, progress, blockers, workload, risks, assignment suggestions, and historical delivery change without presenting itself as a Jira clone.

Success means a user can connect a Jira board, select a sprint, understand its current state within seconds, act on the most important blockers, and show a traceable delivery history during a demonstration.

## Positioning

The product's differentiator is explainable sprint telemetry: Jira remains the system of record, while Sprintmate adds transparent heuristics, risk reasoning, assignment recommendations, and timestamped snapshots for delivery evidence.

## Operating Context

The product is used against one configured Jira Scrum board. The normal ritual is: load or refresh sprint data, review overview health, inspect issues and workload, review forecast and risks, capture or review delivery snapshots, then discuss next actions in stand-up.

The application must remain useful when Jira is unavailable by showing clear recovery states and previously captured snapshot history where possible.

## Capabilities and Constraints

- Jira Agile API integration uses environment-configured base URL, email, API token, project key, board ID, timeouts, and cache TTL.
- REST endpoints provide sprint lists, sprint details, analysis, health, prediction, risks, recommendations, refresh, and snapshot capture/history.
- Prediction is deterministic and explainable; it is not presented as an opaque generative model.
- Snapshots are stored in embedded H2 by default and mounted at `/app/data` in Kubernetes.
- The frontend must preserve the existing API contracts, relative `/api` calls, Vite `dist/` output, Maven packaging, and single-origin Spring Boot deployment.
- The frontend must support light and dark themes, responsive desktop/mobile layouts, keyboard focus, loading, empty, error, and disabled states.
- Real Jira credentials, customer claims, production metrics, and screenshots must never be invented or committed.

## Brand Commitments

- Product name: Sprintmate.
- Direction: premium, classy, high-trust B2B analytics / engineering telemetry; closer to Linear, Vercel, or Datadog than a generic white SaaS template.
- Surface: warm soft off-white / milky ivory, calm hairline borders, tonal elevation, restrained blue accent, and no decorative AI gradients.
- Typography: considered sans typography with a restrained mono face for measurements and issue keys; tabular numerals for telemetry.
- The interface should feel quiet, precise, and operational rather than loud, playful, or marketing-led.

## Evidence on Hand

- Existing frontend and backend source under `src/main/frontend/` and `src/main/`.
- Jira API contracts and implementation in the Java backend.
- `docs/FRONTEND_REBUILD_GUIDE.md` as the authoritative rebuild specification for scope, contracts, and Step 0–6 execution.
- Existing SRS, SDS, demo script, test evidence, Jenkinsfile, Dockerfile, and Kubernetes manifests.
- No real Jira credentials are currently available in the repository.
- No confirmed production logo, customer imagery, testimonials, or external brand assets are available; do not fabricate them.

## Product Principles

1. Show the operational truth first: status, pace, blockers, and ownership.
2. Explain every forecast and recommendation in language a Scrum Master can challenge.
3. Make history and evidence first-class so the product demonstrates delivery change over time.
4. Prefer calm precision and readable density over decorative chrome.
5. Degrade honestly when Jira, Docker, Kubernetes, or historical data is unavailable.

## Accessibility & Inclusion

The web UI must support keyboard navigation, visible focus, semantic labels, readable contrast, responsive layouts, reduced motion, and controls large enough for touch use. Loading, error, empty, and disabled states must be understandable without relying on color alone.

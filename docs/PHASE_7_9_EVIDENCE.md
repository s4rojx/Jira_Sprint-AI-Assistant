# Phase 7–9 verification evidence

## Verified in this workspace

- Frontend `npm test`: 2 files, 4 tests passed.
- Frontend `npm run build`: TypeScript and Vite build passed.
- Maven suite: previously verified with 35 tests passing.
- Packaged route matrix: `/`, `/analysis`, `/insights`, and `/trends` returned HTTP 200.
- Configured local application: `/actuator/health` returned `UP`; `/api/v1/sprints` returned 2 live Jira sprints.
- Official Radix shadcn primitives are present under `src/main/frontend/src/components/ui/`.
- Dockerfile uses a multi-stage Maven/JRE build, non-root UID 1001, health check, and OCI revision/version labels.
- Kubernetes has namespace, Secret template, PVC, rolling update, probes, resource limits, and NodePort service.

## Not claimable without external infrastructure

- Jenkins execution requires a configured Jenkins agent, Docker daemon, Kubernetes context, and protected Jira credentials.
- Kubernetes rollout and NodePort verification require a live cluster.
- Taste headless visual checks require a working Chrome/Edge headless runtime; source/build checks are not a substitute for screenshots.
- Final viva screenshots and GitHub branch/PR/contribution evidence must be captured from the actual accounts used by the team.

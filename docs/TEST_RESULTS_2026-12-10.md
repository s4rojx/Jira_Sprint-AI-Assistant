# Verification Results — 2026-12-10

These are the results actually obtained in the shared workspace. No Jira token or secret is included.

| Verification | Command | Result |
|---|---|---|
| Frontend component/API tests | `npm test -- --reporter=verbose` | PASS — 3 files, 6 tests |
| Frontend production build | `npm run build` | PASS — TypeScript check and Vite bundle |
| Backend unit/integration/context suite | `mvn clean test -B` | PASS — 36 tests, 0 failures, 0 errors, 0 skipped |
| Live Jira data check | configured local `.env` | PASS previously — health UP and sprint list returned data; token withheld |
| Docker build | `docker build ...` | Requires Docker Desktop/daemon access on the host |
| Kubernetes rollout | Jenkins/Kubernetes stages | Requires a configured cluster and registry/image-loader |

Jenkins integration is now implemented in the repository pipeline. The first Jenkins run should use `DEPLOY_TO_K8S=false`; deployment is deliberately gated behind that parameter until the Jenkins agent and cluster are configured.

## Evidence locations

- Backend XML reports: `target/surefire-reports/`
- Frontend tests: `src/main/frontend/src/test/`
- Frontend bundle: `src/main/frontend/dist/`
- CI/CD pipeline: `Jenkinsfile`
- Deployment manifests: `kubernetes/`

The Docker and Kubernetes rows are intentionally not marked as passed because those depend on external services that are not available to this workspace session.

# Sprintmate Test Strategy

This is the verification model used for the project. It separates fast deterministic checks from tests that require a running service or external infrastructure.

| Layer | Scope | Tool | External Jira required? | CI gate |
|---|---|---|---:|---:|
| Static/type | Java compilation, TypeScript types, dependency audit | Maven, `tsc`, npm audit | No | Blocking |
| Unit | Mappers, metrics, prediction heuristics, snapshot repository | JUnit 5, Mockito, H2 | No | Blocking |
| Integration | Jira HTTP contract, pagination, retries, error mapping | WireMock + JUnit | No | Blocking |
| API functional | Controller status codes, JSON contracts, error responses | Spring MockMvc | No | Blocking |
| Component | Filters, risk expansion, drawer, theme/accessibility states | Vitest + Testing Library | No | Blocking |
| System/E2E | Browser navigation and real API recovery | Playwright (when configured) | No for mocked run; yes for live demo | Release |
| Smoke | Health endpoint and SPA served from packaged JAR/container | curl/wget + Kubernetes | No for local; cluster required in Jenkins | Release |
| Security/dependency | High/Critical dependency and image vulnerabilities | npm audit, Trivy | No | Blocking when scanner exists |
| Acceptance | Jira data, trends after repeated refresh, explainable insights | Manual viva checklist | Yes | Release |

## Required commands

```powershell
npm --prefix src/main/frontend test
npm --prefix src/main/frontend run build
mvn clean test -B
mvn package -DskipTests -B
```

The full evidence file must contain the actual date, command, exit code, test count, and report paths. Screenshots or Kubernetes output must never be described as completed until captured from the real environment.

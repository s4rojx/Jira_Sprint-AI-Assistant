# Frontend Rebuild & Codex Execution Guide
## JIRA Sprint AI Assistant (Sprintmate)

**Course:** Software Engineering & Project Management (S5CCS02), 2026–27 ODD SEM  
**Version:** 1.0  
**Date:** December 2026

---

## 1. Feasibility Verdict & Rebuild Scope

**Verdict: Yes — 100% possible.** The entire React application under `src/main/frontend/` can be deleted and rebuilt from scratch using a modern design system and visualization stack without altering any backend business logic, JIRA mapping, AI heuristics, snapshot persistence, or Java unit/integration tests.

### 1.1 Why Backend Logic Remains Untouched
- **Zero Java-to-frontend code coupling:** No source file under `src/main/java/com/ablmvp/sprintassistant/**` or `src/test/java/**` references `src/main/frontend/`.
- **Test isolation:** `SprintAssistantApplicationTests.contextLoads()` mocks `JiraRestClient`/`JiraAgileApiClient` and does not request static assets or `index.html`.
- **Clean static boundary:** `src/main/resources/` contains only `application.properties` (no checked-in `static/` or `templates/` directory). Maven copies `src/main/frontend/dist/` into `target/classes/static/` only at package time.
- **Purely UI vs. contract-bound elements:** Everything visual (`index.html`, `src/styles.css`, Tailwind setup, sidebar/topbar shell, theme switcher, page layout, `ui.tsx`, Recharts stubs, tables, cards, and client-side filtering/sorting/derived charts) is freely replaceable. Only the build output location (`dist/`), `package-lock.json`, HTML `"Sprintmate"` marker, Vite `/api` proxy, SPA entry routes, and `/api/v1/sprints/**` REST DTO contracts are coupled to the backend and CI pipeline.

### 1.2 Recommended Backend Route Adjustment (`SpaController.java`)
- **Current state:** `src/main/java/com/ablmvp/sprintassistant/api/SpaController.java` maps only `@GetMapping({"/", "/analysis", "/insights"})` to `"forward:/index.html"`.
- **Existing gap:** `/trends` is already a live React Router route in `src/main/frontend/src/App.tsx`, yet `SpaController.java` does not forward it. Hard-refreshing or bookmarking `/trends` (or any new SPA sub-route) returns a `404` JSON `ErrorResponse` via `ApiExceptionHandler.handleMissingResource` (`NoResourceFoundException`).
- **Recommendation:** Update `SpaController.java` to include `"/trends"` and any new SPA routes introduced during the rebuild (or add a non-API SPA fallback forwarder that excludes `/api/**`, `/actuator/**`, `/v3/api-docs/**`, and file-extension static asset requests). This keeps `BrowserRouter` URLs clean on direct reload. If modifying Java is explicitly deferred, `HashRouter` works without backend edits, though updating `SpaController.java` is strongly recommended.

---

## 2. Diagnosis: Why the Current UI Looks Like Generic White AI-Slop

An audit of `src/main/frontend/` reveals seven structural defects causing the washed-out, inconsistent, template-like appearance:

| Defect Area | Verified Root Cause in `src/main/frontend/` | Visible Symptom |
|---|---|---|
| **Unwired Tailwind toolchain** | `package.json` declares `tailwindcss` `3.4.16`, `postcss` `^8.5.33`, and `autoprefixer` `10.4.20` in `devDependencies`, but there is no Tailwind/PostCSS config, no `@tailwind` directives in `src/styles.css`, and zero utility classes in JSX. | Hand-rolled CSS drift across 472 lines with no shared design tokens or spacing scale. |
| **Two colliding CSS layers** | `src/styles.css` lines 1–332 define an Atlassian-inspired theme (`--blue: #1868db`, `--text: #172b4d`), then lines 343–472 tack on a `"Sprintmate command-center layer"` redefining `--blue: #155eef`, `--ink: #142033`, `--paper: #f7f8fa`, `--surface: #ffffff`, `--rule: #dfe4ea`, and `--shadow`. | Line 400 forces `.tone-purple .metric-icon` to blue, making *In progress* visually identical to *Total issues*; Recharts strokes remain hardcoded to `#1868db` and `#dfe1e6`. |
| **Broken dark mode (`[data-theme="dark"]`)** | Dark-mode overrides (lines 253–332) only update layer-1 variables (`--text`, `--panel`, `--soft`, `--line`) and legacy selectors; layer-2 variables (`--ink`, `--muted-ink`, `--paper`, `--surface`, `--surface-soft`, `--rule`) have **zero dark-mode overrides**. | `Trends.tsx` cards (`ui.tsx`) stay bright white `#ffffff`, `.model-grid` cards break contrast, `.prediction-hero` collapses against `var(--ink)`, and Recharts `<Tooltip>` relies on `!important` CSS hacks. |
| **Unloaded fonts & extreme scale clash** | `styles.css` requests `'DM Sans'` and `'Manrope'` with tight `-1px` / `-1.2px` tracking, yet neither `index.html` nor `styles.css` loads them. Un-overridden layer-1 elements stay at `8px`–`9px` (`health-reason`, `chart-legend`, `insight-line`, `action-list li`, `risk-details ul`, `recommendation-main p`, `table-count`) and `7px` (`.confidence span`). | System fallback fonts paired with unreadable micro-labels right next to oversized `28px`–`30px` layer-2 headings. |
| **Dead sidebar chrome & white voids** | `App.tsx` renders non-interactive filler (`.workspace-switch` chevron, `.profile` `···` menu, `.sidebar-tip` promo box, static `NEW` badge). Titles/goals repeat from breadcrumb → page header → hero. Rigid `min-height` rules (`metric-card: 148px`, `analysis-grid .panel: 234px`, `empty-board: 360px`) pad sparse panels. | Cluttered navigation chrome, redundant copy, and awkward vertical white voids. |
| **Isolated `ui.tsx` primitives** | `src/components/ui.tsx` (`Button`, `Card*`, `Badge`, `Progress`, `Divider`) is imported **only** by `Trends.tsx`, while `Dashboard.tsx`, `SprintAnalysis.tsx`, and `AIInsights.tsx` use legacy `.panel`, `.health-badge`, and `.primary-button` classes. | Visual discontinuity between `/trends` and the other three routes. |
| **Minimalist 2-scalar charts & low interactivity** | Only two Recharts charts exist (`CompletionChart` `PieChart` and `StoryPointBarChart` horizontal `BarChart`), each plotting only two scalars (`completed` vs. `remaining`) that duplicate adjacent numbers. Trajectory (`Trends`), workload (`SprintAnalysis`), and confidence (`AIInsights`) use crude CSS divs/gradients with no axes or tooltips. | `IssueTable` lacks search, filtering, sorting, or detail inspection; `RecommendationList` renders a dead `ArrowUpRight` icon; `Dashboard` hardcodes `"ACTIVE SPRINT"` for closed/future sprints; `Trends.capture()` lacks `catch` error handling. |

---

## 3. Functional Parity Checklist & Unused Backend DTO Opportunities

### 3.1 Functional Parity Checklist (Must Preserve or Upgrade)

| Surface / Capability | Current Behavior & Data Flow | Rebuild Requirement & Upgrade |
|---|---|---|
| **Theme Persistence** | Reads/writes `localStorage` key `'sprintmate-theme'` (`light` / `dark`), sets `data-theme` on `<html>`. | Sync both `data-theme` and Tailwind `.dark` class; theme all pages, primitives, tooltips, and chart canvases/SVGs consistently. |
| **Initial Sprint Selection** | Calls `GET /api/v1/sprints`, attempts `GET /api/v1/sprints/active`, falls back to first sprint where `state.toLowerCase() === 'active'`, then `results[0]?.id`. | Preserve exact fallback chain; preserve active selection across refreshes if still present in sprint list. |
| **Topbar & Shell Actions** | `SprintSelector`, live Jira indicator dot, `Refresh` button (`POST /api/v1/sprints/refresh` → reload list → re-fetch sprint workspace → update timestamp), mobile nav drawer, global loading/error/empty states. | Keep all actions; fix `Dashboard` hardcoded `"ACTIVE SPRINT"` eyebrow to show dynamic `sprint.state` (`ACTIVE`, `CLOSED`, `FUTURE`); remove fake workspace switcher, `···` menu, tip card, and static `NEW` badge. |
| **Workspace Fetch Hook** | `useSprintWorkspace` fetches `sprint`, `analysis`, `health`, `prediction`, `risks`, `recommendations` in parallel (`Promise.all`) with stale-request cancellation. | Preserve parallel fetch and race-condition cancellation (via `AbortController` or query keying by `sprintId` + `refreshKey`). |
| **Overview (`/`, `*`)** | Sprint name, `HealthBadge`, goal, dates, state, completion %, `statusReason`, 4 KPIs (`totalIssues`, `completedIssues`, `inProgressIssues`, `blockedIssues`), `health.recommendations`, top-3 `recommendations` preview linking to `/insights`. | Upgrade from 2-scalar donut to multi-series delivery burn-up / status-and-type composition while keeping key KPIs above the fold on `1280×800` (`docs/SRS.md` NFR-03). |
| **Sprint Analysis (`/analysis`)** | Sprint header + `HealthBadge`, 4 KPIs (including `unassignedActiveIssues` and `completionRate`), committed/completed/remaining story points, `workloadByAssignee` list, paginated `IssueTable` (10/page). | Upgrade to stacked assignee workload chart (Count vs. Story Points toggle) and full interactive `@tanstack/react-table` issue explorer + slide-over detail sheet. |
| **AI Insights (`/insights`)** | Completion probability, `trend` (`AHEAD` / `ON_TRACK` / `BEHIND`), `daysRemaining`, `insights`, `bottlenecks`, `suggestedActions`, expandable `RiskList` (`factors`, `mitigations`, `riskScore`, `riskLevel`), 4-tile `prediction.signals` explainer, full `recommendations`. | Upgrade to theme-aware forecast hero with gauge, heuristic signal waterfall/contribution breakdown, risk quadrant scatter chart synced with risk accordion, and actionable assignment queue. |
| **Delivery Trends (`/trends`)** | `getSnapshots(sprintId)`, explicit `captureSnapshot(sprintId)` action, 4 delta stats (`latest` vs. `previous`), completion history bars, latest snapshot signal card, reverse-chronological snapshot timeline. | Add proper `catch` error handling to `captureSnapshot`; replace CSS bars with multi-series completion-vs-probability trajectory and stacked issue-flow charts. |

### 3.2 Unused & Omitted Backend DTO Fields (High-Value UI Opportunities)

The Java backend already serializes several rich fields that the old frontend either ignored in JSX or omitted entirely from `src/main/frontend/src/types/sprint.ts`:

| DTO / Domain Record | Field Name | JSON / TS Type | Old Frontend Status | Target UI Usage in Rebuild |
|---|---|---|---|---|
| `Issue` (`domain/Issue.java`) | `issueType` | `string \| null` | Typed in `sprint.ts`, never rendered | Type icon/badge in Issue Explorer, type distribution breakdown (`Story`, `Bug`, `Task`, `Sub-task`), type filter facet. |
| `Issue` | `reporter` | `string \| null` | Typed in `sprint.ts`, never rendered | Displayed in slide-over Issue Detail Sheet and optional reporter filter. |
| `Issue` | `labels` | `string[]` | Typed in `sprint.ts`, never rendered | Tag pills in Issue Detail Sheet, label chip column/filter, and label frequency cues. |
| `Issue` | `originalEstimate` | `number \| null` | **Omitted from `sprint.ts`** | Effort estimate vs. logged time comparison in Issue Detail Sheet (null-safe fallback when Jira time tracking is empty). |
| `Issue` | `remainingEstimate` | `number \| null` | **Omitted from `sprint.ts`** | Remaining work cue inside Issue Detail Sheet (null-safe). |
| `Issue` | `timeSpent` | `number \| null` | **Omitted from `sprint.ts`** | Logged effort progress indicator inside Issue Detail Sheet (null-safe). |
| `Issue` | `created` | `string \| null` | **Omitted from `sprint.ts`** | Creation timestamp & issue age calculation in Issue Detail Sheet and sortable table metadata. |
| `Issue` | `updated` | `string \| null` | **Omitted from `sprint.ts`** | Last-updated relative time, sortable column, and **"Stale > 3 days"** indicator (matches `SprintAIAnalyzer` risk rule for in-progress issues). |
| `Issue` | `resolutionDate` | `string \| null` | **Omitted from `sprint.ts`** | Enables client-side **daily completion burn-up chart** (`completedIssues` & `completedStoryPoints` resolved over sprint dates) without adding any backend endpoint. |
| `Issue` | `sprintId`, `sprintName` | `string \| null` | **Omitted from `sprint.ts`** | Cross-reference metadata in Issue Detail Sheet. |
| `SprintDetailResponse` | `completeDate` | `string \| null` | Typed in `sprint.ts`, never rendered | Actual completion date shown alongside `startDate`–`endDate` for closed sprints. |
| `SprintAnalysisResponse` | `identifiedRisks` | `string[]` | Typed in `sprint.ts`, never rendered | Top-level risk callout chips on `/analysis` linking directly to `/insights`. |
| `RiskItemResponse` | `assignee` | `string \| null` | Typed in `sprint.ts`, never rendered | Owner badge in Risk Quadrant & Risk Accordion, assignee risk filter, and explicit `"Unassigned"` highlight for unowned high-risk issues. |
| `SprintSnapshotResponse` | `inProgressIssues`, `unassignedIssues`, `totalStoryPoints`, `completedStoryPoints` | `number` | Partially used (`Trends.tsx` rendered only `completionRate` bars and 1 latest progress bar) | Multi-series stacked issue-flow chart (`completed`, `inProgress`, `blocked`, `unassigned`) and story-point burn-up across snapshots. |

---

## 4. Hard Backend, Build & CI/CD Contracts

The rebuilt `src/main/frontend/` directory **must** satisfy every contract below so local development, Maven builds, Jenkins CI, Docker images, and Kubernetes deployments continue passing without modification to the pipeline.

### 4.1 Build, Packaging & CI/CD Matrix

| System / File | Exact Contract | Mandatory Frontend Rule |
|---|---|---|
| **Maven (`pom.xml:124-169`)** | `frontend-maven-plugin` (`1.15.0`) runs in `generate-resources` (triggered by both `mvn test` and `mvn package`) with `workingDirectory=src/main/frontend`, `installDirectory=${project.build.directory}`, Node `v20.11.0`, and npm `10.2.4` (`install-node-and-npm` → `npm install` → `npm run build`). `maven-resources-plugin` (`copy-frontend`, phase `prepare-package`) copies `src/main/frontend/dist` to `target/classes/static` for `spring-boot-maven-plugin`. | `package.json` **must** define `"build"` outputting production static assets to `src/main/frontend/dist/`. All dependencies and build plugins **must** run cleanly on **Node `v20.11.0` and npm `10.2.4`** (avoid Node 22+-only syntax or heavy browser binary downloads during `npm install`). |
| **Jenkinsfile (`Jenkinsfile:19-64`)** | `Frontend Verification` runs `npm --prefix src/main/frontend ci && npm --prefix src/main/frontend run build`. `Smoke Test` runs `wget -qO- http://localhost:8080/actuator/health` and `wget -qO- http://localhost:8080/ \| grep -q "Sprintmate"`. | **1)** Commit a valid `src/main/frontend/package-lock.json` kept in sync with `package.json` (`npm ci` fails without it). **2)** `dist/index.html` **must** contain the literal string `"Sprintmate"` (for example in `<title>Sprintmate — Jira Sprint AI Assistant</title>`). *Note: Current `index.html:8` has `<title>Sprint Assistant</title>`, which fails this smoke test!* |
| **Docker (`Dockerfile`, `.dockerignore`)** | Stage 1 (`maven:3.9-eclipse-temurin-21`) runs `mvn clean package -DskipTests -B -q` (ignoring host `node_modules/` and `target/`); Stage 2 (`eclipse-temurin:21-jre-alpine`) runs `app.jar` on `:8080` as user `spring` (`uid 1001`) with `HEALTHCHECK` on `/actuator/health`. | Zero reliance on host-only env vars or prebuilt `node_modules/`; `npm install && npm run build` inside Maven must be fully reproducible inside the `maven:3.9-eclipse-temurin-21` container. |
| **Kubernetes (`kubernetes/*.yaml`, `scripts/deploy-local.sh`)** | Single-pod deployment on container port `8080` exposed via `NodePort :30080` (`service.yaml`), PVC `sprint-assistant-data` at `/app/data` (`pvc.yaml`), Secret `jira-credentials` (`secret.yaml`), and HTTP probes on `/actuator/health`. No separate frontend container or Ingress exists. | Single-origin serving from `:8080`. All API requests must be relative (`/api/v1/...`), with zero frontend environment variables required at runtime. |
| **Vite Dev Proxy & CORS (`vite.config.ts`)** | Backend defines **no `@CrossOrigin`**, no `WebMvcConfigurer` CORS rules, and no Spring Security. `application.properties` binds `server.port=8080`. | Keep `server.proxy: { '/api': 'http://localhost:8080' }` in `vite.config.ts` so `npm run dev` on `:5173` proxies API calls seamlessly without CORS errors. |
| **SPA Fallback (`SpaController.java`)** | `SpaController.forwardToFrontend()` currently maps only `{"/", "/analysis", "/insights"}` → `"forward:/index.html"`. | Add `"/trends"` (and any new SPA routes) or a non-API SPA catch-all mapping to `SpaController.java` if using `BrowserRouter`. |

### 4.2 Complete Backend REST API Inventory (`/api/v1/sprints`)

All 11 endpoints accept **no request bodies**. OpenAPI JSON is exposed at `GET /v3/api-docs` (`springdoc-openapi-starter-webmvc-api` `2.8.13`; Swagger UI is not bundled). Actuator exposes `/actuator/health`, `/actuator/info`, and `/actuator/metrics`. No WebSockets or SSE exist.

| # | Method & Path | Controller Method & Side Effects | Response DTO & Key Notes |
|---|---|---|---|
| 1 | `GET /api/v1/sprints` | `listSprints()` | `List<SprintSummaryResponse>`: `{ id, name, state, goal, startDate, endDate, totalIssues, completedIssues }`. *Caveat:* `JiraDataService.listSprints()` uses `JiraSprintMapper.mapBare`, so `totalIssues` and `completedIssues` are `0` in this list — never display list-item issue counts as real metrics. |
| 2 | `GET /api/v1/sprints/active` | `getActiveSprint()` (calls `snapshotService.captureIfDue` every 5 min) | `SprintDetailResponse`: `{ id, name, state, goal, startDate, endDate, completeDate, totalIssues, completedIssues, inProgressIssues, blockedIssues, issues: Issue[] }`. |
| 3 | `GET /api/v1/sprints/{sprintId}` | `getSprint(sprintId)` (calls `captureIfDue`) | `SprintDetailResponse` (same schema as above). |
| 4 | `GET /api/v1/sprints/{sprintId}/analysis` | `analyze(sprintId)` | `SprintAnalysisResponse`: `{ sprintId, sprintName, state, totalIssues, completedIssues, inProgressIssues, blockedIssues, unassignedActiveIssues, totalStoryPoints, completedStoryPoints, completionRate, workloadByAssignee: Record<string, number>, identifiedRisks: string[] }`. |
| 5 | `GET /api/v1/sprints/{sprintId}/health` | `health(sprintId)` | `SprintHealthResponse`: `{ sprintId, status, statusReason, completionRate, totalIssues, completedIssues, blockedIssues, recommendations: string[] }`. |
| 6 | `GET /api/v1/sprints/{sprintId}/prediction` | `predict(sprintId)` | `SprintPredictionResponse`: `{ sprintId, completionProbability, daysRemaining, trend, insights: string[], bottlenecks: string[], suggestedActions: string[], signals: { paceRatio, elapsedFraction, blockedPenalty, unassignedPenalty, model, explanation } }`. |
| 7 | `GET /api/v1/sprints/{sprintId}/risks` | `risks(sprintId)` | `List<RiskItemResponse>`: `{ issueKey, summary, assignee, riskScore, riskLevel, factors: string[], mitigations: string[] }`. |
| 8 | `GET /api/v1/sprints/{sprintId}/recommendations` | `recommendations(sprintId)` | `List<AssignmentRecommendationResponse>`: `{ issueKey, issueSummary, recommendedAssignee, reason, confidence }`. |
| 9 | `POST /api/v1/sprints/refresh` | `refresh()` (invalidates Caffeine `sprintListCache` & `sprintDetailCache`) | `204 No Content`. |
| 10 | `GET /api/v1/sprints/{sprintId}/snapshots` | `snapshots(sprintId)` (returns up to 30 snapshots, **newest-first**) | `List<SprintSnapshotResponse>`: `{ id, sprintId, sprintName, capturedAt, totalIssues, completedIssues, inProgressIssues, blockedIssues, unassignedIssues, totalStoryPoints, completedStoryPoints, completionRate, healthStatus, completionProbability, trend }`. |
| 11 | `POST /api/v1/sprints/{sprintId}/snapshots` | `captureSnapshot(sprintId)` | `SprintSnapshotResponse` (newly persisted H2 snapshot). |

### 4.3 Error Format, Date Serialization & Numeric Scale Caveats

- **Error response (`ApiExceptionHandler.java`, `ErrorResponse.java`):** All API failures return `{ "status": number, "message": string }` across `400` (blank/invalid `sprintId` or invalid params), `404` (`SprintNotFoundException` or `NoResourceFoundException`), `502` (`JiraApiException`), and `500` (unexpected server error). Preserve user-friendly handling for `ERR_NETWORK`, `404`, `502`, and server `message` extraction.
- **UTC ISO-8601 dates (`application.properties:20-21`):** `spring.jackson.serialization.write-dates-as-timestamps=false` and `spring.jackson.time-zone=UTC`. All `LocalDateTime` fields (`startDate`, `endDate`, `completeDate`, `created`, `updated`, `resolutionDate`, `capturedAt`) serialize as ISO-8601 strings; parse safely and handle `null` on every optional timestamp.
- **Critical `0–100` vs. `0–1` numeric scale split:**
  - **`0–100` percentage scale:** `SprintAnalysis.completionRate`, `SprintHealth.completionRate`, `SprintSnapshot.completionRate`. Render directly as `%` (never multiply by 100).
  - **`0–1` fractional scale:** `SprintPrediction.completionProbability` (clamped `0.05..0.98`), `SprintSnapshot.completionProbability`, `RiskItem.riskScore`, `AssignmentRecommendation.confidence`, `PredictionSignals.elapsedFraction`, `PredictionSignals.blockedPenalty`, `PredictionSignals.unassignedPenalty`. Multiply by `100` when displaying as `%`.
  - **`0–1` clamped pace ratio:** `PredictionSignals.paceRatio` is clamped in `[0.0, 1.0]` (`1.00` = on or ahead of linear pace, computed in `SprintAIAnalyzer` via `Math.min(1.0, completionRatio / Math.max(elapsedFraction, 0.01))` when `elapsedFraction > 0`, or `completionRatio` when `elapsedFraction <= 0`); format with two decimals (`toFixed(2)`).
- **Enum / string constants:** `SprintHealth.status` & `SprintSnapshot.healthStatus` (`HEALTHY`, `WATCH`, `AT_RISK`), `SprintPrediction.trend` & `SprintSnapshot.trend` (`AHEAD`, `ON_TRACK`, `BEHIND`), `RiskItem.riskLevel` (`HIGH`, `MEDIUM`, `LOW`), `Issue.statusCategory` (`Done`, `In Progress`, `To Do`), `SprintSummary.state` (`active`, `closed`, `future`).

---

## 5. Skill Strategy: Why `design-taste-frontend` Clashed & What Codex Stack to Use Instead

### 5.1 Why `.agents/skills/design-taste-frontend/` (`tasteskill 2.5.1`) Clashed

The installed `.agents/skills/design-taste-frontend/` (`tasteskill 2.5.1`) is a **marketing and company landing-page builder** calibrated for `figma.com` and `x.ai` — not a multi-route operational analytics dashboard.

1. **Incompatible structural house rules (`SKILL.md`, `references/layout-v4.md`, `sections.md`, `motion.md`):** Requires `body` to contain only a fixed `72px` header, `<main> > <section>` blocks sized to `calc(var(--h, 1) * 100svh)` (`--h: 1|2`) with a `1280px` `.wrap`, and a closing footer. It explicitly forbids sticky sidebars, modals/drawers, back-to-top controls, and dense multi-widget app shells.
2. **No data-visualization or data-grid guidance:** Its chart assets (`assets/components/fx-chart/`, `fx-bars/`) are single-series showcase widgets (*"A chart stays still"*, `motion.md`). It provides zero guidance for multi-series burn-up charts, stacked assignee workloads, risk quadrant scatter plots, or filterable/sortable tables.
3. **Failed local `.taste-skill/gate.json` run:** The untracked `.taste-skill/` directory records an aborted verification run (`build.json` targeting `http://127.0.0.1:5173/`, `kind: "software"`, `rounds: 3`; `gate.json` at `round: 0`, `status: "error"`): `copy-lint.mjs` reported `"the page showed no <main>, <section> or <h1> to lint"`, `consistency.mjs` crashed (`exit 1: Chrome exited early (4294930433)`), and `check.mjs` failed (`exit 2: Chrome did not start`). `gate.mjs` cannot validate a multi-route React SPA workspace and failed in the local Chrome environment.
4. **Empty UI component subdirectories in checkout:** While `library/palettes.json`, `library/type.json`, `references/`, `layout/`, `components/`, `icons/`, and `diagrams/` exist, all 20 `assets/ui/<name>/` fragment subdirectories (plus `_lab`, 21 empty subdirs total), all `assets/scenes/<id>/` subdirectories (plus `_demo`), and `assets/photos/img/` contain **0 files** (only 6 top-level files exist in `assets/ui/`).
5. **Claude-targeted hook metadata:** `SKILL.md` declares a Claude Code `hooks.Stop` script, whereas Codex discovers `.agents/skills/<name>/SKILL.md` hierarchically (`$CWD` up to repo root, plus user-global `~/.agents/skills/`) and uses `.codex/hooks.json` (absent in this repo).

### 5.2 What to Salvage vs. Ignore from `design-taste-frontend`

| Salvage (Tokens, Accessibility & Copy Discipline) | Explicitly Ignore (Landing-Page Grammar & Gate) |
|---|---|
| `library/palettes.json` & `library/type.json` (e.g., `cool-white-slate` / `white-link-blue` + `geist` [`Geist` + `Geist Mono`] or `instrument` [`Instrument Sans` + `DM Mono`]) | `100svh` section locking, `layout-v4.md` 1-section-per-screen rule, and bans on sidebars/drawers/modals |
| 90–95% neutral ground + restrained single primary accent + zero purple/violet AI gradients (`OKLCH` hue 270–330) | `scripts/start.mjs`, `deal.mjs`, and `assets/starter.html` / `system.css` marketing scaffolds |
| Minimum `13px` readable body/UI copy, `7:1` body / `4.5:1` muted contrast targets, and `tabular-nums` on all numeric telemetry | `scripts/gate.mjs`, `copy-lint.mjs`, `consistency.mjs`, and `assets/layout/check.mjs` |
| `references/copy-tells.md` crisp factual engineering microcopy (zero puffery like `"seamless"`, `"unlock"`, `"supercharge"`) | Any attempt to treat Sprintmate as a marketing page (`kind: "software"`) |
| `assets/components/fx-chart/` accessibility pattern (keyboard arrow/`Home`/`End` navigation, `aria-live` readout, visually hidden `sr-only` data table) & `references/perf.md` bundle discipline (`<= 4` font files, `CLS < 0.1`, zero horizontal overflow) | Empty `assets/ui/<name>/` folders |

### 5.3 Recommended Codex Skill & Frontend Tooling Stack

1. **Root `AGENTS.md` (and optional `src/main/frontend/AGENTS.md`):** Currently missing from the repo. Establishes standing rules for Codex on `pom.xml` (Node `v20.11.0` / npm `10.2.4`), `Jenkinsfile` (`package-lock.json` + literal `"Sprintmate"` in `dist/index.html`), `SpaController.java` forwarding, REST DTO/scale contracts, and explicitly instructs Codex **not** to apply `design-taste-frontend` layout rules or `gate.mjs`.
2. **Tailwind CSS + `shadcn/ui` (Radix UI primitives) + `shadcn` agent skill:** Wire Tailwind CSS cleanly with `shadcn/ui` (`Button`, `Card`, `Badge`, `Tabs`, `Select`, `Sheet`, `Tooltip`, `Progress`, `Input`, `Accordion`, `Table`) as the **single** primitive layer across all 4 routes. Install the official `shadcn` skill (`npx skills add shadcn-ui/ui@shadcn` or `npx skills add shadcn/ui`) so Codex reads `components.json` via `npx shadcn@latest info --json` and generates cohesive accessible components on the first pass. *(Verify Tailwind/shadcn versions stay compatible with Maven's Node `v20.11.0`.)*
3. **`@tanstack/react-table`:** Powers the upgraded Issue Explorer (`IssueTable`) with instant multi-field search, faceted filters, column sorting, pagination/density controls, and row selection feeding a slide-over `Sheet` detail drawer.
4. **Data Visualization Library — Apache ECharts (`echarts`) (Primary Recommendation) or Recharts + Visx (`@visx/visx`):**
   - **Recommended:** **Apache ECharts (`echarts`)** wrapped in a clean, theme-reactive React chart host (`ResizeObserver`, dynamic palette lookup from CSS variables so light/dark switching requires zero `!important` hacks, rich custom tooltips, SVG/Canvas rendering, and `aria-label` + `sr-only` data table fallbacks). ECharts natively delivers multi-series burn-ups with ideal pace reference lines, stacked horizontal workload bars, risk quadrant scatter plots, dual-axis trajectory charts, and radial probability gauges without custom layout math.
   - **Alternative:** **Recharts + `@visx/visx`** if you prefer pure React JSX primitives and want to reuse the `charts` manual chunk idiom in `vite.config.ts`. Whichever is chosen, update `vite.config.ts` `manualChunks` to split the charting library cleanly.
5. **UI & Dashboard Design Skills for Codex:**
   - **Repo-local `.agents/skills/sprint-dashboard-design/SKILL.md`:** Author a focused local skill encoding Sprintmate's telemetry tokens, `>=13px` type floor, light/dark parity checks, `1280×800` key-metrics fold requirement (`NFR-03`), and DTO-to-chart mappings.
   - **`ui-ux-pro-max`:** Install globally (`npm install -g ui-ux-pro-max-cli`) and initialize for Codex (`uipro init --ai codex`) to provide searchable SaaS dashboard palettes, typography, and UX anti-pattern rules.
   - **OpenAI `frontend-skill`:** Install in Codex via `$skill-installer frontend-skill` (or from `openai/plugins` / `openai/skills` via `$skill-installer`) for disciplined component composition and visual hierarchy.
6. **Real Browser Verification (`playwright` / `playwright-interactive` skill):**
   - Install OpenAI's Playwright skill via `$skill-installer` (`playwright` / `playwright-interactive`, ensuring `js_repl = true` in `~/.codex/config.toml` if using `playwright-interactive`).
   - Run verification against Vite (`:5173` with mocked `/api/v1/**` routes) and the compiled Spring Boot JAR (`:8080`) in **both light and dark themes** at `1440×900`, `1280×800`, and `390×844`.
   - *Build-safety note:* Avoid placing heavy Playwright browser-download hooks inside `src/main/frontend`'s `npm install` path (`pom.xml` & `Dockerfile` run `npm install` inside Maven/Docker). Keep Playwright execution in global CLI, the Playwright Codex skill, or `PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1` / separate script configuration so CI container builds remain fast.

---

## 6. Target Dashboard Architecture & Visualization Blueprint

### 6.1 Visual Direction: Precision Engineering Telemetry
- **Aesthetic posture:** Calm, high-signal engineering telemetry (Linear / Vercel / Datadog observability style) replacing soft white SaaS boxes.
- **Surfaces & elevation:** Use subtle 1px hairline borders (`1px solid var(--border)`) and crisp tonal background steps (`canvas` → `panel` → `muted inset`) rather than blurred shadows at rest.
- **Unified Light & Dark Token Architecture:** Every surface, border, text hierarchy, semantic badge (`HEALTHY`/`emerald`, `WATCH`/`amber`, `AT_RISK`/`rose`), and chart series reads from shared CSS custom properties defined for both `:root` (light) and `[data-theme="dark"]` / `.dark`. Never hardcode hex fills inside chart components.
- **Typography:** Properly load `Geist` + `Geist Mono` (or `Instrument Sans` + `DM Mono`) via at most 4 font files (`font-display: swap`). Enforce a strict `>= 13px` readable UI text floor (`12px` minimum only for dense uppercase table headers or micro-timestamps with high contrast), `tabular-nums` across all metrics/tables/charts, and `font-mono` for Jira issue keys (`PROJ-101`).
- **Clean Chrome:** Remove dead sidebar widgets (`.workspace-switch`, `.profile` `···`, `.sidebar-tip`, static `NEW` badge). Keep a compact navigation rail (collapsible on desktop, `Sheet` drawer on mobile) with the `Sprintmate` wordmark, 4 route links, and live connection/sprint context; keep a crisp topbar with `SprintSelector`, live data indicator, `Refresh` (plus last-synced timestamp), and `ThemeToggle`.

### 6.2 Route & Visualization Blueprint (Mapped to Existing DTOs)

| Route | Component / Widget | Exact DTO Source & Derived Computations | Chart / Interaction Type |
|---|---|---|---|
| **`/` (Overview)** | **Sprint Telemetry Header** | `sprint.name`, `sprint.state`, `sprint.goal`, `sprint.startDate`, `sprint.endDate`, `sprint.completeDate`, `health.status`, `health.statusReason` | Dynamic state pill (fixing `"ACTIVE SPRINT"` hardcoding), health badge, date span, concise reason banner. |
| **`/` (Overview)** | **4-Card KPI Strip** | `analysis.totalIssues`, `analysis.completedIssues`, `analysis.inProgressIssues`, `analysis.blockedIssues`, `analysis.unassignedActiveIssues`, `analysis.completionRate` | Distinct semantic tones (`neutral/blue`, `emerald`, `amber/sky`, `rose`), `tabular-nums`, visible above the fold at `1280×800`. |
| **`/` (Overview)** | **Sprint Delivery Burn-Up (Primary Chart)** | `sprint.issues` (`resolutionDate`, `storyPoints`, `statusCategory`), `sprint.startDate`, `sprint.endDate`, `analysis.totalStoryPoints` | Multi-series line/area chart plotting **cumulative completed story points & issues** across sprint days against a dashed **ideal linear pace line**. Graceful fallback to status-category breakdown if dates are missing. |
| **`/` (Overview)** | **Scope Composition & Next Steps** | `sprint.issues` (`statusCategory`, `issueType`), `health.recommendations`, `recommendations.slice(0, 3)` | Stacked horizontal status/type composition bar + numbered action checklist + top-3 assignment preview linking to `/insights` and `/analysis`. |
| **`/analysis` (Sprint Analysis)** | **Story Point & Effort Summary** | `analysis.totalStoryPoints`, `analysis.completedStoryPoints`, `analysis.completionRate`, `sprint.issues` (`statusCategory`, `priority`) | Multi-segment progress bar + breakdown by `statusCategory` and `priority` (`Highest`–`Lowest`). |
| **`/analysis` (Sprint Analysis)** | **Team Workload Matrix** | `sprint.issues` grouped by `assignee` (plus `"Unassigned"`), stacked by `statusCategory` (`Done`, `In Progress`, `To Do`, plus Blocked flag) and `analysis.workloadByAssignee` | **Stacked horizontal bar chart** with toggle between **Active/Total Issue Count** and **Story Points**; clicking a bar filters the Issue Explorer below. |
| **`/analysis` (Sprint Analysis)** | **Risk Summary Chips** | `analysis.identifiedRisks` | Alert strip summarizing identified sprint-level risks with direct link to `/insights`. |
| **`/analysis` (Sprint Analysis)** | **Interactive Issue Explorer** | Full `sprint.issues` (all 19 `Issue` fields) + cross-joined `risks` & `recommendations` by `issueKey` | `@tanstack/react-table` with text search (`key`/`summary`/`labels`), faceted filters (`statusCategory`, `priority`, `issueType`, `assignee`, `Blocked`, `Stale >3d` from `updated`), sortable columns, pagination, and **clickable row → Slide-over Issue Detail Sheet** (`reporter`, `labels`, `created`, `updated`, `resolutionDate`, `originalEstimate`, `remainingEstimate`, `timeSpent`, matching risk factors/mitigations). |
| **`/insights` (AI Insights)** | **Forecast Telemetry Hero** | `prediction.completionProbability` (`0–1` → `%`), `prediction.trend`, `prediction.daysRemaining`, `prediction.signals.model`, `prediction.signals.explanation` | Theme-aware dual-surface telemetry hero with SVG/ECharts radial arc gauge, trend pill, days remaining, and model badge. |
| **`/insights` (AI Insights)** | **Heuristic Signal Breakdown** | `prediction.signals` (`paceRatio`, `elapsedFraction`, `blockedPenalty`, `unassignedPenalty`) | Horizontal factor/waterfall bar chart showing positive pace vs. blocker/unassigned penalty deductions driving the `[0.05, 0.98]` probability clamp. |
| **`/insights` (AI Insights)** | **Risk Quadrant Matrix + Accordion** | `risks` (`issueKey`, `summary`, `assignee`, `riskScore`, `riskLevel`, `factors`, `mitigations`) joined with `sprint.issues` (`storyPoints`, `updated`) | **Scatter/Bubble chart** plotting `storyPoints` (X) vs. `riskScore * 100` (Y), colored by `riskLevel` (`HIGH`/`MEDIUM`/`LOW`), with interactive hover tooltip and click-to-highlight synced with the expandable **Risk Accordion** (rendering `assignee` + assignee filter). |
| **`/insights` (AI Insights)** | **Insights, Bottlenecks & Assignment Queue** | `prediction.insights`, `prediction.bottlenecks`, `prediction.suggestedActions`, `recommendations` (`issueKey`, `issueSummary`, `recommendedAssignee`, `reason`, `confidence`) | Structured cards + actionable assignment table/cards displaying `confidence * 100%` meter and clickable jump to issue details. |
| **`/trends` (Delivery Trends)** | **Snapshot Capture & Delta KPIs** | `GET/POST /api/v1/sprints/{id}/snapshots` (`latest` vs. `previous` snapshot) | Capture CTA with full `try/catch` error state + 4 delta KPI cards (`completionRate`, `completedIssues`, `blockedIssues`, `completionProbability * 100`). |
| **`/trends` (Delivery Trends)** | **Completion vs. Confidence Trajectory** | `SprintSnapshot[]` reversed chronologically (`capturedAt`, `completionRate`, `completionProbability`, `healthStatus`, `trend`, `completedStoryPoints`, `totalStoryPoints`) | **Dual-series line chart** (`completionRate` vs. `completionProbability * 100`) with horizontal threshold reference bands (`80%` healthy, `60%` watch) and rich tooltip. |
| **`/trends` (Delivery Trends)** | **Issue Flow Over Time + Timeline** | `SprintSnapshot[]` (`completedIssues`, `inProgressIssues`, `blockedIssues`, `unassignedIssues`, `capturedAt`, `healthStatus`, `trend`) | **Stacked area/column chart** showing status composition across captures + reverse-chronological snapshot timeline table. |

---

## 7. Phased Codex Execution Playbook

Follow these phases sequentially. Each Codex prompt template is written in natural language so Codex produces clean, verifiable increments without drifting into marketing-page anti-patterns.

### Step 0 — Workspace Hygiene, `AGENTS.md` & Skills Setup (Pre-Rebuild)
1. **Clean up legacy skill runtime files:** Remove the untracked `.taste-skill/` directory (and `.codex-docx-review/` if unused) so aborted `gate.mjs` state does not interfere with later checks.
2. **Create root `AGENTS.md`:** Document: (a) Maven `frontend-maven-plugin` Node `v20.11.0` / npm `10.2.4` and `dist/` output requirements; (b) `Jenkinsfile` `npm ci` (`package-lock.json` required) and literal `"Sprintmate"` substring requirement in `dist/index.html`; (c) `SpaController.java` forwarding rules; (d) `/api` Vite proxy and 11-endpoint DTO/scale rules (`completionRate` `0–100` vs. probabilities/scores/penalties `0–1`); and (e) explicit instruction **not** to use `.agents/skills/design-taste-frontend/` layout/gate rules (`100svh`, `gate.mjs`).
3. **Install Codex skills:**
   - Install `shadcn` skill: run `npx skills add shadcn-ui/ui@shadcn` (or `npx skills add shadcn/ui`).
   - Install `ui-ux-pro-max`: run `npm install -g ui-ux-pro-max-cli` then `uipro init --ai codex` at the repo root.
   - Install OpenAI `frontend-skill` and `playwright` (or `playwright-interactive`) via `$skill-installer` inside Codex.
   - Author `.agents/skills/sprint-dashboard-design/SKILL.md` documenting Sprintmate's telemetry aesthetic, typography floor (`>=13px`), `tabular-nums`, light/dark parity, and ECharts + TanStack Table standards.
4. **Update `SpaController.java` (recommended):** Add `"/trends"` (and any new SPA routes) to `@GetMapping` in `src/main/java/com/ablmvp/sprintassistant/api/SpaController.java` so direct browser navigation never hits `404`.

### Step 1 — Clean Removal & Vite + Tailwind + shadcn/ui Scaffold
Remove `src/main/frontend/` completely and scaffold a clean React + TypeScript + Vite + Tailwind + `shadcn/ui` workspace targeting Node `v20.11.0` / npm `10.2.4`, preserving `vite.config.ts` contracts (`dist/` output, `/api` → `http://localhost:8080` proxy) and embedding `"Sprintmate"` in `index.html`.

> **Codex Prompt Template (Step 1):**  
> Read `AGENTS.md`, `pom.xml`, `Jenkinsfile`, `docs/FRONTEND_REBUILD_GUIDE.md`, and `SpaController.java`. Delete `src/main/frontend/` completely and scaffold a fresh React 18 + TypeScript + Vite project in `src/main/frontend/` compatible with Node v20.11.0 and npm 10.2.4. Wire Tailwind CSS, PostCSS, `lucide-react`, `react-router-dom`, `axios`, `echarts`, `@tanstack/react-table`, and `shadcn/ui` (Radix primitives, `components.json` configured with a clean neutral/slate telemetry base). Preserve `vite.config.ts` `build.outDir: 'dist'`, `emptyOutDir: true`, manual vendor chunk splitting (`framework`, `charts`, `table`), and `server.proxy` forwarding `/api` to `http://localhost:8080`. Ensure `src/main/frontend/index.html` includes the literal word `"Sprintmate"` in `<title>`, loads at most 4 font files for `Geist` + `Geist Mono` (or `Instrument Sans` + `DM Mono`), and commit/generate a clean `package-lock.json`. Run `npm --prefix src/main/frontend run build` (which executes `tsc --noEmit && vite build`, or run `npm --prefix src/main/frontend exec -- tsc --noEmit`) to verify the scaffold compiles and builds cleanly.

### Step 2 — Unified Telemetry Tokens, Full DTO Types & App Shell
Implement the shared design-token CSS variables (both light and dark mode with zero layer collisions), complete TypeScript DTO definitions covering all 19 `Issue` fields and all 11 backend endpoints, the `sprintApi` client + `useSprintWorkspace` hook, and the clean responsive shell.

> **Codex Prompt Template (Step 2):**  
> Implement the unified light and dark design system tokens, TypeScript DTO contracts, API layer, and application shell in `src/main/frontend/src/`. Follow `docs/FRONTEND_REBUILD_GUIDE.md` Sections 3, 4.2–4.3, and 6.1: define complete TypeScript interfaces matching every backend Java record (`SprintSummary`, `Issue` including `originalEstimate`, `remainingEstimate`, `timeSpent`, `created`, `updated`, `resolutionDate`, `sprintId`, `sprintName`, `SprintDetail`, `SprintAnalysis`, `SprintHealth`, `SprintPrediction`, `PredictionSignals`, `RiskItem`, `AssignmentRecommendation`, `SprintSnapshot`, and `ErrorResponse`). Implement `sprintApi`, `getApiError`, and `useSprintWorkspace` with stale-response cancellation and explicit scale helpers distinguishing `0–100` `completionRate` from `0–1` probabilities/scores/penalties. Build the telemetry `AppShell` using `shadcn/ui` primitives: clean navigation rail (`/` Overview, `/analysis` Sprint analysis, `/insights` AI insights, `/trends` Delivery trends) with mobile `Sheet` drawer, zero dead placeholder chrome (no fake workspace switcher, `···` menu, promo tip, or `NEW` badge), topbar `SprintSelector` with active fallback logic, live connection indicator, `Refresh` button (`POST /api/v1/sprints/refresh`), `ThemeToggle` persisting `'sprintmate-theme'` and syncing both `data-theme` and `.dark` class, plus unified loading, alert-error, and empty-board states. Enforce `>= 13px` body text and `tabular-nums` throughout.

### Step 3 — Overview (`/`) & Sprint Analysis (`/analysis`) + Issue Explorer
Build the first two core pages with theme-aware ECharts visualizations, client-side resolution burn-up calculations, stacked workload breakdowns, and the interactive `@tanstack/react-table` Issue Explorer with slide-over detail drawer.

> **Codex Prompt Template (Step 3):**  
> Build a shared theme-reactive ECharts wrapper component (reading live CSS custom properties on theme change, ResizeObserver sizing, crisp tooltips, and `sr-only` accessible table fallback) and implement the Overview (`/`) and Sprint Analysis (`/analysis`) pages per `docs/FRONTEND_REBUILD_GUIDE.md` Section 6.2. On Overview: show dynamic `sprint.state` (do not hardcode `"ACTIVE SPRINT"`), sprint goal/dates (`startDate`, `endDate`, `completeDate`), `HealthBadge` + `statusReason`, 4 distinct semantic KPI cards visible above the fold at `1280×800`, a multi-series Sprint Delivery Burn-Up chart derived from `sprint.issues` (`resolutionDate`, `storyPoints`, `startDate`, `endDate`) with ideal pace line and clean fallback, a status/type composition breakdown, `health.recommendations`, and top-3 assignment previews. On Sprint Analysis: render story-point/priority composition, a stacked horizontal Team Workload Matrix (toggleable between issue count and story points, click-to-filter table), `analysis.identifiedRisks` callout chips, and a `@tanstack/react-table` Issue Explorer supporting text search, faceted filters (`statusCategory`, `priority`, `issueType`, `assignee`, `Blocked`, `Stale >3d` from `updated`), sorting, pagination, and a slide-over `Sheet` Issue Detail Drawer displaying all 19 `Issue` fields plus matching `RiskItem` and `AssignmentRecommendation` records. Verify TypeScript strict compilation and production Vite build.

### Step 4 — AI Insights (`/insights`) & Delivery Trends (`/trends`)
Implement the predictive intelligence page and historical snapshot trajectory page, completing full functional parity and fixing the missing `catch` handler on snapshot capture.

> **Codex Prompt Template (Step 4):**  
> Implement the AI Insights (`/insights`) and Delivery Trends (`/trends`) pages per `docs/FRONTEND_REBUILD_GUIDE.md` Section 6.2 using the shared `shadcn/ui` primitives and ECharts wrapper. On AI Insights: build a theme-aware Forecast Hero that renders cleanly in both light and dark modes with an arc gauge for `completionProbability`, `trend` badge, `daysRemaining`, `signals.model`, and `signals.explanation`; add a Heuristic Signal Breakdown chart plotting `paceRatio`, `elapsedFraction`, `blockedPenalty`, and `unassignedPenalty`; build an interactive Risk Quadrant scatter chart (`storyPoints` vs. `riskScore * 100`, colored by `riskLevel`) synchronized with an expandable Risk Accordion that displays `risk.assignee` and supports assignee filtering; and render `insights`, `bottlenecks`, `suggestedActions`, and full `recommendations` with confidence meters. On Delivery Trends: implement `getSnapshots` and `captureSnapshot` with proper `try/catch` error alerts, 4 period-over-period delta KPI cards (`latest` vs. `previous`), a dual-series Completion vs. Confidence Trajectory chart with `80%`/`60%` health reference bands, a stacked Issue Flow Over Time chart (`completedIssues`, `inProgressIssues`, `blockedIssues`, `unassignedIssues`), and the reverse-chronological snapshot timeline.

### Step 5 — Real Browser Verification (Playwright Light & Dark Matrix)
Use the Playwright skill against both the mocked Vite dev server (`:5173`) and live/packaged Spring Boot server (`:8080`) before declaring UI work complete.

> **Codex Prompt Template (Step 5):**  
> Using the Playwright skill/automation (kept outside Maven's `npm install` dependency tree so container builds do not download browsers), launch headless Chromium against the built frontend and verify all 4 routes (`/`, `/analysis`, `/insights`, `/trends`) in both `light` and `dark` themes across `1440×900`, `1280×800`, and `390×844` viewports using realistic mocked `/api/v1/sprints/**` fixtures covering `HEALTHY`, `WATCH`, and `AT_RISK` states, null `storyPoints`/`timetracking`/`resolutionDate`, empty snapshots, and `404`/`502` API errors. Assert: zero console errors or uncaught page exceptions, zero horizontal overflow (`scrollWidth <= innerWidth`), non-zero bounding boxes for every ECharts canvas/SVG, key Overview KPIs visible without scrolling at `1280×800`, working Issue Explorer filters + detail drawer, working Risk Accordion + Trends `captureSnapshot` error handling, and clean contrast/surface parity in dark mode (especially on `/trends` and `/insights`). Fix any visual or functional defect and re-verify.

### Step 6 — Maven, Jenkins CI Contract & Documentation Sync
Validate the complete Spring Boot + Maven + Jenkins verification path end-to-end and bring project specification docs up to date.

> **Codex Prompt Template (Step 6):**  
> Run the exact CI verification sequence from the repository root: `npm --prefix src/main/frontend ci`, `npm --prefix src/main/frontend run build`, `mvn clean test -B`, and `mvn package -DskipTests -B`. Confirm `target/classes/static/index.html` exists and contains the literal substring `"Sprintmate"`, start the packaged JAR (`java -jar target/sprint-assistant-*.jar`) or verify via integration checks that `GET /actuator/health` returns `HTTP 200` JSON (`status: "UP"`) and `GET /`, `GET /analysis`, `GET /insights`, and `GET /trends` all return `HTTP 200` HTML (not JSON `404`). Finally, update `docs/SRS.md` (`FR-12`) and `docs/SDS.md` (Section 7) to reflect the rebuilt 4-route frontend stack and chart libraries.


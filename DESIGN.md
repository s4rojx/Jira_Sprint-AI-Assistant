# Sprintmate Design System

<!-- impeccable:design-schema 1 -->

## Surface

Sprintmate is an Operate-mode web application for reviewing Jira sprint telemetry. The interface is designed for repeated stand-up use and for a clear project-viva demonstration.

## World

Warm paper and engineering instrumentation: a milky ivory ground, quiet hairline rules, tonal surfaces, measured blue interaction accents, green/amber/red semantic states, and a deep slate forecast surface. The old white SaaS chrome was replaced with a calmer operational workspace.

## Typography

- IBM Plex Sans for interface and explanatory copy.
- DM Mono for issue keys, telemetry values, model identifiers, and other measurements.
- Tabular numerals are used wherever values are compared.
- Body copy stays readable at 14px or above; compact labels are reserved for metadata and status vocabulary.

## Tokens

The source of truth is `src/main/frontend/src/styles.css`:

- `--paper`: warm ivory page ground.
- `--surface` / `--surface-soft`: tonal elevation without decorative blur.
- `--ink` / `--muted` / `--faint`: readable text hierarchy.
- `--rule`: calm hairline borders.
- `--blue`: primary action and navigation state.
- `--green`, `--warning`, `--danger`: semantic delivery states.

Each token has a dark-theme counterpart under `:root.dark`. Charts read the same semantic variables rather than owning independent palettes.

## Component language

The frontend uses local shadcn-compatible primitives (`Button`, `Card`, `Badge`, `Progress`, `Input`, `Select`, `EmptyState`) and a shared `ChartContainer`/`ChartLegend` wrapper around Recharts. The npm shadcn CLI was attempted but could not complete in the restricted environment; no claim is made that Radix packages or a remote registry were installed.

Sprintmate-specific composites are the forecast hero, delivery burn-up, issue explorer/detail drawer, signal breakdown, risk accordion, assignment queue, and snapshot timeline.

## Layout and interaction

- Fixed navigation rail on desktop; a focusable mobile drawer with scrim on narrow screens.
- One page heading followed by the operational content, with no promotional sidebar chrome.
- Cards are used for meaningful work surfaces, not as decorative icon tiles.
- All controls expose visible focus, labels, disabled states, loading states, and recovery actions.
- The main signature interaction is moving from an issue row into its detail drawer, then from evidence into the next action.

## Accessibility and responsive behavior

The layout is verified at 1440×900 and 390×844. Tables are horizontally safe, issue rows are keyboard focusable, the mobile navigation button exposes `aria-expanded`, and reduced-motion users receive shortened transitions.

## Intentional deviation

The Impeccable detector reports the warm ivory palette as a cream-palette anti-pattern. This is intentionally retained because the user explicitly pinned a warm, soft off-white / milky ivory background as a product requirement.

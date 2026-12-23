---
id: "001"
type: spec
status: draft
source: stories/001-s1-visit-count.md
agent: bmad-agent-pm
executor: claude-code-action
model: claude-sonnet-5-5
prompt: prompts/spec.md
prompt_revision: 34330d466208ec25bbd003fdd4a224746cb994ec
run: https://github.com/rutu-k/ai-factory-petclinic/actions/runs/51092903834
upstream_revision: a2abf6ec59b7de45def97a4a90f37108767dac38
---
# Spec 001: Visit summary on the owner details page

Inputs: intents/001-visit-summary.md and stories/001-s1 … 001-s4 (all merged at the upstream revision above).

## 1. Analysis (Mary)

### Assumptions
- A1. "Owner details page" is the existing `owners/ownerDetails` view; "pet row" is each row of the "Pets and Visits" table.
- A2. "Formatted like existing dates" means `yyyy-MM-dd`, as used for birth date and visit date on that page.
- A3. "A dash" is the ASCII hyphen `-`.
- A4. The summary is shown inside each pet's row, as an addition to the existing content; its visible labels are new text, defaulting to English like other labels on the page. Translations in the non-default message bundles are not required.
- A5. Visit count is the number of visits currently associated with the pet; no filtering by date (past/future).
- A6. Visits always have a date (the existing entity defaults it); a visit without a date is not a supported state.
- A7. Pets keep the ordering they have today; this feature does not define or change ordering.

### Risks
- R1. Visit ordering is not guaranteed in storage, so "last visit" must not rely on list position (story s2 AC1).
- R2. Adding a summary could disturb existing markup that tests or users rely on (mitigated by s3).
- R3. Per-pet visit access may cause extra queries (N+1) on lazily loaded data; page sizes are small, so accepted unless measured otherwise.
- R4. Docker-based Postgres integration tests may fail for environment reasons unrelated to this change.

### Cost drivers
- Small: one view change plus a small amount of summary logic and tests. No schema, dependency or configuration changes, so no infrastructure or licensing cost.

### Security / compliance
- Only data already shown on the page is derived (counts and a date); no new inputs, endpoints or personal data exposure.
- Rendered values must go through the template engine's standard escaping (no unescaped output).
- No new dependencies, so no new supply-chain surface.

### Open questions
None. Residual wording choices (A3, A4) are recorded as assumptions and can be changed in review.

## 2. Requirements (John)

### Functional
- FR-01. For each pet on the owner details page, the pet's row shall display the total number of that pet's visits.
- FR-02. A pet with no visits shall display a visit count of 0.
- FR-03. Each pet's count shall reflect only that pet's own visits.
- FR-04. For each pet with at least one visit, the row shall display the date of its most recent visit, determined from the visit dates and independent of storage or list order.
- FR-05. The last visit date shall be formatted `yyyy-MM-dd`, identical to existing dates on the page.
- FR-06. A pet with no visits shall display `-` in place of the last visit date.
- FR-07. Pets shall appear in the same order as before the feature.
- FR-08. All existing page content (owner info, pet details, visit list with date and description columns, Edit Pet and Add Visit links, Edit Owner and Add New Pet buttons) shall remain present and unchanged; the summary is the only addition.
- FR-09. An owner with no pets shall render without error and without any summary.

### Non-functional
- NFR-01. The feature shall work under the default in-memory configuration used by `./mvnw spring-boot:run` and the tests, with no extra configuration.
- NFR-02. No schema changes, no new dependencies, no changes to pom.xml, no changes to visit create/read/update/delete behaviour.
- NFR-03. Displayed values shall be output with standard template escaping.
- NFR-04. The existing test suite shall continue to pass unmodified (no existing test edited, disabled or deleted).
- NFR-05. New automated tests shall cover each acceptance criterion of stories s1–s3, including zero-visit and multi-visit cases, and `./mvnw -B -ntp verify` shall pass.

## 3. Traceability

| Story | AC | Requirement(s) |
|---|---|---|
| 001-s1 | 1 | FR-01 |
| 001-s1 | 2 | FR-02 |
| 001-s1 | 3 | FR-03 |
| 001-s2 | 1 | FR-04 |
| 001-s2 | 2 | FR-05 |
| 001-s2 | 3 | FR-06 |
| 001-s3 | 1 | FR-07 |
| 001-s3 | 2 | FR-08 |
| 001-s3 | 3 | FR-09 |
| 001-s4 | 1 | NFR-01, NFR-02 |
| 001-s4 | 2 | NFR-05 |
| 001-s4 | 3 | NFR-04, NFR-05 |
| Intent constraint: no new frameworks/deps | – | NFR-02 |
| Security (analysis) | – | NFR-03 |

## 4. Acceptance criteria
- AC-1 (FR-01, FR-03): a pet with 3 visits shows 3; with several pets each shows its own count.
- AC-2 (FR-02): a pet with no visits shows 0.
- AC-3 (FR-04): with visits stored in non-chronological order, the latest date is shown.
- AC-4 (FR-05): the date appears as `yyyy-MM-dd`.
- AC-5 (FR-06): a pet with no visits shows `-` instead of a date.
- AC-6 (FR-07, FR-08): pet order and all existing sections, columns and actions are unchanged.
- AC-7 (FR-09): an owner with no pets renders successfully with no summary.
- AC-8 (NFR-01–NFR-05): works in default config; new tests exist per criterion; `./mvnw -B -ntp verify` passes with the pre-existing suite intact.

## 5. Out of scope
- Visit CRUD changes, UI redesign, pagination, notifications (per intent).
- Translations of new labels into non-default locales (A4).
- Filtering visits by date, sorting changes, performance optimisation of data loading (R3).
- Architecture and implementation decisions (left to the plan stage).

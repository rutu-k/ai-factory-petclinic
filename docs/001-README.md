---
id: "001"
type: docs
status: draft
source: reviews/001-visit-summary.md
agent: bmad-agent-analyst
executor: claude-code-action
model: claude-sonnet-5-5
prompt: prompts/docs.md
prompt_revision: 34330d466208ec25bbd003fdd4a224746cb994ec
run: https://github.com/rutu-k/ai-factory-petclinic/actions/runs/51253710407
upstream_revision: 0ae9254564d3cbd194ef6e8c9fa039aa663a4c5a
---
# 001 Visit summary on the owner page: README

## Overview
The owner details page (`owners/ownerDetails`) shows, in each pet's row of the "Pets and Visits" table, two extra values:
- **Visits**: the number of visits the pet has (`0` when none).
- **Last Visit**: the date of the pet's most recent visit as `yyyy-MM-dd`, or `-` when the pet has no visits.

Nothing else on the page changes. An owner with no pets renders no summary. Last visit is the latest visit date, regardless of the order visits are stored in. A future-dated visit can therefore appear as "last" (no date filtering).

## Prerequisites
- JDK 17 or later (`java.version` is 17 in `pom.xml`).
- Maven is provided by the wrapper `./mvnw`.
- Docker with port 5432 free, only for the `PostgresIntegrationTests` that run as part of the test suite.
- No extra configuration, dependencies or schema changes are needed. The default in-memory database is used.

## Build, test and run
```
./mvnw -B -ntp test              # unit and integration tests
./mvnw spring-boot:run           # start the app with the default in-memory configuration
```
Open http://localhost:8080, use "Find owners", and open an owner. The count and last visit date appear under "Type" in each pet's left-hand column.

Review of this feature recorded 95 tests passing (`./mvnw -B -ntp test`). The new tests are in `src/test/java/org/springframework/samples/petclinic/owner/OwnerVisitSummaryTests.java`.

## Known limitations
- The labels `visitCount` ("Visits") and `lastVisitDate` ("Last Visit") are English text in all message bundles. The nine non-default bundles (de, es, fa, hi, ja, ko, pt, ru, tr) hold English placeholders until real translations are supplied. `messages_en.properties` is unchanged.
- The `-` placeholder is a literal in the template and is not localised.

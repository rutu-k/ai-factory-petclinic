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
# 001 Visit summary on the owner page: runbook

## Operate
There is nothing to configure or deploy separately. The feature ships with the application and works with the default, mysql and postgres profiles, because it reads only data already loaded for the page.

Start locally with `./mvnw spring-boot:run` and open an owner at `/owners/{id}`.

## Verify
- `./mvnw -B -ntp test` must pass. `OwnerVisitSummaryTests` covers the count, zero visits, out-of-order dates, date format, dash, pet order, preserved content and the no-pets case.
- Manually: an owner whose pet has visits shows "Visits" with the count and "Last Visit" with a `yyyy-MM-dd` date. A pet with no visits shows `0` and `-`.

## Troubleshoot
| Symptom | Likely cause and check |
|---|---|
| Labels show as `??visitCount_xx??` | The key is missing from the active locale bundle. Check `messages*.properties`. `I18nPropertiesSyncTest` should catch it. |
| Last Visit is a future date | Expected. Any visit date counts, including future ones (a new `Visit` defaults to tomorrow). |
| Last Visit is not the one at the bottom of the visit list | Expected. It is the maximum date, not the list position. |
| `PostgresIntegrationTests` fail | Usually Docker is unavailable or port 5432 is in use. These are environment issues, unrelated to this feature. Do not edit or disable the tests. |
| Page errors for an owner | Not expected from this feature: the getters are null-safe. Check the stack trace; the owner with no pets renders without a summary. |

## Roll back
The change is code and message keys only, with no data migration. To roll back, revert the merged implementation and tests changes (the commits for PR #8 and #9, which touch `Pet.java`, `ownerDetails.html` and the ten message bundles). No database changes need undoing.

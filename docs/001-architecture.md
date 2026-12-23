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
# 001 Visit summary on the owner page: architecture

## Design
The summary is derived, not stored. There is no new query, service, controller change, schema change or dependency.

```
Browser -> OwnerController.showOwner -> Owner (model) -> ownerDetails.html
                                          |                  |
                                  Owner.getPets()      per pet row:
                                          |             pet.visitCount
                                          v             pet.lastVisitDate
                                   Pet.getVisits()  <--  (Pet getters)
```

## Components
| File | Role |
|---|---|
| `owner/Pet.java` | New read-only getters `getVisitCount()` (`visits.size()`) and `getLastVisitDate()` (latest non-null `Visit` date, `null` if none). They are not persistent fields (JPA mapping uses field annotations), so the schema is unaffected. |
| `templates/owners/ownerDetails.html` | Adds two `<dt>/<dd>` pairs after "Type" in each pet row. The `<dd>` elements carry classes `visit-count` and `last-visit-date`. |
| `messages/messages*.properties` | New keys `visitCount` and `lastVisitDate` in the default bundle and the nine non-default bundles. They are needed because `I18nPropertiesSyncTest` requires every key in all bundles. |
| `OwnerController.java`, `Owner.java`, `Visit.java`, repositories | Unchanged. |

## Behaviour details
- Count: number of visits in the pet's `visits` set. Visits are loaded eagerly with the pet, so no extra queries are made.
- Last visit: the maximum date, computed independently of collection order. Null dates are ignored.
- Rendering: the date goes through `#temporals.format(..., 'yyyy-MM-dd')`, and `-` is shown when the date is null. All values are emitted with `th:text`, so they are escaped.
- Pet order is whatever `Owner.getPets()` already returns. Existing page content is untouched.

## Decisions
- Derive in `Pet`, not in the template or a new DTO, so the logic is unit-testable without rendering.
- Use `max` by date, not the last list element.
- Add placeholder English labels to all bundles to keep the existing i18n tests passing.
- Render the dash as a template literal.

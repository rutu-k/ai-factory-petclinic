---
id: "001-s2"
type: story
status: draft
source: intents/001-visit-summary.md
agent: bmad-agent-po
executor: claude-code-action
model: claude-sonnet-5-5
prompt: prompts/stories.md
prompt_revision: 34330d466208ec25bbd003fdd4a224746cb994ec
run: https://github.com/rutu-k/ai-factory-petclinic/actions/runs/51091520695
upstream_revision: 5082770a15ce38a22a5164b9c6eee11a7d6e8b8e
---
# Story 001-s2: Last visit date per pet

## User value
As an owner, I want to see the date of each pet's most recent visit, so that I know when it was last seen.

## Acceptance criteria
1. **Given** a pet with several visits on different dates, **when** the page is rendered, **then** the row shows the latest of those dates, regardless of the order the visits were stored in.
2. **Given** a pet with at least one visit, **when** the page is rendered, **then** the date is formatted the same way as existing dates on the page (e.g. the birth date).
3. **Given** a pet with no visits, **when** the page is rendered, **then** the row shows a dash instead of a date.

## Dependencies
Builds on the summary row introduced by s1 (can be reviewed independently once s1 is merged).

## Out of scope
Visit count (s1); any change to visit CRUD.

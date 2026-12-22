---
id: "001-s3"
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
# Story 001-s3: Existing ordering and layout unchanged

## User value
As an owner, I want the owner page to look and behave as before apart from the new summary, so that nothing familiar breaks.

## Acceptance criteria
1. **Given** an owner with multiple pets, **when** the page is rendered, **then** pets appear in the same order as before the feature.
2. **Given** the owner details page, **when** it is rendered, **then** the existing pet and visit sections, columns and actions (edit pet, add visit, etc.) are still present and the summary is the only addition.
3. **Given** an owner with no pets, **when** the page is rendered, **then** the page renders without error and without a summary.

## Dependencies
s1 and s2 (verifies their combined result).

## Out of scope
UI redesign, pagination, notifications, changes to visit CRUD.

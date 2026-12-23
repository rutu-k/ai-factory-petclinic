---
id: "001-s1"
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
# Story 001-s1: Visit count per pet

## User value
As an owner, I want to see how many times each of my pets has visited the clinic, so that I can gauge their visit history at a glance.

## Acceptance criteria
1. **Given** a pet with 3 visits on the owner details page, **when** the page is rendered, **then** that pet's row shows a visit count of 3.
2. **Given** a pet with no visits, **when** the page is rendered, **then** that pet's row shows a visit count of 0.
3. **Given** an owner with several pets with different numbers of visits, **when** the page is rendered, **then** each pet row shows its own count, not another pet's.

## Dependencies
None.

## Out of scope
Last visit date (s2); ordering/layout preservation (s3); test coverage (s4).

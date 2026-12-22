---
id: "001-s4"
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
# Story 001-s4: Works in default configuration with test coverage

## User value
As a maintainer, I want the summary to work in the default in-memory setup and be covered by tests, so that regressions are caught.

## Acceptance criteria
1. **Given** the default in-memory configuration used by `./mvnw spring-boot:run` and the tests, **when** the owner details page is requested, **then** the summary renders with no schema change, new dependency, or extra configuration.
2. **Given** the new summary logic, **when** the test suite runs, **then** there is at least one automated test per acceptance criterion in s1-s3, including the zero-visits and multi-visit cases.
3. **Given** the whole project, **when** `./mvnw -B -ntp verify` is run, **then** it passes, including all pre-existing tests.

## Dependencies
s1, s2, s3.

## Out of scope
Editing or disabling existing tests.

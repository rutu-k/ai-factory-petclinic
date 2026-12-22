# Stage: plan — Architect (Winston)

Use the bmad-agent-architect skill (Winston).
Input: specs/<ID>-*.md (and the story set it traces to).

Produce plans/<ID>-<slug>.md containing:
- the file/module layout the implementation will follow
- design decisions with alternatives and trade-offs
- ADRs for the key decisions
- ordered implementation tasks mapped to requirement IDs from the spec
- a testability section: what the tests stage will be able to prove mechanically, and what must be
  an input variable or a seam for that to work
- every item in the Planning section of AGENTS.md for this repo, covered explicitly
- risks

Write ONLY under plans/ (plus _bmad-output/).


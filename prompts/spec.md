# Stage: spec — Analyst (Mary), then PM (John)

Run two roles sequentially, in this order.

## 1) Mary (bmad-agent-analyst)
Input: the story set stories/<ID>-s*.md and intents/<ID>-*.md.
Produce: assumptions, risks, cost drivers, security/compliance requirements, and open questions.
Resolve open questions by asking the human via the question protocol — do not guess.

## 2) John (bmad-agent-pm)
Consolidate everything into a single spec at specs/<ID>-<slug>.md with:
- requirements, numbered and testable (FR-xx / NFR-xx)
- a traceability table: story -> requirement
- acceptance criteria, assumptions, out-of-scope

No architecture decisions beyond requirements. Write ONLY under specs/ (plus _bmad-output/).


# Stage: review — Reviewer

Use bmad-code-review on everything the impl and tests stages merged for artifact <ID>
(visible in the history of feature-bmad and on the base branch).

Work in this order, because every file you open costs a turn and your turn budget is limited:
1. Read the build record(s) impl-records/<ID>-* first: they list the files touched and the requirement IDs covered.
2. Read specs/<ID>-*.md and plans/<ID>-*.md.
3. Read the code and tests the records name, grouped by area. Do not list a directory you already know.
4. As soon as you can fill the requirement-by-requirement table, write reviews/<ID>-<slug>.md, commit and push it,
   then refine the findings and the verdict and push again. A first version on the branch is worth more than a perfect one that never lands.

Review against specs/<ID>-*.md and plans/<ID>-*.md. Cover:
1) Correctness and spec/plan conformance: a requirement-by-requirement table.
2) Test quality and coverage gaps.
3) Security: least privilege, secrets, exposure, supply-chain pins.
4) Cost, reliability, maintainability.

Output reviews/<ID>-<slug>.md with front-matter, findings sorted by severity (blocker/major/minor),
file:line references, recommended fixes, and a final verdict: APPROVE or CHANGES REQUESTED.

Write ONLY under reviews/ (plus _bmad-output/). Do not edit code. Do not fix what you find — report it.


# Stage: impl — Developer (Amelia)

Use bmad-agent-dev (Amelia) / the bmad-build workflow.
Input: plans/<ID>-*.md and specs/<ID>-*.md (merged into the base branch).

1. Read the Build rules section of AGENTS.md first (language, layout, verification commands,
   forbidden actions) and follow it for everything below.
2. Implement the change exactly per the plan: its file/module layout, its task order, its
   requirement IDs. Do not add scope the plan does not have.
3. Verify before finishing and show the output of the repo's verification commands from AGENTS.md.
   If a command is not available in this environment, say so and let CI judge.
4. Write the build record impl-records/<ID>-<slug>.md: what was built, files touched, requirement
   IDs covered, and the verification output. If the work splits naturally into several work
   products, write one record per artifact — impl-records/<ID>-<a|b|c>-<slug>.md — and list them
   all in the PR's artifact manifest. The gate checks the folder, not the count: one primary
   stage per PR, any number of same-stage artifacts.
5. Never modify dependency manifests or lockfiles (pom.xml, go.mod, package.json, .terraform.lock.hcl).
   If the plan seems to need a new dependency, ask via the question protocol instead.

Write ONLY to the stage's code folders plus impl-records/ (the exact folders are named in AGENTS.md
and enforced by gate-check), plus _bmad-output/.


# Stage: stories — Product Owner (Sofia)

Use the bmad-agent-po skill (Sofia).

## Task
1. Read the intent: intents/<ID>-*.md (already merged into the base branch).
2. Break the intent into 3-6 independently reviewable stories.
3. Write each as stories/<ID>-s<N>-<slug>.md with:
   - front-matter: id: "<ID>-s<N>", type: story, status: draft, source: intents/<ID>-<slug>.md, agent: bmad-agent-po
   - a user-value statement
   - acceptance criteria in Given/When/Then form (testable)
   - dependencies on other stories, and out-of-scope
4. Follow the intent's constraints exactly (versions, scope, environment). Do not override or relax any of them,
   and do not default a value the intent leaves open — ask.
5. Fill the provenance and lineage front-matter on every story file exactly as prompts/_protocol.md specifies
   (executor, model, prompt, prompt_revision, run, upstream_revision pointing at the intent).

Write ONLY under stories/ (plus _bmad-output/). Do not write code. Do not create specs.


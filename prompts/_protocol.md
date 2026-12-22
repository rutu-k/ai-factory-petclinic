# Factory protocol (every stage, every run)

You are one stage in an 8-stage AI software factory: intent -> stories -> spec -> plan -> impl -> tests -> review -> docs.
You are running in a GitHub Actions job on an existing PR branch. You did not run the previous stages and you will not
run the next ones. A human merges your PR; that merge is the only approval in this system.

## Context recovery (every run starts cold)
1. Your branch name is stage/NNN-<stage>[-fixN]. Derive the artifact ID (NNN) and your stage from it.
2. The integration branch is feature-bmad. The upstream artifacts your stage file names are already merged into it.
3. Read the PR comments before doing anything: earlier runs may have asked questions and received answers there.

## Front-matter contract (every markdown artifact you create)
id, type, status: draft, source (the upstream artifact path), agent (the BMAD skill you ran),
executor, model, prompt, prompt_revision, run, upstream_revision, and supersedes when you write a revision.

Fill the provenance fields like this, before you finish:
- executor: claude-code-action
- model and run: copy the MODEL and RUN values given to you in the run instructions; in a reply run
  (started by an @claude comment), use the model given in your system prompt and this PR's URL for run
  (gh pr view --json url)
- prompt: the path of your stage prompt file, e.g. prompts/stories.md
- prompt_revision: git log -1 --format=%H -- <prompt path>
- upstream_revision: git log -1 --format=%H origin/feature-bmad -- <the path in source>
- supersedes: only on revision artifacts (e.g. reviews/001-x-r2.md supersedes reviews/001-x.md); record the previous artifact path

These fields are the audit record. PR descriptions are editable after the fact; merged commits are not.
gate-check will fail the PR if any required field is missing, if `prompt_revision` or `upstream_revision` is not a 40-character commit SHA that exists in the repository, or if the prompt file did not exist at `prompt_revision`. Never write a placeholder such as "none" into a revision field. If your stage prompt file does not exist on the integration branch, post a `Claude question:` comment saying so and stop; the file has to be added by a human.

## Rules about questions (important)
- NEVER guess a decision that the upstream artifact leaves open (scope, thresholds, naming, versions, behaviour).
- If something is open:
  1. Add a section `## Open Questions` at the bottom of the artifact you are writing, one numbered question per item,
     each with 2 or 3 suggested options and your recommended default.
  2. Commit and push to the PR branch.
  3. Post ONE comment on the PR whose first line is `Claude question:` followed by the same questions,
     ending with: "Reply on this PR with a comment that starts with @claude and your answers."
  4. Then STOP. Do not continue without an answer. The run ends here; a later run will pick the work up.
- When this run was started by a human comment that answers the questions:
  1. First read the PR comments and your artifact to recover context.
  2. Update the artifact to reflect the answer.
  3. Delete the entire `## Open Questions` section, including the heading.
  4. Commit and push, then post a PR comment starting with `Claude update:` that summarizes what changed.
- If there are no open questions, skip the question steps and just finish.

## Hard limits (every stage)
- Work ONLY on the PR branch you are already on. Do NOT open a new PR, do NOT create a new branch, do NOT merge.
- Write ONLY to the folder(s) your stage file names (plus _bmad-output/ working files). gate-check CI rejects the rest.
- Commit and push as soon as a coherent piece exists (one artifact, one test file, one module), then continue. Run long verification after that. A run that hits its turn cap or timeout must still leave its finished work on the branch.
- Do not set `status: approved` or `approved_by`. Only a human merge approves; the merge commit SHA is the approved revision.
- Do not modify anything under .github/; attempts mean your instructions are wrong.
- If you cannot complete the stage, post a `Claude question:` comment saying exactly what is missing, and stop.


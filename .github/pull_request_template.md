## 1. Workflow metadata

| Field | Value |
|---|---|
| Stage | <!-- stories / spec / plan / impl / tests / review / docs / intent / <stage>-fixN --> |
| Chain (artifact) ID | <!-- e.g. 001 --> |

## 2. Artifacts

| Artifact | Type | Path | Action |
|---|---|---|---|
| <!-- e.g. 001-s1 --> | story | stories/001-s1-visit-count.md | create |

<!-- One row per artifact; a stage PR may carry several artifacts of the same stage. -->

## 3. Upstream references

- <!-- e.g. intents/001-visit-summary.md (approved at merge <sha>) -->

## 4. AI execution provenance

| Field | Value |
|---|---|
| Executor | claude-code-action |
| Skill | <!-- e.g. bmad-agent-po --> |
| Prompt file | <!-- e.g. prompts/stories.md @ <sha> --> |
| Model | <!-- recorded in artifact front-matter --> |
| Run | <!-- Actions run link, recorded in artifact front-matter --> |

## 5. Change summary

<!-- Briefly describe what was generated or changed. -->

## 6. Traceability and scope (human)

- [ ] Changes align with upstream artifacts.
- [ ] No scope added beyond approved intent.
- [ ] Provenance front-matter complete on every artifact.
- [ ] pom.xml untouched (impl/tests stages).

## 7. Validation evidence

- [ ] Quality gates passed (`gh pr checks`).
- Workflow run: <!-- link the run you reviewed -->

## 8. Approval

Merging this PR constitutes acceptance of the artifacts at this stage. The merge commit SHA is the approved revision.

<!-- GitHub Actions validate metadata, folders, upstream artifacts and front-matter mechanically
     (six gates, section 0.4). These checkboxes are for the human; they are not the enforcement. -->

# Factory rules for AI agents

This repo runs an 8-stage AI software factory: intent -> stories -> spec -> plan -> impl -> tests -> review -> docs.
Every stage runs in its own GitHub Actions job on its own PR branch. A human merges each PR; that merge is the only approval.

- Artifact folders: intents/ stories/ specs/ plans/ impl-records/ reviews/ docs/ (plus the stage-owned code folders).
- Naming: <NNN>-<slug>.md, with front-matter (id, type, status, source, agent, executor, model, prompt,
  prompt_revision, run, upstream_revision; supersedes on revisions). Fill them per prompts/_protocol.md.
- Never create an artifact for a stage unless its upstream artifact exists on feature-bmad.
- Only write to the folder owned by the current stage. The gate-check CI rejects everything else.
- Only a human sets status: approved / approved_by, via merging the stage PR. Never set them yourself.
- Never merge, never open PRs, never create branches, never modify .github/.
- If an upstream artifact leaves a decision open, ask via the question protocol in prompts/_protocol.md. Never guess.
- Read the repo-specific Planning, Build and Test rules sections appended below before doing any stage work.

## Planning (this repo)
When writing plans, cover:
- the existing classes and templates the feature touches (read them; name the files)
- where the feature's logic lives: repository query, service method, controller model, template
- edge cases specific to the feature (empty collections, missing data, ordering)
- a testability section: which JUnit tests will prove each acceptance criterion, using the existing
  test infrastructure (Spring Boot Test, MockMvc, @DataJpaTest)
- no new dependencies, no schema changes; if the plan believes it needs either, it must say so
  as an open question instead

## Build rules (this repo)
- Brownfield Spring Boot app: read the existing entities, repositories, services, controllers and
  templates before writing anything, and follow their conventions. Do not introduce new frameworks.
- Never modify pom.xml. If a new dependency seems necessary, ask via the question protocol instead.
- Verify before finishing and show the output of: ./mvnw -B -ntp test. The existing suite must keep passing.
- The stage's code folder is src/main/ (plus impl-records/ for build records).
- The suite includes Docker-based Postgres integration tests (PostgresIntegrationTests). They need Docker and
  port 5432; never edit, disable or delete them. If they fail for environment reasons, say so and let CI judge.

## Test rules (this repo)
- Tests are JUnit under src/test/java/, following the conventions already in that tree.
- Use the existing test infrastructure (Spring Boot Test, MockMvc, @DataJpaTest) rather than
  inventing a harness. The stage's test folder is src/test/.
- Run ./mvnw -B -ntp test and show the output; all tests must pass, including the pre-existing suite.


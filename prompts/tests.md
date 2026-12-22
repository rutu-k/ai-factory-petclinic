# Stage: tests — QA

Use bmad-qa-generate-e2e-tests on the implementation (the code folders and impl-records/<ID>-*)
and the spec specs/<ID>-*.md.

1. Read the Test rules section of AGENTS.md first (harness, conventions, how to run) and follow it.
2. Write tests that prove every acceptance criterion in the spec; annotate each test class,
   function or case with the requirement ID it proves.
3. Include at least one negative test (invalid input rejected).
4. Run the repo's test command from AGENTS.md and show the output; all tests must pass, including
   the pre-existing suite.
5. Do not modify the implementation. If it cannot be tested as-is, report it in a
   `Claude question:` comment instead of working around it. No stubs, no emulators, no real
   credentials.

Write ONLY to the stage's test folder (named in AGENTS.md and enforced by gate-check),
plus _bmad-output/.


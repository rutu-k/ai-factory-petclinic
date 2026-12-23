---
id: "001"
type: plan
status: draft
source: specs/001-visit-summary.md
agent: bmad-agent-architect
executor: claude-code-action
model: claude-sonnet-5-5
prompt: prompts/plan.md
prompt_revision: 34330d466208ec25bbd003fdd4a224746cb994ec
run: https://github.com/rutu-k/ai-factory-petclinic/actions/runs/51247555157
upstream_revision: 58ac09bb22431ad6542ab7afc514e9e9f553ca71
---
# Plan 001: Visit summary on the owner details page

Inputs: specs/001-visit-summary.md (FR-01..FR-09, NFR-01..NFR-05, AC-1..AC-8) and stories 001-s1..s4.

## 1. Existing code the feature touches (read before planning)
| File | Relevance |
|---|---|
| `src/main/java/.../owner/Pet.java` | Holds `visits` (`Set<Visit>`, EAGER, `@OrderBy("date ASC")`, `LinkedHashSet`). Natural home for derived summary values. |
| `src/main/java/.../owner/Visit.java` | `LocalDate date` (defaults to tomorrow in the constructor, so never null in practice, A6). Not modified. |
| `src/main/java/.../owner/Owner.java` | `getPets()` returns the ordered `List<Pet>` (FR-07). Not modified. |
| `src/main/java/.../owner/OwnerController.java` | `showOwner` adds the `Owner` to the model and renders `owners/ownerDetails`. Not modified. |
| `src/main/resources/templates/owners/ownerDetails.html` | "Pets and Visits" table, one `<tr>` per pet. Modified: summary added. |
| `src/main/resources/messages/messages*.properties` (11 files) | Labels. Modified, see ADR-3. |
| `src/test/java/.../owner/OwnerControllerTests.java` | `@WebMvcTest` with mocked `OwnerRepository`, `showOwner` test. Existing tests unchanged. |
| `src/test/java/.../owner/OwnerTests.java`, `src/test/java/.../system/I18nPropertiesSyncTest.java` | Existing conventions; the i18n test constrains the design (ADR-3). |

## 2. Where the logic lives
- Repository query: none. No new query and no schema change; visits are already EAGER-loaded with the pet, so no extra queries (spec R3 resolved).
- Service method: none. The codebase has no service layer for owners; adding one would be a new pattern.
- Domain object (`Pet`): two derived read-only getters, `getVisitCount()` (`visits.size()`) and `getLastVisitDate()` (`LocalDate`, max of `Visit.getDate()`, or `null` when there are no visits). Using `max` over dates satisfies FR-04 independent of storage/list order (R1) and also works for visits added in memory.
- Controller model: unchanged; `owner.pets` already reaches the template.
- Template: for each pet row, a summary block in the existing left-hand `<dl>` (additive, after Type) with a "Visits" count and "Last Visit" date: `${#temporals.format(pet.lastVisitDate, 'yyyy-MM-dd')}` when non-null, otherwise `-`. All values via `th:text` (escaped, NFR-03).

## 3. Design decisions and ADRs

### ADR-1: Derive summary in `Pet` (getters) rather than in the template or a new DTO
- Options: (a) pure Thymeleaf (`#lists.size`, `#aggregates`/`#lists.sort`); (b) getters on `Pet`; (c) new view-model/service in the controller.
- Decision: (b). Unit-testable without rendering, no new layer, no change to the controller or model contract, template stays trivial.
- Trade-off: adds two non-persisted getters to an entity. They are not mapped fields (JPA uses field access here because annotations are on fields), so no schema impact (NFR-02). (a) is untestable in isolation and fragile; (c) is over-engineering for two values.

### ADR-2: Last visit = max by date, not list position
- Options: last element of the collection; `max(date)`.
- Decision: `max`. `@OrderBy` is only applied on load and a `Set` has no stable "last" for in-memory adds (R1, s2 AC1). Null dates are ignored defensively (filter `Objects::nonNull`) though A6 says they are unsupported.

### ADR-3: New labels go in `messages.properties` AND every locale bundle (English text in non-default bundles)
- Finding: `I18nPropertiesSyncTest.checkI18nPropertyFilesAreInSync` fails if any key in `messages.properties` is missing from any other locale bundle (except `messages_en`), and `checkNonInternationalizedStrings` fails on hardcoded text in templates.
- Spec A4 says translations are not required. To keep the existing suite green (NFR-04) the new keys must nevertheless exist in all bundles. Decision: use `#{...}` keys in the template, add the English text to every bundle as a placeholder. This is the minimal change that satisfies both A4 and the existing test; real translations can follow separately.
- Alternatives rejected: hardcoding text (fails i18n test); editing the i18n test (forbidden by NFR-04).
- Keys: `visitCount=Visits`, `lastVisitDate=Last Visit`.
- Note (confirmed by reviewer on PR #7): the English text in the non-default bundles (`_de, _es, _fa, _hi, _ja, _ko, _pt, _ru, _tr`) is a **placeholder pending real translations**. Producing real translations is out of scope for 001. The change to each bundle is limited to the two new keys only; no existing entries are modified.

### ADR-4: Placeholder `-` is a literal in the template
- A bare `-` is not flagged by `HTML_TEXT_LITERAL` when emitted via `th:text` (the test only flags literal text between tags without `th:text`). It is rendered as `th:text="${... != null} ? ... : '-'"`. Not localised (A3).

## 4. File layout of the implementation
- Edit `src/main/java/org/springframework/samples/petclinic/owner/Pet.java` (add two getters, import `Objects`/`Comparator` as needed).
- Edit `src/main/resources/templates/owners/ownerDetails.html`.
- Edit `src/main/resources/messages/messages.properties` and the 9 locale files (`_de, _es, _fa, _hi, _ja, _ko, _pt, _ru, _tr`). `messages_en.properties` is empty and exempt from the sync test, so it is left untouched.
- No change to `pom.xml`, `.github/`, schema/SQL, controllers, repositories.

## 5. Ordered implementation tasks
| # | Task | Requirements |
|---|---|---|
| T1 | Add `Pet#getVisitCount()` and `Pet#getLastVisitDate()` (max by date, null when empty). | FR-01, FR-02, FR-04, FR-06 |
| T2 | Add message keys `visitCount`, `lastVisitDate` to all bundles. | NFR-04, A4 |
| T3 | Extend the pet row in `ownerDetails.html` with count and last-visit date (`yyyy-MM-dd`, `-` when none), additive only; keep pet iteration over `owner.pets` untouched. | FR-01..FR-03, FR-05..FR-08 |
| T4 | Confirm empty-pets owner renders (the `th:each` produces no rows, so no summary). | FR-09 |
| T5 | `./mvnw -B -ntp test` (and `verify` where Docker is available) with output shown. | NFR-01, NFR-02, NFR-04, NFR-05 |

## 6. Edge cases
- Empty collection: pet with no visits shows `0` and `-` (FR-02, FR-06); `getLastVisitDate()` returns null, not an exception.
- Missing data: null visit dates ignored defensively; null `birthDate`/`type` handling is existing behaviour and untouched.
- Ordering: pets keep `Owner.getPets()` order (an `ArrayList` in `Owner`; this feature does not change it); visits table keeps its order; "last visit" is computed independently of it. Same-date visits are fine (the date is the same).
- Future dates: visits default to tomorrow, so the "last" visit may be in the future; no date filtering (A5).
- Owner with no pets: nothing rendered (FR-09).
- Escaping: values only through `th:text` (NFR-03).

## 7. Testability
Existing infrastructure only: JUnit 5, Spring Boot Test/`@WebMvcTest`, MockMvc, `@DataJpaTest` style where useful.
Seams: the derived getters on `Pet` (pure, no I/O, so unit-testable by constructing `Pet`/`Visit` with chosen dates in non-chronological insertion order); the already-mockable `OwnerRepository` in `OwnerControllerTests` (a `Pet` fixture with chosen visits can be returned from `findById`, and MockMvc renders the real template, so response HTML can be asserted).

| Criterion | Proof |
|---|---|
| AC-1 (3 visits => 3; per-pet counts) | `PetTests`/`OwnerTests`: pets with 3 and 1 visits; MockMvc `content().string(...)` containing each count in its pet's row. |
| AC-2 (0 visits) | Unit: `getVisitCount()==0`; MockMvc: pet with no visits renders `0`. |
| AC-3 (non-chronological) | Unit: add visits 2023-05-01, 2024-01-01, 2022-03-03 in that order; expect 2024-01-01. MockMvc check on rendered HTML. |
| AC-4 (format) | MockMvc: body contains `2024-01-01`, matching `\d{4}-\d{2}-\d{2}`. |
| AC-5 (no visits => `-`) | Unit: `getLastVisitDate()` null; MockMvc: dash shown in the row. |
| AC-6 (order, existing content) | MockMvc: pet names appear in the same order; still contains "Edit Pet", "Add Visit", "Edit Owner", "Add New Pet", visit description column; existing `showOwner` test untouched and passing. |
| AC-7 (no pets) | MockMvc: owner with empty pets returns 200, no summary labels in body. |
| AC-8 | Full suite run; `I18nPropertiesSyncTest` passes (proves ADR-3); no existing test edited (git diff of `src/test` shows only additions/new files). |

To make per-row assertions mechanical, the template should give the summary elements stable hooks (e.g. `class="visit-count"` and `class="last-visit-date"` on the `<dd>` elements) so tests can assert with XPath/regex on the rendered content rather than whole-page substrings. Note: adding class attributes is purely additive (FR-08).
PostgresIntegrationTests are not extended (they need Docker and port 5432, NFR-01 is proven by the default H2 profile).

## 8. Risks
- RK-1: i18n sync test forces edits in 10 property files (mitigated by ADR-3; the encoding of existing files must be preserved, so append lines only).
- RK-2: Hardcoded-text test could flag the `-` literal or new markup; mitigated by `th:text` and `#{}` keys; check by running that test early (after T3).
- RK-3: Entity getters might be picked up by JSON/other binding; none present. Spring Data/JPA uses field access (annotations on fields), so no mapping change. Verify the schema is unaffected by running `@DataJpaTest`s.
- RK-4: Docker-based Postgres tests may fail for environment reasons (spec R4); report and let CI judge.
- RK-5: Eager `visits` loading means counting is in-memory only; no N+1 (R3).
- RK-6: "last visit" may be a future date (A5); documented, not filtered.

## 9. Constraints compliance
- No new dependencies, no pom.xml changes, no schema changes (none needed).
- Writes in implementation limited to `src/main/` (+ `impl-records/`); tests stage owns `src/test/`.

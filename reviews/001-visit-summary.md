---
id: "001"
type: review
status: draft
source: specs/001-visit-summary.md
agent: bmad-code-review
executor: claude-code-action
model: claude-sonnet-5-5
prompt: prompts/review.md
prompt_revision: 34330d466208ec25bbd003fdd4a224746cb994ec
run: https://github.com/rutu-k/ai-factory-petclinic/actions/runs/51252817194
upstream_revision: 58ac09bb22431ad6542ab7afc514e9e9f553ca71
---
# Review 001: Visit summary on the owner details page

Scope: impl PR #8 (Pet.java, ownerDetails.html, 10 message bundles) and tests PR #9 (OwnerVisitSummaryTests.java), against specs/001 and plans/001.
Verification: `./mvnw -B -ntp test` re-run on this branch: 95 tests, 0 failures, 0 errors, BUILD SUCCESS. No changes to pom.xml, .github/, or existing tests.

## Verdict: APPROVE
No blockers or majors. Minor items below are optional follow-ups.

## Requirement-by-requirement
| Req | Result | Evidence |
|---|---|---|
| FR-01 count shown | Met | ownerDetails.html:57-58 `pet.visitCount`; Pet.java `getVisitCount()`; test `showsVisitCountPerPet` |
| FR-02 zero | Met | `visits.size()` = 0; `showsZeroWhenNoVisits` |
| FR-03 per-pet | Met | per-pet getter; `showsVisitCountPerPet` asserts ["3","1"] |
| FR-04 latest, order independent | Met | `max(naturalOrder)` in `getLastVisitDate()`; `showsLatestVisitDateWhenStoredOutOfOrder`, `petSummaryMethods` |
| FR-05 yyyy-MM-dd | Met | `#temporals.format(..., 'yyyy-MM-dd')`; `formatsLastVisitDateAsIsoDate` |
| FR-06 `-` when none | Met | template ternary; `showsDashWhenNoVisits` |
| FR-07 pet order | Met | Owner.getPets() untouched; `petOrderIsUnchanged` |
| FR-08 existing content | Met | change is 4 additive template lines; `existingContentIsPreserved` |
| FR-09 no pets | Met | `th:each` yields nothing; `ownerWithoutPetsRendersWithoutSummary` |
| NFR-01 default config | Met | no config change; suite runs on default profile |
| NFR-02 no schema/deps/pom | Met | diff touches none; getters are non-persisted (field access) |
| NFR-03 escaping | Met | only `th:text` used |
| NFR-04 existing tests intact | Met | tests stage only added a new file; I18nPropertiesSyncTest passes |
| NFR-05 new tests per AC | Met | 11 tests cover AC-1..AC-7 |

Plan conformance: T1-T5 done as planned; ADR-1..4 followed; stable CSS hooks added as the plan's testability section suggested.

## Findings

### Minor
1. **Misleading test label** - OwnerVisitSummaryTests.java:226 `unknownOwnerIsRejected` is documented as "FR-01" but exercises existing not-found behaviour, not the feature. Recommend relabelling or dropping it.
2. **Coverage gap: mixed pets** - no test puts a pet with visits and a pet without in the same page and checks last-visit values per row (e.g. ["2024-05-05","-"]); FR-03 is only proven for counts. Recommend adding one.
3. **Weak order assertion** - OwnerVisitSummaryTests.java:161-162 uses `indexOf` on short names ("Mid", "Zed") that could match unrelated page text. Recommend anchoring on the pet-name link/cell.
4. **Regex-on-HTML helper** - `values()` (line 97) depends on exact markup `<dd class="x">`; brittle if attributes are added. Acceptable; consider an HTML parser only if one already exists in the test stack.
5. **Style** - Pet.java uses fully-qualified `java.util.Comparator.naturalOrder()` instead of an import; tests use inline `java.util.ArrayList` (line 99). Cosmetic; the build's formatter check passed.
6. **Placeholder translations** - the 9 non-default bundles contain English text for `visitCount`/`lastVisitDate`. Accepted per spec A4 and ADR-3 (confirmed on PR #7); track real translations as a follow-up.
7. **Dash not localised** - literal `-` in the template (ADR-4); accepted, language-neutral.

## Security
No new inputs, endpoints, or dependencies; derived values rendered via escaped `th:text`; no secrets; no workflow or permission changes. No issues.

## Cost, reliability, maintainability
- Visits are EAGER, so the summary is computed in memory with no extra queries (spec R3 resolved). Complexity O(visits per pet).
- `getLastVisitDate()` is null-safe and independent of collection order. A future-dated visit may be shown as "last" (A5, documented).
- Public getters on an entity are not mapped to columns; the JPA/DataJpaTest suite and Postgres integration tests passed.
- Maintainability: logic is small and unit-tested; the `Pet` getters are the single source for the summary.

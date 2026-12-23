---
id: "001"
type: intent
status: approved
title: Visit summary on the owner page
---
# Intent: Visit summary on the owner details page

## Goal
Owners should see at a glance how often each pet has visited the clinic. On the owner details
page, each pet row shows the total number of visits and the date of the most recent visit.

## Constraints
- Brownfield: spring-petclinic as vendored (Maven, Java 17, pin 3be767b4d6ebde5e331302c546d31a3e6884737c).
  Follow existing conventions; no new frameworks or dependencies.
- No schema changes: Owner, Pet and Visit entities already exist.
- Must work with the default in-memory configuration used by `./mvnw spring-boot:run` and by the tests.
- The existing test suite must keep passing.

## Required behavior
- For each pet on the owner details page: visit count and last visit date, formatted like existing dates.
- Pets with no visits show 0 visits and a dash instead of a date.
- Existing pet ordering and page layout are unchanged.

## Non-goals
- No changes to visit CRUD, no UI redesign, no pagination, no notifications.

## Acceptance
- `./mvnw -B -ntp verify` passes, with new tests covering the summary logic per acceptance criterion.


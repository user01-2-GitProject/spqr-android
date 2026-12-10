# Stage 07 report — Task picker

**Status set:** REVIEW
**PR:** https://github.com/user01-2-GitProject/spqr-android/pull/15
**Dependencies missing when started:** Stage 05 visual review

## What changed
- Added General and Legionary selection, presets, personalities, assign validation and error feedback.
- The simulated Bridge sends assignment, status and handoff events into the council timeline.

## Assumptions
- D-05 and D-06 apply. Offline agents are visible in the picker and unavailable for assignment.
- Role markers use text glyphs and fixed inner scaling for this pass.

## Audit results
- Added selection tests and an instrumented sample handoff test. See PR checks for JVM results.

## Needs a phone check
- Check sheet scrolling, nested controls, role announcements, touch target positions and Regular/Roman contrast.

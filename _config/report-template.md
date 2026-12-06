# Stage report template

Every stage writes `stages/NN-name/output/report.md` in this shape. Keep it under 80 lines.
Later stages read its **Assumptions**; the owner reads all of it and may edit it.

```markdown
# Stage NN report — <title>

**Status set:** DONE | REVIEW | BLOCKED: <reason>
**PR:** <link>
**Dependencies missing when started:** none | <list>

## What changed
- <one line per meaningful change, with paths>

## Assumptions
- <every default taken from _config/decisions.md, by ID, and anything else you had to guess>

## Audit results
<paste each acceptance-check command and its last lines of output>
- [x] / [ ] each Definition of done item

## Needs a phone check
- <anything not verifiable without a device, TalkBack, camera or the real bridge>

## Notes for the next stage
- <anything a later stage must know; leave empty if none>
```

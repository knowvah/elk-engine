<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: gates, records and squash

**Owner:** orchestrator. **Budget:** 30 min (most of it the coverage run). **Needs:** T1, T2.

## Write-set

- `plans/roadmap.md` (an appended `## Revision <date> (iproperty-brand)` section; no earlier line changes)
- `.agent-notes/iproperty-brand.md` (the D4 probe source and output, plus any novel observation)
- this mission's journal, and the README's batch table and mission summary

## Steps

1. Run queue gates 1-7 in order, and journal each result as a `gate` row.
   - Gate 4: start `npm run coverage` detached under `nice -n 10` with `echo "exit $?"` as the last line. Poll it for at
     most 9 minutes at a time. Any failure fires stop 1 (an expected value) or stop 5 (diagnosis).
   - Gate 5: `npm run docs:build`. The reference page for `Property` must not list the brand field (`excludeInternal`).
     Check with `grep -c IPROPERTY_BRAND docs-site/reference/classes/Property.md` (expect 0), and journal the result.
   - Gate 6: fix any new CodeQL finding on a touched line.
   - Gate 7: `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/` must be clean (D7).
2. Comment on #191 with what landed: the two guards and why (D2), the flipped assertion (D3), and the probe values.
   Leave the labels: the issue closes when the branch merges.
3. Append the roadmap revision, in the shape of the earlier revisions.
4. Write `.agent-notes/iproperty-brand.md` in the template of `.agent-notes/` (Observation / Context / Finding /
   Impact / Confidence).
5. Fill the README's batch table, and add a `## Mission summary (<date>)` section in the shape of
   `plans/internal-node-model-utils-ctor/README.md`.
6. Tag the tip `iproperty-brand/pre-squash`. Then run `git reset --soft <base>`, and make one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject: `fix(graph): brand iproperty for the instanceof test in equals`.
   - Body: why (Java `instanceof IProperty` is nominal; the `getId` duck type made algorithm and category data equal a
     property of the same id); the ruling and the one flipped assertion; why the converters keep `isIProperty`; the probe
     values; gates 1-7; "no ref, vector or golden changed".
   - Footer: `Refs: #191`. No attribution lines (queue rule).
7. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all are green and each has a journal row with its numbers.
- Given the squash, when `git log --oneline <base>..HEAD` runs, then it prints exactly one commit, and the
  `iproperty-brand/pre-squash` tag holds the per-task history.
- Given `plans/roadmap.md`, when diffed against the base, then only appended lines appear.
- Given #191, when its comments are read, then the last one names what landed and the flipped row.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: the one commit can be reverted, and the tag keeps the per-task commits.

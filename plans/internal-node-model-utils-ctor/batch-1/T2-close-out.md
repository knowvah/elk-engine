<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: audit issue, gates, records and squash

**Owner:** orchestrator. **Budget:** 30 min (most of it the coverage run). **Needs:** T1.

## Write-set

- `plans/roadmap.md` (an appended `## Revision <date> (internal-node-model-utils-ctor)` section; no earlier line changes)
- `.agent-notes/internal-node-model-utils-ctor.md` (new, only for novel observations; otherwise journal "no novel discoveries")
- this mission's journal, and the README's batch table and mission summary

## Steps

1. **Audit issue (D5).** Search again: `gh issue list --state open --search "<term>"` for `LGraphAdapters`,
   `ElkGraphAdapters`, `private constructor`. If an open issue has the same cause, comment the evidence there. Otherwise
   `gh issue create --label follow-up --label cause:translation-gap` with:
   - title like `audit: hidden utility constructors omit the java throw (lgraphadapters, elkgraphadapters)`;
   - both sites, Java `file:line` with the exact `throw`, and the port `file:line`; their baseline entries
     (`reason: unreachable`, "Private constructor …");
   - the scan (the ast-grep rule of the journal's `evidence` row) and its full result, with #180 and SplinesMath as the
     ported sites, and gson `Streams` as no counterpart;
   - that `docs/translation-rules.md` has no rule for the construct, and a drafted rule: "A Java constructor that only
     throws (a hidden utility-class constructor) is ported with its `throw` and the exception shim; the test reaches it with
     `Reflect.construct`. `assert false` is `devAssert`, not a throw.";
   - that `LGraphAdapters.java` changes in `053e9c9e` (#1280, pin move #248), its constructor unchanged.
   Journal the issue number.
2. Run queue gates 1-7 in order, and journal each result as a `gate` row.
   - Gate 4: start `npm run coverage` detached under `nice -n 10`, and poll it (queue rules). The gate must not list
     `InternalNodeModelUtils.ts` (stop 5).
   - Gate 6: fix any new CodeQL finding on a touched line. Accept one only as a proven false positive, journaled.
   - Gate 7: `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/` must be clean (D6).
3. Comment on #180 with what landed and the audit issue number. Leave the labels: the issue closes when the branch merges.
4. Append the roadmap revision, in the shape of the earlier revisions.
5. Write `.agent-notes/internal-node-model-utils-ctor.md` if anything novel was found.
6. Fill the README's batch table, and add a `## Mission summary (<date>)` section in the shape of `assertion-error-shim`'s.
7. Tag the tip `internal-node-model-utils-ctor/pre-squash`. Then `git reset --soft <base>`, and make one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject: `fix(xtext): throw the assertionerror in the internalnodemodelutils ctor`.
   - Body: why (the Java constructor throws; the port dropped it); the removed baseline entry; the audit issue for the two
     ELK sites; gates 1-7; "no ref, vector or golden changed".
   - Footer: `Refs: #180`. No attribution lines (queue rule).
8. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all are green and each has a journal row with its numbers.
- Given the audit step, when it finishes, then exactly one issue (new or commented) names both ELK sites, and the journal has
  its number.
- Given the squash, when `git log --oneline <base>..HEAD` runs, then it prints exactly one commit, and the
  `internal-node-model-utils-ctor/pre-squash` tag holds the per-task history.
- Given `plans/roadmap.md`, when diffed against the base, then only appended lines appear.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: the one commit can be reverted, and the tag keeps the per-task commits.

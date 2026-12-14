<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: trace, minimal repros, history

## Context

#108's mechanism was traced in the port; on the oracle the ratio was read, not instrumented. R2 wants a repro that
passes when any node or option is removed, the history with shas, and what was and was not checked.

## Planning repros (both run on the oracle on 2026-12-13)

**A, the `NaN`.** Output: `p1.y` is `NaN`. The same with `algorithm: sporeOverlap`.

```
algorithm: fixed
port p1 { ^port.side: WEST }
node c1
```

**B, the throw.** `IllegalStateException: Invalid hitboxes for scanline overlap calculation.`

```
algorithm: sporeOverlap
node a {
    port pa
    node ca
}
node b {
    layout [ position: 0, 100 ]
    port pb
    node cb
}
node s
node t
```

| Change to B                                     | Result                          |
| ----------------------------------------------- | ------------------------------- |
| remove `t`                                      | lays out, `NaN` in the output   |
| remove `a`'s child, or `b`'s port and child     | lays out, `NaN` in the output   |
| remove `b`'s position                           | lays out, `NaN` in the output   |
| size `a` and `b` 1 x 1                          | lays out, no `NaN`              |
| `algorithm: sporeOverlap` and WEST ports inside | still throws (the form T3 pins) |

## Read-set

- `~/git/knowvah/elk/plugins/org.eclipse.elk.core/src/org/eclipse/elk/core/util/ElkUtil.java:257-342`
- `…/org.eclipse.elk.alg.common/…/common/spore/ScanlineOverlapCheck.java:125-168` (checkout HEAD; line numbers in the
  issue must be those of `8bca22f4`: use `git show 8bca22f4:<path>`)
- `…/org.eclipse.elk.alg.spore/…/spore/ElkGraphImporter.java:165-292`
- `…/org.eclipse.elk.alg.layered/…/graph/LGraphUtil.java:91-160`,
  `…/graph/transform/ElkGraphLayoutTransferrer.java:364-388`
- `.agent-notes/spore-scanline-0004.md` (how to trace an oracle class from scratch)
- Form to follow: `gh issue view 29 --repo knowvah/elk`

## Write-set

`plans/resize-zero-size-nan/fork-issue.md`, the journal. Scratch: `$TMPDIR/p108/`.

## Steps

1. **Trace on the oracle.** Put scratch copies of `ElkUtil` and `ScanlineOverlapCheck` with trace lines ahead of the
   oracle jars. On B record: `oldSize`, `newSize`, both ratios and the port's y before and after, for `a` and `b`; the
   margins; and the two nodes' `rect` and `originalVertex` at the failing insert, with the iteration number. On one
   corpus case that throws (for example `sr_threadedcomposite_MulticoreExecution`) confirm the same chain.
2. **Finish the shrink.** Remove every remaining element of A and B in turn, and record the result of each. Say why `s`
   and `t` are needed (expected: they overlap, so a second iteration runs, where both centre y are `NaN`).
3. **Scope.** Run A's shape for EAST, NORTH and SOUTH, for `portConstraints: FIXED_POS`, for a port at a non-zero
   position (expected `Infinity`), and with a label. List the callers that pass `movePorts = true`.
   Check whether `LGraphUtil.resizeNode` can see a zero-size node with ports: a run, or "not checked".
4. **Weight.** Count in the current sweep cache the `sporeOverlap` rows with the message (26), and the `fixed` and
   `sporeOverlap` `ok` outputs that hold a bare `NaN`.
5. **History.** At planning: the ratio is from `629b5f4c` (2015-10-20), touched by `6d070d10` (2016-11-10, #74); spore's
   `true, true` call is from `c0bfcaf5` (2017-12-27). Confirm with `git log -L`/`-S`, one line per sha.
6. **Port check.** Run A and B through the port in scratch (parser in `src/graph/text`, engine directly; `layout()` goes
   through `JSON.parse` and rejects on `NaN`, #195). A difference: stop 3.
7. **Write `fork-issue.md`**: the evidence, then `## Issue body` with the exact title on its first line and the exact body
   below it: `**Branch:** \`fix/<slug>\``, `**ELK:**`, `**Found by:**`, Defect, Reproduce, Checked, Not checked, Suggested
   direction (D3). Link the journal and say `chore/issue-queue` is not pushed.

## Acceptance criteria

- Given the trace, then it shows `0 * Infinity` at the ratio for B and for one corpus case, with the values.
- Given A and B, when any one element is removed, then the recorded result differs from the defect it shows.
- Given the draft, then the throw is described as a consequence (D2), and every hypothesis is labelled as one.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: `plans/` only.

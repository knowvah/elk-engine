<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: minimal repro and fork issue

## Context

Ruling R2 (2026-11-26): a defect in the pinned ELK Java that the port reproduces goes to `knowvah/elk` as one issue
with `queue:ready`, and is resolved for elk-engine. D5 applies it to both ELK-side outcomes of T1 (layout defect, or
assert wrong on valid input), and D6 sets the issue's contents. R2 replaces #128's "draft it, don't file it"; journal
`ruling R2` with the case.

## Read-set

`plans/threshold-space-diagnosis/diagnosis.md` (T1's block and T2's reach lines), [decisions.md](../decisions.md)
D5-D6, `tools/oracle/run.sh` (usage, `convert` mode), the corpus model
`$ELK_MODELS_DIR/realworld/ptolemy/hierarchical/tdl_activerearsteeringct_ActiveRearSteeringCT.json` (read only), and
one earlier fork issue as a form example: `gh issue view 27 --repo knowvah/elk`.

## Write-set

`plans/threshold-space-diagnosis/{diagnosis,decision-journal}.md`; the GitHub issue. Scratch: `$TMPDIR/p128/shrink/`.

## Steps

1. Search first (D6): `gh issue list --repo eclipse-elk/elk --state all --search "<term>"` and the same for
   `knowvah/elk`, for `ThresholdStrategy`, `checkSpaceAbove`, the origin's class and method, and "availableSpace". A
   match: stop 7.
2. Shrink. Start from the graph T1 names (the converted model, or a hand-written `.elkt` built from the trace).
   Run every step under
   `JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy tools/oracle/run.sh $TMPDIR/p128/shrink/<step> <file>`,
   and keep a step when the assert still fires. Stop when removing any node, edge, port, label or option makes it
   pass, and record that check for each remaining element. Check that the final repro lays out without `-ea`. Nothing
   fires: stop 6.
3. Optional: lay out the final repro through the port with the scratch live site of T2 (restore after) to show the port
   reproduces it. Journal it.
4. History (D6): `git -C ~/git/knowvah/elk log -L390,406:plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/p4nodes/bk/ThresholdStrategy.java`,
   the same over `BKAlignedLayout.java:184-244`, and `-S` on the origin line. Keep the shas and one line each.
5. File: `gh issue create --repo knowvah/elk --label queue:ready` with title `layered: <one-line mechanism>`, and a body
   with: the repro (`.elkt` in a code block), the command and its stack, the mechanism (or a hypothesis label), the
   origin, the history, what was checked and what was not (T2's reach lines, the four option values and the flattened
   model, JDK 21.0.1 on macOS arm64), `**Branch:** \`fix/<slug>\``, and a link to the journal row on
   `chore/issue-queue` (file path; the branch is not pushed, so name the commit to come as "the squash of #128").
6. Record the issue number in `diagnosis.md` and the journal. Comment on #128 with the outcome so far (mechanism, reach,
   fork issue). Do not close it. Commit (batch-3 overview).

## Interface contracts (output for T4)

`diagnosis.md` gains `Fork issue: knowvah/elk#<N>` (or `Existing report: <url>`, or `Stop 6: <reason>`).

## Acceptance criteria

- Given the final `.elkt`, when it runs on the oracle under the `ThresholdStrategy` `-ea` switch, then it throws
  `AssertionError` at the site T1 named; without `-ea` it lays out.
- Given each element of the final repro, when it is removed, then the assert no longer fires (recorded per element).
- Given the issue body, then it carries the repro, history with shas, what was checked and not checked, a
  `**Branch:**` line, and the journal link, and labels any partly traced mechanism a hypothesis.
- Given R2, then no elk-engine issue and no `needs-ruling` is filed for this defect.

## Observability

N/A.

## Rollback

Reversible for the repository (`plans/` only). The GitHub issue is outward-facing; R2 authorises it. A wrong issue is
closed with a comment, never deleted.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: search, minimal repro, history

## Context

Ruling R2 sends this ELK quirk to the fork queue, and the fork-issue standard sets the evidence: a minimal `.elkt`
repro run on the oracle and shrunk until removing any node or option makes it pass, the history with shas, and what
was checked and what was not. [D1](../decisions.md#d1) and [D2](../decisions.md#d2) fix where it goes and how the
mechanism is stated. Here "pass" means the unset node's ports land where node-level JUSTIFIED puts them.

## Read-set

- `~/git/knowvah/elk/plugins/org.eclipse.elk.alg.common/src/org/eclipse/elk/alg/common/nodespacing/internal/NodeContext.java:205-240`
- `~/git/knowvah/elk/plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/Layered.melk:144`
- `packages/elk-engine/tools/oracle/run.sh:1-20` (usage)
- One earlier fork issue as a form example: `gh issue view 32 --repo knowvah/elk` (header lines, Reproduce, Checked,
  Not checked)
- The planning `evidence` row of the journal

## Write-set

`plans/layered-port-alignment-default/fork-issue.md` (create), the journal. Scratch: `$TMPDIR/p142/`.

## Steps

1. **Search** (D1): `gh issue list --repo knowvah/elk --state all --search "<term>"` for "portAlignment",
   `PORT_ALIGNMENT_DEFAULT`, `getPortAlignment`, "JUSTIFIED", "DISTRIBUTED". A match for the same defect: stop 2.
   Re-run the eclipse-elk searches of D1 and journal anything new since planning (read only, never comment).
2. **Reader proof** (D2): `ast-grep` over `~/git/knowvah/elk/plugins/*/src` for every Java read of
   `PORT_ALIGNMENT_DEFAULT` (`$X.PORT_ALIGNMENT_DEFAULT`), with a positive control (a pattern that must hit, such as
   `CoreOptions.PORT_ALIGNMENT_NORTH`). Also list readers of `LayeredOptions.PORT_ALIGNMENT_DEFAULT` (expected none),
   and grep `src-gen` for how `LayeredOptions` builds its property (the JUSTIFIED default lives only there).
3. **Repro** (start from the planning candidate below). Run each step with
   `packages/elk-engine/tools/oracle/run.sh $TMPDIR/p142/<step> <file>.elkt` and compare `e1`/`e2` positions with
   the same graph plus node-level `portAlignment.^default: JUSTIFIED`. Shrink: drop the port sizes, the node size,
   `portConstraints`, then each port (a lone port is centred by both modes, so expect two to remain). Record for each
   remaining element why removing it makes the two runs agree, or makes the layout invalid.

   ```
   algorithm: layered
   node m {
     layout [ size: 100, 80 ]
     portConstraints: FIXED_SIDE
     port e1 { layout [ size: 4, 4 ] ^port.side: EAST }
     port e2 { layout [ size: 4, 4 ] ^port.side: EAST }
   }
   ```

4. **Contrast runs** for the issue: the minimal graph unset, with node-level JUSTIFIED, and with node-level
   DISTRIBUTED (the unset run must equal DISTRIBUTED). Keep the port coordinates from the output JSON.
5. **Port check** (D3, optional but wanted): lay the minimal graph out through the port in a scratch script under
   `$TMPDIR` (the `.elkt` parser and `layout` of `packages/elk-engine/src/index.ts`), and compare the coordinates
   with the oracle at AD-4. Commit nothing from it; journal the numbers. A mismatch: stop 4.
6. **History**: `git -C ~/git/knowvah/elk log -L144,144:plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/Layered.melk`,
   `log -L205,240:` over `NodeContext.java`, and `log -S'PortAlignment.DISTRIBUTED' -- plugins/org.eclipse.elk.core/src/org/eclipse/elk/core/Core.melk`.
   One line per sha. Expect `7fc5a122`, `6ee85d04`, `3982275e`, and the move of `NodeContext` from `core` to
   `alg.common` (find its sha).
7. **Write `fork-issue.md`**: the final `.elkt`, the three runs' coordinates, the shrink record, the reader proof, the
   history, and the draft issue body in the form of knowvah/elk#32: `**Branch:** \`fix/<slug>\``, `**ELK:**`,
   `**Found by:**`, Defect, Reproduce, Checked, Not checked (D2's two items, plus the platform: JDK 21.0.1 on macOS
   arm64), Suggested direction (D2, labelled a suggestion), and the related upstream issues (D1). Commit
   `wip(T1): …`.

## Interface contracts (output for T2)

`fork-issue.md` ends with a section `## Issue body` holding the exact title on its first line and the exact body below
it, ready for `gh issue create -F`.

## Acceptance criteria

- Given the final `.elkt`, when it runs on the oracle unset and with node-level JUSTIFIED, then the port positions
  differ, and the unset run equals the node-level DISTRIBUTED run.
- Given each element of the final repro, when it is removed, then the two runs agree or the graph is no longer a
  valid case (recorded per element).
- Given the `ast-grep` proof, then the positive control hits and `NodeContext.java:237` is the only non-test reader of
  `PORT_ALIGNMENT_DEFAULT`.
- Given the draft body, then it has the repro, the history with shas, Checked and Not checked, the `**Branch:**` line,
  the journal link, and cites eclipse-elk/elk#104, #232 and #247.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: `plans/` only.

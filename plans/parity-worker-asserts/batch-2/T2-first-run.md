<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the first parity run with assertions on, its triage, and the docs

## Context

[D5](../decisions.md#d5) gives the method. The base off-run is README "Mission start" step 6. The planning evidence and
the probe script are in `.agent-notes/parity-worker-asserts-planning.md`. The docs describe T1's switch and this run's
outcome.

## Write-set

- The journal.
- Only if a port defect is fixed (D5, second arm): the firing site's `src/…/<Name>.ts` and its colocated test, both
  inside that site's directory.
- `docs/architecture/parity-dashboard.md`:
  - § 2 "Runner": one bullet on the switch;
  - § 7 "Runbook" step 3: add `--assertions` to the flag list;
  - one short paragraph on the diagnostic run: what it is, the D2 detail forms, that the report refuses its summary,
    and that it is sharded only (D6).
- `docs/conformance.md`, "Reproduce" step 2 of the TS sweep section: one sentence saying `--assertions on` is a
  diagnostic run, not a parity run.
- `docs/translation-rules.md` § 6.8:
  - the "Switch" bullet: one sentence on the corpus parity workers;
  - the last bullet: one sentence with this run's result, citing #137.

Outside `$TMPDIR`, nothing is written by a run.

## Read-set

- [decisions.md](../decisions.md) D2, D4 and D5.
- `tools/oracle/run.sh:1-20`, for the case-file format with `variant`.
- `src/alg/layered/graph/LGraphUtilExternalPorts.ts:150-200`.
- `$ELK_SOURCE_DIR/plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/graph/LGraphUtil.java:800-915`,
  read only.
- `~/.claude/projects/-Users-scottseely-git-knowvah-elk-engine/memory/fork-issue-standard.md`, when filing under R2.

## Steps

1. **Load and oracle (stop 8).** Check `uptime`. Then run the off-run and the on-run after T1, detached under
   `nice -n 10`:

   ```bash
   npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/pwa-off.json"
   npx tsx tools/corpus/ts-layout-compare.ts --assertions on --out "$TMPDIR/pwa-on.json"
   ```

   Both exit 1 while findings exist. Journal each run's per-algorithm line and `findings=`.
2. **Off equality (stop 3).** Compare `pwa-off.json` with the base off-run, case by case, on `category`, `detail` and
   `optionsOnly`. Use the comparison snippet in the planning note. Expected: 0 differences. Any difference halts.
3. **The delta.** Compare `pwa-off.json` with `pwa-on.json` the same way.
   - Expected: exactly 1 changed case, the D5 case.
   - The 94 `EndLabelPreprocessorPlacement.ts:117` cases of planning are now covered by the rule (D4), so they must not
     appear.
   - Journal the full list of changed case ids with their details. A changed case whose detail does not name
     `AssertionError` is stop 6.
4. **Sites.** Run the planning note's probe over the changed ids, with `NODE_OPTIONS=--stack-trace-limit=100`. Journal
   per site: the first `src/` frame, the Java line, the number of cases, and whether `hasUnsizedEndLabel` holds.
   - A case firing at `EndLabelPreprocessorPlacement.ts:117` without the rule selecting it disproves the rule's reach.
     Do not narrow or widen the rule: file a `follow-up` (`cause:tooling`), or comment on #138 if that issue has the
     same cause.
5. **Rule count, for #138.** Extend the probe to evaluate `hasUnsizedEndLabel` after the overlay on every runnable row
   of the sweep, without laying out. Journal how many cases the rule selects, per algorithm, and how many of those fire
   without it: 94 at planning, all `layered`. Comment those numbers on #138 as evidence, without a ruling question.
6. **Triage (D5).** Take one representative case per distinct site in diagnosis mode.
   - For the D5 case: write a case file for the model `tests/core/label_placement/port_labels/variants.elkt`,
     algorithm `org.eclipse.elk.layered`, variant `hierarchy-include`. Run
     `JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk... nice -n 10 tools/oracle/run.sh --cases <file> "$TMPDIR/pwa-oracle"` and
     journal the result line and the Java stack.
   - Then follow D5's arm.
     - **R2 arm:**
       - search `gh search issues --repo eclipse-elk/elk "LGraphUtil" "port side"` and the same on `knowvah/elk`;
       - shrink the `.elkt` until removing any node, port or option makes the `-ea` run pass;
       - get the history: `git -C ~/git/knowvah/elk log -L 905,908:<LGraphUtil.java path>`;
       - file the `knowvah/elk` issue with `--label queue:ready`, or comment on an existing one;
       - journal the issue url as `ruling R2`.
     - **Port-defect arm:** fix the site or file the `follow-up` (stop 5), then rerun steps 1-3. The fix must not change
       any off-run case except toward `ok` or `both-throw`. Journal each change.
7. **Docs.** Make the edits listed in the write-set. Wording follows the files' style. State the counts as of this run.
   `docs/` prose has no frozen count (R1).
8. **Gates.**
   - `npx prettier --check` on the changed docs.
   - If `src/` changed: `npm run typecheck`, then the site's test file and the README's affected-file run.
   - Make one temporary commit: `git -c commit.gpgsign=false commit -m "wip(parity-worker-asserts): t2"`. If only the
     journal changed, fold it into T3's commit.

## Interface inputs (from T1)

T1's "Interface outputs": the CLI flag, the `assertions` key, and the detail forms.

## Acceptance criteria

- Given the base off-run and the post-T1 off-run, when compared on `category`, `detail` and `optionsOnly`, then 0 cases
  differ.
- Given the post-T1 off-run and on-run, when compared, then every changed case's detail names `AssertionError`, each is
  attributed to a site, and the list is journaled. Planning expects exactly 1.
- Given each distinct site, then it has exactly one journaled outcome: an R2 fork issue url (the `devAssert` unchanged),
  a fix with a red-first test, or a `follow-up` url with the diagnosis artifact.
- Given `docs/architecture/parity-dashboard.md`, `docs/conformance.md` and `docs/translation-rules.md`, then each names
  `--assertions on` as a diagnostic, sharded-only run whose summary the report refuses.

## Observability

N/A beyond T1: the journal holds the run's numbers.

## Rollback

Reversible: revert the commit. A filed issue stays filed, and the journal names it.

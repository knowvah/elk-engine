<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: `javac` controls and before-sides

## Context

D3 and D6. Nothing is committed by this task except journal rows (they ride with T2's commit). Paths are relative to
`packages/elk-engine/`.

## Write-set

`plans/recorder-splits/decision-journal.md`; `$TMPDIR/pm143/`; transient empty dirs `tools/vectors/<P>/` (removed
before the task ends; `git status --porcelain` must be clean apart from the journal).

## Steps

1. `git archive <base> | tar -x -C "$TMPDIR/pm143/base"` (no `git worktree`).
2. **Controls (D3)**, for the 13 recorders other than `JavaVectors`, one at a time, load below 12, `nice -n 10`:
   `mkdir tools/vectors/<P>`, then `ELK_VECTORS_CACHE=off tools/vectors/<s>-vectors.sh "$TMPDIR/pm143/control/<P>"`,
   `cmp` each file written with `test/golden/refs/java/`, `rmdir tools/vectors/<P>`. Check stderr for javac's
   compile (an empty dir makes `jp_run` compile; the extra `Picked up JAVA_TOOL_OPTIONS` line shows it). Journal one
   row per recorder: equal or different, the files, wall seconds. `LayeredSiteVectors` and
   `LayeredFrameworkVectors` (unpinned) decide D1; any other difference is stop 3.
3. **Sweep before-sides (D6)**, one at a time, load below 12, `phase` last: `tools/oracle/<x>-sweep.sh --force` for
   `pipeline labels compound routing order placement`, then `phase`; copy each `results.jsonl` to
   `$TMPDIR/pm143/before/<x>.jsonl`; journal sha256, line count and wall time.
4. **Dump before-sides.** For `pipeline`, `labels`, `compound`, `routing`: pick three case ids from the before-side
   (an `ok` case at least, and a `throws` case if one exists), run the sweep's `--dump <id> <out>` from
   `$TMPDIR/pm143/base/packages/elk-engine` (the base tree's scripts, single-file), output under
   `$TMPDIR/pm143/before/dump/<x>/`. Journal the ids.
5. Journal `uptime` before each JVM start (the queue rule) only when it made you wait.

## Acceptance criteria

- Given each of the 13 recorders, when its script runs cold through `javac`, then the journal records equal or
  different per ref file.
- Given the seven sweeps at the base, then seven before-side files exist with their sha256 journaled.
- Given the end of T1, then `git status --porcelain` shows only the journal (and the planner's brief, if uncommitted).

## Observability

N/A.

## Rollback

Reversible: nothing committed; remove `$TMPDIR/pm143/`.

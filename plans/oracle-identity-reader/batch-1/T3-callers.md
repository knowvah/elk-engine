<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: every script reads through the shared file

## Task

Write the fitness test first and see it name all sites. Then edit; every site is listed by
`grep -rn 'ELK_COMMIT")' tools --include=*.sh` and
`grep -n 'cat "$ELK_ORACLE_DIR/oracle-build.json"' tools/oracle/*-sweep.sh` (from `packages/elk-engine`).

1. **The pin, 45 reads:** the command inside `$(…)` becomes `oracle_pin`; the variable names stay.
   - 29 cached `tools/vectors/*-vectors.sh`: that line only (D2).
   - 8 uncached ones, `graph-json`, `graph`, `gson`, `guava`, `label-sizing` (two reads), `layered-label-metrics`, `metadata`,
     `transfer`: also source the reader.
   - `tools/oracle/{build,java-tests,dot-export-sweep,elkt-sweep,elkj-sweep}.sh`, `tools/melk/sync-sources.sh`,
     `tools/arm-search/instrument.sh`: also source the reader.
2. **The stamps, 12 `compute_stamp`:** `cat "$ELK_ORACLE_DIR/oracle-build.json"` becomes `oracle_manifest`. In `dot-export-sweep.sh`
   the same `cat` also takes the sweep sources: keep those in a `cat` of their own, right after it. The other nine sweeps source the reader too.
3. Correct a comment next to a changed line when it now says something false. Change nothing else: no renaming, no other helper.

Source line, after `repo-root.sh`:

```sh
# shellcheck source=tools/lib/oracle-identity.sh
. "$ROOT/tools/lib/oracle-identity.sh"
```

## Write-set

The 37 recorder scripts, the 12 sweeps, `build.sh`, `java-tests.sh`, `sync-sources.sh` and `instrument.sh` named above (53 scripts), and
`packages/elk-engine/test/architecture/oracle-identity.fitness.test.ts`.

## Read-set

[decisions.md](../decisions.md) D2, D4, D6, D7; `packages/elk-engine/test/architecture/elk-pin.fitness.test.ts` (the pattern: pure
rule functions, a scan, planted cases); `packages/elk-engine/test/architecture/oracle-build.test.ts:14-18` (it sources `build.sh`).

## Interface contracts

Input: `oracle_pin` and `oracle_manifest` from T2.

## Acceptance criteria

- Given the edited tree, when the ticket's grep runs, then it prints one line, in `tools/lib/oracle-identity.sh`.
- Given the fitness test, when it runs, then its three rules (D7) hold for the tree, it finds 12 stamps, and planted scripts break each
  rule: an inline `tr … <"$X/ELK_COMMIT"`, a `cat` of the manifest in `compute_stamp`, a call without a source line.
- Given two manifests that differ only in `builtAt`, when the `compute_stamp` of the compound and the dot-export sweep runs on each
  (functions loaded without `main`), then the stamps are equal. A one-off check, journaled; the live proof is T8.
- Given `git diff --stat`, when the diff is read line by line, then each script changed only its read, its source line or its stamp.
- Given `sync-sources.sh --check`, `instrument.sh classpath` and `java-tests.sh org.eclipse.elk.graph.util.ElkGraphUtilTest` (or
  another short class), when they run, then they exit 0. `instrument.sh probe` on a small recorder shows the pin arrives in `-Delk.commit`.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.

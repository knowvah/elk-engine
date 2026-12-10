<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: typed Java enumeration and the group split

**Owner:** orchestrator. **Budget:** 30 min. **Decisions:** [D0](../decisions.md#d0), [D1](../decisions.md#d1).

## Write-set

- `plans/int32-wrap-audit/sites/README.md` (create: § Method, § Program, § Counts)
- scratch under `$TMPDIR/i122/` (not committed)
- this mission's journal

## Read-set

- `.agent-notes/int32-wrap-audit-planning.md` (§ Program and run: the classpath, the loop and `IntOps.java`)
- `tools/oracle/elkt-sweep.sh:19-69` (the `build_classpath` the run sources; check the line range first)
- `plans/linkedlist-int32-cleanup/int32-sites.md:1-20` (the header and enumeration block to imitate)

## Steps

1. Check `uptime` (above 12: wait). Copy `IntOps.java` from the planning note to `$TMPDIR/i122/` and run it as the note
   says, under `nice -n 10`. Expect about 2,438 rows and no error output (stop 4 if far fewer or errors).
2. Tag each row with its bundle and its group:
   - **A** (T2): `core`, `core.debug.grandom`, `graph`, `graph.json`, `graph.text`, `graph.json.text`
     (`src`, `src-gen`, `xtend-gen`);
   - **B** (T3): `alg.common`, `alg.mrtree`, `alg.radial`, `alg.force`, `alg.disco`, `alg.rectpacking`, `alg.spore`,
     `alg.topdownpacking`, `alg.vertiflex`, `alg.graphviz.dot`, `alg.graphviz.layouter`;
   - **C** (T4): `alg.layered` `intermediate/` except `intermediate/greedyswitch/`;
   - **D** (T5): the rest of `alg.layered` except `p3order/`;
   - **#47**: `intermediate/greedyswitch/` and `p3order/` (240 rows at planning), not split out, counted only.
3. Build `java-to-ts.tsv`: for each Java file with a row, `rg -l '@see <bundle>/(src|src-gen|xtend-gen)/<path>.java'
   src --glob '!*.test.ts'` (for `xtend-gen`, the tag names the `.xtend` or the `.java`; try both). One line per Java
   file: Java path, TS files (comma-separated) or `-`. Count the Java files with no TS match and list them.
4. Write `A.tsv` … `D.tsv` (rows plus the TS files column) and record their counts in the journal (`evidence`).
5. Write `sites/README.md` § Method (D1, D2's rule in one paragraph, link to the tables), § Program (the run command
   and `IntOps.java` source, or a pointer to the planning note if identical), § Counts (per bundle, per kind, per
   context tag, #47's directories, generated rows). Leave § Summary and § Draft rule as headings for T6/T7.
6. `npx prettier --write plans/int32-wrap-audit/sites/README.md`; commit.

## Interface contract (consumed by T2-T5)

`$TMPDIR/i122/<G>.tsv`, tab-separated, one Java row per line: `bundle`, `java file:line` (path relative to
`plugins/org.eclipse.elk.<bundle>/`), kind, result type, left/variable type, right type, context tag, source text,
TS files (comma-separated, `-` when none). Tags are hints only.

## Acceptance criteria

- Given the run, when its rows are counted, then A + B + C + D + #47 equals the total, and each count is journaled.
- Given `java-to-ts.tsv`, when a Java file has no TS match, then it is listed in the journal with a first guess at the
  reason (generated, folded, unported) for the group agent to confirm.
- Given `sites/README.md`, when read, then it names the program, the classpath source and every count above.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: prose under `plans/` only.

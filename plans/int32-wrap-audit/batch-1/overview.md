<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: enumerate and split by group

The orchestrator runs the Java enumeration, builds the Java-to-TS map, splits both into the four batch-2 inputs, and
writes the method section of `sites/README.md`. One commit: `docs(plans): enumerate java int arithmetic for #122`.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-enumerate.md) | Typed Java enumeration, `@see` map, group split, method section | orchestrator | `sites/README.md`, `$TMPDIR/i122/*` | — | [x] |

## Exit

`$TMPDIR/i122/{A,B,C,D}.tsv` and `java-to-ts.tsv` exist, their row counts add up to the total minus #47's directories,
and `sites/README.md` states the program, the run, and the counts per bundle and per kind.

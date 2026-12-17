<!-- SPDX-License-Identifier: EPL-2.0 -->

# graphviz-layouter: stop conditions and push-forward

A **halt** stops the mission and puts the question in the final line. A **partial** files a `needs-ruling` issue (or
the `follow-up` named below) for that part only, leaves it as it is, and finishes the rest. Every stop that a
discrepancy causes is journaled with the diagnosis artifact: mechanism, origin `file:line`, causal chain, and what was
ruled out.

| # | Condition | Action |
| - | --------- | ------ |
| 1 | `--record-only` refuses the worktree (`verify_worktree`, as in #216) or a jar is missing | Halt: writing to `elk-oracle` other than through `build.sh` is the maintainer's. Comment the evidence on #216 |
| 2 | Regenerated `metadata.json` changes anything other than adding the six Graphviz provider keys | Halt T2, restore the ref, and diagnose. A changed landed row is a STOP (AD-13) |
| 3 | A generator change alters any landed generated file (a freshness test fails for a non-Graphviz bundle) | Diagnosis mode; fix in `tools/melk` within the 2-fix cap, else halt |
| 4 | The fake `dot` cannot drive a planned JVM row (hang, watchdog timeout, class-loading failure outside the p2 cache) | Diagnose with the planning probe as the reference. Push forward with the rows that record; name the dropped rows in the journal and in a `follow-up` (`cause:evidence-gap`) |
| 5 | A replay row differs from the JVM beyond AD-4 (value, count, request byte, message) | Diagnosis mode: instrument the oracle and the port. Fix the port within the 2-fix cap. A message that differs only in an Xtext syntax wording is D8's bar, journaled. Otherwise it is a partial, `needs-ruling` naming the rows |
| 6 | A decision in [decisions.md](decisions.md) proves wrong | Journal it. Push forward if the fix stays inside the task's write-set and changes no expected value; otherwise halt with the question |
| 7 | Real Graphviz rejects a request ELK writes (expected: `start = random-1` for `randomSeed = 0`) | Record Graphviz's stderr as the fixture and keep the row (both throw alike). Under R2, search `eclipse-elk/elk` and `knowvah/elk`, then file one `knowvah/elk` issue (`--label queue:ready`) to the fork-issue standard. No elk-engine issue |
| 8 | A landed test, vector or golden fails, or can pass only by changing its expected value (AD-13) | Halt that task and restore. A needed expected-value change is a `needs-ruling` naming the rows. Counts follow R1, journaled |
| 9 | `oracle-build.json` does not name `8bca22f4` with patches 0001-0004 | Rebuild with `packages/elk-engine/tools/oracle/build.sh` and journal it; if the rebuild fails twice, halt |
| 10 | A queue gate fails after 2 fix attempts on that check | Halt |
| 11 | A needed write lies outside the write-sets: `src/index.ts`, `src/layout.ts`, `package.json`, `docs-site/`, another mission's `plans/`, `~/.claude`, `~/git/knowvah/elk` or the main checkout | Halt with the question. A #247 ruling that arrives mid-mission is journaled and left for a later mission |
| 12 | The cold rerun (D7) changes a landed ref, or does not finish before T9's gate 7 | A changed ref: halt, as stop 8. Unfinished: wait in 9-minute polls. Do not squash until gate 7 has the full rerun |

## Push-forward (decide and journal)

- Whether `Cleanup`/`cleanup` survive as no-ops (D3), helper and sibling-file names, and splits for the 500-line and
  30-NLOC/CCN-10 limits (follow the mimic's per-block split of `setGraphAttributes`).
- The fake `dot`'s implementation (a POSIX `sh` wrapper over a Node or Java reader is fine), its control files, and how
  the recorder names the fixture per row.
- The row list beyond D6's minimum, row ids, and scenario reuse versus new `.elkt` scenarios (new ones go under
  `tools/vectors/graphviz-layouter-scenarios/`).
- Extra `THIRD_PARTY` bundles a recorder needs from the p2 cache (the probe needed `org.eclipse.core.runtime` and
  `org.eclipse.osgi` on top of `dot-vectors.sh`'s list).
- How the generator's injected-parameter table is shaped in `tools/melk/config.ts`, if D4's emitted shape holds.
- Filing `follow-up` issues (never `queue:ready`) for divergences and defects found on the way, after a search.
- Wording of docs, journal rows and issue comments.

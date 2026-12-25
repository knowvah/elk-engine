<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: sweep-skip-graphviz (issue #256)

- **D1. The sweep plan leaves the Graphviz algorithms out of the retarget tier.** `planModel` drops every listed algorithm whose id starts
  with `org.eclipse.elk.graphviz.`. The native and generated tiers are not filtered: no census model and no generated input names a
  Graphviz algorithm today, and one that did should fail loudly, not vanish from the plan.
- **D2. One new module, `tools/corpus/oracle-algorithms.ts`,** holds what the tools know about the oracle's algorithm list:
  `listAlgorithms(script)`, moved from the two identical copies in `sweep.ts` and `parity-report.ts`, and the predicate
  `runsInHarness(algorithm)`. Its comment names the two missing parts (below) and #254, which removes the exception.
- **D3. The report keeps the five rows and explains them in a section.** After the matrix, `## Algorithms without sweep cases` names the
  algorithms the harness cannot run and the reason. It is written only for algorithms that are listed, not runnable and without a case in
  the results, so it is never false over an older sweep. No cell text changes.
- **D4. `run.sh --list-algorithms` stays as it is.** It has four callers: `sweep.ts` (the defect), `parity-report.ts` (rows only) and
  `regen-elkt-refs.sh` / `regen-elkj-refs.sh`, which run with `ORACLE_REGISTRY=core` and get `box`, `fixed` and `random`, as their
  committed `_meta.json` files say. This answers the issue's "Not checked". The TS sweep reads `results.jsonl` only.
- **D5. Evidence is a full sweep into a scratch directory; the report is made from the default sweep.** The oracle identity has not
  changed since that sweep of 2026-12-09, so the report's numbers must not move.
- **D6. The harness is not changed.** A case that ends in an `Error` other than `StackOverflowError` gets a result line whose `id` is the
  whole input line (`ElkOracle.runCases`), and `sweep.ts` reports it as "no result line from run A". The verdict, `oracle-error`, is right;
  the class and message are lost. After this mission no planned case takes that path. T4 files it as a follow-up.

**The two missing parts.** `GraphvizLayoutProvider.layout` ends in `Platform.isRunning()` (`GraphvizLayoutProvider.java:146`, in the
`finally`), and `run.sh` has no `org.eclipse.core.runtime` on its class path: that is the `NoClassDefFoundError`. Before that line it starts
the machine's `dot`, which the oracle does not pin. So the verdict depends on the machine. Probe at planning, one generated graph with
`graphviz.dot`: `oracle-error` with Homebrew's `dot` on `PATH`; without it `throws`, a `RuntimeException` "The Dot executable was not found in
default paths. Please check your Graphviz installation."

## Auto-confirmed (unattended)

All of the above, at planning, 2026-12-22.

| Decision | Chosen | Rejected | Evidence |
| ---- | ---- | ---- | ---- |
| D1 | Filter in the plan (the issue's first option) | Drop the service entry, so the algorithms are not listed (its second option) | The entry is in ELK's own jar, and `LayoutMetaDataService` loads it by itself. Hiding it means a filter in the harness or a repacked jar. It would also take the Graphviz options out of the registry that parses every input, for the sake of the plan. |
| D1 | Same | Put `org.eclipse.core.runtime` and `org.eclipse.osgi` on the class path of `run.sh`, as `graphviz-layouter-vectors.sh` does | The cases would then run the unpinned `dot` of whatever machine sweeps, two JVM runs per case and a process in each. Pinning Graphviz in the oracle is #254 item 3, which is blocked by knowvah/dot-engine#220. |
| D1 | An id prefix | A list of five ids | The five come from one bundle and share one cause; the prefix is the bundle's id space. |
| D2 | A new module | Keep both copies and export the predicate from `sweep.ts` | `sweep.ts` has 500 lines, the limit. The two copies differ in a buffer size only. |
| D3 | A section | Change the text of the empty cells | Landed tests pin the cell texts for an algorithm without a case. The section gives the reason once, not in ten rows. |
| D3 | Keep the rows | Drop them | #209 D5: the report has a row for every algorithm the oracle lists. |
| D5 | Default sweep untouched | Overwrite it with the evidence sweep | Its verdicts are the committed report's. #248 makes the next real one. |

## Operational readiness

- **Observability:** no SLI, trace or dashboard. The signal is the exit code of `sweep.sh`: 0 again on a healthy oracle.
- **Rollback:** Reversible, by reverting the commit.
- **Scale:** the plan returns to 18,930 cases, about 2 minutes.
- **Failure modes:** a new oracle bundle that lists an algorithm the harness cannot run. Detection: `sweep.sh` exits 1 with
  `oracle-error` verdicts. Mitigation: extend `runsInHarness`, or complete the harness.
- **Compatibility:** no contract or schema changes. Nothing in this mission is irreversible.

## Corrections after the review (2026-12-22)

The decisions stand; two statements above are too strong.

- **D1, "fail loudly".** That holds where `dot` is installed: the case ends in a `NoClassDefFoundError`, so `oracle-error` and exit 1.
  Without `dot`, `graphvizTool.initialize()` throws a `RuntimeException` before the `try` in `GraphvizLayoutProvider.layout`, the harness
  records `throws` (`CaseRunner.java:65-66`), and `sweep.sh` exits 0.
- **Failure modes, "Detection".** For the same reason exit 1 shows only an algorithm that ends in a Java `Error`. One that ends in an
  exception shows as more `throws` than in the previous sweep. `docs/conformance.md` § 5 has a row for both.

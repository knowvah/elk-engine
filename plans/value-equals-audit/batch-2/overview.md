<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: three item tables (parallel)

Three read-only subagents (`sonnet`, effort `high`) run in one message, one per table. Each writes only its own file.
None of them edits `src/`, runs the oracle, commits or calls `gh`. The orchestrator checks each hand-back against its
task's acceptance criteria and commits the three files as one commit
(`docs(plans): tabulate value-equality rows for #121`).

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-entry-points.md) | Item 1: other equality entry points | subagent `t2-entry-points` | `audit/1-entry-points.md` | T1 |[x] |
| [T3](T3-containers.md) | Item 2: `Set`/`Map` receivers against AD-10 | subagent `t3-containers` | `audit/2-containers.md` | T1 |[x] |
| [T4](T4-overrides.md) | Item 3: `equals` overrides that call sites bypass | subagent `t4-overrides` | `audit/3-overrides.md` | T1 |[x] |

## What each prompt must carry (subagents start blank)

1. The relevant planning-note observations, as text: the candidate row, for T3.
2. Context: the port is a faithful TS port of ELK; the Java at `~/git/knowvah/elk-oracle/plugins/org.eclipse.elk.*`
   (pin `8bca22f4`) is the specification. Java `equals` versus JS `===`/SameValueZero is the hazard.
3. The task file's text, D1 and D2 from [decisions.md](../decisions.md), and the verdict vocabulary.
4. The write-set (one file), and the read-set: the task's list, plus `$TMPDIR/v121/java-eq.tsv` and `ts-typed.tsv`, with
   the absolute `$TMPDIR` path written out.
5. Boundaries:
   - never read or copy OpenJDK source (AD-9); behaviour comes from the Javadoc;
   - no edit outside the one file;
   - no `git`, no `gh`, no oracle run;
   - a verdict needs cited evidence.
6. Output: "Return only the structured result: the file path, row counts per verdict, and one line per `differs` or
   `unreachable-differs` row (Java cite, TS cite, separating input). No preamble, no trailing summary."

## Exit

The three files exist and pass `npx prettier --check`. Every candidate row of `java-eq.tsv` and `ts-typed.tsv` is in
a row or in a "same by type" count. The orchestrator re-derives two rows per table from source, plus every `differs`
row, and journals the spot check.

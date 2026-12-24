<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: the recorders and the short sweeps, cold

## Task

From `packages/elk-engine`, under `nice -n 10`, detached as the README says. Give each recorder script its own output directory under
`$TMPDIR` (never `test/golden/refs/`).

1. Start `elkj-vectors.sh` first, with `JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -Xmn3g -Xmx16g"` (`docs/architecture/elk-json-text.md`,
   "Cost"). It took 4 h 51 min in the last mission.
2. Beside it, in at most two lanes: the 28 other cached scripts, then the 8 uncached ones that read the pin. Independent scripts may share the lanes;
   check the load before adding the second. `label-sizing-vectors.sh` also has a `--corpus` mode (the thirteenth sweep).
3. In the same lanes, the short sweeps: `json`, `elkt`, `phase`, `order`, `placement`, `routing`, `pipeline`, `labels`, `loops`, `compound`,
   `dot-export --force` (D6), and `label-sizing-vectors.sh --corpus`. Between 3 seconds and 8 minutes each when the load is low. No two
   jobs may write the same directory.
4. Compare: every recorder output with `cmp` against its ref under `test/golden/refs/`, every sweep with T1's script against
   `before.sha256`.

A script that needs the reference JDK or platform refuses by itself; that is a stop, not a reason to skip it.

## Write-set

`../elk-oracle/vector-cache/`, `../elk-oracle/sweep/`, `test/corpus/.*-sweep/`, all through the scripts; the journal.

## Read-set

`before.sha256`; `docs/architecture/elk-json-text.md`, "Runbook"; `docs/architecture/elk-upgrade.md`, the sweep section.

## Interface contracts

Output for T8: every cached program has an entry under its new salt; 11 of the 12 stamped sweeps carry the new stamp (`label-sizing` has none).

## Acceptance criteria

- Given the new salts, when the 29 cached scripts run, then all 43 whole programs print `recorded` and the row programs print
  `rows 0/281` and `rows 0/126` (R1: journal other counts with the reason).
- Given all recorder outputs, when each is compared with its ref, then all are identical.
- Given the 12 short sweeps, when their digests are compared with `before.sha256`, then all are identical.

## Observability

N/A — the scripts' own `cache:` and `wrote` lines are the record; journal them with times.

## Rollback

Reversible: caches outside git.

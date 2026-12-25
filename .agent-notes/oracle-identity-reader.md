<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: oracle-identity-reader (issue #260, 2026-12-24)

Journal: `plans/oracle-identity-reader/decision-journal.md`.

## Observation: a failing command in a stamp's brace group is silent

- **Context**: Reviewing `compute_stamp` of the sweeps, `{ …; } | shasum -a 256 | cut …` called as `stamp="$(compute_stamp)"`.
- **Finding**: Bash turns errexit off inside `$(…)`, so a failed `cat` in the group is skipped and the rest is hashed; the
  status is 0 although the script has `set -euo pipefail`. `<command> || exit` inside the group ends the group's subshell,
  `pipefail` carries the status out and the assignment then stops the script (bash 3.2 and 5.3). The manifest read has
  that form since #260; the other parts of the stamps (`git rev-parse`, `jp_cat_sources`, the input hashes) do not.
- **Impact**: Write `|| exit` after a part that must not be missing from a stamp or a salt.
- **Confidence**: High (all 12 stamp functions run without a manifest, before and after)

## Observation: only the json sweep's results hold a time

- **Context**: Comparing every sweep with a digest from before the change.
- **Finding**: `test/corpus/.json-sweep/results.jsonl` has `"ms":<n>` in each row, so two equal sweeps differ in bytes.
  Without that field, and without `.stamp` and the `elkj` sweep's `wall.tsv` and `timings/`, every sweep directory is
  byte-equal after a rerun on the same oracle.
- **Impact**: Strip `,"ms":<n>` before a digest, as `docs/architecture/elk-upgrade.md` section 9 does before its `diff`.
- **Confidence**: High

## Observation: the Graphviz recorder can hang for good, not only for 600 s

- **Context**: `graphviz-layouter-vectors.sh` cold, under a load of 40 to 275.
- **Finding**: After 32 minutes `main` had ended, the output was complete, and the non-daemon `Graphviz Watchdog` thread was
  in an untimed `Object.wait()` (`GraphvizTool.java:544`). The second run ended after its usual 600 s. Details in #263.
- **Impact**: Past about 12 minutes, take a `jstack`; if it shows that state, stop the JVM and run the script again. The
  cache entry is written only when the JVM ends, so a stopped run records nothing.
- **Confidence**: High for the state; Medium for how it gets there (read in the source)

## Observation: the elkj sweep survives a reboot, `$TMPDIR` does not

- **Context**: The machine rebooted during `elkj-sweep.sh`, and later the job count was changed from 6 to 1.
- **Finding**: Both times the same command resumed under the same stamp and kept every chunk with a `.done` file; only the
  chunks in flight ran again, and the result is byte-equal to the earlier sweep. `--jobs` is not in the stamp. The reboot
  removed the logs and helper scripts under `$TMPDIR`. `caffeinate -i` alone did not keep the machine awake; no further
  sleep was logged with `caffeinate -i -s -m` on AC power.
- **Impact**: Stop and restart the sweep freely, without `--force`. Write a helper's rule in the journal, so that it can be
  made again. After a resume, `wall.tsv` counts from the first chunk's start, the gaps included.
- **Confidence**: High for the resume; Medium for `caffeinate` (one night)

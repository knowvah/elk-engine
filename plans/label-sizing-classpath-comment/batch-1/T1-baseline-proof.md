<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: baseline proof on the unedited script

## Context

[D3](../decisions.md#d3), [D4](../decisions.md#d4): only a baseline taken before the edit can show that a later
difference comes from the edit. At planning all three modes reproduced; T1 confirms it on the executor's machine state.

## Write-set

`plans/label-sizing-classpath-comment/decision-journal.md` (append). Scratch output only under `$TMPDIR`.

## Read-set

`packages/elk-engine/tools/vectors/label-sizing-vectors.sh` (whole file, 133 lines).

## Steps

1. Check `uptime` (stop 6), then `java -version` (21.0.1 expected).
2. From `packages/elk-engine/`, run the three modes into fresh directories, then compare:

   ```bash
   T="$(mktemp -d "$TMPDIR/lscc-base.XXXX")"; mkdir "$T/fixed" "$T/awt" "$T/corpus"
   nice -n 10 tools/vectors/label-sizing-vectors.sh "$T/fixed"
   nice -n 10 tools/vectors/label-sizing-vectors.sh --remeasure-awt "$T/awt"
   nice -n 10 tools/vectors/label-sizing-vectors.sh --corpus ~/git/eclipse-elk/elk-models "$T/corpus"
   cmp "$T/fixed/label-sizing.json" test/golden/refs/java/label-sizing.json
   cmp "$T/awt/awt-remeasure.json" test/golden/refs/java/layered-label-metrics.json
   cmp "$T/corpus/label-sizing-corpus.json" ~/git/knowvah/elk-oracle/sweep/label-sizing/label-sizing-corpus.json
   ```

3. Journal the three results, each mode's summary line and the wall times.

## Acceptance criteria

- Given the unedited tree, when the three modes run into fresh directories, then all three outputs are
  `cmp`-identical to their references, and the journal says so.
- Given any difference, then stop 2 fires before any edit.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: nothing is written outside the journal and `$TMPDIR`.

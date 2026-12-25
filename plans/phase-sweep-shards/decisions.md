<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: phase-sweep-shards

## Auto-confirmed (unattended)

Taken at planning on 2026-12-19 with nobody present, on `251d4e77`, 12 cores. Timings are wall-clock seconds of test files in a
full `npm run coverage`, from vitest's JSON reporter.

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | Split into four test files; keep the 900 s limit of each | several `it` in one file; a measured limit; a rerun rule alone |
| [D2](#d2) | A case's shard is its ordinal among the selected cases, modulo 4 | by model index; by strategy |
| [D3](#d3) | One shared helper holds the sweep; a test ties the files to the shard count | four copies; a file list nobody checks |
| [D4](#d4) | The other sweeps stay as they are | split `pipeline`, `routing` and `order` too |
| [D5](#d5) | Write the rerun rule in `CONTRIBUTING.md` | nothing for what remains |

## D1: four files {#d1}

**Context.** #236 offers three options: split the sweep, let the limit follow a measured budget, or keep it and write a rerun
rule.

**Evidence.**

| Run | `phase-sweep` | Next slowest | Whole suite |
| --- | ------------- | ------------ | ----------- |
| Baseline | 567 | `pipeline-sweep` 230 | 579 |
| Four files, first run | 127 each, started at 253 | `pipeline-sweep` 251 | 390 |
| Four files, second run | 177, 204, 177, 178 | `pipeline-sweep` 234 | 328 |

In the baseline every other file had finished after 274 s; the phase sweep alone held the gate open for five minutes more.

**Decision.** Four files. vitest runs files in parallel, so each gets its own worker and its own 900 s. The margin rises from 1.6
to 4.4 times, above that of `pipeline-sweep` (3.8), and the gate gets about four minutes shorter. The limit does not change.

<!-- Code review: the 900 s margin is 4.4 here (second prototype run, slowest shard 204 s) and 5.0 in plans/roadmap.md (final gate
run, slowest shard 180 s). Revisit if the margin is cited elsewhere. -->

**Rejected.** Several `it` in one file: each gets its own limit, but they still run one after the other, and the gate stays as
long. A limit that follows a budget: it raises the limit to get green, which the queue rules forbid, and the gate stays long. The
rerun rule alone: an unattended planner still loses about 13 minutes or stops as `blocked`.

**First run.** vitest sorts files by the duration it recorded last time, and files it has not seen by size. The new files are
small, so the first run starts them last. That is the 390 s run; judge the timing on the second one.

## D2: shard by ordinal {#d2}

**Evidence.** Per-case times of one run without coverage (184 s, 15,101 cases), summed per shard:

| Rule, four shards | Seconds per shard |
| ----------------- | ----------------- |
| model index mod 4 (the issue's suggestion) | 38.0, 27.6, 72.1, 46.6 |
| ⌊model index / 2⌋ mod 4 | 50.8, 62.2, 14.7, 56.4 |
| ordinal of the selected case mod 4 | 46.2, 46.0, 45.9, 46.1 |

Cost sits in a few large models, and no strategy stands out, so spreading the cases of each model over the shards balances them.
Each case imports its model anew, so nothing is shared that a split would repeat, apart from reading `results.jsonl`.

**Decision.** Apply the stride rule first, unchanged, then take every fourth selected case. The union over the shards is then
exactly today's selection for any stride.

## D3: one helper, tied to its files {#d3}

The body of today's test moves to `test/helpers/layered-phase-sweep-shard.ts`; a shard file only calls it with its number. The
risk of the split is a shard that nobody runs: a missing file drops a quarter of the cases and every gate stays green. A unit
test therefore lists `test/corpus/phase-sweep-*.test.ts` and checks that file `<n>` calls shard `<n>`, for 1 to the shard count
and no others.

The assertion `expect(mismatches.join('\n')).toBe('')`, the title "every case matches the oracle" and the verdict functions move
verbatim: AD-13 freezes what they check. The `describe` title and the log line gain the shard.

## D4: the other sweeps stay {#d4}

#236 left open whether the sweeps with the same limit come close. Measured in the baseline: `pipeline` 230 s, `routing` 192 s,
`order` 162 s, `placement` 41 s, all of 900 s. `loops` (144 s) and `compound` (144 s) have 3,600 s. `pipeline` and `routing`
have timed out once, at a load above 400, where nine tests failed on a limit; no split of one file helps there.

## D5: the rerun rule {#d5}

The comments on #236 show limits of 1 s, 10 s and 60 s failing under outside load as well. The split does not change those. One
paragraph in `CONTRIBUTING.md`, beside the coverage gate, says how to recognise such a failure and what to do, so nobody reads
it as a defect or raises a limit.

## Operational readiness (auto-confirmed)

Observability: the sweep's log line, now one per shard with `shard=<n>/4`; nothing else. Scaling: the count is one constant plus
one file, and D3's test fails when they differ. On-call: N/A, test tooling with no runtime. Rollback: **Reversible** (revert the
commit). Compatibility: nothing published changes; `PHASE_SWEEP_DIR` and `PHASE_SWEEP_STRIDE` keep their meaning.

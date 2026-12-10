<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: reach check of `:395` and `:403`

## Context

#128: "check whether any other case reaches `:403`: run the loops, phase and pipeline sweeps at stride 1 with
assertions on, or with only these two sites live." The suite already runs with assertions on
(`test/setup/dev-assertions.ts`), but both sites are comments, so they check nothing. D4 makes one site live per pass,
in a scratch edit, over all nine layered sweep tests.

## Read-set

- `src/alg/layered/p4nodes/bk/ThresholdStrategySimpleThresholdStrategy.ts:15-21`, `:230-252`.
- `src/java/lang/DevAssert.ts` (`devAssert`); the port's `DoubleMath.fuzzyEquals` (find it with LSP).
- `test/corpus/{phase,order,placement,routing,pipeline,labels,loops,compound,label-sizing}-sweep.test.ts`: the
  `*_SWEEP_STRIDE` and `*_SWEEP_REPORT` variables, and how a throw becomes a verdict.

## Write-set

`plans/threshold-space-diagnosis/{diagnosis,decision-journal}.md`. Scratch, never staged:
`ThresholdStrategySimpleThresholdStrategy.ts`, and reports under `$TMPDIR/p128/reach/`.

## Steps

1. Check that the nine sweep caches exist and that their stamps are fresh (each test skips or fails when a cache is
   missing). Journal the case counts. A missing or stale cache is not rebuilt here: journal it and run the rest.
   #139 already tracks the cache key's missing patch series, and patch 0004 is a SPOrE patch.
2. For each sweep test, confirm that a throw inside a case becomes a per-case verdict (as in `loops-sweep.test.ts`'s
   `mismatches`). One that aborts on the first throw is noted and handled per D4.
3. **Pass A (`:395` only).** Apply the scratch edit of D4 to the `:395` site, then run
   `npx vitest run src/alg/layered/p4nodes/bk/` to see the unit and vector suites still pass. Their result is part of
   the evidence: a unit test that fails here reaches the site. Then run each sweep test with `<NAME>_SWEEP_STRIDE=1`
   and `<NAME>_SWEEP_REPORT=$TMPDIR/p128/reach/A-<name>.txt` under `nice -n 10`, detached when long. Collect the
   cases whose verdict is an `AssertionError` from this file and line.
4. Restore (`git checkout -- <file>`). **Pass B (`:403` only).** Same as pass A.
5. Restore. `git diff --exit-code 0569fc8f -- src/` must be empty (stop 10).
6. Confirm hits on the JVM per D4 (all if 10 or fewer, otherwise 10 spread across sweeps). A port hit that the JVM
   does not reproduce: stop 5.
7. Write `diagnosis.md` § "Reach": per pass and sweep, the cases checked, the hits (case ids), the JVM confirmations,
   and the unit tests that failed in step 3. Answer #128's question in one sentence: does any case reach `:403`? If
   T1's mechanism predicts the hit set, compare the prediction with the list. Commit (batch-2 overview).

## Interface contracts (output for T3 and T4)

`diagnosis.md` § "Reach" ends with:

```text
Reach :395: <n> cases (<sweeps>); JVM-confirmed <k>
Reach :403: <n> cases (<sweeps>); JVM-confirmed <k>
```

## Acceptance criteria

- Given pass A, when the nine sweep tests run at stride 1, then the loops case of #112 is among the `:395` hits (a
  positive control; if it is absent, the scratch edit or the run is wrong, so diagnose before going on).
- Given pass B, when the same runs finish, then `diagnosis.md` states the `:403` hit set, possibly empty, with the
  number of cases checked per sweep.
- Given each hit set, then the JVM-confirmed hits throw at the same line under
  `-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy`.
- Given the worktree after T2, then `git diff 0569fc8f -- src/` is empty.

## Observability

N/A: scratch instrumentation only; nothing is committed under `src/`.

## Rollback

Reversible: `plans/` documents only. The scratch edit is restored before the commit.

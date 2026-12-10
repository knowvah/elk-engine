<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: end-label-rule-scope (auto-confirmed at planning, 2026-12-09)

These use the queue form, and the queue rules in the system prompt win over this file.

- **A stop that blocks only part of the work:** check the standing rulings first. Then run
  `gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it, and finish the
  rest.
- **A stop that blocks the whole mission:** journal it, commit the work as a temporary commit, and end with the
  driver's halted line, with the question in the final line.

## Halts

1. **Writes outside the allowed set.** That is a write outside the README's file table, `$TMPDIR` and `gh`. Under R2,
   `gh issue create --repo knowvah/elk` is allowed. Nothing is ever written to `~/git/knowvah/elk` or under
   `packages/elk-engine/src/`. If more than three files beyond the table would need changes, halt.
2. **Baseline red.** `npm run typecheck`, `npm run format:check` or the full suite fails on the untouched tree.
3. **Layout changed.** An off-mode check of [D4.1](decisions.md#d4) fails: the off-mode suite differs from the base, or
   the corpus off-run differs from `erl-base-off.json` in any case. Passing a `TestController` must not change a layout.
   Halt in diagnosis mode. The likeliest mechanism is an `install` throw (`IllegalStateException`) from a nested
   layered run.
4. **A test changes (AD-13).** That is an existing test title, assertion, expected value, tolerance, ref, vector or
   golden that would have to change, including the three `withEndLabelRule` tests (`unsized-end-labels.test.ts:91-117`).
   File `needs-ruling` for those rows and finish the rest. New tests are additions. Their count rises under R1,
   journaled.

## Triage (partial, then continue)

5. **A newly live assert fires** ([D5](decisions.md#d5)). That is an `AssertionError` in a selected run that the base
   run did not have.
   - Diagnose it, and give the artifact.
   - The oracle under `-ea` decides between R2 and a `follow-up`.
   - Those rows keep the whole-layout rule through a named id set, journaled.
   - If every selected run of a runner fires, that runner keeps `withEndLabelRule` as it is, journaled. The other
     runners go on.
6. **The hook misses the processor.** A selected run throws at `EndLabelPreprocessor.java:377`
   (`EndLabelPreprocessorPlacement.ts`) under the new helper. That means a path ran the processor without a controller
   notification. Instrument which path it was. That runner keeps `withEndLabelRule`, and you file a `follow-up`
   (`cause:tooling`) with the path.

## Mechanics

7. **Oracle drift or load.**
   - `oracle-build.json` must name `8bca22f4…` with patches 0001-0004, and
     `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins` must be empty. If not, rebuild with
     `tools/oracle/build.sh` and journal it.
   - Before each sweep, oracle run, corpus run and full suite, check `uptime`. Above 12, wait. Run under `nice -n 10`,
     detached, and poll in the foreground for at most 9 minutes at a time.
8. **Repeated failure.** The same gate fails twice in a row after fix attempts. Halt that task with the diagnosis so
   far. This does not count a vitest "timed out in 5000ms" under load that passes when its file is rerun alone.

## Push-forward (decide and journal, do not stop)

- Helper and constant names, JSDoc wording, and the fixture loader for D6.
- Whether the listener matches by `instanceof` or by constructor (D2).
- A split that `tools/complexity/check.ts` forces on a touched function, and Prettier's formatting.
- Doc sentences, journal rows, issue bodies and the #138 comment.
- The shrink of an R2 repro and its `fix/<slug>` name.
- Commenting on an existing open issue instead of filing, when the search finds one with the same cause.
- A `follow-up` for anything else found on the way. Never `queue:ready` on elk-engine.

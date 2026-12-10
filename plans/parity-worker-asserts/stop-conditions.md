<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: parity-worker-asserts (auto-confirmed at planning, 2026-12-09)

These use the queue form, and the queue rules in the system prompt win over this file. A stop that blocks only part of
the work: check the standing rulings first, then `gh issue create --label needs-ruling` with one `cause:` label, naming
the exact part; journal it, and finish the rest. A stop that blocks the whole mission: journal it, commit the work as a
temporary commit, and end with the driver's halted line, with the question in the final line.

## Halts

1. **Writes outside the allowed set.** A write outside the README's file table, `$TMPDIR` and `gh`. Under R2,
   `gh issue create --repo knowvah/elk` is allowed; nothing is ever written to `~/git/knowvah/elk`. The oracle is used
   read-only, with outputs to `$TMPDIR`. It is rebuilt only through `tools/oracle/build.sh` (stop 8). A source file
   outside T2's site directory that a port fix would need: stop that part and file a `follow-up`.
2. **Baseline red.** `npm run typecheck`, `npm run format:check` or the README's affected-file run fails on the
   untouched tree.
3. **Parity changed.** The post-T1 off-run differs from the base off-run in any case's `category`, `detail` or
   `optionsOnly` (D5). T1 must not change a plain run. Halt T1 in diagnosis mode. The likeliest mechanism is the
   end-label wrap (D4) or a worker that reads the switch wrong (D1). A decision that cannot be followed as written is
   also stop 3.
4. **A test changes (AD-13).** An existing test title, assertion, expected value, tolerance, ref, vector or golden would
   have to change, including `ts-layout-shards.test.ts:170` and the "parses flags and defaults" `toEqual`. File
   `needs-ruling` for those rows and finish the rest. New tests are additions; their count rises under R1, journaled.

## Triage (partial, then continue)

5. **A port defect out of reach.** A site fires, the oracle under `-ea` does not, and the mechanism lies outside the
   site's directory, or its fix would change an expected value. File a `follow-up` (`cause:translation-gap`) with the
   artifact: mechanism, origin, causal chain, ruled out. Leave the site as it is. A fix without a stated mechanism is a
   halt, not a done.
6. **An unexpected delta.** The on-run differs from the off-run on a case whose TS detail does not name
   `AssertionError`. For example, an assert's thunk with a side effect, or non-determinism between runs. Diagnose it:
   rerun that case alone in both modes. If a cause exists in `src/`, treat it as stop 5. If the case differs between two
   off-runs as well, it is run-to-run noise: journal it and file a `follow-up` (`cause:tooling`).

## Mechanics

7. **Repeated failure.** The same gate fails twice in a row after fix attempts. A vitest "timed out in 5000ms" under
   load that passes when its file is rerun alone does not count. Halt that task with the diagnosis so far.
8. **Oracle drift or load.**
   - `oracle-build.json` must name `8bca22f4…` with patches 0001-0004, and
     `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins` must be empty. If not, rebuild with
     `tools/oracle/build.sh` and journal it.
   - Before each sweep, the oracle run and the full suite, check `uptime`. Above 12, wait. Run them under
     `nice -n 10`, detached, and poll in the foreground for at most 9 minutes at a time.

## Push-forward (decide and journal, do not stop)

- The test fixture for D4 (T1 step 4), as long as its expectation comes from running it without the rule (an
  `AssertionError`) and with the rule (laid out).
- The wording of error messages, doc sentences, journal rows, issue bodies and the #137 comment.
- How the R2 repro is shrunk, and its `fix/<slug>` name.
- Commenting new evidence on an existing open issue instead of filing, when the search finds one with the same cause.
  Example: the rule's selection count on #138.
- Prettier's formatting, and a split that `tools/complexity/check.ts tools/corpus` forces on a touched function.
- A `follow-up` for anything else found on the way. Never `queue:ready` on elk-engine.

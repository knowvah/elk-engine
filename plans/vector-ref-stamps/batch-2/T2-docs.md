<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: runbook and docs

#248 moves the pin by this runbook next, so a wrong command here costs that mission. Read each passage before you edit it, and
cite TypeScript and Java by construct, not by line (two fitness tests check that).

## Task

1. **`docs/architecture/elk-upgrade.md`:**
   - Section 5, step 3: a vector script "checks that the oracle was built from it". `layered-label-metrics-vectors.sh` passes
     the pin and checks no oracle (D7); say so.
   - Section 7, introduction: one or two sentences with the rule. Every ref under `test/golden/refs/java/` carries the pin,
     under `oracle` or `elkCommit`, except the list in `test/golden/vector-ref-stamps.test.ts`, which fails for any ref a
     move leaves behind. A new recorder stamps its ref or joins the list with a reason.
   - Section 7.2: re-record `layered-label-metrics.json` first, where the diff is the stamp line only, then run
     `--remeasure-awt` and `cmp` (D6). Replace "so a pin move does not change it".
   - Section 7.3: the introduction says these refs do not change on a pin move. Except `layered-label-metrics.json`, whose
     stamp line does.
   - Section 9: the `label-sizing` comparison leaves the stamp out on both sides (D5), for example
     `diff <(grep -v '^  "oracle": ' "$B/label-sizing-corpus.json") <(grep -v '^  "oracle": ' "$ELK_ORACLE_DIR/…") >/dev/null`.
     Adjust the sentence above the block that says an unchanged oracle gives byte-equal files.
   - Section 11: add `test/golden/vector-ref-stamps.test.ts` to the tests that fail between the bump and the re-record.
2. **`docs/architecture/text-sizing-seam.md`,** section 4, step 3: both files carry the pin, so the remeasure equals the
   snapshot only at the same pin.
3. **`docs/conformance.md`:** the "Reference platform" paragraph of part 7f2 says the snapshot's "file records only `jdk`". It
   records `jdk` and the pin. The platform is still recorded only in that paragraph.
4. **`.agent-notes/last-ulp-bar.md`:** mark the observation "a new pin-stamping recorder runs into a frozen count" as
   superseded (#173, then #214: the count is gone and the exempt list decides).
5. `grep -rn "layered-label-metrics\|label-sizing" docs packages/elk-engine/test packages/elk-engine/tools --include='*.md' --include='*.ts' --include='*.sh' --include='*.java'`
   and correct any other sentence the stamp made false. Leave history and finished-mission counts (D8).

**Prove the new commands.** Run sections 7.2 and 9 as rewritten on T1's scratch outputs: the `cmp` is silent, and the section 9
comparison says `same` for T1's `before` against its `after`, and `DIFF` once a size in a scratch copy is changed. Journal it.

## Write-set

`docs/architecture/elk-upgrade.md`, `docs/architecture/text-sizing-seam.md`, `docs/conformance.md`,
`.agent-notes/last-ulp-bar.md`.

## Read-set

[decisions.md](../decisions.md) D5-D8; `packages/elk-engine/test/docs/elk-upgrade-runbook.test.ts` (what it extracts from the
page).

## Interface contracts

Input: T1's output. Output: none.

## Acceptance criteria

- Given the runbook, when its section 7.2 and section 9 commands run at one pin, then they report equality.
- Given a "before" corpus file without a stamp, when section 9's comparison runs against a stamped one with equal rows, then it
  prints `same: label-sizing`.
- Given the edited docs, when `npx vitest run test/docs test/architecture` and `npm run format:check` run, then both pass.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: draft rule, gates, filing, records and squash

**Owner:** orchestrator. **Budget:** 60 min (most of it the coverage run). **Decisions:** [D6](../decisions.md#d6),
[D7](../decisions.md#d7).

## Write-set

- `plans/int32-wrap-audit/sites/README.md` (§ Draft rule)
- `plans/roadmap.md` (an appended `## Revision <date> (int32-wrap-audit)` section; no earlier line changes)
- `.agent-notes/int32-wrap-audit.md` (novel observations)
- this mission's journal, and the README's batch table and mission summary

## Steps

1. Write § Draft rule in `sites/README.md` (D6): the amended § 1.1 row covering `++`/`--` (JLS 15.14.2) and unary `-`
   (JLS 15.15.4, `Int32.neg`), and the "keep bare" criteria of D2 with one precedent row each. Say that
   `docs/translation-rules.md` is not edited.
2. Run queue gates 1-7 in order, and journal each result as a `gate` row.
   - Gate 4: check `uptime`, start `npm run coverage` detached under `nice -n 10`, and poll it (queue rules).
   - Gate 6: fix any new CodeQL finding on a touched line; accept one only as a proven false positive, journaled.
   - Gate 7: `git diff --exit-code <base> -- test/golden/refs/` must be clean (D7). No recorder input changed unless a
     conversion moved a value past 2^31 in a recorder's replay; if a replay test failed, stop 3 already applies.
   - Also: `git diff <base> -- '*.test.ts'` shows only added lines (no changed expected value; AD-13).
3. Filing, after `gh issue list --state open --search "<symbol>"` for each:
   - `blocked` (stop 3) and `deferred` (stop 6) rows go in **one** `follow-up` issue with `cause:translation-gap`,
     each row with its Java and TS cites and its diagnosis line; a row that needs a changed expected value goes in a
     `needs-ruling` issue instead;
   - a Java defect (stop 7) gets a `knowvah/elk` issue under R2;
   - an unfinished group (stop 9) is named in the #122 comment, not filed.
4. Comment on #122: the tables' path, counts per verdict per bundle, converted statements and wrap cases (with red
   lines), anything filed, the draft rule, the gates. Leave the labels (the issue closes when the branch merges).
5. Append the roadmap revision, in the shape of the earlier revisions.
6. Write `.agent-notes/int32-wrap-audit.md` (anything novel beyond the planning note; if nothing, journal that).
7. Fill the README's batch table, and add `## Mission summary (<date>)` in the shape of
   `plans/value-equals-audit/README.md`'s.
8. Write-set check: `git diff --name-status <base>` lists only the README table's paths and the brief. Journal it.
9. Tag the tip `int32-wrap-audit/pre-squash`. Run `git reset --soft <base>`, then one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject: per the push-forward list, at most 72 characters, lowercase, no period.
   - Body (lines at most 80): why (Java `int` wraps, `number` does not); the method (typed enumeration, `@see` map)
     and counts; converted statements per bundle and the wrap cases; what was filed; gates 1-7.
   - Footer: `Refs: #122`. No attribution lines (queue rule).
10. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all are green and each has a journal row with its numbers.
- Given the squash, when `git log --oneline <base>..HEAD` runs, then it prints exactly one commit, and the
  `int32-wrap-audit/pre-squash` tag holds the per-task history.
- Given `plans/roadmap.md` and every `*.test.ts`, when diffed against the base, then only added lines appear.
- Given #122's comments, when read, then the last one carries the per-bundle verdict counts and the draft rule.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: the one commit can be reverted, and the tag keeps the per-task commits.

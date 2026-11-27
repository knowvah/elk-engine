<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: gates, filing, records and squash

**Owner:** orchestrator. **Budget:** 45 min (most of it the coverage run).

## Write-set

- `plans/value-equals-audit/audit/README.md` (§ Draft rule)
- `plans/roadmap.md` (an appended `## Revision <date> (value-equals-audit)` section; no earlier line changes)
- `.agent-notes/value-equals-audit.md` (probe sources from T5, and novel observations)
- this mission's journal, and the README's batch table and mission summary

## Steps

1. Write § Draft rule in `audit/README.md` (D4). It has these parts:
   - the Java concept (`contains`/`indexOf`/`remove(Object)`/`removeAll` on a list, and a hashed key or element whose
     class overrides `equals`);
   - the TS form (`some`/`findIndex` with `equals`; `JavaHashMap`/`JavaHashSet` with a strategy; `===` only for
     identity classes, and for `String`/`Integer`/enum);
   - the `Double`/`Float` `-0.0` caveat;
   - the precedents.
2. Run queue gates 1-7 in order, and journal each result as a `gate` row.
   - Gate 4: check `uptime`, start `npm run coverage` detached under `nice -n 10`, and poll it (queue rules).
   - Gate 6: fix any new CodeQL finding on a touched line. Accept one only as a proven false positive, journaled.
   - Gate 7: `git diff --exit-code <base> -- test/golden/refs/` must be clean (D6). If a fix changed a recorder's
     port-side input, rerun that recorder per the queue rule first, and journal it.
3. Filing, after `gh issue list --state open --search "<symbol>"` for each:
   - rows past D3's cap, rows halted by stops 1, 2 or 7, and `unreachable-differs` rows with a weaker-than-AST proof go
     in **one** `follow-up` issue with `cause:translation-gap`, listing each row with its Java and TS cites;
   - a stale count in `docs/translation-rules.md` gets a comment on an open `cause:stale-doc` issue, or one `follow-up`
     issue with that label (D5);
   - stop 3 rows get a `needs-ruling` issue, stop 9 rows a `knowvah/elk` issue (R2).
4. Comment on #121. Include:
   - the audit's path and its counts per verdict per item;
   - the fixed rows with their red and green lines;
   - any issue filed;
   - the draft rule (D4);
   - the gates.

   Leave the labels: the issue closes when the branch merges. Comment on #185 that #121's audit has landed on
   `chore/issue-queue` (cite base and subject, not the sha: the maintainer re-signs). Change no label.
5. Append the roadmap revision, in the shape of the earlier revisions.
6. Write `.agent-notes/value-equals-audit.md`: the probe sources, and anything novel. If there is nothing novel beyond
   the planning note and the probes, journal that.
7. Fill the README's batch table, and add a `## Mission summary (<date>)` section in the shape of
   `plans/layouter-equals/README.md`.
8. Write-set check: `git diff --name-status <base>` lists only the README table's files, T5's call-site/test pairs and
   the brief itself. Journal it.
9. Tag the tip `value-equals-audit/pre-squash`. Then run `git reset --soft <base>`, and make one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject: per stop-conditions push-forward (`fix(<scope>): …` if a fix landed, else `docs(plans): audit java value
     equals in collection calls`), at most 72 characters, lowercase.
   - Body:
     - why: Java collections compare by `equals`, while the port compared by identity or SameValueZero;
     - the method (typed enumeration on both sides) and the counts;
     - each fix with its oracle evidence;
     - what was filed;
     - gates 1-7.
   - Footer: `Refs: #121`. No attribution lines (queue rule).
10. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all are green and each has a journal row with its numbers.
- Given the squash, when `git log --oneline <base>..HEAD` runs, then it prints exactly one commit, and the
  `value-equals-audit/pre-squash` tag holds the per-task history.
- Given `plans/roadmap.md`, when diffed against the base, then only appended lines appear.
- Given #121's comments, when read, then the last one carries the per-item verdict counts and the draft rule.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: the one commit can be reverted, and the tag keeps the per-task commits.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: constant comment, docs, rule draft

**Agent:** orchestrator. **Budget:** 45 min.

## Task

1. **The constant (D6).** Rewrite the JSDoc of `MAX_STACK_DEPTH` in `packages/elk-engine/src/java/lang/StackDepth.ts`
   with every point of [D6](../decisions.md#d6-the-constants-comment), including the D5 probe result. Adjust
   `checkStackDepth`'s JSDoc only where it names the sites ("a loop that replaces a tail call" stays). Wrap at the
   file's width (prettier). The code, the value, the message and `StackDepth.test.ts` stay unchanged: check with
   `git diff -U0 -- packages/elk-engine/src/java/lang/StackDepth.ts` that only comment lines change.
2. **Docs (D8).** Update, by symbol name, never `.ts:<n>`:
   - `docs/conformance.md`: every "#167" / "`needs-ruling`" wording about the check (start with
     `grep -n "167\|checkStackDepth\|MAX_STACK_DEPTH" docs/conformance.md`). State the ruling and the D1 rule once in
     the AC6 entry. List the new sites by class and method, grouped by bundle.
   - `docs/architecture/alg-layered.md` § 8.3, `alg-layered-placement.md`, `alg-layered-routing.md`,
     `alg-layered-labels.md`, `alg-layered-pipeline.md`, `alg-common.md` § 5, `alg-packing.md` § 3.4: one sentence
     where each describes a site that now checks.
   - `alg-force-disco.md` § 5, `alg-trees.md` § 7 and `core-engine.md`: the "pending #167" wording, if any, becomes
     the ruling.
   - Run `npx vitest run packages/elk-engine/test/architecture docs-site/test` (citation and include-range fitness
     tests) and `npm run docs:build`.
3. **Rule draft (D7).** Search first: `gh issue list --state open --search "translation rule recursion"` and
   `--search "explicit-stack"`. Then file one issue: `gh issue create --label follow-up --label cause:platform`, titled
   like `rules: draft a translation rule for recursion at input depth (AC6, #167)`. Its body holds the draft § 6.11
   text, in the style of § 6.10: when a recursion becomes a loop (input depth, the AC6 and B8 recipes), the verbatim
   twin test, `checkStackDepth` and its count, the D2 exclusions, and the precedent sites by class. Add a line that
   adoption is the maintainer's decision, as #185 was. Never `queue:ready`.
4. **sites.md:** an outcome on every row, from the track reports.
5. Commit: `git -c commit.gpgsign=false commit -F <file>`, subject like
   `docs(stack-depth): record the depth-check ruling and its sites`.

## Write-set

`packages/elk-engine/src/java/lang/StackDepth.ts` (comments only), `docs/conformance.md`, the
`docs/architecture/*.md` files named above, [sites.md](../sites.md), the journal.

## Acceptance criteria

- Given the diff of `StackDepth.ts`, when it is read, then only comment lines change, and the JSDoc names the ruling,
  the measured oracle depths of #67, #70, #76, #166 and D5, and why 1,000,000 was rejected.
- Given `grep -rn "needs-ruling" docs/ | grep 167`, when T6 ends, then it prints nothing.
- Given the fitness tests and `npm run docs:build`, when T6 ends, then both pass.
- Given the follow-up issue, when it is filed, then it carries `follow-up` and exactly one cause label, and holds the
  draft rule text.

**Observability:** N/A, no new observable operations. **Rollback:** Reversible (revert the commit; close the issue).

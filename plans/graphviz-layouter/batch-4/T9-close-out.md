<!-- SPDX-License-Identifier: EPL-2.0 -->

# T9: close-out and squash

**Owner:** orchestrator. **Budget:** 60 min plus the wait for the cold rerun.

## Steps

1. **Cold rerun (D7).** Wait for every script T1 started to log `exit 0` (9-minute polls). Copy nothing by hand:
   rerun each script into `packages/elk-engine/test/golden/refs/java`, where it hits the now-warm cache, and run
   `metadata-vectors.sh` and `graphviz-layouter-vectors.sh` once more.
2. **Queue gates 1-7** on the final tree, each result journaled: `npm run format:check`, `npm run typecheck`,
   `npm run complexity` (read the report), `npm run coverage` (detached, `nice -n 10`; compare with the `plan` baseline,
   counts per R1), `npm run docs:build`, `npm run codeql` (fix any finding; accept only a Java-faithful quirk or a
   proven false positive, journaled), and `git diff --name-status <base> -- packages/elk-engine/test/golden/refs/`.
   That last diff lists only `M metadata.json` (additions only) and `A graphviz-layouter.json`.
3. **Issues.** Comment on #177 and #178: what landed, the refs and counts, #247 for the entry and page, and that #178
   item 4 remains. Comment on #95 briefly. Labels stay as they are. If stop 7 fired, give the `knowvah/elk` issue
   number. File `follow-up` issues (search first, one cause label each) for anything found on the way.
4. `plans/roadmap.md`: append `## Revision <date> (graphviz-layouter)`, as earlier missions did; never edit an earlier
   line. Write `.agent-notes/graphviz-layouter.md` with what was novel (the fake-`dot` stdin rule, the injected
   generator table, anything T3 found).
5. Mark the README batch table and add a `## Mission summary (<date>)` section, as `plans/graphviz-dot/README.md` has.
6. **Squash.** Tag `graphviz-layouter/pre-squash`; `git reset --soft <base>`; one commit
   `git -c commit.gpgsign=false commit -F <file>`. Subject: `feat(graphviz): port the layouter with an injected
   runner`. The body says why (the #177 ruling; nothing exported, #247; evidence against the real class through a
   replaying `dot`; the cold rerun). Footer: `Refs: #177` and `Refs: #178`, no attribution lines. Lines ≤ 80,
   subject ≤ 72. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then each is green and journaled, and gate 7 lists only the two named refs.
- Given `git log <base>..HEAD`, when read, then it shows exactly one commit with both `Refs:` lines, and the tag
  `graphviz-layouter/pre-squash` holds the per-task history.

**Observability:** N/A. **Rollback:** Reversible (`git revert` of the squash; the tag keeps the history).

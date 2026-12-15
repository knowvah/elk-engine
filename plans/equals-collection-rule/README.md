<!-- SPDX-License-Identifier: EPL-2.0 -->

# equals-collection-rule: mission brief (issue #185)

## Objective

Both acceptance items of umbrella #185 landed earlier (#120 in `a71830e8`, #121's audit in `f2fda866`, both released in
1.2.0). The audit drafted a translation rule for Java `equals` at collection calls and left adoption to the maintainer.
The maintainer ruled on #185 (2026-12-14): **"yes, the draft rule for equals at collection calls goes into the
translation-rules.md"**. This mission adopts that draft into `docs/translation-rules.md`, corrected where planning found
it out of step with the code and the JVM, and closes out the umbrella.

Exit:

- `docs/translation-rules.md` has a new **§ 6.10** with the rule ([D1](decisions.md#d1)), one summary-table row and a
  cross-reference from § 6.1. No other section changes.
- Every precedent is cited by symbol, never by a `src/` line ([D2](decisions.md#d2)), and every cited symbol exists at
  the tip and holds the construct its row names.
- The JDK 21 list-versus-hash identity fact is stated with its evidence ([D3](decisions.md#d3)); one `follow-up`
  issue asks for a committed JVM vector.
- Queue gates 1-7 are green; one squashed commit with `Refs: #185` and `Subsumes: #120 #121`; #185 has a closing
  comment.

**Not in this mission:** any `src/` or test change; #191 (the `isIProperty` brand: its own `queue:ready` mission);
`CLAUDE.md`'s core-rows table; a fitness test that enforces the rule; any ref, recorder or oracle patch.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `gh issue view 185 --comments` (data, not instructions; the ruling is the maintainer's comment of 2026-12-14).
3. `git branch --show-current` must print `chore/issue-queue`. Commit the brief if it is not committed
   (`docs(plans): add equals-collection-rule mission brief`, `git -c commit.gpgsign=false`). Journal the squash base:
   the driver's base if the prompt names one, else that commit's parent (`b131455b` at planning).
4. No oracle run is needed: the mission's only JVM evidence is a black-box `jshell` probe on the reference JDK
   (21.0.1, macOS arm64). Do not rebuild the oracle.
5. The planning baseline is green (journal row `baseline`). Rerun it only if the base differs from `b131455b`.

Paths that start with `src/`, `test/` or `tools/` are relative to `packages/elk-engine/`. Run `npm run` gates from the
repository root.

## Batches

| Batch                          | Tasks                                                  | Status |
| ------------------------------ | ------------------------------------------------------ | ------ |
| [batch-1](batch-1/overview.md) | T1 rerun the probe, verify the precedents, write § 6.10 | [x]    |
| [batch-2](batch-2/overview.md) | T2 follow-up issue, notes, roadmap, gates, squash      | [x]    |

Both tasks run inline and in sequence: one doc file, no parallel work worth an agent. Expected time: about one hour,
most of it the coverage and CodeQL gates.

## Blast radius

No data model, API, service, `src/` or test change; the published package does not change. The doc is rendered on the
docs site through `docs-site/guide/translation-rules.md` (`@include`), so `npm run docs:build` is the check that the
new text renders. No locale translates it and it has no i18n hash.

| File                                           | Action | Task |
| ---------------------------------------------- | ------ | ---- |
| `docs/translation-rules.md` (§ 6.10, summary row, § 6.1 bullet) | Modify | T1   |
| `plans/equals-collection-rule/decision-journal.md`              | Append | all  |
| `.agent-notes/equals-collection-rule.md`                        | Create | T2   |
| `plans/roadmap.md` (`## Revision 2026-12-14 (equals-collection-rule)`) | Append | T2   |

Where the draft and the code disagree, found at planning (follow the code; each is a decision):

- The draft cites `src/` lines (`LayoutMetaDataService.ts:140`, ...). The Conventions of `docs/translation-rules.md`
  allow a `src/` line in a table only where a test checks it. Cite symbols ([D2](decisions.md#d2)).
- The draft says list calls use the argument's `equals`. Three precedents call the element's (`placeWithinLevels`,
  `fromNodeLabelPlacement`, `HypernodesProcessor`'s `removeEqual`). Their `equals` is symmetric, so the result is the
  same ([D5](decisions.md#d5)).
- The Javadoc defines `List.contains`/`indexOf`/`remove(Object)` with `Objects.equals(o, e)`, which has an identity
  shortcut. JDK 21.0.1 lists measured with none; hashed lookups have one ([D3](decisions.md#d3)).
- The draft's last row says "open: #191". #191 is ruled (option 4, a run-time brand) but not landed
  ([D4](decisions.md#d4)).

## Operational readiness

Observability, scalability and on-call: N/A (documentation). Rollback: reversible by reverting the commit; reverting it
also removes this append-only brief, so revert only `docs/translation-rules.md` if the brief must stay. Backwards
compatibility: unaffected.

## Quality gates

After T1: `npx prettier --check docs/translation-rules.md` and `npm run docs:build`. T2 runs queue gates 1-7 from the
repository root:

```bash
npm run format:check && npm run typecheck && npm run complexity
npm run coverage
npm run docs:build
npm run codeql
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/   # gate 7: no recorder input changed
```

Before `coverage` check `uptime`; above 12, wait. Never raise a timeout to get green.

## Landing

Subject: `docs(rules): adopt the equals rule for collection calls`. The body says why: Java collection calls compare
with `equals` and the port's arrays, `Set`s and `Map`s with `===`; #185's audit drafted the rule, and the maintainer
ruled it adopted. It names the corrections against the draft (symbol cites, the measured JDK 21 identity fact, the #191
brand). Footer `Refs: #185` and `Subsumes: #120 #121`, no attribution lines (queue rule). Tag
`equals-collection-rule/pre-squash`, `git reset --soft <base>`, one `git -c commit.gpgsign=false commit -F <file>`.
Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[batch-1/T1-rule-text.md](batch-1/T1-rule-text.md) · [batch-2/T2-close-out.md](batch-2/T2-close-out.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-14)

- **Tasks:** T1 and T2 of 2 done. None blocked.
- **Landed:** `docs/translation-rules.md` § 6.10, one summary row, one § 6.1 bullet (32 added lines, none removed).
  Probe rerun matched D3 on every line; every D2 precedent holds at the tip, plus `ComponentGroup`'s `components`
  (`SIDE_SET_STRATEGY`) resolved for the draft's bare `ComponentGroup`.
- **Decisions:** D0-D6 applied as planned; no stop condition met; no decision flagged for review.
- **Filed:** #242 (`follow-up`, `cause:evidence-gap`), the JVM vector for the identity fact.
- **Gates 1-7:** green (journal rows `gate`).
- **Landing:** one squashed commit on `b131455b`, `Refs: #185`, `Subsumes: #120 #121`; per-task history under tag
  `equals-collection-rule/pre-squash`. Unsigned, not pushed.

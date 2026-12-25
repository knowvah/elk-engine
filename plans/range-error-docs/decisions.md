<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: range-error-docs (issue #193)

## Auto-confirmed (unattended)

Planned unattended on 2026-12-18 from `/plan-mission --unattended next --branch chore/issue-queue`. The maintainer's
ruling on #193 (2026-12-10, confirmed 2026-12-18) is the specification: "Stay with the local idiom. Use RangeError, make
sure to document the APIs which may throw RangeError and document why this may happen so one can see a mechanism to fix
should the error arise." Each decision below is the planner's recommendation inside that ruling, with what was rejected
and the evidence. An earlier brief, `range-error-inventory`, was withdrawn for its red baseline and was never
committed; this plan was made afresh on `222de10b`.

### D1

**Question.** Which `RangeError`s are documented?

- **Chosen:** every explicit `throw new RangeError` in non-test `packages/elk-engine/src/`, and every caller through
  which input can reach one. At `222de10b` there are 8 statements in 6 files:
  `Random.setSeed` (also run by the constructor), `Random.nextInt`, `PriorityQueue` constructor, `JavaMath.round`,
  `checkStackDepth`, `InternalNodeModelUtils.getLine`, and `ChangeAwareArrayList.#checkElementIndex` /
  `.#checkPositionIndex`. T1 settles the list of reaching callers.
- V8 raises `RangeError` itself when a recursion exhausts the stack. That is the one a library user is likeliest to
  meet, so the new section covers it in one paragraph that points to the existing stack-depth text. The translation
  rule for recursion depth stays with #246.
- Rejected: `Random.nextInt` only (the issue's title). The ruling says "the APIs which may throw RangeError".
- Rejected: an audit of every built-in that can raise one (`new Array(n)`, `repeat`, `BigInt`). Planning listed
  them and saw no input that reaches one; no test proves that. T1 adds a row only if a probe shows one.

### D2

**Question.** Where is it documented?

- **Chosen,** three places, each for its reader:
  1. `@throws RangeError` in the TSDoc of each throwing member and each reaching caller: what triggers it, what the Java
     does in the same state, what to change to avoid it. This includes the public entry points
     `IGraphLayoutEngine.layout`, `RecursiveGraphLayoutEngine.layout` and `layout()`, which the API reference shows.
  2. A section `## Port RangeErrors {#port-range-errors}` in `docs/conformance.md`: one table row per throwing member.
  3. One sentence in `docs/translation-rules.md` § 6.7, beside AD-16b, that records this ruling and links the section.
- Rejected: `docs/architecture/public-api.md` (it lists exports, not behaviour) and the site guide (its 23 locales
  would need a translation each).

### D3

**Question.** How does the table stay true?

- **Chosen:** `packages/elk-engine/test/architecture/range-error-sites.fitness.test.ts`: the table's `(file, member)`
  keys equal the members that contain `throw new RangeError(`, and each such member's doc comment has an
  `@throws RangeError` line. Evidence that prose alone drifts: #222 found 14 of about 65 line citations stale within
  weeks. The test cites members by name, never by line (`repo-ts-citations.fitness.test.ts` rejects line citations).
- Rejected: prose only; and checking the reaching callers too, which would need a call graph.

### D4

**Question.** What evidence backs "the Java at the same state"?

- **Chosen:** read the pinned Java for each ELK, EMF or Xtext site and the Javadoc for each JDK one (AD-9: never OpenJDK
  source), and run scratch oracle probes under `$TMPDIR` for the grandom inputs of D5. No committed ref changes.
- Rejected: new rows in `grandom-generate.json`. The ruling accepts the class difference, so a replay would have to map
  exception classes to compare nothing new.

### D5

**Question.** Which tests pin the ruling?

- **Chosen:** additive tests only, each asserting `RangeError` and its message. Planning ran each input on the port at
  `222de10b` and got the message shown:

  | Input | Message |
  | ----- | ------- |
  | `new Random(1).nextInt(-2147483648)` | `bound must be a positive 32-bit integer: -2147483648` |
  | `.elkr`: side constraint, the four `outgoing` sides 0 | `bound must be a positive 32-bit integer: 0` (`randomPortSide`) |
  | `.elkr`: `bipartite graphs`, `nodes = 1`, `edges total = 1` | the same (`connectBipartite`) |
  | `.elkr`: `graphs`, `nodes = 0`, `edges total = 1` | the same (`randomInt`) |
  | `setProperty(CoreOptions.RANDOM_SEED, 1.5)`, then `RecursiveGraphLayoutEngine.layout` with `layered` | `Random seed 1.5 is not a safe integer` |

  The last row is reachable through the public object model. Java cannot hold the state (`Integer`). Through
  `layout(json)` a seed of `1.5` or `2 ** 60` did not throw (`layered`, `force`, `random`).
- No existing test is edited (`Random.test.ts` already asserts `RangeError`, as the ruling wants).

### D6

**Question.** Does R2 (ELK defects go to the fork queue) apply to the grandom inputs, where Java throws as well?

- **Chosen:** no. Each input asks for something that cannot exist (an edge in a graph without nodes, a side drawn from a
  zero total), and both sides reject it. The journal records this.
- `.agent-notes/grandom.md` names one satisfiable case: a bipartite graph with hierarchy whose compound node draws
  `cn = 1`. 40 `.elkr` seeds did not reach it, because `RandomGraphGenerator` sets `HIERARCHY_CHANCE` to 0 on that
  path; only the options API can. T1 probes it on the port. If it throws, T1 confirms it on the oracle and files one
  `knowvah/elk` issue under R2.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: staging-text-cleanup (issue #130)

Pre-made at planning (unattended run, 2026-11-27). Each is binding for the executor; a contradiction is stop 3. The
rulings in force were checked: R1 does not apply (no count changes); R2 does not apply (no ELK defect). Proposed P4
("stale prose may be fixed in any mission") is not in force and is not relied on: #130 itself asks for these edits.

## Auto-confirmed (unattended)

### D1. Scope: #130's sites plus every site of the same class in `alg.layered`, one rule for all {#d1}

**Decision.** Groups A, B and C of [sites.md](sites.md): #130's checked sites, its candidates, the two sites of its
comment, and the 18 rows of the same class the planning grep found (`IntermediateProcessorStrategy.ts:266-268`, the 7f
and 7f2 test headers outside #130's list, the replay helpers' "absent until T1" and "staged arm" comments). One rule:
a comment or doc line that states, in the present or future tense, a staged state a mission has since ended ("stays
staged until T8", "throws until 7f", "absent until T1's recording") is rewritten to say what the code does now, after
reading that code. A line that reports history in the past tense stays. A rewrite claims no more than the code or a
recorded measurement shows (for p3order, #130's coverage measurement; see sites.md group A).

**Rejected.** (a) Only the five "checked" sites: leaves #130's candidates and comment sites open, and the queue rule
"fix the class, not the site" asks for every site in the bundle. (b) A wider sweep of every bundle and of
`docs/conformance.md`: the planning grep found no stale staging text outside `alg.layered` and its helpers, and
conformance bullets are dated records (D5).

**Evidence.** Planning grep (README, "Mission start" step 6) at `7e79e7b2`: 44 files hit, classified in sites.md.

### D2. `LayeredOrderVectors.java`: edit the parenthetical and prove the recorder output unchanged {#d2}

**Decision.** T3 rewrites only the parenthetical of `LayeredOrderVectors.java:26-27`, then reruns
`tools/vectors/layered-order-vectors.sh` cold into scratch (`ELK_VECTORS_CACHE=off`, `nice -n 10`, load below 12) and
compares the output with the committed `test/golden/refs/java/layered-order.json` (3,761,948 bytes) by `cmp`. Equal
bytes satisfy queue gate 7 ("rerun every recorder whose inputs the mission changed") with no ref change.

**Rejected.** (a) Leave the Java comment and file `needs-ruling`: #130 asks for "the maintainer's word that no rerun is
wanted"; a rerun that proves the output byte-identical makes that question moot, and costs about 10-25 s of JVM time
(`layered-order` 10-11 s in `plans/recorder-pin-source` and `plans/vector-recorder-debts`, 25 s in
`plans/layered-arm-search`). (b) Edit without a rerun: breaks gate 7.

**Consequence.** A `cmp` difference is stop 4 (AD-13: never commit a regenerated ref).

### D3. Comments and prose only; leftover staging code stays and goes to one follow-up issue {#d3}

**Decision.** The mission changes comment lines in `.ts` and `.java` files and prose in `docs/architecture/*.md`, and
nothing else: no code, no type, no `it`/`describe` title, no string literal, no assertion, no ref. Where the code
itself is staging scaffolding that no longer has a job (an `INJECTED` map of arms that are wired now, the
`LabelDummySwitcher.test.ts:107` detector of a "ported in mission" throw, the `existsSync` fallback behind
`HAS_PORTED_COMPARATOR`, the skip-until-recorded paths of the replay rows), its comment says what it does now (for
example "injects the class directly, as 7f2 did when the arm was staged; the arm is wired now"), and T4 files **one**
`follow-up` issue, `cause:tooling`, that lists every such site for a later removal. A stale test title found on the way
goes into a second issue, `cause:stale-doc`, only if there is one (#62 is the precedent for title changes).

**Rejected.** Removing the scaffolding here: it changes what tests run and skip, which is more than #130 ("every fix is
comment-only or prose-only") and needs its own coverage and suite evidence.

### D4. Proof that the edit is comment-only {#d4}

**Decision.** T4 runs two checks over `git diff <base>` and journals both:

1. Every changed line (`git diff -U0 <base> -- src test tools | grep -E '^[+-]' | grep -vE '^(\+\+\+|---)'`) is, after
   its `+`/`-` and leading whitespace, a comment line: starts with `//`, `/*`, `*` or `*/`.
2. For every changed `.ts` file, the esbuild transform of the base version and of the final version are equal, with
   options `{ loader: 'ts', legalComments: 'none', minifyWhitespace: true }` (`require('esbuild')`, a dev dependency).
   Check 2 catches a "comment" line that sits inside a string or template; check 1 catches type edits, which esbuild
   drops. Planning showed the options strip every comment, JSDoc included, and keep identifiers and strings
   (`DebugUtil.ts`: a JSDoc edit leaves the output equal, an identifier edit changes it).

For `LayeredOrderVectors.java`, check 1 plus D2's `cmp`.

**Rejected.** The TypeScript scanner: the installed `typescript` is 7.0.2, whose package exposes no `createScanner` or
`createSourceFile` (checked at planning).

### D5. Out of scope: dated records and `plans/` {#d5}

`plans/` is append-only archaeology (CLAUDE.md), and the dated bullets of `docs/conformance.md` record what was true on
their date. Neither is edited. The executor greps `docs/conformance.md` (9 hits at planning) and journals each hit as a
record; a present-tense, undated stale sentence there, if any, goes into the D3 follow-up issue instead of an edit.

### D6. No `.claude/settings.autonomous.json`

The queue driver (`.claude/mission-driver.sh`) runs the executor with its own permissions, as for every earlier queue
mission; no settings file is generated.

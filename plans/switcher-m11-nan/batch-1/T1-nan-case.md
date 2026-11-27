<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the direct NaN case

## Context

#123's ruling (option 3): pin M11 with a direct case on `computeSpaceEfficientAssignment`
(`LabelDummySwitcherSpaceEfficient.ts:24`, `LabelDummySwitcher.java:407`), expected value from the Java. The state is
the one #123's probe printed at the switcher's entry: two NaN-wide label dummies, `le3` on `[1, 1]` and `le4` on
`[1, 2]`, every layer width 0.

## Write-set

`src/alg/layered/intermediate/LabelDummySwitcherSpaceEfficient.test.ts` (create), the journal.

## Read-set

`LabelDummySwitcherSpaceEfficient.ts` (whole), `LabelDummySwitcherLabelDummyInfo.ts:17-112`,
`LabelDummySwitcher.ts:160-175`, `LabelDummySwitcher.java:404-549` and `:668-735` at the pin,
`test/helpers/TestGraphCreator.ts:77-184,1077-1080`, `LabelDummySwitcherSites.test.ts:1-30` (style and imports),
[decisions.md](../decisions.md) D1-D4.

## Steps

1. **Recheck D4 against the Java** before writing any code: walk `:429-444`, `:452-468`, `:480-523` and `:544` with
   the D2 input and write the trace into the journal (kind `plan`), including the D4 correction to #129's step 2. If
   the Java gives another expected call, stop 3.
2. Write the file per D1-D3: SPDX header; a header comment citing #123 (option 3), #129, #48 and the Java lines, and
   saying the expected value is derived from the Java, not recorded, because no recorder can carry a NaN; the
   fixture of D2; the stub of D3 with its `java:544` comment; the assertions:
   - the constructor's ranges (`le3` `[1, 1]`, `le4` `[1, 2]`);
   - the `assignLayer` calls in order: exactly two, `le3 → 1` then `le4 → 1` (assert on info identity and layer).
   Put a one-line comment by the expected calls citing `java:433-435,493,516` and the probe (`[NaN, 1, 1] → 1`,
   `[NaN, 1, 2] → 1`), and one saying M11 (`:118`, `-1`) would give `le4 → 2` because layer 2's potential is 0.
3. Run `npx vitest run src/alg/layered/intermediate/LabelDummySwitcherSpaceEfficient.test.ts`. A failure here is stop
   5 (the port), not a reason to edit the expected value.
4. `npm run typecheck`, `npx prettier --check` on the file, `npm run complexity`, and
   `npx vitest run test/architecture` (SPDX and the fitness functions). Journal each.
5. Commit: `git add` the file and the journal, `git -c commit.gpgsign=false commit -m "test(layered): add the direct
   nan case of the space-efficient switcher"` (a per-task commit; the squash comes in T3).

## Acceptance criteria

- Given the D2 input, when `computeSpaceEfficientAssignment` runs on the port, then the stub records exactly
  `[[le3, 1], [le4, 1]]` and the case passes.
- Given the info constructor on the D2 graph, then the ranges are `[1, 1]` and `[1, 2]`.
- Given the file, then it cites #123, #129 and the Java lines, states the D4 correction, and no other `src/` file
  differs from the base.
- Given the task gates, then typecheck, prettier, complexity and the architecture tests are green and journaled.

## Observability

N/A: a unit test; no runtime operation.

## Rollback

Reversible: delete the new file.

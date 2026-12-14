<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the arm check and the compound site table (#157)

**Context.** [D1](../decisions.md#d1). The table's structural test accepts any line that exists.

**Read.** `src/alg/layered/LayeredCompoundSites.test.ts`; `tools/vectors/compound-site-arms.mjs`;
`tools/complexity/inventory.ts:1-110` (the `oxc-parser` pattern); `docs/architecture/alg-layered-compound.md:318,435-445`.

**Interface output** (consumed by T2; names are push-forward):

```ts
interface ArmSpec { readonly file: string; readonly line: number; readonly arm: string } // arm: 'if[1]', 'fn', …
/** True when an arm of that form starts on that line of `source`. */
function hasArm(source: string, line: number, arm: string): boolean;
/** The specs (files relative to PACKAGE_ROOT) whose line starts no such arm, each as '<file>:<line> <arm>'. */
function missingArms(specs: readonly ArmSpec[]): string[];
```

## Steps

1. Journal the tool's "before": `node tools/vectors/compound-site-arms.mjs`, under `nice -n 10` (about 100 s). Expected:
   exit 1, 72 taken, six `NOT FOUND`.
2. **Red, helper.** `test/helpers/source-arms.test.ts`, on small literal sources: each row of D1's table; `if` without
   `else` has arm 1; `a && (b || c)` has operands 0-2 and not 3; `??`; a logical expression inside a call inside another
   one is its own branch; `else if` is keyed on the line of its own `if`; an expression that starts on one line and
   continues on the next is keyed on the first; a method and a function declaration for `fn`; a comment or string that
   looks like a branch is none; an added first line moves the answer by one; an unparsable source and an unknown arm form throw.
3. **Green, helper.** Parse each file once. A parse error throws an error that names the file.
4. **Red, table.** Add one `it` to `LayeredCompoundSites.test.ts`, beside the structural one, which stays as it is:
   `missingArms(specs)` equals `[]`, with D1's three steps in the message. It must fail with exactly the six entries of
   #157. Journal them.
5. **Green, table.** In `CompoundGraphPreprocessorSegments.ts` entries: `254 → 255`, `438 → 439` (`deepOutMerged`);
   `214 → 215`, `218 → 219`, `259 → 260`, `302 → 303` (`deepToParentPort`). The old text of each line, at
   `2cd3e876`, is on the new line.
6. Run the tool over the whole table. Expected: exit 0, "every named arm is taken". Planning's counts for the six: 1, 1,
   2, 4, 2, 2.
7. **Mutant.** Add a blank line at the top of `CompoundGraphPreprocessorSegments.ts`, see the new test fail, restore the
   file, and confirm with `git status`.
8. Docs: the file comment of the test (`:9-11`) and `alg-layered-compound.md` say that the suite checks the entry names
   an arm and that the tool, run by hand, checks it is taken. Update "19 rows with named arms, 0 not taken, 49 s" from
   step 6's run, and say what to do when the suite's check fails.

## Acceptance

- Given the uncorrected table, when the new test runs, then it fails and names exactly the six entries.
- Given the corrected table, when the tool runs, then it exits 0 with 78 entries taken.
- Given an added line above a named arm, when the suite runs, then the new test fails and its message says how to fix it.
- Given the diff of the table, then only six `line` values differ.

**Quality bar.** `npx tsc --noEmit`; `npx vitest run test/helpers/source-arms.test.ts src/alg/layered/LayeredCompoundSites.test.ts`.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.

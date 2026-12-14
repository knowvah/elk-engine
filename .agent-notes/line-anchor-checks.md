<!-- SPDX-License-Identifier: EPL-2.0 -->

# line-anchor-checks: execution observations (issue #186, 2026-12-12)

Beyond the planning notes (`line-anchor-checks-planning.md`).

## Observation: v8 keys some functions and branches above the line where they start

- **Context**: comparing `armsOf` (`test/helpers/source-arms.ts`) with a `coverage-final.json` over 10 layered files, then with
  `ast-v8-to-istanbul` 1.0.7 on the compiled code of every non-test file in `src/`.
- **Finding**: a position without a source-map segment takes the one before it. So a construct that starts its own line is
  keyed by v8 on the line of the preceding token in two cases. (1) An arrow function that is a call argument or a property
  value: `devAssert(` newline `() =>` at `ForsterConstraintResolver.ts:379` is `:378` in v8, and after another argument it is that
  argument's line. (2) A logical or conditional expression with a parenthesised first operand, `(a || b) && c`: seven sites,
  among them `LGraphUtilPorts.ts:45` (v8 `:44`) and `PortPlacementCalculator.ts:280` (v8 `:279`).
- **Impact**: an `fn` entry in an arm table should name a member or a declared function, and a `binary-expr` or `cond-expr`
  entry a branch that does not start a line with a parenthesis. All entries today do.
- **Confidence**: High

## Observation: v8's line numbers run ahead in a file with a literal U+2028 or U+2029

- **Context**: the same comparison over `src/`.
- **Finding**: `src/java/util/regex/Pattern.ts:18` holds both characters in a comment. Every later key of that file is two
  lines higher in the coverage data than in an editor, `git` or `lineStartsOf`, which end a line only at a line feed.
- **Impact**: do not copy a line number for that file from a coverage report.
- **Confidence**: High

## Observation: `$ELK_SOURCE_DIR` can be ahead of the pin

- **Context**: reading the Java line of each corrected Math cell in `../elk`.
- **Finding**: the checkout is at `7da82fb1`; `BreakingPointInserter.java:329` there is not the pinned line.
- **Impact**: read a cited Java line at the pin, not from the working tree:
  `git -C ../elk show 8bca22f4:plugins/<Java site path> | sed -n <line>p`. The table's Java sites omit `plugins/`.
- **Confidence**: High

## Observation: the parity report's times follow the machine's load

- **Context**: regenerating `docs/parity-report.md` for a changed note.
- **Finding**: with other projects running, the `TS ms` cells were about 1.5 times the committed ones for a sweep started
  at load 11, and about 1.3 times for one started at load 5. `tsMs` is wall time, so any neighbour shows in it.
- **Impact**: the time cells are not comparable between two versions of the report unless both runs were on a quiet machine.
- **Confidence**: Medium

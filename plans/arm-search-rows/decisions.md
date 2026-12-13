<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: arm-search-rows (issue #156)

## Measured at planning

2026-12-13, tree `369b8570`, nothing committed.

1. **Same encoding.** The refs at commit `71d29035` (under the local tag `layered-arm-search/pre-squash`) hold the ten rows as recorded in
   November. Every row those refs share with today's refs is byte-identical (808 order rows, 540 compound rows). So the ten rows should come
   out byte-identical too.
2. **Predicted refs.** Today's refs with the November rows put in place, and `rowCounts` adapted:

   | Ref                     | Rows                                               | Bytes      | SHA-256                                                            |
   | ----------------------- | -------------------------------------------------- | ---------- | ------------------------------------------------------------------ |
   | `layered-order.json`    | 820 -> 826 (`scenarios` 89 -> 91, `sites` 62 -> 66) | 3,918,912  | `3265231e6864746fec73c89af45be5440fee08d61d884e0efceba6fdeab0d80a` |
   | `layered-compound.json` | 557 -> 561 (`sites` 41 -> 45)                       | 12,671,618 | `92991d323b0f83c537e4999f01e3ca9101b195b3a7fe06098fe71cde39e26a35` |

   This is a cross-check, not a source. The committed refs come from the recorders.
3. **Dry run.** In a scratch copy with the predicted refs, `src/alg/layered`, `test/helpers` and `test/architecture` gave 3 failed and 24,976
   passed. The three failures are the three lists of the ruling. With the ten ids added, all of `src/alg/layered` passed. The full suite was
   not run that way.
4. **Arms.** `tools/arm-search/screen.sh --each` on the three committed `candidates.json` files: the ten candidates take the 17 arms at
   today's tree, none throws. The graphs in the withheld patch equal the candidates.
5. **Coverage** in the dry run (lines / statements / branches / functions, `src/alg/layered` tests only):

   | File                                       | Baseline entry                | With the rows             |
   | ------------------------------------------ | ----------------------------- | ------------------------- |
   | `NorthToSouthRoutingStrategy.ts`           | 69.69 / 69.69 / 62.5 / 100    | 100 / 100 / 100 / 100     |
   | `SouthToNorthRoutingStrategy.ts`           | 69.69 / 69.69 / 62.5 / 100    | 100 / 100 / 100 / 100     |
   | `ModelOrderNodeComparatorHelperDummies.ts` | 88.63 / 88.63 / 83.33 / 100   | 94.31 / 94.31 / 95 / 100  |
   | `ModelOrderPortComparatorIncoming.ts`      | 95.34 / 95.34 / 88.23 / 100   | 95.34 / 95.34 / 91.17 / 100 |

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-13. Each lists what it rejected and the evidence.

### D1

**The ruling covers exactly the ten ids in the three lists.** `ROW_NAMES` gets five, `LAYER_SWEEP_ROWS` one, `DIFFERING_ROWS` four. Another
inventory that a full run turns up (a count or an id list) falls under ruling R1: change it with the evidence, and journal the old value, the
new value and the reason. Anything that is not an inventory is stop 3.

- Rejected: option 4 of the issue (no rows). The maintainer chose option 1.
- Rejected: exempting the new rows by a filter in the tests. It would hide rows from the inventories.

### D2

**Row positions: the order rows last in `layered-order.json`; the compound rows at the end of `SITE_ROWS`.** The compound block then lies after
`sites/HierarchicalNodeResizingProcessor/fixedGraphSize` and before the throw rows and the #60 rows. The four ids go into `DIFFERING_ROWS`
between `sites/JsonDebugUtil/loggedCompound` and `sites/CompoundGraphPreprocessor/mergeInDeep`.

- Evidence: the hand-off comment on #156 names this position, and the November recording used it, so the predicted ref can be compared by hash.
- Rejected: after `EVIDENCE_ROWS`, as the file's last rows. It is a purer append, but it departs from the hand-off for no gain: base rows
  keep their bytes and order either way.

### D3

**New recorder code goes into new helper files, not into the helpers the patch names.**

- `LayeredOrderVectorsArmSearch.java` (`extends LayeredOrderVectorsScenarios`; `LayeredOrderVectorsSweep` extends it) holds `ARM_0`…`ARM_5`,
  `armPlanPrefix` and `armSearchScenarios`. `LayeredOrderVectorsSweep` calls `armSearchScenarios()` right after `scenarioSpecs(specs)`.
- `LayeredCompoundVectorsSiteRows.java` (`extends LayeredCompoundVectorsFamilies`; `LayeredCompoundVectorsSites` extends it) takes `SITE_0`…`SITE_18`
  and `SITE_ROWS` by a verbatim move (T2), then gets `SITE_19`…`SITE_22` and their four table rows (T3). `EVIDENCE_*`, `siteSpecs` and the rest
  stay in `LayeredCompoundVectorsSites`.

- Evidence: a hook refuses an edit that makes a file of more than 500 lines longer. `LayeredOrderVectorsScenarios.java` has 664 lines and
  `LayeredCompoundVectorsSites.java` 564. `jp_sources` (`tools/vectors/java-program.sh`) compiles every `*.java` of the helper directory, and the
  cache salt covers the same list, so no script changes.
- `LayeredOrderVectorsScenarios.java` stays as it is except for its "Helper k of n" line, so `tools/arm-search/model-order/order-recorder-candidates.patch`
  should still apply (check it with `patch --dry-run` as that README says).
- Rejected: writing past the hook with a shell edit, or an entry in its ignore file. The first evades a check; the second is in `~/.claude`.

### D4

**The arm tables name today's lines, and the order table gets the check of #186.** `test/helpers/layered-order-search-arms.json` is the withheld table
with two lines corrected: `ModelOrderPortComparatorOutgoing.ts` 107 -> **109** and `ForsterConstraintResolver.ts` 323 -> **340**. The other lines
equal `tools/arm-search/arms.json`, which a fitness test holds to the sources. The structural tests in `LayeredOrderVectors.test.ts` use
`readArmTable`, `missingArms`, `movedArmHelp` and `ARM_FORM` of `test/helpers/source-arms.ts`, as `LayeredCompoundSites.test.ts` does, instead of the
patch's own copies.

- Evidence: `arms.json` numbers 17 and 24; the screen run above found both arms at the new lines.
- Rejected: the patch's test as written. It checks only that a line exists, the gap through which the compound table went stale (#157).

### D5

**The four files leave `tools/coverage-gate/baseline.json`.** `check.ts` says an entry leaves when its file reaches 90% in all four metrics. Remove an
entry only when the gate lists the file as `reached` in a full run of a clean clone, which is what CI can reach. If one stays below the bar,
raise its values to the clone's and rewrite its note without "see #156".

- Rejected: keeping the two `unreachable` entries for their dead arms. `baselineProblems` rejects an entry at the bar.

### D6

**Keep the patch's three flags (`--table`, `--test`, `--title`) on `tools/vectors/compound-site-arms.mjs`.** Its path constants become the defaults, and the
output without flags stays the same.

- Rejected: a second script for the order rows. It would copy the coverage code.

### D7

**History stays; current prose changes.** `plans/layered-arm-search/` and the existing text of `plans/layered-compound/unreached.md` are not edited. A
dated section appended to `unreached.md` says that the rows landed. The pages under `docs/` and the READMEs of the tools are rewritten to the
present state.

### D8

**The squash commit is `test(layered)`.** It changes recorders, refs, tests and prose, and nothing that ships.

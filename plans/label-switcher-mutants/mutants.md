<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutant set: `LabelDummySwitcherSpaceEfficient.ts` (D1)

Lines are those of `src/alg/layered/intermediate/LabelDummySwitcherSpaceEfficient.ts` at `bc7250e5`. Java is
`LabelDummySwitcher.java:407-530` at the pin. Each mutant is **one** edit, applied alone to a scratch copy (D3) and
run against the kill suite (D2). Planning fills in the first five columns. T1 fills in `baseline`, and T3 fills in
`after` and `verdict`. T1 confirmed or rewrote the `Hint` of every survivor (journal, T1 rows) and added M19-M29, the
decision points the planning table did not cover (D1).

`Hint` is planning's reading of what a discriminating graph needs. It is a hypothesis, not evidence: T1 checks each
hint against the oracle before T2 designs a graph from it.

| M | Line | Edit | Hint | 7f2 equiv? | baseline | after | verdict |
| -- | ---- | ---- | ---- | ---------- | -------- | ----- | ------- |
| M1 | 32 | delete the `length === 0` early `return` | confirmed, `equivalent` candidate: with an empty list `sort` and the `for` (`labelCount` 0) run no statement (`java:411-422`) | — | survived | survived | **equivalent**. Proof (code, every input): the mutant differs only when `nonTrivialLabels` is empty. Then `sort` compares nothing, `labelCount` is 0 and the loop body never runs, so no `assignLayer` call and no write follows either variant (`java:411-422`) |
| M2 | 37 | swap the comparator arguments (ascending) | ≥ 2 non-trivial labels of different widths whose order changes a choice | likely | killed (`sites rows sites/LabelDummySwitcher/spaceEfficient`; Sites `assigns the single-layer label first, …`) | killed (8 cases; row `…/spaceEfficient`, row `…-fitsAndTies`, row `…-vertical`) | killed |
| M3 | 37 | comparator returns `0` (input order kept) | non-trivial labels in an input order that differs from descending width | likely | killed (same two cases as M2) | killed (8 cases; row `…/spaceEfficient`, row `…-fitsAndTies`, row `…-vertical`) | killed |
| M4 | 58 | `===` → `!==` | any row with a single-layer label | killed? | killed (same two cases as M2) | killed (6 cases; row `…/spaceEfficient`, row `…-vertical`, Sites T17a `assigns the single-layer label first,…`) | killed |
| M5 | 83 | slice end `rightmost + 1` → `rightmost` | confirmed, `equivalent` candidate: T1 showed every layer size is 0 at entry (probe, and the javac pass: the only writer of a layer's `size.x` is `LayerSizeAndGraphHeightCalculator.java:60,75`, slot before P5). The test `0 >= w` is then the same for every layer, the range is reached only with `leftmost < rightmost`, so both variants assign `leftmost` or nothing | — | survived | survived | **equivalent**. Proof: (1) every layer's `getSize().x` is 0 when the switcher runs, for every input: the field is private (`Layer.java:36`), the javac pass finds 13 typed accesses and only `LayerSizeAndGraphHeightCalculator.java:60,75` writes `x`, in a slot after the switcher's (`GraphConfigurator.java:65`); shown on the oracle by the probe (0.0 on all layers of five graphs). (2) So `layer.getSize().x >= dummyWidth` has the same value for every layer of the range. (3) The call is reached only with `leftmost != rightmost` (`java:433-437`), and `leftmost ≤ rightmost` in a proper layering, so the mutant's range `[leftmost, rightmost)` still starts with `leftmost`. Both variants therefore assign `leftmost` (width ≤ 0) or nothing (width > 0 or NaN) |
| M6 | 86 | `>=` → `>` | confirmed on the oracle (probe `sc13-zero-e4`: a 0-wide label on `[1,3]` goes to layer 1 in the trivial pass). Row needs a 0-wide label on ≥ 2 layers that shares a layer with a wider unassigned label: the mutant keeps it unassigned, sorted last, so it is the "largest unassigned" (`java:502-508`) and lowers that layer's potential width | likely | survived | killed (3 cases; row `…-fitsAndTies`, Sites #48 `holds the 50-wide and the 0-wide label…`, Sites #48 `assigns the 0-wide label in the trivia…`) | killed |
| M7 | 84-90 | iterate `validLayers` from the right (last fitting layer) | a 0-wide label spanning ≥ 2 layers: leftmost or rightmost | likely | killed (`full rows full/label-options/labels-edge_label_side_selection-smart_01/center-SPACE_EFFICIENT_LAYER`) | killed (4 cases; full row `…smart_01/center-SPACE_EFFICIENT_LAYER`, row `…-fitsAndTies`, Sites #48 `holds the 50-wide and the 0-wide label…`) | killed |
| M8 | 122 | `<=` → `<` | rewritten: a non-trivial label exactly as wide as the max node width of its leftmost layer, with a wider layer later in its range: the original returns the leftmost layer (`java:493-495`), the mutant goes on and returns the wider one | likely | survived | killed (3 cases; row `…-fitsAndTies`, Sites #48 `holds the 50-wide and the 0-wide label…`, Sites #48 `assigns the 0-wide label in the trivia…`) | killed |
| M9 | 122-124 | delete the early `return layer` | a later label fits a layer an earlier label widened, while another layer in its range has a larger potential width | possible | killed (`sites rows sites/LabelDummySwitcher/spaceEfficient`) | killed (4 cases; row `…/spaceEfficient`, row `…-fitsAndTies`, Sites #48 `holds the 50-wide and the 0-wide label…`) | killed |
| M10 | 117 | initial `widestLayerIndex` = `rightmostLayerId` | rewritten: needs `layerWidths` 0 on the whole range and no unassigned label there. `LGraphUtil.findMaxNonDummyNodeWidth` returns 0 for every layer of a vertical layout (`LGraphUtil.java:316-318`; probe: `DOWN` gives `0.0` on all layers), so a `DOWN` row whose narrowest label spans 2 layers does it without 0-wide nodes | possible | survived | killed (3 cases; row `…-vertical`, Sites #48 `holds the label dummy of extent 30 in…`, Sites #48 `has no trivial assignment and assigns…`) | killed |
| M11 | 118 | initial `widestLayerWidth` = `-1` | **not** equivalent: after the first iteration both variants hold the same state unless the leftmost layer's potential width is NaN (`NaN > 0` and `NaN > -1` are both false, then a later potential of 0 passes `> -1` only). NaN reaches the processor: `spacing.labelLabel=NaN` with a vertical direction makes every label dummy NaN wide (`LabelDummyInserter.java:95,111`; probe `NaN-spacing`). ELK JSON sizes cannot be NaN (`JsonImporter.xtend:523-529` maps them to 0). Row: `DOWN`, that spacing, one single-layer label and one on 2 layers | — | survived | survived | **open** (stop 6, #123). Equivalent on every input without NaN: a potential width is `layerWidths[layer]` or its `Math.max` with a label width, `layerWidths` starts ≥ 0 (`LGraphUtil.java:313-333`) and only grows (`java:544`), so after the first iteration both variants hold `(leftmost, p)` for `p > 0` and an equal state for `p = 0`. **Not** equivalent with a NaN potential at the leftmost layer and 0 later; the oracle reaches that (`DOWN`, `spacing.labelLabel=NaN`: the 2-layer label stays in layer 1, the mutant gives 2), but the recorder refuses a NaN in a recorded value, so no row can carry it |
| M12 | 120 | loop bound `<=` → `<` (skip `rightmost`) | the rightmost layer is the unique widest potential layer | possible | killed (`sites rows …/spaceEfficient`) | killed (4 cases; row `…/spaceEfficient`, row `…-vertical`, Sites #48 `holds the label dummy of extent 30 in…`) | killed |
| M13 | 133-135 | drop `Math.max` (take the unassigned label's width) | an unassigned label narrower than the layer's own width in range | likely | killed (`sites rows …/spaceEfficient`) | killed (1 cases; row `…/spaceEfficient`) | killed |
| M14 | 138 | `>` → `>=` (rightmost of ties) | confirmed: two layers of one range with the same maximal potential width (the original keeps the leftmost, `java:516`) | likely | survived | killed (6 cases; row `…-fitsAndTies`, row `…-vertical`, Sites #48 `holds the 50-wide and the 0-wide label…`) | killed |
| M15 | 157 | start at `labelIndex` (count the current label) | the current label is wider than every other potential width in range | possible | killed (`sites rows …/spaceEfficient`) | killed (4 cases; row `…/spaceEfficient`, row `…-fitsAndTies`, Sites #48 `holds the 50-wide and the 0-wide label…`) | killed |
| M16 | 160 | `leftmostLayerId <= layer` → `<` | an unassigned label whose range starts at a layer where it decides the choice | possible | killed (`sites rows …/spaceEfficient`) | killed (1 cases; row `…/spaceEfficient`) | killed |
| M17 | 160 | `rightmostLayerId >= layer` → `>` | confirmed: an unassigned label whose range **ends** at a layer of the current label's range, where its width is that layer's potential width | possible | survived | killed (6 cases; row `…-fitsAndTies`, row `…-vertical`, Sites #48 `holds the 50-wide and the 0-wide label…`) | killed |
| M18 | 160-162 | keep the **first** match (`break` after it) | confirmed (`java:502-508` keeps the last match; planning's `:508-515` is off by six lines): two unassigned labels of different widths on one layer of the current label's range, a single one on another layer | possible | survived | killed (3 cases; row `…-vertical`, Sites #48 `holds the label dummy of extent 30 in…`, Sites #48 `has no trivial assignment and assigns…`) | killed |
| M19 | 40 | main loop starts at `labelIndex = 1` (the widest non-trivial label is skipped) | added by T1 (D1): any row with a non-trivial label | — | killed (`sites rows …/spaceEfficient` and both Sites spy cases) | killed (9 cases; row `…/spaceEfficient`, row `…-fitsAndTies`, row `…-vertical`) | killed |
| M20 | 40 | main loop bound `labelCount - 1` (the narrowest non-trivial label is skipped) | added by T1 | — | killed (same three cases as M19) | killed (7 cases; row `…/spaceEfficient`, row `…-fitsAndTies`, row `…-vertical`) | killed |
| M21 | 60 | drop the `!` before `assignToWiderLayer` | added by T1 | — | killed (the full row of M7, `sites rows …/spaceEfficient`, Sites `assigns the single-layer label first, …`) | killed (10 cases; full row `…smart_01/center-SPACE_EFFICIENT_LAYER`, row `…/spaceEfficient`, row `…-fitsAndTies`) | killed |
| M22 | 87-88 | `return true` → `return false` after the trivial assignment (the label is also kept as non-trivial) | added by T1 | — | killed (the full row of M7) | killed (4 cases; full row `…smart_01/center-SPACE_EFFICIENT_LAYER`, row `…-fitsAndTies`, Sites #48 `holds the 50-wide and the 0-wide label…`) | killed |
| M23 | 83 | slice start `leftmost` → `leftmost + 1` | added by T1 | — | killed (the full row of M7) | killed (4 cases; full row `…smart_01/center-SPACE_EFFICIENT_LAYER`, row `…-fitsAndTies`, Sites #48 `holds the 50-wide and the 0-wide label…`) | killed |
| M24 | 127 | initial `potentialWidth` = `0` (not `layerWidths[layer]`) | added by T1 | — | killed (`sites rows …/spaceEfficient`) | killed (1 cases; row `…/spaceEfficient`) | killed |
| M25 | 139 | delete `widestLayerIndex = layer` | added by T1 | — | killed (`sites rows …/spaceEfficient`) | killed (4 cases; row `…/spaceEfficient`, row `…-vertical`, Sites #48 `holds the label dummy of extent 30 in…`) | killed |
| M26 | 140 | delete `widestLayerWidth = potentialWidth` (the last layer with a positive potential width wins) | added by T1: an earlier layer of the range whose potential width is ≥ a later positive one (the tie of M14 does it) | — | survived | killed (3 cases; row `…-fitsAndTies`, Sites #48 `holds the 50-wide and the 0-wide label…`, Sites #48 `assigns the 0-wide label in the trivia…`) | killed |
| M27 | 160 | `&&` → `\|\|` | added by T1 | — | killed (`sites rows …/spaceEfficient`) | killed (4 cases; row `…/spaceEfficient`, row `…-vertical`, Sites #48 `holds the label dummy of extent 30 in…`) | killed |
| M28 | 133 | `!== null` → `=== null` | added by T1 | — | killed (`sites rows …/spaceEfficient` and all Sites cases that replay) | killed (12 cases; row `…/spaceEfficient`, row `…-fitsAndTies`, row `…-vertical`) | killed |
| M29 | 157 | inner loop bound `length - 1` (the narrowest label is never "unassigned") | added by T1 | — | killed (`sites rows …/spaceEfficient`) | killed (7 cases; row `…/spaceEfficient`, row `…-fitsAndTies`, row `…-vertical`) | killed |

`7f2 equiv?` is planning's guess at which mutants were among A3/A6/A7/A9/A10. It is unverifiable, and nothing
depends on it.

Kill suite (D2): `npx vitest run src/alg/layered/intermediate/LabelDummySwitcher src/alg/layered/LayeredLabelsVectors.test.ts`
with the nine sweep dirs off. A mutant is `killed` when at least one case fails and `survived` when all pass. Record
the failing case names (the first three) in `baseline` / `after`.

## Result (T3, 2026-11-19)

29 mutants: **26 killed**, **2 equivalent** (M1, M5), **1 open** (M11, #123). Of planning's M1-M18: 15 killed, 2
equivalent, 1 open. Before the mission 19 of the 29 were killed (9 of M1-M18). The rows that made the difference:
`sites/LabelDummySwitcher/spaceEfficient-fitsAndTies` (M6, M8, M14, M17, M26; a site row for M7, M22, M23) and
`sites/LabelDummySwitcher/spaceEfficient-vertical` (M10, M14, M17, M18). Driver log summary of the rerun:
`UNMUTATED total=1420 passed=1420`, `SUMMARY killed=26 survived=3`.

## Supersedes M11 (#129, 2026-11-26)

The maintainer ruled on #123 (2026-11-20, option 3): pin M11 with a direct case, its expected value taken from the
Java source. Mission switcher-m11-nan (`plans/switcher-m11-nan/`) added it. This section replaces the `after` and
`verdict` cells of the M11 row above and the totals of `## Result (T3, 2026-11-19)`; both stay as written.

| M | Line | Edit | after | verdict |
| -- | ---- | ---- | ----- | ------- |
| M11 | 118 | initial `widestLayerWidth` = `-1` | fails `LabelDummySwitcherSpaceEfficient.test.ts` › `computeSpaceEfficientAssignment on NaN label widths (#129, M11 of #48)` › `keeps a NaN-wide label on its leftmost layer when no potential width exceeds 0 (LabelDummySwitcher.java:489)` (`expected 2 to be 1`: `le4 → 2`) and › `leaves the layer widths the facade would hold: NaN on layer 1 only (LabelDummySwitcher.java:544)` (`[0, NaN, NaN, 0]` for `[0, NaN, 0, 0]`) | **killed** |

The case feeds `computeSpaceEfficientAssignment` the state #123's probe printed at the switcher's entry (two NaN-wide
label dummies, `le3` on `[1, 1]` and `le4` on `[1, 2]`, every layer width 0) and asserts the `assignLayer` calls
`le3 → 1`, `le4 → 1`, derived from `LabelDummySwitcher.java:433-435,489-516,544` before the port ran. The row's "no
row can carry it" still holds: no recorded row has a NaN, and the recorders' guard is unchanged. The kill comes from a
direct case with a Java-derived expected value, not from a row.

Scratch run (D5 of `plans/switcher-m11-nan/decisions.md`; the kill suite of D2 above plus the new file, four files,
the nine sweep dirs off): `UNMUTATED total=1425 passed=1425`; `M11 total=1425 passed=1423 failed=2`, the two cases
above and no other; the mutated file restored and byte-compared with the worktree. The unmutated total is 1420 at T3
plus the new file's 2 and the 3 cases of `LayeredLabelsVectors.test.ts` for the `sites/AlternatingLayerUnzipper/*` rows
that the unzipper mission (#125, `0569fc8f`) added. The other 28 mutants were not rerun: their verdicts stand, and the new file only adds cases.

**New totals: 29 mutants, 27 killed, 2 equivalent (M1, M5), 0 open.**

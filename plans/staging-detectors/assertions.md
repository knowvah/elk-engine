<!-- SPDX-License-Identifier: EPL-2.0 -->

# Assertions this mission may change (D6)

Old and new value go into the journal, with the ground named here. An assertion not listed stays as it is.

| File | Assertion | Becomes | Ground |
| ---- | --------- | ------- | ------ |
| `HorizontalGraphCompactor.test.ts:116-121` | 128 rows; `93` replayed, `35` skipped, `skipped.every(…)` | 69 scenarios of 128 rows; the two other counts and the `every` go | R1 |
| `WrappingRows.test.ts:79-112` | `135` / `8`, the per-stop `[replayed, skipped]` pairs, `skipped.every(…)` | one total, `143`; the per-stop recorded counts (`RECORDED`) stay as they are | R1 |
| `SelfLoopRouter.test.ts:207-231` | `35`, `8` and 78 replays | gone; the replays run in the two files above | R1, [D3](decisions.md#d3) |
| `ComponentsCompactor.test.ts:99-107` | `replayable` 110, `skipped` 0 | 30, 79, 1 stay; the total 110 stays; `skipped` goes | R1 |
| `GraphTransformer.test.ts:97-109` | `waitingForT6` compared with itself | gone; 30 and 606 stay | R1, [D1](decisions.md#d1) |
| `LabelDummySwitcher.test.ts:149-152` | `blocked` is `[]` | gone; 17 and 68 stay | #197 |
| `layered-compound-replay-dump.test.ts:279-281` | `typeof HAS_PORTED_COMPARATOR` | gone | #197 |
| `layered-compound-replay-rows.test.ts:79-90` | the skip message; `compoundRefExists(absent)`; the `IfPresent` `[]` | the new message, and the throw; the other two go with their functions | #198, #197 |
| `layered-loops-replay-rows.test.ts:76-93` | contains `T1`; `IfPresent` `[]`; throws `/T1/`; the `describeLoops` self-test | names the file and the recorder script; the other two go | #198, #197 |
| `radial-replay-rows.test.ts:97-99` | throws `T2` | throws the new message | #206 (the sibling) |
| `LayeredSiteVectors.test.ts:60-70` | equals `recorded.filter(isPorted)`; nothing is unported | equals `recorded` (stricter, and it implies the second) | D1 |
| `LayeredPipelineVectors.test.ts:101-105`, `LayeredPipelineReplay.test.ts:142-145`, `LayeredLoopsVectors.test.ts:71-74,105-108` | the pin maps are empty; the unreachable `toThrow(new UnsupportedOperationException(pinned))` (`:124`, `:157`) | gone with the maps; every row takes the replay arm it takes now | R1, D1 |

## Expected change in the tests that run

Planning ran `src/alg/layered test/helpers` on the base: 502 files, 24,633 passed, 13 skipped. It saw the first three rows
in the prototype.

| File | Tests |
| ---- | ----- |
| `HorizontalGraphCompactor.test.ts` | +70 (35 rows, forward and reversed) |
| `WrappingRows.test.ts` | +8 replays, −4 (the per-stop count) |
| `GraphTransformer.test.ts` | +39 replays |
| `SelfLoopRouter.test.ts` | −78 replays, −1 |
| `LabelDummySwitcher`, `layered-compound-replay-dump`, `LayeredSiteVectors`, `LayeredPipelineVectors`, `LayeredPipelineReplay` | −1 each |
| `LayeredLoopsVectors.test.ts` | −2 |
| `layered-loops-replay-rows.test.ts` | −1 **skipped** (the self-test of `describeLoops`) |

That is 24,660 passed and 12 skipped. The per-file rows matter, not the sum: explain every removed title by a row above. A
retitled test shows as one removed and one added.

## Title diff {#title-diff}

Run from `packages/elk-engine/` with the nine sweep variables set, on the base and at the end of each batch:
`npx vitest run src/alg/layered test/helpers --reporter=default --reporter=json --outputFile.json=<out>.json`. Then
`python3 title-diff.py base.json new.json`:

```python
import collections, json, sys

def load(path):
    out = collections.Counter()
    for f in json.load(open(path))["testResults"]:
        name = f["name"].split("packages/elk-engine/")[1]
        for a in f["assertionResults"]:
            out[(name, a["status"], " > ".join([*a["ancestorTitles"], a["title"]]))] += 1
    return out

base, new = map(load, sys.argv[1:3])
for label, diff in (("removed", base - new), ("added", new - base)):
    print(label, sum(diff.values()))
    for (name, status, title), n in sorted(diff.items()):
        print(f"  {n} {status} {name} :: {title}")
```

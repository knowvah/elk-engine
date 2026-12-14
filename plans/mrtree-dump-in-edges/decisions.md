<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: mrtree-dump-in-edges (issue #161)

## Measured at planning

2026-12-13, tree `68539d40`, in scratch copies under `$TMPDIR`; nothing committed. The scratch recorder is `MrTreeVectors.java` plus the two keys
of [D1](#d1), run with the classpath and JVM flags of `mrtree-vectors.sh`.

1. **Control.** The unedited recorder reproduces the three committed refs byte for byte.
2. **Predicted refs.** Two cold runs and a run without the identity-hash pin (`MRTREE_UNPINNED=1`, no `-XX:hashCode=2`) are byte-identical:

   | Ref                  | Bytes                  | SHA-256                                                            |
   | -------------------- | ---------------------- | ------------------------------------------------------------------ |
   | `mrtree.json`        | 5,678,609 -> 5,814,327 | `cd3aced7f66dfe6e05e13945b39860dd1f75119c75594c7d30a5900558ca2071` |
   | `mrtree-extra.json`  | 8,117,818 -> 8,294,390 | `7c81bc3d02e5ba311db0b54be0690f39a968a0016a2b3813a4c13ce4b335190c` |
   | `mrtree-extra2.json` | 142,767 -> 146,499     | `0d2d178c4879356f6deaa72dd8273b66605930de25308c1967f61b9bff28fd44` |

   This is a cross-check for the names, positions and encoding of D1, not a source. The committed refs come from the recorder.

3. **Strip.** With `in` and `direction` removed, each new file is text-equal to the committed one. A row's `input` can hold
   `"direction":"LEFT"` as a layout option, so strip only behind `,"expected":` (or through the parsed JSON).
4. **`in` is enough.** Every `in` ref names an edge of the same dump that ends at that node, no list repeats a ref, and per source the count equals
   the child entries. The out lists that `children` gives today equal the real ones in every graph, parallel edges included.
5. **Refused graphs before the change:** 27 in `mrtree.json` (9 rows, each at `Untreeifyer`, `EdgeRouter` and the pack), 33 in
   `mrtree-extra.json`, 6 in `mrtree-extra2.json`. No graph was rebuilt with a wrong in order silently. The 27 graphs:
   `searchOrder/cyclicRand` DFS and BFS, `routing/multilevel` × 3, `compaction/multilevel`, `texture/multilevel` × 2, `rand/rand10`.
6. **Dry run of the TypeScript side** (both tasks, existing tests unchanged): `src/alg/mrtree` and `test/helpers/mrtree*` gave 5 failed and 949
   passed. The five are listed in [D4](#d4). The whole-pipeline replay passed on all three refs with both new facts compared, so the port
   agrees with the oracle on in-edge order and `DIRECTION` at every stop. All 3,043 graphs of the three refs (1,518 + 1,471 + 54) were rebuilt
   text-exact, and all 2,981 transitions with a before state (1,479 + 1,448 + 54) were rebuilt.

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-13. Each lists what it rejected and the evidence.

### D1

**A node gains `in`, a graph gains `direction`.**

- `in`: the edge refs (`edgeRef`) of `getIncomingEdges()` in list order, right after `children`.
- `direction`: the `name()` of the `DIRECTION` value that is _set_ on the TGraph (`getAllProperties()`), or `null` when none is set. Right after
  `props`. A set `UNDEFINED` is written as `"UNDEFINED"`; three components of `mrtree.json` have it.
- Edge refs, not source refs: two parallel edges have one source, and the in list has to name which is which.
- Rejected: `DIRECTION` inside `props`. The property table is applied to nodes and edges too, and a frozen test lists its last three names.
  A field of the graph needs neither change.
- Rejected: also dumping the out lists. Finding 4 shows that they follow from `children`, and the ruling names two facts only.

### D2

**The caps stay.** `mrtree-extra.json` ends 94,218 bytes under its 8 MiB cap. Longer key names would use most of that up, which is one reason
for the short `in`.

### D3

**The rebuild takes the in lists from the dump and still refuses a contradiction.** `wireEdgeLists` fills each in list from `in`. It throws
`ReplayRebuildError` when a ref is unknown, when the edge does not end at that node, when no child entry leads along it, or when a wired edge is
missing from the target's `in`. The check against `parent` stays. `restoreNodePlacerDirection`, `isAfterNodePlacer` and `STEP_NODE_PLACER`
go; `buildTGraph` sets `DIRECTION` from `direction` after the template is copied, when it is not `null`.

`buildBeforeGraphs` keeps its `null` for a state that cannot be rebuilt, and the replays keep counting it, now against 0.

- Rejected: letting the error propagate and dropping the counts. Eleven test files assert already that `refused` is 0, and the count
  is the tripwire if a later dump breaks.

### D4

**Five existing assertions change, and no others.** The first four are counts (ruling R1; #161 names the 27). The fifth is the literal of a dumped
node, which the ruling extends.

| Test                                                             | Old                              | New                                          |
| ---------------------------------------------------------------- | -------------------------------- | -------------------------------------------- |
| `mrtree-replay-dump.test.ts`, rebuild of every graph             | rebuilt 1,491, refused 27        | rebuilt 1,518, refused 0                     |
| `EdgeRouter.test.ts`, acceptance                                 | refused 9, replayed 79           | refused 0, replayed 88                       |
| `ComponentsProcessor.test.ts`, pack                              | replayed 44, skipped 9, multi 11 | replayed 53, skipped 0, multi 12             |
| `mrtree-replay-state.test.ts`, states counted                    | refused > 0                      | refused 0, rebuilt 1,479                     |
| `mrtree-replay-dump.test.ts`, "dumps nodes, children, parent, …" | two node literals without `in`   | `in: []` and `in: ['d:DUMMY_ROOT>n0']` added |

`IN_ORDER_MESSAGE` ("the in-edge list order is not dumped") becomes false, so it leaves the helper's message and the test that quotes it; the
rest of that message stays. It is text of the test helper, not of the port. The issue says this refusal test changes with the count.

- Rejected: keeping the false text so that the assertion stands.

### D5

**New checks, each able to fail.** Round trip of every graph of `mrtree-extra.json` and `mrtree-extra2.json` (only `mrtree.json` has one today);
`compareGraph` names a reordered `in` and a changed `direction`; each refusal of D3; the loader rejects a graph without `direction` and a node
without `in`; `buildBeforeGraphs` gives `null` for a contradictory state (no recorded row shows that any more).

### D6

**`MrTreeVectors.java` does not grow.** It has 1,761 lines, and a hook of this machine refuses an edit that lengthens a file of more than 500.
The new code is about 10 lines; win them back in the same edit by rewording the header paragraphs that this change touches anyway (the NODE and G
contract, the `P` paragraph). Delete no fact that is still true, and do not touch code to save lines.

- Rejected: splitting the recorder into helpers for this. That is its own mission (`docs/architecture/elk-upgrade.md` § 7).
- Rejected: writing past the hook with a shell edit.

### D7

**The squash commit is `test(mrtree)`.** It changes a recorder, refs, tests and prose, and nothing that ships.

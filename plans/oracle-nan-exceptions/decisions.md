<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: oracle-nan-exceptions (issue #147)

## Measured at planning

2026-12-13, oracle `8bca22f4` with patches 0001-0004: the loops sweep (3,073 cases), run four times with other classes
ahead of the oracle jars.

| Classes ahead of the oracle                                               | Throws | What changed                             |
| ------------------------------------------------------------------------- | ------ | ---------------------------------------- |
| none                                                                      | 76     | the same six sites and counts as in #56  |
| `EdgeAwareScanlineConstraintCalculation` of the fork's fix for #29        | 56     | 20 of 28 "Invalid hitboxes" gone         |
| the four wrapping classes of `dd144ab9` (eclipse-elk/elk#1245, merged)    | 82     | `BreakingPointRemover` 2 to 0; `LongEdgeJoiner` 23 to 31 |
| the three classes of eclipse-elk/elk#1253 (open)                          | 76     | none                                     |

`NaN` values in the dump of four sampled cases (`EDGE_LENGTH` for the last three):

| Case                        | none | fix of #29 | PR #1253 |
| --------------------------- | ---- | ---------- | -------- |
| `213_componentsCompaction`  | 73   | 73         | 0        |
| `self_loops/inside_outside` | 13   | 0          | 13       |
| `416_longSelfLoops`         | 18   | 0          | 18       |
| `de_switch_Switch`          | 47   | 0          | 47       |

Not measured: the other 19 `NaN` rows, the curated recorder rows, and any two overlays together. That a fix removes a
symptom is strong evidence for its mechanism, not proof; T1 and T2 finish this.

The eight cases that throw only with #1245 are `SINGLE_EDGE` on `pn_countermachine_CounterMachine`, `…Prelim`,
`…WithException`, `ptolemy_execdemos_demos_EvaderAndPursuer`, `wireless_evaderandpursuer_EvaderAndPursuer`,
`wireless_personalareanetwork_BluetoothNodes`, `…PersonalAreaNetwork2` and `wireless_zigbee_Zigbee`.

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-13. Each lists what it rejected and the evidence.

### D1

**The queue files the fork issues itself (R2), instead of posting drafts on #147.**

- Evidence: #147's wording predates R2 (2026-11-26), and a standing ruling wins over a brief. knowvah/elk#29 and
  knowvah/elk#44 were filed this way.
- Rejected: drafts as comments on #147. They would wait for an answer R2 already gives.
- Rejected: park #147. Nothing in it is undecided.

### D2

**What to do with a mechanism depends on who reported it.**

| State                                                | Action                                                             |
| ---------------------------------------------------- | ------------------------------------------------------------------ |
| A fork issue exists (M1)                             | No new issue. Comment there only if the evidence is new.           |
| Reported upstream with a fix merged or open (M2, M5) | No fork issue if the mechanism is the same. Hand back the evidence. |
| Reported upstream, no mechanism and no fix (M3, M6)  | One fork issue that cites the upstream one.                        |
| Not reported                                         | One fork issue.                                                    |

- Evidence: the queue may not write to `eclipse-elk`, so it cannot comment there. A fork issue with the mechanism, the
  repro and the link is not a second report of the symptom; the maintainer can carry it to the upstream issue.
- For M3 and M6 the same symptom may have another cause than the upstream report. Run the upstream graph too and say which.
- Rejected: skip M3 and M6 because an upstream issue exists. Both have been open for years without a cause.

### D3

**One diagnosis and at most one issue per mechanism, not per throw site.** #147 asks for it, and R2 says one issue per
defect. T10 decides the final grouping after all diagnoses are written.

### D4

**Instrument with shadow classes ahead of the oracle jars, never with a patch or a rebuild.**

- Evidence: it worked in #128 and #108 and in planning (about a minute per sweep).
- Rejected: an oracle patch (the maintainer's decision) and `jdb` (slow over many cases).

### D5

**No test is added, although R2 says to pin as usual.** #147 forbids test changes. T11 checks which throws no committed
test holds and files one `follow-up` with `cause:evidence-gap` that lists them, if there are any.

- Evidence: `HorizontalGraphCompactor.test.ts:139` already pins M4. The loops sweep compares all 76 throws, but its
  results are not committed.

### D6

**Check each new defect against upstream `master` too.** Six commits after the pin touch `alg.layered` or `alg.common`
(`git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- <bundle>`); `dd144ab9` changes the wrapping code. An issue for
something `master` already fixes must not be filed. Use `git show <sha>:<path>` into a scratch overlay.

### D7

**One run for #148, no diagnosis.** #148 item 2 (`NaN` from components compaction) may share M2's cause. T2 runs its
`.elkt` with the PR #1253 classes and comments the result on #148. The rest of #148 is its own mission.

### D8

**Correct the one doc paragraph that lists these cases** (`docs/architecture/alg-layered-loops.md`, items 5 and 6). The page
is not on the translated site, so no locale page goes stale. #147's boundary names `src/`, tests, vectors and goldens, not docs.

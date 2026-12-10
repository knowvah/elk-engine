<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: recorder-splits (issue #143)

Locked for this mission. A contradiction found during execution is stop 6 ([stop-conditions.md](stop-conditions.md)).
Engine paths are relative to `packages/elk-engine/`.

## D1: scope: all fourteen recorders, declined only on a failed precondition

**Context.** #143 lists 14 recorders of 1,800 lines or more and says "Done when each recorder above is split or
journaled as declined with the reason". At planning (`wc -l` on `512e9bde`):

| Lines | Recorder | Script pins `-XX:hashCode=2` | Launch sites beyond `vc_run` (checked at planning) |
| ----: | -------- | ---------------------------- | -------------------------------------------------- |
| 4,753 | `LayeredSiteVectors` | no | none |
| 3,838 | `LayeredCompoundVectors` | yes | script `--sweep/--dump` (`exec java`), `tools/oracle/compound-sweep.sh` |
| 3,766 | `LayeredPipelineVectors` | yes | `tools/oracle/pipeline-sweep.sh`; the script header's `java … --plan-dump` recipe (the script itself has no `--sweep/--dump`, contrary to the issue) |
| 3,748 | `LayeredLabelsVectors` | yes | script `--sweep/--dump` (`exec java`), `tools/oracle/labels-sweep.sh` |
| 3,104 | `LayeredRoutingVectors` | yes | `tools/oracle/routing-sweep.sh` compiles it with `javac` together with `LayeredRoutingSweep.java` and `cat`s it into its stamp |
| 3,048 | `LayeredOrderVectors` | yes | `tools/oracle/order-sweep.sh`; `tools/arm-search/instrument.sh run/probe` (`java … LayeredOrderVectors.java`) and the recipes of `tools/arm-search/{README.md,barycenter/README.md}` (not in the issue) |
| 3,034 | `LayeredPlacementVectors` | yes | `tools/oracle/placement-sweep.sh` |
| 2,786 | `LayeredPhaseVectors` | yes | `tools/oracle/phase-sweep.sh` |
| 2,053 | `SporeLayoutVectors` | yes | none |
| 1,880 | `DiscoVectors` | yes | none |
| 1,877 | `LayeredFrameworkVectors` | no | none |
| 1,845 | `JavaVectors` | yes (on the `java` line) | `java-vectors.sh` calls `java` itself, no `vector-cache.sh` |
| 1,829 | `RectPackingVectors` | yes | none |
| 1,819 | `ForceVectors` | yes | none |

**Decision.** Split every recorder whose preconditions hold. Decline one only when a precondition fails, with the
evidence journaled: the T1 `javac` control of an unpinned recorder differs from its ref (D3), or a split cannot keep a
frozen test or ref byte-identical after diagnosis (stop 3). A declined recorder stays a single file, untouched.

**Rejected.**

- (a) Split only the four largest (3,700+ lines): #143 names all 14, and a size threshold is not a reason the issue
  accepts. Planning found no recorder whose split is impossible in principle.
- (b) Pin the unpinned scripts first and then split: see D3.

## D2: the cut is #50's method

**Context.** `LayeredLoopsVectors` (#50, `.agent-notes/vector-recorder-debts.md`) and the three `Dot*Vectors`
multi-file programs use one shape: helpers under `tools/vectors/<P>/`, default package, one chain of superclasses in
the single file's order ending in the entry class.

**Decision.**

- **Pure moves.** Copy line ranges verbatim into helper files at the file's section boundaries. The only edits allowed
  are the ones `javac` forces, inserted at the reported position: a qualifier `<P>.` for a member that stays nested in
  the entry, a qualifier `<P><Section>.` for a reference to a later helper, `()` for a record component read from
  another top-level class, and the imports each file uses. No literal, statement order, iteration order or output
  changes.
- **Chain.** `<P> extends <P><Last> extends … extends <P><First>`, in the single file's order (JLS 12.4.1 keeps every
  static initializer in textual order, before `main`; inherited statics resolve unqualified).
- **Names.** Every helper class is `<P><Section>` (the `startsWith("<P>")` stack-frame test in `DiscoVectors`,
  `ForceVectors`, `LayeredCompoundVectors`, `RectPackingVectors`, `SporeLayoutVectors`; the check is cheap, so apply
  it to all 14).
- **Stays in the entry:** the header, `main`, `elkCommit()`, the SHA-256 model table that `check_models` greps
  (`grep -E '^[[:space:]]*[0-9a-f]{64}  repo:' "$PROGRAM"`), every nested class whose binary name reaches a ref, a
  sweep result or stderr (at planning: `LayeredLabelsVectors$ShrinkWidthManager`, 25 times in the refs; each
  recorder's exception classes), and for `JavaVectors` every line naming `doubleToRawLongBits`
  (`test/architecture/canonical-nan.fitness.test.ts` allows that file by path).
- **Size.** Each helper stays under 1,000 lines where a class boundary allows; journal any exception.
- **Proof of moves.** Reassemble the class bodies and diff them against `git show <base>:<entry>`: every difference is
  an insertion of one of the strings above (#50's check).

**Rejected.** (a) Independent helper classes with every cross-file call qualified: #50 estimated 1,500+ qualifiers
for one recorder, and lazy initialization moves static initializer order. (b) Shared helpers across recorders: D5.

## D3: a `javac` control before cutting, for every recorder

**Context.** `javac` moves the compile out of the recording JVM. An unpinned recorder that reads identity hashes can
change output (`.agent-notes/recorder-identity-hash.md`: `collections.json` once followed the text of
`JavaVectors.java`). `LayeredSiteVectors` and `LayeredFrameworkVectors` run unpinned. `recorder-pin-source` showed
edits to these two moved no ref, which is evidence for, not proof of, insensitivity.

**Decision.** T1 runs each recorder's own script (`JavaVectors` excepted: its task does it) with an **empty** sibling
directory `tools/vectors/<P>/` in place, which makes `jp_run` compile the unsplit entry with `javac`, and with
`ELK_VECTORS_CACHE=off` (the salt does not see an empty directory, so a cached run would be a hit). `cmp` every ref
the script writes, then remove the directory.

- Equal: the split may proceed; the script stays as it is (no pin).
- Different, unpinned: decline that recorder (D1), journal the differing rows; no `needs-ruling` (the issue allows a
  journaled decline).
- Different, pinned: unexpected; diagnosis mode (stop 3).

**Rejected.** Pin the two scripts first: a pin changes the launch of a ref recorder, a ref that moves under it is an
AD-13 STOP, and pinning is not what #143 asks.

## D4: every launch site goes through `jp_run`

**Decision.** In the task of the recorder that needs it (the single-file path of `jp_run` is word-for-word the old
command line, so the edit is safe before the cut too):

- recorder scripts that `exec java … "$PROGRAM"` (`layered-labels-vectors.sh`, `layered-compound-vectors.sh`) launch
  through `jp_run`, as `layered-loops-vectors.sh` does since #50; a header recipe that starts the program with
  `java … <P>.java` (`layered-pipeline-vectors.sh:18`) becomes a script pass-through (`--plan-dump`), as #50 did;
- sweep scripts source `tools/vectors/java-program.sh`, launch through `jp_run`, and their `compute_stamp` `cat`s
  every `jp_sources "$PROGRAM"` source plus `$VC_JAVA_PROGRAM` (as `tools/oracle/loops-sweep.sh`);
- `tools/oracle/routing-sweep.sh` compiles `jp_sources "$RECORDER"` plus `LayeredRoutingSweep.java` and stamps them
  all; `LayeredRoutingSweep.java` itself is not split (408 lines) and stays where it is;
- `java-vectors.sh` runs `jp_run java -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "$VECTORS_DIR/JavaVectors.java" "$1"`;
- `tools/arm-search/instrument.sh` `run_java` starts a multi-file program through `jp_run` (scratch copies copy the
  helper directory too); the arm-search READMEs say which file holds `SCENARIOS` after the split.

`test/architecture/elk-pin.fitness.test.ts` must stay green with no edit to its expectations (it counts
`java -Delk.commit=` lines; `jp_run java …` keeps the line shape).

## D5: the shared `Dump`/`Encoder` is not in this mission

**Context.** #143 marks it "Candidate, separate decision": the ten layered copies have diverged.

**Decision.** No shared source. Each recorder keeps its own copy, moved like any other code. T16 files one `follow-up`
issue (`cause:tooling`) for the diff of the copies, after searching for an existing one, so the candidate outlives
#143.

**Rejected.** Unify now: it is a logic change (not a move), every layered ref would ride on it, and it needs its own
diff first.

## D6: the proof

**Decision.**

- **Before-sides at the base, by running, never by copying** (`.agent-notes/vector-recorder-debts.md`): the seven
  sweeps (`pipeline`, `labels`, `compound`, `routing`, `order`, `placement`, `phase`) with `--force`, each
  `results.jsonl` copied to `$TMPDIR/pm143/before/`; and `--dump` of three cases per recorder that has a dump mode
  (`pipeline`, `labels`, `compound`, `routing` sweeps), from a `git archive` of the base (no `git worktree`).
- **Per split:** the recorder's script on its new sources with `ELK_VECTORS_CACHE=off`; every ref it writes `cmp`-equal
  to the committed one. The sweep after-side `cmp`-equal to its before-side; the `--dump` files byte-equal.
- **T17:** every script that sources `vector-cache.sh` runs once through the cache (`cache: … recorded` or `rows n/0`
  for the row programs, never a stale `hit`), `java-vectors.sh` once, gate 7 empty, and each sweep's consumer test on
  the real sweep dir.

## D7: execution model

**Decision.** T1 and T2 inline: T2 builds the cutting and checking tools under `$TMPDIR/pm143/tool/` on the pilot
(`LayeredLabelsVectors`: the observable nested class, script modes, its own sweep, the closest analogue of the loops
recorder). Then T3-T15 may run as at most three concurrent subagents (`general-purpose`, model `sonnet`, effort
`high`), each owning one recorder's write-set. Subagents cut, compile, run the move check and the ref check (with
`ELK_VECTORS_CACHE=off`, so no two write the shared cache), and return journal rows; they do not commit. The
orchestrator audits each hand-back, commits each task alone, and runs every sweep, one at a time under the load gate.

- The tools are not committed (the #50 precedent: the package holds no Python, and they have no consumer after the
  mission). Journal each tool's `shasum -a 256`; write the method into `.agent-notes/recorder-splits.md`.

**Rejected.** (a) All inline: about 13 × 30 min serial for mechanical, disjoint work. (b) More than three subagents:
the ref checks are JVM runs under a load gate of 12.

## D8: docs name the multi-file programs

**Decision.** Runbook `docs/architecture/elk-upgrade.md` § 7.1: the "Multi-file recorders" paragraph lists every
multi-file program, `LayeredLoopsVectors`, the three `Dot*Vectors` (already multi-file, which the paragraph misstates
today) and every recorder this mission splits, and names each declined one with its reason; the § 7.1 table marks the
scripts whose program is multi-file. Each per-algorithm doc that calls a split recorder a "single-file launcher of N
lines" says it is multi-file since #143. Comments citing a moved line (`LayeredPhaseVectors.java:1217-1228`,
`:1299-1300`, `:1489`; `SporeLayoutVectors.java:1870-1877`; `alg-layered.md:351`) point at the new file and line.

## Auto-confirmed (unattended)

Recorded 2026-12-09 by `/plan-mission --unattended next --branch chore/issue-queue`. The source is #143, the
lowest-numbered open `queue:ready` issue with no `Blocked by`; no `queue:planned` issue was open.

| Decision | Chosen | Rejected | Evidence |
| -------- | ------ | -------- | -------- |
| D1 | all 14, decline on failed precondition | largest four only; pin first | issue "Done when"; table above (re-read at planning) |
| D2 | #50 method: moves, superclass chain, `<P>` prefix | qualified independent classes | `.agent-notes/vector-recorder-debts.md`; `Dot*Vectors` use the same chain |
| D3 | empty-dir `javac` control, cache off | pin the two unpinned scripts | `recorder-identity-hash.md`; `jp_sources` lists the entry only for an empty dir; the salt hashes sources |
| D4 | `jp_run` at every site incl. arm-search, routing javac | leave secondary sites | `instrument.sh:186`, `routing-sweep.sh:78,91`, `layered-pipeline-vectors.sh:18` |
| D5 | no shared `Dump`; follow-up | unify now | issue text; copies diverged by design |
| D6 | run before-sides; cmp refs, sweeps, dumps | copy sweep dirs | stale-dir note in `vector-recorder-debts.md` |
| D7 | pilot inline, ≤3 subagents, tools uncommitted | serial; wider fan-out | 13 disjoint write-sets; load gate |
| D8 | runbook lists all multi-file programs | table-only | runbook says "the one multi-file recorder" though three `Dot*` are multi-file |

Not irreversible: tooling and docs only; every ref must end byte-identical. No published API or data contract changes.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward: sweep-assertion-class (issue #181)

The queue rules in the system prompt win over this file where they disagree.

## Stop (journal the stop, then act as stated)

1. **AD-13.** An expected value of an existing test would need to change, or a sweep case can pass only by changing its
   rule beyond D0. STOP for that part: file `needs-ruling` naming the case, and finish the rest.
2. **Write-set.** A file outside the README's table needs a change. Stop that part, file a `follow-up`, and finish the rest.
3. **Decision contradicted.** The ruling comment on #181 reads otherwise than D0, an oracle row's `class` is not a simple
   name, or something other than the shim throws an `AssertionError` in `src/`. Halt with the evidence.
4. **Gates.** The same gate check fails twice after two fix attempts. Halt with the diagnosis artifact in the journal.
5. **Sweep finding.** At stride 1 a sweep reports a mismatch, including a new `port threw AssertionError` line. That is a
   real hidden assertion or a port defect: enter diagnosis mode (mechanism, origin, chain, ruled out). Do not weaken the
   rule. If the Java's own `assert` would fire on the JVM under `-ea` too (an ELK defect), R2 applies: fork issue, and the
   case is resolved for elk-engine; then file `needs-ruling` for how the sweep should treat that one case and leave the
   sweep red for it. A port defect inside `alg.layered` with a stated mechanism is filed `follow-up`, not fixed here.
6. **Recorder.** `loops-sweep.sh` or `compound-sweep.sh` fails, or `oracle-build.json` does not name `8bca22f4…` with
   patches 0001-0004. Rebuild with `tools/oracle/build.sh` once and journal it; a second failure halts.

## Push-forward (decide, journal, continue)

- The helper's file and function name, test titles, comment and journal wording.
- Changed case or status counts in the re-recorded caches (R1): journal old and new.
- The mutant's exact site, if `joinAt` is not on the throws cases' path (D4).
- Formatting changes made by prettier in the touched files.
- A new CodeQL finding on a touched line: fix it. Accept it only as a proven false positive, journaled.

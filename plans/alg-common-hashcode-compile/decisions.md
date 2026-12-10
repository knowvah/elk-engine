<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: alg-common-hashcode-compile (issue #135)

These were pre-made at planning, in an unattended run on 2026-11-27. Each one binds the executor, and contradicting
one is stop 3. The rulings in force were checked. R1 does not apply, because no count changes. R2 does not apply,
because the defect is in javac, not in the pinned ELK Java.

## Auto-confirmed (unattended)

### D1. `queue:ready` answers "is anything needed now": make the recorder compile, and do not pin the flag {#d1}

#135's "Done when" says: "the maintainer has decided whether anything is needed now; if the flag is ever pinned for
`alg-common-vectors.sh`, the recorder compiles under it and `alg-common.json` is byte-identical". The issue was filed
`follow-up` on 2026-11-21T00:44Z. The maintainer's account added `queue:ready` at 16:02Z the same day, with no comment.

- **Chosen:** read `queue:ready` as "yes, something is needed". Do the smallest thing that makes the conditional
  clause true ahead of time: the recorder compiles under the flag, and the ref is proven byte-identical under it. The
  script is left as it is, so how the ref is recorded does not change.
- **Rejected, park as `needs-ruling`:** that would send an issue the maintainer already queued back to them. The fix
  is two lines in a dev-only recorder, and a revert undoes it.
- **Rejected, also pin the flag in `alg-common-vectors.sh`:** the planning runs show the output is identical with and
  without the flag, so pinning would be safe today. But #135 makes pinning conditional ("if … ever"), the other 12
  unpinned recorder scripts would raise the same question, and the issue does not ask for it. The T3 comment on #135
  records the byte-identical evidence for whoever decides later.
- **Guard:** README "Mission start" step 2. A maintainer comment on #135 that asks for something else halts the
  mission.

### D2. The witness form: `List.<Map.Entry<String, ICostFunction>>of(…)` {#d2}

Both forms were tried at planning, with plain `javac -J-XX:+UnlockExperimentalVMOptions -J-XX:hashCode=2` on the
script's classpath:

- `List.<Map.Entry<String, ICostFunction>>of(Map.entry(…), Map.entry(…))`: exit 0.
- `List.of(Map.<String, ICostFunction>entry(…), Map.<String, ICostFunction>entry(…))`: exit 0.

Both programs, run through the source launcher with the flag, wrote `alg-common.json` `cmp`-identical to the ref. The
first form, run without the flag, did too.

- **Chosen:** the first. It is one witness, on the call whose inferred type was wrong, and it states the type the loop
  variable already declares. The line passes 120 columns: put the first `Map.entry` on its own continuation line, at
  the file's 8-space continuation indent. Add one `//` line above the `for` (for example
  `// Explicit witness: javac infers Entry<Object,Object> here under -XX:hashCode=2 (#135).`). Nothing below `:363`
  in `docs/`, `src/` or `test/` cites a line number of this file, so the moved lines break no reference.
- **Rejected:** the second form (two witnesses for one inference); a compile step outside the recording JVM, the
  multi-file `javac` build of #50 (it changes how the recorder is built, and #135 lists it only as an option).

### D3. Gate 7 reruns only `alg-common-vectors.sh`; the vector cache goes cold once {#d3}

`vc_inputs_digest` (`tools/vectors/vector-cache.sh`) hashes every file under `VC_INPUT_DIRS`, `tools/vectors/` among
them, and `vc_run_whole` puts that digest in every whole-program entry path. Any edit to that tree changes the key of
every cached namespace (#183's mechanism; mission run-lines-name-scripts D3 hit the same thing).

- **Chosen:** gate 7 reruns the one recorder whose input changed, through its script: cache off without the flag,
  cache off with the flag, and once with the cache on (cold, then filled). No other recorder reads
  `AlgCommonVectors.java`. Journal the old and new digest. The old entries stay on disk, and nothing is deleted.
- **Rejected:** a cold run of every `vc_run` recorder (hours). It would only prove the cache key, which #183 owns.

### D4. The class sweep was done at planning: this is the only site {#d4}

The queue rule "fix the class, not the site" asks whether other recorders fail the same way.

- 20 scripts already pin `-XX:hashCode=2` through `JAVA_TOOL_OPTIONS` (`grep -l hashCode=2 tools/vectors/*.sh` lists
  21; `java-program.sh` only mentions it). `tools/oracle/routing-sweep.sh` pins it for `LayeredRoutingSweep.java`. So
  their programs compile under the flag every time they run.
- The other 18 `tools/vectors/*-vectors.sh` scripts were run with `ELK_VECTORS_CACHE=off` and a compile-only `java`
  and `javac` shim on `PATH`. Each source-launcher call, and each multi-file `javac` call, was compiled on the
  script's own classpath twice, with and without the flag. 33 of the 34 calls compiled both ways. The exception was
  `AlgCommonVectors`: exit 0 without the flag, 1 with it.
- `Map.entry(` appears elsewhere only at `AlgCommonVectors.java:611-629`, as `list.add(Map.entry(…))` calls, which
  have a target type. They compiled under the flag.

**Chosen:** fix the one site. File no audit issue. `docs/translation-rules.md` needs no rule, because this concerns
JDK tooling, not a Java-to-TS construct.

### D5. The diagnosis artifact (cause: platform, below our code) {#d5}

- **Mechanism:** javac 21.0.1, when every identity hash is 1 (`-XX:hashCode=2`), infers `Entry<Object,Object>` for a
  `List.of(Map.entry(String, F), Map.entry(String, F))` that stands as the expression of an enhanced `for`. It then
  rejects the loop variable `Map.Entry<String, F>`. Why identity hashes change inference was not traced, because AD-9
  keeps the JDK source closed. One hypothesis: javac keeps inference state in identity-hashed collections.
- **Origin:** `tools/vectors/AlgCommonVectors.java:363-364`.
- **Causal chain:** the flag reaches the recording JVM. The source launcher compiles inside that JVM, gets the error,
  and exits 1 before `main` runs.
- **Ruled out:** the classpath (the issue tried the script's own classpath and a superset; the 12-line `Mini.java` in
  `.agent-notes/alg-common-hashcode-compile-planning.md` uses none and still fails); the source launcher (plain
  `javac -J…` fails the same way); ELK types (`Mini.java` uses only `java.util`); the #96 edit (the issue tried
  `f69bbe41`, which fails the same way).

## Baseline {#baseline}

Planning base `5031acbe`: `npm run format:check` and `npm run typecheck` exit 0. Unedited
`AlgCommonVectors.java` through the source launcher, without the flag: `alg-common.json` `cmp`-identical to the ref
(3.3 s for four runs together). `npm test`: 1,264 files passed, 52,026 tests passed, 83 skipped, 0 failed (290 s).
`npm run complexity`: exit 0, no violation line. Planning row of [decision-journal.md](decision-journal.md).

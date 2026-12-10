<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: run-lines-name-scripts (issue #134)

These were pre-made at planning, in an unattended run on 2026-11-27. Each one binds the executor, and contradicting
one is stop 3. The rulings in force were checked. R1 does not apply, because no count changes. R2 does not apply,
because there is no ELK defect.

## Auto-confirmed (unattended)

### D1. Run #134 alone, even though umbrella #183 proposes to subsume it {#d1}

The proposed umbrella #183 (`needs-ruling`, `queue:umbrella`) lists `Subsumes: #134 #136 #179`. It wants #179 done
first, so that the comment edits that follow make only their own programs cold.

- **Chosen:** plan and run #134 now. The maintainer left it `queue:ready`; the comment on #134 says "Labels
  unchanged until the maintainer approves it". The queue's `next` rule selects it: it is the lowest-numbered
  `queue:ready` issue, and nothing blocks it.
- **Rejected:** park #134 as `needs-ruling` until #183 is ruled on. That would leave an approved issue waiting on a
  proposal. The cost it avoids is one cold vector cache ([D3](#d3)), and #183's own acceptance already needs a full
  cold run of every `vc_run` recorder, which absorbs it.
- **Guard:** README "Mission start" step 2 halts the mission if #183 has been approved, or #134 has been marked
  `queue:subsumed`, by the time it runs.

### D2. Reword the prose that cites the program headers {#d2}

The issue names three sites. Three more cite the old headers, and the edit would make them untrue:

- `core-jdk-vectors.sh:4-5`: "the refs were recorded by the command in the program's header, and this script runs
  exactly that".
- `guava-vectors.sh:6`: the same sentence.
- `docs/architecture/elk-upgrade.md:358-359`: "run the commands the headers of `CoreJdkVectors.java` and
  `GuavaVectors.java` name".

**Chosen:** state the command itself, so that nothing points back at a header that now names the script. For
example: "the refs were recorded by `java tools/vectors/CoreJdkVectors.java <outDir>`, with no classpath and no
extra JVM flag, and this script runs exactly that". For Guava, the command is `java -cp "$GUAVA:$FAILUREACCESS" …`.
Each `// Run:` line can keep a short parenthesis saying what the script runs, so the bare command is still on record
in the program. The exact wording is push-forward.

**Rejected:** leave the three sites as they are. They would refer to a command that no longer exists where they say
it is. This mission causes that drift, so this mission fixes it.

### D3. Gate 7 reruns only the two scripts; the vector cache goes cold once {#d3}

`vc_inputs_digest` (`tools/vectors/vector-cache.sh:55-78`) hashes every file under `tools/vectors/`, and
`vc_run` (`:124`) puts that digest in every whole-program entry path. Any edit to that tree, comments included,
changes the key of every cached namespace (#183's mechanism).

**Chosen:** gate 7 reruns the recorders whose inputs this mission changed: `core-jdk-vectors.sh` and
`guava-vectors.sh`. Neither goes through `vc_run`; both call `java` directly. No other recorder reads the four edited
files, so no other recorder is rerun. Journal that every cached `vc_run` namespace is now keyed on a new digest. The
next recorder run in a later mission is cold for that reason only: the old entries stay on disk under the old digest,
and nothing is deleted.

**Rejected:** a cold run of every `vc_run` recorder (hours: the `elkj` lane alone takes about 4 h). It would only
prove the cache key, which this mission does not change, and #183 owns that proof.

### D4. If a recorder stops reproducing its ref, revert that one edit and file it {#d4}

Under the single-file launcher, javac compiles in the recording JVM. A recorder's source text has once moved an
identity-hash-dependent ref (`.agent-notes/recorder-identity-hash.md`: `collections.json`). That was a code edit; a
comment-only edit did not move it. Neither script pins `-XX:hashCode=2`.

**Chosen:** T1 first proves that the unedited source reproduces all six refs. After T2's edits, if a cold run of the
edited source differs under `cmp` from a committed ref:

1. Rerun it once more from the edited source, and once from the unedited source in a scratch copy, to separate a
   flaky run from a text-dependent one.
2. If the edited source reliably differs, that is an AD-13 STOP for that file only. Revert the edit to that recorder's
   `.java` header, and keep its script's reworded header only if it is still true. Diagnose to the artifact
   (mechanism, origin, chain, ruled out) as far as one session allows, and record it in the journal. File one
   `needs-ruling` issue (`cause:tooling`) naming the recorder, the ref and the differing bytes. Finish the rest.
3. Never regenerate the ref, and never add `-XX:hashCode=2` to the script. Either one is a ref decision for the
   maintainer.

### D5. `docs-site/guide/java-foundations.md:32` stays out of scope {#d5}

That page also names `JavaVectors.java` and `GuavaVectors.java` without their scripts. It is translated:
`docs-site/<locale>/guide/java-foundations.md` has 23 copies, each with a `sourceHash`, so editing it makes 23
translations stale. #134 does not name it.

**Chosen:** leave it. Search the open issues for it (none at planning). If none covers it, file one `follow-up`,
`cause:stale-doc`, in T3. Ruling P4 (stale prose may be fixed in any mission) is proposed, not in force.

## Baseline {#baseline}

On the base `63c7c15e`, during planning:

- `npm run format:check` and `npm run typecheck` were green.
- `npm test` (`vitest run`): 1,264 files passed; 52,026 tests passed, 83 skipped, 0 failed. `npm run complexity`
  was clean.
- The oracle was current: commit `8bca22f4`, patches 0001-0004, JDK 21.0.1. `../elk` had no commits after the pin
  under `plugins/org.eclipse.elk.core`.
- The p2 cache had `com.google.guava` `33.3.0.jre` and `com.google.guava.failureaccess` `1.0.2`.
- `core-jdk-vectors.sh` and `guava-vectors.sh`, run into a fresh `mktemp -d`, wrote six files `cmp`-identical to the
  refs.

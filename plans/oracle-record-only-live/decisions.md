<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: oracle-record-only-live (issue #216)

Already decided, not reopened here: option 1 of #216 (maintainer, 2026-12-12): the `.project` files are restored and IDEs stay
out of the worktree; `OUTPUT_FILTER` does not change. None of the decisions below is irreversible, and none needs a ruling.

## Auto-confirmed (unattended)

### D1. Rerun live (a) as `plans/vector-cache-key/batch-4/T4-cold-and-live.md` step 5 writes it, over today's inventory

Save `oracle-build.json`, run `build.sh --record-only`, diff, rerun every `vc_run` script into a fresh directory, `cmp` every
output. The inventory is 29 scripts, 43 whole programs, two row programs and 51 outputs, up from 28, 42, 2 and 50 (R1:
`graphviz-layouter-vectors.sh` of #178).

- **Rejected:** taking the `--record-only` of 2026-12-16 as the proof. It also added a jar, so every salt moved and every
  recorder ran cold.
- **Rejected:** accepting #183's substitute (option 3 of #216). The maintainer chose option 1.

### D2. Warm `GraphvizLayouterVectors` before the record

At planning its entry was missing for the committed sources: its review edited it last, the reruns after that (2026-12-16
20:45 with `ELK_VECTORS_CACHE=off`, and 21:20) left no entry, and the newest one is from 14:37 that day. Run
`graphviz-layouter-vectors.sh` once into a scratch directory before `--record-only` (about 25 s cold). Otherwise it would
print `recorded` afterwards, and that could not be told from a key defect.

- **Rejected:** leaving it out of the proof: live (a) covers every `vc_run` script.

### D3. `elkj-vectors.sh` runs last, and only if the 28 others all hit

Its recorded cold runs took 3 to 6 hours. All salts share the same oracle part, so a key defect shows in the 28 short scripts first.

- **Rejected:** a stub `java` that refuses to start. The row programs start a JVM even when every row is cached.

### D4. One paragraph in `tools/oracle/README.md`

After the exit codes, where a reader with exit 2 looks: do not open the worktree in an IDE, because a Java language server
rewrites tracked `.project` files and `build.sh` then exits 2; how to see it (`git status --porcelain`); how to restore it (the
`git checkout` of #216, with the pathspec `'*.project'`), and only when nothing else is listed. The pathspec of #216,
`'plugins/*/.project'`, matches 32 tracked files, and #216 counted 46 rewritten ones; the other 14 are most likely the 14 of
`test/*/.project`. This is the lasting half of option 1.

- **Rejected:** a change of the `stale()` message or of `OUTPUT_FILTER`: option 2 was not chosen.
- **Rejected:** no text. The only record of the cause would be a closed issue.

### D5. Earlier missions' files are not edited

`plans/vector-cache-key/` says "live (a) substituted; #216" in three places. They stay as the record of that mission; the new
roadmap section and the hand-back on #216 state the result.

### D6. One follow-up issue for the sweep stamps

`compute_stamp` in 12 scripts (`compound`, `dot-export`, `elkj`, `elkt`, `json`, `labels`, `loops`, `order`, `phase`,
`pipeline`, `placement`, `routing`, each `tools/oracle/<name>-sweep.sh`) hashes `oracle-build.json` whole, `builtAt` included.
It is the cause #183 fixed for the vector cache, in another cache. T1 shows it live with the compound sweep (8 s cold); the
other 11 are read, not run. File it as `follow-up`, `cause:tooling`, listing every site. At planning no open issue covered it:
#215 is about what the vector cache key leaves out.

- **Rejected:** fixing it here. It is outside #216, and it re-stamps every sweep.

## Operational readiness

- **Observability:** N/A for the product. The signals are the `cache:` lines and the exit code of `build.sh`.
- **Rollback:** Reversible. One docs commit. The new `builtAt` needs no rollback; nothing identifies the oracle by it.
- **Scale:** N/A.
- **Likeliest failure later:** an IDE opens the worktree again. `build.sh` exits 2, and the README names the cause and the remedy.
- **Compatibility:** no public API, option or package content changes.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: oracle-identity-reader (issue #260)

Already decided by the maintainer, not reopened: one shared shell reader for both issues (#260 approved with `queue:ready`), used by
`vector-cache.sh` too, covered by the vector cache salt; the one-time cold cost; `build.sh` keeps writing `builtAt`. None of the
decisions below is irreversible, and none needs a ruling. Paths are under `packages/elk-engine/`.

## Auto-confirmed (unattended)

### D1. A new file `tools/lib/oracle-identity.sh` with two functions

```sh
oracle_pin()       # stdout: the pinned ELK commit (AD-2), from $ROOT/tools/oracle/ELK_COMMIT; non-zero if unreadable
oracle_manifest()  # stdout: $ELK_ORACLE_DIR/oracle-build.json without its "builtAt":"<value>", member; non-zero if unreadable
ORACLE_IDENTITY    # this file's own path, for salts (as VC_JAVA_PROGRAM in java-program.sh)
```

It reads `ROOT` and `ELK_ORACLE_DIR` when a function is called, not when it is sourced: `sync-sources.sh` and
`layered-label-metrics-vectors.sh` have no `ELK_ORACLE_DIR` and need the pin only. It runs on bash 3.2.

- `oracle_pin` holds the one line that matches the ticket's grep: `pin="$(tr -d '[:space:]' <"$ROOT/tools/oracle/ELK_COMMIT")" || return`.
- `oracle_manifest` is `LC_ALL=C sed 's/"builtAt":"[^"]*",//' "$ELK_ORACLE_DIR/oracle-build.json"`. A manifest in another form keeps
  its bytes, as today. **Evidence:** on bash 3.2 and 5.3, over today's manifest, its text gives the same digest as the old
  `vc_digest "o:<path>"` (`b7c76bb1…`), and both functions return 1 for a missing file.
- **Rejected:** adding the functions to `repo-root.sh`. 43 of the 44 scripts source it already, but it does one thing, sets
  `REPO_ROOT`, and the ticket asks for a new file.
- **Rejected:** `java-program.sh`, which the salt covers already. It decides how a recorder is built, and only 8 of the 12 sweeps
  source it; `java-program.test.ts` pins those 8.

### D2. Scripts that source `vector-cache.sh` get the reader from it

`vector-cache.sh` sources `"$VECTORS_DIR/../lib/oracle-identity.sh"`, as it sources `java-program.sh`. So 29 recorder scripts change one line
each. The other 8 recorder scripts and the scripts outside `tools/vectors` source it from `$ROOT/tools/lib/`, right after `repo-root.sh`
(`layered-label-metrics-vectors.sh`: after `VECTORS_DIR`).

- **Why `$VECTORS_DIR` and not `$ROOT`:** the cache tests drive the real cache layer with a scratch `ROOT` that has no `tools/lib/`.
- `vc_elk_commit` goes away; its three callers use `oracle_pin`. No test names it.

### D3. The salt covers the new file in `vc_run`, not in `vc_salt`

`test/vectors/java-program.test.ts` computes the expected output of `vc_salt` from a fixed list of parts. Adding a part there would
make it fail, and only a changed expected value would mend it: a STOP under AD-13. The ticket still requires that the salt covers the file. So
`vc_salt` keeps its parts and `vc_run` folds the reader in:

```sh
salt="$(vc_salt "$script" "$cp" "$program")" || return
salt="$(vc_digest "s:$salt" "f:$ORACLE_IDENTITY")" || return
```

The directory name `<salt>` is then this second digest, for whole and row programs alike.

- The same test frames the manifest as a file (`f <length>\n<bytes>`). So `vc_salt` reads it first, with its status checked
  (`manifest="$(oracle_manifest)" || return`), and passes `o:$manifest`; `o:` now takes the text, and frames it as `f` with the final
  newline that `$(…)` removed. A failing command inside an argument would be lost, hence the separate line.
- **Rejected:** a new part in `vc_salt` and an edit of the test. R1 covers counts and lists of evidence; an expected hash is not one.
- **Rejected:** leaving the file out of the salt, on the ground that its two outputs are covered anyway. The ticket asks for it by name.

### D4. The sweep stamps do not hash the reader

`compute_stamp` hashes the text `oracle_manifest` prints, so a change in what the reader yields moves the stamp. The pin is only compared with the
manifest's commit. The ticket asks for salt coverage in the vector cache only.

- **Rejected:** hashing the file as well. A comment edit there would then cost an `elkj` sweep of 5 to 10 hours.

### D5. Every cold run belongs to the mission, the `elkj` recorder and the `elkj` sweep included

The acceptance says that every ref and every sweep's `results.jsonl` stay byte-identical, and only a run shows that. The ticket lists the
cost ("each sweep records once more", 3 to 6 hours for a cold `elkj-vectors.sh`).

- The runs start after the review (T5), because an edit of a salted file afterwards would make them all cold again.
- `elkj-vectors.sh` runs beside the short jobs; `elkj-sweep.sh --jobs 6` runs alone, last (`docs/architecture/elk-upgrade.md`).
- **Rejected:** leaving the `elkj` sweep to the next pin move. Its "before" side would then be stale again, which #257 is about.
- **Rejected:** writing the new `.stamp` by hand over the old results: a cache entry no run produced.

### D6. What "fresh" means for `dot-export-sweep.sh`

It refuses a stale directory ("rerun with --force") and otherwise resumes, model by model. So its first run needs `--force`. After
`--record-only` the proof is that a run without `--force` exits 0, leaves `.stamp` unchanged and rewrites no result file (compare
modification times). Its behaviour does not change.

### D7. A fitness test keeps the reads in one place

`test/architecture/oracle-identity.fitness.test.ts` holds three rules: one line under `tools/**/*.sh` reads the pin file; every
`compute_stamp` calls `oracle_manifest` and names `oracle-build.json` nowhere; every script that calls a reader function sources the
file, directly or through `vector-cache.sh`. Without it, the next script copies an older one, which is how the 45 copies came about.

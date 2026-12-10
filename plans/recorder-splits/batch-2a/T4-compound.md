<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: split `LayeredCompoundVectors` (3,838 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Stack-frame test: `startsWith("LayeredCompoundVectors")` (one site): every helper keeps the prefix.
- Header: its "Identity hashes" paragraph is cited by `force-vectors.sh:90` and `vertiflex-vectors.sh:90`; it stays
  in the entry header, unchanged in substance.
- Script `tools/vectors/layered-compound-vectors.sh:106-110`: `--sweep | --dump` `exec java …` → `jp_run` (T2's
  form). `check_models` (`:88`) greps the entry for the SHA table: it stays in the entry.
- Sweep `tools/oracle/compound-sweep.sh`: stamp `:92`, launch `:107` (`(cd "$ROOT" && java -cp "$cp" "$PROGRAM" "$@")`):
  D4 form. It has `--dump` (T1 cases).
- `SITE_ROWS` (`:2942`) is the table arm-search appends to (`tools/arm-search/README.md:71,115`,
  `north-south/README.md:23`). If it moves to a helper, say in `north-south/README.md` which file holds it, and
  report the same wording for `tools/arm-search/README.md` to the orchestrator (T6 owns that file).
- Static blocks: 2; nested exception classes: 3 (stay in the entry).

Acceptance: the procedure's criteria. Observability N/A. Rollback: Reversible (revert).

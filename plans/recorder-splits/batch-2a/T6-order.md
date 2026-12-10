<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: split `LayeredOrderVectors` (3,048 lines, pinned), and arm-search's launches

Follow [split-procedure.md](../split-procedure.md).

- Sweep `tools/oracle/order-sweep.sh`: stamp `:75`, launch `:99` (inline `JAVA_TOOL_OPTIONS=… java -cp "$cp"
  "$PROGRAM" --sweep …`): D4 form. No `--dump` mode.
- **arm-search (not in the issue's table).**
  - `tools/arm-search/instrument.sh` `run_java` (`:179-187`) does `exec nice -n 10 java -Delk.commit=… -cp "$cp"
    "$@"`: a split program named as `<path>/LayeredOrderVectors.java` must go through `jp_run` (a function cannot
    be `exec`ed under `nice`: for example `renice` the shell first, or run `nice -n 10 bash -c` with the helper
    sourced; keep `-Delk.commit=` on a `java` line so the pin fitness test's view does not change). `probe` and `run`
    keep their CLI.
  - `tools/arm-search/model-order/order-recorder-candidates.patch` patches `LayeredOrderVectors.java` at the static
    block `SCENARIOS = out; orderScenarios(); siteScenarios();` (`:2541`). Retarget its file header and hunk offset
    to the file that holds that block after the split; hunk content unchanged.
  - Recipes: `tools/arm-search/README.md:69,95-115`, `barycenter/README.md:21,40`, `model-order/README.md:28-52`:
    copy the helper directory beside the entry into `$scratch` (`cp -R tools/vectors/LayeredOrderVectors{,.java}
    "$scratch/"`), and name the file that holds `SCENARIOS`. Fold in T4's reported wording for `SITE_ROWS`.
- Check: replay the model-order recipe's copy, patch (`patch -p1 --dry-run`, then for real in `$TMPDIR`) and
  `javac` of the patched scratch copy against the oracle classpath; run nothing heavier. Journal the commands.
- `tools/vectors/LayeredOrderVectors.java:2491`'s comment (the TS dump note) moves with its code.

Acceptance: the procedure's criteria; the retargeted patch applies to a scratch copy and the patched copy compiles;
`instrument.sh probe - <split entry> <args>` reaches the program (an argument error from `main` is enough).
Observability N/A. Rollback: Reversible (revert).

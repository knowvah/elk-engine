<!-- SPDX-License-Identifier: EPL-2.0 -->

# T9: split `LayeredSiteVectors` (4,753 lines, unpinned)

Follow [split-procedure.md](../split-procedure.md). The largest recorder, at 95 % of the old 5,000-line cap.

- **Gate:** T1's control row must say `layered-sites.json` equal under `javac`. Different: decline (D1, D3), mark the
  task `[declined]`, journal the differing rows, touch nothing.
- Unpinned: the script stays unpinned (D3). Run the ref check twice; both runs `cmp`-equal (an identity-hash reader
  would show up as run-to-run drift under `javac` as well as a change).
- Script `tools/vectors/layered-site-vectors.sh`: only `vc_run` (`:99`); no sweep.
- `test/helpers/layered-site-replay*.ts` name the recorder's sections in prose (`registerTransformOps`, …), no line
  numbers; if a section name changes, nothing breaks, but keep the method names verbatim (pure moves).
- One nested exception class; no observable `$` name in the refs at planning (re-check).

Acceptance: the procedure's criteria; two cold ref runs, both equal. Observability N/A. Rollback: Reversible.

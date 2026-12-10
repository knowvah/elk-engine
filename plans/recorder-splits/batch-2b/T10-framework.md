<!-- SPDX-License-Identifier: EPL-2.0 -->

# T10: split `LayeredFrameworkVectors` (1,877 lines, unpinned)

Follow [split-procedure.md](../split-procedure.md).

- **Gate:** T1's control row must say `layered-framework.json` equal under `javac`; otherwise decline as T9 says.
- Unpinned: no pin; two cold ref runs, both equal.
- Script `tools/vectors/layered-framework-vectors.sh`: only `vc_run`; `check_models` (`:83`) greps the SHA table,
  which stays in the entry. The recorder walks `realworld/` against its pinned table
  (`test/golden/algorithm-refs.test.ts:264`): that table stays in the entry too.
- `test/helpers/layered-framework-replay.ts:277` names `Encoder.collection` in prose.

Acceptance: the procedure's criteria; two cold ref runs, both equal. Observability N/A. Rollback: Reversible.

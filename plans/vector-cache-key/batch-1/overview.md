<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the cache layer

One task, orchestrator only. Depends on nothing.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-cache-layer.md) | Salt without `builtAt`, per-program inputs digest from the marker, refusal lines; tests first | orchestrator | `vector-cache.sh`, `test/vectors/vector-cache.test.ts` | — | [x] |

Interface output (consumed by T2):

- Marker syntax: one or more lines in the entry `.java` that match `^// vector-cache inputs: (none|<path>( <path>)*)$`
  (spelling push-forward, but fixed here once chosen). Paths are relative to `$ROOT` (the package root), with no
  leading `/`, no `..`, and a directory written without a trailing slash. Paths from several lines are concatenated.
- `vc_inputs_digest <path>…`: prints the sha256 hex of the files under the given paths, with today's framing. It is
  callable without a JVM.
- Refusal: `vc_run` returns non-zero before any `java` call, with one stderr line beginning
  `error: vector-cache: <Program>:` and the reason.

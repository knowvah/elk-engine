<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the shared fallback

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-shared-fallback.md) | Tests first, then one fallback for both encoders | inline | `layered-framework-replay.ts` + test, `layered-site-replay-context.ts`, `layered-order-replay-compare.ts` + test | — | [x] |

Interface output (consumed by T2), from `test/helpers/layered-framework-replay.ts`:

- `JAVA_CLASS_TWINS: ReadonlyMap<string, string>`
- `unencodable(value: object): { readonly class: string }`
- `encodeOpaque(value: object, encodeField: (field: unknown) => EncodedValue): EncodedValue`
- `dumpLGraph(lgraph: LGraph): LGraphDump`, signature unchanged

<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: the rule and the conformance notes

**Context.** [D9](../decisions.md#d9), [D4](../decisions.md#d4).

**Read.** `docs/translation-rules.md:14-60` (summary table), § 6.7; `docs/conformance.md:1259-1350` (part c) and how its other parts
list kept quirks; `docs/architecture/alg-trees.md:250-257`.

## Steps

1. `docs/translation-rules.md`: the summary row (`null unboxing` → NPE at the unboxing → `unbox*` → 6.7) and the bullet in § 6.7 that D9
   describes. Name `JavaInteger.compareTo` for a null in a comparison.
2. `docs/conformance.md`: a subsection `### Null unboxing {#alg-layered-null-unboxing}` at the end of part i. It says which graph-text
   states now throw as the oracle does, that the median heuristic with `INCLUDE_CHILDREN` throws, the sort's second message (D4), that B18,
   B19, B25 and B26 keep port-local messages (ruling 2), and the fork issue numbers (T7 fills them in).
3. `docs/architecture/alg-trees.md` § 5: one sentence that points to the rule.
4. `git grep -n '#189\|#190' -- docs packages/elk-engine/src packages/elk-engine/test`: no text still calls the fixed sites open.

## Acceptance

- Given `grep -in unbox docs/translation-rules.md`, then the table row and the § 6.7 bullet are found.
- Given the docs, then every statement about a message or a place agrees with [sites.md](../sites.md).

**Quality bar.** `npx prettier --check docs`; gate `docs:build` in T8. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.

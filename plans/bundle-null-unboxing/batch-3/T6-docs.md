<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: docs

**Read:** `unboxing-collections.md`; `git grep -n '#220' -- docs packages`.

1. `docs/conformance.md` § Null unboxing: replace "The other bundles have three such places left, listed in issue #220" with what
   now throws (the three states and their Java lines) and what the collection search found. Keep the fork links.
2. `docs/architecture/alg-trees.md` § 5: `verticalConstraint: null` is no longer taken as 0.
3. `docs/translation-rules.md` § 6.7, the null-unboxing bullet: add the other sources of a null box (a missing `Map` key, an unset slot of
   `new Double[n]`, `new Pair<>()`, a boxed method result), the `caller's null` class of [D4](../decisions.md#d4), and that a property whose
   TypeScript type is `number` can still hold null (that is how E1-E7 stayed hidden).
4. Cite `.ts` files by name and symbol, not by line (`repo-ts-citations.fitness.test.ts`).

**Acceptance.** Given `git grep '#220'` over `docs` and `packages`, then no hit calls a site open. `npx prettier --check` on the
three files and `npx vitest run packages/elk-engine/test/architecture` pass.

**Observability:** N/A, prose. **Rollback:** reversible.

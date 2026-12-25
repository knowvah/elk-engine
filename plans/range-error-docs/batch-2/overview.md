<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: document the sites

T2 writes the TSDoc and the pins; T3 the table, the rule and the fitness test that reads both. Sequential, because T3's
test goes green only with T2's `@throws` lines.

| ID | Description | Agent | Writes | Depends On | Done |
| ---- | ---- | ---- | ---- | ---- | ---- |
| [T2](T2-tsdoc-and-pins.md) | `@throws RangeError` at sites and reaching callers; five pin tests | inline | the `src/` files of the README table | T1 | [x] |
| [T3](T3-table-and-fitness.md) | Conformance section, rule sentence, fitness test | inline | `docs/conformance.md`, `docs/translation-rules.md`, `test/architecture/range-error-sites.fitness.test.ts` | T1, T2 | [x] |

<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: move the compound site table into its own helper

## Context

`LayeredCompoundVectorsSites.java` has 564 lines, and the size hook refuses to make it longer. [D3](../decisions.md#d3) moves the table out first, as
#143 split the recorders: verbatim line ranges, one chain of superclasses.

## Task

1. Create `LayeredCompoundVectorsSiteRows.java` (`abstract class LayeredCompoundVectorsSiteRows extends LayeredCompoundVectorsFamilies`). Move the
   comment "Group sites (T14, …)", `SITE_0`…`SITE_18` and `SITE_ROWS` into it (`LayeredCompoundVectorsSites.java:33-94`).
2. `LayeredCompoundVectorsSites` extends it. `EVIDENCE_ROWS` reads `SITE_2`, which it now inherits.
3. Correct the comments that count or list the helpers ("Helper k of 7", the chain in `LayeredCompoundVectors.java:12-13`).
4. Record cold into scratch and `cmp` with the committed ref.

## Write-set

`tools/vectors/LayeredCompoundVectors.java` (comments), `tools/vectors/LayeredCompoundVectors/`, the journal.

## Read-set

`LayeredCompoundVectorsSites.java:1-200`, `LayeredCompoundVectors.java:8-26`, `tools/vectors/java-program.sh:34-47`.

## Acceptance criteria

- Given the moved recorder, when it records cold, then its output is byte-identical to `test/golden/refs/java/layered-compound.json`.
- Given the moved lines, when they are compared with the base file, then they are equal.

## Quality bar

- `npx vitest run packages/elk-engine/test/architecture` is green.
- Commit: `refactor(vectors): move the compound site rows into a helper`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit; T3 depends on it).

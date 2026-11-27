<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: enumerate both sides by type

**Owner:** orchestrator. **Budget:** 40 min.

## Context

D1 fixes the method. The planning note `.agent-notes/value-equals-audit-planning.md` holds three things:

- `EqCalls2.java`, `filt.mjs` and the LSP probe;
- the classpath one-liner;
- the planning counts: 10,791 calls; 1,868 equality-relevant; 768 with a value or unresolved type.

## Read-set

- `.agent-notes/value-equals-audit-planning.md`, `plans/linkedlist-int32-cleanup/audit.md` §§ 1, 5
- `docs/translation-rules-collections.md` §§ 2.0-2.2 (inventory ids)

## Write-set

- `plans/value-equals-audit/audit/README.md` (new)
- this mission's journal
- scratch: `$TMPDIR/v121/` (`EqCalls2.java`, `filt.mjs`, `lsp-types.mjs`, `java-typed.tsv`, `java-eq.tsv`,
  `ts-typed.tsv`)

## Steps

1. Check `uptime` (above 12: wait). Copy the three programs from the planning note into `$TMPDIR/v121/`.
2. Run `EqCalls2` as the note shows → `java-typed.tsv`. If the call count is not 10,791, journal the new count
   (ruling R1); the pin did not move, so investigate a large change before going on.
3. Narrow `filt.mjs` to D1's value types. Write `java-eq.tsv` with columns: kind (`set`, `map-key`, `map-value`,
   `list`, `entry:<Owner.method>`, `equals`), Java `file:line`, method, receiver type, argument types. Count rows per
   kind and per value type.
4. Write `lsp-types.mjs` from the probe:
   - ast-grep (`--json=stream`) over non-test `src/` for each pattern of D1;
   - one `didOpen` per file, one `hover` per operand (the right operand of a membership call, the left operand of
     `===`/`!==`, also the right when the left hover is `any`/`unknown`);
   - write `ts-typed.tsv` (TS `file:line`, pattern, hover type).

   Keep only rows whose type names one of the 20 classes, `number` keys of `Map`/`Set`, or collections of these. Journal
   the totals and the server's run time.
5. Write `audit/README.md`:
   - **Purpose** (one paragraph, #121's three items, D2's verdicts);
   - **Method** (both programs, the commands, the narrowing rule);
   - **Counts** (Java per kind, TS per pattern, the "same by type" counts that need no row, and #121's 329/845 against
     these numbers per D5);
   - **Programs** (the three sources, each with an SPDX line);
   - placeholders "Summary" and "Draft rule" for T5/T6.
6. `npx prettier --check plans/value-equals-audit`, then commit
   `docs(plans): enumerate value-equality calls for #121` (no attribution lines).

## Interface contracts (consumed by T2-T4)

- `$TMPDIR/v121/java-eq.tsv`: tab-separated, `kind`, `java_loc` (bundle-relative `…/File.java:N`), `method`, `receiver`,
  `args`. One line per call.
- `$TMPDIR/v121/ts-typed.tsv`: tab-separated, `ts_loc` (`src/…:N`), `pattern`, `type`. One line per operand.
- `audit/README.md` § Counts: the totals each table must account for (rows plus "same by type" counts).

## Acceptance criteria

- Given the oracle worktree at the pin, when `EqCalls2` runs, then `java-typed.tsv` has a journaled line count and no
  error output.
- Given `ts-typed.tsv`, when filtered for `Pair<` and `KVector`, then it includes the known handled sites
  `CompactionProcessor.ts:201` and `HypernodesProcessor.ts` (`removeEqual`), which shows the hover covers those
  patterns.
- Given `audit/README.md`, when read, then every count states the command that produces it.

## Observability

N/A. Planning prose and scratch files only.

## Rollback

Reversible: one commit of prose under `plans/`.

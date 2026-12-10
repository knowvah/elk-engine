<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: audit null unboxing in `alg.layered`

**Owner:** orchestrator. **Budget:** 75 min. When the budget runs out, the unclassified rows go into the issue as
`unclassified`.

## Context

Queue policy treats a defect from a Java construct as a class. The construct is an auto-unboxing of an
`Integer`/`Double`/`Boolean` that can be null. The JVM throws an NPE there, and the port, with `!` or plain arithmetic,
coerces or carries the null. D4 sets the search, the three classes, the cap of six fixes, and the one issue.

## Read-set

- D4's sources: `src/alg/layered/options/InternalProperties.ts`, `src/alg/layered/options/LayeredOptions.ts`, and the
  `src/core/options/CoreOptions.ts` entries it re-exports. Read them through LSP or `grep`, not whole.
- The Java of each hit under `~/git/knowvah/elk/plugins/org.eclipse.elk.alg.layered/src/`, and the TS file it maps to
  (AD-7), read by line range.
- `src/java/lang/Unbox.ts`, and T1's diff (the form to follow).
- Keep to 30 files read in full at most. Read the rest by line range.

## Write-set

- `plans/forster-null-barycenter/unboxing-audit.md` (new). Its columns: `#`, Java `file:line`, expression, TS
  `file:line`, value source (property / field / local), class, evidence.
- At most six `src/alg/layered/**` source files with a `diverges` fix, and their colocated `*.test.ts`. Name each in the
  audit and the journal.
- This mission's journal.

## Steps

1. Run D4's three searches and journal the raw hit counts.
2. Classify every hit. A `non-null` row cites the default (`new Property<number>(id, <default>)`) or the assignment that
   dominates the read. A `diverges` row cites the Java unboxing expression.
3. For up to six `diverges` rows (stop conditions § push-forward picks them): probe the JVM message as T1 did, journal
   it, write the red test pair (assertions off: `TypeError` with the message; assertions on only where an `assert` comes
   first), then wrap the read in `unbox*` with a named constant. When the Java site is reached only through the pipeline,
   a direct unit call on the method that unboxes is enough. Note the reachability in the audit row.
4. Search for an existing issue (`gh issue list --state open --search "unboxing"`, then `"Unbox"`). If none covers the
   construct, file D4's single issue (labels `follow-up`, `cause:translation-gap`), with the body as D4 lists it, and a
   link to `plans/forster-null-barycenter/unboxing-audit.md` on `chore/issue-queue`. Journal the issue number.
5. If a source changed: run the README's T2 gates (both assertion modes, over the touched directories). Commit
   `fix(layered): unbox nullable values as java does (<n> sites)`. Otherwise journal "audit only, no source change".

## Interface contracts

Consumes T1's form. Exposes nothing.

## Acceptance criteria

- Given D4's three searches, when the audit is read, then every hit has a row with a class and evidence, or is marked
  `unclassified` with the budget note.
- Given each fixed `diverges` site, with assertions off, when its test drives a null, then it throws a `TypeError` with
  the probe's message, and the journal holds that probe line.
- Given the issue tracker, when T2 ends, then exactly one new issue (or one comment on an existing one) lists the unfixed
  `diverges` rows, the recipe for the other bundles, and the drafted translation rule.
- Given the touched directories' suites in both assertion modes, when they run, then they are green, with only new tests
  added.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: revert the commit. The issue stays as a record, and the maintainer decides its labels.

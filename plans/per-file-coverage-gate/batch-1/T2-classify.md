<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: classify the low files outside `alg/layered`

## Context

Every baseline entry needs a reason (D5). [low-files.md](../low-files.md) lists the 151 files with their uncovered functions
and lines. This task covers all its sections but the five `alg/layered` ones: 87 files.

## Task

1. Record the arms. Make a clean clone and run the suite there (about 5 minutes at low load; check `uptime` first):

   ```sh
   C=$TMPDIR/cov-clone; rm -rf "$C"
   git clone -q --no-tags --single-branch --branch chore/issue-queue . "$C"
   cp -Rc node_modules "$C/node_modules"
   [ -d packages/elk-engine/node_modules ] && cp -Rc packages/elk-engine/node_modules "$C/packages/elk-engine/node_modules"
   (cd "$C" && nohup nice -n 10 bash -c 'npx vitest run --coverage --coverage.reporter=json \
     --coverage.reporter=json-summary; echo "exit $?"' >"$TMPDIR/clone.log" 2>&1 &)
   ```

   The low set must be the one in low-files.md. If it differs, journal the difference and its commit.
2. For each file list the uncovered functions and untaken arms from `coverage-final.json`, and read the port and the Java at
   the pin for each. Give each item one class: `unreachable` (Java file and line), `debug-only`, or `evidence`.
3. Apply D5's rule to get the entry's reason.
4. Write `classification.md`, one section per area of low-files.md, one row per file:
   `| File | Reason | Note | Follow-up |`. The note is the text that goes in the baseline: the items, in one or two
   sentences, at most 300 characters.

Planning read these, as a start (check each one):

- `private` constructors: 33 files lack only that. The port's file can be a split of a Java class, so cite the Java file that
  holds the constructor, or say that the class is port-local.
- `default:` arms that throw in an enum's `create()` (`radial/options/*`, `topdownpacking/*Strategy.ts`,
  `rectpacking/intermediate/IntermediateProcessorStrategy.ts`): unreachable only if every constant has a case in the Java.
- `core/util/IElkProgressMonitor.ts`: `UNKNOWN_WORK = -1` never runs, because every import is a type import. A test can
  reach it: `needs-evidence`.
- `xtext/nodemodel/impl/InternalNodeModelUtils.ts`: its constructor is #180's subject. Use #180 as the issue if it is
  `needs-evidence`.
- `tools/melk/**` has no Java: `needs-evidence` for what a generator test can reach.

## Write-set

`plans/per-file-coverage-gate/classification.md`, the journal.

## Read-set

[low-files.md](../low-files.md); D3 and D5; the port files and their Java; `plans/{alg-packing,alg-trees,alg-force-disco}/unreached.md`
(earlier proofs, by item: reuse them, and check that the item is still the same).

## Acceptance criteria

- Given low-files.md, then every file outside `alg/layered` has exactly one row.
- Given an `unreachable` row, then its note cites `<Java file>.java:<line>` for each item it counts as unreachable, and that
  line at the pin says so.
- Given a file where one item can be reached and the file is below 90 without it, then the reason is `needs-evidence`.

## Observability

N/A.

## Rollback

Reversible: a document.

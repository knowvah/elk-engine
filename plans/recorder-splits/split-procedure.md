<!-- SPDX-License-Identifier: EPL-2.0 -->

# The split procedure (every split task, T2-T15)

Paths are relative to `packages/elk-engine/`. `<P>` is the recorder (`LayeredLabelsVectors`), `<s>` its script stem
(`layered-labels`). A task file adds only what differs for its recorder.

## Write-set (each task)

- `tools/vectors/<P>.java` (the entry), `tools/vectors/<P>/<P><Section>.java` (new; `// SPDX-License-Identifier:
  EPL-2.0` first; default package)
- the launch sites its task file names (D4)
- `plans/recorder-splits/decision-journal.md` (orchestrator only; a subagent returns rows)

## Read-set

- `tools/vectors/<P>.java` (all), `tools/vectors/<s>-vectors.sh`, `tools/vectors/java-program.sh` (header, 1-30)
- the model: `tools/vectors/LayeredLoopsVectors.java` header (the multi-file paragraph) and one helper's first 40 lines
- `.agent-notes/vector-recorder-debts.md` (method, traps), [decisions.md](decisions.md) D2-D4, AD-13 (CLAUDE.md)

## Steps

1. **Control.** Confirm T1's control row for `<P>` says equal (D3). No row, or different: do not cut (stop 2/3).
2. **Observable names.** `grep -rhoE '<P>\$[A-Za-z0-9]*' test/golden/refs/java/ test/corpus/.*-sweep/results.jsonl
   "$TMPDIR/pm143/before/"`; grep the source for `getClass()`, `getName()`, `getSimpleName()`, `getClassName()`,
   `startsWith("<P>`. Journal the list. Each class on it, and each exception class, stays nested in the entry.
3. **Cut** with the T2 tool (`$TMPDIR/pm143/tool/`), D2: verbatim line ranges at section boundaries, the superclass
   chain in file order, `<P><Section>` names, the entry keeping header, `main`, `elkCommit()`, the SHA table and the
   nested classes of step 2. Then compile, insert at each `javac` error position only the D2 strings, repeat.
4. **Compile check.** `javac -encoding UTF-8 -proc:none -implicit:class -d "$TMPDIR/pm143/<P>-classes"` with the
   script's classpath and `JAVA_TOOL_OPTIONS`: exit 0; journal any warning. Every class file name starts with `<P>`.
5. **Move check.** The T2 checker: reassembled bodies against `git show <base>:packages/elk-engine/tools/vectors/<P>.java`;
   only insertions, each one of the D2 strings. Journal counts by kind (qualifier, later-helper, `()`, imports).
6. **Launch sites** (D4), from the task file. `bash -n` each edited script; `shellcheck` if installed.
7. **Ref check.** Load below 12, then `ELK_VECTORS_CACHE=off nice -n 10 tools/vectors/<s>-vectors.sh
   "$TMPDIR/pm143/<P>-out"`; `cmp` every file it writes with `test/golden/refs/java/`. Any difference: stop 3.
8. **Header.** "single-file source program" becomes "multi-file program built by `java-program.sh`; helpers in
   `<P>/`", with the chain and the name rule, as `LayeredLoopsVectors.java` says it.
9. **Hand-back / commit.** Subagent: return the journal rows (steps 2, 4, 5, 7, any departure) and the list of files
   changed; do not commit. Orchestrator: audit (re-run step 5 and `git status --porcelain`), then
   `git add` the task's paths only and `git -c commit.gpgsign=false commit -F <file>` with subject
   `refactor(vectors): split <P> into helper sources` (or `chore(vectors): …`; ≤ 72 chars, lowercase).
10. **Sweep** (orchestrator, recorders with a sweep): run the sweep without `--force` (its stamp moved), `cmp`
    `results.jsonl` with `$TMPDIR/pm143/before/<sweep>.jsonl`, and `--dump` the T1 cases, comparing with the
    before-side files. Journal sha256 and line counts.

## Acceptance criteria (each split)

- Given the split sources, when `<s>-vectors.sh` runs cold, then every ref it writes is `cmp`-identical to
  `test/golden/refs/java/`.
- Given the move checker, then the only differences from the base entry are insertions of D2 strings.
- Given `javac` output, then every class file name starts with `<P>`, and the classes of step 2 are `<P>$…`.
- Given the recorder's sweep (if any), then `results.jsonl` and the `--dump` files equal their before-sides.
- Given `npx vitest run test/vectors test/architecture test/docs`, then all pass with no expectation edited.

## Observability

N/A: tooling only, no new observable operation.

## Rollback

Reversible: revert the task's commit. With the helper directory gone, `jp_run` takes the single-file path again.

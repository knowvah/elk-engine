<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the TypeScript citation fitness test

**Context.** [D2](../decisions.md#d2), [D3](../decisions.md#d3). The sibling `test/architecture/tool-java-citations.fitness.test.ts`
(#207) is the model: generic form first, name lookup after, self-checks on fixtures with made-up names.

**Read.** `test/architecture/tool-java-citations.fitness.test.ts` (whole file, 180 lines);
`test/architecture/math-call-sites.fitness.test.ts` (`TABLE_ANCHOR`, `readTable`: the section boundary rule);
`test/helpers/layered-compound-replay-sites.test.ts:30-100` (the stack-frame fixtures); `tools/repo-root.ts`.

**Write.** `test/helpers/repo-text-files.ts` (Create), `test/architecture/tool-java-citations.fitness.test.ts` (Modify:
import only), `test/architecture/repo-ts-citations.fitness.test.ts` (Create).

## Steps

1. Move `collect` (with `SKIP_DIR_NAMES` and the refs-directory skip) to `test/helpers/repo-text-files.ts` as an export,
   SPDX header and a one-line doc. The sibling imports it; its `REFS_DIR`/`GOLDEN_DIR` constants stay if its
   self-checks use them. Run the sibling: same tests, all green.
2. Write the new test, red first on fixtures, then on the tree:
   - `LINE_CITATION`: `([\w$.-]+\.(?:ts|mjs))`?(?::\d+|#L\d+)`, global; the name is group 1 (path prefixes drop at `/`).
   - Name set: basenames of `.ts`/`.mjs` files under `PACKAGE_ROOT`'s `src/`, `test/`, `tools/`, and `REPO_ROOT`'s
     `docs-site/` and `scripts/`, through `collect`.
   - Scan `SCAN_DIRS` as the sibling. Before matching `docs/conformance.md`, blank the lines from the heading carrying
     `{#math-call-sites}` to the next heading. Skip the files of an exported `FIXTURE_FILES` list:
     `test/helpers/layered-compound-replay-sites.test.ts` with its reason.
   - Self-checks (fixtures with names no repository file has, e.g. `Probe.ts`, `Probe.mjs`): finds a line, a range, a
     comma list, a `#L` anchor, a path prefix, a closing backtick and two hits on one line; accepts a name without a
     line, a Java file and a longer name; ignores the blanked section in a small markdown fixture; each `FIXTURE_FILES`
     entry and the Math section still hold at least one hit of a repository name (a dead exemption fails); the name
     set contains `ElkLayered.ts` and `i18n-hash.mjs` (it reaches `src/` and `scripts/`).
   - The tree check: `expect(hits, CONVENTION).toEqual([])`, `CONVENTION` naming `docs/translation-rules.md`
     "Conventions".
   - Header comment: what is scanned, what is exempt and why, what it cannot see (bare `:<n>`, other forms), the
     third-party-basename caveat of D2.
3. Run it: every self-check green; the tree check red. Save its failure list to `$TMPDIR/ts-citations-t1.txt` and
   journal the count. It must match T3+T4+T5's tables (sources may have moved: a new hit joins the task of its file,
   push-forward).

## Acceptance

- Given the sibling after the move, when it runs, then it passes the same tests with no assertion changed (stop 4).
- Given `a.md` with `Probe.ts:12` and a name set holding `Probe.ts`, when `lineCitations` runs, then it returns
  `a.md:1  Probe.ts:12`; given `Other.java:3` or `Probe.ts` without a line, then nothing.
- Given the Math section of a fixture markdown holds `Probe.ts:9`, when the scan blanks it, then it reports nothing.
- Given today's tree, when the tree check runs, then it lists exactly the planned sites (red until batch 2).

**Quality bar.** `npx tsc --noEmit`; the new file under 500 lines; no `any`. **Observability:** N/A, no new observable
operations. **Rollback:** Reversible (test files only).

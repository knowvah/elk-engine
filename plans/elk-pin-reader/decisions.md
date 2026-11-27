<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: elk-pin-reader (issue #132)

Pre-made at planning (unattended run, 2026-11-27). Each is binding for the executor; a contradiction is stop 3. The
rulings in force were checked: R1 does not apply (no count changes, the suite must stay equal); R2 does not apply (no
ELK defect).

## Auto-confirmed (unattended)

### D1. One leaf module, `tools/elk-pin.ts`, with the path and the reader {#d1}

**Decision.** Create `tools/elk-pin.ts` (SPDX header, `@see`-free: it ports nothing) exporting exactly two symbols:

```ts
/** The pin file (AD-2), relative to the repository root. */
export const PINNED_COMMIT_RELATIVE = 'tools/oracle/ELK_COMMIT';

/** The pinned ELK commit (AD-2): the trimmed content of `PINNED_COMMIT_RELATIVE` under `repoRoot`. */
export function readPinnedCommit(repoRoot: string): string {
  return readFileSync(join(repoRoot, PINNED_COMMIT_RELATIVE), 'utf8').trim();
}
```

It imports only `node:fs` and `node:path`. The names are those of the newer reader (`tools/bundle-deps.ts`, #89), so
its callers keep their call sites. `repoRoot` is **required**: every caller names its root (`REPO_ROOT` of
`bundle-deps.ts`, `repoRoot()` of `test/corpus/corpus.ts`, a golden test's `ROOT`, a temp fixture root). The three
callers that relied on the old default (`bundle-deps.ts` main, `module-boundaries.fitness.test.ts:349`,
`test/melk/sync-sources.test.ts:15`) pass `REPO_ROOT`, which they already have or can import from `bundle-deps.ts`.

**Rejected.** (a) `tools/pin.ts` (the issue's example): equivalent; `elk-pin` matches the fitness test
`test/architecture/elk-pin.fitness.test.ts` and #96's vocabulary. (b) `test/helpers/`: five tools read the pin, and
tools do not import test helpers for a repository fact. (c) Keep the reader in `bundle-deps.ts` or `census.ts` and
import it from there: #89 rejected tying the fitness tool to the corpus module, and the reverse ties five corpus tools
to the fitness tool. (d) `tools/oracle/pin.ts`: `tools/oracle` holds the oracle build's shell and Java, no TypeScript.
(e) A default root computed inside the module from `import.meta.url`: a second copy of `bundle-deps.ts`'s
`REPO_ROOT` computation, for three callers that have a root at hand.

**Evidence.** Planning grep at `a79afc5e` (README, "Mission start" step 5) and [sites.md](sites.md).

### D2. Scope: every TypeScript site that builds the pin path or reads the pin {#d2}

**Decision.** Groups A, B and C of [sites.md](sites.md): the six tools, the importers of `readPinnedCommit`, the tests
that read the real pin, and the tests that write a fixture pin into a temp root (they must write where the reader
reads, so they use the constant). That is more than #132's 13 files: `tools/corpus/{sweep,parity-report,
ts-layout-pipeline}.ts`, `test/corpus/dot-export-sweep.test.ts`, `test/architecture/elk-pin.fitness.test.ts`,
`test/architecture/bundle-deps.test.ts` and the two ts-layout fixture tests are the same construct (queue rule "fix the
class, not the site").

Group D stays literal, each journaled `kept`: `test/architecture/spdx-header.fitness.test.ts:79` (a sample path for the
SPDX classifier, which must not depend on the pin module), the prose string of `test/docs/elk-upgrade-runbook.test.ts:114`,
the synthetic-sha constants named `ELK_COMMIT` in the two parity-report tests, and every `it`/`describe` title and
comment that names `tools/oracle/ELK_COMMIT`. Shell, Java and Markdown readers are out of scope (#132 is about
TypeScript; #96 settled the Java recorders).

**Done when** `grep -rnE "ELK_COMMIT['\"]" tools test --include=*.ts` prints exactly two lines:
`tools/elk-pin.ts` (the constant) and `test/architecture/spdx-header.fitness.test.ts:79` (D kept), and
`grep -rnE "ELK_COMMIT_RELATIVE|readElkCommit" tools test --include=*.ts` prints nothing.

### D3. Behaviour and suite unchanged {#d3}

**Decision.** Every replaced read was `readFileSync(<root>/tools/oracle/ELK_COMMIT, 'utf8').trim()`; the module does
exactly that, so each site compares or writes the same value. No `it`/`describe` title, assertion, expected value,
string written to a ref, or test case changes (AD-13). The `readPinnedCommit` case stays in
`test/architecture/bundle-deps.test.ts` with only its import changed, so no case moves between files. Test-file and
test counts, skips and coverage numbers must equal the baseline exactly (coverage includes only `src/**` and
`tools/melk/**`, which the mission does not touch); any difference is a finding to diagnose, never to accept.

**Rejected.** Moving the `readPinnedCommit` case into a new `test/tools/elk-pin.test.ts`: changes the file count for
no behavioural gain.

### D4. Removed exports and line references {#d4}

`ELK_COMMIT_RELATIVE` (`tools/corpus/census.ts:48`) and `PINNED_COMMIT_RELATIVE` and `readPinnedCommit`
(`tools/bundle-deps.ts:24,139-142`) leave their modules; `readElkCommit` (`tools/corpus/ts-layout-compare.ts:156-159`)
is deleted. They are internal tooling (`src/index.ts` exports none; `package.json` `files` ships no `tools/`). Unused
`readFileSync`/`join`/`path` imports left behind are removed. `docs/architecture/deferred-bundles-adr.md:108` cites
`tools/bundle-deps.ts:30-49` for `IN_SCOPE_SUFFIXES`: after T1, if those lines moved, update that one reference
(journaled); otherwise leave the file alone.

### D5. No `.claude/settings.autonomous.json`

The queue driver (`.claude/mission-driver.sh`) runs the executor with its own permissions, as for every earlier queue
mission; no settings file is generated.

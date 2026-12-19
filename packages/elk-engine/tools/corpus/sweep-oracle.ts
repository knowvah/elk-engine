// SPDX-License-Identifier: EPL-2.0
// The oracle identity of a corpus sweep (#139). The sweep cache is keyed on the ELK and models commits only, so a sweep
// made before a behavioural oracle patch (0004) still looked current. `sweep.ts` records the identity below in
// `summary.json`, and the readers (`parity-report.ts`, `ts-layout-compare.ts`) refuse a sweep from another oracle.
// `ts-layout-compare.ts` copies the identity it checked into its own `--out` summary, and `parity-report-ts.ts` refuses
// a TS summary whose identity is not the sweep's (#208), with the same comparison.
// The checks are pure: they read through an injected `ReadText`, and the callers pass `readUtf8`.
import { readFileSync } from 'node:fs';

/** The oracle's build record, written by `tools/oracle/build.sh` in `$ELK_ORACLE_DIR`. */
export const ORACLE_BUILD_FILE = 'oracle-build.json';

/** A sweep's summary, beside `results.jsonl` in the sweep directory; it records the oracle identity. */
export const SWEEP_SUMMARY_FILE = 'summary.json';

/** The remedy for a sweep that is missing, unreadable or from another oracle (paths relative to the package). */
const SWEEP_REMEDY = 'rerun tools/oracle/sweep.sh';

/** The remedy for an oracle build record that is missing, unreadable or not at the pin. */
const BUILD_REMEDY = 'run tools/oracle/build.sh';

/** What an oracle was built from: the ELK commit and the patch series, in application order. */
export interface OracleIdentity {
  readonly commit: string;
  readonly patches: readonly string[];
}

/** The fields `sweep.ts` writes to `summary.json`; the readers check `oracle` (#139). */
export interface SweepSummaryFields {
  readonly elkCommit: string;
  readonly modelsCommit: string;
  readonly cases: number;
  readonly wallMs: number;
  readonly parseErrors: readonly string[];
  readonly oracle: OracleIdentity;
}

/** The two texts the readers' check has read, returned so a caller parses each file once read. */
export interface CheckedSweep {
  readonly summaryText: string;
  readonly oracleBuildText: string;
}

/** Reads a file's text. Injected so the checks below run in tests without an oracle on disk. */
export type ReadText = (file: string) => string;

/** The callers' `ReadText`: the file as UTF-8. */
export const readUtf8: ReadText = (file) => readFileSync(file, 'utf8');

export function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

export function isStringArray(value: unknown): value is string[] {
  return Array.isArray(value) && value.every((p) => typeof p === 'string');
}

function readRequired(read: ReadText, file: string, remedy: string): string {
  try {
    return read(file);
  } catch (cause) {
    throw new Error(`cannot read ${file}; ${remedy}`, { cause });
  }
}

function parseJson(text: string, name: string, remedy: string): unknown {
  try {
    return JSON.parse(text) as unknown;
  } catch (cause) {
    throw new Error(`${name} is not valid JSON; ${remedy}`, { cause });
  }
}

/** Runs `check` and appends `where` (the files it compared) to any refusal, keeping the original as `cause`. */
export function located<T>(where: string, check: () => T): T {
  try {
    return check();
  } catch (cause) {
    throw new Error(`${cause instanceof Error ? cause.message : String(cause)} (${where})`, { cause });
  }
}

/** The identity of an `oracle-build.json` text; its other fields (`jdk`, `builtAt`, `jars`) are dropped. */
export function oracleIdentityOf(oracleBuildText: string): OracleIdentity {
  const value = parseJson(oracleBuildText, ORACLE_BUILD_FILE, BUILD_REMEDY);
  const commit = isRecord(value) ? value['commit'] : undefined;
  if (typeof commit !== 'string') throw new Error(`${ORACLE_BUILD_FILE} has no string "commit" field`);
  const patches = isRecord(value) ? value['patches'] : undefined;
  if (!isStringArray(patches)) throw new Error(`${ORACLE_BUILD_FILE} has no string[] "patches" field`);
  return { commit, patches };
}

/** The identity a summary's `oracle` value holds, without any other field; undefined when the value is malformed. */
export function identityOfValue(oracle: unknown): OracleIdentity | undefined {
  if (!isRecord(oracle)) return undefined;
  const { commit, patches } = oracle;
  return typeof commit === 'string' && isStringArray(patches) ? { commit, patches } : undefined;
}

function recordedOracle(summaryText: string): OracleIdentity | undefined {
  const value = parseJson(summaryText, SWEEP_SUMMARY_FILE, SWEEP_REMEDY);
  return isRecord(value) ? identityOfValue(value['oracle']) : undefined;
}

// Code review: oracle identity is commit + patch file names only, so editing a patch in place (same name) or
// build.sh --record-only after changing the series without a rebuild is not detected as a stale sweep. Revisit if
// patches are ever amended in place rather than added as new numbered files.
/** Whether both name the same commit and the same patches in the same order. */
export function sameIdentity(a: OracleIdentity, b: OracleIdentity): boolean {
  return (
    a.commit === b.commit && a.patches.length === b.patches.length && a.patches.every((p, i) => p === b.patches[i])
  );
}

/** `<commit> + [<patch>, …]`, as the refusals name an oracle. */
export function describeIdentity(identity: OracleIdentity): string {
  return `${identity.commit} + [${identity.patches.join(', ')}]`;
}

/** Throws unless the sweep's `summary.json` records exactly the live oracle's commit and ordered patch list. */
export function assertSweepOracle(summaryText: string, live: OracleIdentity): void {
  const sweep = recordedOracle(summaryText);
  if (sweep === undefined) {
    throw new Error(`${SWEEP_SUMMARY_FILE} records no oracle (a sweep from before #139); ${SWEEP_REMEDY}`);
  }
  if (!sameIdentity(sweep, live)) {
    throw new Error(
      `${SWEEP_SUMMARY_FILE}: the sweep's oracle is ${describeIdentity(sweep)} but ${ORACLE_BUILD_FILE} has ` +
        `${describeIdentity(live)}; ${SWEEP_REMEDY}`,
    );
  }
}

/** Throws unless the oracle was built at the repository's pinned ELK commit (the sweep writer's check, #139). */
export function assertOracleAtPin(identity: OracleIdentity, elkCommit: string): void {
  if (identity.commit !== elkCommit) {
    throw new Error(
      `${ORACLE_BUILD_FILE} names commit ${identity.commit} but the pin is ${elkCommit}; ${BUILD_REMEDY}`,
    );
  }
}

/** The writer's step (#139), run before any case: the live oracle's identity, refused unless built at the pin. */
export function readOracleAtPin(read: ReadText, oracleBuildFile: string, elkCommit: string): OracleIdentity {
  const text = readRequired(read, oracleBuildFile, BUILD_REMEDY);
  return located(oracleBuildFile, () => {
    const identity = oracleIdentityOf(text);
    assertOracleAtPin(identity, elkCommit);
    return identity;
  });
}

/** The readers' step (#139): reads both files and refuses a sweep from another oracle, naming the files compared. */
export function readCheckedSweep(read: ReadText, summaryFile: string, oracleBuildFile: string): CheckedSweep {
  const oracleBuildText = readRequired(read, oracleBuildFile, BUILD_REMEDY);
  const summaryText = readRequired(read, summaryFile, SWEEP_REMEDY);
  located(`checked ${summaryFile} against ${oracleBuildFile}`, () =>
    assertSweepOracle(summaryText, oracleIdentityOf(oracleBuildText)),
  );
  return { summaryText, oracleBuildText };
}

/** `readCheckedSweep` for a reader that needs the identity both files name, not their texts (#208). */
export function readCheckedOracle(read: ReadText, summaryFile: string, oracleBuildFile: string): OracleIdentity {
  return oracleIdentityOf(readCheckedSweep(read, summaryFile, oracleBuildFile).oracleBuildText);
}

/** The text of a sweep's `summary.json`, as `sweep.ts` writes it. */
export function renderSweepSummary(fields: SweepSummaryFields): string {
  return `${JSON.stringify(fields, null, 2)}\n`;
}

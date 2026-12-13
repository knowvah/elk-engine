// SPDX-License-Identifier: EPL-2.0
// Measures, per row of an arm table, that the row's replay takes the TypeScript arms the table names (file, line and arm `if[k]` /
// `binary-expr[k]` / `cond-expr[k]` / `fn` as the v8 coverage JSON keys them). Two tables use it:
// - test/helpers/layered-compound-site-arms.json (the default): the `sites` rows of test/golden/refs/java/layered-compound.json (mission
//   7h, T14), with the arms plans/layered-compound/unreached.md names for each scenario;
// - test/helpers/layered-order-search-arms.json: the arm search rows of test/golden/refs/java/layered-order.json (issue #59).
// One vitest run per row (the row replayed alone by the table's replay suite, v8 coverage, JSON reporter, no thresholds), then the arm
// counts are read from coverage-final.json.
// Usage: node tools/vectors/compound-site-arms.mjs [--table <file>] [--test <file>] [--title <suffix>] [row id ...]
// (default: every row of the table). Exit 1 when a named arm is not taken (the document or the scenario is wrong: never weaken the table)
// or a row could not be measured (its replay failed, or not exactly one test matched; the vitest output follows). Exit 2 on a usage error:
// an unknown flag, a flag without a value, a row id the table does not hold, or a table that cannot be read or is empty.
// The flags point the same measurement at another arm table and replay suite (paths relative to packages/elk-engine, or absolute):
//   --table <file>    the arm table (default test/helpers/layered-compound-site-arms.json)
//   --test <file>     the replay suite that has one test per row (default src/alg/layered/LayeredCompoundSites.test.ts)
//   --title <suffix>  what follows the row id in the test title, as a regular expression (default `$`: the title is the id)
// The order rows, whose titles are `<id>: replays the recorded result`:
//   node tools/vectors/compound-site-arms.mjs --table test/helpers/layered-order-search-arms.json \
//     --test src/alg/layered/LayeredOrderVectors.test.ts --title ': replays the recorded result$'
import { spawnSync } from 'node:child_process';
import { existsSync, mkdtempSync, readFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const FLAG_DEFAULTS = {
  '--table': 'test/helpers/layered-compound-site-arms.json',
  '--test': 'src/alg/layered/LayeredCompoundSites.test.ts',
  '--title': '$',
};
const ARM = /^(.*)\[(\d+)\]$/;
const EXIT_USAGE = 2;
const USAGE =
  'usage: node tools/vectors/compound-site-arms.mjs [--table <file>] [--test <file>] [--title <suffix>] [row id ...]';
const REGEX_METACHARACTERS = /[.*+?^${}()|[\]\\]/g;
/** One row takes seconds; a run that reaches this limit hangs. */
const ROW_TIMEOUT_MS = 300_000;
const MAX_OUTPUT_BYTES = 64 * 1024 * 1024;
/** How much of a failed run's output is printed. */
const OUTPUT_TAIL_LINES = 30;

function usageError(message) {
  console.error(`error: ${message}\n${USAGE}`);
  process.exit(EXIT_USAGE);
}

/** The flags (each takes one value) and the row ids of the command line. No row id and no flag value starts with `-`. */
function parseArguments(argv) {
  const flags = { ...FLAG_DEFAULTS };
  const rowIds = [];
  for (let i = 0; i < argv.length; i++) {
    if (!argv[i].startsWith('-')) {
      rowIds.push(argv[i]);
    } else if (!Object.hasOwn(FLAG_DEFAULTS, argv[i])) {
      usageError(`unknown flag ${argv[i]}`);
    } else if (i + 1 < argv.length && !argv[i + 1].startsWith('-')) {
      flags[argv[i]] = argv[++i];
    } else {
      usageError(`${argv[i]} needs a value`);
    }
  }
  return { flags, rowIds };
}

function readTable(file) {
  try {
    return JSON.parse(readFileSync(path.resolve(root, file), 'utf8'));
  } catch (error) {
    return usageError(`cannot read the arm table ${file}: ${error.message}`);
  }
}

/** The ids to measure: those asked for, which the table must hold, or else every row of it. */
function selectRows(rowIds) {
  const unknown = rowIds.filter((id) => !Object.hasOwn(table, id));
  if (unknown.length > 0) usageError(`${flags['--table']} names no arms for ${unknown.join(', ')}`);
  const ids = rowIds.length > 0 ? rowIds : Object.keys(table);
  if (ids.length === 0) usageError(`${flags['--table']} holds no row`);
  return ids;
}

function checkFlagValues() {
  if (!existsSync(path.resolve(root, flags['--test']))) usageError(`no replay suite ${flags['--test']}`);
  try {
    new RegExp(flags['--title']);
  } catch (error) {
    usageError(`--title is not a regular expression: ${error.message}`);
  }
}

const { flags, rowIds } = parseArguments(process.argv.slice(2));
checkFlagValues();
const table = readTable(flags['--table']);
const ids = selectRows(rowIds);
/** The `-t` pattern of one row: its id taken literally, then the title suffix. */
const titlePattern = (id) => `${id.replace(REGEX_METACHARACTERS, '\\$&')}${flags['--title']}`;

/** Count of one arm of `file` at `line` in a coverage-final entry: the largest count over the branches of that kind at that line. */
function armCount(entry, spec) {
  if (spec.arm === 'fn') {
    return Math.max(
      -1,
      ...Object.entries(entry.fnMap)
        .filter(([, f]) => f.decl.start.line === spec.line)
        .map(([id]) => entry.f[id]),
    );
  }
  const [, type, index] = ARM.exec(spec.arm);
  const counts = Object.entries(entry.branchMap)
    .filter(([, b]) => b.loc.start.line === spec.line && b.type === type)
    .map(([id]) => entry.b[id][Number(index)] ?? -1);
  return Math.max(-1, ...counts);
}

/** Replays one row alone under v8 coverage; the coverage report and the test results go to `dir`. */
function replay(id, dir, results) {
  const include = [...new Set(table[id].map((spec) => `--coverage.include=${spec.file}`))];
  return spawnSync(
    'npx',
    [
      'vitest',
      'run',
      flags['--test'],
      '-t',
      titlePattern(id),
      '--reporter=default',
      '--reporter=json',
      `--outputFile.json=${results}`,
      '--coverage',
      ...include,
      '--coverage.reporter=json',
      `--coverage.reportsDirectory=${dir}`,
      '--coverage.thresholds.statements=0',
      '--coverage.thresholds.branches=0',
      '--coverage.thresholds.functions=0',
      '--coverage.thresholds.lines=0',
    ],
    { cwd: root, encoding: 'utf8', timeout: ROW_TIMEOUT_MS, maxBuffer: MAX_OUTPUT_BYTES },
  );
}

/** Why a run measures nothing, or null: a count says something about the row only when its one replay test ran and passed. */
function replayProblem(id, run, results, report) {
  if (run.error !== undefined) return `vitest did not finish: ${run.error.message}`;
  const passed = existsSync(results) ? JSON.parse(readFileSync(results, 'utf8')).numPassedTests : 0;
  if (run.status !== 0) return `vitest exited ${run.status ?? run.signal}`;
  if (passed !== 1) return `${passed} tests of ${flags['--test']} match /${titlePattern(id)}/, expected 1`;
  return existsSync(report) ? null : 'vitest wrote no coverage report';
}

const outputTail = (run) =>
  `${run.stdout ?? ''}${run.stderr ?? ''}`.trimEnd().split('\n').slice(-OUTPUT_TAIL_LINES).join('\n');

/** The arms of one row with their counts, or the problem that kept the row from being measured. */
function measure(id) {
  const dir = mkdtempSync(path.join(tmpdir(), 'site-arms-'));
  try {
    const results = path.join(dir, 'results.json');
    const coverageDir = path.join(dir, 'coverage');
    const report = path.join(coverageDir, 'coverage-final.json');
    const run = replay(id, coverageDir, results);
    const problem = replayProblem(id, run, results, report);
    if (problem !== null) return { problem: `${problem}\n${outputTail(run)}`, arms: [] };
    const coverage = JSON.parse(readFileSync(report, 'utf8'));
    const arms = table[id].map((spec) => {
      const entry = coverage[path.resolve(root, spec.file)];
      return { ...spec, count: entry === undefined ? -1 : armCount(entry, spec) };
    });
    return { problem: null, arms };
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
}

let missed = 0;
let unmeasured = 0;
for (const id of ids) {
  const { problem, arms } = measure(id);
  if (problem !== null) {
    unmeasured += 1;
    console.log(`${id} | NOT MEASURED: ${problem}`);
  }
  for (const r of arms) {
    const state = r.count > 0 ? 'taken' : r.count === 0 ? 'NOT TAKEN' : 'NOT FOUND';
    missed += r.count > 0 ? 0 : 1;
    console.log(`${id} | ${path.basename(r.file)}:${r.line} ${r.arm} | ${state} (${r.count})`);
  }
}
if (unmeasured > 0) console.log(`${unmeasured} rows could not be measured`);
if (missed > 0) console.log(`${missed} named arms are not taken`);
const passed = unmeasured === 0 && missed === 0;
if (passed) console.log('every named arm is taken');
process.exit(passed ? 0 : 1);

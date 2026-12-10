// SPDX-License-Identifier: EPL-2.0
// Issue #183 (plans/vector-cache-key, D1-D3): drives the real vc_init and vc_run of tools/vectors/vector-cache.sh with
// a stub `java` first on PATH, in a scratch package root. The stub logs its argv and writes <outDir>/<Program>.json,
// so a run proves from the call log whether an entry was reused (`hit`) or recorded again. Each test builds its own
// root and oracle directory, so no cache entry leaks between tests.
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import {
  appendFileSync,
  chmodSync,
  existsSync,
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  realpathSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { afterAll, describe, expect, it } from 'vitest';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';

const VECTORS_DIR = path.resolve(PACKAGE_ROOT, 'tools/vectors');
const CACHE_LAYER = path.join(VECTORS_DIR, 'vector-cache.sh');
const SEPARATOR = '\t';
const CLASSPATH = '/oracle/core.jar:/p2/b.jar';
const PIN = '8bca22f4afa3371562d2f702d59929818f7f7b71';
const MARKER = '// vector-cache inputs:';
const EXIT_OK = 0;
const EXIT_REFUSED = 1;
/** The stub recorder's status when STUB_FAIL is set. */
const EXIT_RECORDER_FAILED = 3;
const JAVA_VERSION = 'openjdk version "0"';
const RECORDED_OUTPUT = '{"recorded":true}\n';

/** An oracle-build.json in the exact form tools/oracle/build.sh writes (`write_manifest`). */
interface Build {
  readonly commit: string;
  readonly patches: readonly string[];
  readonly builtAt: string;
  readonly jars: Readonly<Record<string, string>>;
}

const BUILD: Build = {
  commit: PIN,
  patches: ['0001-a.patch', '0002-b.patch'],
  builtAt: '2026-11-25T00:05:58Z',
  jars: { 'org.eclipse.elk.core': '/oracle/core.jar' },
};

function buildJson(build: Build): string {
  const patches = build.patches.map((p) => `"${p}"`).join(',');
  const jars = Object.entries(build.jars)
    .map(([k, v]) => `"${k}":"${v}"`)
    .join(',');
  return (
    `{"commit":"${build.commit}","patches":[${patches}],"jdk":"openjdk version \\"21.0.1\\" 2023-10-17 LTS",` +
    `"builtAt":"${build.builtAt}","jars":{${jars}}}\n`
  );
}

// macOS reports its temp dir through the /var symlink; keep every path canonical.
const base = realpathSync(mkdtempSync(path.join(tmpdir(), 'vector-cache-')));
afterAll(() => rmSync(base, { recursive: true, force: true }));

const bin = path.join(base, 'bin');
mkdirSync(bin);
// java: `-version` prints a version to stderr (vc_init); any other call is a recorder launch, which fails with
// EXIT_RECORDER_FAILED and writes nothing when STUB_FAIL is set. Every call is logged.
const STUB = [
  '#!/usr/bin/env bash',
  `{ printf '%s' java; printf '\\t%s' "$@"; printf '\\n'; } >>"$STUB_LOG"`,
  `if [ "$1" = -version ]; then echo '${JAVA_VERSION}' >&2; exit 0; fi`,
  `if [ -n "\${STUB_FAIL:-}" ]; then exit ${EXIT_RECORDER_FAILED}; fi`,
  'while [ "$#" -gt 1 ]; do',
  "  case \"$1\" in *.java) printf '%s' '" + RECORDED_OUTPUT.trimEnd() + '\' >"$2/$(basename "$1" .java).json" ;; esac',
  '  shift',
  'done',
];
writeFileSync(path.join(bin, 'java'), `${STUB.join('\n')}\n`);
chmodSync(path.join(bin, 'java'), 0o755);

// A driver file with the cache layer's path as `$1`, not `bash -c`, so CodeQL does not read the paths as a command.
const DRIVER = [
  'CACHE_LAYER="$1"; shift',
  'ROOT="$1"; VECTORS_DIR="$2"; ELK_ORACLE_DIR="$3"; shift 3',
  'die() { echo "error: $1" >&2; exit 1; }',
  '. "$CACHE_LAYER"',
  'run_one() { vc_init test || return; vc_run "$@"; }',
  '"$@"',
].join('\n');
const driver = path.join(base, 'driver.sh');
writeFileSync(driver, `${DRIVER}\n`);

interface Run {
  readonly status: number | null;
  readonly stdout: string;
  readonly stderr: string;
  /** One entry per stub call: `java`, then its arguments. */
  readonly calls: readonly (readonly string[])[];
}

/** One scratch package root with two marked programs, their data and an oracle directory with a fresh cache. */
class Scratch {
  readonly dir = realpathSync(mkdtempSync(path.join(base, 'case-')));
  readonly root = path.join(this.dir, 'repo');
  readonly vectors = path.join(this.root, 'tools', 'vectors');
  readonly oracle = path.join(this.dir, 'oracle');
  readonly out = path.join(this.dir, 'out');
  readonly log = path.join(this.dir, 'argv.log');
  readonly script = path.join(this.vectors, 'ab-vectors.sh');

  constructor() {
    mkdirSync(path.join(this.vectors, 'a-scenarios', 'deep'), { recursive: true });
    mkdirSync(path.join(this.root, 'tools', 'oracle'), { recursive: true });
    mkdirSync(path.join(this.root, 'test', 'data'), { recursive: true });
    mkdirSync(this.oracle);
    mkdirSync(this.out);
    writeFileSync(path.join(this.root, 'tools', 'oracle', 'ELK_COMMIT'), `${PIN}\n`);
    writeFileSync(this.script, '#!/usr/bin/env bash\n');
    this.program(
      'AVectors',
      `${MARKER} tools/vectors/a-cases.txt tools/vectors/a-scenarios\n${MARKER} test/data/a.json`,
    );
    this.program('BVectors', `${MARKER} none`);
    this.write('tools/vectors/a-cases.txt', 'case 1\n');
    this.write('tools/vectors/a-scenarios/one.elkt', 'node n1\n');
    this.write('tools/vectors/a-scenarios/deep/two.elkt', 'node n2\n');
    this.write('test/data/a.json', '{}\n');
    this.write('tools/vectors/undeclared.txt', 'nobody reads this\n');
    this.oracleBuild(BUILD);
  }

  /** Writes tools/vectors/<name>.java with `header` as its first lines. */
  program(name: string, header: string): string {
    const file = path.join(this.vectors, `${name}.java`);
    writeFileSync(file, `${header}\npublic class ${name} {}\n`);
    return file;
  }

  write(rel: string, text: string): void {
    writeFileSync(path.join(this.root, rel), text);
  }

  append(rel: string, text: string): void {
    appendFileSync(path.join(this.root, rel), text);
  }

  oracleBuild(build: Build): void {
    writeFileSync(path.join(this.oracle, 'oracle-build.json'), buildJson(build));
  }

  /** Runs the cache layer's `words` (a function and its arguments) in a fresh bash, then reads and clears the log. */
  bash(words: readonly string[], env: Record<string, string> = {}): Run {
    rmSync(this.log, { force: true });
    // Code review: the spawned bash inherits process.env, so an exported ELK_VECTORS_CACHE changes what these tests
    // observe. Revisit if these tests fail only on a machine that sets ELK_VECTORS_CACHE.
    const run = spawnSync('bash', [driver, CACHE_LAYER, this.root, VECTORS_DIR, this.oracle, ...words], {
      encoding: 'utf8',
      env: { ...process.env, PATH: `${bin}:${process.env['PATH'] ?? ''}`, STUB_LOG: this.log, ...env },
    });
    const calls = existsSync(this.log)
      ? readFileSync(this.log, 'utf8')
          .split('\n')
          .filter((line) => line !== '')
          .map((line) => line.split(SEPARATOR))
      : [];
    return { status: run.status, stdout: run.stdout, stderr: run.stderr, calls };
  }

  /** vc_init, then vc_run (the driver's run_one) of tools/vectors/<name>.java into the scratch output directory. */
  run(name: string, env: Record<string, string> = {}): Run {
    rmSync(this.out, { recursive: true, force: true });
    mkdirSync(this.out);
    const program = path.join(this.vectors, `${name}.java`);
    return this.bash(['run_one', this.script, CLASSPATH, program, this.out], env);
  }
}

const VERSION_CALL = ['java', '-version'];

/** The launch vc_run_whole makes: the stage directory is a fresh mktemp name beside the entry. */
function expectLaunch(run: Run, s: Scratch, name: string): void {
  expect(run.calls).toHaveLength(2);
  expect(run.calls[0]).toEqual(VERSION_CALL);
  const launch = run.calls[1] ?? [];
  const program = path.join(s.vectors, `${name}.java`);
  expect(launch.slice(0, 5)).toEqual(['java', `-Delk.commit=${PIN}`, '-cp', CLASSPATH, program]);
  expect(path.basename(launch[5] ?? '')).toMatch(/^\.stage\./);
  expect(launch.slice(6)).toEqual([VECTORS_DIR]);
}

function expectRecorded(run: Run, s: Scratch, name: string): void {
  expect(run.stderr).toBe(`cache: ${name} recorded\n`);
  expect(run.status).toBe(EXIT_OK);
  expectLaunch(run, s, name);
  expect(readFileSync(path.join(s.out, `${name}.json`), 'utf8')).toBe(RECORDED_OUTPUT.trimEnd());
}

function expectHit(run: Run, s: Scratch, name: string): void {
  expect(run.stderr).toBe(`cache: ${name} hit\n`);
  expect(run.status).toBe(EXIT_OK);
  expect(run.calls).toEqual([VERSION_CALL]);
  expect(readFileSync(path.join(s.out, `${name}.json`), 'utf8')).toBe(RECORDED_OUTPUT.trimEnd());
}

/** A scratch root in which AVectors and BVectors are both recorded once. */
function warm(): Scratch {
  const s = new Scratch();
  expectRecorded(s.run('AVectors'), s, 'AVectors');
  expectRecorded(s.run('BVectors'), s, 'BVectors');
  expectHit(s.run('AVectors'), s, 'AVectors');
  return s;
}

describe('tools/vectors/vector-cache.sh: the salt leaves out builtAt only (D1)', () => {
  it('(a) keeps an entry warm when a re-record rewrites only builtAt', () => {
    const s = warm();
    s.oracleBuild({ ...BUILD, builtAt: '2026-12-10T12:00:00Z' });
    expectHit(s.run('AVectors'), s, 'AVectors');
  });

  it('(e) records again when the commit changes', () => {
    const s = warm();
    s.oracleBuild({ ...BUILD, commit: '0123456789abcdef0123456789abcdef01234567' });
    expectRecorded(s.run('AVectors'), s, 'AVectors');
  });

  it('(e) records again when the patch list changes', () => {
    const s = warm();
    s.oracleBuild({ ...BUILD, patches: [...BUILD.patches, '0003-c.patch'] });
    expectRecorded(s.run('AVectors'), s, 'AVectors');
  });

  it('(e) records again when the jars map changes', () => {
    const s = warm();
    s.oracleBuild({ ...BUILD, jars: { ...BUILD.jars, 'org.eclipse.elk.graph': '/oracle/graph.jar' } });
    expectRecorded(s.run('AVectors'), s, 'AVectors');
  });

  it('records again when builtAt is not in the form build.sh writes (the bytes stay in the salt)', () => {
    const s = new Scratch();
    const odd = buildJson(BUILD).replace('"builtAt":"2026-11-25T00:05:58Z",', '"builtAt": "2026-11-25",');
    writeFileSync(path.join(s.oracle, 'oracle-build.json'), odd);
    expectRecorded(s.run('AVectors'), s, 'AVectors');
    writeFileSync(path.join(s.oracle, 'oracle-build.json'), odd.replace('2026-11-25', '2026-12-10'));
    expectRecorded(s.run('AVectors'), s, 'AVectors');
  });
});

describe('tools/vectors/vector-cache.sh: each program is keyed on its own sources and declared inputs (D2)', () => {
  it('(b) records a program again when its own source changes', () => {
    const s = warm();
    s.append('tools/vectors/AVectors.java', '// a comment\n');
    expectRecorded(s.run('AVectors'), s, 'AVectors');
    expectHit(s.run('BVectors'), s, 'BVectors');
  });

  it('(c) keeps a program warm when another program changes', () => {
    const s = warm();
    s.append('tools/vectors/BVectors.java', '// a comment\n');
    expectHit(s.run('AVectors'), s, 'AVectors');
    expectRecorded(s.run('BVectors'), s, 'BVectors');
  });

  it('(d) records again when a declared file changes', () => {
    const s = warm();
    s.append('tools/vectors/a-cases.txt', 'case 2\n');
    expectRecorded(s.run('AVectors'), s, 'AVectors');
    expectHit(s.run('BVectors'), s, 'BVectors');
  });

  it('(d) records again when a file under a declared directory changes, at any depth', () => {
    const s = warm();
    s.append('tools/vectors/a-scenarios/deep/two.elkt', 'node n3\n');
    expectRecorded(s.run('AVectors'), s, 'AVectors');
  });

  it('(d) records again when a file is added under a declared directory', () => {
    const s = warm();
    s.write('tools/vectors/a-scenarios/three.elkt', 'node n3\n');
    expectRecorded(s.run('AVectors'), s, 'AVectors');
  });

  it('(d) records again when a file named on a second marker line changes', () => {
    const s = warm();
    s.write('test/data/a.json', '{"a":1}\n');
    expectRecorded(s.run('AVectors'), s, 'AVectors');
  });

  it('(d) keeps every program warm when an undeclared file under tools/vectors/ changes or is added', () => {
    const s = warm();
    s.append('tools/vectors/undeclared.txt', 'still nobody\n');
    s.write('tools/vectors/new-recorder.sh', '#!/usr/bin/env bash\n');
    expectHit(s.run('AVectors'), s, 'AVectors');
    expectHit(s.run('BVectors'), s, 'BVectors');
  });
});

describe('tools/vectors/vector-cache.sh: a whole program without a usable marker is refused (D2, fail closed)', () => {
  const cases: readonly (readonly [string, string, string])[] = [
    ['no marker', '// no marker here', `no "${MARKER}" line`],
    ['an empty marker', MARKER, `empty "${MARKER}" line`],
    ['a missing file', `${MARKER} tools/vectors/gone.txt`, 'declared input tools/vectors/gone.txt does not exist'],
    ['none with a path', `${MARKER} none tools/vectors/a-cases.txt`, '"none" beside other inputs'],
    ['an absolute path', `${MARKER} /etc/hosts`, 'declared input /etc/hosts is absolute'],
    ['a .. segment', `${MARKER} ../outside`, 'declared input ../outside has a .. segment'],
    ['a trailing slash', `${MARKER} tools/vectors/`, 'declared input tools/vectors/ ends in a slash'],
    ['a dot segment', `${MARKER} ./tools`, 'declared input ./tools is not normalized (write tools)'],
    [
      'a doubled slash',
      `${MARKER} tools//vectors`,
      'declared input tools//vectors is not normalized (write tools/vectors)',
    ],
    ['the package root', `${MARKER} .`, 'declared input . names the whole package'],
  ];

  for (const [what, header, reason] of cases) {
    it(`refuses ${what} before any recorder launch, cache on or off`, () => {
      const s = new Scratch();
      s.program('BadVectors', header);
      const modes: readonly (readonly [Record<string, string>, readonly (readonly string[])[]])[] = [
        [{}, [VERSION_CALL]],
        [{ ELK_VECTORS_CACHE: 'off' }, []],
      ];
      for (const [env, calls] of modes) {
        const run = s.run('BadVectors', env);
        expect(run.stderr).toBe(`error: vector-cache: BadVectors: ${reason}\n`);
        expect(run.status).toBe(EXIT_REFUSED);
        expect(run.calls).toEqual(calls);
      }
    });
  }

  it('reads the marker from column 0 of the entry source only', () => {
    const s = new Scratch();
    s.program('IndentedVectors', `  ${MARKER} none`);
    const run = s.run('IndentedVectors');
    const line = readFileSync(path.join(s.vectors, 'IndentedVectors.java'), 'utf8')
      .split('\n')
      .findIndex((l) => l.trimStart().startsWith(MARKER));
    expect(run.stderr).toBe(
      `error: vector-cache: IndentedVectors: no "${MARKER}" line in column 0 (line ${line + 1} is indented)\n`,
    );
    expect(run.status).toBe(EXIT_REFUSED);
  });

  it('runs a row program, which carries no marker, as before', () => {
    const s = new Scratch();
    s.program('ElkjWriteVectors', '// a row program');
    const run = s.run('ElkjWriteVectors');
    expect(run.stderr).toBe('cache: ElkjWriteVectors rows 0/0\n');
    expect(run.status).toBe(EXIT_OK);
    expect(run.calls).toHaveLength(2);
    expect(run.calls[1]?.slice(0, 7)).toEqual([
      'java',
      `-Delk.commit=${PIN}`,
      '-cp',
      CLASSPATH,
      path.join(s.vectors, 'ElkjWriteVectors.java'),
      s.out,
      VECTORS_DIR,
    ]);
  });
});

describe('tools/vectors/vector-cache.sh: vc_inputs_digest <path>... runs without a JVM', () => {
  /** The framing of the inputs digest: sorted relative paths, each as `<rel>\0<length>\n<bytes>`. */
  function framed(s: Scratch, rels: readonly string[]): string {
    const hash = createHash('sha256');
    for (const rel of [...rels].sort()) {
      const bytes = readFileSync(path.join(s.root, rel));
      hash.update(`${rel}\0${bytes.length}\n`);
      hash.update(bytes);
    }
    return hash.digest('hex');
  }

  it('hashes the files under each path, sorted by relative path, with no java call', () => {
    const s = new Scratch();
    const run = s.bash(['vc_inputs_digest', 'tools/vectors/a-scenarios', 'test/data/a.json']);
    const files = ['test/data/a.json', 'tools/vectors/a-scenarios/deep/two.elkt', 'tools/vectors/a-scenarios/one.elkt'];
    expect(run.stdout).toBe(`${framed(s, files)}\n`);
    expect(run.stderr).toBe('');
    expect(run.calls).toEqual([]);
  });

  it('hashes a file declared twice, or also under a declared directory, once', () => {
    const s = new Scratch();
    const words = ['vc_inputs_digest', 'tools/vectors/a-scenarios/one.elkt', 'tools/vectors/a-scenarios'];
    const once = ['tools/vectors/a-scenarios/deep/two.elkt', 'tools/vectors/a-scenarios/one.elkt'];
    expect(s.bash(words).stdout).toBe(`${framed(s, once)}\n`);
  });

  it('hashes no path (a program that declares none) as the digest of nothing', () => {
    const s = new Scratch();
    expect(s.bash(['vc_inputs_digest']).stdout).toBe(`${createHash('sha256').digest('hex')}\n`);
  });
});

describe('tools/vectors/vector-cache.sh: a failed recording, an unfinished entry and the cache switch', () => {
  /** Every directory under the scratch cache, as paths relative to it. */
  function cacheDirs(s: Scratch): string[] {
    const top = path.join(s.oracle, 'vector-cache');
    const walk = (rel: string): string[] =>
      readdirSync(path.join(top, rel), { withFileTypes: true })
        .filter((e) => e.isDirectory())
        .flatMap((e) => [path.posix.join(rel, e.name), ...walk(path.posix.join(rel, e.name))]);
    return existsSync(top) ? walk('') : [];
  }

  it('returns the recorder status, keeps no entry or stage, and records on the next run', () => {
    const s = new Scratch();
    const run = s.run('AVectors', { STUB_FAIL: '1' });
    expect(run.stderr).toBe('');
    expect(run.status).toBe(EXIT_RECORDER_FAILED);
    expectLaunch(run, s, 'AVectors');
    expect(readdirSync(s.out)).toEqual([]);
    const left = cacheDirs(s);
    expect(left.filter((d) => path.basename(d).startsWith('.stage.'))).toEqual([]);
    expect(left.filter((d) => existsSync(path.join(s.oracle, 'vector-cache', d, '.done')))).toEqual([]);
    expectRecorded(s.run('AVectors'), s, 'AVectors');
    expectHit(s.run('AVectors'), s, 'AVectors');
  });

  it('discards an entry without .done and records it again', () => {
    const s = warm();
    const done = cacheDirs(s)
      .filter((d) => d.startsWith('test/AVectors/'))
      .map((d) => path.join(s.oracle, 'vector-cache', d, '.done'))
      .filter((file) => existsSync(file));
    expect(done).toHaveLength(1);
    rmSync(done[0] ?? '');
    expectRecorded(s.run('AVectors'), s, 'AVectors');
    expectHit(s.run('AVectors'), s, 'AVectors');
  });

  it('prints "cache: off" and launches with no cache directory when ELK_VECTORS_CACHE=off', () => {
    const s = new Scratch();
    const run = s.run('AVectors', { ELK_VECTORS_CACHE: 'off' });
    expect(run.stderr).toBe('cache: off\n');
    expect(run.status).toBe(EXIT_OK);
    expect(run.calls).toEqual([
      ['java', `-Delk.commit=${PIN}`, '-cp', CLASSPATH, path.join(s.vectors, 'AVectors.java'), s.out, VECTORS_DIR],
    ]);
    expect(readFileSync(path.join(s.out, 'AVectors.json'), 'utf8')).toBe(RECORDED_OUTPUT.trimEnd());
    expect(existsSync(path.join(s.oracle, 'vector-cache'))).toBe(false);
  });

  it('dies on any other ELK_VECTORS_CACHE value before a launch', () => {
    const s = new Scratch();
    const run = s.run('AVectors', { ELK_VECTORS_CACHE: 'on' });
    expect(run.stderr).toBe("error: ELK_VECTORS_CACHE must be unset or off, not 'on'\n");
    expect(run.status).toBe(EXIT_REFUSED);
    expect(run.calls).toEqual([]);
  });
});

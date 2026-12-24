// SPDX-License-Identifier: EPL-2.0
// Issue #260 (plans/oracle-identity-reader, D1-D3): drives the real tools/lib/oracle-identity.sh with bash, and proves
// that the vector cache salt covers that file: in a scratch copy of the cache layer, with a stub `java` first on PATH,
// an edit of the reader's copy makes the next vc_run record again.
import { spawnSync } from 'node:child_process';
import {
  appendFileSync,
  copyFileSync,
  existsSync,
  mkdirSync,
  mkdtempSync,
  readdirSync,
  realpathSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { afterAll, describe, expect, it } from 'vitest';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';
import {
  BUILT,
  BUILT_LATER,
  EXIT_OK,
  MANIFEST_FILE,
  OTHER_PIN,
  PIN,
  PIN_FILE,
  manifestJson,
  writeDriver,
  writeStubJava,
  type Manifest,
} from '../helpers/oracle-scratch.js';

const READER = 'tools/lib/oracle-identity.sh';
const CACHE_LAYER = 'tools/vectors/vector-cache.sh';
const CACHE_SOURCES = [READER, CACHE_LAYER, 'tools/vectors/java-program.sh'];
/** The status the driver returns for a failed read where errexit does not apply. */
const EXIT_READ_FAILED = 9;
/** Without `LC_ALL=C`, BSD sed stops at a byte that is not UTF-8 under this locale; GNU sed does not. */
const UTF8_LOCALE = 'C.UTF-8';
const LANG = 'test';
const CLASSPATH = '/oracle/core.jar';
const WHOLE_PROGRAM = 'AVectors';
/** One of VC_ROW_PROGRAMS: it gets a rows/ directory instead of a whole entry. */
const ROW_PROGRAM = 'ElkjWriteVectors';

// macOS reports its temp dir through the /var symlink; keep every path canonical.
const base = realpathSync(mkdtempSync(path.join(tmpdir(), 'oracle-identity-')));
afterAll(() => rmSync(base, { recursive: true, force: true }));

const READER_SETUP = ['set -euo pipefail', 'reader="$1"; ROOT="$2"; ELK_ORACLE_DIR="$3"', '. "$reader"'];
const readerDriver = writeDriver(base, 'reader-driver.sh', [...READER_SETUP, '"$4"']);
/** Bash ignores errexit on the left of `||`, so only the reader's own status can stop a function here. */
const uncheckedDriver = writeDriver(base, 'unchecked-driver.sh', [...READER_SETUP, `"$4" || exit ${EXIT_READ_FAILED}`]);

interface Result {
  readonly status: number | null;
  readonly stdout: string;
  readonly stderr: string;
}

/** A scratch package root and oracle directory. */
class Scratch {
  readonly dir = realpathSync(mkdtempSync(path.join(base, 'case-')));
  readonly root = path.join(this.dir, 'repo');
  readonly oracle = path.join(this.dir, 'oracle');

  constructor() {
    for (const dir of ['tools/lib', 'tools/oracle', 'tools/vectors'])
      mkdirSync(path.join(this.root, dir), { recursive: true });
    mkdirSync(this.oracle);
  }

  pin(text: string): void {
    writeFileSync(path.join(this.root, PIN_FILE), text);
  }

  build(text: string): void {
    writeFileSync(path.join(this.oracle, MANIFEST_FILE), text);
  }

  /** Calls one function of the real reader. */
  read(name: 'oracle_pin' | 'oracle_manifest', driver = readerDriver): Result {
    const args = [driver, path.join(PACKAGE_ROOT, READER), this.root, this.oracle, name];
    const { status, stdout, stderr } = spawnSync('bash', args, { encoding: 'utf8' });
    return { status, stdout, stderr };
  }
}

function manifestText(text: string): string {
  const s = new Scratch();
  s.build(text);
  const run = s.read('oracle_manifest');
  expect(run.stderr).toBe('');
  expect(run.status).toBe(EXIT_OK);
  return run.stdout;
}

describe('tools/lib/oracle-identity.sh: oracle_pin', () => {
  it.each([
    ['a trailing newline', `${PIN}\n`],
    ['no newline', PIN],
    ['spaces and blank lines around it', `  ${PIN} \n\n`],
  ])('prints the 40 digits and a newline, given %s', (_what, text) => {
    const s = new Scratch();
    s.pin(text);
    expect(s.read('oracle_pin')).toEqual({ status: EXIT_OK, stdout: `${PIN}\n`, stderr: '' });
  });

  it('fails and prints nothing on stdout when ELK_COMMIT is missing', () => {
    const run = new Scratch().read('oracle_pin');
    expect(run.status).not.toBe(EXIT_OK);
    expect(run.stdout).toBe('');
    expect(run.stderr).toContain(PIN_FILE);
  });

  it('returns the failure itself where errexit does not apply', () => {
    const run = new Scratch().read('oracle_pin', uncheckedDriver);
    expect(run.status).toBe(EXIT_READ_FAILED);
    expect(run.stdout).toBe('');
  });
});

describe('tools/lib/oracle-identity.sh: oracle_manifest', () => {
  it('prints the manifest without its builtAt member', () => {
    expect(manifestText(manifestJson(BUILT))).toBe(manifestJson({ ...BUILT, builtAt: '' }));
  });

  it('prints the same text for two manifests that differ only in builtAt', () => {
    expect(manifestText(manifestJson(BUILT_LATER))).toBe(manifestText(manifestJson(BUILT)));
  });

  it.each<[string, Partial<Manifest>]>([
    ['the commit', { commit: OTHER_PIN }],
    ['the patches', { patch: '0002-b.patch' }],
    ['the JDK', { jdk: 'openjdk version \\"17.0.9\\"' }],
    ['the jars', { jar: '/oracle/other.jar' }],
  ])('prints another text when %s differ', (_what, change) => {
    const changed = { ...BUILT, ...change };
    expect(manifestText(manifestJson(changed))).toBe(manifestJson({ ...changed, builtAt: '' }));
    expect(manifestText(manifestJson(changed))).not.toBe(manifestText(manifestJson(BUILT)));
  });

  it('keeps a builtAt in another form than build.sh writes', () => {
    const spaced = manifestJson({ ...BUILT, builtAt: '"builtAt": "2026-11-25T00:05:58Z",' });
    expect(manifestText(spaced)).toBe(spaced);
  });

  it('keeps the bytes of a manifest that is not UTF-8, under a UTF-8 locale', () => {
    const s = new Scratch();
    // In the patch name, so before builtAt: sed stops only at a byte it scans while it looks for the member.
    const patch = Buffer.from([0x30, 0xff, 0x2e]);
    const withPatch = (m: Manifest): Buffer => {
      const [head = '', tail = ''] = manifestJson({ ...m, patch: '@' }).split('@');
      return Buffer.concat([Buffer.from(head), patch, Buffer.from(tail)]);
    };
    writeFileSync(path.join(s.oracle, MANIFEST_FILE), withPatch(BUILT));
    const args = [readerDriver, path.join(PACKAGE_ROOT, READER), s.root, s.oracle, 'oracle_manifest'];
    const run = spawnSync('bash', args, { env: { ...process.env, LC_ALL: UTF8_LOCALE } });
    expect(run.status).toBe(EXIT_OK);
    expect(run.stdout.toString('hex')).toBe(withPatch({ ...BUILT, builtAt: '' }).toString('hex'));
  });

  it('fails and prints nothing on stdout when oracle-build.json is missing', () => {
    const run = new Scratch().read('oracle_manifest');
    expect(run.status).not.toBe(EXIT_OK);
    expect(run.stdout).toBe('');
    expect(run.stderr).toContain(MANIFEST_FILE);
  });
});

describe('tools/vectors/vector-cache.sh: the salt covers the reader (D3)', () => {
  const bin = writeStubJava(base);
  const cacheDriver = writeDriver(base, 'cache-driver.sh', [
    'ROOT="$1"; VECTORS_DIR="$ROOT/tools/vectors"; ELK_ORACLE_DIR="$2"',
    'die() { echo "error: $1" >&2; exit 1; }',
    '. "$VECTORS_DIR/vector-cache.sh"',
    `vc_init ${LANG}`,
    `vc_run "$0" ${CLASSPATH} "$VECTORS_DIR/$3.java" "$4"`,
  ]);

  /** A scratch package with its own copy of the reader and the cache layer, and one program. */
  class CacheScratch extends Scratch {
    private readonly out = path.join(this.dir, 'out');

    constructor(private readonly program: string) {
      super();
      mkdirSync(this.out);
      for (const rel of CACHE_SOURCES) copyFileSync(path.join(PACKAGE_ROOT, rel), path.join(this.root, rel));
      this.pin(`${PIN}\n`);
      this.build(manifestJson(BUILT));
      const source = `// vector-cache inputs: none\npublic class ${program} {}\n`;
      writeFileSync(path.join(this.root, 'tools/vectors', `${program}.java`), source);
    }

    /** Runs the program through the copied cache layer. */
    launch(cache: 'on' | 'off' = 'on'): Result {
      const { ELK_VECTORS_CACHE: _off, ...rest } = process.env;
      const env = cache === 'off' ? { ...rest, ELK_VECTORS_CACHE: 'off' } : rest;
      const { status, stdout, stderr } = spawnSync(
        'bash',
        [cacheDriver, this.root, this.oracle, this.program, this.out],
        {
          encoding: 'utf8',
          env: { ...env, PATH: `${bin}:${process.env['PATH'] ?? ''}` },
        },
      );
      return { status, stdout, stderr };
    }

    /** A launch that must succeed; returns its `cache:` line. */
    run(): string {
      const run = this.launch();
      expect(run.status).toBe(EXIT_OK);
      return run.stderr;
    }

    dropManifest(): void {
      rmSync(path.join(this.oracle, MANIFEST_FILE));
    }

    dropPin(): void {
      rmSync(path.join(this.root, PIN_FILE));
    }

    /** The files the program wrote. */
    outputs(): string[] {
      return readdirSync(this.out);
    }

    editReader(): void {
      appendFileSync(path.join(this.root, READER), '# a comment\n');
    }

    /** The salt directories of the program. */
    salts(): string[] {
      return readdirSync(path.join(this.oracle, 'vector-cache', LANG, this.program));
    }
  }

  it('records a whole program again after an edit of the reader, and hits after that', () => {
    const s = new CacheScratch(WHOLE_PROGRAM);
    expect(s.run()).toBe(`cache: ${WHOLE_PROGRAM} recorded\n`);
    expect(s.run()).toBe(`cache: ${WHOLE_PROGRAM} hit\n`);
    s.editReader();
    expect(s.run()).toBe(`cache: ${WHOLE_PROGRAM} recorded\n`);
    expect(s.run()).toBe(`cache: ${WHOLE_PROGRAM} hit\n`);
    expect(s.salts()).toHaveLength(2);
  });

  it('fails and records nothing when the manifest cannot be read', () => {
    const s = new CacheScratch(WHOLE_PROGRAM);
    s.dropManifest();
    const run = s.launch();
    expect(run.status).not.toBe(EXIT_OK);
    expect(run.stderr).toContain(MANIFEST_FILE);
    expect(run.stderr).not.toContain('cache:');
    expect(existsSync(path.join(s.oracle, 'vector-cache'))).toBe(false);
  });

  it.each<[string, string, 'on' | 'off']>([
    ['a whole program', WHOLE_PROGRAM, 'on'],
    ['a row program', ROW_PROGRAM, 'on'],
    ['a program without the cache', WHOLE_PROGRAM, 'off'],
  ])('does not launch %s when the pin cannot be read', (_what, program, cache) => {
    const s = new CacheScratch(program);
    s.dropPin();
    const run = s.launch(cache);
    expect(run.status).not.toBe(EXIT_OK);
    expect(run.stderr).toContain(PIN_FILE);
    expect(run.stderr).not.toContain('cache:');
    expect(s.outputs()).toEqual([]);
    expect(existsSync(path.join(s.oracle, 'vector-cache'))).toBe(false);
  });

  it('gives a row program another rows/ directory after an edit of the reader', () => {
    const s = new CacheScratch(ROW_PROGRAM);
    s.run();
    s.run();
    const [before, ...others] = s.salts();
    expect(others).toEqual([]);
    s.editReader();
    s.run();
    const added = s.salts().filter((salt) => salt !== before);
    expect(added).toHaveLength(1);
    const rows = path.join(s.oracle, 'vector-cache', LANG, ROW_PROGRAM, added[0] ?? '');
    expect(readdirSync(rows)).toEqual(['rows']);
  });
});

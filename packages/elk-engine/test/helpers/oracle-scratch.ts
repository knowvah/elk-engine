// SPDX-License-Identifier: EPL-2.0
// Fixtures of the tests that drive the shell tools with bash in a scratch package root (issue #260): the build manifest
// in the form tools/oracle/build.sh writes, a stub `java`, and driver files.
import { chmodSync, mkdirSync, writeFileSync } from 'node:fs';
import path from 'node:path';

export const PIN = '8bca22f4afa3371562d2f702d59929818f7f7b71';
export const OTHER_PIN = '0123456789abcdef0123456789abcdef01234567';
export const PIN_FILE = 'tools/oracle/ELK_COMMIT';
export const MANIFEST_FILE = 'oracle-build.json';
export const EXIT_OK = 0;

/** The members of an oracle-build.json in build.sh's order; `builtAt` is a whole member, comma included. */
export interface Manifest {
  readonly commit: string;
  readonly patch: string;
  readonly jdk: string;
  readonly builtAt: string;
  readonly jar: string;
}

export const BUILT: Manifest = {
  commit: PIN,
  patch: '0001-a.patch',
  jdk: 'openjdk version \\"21.0.1\\" 2023-10-17 LTS',
  builtAt: '"builtAt":"2026-11-25T00:05:58Z",',
  jar: '/oracle/core.jar',
};

/** `BUILT` as a later `build.sh --record-only` writes it. */
export const BUILT_LATER: Manifest = { ...BUILT, builtAt: '"builtAt":"2026-12-23T11:48:03Z",' };

export function manifestJson(m: Manifest): string {
  return `{"commit":"${m.commit}","patches":["${m.patch}"],"jdk":"${m.jdk}",${m.builtAt}"jars":{"core":"${m.jar}"}}\n`;
}

/** Writes a driver file: scripts are run from a file, not `bash -c`, so CodeQL does not read the paths as a command. */
export function writeDriver(dir: string, name: string, lines: readonly string[]): string {
  const file = path.join(dir, name);
  writeFileSync(file, `${lines.join('\n')}\n`);
  return file;
}

const STUB_JAVA = [
  '#!/usr/bin/env bash',
  `if [ "$1" = -version ]; then echo 'openjdk version "0"' >&2; exit 0; fi`,
  'while [ "$#" -gt 1 ]; do',
  '  case "$1" in *.java) echo \'{}\' >"$2/$(basename "$1" .java).json" ;; esac',
  '  shift',
  'done',
];

/**
 * Creates `<dir>/bin` with a `java` for the front of PATH: `-version` prints a version to stderr (vc_init), any other
 * call writes `<outDir>/<Program>.json`. Returns the directory.
 */
export function writeStubJava(dir: string): string {
  const bin = path.join(dir, 'bin');
  mkdirSync(bin);
  const java = path.join(bin, 'java');
  writeFileSync(java, `${STUB_JAVA.join('\n')}\n`);
  chmodSync(java, 0o755);
  return bin;
}

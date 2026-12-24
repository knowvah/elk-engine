// SPDX-License-Identifier: EPL-2.0
// The shell scripts under tools/ and the `compute_stamp` function of a sweep script, read as text. Shared by the oracle
// identity fitness test (test/architecture/oracle-identity.fitness.test.ts) and test/vectors/sweep-stamps.test.ts.
import { readdirSync, readFileSync } from 'node:fs';
import path from 'node:path';

const TOOLS_DIR = 'tools';
const SHELL_SCRIPT = /\.sh$/;
const SWEEP_SCRIPT = /^tools\/oracle\/[^/]*-sweep\.sh$/;
/** The function in either spelling, `compute_stamp() {` or `function compute_stamp {`, up to a `}` in column 0. */
const STAMP_FUNCTION = /^(?:function\s+)?compute_stamp\s*(?:\(\s*\)\s*)?\{[^\n]*\n(?<body>[\s\S]*?)^\}/m;

/** A script's text by its path relative to the package root. */
export type ScriptTexts = ReadonlyMap<string, string>;

/** Every `tools/**\/*.sh`, sorted by path. */
export function shellScripts(root: string): Map<string, string> {
  const files = readdirSync(path.join(root, TOOLS_DIR), { recursive: true, encoding: 'utf8' })
    .filter((file) => SHELL_SCRIPT.test(file) && !file.split(path.sep).includes('node_modules'))
    .map((file) => path.posix.join(TOOLS_DIR, file.split(path.sep).join('/')))
    .sort();
  return new Map(files.map((file) => [file, readFileSync(path.join(root, file), 'utf8')]));
}

/** The paths of `tools/oracle/*-sweep.sh`, in the order of `scripts`. */
export function sweepScripts(scripts: ScriptTexts): string[] {
  return [...scripts.keys()].filter((file) => SWEEP_SCRIPT.test(file));
}

export interface StampFunction {
  /** The whole definition, as the script holds it. */
  readonly definition: string;
  /** The lines between the braces. */
  readonly body: string;
}

/** The `compute_stamp` of a script text, if it defines one. */
export function stampFunction(text: string): StampFunction | undefined {
  const match = STAMP_FUNCTION.exec(text);
  const body = match?.groups?.['body'];
  return match === null || body === undefined ? undefined : { definition: match[0], body };
}

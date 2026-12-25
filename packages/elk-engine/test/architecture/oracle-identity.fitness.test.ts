// SPDX-License-Identifier: EPL-2.0

/**
 * Fitness function (issue #260, plans/oracle-identity-reader D7): the shell scripts under `tools/` read the pinned ELK
 * commit and the text of the oracle's build manifest that a stamp hashes in one place, `tools/lib/oracle-identity.sh`.
 * With a copy of the read in every script, the fix of issue #183 (leave `builtAt` out) reached the vector cache and
 * not the twelve sweep stamps (#257).
 *
 * 1. One line of all `tools/**\/*.sh` names the file ELK_COMMIT outside a comment or a message: the read in `oracle_pin`.
 * 2. Every `tools/oracle/*-sweep.sh` has a `compute_stamp`, whose hashed group starts with `oracle_manifest || exit` and
 *    names neither `oracle-build.json` nor `$ELK_ORACLE_DIR`. Without the `exit` a failed read would leave the manifest
 *    out of the stamp unnoticed: errexit is off inside `$(compute_stamp)`. test/vectors/sweep-stamps.test.ts runs the
 *    functions, so it also finds a second read through a variable.
 * 3. Every script that calls `oracle_pin` or `oracle_manifest` sources the reader, directly or through the vector cache.
 *    The order is not checked, because a function that calls the reader may stand above the source line: a call that
 *    runs too early fails by itself ("command not found").
 */
// Code review: rule 2 checks compute_stamp only; no rule here keeps vc_salt's manifest read on oracle_manifest
// (vector-cache.test.ts pins only its builtAt behaviour). Revisit if vc_salt or a new cache salt reads the manifest.

import { describe, expect, it } from 'vitest';
import { repoRoot } from '../corpus/corpus.js';
import { shellScripts, stampFunction, sweepScripts, type ScriptTexts } from '../helpers/shell-scripts.js';

const READER = 'tools/lib/oracle-identity.sh';
/** A quoted string, a comment, an operator that ends a command, or any other character. */
const SHELL_TOKEN = /"(?:[^"\\]|\\.)*"|'[^']*'|(?<=^|\s)#.*|\|\||&&|[;|]|[^]/g;
const COMMAND_END = /^(?:\|\||&&|[;|])$/;
/** A command that only prints a text; one with a command substitution or an input file may read, so it is none. */
const MESSAGE = /^(?:(?:[{!(]|then|else|do)\s+)*(?:echo|die|printf)\b(?!.*(?:\$\(|`))/;
const QUOTED = /"(?:[^"\\]|\\.)*"|'[^']*'/g;
const DECLARATION = /^(?:local|export|declare|readonly|unset)\s/;
/** ELK_COMMIT as the bare name of a variable in a declaration. */
const DECLARED_NAME = /(?<=\s)ELK_COMMIT(?=\s|$)/g;
/** The file name ELK_COMMIT; not the shell variable of that name (`$ELK_COMMIT`, `${ELK_COMMIT}`, `ELK_COMMIT=`). */
const PIN_FILE_NAME = /(?<![$\w{])ELK_COMMIT\b(?!=)/;
const MANIFEST_NAME = 'oracle-build.json';
/** The first command of the group that is hashed. */
const MANIFEST_FIRST = /^\s*\{\n\s*oracle_manifest \|\| exit\n/;
const OWN_ORACLE_READ = /oracle-build\.json|\bELK_ORACLE_DIR\b/;
const READER_CALL = /\boracle_(?:pin|manifest)\b/;
const READER_SOURCE = /^\s*(?:\.|source)\s+"[^"]*\/(?:oracle-identity|vector-cache)\.sh"/;
/** `*-sweep.sh` with a stamp (R1: an inventory; change it with the scripts). */
const EXPECTED_STAMPS = 12;

/** The commands of one line, split at `;`, `|`, `&&` and `||` outside quotes, comments left out. */
function commands(line: string): string[] {
  const parts = [''];
  for (const token of line.match(SHELL_TOKEN) ?? []) {
    if (COMMAND_END.test(token)) parts.push('');
    else if (!token.startsWith('#')) parts[parts.length - 1] += token;
  }
  return parts.map((part) => part.trim());
}

function isMessage(command: string): boolean {
  return MESSAGE.test(command) && !command.replace(QUOTED, '').includes('<');
}

/** The commands of one line that are not messages. */
function working(line: string): string[] {
  return commands(line).filter((command) => !isMessage(command));
}

function namesPinFile(command: string): boolean {
  const text = DECLARATION.test(command) ? command.replace(DECLARED_NAME, '') : command;
  return PIN_FILE_NAME.test(text);
}

function codeLines(text: string): string[] {
  return text.split('\n').filter((line) => commands(line).some((command) => command !== ''));
}

/** `<file>: <line>` for every line that names the pin file and is neither a comment nor a message. */
export function pinReads(scripts: ScriptTexts): string[] {
  return [...scripts].flatMap(([file, text]) =>
    text
      .split('\n')
      .filter((line) => working(line).some(namesPinFile))
      .map((line) => `${file}: ${line.trim()}`),
  );
}

/** The body of each script's `compute_stamp`, comment lines left out, by file. */
export function stampBodies(scripts: ScriptTexts): Map<string, string> {
  const bodies = new Map<string, string>();
  for (const [file, text] of scripts) {
    const stamp = stampFunction(text);
    if (stamp !== undefined) bodies.set(file, `${codeLines(stamp.body).join('\n')}\n`);
  }
  return bodies;
}

/** The scripts whose `compute_stamp` does not hash the reader's manifest first, status checked, or reads the oracle. */
export function ownManifestStamps(scripts: ScriptTexts): string[] {
  return [...stampBodies(scripts)]
    .filter(([, body]) => !MANIFEST_FIRST.test(body) || OWN_ORACLE_READ.test(body))
    .map(([file]) => file);
}

/** The scripts, the reader apart, that call one of its functions. */
export function readerCallers(scripts: ScriptTexts): string[] {
  return [...scripts]
    .filter(([file, text]) => file !== READER && text.split('\n').some(callsReader))
    .map(([file]) => file);
}

function callsReader(line: string): boolean {
  return working(line).some((command) => READER_CALL.test(command));
}

/** The callers that source neither the reader nor the vector cache. */
export function callersWithoutSource(scripts: ScriptTexts): string[] {
  return readerCallers(scripts).filter(
    (file) => !codeLines(scripts.get(file) ?? '').some((line) => READER_SOURCE.test(line)),
  );
}

const scripts = shellScripts(repoRoot());

describe('fitness: the oracle identity is read in one shell file (issue #260)', () => {
  it('reads the pin file on one line under tools/, in the reader', () => {
    const reads = pinReads(scripts);
    expect(reads, `call oracle_pin of ${READER} instead:\n${reads.join('\n')}`).toHaveLength(1);
    expect(reads[0]).toMatch(new RegExp(`^${READER}: pin=`));
  });

  it('takes the manifest of every sweep stamp from the reader', () => {
    const stamped = [...stampBodies(scripts).keys()];
    expect(stamped).toHaveLength(EXPECTED_STAMPS);
    expect(stamped).toEqual(sweepScripts(scripts));
    const own = ownManifestStamps(scripts);
    expect(own, `hash \`oracle_manifest || exit\`, never ${MANIFEST_NAME}:\n${own.join('\n')}`).toEqual([]);
  });

  it('finds the reader sourced by every script that calls it', () => {
    expect(readerCallers(scripts)).toContain('tools/oracle/build.sh');
    expect(callersWithoutSource(scripts)).toEqual([]);
  });
});

describe('fitness: the oracle identity rules', () => {
  const SOURCE = '. "$ROOT/tools/lib/oracle-identity.sh"';

  it('reports an inline read of the pin file, and neither a comment, a message nor a variable', () => {
    const planted = new Map([
      ['a.sh', `  pinned="$(tr -d '[:space:]' <"$X/ELK_COMMIT")"`],
      ['b.sh', 'cd tools/oracle && cat ELK_COMMIT'],
      ['c.sh', 'echo "pin: $(cat "$X/ELK_COMMIT")"'],
      ['d.sh', '# reads tools/oracle/ELK_COMMIT\necho "error: tools/oracle/ELK_COMMIT is empty" >&2'],
      ['e.sh', 'ELK_COMMIT="$(oracle_field commit)"\nout="$DIR/elkj-$ELK_COMMIT-${ELK_COMMIT}"'],
    ]);
    expect(pinReads(planted).map((read) => read.slice(0, 'a.sh'.length))).toEqual(['a.sh', 'b.sh', 'c.sh']);
  });

  it('reports a read beside a message on one line', () => {
    const planted = new Map([
      ['a.sh', 'echo x; read -r pin <"$ROOT/tools/oracle/ELK_COMMIT"'],
      ['b.sh', 'printf x && cat "$ROOT/tools/oracle/ELK_COMMIT"'],
      ['c.sh', 'echo x <"$ROOT/tools/oracle/ELK_COMMIT"'],
      ['d.sh', 'local file="$ROOT/tools/oracle/ELK_COMMIT"'],
    ]);
    expect(pinReads(planted)).toHaveLength(planted.size);
  });

  it('accepts a message after an operator, a trailing comment and a declared variable', () => {
    const planted = new Map([
      ['a.sh', '[ -n "$x" ] || die "set tools/oracle/ELK_COMMIT; then <retry>"'],
      ['b.sh', 'true # see tools/oracle/ELK_COMMIT'],
      ['c.sh', 'local ELK_COMMIT\nexport ELK_COMMIT\nlocal a ELK_COMMIT b'],
      ['d.sh', 'if x; then echo "no ELK_COMMIT"; fi'],
    ]);
    expect(pinReads(planted)).toEqual([]);
  });

  it('reports a stamp that reads the manifest itself, leaves it out, or ignores a failed read', () => {
    const stamp = (line: string): string =>
      `compute_stamp() { # what it covers\n  {\n${line}\n  } | shasum -a 256\n}\ncat "$D/${MANIFEST_NAME}"\n`;
    const planted = new Map([
      ['good-sweep.sh', stamp('    oracle_manifest || exit')],
      ['unchecked-sweep.sh', stamp('    oracle_manifest')],
      ['cat-sweep.sh', stamp(`    cat "$ELK_ORACLE_DIR/${MANIFEST_NAME}"`)],
      ['both-sweep.sh', stamp(`    oracle_manifest || exit\n    cat "$ELK_ORACLE_DIR/${MANIFEST_NAME}"`)],
      ['none-sweep.sh', stamp('    # oracle_manifest\n    cat "$PROGRAM"')],
      ['glob-sweep.sh', stamp('    oracle_manifest || exit\n    cat "$ELK_ORACLE_DIR"/*.json')],
      ['late-sweep.sh', `${stamp('    cat "$PROGRAM"').replace('\n}\n', '\n  oracle_manifest || exit\n}\n')}`],
      ['other.sh', `cat "$ELK_ORACLE_DIR/${MANIFEST_NAME}"\n`],
    ]);
    expect(stampBodies(planted).size).toBe(planted.size - 1);
    expect(ownManifestStamps(planted)).toEqual([
      'unchecked-sweep.sh',
      'cat-sweep.sh',
      'both-sweep.sh',
      'none-sweep.sh',
      'glob-sweep.sh',
      'late-sweep.sh',
    ]);
  });

  it.each(['compute_stamp() {', 'compute_stamp () {', 'function compute_stamp {', 'function compute_stamp() {'])(
    'finds a stamp written `%s`',
    (opening) => {
      const planted = new Map([['a-sweep.sh', `${opening}\n  {\n    oracle_manifest || exit\n  } | shasum\n}\n`]]);
      expect([...stampBodies(planted).keys()]).toEqual(['a-sweep.sh']);
      expect(ownManifestStamps(planted)).toEqual([]);
    },
  );

  it('reports a caller that does not source the reader', () => {
    const planted = new Map([
      [READER, 'oracle_pin() { :; }\n'],
      ['direct.sh', `${SOURCE}\npinned="$(oracle_pin)"\n`],
      ['cached.sh', '. "$VECTORS_DIR/vector-cache.sh"\npinned="$(oracle_pin)"\n'],
      ['comment.sh', `# ${SOURCE}\npinned="$(oracle_pin)"\n`],
      ['missing.sh', '. "$ROOT/tools/lib/repo-root.sh"\n{ oracle_manifest; } | shasum\n'],
      ['no-call.sh', '# oracle_pin is not needed here\n'],
      ['message.sh', 'echo "call oracle_pin instead"\n'],
    ]);
    expect(callersWithoutSource(planted)).toEqual(['comment.sh', 'missing.sh']);
  });
});

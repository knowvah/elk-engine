// SPDX-License-Identifier: EPL-2.0
// Which branch arms start on which line of a TypeScript source, read from its AST (issue #186). The tables that name
// arms by line (test/helpers/layered-compound-site-arms.json, test/helpers/layered-order-search-arms.json,
// tools/arm-search/arms.json) are held to it, so that an edit above a named branch fails a test. Branches are keyed as
// the v8 coverage JSON keys them (ast-v8-to-istanbul, the converter behind tools/vectors/compound-site-arms.mjs and
// tools/arm-search/arm-counts.mjs): `if`, `cond-expr` and `binary-expr` on the line where the expression or statement
// starts, a method on its key, a declared function on its name. It says that an arm exists, not that a test takes it.
// The converter's other forms, `switch[k]` and `default-arg[k]`, are not supported: no entry names one.
// Known differences. Two arise because v8 sees the compiled code through a source map, where a position without a mapping of its own
// takes the one before it. They matter when a construct starts a line of its own; there v8 gives the line of the preceding token:
// - an anonymous function that is a call argument or a property value (the call, the previous argument, or the key);
// - a logical or conditional expression whose first operand is parenthesised and stays so, `(a || b) && c` (the `if (` or `return (`).
// The third: v8's lines also end at a literal U+2028 or U+2029, so they run ahead in a file that holds one
// (src/java/util/regex/Pattern.ts).
// No table entry is affected. One that was could not satisfy both this check and the coverage tools, which look for v8's line.
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { parseSync } from 'oxc-parser';
import { asNode, isNode, lineOf, lineStartsOf, type AstNode } from '../../tools/complexity/inventory.js';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';

/** One table entry; `arm` is one of {@link ARM_FORM}'s forms, `n` the entry's number where the table has one. */
export interface ArmSpec {
  readonly file: string;
  readonly line: number;
  readonly arm: string;
  readonly n?: number;
}

/** A table: the entries by row id or group name. */
export type ArmTable = Readonly<Record<string, readonly ArmSpec[]>>;

const FN = 'fn';
/** The arm forms a table may name. */
export const ARM_FORM = /^(if|binary-expr|cond-expr)\[(\d+)\]$|^fn$/;
const ARM_FORM_NAMES = 'if[k], cond-expr[k], binary-expr[k] or fn';

/**
 * What a failing table check prints: how to find where a branch went, and the coverage tool to run afterwards. `git log -L` is no help,
 * because it follows the code that is on the stale line today.
 */
export const movedArmHelp = (tableFile: string, tool: string): string =>
  `${tableFile} names lines that start no such arm, so the branch moved or changed. From packages/elk-engine: ` +
  `(1) Find the commit that wrote the entry: git blame -- ${tableFile}. Read the line there: ` +
  'git show <commit>:./<file> | sed -n <line>p (without the ./ for a commit before a1c71a98, which moved the package). ' +
  '(2) Find that text in the file today: grep -nF. Do not take the nearest branch of the same kind. ' +
  `(3) Correct the line number in the table. (4) Run ${tool}`;

/** Wrappers the converter looks through: parentheses, and type syntax that the measured JavaScript no longer has. */
const WRAPPERS: ReadonlySet<string> = new Set([
  'ParenthesizedExpression',
  'TSAsExpression',
  'TSNonNullExpression',
  'TSSatisfiesExpression',
]);
/** Holders of a function value that name it by their key. */
const KEYED_FUNCTIONS: ReadonlySet<string> = new Set(['MethodDefinition', 'Property']);

/** One branch or function: its form, the offset it is keyed on, and how many arms it has. */
interface Arms {
  readonly form: string;
  readonly start: number;
  readonly count: number;
}

const childrenOf = (node: AstNode): AstNode[] => Object.values(node).flat().filter(isNode);

/** The child that a node of this type always has; `AstNode` is too loose to say so. */
function childOf(node: AstNode, key: string): AstNode {
  const child = asNode(node[key]);
  if (child === null) throw new Error(`${node.type} at offset ${node.start} has no ${key}`);
  return child;
}

/** The operands of a logical expression, nested ones flattened. */
function operandsOf(node: AstNode): AstNode[] {
  let inner = node;
  while (WRAPPERS.has(inner.type)) inner = childOf(inner, 'expression');
  if (inner.type !== 'LogicalExpression') return [node];
  return [...operandsOf(childOf(inner, 'left')), ...operandsOf(childOf(inner, 'right'))];
}

/** A method or object property names its function by its key. One without a body has a node type of its own, and no arm. */
function functionArms(node: AstNode, parent: AstNode | null): Arms[] {
  const keyed = parent !== null && KEYED_FUNCTIONS.has(parent.type) && node.type === 'FunctionExpression';
  const name = keyed ? parent['key'] : node['id'];
  return [{ form: FN, start: isNode(name) ? name.start : node.start, count: 1 }];
}

function armsAt(node: AstNode, parent: AstNode | null): Arms[] {
  switch (node.type) {
    case 'IfStatement':
      return [{ form: 'if', start: node.start, count: 2 }];
    case 'ConditionalExpression':
      return [{ form: 'cond-expr', start: node.start, count: 2 }];
    case 'LogicalExpression':
      return [{ form: 'binary-expr', start: node.start, count: operandsOf(node).length }];
    case 'FunctionDeclaration':
    case 'FunctionExpression':
    case 'ArrowFunctionExpression':
      return functionArms(node, parent);
    default:
      return [];
  }
}

function collect(node: AstNode, parent: AstNode | null): Arms[] {
  // the operands stand in for the children of a logical expression, so a nested one is not a branch of its own
  const below = node.type === 'LogicalExpression' ? operandsOf(node) : childrenOf(node);
  return [...armsAt(node, parent), ...below.flatMap((child) => collect(child, node))];
}

const keyOf = (line: number, form: string): string => `${line} ${form}`;

/** The arms of `source` by `<line> <form>`: the largest arm count over the branches of that form that start on that line. */
export function armsOf(file: string, source: string): ReadonlyMap<string, number> {
  const { program, errors } = parseSync(file, source, { lang: 'ts' });
  const [first] = errors;
  if (first !== undefined) {
    // the code frame names the line and column, and quotes the source
    throw new Error(`${file}: parse error (the first of ${errors.length}): ${first.codeframe ?? first.message}`);
  }
  const lineStarts = lineStartsOf(source);
  const counts = new Map<string, number>();
  for (const { form, start, count } of collect(program as unknown as AstNode, null)) {
    const key = keyOf(lineOf(lineStarts, start), form);
    counts.set(key, Math.max(count, counts.get(key) ?? 0));
  }
  return counts;
}

/** The arms that start on `line`, for a message. */
function heldBy(arms: ReadonlyMap<string, number>, line: number): string {
  const prefix = keyOf(line, '');
  const held = [...arms].filter(([key]) => key.startsWith(prefix));
  return held.map(([key, count]) => `${key.slice(prefix.length)}:${count}`).join(', ') || 'no arm';
}

function isMissing(arms: ReadonlyMap<string, number>, spec: ArmSpec): boolean {
  const match = ARM_FORM.exec(spec.arm);
  if (match === null) {
    throw new Error(`unknown arm form ${spec.arm} at ${spec.file}:${spec.line}; expected ${ARM_FORM_NAMES}`);
  }
  if (spec.arm === FN) return !arms.has(keyOf(spec.line, FN));
  return Number(match[2]) >= (arms.get(keyOf(spec.line, match[1]!)) ?? 0);
}

const readSource = (file: string): string => readFileSync(path.join(PACKAGE_ROOT, file), 'utf8');

/**
 * The entries whose line starts no such arm, each as `<row>: <file>:<line> <arm> (the line holds …)`, with ` #<n>` after the row when the
 * entry has a number. Files are named relative to the package, and each is parsed once.
 */
export function missingArms(table: ArmTable, read: (file: string) => string = readSource): string[] {
  const parsed = new Map<string, ReadonlyMap<string, number>>();
  const armsIn = (label: string, file: string): ReadonlyMap<string, number> => {
    const arms = parsed.get(file) ?? armsOf(file, readFor(label, file, read));
    parsed.set(file, arms);
    return arms;
  };
  return Object.entries(table).flatMap(([row, specs]) =>
    specs.flatMap((spec) => {
      const label = spec.n === undefined ? row : `${row} #${spec.n}`;
      const arms = armsIn(label, spec.file);
      if (!isMissing(arms, spec)) return [];
      return [`${label}: ${spec.file}:${spec.line} ${spec.arm} (the line holds ${heldBy(arms, spec.line)})`];
    }),
  );
}

function readFor(label: string, file: string, read: (file: string) => string): string {
  try {
    return read(file);
  } catch (cause) {
    throw new Error(`${label}: cannot read ${file}; correct the entry's file (relative to packages/elk-engine)`, {
      cause,
    });
  }
}

/** A TypeScript file below `src/`, with no way out of it. */
const isSourcePath = (file: unknown): boolean =>
  typeof file === 'string' && path.posix.normalize(file) === file && file.startsWith('src/') && file.endsWith('.ts');

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value);

function isArmSpec(value: unknown): value is ArmSpec {
  if (!isRecord(value)) return false;
  const { file, line, arm, n } = value;
  const numbered = n === undefined || Number.isInteger(n);
  return isSourcePath(file) && Number.isInteger(line) && (line as number) >= 1 && typeof arm === 'string' && numbered;
}

/** The table in `text`, with the shape of every entry checked; `tableFile` names it in errors. */
export function parseArmTable(tableFile: string, text: string): ArmTable {
  let table: unknown;
  try {
    table = JSON.parse(text);
  } catch (cause) {
    throw new Error(`${tableFile}: not valid JSON: ${String(cause)}`, { cause });
  }
  if (!isRecord(table)) throw new Error(`${tableFile}: expected an object of rows`);
  for (const [row, specs] of Object.entries(table)) {
    if (!Array.isArray(specs)) throw new Error(`${tableFile}: ${row} is not a list of entries`);
    const bad = specs.findIndex((spec) => !isArmSpec(spec));
    if (bad >= 0) {
      throw new Error(
        `${tableFile}: ${row}[${bad}] is not an entry { file: 'src/….ts', line: 1…, arm, n? }: ${JSON.stringify(specs[bad])}`,
      );
    }
  }
  return table as ArmTable;
}

/** {@link parseArmTable} of a file of the package. */
export const readArmTable = (tableFile: string): ArmTable => parseArmTable(tableFile, readSource(tableFile));

/** The candidates of the arm search (issue #59), one file per group. Each candidate is a recorded row. */
const ARM_SEARCH_CANDIDATES: readonly string[] = ['north-south', 'model-order', 'barycenter'].map(
  (group) => `tools/arm-search/${group}/candidates.json`,
);

/** The ids of the recorded arm search rows of one ref: `order` layered-order.json, `compound` layered-compound.json. */
export function armSearchIds(kind: 'order' | 'compound'): string[] {
  const candidates = ARM_SEARCH_CANDIDATES.flatMap(
    (file) => JSON.parse(readSource(file)) as { readonly id: string; readonly kind: string }[],
  );
  return candidates.filter((candidate) => candidate.kind === kind).map((candidate) => candidate.id);
}

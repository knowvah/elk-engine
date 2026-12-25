// SPDX-License-Identifier: EPL-2.0
// Reads the two sides of an export surface: the table of docs/architecture/public-api.md and the entry module's source.
// Shared by src/index.test.ts and src/graphviz.test.ts, whose tables order their columns differently.

export const KIND_VALUE = 'value';
export const KIND_TYPE = 'type';

/** The cells of an export row that both tables have; `tier` is only in the root's. */
export interface ExportRow {
  readonly name: string;
  readonly kind: string;
  readonly tier: string;
  readonly module: string;
  readonly see: string;
  readonly why: string;
}

const QUOTED_COLUMNS: ReadonlySet<keyof ExportRow> = new Set(['name', 'module', 'see']);
const STATEMENT = /^export (type )?\{ (\w+) \} from '\.\/([^']+)\.js';$/;

/** The export rows among `lines`: table lines with a code-quoted name and a kind in the columns that `columns` gives. */
export function exportRows(lines: readonly string[], columns: readonly (keyof ExportRow)[]): readonly ExportRow[] {
  return lines.flatMap((line) => {
    const cells = line.split('|').map((cell) => cell.trim());
    const cell = (column: keyof ExportRow): string => cells[columns.indexOf(column) + 1] ?? '';
    const text = (column: keyof ExportRow): string => {
      if (!columns.includes(column)) return '';
      return QUOTED_COLUMNS.has(column) ? cell(column).replaceAll('`', '').trim() : cell(column);
    };
    if (!cell('name').startsWith('`') || ![KIND_VALUE, KIND_TYPE].includes(cell('kind'))) return [];
    const row: ExportRow = {
      name: text('name'),
      kind: text('kind'),
      tier: text('tier'),
      module: text('module'),
      see: text('see'),
      why: text('why'),
    };
    return [row];
  });
}

/** The lines of an entry module that start an export. */
export function exportLines(source: string): readonly string[] {
  return source.split('\n').filter((line) => line.startsWith('export'));
}

/** The single named re-exports of an entry module, in file order. */
export function exportStatements(source: string): readonly Pick<ExportRow, 'name' | 'kind' | 'module'>[] {
  return exportLines(source).flatMap((line) => {
    const match = STATEMENT.exec(line);
    if (match === null) return [];
    const kind = match[1] === undefined ? KIND_VALUE : KIND_TYPE;
    return [{ name: match[2] ?? '', kind, module: `src/${match[3] ?? ''}.ts` }];
  });
}

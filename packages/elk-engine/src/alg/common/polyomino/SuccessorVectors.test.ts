// SPDX-License-Identifier: EPL-2.0
import { readFileSync } from 'node:fs';
import { describe, expect, it } from 'vitest';
import { Pair } from '../../../core/util/Pair.js';
import type { PolyominoSuccessor } from './PolyominoSuccessor.js';
import { Polyomino } from './structures/Polyomino.js';
import { SuccessorJitter } from './SuccessorJitter.js';
import { SuccessorLineByLine } from './SuccessorLineByLine.js';
import { SuccessorMaxNormWindingInMathPosSense } from './SuccessorMaxNormWindingInMathPosSense.js';

/** The `successors` section of the JVM vectors (AlgCommonVectors.java header documents the row shape; #192). */
interface Row {
  readonly name: string;
  readonly x: number;
  readonly y: number;
  readonly result: readonly [number, number];
}

const VECTORS_URL = new URL('../../../../test/golden/refs/java/alg-common.json', import.meta.url);
const INT_MIN = -2147483648;
const INT_MAX = 2147483647;
/** `SUCCESSOR_COORDS` of AlgCommonVectors.java: the int boundary values, recorded as x × y. */
const COORDS: readonly number[] = [INT_MIN, INT_MIN + 1, -2, -1, 0, 1, 2, INT_MAX - 1, INT_MAX];
const CLASSES: Readonly<Record<string, () => PolyominoSuccessor>> = {
  SuccessorMaxNormWindingInMathPosSense: () => new SuccessorMaxNormWindingInMathPosSense(),
  SuccessorLineByLine: () => new SuccessorLineByLine(),
  SuccessorJitter: () => new SuccessorJitter(),
};

const rows = (JSON.parse(readFileSync(VECTORS_URL, 'utf8')) as { successors: Row[] }).successors;

function className(row: Row): string {
  return row.name.slice(0, row.name.indexOf('/'));
}

/** The polyomino argument; all three successors ignore it (AlgCommonVectors.java passes `new Polyomino(1, 1)`). */
function unusedPolyomino(): Polyomino {
  return new Polyomino(1, 1);
}

describe('polyomino successors JVM vectors', () => {
  it('records every class on the 9 x 9 boundary grid', () => {
    const grid = COORDS.flatMap((x) => COORDS.map((y) => `${x},${y}`));
    expect(new Set(rows.map(className)), 'classes in the successors section').toEqual(new Set(Object.keys(CLASSES)));
    for (const name of Object.keys(CLASSES)) {
      const own = rows.filter((row) => className(row) === name);
      expect(
        own.map((row) => `${row.x},${row.y}`),
        `${name} coordinates (SUCCESSOR_COORDS, x outer)`,
      ).toEqual(grid);
    }
  });

  for (const row of rows) {
    it(row.name, () => {
      const create = CLASSES[className(row)];
      if (create === undefined) throw new Error(`unknown successor class in ${row.name}`);
      const next = create().apply(new Pair<number, number>(row.x, row.y), unusedPolyomino());
      expect([next.getFirst(), next.getSecond()]).toEqual(row.result);
    });
  }
});

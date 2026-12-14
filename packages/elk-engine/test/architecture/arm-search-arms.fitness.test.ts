// SPDX-License-Identifier: EPL-2.0

/**
 * Fitness function (issue #186; plans/line-anchor-checks/decisions.md, D3): a branch of the named arm form starts on
 * every line `tools/arm-search/arms.json` names. The table is the input of the coverage counts in
 * `tools/arm-search/`, which a person runs by hand; an edit above a named branch fails here until the entry names its
 * new line. Whether a test takes an arm is `coverage.sh`'s to count.
 */

import { describe, expect, it } from 'vitest';
import { missingArms, movedArmHelp, readArmTable } from '../helpers/source-arms.js';

const ARMS_FILE = 'tools/arm-search/arms.json';
const ARMS_TOOL = 'bash tools/arm-search/coverage.sh (under a minute): it must print "not found: 0"';

describe('fitness: the arm-search table names branches that exist', () => {
  it('names lines on which a branch of the named arm form starts', () => {
    const table = readArmTable(ARMS_FILE);
    expect(Object.values(table).flat().length, `${ARMS_FILE} holds no entry`).toBeGreaterThan(0);
    expect(missingArms(table), movedArmHelp(ARMS_FILE, ARMS_TOOL)).toEqual([]);
  });
});

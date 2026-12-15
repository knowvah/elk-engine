// SPDX-License-Identifier: EPL-2.0
// Proof of the explicit loop of `BasicProgressMonitor.internalWorked` (mission tree-option-recursions, #166, D8, D4)
// against a verbatim transcription of the recursive Java (`BasicProgressMonitor.java:253-260`), compared on seeded
// monitor trees driven by random `begin`/`subTask`/`worked`/`done` scripts: the sequence of `doWorked` calls across all
// monitors and every monitor's `completedWork` as Float32 bits; a `doWorked` that throws part-way up a chain; plus a chain
// no recursion survives and the D7 limit.
import { afterEach, describe, expect, it, vi } from 'vitest';
import { expectDepthCheck } from '../../../test/helpers/depth-check.js';
import { seededRandom } from '../../../test/helpers/spore-tree-fixtures.js';
import * as Float32 from '../../java/lang/Float32.js';
import { MAX_STACK_DEPTH } from '../../java/lang/StackDepth.js';
import { BasicProgressMonitor } from './BasicProgressMonitor.js';
import type { IElkProgressMonitor } from './IElkProgressMonitor.js';

/** The private state and methods of `BasicProgressMonitor` under proof (test-only access). */
interface Internals {
  parentMonitor: Internals | null;
  maxLevels: number;
  totalWork: number;
  completedWork: number;
  currentChildWork: number;
  internalWorked(work: number): void;
  doWorked(completed: number, total: number, top: boolean): void;
}

const TREES = 64;
const MAX_LEVELS = [-1, 0, 1, 3] as const;
/** Work, total-work and sub-task values: zero, negative, non-integer, tiny and large. */
const WORK_VALUES = [0, -1, -0.5, 0.1, 0.25, 1 / 3, 1, 2.5, 7, 1e-7, 1e7] as const;
const MIN_OPS = 20;
const OPS_SPREAD = 80;
const DEEP_DEPTH = 15_000;
const TIMEOUT = 60_000;
/** The chain the failing `doWorked` cases walk, and the message of their throw. */
const FAIL_DEPTH = 8;
const FAIL_MESSAGE = 'doWorked failed';

/** Verbatim transcription of the recursive Java `internalWorked` (BasicProgressMonitor.java:253). */
function twinInternalWorked(self: Internals, work: number): void {
  if (self.totalWork > 0 && self.completedWork < self.totalWork) {
    self.completedWork = Float32.add(self.completedWork, work);
    self.doWorked(self.completedWork, self.totalWork, self.parentMonitor === null);
    if (self.parentMonitor !== null && self.parentMonitor.currentChildWork > 0 && self.maxLevels !== 0) {
      twinInternalWorked(
        self.parentMonitor,
        Float32.mul(Float32.div(work, self.totalWork), self.parentMonitor.currentChildWork),
      );
    }
  }
}

/** Replaces `internalWorked` with the twin until `vi.restoreAllMocks`. */
function useTwin(): void {
  vi.spyOn(BasicProgressMonitor.prototype as unknown as Internals, 'internalWorked').mockImplementation(function (
    this: Internals,
    work: number,
  ) {
    twinInternalWorked(this, work);
  });
}

/** A monitor that appends every `doWorked` call, tagged with its id, to a log shared by its whole tree. */
class Recorder extends BasicProgressMonitor {
  readonly id: number;

  constructor(
    readonly workLog: unknown[],
    readonly all: Recorder[],
  ) {
    super();
    this.id = all.length;
    all.push(this);
  }

  protected override doWorked(completed: number, total: number, top: boolean): void {
    this.workLog.push([this.id, completed, total, top]);
  }

  protected override doSubTask(_work: number, levels: number): BasicProgressMonitor {
    return new Recorder(this.workLog, this.all).withMaxHierarchyLevels(levels > 0 ? levels - 1 : levels);
  }
}

/** A chain monitor whose `doWorked` logs its depth in the chain, then throws if that depth is `failAt`. */
class FailingRecorder extends BasicProgressMonitor {
  readonly depth: number;

  constructor(
    readonly workLog: unknown[],
    readonly all: FailingRecorder[],
    readonly failAt: number,
  ) {
    super();
    this.depth = all.length;
    all.push(this);
  }

  protected override doWorked(completed: number, total: number, top: boolean): void {
    this.workLog.push([this.depth, float32Bits(completed), float32Bits(total), top]);
    if (this.depth === this.failAt) {
      throw new Error(FAIL_MESSAGE);
    }
  }

  protected override doSubTask(): BasicProgressMonitor {
    return new FailingRecorder(this.workLog, this.all, this.failAt);
  }
}

/**
 * Runs `done()` on the deepest monitor of a `subTask(1)` chain whose monitor at depth `failAt` throws in `doWorked`;
 * returns the error, the `doWorked` log and every `completedWork` as Float32 bits.
 */
function runFailingChain(failAt: number, twin: boolean): unknown {
  if (twin) {
    useTwin();
  }
  const log: unknown[] = [];
  const all: FailingRecorder[] = [];
  let monitor: IElkProgressMonitor = new FailingRecorder(log, all, failAt);
  monitor.begin('root', 1);
  for (let i = 1; i < FAIL_DEPTH; i++) {
    monitor = monitor.subTask(1)!;
    monitor.begin('Processor arrange level', 1);
  }
  let error: string | null = null;
  try {
    monitor.done();
  } catch (e) {
    error = (e as Error).message;
  } finally {
    vi.restoreAllMocks();
  }
  return { error, log, completed: all.map((m) => float32Bits((m as unknown as Internals).completedWork)) };
}

function float32Bits(value: number): number {
  return new Uint32Array(new Float32Array([value]).buffer)[0]!;
}

/** One random step on one monitor; errors (begin when closed, done before begin) are part of the record. */
function step(rnd: () => number, monitor: Recorder, record: unknown[]): void {
  const value = WORK_VALUES[Math.floor(rnd() * WORK_VALUES.length)]!;
  const op = rnd();
  try {
    if (op < 0.35) {
      record.push(['sub', monitor.subTask(value) !== null]);
    } else if (op < 0.55) {
      record.push(['begin', monitor.begin('task', value)]);
    } else if (op < 0.8) {
      monitor.worked(value);
    } else {
      monitor.done();
    }
  } catch (e) {
    record.push(['error', (e as Error).constructor.name]);
  }
}

/** Runs the seed's script on a fresh tree; returns the `doWorked` log, the step record and every `completedWork`. */
function runScript(seed: number, twin: boolean): unknown {
  if (twin) {
    useTwin();
  }
  const rnd = seededRandom(seed);
  const log: unknown[] = [];
  const record: unknown[] = [];
  const all: Recorder[] = [];
  const root = new Recorder(log, all).withMaxHierarchyLevels(MAX_LEVELS[seed % MAX_LEVELS.length]!);
  root.begin('root', WORK_VALUES[Math.floor(rnd() * WORK_VALUES.length)]!);
  const ops = MIN_OPS + Math.floor(rnd() * OPS_SPREAD);
  try {
    for (let i = 0; i < ops; i++) {
      // the newest monitor half of the time, so the chains grow deep
      const monitor = rnd() < 0.5 ? all[all.length - 1]! : all[Math.floor(rnd() * all.length)]!;
      step(rnd, monitor, record);
    }
  } finally {
    vi.restoreAllMocks();
  }
  return { log, record, completed: all.map((m) => float32Bits((m as unknown as Internals).completedWork)) };
}

/** A `subTask(1)` chain of `depth` monitors as `NodeOrderer.orderLevel*` builds it on a path; the deepest is last. */
function chain(depth: number, monitorOf: () => BasicProgressMonitor): IElkProgressMonitor[] {
  const monitors: IElkProgressMonitor[] = [monitorOf()];
  monitors[0]!.begin('root', 1);
  for (let i = 1; i < depth; i++) {
    const m = monitors[i - 1]!.subTask(1)!;
    m.begin('Processor arrange level', 1);
    monitors.push(m);
  }
  return monitors;
}

/** Runs `done()` from the deepest monitor up; returns the `doWorked` log or the error. */
function runChain(depth: number, twin: boolean): { log: unknown[] } | { error: unknown } {
  if (twin) {
    useTwin();
  }
  const log: unknown[] = [];
  const monitors = chain(depth, () => new Recorder(log, []));
  try {
    for (let i = depth - 1; i >= 0; i--) {
      monitors[i]!.done();
    }
  } catch (e) {
    return { error: e };
  } finally {
    vi.restoreAllMocks();
  }
  return { log };
}

const SEEDS = Array.from({ length: TREES }, (_, i) => i + 1);

describe('BasicProgressMonitor.internalWorked explicit loop (AC6, #166)', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it.each(SEEDS)('seed %i: the doWorked sequence and every completedWork equal the recursive twin', (seed) => {
    const expected = runScript(seed, true);
    expect(runScript(seed, false)).toEqual(expected);
  });

  it('the seeded scripts reach parents through the chain', () => {
    // guards the equality cases against scripts that never propagate: some log entry comes from a parent of the
    // monitor whose worked/done started it, so the multi-level path (BasicProgressMonitor.java:258) is exercised
    const propagated = SEEDS.filter((seed) => {
      const { log } = runScript(seed, false) as { log: [number][] };
      return log.some((entry, i) => i > 0 && entry[0] < log[i - 1]![0]);
    });
    expect(propagated.length).toBeGreaterThan(0);
  });

  it.each(Array.from({ length: FAIL_DEPTH }, (_, i) => i))(
    'a doWorked that throws at depth %i of the chain leaves every completedWork as the twin leaves it',
    (failAt) => {
      const port = runFailingChain(failAt, false) as { error: string | null; log: unknown[] };
      // BasicProgressMonitor.java:255-258: one doWorked per monitor from the deepest up, the last at the throwing one
      expect(port.error).toBe(FAIL_MESSAGE);
      expect(port.log).toHaveLength(FAIL_DEPTH - failAt);
      expect(port).toEqual(runFailingChain(failAt, true));
    },
  );

  it(
    `a ${String(DEEP_DEPTH)}-deep subTask chain completes when its deepest monitor is done`,
    () => {
      const port = runChain(DEEP_DEPTH, false);
      expect(port).toHaveProperty('log');
      const log = (port as { log: [number, number, number, boolean][] }).log;
      // BasicProgressMonitor.java:255-258: the deepest done() fills every monitor of the chain with work 1 / 1 * 1,
      // deepest first; the ancestors' own done() then find completedWork == totalWork and report nothing
      expect(log).toHaveLength(DEEP_DEPTH);
      expect(log[0]).toEqual([DEEP_DEPTH - 1, 1, 1, false]);
      expect(log[DEEP_DEPTH - 1]).toEqual([0, 1, 1, true]);
      const twin = runChain(DEEP_DEPTH, true);
      if ('error' in twin) {
        // the recursive twin may overflow the stack; the port must not
        expect(twin.error).toBeInstanceOf(RangeError);
      } else {
        expect(twin).toEqual(port);
      }
    },
    TIMEOUT,
  );

  it(
    `a chain of MAX_STACK_DEPTH + 2 monitors throws RangeError, as the Java StackOverflowError (D7)`,
    () => {
      // A subTask chain cannot be cyclic (each sub-monitor is new), so this is no endless input: it pins the D7
      // convention that the loop counts the activations the Java recursion would hold and stops at the limit.
      const port = runChain(MAX_STACK_DEPTH + 2, false) as { error: Error };
      expectDepthCheck(port.error, 'internalWorked');
    },
    TIMEOUT,
  );
});

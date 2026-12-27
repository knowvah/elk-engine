// SPDX-License-Identifier: EPL-2.0
// What the label and comment processors tell their progress monitor (#194): the task name and the work of `begin`, one
// `done` at the end, and the log line of `CommentPreprocessor`. No layout shows any of it, so a mutant of these calls
// survives every recorded row. The names, the work and the text are those of the Java lines named in the table.
import { describe, expect, it } from 'vitest';
import { addNode } from '../../../../test/helpers/lgraph-builders.js';
import type { ILayoutProcessor } from '../../../core/alg/ILayoutProcessor.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import { LGraph } from '../graph/LGraph.js';
import { LayeredOptions } from '../options/LayeredOptions.js';
import { CommentNodeMarginCalculator } from './CommentNodeMarginCalculator.js';
import { CommentPostprocessor } from './CommentPostprocessor.js';
import { CommentPreprocessor } from './CommentPreprocessor.js';
import { EndLabelPostprocessor } from './EndLabelPostprocessor.js';
import { EndLabelPreprocessor } from './EndLabelPreprocessor.js';
import { LabelDummyInserter } from './LabelDummyInserter.js';
import { LabelDummyRemover } from './LabelDummyRemover.js';
import { LabelDummySwitcher } from './LabelDummySwitcher.js';
import { LabelManagementProcessor } from './LabelManagementProcessor.js';
import { LabelSideSelector } from './LabelSideSelector.js';

class RecordingMonitor extends BasicProgressMonitor {
  readonly calls: string[] = [];

  override begin(name: string, totalWork: number): boolean {
    this.calls.push(`begin ${name} ${String(totalWork)}`);
    return super.begin(name, totalWork);
  }

  override done(): void {
    this.calls.push('done');
    super.done();
  }

  override log(object: unknown): void {
    this.calls.push(`log ${String(object)}`);
    super.log(object);
  }
}

type Case = readonly [java: string, task: string, create: () => ILayoutProcessor<LGraph>];

const CASES: readonly Case[] = [
  ['LabelSideSelector.java:69,93', 'Label side selection (SMART_DOWN)', () => new LabelSideSelector()],
  ['EndLabelPreprocessor.java:77,88', 'End label pre-processing', () => new EndLabelPreprocessor()],
  ['LabelDummySwitcher.java:100,143', 'Label dummy switching', () => new LabelDummySwitcher()],
  ['CommentPreprocessor.java:56,114', 'Comment pre-processing', () => new CommentPreprocessor()],
  ['CommentNodeMarginCalculator.java:49,56', 'Node margin calculation', () => new CommentNodeMarginCalculator()],
  ['CommentPostprocessor.java:55,79', 'Comment post-processing', () => new CommentPostprocessor()],
  ['LabelDummyInserter.java:66,123', 'Label dummy insertions', () => new LabelDummyInserter()],
  ['LabelDummyRemover.java:64,131', 'Label dummy removal', () => new LabelDummyRemover()],
  ['LabelManagementProcessor.java:79,95', 'Label management', () => new LabelManagementProcessor(false)],
  ['EndLabelPostprocessor.java:54,62', 'End label post-processing', () => new EndLabelPostprocessor()],
];

describe('label and comment processors: the progress monitor', () => {
  it.each(CASES)('%s: begins "%s" with one unit of work and is done once', (_java, task, create) => {
    const monitor = new RecordingMonitor();
    create().process(new LGraph(), monitor);
    expect(monitor.calls).toEqual([`begin ${task} 1`, 'done']);
  });
});

/** A graph of two comment boxes and one other node, none of them connected. */
function twoBoxes(): LGraph {
  const graph = new LGraph();
  for (const isBox of [true, false, true]) {
    addNode(graph).setProperty(LayeredOptions.COMMENT_BOX, isBox);
  }
  return graph;
}

describe('CommentPreprocessor: the log line (CommentPreprocessor.java:110-112)', () => {
  it('logs the number of comment boxes when logging is enabled', () => {
    const monitor = new RecordingMonitor().withLogging(true) as RecordingMonitor;
    new CommentPreprocessor().process(twoBoxes(), monitor);
    expect(monitor.calls).toEqual(['begin Comment pre-processing 1', 'log Found 2 comment boxes', 'done']);
  });

  it('does not log when logging is disabled', () => {
    const monitor = new RecordingMonitor();
    new CommentPreprocessor().process(twoBoxes(), monitor);
    expect(monitor.calls).toEqual(['begin Comment pre-processing 1', 'done']);
  });
});

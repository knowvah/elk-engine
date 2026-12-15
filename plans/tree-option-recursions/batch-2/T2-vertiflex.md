<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: vertiflex track (V-BEND)

**Agent:** `claude` (opus). **Budget:** 60 min from spawn (stop 7). **Configurations:** V-BEND path and caterpillar.

## Context

On the base, with `layoutStrategy=BEND`, both shapes overflow at 10,000 on the default stack in
`RelativeXPlacer.recursiveBentlinePlacement`. That is the planning probe; 395 of the 400 captured frames were that
method. `BendEdgeRouter.routeEdges` comes next in the pipeline and was not reached. #67 converted the straight-line
twins of both methods (`recursiveStraightlinePlacement`, `StraightEdgeRouter.routeEdges`), and they are the templates.

## Task

Run the batch-2 loop ([overview](overview.md#the-loop-t2-t3-t4)) for V-BEND. Site notes:

- `recursiveBentlinePlacement` (`RelativeXPlacer.java:295-...`, call `:307`; TS `RelativeXPlacer.ts:172`). Use the same
  frame layout as `StraightFrame` (`RelativeXPlacer.ts:30-35`) with a bent post-order block. That block is
  `bundleChildren`, `computeBentRootMove`, `shiftChildrenAndSetBendHeights`, `setBendHeightsRight`,
  `setBendHeightsLeft`, `updateBentOutlines` and `updateMinMax`, in this order. `childrenSize` is taken once, after the
  loop. Update the class JSDoc sentence "the bent placement's recursion is kept verbatim (TR7)".
- `BendEdgeRouter.routeEdges` (`BendEdgeRouter.java:56-77`, TS `:36-65`): a live iterator per frame, as in
  `StraightEdgeRouter.ts:55-69`. The per-edge step keeps the `EDGE_BEND_HEIGHT` null check and its `TypeError`
  before `createBendPoint`, and pushes the target after it.
- Endless input: a cyclic successor structure that passes `findRoot` (171 vertiflex sweep cases throw
  `StackOverflowError`). Reuse the cyclic fixture of `RelativeXPlacer.explicit-stack.test.ts` /
  `StraightEdgeRouter.explicit-stack.test.ts`, and assert that port and twin both throw `RangeError`.
- Twin effects: the full `dumpVertiFlex` (`test/helpers/vertiflex-replay-dump.ts`), the outlines, the bend points and
  section coordinates as raw bits, the property-key order, and the thrown class and message.

## Read-set

- The two site files and their Java.
- `src/alg/vertiflex/p2relative/RelativeXPlacer.explicit-stack.test.ts` and
  `src/alg/vertiflex/p4edgerouting/StraightEdgeRouter.explicit-stack.test.ts`: the patterns.
- `test/helpers/vertiflex-tree-fixtures.ts` and `test/helpers/vertiflex-replay-dump.ts`.
- `src/alg/vertiflex/VertiFlexVectors.test.ts` and `VertiFlexExtraVectors.test.ts` (the landed replays, read only).

## Write-set

Under `packages/elk-engine/`:

- `src/alg/vertiflex/p2relative/RelativeXPlacer.ts` and the new `RelativeXPlacer.bent.explicit-stack.test.ts`;
- `src/alg/vertiflex/p2relative/RelativeXPlacerBentSteps.ts`, only if a helper must move;
- `src/alg/vertiflex/p4edgerouting/BendEdgeRouter.ts` and the new `BendEdgeRouter.explicit-stack.test.ts`;
- `test/helpers/vertiflex-tree-fixtures.ts` (additive builders only).

## Acceptance criteria

- Given each converted site, when its explicit-stack test runs, then port and twin agree on every effect over at least
  60 seeded trees, and the 15,000-deep case completes (red before the change).
- Given a cyclic successor structure, when the converted site runs, then it throws `RangeError(STACK_OVERFLOW_MESSAGE)`,
  as the twin does.
- Given V-BEND path and caterpillar at `D_oracle`, when probed on the default stack, then both are `ok`.
- Given `npx vitest run packages/elk-engine/src/alg/vertiflex`, when the track ends, then every landed test passes
  unchanged.

**Observability:** N/A. **Rollback:** Reversible.

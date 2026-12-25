// SPDX-License-Identifier: EPL-2.0
// One shard of the phase sweep; the sweep and the reason for the split are in test/helpers/layered-phase-sweep-shard.ts.
import { describePhaseSweepShard } from '../helpers/layered-phase-sweep-shard.js';

describePhaseSweepShard(1);

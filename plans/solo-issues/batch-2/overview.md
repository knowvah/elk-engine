<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: #211

Writes: the ten layered recorders under `tools/vectors/`, one shared source directory there, `java-program.sh`, its tests, and
the docs that describe multi-file recorders.

1. Save the before side: refs, and `results.jsonl` of the eight recorder sweeps (compound, labels, loops, order, phase,
   pipeline, placement, routing), made by the base code.
2. Compare the ten `Dump` and `Encoder` copies again, with their surroundings (constants, helpers they call), and journal
   each difference as intended or drift.
3. Share the source. Differences become constructor options.
4. Given the shared source, when all recorders and the eight sweeps run cold, then every file is byte-identical.
5. Given a change to the shared source, when a salt or stamp is computed, then it moves (test in `test/vectors`).

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: ELK pin move 8bca22f4 → 6949e704 (issue #248, 2026-12-22/23)

Planning-time notes are in `elk-pin-move-6949e704-planning.md`. Runbook: `docs/architecture/elk-upgrade.md`. Journal:
`plans/elk-pin-move-6949e704/decision-journal.md`.

## Observation: running the tests finds assertion sites that reading misses

- **Context**: D4.2, the list of hand-written expectations the new Java contradicts.
- **Finding**: planning named four test files by reading. The ports turned twelve entries in nine files red: overlap counts
  (`RectangleStripOverlapRemover`), a spore layout (#1269), the `run` argument and the movement of a compaction run (#1253), a labelled
  chain's cuts (#1245) and a side effect on a graph property (#1280) came up only by running.
- **Impact**: ask for the ruling early with the list "so far", and send the full list with old and new values as soon as the port is green
  apart from it. The commit waits for that answer.
- **Confidence**: High

## Observation: the machine sleeps under a detached job

- **Context**: the first `elkj` lane, 8 h 10 min instead of 5.8 h.
- **Finding**: `nohup` keeps no assertion against idle sleep; macOS slept about 2 h in all, once out of "dark wake" with the lid open.
  `caffeinate -i -s -w <pid>` tied to a process that lives as long as the mission ends it.
- **Impact**: start it before the first long job, tied to the session's process and not to a poll.
- **Confidence**: High

## Observation: overlays on the old oracle predicted the sweep after the move

- **Context**: triage of 136 changed loops cases.
- **Finding**: #147 had run the loops sweep with the classes of #1271, #1253 and #1245 laid over the old oracle. Its counts per throw site and of
  `NaN` rows equal the sweep at the new pin exactly.
- **Impact**: for a fix that is merged but not in the pin, an overlay run gives the triage before the move.
- **Confidence**: High

## Observation: an upstream fix can narrow a defect instead of ending it

- **Context**: knowvah/elk#32 (fixed by #1277), #1230 (fixed by #1231).
- **Finding**: the issue's own repro lays out, but the corpus still holds a case of each class: a port without an edge (knowvah/elk#74) and an inside
  self loop on one side (knowvah/elk#73, new with #1231). A closed fork issue does not say that its corpus case went green.
- **Impact**: after a move, look up each corpus case an issue names, not only its repro.
- **Confidence**: High

## Observation: restored asserts need the whole suite, not the ported directory

- **Context**: D7, `ThresholdStrategy.java:395`, `:403`.
- **Finding**: the asserts looked safe after the fix of knowvah/elk#29 and the tests of the changed directories passed. Five tests in another
  directory (`AlternatingLayerUnzipperSites`) then failed: a second cause (knowvah/elk#55) violates the same asserts.
- **Impact**: run `src/` as a whole before a restored assert is called done.
- **Confidence**: High

## Observation: `JsonExporter`'s short option names depend on the classpath

- **Context**: `elk-force-disco/stress--epsilon-0.5.json` changed without a Java change.
- **Finding**: the exporter writes the shortest suffix that is unique in the registry. Adding a bundle with `…graphviz.epsilon` to the oracle's
  classpath turned `epsilon` into `stress.epsilon`.
- **Impact**: a golden can change when the harness registers another bundle; compare with that jar left out before looking for a Java cause.
- **Confidence**: High

## Observation: a pin move leaves Java line citations half renumbered

- **Context**: the code review of the #248 commit.
- **Finding**: 55 `:N` citations of changed Java files still had the old line, many of them bare (`:750`) after a renumbered `<Name>.java:N` on the same
  line. No test reads them. A script found them: it tracks the last file named, maps N through the hunks of `git diff -U0 <old> <new>`, and
  prints the text of the Java line on both sides.
- **Impact**: after a move, audit bare citations as well as named ones (#264, item 8).
- **Confidence**: High

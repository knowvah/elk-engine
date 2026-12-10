<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: layered-port-alignment-default (issue #142)

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-09. Each decision lists the options it rejected and the evidence, so
the maintainer can audit it. The maintainer's comment on #142 settles whether to report. These decisions settle where
and how.

### D1

**Report on `knowvah/elk` as a new issue, citing eclipse-elk/elk#104, #232 and #247 as history.**

- Evidence (searched at planning, `gh issue list --state all --search` for "portAlignment default",
  `PORT_ALIGNMENT_DEFAULT`, "port alignment JUSTIFIED", "NodeContext getPortAlignment"):
  - knowvah/elk: no match.
  - eclipse-elk/elk#232 "Wrong Default PortAlignment" (closed 2017-09-13): the same symptom, layered's declared default
    ignored in favour of the core one. Closed by changing the core default to JUSTIFIED to match layered.
  - eclipse-elk/elk#247 (closed 2017-09-14) and its commit `3982275e` ("Core: Add new DISTRIBUTED port alignment.
    #247"): the core default moved JUSTIFIED → DISTRIBUTED; `Layered.melk` stayed JUSTIFIED. That reopened #232's
    mismatch. #247 says of DISTRIBUTED: "Make this the default, too."
  - eclipse-elk/elk#104 "Algorithm-specific layout option defaults" (open): the general class. An `*Options` property
    carries the algorithm default only for code that reads through it; shared code reads `CoreOptions`.
- Rejected: comment on eclipse-elk#104 or reopen #232. The queue policy forbids filing anything on `eclipse-elk`, and
  the maintainer said to raise it locally first.
- Rejected: point at #104 and file nothing (the #1211 precedent). #104 names no option, no repro and no site. The
  maintainer ruled for a report, and #232/#247 show a concrete regression the fork queue can fix and test on its own.
- Consequence: the issue says it is a concrete instance of #104 and a regression of #232 by `3982275e`.

### D2

**State the mechanism as fact; suggest a fix direction without choosing it.**

- Evidence: `NodeContext.java:205-240` falls back to `node.getProperty(CoreOptions.PORT_ALIGNMENT_DEFAULT)`, whose
  default is DISTRIBUTED (`Core.melk`, since `3982275e`). In non-test Java, that line is the only reader of
  `PORT_ALIGNMENT_DEFAULT` (grep at planning; T1 confirms with `ast-grep` plus a positive control). On the oracle, a
  node with two EAST ports puts them at y 24 and 52 with no option, and at 0 and 76 with node-level
  `portAlignment.default: JUSTIFIED` (planning run, candidate repro in T1). Only `Layered.melk` declares a
  non-core `portAlignment` default among the `.melk` files.
- Suggested direction for the issue, labelled a suggestion: set `Layered.melk:144` to DISTRIBUTED. Layouts don't
  change, only the metadata and the generated docs, and it matches #247's intent. The alternative, making layered's
  sizing read `LayeredOptions.PORT_ALIGNMENT_DEFAULT`, changes every layered layout that sets no alignment. The fork
  session decides.
- Rejected: label the mechanism a hypothesis. The source line and the two oracle runs prove it. If T1's
  instrumentation disagrees, stop 3 applies.
- The "Checked" and "Not checked" lists hold: Eclipse's `LayoutConfigurationManager` (`core.service`, out of scope)
  reports algorithm defaults to the UI through `LayoutAlgorithmData.getDefaultValue`, so the layout view may show
  JUSTIFIED. That is not checked (no Eclipse runtime). Other `supports X = Y` defaults read through `CoreOptions` are
  not audited (#104's class).

### D3

**No new elk-engine test.**

- Evidence: R2 step 1 is "keep the port verbatim and pin the behaviour as usual". `layered-pipeline.json` already pins
  it at `LABEL_AND_NODE_SIZE_PROCESSOR`: `scenarios/PortAlignment/default/{JUSTIFIED,DISTRIBUTED}/ports`,
  `north/BEGIN/ports` (east side unset) and `PortBorderOffset/north-south/plus5/ports` (#142's table).
- Rejected: a new vector or golden for the minimal repro. It would duplicate those rows, and AD-13 makes every new
  expected value a frozen one for no new evidence. T1 may lay the repro out through the port in scratch to show that
  the port reproduces it, journaled, not committed.

### D4

**#142 stays open with a comment; labels unchanged.**

- Evidence: the queue's `--branch` rule puts `Refs: #142` in the footer, and the issue closes when the branch merges.
  Precedent: `threshold-space-diagnosis` T3 commented on #128 and did not close it.
- Rejected: close #142 now. The commit is not on `main`.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# vector-cache-key: planning observations (2026-12-10)

## Observation: most whole-program recorders read files the inputs digest never covered

- **Context**: a read-only survey of the 44 `vc_run` programs at `2ab3cbb3`, plus a literal grep per program, while
  planning #183.
- **Finding**: the digest covers `tools/vectors/`, `test/corpus/elkt-curated/` and `test/corpus/elkj-curated/`. But
  the ten layered recorders read `test/golden/inputs/**` through `repo:` sha tables and prefix literals such as
  `"test/golden/inputs/"`. `LastUlpVectors` reads `test/golden/inputs/tests/layered/splines/sloppy_overlaps_2.elkt`.
  Disco, force, mrtree, radial, spore, topdownpacking and vertiflex read `test/corpus/generated/*.json`. Only
  `LayeredFramework`, `NodeMicroLayout`, `LayeredSite` and `RectPacking` read `test/corpus/elkt-curated/`. Only
  `ElkjRoundTripVectors`, a row program, reads `test/corpus/elkj-curated/`. `NodeMicroLayout`, `RectPacking` and
  `LayeredCompound` also read `$ELK_MODELS_DIR`.
- **Impact**: `vc_run_whole` returns on a hit before the program runs, so its own sha-table check (`verifyTable`) is
  skipped. A changed golden input therefore goes unnoticed on a warm run. Per-program declarations close that for
  in-package files.
- **Confidence**: Medium (the survey listed table-driven reads at prefix level; T2's fitness test is the bar)

## Observation: survey of reads per program (starting point for T2)

- **Context**: the same survey. Every entry is relative to `packages/elk-engine/`.
- **Finding**:
  - `none`: AlgCommon, DotJdk, MrTreeUnit, NodespacingSite.
  - Lexers: `tools/vectors/{dot,elkj,elkr,elkt}-lexer-cases.txt`.
  - Scenario dirs: Comment `comment-scenarios`; DotImport `dot-import-scenarios`; DotParse and DotWrite
    `dot-parse-scenarios` + `dot-graphviz-output`; DotExport `dot-export-scenarios` (incl. `layout/`) +
    `dot-graphviz-output`; ElkjParse and ElkjInverse `elkj-parse-scenarios`; ElkjValidate `elkj-validate-scenarios`;
    ElkrGenerate, ElkrParse and ElkrValidate their `elkr-*-scenarios`; ElktParse, ElktValidate and ElktWrite their
    `elkt-*-scenarios` (all under `tools/vectors/`).
  - `test/corpus/generated/`: Disco `disco-components-small.json`; Force `force-graph-small.json`; MrTree
    `mrtree-tree-small.json`; Radial `radial-tree-small.json`; Spore `sporeOverlap-graph-small.json` and
    `sporeCompaction-graph-small.json`; TopdownPacking `topdownpacking-hierarchy-small.json`; VertiFlex
    `vertiflex-tree-small.json`.
  - `test/golden/inputs/`: Compound, Labels and Loops (a bare `INPUTS = "test/golden/inputs/"` prefix); Order, Phase,
    Pipeline, Placement and Routing (`realworld/ptolemy/`, `tests/layered/`, `tickets/layered/`, plus
    `order/realworld/ptolemy/` and `pipeline/realworld/ptolemy/hierarchical/`); LastUlp (one file, plus
    `tools/vectors/last-ulp-inputs.txt`).
  - Mixed: LayeredFramework walks `test/corpus/elkt-curated`, `test/golden/inputs/tickets/core` and
    `test/golden/inputs/realworld`. NodeMicroLayout walks `test/corpus/elkt-curated` and
    `test/golden/inputs/tickets/core`. LayeredSite reads two files under `test/corpus/elkt-curated/`. RectPacking reads
    two files under `test/corpus/elkt-curated/examples/user-hints/interactive-constraints/`.
- **Impact**: T2 starts from this and checks each one with the fitness test.
- **Confidence**: Medium

## Observation: oracle jars register metadata providers through ServiceLoader

- **Context**: weighing #179's per-script jar filter.
- **Finding**: `unzip -l` on the oracle's `alg.layered` and `graph.text` jars lists
  `META-INF/services/org.eclipse.elk.core.data.ILayoutMetaDataProvider`. (#179 found none in the `alg.graphviz.dot`
  jar.)
- **Impact**: a jar on the classpath can change the algorithms and options a recorder sees without the recorder naming
  its classes. So "the jars a script loads" cannot be read from the script's source.
- **Confidence**: High

## Observation: output-changing environment variables the cache key does not see

- **Context**: the same survey.
- **Finding**: `*_FILTER`, `MRTREE_ONLY`, `MRTREE_FILE`, `*_CAP_MB` and `*_UNPINNED` (through `JAVA_TOOL_OPTIONS`) change
  a recorder's output, and none is salted. `radial-vectors.sh` turns the cache off for `RADIAL_UNPINNED=1`.
  `disco-vectors.sh:16` only advises pairing `DISCO_UNPINNED=1` with `ELK_VECTORS_CACHE=off`.
- **Impact**: an evidence run with one of these must set `ELK_VECTORS_CACHE=off`. D6 files one follow-up.
- **Confidence**: Medium (from the survey; T5 verifies each line before filing)

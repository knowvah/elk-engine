<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: markers on the 42 whole programs, and the fitness test

## Context

[D2](../decisions.md#d2) (what to declare), [D3](../decisions.md#d3) item 2 (the fitness test). The planning survey is
in `.agent-notes/vector-cache-key-planning.md`. Treat it as a claim: the fitness test is the bar, and where they
disagree, read the source.

## Write-set

- `packages/elk-engine/test/architecture/vector-cache-inputs.fitness.test.ts` (create)
- The entry file `packages/elk-engine/tools/vectors/<Name>.java` of each of these 42 programs (a marker comment only,
  placed in the header comment block). This list is the inventory at planning:
  `AlgCommonVectors CommentVectors DiscoVectors DotExportVectors DotImportVectors DotJdkVectors DotLexerVectors
  DotParseVectors DotWriteVectors ElkjInverseVectors ElkjLexerVectors ElkjParseVectors ElkjValidateVectors
  ElkrGenerateVectors ElkrLexerVectors ElkrParseVectors ElkrValidateVectors ElktLexerVectors ElktParseVectors
  ElktValidateVectors ElktWriteVectors ForceVectors LastUlpVectors LayeredCompoundVectors LayeredFrameworkVectors
  LayeredLabelsVectors LayeredLoopsVectors LayeredOrderVectors LayeredPhaseVectors LayeredPipelineVectors
  LayeredPlacementVectors LayeredRoutingVectors LayeredSiteVectors MrTreeUnitVectors MrTreeVectors
  NodeMicroLayoutVectors NodespacingSiteVectors RadialVectors RectPackingVectors SporeLayoutVectors
  TopdownPackingVectors VertiFlexVectors`
- `plans/vector-cache-key/decision-journal.md` (append)

## Read-set

- Each program's entry and `tools/vectors/<Name>/` helpers. Find the read sites by grep, not by whole-file reads:
  `Path.of(args[1]`, `REPO.resolve`, `Files.(walk|list|read`, `"test/`, `repo:`.
- `packages/elk-engine/test/architecture/elk-pin.fitness.test.ts:26-60` (how it finds `vc_run` scripts)
- The 28 `vc_run` scripts' `PROGRAM=` lines and `programs()` functions

## Steps

1. **Red.** Write the fitness test per D3 item 2, including the negative case for the gap checker on synthetic text.
   Run it, and journal that it finds 42 programs and 42 missing markers.
2. Add the markers. Typical shapes, all checked against source:
   - lexer programs: `tools/vectors/<lang>-lexer-cases.txt`;
   - scenario programs: their `tools/vectors/<…>-scenarios` directory, plus `tools/vectors/dot-graphviz-output` for
     `DotParse`, `DotWrite` and `DotExport`;
   - `ElkjInverse` and `ElkjParse`: `tools/vectors/elkj-parse-scenarios`;
   - table-driven layered recorders: the `test/golden/inputs` subtrees their `repo:` tables and prefix literals name.
     A bare `"test/golden/inputs/"` literal needs `test/golden/inputs`;
   - `LayeredFramework`, `NodeMicroLayout`, `LayeredSite`, `RectPacking`: their `test/corpus/elkt-curated` reads
     (directory or files), plus `test/golden/inputs/...` where read;
   - tree and packing recorders: their `test/corpus/generated/<file>.json`;
   - `AlgCommon`, `DotJdk`, `MrTreeUnit`, `NodespacingSite`: `none`, if the fitness test agrees.
3. Green: the fitness test passes. Then run `npx vitest run test/vectors test/architecture`.
4. Smoke, cheap and with no ref compare yet: `ELKT_VECTORS_LIST=1 tools/vectors/elkt-vectors.sh x` lists the same 4
   programs. Then run `tools/vectors/elkt-vectors.sh "$(mktemp -d)"` once under the load gate. Every program prints
   `recorded` and none is refused (about 6 s cold). Journal it.
5. Journal each program's declaration in one table (program → paths), and every place where the survey was wrong.
   Commit (temporary): `fix(vectors): declare each recorder's data inputs`.

## Acceptance criteria

- Given the 42 whole programs, when the fitness test runs, then each carries a marker, every declared path exists, and
  no literal or `repo:` token in its sources falls outside its declaration.
- Given synthetic sources with an undeclared `"test/corpus/x.json"` literal, when the checker runs, then it names that
  literal and the program.
- Given the edited tree, when `elkt-vectors.sh` runs into a scratch directory, then no program is refused.
- Given `git diff <T1 commit> -- 'packages/elk-engine/tools/vectors/*.java'`, then only added comment lines appear.

## Observability

N/A: comments and a test.

## Rollback

Reversible: revert the commit.

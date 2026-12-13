<!-- SPDX-License-Identifier: EPL-2.0 -->

# oracle-nan-exceptions (issue #147)

## Observation: the port-versus-oracle hash hides NaN rows

- **Context**: Counting the `NaN` layouts of the loops sweep.
- **Finding**: #56 lists 23 rows. They are only those whose hash differed by the sign bit of a `NaN`. Where both sides print the same
  `NaN`, the sweep reports "ok". A scan of the outputs finds 49 in the 2,737 whole-model cases, and 45 more in the 336 `level` cases
  (a port y from knowvah/elk#44: a `level` case starts with a 0×0 node). `LOOPS_SWEEP_DUMP_DIR` and `LOOPS_SWEEP_ONLY` write the
  outputs of many cases in one run; a `NaN` is the hex word `7ff8000000000000` there.
- **Impact**: To find broken layouts, scan the output for non-finite numbers. A green sweep does not mean finite coordinates.
- **Confidence**: High

## Observation: folded comment boxes are back before the horizontal compactor

- **Context**: Why one comment box gives a `NullPointerException` under `EDGE_LENGTH`.
- **Finding**: `CommentPreprocessor` takes a box with one edge out of the graph. `CommentPostprocessor` puts it back, with its edge, after
  phase 5, and `HorizontalGraphCompactor` runs later in the same slot.
- **Impact**: "The preprocessor removes it" does not hold for a processor after phase 5. Dump the graph after each processor before
  writing a claim about order; a wrong one had to be corrected in knowvah/elk#47.
- **Confidence**: High

## Observation: what a fix hides

- **Context**: Trying the known upstream fixes on the failing cases.
- **Finding**: eclipse-elk/elk#1253 makes `213_componentsCompaction` finite without touching its cause: its fallback gives the pass up, and
  the node becomes 144×174 where a fix of the cause gives 95×199. Fixing knowvah/elk#52 alone turns its exception into the `NaN`
  of knowvah/elk#51.
- **Impact**: "The symptom is gone with patch X" is not a diagnosis. Compare the layout, and run one isolating change per cause.
- **Confidence**: High

## Observation: .elkt details when writing repros

- **Context**: Shrinking graphs to `.elkt`.
- **Finding**: `port.side` must be written `^port.side` (`port` is a keyword). `layout [ … ]` must come before the properties of a node.
  `wrapping.cutting.cuts` cannot be set from text, only by API.
- **Impact**: A case that needs `wrapping.cutting.cuts` has no text repro.
- **Confidence**: High

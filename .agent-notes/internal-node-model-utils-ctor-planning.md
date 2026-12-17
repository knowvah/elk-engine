<!-- SPDX-License-Identifier: EPL-2.0 -->

# internal-node-model-utils-ctor: planning notes

## Observation: an ast-grep rule enumerates throwing constructors in the Java

- **Context**: applying the queue's "fix the class" rule to #180 (a hidden constructor whose `throw` the port dropped).
- **Finding**: the rule `kind: constructor_declaration` / `has: {kind: constructor_body, has: {kind: throw_statement,
stopBy: neighbor}}` (language java), run with `ast-grep scan -r` over `git -C ~/git/knowvah/elk archive 8bca22f4 plugins`
  unpacked in `$TMPDIR`, finds exactly SplinesMath, LGraphAdapters and ElkGraphAdapters. The same rule over the unpacked p2
  source jars, filtered to class names with a `src/` file, finds InternalNodeModelUtils and gson Streams.
- **Impact**: a later audit of the LGraphAdapters/ElkGraphAdapters sites can rerun it as the enumeration and positive control.
- **Confidence**: High

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Probes run at planning (2026-12-12)

JDK 21.0.1, oracle jars `8bca22f4` + patches 0001-0004. Every case gave the same output with and without `-ea`.

| File | Shows |
| ---- | ----- |
| `Probe.java` | a layout run of each `graphs/*.elkt`, with the exception and its ELK frames |
| `Direct.java` | the sites only a direct call reaches: B2-B7, B10, B28, B29, the cut elements (C7), C1 |
| `Controls.java` | added by T2: what the states of `Direct.java` give once the properties are set (edges, `CYCLIC`, y positions) |
| `Spacing.java` | added by T3: C1, an individual spacing whose key holds null gives the default |
| `Visitor.java` | added by T3: B38 and B39, the place of the exception and the state of the nodes after it |
| `Bk.java` | `BKCompactor.java:142` on a hand-built alignment with crossing blocks |
| `Bundles.java`, `graphs-bundles/*.elkt` | added by T5: the sites of the other bundles. It also registers VertiFlex and Force, and sets `topdown.sizeApproximator` on the first child of `td-*` (`COUNT_CHILDREN`) and `tl-*` (`LOOKAHEAD_LAYOUT`), since the text format rejects the option |
| `port-bundles.mts` | added by T5: the same graphs on the port, run like `port.mts` |
| `graphs-fork/*.elkt` | added by T7: the smallest graphs of the fork issues, run with `Probe.java` (the top-down one too) |
| `Forbidden.java` | added by the review: a null in `WRAPPING_VALIDIFY_FORBIDDEN_INDICES` (`GraphStats.java:311`), and the array after the throw |
| `graphs-review/part110-only.elkt` | added by the review, run with `Probe.java`: only `PartitionPreprocessor.java:110` can throw its message |
| `port.mts` | the same graphs on the port: `PKG=$PWD npx tsx <copy> <graphs>` from `packages/elk-engine/` |

The Java files are throwaway: unformatted, and they repeat each other's helpers so that each runs alone. Copy one into its
own directory under `$TMPDIR` before running it. The classpath is that of the oracle harness (the jars of `oracle-build.json` plus
`THIRD_PARTY`). `run.sh` has no option to print it, so call its function without its last line; from the repository root, in
bash:

```bash
CP=$(bash -c 'eval "$(sed -e "s|^ROOT=.*|ROOT=$PWD/packages/elk-engine|" -e "\$d" packages/elk-engine/tools/oracle/run.sh)"; build_classpath')
java [-ea] -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 -cp "$CP" <copy of File.java> plans/layered-null-unboxing/probes/graphs/*.elkt
```

`port.mts` and `port-bundles.mts` run in `packages/elk-engine/`, so there the graphs are `../../plans/…`.

In `.elkt`, `port` is a keyword: write `^port.index` and `^port.side`. `layout [ … ]` comes first in an element.

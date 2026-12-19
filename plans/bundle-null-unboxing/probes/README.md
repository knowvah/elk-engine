<!-- SPDX-License-Identifier: EPL-2.0 -->

# Probes: bundle-null-unboxing

| File | Shows |
| ---- | ----- |
| `nonnull.mjs` | search 5 of D3: every `expr!` in `src/` that makes a nullable number or boolean into a plain one, as `INDEX` or `OTHER`, with file, line, text, and the array's type for `INDEX`. From the repository root: `node plans/bundle-null-unboxing/probes/nonnull.mjs packages/elk-engine`. It uses the TypeScript 6 of `tools/typedoc` (the root's TypeScript 7 has no such API); `npm run docs:api` installs it. At planning: 308 `INDEX`, 25 of them on `(number \| null)[]`, and 106 `OTHER`. After T5, which removed 18 of the `!`: 299, 17 and 97 |
| `unboxings.py` | search 6, added by T3: every unboxing in the byte code of the oracle jars, with file, line, method and the instruction that gives the box; `--lambdas` lists the ones that the lambda metafactory adds at run time. From the repository root: `python3 plans/bundle-null-unboxing/probes/unboxings.py [bundle …]`, with a bundle as `alg.vertiflex` or in full |
| `citations.py` | added by the review: each row of `unboxings.py` that is no property read is cited in `../unboxing-collections.md`. `… unboxings.py \| python3 plans/bundle-null-unboxing/probes/citations.py` prints 477 boxes, 0 not cited |
| `Lookups.java`, `port-lookups.mts` | added by T3: the rows C1-C6 of `../unboxing-collections.md` and their controls, on the JVM and in the port. Same output with `-ea` |
| `Weights.java` | added by T4: row C7, `NaiveMinST` with cost functions that move the edge they measure, and controls. Same output with `-ea` |
| `Adapters.java` | added by T1: E1, E2 and E3 by direct calls on `LGraphAdapters`, for each side and kind of port constraints, with the offset `null` and 3. Same output with `-ea` |
| `YPlacer.java` | added by T2: E6, `NodeYPlacer.process` alone, with the `y` of both nodes after it. Same output with `-ea` |

The graphs and the JVM and port runners for E1-E7 are in `plans/layered-null-unboxing/probes/` (`Bundles.java`, `port-bundles.mts`,
`graphs-bundles/`); its README gives the classpath recipe. T1-T4 add their Java probes here. They are throwaway: copy one into its own
directory under `$TMPDIR` before running it.

## Running them {#running}

Run with JDK 21.0.1, Node 26.3.1 and Python 3.13. The oracle jars come from `tools/oracle/build.sh`. The four Java probes take no argument. From
the repository root, in bash:

```bash
CP=$(bash -c 'eval "$(sed -e "s|^ROOT=.*|ROOT=$PWD/packages/elk-engine|" -e "\$d" packages/elk-engine/tools/oracle/run.sh)"; build_classpath')
probe() { mkdir -p "$TMPDIR/$1" && cp "plans/bundle-null-unboxing/probes/$1.java" "$TMPDIR/$1/" &&
  (cd "$TMPDIR/$1" && java ${2-} -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 -cp "$CP" "$1.java"); }
probe Lookups > "$TMPDIR/jvm.txt"          # the same for Weights, Adapters, YPlacer; a second argument -ea turns assertions on
(cd packages/elk-engine && npx tsx ../../plans/bundle-null-unboxing/probes/port-lookups.mts) > "$TMPDIR/port.txt"
```

Both lists print `name | result`, with the first two places after an `@`. To compare them, drop the places, the class name and the `.0`
of a Java double; the two are then equal, 65 rows each:

```bash
norm() { sed -E 's/ @( [^ ]+)*$//; s/java\.lang\.NullPointerException/TypeError/; s/([0-9])\.0( |$)/\1\2/g' "$1"; }
diff <(norm "$TMPDIR/jvm.txt") <(norm "$TMPDIR/port.txt")
```

`Weights.java` has no port runner: `NaiveMinST.test.ts` pins its rows "moves" and "moves the first of two".

| Rows of the probe | Rows of `../unboxing-collections.md` |
| ----------------- | ------------------------------------ |
| `Lookups` K1, K2 | C1, C2 |
| `Lookups` K3 `layoutSize`, `calculateDelta`, `shiftBlock`, `getMinY`, `getMaxY`, `checkSpace…` | C3; `layoutSize aligned+compacted` is C5 |
| `Lookups` K3 `threshold root`, `threshold last` | C4 |
| `Lookups` K5 | C6 |
| `Weights` "moves, two edges", "moves, three edges" | C7 |

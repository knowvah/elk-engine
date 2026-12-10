<!-- SPDX-License-Identifier: EPL-2.0 -->

# Fork issue: layered `portAlignment.default` (issue #142, T1/T2)

Evidence for the `knowvah/elk` issue that ruling R2 sends this case to. All oracle runs are
`packages/elk-engine/tools/oracle/run.sh <outDir> <file>.elkt` on `~/git/knowvah/elk-oracle` (`8bca22f4` plus
patches 0001-0004, built 2026-11-25T00:05:58Z, JDK 21.0.1, macOS arm64), on 2026-12-09.

## Minimal repro

```
node m {
    layout [ size: 100, 80 ]
    port e1
    port e2
}
```

The output's root resolves to `Layout Algorithm: org.eclipse.elk.layered` (the default algorithm), so the repro needs
no `algorithm:` line.

| Run                                              | `e1` (x, y)       | `e2` (x, y)       |
| ------------------------------------------------ | ----------------- | ----------------- |
| unset                                            | (-0.0, 53.333333) | (-0.0, 26.666667) |
| node `portAlignment.^default: DISTRIBUTED`       | (-0.0, 53.333333) | (-0.0, 26.666667) |
| node `portAlignment.^default: JUSTIFIED`         | (-0.0, 80.0)      | (-0.0, 0.0)       |
| root `portAlignment.^default: JUSTIFIED` instead | (-0.0, 53.333333) | (-0.0, 26.666667) |

Both ports get side WEST from layered (no side was given, no edges), and the west side orders them bottom to top. The
unset run equals the node-level DISTRIBUTED run and differs from the node-level JUSTIFIED one. Set on the root graph,
the option does nothing: `portAlignment.default` targets nodes, and `NodeContext` reads it from the node.

Sibling repros, all agreeing (unset = DISTRIBUTED ≠ JUSTIFIED):

- the planning candidate, `algorithm: layered`, `portConstraints: FIXED_SIDE`, two 4 × 4 `EAST` ports: y 24, 52 unset
  and DISTRIBUTED; y 0, 76 JUSTIFIED;
- the same with 0 × 0 ports: y 26.666667, 53.333333 unset and DISTRIBUTED; y 0, 80 JUSTIFIED;
- `FIXED_SIDE` with two `NORTH` ports: x 33.333333, 66.666667 unset; x 0, 100 JUSTIFIED.

## Shrink record

Each step ran unset, with node-level JUSTIFIED and with node-level DISTRIBUTED (`s-<step>-{U,J,D}.elkt` in
`$TMPDIR/p142/`). "Agree" means the unset run equals the JUSTIFIED run, the passing condition.

| Removed from the candidate                          | Result                                                                                   |
| --------------------------------------------------- | ---------------------------------------------------------------------------------------- |
| port sizes (`layout [ size: 4, 4 ]`)                | still differs: unset 26.666667, 53.333333; JUSTIFIED 0, 80                               |
| `portConstraints: FIXED_SIDE`                       | still differs: ports go WEST; unset 53.333333, 26.666667; JUSTIFIED 80, 0                |
| `algorithm: layered`                                | still differs (layered is the default algorithm)                                         |
| both `^port.side: EAST`                             | still differs (as the line above)                                                        |
| one port's side only                                | agree: the ports land on two sides, one each, and a lone port is centred (y 40) by both |
| the node size (`layout [ size: 100, 80 ]`)          | agree: a 0 × 0 node puts every port at (0, 0) under both                                 |
| one port                                            | agree: a lone port is centred (y 40) under both                                          |
| the node                                            | no ports left: nothing to place                                                          |

So the minimal graph keeps the node, its size and two ports. Removing any of them makes the two runs agree.

## Port check (D3)

The same graphs laid out through the port (`ElkGraphText.load` plus `RecursiveGraphLayoutEngine` with
`LayeredMetaDataProvider` registered, scratch script `$TMPDIR/p142/port-run.ts`, not committed) give the oracle's
coordinates exactly (difference 0, inside AD-4's 1e-6) for the minimal graph unset, JUSTIFIED, DISTRIBUTED and root
JUSTIFIED, the two `NORTH` runs and the 4 × 4 `EAST` runs. The oracle prints the west ports' x as `-0.0`; the port's
dump went through `JSON.stringify`, which prints `-0` as `0`, so the sign of zero was not compared.

## Reader proof (D2)

`ast-grep --lang java` over `~/git/knowvah/elk/plugins/*/src` (non-generated source) and `~/git/knowvah/elk/test`:

- `PORT_ALIGNMENT_DEFAULT` (bare identifier): one hit,
  `plugins/org.eclipse.elk.alg.common/src/org/eclipse/elk/alg/common/nodespacing/internal/NodeContext.java:237`,
  `alignment = node.getProperty(CoreOptions.PORT_ALIGNMENT_DEFAULT);`. None in `test/`. So nothing reads
  `LayeredOptions.PORT_ALIGNMENT_DEFAULT`.
- Positive control `PORT_ALIGNMENT_NORTH`: hits `NodeContext.java:211` and `:212`. In `test/`, the control
  `LayeredOptions` has 950 hits, and no file there mentions `PortAlignment` or `portAlignment` (`grep -r`).
- The pattern `$X.PORT_ALIGNMENT_DEFAULT` matches nothing, and neither does its control `$X.PORT_ALIGNMENT_NORTH`: in
  ast-grep's Java grammar a metavariable before `.` does not match a type-name qualifier. The bare identifier is the
  pattern that works, and its control hits.
- Generated source (the oracle worktree's `src-gen`, `grep`): `LayeredOptions.java:596`
  `PORT_ALIGNMENT_DEFAULT_DEFAULT = PortAlignment.JUSTIFIED`, `:601-603`
  `PORT_ALIGNMENT_DEFAULT = new Property<PortAlignment>(CoreOptions.PORT_ALIGNMENT_DEFAULT, PORT_ALIGNMENT_DEFAULT_DEFAULT)`,
  and `:1517-1521` `registry.addOptionSupport("org.eclipse.elk.layered", "org.eclipse.elk.portAlignment.default",
  PORT_ALIGNMENT_DEFAULT_DEFAULT)`. `CoreOptions.java:981` `PORT_ALIGNMENT_DEFAULT_DEFAULT = PortAlignment.DISTRIBUTED`.
- Among the `.melk` files, only `Layered.melk:144` declares a `portAlignment` default other than the core one.

## History

From `git -C ~/git/knowvah/elk log` (`-L`, `-S`, `--follow`), one line per sha:

- `3090bc47` (2016-01-29, "Implemented meta data language using Xbase"): `Layered.elkm` declares
  `supports org.eclipse.elk.portAlignment = PortAlignment.JUSTIFIED`; `Core.elkm` defaults to JUSTIFIED too.
- `cd96e195` (2016-11-10, #88): `.elkm` renamed to `.melk`.
- `7fc5a122` (2017-04-23, "Core: New node size calculation and port placement code (#174)"): adds `NodeContext`
  (`core/util/nodespacing/internal`) with the fallback to `CoreOptions.PORT_ALIGNMENT_BASIC`, and moves the core
  default JUSTIFIED → CENTER.
- `74374701` (2017-09-13, "Core: Change default port alignment to JUSTIFIED. #232"): core default CENTER → JUSTIFIED,
  matching layered again (eclipse-elk/elk#232).
- `6ee85d04` (2017-09-14, "Core: Renamed two layout options."): `portAlignment.basic` → `portAlignment.^default` in
  `Core.melk`, `Layered.melk` and `NodeContext`.
- `3982275e` (2017-09-14, "Core: Add new DISTRIBUTED port alignment. #247"): core default JUSTIFIED → DISTRIBUTED
  (eclipse-elk/elk#247: "Make this the default, too."); `Layered.melk` stays JUSTIFIED.
- `f4fbc98c` (2018-02-27, "Core: Moved algorithms to alk.common. #290"): `NodeContext` moves to
  `alg.common/.../nodespacing/internal/`.
- `git -L144,144` over `Layered.melk` after `6ee85d04` shows only reformatting and line moves (`f68f5184`,
  `ffeed684`, …); `-L205,240` over `NodeContext.java` shows only `7fc5a122` and `6ee85d04`.
- `git log --oneline 8bca22f4..HEAD` over `alg.layered`, `alg.common` and `core` in the local clone: empty.

## Searches

- `knowvah/elk` (`--state all`): "portAlignment", `PORT_ALIGNMENT_DEFAULT`, `getPortAlignment`, "JUSTIFIED",
  "DISTRIBUTED", "port alignment": no match (2026-12-09, T1).
- `eclipse-elk/elk`: "portAlignment default", `PORT_ALIGNMENT_DEFAULT`, "port alignment JUSTIFIED",
  "NodeContext getPortAlignment": #232, #247, #233, #269, #271 (all closed), #104 (open, last updated 2024-12-13),
  plus unrelated #860, #1069. Nothing new since planning; none is this regression reported.

## Issue body

layered: the declared portAlignment.default JUSTIFIED never reaches node sizing; ports are placed DISTRIBUTED

**Branch:** `fix/layered-port-alignment-default`

**ELK:** `master` at `8bca22f4`. The fallback at `NodeContext.java:236-238` (`alg.common`) reads
`CoreOptions.PORT_ALIGNMENT_DEFAULT`; it dates from `7fc5a122` (2017-04-23, #174), renamed in `6ee85d04`
(2017-09-14) and moved from `core` to `alg.common` in `f4fbc98c` (2018-02-27). The mismatch was reintroduced by
`3982275e` (2017-09-14, eclipse-elk/elk#247), which moved the core default from JUSTIFIED to DISTRIBUTED and left
`Layered.melk:144` at JUSTIFIED (`git log -L` over both lines, `-S'PortAlignment.DISTRIBUTED'` over `Core.melk`).

**Found by:** knowvah/elk-engine#142, while porting layered's node sizing: the port's
`scenarios/PortAlignment/*` vectors (recorded on this repository at `8bca22f4`) place an unset side DISTRIBUTED,
although `LayeredOptions` declares JUSTIFIED. Journal: `plans/layered-port-alignment-default/decision-journal.md` on
`chore/issue-queue` of knowvah/elk-engine (rows of 2026-12-09, T1 and T2; the branch is not pushed yet, so they arrive
with the squash of #142). The port keeps the Java verbatim and reproduces the coordinates below exactly.

**Defect**

`Layered.melk:144` declares an algorithm default for the node's port alignment:

```
supports org.eclipse.elk.portAlignment.^default = PortAlignment.JUSTIFIED
```

It generates `LayeredOptions.PORT_ALIGNMENT_DEFAULT` (a `Property` with default JUSTIFIED) and registers JUSTIFIED as
layered's default for `org.eclipse.elk.portAlignment.default` in the option registry. But the only code that reads the
option is shared node sizing in `alg.common`, and it reads the core property (`NodeContext.getPortAlignment`,
`NodeContext.java:235-238`):

```java
// Fall back to basic port alignment if we haven't found a more specific one yet
if (alignment == null) {
    alignment = node.getProperty(CoreOptions.PORT_ALIGNMENT_DEFAULT);
}
```

For a node that does not set the option, `getProperty` returns `CoreOptions`' default, DISTRIBUTED (`Core.melk`, since
`3982275e`). Nothing reads `LayeredOptions.PORT_ALIGNMENT_DEFAULT`: an `ast-grep` search for `PORT_ALIGNMENT_DEFAULT`
over every plugin's `src` and over `test/` has one hit, the line above (a control, `PORT_ALIGNMENT_NORTH`, hits
`:211-212`). So the declared JUSTIFIED default has had no effect on a layered layout since `3982275e`, while the
metadata (and the generated documentation of layered's options) says JUSTIFIED.

This is a concrete case of eclipse-elk/elk#104 (algorithm-specific defaults reach only code that reads through the
algorithm's own `*Options` property) and a regression of eclipse-elk/elk#232, which reported the same mismatch in 2017
(core CENTER versus layered JUSTIFIED) and was closed by `74374701`, which set the core default to JUSTIFIED. A day
later `3982275e` moved the core default to DISTRIBUTED and the two diverged again.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at
`8bca22f4`; JDK 21.0.1, macOS arm64)

```
node m {
    layout [ size: 100, 80 ]
    port e1
    port e2
}
```

The default algorithm resolves to `org.eclipse.elk.layered`; layered gives both ports side WEST. Port positions
(x, y):

- unset: `e1` (0, 53.333333), `e2` (0, 26.666667) (the output prints x as `-0.0`);
- with `portAlignment.^default: DISTRIBUTED` on node `m` (after its `layout [...]` line): the same;
- with `portAlignment.^default: JUSTIFIED` on node `m`: `e1` (0, 80), `e2` (0, 0).

If layered's declared default applied, the unset run would equal the JUSTIFIED run. Each removal makes the unset and
JUSTIFIED runs agree: the node size (every port at 0, 0), either port (a lone port is centred by both modes). With
`algorithm: layered`, `portConstraints: FIXED_SIDE` and two 4 × 4 `EAST` ports, the same holds (y 24, 52 unset and
DISTRIBUTED; y 0, 76 JUSTIFIED), and so it does for two `NORTH` ports (x 33.333333, 66.666667 unset; x 0, 100
JUSTIFIED).

**Checked**

- `NodeContext.java:237` is the only reader of `PORT_ALIGNMENT_DEFAULT` in non-generated plugin source and in `test/`
  (`ast-grep`, with the positive control above).
- `LayeredOptions.java:596-603` (generated) builds layered's property on `CoreOptions.PORT_ALIGNMENT_DEFAULT` with
  default JUSTIFIED, and `:1517-1521` registers JUSTIFIED as layered's option default.
- Only `Layered.melk` declares a `portAlignment` default other than the core one among the `.melk` files.
- The node-level option takes effect (the JUSTIFIED run above); set on the root graph it has no effect, since the option
  targets nodes and `NodeContext` reads the node.
- EAST, WEST (inferred) and NORTH sides; with and without `portConstraints: FIXED_SIDE`; zero-size and 4 × 4 ports.
- No existing report on `knowvah/elk`. On `eclipse-elk/elk`, searched "portAlignment default",
  `PORT_ALIGNMENT_DEFAULT`, "port alignment JUSTIFIED", "NodeContext getPortAlignment": #232 and #247 (closed, the
  history above), #104 (open, the general class, names no option), #233, #269, #271 (closed, other port alignment
  questions).

**Not checked**

- What Eclipse's layout view shows as layered's default (`LayoutConfigurationManager` in `core.service` reports
  algorithm defaults through `LayoutAlgorithmData.getDefaultValue`, so it may show JUSTIFIED); no Eclipse runtime was
  run.
- Other `supports X = Y` defaults that shared code reads through `CoreOptions` (the class of eclipse-elk/elk#104):
  not audited.
- SOUTH, FIXED_ORDER and FIXED_POS, hierarchical nodes, and other platforms than JDK 21.0.1 on macOS arm64.
- Upstream `master` after `8bca22f4`.

**Suggested direction** (a suggestion; the fix session decides)

Set `Layered.melk:144` to `PortAlignment.DISTRIBUTED` (or drop the value so layered inherits the core default).
Layouts don't change, only the metadata and the generated documentation, and it matches #247's intent: DISTRIBUTED
"pretty much mimics the old semantics of JUSTIFIED" (`3982275e`), which is the semantics layered's 2016 declaration
asked for. The alternative, making layered's node sizing read `LayeredOptions.PORT_ALIGNMENT_DEFAULT`, changes every
layered layout that sets no port alignment.

## Filed

Fork issue: knowvah/elk#33 (https://github.com/knowvah/elk/issues/33), filed 2026-12-09 with `queue:ready`. The
filed body is the text of `## Issue body` with soft line breaks joined (GitHub renders a single newline in an issue as
a line break). Edited 2026-12-09 after the mission's code review: "The mismatch dates from" became "The mismatch was
reintroduced by" (the History above: `7fc5a122` to `74374701` was an earlier mismatch, eclipse-elk/elk#232).

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: iproperty-brand (issue #191, 2026-12-16)

## Observation: only two Java `equals` bodies test an interface with `instanceof`

- **Context**: The class scan for #191's construct (`instanceof <interface>` inside `equals`).
- **Finding**: An ast-grep rule over `git archive 8bca22f4 plugins` matches `instanceof_expression` inside a
  `method_declaration` named `equals`. It finds 18 sites with 17 types. `IProperty<?>` appears twice (`Property.java:103`,
  `LayoutOptionData.java:170`). The rest are classes: `TTriangle`, `TEdge`, `Spacing` (abstract), `Pair`, `Maybe`,
  `LinearSegment`, `LayoutOptionProxy`, `LayoutOptionData`, `LayoutCategoryData`, `LayoutAlgorithmData`, `KVector`,
  `HyperEdgeSegment`, `GraphIssue`, `ExclusiveUpperBound`, `ExclusiveLowerBound`, `ElkRectangle`.
- **Impact**: The brand closes the class. A later pin move should rerun the rule.
- **Confidence**: High

Rule:

```yaml
id: eq-instanceof
language: java
rule:
  kind: instanceof_expression
  inside:
    kind: method_declaration
    stopBy: end
    has:
      field: name
      regex: '^equals$'
```

## Observation: typedoc hides `@internal` members of exported classes

- **Context**: Choosing how the brand field appears on the exported `Property`.
- **Finding**: `tools/typedoc/typedoc.json` sets `excludeInternal: true`. `docs-site/reference/` is generated and not
  tracked.
- **Impact**: An `@internal` brand field adds no page content. T3 checks this after `docs:build`.
- **Confidence**: Medium (unverified until T3's grep)

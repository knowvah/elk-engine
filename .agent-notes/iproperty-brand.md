<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution notes: iproperty-brand (issue #191, 2026-12-16)

## Observation: the D4 oracle probe for `instanceof IProperty<?>` in `equals`

- **Context**: T1 re-measured #191's seven comparisons before writing the tests, and added three lines (an anonymous
  `IProperty`, and a subclass of `Property`). The review pass added a fourth output line (six values: a `Property`
  subclass as receiver and argument, a `withDefault` copy, another id).
- **Finding**: All sixteen values below, on `8bca22f4` + patches 0001-0004, JDK 21.0.1, no `-ea`. Java's anonymous
  `IProperty` equals a `Property` and a `LayoutOptionData` of the same id; the port's brand makes a structural
  `IProperty` object unequal (the ruled, recorded divergence in `docs/conformance.md`).
- **Impact**: The values are pinned in `src/core/data/LayoutOptionData.test.ts` (`equals against non-properties`) and
  `src/graph/properties/Property.test.ts` (`isIPropertyInstance`). The two anonymous-`IProperty` values are probe-only:
  the tests pin the port's ruled `false` and cite the Java `true` in a comment. The probe is not in `tools/`.
- **Confidence**: High

Run from `packages/elk-engine/`:

```sh
CP=$(ROOT=$PWD ELK_ORACLE_DIR=$HOME/git/knowvah/elk-oracle bash -c \
  'set -euo pipefail; source <(awk "/^\\. .*repo-root\\.sh\"\$/{p=1} /^check_xtext_version\\(\\)/{exit} p" tools/oracle/elkt-sweep.sh); build_classpath')
nice -n 10 java -cp "$CP" "$TMPDIR/v191/ProbeIProperty.java"
```

```java
// SPDX-License-Identifier: EPL-2.0
import org.eclipse.elk.core.data.LayoutAlgorithmData;
import org.eclipse.elk.core.data.LayoutCategoryData;
import org.eclipse.elk.core.data.LayoutOptionData;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.properties.Property;

/** Oracle values for #191 (O11.1/O14.1): equals of a non-IProperty, plus anonymous IProperty and subclass. */
public class ProbeIProperty {
  static class SubProperty extends Property<Object> {
    SubProperty(final String id) { super(id); }
  }

  public static void main(final String[] args) {
    LayoutAlgorithmData algo = new LayoutAlgorithmData.Builder().id("x").create();
    LayoutCategoryData category = new LayoutCategoryData.Builder().id("x").create();
    Property<Object> property = new Property<>("x");
    LayoutOptionData option = new LayoutOptionData.Builder().id("x").create();
    IProperty<Object> anonymous = new IProperty<Object>() {
      @Override public Object getDefault() { return null; }
      @Override public String getId() { return "x"; }
      @Override public Comparable<? super Object> getLowerBound() { return null; }
      @Override public Comparable<? super Object> getUpperBound() { return null; }
    };
    System.out.println("Property.equals(Property)=" + property.equals(new Property<Object>("x"))
        + " Property.equals(LayoutOptionData)=" + property.equals(option)
        + " Property.equals(LayoutAlgorithmData)=" + property.equals(algo)
        + " Property.equals(LayoutCategoryData)=" + property.equals(category));
    System.out.println("LayoutOptionData.equals(Property)=" + option.equals(property)
        + " LayoutOptionData.equals(LayoutAlgorithmData)=" + option.equals(algo)
        + " LayoutOptionData.equals(LayoutCategoryData)=" + option.equals(category));
    System.out.println("Property.equals(anonymous IProperty)=" + property.equals(anonymous)
        + " LayoutOptionData.equals(anonymous IProperty)=" + option.equals(anonymous)
        + " Property.equals(SubProperty)=" + property.equals(new SubProperty("x")));
    System.out.println("SubProperty.equals(Property)=" + new SubProperty("x").equals(property)
        + " SubProperty.equals(LayoutOptionData)=" + new SubProperty("x").equals(option)
        + " LayoutOptionData.equals(SubProperty)=" + option.equals(new SubProperty("x"))
        + " LayoutOptionData.equals(Property withDefault)=" + option.equals(new Property<Object>(property, 1))
        + " Property.equals(Property withDefault)=" + property.equals(new Property<Object>(property, 1))
        + " LayoutOptionData.equals(Property y)=" + option.equals(new Property<Object>("y")));
  }
}
```

Output:

```text
Property.equals(Property)=true Property.equals(LayoutOptionData)=true Property.equals(LayoutAlgorithmData)=false Property.equals(LayoutCategoryData)=false
LayoutOptionData.equals(Property)=true LayoutOptionData.equals(LayoutAlgorithmData)=false LayoutOptionData.equals(LayoutCategoryData)=false
Property.equals(anonymous IProperty)=true LayoutOptionData.equals(anonymous IProperty)=true Property.equals(SubProperty)=true
SubProperty.equals(Property)=true SubProperty.equals(LayoutOptionData)=true LayoutOptionData.equals(SubProperty)=true LayoutOptionData.equals(Property withDefault)=true Property.equals(Property withDefault)=true LayoutOptionData.equals(Property y)=false
```

## Observation: the classpath recipe of `.agent-notes/value-equals-audit.md` is stale

- **Context**: Running the D4 probe with that note's `sed -n "19,69p" tools/oracle/elkt-sweep.sh`.
- **Finding**: `build_classpath` now ends at line 72 of `tools/oracle/elkt-sweep.sh`; the old range fails with
  `syntax error: unexpected end of file`. `19,72p` works at `738e4947`.
- **Impact**: A line-range `source` of a script breaks whenever the script grows. The recipe above (review pass) cuts
  by pattern instead: from the `repo-root.sh` source line to the line before `check_xtext_version()`.
- **Confidence**: High

## Observation: `@internal` brand fields stay out of the typedoc reference

- **Context**: Gate 5 (`npm run docs:build`) after adding `readonly [IPROPERTY_BRAND] = true as const` to the exported
  `Property`, with `@internal` on its own line of the field's doc comment.
- **Finding**: `grep -rl "IPROPERTY_BRAND\|isIPropertyInstance" docs-site/reference/` finds nothing, and the build log
  names neither. This confirms the planning note's Medium-confidence claim (`excludeInternal: true`).
- **Impact**: A symbol-keyed brand on an exported class can follow this form without changing the reference.
- **Confidence**: High

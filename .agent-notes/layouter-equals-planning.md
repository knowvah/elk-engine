<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: layouter-equals (issue #120, 2026-11-26)

## Observation: an ad-hoc Java probe on the oracle classpath in one line

- **Context**: Reproducing #120 on the oracle before writing the brief.
- **Finding**: Sourcing lines 19-69 of `tools/oracle/elkt-sweep.sh` (it uses `set -u`, so `ROOT` and `ELK_ORACLE_DIR` must
  be set) gives `build_classpath`, the oracle jars plus every third-party bundle, and `java -cp "$CP" Probe.java` runs a
  single-file program:
  `CP=$(ROOT=$PWD ELK_ORACLE_DIR=$HOME/git/knowvah/elk-oracle bash -c 'set -euo pipefail; source <(sed -n "19,69p" tools/oracle/elkt-sweep.sh); build_classpath')`.
  The line range follows the script; check it before reuse.
- **Impact**: No javac step or hand-built classpath is needed for a quick oracle repro.
- **Confidence**: High

Probe source (`$TMPDIR/p120/Probe120.java`):

```java
import org.eclipse.elk.core.data.*;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
public class Probe120 {
  static LayoutAlgorithmData alg() {
    return new LayoutAlgorithmData.Builder().id("t.x").name("t.x").category("t.cat").create();
  }
  public static void main(String[] a) {
    LayoutMetaDataService s = LayoutMetaDataService.getInstance();
    String L = "org.eclipse.elk.layered";
    for (int i = 1; i <= 2; i++) {
      s.registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
      LayoutCategoryData c = s.getCategoryData(L);
      System.out.println("layered reg " + i + ": layouters=" + c.getLayouters().size()
        + " sameAsCurrent=" + (c.getLayouters().get(0) == s.getAlgorithmData(L)));
    }
    final LayoutAlgorithmData[] made = new LayoutAlgorithmData[2];
    for (int i = 0; i < 2; i++) {
      final int k = i;
      s.registerLayoutMetaDataProviders(r -> {
        if (k == 0) r.register(new LayoutCategoryData.Builder().id("t.cat").name("Cat").create());
        made[k] = alg(); r.register(made[k]);
      });
      LayoutCategoryData c = s.getCategoryData("t.cat");
      System.out.println("stub reg " + (i+1) + ": layouters=" + c.getLayouters().size()
        + " isFirst=" + (c.getLayouters().get(0) == made[0])
        + " current=" + (s.getAlgorithmData("t.x") == made[k]));
    }
  }
}
```

## Observation: the port asserts a non-null provider factory where the oracle (no `-ea`) does not

- **Context**: The same stub steps on the port.
- **Finding**: `new LayoutAlgorithmData.Builder()...create()` with no `providerFactory` throws the `InstancePool`
  dev-assert (`src/core/util/InstancePool.ts:37`). The oracle, run without `-ea`, builds it.
- **Impact**: Port tests of the registry must set a factory (the test file's `algorithm()` helper does).
- **Confidence**: High

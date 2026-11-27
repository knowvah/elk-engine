<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: alg-common-hashcode-compile (issue #135, unattended, 2026-11-27)

## Observation: javac 21.0.1 mis-infers a nested List.of(Map.entry(…)) when identity hashes are pinned

- **Context**: Reproducing #135 outside ELK.
- **Finding**: This JDK-only program compiles with plain `javac`. Under
  `javac -J-XX:+UnlockExperimentalVMOptions -J-XX:hashCode=2` it fails at line 8 with "incompatible types:
  Entry<Object,Object> cannot be converted to Entry<String,F>":

  ```java
  import java.util.List;
  import java.util.Map;
  public class Mini {
      interface F { double f(Object o); }
      private static final F A = o -> 2.0;
      private static final F B = o -> 1.0;
      public static void main(String[] args) {
          for (Map.Entry<String, F> e : List.of(Map.entry("a", A), Map.entry("b", B))) {
              System.out.println(e.getKey());
          }
      }
  }
  ```

  An explicit witness, `List.<Map.Entry<String, F>>of(…)` or `Map.<String, F>entry(…)` on each call, compiles under
  the flag. `list.add(Map.entry(…))`, where the call has a target type, compiles under it too.

- **Impact**: any recorder whose script pins `-XX:hashCode=2` must not depend on javac inferring a generic call that
  has no target type and has generic arguments. Add explicit witnesses there. The cause is the JDK (AD-9: not traced).
- **Confidence**: High (controlled: same file and JDK, only the flag differs)

## Observation: a compile-only java/javac shim checks every recorder script under a JVM flag in about 3 minutes

- **Context**: The class sweep for #135 (D4). A superset classpath does not work for this: every oracle jar plus the
  newest jar of every p2 bundle gave thousands of "cannot find symbol" errors in both modes, which hid any
  flag-specific error.
- **Finding**: put scripts named `java` and `javac` first on `PATH`. For a source-launcher call, the `java` script
  parses `-cp` and the first `*.java` argument and runs the real `javac` twice into scratch directories, once with
  `-J<flag>` and once without, logs both exit codes, and exits 0. Class runs exit 0, and `-version` is passed through.
  The `javac` script runs the real `javac` with the flag (with the caller's `-d` replaced), then without it, and
  returns the second exit code. Run each `tools/vectors/*-vectors.sh <tmp>` with `ELK_VECTORS_CACHE=off`. 18 scripts
  gave 34 calls in about 3 minutes, all on each script's own classpath.
- **Impact**: a cheap way to test any compile-time JVM or javac option across all recorders, without running hours of
  recording.
- **Confidence**: High

## Observation: alg-common.json does not depend on identity hashes

- **Context**: Proving D2's witness.
- **Finding**: the recorder with the witness, run through the source launcher with `-XX:hashCode=2` and without it,
  wrote `alg-common.json` `cmp`-identical to the committed ref both times (JDK 21.0.1, oracle `8bca22f4` + 0001-0004).
- **Impact**: pinning the flag in `alg-common-vectors.sh` later would need no re-record (a decision #135 leaves to
  the maintainer).
- **Confidence**: High (one run each mode at planning; T2 repeats them)

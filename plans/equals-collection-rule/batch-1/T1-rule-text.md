<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: rerun the probe, verify the precedents, write § 6.10

**Agent:** inline. **Writes:** `docs/translation-rules.md`, this mission's `decision-journal.md`. **Needs:** none.

## Context

The maintainer ruled on #185 that the draft rule of `plans/value-equals-audit/audit/README.md` § "Draft rule" goes into
`docs/translation-rules.md`. Planning found four places where the draft must be corrected first: README "Where the
draft and the code disagree", decisions [D1](../decisions.md#d1) to [D5](../decisions.md#d5).

## Read-set

- `plans/value-equals-audit/audit/README.md` § "Draft rule" (the text to adopt) and § "Method".
- `docs/translation-rules.md`: the summary table (top), § "Conventions", § 6.1, § 6.6, § 6.9 (the insertion point).
- `plans/value-equals-audit/audit/2-containers.md` rows C24, C25; `3-overrides.md` rows O1.1, O2.1.
- `src/java/util/JavaHashMap.ts` (the lookup `find`), `src/java/util/HashStrategy.ts` (`hashable`, `DOUBLE`).

## Steps

1. **Probe.** Write this to `$TMPDIR/equals-probe/probe.jsh` (a new directory; no OpenJDK source is read, AD-9) and
   run `jshell -q "$TMPDIR/equals-probe/probe.jsh"`. Journal the output as row `probe`. Any line that differs from
   [D3](../decisions.md#d3) is stop 4.

   ```java
   class V { double x; V(double x){this.x=x;} public boolean equals(Object o){ return o instanceof V v && v.x == x; } public int hashCode(){ return 1; } }
   V n = new V(Double.NaN);
   var ll = new java.util.LinkedList<V>(); ll.add(n);
   var al = new java.util.ArrayList<V>(); al.add(n);
   var hs = new java.util.HashSet<V>(); hs.add(n);
   var hm = new java.util.HashMap<V,Integer>(); hm.put(n, 1);
   System.out.println("LinkedList.contains=" + ll.contains(n) + " indexOf=" + ll.indexOf(n));
   System.out.println("ArrayList.contains=" + al.contains(n) + " indexOf=" + al.indexOf(n) + " lastIndexOf=" + al.lastIndexOf(n));
   System.out.println("HashSet.contains=" + hs.contains(n) + " HashMap.get=" + hm.get(n));
   System.out.println("Objects.equals=" + java.util.Objects.equals(n, n) + " direct=" + n.equals(n));
   var ll2 = new java.util.LinkedList<V>(); ll2.add(n); System.out.println("LinkedList.remove=" + ll2.remove(n) + " size=" + ll2.size());
   var al2 = new java.util.ArrayList<V>(); al2.add(n); System.out.println("ArrayList.remove=" + al2.remove((Object) n) + " size=" + al2.size());
   /exit
   ```

2. **Precedents.** For each symbol of [D2](../decisions.md#d2), confirm with `ast-grep` (or LSP) that it exists and
   holds the construct its row names (an `equals` call through `some`/`findIndex`/a loop; a `JavaHashMap` with a
   strategy; `DoubleCompare.compare`; the `EnumSet` `equals`). Journal one row `precedents` with the result.
3. **Write § 6.10** after § 6.9, from the draft, with these changes:
   - Section intro: cite the ruling (#185, 2026-12-14) and the audit (`plans/value-equals-audit/audit/README.md`) as
     code spans; say § 6.1 covers key classes and this section the calls.
   - List row: the argument's `equals`; add that the element's `equals` gives the same result for a symmetric
     `equals` (`Pair`, `KVector`, `EnumSet`) ([D5](../decisions.md#d5)).
   - All precedents by symbol ([D2](../decisions.md#d2)); audit rows as code spans of their `plans/` file.
   - The `instanceof <interface>` row per [D4](../decisions.md#d4).
   - After the table, the identity paragraph of [D3](../decisions.md#d3), with the probe result, the port side
     (`JavaHashMap` tests `===` first; list sites call `equals` only), "Confidence: MEDIUM" (the file's convention) and
     a placeholder `follow-up #TBD` that T2 replaces with the issue number.
   - Keep the draft's last paragraph ("Audit a new site by type, not by name ...").
4. **Summary row** in the top table, before the `equals/hashCode keys` row, within the current column widths so
   prettier does not re-pad the table (for example: ``| list `contains`/`indexOf` | argument's `equals`; no identity
   shortcut | `some`/`findIndex` | 6.10 |``).
5. **§ 6.1 bullet:** "Calls that compare with `equals` (`contains`, `indexOf`, `remove(Object)`, `Objects.equals`,
   boxed `Double`): § 6.10."
6. `npx prettier --write docs/translation-rules.md`, then the gates below.

## Acceptance

- Given the rerun probe, when its output is compared with D3, then every line matches (else stop 4).
- Given `docs/translation-rules.md`, when searched for `\.ts:[0-9]` inside § 6.10, then there is no match.
- Given each symbol cited in § 6.10, when looked up with `ast-grep` at the tip, then it exists and holds its row's
  construct.
- Given `git diff <base> -- docs/translation-rules.md`, when read, then only the summary row, the § 6.1 bullet and the
  new § 6.10 are added, and no existing line is removed (apart from prettier re-padding the summary table; there
  should be none).
- Given `npm run docs:build`, when run, then it exits 0 with the typedoc warning count of the base (200 at
  `f2fda866`; journal the base count if it differs).

## Quality bar

`npx prettier --check docs/translation-rules.md`; `npm run docs:build`. Observability: N/A, no new observable
operations. Rollback: reversible (revert the doc hunk).

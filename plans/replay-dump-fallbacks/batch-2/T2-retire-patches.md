<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: retire patch 2, narrow patch 3

**Context.** [D3](../decisions.md#d3), [D5](../decisions.md#d5). T1 made both encoders write the recorder's form, so
patch 2 is dead and patch 3 changes only outside elements.

**Read.** `test/helpers/layered-site-replay-dump.ts`; `test/helpers/layered-compound-replay-dump.ts:1-48, 290-411`;
`test/helpers/layered-compound-replay-mutation.test.ts:148-201` (frozen).

## Steps

1. `layered-compound-replay-dump.ts`: delete `JAVA_HASH_MAP`, `isTsMapMarker` and their comment; `actualLeaf` ends in
   `return undefined`. Correct the header and the "property value forms" comment, which describe `dumpWithPropertyValues`
   as patching values in general.
2. `layered-site-replay-dump.ts`: patch a property only when its live value is an `LGraphElement` (the value has no path,
   or the dump would hold a `ref`). Rewrite the header: what it patches, that no recorder writes that form, that
   `layered-compound-replay-mutation.test.ts` picks its sites by it, and that a new suite must use `dumpLGraph`. Rename the
   function if a truer name helps.
3. Move the other importers: `dumpWithPropertyValues` → `dumpLGraph`, from `layered-framework-replay.js`. 18 of them
   already import from that module. `LayeredPipelineReplay.test.ts` and `layered-routing-replay-compare.test.ts` already
   import `dumpLGraph` itself, so a blind rename gives a duplicate identifier there. Run prettier on the changed files.
4. `layered-phase-replay-compare.ts:141-146`: correct the stale reason in the comment (D5). No code change.
5. `grep -rn "dumpWithPropertyValues\|layered-site-replay-dump" src test` must show only the module and
   `layered-compound-replay-dump.ts`.

## Frozen check {#frozen-check}

Save this as `$TMPDIR/frozen-check.sh` and run it from the **repository root** with the squash base. Planning ran it on
the prototype: `checked 56, bad 0`.

```bash
#!/usr/bin/env bash
set -u; base=$1; bad=0; n=0
norm() { perl -0pe 's/^import [^;]*;\n//mg' | npx prettier --stdin-filepath x.test.ts; }
while read -r f; do n=$((n+1))
  diff <(git show "$base:$f" | sed 's/dumpWithPropertyValues/dumpLGraph/g' | norm) <(norm <"$f") >"$TMPDIR/frozen.diff" \
    || { echo "differs: $f"; cat "$TMPDIR/frozen.diff"; bad=1; }
done < <(git diff --name-only "$base" -- '*.test.ts')
echo "checked $n, bad $bad"; exit $bad
```

T1's two test files are expected to differ, by added lines only (`>`, no `<`). Any other difference is stop 3.

## Acceptance

- Given `dumpTree` on a tree with a `Map` property, when `compareTree` compares it with a recorded
  `java.util.HashMap`, then there is no difference (frozen `layered-compound-replay-dump.test.ts:302`).
- Given the frozen mutation test, when it runs unedited, then all its cases pass.
- Given the frozen check, then only T1's two files differ, and only by added lines.
- Given the per-task suite, then it has the T1 counts and is green.

**Quality bar.** README per-task gates. One commit. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.

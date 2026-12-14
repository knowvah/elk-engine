<!-- SPDX-License-Identifier: EPL-2.0 -->

# Notes: mrtree-dump-in-edges (issue #161, 2026-12-13)

## Observation: a strip proof on a ref must skip the row's `input`

- **Context**: proving that a re-recorded mrtree ref differs from the old one only by the new keys `in` and `direction`.
- **Finding**: a row's `input` is ELK JSON and can hold a layout option of the same name (`"direction":"LEFT"`). A textual strip over
  the whole line also removes that one, and the proof then fails for no reason.
- **Impact**: strip only behind `,"expected":`, or through the parsed JSON. The proof of #161 again, from the repository root
  (`<old>` is the parent of the mission commit; prints `true` for each ref):

  ```sh
  for f in mrtree mrtree-extra mrtree-extra2; do
    p=packages/elk-engine/test/golden/refs/java/$f.json
    git show <old>:$p >"$TMPDIR/$f.old.json"
    node -e '
      const read = (f) => require("node:fs").readFileSync(f, "utf8");
      const strip = (line) => {
        const at = line.indexOf(",\"expected\":");
        const tail = line.slice(at).replace(/"in":\[[^\]]*\],/g, "").replace(/"direction":(null|"[A-Z]+"),/g, "");
        return at < 0 ? line : line.slice(0, at) + tail;
      };
      console.log(read(process.argv[2]).split("\n").map(strip).join("\n") === read(process.argv[1]));
    ' "$TMPDIR/$f.old.json" "$p"
  done
  ```

- **Confidence**: High

## Observation: `mrtree-extra.json` has 94 KB left under its cap

- **Context**: the re-recording of #161.
- **Finding**: the file is 8,294,390 bytes; `EXTRA_MAX_BYTES` is 8,388,608 and the recorder fails above it.
- **Impact**: another field on every node does not fit (`in` alone took most of 177 KB), nor do more than a few rows. New rows go to
  `mrtree-extra2.json` or a new file.
- **Confidence**: High

## Observation: an unpinned run of a recorder needs `-Delk.commit`

- **Context**: running `MrTreeVectors.java` without `-XX:hashCode=2` to show that no row depends on identity hashes.
- **Finding**: the launcher always sets the pin, so the program has to be started with `java` directly. It then also needs
  `-Delk.commit=<sha of tools/oracle/ELK_COMMIT>`, which `vector-cache.sh` passes, and `MRTREE_UNPINNED=1`.
- **Impact**: without the property the recorder stops with "system property elk.commit is null".
- **Confidence**: High

## Observation: queue sessions of other repositories share `$TMPDIR`

- **Context**: polling a detached `coverage` run through `$TMPDIR/g4.log`.
- **Finding**: the `dot-engine-queue` session uses the same `$TMPDIR` and wrote its own `g4.log` with "exit 0" over the one of this
  session. Only the header of the log (`RUN … /dot-engine-queue`) showed it.
- **Impact**: keep scratch files in `$TMPDIR/<mission>/`, and judge `coverage` by the log in this worktree's `coverage-logs/`.
- **Confidence**: High

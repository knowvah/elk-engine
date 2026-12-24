<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: the `elkj` recorder lane

**Runbook:** § 7, the `elkj` command with its heap and collector. Start it detached at load 12 or less, keep the pid from `$!`, and
watch `ps -o time= -p <pid>`, not the output. The last move took 4 h 49 min.

## Acceptance criteria

- Given the log, when its last line is read, then it is `exit 0`.
- Given the six refs, when T5's normalizing loop runs, then each is stamp-only (`graph.json.text` is not in the diff; content is
  stop 4).

## Observability / rollback

N/A: no new observable operations. Reversible.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# stack-depth-ruling: stop conditions and push-forward

A **halt** stops the mission and puts the question in the final line. A **partial** leaves that site as it is, files a
`needs-ruling` (or the `follow-up` named) for it, and finishes the rest. Every stop that a discrepancy causes is
journaled with the diagnosis artifact: mechanism, origin `file:line`, causal chain, and what was ruled out.

| # | Condition | Action |
| - | --------- | ------ |
| 1 | A landed test, replay, golden or vector fails after a call is added, or could pass only by changing its expected value (AD-13) | Remove that site's call, diagnose (a landed case deeper than 100,000 activations, or a miscount). A needed expected-value change is a `needs-ruling` naming the case; the site is a partial. If gate 4 cannot go green, halt before the squash |
| 2 | A site's D4 case passes before the call is added (the loop already throws at that depth), or still fails after it | Diagnosis mode on the count (D3). Fix within the 2-fix cap; otherwise the site is a partial (`follow-up`, `cause:evidence-gap`) |
| 3 | A D5 oracle probe completes at 100,002 activations (no `StackOverflowError`) | No call on any site that probe reaches. Partial: `needs-ruling` with the probe, its depth and the sites, because the check there would be a new divergence |
| 4 | A call needs more than D3 allows: a reorder, a signature change, a new export, or a frame type change beyond a depth field | Partial: `needs-ruling` naming the site and what blocks it |
| 5 | T1 finds that a planning row is iterative in the Java, or finds an in-scope site the list misses | Push forward: mark the row `out` with the Java line, or add the row to the track that owns its directory. A hit outside `alg/layered`, `alg/common` and `alg/spore` follows [sites.md § Scan](sites.md#scan) |
| 6 | A decision in [decisions.md](decisions.md) proves wrong | Journal it. Push forward if the fix stays inside the task's write-set and changes no expected value; otherwise halt with the question |
| 7 | `oracle-build.json` does not name `8bca22f4` with patches 0001-0004 | Rebuild with `packages/elk-engine/tools/oracle/build.sh` and journal it. If the rebuild fails twice, halt |
| 8 | A queue gate fails after 2 fix attempts on that check | Halt |
| 9 | A needed write lies outside the write-sets, in an earlier mission's `plans/` file, in `docs/translation-rules.md` (D7), in `~/.claude`, in `~/git/knowvah/elk` or in the main checkout | Halt with the question |
| 10 | A D4 case needs more than 60 s or 4 GB at `MAX_STACK_DEPTH + 2` | Push forward with the smallest input that still reaches the depth. If none fits, the site is a partial (`follow-up`, `cause:platform`) naming the time and memory |

## Push-forward (decide and journal)

- The count expression per site (D3), its comment, and whether a helper moves to a sibling file (D9).
- Input shapes and builders of the D4 cases, per-test timeouts (journaled with the measured time), and whether a case
  also runs under `--jitless` (not required).
- The D5 probe configurations beyond the planned list, their order, grid and timeouts (keep `uptime` ≤ 12).
- Wording of the JSDoc, docs, journal rows and issue comments.
- Filing `follow-up` issues (never `queue:ready`) for defects found on the way, after a search.

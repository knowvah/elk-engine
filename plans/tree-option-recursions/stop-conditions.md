<!-- SPDX-License-Identifier: EPL-2.0 -->

# tree-option-recursions: stop conditions and push-forward

A **halt** stops the mission and puts the question in the final line. A **partial** files a `needs-ruling` issue (or the
`follow-up` named below) for that part only, leaves it as it is, and finishes the rest. Every stop that a discrepancy
causes is journaled with the diagnosis artifact: mechanism, origin `file:line`, causal chain, and what was ruled out.

| # | Condition | Action |
| - | --------- | ------ |
| 1 | A twin test (D4) shows any difference between a converted site and its verbatim twin | Diagnosis mode on the conversion. Fix it within the 2-fix cap. Otherwise revert that site to the recursion, journal the artifact, and make its configuration a partial (`follow-up`) |
| 2 | At `D_oracle` the port differs from the oracle beyond 1e-6 | Diagnosis mode. If the D5 reference gives the same output, the divergence is pre-existing: file a `follow-up` with the artifact, and the configuration counts as done if D5 byte identity holds. Otherwise the conversion caused it: treat it as stop 1. An ELK defect both reproduce goes to the fork queue (R2) |
| 3 | The converted output at depth is not byte-identical to the D5 reference | As stop 1, for the site that bisection names (revert the conversions one at a time) |
| 4 | A landed replay, golden or vector test fails, or a test can pass only by changing its expected value (AD-13) | Halt that track and restore the site. A needed expected-value change is a `needs-ruling` naming the rows. If gate 4 cannot go green, halt before the squash |
| 5 | A conversion cannot keep the Java's visit, side-effect, monitor-call or accumulation order (D3), or needs a changed signature | Partial: keep the recursion, and file a `needs-ruling` naming the site and what blocks it |
| 6 | A decision in [decisions.md](decisions.md) proves wrong | Journal it. Push forward if the fix stays inside the task's write-set and changes no expected value; otherwise halt with the question |
| 7 | A track's budget runs out with a configuration below D1 (T2 60 min, T3 90 min, T4 120 min, T5 45 min) | Push forward: land the finished conversions. The close-out `follow-up` lists the configuration, the depth it reached and the next overflow site |
| 8 | A probe overflows in a frame outside `src/alg/{mrtree,radial,vertiflex}/` and outside `BasicProgressMonitor` (EMF, graph, json, guava `Iterables`, for example `concatAll`'s `yield*` nesting) | The track stops that configuration and reports the frame. After batch 2 the orchestrator decides: convert it serially in T6 (one site, a file no track wrote, every algorithm's replays green after it), or make it a partial (`follow-up`) |
| 9 | `oracle-build.json` does not name `8bca22f4` with patches 0001-0004 | Rebuild with `packages/elk-engine/tools/oracle/build.sh` and journal it. If the rebuild fails twice, halt |
| 10 | A queue gate fails after 2 fix attempts on that check | Halt |
| 11 | A needed write lies outside the write-sets, in an earlier mission's `plans/` file (other than the one appended closing row), in `~/.claude`, in `~/git/knowvah/elk` or in the main checkout | Halt with the question |
| 12 | T5's change makes any landed test fail outside `BasicProgressMonitor` | Revert T5 and diagnose. If the cause is a reordered `doWorked` or Float32 step, fix it within the 2-fix cap; otherwise the mrtree weighting configurations become partials (`follow-up`) |

## Push-forward (decide and journal)

- Frame layout, helper names, and whether a helper moves to a sibling file (D3), including `TreeUtilLeftMost.ts`.
- Seeds, tree sizes and shape mix of the twin tests. If 15,000 is impractically slow at method level, a lower deep
  depth, but never below 3 × the base's overflow depth for that method.
- Grid refinement (steps of 1,000 or 500 near a bracket), timeouts, the raised stack and heap of D5, and which runs go
  side by side (keep `uptime` ≤ 12).
- The lean shape's proportions, if T1 finds that another split reaches `getLeftMost` deeper.
- The order of conversions when two configurations of a bundle name different first sites.
- Filing `follow-up` issues (never `queue:ready`) for divergences and defects found on the way, after a search.
- Wording of docs, journal rows and issue comments.

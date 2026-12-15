<!-- SPDX-License-Identifier: EPL-2.0 -->

# equals-collection-rule: stop and push-forward conditions

## Stop (journal the case; halt unless the row says otherwise)

1. A file outside the write-set of [README.md](README.md#blast-radius) needs a change.
2. Two consecutive failures of one gate check after a fix attempt.
3. A decision of [decisions.md](decisions.md) is contradicted by the code or the probe.
4. The rerun probe disagrees with the planning result of [D3](decisions.md#d3): do not write the identity sentence;
   journal both results and halt with the question.
5. A cited precedent no longer exists or no longer holds its construct, and no other site of the same construct does:
   drop that cite only if the row keeps at least one; otherwise halt.
6. Any test, golden or vector changes (AD-13): there must be none.
7. `#185` or `#191` gains `needs-ruling`, or #191 lands on the branch before this mission starts (the D4 row then
   describes the brand as landed: replan that row, journal it, continue).

## Push forward (decide, journal, continue)

- Wording, order of rows, and prettier's table layout.
- Which audit-row code spans support a row, as long as each exists in `plans/value-equals-audit/audit/`.
- Resolving a precedent symbol whose name moved: cite the current name of the same construct.
- Comment text on #185 and the follow-up issue, within T2's content list.

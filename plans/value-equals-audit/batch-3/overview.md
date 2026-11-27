<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: diagnose and fix each `differs` row

The orchestrator runs T5 alone. It loops over the `differs` rows of the three tables, in D3's reach order, with one
commit per fixed row. With zero `differs` rows, T5 journals that, adds the audit summary and makes one commit.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T5](T5-fix-differs.md) | Per row: diagnosis, oracle probe, red case, fix, green (cap six, D3) | orchestrator | per row: call-site `.ts` + colocated `.test.ts`; `audit/*.md` verdict updates, `audit/README.md` § Summary, journal | T2, T3, T4 |[x] |

**Exit.** Each `differs` row is fixed (its table row reads `fixed in <task commit subject>`) or is marked for the D3
follow-up issue. The scoped gate is green after every fix.

<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions and push-forward: int32-wrap-audit (issue #122)

The queue rules in the system prompt win over this file where they disagree.

## Stop (journal the stop, then act as stated)

1. **Red is not as the JLS says.** A new wrap case passes against the bare form, or fails with another value than the
   derivation predicts. Diagnosis mode: the seam may not reach the converted operation, or the port's operand is not
   what the Java's is. Never adjust the expected value. If the seam does not reach the operation, drop the case,
   mark the row `converted (no seam)` with the reason, and journal it.
2. **Green is not as the JLS says.** After the conversion the new case still fails. Diagnosis mode, as in stop 1.
3. **An existing test, vector or golden changes.** Any case outside the new ones fails after a conversion, or gate 7
   shows a ref diff. AD-13 STOP for those rows:
   - revert the conversion of the rows involved (leave them bare), so every existing expected value stays as it is;
   - write the diagnosis artifact in the journal: a change below 2^31 means the port holds a non-`int` where the
     Java has an `int` (a missing `d2i`, an `Infinity` sentinel, a fraction), which is a second defect;
   - mark the rows `blocked` in the table with the artifact's one-line mechanism;
   - file them, after `gh issue list --search`, in one `follow-up` issue with `cause:translation-gap` (or
     `needs-ruling` if only a changed expected value would make them pass), then finish the rest.
   If the row is a pinned count, ruling R1 applies instead: change the count, and journal the old value, the new value
   and the reason.
4. **Decision contradicted.** The Java at the pin differs from a cited line, `IntOps.java` no longer resolves the
   bundles (error output, or far fewer rows than 2,438), or a group's TS files do not follow D1's `@see` map. Halt
   with the evidence.
5. **Oracle stale.** `oracle-build.json` does not name `tools/oracle/ELK_COMMIT` and patches 0001-0004. Rebuild with
   `tools/oracle/build.sh` before T1, and journal it. (The oracle worktree is the Java source T1 parses.)
6. **Write-set.** A conversion needs a file outside its group's write-set (another group's directory, a shared helper,
   `src/java/**`). Leave it bare, mark the row `deferred` with the file named, and list it in the close-out's
   follow-up issue. Two groups never write one file.
7. **Java defect.** A row where the Java's own `int` overflow is a bug (not a wrap the port must copy). Apply ruling
   R2: keep the port verbatim (converted, so it wraps like the Java), file on `knowvah/elk`, and cite the fork issue
   in the row.
8. **Gates.** The same gate check fails twice after two fix attempts. Halt with the diagnosis artifact in the journal.
9. **Time.** At 3 h 30 min elapsed with batch 3 unfinished: finish verifying and committing the groups already
   returned, mark the rest's tables `incomplete` with the reason, and go to T7. The issue stays open for the rest;
   say so in the comment and the roadmap revision.

## Push-forward (decide, journal, continue)

- Fixing `IntOps.java`'s context heuristic or kind tags, and the TSV split format.
- A verdict, once the row's evidence supports it: a `kept` row names its bound, a `not int` row its declaration, a
  `converted (no seam)` row why no seam exists.
- Grouping of kept rows, and the order of rows within a table.
- The titles and constants of new wrap cases; the derivation comment wording.
- A local introduced to keep a `++`/`--` expression's pre/post value (journal the site).
- Formatting changes made by prettier in touched files; a complexity split forced by a longer line (keep method
  boundaries; follow the file's existing helper-split pattern and journal it).
- A timeout in an unrelated file during coverage: rerun that file alone (`.agent-notes/test-helper-consolidation.md`).
- A new CodeQL finding on a touched line: fix it. Accept it only as a proven false positive, journaled.
- The squash subject: `fix(core,alg): wrap java int arithmetic with int32 (#122)` style if any conversion landed,
  otherwise `docs(plans): audit java int arithmetic outside crossing-min`; at most 72 characters, lowercase.
- The wording of journal rows, issue comments and the roadmap revision.

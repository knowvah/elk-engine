<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: java-line-citations

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-12 with nobody present. Measurements come from `e9b62897`.

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | Name the construct at all 32 citations, the 28 right ones too | correct only the stale ones; leave the 11 in recorder comments |
| [D2](#d2) | A fitness test rejects the form | convention in prose only; a test that checks the named symbol exists |
| [D3](#d3) | The convention goes into `docs/translation-rules.md` § Conventions | `docs/architecture/overview.md`; `CLAUDE.md` |
| [D4](#d4) | Recorder comments change line for line; the five recorders are rerun | leave the recorders alone; trust that a comment changes nothing |
| [D5](#d5) | TypeScript prose: correct the one known stale line, file one audit issue | rewrite every site here; say nothing about them |

**The maintainer's ruling behind D1.** #207 proposed: keep checked lines "for the two data tables tests read (#157, #174
item 1)", and name the symbol without a line "for prose and comment citations into `tools/**/*.java` (#201)". It says approval
accepts that unless edited, and the issue is `queue:ready`. The first half landed with #186. This mission does the second.

## D1: a name instead of a line, everywhere {#d1}

**Context.** A scan of `docs/`, `src/`, `test/` (without `golden/refs/`) and `tools/` for `<Name>.java:<digits>`, with
`<Name>` one of the 156 Java files under `tools/`, finds 32 citations in 24 files. Four are stale today. No tools file name
equals a Java file name at the ELK pin, so a hit is never a citation of ELK.

**Decision.** Replace all 32 by the name of the construct ([T1's table](batch-1/T1-name-the-construct.md#sites)). The ruling
covers the class, not the stale rows, and a line that is right today moves with the next edit.

**Rejected.** *Only the stale ones*: 28 lines would keep drifting, and D2 could not be written. *Leaving the recorder
comments*: 11 of the 32 stand there, under the same ruling; D4 has the cost.

**Left as they are.** `.agent-notes/` (dated observations) and `plans/` (frozen).

## D2: a fitness test rejects the form {#d2}

**Decision.** `test/architecture/tool-java-citations.fitness.test.ts` collects the Java file names under `tools/` and fails
on every `<Name>.java:<digits>` or `<Name>.java#L<digits>` in text files under `docs/`, `src/`, `test/` and `tools/`,
naming file, line, the citation and the convention. It skips `test/golden/refs/` and dot directories.

**Evidence.** Match the generic form first, then look the name up in a set: a Node scan of 4,769 files took under 0.4 s. An
alternation of the 156 names took 34 s in `grep`.

**Rejected.** *Prose only*: 32 citations appeared with no rule, and nothing read them; AD-8 expresses such rules as tests.
*Checking that the named symbol exists*: a renamed method leaves a name that a search can still resolve through git, and the
citations are free text, so a check would need a syntax for them. Nobody asked for that.

## D3: where and what the convention says {#d3}

**Decision.** § Conventions of `docs/translation-rules.md` already holds the citation form for the pinned ELK Java, so the
rule for files this repository edits goes next to it. It says:

- the pinned ELK Java: file and line, as now (the pin does not move under an edit; #196 owns wrong `@see` lines);
- a data table that a test reads may name a line in `src/` only if that test checks the construct on it; name the three
  tables and their tests (`layered-compound-site-arms.json`, `tools/arm-search/arms.json`, `conformance.md`
  § Non-strict Math call sites);
- comments and prose that cite `tools/**/*.java`: the method, constant or section, no line; D2's test rejects one;
- new comments and prose that cite other files of this repository: prefer the name too. Nothing checks this, and the
  existing ones are D5's audit issue.

**Beyond the ruling.** #207 rules on two cases and is silent on prose that cites `src/**/*.ts`. The last item is therefore a
preference for new text, and the maintainer decides on the old text in the audit issue.

**Rejected.** *`overview.md`*: #207 allows it, but it is a map of the system with no citation rule, and the 23 locale pages
translate it (#218). *`CLAUDE.md`*: kept short, and #207 names the two other files.

## D4: recorder comments and the refs {#d4}

**Context.** Eleven citations stand in comments of `LastUlpVectors`, `LayeredCompoundVectors`, `LayeredLabelsVectors`,
`LayeredLoopsVectors` and `LayeredPipelineVectors`. The vector cache hashes each program's sources, so a comment edit turns
that recorder cold, its sweep results too.

**Decision.** Edit these comments in place, without adding or removing a line, so that no line number in a stack trace of a
recorder moves. Then run the five scripts at the default cache setting into `test/golden/refs/java/` and require an empty diff.

**Evidence.** Cold times in `docs/architecture/elk-upgrade.md` § 7: 5 s, 11 s, 53 s, 22 s and 17 s. The cold rerun after a
salted change is accepted by the maintainer. The sweeps are no gate and are not rerun.

**Rejected.** *Not rerunning*: queue gate 7 asks for it when a recorder's inputs change.

## D5: prose that cites TypeScript lines {#d5}

**Context.** About 66 citations `<file>.ts:<n>` stand in comments and prose outside the checked tables and test fixtures: `docs/`,
the three `tools/arm-search/*/README.md`, `NodespacingSiteVectors.java` and a few `src/` and `test/` comments. #186 found
one stale, `docs/conformance.md:1308`, and left it to #207.

**Decision.** Correct `:1308` by naming the methods. File one `follow-up` issue with `cause:stale-doc` for the rest, listing every
site, after the search for an open one.

**Rejected.** *Rewriting them here*: #207 bounds its prose part to `tools/**/*.java`. *Silence*: the class would be known only
to this journal.

## Operational readiness

Reversible: revert the commit. No runtime code, API, schema, log or metric; `src/layout.ts` changes in one comment. The
failure mode is a red gate 4 when someone writes a line citation; the message says what to write instead.

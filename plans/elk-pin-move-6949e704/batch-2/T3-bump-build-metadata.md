<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: bump, drop 0004, rebuild, metadata

**Runbook:** §§ 5 (steps 2-5), 6. **Decisions:** D1. **Precondition:** T1's "`$B` complete" row is in the journal.

## Task

1. `git rm` the `0004-*.patch` (journal the patch id: upstream `8932783e`, AD-3 ruling in #248). Write the pin file.
   `git grep -c "$OLD" -- tools` then prints only the `.melk` manifest (and prose in `tools/corpus/parity-report.ts`, reviewed in T12).
2. Look at the worktree first: `git -C ../elk-oracle status --short | grep -v target | head`. Then run the granted removal **once**:
   `git -C ~/git/knowvah/elk worktree remove --force ~/git/knowvah/elk-oracle`.
3. `nice -n 10 packages/elk-engine/tools/oracle/build.sh`; check `oracle-build.json`; journal the wall time.
4. § 6: `sync-sources.sh`, `metadata-vectors.sh`, `npm run melk:generate`, `npm run melk:generate -- Layered Tree`,
   `npx tsx tools/bundle-deps.ts --write`, `npx vitest run packages/elk-engine/test/melk`.
5. Review the generated `src/` diff against the `.melk` hunks. Expected and nothing more (stop 8): `cmEnforcedGroupOrders` becomes
   advanced; `portAlignment.default` loses the layered default `JUSTIFIED`; the new `edgeEndTextureLength` description.

**Write-set:** `tools/oracle/ELK_COMMIT`, `tools/oracle/patches/0004-*` (deleted), `tools/melk/sources/**`,
`test/golden/refs/java/metadata.json`, the generated option files, `test/architecture/bundle-deps.json`.

## Acceptance criteria

- Given the build, when `oracle-build.json` is read, then it names `6949e704e37c...`, exactly patches 0001-0003, and 21.0.1.
- Given `bundle-deps.json` and `metadata.json`, when diffed, then only the stamp and the rows of step 5 change.
- Given `test/melk` and `PortAlignmentDefaultTest`, when run, then they pass.

**Output for all later tasks:** the oracle at the new pin; `LayeredOptions.PORT_ALIGNMENT_DEFAULT` without its own default.

## Observability / rollback

N/A: no new observable operations. Reversible.
Undo: revert the commit and rebuild at `8bca22f4` with 0004.

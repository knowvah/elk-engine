<!-- SPDX-License-Identifier: EPL-2.0 -->

# Contributing

## Repository layout

The repository is an npm-workspaces monorepo (AD-18). The root is private and never published.

| Path                   | Holds                                                                                            |
| ---------------------- | ------------------------------------------------------------------------------------------------ |
| `packages/elk-engine/` | `@knowvah/elk-engine`: `src/` with colocated tests, `test/` (goldens, corpus, fitness), `tools/` |
| `docs-site/`           | the VitePress site, with its own tests in `docs-site/test/`                                      |
| `docs/`                | architecture, conformance and translation-rule documents                                         |
| `plans/`               | mission briefs and decision journals                                                             |
| `scripts/`             | docs-site helpers (translation status and hashes)                                                |

Run every command below from the repository root; the engine's scripts delegate to the package. After pulling a change
to any `package.json`, run `npm ci` at the root: it installs every workspace into the one root `node_modules/`. A
`src/`, `test/` or `tools/` path in prose is relative to its package.

## Quality gates

Run these in order before you push and keep them green. They are the same commands CI runs (job
`ci` in [`.github/workflows/ci.yml`](.github/workflows/ci.yml)).

```bash
npm run format:check   # prettier --check .
npm run typecheck      # native TypeScript, must be clean
npm run coverage       # npm test + 90% line/branch/function/statement coverage, in total and per file
npm run publish:check  # typecheck, build, npm pack --dry-run (publishes nothing)
npm run pack:smoke     # pack, install the tarball in a clean project, lay out through both entries, type-check
npm run docs:build     # docs site: API reference, locale completeness, dead links, showcase and parity pages
npm run docs:linkcheck # internal links and fragments of the built site
```

CI also runs `npm run complexity` (needs `lizard`).

The golden suite runs inside `npm test` (and therefore `npm run coverage`). Its expected values come
from the oracle (ELK built from source), JVM vectors, or the Java source, and they are written
before the implementation. A failing test means the implementation is wrong: never loosen a
tolerance, delete a case, or regenerate a reference to get green. See "Tests Are Immutable" in
[`CLAUDE.md`](CLAUDE.md).

`npm run coverage` fails when a file is below 90% on any metric, even if the totals are fine. Files that were below when this
check came in are listed in `tools/coverage-gate/baseline.json`, each with its values, a reason and, for missing tests, an
issue. When the check names a file:

- **Add tests.** Their expected values come from the sources above, never from what the port returns. Lowering a baseline
  value is not the fix. The one exception is a Node or vitest upgrade that counts unchanged code differently: the change
  that upgrades records the values again and says so.
- **A file that is not listed never gets an entry.** New files must reach 90%.
- **Remove the entry** of a file that the check reports as having reached 90%, or that you deleted. Raise the entry of a
  file that it reports as above its entry.
- **A renamed file keeps its entry:** change the path and keep the values.

The check cannot see an edit of the baseline that breaks these rules, so a reviewer reads that diff: a lowered value
needs the maintainer's agreement, and a file that is new there must be a rename.

[`check.ts`](packages/elk-engine/tools/coverage-gate/check.ts) holds the full rules, including how to record a raised value.

Some tests have a wall-clock limit, and other work on the machine can push a run past it. The sign is a failure that is only
`Test timed out`, or a performance budget that was missed; a corpus sweep then still logs `mismatches=0` (search the gate's
log, the newest file in `coverage-logs/`, for `sweep:`). To check one file, run it alone with `npx vitest run <file>`. Then
run the whole gate again, as it takes no test filter: when the load (`uptime`) is below the number of cores, or with fewer
workers, `VITEST_MAX_WORKERS=4 npm run coverage`. Do not raise the limit. The first full run in a fresh clone is about a minute
slower than later ones, because vitest does not know yet which files are long and starts some of them last.

## Branches and commits

- Branch prefixes: `feature/`, `fix/`, `chore/`, `docs/`, then a short kebab-case description.
- Commits follow Conventional Commits: `<type>(<scope>): <description>`. The subject is at most 72
  characters, lowercase, with no trailing period. The body explains why, not what.
- Make one logical commit per task. They are preserved on `main` (see below).

## Pull requests

The `main` branch ruleset requires:

| Rule               | Consequence                                                               |
| ------------------ | ------------------------------------------------------------------------- |
| Pull requests only | No direct pushes to `main`                                                |
| Status checks      | `ci` and `lint-title` must pass                                           |
| Signed commits     | Every commit on `main` must carry a verified signature                    |
| Thread resolution  | Review conversations must be resolved before merging                      |
| Merge method       | "Create a merge commit" is the only allowed method (no squash, no rebase) |

`lint-title` ([`.github/workflows/pr-title.yml`](.github/workflows/pr-title.yml)) checks the PR
title as a Conventional Commit because the title becomes the merge-commit subject. Merge commits
keep the per-task commits and their IDs on `main`.

Because every commit on `main` must be signed, either sign your branch commits (next section) or ask
a repository admin to merge with the ruleset bypass. Do not squash to work around it.

## Commit signing

Commits are signed with SSH, using a hardware key (a FIDO `sk-ed25519` key) for provenance. A
hardware key needs a physical touch per signature, so auto-signing is **off**: routine and scripted
commits stay touch-free, and you sign the commits you want on `main` explicitly.

### One-time setup

```bash
git config --global gpg.format ssh
git config --global user.signingkey ~/.ssh/id_ed25519_sk     # the FIDO handle
git config --global commit.gpgsign false                     # don't auto-sign
git config --global gpg.ssh.allowedSignersFile ~/.ssh/allowed_signers
```

On macOS, use Homebrew's OpenSSH for FIDO keys (Apple's build lacks the provider): `ssh-keygen` and
`ssh-add` must resolve to `/opt/homebrew/bin`. Optionally blank the handle passphrase for tap-only
signing. This is safe for an `sk` key, since the handle cannot sign without the physical key
present:

```bash
ssh-keygen -p -f ~/.ssh/id_ed25519_sk    # set new passphrase = empty
```

Register the **public** key on GitHub as a **Signing Key** (not just an authentication key), or the
required-signatures rule still fails:

```bash
gh auth refresh -h github.com -s admin:ssh_signing_key
gh ssh-key add ~/.ssh/id_ed25519_sk.pub --type signing --title "hardware commit-signing"
```

For `git log --show-signature` to report "Good", the allowed-signers file needs a line of the form
`<email> <public key>`.

### Signing the commits that land on `main`

Sign a commit as you make it with `git commit -S`. To sign a whole branch in one pass before
pushing, re-sign every commit since `main`:

```bash
git rebase --exec 'git commit --amend --no-edit -S' main
```

Verify a signature:

```bash
git log --show-signature -1     # expect: Good "git" signature ... ED25519-SK
```

## Releasing

Nothing is published yet, and releases are the maintainer's: see [`PUBLISHING.md`](PUBLISHING.md). The release workflow
([`.github/workflows/release.yml`](.github/workflows/release.yml)) runs only when dispatched by hand until the first
publish is done.

Once the maintainer switches it to run on every merge to `main`, semantic-release derives the version from the
Conventional Commits that reach `main`: the merge commit (the PR title, which `lint-title` checks) and every per-task
commit the PR brings in, since merge commits keep them. `fix:` releases a patch, `feat:` a minor, `feat!:` or a
`BREAKING CHANGE:` footer a major; `docs:`, `chore:`, `ci:`, `test:` and `refactor:` release nothing. Choose commit
types accordingly.

Before a release-relevant change, these show what would ship without publishing anything:

```bash
npm run publish:check   # typecheck, build, npm pack --dry-run
npm run pack:smoke      # pack, install the tarball in a clean project, lay out through both entries, type-check
```

## Documentation

| Command                | Purpose                                        |
| ---------------------- | ---------------------------------------------- |
| `npm run docs:dev`     | Start the dev server for `docs-site/`          |
| `npm run docs:build`   | Production build (the PR gate described above) |
| `npm run docs:preview` | Serve the last production build                |

The docs scripts need Node 24.2 or newer. How translations are registered, kept current, and
debugged is described in [`docs-site/.vitepress/README.md`](docs-site/.vitepress/README.md).

## License

The project is EPL-2.0, the same as upstream ELK.

- Every code file carries an SPDX header: `// SPDX-License-Identifier: EPL-2.0` (`#` for sh/yml,
  `<!-- -->` for md). A fitness test enforces it for `.ts`, `.mjs`, `.java` and `.sh` files under
  the engine's `src/`, `test/` and `tools/`, and under `docs-site/test/`.
- Dev dependencies must be EPL-2.0 compatible (no GPL-only licenses such as GPL-3.0-only).
- Never read or copy OpenJDK source (AD-9). Implement `src/java/` shims only from the
  Javadoc-specified algorithms, and prove them against JVM-generated vectors.

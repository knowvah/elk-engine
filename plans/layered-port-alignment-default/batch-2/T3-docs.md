<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: cite the fork issue in the docs

## Context

Both docs already state the effective behaviour (an unset side is placed DISTRIBUTED because `NodeContext` reads the
`CoreOptions` default). They do not say it is an upstream defect or where it is tracked. Follow the form of
`docs/translation-rules.md:533` ("ruling R2, knowvah/elk#32").

## Read-set

- `docs/conformance.md:1537-1545`
- `docs/architecture/alg-layered-pipeline.md:66-70`
- `docs/translation-rules.md:517-533` (citation form)
- The journal's T2 row (`knowvah/elk#<N>`)

## Write-set

`docs/conformance.md`, `docs/architecture/alg-layered-pipeline.md`.

## Steps

1. In each doc, extend the sentence on the unset side with: the declared default has had no effect since `3982275e`
   (2017), and it is an upstream defect sent to the fork queue (ruling R2, knowvah/elk#<N>). Keep it to one sentence
   in each place; change nothing else.
2. `npx prettier --check` both files, and `npm run docs:build` if either is in the docs site's input. Commit
   `wip(T3): …`.

## Acceptance criteria

- Given both docs, when grepped for `knowvah/elk#<N>`, then each has exactly one hit next to the DISTRIBUTED sentence.
- Given `git diff <base> -- docs/`, then only those two sentences change.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the commit.

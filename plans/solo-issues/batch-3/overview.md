<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: #254

Writes: `packages/elk-graphviz/`, the root lockfile and config that a new workspace needs, `tools/oracle/` (harness class path,
version pin), `tools/corpus/`, their tests, `docs/conformance.md`, `docs/architecture/graphviz-layouter.md`.

- Given a request, when the adapter runs it, then dot-engine answers as `dot -q -y -K<command>` does, or throws.
- Given the 40 recorded real answers, when the suite compares them, then each case meets AD-17's bar or is a listed known
  failure with its cause; a listed case that starts to pass fails the suite.
- Given another Graphviz version on `PATH`, when the oracle runs a Graphviz algorithm, then it refuses with both versions named.
- Given the pinned `dot` on both sides, when the corpus sweep runs the five algorithms, then the port meets 1e-6.

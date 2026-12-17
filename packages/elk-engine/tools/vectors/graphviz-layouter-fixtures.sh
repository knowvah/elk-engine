#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# One-time maker of tools/vectors/graphviz-layouter-output/ (mission graphviz-layouter, D6 item 3): reruns
# tools/vectors/graphviz-layouter-vectors.sh cold in capture mode (GRAPHVIZ_LAYOUTER_CAPTURE=1), where the fake dot
# forwards every layout row's request to the real Graphviz (`command -v dot` on this PATH, run as `dot -q -y -K<cmd>`)
# and saves its stdout as <scenario>.<profile>.dot (call n >= 2: .call<n>.dot), or its stderr as .stderr when Graphviz
# exits non-zero. The capture run's ref goes to a scratch directory and is discarded. After this the fixtures are
# inputs: do not rerun it for a new Graphviz (see the directory's README).
# Captures into a scratch directory (GRAPHVIZ_LAYOUTER_CAPTURE_DIR), and only when the capture run succeeds replaces
# the old captured fixtures (every *.dot and *.stderr directly under the directory; hand-written/ and README.md stay)
# with the new ones, so a failed run leaves the committed fixtures as they were. Prints `dot -V` first.
# Usage: graphviz-layouter-fixtures.sh
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
VECTORS_DIR="$ROOT/tools/vectors"
OUTPUT="$VECTORS_DIR/graphviz-layouter-output"

die() {
  echo "error: $1" >&2
  exit 1
}

main() {
  [ "$#" -eq 0 ] || die "usage: graphviz-layouter-fixtures.sh"
  command -v dot >/dev/null || die "no dot on PATH (Graphviz is needed once, to make the fixtures)"
  dot -V
  local scratch
  scratch="$(mktemp -d "${TMPDIR:-/tmp}/graphviz-layouter-fixtures.XXXXXX")"
  # shellcheck disable=SC2064 # expand now: scratch is local
  trap "rm -rf '$scratch'" EXIT
  mkdir "$scratch/captured"
  ELK_VECTORS_CACHE=off GRAPHVIZ_LAYOUTER_CAPTURE=1 GRAPHVIZ_LAYOUTER_CAPTURE_DIR="$scratch/captured" \
    "$VECTORS_DIR/graphviz-layouter-vectors.sh" "$scratch"
  [ -n "$(find "$scratch/captured" -maxdepth 1 -type f \( -name '*.dot' -o -name '*.stderr' \))" ] ||
    die "the capture run saved no fixture"
  find "$OUTPUT" -maxdepth 1 -type f \( -name '*.dot' -o -name '*.stderr' \) -delete
  mv "$scratch/captured"/* "$OUTPUT"/
}

main "$@"

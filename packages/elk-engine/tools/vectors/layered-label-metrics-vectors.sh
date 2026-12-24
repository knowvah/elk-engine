#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Records the label metrics table of the JUnit runner subset (decision FX8) by running LayeredLabelMetricsVectors.java, JDK only,
# headless, as the JUnit suites run. Writes <outDir>/layered-label-metrics.json.
# Passes the pinned commit (tools/oracle/ELK_COMMIT) to the recorder as -Delk.commit: the ref's oracle stamp, which names
# the pin whose TestConfiguration.computeLabelSize the table stands for. It runs no ELK class, so it checks no oracle.
# Usage: layered-label-metrics-vectors.sh <outDir>
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
VECTORS_DIR="$ROOT/tools/vectors"
# shellcheck source=tools/lib/oracle-identity.sh
. "$ROOT/tools/lib/oracle-identity.sh"

[ "$#" -eq 1 ] || {
  echo "usage: layered-label-metrics-vectors.sh <outDir>" >&2
  exit 1
}
pinned="$(oracle_pin)"
[[ "$pinned" =~ ^[0-9a-f]{40}$ ]] || {
  echo "error: tools/oracle/ELK_COMMIT holds '$pinned', not a 40-digit sha" >&2
  exit 1
}
java -Delk.commit="$pinned" -Djava.awt.headless=true "$VECTORS_DIR/LayeredLabelMetricsVectors.java" "$1" "$VECTORS_DIR/layered-label-metrics-texts.txt"

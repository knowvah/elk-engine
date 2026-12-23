#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Writes the API reference into docs-site/reference/ (`npm run docs:api`): installs the pinned toolchain of this
# directory, then runs TypeDoc once per entry of the package. The order matters: the first run empties reference/.
# A TypeDoc error stops the script. README.md says why this is not one run with two entry points.
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
CONFIGS=(typedoc.json typedoc.graphviz.json)

npm ci --prefix "$HERE" --no-audit --no-fund
for config in "${CONFIGS[@]}"; do
  "$HERE/node_modules/.bin/typedoc" --options "$HERE/$config"
done

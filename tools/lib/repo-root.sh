#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Sets REPO_ROOT, the anchor of the AD-15 external-directory defaults (../elk, ../elk-oracle,
# ../../eclipse-elk/elk-models), from ROOT, the package root (the directory holding src/, test/, tools/).
# Source it right after the caller sets ROOT: . "$ROOT/tools/lib/repo-root.sh"
# AD-18 (monorepo layout): the package root and the repository root are the same directory until the engine moves into
# packages/elk-engine/; that move (T5) changes the one assignment below to "$(cd "$ROOT/../.." && pwd)".
REPO_ROOT="$ROOT"

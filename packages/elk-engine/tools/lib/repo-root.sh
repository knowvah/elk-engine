#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Sets REPO_ROOT, the anchor of the AD-15 external-directory defaults (../elk, ../elk-oracle,
# ../../eclipse-elk/elk-models), from ROOT, the package root (the directory holding src/, test/, tools/).
# Source it right after the caller sets ROOT: . "$ROOT/tools/lib/repo-root.sh"
# AD-18 (monorepo layout): the package lives at packages/elk-engine/, two levels below the repository root.
REPO_ROOT="$(cd "$ROOT/../.." && pwd)"

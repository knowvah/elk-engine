# shellcheck shell=bash
# SPDX-License-Identifier: EPL-2.0
# The one place where the shell tools read the pinned ELK commit (AD-2), and the text of the oracle's build manifest that
# a cache salt or a sweep stamp hashes (issue #260). Sourced, not executed, by every script that calls one of its
# functions, after ROOT is set: directly, or through tools/vectors/vector-cache.sh, which sources it.
#   oracle_pin       prints the pinned commit, the content of $ROOT/tools/oracle/ELK_COMMIT without white space.
#   oracle_manifest  prints $ELK_ORACLE_DIR/oracle-build.json without its "builtAt":"<value>", member: the commit, the
#                    patch list, the JDK line and the jars map. A `build.sh --record-only`, or a rebuild that leaves all
#                    of those as they were, changes builtAt alone, and must turn neither the vector cache (issue #183)
#                    nor a sweep (issue #257) stale: vc_salt and every compute_stamp hash this text.
# Each prints its text and a newline, or prints the shell's or sed's message on stderr, nothing on stdout, and fails. A
# caller checks the status where errexit does not: `manifest="$(oracle_manifest)" || return` in vc_salt, and
# `oracle_manifest || exit` in the brace group a compute_stamp pipes into shasum.
# ROOT and ELK_ORACLE_DIR are read when a function is called; a script that needs the pin only sets no ELK_ORACLE_DIR.
# ORACLE_IDENTITY is this file's path. vc_run hashes the file into every vector cache salt, so any edit here, a comment
# too, makes every cached recorder cold once. The sweep stamps hash the text oracle_manifest prints, not this file.
# test/architecture/oracle-identity.fitness.test.ts keeps a second pin read, and a stamp with its own manifest read, out
# of the other scripts. Scripts that need one field of the manifest (the commit, a jar) still parse it themselves.

# shellcheck disable=SC2034 # read by vector-cache.sh
ORACLE_IDENTITY="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/oracle-identity.sh"

oracle_pin() {
  local pin
  pin="$(tr -d '[:space:]' <"$ROOT/tools/oracle/ELK_COMMIT")" || return
  printf '%s\n' "$pin"
}

oracle_manifest() {
  # Code review: the builtAt strip matches only the exact '"builtAt":"<v>",' form that tools/oracle/build.sh
  # prints; any other form is printed whole, and every entry and sweep goes cold with no diagnostic. Revisit if
  # build.sh's manifest printf format or member order changes.
  # Code review: an empty oracle-build.json prints nothing with status 0, so a salt or stamp is computed without the
  # manifest. Revisit if an interrupted or failed build.sh write can leave the file empty.
  LC_ALL=C sed 's/"builtAt":"[^"]*",//' "$ELK_ORACLE_DIR/oracle-build.json"
}

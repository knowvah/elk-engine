<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: the order recorder's comment and its rerun

## Context

Site A5 of [sites.md](../sites.md): `tools/vectors/LayeredOrderVectors.java:26-27` says the nested paths "are U until
7h". The recorder still records flat levels only (C3), so only that parenthetical is stale. [D2](../decisions.md#d2):
edit it, then prove the recorder's output unchanged.

## Write-set

`tools/vectors/LayeredOrderVectors.java` (the parenthetical of lines 26-27 only); scratch output under
`$TMPDIR/staging-text-cleanup-order/`; the journal.

## Read-set

`tools/vectors/layered-order-vectors.sh`, `tools/vectors/vector-cache.sh` (what `ELK_VECTORS_CACHE=off` skips),
`tools/vectors/LayeredCompoundVectors.java` header (where the nested paths are recorded now).

## Steps

1. Replace the parenthetical with a true one, for example "(the GraphInfoHolder child graphs,
   sweepInHierarchicalNodes and the hierarchical greedy switch are recorded by LayeredCompoundVectors.java,
   layered-compound.json)". Keep "Flat levels only (C3): a nested LGraph stops the recording". Comment lines only.
2. Check `uptime` (below 12, else wait) and that the oracle stamp is current (README step 4). Run detached:
   `nohup nice -n 10 bash -c 'ELK_VECTORS_CACHE=off tools/vectors/layered-order-vectors.sh "$TMPDIR/staging-text-cleanup-order"; echo "exit $?"' >"$TMPDIR/staging-text-cleanup-order.log" 2>&1 &`
   and poll for it.
3. `cmp "$TMPDIR/staging-text-cleanup-order/layered-order.json" test/golden/refs/java/layered-order.json` must exit 0.
   Journal the exit codes, the byte count (3,761,948 at planning), the wall time and the load at start. A difference is
   stop 4: never copy the scratch file into `test/golden/refs/`.
4. `git status --porcelain test/golden/refs/` empty; temporary commit `wip(staging-text-cleanup): t3`.

## Acceptance criteria

- Given the edited recorder, when run cold, then its `layered-order.json` is byte-identical to the committed ref.
- Given `git diff <base> -- tools/vectors/LayeredOrderVectors.java`, then only `//` comment lines differ.
- Given `test/golden/refs/`, then nothing in it changed.

## Observability

N/A: no runtime behaviour changes.

## Rollback

Reversible: revert the squashed commit.

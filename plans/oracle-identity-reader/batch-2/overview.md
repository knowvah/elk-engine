<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: prose, then a review before the cold runs

An edit to `vector-cache.sh`, the reader or a recorder script after batch 3 has started costs the cold runs again. So everything that may still
change these files happens here.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T4](T4-prose.md) | Docs and agent notes | inline | 4 docs, 4 notes | T3 | [x] |
| [T5](T5-review.md) | Review of the whole diff | `code-reviewer`, read-only | nothing; fixes go to the files of T2-T4 | T4 | [x] |

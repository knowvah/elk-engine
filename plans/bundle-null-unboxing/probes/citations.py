#!/usr/bin/env python3
# SPDX-License-Identifier: EPL-2.0
"""Checks that each unboxing of search 6 that is not a property read is cited in `unboxing-collections.md`.

usage: unboxings.py | citations.py      from the repository root

A property read is a call of some `getProperty`, or another call that takes or asks an `IProperty` (`get(IProperty)`,
`getIndividualOrDefault`, `getIndividualOrInherited`, `getDefault`). A citation is `File.java:12`, then `:34` or `:34-36`
of the same file in the same line of the document. Lines that no row cites are printed, with exit code 1.
"""
import re, sys
from pathlib import Path

AUDIT = Path(__file__).resolve().parent.parent / 'unboxing-collections.md'
CITATION = re.compile(r'`(?:(\w+\.java))?:(\d+)(?:-(\d+))?')


def cited():
    found = set()
    for text in AUDIT.read_text().split('\n'):
        source = None
        for hit in CITATION.finditer(text):
            source = hit[1] or source
            found.update((source, line) for line in range(int(hit[2]), int(hit[3] or hit[2]) + 1))
    return found


rows = [line.rstrip('\n').split('\t') for line in sys.stdin]
calls = sum('getProperty' in row[4] for row in rows)
boxes = [row for row in rows if 'getProperty' not in row[4] and 'IProperty' not in row[4]]
known = cited()
missing = [row for row in boxes if (row[1].split(':')[0], int(row[1].split(':')[1])) not in known]
for row in missing:
    print('not cited\t' + '\t'.join(row))
layered = sum(row[0] == 'alg.layered' for row in boxes)
print(f'{len(rows)} rows: {calls} getProperty calls, {len(rows) - calls - len(boxes)} other property reads, '
      f'{len(boxes)} boxes ({layered} in alg.layered, {len(boxes) - layered} elsewhere), {len(missing)} not cited')
sys.exit(1 if missing or not boxes else 0)

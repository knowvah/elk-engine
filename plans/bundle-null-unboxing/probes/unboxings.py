#!/usr/bin/env python3
# SPDX-License-Identifier: EPL-2.0
"""Every unboxing of the in-scope bundles, read from the byte code of the oracle jars (search 6 of the audit).

usage: unboxings.py [bundle ...]     from the repository root; default: all jars of oracle-build.json
A bundle is named as in the output (`alg.vertiflex`) or in full. The oracle is $ELK_ORACLE_DIR, default ../elk-oracle. The
number of rows goes to stderr; a row without a source line stops the run, since the audit cites lines.
A row: bundle, file:line, method, unboxing method, the instruction that produced the box. javac compiles each unboxing
(JLS 5.1.8) to an `invokevirtual` of `<Box>.<primitive>Value()`. A box that comes off the stack of several branches (a
conditional expression) shows the producer of its last branch.

unboxings.py --lambdas [bundle ...]
The unboxings javac does not compile: a method reference or lambda whose parameter is primitive where the functional
interface passes a box (`max(Integer::compare)`), or whose box result the interface returns as a primitive. The lambda
metafactory adapts those at run time. A row: bundle, class, implementation method, interface type, why.
"""
import json, os, re, subprocess, sys

ORACLE = os.environ.get('ELK_ORACLE_DIR', os.path.join(os.getcwd(), '..', 'elk-oracle'))
PREFIX = 'org.eclipse.elk.'
try:
    with open(os.path.join(ORACLE, 'oracle-build.json')) as build:
        JARS = json.load(build)['jars']
except OSError as error:
    sys.exit(f'unboxings.py: no oracle at {ORACLE} (set ELK_ORACLE_DIR, or run tools/oracle/build.sh): {error}')
BOX = re.compile(r'invokevirtual #\d+\s+// Method java/lang/(Integer|Double|Boolean|Float|Long|Character|Short|Byte|Number)\.((?:int|double|boolean|float|long|char|short|byte)Value)')
INSTR = re.compile(r'^\s+(\d+): (\S.*)$')
LINE = re.compile(r'^\s+line (\d+): (\d+)$')
METHOD = re.compile(r'^  \S.*\);?$|^  static \{\};$|^  \S.*\) throws .*;$')


def tool(*command):
    """The output of a JDK tool; its own message when it fails."""
    try:
        return subprocess.run(command, capture_output=True, text=True, check=True).stdout
    except FileNotFoundError:
        sys.exit(f'unboxings.py: {command[0]} is not on the PATH (a JDK 21 has it)')
    except subprocess.CalledProcessError as error:
        sys.exit(f'unboxings.py: {command[0]} failed: {error.stderr}')


def bundles(names):
    full = [name if name.startswith(PREFIX) else PREFIX + name for name in names] or list(JARS)
    unknown = [name for name in full if name not in JARS]
    if unknown:
        sys.exit(f'unboxings.py: no jar for {", ".join(unknown)}; known: {", ".join(JARS)}')
    return full


def producer(instrs, i):
    """The instruction before `i` that is not the cast of the box or a store and load of nothing."""
    for pc, text in reversed(instrs[:i]):
        if not text.startswith('checkcast'):
            return re.sub(r'\s+', ' ', re.sub(r'#\d+(, +\d+)?\s*', '', text)).replace('// ', '')
    return '?'


def rows(jar):
    names = tool('jar', 'tf', jar).split()
    classes = [n[:-6].replace('/', '.') for n in names if n.endswith('.class')]
    for start in range(0, len(classes), 400):
        out = tool('javap', '-c', '-l', '-p', '-cp', jar, *classes[start:start + 400])
        source, method, instrs, table = '?', '?', [], []
        def flush():
            for i, (pc, text) in enumerate(instrs):
                hit = BOX.search(text)
                if hit:
                    line = max((entry for entry in table if entry[1] <= pc), key=lambda entry: entry[1], default=(0, 0))[0]
                    yield source, method, line, f'{hit[1]}.{hit[2]}', producer(instrs, i)
        for text in out.split('\n'):
            if text.startswith('Compiled from'):
                yield from flush(); instrs, table = [], []
                source = text.split('"')[1]
            elif METHOD.match(text):
                yield from flush(); instrs, table = [], []
                method = re.sub(r'\(.*', '', text.strip()).split(' ')[-1]
            elif (hit := INSTR.match(text)):
                instrs.append((int(hit[1]), hit[2]))
            elif (hit := LINE.match(text)):
                table.append((int(hit[1]), int(hit[2])))
        yield from flush()


HANDLE = re.compile(r'^\s+#\d+ REF_\w+ (\S+)$')
TYPE = re.compile(r'^\s+#\d+ (\(.*\)\S+)$')
BOXED = re.compile(r'^Ljava/lang/(Integer|Double|Boolean|Float|Long|Character|Short|Byte|Number);$')


def split(desc):
    """The parameter types and the return type of a method descriptor."""
    params, result = desc[1:].split(')')
    return re.findall(r'\[*(?:L[^;]+;|[A-Z])', params), result


def adapted(jar):
    names = tool('jar', 'tf', jar).split()
    classes = [n[:-6].replace('/', '.') for n in names if n.endswith('.class')]
    for start in range(0, len(classes), 400):
        out = tool('javap', '-v', '-p', '-cp', jar, *classes[start:start + 400])
        owner, erased, handle = '?', None, None
        for text in out.split('\n'):
            if text.startswith('  this_class:'):
                owner = text.split('// ')[1]
            elif (hit := HANDLE.match(text)):
                handle = hit[1]
            elif (hit := TYPE.match(text)):
                if handle is None:
                    erased = hit[1]
                    continue
                name, desc = handle.split(':', 1)
                (given, _), (taken, gives) = split(hit[1]), split(desc)
                pairs = list(zip(reversed(given), reversed(taken)))
                why = [f'parameter {g} to {t}' for g, t in pairs if BOXED.match(g) and len(t) == 1]
                if BOXED.match(gives) and len(split(erased)[1]) == 1 and split(erased)[1] != 'V':
                    why.append(f'result {gives} to {split(erased)[1]}')
                # the receiver of an unboxing method itself, such as Double::doubleValue
                if BOX_METHOD.match(name):
                    why.append('the method unboxes')
                if why:
                    yield owner, name, hit[1], '; '.join(why)
                handle = None
            elif 'REF_invokeStatic java/lang/invoke' in text:
                erased = handle = None


BOX_METHOD = re.compile(r'^java/lang/(Integer|Double|Boolean|Float|Long|Number)\.\w+Value$')

count = 0
if sys.argv[1:2] == ['--lambdas']:
    for bundle in bundles(sys.argv[2:]):
        for row in adapted(JARS[bundle]):
            print('\t'.join([bundle.replace(PREFIX, ''), *row]))
            count += 1
else:
    for bundle in bundles(sys.argv[1:]):
        for source, method, line, unboxing, box in sorted(rows(JARS[bundle]), key=lambda r: (r[0], r[2])):
            if line == 0:
                sys.exit(f'unboxings.py: no source line for {unboxing} in {source}, {method}')
            print('\t'.join([bundle.replace(PREFIX, ''), f'{source}:{line}', method.split('.')[-1], unboxing, box]))
            count += 1
print(f'{count} rows', file=sys.stderr)

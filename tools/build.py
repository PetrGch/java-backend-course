#!/usr/bin/env python3
"""Build section pages: src/*.src.html -> sections/*.html.

- <pre class="code" ...>RAW CODE</pre>  -> inner text is dedented and HTML-escaped.
- <pre class="code" data-file="path/in/labs"></pre> -> file content is inlined from the labs project.
"""
import html, re, sys, textwrap, pathlib

REPO = pathlib.Path(__file__).resolve().parents[1]
SRC = REPO / 'course-src' / 'sections'
OUT = REPO / 'docs' / 'sections'
LABS = REPO / 'labs'
PRE = re.compile(r'(<pre class="code"([^>]*)>)(.*?)(</pre>)', re.S)

def fix(m):
    open_tag, attrs, body, close = m.groups()
    f = re.search(r'data-file="([^"]+)"', attrs)
    if f and not body.strip():
        p = LABS / f.group(1)
        if not p.exists():
            sys.exit(f'missing lab file: {p}')
        body = p.read_text()
    else:
        body = html.unescape(body)
    body = textwrap.dedent(body.strip('\n')).rstrip()
    return open_tag + html.escape(body, quote=False) + close

for src in sorted(SRC.glob('*.src.html')):
    out = PRE.sub(fix, src.read_text())
    dst = OUT / src.name.replace('.src', '')
    dst.write_text(out)
    n = out.count('class="slide')
    print(f'{dst.name}: {n} slides, {len(out)//1024} KB')

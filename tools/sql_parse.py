"""Tokenise 'Combined pharma.sql' (INSERT headers were stripped from most statements)."""
import re

def split_blocks(text):
    parts = re.split(r'^-- Drug: (.+)$', text, flags=re.M)
    # parts[0] = preamble; then name, body, name, body...
    return [(parts[i].strip(), parts[i + 1]) for i in range(1, len(parts), 2)]

def split_statements(body):
    """Split on ';' outside quotes. Returns list of statement strings (comments removed)."""
    out, buf, q, i, n = [], [], False, 0, len(body)
    while i < n:
        c = body[i]
        if q:
            buf.append(c)
            if c == '\\' and i + 1 < n and body[i + 1] == "'": buf.append("'"); i += 2; continue
            if c == "'":
                if i + 1 < n and body[i + 1] == "'": buf.append("'"); i += 1
                else: q = False
        else:
            if c == "'": q = True; buf.append(c)
            elif c == '-' and body.startswith('--', i):
                j = body.find('\n', i); i = n if j < 0 else j; continue
            elif c == ';':
                s = ''.join(buf).strip()
                if s: out.append(s)
                buf = []
            else: buf.append(c)
        i += 1
    s = ''.join(buf).strip()
    if s and not s.startswith('```'): out.append(s)
    return out

def parse_values(stmt):
    """Return (table, columns, rows). rows: list of lists of python values.
    Sub-selects become ('REF', raw_text). table/columns None for header-less statements."""
    table = cols = None
    m = re.match(r'^INSERT\s+INTO\s+(\w+)\s*\(([^)]*)\)\s*VALUES', stmt, re.S | re.I)
    if m:
        table = m.group(1)
        cols = [c.strip().strip('`') for c in m.group(2).split(',')]
        body = stmt[m.end():]
    else:
        m = re.match(r'^VALUES', stmt, re.I)
        if not m: return None, None, None
        body = stmt[m.end():]
    rows, i, n = [], 0, len(body)
    def skip_ws(i):
        while i < n and body[i] in ' \n\t\r,': i += 1
        return i
    i = skip_ws(0)
    while i < n and body[i] == '(':
        i += 1; row = []
        while True:
            while i < n and body[i] in ' \n\t\r': i += 1
            c = body[i]
            if c == "'":
                j = i + 1; s = []
                while True:
                    if body[j] == '\\' and body[j + 1:j + 2] == "'": s.append("'"); j += 2; continue
                    if body[j] == "'":
                        if j + 1 < n and body[j + 1] == "'": s.append("'"); j += 2; continue
                        break
                    s.append(body[j]); j += 1
                row.append(''.join(s)); i = j + 1
            elif c == '(':
                depth, j, qq = 0, i, False
                while True:
                    ch = body[j]
                    if qq:
                        if ch == '\\' and body[j + 1:j + 2] == "'": j += 1
                        elif ch == "'":
                            if body[j + 1:j + 2] == "'": j += 1
                            else: qq = False
                    else:
                        if ch == "'": qq = True
                        elif ch == '(': depth += 1
                        elif ch == ')':
                            depth -= 1
                            if depth == 0: break
                    j += 1
                row.append(('REF', body[i + 1:j])); i = j + 1
            else:
                m2 = re.match(r'NULL|-?\d+(?:\.\d+)?', body[i:], re.I)
                if not m2: raise ValueError('bad token near: ' + body[i:i + 60])
                tok = m2.group(0); row.append(None if tok.upper() == 'NULL' else float(tok) if '.' in tok else int(tok)); i += len(tok)
            while i < n and body[i] in ' \n\t\r': i += 1
            if body[i] == ',': i += 1; continue
            if body[i] == ')': i += 1; break
            raise ValueError('unexpected: ' + body[i:i + 40])
        rows.append(row); i = skip_ws(i)
    return table, cols, rows

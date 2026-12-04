import re, unicodedata

def slug(s):
    s = unicodedata.normalize('NFKD', s).encode('ascii', 'ignore').decode()
    s = re.sub(r'[^A-Za-z0-9]+', '-', s.lower()).strip('-')
    return s or 'x'

def strip_paren(s):
    return re.sub(r'\s*\([^)]*\)', '', s).strip()

def parens(s):
    return re.findall(r'\(([^)]*)\)', s)

def norm(s):
    s = unicodedata.normalize('NFKD', s).encode('ascii', 'ignore').decode().lower()
    s = re.sub(r'[^a-z0-9]+', ' ', s)
    return re.sub(r'\s+', ' ', s).strip()

def mnorm(s):
    """Matching normalisation: also folds possessives (Crohn's == Crohn)."""
    s = re.sub(r"['\u2019]s\b", '', s)
    return norm(s.replace("'", '').replace('\u2019', ''))

def pretty(k):
    k = re.sub(r'([a-z])([A-Z])', r'\1 \2', k).replace('_', ' ')
    return k[:1].upper() + k[1:]

def flat(v, indent=0):
    """Flatten arbitrary JSON into readable text: lists -> bullets, dicts -> 'Key: value' lines."""
    pad = '  ' * indent
    if v is None: return ''
    if isinstance(v, bool): return 'Yes' if v else 'No'
    if isinstance(v, (int, float)): return str(v)
    if isinstance(v, str): return v.strip()
    if isinstance(v, list):
        out = []
        for x in v:
            if isinstance(x, (dict, list)):
                t = flat(x, indent + 1)
                if t: out.append(pad + '• ' + t.lstrip())
            else:
                t = flat(x)
                if t: out.append(pad + '• ' + t)
        return '\n'.join(out)
    if isinstance(v, dict):
        out = []
        for k, x in v.items():
            if k in ('keywords',) and isinstance(x, list): continue
            t = flat(x, indent + 1)
            if not t: continue
            if '\n' in t or isinstance(x, (list, dict)): out.append(pad + pretty(k) + ':\n' + t)
            else: out.append(pad + pretty(k) + ': ' + t)
        return '\n'.join(out)
    return str(v)

def first_sentence(t, n=220):
    t = re.sub(r'\s+', ' ', (t or '').strip())
    if not t: return ''
    m = re.match(r'(.+?[.!?])(\s|$)', t)
    s = m.group(1) if m else t
    return s if len(s) <= n else s[:n - 1].rstrip() + '…'

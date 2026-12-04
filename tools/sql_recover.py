"""Recover structured drug records from the header-less 'Combined pharma.sql'.

Statement kinds are inferred from (a) the fixed per-drug statement order, (b) arity / number of
sub-selects and (c) value vocabularies. Validated against the 41 statements that kept their INSERT header.
"""
import re, collections
import sql_parse as S

CITE = re.compile(r'\s*\[\d+(?:\s*,\s*\d+)*\]')
def clean(v):
    return CITE.sub('', v).strip() if isinstance(v, str) else v

AE_RX = re.compile(r'^(very )?(common|uncommon|rare)|^none$|^red[_ ]flag|^serious|^severe|^frequency|^unknown|^not known|^isolated', re.I)
AE_SEV = {'common', 'uncommon', 'rare', 'very common', 'very rare', 'serious', 'frequency not known', 'unknown', 'severe'}
IX_SEV = {'high', 'moderate', 'minor', 'none', 'severe', 'major', 'mild', 'low'}
POP = re.compile(r'adult|child|neonate|infant|elderly|adolescent|paediatric|pediatric|all ages|women|men|patients', re.I)
TARGET_TYPES = {'receptor','enzyme','channel','transporter','protein','other','dna','immune system','ribosome','ion','antigen',
                'cytokine','substrate','unknown','cell wall','cell membrane','rna','hormone','ion channel','membrane','virus',
                'peptidoglycan','bacterial','tubulin','coagulation factor','vitamin','mineral','organelle','nucleic acid','cell'}
PK_COLS = ['absorption', 'distribution', 'metabolism', 'excretion', 'half_life', 'bioavailability']
PK_RX = {
    'absorption': r'absor|oral(ly)?\b|peak|tmax|rapid|slow|well absorbed|food',
    'distribution': r'distribut|protein[- ]bind|volume|tissue|cross|csf|plasma protein|bound',
    'metabolism': r'metabol|cyp\d|liver|hepatic|conjugat|hydroly|first[- ]pass|glucuronid',
    'excretion': r'excret|urine|renal|faec|feces|bile|biliar|eliminat|kidney|unchanged',
    'half_life': r'half[- ]life|\d\s*(-|to|–)?\s*\d*\s*(hours?|hrs?|h\b|minutes?|mins?|days?|weeks?)',
    'bioavailability': r'^~?\s*\d+(\.\d+)?\s*(-|–|to)?\s*\d*\s*%|bioavail|^\s*(high|low|variable|complete|poor)\b',
}
PK_RX = {k: re.compile(v, re.I) for k, v in PK_RX.items()}

def assign_pk(strings):
    """Order-preserving assignment of N strings to the 6 PK columns maximising keyword evidence."""
    n = len(strings)
    if n == 0: return []
    NEG = -10**9
    best = {}
    def score(s, col):
        if s is None: return 0
        sc = 0
        if PK_RX[col].search(s): sc += 3
        for other, rx in PK_RX.items():
            if other != col and rx.search(s): sc -= 1
        return sc
    # dp over (string index, last column index)
    dp = [[NEG] * (len(PK_COLS) + 1) for _ in range(n + 1)]
    bk = [[None] * (len(PK_COLS) + 1) for _ in range(n + 1)]
    dp[0][0] = 0
    for i in range(1, n + 1):
        for c in range(1, len(PK_COLS) + 1):
            for p in range(0, c):
                if dp[i - 1][p] == NEG: continue
                v = dp[i - 1][p] + score(strings[i - 1], PK_COLS[c - 1])
                if v > dp[i][c]: dp[i][c] = v; bk[i][c] = p
    c = max(range(1, len(PK_COLS) + 1), key=lambda x: dp[n][x]); out = []
    for i in range(n, 0, -1):
        out.append((PK_COLS[c - 1], strings[i - 1], score(strings[i - 1], PK_COLS[c - 1]) > 0)); c = bk[i][c]
    return list(reversed(out))

REF_DRUG = re.compile(r"generic_name\s*=\s*'((?:[^']|'')*)'")
REF_FORM = re.compile(r"formula\s*=\s*'((?:[^']|'')*)'(?:\s+AND\s+route\s*=\s*'((?:[^']|'')*)')?")

def ref_drug(ref):
    m = REF_DRUG.search(ref[1]); return m.group(1).replace("''", "'") if m else None
def ref_form(ref):
    m = REF_FORM.search(ref[1])
    return (m.group(1).replace("''", "'"), (m.group(2) or '').replace("''", "'")) if m else (None, None)

def classify(stmts):
    """stmts: list of rows-lists in file order for one drug block. Returns list of (kind, rows)."""
    out, stage = [], 0          # stage = index of the next expected kind in ORDER
    ORDER = ['pk', 'targets', 'indications', 'dosing', 'adverse', 'contra', 'interactions', 'monitoring', 'pregnancy']
    arity2 = 0
    for tb, rows in stmts:
        r = rows[0]; nref = sum(isinstance(v, tuple) for v in r); a = len(r)
        kind = None
        if tb: kind = {'drugs': 'drug', 'pharmacokinetics': 'pk', 'molecular_targets': 'targets', 'indications': 'indications',
                       'dosing_rules': 'dosing', 'adverse_effects': 'adverse', 'contraindications': 'contra',
                       'interactions': 'interactions', 'monitoring': 'monitoring', 'pregnancy_lactation': 'pregnancy',
                       'formulations': 'formulations'}.get(tb)
        elif nref == 0: kind = 'drug' if a == 6 else 'formulations'
        elif nref == 2: kind = 'dosing'
        else:
            s1 = r[1].strip().lower() if isinstance(r[1], str) else ''
            s2 = r[2].strip().lower() if a > 2 and isinstance(r[2], str) else ''
            seen = {k for k, _ in out}
            first = not (seen - {'drug', 'formulations'})
            if a == 3 and s1 in TARGET_TYPES: kind = 'targets'
            elif a == 4 and (s1 in AE_SEV or AE_RX.match(s1)): kind = 'adverse'
            elif first: kind = 'pk'
            elif a == 4 and POP.search(s2): kind = 'indications'
            elif a == 5 and s2 in IX_SEV: kind = 'interactions'
            elif a >= 5 and sum(1 for v in r[1:-1] if isinstance(v, str) and len(v) <= 14 and re.match(r'^[A-DX]\d?\b|^L[1-5]\b|^Not\b|^Unknown\b', v.strip())) == 2: kind = 'pregnancy'
            elif a == 2: kind = 'contra_or_mon'
            elif a == 4: kind = 'adverse' if ({'dosing', 'indications'} & seen) else 'indications'
            elif a == 3: kind = 'targets' if 'indications' not in seen else 'monitoring'
            elif a == 5: kind = 'interactions' if 'adverse' in seen else 'pk'
            elif a == 6: kind = 'pk' if any(isinstance(v, str) and re.search(r'absor|metabol|excret|half', v, re.I) for v in r[1:]) else 'pregnancy'
        if kind is None:
            # fall back to order: next expected kind that this arity could be
            kind = 'unclassified'
        out.append((kind, rows))
        if kind in ORDER: stage = ORDER.index(kind) + 1
    # resolve contra vs monitoring by position relative to interactions
    kinds = [k for k, _ in out]
    for idx, (k, rows) in enumerate(out):
        if k == 'contra_or_mon':
            after_ix = 'interactions' in kinds[:idx]
            before_ix = 'interactions' in kinds[idx + 1:]
            if after_ix: nk = 'monitoring'
            elif before_ix: nk = 'contra'
            else:
                txt = ' '.join(str(v) for r in rows for v in r[1:] if isinstance(v, str)).lower()
                nk = 'monitoring' if re.search(r'monitor|function|level|count|inr|ecg|blood pressure|glucose|bp\b|weight|height|test|serum|uric|lft|u&e|plasma', txt) else 'contra'
                # if a 'contra' already seen, a second arity-2 block is monitoring
                if nk == 'contra' and 'contra' in [x for x, _ in out[:idx]]: nk = 'monitoring'
            out[idx] = (nk, rows)
    return out

def recover(text):
    drugs, order, stray, stats = {}, [], [], collections.Counter()
    for name, body in S.split_blocks(text):
        stmts = []
        for st in S.split_statements(body):
            try: tb, cols, rows = S.parse_values(st)
            except Exception: stats['parse_error'] += 1; continue
            if rows: stmts.append((tb, rows))
        for kind, rows in classify(stmts):
            stats[kind] += 1
            if kind == 'drug':
                for r in rows:
                    g, brands, cls, sub, moa, notes = [clean(x) for x in (r + [None] * 6)[:6]]
                    d = drugs.setdefault(g, {'generic_name': g, 'brands': brands, 'class': cls, 'subclass': sub, 'moa': moa,
                        'notes': notes, 'pk': [], 'targets': [], 'indications': [], 'dosing': [], 'adverse': [], 'contra': [],
                        'interactions': [], 'monitoring': [], 'pregnancy': [], 'block': name})
                    if g not in order: order.append(g)
                continue
            if kind in ('formulations', 'unclassified'):
                stray.append((name, kind, rows)); continue
            for r in rows:
                dn = ref_drug(r[0]) if isinstance(r[0], tuple) else None
                target = drugs.get(dn) or drugs.get(name)
                if target is None: stray.append((name, kind, [r])); continue
                if dn and dn != name: stats['cross_ref'] += 1
                vals = [clean(v) for v in r[1:]]
                if kind == 'pk':
                    target['pk'].extend(assign_pk(vals))
                elif kind == 'targets': target['targets'].append({'type': vals[0], 'name': vals[1] if len(vals) > 1 else None})
                elif kind == 'indications':
                    target['indications'].append({'condition': vals[0], 'population': vals[1] if len(vals) > 1 else None,
                                                  'source': vals[2] if len(vals) > 2 else None})
                elif kind == 'dosing':
                    f, route = ref_form(r[2])
                    parts = [v for v in vals[2:-1] if v]
                    target['dosing'].append({'population': vals[0], 'formulation': f, 'route': route, 'parts': parts, 'source': vals[-1]})
                elif kind == 'adverse':
                    target['adverse'].append({'severity': vals[0], 'effect': vals[1], 'mechanism': vals[2] if len(vals) > 2 else None})
                elif kind == 'contra': target['contra'].append(vals[0])
                elif kind == 'monitoring': target['monitoring'].append(vals[0])
                elif kind == 'interactions':
                    target['interactions'].append({'drug': vals[0], 'severity': vals[1], 'mechanism': vals[2], 'consequence': vals[3] if len(vals) > 3 else None})
                elif kind == 'pregnancy':
                    mid = [v for v in vals[:-1]]
                    cats = [v for v in mid if isinstance(v, str) and len(v) <= 14]
                    notes = [v for v in mid if isinstance(v, str) and len(v) > 14]
                    pn = next((n for n in notes if not re.search(r'lactation|breast|infant|milk', n, re.I)), notes[0] if notes else None)
                    ln = next((n for n in notes if n != pn), None)
                    target['pregnancy'].append({'pregnancy_category': cats[0] if cats else None, 'pregnancy_notes': pn,
                                                'lactation_category': cats[1] if len(cats) > 1 else None, 'lactation_notes': ln,
                                                'source': vals[-1]})
    for d in drugs.values():
        for k in ('pk', 'targets', 'indications', 'dosing', 'adverse', 'contra', 'interactions', 'monitoring', 'pregnancy'):
            seen, uniq = set(), []
            for x in d[k]:
                key = repr(x)
                if key not in seen: seen.add(key); uniq.append(x)
            d[k] = uniq
    return drugs, order, stray, stats

if __name__ == '__main__':
    import sys
    t = open(sys.argv[1], encoding='utf-8').read()
    drugs, order, stray, stats = recover(t)
    print(len(drugs), 'drugs', dict(stats), 'stray', len(stray))

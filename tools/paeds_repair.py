"""Repair + parse 'Combined paediatrics.json'.

The file is structurally damaged (invalid JSON):
  * stray unescaped double quotes inside string values
  * system arrays not closed / system headers missing (records of 9 systems are concatenated)
  * 'treatment' objects missing their closing brace in ~40 records
So we parse record-by-record and group by id prefix instead of trusting top-level structure.
"""
import json, re

KV = re.compile(r'^(\s*"[^"\\]+":\s*)"(.*)"(,?)\s*$')
IT = re.compile(r'^(\s*)"(.*)"(,?)\s*$')

HASKEY = re.compile(r'^\s*"[^"\\]+":')

def _esc(mid): return re.sub(r'(?<!\\)"', r'\\"', mid)

def _fixline(l):
    m = KV.match(l)
    if m: return m.group(1) + '"' + _esc(m.group(2)) + '"' + m.group(3)
    m = IT.match(l)
    if m and not re.match(r'^\s*"[^"\\]+":', l):
        return m.group(1) + '"' + _esc(m.group(2)) + '"' + m.group(3)
    return l

def salvage(block, ind):
    """Best effort for records whose inner treatment block is mangled: keep every cleanly parseable
    top-level text field, the filters, the non-pharmacological list and the drug names."""
    top = ind + '  '
    rec = {'_salvaged': True}
    for l in block:
        m = re.match(r'^' + top + r'"(id|name|etiology|pathogenesis|clinicalFeatures|diagnosis|management|prognosis)": (".*"),?\s*$', l)
        if m:
            try: rec[m.group(1)] = json.loads(m.group(2))
            except Exception: pass
    if 'id' in rec and not re.match(r'^[A-Za-z]+\d+$', rec['id']):
        rec['etiology'] = rec.pop('id')           # id line held etiology text; id/name lost in the source
    if 'id' not in rec: rec['id'] = None
    if 'name' not in rec: rec['name'] = None
    if rec['id'] is None and rec['name'] is None and 'pathogenesis' not in rec: return None
    if 'etiology' not in rec:
        for l in block:
            if l.startswith(top + '"') and not HASKEY.match(l) and len(l.strip()) > 25:
                try: rec['etiology'] = json.loads(l.strip().rstrip(','))
                except Exception: pass
                break
    np_, drugs, intreat = [], [], False
    for l in block:
        if l.strip().startswith('"nonPharmacological"'): intreat = True; continue
        if intreat:
            if l.strip().startswith(']'): intreat = False
            else:
                try: np_.append(json.loads(l.strip().rstrip(',')))
                except Exception: pass
    for l in block:
        m = re.match(r'^\s*"drug": (".*"),?\s*$', l)
        if m:
            try: drugs.append({'drug': json.loads(m.group(1))})
            except Exception: pass
    rec['treatment'] = {'nonPharmacological': np_, 'pharmacological': drugs}
    flt, cur = {}, None
    for l in block:
        m = re.match(r'^\s*"(etiology|clinical|diagnosis|treatment)": \[(.*)$', l)
        in_f = True
        if m and len(l) - len(l.lstrip()) > len(top):
            cur = m.group(1); flt[cur] = []
            rest = m.group(2)
            if rest.strip().rstrip(',').endswith(']'):
                try: flt[cur] = json.loads('[' + rest.strip().rstrip(','))
                except Exception: pass
                cur = None
            continue
        if cur:
            if l.strip().startswith(']'): cur = None
            else:
                try: flt[cur].append(json.loads(l.strip().rstrip(',')))
                except Exception: pass
    rec['filters'] = flt
    return rec

def parse(path, log=None):
    lines = open(path, encoding='utf-8').read().split('\n')
    recs, bad, stats = [], [], {'quote_fix': 0, 'brace_fix': 0}
    i = 0
    while i < len(lines):
        m = re.match(r'^(\s*)\{$', lines[i])
        if m and i + 1 < len(lines) and re.match(r'^\s*"id":', lines[i + 1]):
            ind = m.group(1)
            j = i + 1
            missing_close = False
            while not re.match(r'^' + ind + r'\},?\s*$', lines[j]):
                if re.match(r'^' + ind + r'\{$', lines[j]) and re.match(r'^\s*"id":', lines[j + 1]):
                    missing_close = True   # record never closed; next record starts here
                    break
                j += 1
            block = lines[i:j] + [ind + '}'] if missing_close else lines[i:j + 1]
            if missing_close:
                stats['missing_close'] = stats.get('missing_close', 0) + 1
                j -= 1
            fixed = [_fixline(x) for x in block]
            # key-less lines (key name lost in the source): restore etiology key / filters.etiology list
            top = ind + '  '
            for k, l in enumerate(fixed):
                if l.startswith(top + '"') and not l.startswith(top + ' ') and len(l.strip()) > 25 and not HASKEY.match(l):
                    fixed[k] = top + '"etiology": ' + l.strip(); stats['etiology_key'] = stats.get('etiology_key', 0) + 1
                if l == top + '"filters": {' and k + 1 < len(fixed) and not HASKEY.match(fixed[k + 1]):
                    fixed.insert(k + 1, top + '  "etiology": [')
                    for q in range(k + 3, len(fixed)):
                        if re.match(r'^' + top + r'  \},?\s*$', fixed[q]):
                            fixed[q] = top + '  ],'; break
                    stats['filters_etiology'] = stats.get('filters_etiology', 0) + 1
                    break
            txt = '\n'.join(fixed).rstrip().rstrip(',')
            if txt.count('{') - txt.count('}') == 1:
                # treatment object never closed: close it before the next top-level key
                for k, l in enumerate(fixed):
                    if re.match(r'^' + ind + r'  "(management|prognosis|filters)":', l):
                        fixed[k - 1] = fixed[k - 1].rstrip().rstrip(',')
                        fixed.insert(k, ind + '  },')
                        stats['brace_fix'] += 1
                        break
                txt = '\n'.join(fixed).rstrip().rstrip(',')
            try:
                recs.append(json.loads(txt))
            except json.JSONDecodeError as e:
                rec = salvage(fixed, ind)
                if rec: recs.append(rec); stats['salvaged'] = stats.get('salvaged', 0) + 1
                else: bad.append((i + 1, e.msg))
            i = j + 1
        else:
            i += 1
    return recs, bad, stats

if __name__ == '__main__':
    import sys, collections
    recs, bad, stats = parse(sys.argv[1])
    print(len(recs), 'records', len(bad), 'bad', stats, bad[:5])
    print(collections.Counter(re.sub(r'\d+$', '', r['id']) for r in recs))

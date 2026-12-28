#!/usr/bin/env python3
"""Structural and traceability checks for 6B pilot graphs. Checks form, not clinical correctness."""
import json, glob, re, os, sys, collections
here = os.path.dirname(os.path.abspath(__file__))
SIXA = os.environ.get('SIXA_DIR')
if not SIXA:
    raise SystemExit('SIXA_DIR is not set: point it at the unzipped 6A-19-batches-singles-closed package')
EV = [e for f in glob.glob(SIXA + '/*-evidence.json') if re.search(r'full\d\d-evidence', f) for e in json.load(open(f))]
T = {}
for f in glob.glob(SIXA + '/*-conditions.json'):
    for t in json.load(open(f))['tests']: T[t['index']] = t
SECTIONS = ['causes','presentation','differentials','investigations','clinical_scores','complications','prognosis_follow_up']
QUOTED = {'evidence', 'evidence_6a'}  # containers of quoted sources
# an amount per volume or per mmol (mg/L, mg/dL, mg per litre, mg/mmol, mg/100 ml) is a lab value, not a dose
DOSE = re.compile(r'\b\d[\d,.]*[\s-]?(?:mg/kg|g/kg|units/kg|m[lL]/kg|mg|mcg|micrograms?|milligrams?|[µμu]g|grams?|g|units?|IU)\b'
                  r'(?!\s*(?:/|per )\s*(?:mmol|micromol|d?[lL]\b|litre|100\s?m[lL]))')
# test-result thresholds from 6A criteria that the pattern cannot tell from a dose; matched as whole phrases only
LAB_PHRASES = ['FEV1 fall 20% or more at PC20 8 mg/mL or less, or PD20 200 ug or less',
               'PD20 above 400 ug',
               'Protein:creatinine 0.3 or more, 300 mg in 24 h']
def own_strings(o, where='', quoted=False):
    if isinstance(o, dict):
        where = o.get('id', where)
        for k, v in o.items():
            if quoted and k == 'supporting_sentences': continue
            yield from own_strings(v, where, quoted or k in QUOTED)
    elif isinstance(o, list):
        for v in o: yield from own_strings(v, where, quoted)
    elif isinstance(o, str):
        yield where, o
err = []; C = collections.Counter(); ids = set()
for f in sorted(glob.glob(here + '/6B-*.json')):
    d = json.load(open(f)); n = os.path.basename(f)
    if d.get('schema_version') != 1 or d.get('review_status') != 'needs-review': err.append(n+': header')
    # Dose check: every string we ship is checked, investigations included. The only skipped strings are the
    # quoted source sentences (supporting_sentences under 'evidence' / 'evidence_6a'), which are verbatim.
    for where, text in own_strings(d):
        for phrase in LAB_PHRASES: text = text.replace(phrase, '')
        for m in DOSE.finditer(text): err.append(f'{n}: dose-like text {m.group(0)!r} at {where or "document"}')
    for e in d['entries']:
        refs = {r['ref_id']: r for r in e['references']}
        for r in refs.values():
            if not (r['url'] and r['version'] and r['accessed'] and (r['published'] or r['updated'])): err.append(n+': undated ref '+r['ref_id'])
        for k in SECTIONS + ['treatment','gaps']:
            if k not in e: err.append(n+': missing '+k)
        items = [(s,i) for s in SECTIONS for i in e[s]] + [('treatment',i) for v in e['treatment'].values() for i in v]
        for s,i in items:
            C[s]+=1; w = f"{n} {i.get('id')}"
            if i['id'] in ids: err.append(w+': duplicate id')
            ids.add(i['id'])
            if i.get('review_status') != 'needs-review': err.append(w+': status')
            ev_urls = {q.get('url') for q in i.get('evidence', [])}
            src_urls = {refs[x['ref_id']]['url'] for x in i.get('sources', []) if x.get('ref_id') in refs}
            if not ev_urls: err.append(w+': no saved evidence')
            if ev_urls - {r['url'] for r in refs.values()}: err.append(w+': evidence url is not a reference of this entry')
            if src_urls - ev_urls: err.append(w+': listed source has no saved sentence')
            if not i.get('sources'): err.append(w+': no source')
            for x in i.get('sources',[]):
                if x['ref_id'] not in refs or not x['locator'] or not x['checked']: err.append(w+': bad source')
            if 'evidence' in i:
                own_urls = {refs[x['ref_id']]['url'].rstrip('/').lower() for x in i['sources'] if x['ref_id'] in refs}
                for q in i['evidence']:
                    if q['url'].rstrip('/').lower() not in own_urls: err.append(w+': evidence URL not in its references '+q['url'])
                    if not (q['supporting_sentences'] and all(q['supporting_sentences'])): err.append(w+': empty evidence')
                if s=='differentials': C['differentials_with_evidence']+=1
            if s=='differentials' and not i.get('evidence'): err.append(w+': differential without evidence')
            if s=='differentials' and not (i.get('distinguishing') and i.get('features_of_alternative')): err.append(w+': differential')
            elif s=='investigations':
                if not i.get('diagnosis_basis'): err.append(w+': no diagnosis_basis')
                idx = i['link']['index_6a']
                if i['status']=='linked':
                    C['linked']+=1
                    for q in i['findings_6a']:
                        m = [c for c in T[idx]['conditions'] if c['condition']==q['condition']]
                        if len(m)!=1 or m[0]['findings']!=q['findings']: err.append(w+': findings differ from 6A')
                        have = [(r['line'], r['url'], r['supporting_sentences']) for r in q['evidence_6a']]
                        want = [(r['line'], r['url'], r['supporting_sentences']) for r in EV if r['test'] == idx and r['condition'] == q['condition']]
                        if have != want: err.append(w+': evidence differs from 6A')
                        if any(r['line'] not in q['findings'] for r in q['evidence_6a']): err.append(w+': evidence line not in findings')
                        if m and (m[0].get('criteria_variants', []) != q['criteria_variants'] or m[0]['sources'] != q['sources_6a']): err.append(w+': criteria or sources differ from 6A')
                        C['lines'] += len(q['findings']); C['lines_with_sentence'] += len({r['line'] for r in q['evidence_6a']})
                    if not i['findings_6a']: err.append(w+': linked but empty')
                else:
                    C['gap']+=1
                    if not i['gap_reason'] or i['findings_6a']: err.append(w+': bad gap')
            elif s!='differentials':
                if not i.get('explanation'): err.append(w+': no explanation')
                elif len(i['explanation']) < 80: err.append(w+': explanation under 80 characters')
                if 'evidence' in i:
                    C['items_with_evidence']+=1
                    if not i['evidence'] or any(not (q['url'].startswith('https://') and q['supporting_sentences'] and all(q['supporting_sentences'])) for q in i['evidence']): err.append(w+': bad item evidence')
        print(f"{n}: items={len(items)} linked={sum(1 for i in e['investigations'] if i['status']=='linked')} gap={sum(1 for i in e['investigations'] if i['status']=='gap')} refs={len(refs)} synthesis_differentials={len(e['differentials'])}")
print('totals', dict(C), 'items', sum(v for k,v in C.items() if k not in('linked','gap','lines','lines_with_sentence','items_with_evidence','differentials_with_evidence')))
print('errors', len(err)); print('\n'.join(err[:40])); sys.exit(1 if err else 0)

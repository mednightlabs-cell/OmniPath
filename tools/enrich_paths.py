"""v38 gap-fill for care paths (run from build_v11 after paths exist).
Adds, for every condition: a Presentation phase, specific (derived) timing on every
phase, first-line/second-line roles + switch text, every TREATS drug as a step, and
doses copied from the same drug elsewhere. Curated per-condition timelines come from
data-src/condition_timeline.json. Anything derived or added is flagged ({{..}} text,
attr added=1 / timing_src=derived|curated) so the UI shows it with dotted underline."""
import hashlib, json, os, re

SRC = 'omni-fill-v41'

# v40 (item 21): a 0–1 confidence for each gap-filled node, packed into path_node_attr (option B:
# no schema change). Curated timelines are trusted most; rule-derived timing least. The build gate
# in build_v11.py fails the release if derived content exceeds 20% of any condition's path.
def _confidence(timing_src, grounded_dose=False, role=''):
    base = {'curated': 0.90, 'derived': 0.45}.get(timing_src, 0.50)
    if grounded_dose:
        base += 0.15                      # a real dose row copied from the drug entry is checkable
    if role == 'first-line':
        base += 0.05
    return round(min(base, 0.95), 2)

def _quality(timing_src, grounded_dose=False):
    if timing_src == 'curated':
        return 'curated'
    return 'copied-dose' if grounded_dose else 'derived-rule'
ONSET = {'Hyperacute (minutes to hours)': ('Onset: minutes to hours', 0, 6, 'hour'),
         'Acute (hours to days)': ('Onset: hours to days', 6, 72, 'hour'),
         'Subacute (days to weeks)': ('Onset: days to weeks', 3, 21, 'day'),
         'Chronic (months to years)': ('Onset: gradual, over months to years', 1, 24, 'month'),
         'Present from birth': ('Present from birth', 0, 0, 'day')}
URG = {'Treat immediately (minutes)': ('within minutes', 0, 1, 'hour', 'Reassess within 1 hour'),
       'Treat urgently (within hours)': ('within 1–6 hours', 1, 6, 'hour', 'Reassess at 24–48 hours'),
       'Treat soon (within days)': ('within 1–3 days', 1, 3, 'day', 'Review at 3–7 days'),
       'Routine (weeks or longer)': ('within 1–2 weeks', 1, 2, 'week', 'Review at 2–6 weeks')}
FOLLOW = {'Resolves with treatment': 'Review after the course ends; confirm resolution',
          'Chronic, long-term management': 'Long-term: review every 3–12 months',
          'Progressive': 'Close follow-up every 1–3 months to track progression',
          'Relapsing or recurrent': 'After each episode; review prevention at 3–6 months',
          'Self-limiting': 'Usually none; review if symptoms persist beyond 2 weeks'}
HOURS = re.compile(r'shock|sepsis|arrest|haemorrhag|hemorrhag|rupture|perforat|anaphyl|respiratory failure|seizure|coma|herniat|arrhythm|asphyx|obstruct', re.I)
YEARS = re.compile(r'stenosis|fibrosis|cirrhosis|cancer|carcinoma|malignan|neuropath|nephropath|retinopath|cardiomyopath|scarring|deformit|dementia|osteopor|infertil|chronic', re.I)
WEEKS = re.compile(r'abscess|recurren|relapse|empyema|effusion|thrombo', re.I)


class W:
    def __init__(self, d):
        self.d = d
        self.nid = d.execute('SELECT COALESCE(MAX(node_id),0) FROM path_node').fetchone()[0] + 1
        self.keys = {r[0] for r in d.execute('SELECT node_key FROM path_node')}
        self.new = 0

    def add(self, pid, parent, kind, title, detail, label, sort, domain='', cat='', ref=None,
            omin=None, omax=None, unit='', attrs=None, prov=('omni-fill', 'derived by rule')):
        d = self.d
        key = 'pn:' + hashlib.sha1(f'v38|{pid}|{parent}|{title}|{sort}'.encode()).hexdigest()[:12]
        while key in self.keys:
            key += 'x'
        self.keys.add(key)
        nid = self.nid
        self.nid += 1
        d.execute('INSERT INTO path_node(node_id,node_key,path_id,parent_id,kind,title,detail,ref_entity_id,'
                  'timing_label,timing_sort,line,review_status,domain,category,population,onset_min,onset_max,'
                  "time_unit,severity,attrs,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,'','draft',?,?,'any',?,?,?,'','{}',0,0)",
                  (nid, key, pid, parent, kind, title, detail, ref, label, sort, domain, cat, omin, omax, unit))
        for k, v in (attrs or {}).items():
            d.execute('INSERT OR REPLACE INTO path_node_attr VALUES (?,?,?)', (nid, k, str(v)))
        sid = SRC if prov[0] == 'omni-fill' else prov[0]
        d.execute('INSERT INTO path_node_source VALUES (?,?,?,?)', (nid, 0, sid, prov[1]))
        self.new += 1
        return nid

    def timing(self, nid, label, omin, omax, unit, src):
        self.d.execute('UPDATE path_node SET timing_label=?,onset_min=?,onset_max=?,time_unit=? WHERE node_id=?',
                       (label, omin, omax, unit, nid))
        self.d.execute('INSERT OR REPLACE INTO path_node_attr VALUES (?,?,?)', (nid, 'timing_src', src))

    def dose(self, nid, agent, pop, route, text, freq, dur, ordn, tag='Omni Path v38 (added)'):
        self.d.execute('INSERT INTO path_node_dose(node_id,agent_ref,population,route,dose_text,frequency_text,'
                       'duration_text,source_tag,ord) VALUES (?,?,?,?,?,?,?,?,?)',
                       (nid, agent, pop, route, text, freq, dur, tag, ordn))


def assert_timeline_keys_exist(timeline, condition_ids, report):
    """v41: a curated timeline whose CON: key matches no condition is almost always a typo.
    The old behaviour ignored it silently (tl.get(cid, {}) -> {}), so the timeline simply never
    appeared in the app and nothing failed. Fail the build instead, naming every offender."""
    ALLOW_UNMATCHED = set()   # add a slug here only to ship a timeline ahead of its condition record
    unknown = sorted(k for k in timeline
                     if k.startswith('CON:') and k not in condition_ids and k not in ALLOW_UNMATCHED)
    if unknown:
        if report is not None:
            report.setdefault('warnings', []).append(
                'condition_timeline.json: %d key(s) match no condition: %s'
                % (len(unknown), ', '.join(unknown)))
        raise SystemExit('condition_timeline.json references unknown conditions:\n  '
                         + '\n  '.join(unknown))


def enrich(d, timeline_path, report):
    d.execute('INSERT OR IGNORE INTO source VALUES (?,?,?,?,?,?,?,?)',
              (SRC, 'omni-fill', '', 'Omni Path v41 gap-fill (derived rules and added entries; unreviewed)', 'v41', '', '2026-12-07', None))
    w = W(d)
    fac = {}
    for e, k, v in d.execute("SELECT entity_id,kind,value FROM k_entity_facet WHERE entity_id LIKE 'CON:%' "
                             "AND kind IN ('onset','urgency','course','window','clinical')"):
        fac.setdefault(e, {}).setdefault(k, []).append(v)
    tl = json.load(open(timeline_path, encoding='utf-8')) if os.path.exists(timeline_path) else {}
    # v41: fail loudly on a mistyped CON: slug rather than shipping an invisible timeline.
    cond_ids = {r[0] for r in d.execute("SELECT entity_id FROM k_entity WHERE type = 'CON'")}
    assert_timeline_keys_exist(tl, cond_ids, report)
    stats = dict(paths=0, present=0, treat_added=0, doses_copied=0, phase_timing=0, comp_timing=0, curated=0, roles=0)
    paths = d.execute('SELECT path_id,condition_id FROM care_path').fetchall()
    for pid, cid in paths:
        stats['paths'] += 1
        f = fac.get(cid, {})
        ons = ONSET.get((f.get('onset') or [''])[0], ('Onset: variable', None, None, ''))
        urg = URG.get((f.get('urgency') or [''])[0], URG['Treat soon (within days)'])
        crs = (f.get('course') or ['Resolves with treatment'])[0]
        win = (f.get('window') or [''])[0]
        phases = {r[1]: r[0] for r in d.execute("SELECT node_id,title FROM path_node WHERE path_id=? AND kind='phase' AND parent_id IS NULL", (pid,))}

        def phase(prefix, title, sort):
            for t, n in phases.items():
                if t.lower().startswith(prefix):
                    return n
            n = w.add(pid, None, 'phase', title, '', '', sort, attrs={'added': 1})
            phases[title] = n
            return n
        rec = phase('recognise', 'Recognise', 100)
        pre = phase('presentation', 'Presentation', 150)
        dxp = phase('diagnose', 'Diagnose', 300)
        trp = phase('treat', 'Treat', 500)
        cmp_ = phase('complication', 'Complications', 700)
        fol = phase('follow', 'Follow-up & prognosis', 900)
        cur = tl.get(cid, {})
        # presentation: curated steps, else the recorded clinical features
        if cur.get('present'):
            for i, s in enumerate(cur['present']):
                w.add(pid, pre, 'step', s['title'], s['detail'], s['timing'], 150 + i, 'clinical', 'feature', None,
                      s.get('min'), s.get('max'), s.get('unit', ''), {'added': 1, 'timing_src': 'curated', 'group': s.get('group', ''),
                       'confidence': _confidence('curated'), 'source_quality': 'curated'},
                      ('omni-fill', 'curated timeline') if s.get('src') == 'added' else (('src-16a5c57973', 'Clinical features') if s.get('group') else ('omni-fill', 'curated timeline')))
            stats['present'] += len(cur['present'])
            stats['curated'] += 1
        else:
            seen = set()
            for v in (f.get('clinical') or [])[:8]:
                if v.lower() in seen or v.lower().startswith('asymptomatic'):
                    continue
                seen.add(v.lower())
                w.add(pid, pre, 'step', v, '{{Recorded clinical feature of this condition.}}', ons[0], 150 + len(seen),
                      'clinical', 'feature', None, ons[1], ons[2], ons[3],
                      {'added': 1, 'timing_src': 'derived',
                       'confidence': _confidence('derived'), 'source_quality': _quality('derived')})
                stats['present'] += 1
        # phase timing (specific, never the generic database window)
        def ph(n, label, a=None, b=None, u=''):
            w.timing(n, label, a, b, u, 'derived')
            stats['phase_timing'] += 1
        ph(rec, 'Day 0 → ' + ons[0].replace('Onset: ', '').lower() if ons[1] is not None else 'Before and at onset')
        ph(pre, ons[0], ons[1], ons[2], ons[3])
        ph(dxp, 'Confirm ' + urg[0], urg[1], urg[2], urg[3])
        ph(trp, ('Start ' + win[0].lower() + win[1:]) if win else 'Start ' + urg[0], urg[1], urg[2], urg[3])
        ph(fol, FOLLOW.get(crs, 'Review as the course dictates'))
        # treatments: roles, switch text, missing TREATS edges, doses
        have = {r[0]: r[1] for r in d.execute("SELECT ref_entity_id,node_id FROM path_node WHERE path_id=? AND ref_entity_id IS NOT NULL AND domain='treatment'", (pid,))}
        edges = d.execute("SELECT src,how,COALESCE(note,'') FROM k_edge WHERE rel='TREATS' AND dst=?", (cid,)).fetchall()
        first = None
        for src, how, note in edges:
            nn = note.lower()
            role = 'first-line' if 'first' in nn else ('alternative' if ('alternativ' in nn or 'second' in nn or 'allerg' in nn) else 'option')
            if src in have:
                d.execute('INSERT OR REPLACE INTO path_node_attr VALUES (?,?,?)', (have[src], 'role', role))
                stats['roles'] += 1
                if role == 'first-line' and first is None:
                    first = have[src]
                continue
            if how == 'mention' and src.startswith('CLS:'):
                continue
            nm = names_cache(d, src)
            rows = d.execute('SELECT population,route,dose_text,frequency_text,duration_text FROM path_node_dose WHERE agent_ref=? ORDER BY dose_id LIMIT 30', (src,)).fetchall()
            grounded = len(rows) > 0
            nid = w.add(pid, trp, 'step', nm, '{{Listed in the database as used for this condition.}} ' + note, 'If first line fails: ' + urg[4].lower(), 520,
                        'treatment', 'option', src, urg[1], urg[2], urg[3],
                        {'added': 1, 'timing_src': 'derived', 'role': role,
                         'confidence': _confidence('derived', grounded, role),
                         'source_quality': _quality('derived', grounded)})
            have[src] = nid
            stats['treat_added'] += 1
            seen, k = set(), 0
            for r in rows:
                if tuple(r) in seen or k >= 6:
                    continue
                seen.add(tuple(r))
                w.dose(nid, src, r[0], r[1], r[2], r[3], r[4], k, 'copied from drug entry')
                k += 1
                stats['doses_copied'] += 1
        # step-level timing for treatments without one, and switch text
        for nid, title, role in d.execute("SELECT n.node_id,n.title,COALESCE(a.value,'option') FROM path_node n LEFT JOIN path_node_attr a ON a.node_id=n.node_id AND a.key='role' "
                                          "WHERE n.path_id=? AND n.domain='treatment' AND n.kind='step' AND n.ref_entity_id IS NOT NULL", (pid,)).fetchall():
            if role != 'first-line':
                d.execute('INSERT OR IGNORE INTO path_node_attr VALUES (?,?,?)', (nid, 'switch',
                          '{{Use when the first-line drug is contraindicated, not tolerated or fails. Check age, pregnancy, renal and hepatic function and allergy first.}}'))
            if not d.execute('SELECT 1 FROM path_node WHERE node_id=? AND timing_label<>\'\'', (nid,)).fetchone():
                lab = ('Start ' + urg[0]) if role == 'first-line' else ('If first line fails: ' + urg[4].lower())
                w.timing(nid, lab, urg[1], urg[2], urg[3], 'derived')
        # curated treatment steps (new nodes)
        for i, s in enumerate(cur.get('treat', [])):
            nid = w.add(pid, trp, 'step', s['title'], s['detail'], s['timing'], 540 + i, 'treatment', s['category'], None,
                        s.get('min'), s.get('max'), s.get('unit', ''), {'added': 1, 'timing_src': 'curated', 'role': s.get('role', 'option'),
                         'confidence': _confidence('curated'), 'source_quality': 'curated', **({'switch': s['switch']} if s.get('switch') else {})})
            for k, dz in enumerate(s.get('doses', [])):
                w.dose(nid, None, dz['pop'], dz['route'], dz['dose'], dz['freq'], dz['dur'], k)
                stats['doses_copied'] += 1
        # complications: specific timing + cause + best treatment
        for nid, title, detail, lab in d.execute("SELECT node_id,title,detail,timing_label FROM path_node WHERE path_id=? AND parent_id=? AND kind='step'", (pid, cmp_)).fetchall():
            if (lab or '').strip() in ('', 'Course of illness', 'Late', 'Subacute (weeks)') or 'unless a later' in (lab or ''):
                txt = title + ' ' + (detail or '')
                if HOURS.search(txt): t = ('Hours to days', 0, 3, 'day')
                elif YEARS.search(txt): t = ('Months to years after onset', 6, 60, 'month')
                elif WEEKS.search(txt): t = ('Weeks to months', 2, 12, 'week')
                elif crs in ('Progressive', 'Chronic, long-term management'): t = ('Months to years', 6, 60, 'month')
                elif crs == 'Relapsing or recurrent': t = ('Weeks to months, with each relapse', 2, 12, 'week')
                else: t = ('Days to weeks', 3, 21, 'day')
                w.timing(nid, *t, 'derived')
                stats['comp_timing'] += 1
        for i, s in enumerate(cur.get('complications', [])):
            old = d.execute("SELECT node_id FROM path_node WHERE path_id=? AND parent_id=? AND lower(title) LIKE ?", (pid, cmp_, '%' + s['title'].split(' →')[0].lower() + '%')).fetchone()
            if old:   # enrich the existing database complication instead of duplicating it
                on = old[0]
                d.execute('UPDATE path_node SET title=?,detail=? WHERE node_id=?', (s['title'], s['detail'], on))
                w.timing(on, s['timing'], s.get('min'), s.get('max'), s.get('unit', ''), 'curated')
                w.add(pid, on, 'step', 'Caused by', s['cause'], s['timing'], 1, 'complication', 'cause', None, attrs={'added': 1})
                ch = d.execute('SELECT node_id,detail FROM path_node WHERE parent_id=? ORDER BY node_id LIMIT 1', (on,)).fetchone()
                if ch:
                    d.execute("UPDATE path_node SET title='Best treated by', detail=? WHERE node_id=?", ((ch[1] + ' ' if ch[1] else '') + s['treat'], ch[0]))
                else:
                    w.add(pid, on, 'step', 'Best treated by', s['treat'], s['timing'], 2, 'complication', 'treatment', None, attrs={'added': 1})
                continue
            cn = w.add(pid, cmp_, 'step', s['title'], s['detail'], s['timing'], 700 + i, 'complication', 'complication', None,
                       s.get('min'), s.get('max'), s.get('unit', ''), {'added': 1, 'timing_src': 'curated',
                        'confidence': _confidence('curated'), 'source_quality': 'curated'})
            w.add(pid, cn, 'step', 'Caused by', s['cause'], s['timing'], 1, 'complication', 'cause', None, attrs={'added': 1})
            w.add(pid, cn, 'step', 'Best treated by', s['treat'], s['timing'], 2, 'complication', 'treatment', None, attrs={'added': 1})
        ph(cmp_, 'Ordered by onset: days to years')
    report['enrich'] = dict(stats, new_nodes=w.new)
    return stats


_names = {}
def names_cache(d, eid):
    if eid not in _names:
        r = d.execute('SELECT canonical_name FROM k_entity WHERE entity_id=?', (eid,)).fetchone()
        _names[eid] = r[0] if r else eid
    return _names[eid]

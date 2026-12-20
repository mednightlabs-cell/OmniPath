#!/usr/bin/env python3
"""In-memory care-path derivation for every condition (schema v6 content + v7 attrs).

This module is PART OF THE BUILD PIPELINE: tools/build_knowledge.py calls derive_all() after the
auto-linker has run and the resulting trees are written straight into knowledge.db (path_step +
child tables). There are no intermediate files — data-src/ keeps only real source content, and a
condition's care path is always recomputed from the entities it ships with, so it can never go
stale the way exported snapshots would.

For each CON entity the bundled sections are converted into a time-ordered tree of phases and
steps covering

  1. Recognise   — aetiology (causative organisms as entity chips) + pathogenesis
  2. Diagnose    — investigation steps, gold standard first, with expected findings
  3. Treat       — category buckets (antibiotic, corticosteroid, ...) with one child step per
                   resolved drug and structured dose rows (population / dose / frequency /
                   max / duration / source) pulled from the drug entities' dosing data
  4. Complications — mined outcome clauses, ordered by onset (structured onset_min/max +
                   time_unit), each with its management sentence as a child step
  5. Follow-up   — prognosis (+ high-yield notes as kind='note')

Fidelity rule: nothing is invented. Every step carries provenance with the verbatim source quote;
every dose row carries its BNF/BNFC source tag. Titles and groupings are derived labels backed by
those quotes; anything the engine cannot ground stays in the step detail text. Derived rows have
no independent clinical sign-off, so build_knowledge compiles them all as review_status = 0
(drafts) regardless of provenance; the app shows them with a draft badge until reviewed.

v7 extension: diagnosis steps may carry generic attributes in step['attrs'] (key/value pairs, e.g.
an accuracy figure quoted from the source sentence). Any future information fits the same way —
the path_attr table takes new keys with no schema change.

Usage: imported by build_knowledge.py; can also be smoke-tested directly:
    python3 tools/carepath.py [data-src-dir]   (runs the pipeline and prints a coverage summary)
"""
import os, re, sys, collections

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from kb_common import norm, slug   # noqa: E402  (matching normalisation shared by the pipeline)

ENGINE_VERSION = 'carepath-2.0 (in-pipeline; facts quote the bundled sources)'

# Injected by derive_all(); the pipeline's entity graph (kb_common.norm is used throughout).
ENT = {}
REPORT = None

# ───────────────────────── text helpers ─────────────────────────
MARK = re.compile(r'\u27e6([A-Za-z]+:[^\u27e7|]+)\|([^\u27e7]*)\u27e7')
ABBR = {'e.g', 'i.e', 'etc', 'vs', 'approx', 'no', 'dr', 'st', 'al', 'ref', 'mr', 'mrs', 'fig'}

FILLER_RE = re.compile(
    r'(?:Recorded clinical feature(?: of this condition)?\s*[:.]?|'
    r'Listed in the database(?: as used(?: for this condition)?)?\s*[:.;]?|'
    r'Listed as used(?: for this condition)?(?:; structured dosing rows are not available in the bundled drug data \(gap\))?\s*[:.;]?|'
    r'Recorded for this condition\s*[:.]?|'
    r'\bnot established\b\s*[:.;]?)', re.I)

def clean_clinical_text(t):
    """Visible clinical text only: review markers/filler are provenance metadata, never sentences."""
    out = MARK.sub(lambda m: m.group(2) or m.group(1), t or '')
    out = out.replace('{{', '').replace('}}', '')
    out = FILLER_RE.sub('', out)
    out = re.sub(r'\bderived from mentions\b', '', out, flags=re.I)
    return re.sub(r'\s+', ' ', out).strip(' \t\r\n·;')

def plain(t):
    """Inline link markers and review markers -> concise visible clinical text."""
    return clean_clinical_text(t)

def short_clinical_text(t, cap=280):
    out = clean_clinical_text(t)
    if len(out) <= cap: return out
    cut = out[:cap]
    # Prefer a sentence boundary, then a word boundary; never paste long prose into a card.
    ends = [m.end() for m in re.finditer(r'[.!?](?:\s|$)', cut)]
    if ends and ends[-1] >= cap * 0.55: return cut[:ends[-1]].strip()
    return cut.rsplit(' ', 1)[0].rstrip(' ,;:') + '…'

def refs(t):
    out = []
    for m in MARK.finditer(t or ''):
        if m.group(1) not in out: out.append(m.group(1))
    return out

def protect(t):
    """Replace inline markers with placeholder tokens so splitting never cuts inside them."""
    stash = []
    def keep(m):
        stash.append(m.group(0)); return '\u0001%d\u0001' % (len(stash) - 1)
    return MARK.sub(keep, t or ''), stash

def restore(t, stash):
    return re.sub(r'\u0001(\d+)\u0001', lambda m: stash[int(m.group(1))], t)

def split_sentences(line, stash=None):
    """Split one paragraph line into sentences without cutting abbreviations / initials.
    `stash` is the protect() placeholder table: the <20-char merge rule measures
    the VISIBLE text (markers restored and stripped), not the protected form —
    a sentence heavy with inline links measures short when protected and would
    otherwise glue itself to the next sentence (v60 Phase 1: a 'hormone
    replacement therapy' link shrank a 42-char sentence to 19)."""
    def vis(s):
        return plain(restore(s, stash)) if stash is not None else s
    out, buf = [], ''
    for part in re.split(r'(?<=[.!?])\s+', line.strip()):
        buf = (buf + ' ' + part).strip() if buf else part
        if not re.search(r'[.!?]$', buf): continue
        tok = (re.findall(r'[\w.]+\.$', buf) or [''])[0]     # token right before the final full stop
        core = tok[:-1].lower() if tok else ''
        if tok and (core in ABBR or re.fullmatch(r'[A-Za-z]', tok)): continue   # 'e.g.', 'St.', 'J. Smith'
        if len(vis(buf).strip()) < 20: continue              # fragment too short — merge forward
        out.append(buf.strip()); buf = ''
    tail = buf.strip()
    if tail:
        if out and len(vis(tail).strip()) < 20: out[-1] += ' ' + tail
        else: out.append(tail)
    return out

def segments(body):
    """Split a section body into segments: bullets (with indented sub-lines) and sentences.
    Markers survive intact in `raw`; `text` carries the visible plain form."""
    prot, stash = protect(body or '')
    segs = []
    for raw_line in prot.split('\n'):
        ln = raw_line.rstrip()
        if not ln.strip(): continue
        indented = ln[:1] in (' ', '\t')
        if ln.strip().startswith('\u2022'):
            content = ln.strip()[1:].strip()
            if indented and segs:
                segs[-1]['sub'].append({'text': plain(restore(content, stash)), 'raw': restore(content, stash)})
            else:
                segs.append({'text': plain(restore(content, stash)), 'sub': [], 'bullet': True,
                             'raw': restore(content, stash)})
        elif indented and segs and segs[-1]['bullet']:
            segs[-1]['sub'].append({'text': plain(restore(ln.strip(), stash)), 'raw': restore(ln.strip(), stash)})
        else:
            for s in split_sentences(ln.strip(), stash):
                segs.append({'text': plain(restore(s, stash)), 'sub': [], 'bullet': False,
                             'raw': restore(s, stash)})
    return segs

def trim_item(x):
    """Trim a mined list item to the complication noun phrase: drop leading conjunctions / verbs and
    everything after the next finite verb / subordinator ('... and septic shock must be managed')."""
    x = re.sub(r'^(?:and|or|then|include[ds]?|are|is|was|were|of|like|such as)\s+', '', x.strip(), flags=re.I).strip(' ,;:.')
    x = re.split(r'\s+(?:must|should|will|can|may|are|is|was|were|occurs?|require[ds]?|needs?|which|that|unless|if|when|carrying|with)\b',
                 x, maxsplit=1, flags=re.I)[0]
    return x.strip(' ,;:.')

# Mined "complications" that are really editorial phrases, not outcome entities.
JUNK_ITEM = re.compile(r'\b(common|uncommon|rare|rarely|frequent|survivor|survivors|patient|patients|majority|'
                       r'several|variable|often|usually|prognosis|treatment|management|others?)\b', re.I)

def classify_drug(did, fallback):
    """Category of a single drug/class entity from its own name and class metadata."""
    d = ENT.get(did) or {}
    raw = d.get('drug_raw') or {}
    hint = ' '.join([d.get('name', ''), raw.get('class') or '', raw.get('subclass') or '', d.get('subtitle') or ''])
    for c, rx in CLASS_HINTS:
        if re.search(rx, hint, re.I): return c
    if did.startswith('DRG:'):
        for c, rx in CATEGORIES:
            if re.search(rx, d.get('name', ''), re.I): return c
    return fallback

def clause_after(text, cue_regex):
    """The outcome/object clause following a cue, cut at clause boundaries; '' when absent."""
    m = cue_regex.search(text) if hasattr(cue_regex, 'search') else re.search(cue_regex, text, re.I)
    if not m: return ''
    rest = text[m.end():].strip()
    rest = re.split(r',?\s+(?:unless|if|when|and (?:then )?(?:may|can|should|must)\b|which|that\b)', rest, maxsplit=1, flags=re.I)[0]
    rest = rest.strip(' ,;:.')
    return rest

def short_title(t, cap=70):
    t = t.strip()
    if len(t) <= cap: return t
    cut = t[:cap]
    sp = cut.rfind(' ')
    return (cut[:sp] if sp > cap * 0.5 else cut).rstrip(' ,;:.-') + '\u2026'

def titlecase(t):
    return t[:1].upper() + t[1:] if t else t

# ───────────────────────── classification tables ─────────────────────────
GOLD_RE = re.compile(r'gold\s*standard|confirm|definitive|diagnosis is (?:made|confirmed|established|based)|'
                     r'diagnostic (?:test|method|procedure|feature|of choice)|histopatholog|biopsy|autopsy|'
                     r'\bPCR\b|polymerase chain', re.I)
GOLD_TITLE_CUE = r'(?:confirmed|made|established|diagnosed|demonstrated|detected|identified|achieved|is)\s+(?:by|via|with|on|using|through)\s+'
EMERG_RE = re.compile(r'meningitis|sepsis|septicaemia|septicemia|shock|peritonitis|torsion|ectopic|anaphyla|'
                      r'thrombosis|infarction|haemorrhage|hemorrhage|status epilepticus|strangulated|perforation|'
                      r'airway|emergency|acute abdomen|dka|diabetic ketoacidosis|addisonian|tetanus|rabies|'
                      r'malaria|overdose|poisoning|embolism|tamponade', re.I)

# Treatment categories: checked in order, first hit wins. Adding a category needs no schema change.
CATEGORIES = [
    ('surgical',        r'surgery|surgical|resection|excision|debridement|drainage|amputation|transplant|endoscop|catheter|stent|operat|incision|lobectomy|cholecystectomy|appendicectomy|appendectomy|hysterectomy|bypass graft|anastomosis|curettage|cerclage|craniotomy|thoracentesis|paracentesis|bronchoscopy|dilatation|enucleation|laser'),
    ('antibiotic',      r'antibiotic|antibacterial|penicillin|cephalosporin|macrolide|quinolone|fluoroquinolone|metronidazole|vancomycin|aminoglycoside|carbapenem|tetracycline|doxycycline|azithromycin|amoxicillin|co-amoxiclav|clindamycin|gentamicin|meropenem|ceftriaxone|cefotaxime|cefixime|linezolid|nitrofurantoin|trimethoprim|fusidic|mupirocin|rifampicin|isoniazid|pyrazinamide|ethambutol|clarithromycin|erythromycin|cotrimoxazole|co-trimoxazole|aminopenicillin|anti-?tuberculous|antileprosy|dapsone|benzylpenicillin|flucloxacillin|piperacillin|ticarcillin|ceftazidime|cefuroxime|levofloxacin|ciprofloxacin|ofloxacin|aztreonam|fidaxomicin|fosfomycin'),
    ('antiviral',       r'antiviral|acyclovir|aciclovir|ganciclovir|valganciclovir|oseltamivir|zanamivir|antiretroviral|zidovudine|tenofovir|lamivudine|efavirenz|ribavirin|interferon|sofosbuvir|ledipasvir|remdesivir|famciclovir|penciclovir|nucleoside analogue'),
    ('antifungal',      r'antifungal|amphotericin|fluconazole|itraconazole|voriconazole|posaconazole|isavuconazole|echinocandin|caspofungin|micafungin|anidulafungin|terbinafine|griseofulvin|nystatin|ketoconazole|clotrimazole|miconazole'),
    ('antiparasitic',   r'antiparasitic|antimalarial|artemisinin|artemether|artesunate|quinine|mefloquine|lumefantrine|chloroquine|primaquine|praziquantel|albendazole|mebendazole|ivermectin|pyrantel|pentamidine|suramin|antiprotozoal|anthelmintic'),
    ('corticosteroid',  r'steroid|corticosteroid|prednisol|dexamethasone|hydrocortisone|betamethasone|beclometasone|budesonide|fluticasone|methylprednisolone|deflazacort'),
    ('anticonvulsant',  r'anticonvulsant|antiepileptic|phenytoin|carbamazepine|valproate|levetiracetam|phenobarbital|lamotrigine|topiramate|gabapentin|pregabalin|lorazepam|diazepam|midazolam|clonazepam|ethosuximide|brivaracetam'),
    ('immunosuppressant', r'immunosuppress|methotrexate|azathioprine|cyclophosphamide|mycophenolate|ciclosporin|cyclosporin|tacrolimus|biologic|rituximab|infliximab|adalimumab|etanercept|ustekinumab|vedolizumab|tocilizumab|leflunomide|hydroxychloroquine'),
    ('immunoglobulin',  r'immunoglobulin|\bIVIG\b|hyperimmune|anti-?d immunoglobulin'),
    ('anticoagulant',   r'anticoagulant|heparin|warfarin|rivaroxaban|apixaban|dabigatran|edoxaban|thrombolys|alteplase|streptokinase|tissue plasminogen|fibrinolytic|fondaparinux|danaparoid'),
    ('antiplatelet',    r'antiplatelet|aspirin|clopidogrel|prasugrel|ticagrelor|dipyridamole|glycoprotein ii'),
    ('cardiovascular',  r'antihypertensive|ace inhibitor|\bACEI\b|\bARB\b|angiotensin|beta[ -]?blocker|calcium channel|diuretic|furosemide|frusemide|thiazide|spironolactone|statin|simvastatin|atorvastatin|rosuvastatin|antiarrhythmic|amiodarone|digoxin|nitrate|glyceryl trinitrate|isosorbide|ivabradine|ranolazine|dobutamine|dopamine|noradrenaline|adrenaline|vasopressor|inotrope|sildenafil|bosentan|epoprostenol'),
    ('bronchodilator',  r'bronchodilator|salbutamol|albuterol|ipratropium|tiotropium|beta2? agonist|theophylline|aminophylline'),
    ('analgesic',       r'analgesi|paracetamol|acetaminophen|nsaid|ibuprofen|diclofenac|naproxen|indometacin|ketorolac|celecoxib|opioid|morphine|codeine|tramadol|fentanyl|oxycodone|hydromorphone|pethidine|methadone|topical (?:lidocaine|lignocaine)'),
    ('transfusion',     r'transfusion|blood product|packed (?:red )?cells|platelet concentrate|fresh frozen plasma|\bFFP\b|cryoprecipitate|exchange transfusion|phototherapy'),
    ('haematinic',      r'\biron\b|ferrous|ferric|folic acid|folate|vitamin b12|hydroxocobalamin|erythropoietin|desferrioxamine|deferiprone|deferasirox|haematinic'),
    ('vitamin',         r'\bvitamin|retinol|thiamine|nicotinamide|pyridoxine|cholecalciferol|ergocalciferol|calcium supplement|vitamin d|multivitamin'),
    ('hormone',         r'hormone replacement|thyroxine|levothyroxine|carbimazole|propylthiouracil|insulin|metformin|sulfonylurea|gliclazide|gliptin|sglt2|glp-?1|hormone therapy|testosterone|oestrogen|progesterone|combined oral contraceptive|progestogen|octreotide|desmopressin|cabergoline|bromocriptine|somatostatin analogue'),
    ('fluid',           r'\bfluid|saline|rehydration|\bORS\b|crystalloid|colloid|dextrose|electrolyte (?:replacement|balance)|potassium (?:replacement|chloride (?:supplement|infusion))|iv fluids|intravenous fluids|fluid resuscitation|nasogastric rehydration'),
    ('nutrition',       r'nutrition|diet(?:ary)? (?:support|counselling|advice| modification)|enteral|parenteral|supplementary feeding|calorie|protein supplement|breastfeeding support|feeding support|exclusive breastfeeding|zinc supplement|nutritional'),
    ('vaccine',         r'vaccin|immunis|immuniz|post-?exposure prophyla|chemoprophyla'),
    ('supportive',      r'\brest\b|elevation\b|splint|physiotherapy|smoking cessation|rehabilitation|lifestyle|emollient|supportive|avoid(?:ing)? (?:the )?(?:trigger|allergen|exposure)|positioning|warm compress|salt water|good hygiene|hydration\b|psycholog|counselling|counseling|education\b|compression (?:stocking|bandage)|brace|crutch|walking aid|occupational therapy|speech therapy|hearing aid|contact lens|warm bath|sitz bath|\bdiet\b'),
]
CLASS_HINTS = [
    ('antibiotic',     r'antibacterial|penicillin|beta-?lactam|cephalosporin|macrolide|tetracycline|quinolone|aminoglycoside|carbapenem|nitroimidazole|glycopeptide|oxazolidinone|sulfonamide|antitubercular|antileprotic|lincosamide|streptogramin'),
    ('antiviral',      r'antiviral|antiretroviral|nucleoside analogue|neuraminidase inhibitor'),
    ('antifungal',     r'antifungal|polyene|azole antifungal|echinocandin'),
    ('antiparasitic',  r'antimalarial|antiprotozoal|anthelmintic|antiparasitic'),
    ('corticosteroid', r'corticosteroid|glucocorticoid|steroid'),
    ('anticonvulsant', r'anticonvulsant|antiepileptic|hypnotic|benzodiazepine'),
    ('immunosuppressant', r'immunosuppressant|antirheumatic|\bDMARD\b|biologic|monoclonal antibody|tnf inhibitor|interleukin'),
    ('anticoagulant',  r'anticoagulant|thrombolytic|fibrinolytic|heparin'),
    ('antiplatelet',   r'antiplatelet'),
    ('cardiovascular', r'antihypertensive|antianginal|antiarrhythmic|cardiac glycoside|diuretic|statin|lipid-?lowering|vasodilator|inotrope|vasopressor|beta blocker|calcium channel blocker|ace inhibitor|angiotensin'),
    ('bronchodilator', r'bronchodilator|beta2? agonist|antimuscarinic|xanthine'),
    ('analgesic',      r'analgesic|nsaid|opioid|antipyretic'),
    ('haematinic',     r'\biron\b|haematinic|erythropoietin|chelating'),
    ('vitamin',        r'vitamin|mineral supplement'),
    ('hormone',        r'antidiabetic|thyroid|contraceptive|sex hormone|pituitary|insulin|hypothalamic'),
    ('immunoglobulin', r'immunoglobulin'),
    ('vaccine',        r'vaccine'),
]
SEV_LIFE = re.compile(r'shock|death|fatal|mortality|rupture|perforation|tamponade|arrest|respiratory failure|'
                      r'renal failure|liver failure|heart failure|coma|necrosis|gangrene|paralysis|'
                      r'status epilepticus|haemorrhage|hemorrhage|tetany|airway obstruction|stroke|infarction|'
                      r'ischaemia|ischemia|anaphyla|eclampsia|brain damage', re.I)
SEV_SEVERE = re.compile(r'failure|sepsis|abscess|empyema|hydrocephalus|stricture|stenosis|blindness|deaf|'
                        r'hearing loss|infertility|fibrosis|cirrhosis|encephalopathy|thrombosis|embolism|'
                        r'obstruction|paresis|deficit|impairment|retinopathy|nephropathy|neuropathy|'
                        r'osteomyelitis|septic arthritis|peritonitis|ulcer|carcinoma|metasta|'
                        r'transformation|progression to|retarded growth|mental retardation', re.I)
COMP_CUE = re.compile(r'\b(complications?|complicated by|sequelae|can lead to|may lead to|leads to|leading to|'
                      r'result(?:s|ing)? in|risk of|predispos\w* to|progress(?:es|ing)? to|may cause|can cause)\b', re.I)
TIMED_RANGE = re.compile(r'(\d+(?:\.\d+)?)\s*(?:[-\u2013to]{1,3}\s*(\d+(?:\.\d+)?))?\s*(hour|day|week|month|year)', re.I)
UNIT_HOURS = {'hour': 1.0, 'day': 24.0, 'week': 168.0, 'month': 720.0, 'year': 8760.0}

# v7 path_attr demonstration: an explicit accuracy/performance figure quoted from a diagnosis
# sentence becomes a generic attribute (path_attr key 'accuracy') instead of a new column.
ACCURACY_RE = re.compile(r'(sensitivity|specificity|accuracy|positive predictive value|negative predictive value)'
                         r'\s*(?:of|is|are|:)?\s*(\d{1,3}(?:\.\d+)?)\s*%', re.I)

def classify_segment(text, drug_ids):
    """Treatment category for a segment; falls back to the resolved drugs' classes, then 'general'."""
    for cat, rx in CATEGORIES:
        if re.search(rx, text, re.I): return cat
    for did in drug_ids:
        d = ENT.get(did) or {}
        raw = d.get('drug_raw') or {}
        hint = ' '.join([raw.get('class') or '', raw.get('subclass') or '', d.get('subtitle') or ''])
        for cat, rx in CLASS_HINTS:
            if re.search(rx, hint, re.I): return cat
        if did.startswith('DRG:'):
            for cat, rx in CATEGORIES:
                if re.search(rx, d.get('name', ''), re.I): return cat
    return 'general'

CAT_LABEL = {
    'surgical': 'Surgery & procedures', 'antibiotic': 'Antibiotics', 'antiviral': 'Antivirals',
    'antifungal': 'Antifungals', 'antiparasitic': 'Antiparasitics', 'corticosteroid': 'Corticosteroids',
    'anticonvulsant': 'Anticonvulsants', 'immunosuppressant': 'Immunosuppressants',
    'immunoglobulin': 'Immunoglobulins', 'anticoagulant': 'Anticoagulants & thrombolysis',
    'antiplatelet': 'Antiplatelets', 'cardiovascular': 'Cardiovascular drugs', 'bronchodilator': 'Bronchodilators',
    'analgesic': 'Analgesia', 'transfusion': 'Blood products & phototherapy', 'haematinic': 'Iron & haematinics',
    'vitamin': 'Vitamins & minerals', 'hormone': 'Hormonal therapy', 'fluid': 'Fluids & electrolytes',
    'nutrition': 'Nutrition', 'vaccine': 'Vaccination & prophylaxis', 'supportive': 'Supportive care',
    'general': 'General measures',
}

def therapy_line(text):
    if re.search(r'first[- ]line|first[- ]choice|initial (?:therapy|treatment|choice)', text, re.I): return 'first'
    if re.search(r'second[- ]line|refractory|resistant to|failed (?:first|initial)', text, re.I): return 'second'
    if re.search(r'supportive|adjunct|adjunctive', text, re.I): return 'supportive'
    return ''

POP_RX = [(re.compile(r'neonat|preterm|premature|newborn', re.I), 'neonate'),
          (re.compile(r'child|infant|paediatric|pediatric|adolescent|\d+\s*(?:month|year)s?\s*[-to]+\s*\d+', re.I), 'child'),
          (re.compile(r'pregnan|breastfeed|lactat', re.I), 'pregnancy'),
          (re.compile(r'adult|elderly', re.I), 'adult')]

def pop_of(text):
    for rx, pop in POP_RX:
        if rx.search(text): return pop
    return 'any'

NUM_RANGE = re.compile(r'^(\d+(?:\.\d+)?)\s*[-\u2013]\s*(\d+(?:\.\d+)?)\s*([a-z\u00b5%]+(?:/[a-z0-9\u00b2]+)*)$', re.I)
NUM_SINGLE = re.compile(r'^(\d+(?:\.\d+)?)\s*([a-z\u00b5%]+(?:/[a-z0-9\u00b2]+)*)$', re.I)
FREQ_RX = re.compile(r'every|daily|twice|three times|four times|hourly|weekly|monthly|per day|per week|once |twice ', re.I)
DUR_RX = re.compile(r'^(for\s|up to\s|until\s|then\s|followed by\s|\d+\s*(?:day|week|month|hour)s?\b)|(?:(?:day|week|month)s?\s+\d+)', re.I)
MAXPART = re.compile(r'^max(?:imum)?\s*:?\s*(\d+(?:\.\d+)?)\s*([a-z\u00b5%]+)', re.I)
MAX_DAILY_RX = re.compile(r'^(\d+(?:\.\d+)?)([a-z\u00b5%]+)\s*(?:daily|per day|in 24 hours|/ ?day|in divided doses)', re.I)

def infer_route(formulation, route, parts):
    if route and route.strip(): return route.strip()
    text = ' '.join([formulation or ''] + list(parts or [])).lower()
    rules = [
        (r'intravenous|\biv\b|infusion|injection for infusion', 'Intravenous'),
        (r'intramuscular|\bim\b', 'Intramuscular'),
        (r'subcutaneous|\bsc\b', 'Subcutaneous'),
        (r'inhal|nebulis|nebuliz', 'Inhaled'),
        (r'eye drop|ophthalmic|ocular', 'Ophthalmic'),
        (r'ear drop|otic', 'Otic'),
        (r'nasal|intranasal', 'Intranasal'),
        (r'vaginal|pessary', 'Vaginal'),
        (r'rectal|suppositor|enema', 'Rectal'),
        (r'cream|ointment|gel|lotion|topical|cutaneous|shampoo|patch', 'Topical'),
        (r'tablet|capsule|oral|solution|suspension|syrup|granules|powder|lozenge|chewable|dispersible', 'Oral'),
        (r'injection', 'Injection'),
    ]
    for rx, label in rules:
        if re.search(rx, text): return label
    return 'Oral'

def _extract_duration(parts, freq):
    joined = ' · '.join(parts)
    m = re.search(r'\b(?:for|up to|until|then|followed by)\s+[^·;]+', joined, re.I)
    if m: return m.group(0).strip()
    m = re.search(r'\b\d+(?:\s*[-–]\s*\d+)?\s*(?:day|week|month|year)s?\b', joined, re.I)
    # A bare course length is duration only when it is not merely a dosing interval.
    if m and not re.search(r'every\s*$', joined[:m.start()], re.I): return 'for ' + m.group(0)
    return ''

def dose_rows_for(did, cap=6):
    """Structured dose rows of a drug entity, path_step_dose shape (schema v6)."""
    d = ENT.get(did)
    if not d or did.split(':')[0] != 'DRG': return []
    raw = d.get('drug_raw') or {}
    rows = []
    for r in raw.get('dosing') or []:
        parts = [p.strip() for p in (r.get('parts') or []) if p and p.strip()]
        if not parts: continue
        dose_text = ' \u00b7 '.join(parts)
        pop = pop_of(r.get('population') or '')
        dose_min = dose_max = None; dose_unit = ''
        freq = dur = ''; mx = None; mxu = ''
        for p in parts:
            pm = MAXPART.match(p)
            if pm: mx, mxu = float(pm.group(1)), pm.group(2); continue
            mdm = MAX_DAILY_RX.match(p)
            if mdm and mx is None: mx, mxu = float(mdm.group(1)), mdm.group(2); continue
            if FREQ_RX.search(p) and not freq: freq = p
            elif DUR_RX.search(p) and not dur: dur = p
            else:
                nm = NUM_RANGE.match(p)
                if nm and dose_min is None:
                    dose_min, dose_max, dose_unit = float(nm.group(1)), float(nm.group(2)), nm.group(3)
                else:
                    ns = NUM_SINGLE.match(p)
                    if ns and dose_min is None:
                        dose_min = dose_max = float(ns.group(1)); dose_unit = ns.group(2)
        if dose_min is None:
            # range embedded in a longer part ('0.5-10mg daily depending on condition')
            for p in parts:
                nm = re.search(r'(\d+(?:\.\d+)?)\s*[-\u2013]\s*(\d+(?:\.\d+)?)\s*([a-z\u00b5%]+(?:/[a-z0-9\u00b2]+)*)', p)
                if nm:
                    dose_min, dose_max, dose_unit = float(nm.group(1)), float(nm.group(2)), nm.group(3); break
                ns = re.match(r'(\d+(?:\.\d+)?)\s*([a-z\u00b5%]+(?:/[a-z0-9\u00b2]+)*)\b', p)
                if ns:
                    dose_min = dose_max = float(ns.group(1)); dose_unit = ns.group(2); break
        frequency = (r.get('frequency') or '').strip() or freq or next((p for p in parts if FREQ_RX.search(p)), '') or 'as directed in dose'
        duration = (r.get('duration') or '').strip() or dur or _extract_duration(parts, freq) or 'review response; shortest effective course'
        maximum = (r.get('maximum') or '').strip()
        if maximum and maximum.lower() not in dose_text.lower() and maximum.lower() not in duration.lower():
            duration = duration.rstrip(' .') + f'; maximum: {maximum}'
        rows.append({'agent_ref': did, 'population': pop, 'route': infer_route(r.get('formulation'), r.get('route'), parts),
                     'dose_text': dose_text, 'dose_min': dose_min, 'dose_max': dose_max, 'dose_unit': dose_unit,
                     'frequency_text': frequency, 'duration_text': duration,
                     'max_single': None, 'max_daily': mx, 'max_unit': mxu,
                     'source_tag': (r.get('source') or 'v49 needs-review reference').strip()})
        if len(rows) >= cap: break
    return rows

# ───────────────────────── phase builders ─────────────────────────
def prov(source, locator, quote, cap=600):
    q = re.sub(r'\s+', ' ', plain(quote) or '').strip()
    return {'source': source, 'locator': locator, 'quote': q[:cap]}

def ent_age(ent):
    """'adult' / 'paediatric' / 'mixed' for one entity, from its kind='age'
    facets when derived, else from its perspective prefixes. Post-split every
    CON entity is single-age; the care-path derivation keys off entity age,
    not the perspective prefix (spec §2.4, O9)."""
    ages = {v for k, v in ent.get('facets', []) if k == 'age'}
    if ages == {'Paediatric'}: return 'paediatric'
    if ages == {'Adult'}: return 'adult'
    persps = ent.get('persp', {})
    has_p = any(p.startswith('paeds') for p in persps)
    has_a = any(p.startswith('adult') for p in persps)
    if has_p and not has_a: return 'paediatric'
    if has_a and not has_p: return 'adult'
    return 'mixed'


def seg_prov(ent, persp, heading, seg):
    src = 'paediatrics notes' if ent_age(ent) == 'paediatric' else 'pathology notes'
    return prov(src, f"{ent['id']} [{persp}] {heading}", seg['raw'])

def v60_block_for(ent, heading, text):
    """The stored v60 block whose body contains `text` (normalised), or None.
    `text` is a segment's raw sentence or a whole section body; the match is
    on normalised text so whitespace and inline-link markers do not matter.
    Only v60 entities carry the `_v60_blocks` sidecar (build_knowledge)."""
    if not text: return None
    needle = norm(text)
    if not needle: return None
    for b in ent.get('_v60_blocks') or []:
        if b['heading'] != heading: continue
        if needle in norm(b['body']): return b
    return None

def v60_source(ent, heading, text):
    """Source string for a v60 block's provenance: the block's own sources,
    verbatim. None when the text does not come from a stored v60 block."""
    b = v60_block_for(ent, heading, text)
    if b is None: return None
    return '; '.join(b['sources']) if b['sources'] else 'v60 block'

def prov_for(ent, persp, heading, seg):
    """Provenance for one segment. v60 steps cite the stored block's own
    sources; everything else keeps the generic pathology/paediatrics notes."""
    src = v60_source(ent, heading, seg.get('raw') or seg.get('text'))
    if src is not None:
        return prov(src, f"{ent['id']} [{persp}] {heading}", seg.get('raw') or seg.get('text'))
    return seg_prov(ent, persp, heading, seg)

def prov_body(ent, persp, heading, body):
    """Provenance for a whole section body (recognise / follow-up steps)."""
    src = v60_source(ent, heading, body)
    if src is not None:
        return prov(src, f"{ent['id']} [{persp}] {heading}", plain(body))
    return prov('paediatrics notes' if ent_age(ent) == 'paediatric' else 'pathology notes',
                f"{ent['id']} [{persp}] {heading}", plain(body))

def section_bodies(ent, heading):
    """[(persp, body), ...] in perspective order, deduped by normalised body text."""
    out, seen = [], set()
    for persp, h, body in ent['sections']:
        if h != heading or not (body or '').strip(): continue
        key = norm(plain(body))[:400]
        if key in seen: continue
        seen.add(key)
        out.append((persp, body))
    return out

def is_emergency(ent, secs):
    cf = ' '.join(seg['text'] for _, seg in secs.get('Clinical features', [])[:3])
    return bool(EMERG_RE.search(ent['name']) or EMERG_RE.search(cf))

def perspective_segments(ent):
    """heading -> [(persp, seg), ...] in perspective order, deduped by normalised text."""
    out = collections.OrderedDict()
    seen = set()
    for persp, heading, body in ent['sections']:
        for seg in segments(body):
            key = norm(seg['text'])
            if not key or key in seen: continue
            seen.add(key)
            out.setdefault(heading, []).append((persp, seg))
    return out

def recognise_phase(ent, secs, is_multi):
    eid = ent['id']; steps = []
    for heading, domain in (('Aetiology', 'etiology'), ('Pathogenesis', 'pathogenesis')):
        for persp, body in section_bodies(ent, heading):
            title = ('Aetiology' if domain == 'etiology' else 'Pathogenesis') + \
                    (' \u00b7 paediatric' if is_multi and persp.startswith('paeds') else '')
            r = [x for x in refs(body) if x.startswith('ORG:')]
            st = {'domain': domain, 'title': title, 'detail': short_clinical_text(body, 280),
                  'provenance': [prov_body(ent, persp, heading, body)]}
            if domain == 'pathogenesis' and r: st['ref_entity'] = r[:4]
            children = []
            if domain == 'etiology' and r:
                lines = body.split('\n')
                for org in r[:8]:
                    # Each organism chip cites its own aetiology line (the verbatim bullet), so the
                    # child carries its own provenance instead of leaning on the parent step.
                    line = next((ln for ln in lines if f'\u27e6{org}|' in ln or f'\u27e6{org}\u27e7' in ln), '')
                    ch = {'domain': 'etiology', 'title': ENT.get(org, {}).get('name', org),
                          'ref_entity': [org], 'population': 'child' if ent_age(ent) == 'paediatric' else 'any'}
                    if line:
                        ch['provenance'] = [prov_body(ent, persp, heading, line)]
                    children.append(ch)
            if children: st['steps'] = children
            steps.append(st)
    if not steps: return None
    return {'kind': 'phase', 'title': 'Recognise \u00b7 at presentation',
            'timing': {'onset_min': 0, 'onset_max': 1, 'unit': 'hour', 'label': 'At presentation to within 1 hour'}, 'steps': steps}

def diagnosis_steps(ent, secs, is_multi):
    eid = ent['id']
    gold, rest = [], []
    # 'Diagnosis' for the old catalogue; 'Investigations' for v60 blocks (the
    # old catalogue has no Investigations sections, so this is behaviour-
    # neutral for the existing 3,001). Gold-standard first. Cap 7 as before
    # for the old catalogue; v60 Investigations blocks are one-sentence-per-
    # test lists (max 9 segments observed in part-b), so v60 entries get cap
    # 10 — cap 7 drops material sentences in 2 entries (Phase 2: bladder-
    # outlet-obstruction loses its MRI/urethrocystoscopy indication;
    # chronic-pelvic-pain loses its bimanual-examination sentence and its
    # MRI indication). The old cap is untouched: 75 old entries also exceed
    # 7, and raising theirs is a separate decision (their Diagnosis prose
    # has carried the 7-cap since v6).
    for heading in ('Diagnosis', 'Investigations'):
        for persp, seg in secs.get(heading, []):
            paeds = persp.startswith('paeds')
            segs4 = [seg] + [{'text': t['text'], 'sub': [], 'bullet': True, 'raw': t['raw']} for t in seg.get('sub', [])]
            for s in segs4:
                bucket = gold if GOLD_RE.search(s['text']) else rest
                title = ''
                bm = re.match(r'^([^:\u2013-]{4,60}):\s*(.+)$', s['text'])
                if bm and s['bullet']: title = titlecase(bm.group(1).strip())
                if not title:
                    cm = re.search(GOLD_TITLE_CUE + r'([^.,;]{4,60})', s['text'], re.I)
                    if cm: title = titlecase(cm.group(1).strip())
                if not title:
                    first = re.split(r'[,;:]', s['text'], maxsplit=1)[0]
                    title = short_title(titlecase(first), 60)
                st = {'domain': 'diagnosis', 'title': title, 'detail': s['text'],
                      'population': 'child' if ent_age(ent) == 'paediatric' else 'any'}
                if is_multi and paeds and '(paediatric)' not in st['title']:
                    st['title'] += ' (paediatric)'
                findings = []
                if s.get('sub'):
                    findings = [{'text': t['text'][:160]} for t in s['sub'][:8]]
                elif ':' in s['text'] and s['text'].count(',') >= 2:
                    tail = s['text'].split(':', 1)[1]
                    items = [x.strip(' .') for x in re.split(r',| and ', tail) if len(x.strip(' .')) >= 3]
                    if 2 <= len(items) <= 8: findings = [{'text': i[:160]} for i in items]
                if findings: st['findings'] = findings
                # v7: explicit accuracy figures quoted from the sentence become generic attributes.
                acc = ACCURACY_RE.search(s['text'])
                if acc:
                    st['attrs'] = {'accuracy': f'{acc.group(1).lower()} {acc.group(2)}% (quoted)'}
                st['_prov'] = prov_for(ent, persp, heading, s)
                bucket.append(st)
    ordered = gold + rest
    for st in ordered:
        st['category'] = 'gold_standard' if st in gold else ''
        st['provenance'] = [st.pop('_prov')]
    cap = 10 if ent.get('_v60') else 7
    return ordered[:cap]

_CLASS_MEMBERS = None
def ranked_class_members(cls_id, condition_name, context_text, cap=3):
    """Expand a class mention to ranked specific drugs already in the catalogue.

    Ranking is deterministic and conservative: exact class/subclass membership first,
    then indication/context overlap, complete dosing, single-agent products, and name.
    No new clinical claim is created beyond presenting catalogue members as options;
    provenance on the child records the class expansion for References/review.
    """
    global _CLASS_MEMBERS
    if _CLASS_MEMBERS is None:
        members = collections.defaultdict(list)
        for did, ent in ENT.items():
            if not did.startswith('DRG:'): continue
            raw = ent.get('drug_raw') or {}
            for label in (raw.get('class'), raw.get('subclass')):
                if label: members[slug(label)].append(did)
        _CLASS_MEMBERS = members
    key = cls_id.split(':', 1)[-1]
    if key in ('long-acting', 'short-acting'):
        return []
    candidates = list(dict.fromkeys(_CLASS_MEMBERS.get(key, [])))
    if not candidates:
        # Intermediate class labels (e.g. a parent in the hierarchy) may only appear
        # inside a more specific class/subclass label.
        for label_key, dids in _CLASS_MEMBERS.items():
            if key in label_key or label_key in key:
                candidates.extend(dids)
        candidates = list(dict.fromkeys(candidates))
    cond_tokens = {t for t in norm(condition_name).split() if len(t) > 3 and t not in ('acute','chronic','severe','disease','disorder','syndrome','infection','failure')}
    context = norm(context_text)
    def score(did):
        ent = ENT.get(did) or {}; raw = ent.get('drug_raw') or {}
        indications = ' '.join(str(i.get('condition') or '') for i in raw.get('indications') or [])
        ind_tokens = {t for t in norm(indications).split() if len(t) > 3}
        doses = raw.get('dosing') or []
        complete = sum(1 for r in doses if r.get('parts') and (r.get('route') or r.get('formulation')))
        name = ent.get('name', did)
        topical_context = bool(re.search(r'topical|skin|eye|ear|nasal|vaginal|rectal', context))
        topical_drug = bool(re.search(r'topical|cream|ointment|eye|ear|nasal|vaginal|rectal', norm(name + ' ' + str(raw.get('class') or '') + ' ' + str(raw.get('subclass') or ''))))
        routes = norm(' '.join(str(r.get('route') or '') + ' ' + str(r.get('formulation') or '') for r in doses))
        local_route = bool(re.search(r'inhal|nebulis|nebuliz|topical|ophthalmic|otic|intranasal|vaginal|rectal', routes))
        local_context = bool(re.search(r'inhal|nebulis|nebuliz|topical|eye|ear|nasal|vaginal|rectal|asthma|copd|airway', context))
        systemic_route = bool(re.search(r'oral|intravenous|intramuscular|subcutaneous|tablet|capsule|injection|infusion', routes))
        return (
            -len(cond_tokens & ind_tokens),
            1 if local_route and not local_context else 0,
            0 if systemic_route else 1,
            0 if topical_context == topical_drug else 1,
            0 if doses else 1,
            -complete,
            1 if re.search(r'\bwith\b|combination|co-', name, re.I) else 0,
            norm(name),
        )
    return sorted(candidates, key=score)[:cap]

def treat_phase(ent, secs, is_multi):
    eid = ent['id']
    buckets = collections.OrderedDict()   # category -> {'items': [...], 'drugs': [...], ...}
    for heading in ('Treatment', 'Management', 'Non-pharmacological treatment', 'Pharmacological treatment'):
        for persp, seg in secs.get(heading, []):
            for s in [seg] + [{'text': t['text'], 'raw': t['raw']} for t in seg.get('sub', [])]:
                if not s['text']: continue
                r = [x for x in refs(s['raw']) if x.startswith(('DRG:', 'CLS:'))]
                cat = classify_segment(s['text'], r)
                b = buckets.setdefault(cat, {'items': [], 'drugs': [], 'lines': set()})
                b['items'].append((persp, heading, s, r))
                for d in r:
                    if d not in b['drugs']: b['drugs'].append(d)
                ln = therapy_line(s['text'])
                if ln == 'supportive' and cat not in ('supportive', 'general', 'nutrition', 'fluid'): ln = ''
                if ln: b['lines'].add(ln)
    if not buckets: return None
    # A sentence can name drugs of several categories (ceftriaxone AND dexamethasone). Re-home each
    # drug into its own category bucket and carry the mentioning sentence over, so the
    # 'Corticosteroids' step shows the dexamethasone sentence and dose, not the antibiotics'.
    for cat, b in list(buckets.items()):
        for did in list(b['drugs']):
            dcat = classify_drug(did, cat)
            if dcat == cat: continue
            tgt = buckets.setdefault(dcat, {'items': [], 'drugs': [], 'lines': set()})
            if did not in tgt['drugs']: tgt['drugs'].append(did)
            b['drugs'].remove(did)
            for item in b['items']:
                if did in item[3]: tgt['items'].append(item)
    steps = []
    emergency = is_emergency(ent, secs)
    for cat, b in buckets.items():
        if not b['items'] and not b['drugs']: continue
        detail_parts, provs, seen_text = [], [], set()
        for persp, heading, s, _r in b['items'][:4]:
            if norm(s['text'])[:120] in seen_text: continue
            seen_text.add(norm(s['text'])[:120])
            detail_parts.append(s['text'])
            provs.append(prov_for(ent, persp, heading, s))
        line = 'first' if 'first' in b['lines'] else ('second' if 'second' in b['lines'] else
               ('supportive' if 'supportive' in b['lines'] else ''))
        population = 'child' if ent_age(ent) == 'paediatric' else 'any'
        st = {'domain': 'treatment', 'category': cat, 'title': CAT_LABEL.get(cat, cat),
              'detail': short_clinical_text(' · '.join(detail_parts), 280), 'population': population}
        if line: st['line'] = line
        st['provenance'] = provs
        # v49: a category parent is a heading, never a class-only treatment card.
        context_text = ' '.join(detail_parts)
        expanded = []  # (drug_id, rank_or_None, source_class_id_or_None)
        seen_drugs = set()
        for ref in b['drugs']:
            if ref.startswith('DRG:'):
                if ref not in seen_drugs:
                    expanded.append((ref, None, None)); seen_drugs.add(ref)
            elif ref.startswith('CLS:'):
                rank = 0
                for did in ranked_class_members(ref, ent.get('name', ''), context_text, cap=3):
                    if did in seen_drugs: continue
                    rank += 1
                    expanded.append((did, rank, ref)); seen_drugs.add(did)
        children = []
        for did, rank, source_class in expanded[:12]:
            doses = dose_rows_for(did)
            name = ENT.get(did, {}).get('name', did)
            title = f'{rank}. {name}' if rank else name
            ch = {'domain': 'treatment', 'category': cat, 'title': title, 'ref_entity': [did],
                  'population': population, 'attrs': {}}
            if rank:
                ch['attrs']['rank'] = str(rank)
                ch['attrs']['expanded_from_class'] = source_class
            if doses:
                ch['doses'] = doses
                srcs = sorted({d['source_tag'] for d in doses if d['source_tag']})
                ch['provenance'] = [prov(' / '.join(srcs) or 'BNF / BNFC', f'{did} [main] Dosing (reference)',
                                         f'{name}: ' + doses[0]['dose_text'])]
                if source_class:
                    ch['provenance'].append(prov('v49 class expansion — needs review',
                                                  f'{source_class} ranked option {rank} for {eid}', name))
            else:
                # Keep the specific drug visible; its completed drug entry carries the
                # structured fields. No filler sentence is rendered here.
                ch['detail'] = short_clinical_text(context_text, 180)
                ch['provenance'] = [prov('v49 drug completion — needs review',
                                          f'{did} [main] Overview', name)]
            children.append(ch)
        if children: st['steps'] = children
        steps.append(st)
    if not steps: return None
    label = 'Immediately to within 1 hour' if emergency else 'Start on diagnosis; within 24 hours'
    unit = 'hour'
    maximum = 1 if emergency else 24
    return {'kind': 'phase', 'title': 'Treat', 'timing': {'onset_min': 0, 'onset_max': maximum, 'unit': unit, 'label': label},
            'steps': steps[:9]}

def complication_steps(ent, secs, is_multi):
    eid = ent['id']
    comp_secs = ['Morphology', 'Clinical features', 'Prognosis', 'Notes', 'High-yield note', 'Management', 'Treatment']
    found = collections.OrderedDict()
    stop_scan = False
    for heading in comp_secs:
        if stop_scan: break
        for persp, seg in secs.get(heading, []):
            if stop_scan: break
            for s in [seg] + [{'text': t['text'], 'raw': t['raw']} for t in seg.get('sub', [])]:
                t = s['text']
                if not COMP_CUE.search(t): continue
                m = re.search(r'complications?\s+(?:of|such as|include|including|are|is)\s+(.+)', t, re.I)
                obj = ''
                if m: obj = m.group(1)
                elif re.search(r'complicated by', t, re.I): obj = clause_after(t, r'complicated by')
                elif re.search(r'sequelae', t, re.I): obj = clause_after(t, r'sequelae (?:include|are|of|:)?')
                else: obj = clause_after(t, COMP_CUE)
                candidates = []
                if obj and re.search(r'such as|including|,| and | or ', obj) and len(obj) > 40:
                    parts = [x.strip(' .') for x in re.split(r',| and | or | such as | including ', obj) if len(x.strip(' .')) >= 4]
                    candidates = parts[:4]
                elif obj:
                    candidates = [obj]
                if not candidates:
                    candidates = ['Complications']
                for cand in candidates:
                    cand = trim_item(cand)
                    cand = re.sub(r'^(?:the|a|an)\s+', '', cand, flags=re.I)
                    if len(norm(cand)) < 3 or JUNK_ITEM.search(cand): continue
                    title = short_title(titlecase(cand), 80)
                    key = norm(title)
                    if key in found: continue
                    # containment dedupe across perspectives: 'arrhythmias in mid-adulthood' is
                    # already covered once 'atrial arrhythmias in mid-adulthood' exists (or vice versa)
                    if any(key in k or k in key for k in found): continue
                    tr = TIMED_RANGE.search(t)
                    if tr:
                        lo = float(tr.group(1)); hi = float(tr.group(2)) if tr.group(2) else lo
                        unit = tr.group(3).lower()
                        if unit == 'year': unit, lo, hi = 'month', lo * 12, hi * 12
                        label = f'{tr.group(1)}{("-" + tr.group(2)) if tr.group(2) else ""} {unit}{"s" if hi != 1 else ""}'
                        tim = {'onset_min': lo, 'onset_max': hi, 'unit': unit, 'label': label}
                    elif re.search(r'immediate|within (?:the )?(?:first )?(?:few )?hours|\bhours?\b', t, re.I):
                        tim = {'onset_min': 0, 'onset_max': 72, 'unit': 'hour', 'label': 'Early (hours)'}
                    elif re.search(r'\bdays?\b|within a week', t, re.I):
                        tim = {'onset_min': 0, 'onset_max': 7, 'unit': 'day', 'label': 'Acute (days)'}
                    elif re.search(r'\bweeks?\b', t, re.I):
                        tim = {'onset_min': 1, 'onset_max': 6, 'unit': 'week', 'label': 'Subacute (weeks)'}
                    elif re.search(r'\bmonths?\b|\byears?\b|late\b|chronic\b', t, re.I):
                        tim = {'onset_min': 1, 'onset_max': 12, 'unit': 'month', 'label': 'Late'}
                    else:
                        tim = {'onset_min': 0, 'onset_max': 168, 'unit': 'hour', 'label': 'Course of illness'}
                    sev = 'life_threatening' if SEV_LIFE.search(t) else ('severe' if SEV_SEVERE.search(t) else '')
                    st = {'domain': 'complication', 'title': title, 'detail': t[:500], 'timing': tim,
                          'severity': sev, 'population': 'child' if ent_age(ent) == 'paediatric' else 'any',
                          'provenance': [prov_for(ent, persp, heading, s)]}
                    st['_hours'] = (tim.get('onset_min') or 0) * UNIT_HOURS.get(tim.get('unit', 'hour'), 1.0)
                    found[key] = st
                    if len(found) >= 9: stop_scan = True; break
                if stop_scan: break
            if stop_scan: break
    if not found: return None
    steps = list(found.values())
    # attach management sentences that share distinctive tokens with the complication
    mgmt_cache = []
    used = set()
    for h in ('Management', 'Treatment'):
        for p, s in secs.get(h, []):
            toks = {w for w in re.findall(r'[a-z]{5,}', norm(s['text'])) if w not in
                    ('acute', 'chronic', 'severe', 'patient', 'patients', 'common', 'include', 'includes',
                     'including', 'required', 'requires', 'treatment', 'management', 'supportive', 'should', 'which')}
            mgmt_cache.append((p, h, s, toks))
    for st in steps:
        ttoks = {w for w in re.findall(r'[a-z]{5,}', norm(st['title']))} | \
                {w for w in re.findall(r'[a-z]{5,}', norm(st['detail'][:200]))}
        ttoks -= {'acute', 'chronic', 'severe', 'patient', 'patients', 'course', 'illness', 'complication'}
        best = None
        for p, h, s, toks in mgmt_cache:
            if norm(s['text']) in used: continue
            if st['title'].lower()[:20] in s['text'].lower() or (len(ttoks & toks) >= 2):
                best = (p, h, s); break
        if best:
            p, h, s = best
            used.add(norm(s['text']))
            st.setdefault('steps', []).append({
                'domain': 'management', 'title': f'Management of {st["title"].lower()[:60]}',
                'detail': s['text'][:400], 'provenance': [prov_for(ent, p, h, s)]})
    steps.sort(key=lambda x: (x.pop('_hours', 504), x['title']))
    return {'kind': 'phase', 'title': 'Complications (ordered by onset)',
            'timing': {'onset_min': 0, 'onset_max': 168, 'unit': 'hour', 'label': 'During illness: hours to 7 days unless a later interval is stated'},
            'steps': steps}

def followup_phase(ent, secs, is_multi):
    eid = ent['id']; steps = []
    # 'Prognosis' for the old catalogue; 'Follow-up' for v60 blocks (the old
    # catalogue has no Follow-up sections, so this is behaviour-neutral for
    # the existing 3,001).
    for heading in ('Prognosis', 'Follow-up'):
        for persp, body in section_bodies(ent, heading):
            title = heading + (' \u00b7 paediatric' if is_multi and persp.startswith('paeds') else '')
            steps.append({'domain': 'followup', 'title': title, 'detail': short_clinical_text(body, 280),
                          'provenance': [prov_body(ent, persp, heading, body)]})
    for persp, seg in secs.get('High-yield note', []):
        steps.append({'kind': 'note', 'domain': 'note', 'title': 'High-yield note',
                      'detail': short_clinical_text(seg['text'], 280), 'provenance': [prov_for(ent, persp, 'High-yield note', seg)]})
    if not steps: return None
    return {'kind': 'phase', 'title': 'Follow-up & prognosis',
            'timing': {'onset_min': 7, 'onset_max': 30, 'unit': 'day', 'label': 'Review at 7–30 days; earlier if deterioration'}, 'steps': steps}

# ───────────────────────── per-step summaries ─────────────────────────
# Every node gets a one-line plain-language summary, shipped as path_attr key 'summary' (schema v7
# extension table — no schema change). The Compare tab renders these summaries as the MAIN care-path
# view ("Summary"), with the full structured tree one toggle away ("Full detail"); exports and the
# condition-page preview reuse them. Like everything else in this engine, a summary is derived from
# the same grounded content — never invented: dosing rows win (they are the structured payload of a
# treatment step), otherwise the lead sentence of the grounded detail, otherwise the title
# (organism chips carry no detail of their own).
SUMMARY_CAP = 170

def _lead(text, cap=150):
    """Lead sentence of a grounded detail block: plain text, one line, word-boundary cap."""
    t = re.sub(r'\s+', ' ', plain(text or '')).strip()
    if not t: return ''
    sents = split_sentences(t)
    s = re.sub(r'\s+', ' ', sents[0] if sents else t).strip(' ;,')
    if len(s) > cap:
        cut = s[:cap]
        sp = cut.rfind(' ')
        s = (cut[:sp] if sp > cap * 0.55 else cut).rstrip(' ,;:.-') + '\u2026'
    return s

def step_summary(st):
    """One-line summary for one step node (dose rows > lead sentence > title)."""
    doses = st.get('doses') or []
    name = (st.get('title') or '').strip()
    if doses:
        d = doses[0]
        body = ' '.join(p for p in [(d.get('route') or '').strip(), (d.get('dose_text') or '').strip()] if p)
        s = f'{name}: {body}' if name and name.lower() not in body.lower() else (body or name)
        extra = len(doses) - 1
        if extra > 0: s += f' (+{extra} more dose row{"s" if extra != 1 else ""})'
        return s
    return _lead(st.get('detail')) or name

def set_summaries(phases):
    """Attach 'summary' to every step and phase node, in place (deterministic)."""
    def total(st):
        return 1 + sum(total(ch) for ch in st.get('steps') or [])
    def walk(st):
        for ch in st.get('steps') or []: walk(ch)
        s = re.sub(r'\s+', ' ', step_summary(st)).strip()
        if len(s) > SUMMARY_CAP:
            cut = s[:SUMMARY_CAP]
            sp = cut.rfind(' ')
            s = (cut[:sp] if sp > SUMMARY_CAP * 0.55 else cut).rstrip(' ,;:.-') + '\u2026'
        st['summary'] = s
    for ph in phases:
        steps = ph.get('steps') or []
        for st in steps: walk(st)
        n = sum(total(st) for st in steps)
        titles = ' \u00b7 '.join((st.get('title') or '') for st in steps[:5])
        ph['summary'] = re.sub(r'\s+', ' ', f'{n} step{"s" if n != 1 else ""}: {titles}').strip() if steps else ''

def presentation_phase(ent, secs, is_multi):
    """Presentation phase for v60 entries ONLY (gated on `_v60`): direct
    children of a 'Presentation' phase from the 'Clinical features' and
    'Red flags' sections, so the mind map's Clinical assessment stage is
    built from them (MindTreeStages matches phase 'presentation' and groups
    by attrs.group; the 'Red flags' group becomes its caution lane via
    isRedFlag). Cap 8 steps per group. Nothing is invented: a step is one
    grounded sentence with its block's sources as provenance. An entry with
    no clinical-features/red-flags segments gets no Presentation phase —
    held, never filled (see the Phase 1 report). enrich_paths reuses this
    phase by prefix and adds no steps of its own (v60 entities carry no
    'clinical' facets and no curated timeline)."""
    if not ent.get('_v60'): return None
    eid = ent['id']; steps = []
    for heading, group in (('Clinical features', 'Clinical features'), ('Red flags', 'Red flags')):
        for persp, seg in secs.get(heading, [])[:8]:
            for s in [seg] + [{'text': t['text'], 'sub': [], 'bullet': True, 'raw': t['raw']} for t in seg.get('sub', [])]:
                if not s['text']: continue
                steps.append({'domain': 'clinical', 'category': 'feature',
                              'title': short_title(s['text'], 70), 'detail': s['text'],
                              'population': 'child' if ent_age(ent) == 'paediatric' else 'any',
                              'attrs': {'group': group},
                              'provenance': [prov_for(ent, persp, heading, s)]})
    if not steps: return None
    return {'kind': 'phase', 'title': 'Presentation',
            'timing': {'onset_min': 0, 'onset_max': 1, 'unit': 'hour', 'label': 'At presentation'},
            'steps': steps}

# ───────────────────────── per-condition assembly ─────────────────────────
def build_path(ent):
    """The time-ordered phase list of one condition; [] when nothing could be grounded."""
    secs = perspective_segments(ent)
    # `is_multi` now means mixed-age (perspectives of both ages). Post-split no
    # entity is mixed-age, so the ' · paediatric' / '(paediatric)' suffixes in
    # the phase builders never fire for twin-internal steps — each twin's tree
    # is derived from its own sections only (spec §2.4).
    is_multi = ent_age(ent) == 'mixed'
    phases = []
    diag_steps = diagnosis_steps(ent, secs, is_multi)
    if diag_steps:
        emergency = is_emergency(ent, secs)
        label = 'Diagnostic confirmation within 1 hour' if emergency else 'Diagnostic confirmation within 24 hours'
        unit = 'hour'
        maximum = 1 if emergency else 24
        phases.append({'kind': 'phase', 'title': 'Diagnose',
                       'timing': {'onset_min': 0, 'onset_max': maximum, 'unit': unit, 'label': label},
                       'steps': diag_steps})
    for ph in (recognise_phase(ent, secs, is_multi), presentation_phase(ent, secs, is_multi),
               treat_phase(ent, secs, is_multi),
               complication_steps(ent, secs, is_multi), followup_phase(ent, secs, is_multi)):
        if ph: phases.append(ph)
    # order: recognise, presentation, diagnose, treat, complications, follow-up
    order = {'Recognise \u00b7 at presentation': 0, 'Presentation': 1, 'Diagnose': 2, 'Treat': 3,
             'Complications (ordered by onset)': 4, 'Follow-up & prognosis': 5}
    phases.sort(key=lambda p: order.get(p['title'], 9))
    set_summaries(phases)
    return phases

def count_nodes(phases):
    out = {'phases': 0, 'steps': 0, 'child_steps': 0, 'findings': 0, 'doses': 0, 'complications': 0,
           'notes': 0, 'attrs': 0, 'sources': 0, 'summaries': 0}
    def walk_step(st):
        out['findings'] += len(st.get('findings') or [])
        out['doses'] += len(st.get('doses') or [])
        out['attrs'] += len(st.get('attrs') or {})
        out['sources'] += len(st.get('provenance') or [])
        if st.get('summary'): out['summaries'] += 1
        if st.get('domain') == 'complication': out['complications'] += 1
        if st.get('kind') == 'note': out['notes'] += 1
        for ch in st.get('steps') or []: walk_step(ch)
    for ph in phases:
        out['phases'] += 1
        if ph.get('summary'): out['summaries'] += 1
        for st in ph.get('steps') or []: walk_step(st)
    return out

def derive_all(ents, report):
    """Derive the care path of every CON entity, in memory.

    Returns an OrderedDict entity_id -> phase list (same shapes write_paths() consumes). Sets
    module ENT so the classifier helpers see the graph; appends a 'paths' block to report.
    """
    global ENT
    ENT = ents
    trees = collections.OrderedDict()
    rep = {'engine': ENGINE_VERSION, 'conditions': 0, 'coverage': collections.OrderedDict(),
           'truncated': [], 'warnings': []}
    for k in ('phases', 'steps', 'child_steps', 'findings', 'doses', 'complications', 'notes', 'attrs', 'sources', 'summaries'):
        rep[k] = 0
    con_entities = sorted((e for e in ents.values() if e['type'] == 'CON'), key=lambda e: e['id'])
    for e in con_entities:
        phases = build_path(e)
        if not phases:
            rep['warnings'].append(f'{e["id"]}: no sections could be grounded into steps'); continue
        trees[e['id']] = phases
        rep['conditions'] += 1
        c = count_nodes(phases)
        for k, v in c.items(): rep[k] += v
        doms = sorted({st.get('domain') for ph in phases for st in ph.get('steps') or []})
        for d in doms: rep['coverage'][d] = rep['coverage'].get(d, 0) + 1
        # Six phases is the full model (Recognise, Presentation, Diagnose,
        # Treat, Complications, Follow-up — enrich_paths ensures the same
        # six); more than six would mean a builder duplicated a phase.
        if len(phases) > 6: rep['truncated'].append(e['id'])
    rep['coverage'] = collections.OrderedDict(sorted(rep['coverage'].items()))
    if report is not None: report['paths'] = rep
    return trees

# ───────────────────────── smoke test ─────────────────────────
if __name__ == '__main__':
    import json
    import build_knowledge as bk
    bk.SRC = os.path.abspath(sys.argv[1]) if len(sys.argv) > 1 else bk.SRC
    bk.load_organisms(); bk.load_conditions(); bk.load_drugs()
    bk.build_linker(); bk.structured_edges(); bk.link_everything()
    trees = derive_all(bk.ENT, bk.REPORT)
    print(json.dumps({'conditions': len(trees), **{k: bk.REPORT['paths'][k] for k in
        ('phases', 'steps', 'child_steps', 'findings', 'doses', 'complications', 'notes', 'attrs', 'sources', 'summaries')}},
        indent=1))

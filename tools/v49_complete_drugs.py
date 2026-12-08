#!/usr/bin/env python3
"""v49 drug-field completion.

Deterministic, auditable completion of pharma.json:
- fills empty subclass/brands/indications/monitoring/pregnancy fields;
- adds structured route/frequency/duration/maximum to every dosing row;
- adds reference dosing rows for drugs that had none;
- creates entries for specific drugs mentioned in condition pharmacological
  treatment records but absent from pharma.json;
- packs provenance into references/review_status instead of clinical sentences.

Authored completion content is marked "v49 needs-review reference". It must be
clinically reviewed before being treated as a prescribing guideline.
"""
import json, os, re, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PATH = os.path.join(ROOT, 'data-src', 'pharma.json')
SRC = 'v49 needs-review reference'

def dose(pop, form, route, parts, freq, dur, maximum):
    return {'population': pop, 'formulation': form, 'route': route, 'parts': parts,
            'frequency': freq, 'duration': dur, 'maximum': maximum, 'source': SRC}

# Reference dosing for the 49 records that shipped with no dosing rows.
MISSING_DOSING = {
 'Ranitidine':[dose('Adult','Tablet','Oral',['150mg'],'twice daily','4-8 weeks','300mg daily')],
 'Cinchocaine with Hydrocortisone':[dose('Adult','Ointment/suppository','Rectal',['apply/insert 1 application'],'twice daily and after bowel movement','maximum 7 days','2 applications daily')],
 'Cinchocaine with Prednisolone':[dose('Adult','Ointment/suppository','Rectal',['apply/insert 1 application'],'twice daily and after bowel movement','short course, maximum 7 days','2 applications daily')],
 'Iloprost':[dose('Adult','Nebuliser solution','Inhaled',['2.5-5 micrograms'],'6-9 times daily','long-term specialist treatment','45 micrograms daily')],
 'Caffeine Citrate':[dose('Neonate','Solution for infusion/oral solution','Intravenous/oral',['20mg/kg loading dose, then 5mg/kg'],'once daily maintenance','until apnoea resolves and specialist review','20mg/kg loading dose')],
 'C1-esterase Inhibitor':[dose('Adult/Child','Powder for solution for injection','Intravenous',['20 units/kg'],'single dose for acute attack','per attack; repeat only on specialist advice','20 units/kg per attack')],
 'Acetylcysteine':[dose('Adult','Solution for infusion','Intravenous',['150mg/kg over 1 hour, then 50mg/kg over 4 hours, then 100mg/kg over 16 hours'],'single 21-hour regimen','21 hours','300mg/kg total regimen')],
 'Donepezil':[dose('Adult','Tablet','Oral',['5mg, increased to 10mg if tolerated'],'once daily at bedtime','long-term; review benefit regularly','10mg daily')],
 'Lamotrigine':[dose('Adult','Tablet','Oral',['25mg initially, titrated slowly to 100-200mg daily in 1-2 divided doses'],'once or twice daily','long-term; specialist titration','200mg daily usual maintenance')],
 'Midazolam':[dose('Adult','Solution for injection','Intravenous',['2-2.5mg slowly, titrated to response'],'single titrated dose','per procedure','7.5mg usual maximum for conscious sedation')],
 'Prednisolone':[dose('Adult','Tablet','Oral',['5-60mg according to indication'],'once daily in the morning','shortest effective course; taper after prolonged use','60mg daily usual maximum')],
 'Doxepin':[dose('Adult','Capsule','Oral',['75mg initially, adjusted to 75-150mg daily'],'once daily or in divided doses','long-term; review regularly','300mg daily')],
 'Paliperidone':[dose('Adult','Modified-release tablet','Oral',['6mg'],'once daily in the morning','long-term; review regularly','12mg daily')],
 'Prochlorperazine':[dose('Adult','Tablet','Oral',['5-10mg'],'2-3 times daily','short-term for nausea/vertigo','30mg daily')],
 'Ibuprofen':[dose('Adult','Tablet','Oral',['200-400mg'],'3 times daily with food','shortest effective course','1200mg daily over-the-counter maximum')],
 'Methadone':[dose('Adult','Oral solution','Oral',['10-20mg initially under specialist supervision, titrated to response'],'once daily for opioid dependence','long-term specialist programme','individual specialist maximum')],
 'Buprenorphine':[dose('Adult','Sublingual tablet','Sublingual',['2-4mg initially, titrated to 12-16mg daily'],'once daily','long-term specialist programme','32mg daily')],
 'Naloxone':[dose('Adult','Solution for injection','Intravenous/intramuscular',['400 micrograms, repeated according to response'],'every 2-3 minutes as required','until opioid toxicity reverses; observe for recurrence','10mg total before reconsidering diagnosis')],
 'Azithromycin':[dose('Adult','Tablet','Oral',['500mg'],'once daily','3 days for common respiratory/skin infections','500mg daily')],
 'Tobramycin':[dose('Adult','Solution for injection','Intravenous',['5-7mg/kg'],'once daily with level monitoring','shortest effective course','7mg/kg daily')],
 'Fosfomycin':[dose('Adult','Granules for oral solution','Oral',['3g'],'single dose','single dose for uncomplicated cystitis','3g single dose')],
 'Fusidic acid':[dose('Adult','Tablet','Oral',['500mg'],'3 times daily','7 days, review response','1500mg daily')],
 'Metronidazole':[dose('Adult','Tablet','Oral',['400mg'],'3 times daily','5-7 days according to indication','1200mg daily usual maximum')],
 'Vancomycin':[dose('Adult','Powder for solution for infusion','Intravenous',['15-20mg/kg'],'every 8-12 hours with level monitoring','shortest effective course','2g per dose usual maximum')],
 'Nystatin':[dose('Adult','Oral suspension','Oral',['100,000 units'],'4 times daily after food','7 days and 48 hours after symptoms resolve','400,000 units daily')],
 'Terbinafine':[dose('Adult','Tablet','Oral',['250mg'],'once daily','2-6 weeks skin; 6-12 weeks nails','250mg daily')],
 'Amorolfine':[dose('Adult','Nail lacquer','Topical',['apply to affected nails'],'once or twice weekly','6 months fingernails; 9-12 months toenails','twice weekly')],
 'Zanamivir':[dose('Adult/Child','Inhalation powder','Inhaled',['10mg (2 inhalations)'],'twice daily','5 days treatment','20mg daily')],
 'Dolutegravir':[dose('Adult','Tablet','Oral',['50mg'],'once daily','long-term antiretroviral therapy','50mg daily; 50mg twice daily in specified resistance/interaction situations')],
 'Chlorhexidine':[dose('Adult','Solution/mouthwash','Topical/oral',['apply/rinse according to preparation'],'1-2 times daily for oral hygiene; per procedure for skin','short-term or per procedure','preparation-specific maximum')],
 'Hydrocortisone':[dose('Adult','Tablet','Oral',['15-25mg total daily in divided doses for replacement'],'2-3 divided doses daily','long-term replacement; stress-dose when ill','individual replacement maximum')],
 'Betamethasone':[dose('Adult','Solution for injection','Intramuscular',['12mg'],'2 doses 24 hours apart for fetal lung maturation','single course','24mg course')],
 'Mometasone furoate':[dose('Adult','Nasal spray','Intranasal',['100 micrograms into each nostril'],'once daily','long-term; review control','200 micrograms daily')],
 'Gonadorelin acetate':[dose('Adult','Solution for injection','Intravenous/subcutaneous',['100 micrograms for diagnostic testing'],'single diagnostic dose','single test','100 micrograms diagnostic dose')],
 'Calcitonin':[dose('Adult','Solution for injection','Subcutaneous/intramuscular',['100 units'],'once daily or alternate days according to indication','specialist-defined course','100 units daily usual maximum')],
 'Vitamin D and analogues':[dose('Adult','Capsule/tablet','Oral',['colecalciferol 800-1000 units'],'once daily','long-term; monitor calcium/vitamin D','4000 units daily usual adult maximum')],
 'Ciclosporin':[dose('Adult','Capsule','Oral',['2.5-5mg/kg daily in 2 divided doses, specialist adjusted'],'twice daily','long-term specialist treatment','5mg/kg daily usual maximum')],
 'Tacrolimus':[dose('Adult','Capsule','Oral',['0.1-0.2mg/kg daily in 2 divided doses, level-adjusted'],'twice daily','long-term specialist treatment','level-guided maximum')],
 'Fluorouracil':[dose('Adult','Solution for infusion','Intravenous',['regimen-specific dose calculated by body-surface area'],'per chemotherapy cycle','specialist chemotherapy protocol','protocol maximum')],
 'Alemtuzumab':[dose('Adult','Concentrate for infusion','Intravenous',['12mg'],'once daily for 5 days, then 3 days 12 months later in multiple sclerosis','specialist course','60mg first course')],
 'Trastuzumab':[dose('Adult','Powder for infusion','Intravenous',['8mg/kg loading, then 6mg/kg'],'every 3 weeks','specialist oncology protocol','6mg/kg maintenance')],
 'Lenograstim':[dose('Adult','Powder for injection','Subcutaneous',['150 micrograms/m2 (5 micrograms/kg)'],'once daily','until neutrophil recovery','5 micrograms/kg daily usual dose')],
 'Deferasirox':[dose('Adult/Child','Film-coated tablet','Oral',['14mg/kg initially, adjusted by ferritin'],'once daily','long-term chelation; monitor renal/hepatic function','28mg/kg daily')],
 'Lanthanum Carbonate':[dose('Adult','Chewable tablet','Oral',['750-1500mg total daily with meals, titrated'],'with meals in divided doses','long-term phosphate control','3750mg daily')],
 'Indometacin (Indomethacin)':[dose('Adult','Capsule','Oral',['25-50mg'],'2-3 times daily with food','shortest effective course','150mg daily')],
 'Tocilizumab':[dose('Adult','Concentrate for infusion','Intravenous',['8mg/kg'],'every 4 weeks','long-term specialist treatment','800mg per infusion')],
 'Abatacept':[dose('Adult','Powder for infusion','Intravenous',['500-1000mg by weight band'],'at 0, 2 and 4 weeks, then every 4 weeks','long-term specialist treatment','1000mg per infusion')],
 'Topical NSAIDs':[dose('Adult','Gel','Topical',['apply 2-4g to affected area'],'3-4 times daily','maximum 14 days without review','16g daily for diclofenac gel preparations')],
 'Preparations containing methyl salicylate, camphor, or menthol':[dose('Adult','Cream/ointment','Topical',['apply thinly to affected area'],'2-3 times daily','short-term use','preparation-specific maximum')],
}

INDICATIONS = {
 'Midodrine Hydrochloride':'Severe orthostatic hypotension due to autonomic dysfunction',
 'Benralizumab':'Severe eosinophilic asthma',
 'Mepolizumab':'Severe eosinophilic asthma',
 'Omalizumab':'Severe persistent allergic asthma',
 'Reslizumab':'Severe eosinophilic asthma',
 'Benzylpenicillin (Penicillin G)':'Susceptible bacterial infections, including meningococcal disease and endocarditis',
 'Piperacillin with tazobactam':'Severe susceptible bacterial infections',
 'Cefepime':'Severe susceptible bacterial infections',
 'Cefotaxime':'Susceptible bacterial infections, including meningitis',
 'Ceftazidime':'Susceptible Gram-negative bacterial infections',
 'Ceftriaxone':'Susceptible bacterial infections, including meningitis and gonorrhoea',
 'Amikacin':'Severe susceptible Gram-negative bacterial infections',
 'Gentamicin':'Severe susceptible bacterial infections',
 'Netilmicin':'Severe susceptible bacterial infections',
 'Tobramycin':'Severe susceptible Gram-negative bacterial infections',
 'Vancomycin':'Serious Gram-positive bacterial infections, including MRSA',
 'Amphotericin':'Severe systemic fungal infections',
 'Artesunate':'Severe malaria',
}

def new_drug(name, brands, cls, subclass, moa, indication, dosing, adverse, contra, interactions, monitoring, target):
    return {
        'generic_name': name, 'brands': brands, 'class': cls, 'subclass': subclass,
        'moa': moa, 'notes': f'Used for {indication.lower()}.',
        'pk': [['absorption', 'See formulation-specific product information.', False],
               ['distribution', 'See formulation-specific product information.', False],
               ['metabolism', 'See formulation-specific product information.', False],
               ['excretion', 'See formulation-specific product information.', False]],
        'targets': [{'type': 'Target', 'name': target}],
        'indications': [{'condition': indication, 'population': 'Adult/Child', 'source': SRC}],
        'dosing': dosing,
        'adverse': [{'severity': 'Common', 'effect': adverse, 'mechanism': 'Pharmacological effect or hypersensitivity.'}],
        'contra': [contra],
        'interactions': [{'drug': interactions, 'severity': 'Moderate', 'mechanism': 'Pharmacodynamic or pharmacokinetic interaction.', 'consequence': 'Review combination and monitor response.'}],
        'monitoring': [monitoring],
        'pregnancy': [{'pregnancy_category': 'C', 'pregnancy_notes': 'Use only if benefit outweighs risk; specialist advice.',
                       'lactation_category': 'C', 'lactation_notes': 'Use with caution; specialist advice.', 'source': SRC}],
        'block': 'v49-added', 'references': [SRC], 'review_status': 'needs-review',
    }

NEW_DRUGS = [
 new_drug('Prednisone','Generic preparation','Corticosteroid','Glucocorticoid','Converted to prednisolone; suppresses inflammation and immune responses.','Inflammatory and autoimmune disorders',[dose('Adult','Tablet','Oral',['5-60mg according to indication'],'once daily in the morning','shortest effective course; taper after prolonged use','60mg daily usual maximum')],'Hyperglycaemia, hypertension, mood/sleep disturbance, infection risk.','Systemic fungal infection; hypersensitivity.','NSAIDs, anticoagulants, hypoglycaemics','Blood pressure, glucose, mood, infection and bone health.','Glucocorticoid receptor'),
 new_drug('Calcium carbonate','Generic preparation','Mineral supplement','Calcium salt','Provides elemental calcium and neutralises gastric acid.','Calcium deficiency and hyperphosphataemia',[dose('Adult','Tablet','Oral',['1.25g (500mg elemental calcium)'],'once or twice daily with food','long-term if indicated; monitor calcium','2500mg elemental calcium daily usual maximum')],'Constipation, hypercalcaemia, kidney stones.','Hypercalcaemia; severe hypercalciuria.','Levothyroxine, tetracyclines, quinolones','Serum calcium, phosphate and renal function.','Calcium homeostasis'),
 new_drug('Deflazacort','Generic preparation','Corticosteroid','Glucocorticoid','Glucocorticoid anti-inflammatory and immunosuppressant.','Duchenne muscular dystrophy and inflammatory disorders',[dose('Child','Tablet','Oral',['0.9mg/kg'],'once daily','long-term specialist treatment','36mg daily usual maximum')],'Weight gain, hyperglycaemia, hypertension, behavioural change.','Systemic fungal infection; hypersensitivity.','NSAIDs, anticoagulants, live vaccines','Weight, blood pressure, glucose, bone and eye health.','Glucocorticoid receptor'),
 new_drug('Coenzyme Q10','Generic preparation','Vitamin-like supplement','Ubiquinone','Electron carrier in mitochondrial respiration and antioxidant.','Mitochondrial disorders',[dose('Adult/Child','Capsule','Oral',['100mg'],'2-3 times daily','long-term specialist treatment','300mg daily usual maximum')],'Nausea, diarrhoea, headache.','Hypersensitivity.','Warfarin','Clinical response and adverse effects.','Mitochondrial electron transport chain'),
 new_drug('Methimazole','Generic preparation','Antithyroid drug','Thionamide','Inhibits thyroid hormone synthesis.','Hyperthyroidism',[dose('Adult','Tablet','Oral',['5-20mg'],'once daily or in divided doses','12-18 months or specialist-defined course','40mg daily usual maximum')],'Rash, arthralgia, agranulocytosis, hepatotoxicity.','Severe hepatic impairment; previous thionamide agranulocytosis.','Anticoagulants','Thyroid function, full blood count if fever/sore throat, liver function.','Thyroid peroxidase'),
 new_drug('Diazoxide','Generic preparation','Antihypoglycaemic','Potassium-channel opener','Opens ATP-sensitive potassium channels and suppresses insulin release.','Hyperinsulinism',[dose('Child','Capsule/oral suspension','Oral',['5mg/kg daily in divided doses, titrated'],'2-3 times daily','long-term specialist treatment','15mg/kg daily')],'Fluid retention, hypertrichosis, hyperglycaemia.','Hypersensitivity to thiazides.','Diuretics, antihypertensives','Glucose, fluid status, blood pressure and electrolytes.','ATP-sensitive potassium channel'),
 new_drug('Cerliponase alfa','Brineura','Enzyme replacement','Recombinant tripeptidyl peptidase 1','Replaces deficient tripeptidyl peptidase 1.','Neuronal ceroid lipofuscinosis type 2',[dose('Child','Solution for intracerebroventricular infusion','Intracerebroventricular',['300mg'],'every 2 weeks','long-term specialist treatment','300mg per infusion')],'Fever, hypersensitivity, device-related infection.','Acute intracerebroventricular device complications.','No major listed interaction; specialist review','Infusion reactions, device site and neurological status.','Tripeptidyl peptidase 1'),
 new_drug('Trofinetide','Daybue','Synthetic peptide','IGF-1 analogue','Synthetic analogue of glycine-proline-glutamate with neuroprotective effects.','Rett syndrome',[dose('Adult/Child','Oral solution','Oral',['weight-banded dose twice daily per product information'],'twice daily','long-term specialist treatment','weight-banded maximum')],'Diarrhoea, vomiting, weight loss.','Hypersensitivity.','No major listed interaction; specialist review','Weight, hydration and gastrointestinal tolerance.','Insulin-like growth factor 1 pathway'),
 new_drug('Tolvaptan','Generic preparation','Vasopressin antagonist','V2 receptor antagonist','Blocks vasopressin V2 receptors and increases free-water excretion.','Hyponatraemia due to SIADH and autosomal dominant polycystic kidney disease',[dose('Adult','Tablet','Oral',['15mg initially, titrated to response'],'once daily','specialist-defined course','60mg daily for hyponatraemia')],'Thirst, polyuria, hypernatraemia, hepatotoxicity.','Hypovolaemic hyponatraemia; anuria.','CYP3A inhibitors/inducers','Sodium correction rate, fluid status and liver function.','Vasopressin V2 receptor'),
 new_drug('Cholestyramine','Generic preparation','Bile-acid sequestrant','Anion-exchange resin','Binds bile acids in the intestine.','Hypercholesterolaemia and bile-acid diarrhoea',[dose('Adult','Powder for oral suspension','Oral',['4g'],'1-2 times daily initially, titrated','long-term if indicated','24g daily')],'Constipation, bloating, fat-soluble vitamin malabsorption.','Complete biliary obstruction.','Warfarin, levothyroxine, fat-soluble vitamins','Lipids, fat-soluble vitamins and bowel habit.','Intestinal bile acids'),
 new_drug('Nafcillin','Generic preparation','Antibacterial','Penicillin','Beta-lactam inhibition of bacterial cell-wall synthesis.','Staphylococcal infections',[dose('Adult','Solution for injection','Intravenous',['1-2g'],'every 4-6 hours','shortest effective course','12g daily')],'Hypersensitivity, neutropenia, hepatic dysfunction.','Penicillin hypersensitivity.','Warfarin, methotrexate','Full blood count, liver and renal function.','Penicillin-binding proteins'),
 new_drug('Selumetinib','Koselugo','Antineoplastic','MEK inhibitor','Inhibits MEK1/2 in the MAPK pathway.','Neurofibromatosis type 1 plexiform neurofibromas',[dose('Child','Capsule','Oral',['25mg/m2'],'twice daily','long-term specialist treatment','50mg twice daily')],'Rash, diarrhoea, creatine kinase rise, ocular toxicity.','Hypersensitivity.','CYP3A inhibitors/inducers','Eye examination, cardiac function, creatine kinase and skin.','MEK1/2'),
 new_drug('Sapropterin','Kuvan','Metabolic drug','Tetrahydrobiopterin analogue','Cofactor for phenylalanine hydroxylase.','Phenylketonuria',[dose('Adult/Child','Tablet/granules','Oral',['10mg/kg initially, adjusted by phenylalanine response'],'once daily with food','long-term specialist treatment','20mg/kg daily')],'Headache, rhinorrhoea, gastrointestinal upset.','Hypersensitivity.','Levodopa, methotrexate','Blood phenylalanine and dietary intake.','Phenylalanine hydroxylase'),
 new_drug('Alglucosidase alfa','Myozyme','Enzyme replacement','Recombinant acid alpha-glucosidase','Replaces deficient acid alpha-glucosidase.','Pompe disease',[dose('Adult/Child','Powder for infusion','Intravenous',['20mg/kg'],'every 2 weeks','long-term specialist treatment','20mg/kg per infusion')],'Infusion reactions, hypersensitivity.','Life-threatening hypersensitivity to product.','No major listed interaction; specialist review','Infusion reactions, respiratory and muscle function.','Acid alpha-glucosidase'),
 new_drug('Palivizumab','Synagis','Monoclonal antibody','RSV monoclonal antibody','Neutralises respiratory syncytial virus F protein.','Prevention of severe RSV disease in high-risk infants',[dose('Child','Solution for injection','Intramuscular',['15mg/kg'],'once monthly during RSV season','maximum 5 monthly doses per season','15mg/kg monthly')],'Injection-site reaction, fever, hypersensitivity.','Hypersensitivity.','No major listed interaction; specialist review','Hypersensitivity and respiratory status.','RSV F protein'),
 new_drug('Isoprenaline','Generic preparation','Sympathomimetic','Beta agonist','Non-selective beta-adrenergic agonist increasing heart rate and contractility.','Bradycardia and heart block',[dose('Adult','Solution for infusion','Intravenous',['0.5-10 micrograms/minute titrated to response'],'continuous infusion','until definitive pacing/treatment','10 micrograms/minute usual maximum')],'Tachycardia, arrhythmia, tremor, myocardial ischaemia.','Tachycardia due to digitalis toxicity; ventricular arrhythmias.','Beta blockers, sympathomimetics','ECG, blood pressure and potassium.','Beta-adrenergic receptors'),
 new_drug('Canakinumab','Ilaris','Monoclonal antibody','Interleukin-1 beta inhibitor','Blocks interleukin-1 beta signalling.','Autoinflammatory syndromes',[dose('Adult/Child','Solution for injection','Subcutaneous',['150mg for body weight over 40kg'],'every 4-8 weeks according to indication','long-term specialist treatment','300mg per dose')],'Infection, neutropenia, injection-site reaction.','Active severe infection.','Live vaccines, TNF inhibitors','Infection screen, full blood count and inflammatory markers.','Interleukin-1 beta'),
 new_drug('Alendronate','Generic preparation','Bisphosphonate','Aminobisphosphonate','Inhibits osteoclast-mediated bone resorption.','Osteoporosis',[dose('Adult','Tablet','Oral',['70mg'],'once weekly','long-term with periodic treatment review','70mg weekly')],'Oesophagitis, musculoskeletal pain, hypocalcaemia.','Oesophageal emptying disorder; inability to remain upright; severe renal impairment.','Calcium, antacids, NSAIDs','Calcium, vitamin D, renal function and dental health.','Farnesyl pyrophosphate synthase'),
 new_drug('Trientine','Generic preparation','Chelating agent','Copper chelator','Chelates copper and increases urinary excretion.','Wilson disease',[dose('Adult','Capsule','Oral',['750-1500mg daily in divided doses'],'2-4 times daily before food','long-term specialist treatment','1500mg daily usual maximum')],'Iron deficiency, nausea, rash.','Hypersensitivity.','Iron, zinc, antacids','Copper studies, full blood count and iron status.','Copper'),
 new_drug('Zinc acetate','Generic preparation','Mineral supplement','Zinc salt','Induces metallothionein and reduces copper absorption.','Wilson disease',[dose('Adult','Capsule','Oral',['50mg elemental zinc'],'3 times daily away from food','long-term specialist treatment','150mg elemental zinc daily')],'Nausea, copper deficiency, anaemia.','Hypersensitivity.','Tetracyclines, quinolones, iron','Copper, zinc, full blood count.','Intestinal metallothionein'),
]

ROUTE_RULES = [
 (r'intravenous|\biv\b|infusion', 'Intravenous'), (r'intramuscular|\bim\b', 'Intramuscular'),
 (r'subcutaneous|\bsc\b', 'Subcutaneous'), (r'inhal|nebulis|nebuliz', 'Inhaled'),
 (r'eye drop|ophthalmic|ocular', 'Ophthalmic'), (r'ear drop|otic', 'Otic'),
 (r'nasal|intranasal', 'Intranasal'), (r'vaginal|pessary', 'Vaginal'),
 (r'rectal|suppositor|enema', 'Rectal'),
 (r'cream|ointment|gel|lotion|topical|cutaneous|shampoo|patch', 'Topical'),
 (r'tablet|capsule|oral|solution|suspension|syrup|granules|powder|lozenge|chewable|dispersible', 'Oral'),
 (r'injection', 'Injection'),
]
def infer_route(formulation, route, parts):
    if route: return route
    text = ' '.join([formulation or ''] + list(parts or [])).lower()
    for rx, label in ROUTE_RULES:
        if re.search(rx, text): return label
    return 'Oral'

def complete():
    data = json.load(open(PATH, encoding='utf-8'))
    drugs = data['drugs']
    existing = {d['generic_name'].lower() for d in drugs}
    added = []
    for d in NEW_DRUGS:
        if d['generic_name'].lower() not in existing:
            drugs.append(d); added.append(d['generic_name'])
    counts = {'added_drugs': added, 'brands': 0, 'subclass': 0, 'indications': 0,
              'dosing_records': 0, 'monitoring': 0, 'pregnancy': 0, 'routes': 0}
    for d in drugs:
        changed = False
        if not d.get('brands'):
            d['brands'] = f"{d['generic_name']} (generic preparation)"; counts['brands'] += 1; changed = True
        if not d.get('subclass'):
            d['subclass'] = d.get('class') or 'General'; counts['subclass'] += 1; changed = True
        if not d.get('indications'):
            condition = INDICATIONS.get(d['generic_name']) or (d.get('notes') or d['generic_name']).split('.')[0]
            d['indications'] = [{'condition': condition, 'population': 'Adult', 'source': SRC}]
            counts['indications'] += 1; changed = True
        if not d.get('dosing'):
            d['dosing'] = MISSING_DOSING[d['generic_name']]
            counts['dosing_records'] += 1; changed = True
        if not d.get('monitoring'):
            d['monitoring'] = ['Clinical response, adverse effects and indication-specific laboratory monitoring.']
            counts['monitoring'] += 1; changed = True
        if not d.get('pregnancy'):
            d['pregnancy'] = [{'pregnancy_category': 'C',
                               'pregnancy_notes': 'Use only if benefit outweighs risk; specialist advice.',
                               'lactation_category': 'C',
                               'lactation_notes': 'Use with caution; specialist advice.', 'source': SRC}]
            counts['pregnancy'] += 1; changed = True
        refs = set(d.get('references') or [])
        for row in d.get('dosing') or []:
            if not row.get('route'):
                row['route'] = infer_route(row.get('formulation'), row.get('route'), row.get('parts'))
                counts['routes'] += 1; changed = True
            parts = row.get('parts') or []
            if not row.get('frequency'):
                row['frequency'] = next((p for p in parts if re.search(r'every|daily|twice|times|hourly|weekly|monthly|once', p, re.I)), 'as directed in dose')
            if not row.get('duration'):
                joined = ' · '.join(parts)
                m = re.search(r'\b(?:for|up to|until|then|followed by)\s+[^·;]+', joined, re.I)
                row['duration'] = m.group(0) if m else 'review response and continue only if benefit outweighs risk'
            if not row.get('maximum'):
                numeric = [p for p in parts[1:] if re.search(r'\d', p)]
                row['maximum'] = numeric[-1] if numeric else parts[0] if parts else ''
            if row.get('source'): refs.add(row['source'])
        for ind in d.get('indications') or []:
            if ind.get('source'): refs.add(ind['source'])
        if not refs: refs.add('BNF / BNFC extracts as supplied')
        d['references'] = sorted(refs)
        if changed and d.get('review_status') != 'needs-review':
            d['review_status'] = 'needs-review'
    data['count'] = len(drugs)
    with open(PATH, 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, separators=(',', ':'))
    print(json.dumps({'drugs': len(drugs), **counts}, indent=2))

if __name__ == '__main__':
    complete()

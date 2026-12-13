# OmniPath missing drugs list — expansion from 1,170 to 2,000 (830 drugs)

## Summary

- Existing catalogue: 1,170 drugs in `data-src/pharma.json`. This list adds exactly **830** drugs, for a total of **2,000**.
- Priority 1 (Sudan / common use / WHO Essential Medicines List): **250**. Priority 2 (common BNF): **518**. Priority 3 (broader / specialist / newer but clinically worthwhile): **62**.
- Order inside each class: priority, then alphabetical. The machine-readable version is `missing-drugs.json` with fields `generic_name`, `class`, `subclass`, `priority`.
- No repository files were edited. Formulation/strength detail for the dose calculator still needs to be added per drug when entries are created; this list is names/classes only.

## Method

1. Extracted all 1,170 existing `generic_name` values from `~/workspace/omnipath-iteration/repo/data-src/pharma.json`.
2. Generated candidates in six class batches with the Gemini helper (`gemini-flash-latest`; the respiratory/GI/GU batch was retried on `gemini-flash-lite-latest` after a dropped connection), each prompt carrying the full existing-name list and instructions: Sudan/common use first, then WHO EML, then broader BNF; INN/British names; no salt/ester variants of existing drugs; fixed-dose combinations only where that exact combination is absent and clinically important. A manual seed list of obvious gaps (TB/leprosy combinations, cephalosporin-sulbactam combinations, antiplatelet combinations, newer beta-lactam combinations) was added.
3. Normalised every candidate and every existing name (case, punctuation, parenthetical synonyms, slash alternatives, salt/ester suffixes such as hydrochloride/maleate/fumarate, synonym mapping such as acetaminophen→paracetamol and albuterol→salbutamol, and combination component order) and dropped anything matching an existing drug or another candidate. Cation identity was preserved for electrolyte salts (potassium citrate is not potassium chloride), and prodrug esters that define distinct products (tenofovir alafenamide vs disoproxil) were kept distinct.
4. Manually removed formulation/route/indication-only duplicates (e.g. mesalazine enema, vaginal preparations of existing molecules, biosimilar and indication-specific re-entries), brand names, withdrawn/obscure agents, and spelling variants that evaded matching; promoted important newer agents and demoted obscure ones; then selected all priority 1 and 2 entries plus the highest-value priority 3 entries to reach exactly 830.
5. Verified by script: count = 830, no normalised overlap with the 1,170 existing names, no internal duplicates, all priorities in {1,2,3}.

## Counts by class

| Class | Count |
|---|---:|
| Antibacterial | 73 |
| Monoclonal Antibody | 44 |
| Targeted Cancer Therapy | 44 |
| Genitourinary and Gynaecological | 37 |
| Antidiabetic | 34 |
| Gastrointestinal | 33 |
| Dermatological | 31 |
| Antiviral | 29 |
| Ophthalmic | 27 |
| Analgesic | 22 |
| Antihypertensive | 20 |
| Respiratory | 20 |
| Diagnostic Agent | 19 |
| Vitamin, Mineral and Nutrition | 19 |
| Haematological | 18 |
| Cytotoxic Drug | 17 |
| Renal and Electrolyte | 17 |
| Antimigraine | 15 |
| Antithrombotic | 15 |
| Antihistamine and Allergy | 14 |
| Antiprotozoal | 14 |
| Immunosuppressant and DMARD | 14 |
| Antidepressant | 12 |
| Antidote and Chelator | 12 |
| ENT and Oral | 12 |
| Antianaemic and Iron | 11 |
| Antifungal | 11 |
| Lipid-Modifying Drug | 11 |
| Neurological | 11 |
| NSAID | 11 |
| Anaesthetic and Neuromuscular | 10 |
| Bone Modulating Agent | 10 |
| Cardiovascular | 10 |
| Hypnotic | 10 |
| Intravenous Fluid and Dialysis | 10 |
| Antiseptic | 9 |
| Vaccine | 9 |
| Antipsychotic | 8 |
| Endocrine Cancer Therapy | 8 |
| Pituitary and Hypothalamic Hormone | 8 |
| Antiemetic | 7 |
| Muscle Relaxant | 7 |
| Medical Gas | 6 |
| Anthelmintic | 5 |
| Antiarrhythmic | 5 |
| Antiparkinsonian | 5 |
| Immunoglobulin and Antitoxin | 5 |
| Antiepileptic | 4 |
| Ectoparasiticide | 4 |
| Haemostatic | 4 |
| Anti-gout Drug | 3 |
| Anti-Obesity Drug | 3 |
| Antianginal | 3 |
| Anxiolytic | 3 |
| Cancer Supportive Care | 3 |
| Diuretic | 2 |
| Endocrine | 1 |
| Miscellaneous | 1 |
| **Total** | **830** |

## Drugs by class

### Anaesthetic and Neuromuscular (10)

_Missing local anaesthetics (procaine, benzocaine, tetracaine, mepivacaine, chloroprocaine, cinchocaine, oxybuprocaine), mivacurium, remimazolam and neostigmine-glycopyrronium._

- Procaine — Amino Ester Local Anaesthetic (P1)
- Benzocaine — Topical Local Anaesthetic (P2)
- Chloroprocaine — Amino Ester Local Anaesthetic (P2)
- Cinchocaine — Amino Amide Local Anaesthetic (P2)
- Mepivacaine — Amino Amide Local Anaesthetic (P2)
- Mivacurium — Non-Depolarising Neuromuscular Blocker (P2)
- Neostigmine with Glycopyrronium — Anticholinesterase and Antimuscarinic Combination (P2)
- Oxybuprocaine — Topical Local Anaesthetic (P2)
- Remimazolam — Intravenous Anaesthetic (P2)
- Tetracaine — Amino Ester Local Anaesthetic (P2)

### Analgesic (22)

_Paracetamol-opioid combinations and missing opioids (dihydrocodeine, diamorphine, pentazocine, nalbuphine, nefopam, tapentadol) for pain-ladder completeness._

- Diamorphine — Opioid Analgesic (P1)
- Dihydrocodeine — Opioid Analgesic (P1)
- Hydrocodone — Opioid Analgesic (P1)
- Nalbuphine — Opioid Analgesic (P1)
- Nefopam — Non-Opioid Centrally Acting Analgesic (P1)
- Paracetamol with Codeine — Non-Opioid and Opioid Analgesic Combination (P1)
- Paracetamol with Dihydrocodeine — Non-Opioid and Opioid Analgesic Combination (P1)
- Paracetamol with Hydrocodone — Non-Opioid and Opioid Analgesic Combination (P1)
- Paracetamol with Oxycodone — Non-Opioid and Opioid Analgesic Combination (P1)
- Paracetamol with Tramadol — Non-Opioid and Opioid Analgesic Combination (P1)
- Pentazocine — Opioid Analgesic (P1)
- Alfentanil — Synthetic Opioid Analgesic (P2)
- Butorphanol — Opioid Analgesic (P2)
- Codeine with Ibuprofen — NSAID and Opioid Analgesic Combination (P2)
- Meptazinol — Opioid Analgesic (P2)
- Oxycodone with Naloxone — Opioid and Opioid Antagonist Combination (P2)
- Oxymorphone — Opioid Analgesic (P2)
- Sufentanil — Synthetic Opioid Analgesic (P2)
- Tapentadol — Opioid Analgesic (P2)
- Tramadol with Dexketoprofen — NSAID and Opioid Analgesic Combination (P2)
- Ziconotide — N-Type Calcium Channel Blocker (P2)
- Levorphanol — Opioid Analgesic (P3)

### Anthelmintic (5)

_Schistosomiasis and soil-transmitted helminths relevant to Sudan (oxamniquine, metrifonate, levamisole, piperazine), plus tribendimidine._

- Levamisole — Imidazothiazole (P1)
- Metrifonate — Organophosphate (P1)
- Oxamniquine — Tetrahydroquinoline (P1)
- Piperazine — Piperazine derivative (P1)
- Tribendimidine — Diamidine derivative (P3)

### Anti-gout Drug (3)

_Probenecid, pegloticase and dotinurad; allopurinol/febuxostat/colchicine already exist._

- Probenecid — Uricosuric (P1)
- Pegloticase — Recombinant Urate Oxidase (P2)
- Dotinurad — URAT1 Inhibitor (P3)

### Anti-Obesity Drug (3)

_Phentermine-based therapy and setmelanotide; GLP-1 agents already exist._

- Phentermine — Centrally Acting Sympathomimetic (P2)
- Phentermine with Topiramate — Centrally Acting Combination (P2)
- Setmelanotide — Melanocortin-4 Receptor Agonist (P2)

### Antianaemic and Iron (11)

_Anaemia of CKD and sickle-cell/thalassaemia therapies (HIF stabilisers, luspatercept, voxelotor, crizanlizumab) and iron preparations (ferric maltol, ferumoxytol, sodium feredetate, iron polymaltose is under Nutrition)._

- Crizanlizumab — P-selectin Inhibitor (P2)
- Daprodustat — HIF Prolyl Hydroxylase Inhibitor (P2)
- Epoetin Beta — Erythropoiesis-stimulating Agent (P2)
- Ferric Maltol — Oral Iron Preparation (P2)
- Ferumoxytol — Intravenous Iron Preparation (P2)
- Luspatercept — Erythroid Maturation Agent (P2)
- Roxadustat — HIF Prolyl Hydroxylase Inhibitor (P2)
- Sodium Feredetate — Oral Iron Preparation (P2)
- Vadadustat — HIF Prolyl Hydroxylase Inhibitor (P2)
- Voxelotor — Haemoglobin S Polymerisation Inhibitor (P2)
- Enarodustat — HIF Prolyl Hydroxylase Inhibitor (P3)

### Antianginal (3)

_Trimetazidine (commonly used in Sudan/East Africa), molsidomine and amyl nitrite._

- Trimetazidine — Metabolic Agent (P1)
- Amyl Nitrite — Nitrate (P2)
- Molsidomine — Nitric Oxide Donor (P2)

### Antiarrhythmic (5)

_Quinidine (still relevant where newer agents are unavailable), mexiletine, dofetilide, ibutilide and landiolol._

- Quinidine — Class Ia Antiarrhythmic (P1)
- Dofetilide — Class III Antiarrhythmic (P2)
- Ibutilide — Class III Antiarrhythmic (P2)
- Landiolol — Beta-adrenoceptor Blocker (P2)
- Mexiletine — Class Ib Antiarrhythmic (P2)

### Antibacterial (73)

_Sudan sepsis/pneumonia/TB/leprosy burden first: TB and leprosy fixed-dose combinations, cloxacillin/oxacillin, ampicillin-sulbactam, cefoperazone-sulbactam and ceftriaxone-sulbactam (widely used in Sudan/East Africa), then resistant Gram-negative cover (ceftazidime-avibactam, ceftolozane-tazobactam, cefiderocol, new carbapenem combinations) and common oral agents missing from the catalogue._

- Ampicillin with Sulbactam — Penicillin with beta-lactamase inhibitor (P1)
- Capreomycin — Polypeptide (P1)
- Cefadroxil — Cephalosporin (P1)
- Cefoperazone with Sulbactam — Cephalosporin with beta-lactamase inhibitor (P1)
- Ceftazidime with Avibactam — Cephalosporin with beta-lactamase inhibitor (P1)
- Clofazimine with Dapsone and Rifampicin — Leprosy MDT (P1)
- Cloxacillin — Penicillin (P1)
- Kanamycin — Aminoglycoside (P1)
- Oxacillin — Penicillin (P1)
- Polymyxin B — Polymyxin (P1)
- Procaine Benzylpenicillin — Penicillin (P1)
- Prothionamide — Antitubercular (P1)
- Rifampicin with Isoniazid — Antitubercular combination (P1)
- Rifampicin with Isoniazid and Ethambutol — Antituberculous combination (P1)
- Rifampicin with Isoniazid and Pyrazinamide — Antitubercular combination (P1)
- Rifampicin with Isoniazid, Pyrazinamide and Ethambutol — Antitubercular combination (P1)
- Rifaximin — Rifamycin (P1)
- Spectinomycin — Aminocyclitol (P1)
- Spiramycin — Macrolide (P1)
- Sulfadiazine — Sulfonamide (P1)
- Terizidone — Antitubercular (P1)
- Aztreonam with Avibactam — Monobactam combination (P2)
- Bacitracin — Polypeptide (P2)
- Cefaclor — Cephalosporin (P2)
- Cefdinir — Cephalosporin (P2)
- Cefepime with Enmetazobactam — Cephalosporin with beta-lactamase inhibitor (P2)
- Cefiderocol — Siderophore cephalosporin (P2)
- Cefoperazone — Cephalosporin (P2)
- Cefpirome — Cephalosporin (P2)
- Cefpodoxime — Cephalosporin (P2)
- Ceftibuten — Cephalosporin (P2)
- Ceftobiprole — Cephalosporin (P2)
- Ceftolozane with Tazobactam — Cephalosporin with beta-lactamase inhibitor (P2)
- Ceftriaxone with Sulbactam — Cephalosporin combination (P2)
- Chloramphenicol with Dexamethasone — Eye/ear combination (P2)
- Dalbavancin — Lipoglycopeptide (P2)
- Dapsone with Rifampicin — Leprosy combination (P2)
- Delafloxacin — Fluoroquinolone (P2)
- Doripenem — Carbapenem (P2)
- Eravacycline — Glycylcycline (P2)
- Ethambutol with Isoniazid — Antituberculous combination (P2)
- Fidaxomicin — Macrocyclic (P2)
- Framycetin — Aminoglycoside (P2)
- Gemifloxacin — Fluoroquinolone (P2)
- Imipenem with Cilastatin and Relebactam — Carbapenem with beta-lactamase inhibitor (P2)
- Lefamulin — Pleuromutilin (P2)
- Lincomycin — Lincosamide (P2)
- Meropenem with Vaborbactam — Carbapenem with beta-lactamase inhibitor (P2)
- Neomycin — Aminoglycoside (P2)
- Norfloxacin — Fluoroquinolone (P2)
- Omadacycline — Aminomethylcycline (P2)
- Oritavancin — Lipoglycopeptide (P2)
- Piperacillin — Penicillin (P2)
- Pivmecillinam — Penicillin (P2)
- Plazomicin — Aminoglycoside (P2)
- Quinupristin with Dalfopristin — Streptogramin (P2)
- Retapamulin — Topical pleuromutilin (P2)
- Roxithromycin — Macrolide (P2)
- Sultamicillin — Penicillin with beta-lactamase inhibitor (P2)
- Tedizolid — Oxazolidinone (P2)
- Telavancin — Lipoglycopeptide (P2)
- Thioacetazone — Antitubercular (P2)
- Ticarcillin with Clavulanic Acid — Penicillin with beta-lactamase inhibitor (P2)
- Amoxicillin with Sulbactam — Penicillin with Beta-lactamase Inhibitor (P3)
- Besifloxacin — Fluoroquinolone (P3)
- Biapenem — Carbapenem (P3)
- Cefoxitin — Cephamycin (P3)
- Methenamine Hippurate — Urinary antibacterial (P3)
- Nalidixic Acid — Quinolone (P3)
- Oxytetracycline — Tetracycline (P3)
- Ozenoxacin — Quinolone (P3)
- Sarecycline — Tetracycline (P3)
- Sulfamethoxazole — Sulfonamide (P3)

### Antidepressant (12)

_Desipramine/tianeptine and newer agents (esketamine, brexanolone, zuranolone, gepirone, dextromethorphan-bupropion, vilazodone, desvenlafaxine)._

- Desipramine — Tricyclic Antidepressant (P1)
- Tianeptine — Atypical Antidepressant (P1)
- Brexanolone — Neuroactive Steroid (P2)
- Desvenlafaxine — Serotonin-Noradrenaline Reuptake Inhibitor (P2)
- Dextromethorphan with Bupropion — NMDA Receptor Antagonist Combination (P2)
- Esketamine — NMDA Receptor Antagonist (P2)
- Gepirone — Serotonin 5-HT1A Receptor Agonist (P2)
- Milnacipran — Serotonin-Noradrenaline Reuptake Inhibitor (P2)
- Reboxetine — Noradrenaline Reuptake Inhibitor (P2)
- Vilazodone — Serotonin Partial Agonist and Reuptake Inhibitor (P2)
- Zuranolone — Neuroactive Steroid (P2)
- Levomilnacipran — Serotonin-Noradrenaline Reuptake Inhibitor (P3)

### Antidiabetic (34)

_Glibenclamide and metformin fixed-dose combinations first (Sudan/common use), then missing DPP-4/SGLT2 agents, insulin combinations and weekly insulin icodec, sotagliflozin and teplizumab._

- Glibenclamide — Sulfonylurea (P1)
- Glibenclamide with Metformin — Sulfonylurea and Biguanide Combination (P1)
- Gliclazide with Metformin — Sulfonylurea and Biguanide Combination (P1)
- Glimepiride with Metformin — Sulfonylurea and Biguanide Combination (P1)
- Metformin with Dapagliflozin — SGLT2 Inhibitor and Biguanide Combination (P1)
- Metformin with Empagliflozin — SGLT2 Inhibitor and Biguanide Combination (P1)
- Metformin with Linagliptin — DPP-4 Inhibitor and Biguanide Combination (P1)
- Metformin with Sitagliptin — DPP-4 Inhibitor and Biguanide Combination (P1)
- Metformin with Vildagliptin — DPP-4 Inhibitor and Biguanide Combination (P1)
- Alogliptin — DPP-4 Inhibitor (P2)
- Alogliptin with Pioglitazone — DPP-4 Inhibitor and Thiazolidinedione Combination (P2)
- Bexagliflozin — SGLT2 Inhibitor (P2)
- Dapagliflozin with Saxagliptin — SGLT2 Inhibitor and DPP-4 Inhibitor Combination (P2)
- Empagliflozin with Linagliptin — SGLT2 Inhibitor and DPP-4 Inhibitor Combination (P2)
- Ertugliflozin — SGLT2 Inhibitor (P2)
- Ertugliflozin with Metformin — SGLT2 Inhibitor and Biguanide Combination (P2)
- Ertugliflozin with Sitagliptin — SGLT2 Inhibitor and DPP-4 Inhibitor Combination (P2)
- Glimepiride with Pioglitazone — Sulfonylurea and Thiazolidinedione Combination (P2)
- Glipizide with Metformin — Sulfonylurea and Biguanide Combination (P2)
- Imeglimin — Glimin (P2)
- Insulin Aspart Protamine with Insulin Aspart — Intermediate and Rapid-acting Insulin Combination (P2)
- Insulin Degludec with Insulin Aspart — Basal-bolus Insulin Combination (P2)
- Insulin Degludec with Liraglutide — Long-acting Insulin and GLP-1 Agonist Combination (P2)
- Insulin Glargine with Lixisenatide — Long-acting Insulin and GLP-1 Agonist Combination (P2)
- Insulin Icodec — Once-weekly Basal Insulin (P2)
- Insulin Lispro Protamine with Insulin Lispro — Intermediate and Rapid-acting Insulin Combination (P2)
- Lixisenatide — GLP-1 Receptor Agonist (P2)
- Metformin with Alogliptin — DPP-4 Inhibitor and Biguanide Combination (P2)
- Metformin with Canagliflozin — SGLT2 Inhibitor and Biguanide Combination (P2)
- Metformin with Pioglitazone — Thiazolidinedione and Biguanide Combination (P2)
- Metformin with Saxagliptin — DPP-4 Inhibitor and Biguanide Combination (P2)
- Pramlintide — Amylin Analogue (P2)
- Sotagliflozin — Dual SGLT1 and SGLT2 Inhibitor (P2)
- Teplizumab — Anti-CD3 Monoclonal Antibody (P2)

### Antidote and Chelator (12)

_Obidoxime, succimer, unithiol, prussian blue, sodium nitrite, sodium calcium edetate, digoxin antibody fragments, ethanol/physostigmine, dicobalt edetate, silibinin and dexrazoxane._

- Dexrazoxane — Cardioprotective and Extravasation Agent (P1)
- Digoxin-Specific Antibody Fragments — Neutralising antibody fragment (P1)
- Ethanol (Antidote) — Toxic alcohol competitive inhibitor (P1)
- Obidoxime — Cholinesterase reactivator (P1)
- Physostigmine — Anticholinergic toxidrome antidote (P1)
- Prussian Blue — Thallium and caesium binder (P1)
- Sodium Calcium Edetate — Lead chelating agent (P1)
- Sodium Nitrite — Cyanide antidote (P1)
- Succimer — Heavy metal chelator (P1)
- Unithiol — Heavy metal chelator (P1)
- Dicobalt Edetate — Cyanide chelator (P2)
- Silibinin — Amanita phalloides hepatoprotective agent (P2)

### Antiemetic (7)

_Dimenhydrinate and cinnarizine-dimenhydrinate, missing 5-HT3/NK1 agents, dronabinol and trimethobenzamide._

- Dimenhydrinate — H1 Receptor Antagonist (P1)
- Cinnarizine with Dimenhydrinate — Antihistamine and Calcium Channel Blocker Combination (P2)
- Dolasetron — 5-HT3 Receptor Antagonist (P2)
- Rolapitant — Neurokinin-1 Receptor Antagonist (P2)
- Tropisetron — 5-HT3 Receptor Antagonist (P2)
- Dronabinol — Cannabinoid Receptor Agonist (P3)
- Trimethobenzamide — Dopamine Antagonist Antiemetic (P3)

### Antiepileptic (4)

_Cenobamate, fenfluramine, ganaxolone and sulthiame; first-line antiepileptics already exist._

- Cenobamate — Sodium Channel Blocker (P2)
- Fenfluramine — Serotonin Releasing Agent (P2)
- Ganaxolone — Neuroactive Steroid (P2)
- Sulthiame — Carbonic Anhydrase Inhibitor (P3)

### Antifungal (11)

_Natamycin (fungal keratitis, relevant in agricultural settings) first, then common topical imidazoles/allylamines and newer systemic agents (rezafungin, ibrexafungerp, oteseconazole)._

- Natamycin — Polyene (P1)
- Ciclopirox — Pyridone (P2)
- Econazole — Imidazole (P2)
- Ibrexafungerp — Triterpenoid (P2)
- Oteseconazole — Tetrazole (P2)
- Rezafungin — Echinocandin (P2)
- Tavaborole — Oxaborole (P2)
- Butenafine — Benzylamine (P3)
- Luliconazole — Imidazole (P3)
- Naftifine — Allylamine (P3)
- Sertaconazole — Imidazole (Topical) (P3)

### Antihistamine and Allergy (14)

_Dexchlorpheniramine/pheniramine and other missing antihistamines, zafirlukast, and hereditary-angioedema agents (ecallantide, donidalorsen)._

- Dexchlorpheniramine — First-Generation H1 Antagonist (P1)
- Pheniramine — First-Generation H1 Antagonist (P1)
- Antazoline — First-Generation H1 Antagonist (P2)
- Bepotastine — Second-Generation H1 Antagonist (P2)
- Brompheniramine — First-Generation H1 Antagonist (P2)
- Dimetindene — First-Generation H1 Antagonist (P2)
- Doxylamine — First-Generation H1 Antagonist (P2)
- Epinastine — Second-Generation H1 Antagonist (P2)
- Lodoxamide — Mast Cell Stabiliser (P2)
- Mequitazine — First-Generation H1 Antagonist (P2)
- Triprolidine — First-Generation H1 Antagonist (P2)
- Zafirlukast — Leukotriene Receptor Antagonist (P2)
- Donidalorsen — Prekallikrein-Targeting Antisense (P3)
- Ecallantide — Plasma Kallikrein Inhibitor (P3)

### Antihypertensive (20)

_Hypertension is a leading Sudan NCD burden: prazosin, minoxidil, reserpine, nicardipine, phentolamine and widely used fixed-dose combinations (amlodipine-based, ramipril/bisoprolol with thiazide), then newer agents (finerenone, clevidipine)._

- Amlodipine with Bisoprolol — Beta-blocker and Calcium Channel Blocker Combination (P1)
- Amlodipine with Perindopril — ACE Inhibitor and Calcium Channel Blocker Combination (P1)
- Bisoprolol with Hydrochlorothiazide — Beta-blocker and Diuretic Combination (P1)
- Minoxidil — Vasodilator (P1)
- Nicardipine — Calcium Channel Blocker (P1)
- Phentolamine — Alpha-adrenoceptor Blocker (P1)
- Prazosin — Alpha-adrenoceptor Blocker (P1)
- Ramipril with Hydrochlorothiazide — ACE Inhibitor and Diuretic Combination (P1)
- Reserpine — Centrally Acting Antihypertensive (P1)
- Amlodipine with Benazepril — ACE Inhibitor and Calcium Channel Blocker Combination (P2)
- Amlodipine with Indapamide and Perindopril — Multiple Antihypertensive Combination (P2)
- Amlodipine with Telmisartan — Angiotensin Receptor Blocker and Calcium Channel Blocker Combination (P2)
- Benazepril — ACE Inhibitor (P2)
- Candesartan with Hydrochlorothiazide — Angiotensin Receptor Blocker and Diuretic Combination (P2)
- Clevidipine — Calcium Channel Blocker (P2)
- Finerenone — Mineralocorticoid Receptor Antagonist (P2)
- Nadolol — Beta-adrenoceptor Blocker (P2)
- Betaxolol — Beta-adrenoceptor Blocker (P3)
- Carteolol — Beta-adrenoceptor Blocker (P3)
- Fimasartan — Angiotensin Receptor Blocker (P3)

### Antimigraine (15)

_Ergotamine/dihydroergotamine, missing triptans, gepants, ditan and CGRP monoclonal antibodies._

- Dihydroergotamine — Ergot Alkaloid (P1)
- Ergotamine — Ergot Alkaloid (P1)
- Almotriptan — Triptan (P2)
- Atogepant — Calcitonin Gene-Related Peptide Receptor Antagonist (P2)
- Eletriptan — Triptan (P2)
- Eptinezumab — Anti-CGRP Monoclonal Antibody (P2)
- Erenumab — Anti-CGRP Monoclonal Antibody (P2)
- Fremanezumab — Anti-CGRP Monoclonal Antibody (P2)
- Frovatriptan — Triptan (P2)
- Galcanezumab — Anti-CGRP Monoclonal Antibody (P2)
- Lasmiditan — Ditan (P2)
- Naratriptan — Triptan (P2)
- Rimegepant — Calcitonin Gene-Related Peptide Receptor Antagonist (P2)
- Ubrogepant — Calcitonin Gene-Related Peptide Receptor Antagonist (P2)
- Zavegepant — Calcitonin Gene-Related Peptide Receptor Antagonist (P2)

### Antiparkinsonian (5)

_Levodopa and levodopa-carbidopa-entacapone, biperiden, piribedil and istradefylline._

- Biperiden — Anticholinergic (P1)
- Levodopa — Dopamine Precursor (P1)
- Piribedil — Dopamine Receptor Agonist (P1)
- Levodopa with Carbidopa and Entacapone — Dopamine Precursor Combination (P2)
- Istradefylline — Adenosine A2A Receptor Antagonist (P3)

### Antiprotozoal (14)

_Malaria and neglected tropical disease priority for Sudan: artemether/artemisinin components, pyronaridine-artesunate, proguanil/pyrimethamine/atovaquone components, leishmaniasis/sleeping-sickness/Chagas drugs (fexinidazole, eflornithine, benznidazole, nifurtimox) and nitroimidazoles (secnidazole, ornidazole)._

- Artemether — Artemisinin derivative (P1)
- Artemisinin — Sesquiterpene lactone (P1)
- Atovaquone — Hydroxynaphthoquinone (P1)
- Benznidazole — 2-Nitroimidazole (P1)
- Eflornithine — Ornithine decarboxylase inhibitor (P1)
- Fexinidazole — 2-Nitroimidazole (P1)
- Nifurtimox — 5-Nitrofuran (P1)
- Ornidazole — 5-Nitroimidazole (P1)
- Proguanil — Biguanide (P1)
- Pyrimethamine — Diaminopyrimidine (P1)
- Pyronaridine with Artesunate — Artemisinin-based combination therapy (P1)
- Secnidazole — 5-Nitroimidazole (P1)
- Piperaquine — Bisquinoline (P2)
- Pyronaridine — Mannich base (P2)

### Antipsychotic (8)

_Perphenazine/droperidol and newer atypicals (brexpiprazole, cariprazine, lumateperone, pimavanserin, iloperidone, loxapine); most established antipsychotics already exist._

- Droperidol — Butyrophenone Antipsychotic (P1)
- Perphenazine — Typical Antipsychotic (Phenothiazine) (P1)
- Brexpiprazole — Atypical Antipsychotic (P2)
- Cariprazine — Atypical Antipsychotic (P2)
- Lumateperone — Atypical Antipsychotic (P2)
- Pimavanserin — 5-HT2A Inverse Agonist (P2)
- Iloperidone — Atypical Antipsychotic (P3)
- Loxapine — Dibenzoxazepine (P3)

### Antiseptic (9)

_Hydrogen peroxide, potassium permanganate, acriflavine, benzalkonium/cetylpyridinium chloride, silver nitrate, sodium hypochlorite, dequalinium and polyhexanide._

- Acriflavine — Acridine antiseptic (P1)
- Benzalkonium Chloride — Quaternary ammonium antiseptic (P1)
- Cetylpyridinium Chloride — Quaternary ammonium antiseptic (P1)
- Hydrogen Peroxide — Oxidising antiseptic (P1)
- Potassium Permanganate — Oxidising antiseptic (P1)
- Silver Nitrate — Topical silver salt (P1)
- Sodium Hypochlorite — Chlorinating antiseptic (P1)
- Dequalinium Chloride — Quaternary quinolinium antiseptic (P2)
- Polyhexanide — Biguanide antiseptic (P2)

### Antithrombotic (15)

_Dual-antiplatelet combinations (clopidogrel/aspirin, ticagrelor/aspirin, prasugrel/aspirin), urokinase, LMWHs used regionally (nadroparin, bemiparin, reviparin, certoparin) and newer/specialist agents._

- Clopidogrel with Aspirin — Antiplatelet combination (P1)
- Urokinase — Plasminogen Activator (P1)
- Abciximab — Glycoprotein IIb/IIIa Inhibitor (P2)
- Anagrelide — Phosphodiesterase Inhibitor (P2)
- Bemiparin — Low Molecular Weight Heparin (P2)
- Defibrotide — Oligonucleotide Mixture (P2)
- Nadroparin — Low Molecular Weight Heparin (P2)
- Reteplase — Recombinant Plasminogen Activator (P2)
- Reviparin — Low Molecular Weight Heparin (P2)
- Ticagrelor with Aspirin — Antiplatelet combination (P2)
- Ticlopidine — P2Y12 Inhibitor (P2)
- Vorapaxar — PAR-1 Antagonist (P2)
- Betrixaban — Factor Xa inhibitor (P3)
- Certoparin — Low molecular weight heparin (P3)
- Prasugrel with Aspirin — Antiplatelet combination (P3)

### Antiviral (29)

_HIV fixed-dose combinations used in Sudan programmes (tenofovir/lamivudine, dolutegravir/lamivudine, abacavir/lamivudine), hepatitis C curative combinations (sofosbuvir-based), then newer HIV/HCV/CMV/influenza/COVID/mpox agents._

- Abacavir with Lamivudine — Antiretroviral combination (P1)
- Daclatasvir — Direct-acting antiviral (NS5A inhibitor) (P1)
- Dolutegravir with Lamivudine — Antiretroviral combination (P1)
- Ledipasvir with Sofosbuvir — Direct-acting antiviral combination (P1)
- Sofosbuvir — Direct-acting antiviral (NS5B inhibitor) (P1)
- Stavudine — Nucleoside reverse transcriptase inhibitor (P1)
- Tecovirimat — Orthopoxvirus VP37 inhibitor (P1)
- Tenofovir Alafenamide with Emtricitabine — Antiretroviral combination (P1)
- Tenofovir Disoproxil with Emtricitabine — Antiretroviral combination (P1)
- Tenofovir Disoproxil with Lamivudine — Antiretroviral combination (P1)
- Zidovudine with Lamivudine — Antiretroviral combination (P1)
- Brincidofovir — Lipid-conjugate nucleotide analogue (P2)
- Cabotegravir with Rilpivirine — Antiretroviral combination (P2)
- Dolutegravir with Rilpivirine — Antiretroviral combination (P2)
- Ensitrelvir — 3C-like protease inhibitor (P2)
- Etravirine — Non-nucleoside reverse transcriptase inhibitor (P2)
- Favipiravir — RNA-dependent RNA polymerase inhibitor (P2)
- Fostemsavir — Attachment inhibitor (P2)
- Grazoprevir with Elbasvir — Direct-acting antiviral combination (P2)
- Laninamivir — Neuraminidase inhibitor (P2)
- Lenacapavir — Capsid inhibitor (P2)
- Letermovir — CMV terminase inhibitor (P2)
- Maribavir — CMV kinase inhibitor (P2)
- Molnupiravir — Ribonucleoside analogue (P2)
- Ombitasvir with Paritaprevir and Ritonavir — Direct-acting antiviral combination (P2)
- Peramivir — Neuraminidase inhibitor (P2)
- Sofosbuvir with Velpatasvir and Voxilaprevir — Direct-acting antiviral combination (P2)
- Trifluridine — Nucleoside analogue (P2)
- Brivudine — Nucleoside analogue (P3)

### Anxiolytic (3)

_Bromazepam, clorazepate and oxazepam; other benzodiazepines already exist._

- Bromazepam — Benzodiazepine (P1)
- Clorazepate — Benzodiazepine (P1)
- Oxazepam — Benzodiazepine (P1)

### Bone Modulating Agent (10)

_Teriparatide/abaloparatide/romosozumab, missing bisphosphonates and calcimimetics for osteoporosis and CKD-mineral bone disease._

- Teriparatide — Recombinant Human Parathyroid Hormone (P1)
- Abaloparatide — PTHrP Analogue (P2)
- Bazedoxifene — Selective Estrogen Receptor Modulator (P2)
- Clodronate Disodium — Bisphosphonate (P2)
- Etelcalcetide — Calcium-sensing Receptor Agonist (P2)
- Etidronate Disodium — Bisphosphonate (P2)
- Ibandronic Acid — Bisphosphonate (P2)
- Romosozumab — Sclerostin Inhibitor (P2)
- Strontium Ranelate — Dual Action Bone Agent (P2)
- Evocalcet — Calcium-sensing Receptor Agonist (P3)

### Cancer Supportive Care (3)

_Amifostine, palifermin and sargramostim._

- Amifostine — Cytoprotective Agent (P2)
- Palifermin — Keratinocyte Growth Factor (P2)
- Sargramostim — Granulocyte-Macrophage CSF (P2)

### Cardiovascular (10)

_Heart-failure, shock, pulmonary-hypertension and cardiomyopathy agents missing from the catalogue (vericiguat, levosimendan, treprostinil, sotatercept, mavacamten, angiotensin II, droxidopa)._

- Papaverine — Non-selective Vasodilator (P1)
- Amlodipine with Atorvastatin — Statin and Calcium Channel Blocker Combination (P2)
- Angiotensin II — Renin-angiotensin System Agonist (P2)
- Droxidopa — Noradrenaline Precursor (P2)
- Enoximone — Phosphodiesterase-3 Inhibitor (P2)
- Levosimendan — Calcium Sensitiser (P2)
- Mavacamten — Cardiac Myosin Inhibitor (P2)
- Sotatercept — Activin Signalling Inhibitor (P2)
- Treprostinil — Prostacyclin Analogue (P2)
- Vericiguat — Soluble Guanylate Cyclase Stimulator (P2)

### Cytotoxic Drug (17)

_Azacitidine/decitabine/bendamustine/arsenic trioxide first, then other missing cytotoxics for regimen completeness._

- Arsenic Trioxide — Antineoplastic Agent (P1)
- Azacitidine — Antimetabolite (P1)
- Bendamustine — Alkylating Agent (P1)
- Decitabine — Antimetabolite (P1)
- Amsacrine — Topoisomerase II Inhibitor (P2)
- Chlormethine — Alkylating Agent (P2)
- Clofarabine — Antimetabolite (P2)
- Crisantaspase — Asparagine Depleting Enzyme (P2)
- Eribulin — Microtubule Inhibitor (P2)
- Estramustine — Alkylating Agent (P2)
- Pegaspargase — Asparagine Depleting Enzyme (P2)
- Pentostatin — Antimetabolite (P2)
- Streptozocin — Alkylating Agent (P2)
- Tegafur with Gimeracil and Oteracil — Antimetabolite (P2)
- Teniposide — Topoisomerase II Inhibitor (P2)
- Trifluridine with Tipiracil — Antimetabolite (P2)
- Lurbinectedin — Alkylating Agent (P3)

### Dermatological (31)

_Emollients and common topicals (calamine, zinc oxide, urea, coal tar, dithranol, ichthammol), missing topical corticosteroid molecules, and newer eczema/psoriasis/acne agents. Formulation-only variants of existing molecules were excluded._

- Calamine — Mild astringent antipruritic (P1)
- Cetomacrogol — Non-ionic surfactant emollient (P1)
- Clobetasone — Moderate potency topical corticosteroid (P1)
- Coal Tar — Keratolytic antipsoriatic (P1)
- Dithranol — Hydroxyanthrone antipsoriatic (P1)
- Emulsifying Wax — Emollient base (P1)
- Fluocinolone Acetonide — Potent topical corticosteroid (P1)
- Ichthammol — Anti-inflammatory keratolytic (P1)
- Lanolin — Emollient (P1)
- Podophyllum Resin — Topical antimitotic for warts (P1)
- Urea — Keratolytic and hydrating emollient (P1)
- White Soft Paraffin — Occlusive emollient (P1)
- Zinc Oxide — Soothing barrier agent (P1)
- Alclometasone — Moderate potency topical corticosteroid (P2)
- Alitretinoin — Systemic and topical retinoid (P2)
- Allantoin — Keratolytic skin protectant (P2)
- Collagenase — Enzymatic debriding agent (P2)
- Crisaborole — Topical phosphodiesterase-4 inhibitor (P2)
- Desoximetasone — Potent topical corticosteroid (P2)
- Diflucortolone — Potent topical corticosteroid (P2)
- Flumetasone — Moderate potency topical corticosteroid (P2)
- Fluocinonide — Potent topical corticosteroid (P2)
- Halobetasol — Very potent topical corticosteroid (P2)
- Medical Honey — Osmotic antibacterial wound dressing (P2)
- Methoxsalen — Psoralen photosensitiser (P2)
- Tacalcitol — Topical vitamin D3 analogue (P2)
- Tapinarof — Aryl hydrocarbon receptor agonist (P2)
- Tazarotene — Topical retinoid (P2)
- Tirbanibulin — Synthetic tubulin inhibitor (P2)
- Trifarotene — Topical retinoid (P2)
- Becaplermin — Platelet-derived growth factor (P3)

### Diagnostic Agent (19)

_Iodinated and gadolinium contrast media, barium sulfate, carbon-13 urea, tuberculin PPD, indocyanine green and other diagnostic agents; included for BNF completeness, lowest clinical priority as a group._

- Barium Sulfate — Radiopaque gastrointestinal contrast (P1)
- Carbon-13 Urea — Helicobacter pylori breath test agent (P1)
- Gadobutrol — Macrocyclic gadolinium MRI contrast (P1)
- Gadoteric Acid — Macrocyclic gadolinium MRI contrast (P1)
- Iodixanol — Iso-osmolar dimeric iodinated contrast (P1)
- Iohexol — Non-ionic monomeric iodinated contrast (P1)
- Iopamidol — Non-ionic monomeric iodinated contrast (P1)
- Iopromide — Non-ionic monomeric iodinated contrast (P1)
- Tuberculin Purified Protein Derivative (PPD) — Mycobacterial skin test antigen (P1)
- Gadoteridol — Non-ionic macrocyclic gadolinium contrast (P2)
- Indigo Carmine — Surgical visualisation dye (P2)
- Indocyanine Green — Fluorescent ophthalmic dye (P2)
- Iomeprol — Non-ionic monomeric iodinated contrast (P2)
- Ioversol — Non-ionic monomeric iodinated contrast (P2)
- Isosulfan Blue — Lymphatic mapping dye (P2)
- Metaiodobenzylguanidine — Radiopharmaceutical imaging agent (P2)
- Patent Blue V — Lymph node localization dye (P2)
- Regadenoson — Coronary vasodilator stress agent (P2)
- Thyrotropin Alfa — Recombinant human TSH (P2)

### Diuretic (2)

_Ethacrynic acid (sulfonamide-allergy alternative) and canrenoate; most other diuretics already exist._

- Ethacrynic Acid — Loop Diuretic (P1)
- Canrenoate Potassium — Aldosterone Antagonist (P2)

### Ectoparasiticide (4)

_Scabies/lice common-use topicals missing from the catalogue._

- Crotamiton — Antipruritic scabicide (P1)
- Sulfur (Topical) — Topical scabicide (P1)
- Dimeticone — Pediculicide (P2)
- Spinosad — Nicotinic acetylcholine receptor modulator (P2)

### Endocrine (1)

_Osilodrostat for Cushing syndrome; most thyroid/adrenal drugs already exist._

- Osilodrostat — 11-beta-hydroxylase Inhibitor (P2)

### Endocrine Cancer Therapy (8)

_Abiraterone/enzalutamide/bicalutamide/apalutamide/darolutamide and other missing hormonal cancer therapies._

- Abiraterone — Androgen Biosynthesis Inhibitor (P1)
- Bicalutamide — Androgen Receptor Antagonist (P1)
- Enzalutamide — Androgen Receptor Antagonist (P1)
- Megestrol — Progestogen (P1)
- Apalutamide — Androgen Receptor Antagonist (P2)
- Darolutamide — Androgen Receptor Antagonist (P2)
- Flutamide — Androgen Receptor Antagonist (P2)
- Toremifene — Selective Estrogen Receptor Modulator (P2)

### ENT and Oral (12)

_Benzydamine, sodium fluoride, pseudoephedrine, aluminium acetate and ear/oral preparations missing from the catalogue._

- Aluminium Acetate — Astringent otic solution (P1)
- Benzydamine — Locally acting NSAID mouthwash (P1)
- Pseudoephedrine — Sympathomimetic decongestant (P1)
- Sodium Fluoride — Caries prophylactic mineral (P1)
- Amlexanox — Anti-inflammatory aphthous ulcer paste (P2)
- Artificial Saliva — Salivary substitute (P2)
- Boric Acid — Mild otic antiseptic (P2)
- Carbamide Peroxide — Cerumenolytic (P2)
- Chlorobutanol — Mild sedative and antibacterial (P2)
- Flunisolide — Intranasal corticosteroid (P2)
- Phenazone — Pyrazolone analgesic otic agent (P2)
- Triethanolamine Polypeptide — Cerumenolytic (P2)

### Gastrointestinal (33)

_Antispasmodics and antidiarrhoeals common in Sudan (drotaverine, trimebutine, diosmectite, Bacillus clausii, Saccharomyces boulardii), senna/ispaghula/docusate, H. pylori quadruple therapy, vonoprazan and newer constipation agents._

- Bacillus Clausii — Probiotic (P1)
- Bismuth Subcitrate with Metronidazole and Tetracycline — H. pylori Regimen (P1)
- Diosmectite — Antidiarrhoeal (P1)
- Docusate — Stool Softener (P1)
- Drotaverine — Antispasmodic (P1)
- Hyoscyamine — Antispasmodic (P1)
- Ispaghula — Bulking Laxative (P1)
- Magaldrate — Antacid (P1)
- Saccharomyces Boulardii — Probiotic (P1)
- Senna — Laxative (P1)
- Sodium Phosphate — Laxative (P1)
- Trimebutine — Antispasmodic (P1)
- Almagate — Antacid (P2)
- Alverine with Simeticone — Antispasmodic (P2)
- Attapulgite — Antidiarrhoeal (P2)
- Bismuth Subnitrate — Protectant (P2)
- Dexlansoprazole — PPI (P2)
- Itopride — Prokinetic (P2)
- Lansoprazole with Amoxicillin and Clarithromycin — H. pylori Regimen (P2)
- Linaclotide — Laxative (P2)
- Lubiprostone — Laxative (P2)
- Methylcellulose with Sterculia — Bulking Laxative (P2)
- Mosapride — Prokinetic (P2)
- Omeprazole with Sodium Bicarbonate — PPI (P2)
- Ornithine L-Aspartate — Liver Support (P2)
- Otilonium Bromide — Antispasmodic (P2)
- Pinaverium Bromide — Antispasmodic (P2)
- Prucalopride — Prokinetic / Laxative (P2)
- Vonoprazan — P-CAB (P2)
- Eluxadoline — Antidiarrhoeal (P3)
- Plecanatide — Laxative (P3)
- Ramosetron — Antiemetic (P3)
- Vonoprazan with Amoxicillin — P-CAB Regimen (P3)

### Genitourinary and Gynaecological (37)

_Contraceptive combinations, HRT combinations, fertility agents, uterotonics/tocolytics for obstetric care (dinoprostone, carboprost, methylergometrine, atosiban, gemeprost) and BPH/overactive-bladder combinations._

- Carboprost — Uterotonic (P1)
- Chorionic Gonadotrophin — Fertility (P1)
- Clomifene — Fertility (P1)
- Conjugated Oestrogens with Medroxyprogesterone — HRT (P1)
- Dinoprostone — Uterotonic / Cervical Ripening (P1)
- Dutasteride with Tamsulosin — BPH (P1)
- Estradiol with Dydrogesterone — HRT (P1)
- Estradiol with Norethisterone — HRT (P1)
- Ethinylestradiol with Cyproterone — Contraceptive / Antiandrogen (P1)
- Ethinylestradiol with Desogestrel — Contraceptive (P1)
- Ethinylestradiol with Drospirenone — Contraceptive (P1)
- Ethinylestradiol with Gestodene — Contraceptive (P1)
- Ethinylestradiol with Norgestimate — Contraceptive (P1)
- Follitropin Alfa — Fertility (P1)
- Menotrophin — Fertility (P1)
- Methylergometrine — Uterotonic (P1)
- Atosiban — Tocolytic (P2)
- Bazedoxifene with Conjugated Oestrogens — HRT (P2)
- Choriogonadotrophin Alfa — Fertility (P2)
- Estradiol Valerate with Dienogest — Contraceptive (P2)
- Estradiol with Nomegestrol — HRT (P2)
- Ethinylestradiol with Chlormadinone — Contraceptive (P2)
- Ethinylestradiol with Dienogest — Contraceptive (P2)
- Ethinylestradiol with Nomegestrol — Contraceptive (P2)
- Finasteride with Tadalafil — BPH (P2)
- Follitropin Beta — Fertility (P2)
- Gemeprost — Uterotonic / Cervical Ripening (P2)
- Mestranol with Norethisterone — Contraceptive (P2)
- Mirabegron with Solifenacin — Overactive Bladder (P2)
- Nonoxinol-9 — Contraceptive / Spermicide (P2)
- Propantheline Bromide — Anticholinergic Bladder (P2)
- Ritodrine — Tocolytic (P2)
- Solifenacin with Tamsulosin — Overactive Bladder (P2)
- Urofollitrophin — Fertility (P2)
- Urofollitrophin with Lutropin Alfa — Fertility (P2)
- Follitropin Delta — Fertility (P3)
- Nafarelin — Gonadotropin Agonist (P3)

### Haematological (18)

_Sickle-cell, PNH, haemophilia and thrombocytopenia advances relevant to Sudan (sickle cell) and broader BNF (crizanlizumab is listed under Antianaemic; here caplacizumab, ravulizumab, iptacopan, fitusiran, romiplostim and related agents)._

- Von Willebrand Factor — Coagulation Factor (P1)
- Antithrombin III — Antithrombotic Protein (P2)
- Avatrombopag — Thrombopoietin Receptor Agonist (P2)
- Caplacizumab — Anti-von Willebrand Factor Nanobody (P2)
- Crovalimab — Complement Component C5 Inhibitor (P2)
- Factor X — Coagulation Factor (P2)
- Factor XI — Coagulation Factor (P2)
- Fitusiran — Antithrombin-Targeting siRNA (P2)
- Fostamatinib — Spleen Tyrosine Kinase Inhibitor (P2)
- Givosiran — ALAS1-Directed siRNA (P2)
- Hemin — Heme Oxygenase Inhibitor (P2)
- Iptacopan — Factor B Inhibitor (P2)
- Lusutrombopag — Thrombopoietin Receptor Agonist (P2)
- Mitapivat — Pyruvate Kinase Activator (P2)
- Pegcetacoplan — Complement Component C3 Inhibitor (P2)
- Ravulizumab — Complement Component C5 Inhibitor (P2)
- Romiplostim — Thrombopoietin Receptor Agonist (P2)
- Danicopan — Factor D Inhibitor (P3)

### Haemostatic (4)

_Aminocaproic acid and etamsylate (common bleeding management), aprotinin and recombinant factor VIII (octocog alfa)._

- Aminocaproic Acid — Antifibrinolytic (P1)
- Etamsylate — Capillary Stabiliser (P1)
- Aprotinin — Protease Inhibitor (P2)
- Octocog Alfa — Recombinant Coagulation Factor VIII (P3)

### Hypnotic (10)

_Nitrazepam/temazepam, chloral hydrate, clomethiazole and orexin antagonists/melatonin-receptor agents._

- Chloral Hydrate — Chloral Derivative (P1)
- Clomethiazole — Thiazole Derivative (P1)
- Nitrazepam — Benzodiazepine (P1)
- Temazepam — Benzodiazepine (P1)
- Daridorexant — Dual Orexin Receptor Antagonist (P2)
- Lemborexant — Dual Orexin Receptor Antagonist (P2)
- Lormetazepam — Benzodiazepine (P2)
- Ramelteon — Melatonin Receptor Agonist (P2)
- Suvorexant — Dual Orexin Receptor Antagonist (P2)
- Tasimelteon — Melatonin Receptor Agonist (P3)

### Immunoglobulin and Antitoxin (5)

_Antitoxins and specific immunoglobulins for diphtheria, botulism, measles, CMV and hepatitis A._

- Botulinum Antitoxin — Equine polyclonal antitoxin (P1)
- Diphtheria Antitoxin — Equine polyclonal antitoxin (P1)
- Measles Immunoglobulin — Hyperimmune human immunoglobulin (P1)
- Cytomegalovirus Immunoglobulin — Hyperimmune human immunoglobulin (P2)
- Hepatitis A Immunoglobulin — Hyperimmune human immunoglobulin (P2)

### Immunosuppressant and DMARD (14)

_Antithymocyte immunoglobulin, belatacept/voclosporin, JAK/TYK2 and other targeted immunomodulators, pimecrolimus and auranofin._

- Antithymocyte Immunoglobulin — T-Cell Depleting Antibody (P1)
- Abrocitinib — JAK1 Inhibitor (P2)
- Auranofin — Oral Gold Compound (P2)
- Belatacept — T-Cell Costimulation Blocker (P2)
- Belumosudil — ROCK2 Inhibitor (P2)
- Delgocitinib — Pan-JAK Inhibitor (P2)
- Deucravacitinib — TYK2 Inhibitor (P2)
- Etrasimod — S1P Receptor Modulator (P2)
- Pimecrolimus — Calcineurin Inhibitor (P2)
- Rilonacept — IL-1 Inhibitor (P2)
- Rozanolixizumab — Neonatal Fc Receptor Blocker (P2)
- Voclosporin — Calcineurin Inhibitor (P2)
- Zilucoplan — Complement C5 Inhibitor (P2)
- Peficitinib — Pan-JAK Inhibitor (P3)

### Intravenous Fluid and Dialysis (10)

_Ringer/balanced crystalloid, potassium-containing fluids, gelatin/dextran/starch plasma expanders and dialysis/haemofiltration solutions._

- Balanced Crystalloid Solution — Physiological replacement crystalloid (P1)
- Haemofiltration Solutions — Renal replacement fluid (P1)
- Peritoneal Dialysis Solutions — Intraperitoneal dialysing solution (P1)
- Potassium Chloride in Glucose — Premixed electrolyte infusion (P1)
- Potassium Chloride in Sodium Chloride — Premixed electrolyte infusion (P1)
- Ringer Solution — Isotonic replacement crystalloid (P1)
- Succinylated Gelatin — Colloidal plasma volume expander (P1)
- Dextran 40 — Low molecular weight colloid expander (P2)
- Dextran 70 — Colloid plasma volume expander (P2)
- Hydroxyethyl Starch — Synthetic colloid plasma expander (P2)

### Lipid-Modifying Drug (11)

_Missing statins (lovastatin, fluvastatin, pitavastatin) and modern lipid lowering (evolocumab, inclisiran, bempedoic acid, icosapent ethyl)._

- Lovastatin — Statin (P1)
- Bempedoic Acid — ATP-citrate Lyase Inhibitor (P2)
- Bempedoic Acid with Ezetimibe — Cholesterol Absorption and ACL Inhibitor Combination (P2)
- Colesevelam — Bile Acid Sequestrant (P2)
- Evinacumab — ANGPTL3 Inhibitor (P2)
- Evolocumab — PCSK9 Inhibitor (P2)
- Fluvastatin — Statin (P2)
- Icosapent Ethyl — Omega-3 Fatty Acid (P2)
- Inclisiran — PCSK9 Small Interfering RNA (P2)
- Omega-3-acid Ethyl Esters — Omega-3 Fatty Acid (P2)
- Pitavastatin — Statin (P2)

### Medical Gas (6)

_Medical air, carbon dioxide, nitric oxide, Entonox, carbogen and helium; oxygen and nitrous oxide already exist._

- Carbon Dioxide — Insufflation and respiratory stimulant gas (P1)
- Entonox — Premixed nitrous oxide and oxygen gas (P1)
- Medical Air — Compressed respiratory gas (P1)
- Nitric Oxide — Inhaled pulmonary vasodilator (P1)
- Carbogen — Carbon dioxide and oxygen mixture (P2)
- Helium — Therapeutic medical gas (P2)

### Miscellaneous (1)

_Water for injections, needed as a diluent entry for formulation completeness._

- Water for Injections — Sterile pyrogen-free solvent (P1)

### Monoclonal Antibody (44)

_Missing biologics across oncology, immunology, neurology, allergy and infection, including antibody-drug conjugates and bispecifics (subclass distinguishes them)._

- Basiliximab — IL-2 Receptor Antagonist (P1)
- Amivantamab — Bispecific EGFR and MET Antibody (P2)
- Anifrolumab — Type I Interferon Receptor Antagonist (P2)
- Bezlotoxumab — Antitoxin monoclonal antibody (P2)
- Bimekizumab — IL-17A and IL-17F Inhibitor (P2)
- Concizumab — Anti-TFPI Antibody (P2)
- Donanemab — Anti-Amyloid Monoclonal Antibody (P2)
- Dostarlimab — PD-1 Inhibitor (P2)
- Elranatamab — CD3 and BCMA Bispecific (P2)
- Emapalumab — Interferon Gamma Inhibitor (P2)
- Enfortumab Vedotin — Nectin-4-Directed Conjugate (P2)
- Epcoritamab — CD3 and CD20 Bispecific (P2)
- Glofitamab — CD3 and CD20 Bispecific (P2)
- Inebilizumab — CD19-Directed B-Cell Depletor (P2)
- Lebrikizumab — IL-13 Inhibitor (P2)
- Lecanemab — Anti-Amyloid Monoclonal Antibody (P2)
- Marstacimab — Anti-TFPI Antibody (P2)
- Mirikizumab — IL-23 Inhibitor (P2)
- Mirvetuximab Soravtansine — Folate Receptor Alpha Conjugate (P2)
- Mosunetuzumab — CD3 and CD20 Bispecific (P2)
- Natalizumab — Selective Adhesion Molecule Inhibitor (P2)
- Nemolizumab — IL-31 Receptor Antagonist (P2)
- Nirsevimab — Respiratory syncytial virus monoclonal antibody (P2)
- Ocrelizumab — Anti-CD20 Monoclonal Antibody (P2)
- Relatlimab — LAG-3 Inhibitor (P2)
- Sacituzumab Govitecan — TROP2-Directed Conjugate (P2)
- Satralizumab — IL-6 Receptor Antagonist (P2)
- Siltuximab — IL-6 Inhibitor (P2)
- Spesolimab — IL-36 Receptor Antagonist (P2)
- Sutimlimab — Complement C1s Inhibitor (P2)
- Tafasitamab — CD19 Antagonist (P2)
- Talquetamab — CD3 and GPRC5D Bispecific (P2)
- Tebentafusp — CD3 and gp100 T-Cell Engager (P2)
- Teclistamab — CD3 and BCMA Bispecific (P2)
- Tislelizumab — PD-1 Inhibitor (P2)
- Tisotumab Vedotin — Tissue Factor-Directed Conjugate (P2)
- Toripalimab — PD-1 Inhibitor (P2)
- Tralokinumab — IL-13 Inhibitor (P2)
- Trastuzumab Deruxtecan — HER2-Directed Conjugate (P2)
- Trastuzumab Emtansine — HER2-Directed Conjugate (P2)
- Tremelimumab — CTLA-4 Inhibitor (P2)
- Ublituximab — Anti-CD20 Monoclonal Antibody (P2)
- Loncastuximab Tesirine — CD19-Directed Conjugate (P3)
- Retifanlimab — PD-1 Inhibitor (P3)

### Muscle Relaxant (7)

_Methocarbamol, carisoprodol, thiocolchicoside, cyclobenzaprine, tolperisone, eperisone and botulinum toxin type A._

- Carisoprodol — Carbamate Derivative (P1)
- Methocarbamol — Centrally Acting Muscle Relaxant (P1)
- Thiocolchicoside — Colchicoside Derivative (P1)
- Botulinum Toxin Type A — Neurotoxin (P2)
- Cyclobenzaprine — Tricyclic Derivative (P2)
- Eperisone — Piperidine Derivative (P2)
- Tolperisone — Piperidine Derivative (P2)

### Neurological (11)

_MS, ALS, movement-disorder, addiction and neuromuscular agents (natalizumab/ocrelizumab are under Monoclonal Antibody; here fampridine, diroximel fumarate, edaravone, efgartigimod, deutetrabenazine/valbenazine, buprenorphine-naloxone, nalmefene, solriamfetol, viloxazine, tofersen)._

- Buprenorphine with Naloxone — Opioid Substitution Combination (P1)
- Deutetrabenazine — VMAT2 Inhibitor (P2)
- Diroximel Fumarate — Fumaric Acid Derivative (P2)
- Edaravone — Free Radical Scavenger (P2)
- Efgartigimod Alfa — Neonatal Fc Receptor Blocker (P2)
- Fampridine — Potassium Channel Blocker (P2)
- Nalmefene — Opioid Receptor Antagonist (P2)
- Solriamfetol — Dopamine and Noradrenaline Reuptake Inhibitor (P2)
- Tofersen — Antisense Oligonucleotide (P2)
- Valbenazine — VMAT2 Inhibitor (P2)
- Viloxazine — Selective Noradrenaline Reuptake Inhibitor (P2)

### NSAID (11)

_Aceclofenac, dexketoprofen, lornoxicam and tenoxicam (common regional use) plus other missing NSAIDs and diclofenac-misoprostol._

- Aceclofenac — Acetic Acid Derivative (P1)
- Dexketoprofen — Propionic Acid Derivative (P1)
- Lornoxicam — Oxicam Derivative (P1)
- Tenoxicam — Oxicam Derivative (P1)
- Dexibuprofen — Propionic Acid Derivative (P2)
- Diclofenac with Misoprostol — NSAID and Prostaglandin Analogue Combination (P2)
- Etodolac — Acetic Acid Derivative (P2)
- Flurbiprofen — Propionic Acid Derivative (P2)
- Parecoxib — Selective COX-2 Inhibitor (P2)
- Sulindac — Acetic Acid Derivative (P2)
- Tolfenamic Acid — Fenamate Derivative (P2)

### Ophthalmic (27)

_Anti-VEGF agents (ranibizumab, aflibercept, faricimab, brolucizumab), brinzolamide/tafluprost/netarsudil for glaucoma, lubricants (carbomer, carmellose, polyvinyl alcohol, trehalose) and diagnostic dyes._

- Aflibercept — Anti-VEGF fusion protein (P1)
- Brinzolamide — Carbonic anhydrase inhibitor (P1)
- Carbomer — Ocular lubricant (P1)
- Carmellose — Ocular lubricant (P1)
- Fluorometholone — Ophthalmic corticosteroid (P1)
- Homatropine — Antimuscarinic mydriatic (P1)
- Polyvinyl Alcohol — Ocular lubricant (P1)
- Ranibizumab — Anti-VEGF monoclonal antibody (P1)
- Apraclonidine — Alpha-2 adrenergic agonist (P2)
- Brolucizumab — Anti-VEGF single-chain antibody fragment (P2)
- Bromfenac — Ophthalmic non-steroidal anti-inflammatory (P2)
- Difluprednate — Ophthalmic corticosteroid (P2)
- Emedastine — Topical antihistamine (P2)
- Faricimab — Bispecific Ang-2 and VEGF-A inhibitor (P2)
- Hydroxyethylcellulose — Ocular lubricant (P2)
- Levobunolol — Beta-adrenoceptor blocker (P2)
- Lissamine Green — Diagnostic stain (P2)
- Loteprednol — Ophthalmic corticosteroid (P2)
- Nepafenac — Ophthalmic non-steroidal anti-inflammatory (P2)
- Netarsudil — Rho kinase inhibitor (P2)
- Rimexolone — Ophthalmic corticosteroid (P2)
- Rose Bengal — Diagnostic stain (P2)
- Tafluprost — Prostaglandin analogue (P2)
- Trehalose — Ocular lubricant and bioprotectant (P2)
- Trypan Blue — Surgical capsular stain (P2)
- Verteporfin — Photosensitising agent (P2)
- Lifitegrast — Lymphocyte function-associated antigen-1 antagonist (P3)

### Pituitary and Hypothalamic Hormone (8)

_Somatostatin analogues, growth-hormone axis and GnRH antagonists (lanreotide, pasireotide, pegvisomant, degarelix, relugolix, long-acting somatropin analogues)._

- Degarelix — Gonadotrophin-releasing Hormone Antagonist (P2)
- Lanreotide — Somatostatin Analogue (P2)
- Lonapegsomatropin — Long-acting Growth Hormone Analogue (P2)
- Mecasermin — Recombinant IGF-1 (P2)
- Pasireotide — Somatostatin Analogue (P2)
- Pegvisomant — Growth Hormone Receptor Antagonist (P2)
- Relugolix — Gonadotrophin-releasing Hormone Antagonist (P2)
- Somapacitan — Long-acting Growth Hormone Analogue (P2)

### Renal and Electrolyte (17)

_Hyperkalaemia binders (calcium/sodium polystyrene sulfonate, patiromer, sodium zirconium cyclosilicate), phosphate binders and electrolyte salts needed for calculator completeness._

- Calcium Polystyrene Sulfonate — Potassium Binder (P1)
- Potassium Citrate — Urinary Alkaliniser (P1)
- Sodium Citrate — Urinary alkalinising agent (P1)
- Sodium Polystyrene Sulfonate — Potassium Binder (P1)
- Ferric Citrate — Iron-based Phosphate Binder (P2)
- Magnesium Chloride — Magnesium Supplement (P2)
- Magnesium Glycerophosphate — Magnesium Supplement (P2)
- Mercaptamine — Cystinosis Agent (P2)
- Patiromer — Potassium Binder (P2)
- Potassium Bicarbonate — Potassium Supplement (P2)
- Potassium Phosphate — Phosphate Supplement (P2)
- Sodium Acetate — Electrolyte Additive (P2)
- Sodium Citrate with Citric Acid — Urinary Alkaliniser (P2)
- Sodium Glycerophosphate — Phosphate Supplement (P2)
- Sodium Zirconium Cyclosilicate — Potassium Binder (P2)
- Sucroferric Oxyhydroxide — Iron-based Phosphate Binder (P2)
- Tenapanor — Sodium-hydrogen Exchanger 3 Inhibitor (P2)

### Respiratory (20)

_Asthma/COPD triple and dual inhaler combinations, antihistamine-decongestant combinations, oxymetazoline, and common cough/expectorant agents (ambroxol, bromhexine, guaifenesin, dextromethorphan) plus tezepelumab._

- Ambroxol — Mucolytic (P1)
- Bromhexine — Mucolytic (P1)
- Budesonide with Formoterol and Glycopyrronium — Bronchodilator Combination (P1)
- Cetirizine with Pseudoephedrine — Antihistamine / Decongestant (P1)
- Dextromethorphan — Antitussive (P1)
- Fexofenadine with Pseudoephedrine — Antihistamine / Decongestant (P1)
- Guaifenesin — Expectorant (P1)
- Loratadine with Pseudoephedrine — Antihistamine / Decongestant (P1)
- Oxymetazoline — Nasal Decongestant (P1)
- Benzonatate — Antitussive (P2)
- Budesonide with Salmeterol — Inhaled Corticosteroid / LABA (P2)
- Ebastine — Antihistamine (P2)
- Glycopyrronium with Formoterol — Bronchodilator Combination (P2)
- Levodropropizine — Antitussive (P2)
- Mometasone Furoate with Formoterol — Inhaled Corticosteroid / LABA (P2)
- Montelukast with Levocetirizine — Antileukotriene / Antihistamine (P2)
- Naphazoline — Nasal Decongestant (P2)
- Tetryzoline — Nasal Decongestant (P2)
- Tezepelumab — Monoclonal Antibody (P2)
- Ciclesonide with Formoterol — Inhaled Corticosteroid with LABA (P3)

### Targeted Cancer Therapy (44)

_Missing kinase and pathway inhibitors by tumour type, prioritising agents with established BNF/NICE roles over very new niche drugs._

- Adagrasib — KRAS Inhibitor (P2)
- Afatinib — EGFR Inhibitor (P2)
- Alpelisib — PI3K Inhibitor (P2)
- Asciminib — BCR-ABL Inhibitor (P2)
- Avapritinib — KIT and PDGFRA Inhibitor (P2)
- Belzutifan — HIF-2alpha Inhibitor (P2)
- Bexarotene — Retinoid X Receptor Agonist (P2)
- Binimetinib — MEK Inhibitor (P2)
- Capmatinib — MET Inhibitor (P2)
- Cobimetinib — MEK Inhibitor (P2)
- Dacomitinib — EGFR Inhibitor (P2)
- Enasidenib — IDH2 Inhibitor (P2)
- Encorafenib — BRAF Inhibitor (P2)
- Entrectinib — TRK Inhibitor (P2)
- Fedratinib — JAK Inhibitor (P2)
- Gilteritinib — FLT3 Inhibitor (P2)
- Ivosidenib — IDH1 Inhibitor (P2)
- Neratinib — HER2 Inhibitor (P2)
- Panobinostat — Histone Deacetylase Inhibitor (P2)
- Pemigatinib — FGFR Inhibitor (P2)
- Pirtobrutinib — BTK Inhibitor (P2)
- Pralsetinib — RET Inhibitor (P2)
- Quizartinib — FLT3 Inhibitor (P2)
- Repotrectinib — TRK and ROS1 Inhibitor (P2)
- Ripretinib — KIT and PDGFRA Inhibitor (P2)
- Selinexor — XPO1 Inhibitor (P2)
- Selpercatinib — RET Inhibitor (P2)
- Sotorasib — KRAS Inhibitor (P2)
- Talazoparib — PARP Inhibitor (P2)
- Tazemetostat — EZH2 Inhibitor (P2)
- Tepotinib — MET Inhibitor (P2)
- Tivozanib — VEGFR Inhibitor (P2)
- Tucatinib — HER2 Inhibitor (P2)
- Copanlisib — PI3K Inhibitor (P3)
- Duvelisib — PI3K Inhibitor (P3)
- Erdafitinib — FGFR Inhibitor (P3)
- Futibatinib — FGFR Inhibitor (P3)
- Glasdegib — Hedgehog Pathway Inhibitor (P3)
- Momelotinib — JAK Inhibitor (P3)
- Olutasidenib — IDH1 Inhibitor (P3)
- Pacritinib — JAK Inhibitor (P3)
- Romidepsin — Histone Deacetylase Inhibitor (P3)
- Tagraxofusp — CD123-Directed Cytotoxin (P3)
- Vorinostat — Histone Deacetylase Inhibitor (P3)

### Vaccine (9)

_Programme-relevant combinations (DTaP, DTaP-IPV, diphtheria-tetanus, hepatitis A/B, hepatitis A/typhoid) and outbreak/travel vaccines (Ebola, smallpox/mpox, chikungunya, tick-borne encephalitis). Existing single-antigen and EPI vaccines were not repeated._

- Diphtheria and Tetanus Vaccine — Inactivated toxoid vaccine (P1)
- Diphtheria, Tetanus and Acellular Pertussis Vaccine (DTaP) — Inactivated toxoid and bacterial vaccine (P1)
- Ebola Vaccine — Viral vector vaccine (P1)
- Smallpox and Mpox Vaccine — Live non-replicating viral vaccine (P1)
- Chikungunya Vaccine — Live attenuated viral vaccine (P2)
- Diphtheria, Tetanus, Acellular Pertussis and Inactivated Poliomyelitis Vaccine (DTaP-IPV) — Inactivated combination vaccine (P2)
- Hepatitis A and Hepatitis B Vaccine — Inactivated viral combination vaccine (P2)
- Hepatitis A and Typhoid Vaccine — Inactivated combination vaccine (P2)
- Tick-borne Encephalitis Vaccine — Inactivated viral vaccine (P2)

### Vitamin, Mineral and Nutrition (19)

_Missing B-vitamins and related agents (nicotinamide, pantothenic acid, biotin, dexpanthenol, methylcobalamin, benfotiamine), trace elements and nutrition substrates._

- Alpha-Lipoic Acid — Antioxidant for diabetic neuropathy (P1)
- Betacarotene — Provitamin A carotenoid (P1)
- Biotin — Water-soluble B-complex vitamin (P1)
- Dexpanthenol — Provitamin B5 derivative (P1)
- Iron Polymaltose — Non-ionic iron macromolecular complex (P1)
- Methylcobalamin — Active vitamin B12 coenzyme (P1)
- Multiple Trace Elements — Intravenous trace element combination (P1)
- Nicotinamide — Water-soluble B-complex vitamin (P1)
- Pantothenic Acid — Water-soluble B-complex vitamin (P1)
- Benfotiamine — Lipid-soluble thiamine derivative (P2)
- Calcifediol — Vitamin D3 metabolite (P2)
- Choline — Lipotropic essential nutrient (P2)
- Chromium — Essential trace element (P2)
- Essential Amino Acid Keto-analogues — Nitrogen-free amino acid analogues for CKD (P2)
- Glutamine — Conditional amino acid supplement (P2)
- Manganese — Essential trace element (P2)
- Menadiol Sodium Phosphate — Water-soluble vitamin K analogue (P2)
- Molybdenum — Essential trace element (P2)
- Taurine — Conditional amino acid supplement (P2)

## Gaps and caveats

- **Formulations/strengths not included.** Per Ahmed's direction each new entry must carry all available formulations and concentrations for the calculator dropdowns; that data still has to be sourced (BNF/BNFC/WHO EML/Sudan market) at entry-creation time. This list deliberately does not invent strengths.
- **Sudan market availability was judged clinically, not verified against a Sudan formulary or pharmacy stock.** Priority 1 reflects Sudan-relevant disease burden and regional common use (e.g. cefoperazone-sulbactam, ceftriaxone-sulbactam, glibenclamide combinations, drotaverine, trimetazidine); a check against the Sudan essential medicines list / National Medicines and Poisons Board register would sharpen it.
- **Combination entries** (TB/leprosy MDT, HIV, contraceptive, antihypertensive, paracetamol-opioid, inhaler and dual-antiplatelet combinations) are counted as single drugs, consistent with existing catalogue practice (e.g. co-amoxiclav, TLD, sacubitril-valsartan). Component singles were added only where the single agent itself was missing and clinically used alone.
- **Specialist tail:** priority 3 and part of priority 2 (targeted cancer therapy, monoclonal antibodies, diagnostics/contrast) are broader-BNF completeness rather than Sudan common use; if a leaner list is wanted, cut from priority 3 and the diagnostic group first.
- **Excluded deliberately:** salt/ester and formulation-only variants of existing molecules, indication-specific re-entries, biosimilars as separate entries, withdrawn drugs, veterinary-only agents, and devices (intrauterine devices/implants as devices; their drug components already exist or are listed as combinations).
- Names use INN/British spelling; a few established exceptions follow existing catalogue style (e.g. estradiol, conjugated oestrogens).

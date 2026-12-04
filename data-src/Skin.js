const pathoData = [
  {
    id: "skin1",
    name: "Urticaria (Hives)",
    etiology: ["Type I Hypersensitivity", "Mast Cell Degranulation", "IgE-Mediated"],
    pathogenesis: "Triggered by antigens binding to IgE on mast cells, leading to degranulation and release of histamine. Histamine causes vasodilation, increased vascular permeability, and pruritus. Non-immunologic triggers can also directly cause mast cell degranulation.",
    morphology: "Superficial dermal edema (papillary dermis). Dilated superficial lymphatic channels and blood vessels. Sparse perivascular infiltrate of mononuclear cells, neutrophils, and eosinophils. No epidermal changes.",
    clinicalFeatures: "Intensely pruritic, transient, edematous papules and plaques (wheals). Individual lesions are evanescent, lasting less than 24 hours. Angioedema (deeper dermal and subcutaneous swelling) may also occur.",
    diagnosis: "Primarily clinical diagnosis based on history and physical exam. Allergy testing may identify specific triggers in chronic or recurrent cases.",
    treatment: "Avoidance of triggers. First-generation (e.g., Diphenhydramine) or second-generation (e.g., Cetirizine, Loratadine) H1 antihistamines are first-line. For severe or refractory cases, corticosteroids (e.g., Prednisone) or Omalizumab may be used.",
    management: "For anaphylaxis-associated urticaria, administer epinephrine immediately. Cold compresses can provide symptomatic relief. A detailed history is crucial to identify potential food, drug, or environmental triggers.",
    prognosis: "Acute urticaria is self-limited, resolving within hours to weeks. Chronic urticaria (lasting >6 weeks) can be more challenging to manage but is generally benign.",
    notes: "The hallmark of urticaria is the transient nature of individual wheals, which appear and disappear within a 24-hour period.",
    filters: {
      etiology: ["Type I Hypersensitivity", "IgE-Mediated", "Drug Reaction"],
      clinical: ["Wheals", "Pruritus", "Evanescent Lesions"],
      diagnosis: ["Clinical Diagnosis", "History", "Allergy Testing"],
      treatment: ["Antihistamines", "Corticosteroids", "Epinephrine"]
    }
  },
  {
    id: "skin2",
    name: "Acute Eczematous Dermatitis",
    etiology: ["Type IV Hypersensitivity", "Epidermal Barrier Dysfunction", "Irritant Exposure"],
    pathogenesis: "In allergic contact dermatitis, sensitized T cells respond to haptens, releasing cytokines that cause inflammation. In atopic dermatitis, a genetic predisposition to barrier dysfunction (e.g., filaggrin mutations) allows allergens to penetrate and trigger an inflammatory response. Irritant contact dermatitis is a non-immunologic inflammation caused by direct chemical damage to keratinocytes.",
    morphology: "Spongiosis (intercellular edema in the epidermis) is the hallmark, which can progress to form intraepidermal vesicles. A superficial, perivascular lymphocytic infiltrate is present in the dermis, often with eosinophils (especially in allergic forms). Chronic lesions show acanthosis (epidermal hyperplasia) and hyperkeratosis.",
    clinicalFeatures: "Erythematous, pruritic papules and vesicles on an edematous base. Oozing and crusting are common in the acute phase. Chronic scratching leads to lichenification (thickened skin with accentuated skin lines).",
    diagnosis: "Clinical diagnosis based on lesion morphology and distribution. Patch testing is used to identify specific allergens in allergic contact dermatitis.",
    treatment: "Removal of the offending agent. Topical corticosteroids are the mainstay of treatment. Emollients are crucial to restore the epidermal barrier, especially in atopic dermatitis. Topical calcineurin inhibitors (e.g., Tacrolimus) are second-line agents.",
    management: "Patient education on trigger avoidance and proper skin care (gentle cleansers, frequent moisturization) is essential. Wet wraps can be used for severe, acute flares.",
    prognosis: "Prognosis is variable. Contact dermatitis resolves with avoidance of the trigger. Atopic dermatitis is often a chronic, relapsing condition, particularly in those with a strong genetic predisposition.",
    notes: "Spongiosis, or intercellular edema of the epidermis, is the key histopathologic finding in all forms of eczematous dermatitis.",
    filters: {
      etiology: ["Type IV Hypersensitivity", "Barrier Dysfunction", "Irritant"],
      clinical: ["Pruritus", "Erythema", "Vesicles"],
      diagnosis: ["Clinical Diagnosis", "Patch Testing", "Spongiosis"],
      treatment: ["Topical Corticosteroids", "Emollients", "Trigger Avoidance"]
    }
  },
  {
    id: "skin3",
    name: "Erythema Multiforme",
    etiology: ["Type IV Hypersensitivity", "Infection-Associated", "Drug Reaction"],
    pathogenesis: "A cell-mediated immune reaction against antigens deposited in the skin. Most commonly triggered by infections (especially Herpes Simplex Virus - HSV) or drugs. Keratinocytes expressing the antigen are attacked by cytotoxic T lymphocytes, leading to apoptosis.",
    morphology: "Interface dermatitis with a superficial perivascular lymphocytic infiltrate. Apoptotic keratinocytes (civatte bodies) are seen at the dermoepidermal junction. Central epidermal necrosis with surrounding edema creates the characteristic targetoid appearance.",
    clinicalFeatures: "Abrupt onset of 'target lesions,' which are papules with multiple concentric zones of color change, often with a dusky or vesicular center. Lesions are typically symmetric and favor the extremities, including palms and soles.",
    diagnosis: "Clinical diagnosis based on the presence of typical target lesions. A skin biopsy can confirm the diagnosis. History is critical to identify a potential trigger like a recent HSV infection.",
    treatment: "Treatment is primarily supportive and aimed at the underlying cause (e.g., Acyclovir for HSV-associated EM). Topical corticosteroids and oral antihistamines can manage symptoms. Systemic corticosteroids may be used in severe cases.",
    management: "Discontinue any offending medications. For recurrent HSV-associated EM, prophylactic antiviral therapy is effective.",
    prognosis: "Usually self-limited, resolving in 2-4 weeks without scarring. Recurrences are common, especially in HSV-associated cases.",
    notes: "The classic 'target lesion' is pathognomonic for Erythema Multiforme and is most often triggered by Herpes Simplex Virus (HSV) infection.",
    filters: {
      etiology: ["HSV Infection", "Drug Reaction", "Mycoplasma"],
      clinical: ["Target Lesions", "Symmetric Distribution", "Acutely Eruptive"],
      diagnosis: ["Clinical Diagnosis", "Skin Biopsy", "Interface Dermatitis"],
      treatment: ["Supportive Care", "Antivirals", "Corticosteroids"]
    }
  },
  {
    id: "skin4",
    name: "Stevens-Johnson Syndrome / Toxic Epidermal Necrolysis (SJS/TEN)",
    etiology: ["Severe Drug Reaction", "Immune-Mediated", "Genetic Predisposition"],
    pathogenesis: "A severe, idiosyncratic cell-mediated cytotoxic reaction, almost always triggered by medications. Widespread apoptosis of keratinocytes is mediated by Fas-Fas ligand interactions and granulysin released from cytotoxic T cells and NK cells. Certain HLA alleles (e.g., HLA-B*1502) are strong risk factors for specific drugs.",
    morphology: "Full-thickness epidermal necrosis and detachment from the underlying dermis (subepidermal split). The overlying epidermis is necrotic, while the dermal infiltrate is sparse.",
    clinicalFeatures: "Prodrome of fever and flu-like symptoms, followed by the abrupt onset of erythematous, dusky macules and atypical target lesions. Rapid progression to flaccid bullae and widespread epidermal sloughing. Severe mucosal involvement (oral, ocular, genital) is characteristic.",
    diagnosis: "Clinical diagnosis based on extensive epidermal detachment and mucosal erosions. A skin biopsy confirms full-thickness necrosis. SJS is defined as <10% body surface area (BSA) detachment, SJS/TEN overlap is 10-30%, and TEN is >30% BSA detachment.",
    treatment: "Immediate cessation of the offending drug. Management in a burn unit or ICU is required for supportive care, including fluid/electrolyte management, wound care, and nutritional support. There is no standard therapy; options include IVIG, cyclosporine, or TNF-alpha inhibitors.",
    management: "Pain control, prevention of secondary infection, and ophthalmology consultation are critical. Meticulous wound care with non-adherent dressings is essential.",
    prognosis: "Mortality is high (SJS ~10%, TEN >30%), usually due to sepsis or multi-organ failure. Survivors often have long-term sequelae, such as ocular complications (symblepharon, blindness) and skin scarring.",
    notes: "SJS/TEN is a medical emergency characterized by widespread keratinocyte apoptosis leading to full-thickness epidermal necrosis and detachment.",
    filters: {
      etiology: ["Drug Reaction", "HLA-B*1502", "Allopurinol"],
      clinical: ["Epidermal Detachment", "Mucosal Erosions", "Nikolsky Sign"],
      diagnosis: ["Clinical Diagnosis", "BSA Involvement", "Skin Biopsy"],
      treatment: ["Burn Unit Care", "IVIG", "Supportive Care"]
    }
  },
  {
    id: "skin5",
    name: "Psoriasis",
    etiology: ["Autoimmune", "Genetic Predisposition", "Environmental Triggers"],
    pathogenesis: "A T-cell mediated autoimmune disease. Sensitized dendritic cells activate T cells in lymph nodes, which then migrate to the skin. These T cells (Th1, Th17) release cytokines (TNF-alpha, IL-17, IL-23) that drive keratinocyte hyperproliferation, inflammation, and abnormal differentiation.",
    morphology: "Marked epidermal hyperplasia (acanthosis) with elongated rete ridges. Parakeratosis (retention of nuclei in the stratum corneum) and collections of neutrophils in the stratum corneum (Munro's microabscesses). Dilated, tortuous capillaries in the papillary dermis.",
    clinicalFeatures: "Well-demarcated, erythematous plaques with silvery-white scale. Typically affects extensor surfaces (elbows, knees), scalp, and lumbosacral region. Auspitz sign: pinpoint bleeding when scale is removed. Nail changes (pitting, onycholysis) and psoriatic arthritis can occur.",
    diagnosis: "Primarily a clinical diagnosis. A skin biopsy can confirm the diagnosis and shows characteristic histopathologic features.",
    treatment: "Topical therapy for mild disease: corticosteroids, vitamin D analogs (Calcipotriene). Phototherapy (UVB) for moderate disease. Systemic therapy for severe disease: Methotrexate, Cyclosporine, or biologics targeting TNF-alpha (Etanercept, Adalimumab) or IL-17/IL-23 pathways (Secukinumab, Ustekinumab).",
    management: "Lifestyle modifications, including stress reduction and maintaining a healthy weight. Regular use of emollients to reduce scaling and pruritus.",
    prognosis: "A chronic, lifelong condition with a relapsing and remitting course. Not curable, but manageable with treatment. Associated with increased risk of cardiovascular disease and metabolic syndrome.",
    notes: "Key histologic features are acanthosis with parakeratosis and Munro's microabscesses (neutrophils in the stratum corneum).",
    filters: {
      etiology: ["Autoimmune", "Genetic", "TNF-alpha"],
      clinical: ["Silvery Scale", "Extensor Plaques", "Auspitz Sign"],
      diagnosis: ["Clinical Diagnosis", "Skin Biopsy", "Munro Microabscess"],
      treatment: ["Topical Corticosteroids", "Phototherapy", "Biologics"]
    }
  },
  {
    id: "skin6",
    name: "Lichen Planus",
    etiology: ["Idiopathic", "Autoimmune", "Hepatitis C Association"],
    pathogenesis: "A CD8+ T-cell mediated autoimmune attack on basal keratinocytes. The specific antigen is unknown. This cytotoxic T-cell response leads to apoptosis of the basal cells, resulting in an 'interface' dermatitis.",
    morphology: "Interface dermatitis with a dense, band-like lymphocytic infiltrate hugging the dermoepidermal junction ('lichenoid infiltrate'). Basal cell vacuolization and apoptosis (colloid/civatte bodies). Hyperkeratosis, hypergranulosis (wedge-shaped), and sawtooth-shaped rete ridges.",
    clinicalFeatures: "The '6 P's': Pruritic, Purple, Polygonal, Planar, Papules, and Plaques. Fine white lines on the surface (Wickham's striae). Commonly affects flexor surfaces of wrists and ankles, as well as the oral mucosa (reticular white pattern).",
    diagnosis: "Clinical diagnosis is often sufficient. A skin biopsy confirms the diagnosis with its characteristic histopathologic findings.",
    treatment: "Topical or intralesional corticosteroids are first-line for localized disease. Systemic corticosteroids, phototherapy, or oral retinoids (Acitretin) may be used for widespread or severe cases.",
    management: "Screen for Hepatitis C, as there is a known association. Oral lesions can be painful and may require special management with topical anesthetics or steroid rinses.",
    prognosis: "Most cases of cutaneous lichen planus resolve spontaneously within 1-2 years, often leaving post-inflammatory hyperpigmentation. Oral and hypertrophic forms can be more chronic and persistent.",
    notes: "The histologic pattern of a 'sawtooth' infiltrate of lymphocytes at the dermoepidermal junction is classic for Lichen Planus.",
    filters: {
      etiology: ["Autoimmune", "Idiopathic", "Hepatitis C"],
      clinical: ["6 P's", "Wickham Striae", "Flexor Surfaces"],
      diagnosis: ["Clinical Diagnosis", "Skin Biopsy", "Lichenoid Infiltrate"],
      treatment: ["Topical Corticosteroids", "Phototherapy", "Retinoids"]
    }
  },
  {
    id: "skin7",
    name: "Seborrheic Dermatitis",
    etiology: ["Inflammatory Reaction", "Malassezia species", "Sebaceous Gland Activity"],
    pathogenesis: "An inflammatory reaction to the Malassezia yeast, a normal component of skin flora. The reaction is not an infection but an abnormal immune response to the yeast's metabolites, particularly in areas with high sebaceous gland activity. The condition is common in infants (cradle cap) and in adults, especially those with Parkinson's disease or HIV.",
    morphology: "Mounds of parakeratosis containing neutrophils and serum are present at the ostia of hair follicles (follicular lipping). Superficial perivascular and perifollicular inflammatory infiltrate of lymphocytes and neutrophils. Spongiosis may be present.",
    clinicalFeatures: "Erythematous patches with greasy, yellowish scale. Affects areas rich in sebaceous glands: scalp, eyebrows, nasolabial folds, and central chest. Can range from mild dandruff to extensive inflammatory eruption.",
    diagnosis: "Clinical diagnosis based on the characteristic appearance and distribution of the lesions.",
    treatment: "Topical antifungal agents (e.g., Ketoconazole shampoo or cream) to reduce Malassezia colonization. Mild topical corticosteroids (e.g., Hydrocortisone) to control inflammation. For infants (cradle cap), gentle washing and emollients are often sufficient.",
    management: "This is a chronic condition that requires long-term maintenance therapy to control symptoms. Medicated shampoos are often used 1-2 times per week for maintenance.",
    prognosis: "A chronic, manageable condition. It tends to relapse and remit throughout life. It is not curable but can be effectively controlled with topical treatments.",
    notes: "Associated with Malassezia yeast in seborrheic areas; presents as greasy, yellow scale in the scalp, face, and chest.",
    filters: {
      etiology: ["Malassezia", "Inflammatory", "Sebaceous Glands"],
      clinical: ["Greasy Scale", "Erythema", "Dandruff"],
      diagnosis: ["Clinical Diagnosis", "Distribution Pattern", "Follicular Lipping"],
      treatment: ["Antifungal Shampoo", "Topical Steroids", "Ketoconazole"]
    }
  },
  {
    id: "skin8",
    name: "Pemphigus Vulgaris",
    etiology: ["Autoimmune", "Type II Hypersensitivity", "Anti-Desmoglein Antibodies"],
    pathogenesis: "A type II hypersensitivity reaction where IgG autoantibodies are directed against desmoglein-3 (and often desmoglein-1), which are components of desmosomes. This disrupts intercellular connections between keratinocytes, leading to acantholysis (separation of epidermal cells).",
    morphology: "Suprabasal acantholysis, creating a blister just above the basal cell layer. The basal cells remain attached to the basement membrane, resembling a 'row of tombstones.' Direct immunofluorescence (DIF) shows a net-like pattern of intercellular IgG deposits throughout the epidermis.",
    clinicalFeatures: "Painful, flaccid bullae and erosions that rupture easily. Oral mucosal lesions are almost always present and often precede skin lesions. Positive Nikolsky sign (gentle pressure causes epidermal separation).",
    diagnosis: "Skin biopsy for H&E (suprabasal split) and DIF (intercellular IgG). Serum analysis for anti-desmoglein antibodies via ELISA confirms the diagnosis.",
    treatment: "Systemic corticosteroids (e.g., Prednisone) are the mainstay. Steroid-sparing immunosuppressants like Mycophenolate Mofetil or Azathioprine are often added. Rituximab (anti-CD20 antibody) is highly effective for refractory disease.",
    management: "Wound care for erosions to prevent secondary infection. Pain management is crucial. Dental consultation is important for managing severe oral disease.",
    prognosis: "Before corticosteroids, the disease was often fatal. With modern immunosuppressive therapy, the mortality rate is now 5-10%, usually from complications of treatment.",
    notes: "Characterized by autoantibodies against desmoglein-3, leading to suprabasal acantholysis and a 'row of tombstones' histology.",
    filters: {
      etiology: ["Autoimmune", "Anti-Desmoglein 3", "IgG"],
      clinical: ["Flaccid Bullae", "Oral Erosions", "Nikolsky Sign"],
      diagnosis: ["Skin Biopsy", "DIF", "ELISA"],
      treatment: ["Corticosteroids", "Rituximab", "Immunosuppressants"]
    }
  },
  {
    id: "skin9",
    name: "Pemphigus Foliaceus",
    etiology: ["Autoimmune", "Type II Hypersensitivity", "Anti-Desmoglein 1"],
    pathogenesis: "An autoimmune blistering disease caused by IgG autoantibodies specifically against desmoglein-1. Since desmoglein-1 is concentrated in the superficial layers of the epidermis, acantholysis occurs high up in the stratum granulosum.",
    morphology: "Subcorneal or intragranular acantholysis, creating a very superficial blister. The rest of the epidermis is intact. DIF shows intercellular IgG deposits, most prominently in the upper epidermis.",
    clinicalFeatures: "Superficial, crusted erosions and scaly patches rather than intact bullae, because the blisters are very fragile. Resembles corn flakes. Typically affects the scalp, face, and upper trunk. Mucous membranes are spared.",
    diagnosis: "Skin biopsy for H&E (subcorneal split) and DIF (superficial intercellular IgG). Serum ELISA for anti-desmoglein-1 antibodies.",
    treatment: "Generally milder than pemphigus vulgaris. Often manageable with potent topical or systemic corticosteroids. Other immunosuppressants may be used in more severe cases.",
    management: "Gentle skin care to avoid trauma and secondary infection of erosions.",
    prognosis: "Good prognosis. It is a chronic disease but is not typically life-threatening. Endemic form in Brazil is known as Fogo Selvagem.",
    notes: "Caused by autoantibodies to desmoglein-1, resulting in superficial (subcorneal) blisters and sparing of the mucous membranes.",
    filters: {
      etiology: ["Autoimmune", "Anti-Desmoglein 1", "IgG"],
      clinical: ["Superficial Erosions", "Crusted Lesions", "No Mucosal Lesions"],
      diagnosis: ["Skin Biopsy", "DIF", "ELISA"],
      treatment: ["Topical Corticosteroids", "Systemic Steroids", "Immunosuppressants"]
    }
  },
  {
    id: "skin10",
    name: "Bullous Pemphigoid",
    etiology: ["Autoimmune", "Subepidermal Blister", "Anti-Hemidesmosome"],
    pathogenesis: "An autoimmune reaction where IgG autoantibodies target components of the hemidesmosome (BPAG1 and BPAG2), which anchor basal keratinocytes to the underlying basement membrane. This leads to a separation of the entire epidermis from the dermis.",
    morphology: "Subepidermal, non-acantholytic blister. The blister roof is the full thickness of the epidermis. The blister cavity contains an eosinophil-rich inflammatory infiltrate. DIF shows a linear deposit of IgG and C3 along the basement membrane zone.",
    clinicalFeatures: "Large, tense bullae on erythematous or urticarial-appearing skin. Intensely pruritic. Bullae do not rupture easily. Negative Nikolsky sign. Mucosal involvement is less common and less severe than in pemphigus vulgaris.",
    diagnosis: "Skin biopsy for H&E (subepidermal split with eosinophils) and DIF (linear IgG/C3 at BMZ). Serum analysis for anti-BPAG1/BPAG2 antibodies via ELISA.",
    treatment: "High-potency topical corticosteroids (e.g., Clobetasol) for localized disease. Systemic corticosteroids (Prednisone) for widespread disease. Doxycycline (with or without nicotinamide) can be effective and has anti-inflammatory properties. Immunosuppressants for refractory cases.",
    management: "Symptomatic management of pruritus with antihistamines. Wound care for ruptured bullae.",
    prognosis: "A chronic disease primarily affecting the elderly. Can have significant morbidity due to pruritus and infection, but the prognosis is generally better than pemphigus vulgaris. It can remit spontaneously.",
    notes: "Autoantibodies against hemidesmosomes (BPAG1/2) cause a subepidermal split, leading to large, tense bullae and a linear IgG pattern on DIF.",
    filters: {
      etiology: ["Autoimmune", "Anti-Hemidesmosome", "BPAG2"],
      clinical: ["Tense Bullae", "Pruritus", "Negative Nikolsky"],
      diagnosis: ["Skin Biopsy", "Linear IgG on DIF", "Eosinophils"],
      treatment: ["Corticosteroids", "Doxycycline", "Topical Steroids"]
    }
  },
  {
    id: "skin11",
    name: "Mucous Membrane Pemphigoid",
    etiology: ["Autoimmune", "Subepidermal Blister", "Scarring"],
    pathogenesis: "A group of chronic autoimmune blistering diseases primarily affecting mucous membranes. Autoantibodies (IgG, IgA) target various components of the basement membrane zone, including BPAG2 and laminin 332. The inflammation leads to subepithelial blistering and subsequent scarring.",
    morphology: "Subepidermal (or subepithelial) split, similar to bullous pemphigoid. However, the infiltrate is often less eosinophil-rich, and fibrosis (scarring) in the underlying lamina propria/dermis is a key feature in chronic lesions. DIF shows linear IgG, C3, or IgA at the BMZ.",
    clinicalFeatures: "Primarily affects mucosal surfaces: oral (desquamative gingivitis), ocular (conjunctivitis, symblepharon), nasal, esophageal, and genital. Ocular involvement is most severe, as scarring can lead to blindness. Skin lesions are less common.",
    diagnosis: "Biopsy of perilesional mucosa for H&E and DIF. DIF is crucial and shows linear BMZ deposits. Serum antibody testing is often negative.",
    treatment: "Requires a multidisciplinary approach (dermatology, ophthalmology, ENT, GI). Treatment depends on severity and sites involved. Mild oral disease may respond to topical steroids. Severe or ocular disease requires systemic therapy with Dapsone, corticosteroids, and other immunosuppressants like Cyclophosphamide or Rituximab.",
    management: "Early and aggressive treatment of ocular disease is critical to prevent blindness. Esophageal involvement can lead to strictures requiring dilation.",
    prognosis: "A chronic, progressive disease. Morbidity is high due to scarring of functional mucosal sites, especially the eyes and esophagus. It is not typically fatal but severely impacts quality of life.",
    notes: "A scarring autoimmune blistering disease of mucous membranes; ocular involvement can lead to blindness.",
    filters: {
      etiology: ["Autoimmune", "Anti-BMZ", "Laminin 332"],
      clinical: ["Mucosal Erosions", "Scarring", "Desquamative Gingivitis"],
      diagnosis: ["Mucosal Biopsy", "DIF", "Symblepharon"],
      treatment: ["Immunosuppressants", "Dapsone", "Rituximab"]
    }
  },
  {
    id: "skin12",
    name: "Dermatitis Herpetiformis",
    etiology: ["Autoimmune", "Celiac Disease", "IgA Deposition"],
    pathogenesis: "An autoimmune blistering disease considered a cutaneous manifestation of celiac disease. Dietary gluten induces IgA antibodies against tissue transglutaminase (tTG) in the gut and epidermal transglutaminase (eTG) in the skin. These IgA antibodies deposit in the dermal papillae, recruiting neutrophils and causing a subepidermal split.",
    morphology: "Microabscesses containing neutrophils and fibrin at the tips of the dermal papillae. This leads to the formation of a subepidermal vesicle. DIF is pathognomonic, showing granular IgA deposits in the dermal papillae.",
    clinicalFeatures: "Intensely pruritic, grouped (herpetiform) vesicles and papules on an erythematous base. Symmetrically distributed on extensor surfaces, such as elbows, knees, and buttocks. Most patients have associated, often asymptomatic, celiac disease.",
    diagnosis: "Skin biopsy of perilesional skin for DIF is the gold standard, showing granular IgA deposits. Serum testing for anti-tTG IgA antibodies is also highly sensitive and specific for underlying celiac disease.",
    treatment: "A strict gluten-free diet is the primary treatment and can lead to resolution of both skin and gut disease over time. Dapsone provides rapid relief of skin symptoms (pruritus and lesions) but does not treat the underlying gut disease.",
    management: "All patients should be evaluated for celiac disease with serology and potentially an intestinal biopsy. Lifelong adherence to a gluten-free diet is necessary.",
    prognosis: "Excellent with a gluten-free diet. The skin lesions respond quickly to Dapsone. There is a small increased risk of small bowel lymphoma associated with untreated celiac disease.",
    notes: "Pathognomonic finding is granular IgA deposition at the tips of dermal papillae on DIF; strongly associated with celiac disease.",
    filters: {
      etiology: ["Celiac Disease", "Gluten Sensitivity", "IgA"],
      clinical: ["Intense Pruritus", "Herpetiform Vesicles", "Extensor Surfaces"],
      diagnosis: ["Granular IgA on DIF", "Anti-tTG Antibodies", "Skin Biopsy"],
      treatment: ["Gluten-Free Diet", "Dapsone", "Symptomatic Relief"]
    }
  },
  {
    id: "skin13",
    name: "Linear IgA Disease",
    etiology: ["Autoimmune", "Idiopathic", "Drug-Induced"],
    pathogenesis: "An autoimmune blistering disease characterized by the linear deposition of IgA autoantibodies at the basement membrane zone. The exact antigens can vary. A drug-induced form, most commonly caused by vancomycin, is well-recognized.",
    morphology: "A subepidermal blister with a predominantly neutrophilic infiltrate, though eosinophils can also be present. It can be histologically indistinguishable from bullous pemphigoid or dermatitis herpetiformis. DIF is diagnostic, showing a homogenous linear band of IgA along the BMZ.",
    clinicalFeatures: "Variable presentation. Can resemble bullous pemphigoid with large, tense bullae, or dermatitis herpetiformis with grouped vesicles. A 'crown of jewels' or 'string of pearls' pattern (annular arrangement of vesicles) is characteristic, especially in children.",
    diagnosis: "Skin biopsy for H&E and DIF. The pathognomonic finding is the linear deposition of IgA at the dermoepidermal junction on DIF.",
    treatment: "Dapsone or Sulfapyridine are often first-line treatments and can be very effective. Systemic corticosteroids and other immunosuppressants may be required for refractory cases. If drug-induced, cessation of the offending drug is curative.",
    management: "Careful review of medications is essential to rule out a drug trigger, especially vancomycin.",
    prognosis: "The idiopathic form can be chronic but often remits spontaneously after several years. The drug-induced form resolves upon withdrawal of the causative agent.",
    notes: "The diagnostic hallmark is the continuous linear deposition of IgA along the basement membrane zone on direct immunofluorescence.",
    filters: {
      etiology: ["Autoimmune", "IgA", "Drug-Induced"],
      clinical: ["Crown of Jewels", "Tense Bullae", "Annular Vesicles"],
      diagnosis: ["Linear IgA on DIF", "Skin Biopsy", "Neutrophilic Infiltrate"],
      treatment: ["Dapsone", "Corticosteroids", "Drug Cessation"]
    }
  },
  {
    id: "skin14",
    name: "Impetigo",
    etiology: ["Bacterial Infection", "Staphylococcus aureus", "Streptococcus pyogenes"],
    pathogenesis: "A superficial bacterial infection of the epidermis. Exotoxins produced by the bacteria (e.g., exfoliative toxins from S. aureus) cleave desmoglein-1, leading to acantholysis in the superficial epidermis and formation of a subcorneal pustule.",
    morphology: "Accumulation of neutrophils beneath the stratum corneum, forming a subcorneal pustule. Bacteria are often visible on Gram stain of the pustule contents. The surrounding epidermis shows mild spongiosis.",
    clinicalFeatures: "Presents as erythematous macules that progress to small vesicles or pustules, which then rupture to form a characteristic 'honey-colored crust.' Typically occurs on the face and extremities of children. Bullous impetigo, caused by toxin-producing S. aureus, presents with flaccid bullae.",
    diagnosis: "Primarily a clinical diagnosis based on the classic honey-colored crusting. A bacterial culture can confirm the causative organism and guide antibiotic therapy if needed.",
    treatment: "Topical antibiotics like Mupirocin are effective for localized disease. Widespread infection or bullous impetigo requires oral antibiotics that cover both S. aureus and S. pyogenes (e.g., Cephalexin, Dicloxacillin).",
    management: "Good hygiene, including hand washing and keeping lesions covered, is important to prevent spread to others (autoinoculation) and to oneself.",
    prognosis: "Excellent with appropriate antibiotic treatment. Lesions typically heal without scarring. A rare complication of streptococcal impetigo is post-streptococcal glomerulonephritis.",
    notes: "Superficial skin infection characterized by 'honey-colored crusts'; caused by S. aureus or S. pyogenes.",
    filters: {
      etiology: ["S. aureus", "S. pyogenes", "Bacterial Toxin"],
      clinical: ["Honey-Colored Crust", "Pustules", "Facial Lesions"],
      diagnosis: ["Clinical Diagnosis", "Bacterial Culture", "Gram Stain"],
      treatment: ["Mupirocin", "Cephalexin", "Topical Antibiotics"]
    }
  },
  {
    id: "skin15",
    name: "Cellulitis / Erysipelas",
    etiology: ["Bacterial Infection", "Streptococcus pyogenes", "Staphylococcus aureus"],
    pathogenesis: "An infection of the dermis and subcutaneous tissue. Bacteria gain entry through a break in the skin barrier. Erysipelas is a more superficial form involving the upper dermis and lymphatics, while cellulitis involves the deeper dermis and subcutaneous fat.",
    morphology: "Erysipelas: Significant superficial dermal edema, dilated lymphatics, and a brisk neutrophilic infiltrate in the upper dermis. Cellulitis: Neutrophilic infiltrate extends deeper into the subcutaneous tissue, often tracking between fat lobules.",
    clinicalFeatures: "Erysipelas: Presents as a well-demarcated, raised, erythematous, and painful plaque, often on the face or legs. Cellulitis: Presents as a poorly demarcated area of erythema, edema, warmth, and tenderness. Systemic symptoms like fever and chills are common with both.",
    diagnosis: "Clinical diagnosis based on physical findings. Blood cultures are usually negative. A culture of a portal of entry (e.g., an ulcer) may be helpful. Imaging can be used to rule out deeper infections like necrotizing fasciitis.",
    treatment: "Systemic antibiotics are required. For uncomplicated non-purulent cellulitis, therapy should target streptococci (e.g., Penicillin, Cephalexin). For purulent cellulitis (suggesting S. aureus), coverage for MRSA may be needed (e.g., Trimethoprim-Sulfamethoxazole, Doxycycline). Elevation of the affected limb helps reduce swelling.",
    management: "Identify and treat the portal of entry (e.g., tinea pedis, trauma). Compression therapy can help prevent recurrent cellulitis in patients with chronic edema.",
    prognosis: "Good with prompt antibiotic therapy. Recurrence is common, especially in patients with predisposing factors like lymphedema or venous insufficiency.",
    notes: "Erysipelas is a superficial cellulitis with sharp demarcation, whereas cellulitis involves deeper dermis and is poorly demarcated.",
    filters: {
      etiology: ["S. pyogenes", "S. aureus", "Bacterial"],
      clinical: ["Erythema", "Edema", "Warmth"],
      diagnosis: ["Clinical Diagnosis", "Well-Demarcated (Erysipelas)", "Poorly Demarcated"],
      treatment: ["Systemic Antibiotics", "Cephalexin", "Limb Elevation"]
    }
  },
  {
    id: "skin16",
    name: "Verruca (Wart)",
    etiology: ["Human Papillomavirus (HPV)", "Viral Infection", "Direct Contact"],
    pathogenesis: "Infection of basal keratinocytes by HPV. The virus promotes cellular proliferation by inactivating tumor suppressor proteins (p53 and Rb). This leads to hyperplastic growth of the epidermis, creating the clinical lesion.",
    morphology: "Epidermal hyperplasia (acanthosis), papillomatosis (finger-like projections), and hyperkeratosis. Koilocytes—keratinocytes with perinuclear halos and wrinkled, raisin-like nuclei—are the cytopathic hallmark of HPV infection and are found in the upper epidermal layers. Inward-curving rete ridges are often seen at the lateral borders.",
    clinicalFeatures: "Verruca vulgaris: Common warts; hyperkeratotic, exophytic papules, often on hands. Verruca plantaris: Plantar warts on soles of feet, can be painful due to inward growth. Verruca plana: Flat warts; slightly elevated, smooth papules, often on the face or dorsal hands. Thrombosed capillaries appear as black dots ('seeds').",
    diagnosis: "Primarily a clinical diagnosis. Shaving the surface reveals thrombosed capillaries, which distinguishes warts from calluses. A biopsy is rarely needed but will show characteristic koilocytic change.",
    treatment: "Many warts resolve spontaneously. Destructive therapies include salicylic acid, liquid nitrogen (cryotherapy), and laser ablation. Immunomodulatory treatments like Imiquimod can also be used. No single treatment is universally effective.",
    management: "Treatment can be painful and may cause scarring. The goal is destruction of the infected tissue with minimal damage to surrounding skin. Duct tape occlusion is a simple, non-invasive option.",
    prognosis: "Benign. Most warts, especially in children, resolve spontaneously within 2 years. Recurrence after treatment is common.",
    notes: "The histologic hallmark is koilocytic atypia, which are HPV-infected keratinocytes with perinuclear halos and shrunken, irregular nuclei.",
    filters: {
      etiology: ["HPV", "Viral Infection", "Direct Contact"],
      clinical: ["Hyperkeratotic Papule", "Thrombosed Capillaries", "Koilocytes"],
      diagnosis: ["Clinical Diagnosis", "Shaving", "Biopsy"],
      treatment: ["Cryotherapy", "Salicylic Acid", "Spontaneous Resolution"]
    }
  },
  {
    id: "skin17",
    name: "Molluscum Contagiosum",
    etiology: ["Poxvirus", "Viral Infection", "Direct Contact"],
    pathogenesis: "A cutaneous infection caused by the molluscum contagiosum virus (MCV), a type of poxvirus. The virus infects keratinocytes and induces epidermal proliferation, forming a papule. The virus replicates within the cytoplasm, creating large eosinophilic inclusions known as molluscum bodies.",
    morphology: "Cup-shaped, endophytic epidermal proliferation with a central crater filled with molluscum bodies. Molluscum bodies (Henderson-Paterson bodies) are large, eosinophilic, intracytoplasmic viral inclusions within keratinocytes that compress and displace the nucleus.",
    clinicalFeatures: "Multiple firm, dome-shaped, flesh-colored to pearly papules, typically 2-5 mm in diameter, with central umbilication. A cheesy material can be expressed from the center. Common in children, sexually active adults, and immunocompromised individuals.",
    diagnosis: "Clinical diagnosis based on the characteristic appearance of umbilicated papules. A smear of the contents can be stained to reveal the large molluscum bodies.",
    treatment: "Often self-limited and resolves spontaneously over months to years. Treatment may be desired for cosmetic reasons or to prevent transmission. Options include cryotherapy, curettage, or topical agents like cantharidin or imiquimod.",
    management: "In immunocompromised patients (e.g., HIV), lesions can be numerous, large, and persistent, requiring more aggressive therapy and management of the underlying immune deficiency.",
    prognosis: "Excellent. Lesions resolve without scarring unless there is significant inflammation or destructive treatment. The condition is benign and self-limited in immunocompetent hosts.",
    notes: "Caused by a poxvirus and characterized by umbilicated papules containing eosinophilic intracytoplasmic inclusions (molluscum bodies).",
    filters: {
      etiology: ["Poxvirus", "Viral", "Direct Contact"],
      clinical: ["Umbilicated Papules", "Dome-Shaped", "Pearly Lesions"],
      diagnosis: ["Clinical Diagnosis", "Molluscum Bodies", "Central Umbilication"],
      treatment: ["Self-Resolving", "Cryotherapy", "Curettage"]
    }
  },
  {
    id: "skin18",
    name: "Tinea (Dermatophytosis)",
    etiology: ["Dermatophyte Fungus", "Trichophyton", "Microsporum"],
    pathogenesis: "A superficial fungal infection of the keratinized tissues (skin, hair, nails) caused by dermatophytes (e.g., Trichophyton, Microsporum, Epidermophyton). The fungi produce keratinases that allow them to digest keratin and colonize the stratum corneum.",
    morphology: "Fungal hyphae are confined to the stratum corneum. A periodic acid-Schiff (PAS) stain highlights the hyphae. The underlying epidermis may show mild acanthosis and a superficial inflammatory infiltrate in the dermis.",
    clinicalFeatures: "Presentation varies by location. Tinea corporis (body): Annular ('ringworm') patch with an advancing, raised, scaly border and central clearing. Tinea cruris (jock itch): Erythematous, scaly patches in the groin. Tinea pedis (athlete's foot): Scaling and maceration in web spaces. Tinea capitis (scalp): Hair loss with scaling or black dots.",
    diagnosis: "Clinical suspicion is confirmed by direct microscopy of a potassium hydroxide (KOH) preparation of skin scrapings, which reveals septate hyphae. A fungal culture can identify the specific species.",
    treatment: "Topical antifungal creams (e.g., Clotrimazole, Terbinafine) are effective for most localized infections (corporis, cruris, pedis). Widespread infections or involvement of hair (tinea capitis) or nails (onychomycosis) require oral antifungal therapy (e.g., Terbinafine, Griseofulvin).",
    management: "Keep affected areas clean and dry. Avoid sharing towels or clothing to prevent transmission.",
    prognosis: "Good with appropriate antifungal treatment. Recurrence is possible if predisposing conditions (e.g., moisture, occlusion) persist.",
    notes: "Superficial fungal infection known as 'ringworm'; diagnosed by seeing hyphae on a KOH prep of skin scrapings.",
    filters: {
      etiology: ["Dermatophyte", "Fungal", "Trichophyton"],
      clinical: ["Ringworm", "Annular Plaque", "Central Clearing"],
      diagnosis: ["KOH Prep", "Fungal Culture", "Hyphae"],
      treatment: ["Topical Antifungals", "Oral Terbinafine", "Clotrimazole"]
    }
  },
  {
    id: "skin19",
    name: "Seborrheic Keratosis",
    etiology: ["Benign Epithelial Tumor", "Somatic Mutation", "Age-Related"],
    pathogenesis: "A common benign epidermal tumor of older individuals. Caused by somatic mutations in the FGF receptor 3 (FGFR3) gene, which promotes benign proliferation of basaloid keratinocytes.",
    morphology: "Exophytic proliferation of monotonous basaloid cells. Features include hyperkeratosis, acanthosis, and papillomatosis. Characteristic small keratin-filled cysts (horn cysts) and invaginations of keratin into the main tumor mass (pseudo-horn cysts) are seen.",
    clinicalFeatures: "Tan to dark brown, round or oval papules and plaques with a 'stuck-on,' waxy, or velvety appearance. They are extremely common, especially on the trunk, head, and neck of middle-aged and older adults.",
    diagnosis: "Clinical diagnosis based on the classic 'stuck-on' appearance. A dermatoscope can help visualize features like milia-like cysts and comedo-like openings. Biopsy is done if there is uncertainty with melanoma.",
    treatment: "No treatment is necessary as they are benign. Removal for cosmetic reasons or if they become irritated can be done with cryotherapy, curettage, or electrodessication.",
    management: "The sudden eruption of numerous seborrheic keratoses (the sign of Leser-Trélat) can be a paraneoplastic sign of an underlying internal malignancy, most commonly a gastrointestinal adenocarcinoma.",
    prognosis: "Excellent. The lesions are entirely benign with no malignant potential.",
    notes: "Benign epidermal tumor with a 'stuck-on' appearance and characteristic keratin-filled 'horn cysts' on histology.",
    filters: {
      etiology: ["Benign Tumor", "FGFR3 Mutation", "Age-Related"],
      clinical: ["Stuck-On Appearance", "Waxy Papule", "Horn Cysts"],
      diagnosis: ["Clinical Diagnosis", "Dermoscopy", "Biopsy"],
      treatment: ["No Treatment Needed", "Cryotherapy", "Curettage"]
    }
  },
  {
    id: "skin20",
    name: "Acrochordon (Skin Tag)",
    etiology: ["Benign Proliferation", "Friction", "Obesity"],
    pathogenesis: "A benign fibroepithelial polyp. The exact cause is unknown, but they are strongly associated with friction, obesity, insulin resistance, and pregnancy. They represent a focal outgrowth of normal skin components.",
    morphology: "A fibrovascular core covered by benign, often flattened (atrophic) epidermis. The central stalk contains loose collagen and blood vessels.",
    clinicalFeatures: "Soft, flesh-colored or hyperpigmented, pedunculated (stalk-like) papules. Commonly found in intertriginous areas such as the neck, axillae, and groin where skin rubs against skin or clothing.",
    diagnosis: "Clinical diagnosis based on their characteristic appearance and location.",
    treatment: "No treatment is necessary. Removal for cosmetic reasons or due to irritation can be done by simple scissor excision, cryotherapy, or electrodessication.",
    management: "Their presence, especially in large numbers, should prompt consideration of screening for insulin resistance or type 2 diabetes.",
    prognosis: "Excellent. They are completely benign with no malignant potential.",
    notes: "Benign, pedunculated fibroepithelial polyps found in areas of friction; associated with obesity and insulin resistance.",
    filters: {
      etiology: ["Friction", "Obesity", "Insulin Resistance"],
      clinical: ["Pedunculated Papule", "Flesh-Colored", "Axilla"],
      diagnosis: ["Clinical Diagnosis", "Appearance", "Location"],
      treatment: ["Scissor Excision", "Cryotherapy", "No Treatment Needed"]
    }
  },
  {
    id: "skin21",
    name: "Epithelial (Epidermal) Inclusion Cyst",
    etiology: ["Benign Cyst", "Trapped Epidermis", "Follicular Occlusion"],
    pathogenesis: "A cyst formed by the proliferation of epidermal cells within the dermis. It is thought to arise from the follicular infundibulum. The cyst wall is composed of normal epidermis that desquamates keratin into the cyst's central cavity, forming a cheesy, foul-smelling material.",
    morphology: "A dermal-based cyst lined by stratified squamous epithelium with a granular layer, identical to the normal epidermis. The cyst is filled with laminated keratin contents. Rupture of the cyst elicits a significant foreign-body giant cell reaction to the keratin.",
    clinicalFeatures: "A firm, mobile, dome-shaped subcutaneous nodule, often with a central punctum representing the blocked follicular opening. They can occur anywhere but are common on the face, neck, and trunk. They may become inflamed and painful if they rupture.",
    diagnosis: "Clinical diagnosis. Excisional biopsy is curative and provides a definitive histologic diagnosis.",
    treatment: "No treatment is necessary unless desired for cosmetic reasons or if the cyst becomes inflamed or symptomatic. Treatment is complete surgical excision of the cyst and its wall to prevent recurrence.",
    management: "Inflamed cysts may be treated with incision and drainage, along with intralesional corticosteroids or oral antibiotics, but will likely recur if the cyst wall is not removed.",
    prognosis: "Excellent. The lesions are benign. Recurrence is common if the cyst wall is not completely excised.",
    notes: "The most common cutaneous cyst; lined by epidermis with a granular layer and filled with desquamated keratin.",
    filters: {
      etiology: ["Follicular Occlusion", "Trauma", "Benign"],
      clinical: ["Subcutaneous Nodule", "Central Punctum", "Cheesy Material"],
      diagnosis: ["Clinical Diagnosis", "Excisional Biopsy", "Granular Layer"],
      treatment: ["Surgical Excision", "Incision and Drainage", "No Treatment Needed"]
    }
  },
  {
    id: "skin22",
    name: "Trichilemmal (Pilar) Cyst",
    etiology: ["Benign Cyst", "Follicular Origin", "Genetic"],
    pathogenesis: "A common cyst derived from the outer root sheath of the hair follicle. There is often an autosomal dominant inheritance pattern. The cyst wall proliferates without forming a granular layer, a process known as trichilemmal keratinization.",
    morphology: "A dermal cyst lined by stratified squamous epithelium that lacks a granular layer (in contrast to an EIC). The cyst contains dense, eosinophilic, homogenous keratin. Calcification is common.",
    clinicalFeatures: "A smooth, firm, mobile subcutaneous nodule. Over 90% occur on the scalp. They are typically more firm and less odorous than epidermal inclusion cysts. Multiple lesions are common.",
    diagnosis: "Clinical diagnosis, especially given the scalp location. Excisional biopsy is definitive.",
    treatment: "Surgical excision is the treatment of choice and is often easier than with EICs, as the thicker wall is less prone to rupture during removal.",
    management: "No management is needed unless desired for cosmetic or symptomatic reasons.",
    prognosis: "Excellent. The lesions are benign. Malignant transformation is exceedingly rare.",
    notes: "Common cyst on the scalp, lined by epithelium without a granular layer (trichilemmal keratinization).",
    filters: {
      etiology: ["Follicular Origin", "Autosomal Dominant", "Benign"],
      clinical: ["Scalp Nodule", "Firm", "Mobile"],
      diagnosis: ["Clinical Diagnosis", "No Granular Layer", "Scalp Location"],
      treatment: ["Surgical Excision", "Enucleation", "No Treatment Needed"]
    }
  },
  {
    id: "skin23",
    name: "Actinic Keratosis (Premalignant)",
    etiology: ["Chronic Sun Exposure", "UV-Induced DNA Damage", "Premalignant"],
    pathogenesis: "A premalignant lesion resulting from chronic exposure to UV radiation, which causes mutations in the TP53 tumor suppressor gene in keratinocytes. This allows for the clonal expansion of atypical epidermal cells.",
    morphology: "Basal cell atypia (pleomorphism, hyperchromasia) with intact dermis. The overlying stratum corneum shows parakeratosis. The atypical cells do not span the full thickness of the epidermis (unlike SCC in situ). The underlying dermis shows solar elastosis (blue-gray amorphous material).",
    clinicalFeatures: "Small, rough, scaly, erythematous papules or patches on sun-exposed skin, such as the face, bald scalp, and dorsal hands. Often described as feeling like 'sandpaper.'",
    diagnosis: "Clinical diagnosis, often by feel (rough texture). A shave biopsy is performed to rule out progression to squamous cell carcinoma if the lesion is indurated, tender, or rapidly growing.",
    treatment: "Lesion-directed therapies include cryotherapy or curettage. Field-directed therapies for areas with multiple AKs include topical 5-Fluorouracil, Imiquimod, or photodynamic therapy (PDT).",
    management: "Sun protection is critical to prevent new lesions. Regular skin exams are necessary to monitor for progression to invasive SCC.",
    prognosis: "The risk of progression of an individual AK to invasive SCC is low (estimated <1% per year), but patients with multiple AKs have a significantly higher cumulative risk.",
    notes: "A premalignant precursor to squamous cell carcinoma caused by sun exposure, characterized by basal atypia and parakeratosis.",
    filters: {
      etiology: ["UV Radiation", "TP53 Mutation", "Premalignant"],
      clinical: ["Sandpaper Texture", "Rough Scale", "Sun-Exposed Skin"],
      diagnosis: ["Clinical Diagnosis", "Skin Biopsy", "Basal Atypia"],
      treatment: ["Cryotherapy", "Topical 5-FU", "Photodynamic Therapy"]
    }
  },
  {
    id: "skin24",
    name: "Nevus Sebaceus (of Jadassohn)",
    etiology: ["Congenital Hamartoma", "Somatic Mutation", "Adnexal Origin"],
    pathogenesis: "A congenital hamartoma of the skin characterized by an overgrowth of epidermis, sebaceous glands, hair follicles, and apocrine glands. It is caused by postzygotic somatic mutations in PTCH or HRAS genes.",
    morphology: "Infancy: Immature hair follicles and sebaceous glands. Puberty: Marked sebaceous gland hyperplasia, papillomatous epidermal hyperplasia, and abortive hair follicles. In adulthood, secondary benign or malignant tumors can arise within the lesion.",
    clinicalFeatures: "Presents at birth or in early infancy as a solitary, well-demarcated, hairless, waxy, yellow-orange plaque, most commonly on the scalp or face. It becomes more verrucous and nodular during puberty.",
    diagnosis: "Clinical diagnosis. A biopsy may be performed if there is concern for malignant transformation.",
    treatment: "Historically, prophylactic excision was recommended due to the risk of secondary malignancy. Current management often involves observation, with excision reserved for lesions that change suspiciously or for cosmetic reasons.",
    management: "Monitor for the development of secondary neoplasms, the most common of which is a benign trichoblastoma. Basal cell carcinoma is the most common malignant tumor to arise, though this is less frequent than once thought.",
    prognosis: "Good. The main risk is the development of a secondary neoplasm within the lesion later in life.",
    notes: "Congenital, hairless, waxy plaque on the scalp or face that can develop secondary tumors, most commonly a benign trichoblastoma.",
    filters: {
      etiology: ["Congenital Hamartoma", "Somatic Mutation", "Adnexal"],
      clinical: ["Hairless Plaque", "Yellow-Orange", "Scalp Lesion"],
      diagnosis: ["Clinical Diagnosis", "Biopsy", "Sebaceous Hyperplasia"],
      treatment: ["Observation", "Surgical Excision", "Monitoring"]
    }
  },
  {
    id: "skin25",
    name: "Syringoma",
    etiology: ["Benign Adnexal Tumor", "Eccrine Duct Origin", "Idiopathic"],
    pathogenesis: "A benign tumor of the intraepidermal portion of eccrine sweat ducts. The exact cause is unknown, but they are more common in women and may have a familial component.",
    morphology: "Nests and ducts of basaloid epithelial cells embedded in a fibrous stroma in the superficial dermis. The ducts are lined by two rows of flat epithelial cells and have a characteristic 'comma' or 'tadpole' shape with amorphous luminal secretions.",
    clinicalFeatures: "Multiple, small (1-3 mm), skin-colored to yellowish papules. They are most commonly found on the lower eyelids and upper cheeks. They are asymptomatic.",
    diagnosis: "Clinical diagnosis. A biopsy can confirm the diagnosis if there is uncertainty.",
    treatment: "Treatment is not medically necessary. For cosmetic concerns, destructive methods like light electrodessication, laser ablation, or excision can be used, but carry a risk of scarring and recurrence.",
    management: "Reassurance that the lesions are benign.",
    prognosis: "Excellent. The lesions are entirely benign and do not undergo malignant transformation.",
    notes: "Benign eccrine duct tumors presenting as multiple small, skin-colored papules, typically on the lower eyelids.",
    filters: {
      etiology: ["Benign Adnexal", "Eccrine Duct", "Idiopathic"],
      clinical: ["Periorbital Papules", "Skin-Colored", "Small Papules"],
      diagnosis: ["Clinical Diagnosis", "Biopsy", "Tadpole Ducts"],
      treatment: ["No Treatment Needed", "Electrodessication", "Laser"]
    }
  },
  {
    id: "skin26",
    name: "Cylindroma ('Turban Tumor')",
    etiology: ["Benign Adnexal Tumor", "Apocrine/Eccrine Origin", "Genetic"],
    pathogenesis: "A benign adnexal tumor. Multiple lesions are associated with an autosomal dominant mutation in the CYLD gene, a tumor suppressor. Solitary lesions are sporadic. The tumor shows differentiation towards sweat glands.",
    morphology: "Nests of basaloid tumor cells that fit together like pieces of a 'jigsaw puzzle' in the dermis. The nests are surrounded by a thick, eosinophilic, PAS-positive basement membrane material. Two cell populations are present: small cells with dark nuclei peripherally and larger cells with pale nuclei centrally.",
    clinicalFeatures: "Presents as solitary or multiple firm, smooth, pink to red nodules. Most common on the scalp and face. When multiple lesions coalesce on the scalp, they can form a 'turban tumor.'",
    diagnosis: "Clinical presentation and confirmed by skin biopsy, which shows the characteristic 'jigsaw puzzle' pattern.",
    treatment: "Surgical excision is the treatment of choice for symptomatic or cosmetically bothersome lesions.",
    management: "Patients with multiple cylindromas (cylindromatosis) should be evaluated for Brooke-Spiegler syndrome, which also includes spiradenomas and trichoepitheliomas, and counseled on the genetic implications.",
    prognosis: "Excellent. Malignant transformation is very rare but can occur in long-standing, large lesions.",
    notes: "Benign adnexal tumor with a 'jigsaw puzzle' histology; multiple lesions on the scalp can form a 'turban tumor' and are associated with CYLD mutations.",
    filters: {
      etiology: ["CYLD Mutation", "Adnexal Tumor", "Autosomal Dominant"],
      clinical: ["Turban Tumor", "Scalp Nodules", "Pink Papules"],
      diagnosis: ["Skin Biopsy", "Jigsaw Puzzle", "Basement Membrane"],
      treatment: ["Surgical Excision", "Observation", "Genetic Counseling"]
    }
  },
  {
    id: "skin27",
    name: "Pilomatricoma",
    etiology: ["Benign Adnexal Tumor", "Hair Matrix Origin", "CTNNB1 Mutation"],
    pathogenesis: "A benign tumor derived from hair matrix cells. Most cases are associated with activating mutations in the CTNNB1 gene, which encodes beta-catenin. This leads to proliferation of matrix-forming cells that undergo faulty keratinization.",
    morphology: "A well-circumscribed dermal nodule composed of islands of epithelial cells. There are two main cell types: peripheral, small, basophilic basaloid cells (matrical cells) and central, eosinophilic 'ghost cells' (anucleated squamous cells with a shadow of a nucleus). Foreign-body giant cell reaction and calcification are common.",
    clinicalFeatures: "A solitary, deep-seated, rock-hard subcutaneous nodule, usually 0.5-3 cm in diameter. Most common on the head, neck, and upper extremities of children and young adults. The overlying skin may have a bluish hue. The 'tent sign' (stretching the skin creates multiple facets) is characteristic.",
    diagnosis: "Clinical suspicion is confirmed by excisional biopsy.",
    treatment: "Complete surgical excision is the standard treatment and is curative.",
    management: "No further management is needed after complete excision.",
    prognosis: "Excellent. Recurrence is rare after complete excision. Malignant transformation is exceedingly rare.",
    notes: "Benign hair matrix tumor characterized by basaloid cells and eosinophilic 'ghost cells' on histology; presents as a rock-hard nodule in a child or young adult.",
    filters: {
      etiology: ["Hair Matrix", "CTNNB1 Mutation", "Benign"],
      clinical: ["Rock-Hard Nodule", "Childhood", "Tent Sign"],
      diagnosis: ["Excisional Biopsy", "Ghost Cells", "Basaloid Cells"],
      treatment: ["Surgical Excision", "Curative", "No Recurrence"]
    }
  },
  {
    id: "skin28",
    name: "Junctional Nevus",
    etiology: ["Benign Melanocytic Tumor", "BRAF Mutation", "Sun Exposure"],
    pathogenesis: "A benign proliferation of single melanocytes and small nests of melanocytes confined to the dermoepidermal (DE) junction. They are thought to be the earliest stage in the life cycle of a common acquired mole.",
    morphology: "Rounded nests of uniform melanocytes located at the tips of rete ridges at the DE junction. The melanocytes have uniform, round nuclei, inconspicuous nucleoli, and scant cytoplasm. There is no significant atypia or mitotic activity.",
    clinicalFeatures: "A flat (macular) or slightly raised (papular), uniformly brown to black lesion, typically less than 6 mm in diameter with a regular border and symmetric shape.",
    diagnosis: "Clinical diagnosis, often with the aid of dermoscopy. Biopsy is performed if there are atypical features concerning for melanoma.",
    treatment: "No treatment is necessary. Excision can be performed for cosmetic reasons or if the lesion changes.",
    management: "Observation. Patients should be educated on self-skin exams to monitor for changes.",
    prognosis: "Excellent. These are benign lesions.",
    notes: "A flat, benign mole where melanocyte nests are confined to the dermoepidermal junction.",
    filters: {
      etiology: ["Melanocytic", "Benign", "BRAF"],
      clinical: ["Flat Macule", "Uniform Brown", "Symmetric"],
      diagnosis: ["Clinical Diagnosis", "Dermoscopy", "DEJ Nests"],
      treatment: ["Observation", "Excision", "No Treatment Needed"]
    }
  },
  {
    id: "skin29",
    name: "Compound Nevus",
    etiology: ["Benign Melanocytic Tumor", "BRAF Mutation", "Maturation"],
    pathogenesis: "A benign proliferation of melanocytes involving both the dermoepidermal junction and the underlying dermis. It represents a later stage in the evolution of a mole, where junctional nests have 'dropped off' into the dermis.",
    morphology: "Nests of melanocytes are present at the DE junction (like a junctional nevus) and within the dermis. The dermal component typically shows 'maturation,' where the melanocytes become smaller, produce less pigment, and acquire a more fusiform shape with increasing depth.",
    clinicalFeatures: "A raised, dome-shaped papule, typically light to dark brown. It is usually symmetric with regular borders. It may have a slightly warty or cobblestone-like surface.",
    diagnosis: "Clinical diagnosis, often with dermoscopy. Biopsy is performed for atypical or changing lesions.",
    treatment: "No treatment is necessary. Shave or excisional biopsy can be performed for cosmetic reasons or if there is concern for malignancy.",
    management: "Observation.",
    prognosis: "Excellent. These are benign lesions.",
    notes: "A raised, benign mole with melanocyte nests at both the DE junction and in the dermis.",
    filters: {
      etiology: ["Melanocytic", "Benign", "Maturation"],
      clinical: ["Raised Papule", "Dome-Shaped", "Brown"],
      diagnosis: ["Clinical Diagnosis", "Dermoscopy", "Junctional and Dermal Nests"],
      treatment: ["Observation", "Excision", "No Treatment Needed"]
    }
  },
  {
    id: "skin30",
    name: "Intradermal Nevus",
    etiology: ["Benign Melanocytic Tumor", "Maturation", "Age-Related"],
    pathogenesis: "The final stage in the life cycle of a common acquired mole, where the junctional component has disappeared, and the melanocyte nests are confined entirely to the dermis.",
    morphology: "Nests and cords of melanocytes located entirely within the dermis. The junctional component is absent. The cells show orderly maturation with depth, becoming smaller and resembling neural cells at the base (neurotization).",
    clinicalFeatures: "A skin-colored or light brown, soft, dome-shaped papule or nodule. It is common in adults and may have coarse hairs growing from it. They are often found on the face.",
    diagnosis: "Clinical diagnosis. Biopsy is rarely needed unless the lesion changes or the diagnosis is uncertain.",
    treatment: "No treatment is necessary. Shave removal or excision can be performed for cosmetic reasons or if the lesion is frequently irritated.",
    management: "Observation.",
    prognosis: "Excellent. These are benign lesions with virtually no potential for malignant transformation.",
    notes: "A benign, often skin-colored, dome-shaped mole where melanocyte nests are confined to the dermis.",
    filters: {
      etiology: ["Melanocytic", "Benign", "Age-Related"],
      clinical: ["Dome-Shaped Papule", "Skin-Colored", "Facial Lesion"],
      diagnosis: ["Clinical Diagnosis", "Dermal Nests", "Neurotization"],
      treatment: ["Observation", "Shave Removal", "No Treatment Needed"]
    }
  },
  {
    id: "skin31",
    name: "Dysplastic Nevus (Atypical Nevus)",
    etiology: ["Melanoma Precursor", "Familial/Sporadic", "CDKN2A Mutation"],
    pathogenesis: "A nevus with atypical clinical and histologic features. It is considered a potential precursor to melanoma and a marker of increased melanoma risk. Sporadic cases are linked to BRAF mutations, while familial forms (Atypical Mole Syndrome) are linked to germline mutations in the CDKN2A tumor suppressor gene.",
    morphology: "Architectural and cytologic atypia. Nests at the DE junction are often enlarged, irregular, and may fuse ('bridge') with adjacent rete ridges. Cytologic atypia includes enlarged, pleomorphic, hyperchromatic nuclei. Lamellar fibrosis (concentric eosinophilic fibrosis around rete ridges) and a lymphocytic infiltrate are common.",
    clinicalFeatures: "Often larger than common nevi (>5 mm), with an irregular border, variegated color (mixtures of tan, brown, pink), and an asymmetric shape. They have both macular and papular components ('fried egg' appearance).",
    diagnosis: "Clinical diagnosis of an 'atypical' mole warrants an excisional biopsy for definitive histologic diagnosis and to rule out melanoma.",
    treatment: "Complete excision with narrow (1-2 mm) margins is recommended for nevi with moderate to severe atypia or if the initial biopsy had positive margins.",
    management: "Patients with multiple dysplastic nevi or a family history of melanoma (Atypical Mole Syndrome) require regular total body skin examinations and should practice strict sun protection.",
    prognosis: "The risk of a single dysplastic nevus transforming into melanoma is very low. However, having multiple dysplastic nevi significantly increases a person's lifetime risk of developing melanoma elsewhere on the skin.",
    notes: "An atypical mole that is a marker for increased melanoma risk; histologically shows architectural disorder and cytologic atypia.",
    filters: {
      etiology: ["Melanoma Precursor", "CDKN2A", "BRAF"],
      clinical: ["Asymmetry", "Irregular Border", "Variegated Color"],
      diagnosis: ["Excisional Biopsy", "Architectural Atypia", "Lamellar Fibrosis"],
      treatment: ["Excision", "Observation", "Skin Exams"]
    }
  },
  {
    id: "skin32",
    name: "Congenital Nevus",
    etiology: ["Congenital Melanocytic", "NRAS Mutation", "Developmental Anomaly"],
    pathogenesis: "A melanocytic nevus that is present at or shortly after birth. They are caused by somatic mutations (most commonly in NRAS) during embryonic development. The proliferating melanocytes track along neurovascular structures, leading to deep dermal and sometimes subcutaneous involvement.",
    morphology: "Similar to acquired nevi but typically larger and deeper. Melanocytes are often found deep in the dermis, surrounding adnexal structures (hair follicles, sweat glands) and neurovascular bundles.",
    clinicalFeatures: "Vary in size from small (<1.5 cm) to giant (>20 cm). They are often papular or plaque-like, may have a mammillated surface, and frequently exhibit hypertrichosis (excessive hair growth).",
    diagnosis: "Clinical diagnosis based on presence at birth. Biopsy may be performed if there are concerning changes.",
    treatment: "Management depends on size. Small and medium congenital nevi are typically monitored. Prophylactic excision of giant congenital nevi is often recommended due to an increased lifetime risk of developing melanoma, although the exact risk is debated.",
    management: "Regular follow-up and skin exams are crucial, especially for large or giant nevi, to monitor for nodularity, color change, or ulceration, which are signs of potential malignant transformation.",
    prognosis: "The lifetime risk of melanoma development is significantly increased in giant congenital nevi (estimated 2-5%), and the melanoma can arise deep within the lesion. The risk for small/medium nevi is much lower.",
    notes: "A mole present at birth; giant congenital nevi have an increased risk of developing melanoma.",
    filters: {
      etiology: ["Congenital", "NRAS Mutation", "Melanocytic"],
      clinical: ["Present at Birth", "Hypertrichosis", "Giant Nevus"],
      diagnosis: ["Clinical Diagnosis", "Deep Dermal Component", "Adnexal Involvement"],
      treatment: ["Observation", "Prophylactic Excision", "Monitoring"]
    }
  },
  {
    id: "skin33",
    name: "Blue Nevus",
    etiology: ["Benign Melanocytic", "Dermal Melanocytes", "GNAQ/GNA11 Mutation"],
    pathogenesis: "A benign proliferation of dendritic, heavily pigmented melanocytes in the mid to deep dermis. It is caused by somatic activating mutations in GNAQ or GNA11. The blue color is a result of the Tyndall effect, where shorter blue light wavelengths are reflected back to the observer from the deep dermal pigment.",
    morphology: "Elongated and dendritic melanocytes, heavily laden with fine melanin granules, arranged in fascicles in the mid to deep dermis. There is often associated dermal fibrosis. The overlying epidermis is normal.",
    clinicalFeatures: "A solitary, uniform, blue to gray-black, dome-shaped papule or nodule, typically less than 1 cm. Common locations include the dorsal hands and feet, scalp, and buttocks.",
    diagnosis: "Clinical diagnosis. Dermoscopy shows a homogenous blue-gray pattern. Excision is often performed because its dark color can mimic nodular melanoma.",
    treatment: "Excisional biopsy is recommended if the diagnosis is uncertain or if the lesion changes, to rule out melanoma.",
    management: "Observation for stable, classic-appearing lesions.",
    prognosis: "Excellent. These are benign lesions. Malignant transformation is rare but can occur.",
    notes: "Benign dermal proliferation of heavily pigmented dendritic melanocytes; the blue color is due to the Tyndall effect.",
    filters: {
      etiology: ["Dermal Melanocytes", "GNAQ Mutation", "Benign"],
      clinical: ["Blue Papule", "Tyndall Effect", "Dorsal Hands"],
      diagnosis: ["Clinical Diagnosis", "Dermoscopy", "Excisional Biopsy"],
      treatment: ["Observation", "Excision", "No Treatment Needed"]
    }
  },
  {
    id: "skin34",
    name: "Spitz Nevus",
    etiology: ["Benign Melanocytic", "Children/Young Adults", "HRAS Mutation/Kinase Fusions"],
    pathogenesis: "A benign melanocytic nevus that can mimic melanoma both clinically and histologically. They often have activating HRAS mutations or, more commonly, kinase fusions (e.g., ALK, ROS1, NTRK1).",
    morphology: "Typically symmetric and well-circumscribed. Composed of large, plump, spindled and/or epithelioid melanocytes with abundant eosinophilic cytoplasm and large nuclei. Mitotic figures can be present but are typically deep and not atypical. Kamino bodies (dull pink, eosinophilic globules at the DE junction) are a characteristic feature.",
    clinicalFeatures: "A rapidly growing, pink or red, dome-shaped papule or nodule, typically on the face or extremities of a child or young adult. Also known as a benign juvenile melanoma (an outdated term).",
    diagnosis: "Excisional biopsy is mandatory due to its histologic overlap with melanoma. Differentiating a Spitz nevus from a spitzoid melanoma can be one of the most challenging diagnoses in dermatopathology.",
    treatment: "Complete excision is the standard of care.",
    management: "After complete excision of a classic Spitz nevus, no further treatment is needed. Atypical Spitz tumors may require wider excision or sentinel lymph node biopsy depending on the degree of atypia.",
    prognosis: "Excellent for classic Spitz nevi. The prognosis for atypical Spitz tumors is less certain.",
    notes: "Benign 'melanoma mimic' in children, characterized by plump spindle/epithelioid cells and Kamino bodies.",
    filters: {
      etiology: ["Melanoma Mimic", "Kinase Fusion", "HRAS Mutation"],
      clinical: ["Pink Nodule", "Rapid Growth", "Childhood"],
      diagnosis: ["Excisional Biopsy", "Spindle Cells", "Kamino Bodies"],
      treatment: ["Complete Excision", "Observation", "Pathology Review"]
    }
  },
  {
    id: "skin35",
    name: "Dermatofibroma (Fibrous Histiocytoma)",
    etiology: ["Benign Mesenchymal Tumor", "Fibroblastic/Histiocytic", "Trauma-Related"],
    pathogenesis: "A common benign dermal proliferation of fibroblasts and histiocytes. It is considered by many to be a reactive process, often occurring at sites of minor trauma or insect bites.",
    morphology: "A well-demarcated but unencapsulated nodule in the mid-dermis composed of bland, spindle-shaped fibroblasts arranged in short fascicles. A characteristic feature is 'collagen trapping,' where the proliferating cells entrap thick collagen bundles at the periphery of the lesion. Overlying epidermal hyperplasia is common.",
    clinicalFeatures: "A firm, skin-colored to brown papule or nodule, often on the lower extremities. The 'dimple sign' or 'Fitzpatrick's sign' is characteristic: lateral pinching of the lesion causes it to retract or dimple downwards.",
    diagnosis: "Clinical diagnosis, confirmed by the dimple sign. A biopsy can be performed if the diagnosis is uncertain.",
    treatment: "No treatment is necessary. Shave or excisional removal can be performed for cosmetic reasons or if symptomatic.",
    management: "Reassurance of its benign nature.",
    prognosis: "Excellent. The lesion is benign and does not recur if completely excised.",
    notes: "Benign fibroblastic proliferation on the legs that shows a positive 'dimple sign' on lateral compression.",
    filters: {
      etiology: ["Benign Mesenchymal", "Fibroblastic", "Reactive"],
      clinical: ["Dimple Sign", "Firm Papule", "Lower Extremities"],
      diagnosis: ["Clinical Diagnosis", "Collagen Trapping", "Spindle Cells"],
      treatment: ["No Treatment Needed", "Excision", "Observation"]
    }
  },
  {
    id: "skin36",
    name: "Lipoma",
    etiology: ["Benign Mesenchymal Tumor", "Adipose Tissue", "Idiopathic"],
    pathogenesis: "A benign tumor composed of mature adipose tissue (fat cells). They are the most common soft tissue tumor in adults. The etiology is unknown, but some are associated with specific chromosomal rearrangements.",
    morphology: "A well-encapsulated, lobulated mass of mature, univacuolated adipocytes that are uniform in size and shape, identical to normal adult fat. A thin fibrous capsule surrounds the tumor.",
    clinicalFeatures: "A soft, mobile, painless subcutaneous nodule. They can range in size from small to very large and can occur anywhere on the body, but are most common on the trunk and proximal extremities.",
    diagnosis: "Clinical diagnosis based on the soft, mobile character of the subcutaneous mass. Imaging (ultrasound or MRI) can confirm the fatty nature. Biopsy is rarely needed unless there are atypical features concerning for a liposarcoma (e.g., rapid growth, pain, deep location).",
    treatment: "No treatment is necessary. Surgical excision can be performed for cosmetic reasons, if the lipoma is painful, or if it restricts movement.",
    management: "Observation. Rapid growth or pain should prompt re-evaluation to rule out malignancy.",
    prognosis: "Excellent. Lipomas are benign and do not undergo malignant transformation.",
    notes: "Extremely common, benign tumor of mature fat cells, presenting as a soft, mobile, painless subcutaneous nodule.",
    filters: {
      etiology: ["Benign Adipose", "Mesenchymal", "Idiopathic"],
      clinical: ["Soft Nodule", "Mobile", "Painless"],
      diagnosis: ["Clinical Diagnosis", "Ultrasound", "Excisional Biopsy"],
      treatment: ["No Treatment Needed", "Surgical Excision", "Observation"]
    }
  },
  {
    id: "skin37",
    name: "Angioma (Cherry Hemangioma)",
    etiology: ["Benign Vascular Proliferation", "Age-Related", "Idiopathic"],
    pathogenesis: "A very common benign vascular proliferation, also known as a senile angioma or Campbell de Morgan spot. They consist of a localized proliferation of capillaries and post-capillary venules.",
    morphology: "A well-circumscribed proliferation of dilated capillaries and venules lined by bland endothelial cells, located in the papillary dermis. The overlying epidermis is often thinned.",
    clinicalFeatures: "Small, bright red to violaceous, dome-shaped papules. They are most common on the trunk and proximal extremities and increase in number with age, typically appearing in the third or fourth decade.",
    diagnosis: "Clinical diagnosis based on their characteristic appearance.",
    treatment: "No treatment is necessary. For cosmetic reasons, they can be removed with electrocautery, laser therapy, or shave excision.",
    management: "Reassurance of their benign nature.",
    prognosis: "Excellent. They are entirely benign.",
    notes: "Common, benign, bright red vascular papules that increase in number with age.",
    filters: {
      etiology: ["Benign Vascular", "Age-Related", "Capillary Proliferation"],
      clinical: ["Cherry Red Papule", "Trunk", "Dome-Shaped"],
      diagnosis: ["Clinical Diagnosis", "Appearance", "Dermoscopy"],
      treatment: ["No Treatment Needed", "Laser", "Electrocautery"]
    }
  },
  {
    id: "skin38",
    name: "Pyogenic Granuloma (Lobular Capillary Hemangioma)",
    etiology: ["Reactive Vascular Proliferation", "Trauma", "Hormonal"],
    pathogenesis: "A reactive vascular proliferation, not a true granuloma and not infectious. It is a rapidly growing proliferation of capillaries, often occurring at a site of minor trauma. It is also common in pregnancy ('pregnancy tumor'), suggesting a hormonal influence.",
    morphology: "A polypoid, exophytic proliferation of capillaries arranged in lobules, separated by fibrous septa. The surface is often ulcerated and covered by a fibrinous exudate. The endothelial cells are plump but bland.",
    clinicalFeatures: "A solitary, friable, bright red, pedunculated papule or nodule that grows rapidly over weeks. It bleeds easily with minor trauma. Common sites include the fingers, lips, and oral mucosa (especially the gingiva in pregnant women).",
    diagnosis: "Clinical diagnosis. A biopsy is often performed (shave or excision) to confirm the diagnosis and rule out amelanotic melanoma, which can have a similar appearance.",
    treatment: "Shave excision with cauterization of the base is the standard treatment. Recurrence is common if the base is not adequately treated.",
    management: "In pregnant women, lesions may resolve spontaneously after delivery.",
    prognosis: "Excellent. The lesion is benign. Recurrence is the main issue if not completely removed.",
    notes: "A reactive, rapidly growing, friable red papule that bleeds easily; histologically a lobular proliferation of capillaries.",
    filters: {
      etiology: ["Reactive Vascular", "Trauma", "Pregnancy"],
      clinical: ["Friable Red Papule", "Rapid Growth", "Bleeds Easily"],
      diagnosis: ["Clinical Diagnosis", "Biopsy", "Lobular Capillaries"],
      treatment: ["Shave Excision", "Cauterization", "Curettage"]
    }
  },
  {
    id: "skin39",
    name: "Keloid",
    etiology: ["Aberrant Wound Healing", "Excess Collagen", "Genetic Predisposition"],
    pathogenesis: "An abnormal, exuberant healing response to skin injury, where scar tissue grows beyond the boundaries of the original wound. There is an overproduction of collagen (types I and III) by fibroblasts that fail to undergo apoptosis. Individuals with darker skin types and a family history are at higher risk.",
    morphology: "Large, thick, hyalinized, eosinophilic collagen bundles arranged in disorganized nodules in the dermis. In contrast to a normal scar, these collagen bundles are much larger and more haphazard. The overlying epidermis is usually atrophic, and adnexal structures are absent.",
    clinicalFeatures: "A firm, rubbery, shiny nodule or plaque that extends beyond the site of original injury. They can be pruritic or painful and are most common on the earlobes, chest, shoulders, and upper back. They do not regress and may continue to grow over time.",
    diagnosis: "Clinical diagnosis based on the appearance of the scar and the history of it growing beyond the original wound margins. A hypertrophic scar, in contrast, remains within the boundaries of the original wound.",
    treatment: "Difficult to treat and has a high recurrence rate. First-line therapy is intralesional corticosteroid injections to reduce inflammation and collagen synthesis. Other options include silicone gel sheeting, cryotherapy, and surgical excision, often combined with adjuvant therapies like post-operative radiation or steroid injections to prevent recurrence.",
    management: "Prevention is key for at-risk individuals. Avoid non-essential cosmetic procedures. Treat wounds promptly and properly.",
    prognosis: "A benign condition, but can cause significant cosmetic disfigurement and symptoms. Treatment is often frustrating due to high recurrence rates.",
    notes: "An overgrowth of scar tissue that extends beyond the original wound boundaries, composed of thick, hyalinized collagen bundles.",
    filters: {
      etiology: ["Abnormal Healing", "Collagen Overproduction", "Genetic"],
      clinical: ["Beyond Wound Borders", "Rubbery Nodule", "Earlobe"],
      diagnosis: ["Clinical Diagnosis", "History", "Appearance"],
      treatment: ["Intralesional Steroids", "Silicone Sheeting", "Excision"]
    }
  },
  {
    id: "skin40",
    name: "Basal Cell Carcinoma (BCC)",
    etiology: ["Malignant Epithelial Tumor", "Chronic Sun Exposure", "PTCH Gene Mutation"],
    pathogenesis: "The most common human cancer. Arises from basal cells of the epidermis and hair follicles. The key driver is UV-induced DNA damage leading to mutations that cause constitutive activation of the Hedgehog signaling pathway, most commonly through loss-of-function mutations in the PTCH tumor suppressor gene.",
    morphology: "Nodules of basaloid cells with scant cytoplasm and hyperchromatic nuclei, showing peripheral palisading (nuclei at the edge of nests align in a row). The tumor nests are embedded in a mucinous stroma and often show retraction artifact (clefting) from the surrounding stroma.",
    clinicalFeatures: "Classic presentation (nodular BCC) is a pearly papule or nodule with overlying telangiectasias. It may have a rolled border and central ulceration ('rodent ulcer'). Other types include superficial (scaly red patch) and morpheaform (scar-like plaque). Occurs on sun-exposed skin, especially the face.",
    diagnosis: "Shave or punch biopsy for histologic confirmation.",
    treatment: "Standard excision or Mohs micrographic surgery (for high-risk areas like the face) offers the highest cure rates. Other options for superficial lesions include electrodessication and curettage, topical 5-FU or Imiquimod, and radiation.",
    management: "Regular skin surveillance is required as patients are at high risk for developing new skin cancers. Sun protection is critical.",
    prognosis: "Excellent. BCC is locally destructive but has an extremely low metastatic potential. Cure rates with appropriate treatment are >95%.",
    notes: "Most common skin cancer; presents as a pearly papule with telangiectasias and shows peripheral palisading of basaloid cells on histology.",
    filters: {
      etiology: ["UV Radiation", "PTCH Mutation", "Hedgehog Pathway"],
      clinical: ["Pearly Papule", "Telangiectasia", "Rolled Border"],
      diagnosis: ["Skin Biopsy", "Peripheral Palisading", "Stroma Retraction"],
      treatment: ["Mohs Surgery", "Excision", "ED&C"]
    }
  },
  {
    id: "skin41",
    name: "Squamous Cell Carcinoma (SCC)",
    etiology: ["Malignant Epithelial Tumor", "Chronic Sun Exposure", "TP53 Mutation"],
    pathogenesis: "A malignant tumor of epidermal keratinocytes. The most important cause is UV-induced DNA damage, leading to mutations in genes like TP53. Other risk factors include chronic immunosuppression, chronic inflammatory conditions (e.g., burn scars, ulcers), and HPV infection (especially for genital SCC).",
    morphology: "Invasive nests and sheets of atypical squamous cells originating from the epidermis and extending into the dermis. The degree of differentiation varies; well-differentiated tumors show extensive keratinization and form 'keratin pearls.' In situ SCC (Bowen disease) shows full-thickness epidermal atypia without dermal invasion.",
    clinicalFeatures: "Highly variable presentation. Typically an indurated, scaly, or ulcerated papule or plaque on sun-exposed skin. It may grow rapidly and is often tender or painful. Bowen disease presents as a well-demarcated, scaly red patch.",
    diagnosis: "Shave or punch biopsy for histologic confirmation.",
    treatment: "Surgical excision or Mohs surgery is the standard of care. Radiation can be used for non-surgical candidates or as adjuvant therapy. Metastatic or advanced disease may be treated with immunotherapy (e.g., Cemiplimab) or chemotherapy.",
    management: "Close follow-up is required due to risk of recurrence and metastasis. Lymph node examination is important, especially for high-risk tumors (large, deep, poorly differentiated).",
    prognosis: "Prognosis is generally very good for most cutaneous SCCs, with >90% cure rates. However, it has a higher metastatic potential than BCC, especially for large, deep, or poorly differentiated tumors, or those arising in immunosuppressed patients.",
    notes: "Malignant tumor of keratinocytes linked to sun exposure; histologically shows invasive nests of atypical squamous cells, often with keratin pearl formation.",
    filters: {
      etiology: ["UV Radiation", "TP53 Mutation", "Immunosuppression"],
      clinical: ["Indurated Papule", "Scaly Plaque", "Ulceration"],
      diagnosis: ["Skin Biopsy", "Keratin Pearls", "Atypical Keratinocytes"],
      treatment: ["Excision", "Mohs Surgery", "Radiation"]
    }
  },
  {
    id: "skin42",
    name: "Keratoacanthoma (KA)",
    etiology: ["Low-Grade SCC Variant", "Sun Exposure", "Rapid Growth"],
    pathogenesis: "A rapidly growing epithelial tumor, now widely considered a well-differentiated variant of SCC. It is also linked to sun exposure and arises from hair follicle epithelium.",
    morphology: "A symmetric, cup-shaped, exophytic nodule with a central keratin-filled crater. It is composed of well-differentiated squamous epithelium with glassy, eosinophilic cytoplasm. It can be difficult to distinguish from invasive SCC on a superficial biopsy.",
    clinicalFeatures: "Characterized by a history of very rapid growth over a few weeks to months, forming a volcano-like nodule with a central keratin plug. It may undergo spontaneous involution if left untreated.",
    diagnosis: "Excisional biopsy is often recommended to allow for evaluation of the entire architecture and to definitively rule out a more aggressive SCC.",
    treatment: "Surgical excision is the standard treatment, as it can be clinically and histologically indistinguishable from SCC and some may progress. Other destructive methods or intralesional methotrexate can also be used.",
    management: "Treated as a well-differentiated SCC.",
    prognosis: "Excellent. Metastasis is extremely rare. Many will resolve on their own, but this course is unpredictable and leaves a scar.",
    notes: "A rapidly growing, volcano-shaped nodule with a central keratin plug, considered a variant of well-differentiated SCC.",
    filters: {
      etiology: ["SCC Variant", "Sun Exposure", "Follicular Origin"],
      clinical: ["Rapid Growth", "Volcano Nodule", "Keratin Plug"],
      diagnosis: ["Excisional Biopsy", "Cup-Shaped", "Glassy Cytoplasm"],
      treatment: ["Surgical Excision", "Observation", "Intralesional Methotrexate"]
    }
  },
  {
    id: "skin43",
    name: "Superficial Spreading Melanoma",
    etiology: ["Malignant Melanocytic Tumor", "Sun Exposure", "BRAF Mutation"],
    pathogenesis: "The most common type of melanoma. It arises from a precursor nevus or de novo and is strongly associated with intermittent, intense sun exposure. Activating mutations in BRAF (V600E) are common. It is characterized by an initial radial growth phase (horizontal spread) before a vertical growth phase (dermal invasion).",
    morphology: "Large, atypical melanocytes proliferating as single units and poorly formed nests along the DE junction (radial growth). In the vertical growth phase, nests of malignant melanocytes invade the dermis. Cells are large with irregular nuclei, prominent eosinophilic nucleoli, and frequent mitosis.",
    clinicalFeatures: "Presents as an asymmetric, flat or slightly raised patch with an irregular border and variegated color (brown, black, red, blue, white). The 'ABCDE' criteria (Asymmetry, Border irregularity, Color variation, Diameter >6mm, Evolving) are clinical warning signs.",
    diagnosis: "Full-thickness excisional biopsy is the gold standard for diagnosis and staging.",
    treatment: "Wide surgical excision with margins determined by the Breslow thickness. Sentinel lymph node biopsy is performed for staging in tumors >0.8 mm thick or with other high-risk features. Advanced disease is treated with targeted therapy (BRAF/MEK inhibitors) or immunotherapy (checkpoint inhibitors).",
    management: "Lifelong surveillance with regular skin and lymph node exams. Strict sun protection.",
    prognosis: "Prognosis is primarily determined by the Breslow thickness (depth of invasion). Thin melanomas have an excellent prognosis, while thicker tumors have a higher risk of metastasis and death.",
    notes: "Most common melanoma subtype; characterized by a prolonged radial growth phase before dermal invasion. Breslow thickness is the most important prognostic factor.",
    filters: {
      etiology: ["Melanoma", "UV Exposure", "BRAF Mutation"],
      clinical: ["ABCDE Criteria", "Variegated Color", "Irregular Border"],
      diagnosis: ["Excisional Biopsy", "Breslow Thickness", "Atypical Melanocytes"],
      treatment: ["Wide Excision", "Sentinel Node Biopsy", "Immunotherapy"]
    }
  },
  {
    id: "skin44",
    name: "Nodular Melanoma",
    etiology: ["Malignant Melanocytic Tumor", "Aggressive Growth", "BRAF Mutation"],
    pathogenesis: "An aggressive form of melanoma characterized by an early vertical growth phase with little to no preceding radial growth. This accounts for its rapid development and worse prognosis compared to other types of similar thickness.",
    morphology: "A dermal-based nodule of atypical melanocytes that often appears to have 'pushed up' the overlying epidermis. A radial growth phase is minimal or absent. The cells are often epithelioid or spindle-shaped with high mitotic activity and ulceration is common.",
    clinicalFeatures: "A rapidly growing, darkly pigmented (often blue-black) or sometimes pink-red (amelanotic) papule or nodule that may ulcerate and bleed. It does not follow the typical ABCDE rules and is often symmetric and uniform in color, leading to delayed diagnosis. The 'E' for Evolving (or Elevated, Firm, Growing) is key.",
    diagnosis: "Full-thickness excisional biopsy.",
    treatment: "Wide surgical excision and sentinel lymph node biopsy. Management is otherwise similar to other melanoma subtypes, guided by stage.",
    management: "Requires aggressive management and close follow-up due to its inherent biologic aggressiveness.",
    prognosis: "Generally has a poorer prognosis than superficial spreading melanoma because it is typically diagnosed at a greater Breslow thickness due to its rapid vertical growth.",
    notes: "Aggressive melanoma subtype with an early vertical growth phase, presenting as a rapidly growing nodule.",
    filters: {
      etiology: ["Melanoma", "Aggressive", "Vertical Growth"],
      clinical: ["Rapidly Growing Nodule", "Blue-Black", "Ulceration"],
      diagnosis: ["Excisional Biopsy", "Breslow Thickness", "No Radial Growth"],
      treatment: ["Wide Excision", "Sentinel Node Biopsy", "Immunotherapy"]
    }
  },
  {
    id: "skin45",
    name: "Lentigo Maligna Melanoma",
    etiology: ["Malignant Melanocytic Tumor", "Chronic Sun Damage", "KIT Mutation"],
    pathogenesis: "A subtype of melanoma that arises from a precursor lesion, lentigo maligna (melanoma in situ), on chronically sun-damaged skin. The in situ phase can last for many years or decades before dermal invasion occurs. Mutations in KIT are more common in this subtype.",
    morphology: "Lentigo maligna (in situ phase): Atypical melanocytes proliferate as single cells along the DE junction, often extending down adnexal structures. Dermal invasion by nests of atypical melanocytes signifies progression to lentigo maligna melanoma. Severe solar elastosis is present in the dermis.",
    clinicalFeatures: "Typically occurs in elderly individuals on severely sun-damaged skin, such as the face, neck, or forearms. It begins as a large, slowly enlarging, tan-brown macule with irregular borders and variable pigmentation (lentigo maligna). The development of a papule or nodule within the patch signals invasive melanoma.",
    diagnosis: "A broad shave or multiple punch biopsies may be needed to sample the large lesion and find an area of invasion. Full excision is required for definitive diagnosis.",
    treatment: "Wide surgical excision. Due to the location on the head and neck, Mohs surgery or staged excision is often used to achieve clear margins while preserving tissue. Imiquimod or radiation may be used for the in situ component in poor surgical candidates.",
    management: "Long-term follow-up for local recurrence.",
    prognosis: "When invasive, the prognosis is determined by Breslow thickness. The in situ phase has an excellent prognosis, but the risk of invasion is cumulative over time.",
    notes: "Melanoma arising on chronically sun-damaged skin of the elderly, preceded by a long-lasting in situ phase (lentigo maligna).",
    filters: {
      etiology: ["Melanoma", "Chronic Sun Damage", "KIT Mutation"],
      clinical: ["Elderly", "Sun-Damaged Skin", "Large Brown Macule"],
      diagnosis: ["Biopsy", "Adnexal Extension", "Solar Elastosis"],
      treatment: ["Wide Excision", "Mohs Surgery", "Staged Excision"]
    }
  },
  {
    id: "skin46",
    name: "Acral Lentiginous Melanoma",
    etiology: ["Malignant Melanocytic Tumor", "Non-Sun-Exposed Skin", "KIT Mutation"],
    pathogenesis: "A rare but most common type of melanoma in individuals with darker skin. It occurs on acral sites (palms, soles, and beneath the nail plate - subungual) and is not related to sun exposure. KIT mutations are more frequent in this subtype.",
    morphology: "Similar to lentigo maligna, with an extensive radial growth phase characterized by atypical melanocytes proliferating along the DE junction. Dermal invasion marks the vertical growth phase.",
    clinicalFeatures: "Presents as a dark brown to black, irregularly shaped macule or patch on the palms or soles. Subungual melanoma presents as a new or changing dark band in the nail (longitudinal melanonychia) that may spread to the adjacent nail fold (Hutchinson's sign).",
    diagnosis: "Biopsy is crucial. A high index of suspicion is needed as these are often diagnosed late, when they are thicker and more advanced.",
    treatment: "Wide surgical excision, which may require amputation of a digit for subungual melanoma. Sentinel lymph node biopsy and systemic therapy follow standard melanoma guidelines.",
    management: "Patient education about checking palms, soles, and nails is important, especially in populations with darker skin.",
    prognosis: "Tends to have a worse prognosis than other types, largely because they are often detected at a more advanced stage (greater Breslow thickness).",
    notes: "Most common melanoma in darker-skinned individuals; occurs on palms, soles, or under nails and is not related to sun exposure. Hutchinson's sign is a key clinical clue.",
    filters: {
      etiology: ["Melanoma", "Acral Skin", "KIT Mutation"],
      clinical: ["Palm/Sole Lesion", "Subungual", "Hutchinson's Sign"],
      diagnosis: ["Biopsy", "Nail Matrix Biopsy", "Late Diagnosis"],
      treatment: ["Wide Excision", "Amputation", "Systemic Therapy"]
    }
  },
  {
    id: "skin47",
    name: "Amelanotic Melanoma",
    etiology: ["Malignant Melanocytic Tumor", "Lack of Pigment", "Any Subtype"],
    pathogenesis: "A melanoma that produces little to no melanin pigment. It is not a distinct subtype but rather a clinical descriptor that can apply to any histologic subtype (e.g., nodular, superficial spreading). The lack of pigment makes it a diagnostic challenge.",
    morphology: "Histologically, it is composed of atypical melanocytes, but they lack significant melanin pigment. Immunohistochemical stains for melanocytic markers (e.g., SOX10, Melan-A, HMB-45) are required to confirm the melanocytic origin.",
    clinicalFeatures: "Presents as a pink or red papule or nodule that is often mistaken for a pyogenic granuloma, basal cell carcinoma, or other benign inflammatory lesion. They often grow rapidly and may be ulcerated or bleed. The 'E' for Evolving is the most important clinical clue.",
    diagnosis: "Requires a high index of suspicion. Any new, rapidly growing, or non-healing pink/red lesion should be considered for biopsy. Excisional biopsy is ideal.",
    treatment: "Treatment follows the guidelines for the specific histologic subtype and stage of melanoma.",
    management: "The primary challenge is making the initial diagnosis.",
    prognosis: "Often associated with a worse prognosis because the lack of pigment leads to a significant delay in diagnosis, resulting in presentation at a more advanced stage.",
    notes: "A melanoma with little to no pigment, often appearing as a pink or red nodule, leading to delayed diagnosis and a worse prognosis.",
    filters: {
      etiology: ["Melanoma", "No Pigment", "Diagnostic Challenge"],
      clinical: ["Pink Nodule", "Red Papule", "Mimics Benign Lesion"],
      diagnosis: ["Biopsy", "Immunohistochemistry", "SOX10"],
      treatment: ["Wide Excision", "Sentinel Node Biopsy", "Systemic Therapy"]
    }
  },
  {
    id: "skin48",
    name: "Sebaceous Carcinoma",
    etiology: ["Malignant Adnexal Tumor", "Sebaceous Gland Origin", "Muir-Torre Syndrome"],
    pathogenesis: "An aggressive malignant tumor of adnexal epithelium with differentiation towards sebaceous glands. It can arise sporadically or in association with Muir-Torre syndrome, a variant of Lynch syndrome (HNPCC), which is caused by germline mutations in DNA mismatch repair genes.",
    morphology: "Infiltrative lobules of pleomorphic basaloid cells with foamy, vacuolated cytoplasm due to lipid accumulation. There is a high mitotic rate and necrosis. Special stains for lipids (Oil Red O on frozen tissue) can confirm the diagnosis.",
    clinicalFeatures: "Most commonly occurs on the eyelid (arising from meibomian glands), where it can mimic a benign chalazion or blepharitis, leading to delayed diagnosis. It presents as a firm, yellowish nodule. Extra-ocular lesions are less common.",
    diagnosis: "Biopsy with a high index of suspicion for any persistent or recurrent eyelid lesion. Immunohistochemistry for mismatch repair proteins should be performed.",
    treatment: "Wide surgical excision or Mohs surgery. Radiation may be used as adjuvant therapy. It has a high rate of local recurrence and metastasis.",
    management: "Patients diagnosed with sebaceous carcinoma should be evaluated for Muir-Torre syndrome, which includes screening for internal malignancies (especially colorectal and genitourinary).",
    prognosis: "Guarded. Ocular lesions have a significant risk of local recurrence, orbital invasion, and metastasis to regional lymph nodes and distant sites. Mortality can be as high as 25%.",
    notes: "Aggressive malignancy of sebaceous glands, most common on the eyelid. Can be a sign of Muir-Torre syndrome, requiring a workup for internal cancer.",
    filters: {
      etiology: ["Adnexal Carcinoma", "Muir-Torre Syndrome", "Mismatch Repair Gene"],
      clinical: ["Eyelid Nodule", "Yellowish", "Mimics Chalazion"],
      diagnosis: ["Biopsy", "Lipid Vacuoles", "IHC for MMR"],
      treatment: ["Mohs Surgery", "Wide Excision", "Radiation"]
    }
  },
  {
    id: "skin49",
    name: "Merkel Cell Carcinoma (MCC)",
    etiology: ["Neuroendocrine Carcinoma", "Merkel Cell Polyomavirus", "Immunosuppression"],
    pathogenesis: "A rare but highly aggressive neuroendocrine carcinoma of the skin. Pathogenesis is linked to two main causes: clonal integration of the Merkel cell polyomavirus (in ~80% of cases) or UV-induced DNA damage (in ~20%). It is also strongly associated with advanced age and immunosuppression.",
    morphology: "Sheets and nests of small, round, blue cells with scant cytoplasm, finely granular ('salt and pepper') chromatin, and numerous mitotic figures. The cells are positive for neuroendocrine markers (e.g., Synaptophysin, Chromogranin) and cytokeratin 20 (in a characteristic perinuclear dot-like pattern).",
    clinicalFeatures: "Presents as a rapidly growing, painless, firm, shiny, flesh-colored to red-violaceous nodule. The acronym AEIOU is used: Asymptomatic, Expanding rapidly, Immunosuppression, Older age, UV-exposed site. Most common on the head and neck.",
    diagnosis: "Biopsy is required. Immunohistochemistry is essential to differentiate it from other small round blue cell tumors like melanoma and lymphoma.",
    treatment: "Wide surgical excision and sentinel lymph node biopsy, followed by adjuvant radiation to the primary site and nodal basin. Metastatic disease is treated with immunotherapy (checkpoint inhibitors like Avelumab or Pembrolizumab), which has shown significant efficacy.",
    management: "Requires a multidisciplinary approach and aggressive management due to its high rate of recurrence and metastasis.",
    prognosis: "Poor. It is a very aggressive cancer with a high rate of recurrence (~40%) and metastasis (~30%), leading to a 5-year survival rate of around 50-60%.",
    notes: "Aggressive neuroendocrine 'small round blue cell' tumor linked to a polyomavirus and sun exposure; shows a characteristic dot-like pattern with CK20 stain.",
    filters: {
      etiology: ["Neuroendocrine", "Merkel Cell Polyomavirus", "Immunosuppression"],
      clinical: ["Rapid Growth", "Painless Nodule", "AEIOU"],
      diagnosis: ["Biopsy", "CK20 Dot-Like", "Synaptophysin"],
      treatment: ["Wide Excision", "Radiation", "Immunotherapy"]
    }
  },
  {
    id: "skin50",
    name: "Dermatofibrosarcoma Protuberans (DFSP)",
    etiology: ["Low-Grade Sarcoma", "Fibroblastic Origin", "COL1A1-PDGFB Fusion"],
    pathogenesis: "A low-grade, locally aggressive fibroblastic sarcoma. It is characterized by a specific chromosomal translocation, t(17;22), which creates a COL1A1-PDGFB fusion gene. This results in constitutive production of platelet-derived growth factor B (PDGFB), which drives tumor cell proliferation through an autocrine loop.",
    morphology: "A poorly circumscribed, infiltrative tumor in the dermis and subcutis composed of uniform, slender spindle cells arranged in a characteristic storiform (cartwheel) pattern. The tumor cells extensively infiltrate subcutaneous fat, creating a 'honeycomb' pattern.",
    clinicalFeatures: "Begins as a firm, flesh-colored to reddish-brown plaque that slowly grows over years into a protuberant, multi-nodular mass. Most common on the trunk, especially the chest and shoulders.",
    diagnosis: "Biopsy is required. The tumor cells are strongly and uniformly positive for CD34. Genetic testing can confirm the COL1A1-PDGFB fusion.",
    treatment: "Wide surgical excision or Mohs micrographic surgery is the treatment of choice to ensure complete removal of the tumor's subclinical extensions. Metastatic or unresectable disease can be treated with targeted therapy (Imatinib), which inhibits the PDGF receptor.",
    management: "Long-term follow-up is necessary due to the high rate of local recurrence if not completely excised.",
    prognosis: "Excellent for mortality, as metastasis is very rare (<5%). However, local recurrence is very common (~20-50%) with standard wide excision, hence the preference for Mohs surgery.",
    notes: "Locally aggressive, low-grade sarcoma with a storiform pattern, driven by a COL1A1-PDGFB fusion gene. High rate of local recurrence.",
    filters: {
      etiology: ["Low-Grade Sarcoma", "COL1A1-PDGFB Fusion", "Fibroblastic"],
      clinical: ["Slow-Growing Plaque", "Protuberant Nodule", "Trunk"],
      diagnosis: ["Biopsy", "Storiform Pattern", "CD34 Positive"],
      treatment: ["Mohs Surgery", "Wide Excision", "Imatinib"]
    }
  },
  {
    id: "skin51",
    name: "Mycosis Fungoides",
    etiology: ["Cutaneous T-Cell Lymphoma", "Malignant T-Cell Clone", "Idiopathic"],
    pathogenesis: "The most common type of cutaneous T-cell lymphoma (CTCL). It is a low-grade lymphoma characterized by the proliferation of a malignant clone of skin-homing CD4+ helper T-cells. The malignant cells have a predilection for the epidermis (epidermotropism).",
    morphology: "Early (patch/plaque stage): A superficial, band-like lymphocytic infiltrate in the papillary dermis. Atypical lymphocytes with cerebriform (convoluted) nuclei are present. Epidermotropism, where single and small clusters of atypical lymphocytes infiltrate the epidermis without spongiosis, is a key feature. Pautrier's microabscesses are collections of atypical lymphocytes within the epidermis.",
    clinicalFeatures: "Evolves slowly through three clinical stages: Patch stage (scaly, erythematous patches, often resembling eczema or psoriasis), Plaque stage (infiltrated, erythematous to violaceous plaques), and Tumor stage (exophytic nodules and tumors). Lesions often occur in sun-protected areas ('bathing suit' distribution).",
    diagnosis: "Requires a high index of suspicion and clinicopathologic correlation. Multiple biopsies over time may be necessary. Diagnosis is confirmed by histology showing epidermotropism and clonality studies (T-cell receptor gene rearrangement) demonstrating a monoclonal T-cell population.",
    treatment: "Treatment is stage-dependent. Early-stage (patch/plaque) disease is managed with skin-directed therapies like topical corticosteroids, topical chemotherapy (mechlorethamine), or phototherapy (UVB, PUVA). Advanced-stage (tumor/systemic) disease requires systemic therapies like radiation, oral retinoids (Bexarotene), or systemic chemotherapy.",
    management: "A chronic disease that is managed, not cured, in most cases. The goal is to control symptoms and prevent progression.",
    prognosis: "Generally an indolent, slow-progressing disease. Prognosis is stage-dependent. Patients with early-stage disease have a normal life expectancy. Patients who progress to the tumor stage or have systemic involvement have a much poorer prognosis.",
    notes: "Most common cutaneous T-cell lymphoma; characterized by epidermotropism of atypical T-cells with cerebriform nuclei, forming Pautrier's microabscesses.",
    filters: {
      etiology: ["CTCL", "Malignant T-Cell", "Idiopathic"],
      clinical: ["Patch Stage", "Plaque Stage", "Bathing Suit Distribution"],
      diagnosis: ["Epidermotropism", "Pautrier's Microabscess", "TCR Rearrangement"],
      treatment: ["Phototherapy", "Topical Steroids", "Systemic Chemotherapy"]
    }
  },
  {
    id: "skin52",
    name: "Sézary Syndrome",
    etiology: ["Leukemic CTCL", "Malignant T-Cell Clone", "Idiopathic"],
    pathogenesis: "An aggressive, leukemic variant of cutaneous T-cell lymphoma. It is defined by the triad of erythroderma (diffuse erythema and scaling of >80% of the body surface area), generalized lymphadenopathy, and the presence of a significant number of malignant T-cells (Sézary cells) in the peripheral blood.",
    morphology: "Skin biopsy shows a dense, monotonous dermal infiltrate of atypical lymphocytes, which may or may not show significant epidermotropism. Peripheral blood smear shows Sézary cells: lymphocytes with characteristic hyperconvoluted, cerebriform nuclei.",
    clinicalFeatures: "Patients present with intense, intractable pruritus and diffuse, bright red erythroderma. Other features include alopecia, palmoplantar keratoderma, and lymphadenopathy. Patients are often miserable due to the severe itching and constant skin shedding.",
    diagnosis: "Defined by the clinical triad plus demonstration of a circulating T-cell clone in the blood that is identical to the clone in the skin. Flow cytometry of the blood is used to quantify the number of Sézary cells (typically >1000 cells/μL) and an abnormal CD4:CD8 ratio (>10).",
    treatment: "This is an aggressive systemic disease requiring systemic therapy from the outset. Extracorporeal photopheresis (ECP) is a primary treatment. Other options include systemic retinoids, interferon, histone deacetylase (HDAC) inhibitors (e.g., Vorinostat), and chemotherapy (e.g., Mogamulizumab).",
    management: "Focus on symptom control, especially the severe pruritus, and preventing skin infections.",
    prognosis: "Poor. Sézary syndrome is an aggressive lymphoma with a median survival of approximately 3-5 years.",
    notes: "Leukemic variant of CTCL defined by the triad of erythroderma, lymphadenopathy, and circulating malignant T-cells (Sézary cells).",
    filters: {
      etiology: ["Leukemic CTCL", "Aggressive", "T-Cell Clone"],
      clinical: ["Erythroderma", "Intense Pruritus", "Lymphadenopathy"],
      diagnosis: ["Sézary Cells", "Flow Cytometry", "TCR Rearrangement"],
      treatment: ["Photopheresis (ECP)", "Systemic Therapy", "Mogamulizumab"]
    }
  },
  {
    id: "skin53",
    name: "Kaposi Sarcoma (KS)",
    etiology: ["Vascular Neoplasm", "Human Herpesvirus 8 (HHV-8)", "Immunosuppression"],
    pathogenesis: "A vascular neoplasm caused by infection with Human Herpesvirus 8 (HHV-8), also known as Kaposi sarcoma-associated herpesvirus (KSHV). The virus infects endothelial cells and induces their proliferation and transformation through viral-encoded oncogenes, leading to the formation of abnormal vascular channels.",
    morphology: "Shows a proliferation of spindle cells, chronic inflammation, and extravasated red blood cells. Early (patch/plaque) lesions show jagged, irregular vascular channels surrounding pre-existing vessels ('promontory sign'). Later (nodular) lesions are composed of fascicles of plump spindle cells with slit-like vascular spaces containing red blood cells.",
    clinicalFeatures: "Presents as violaceous (purple/brown) macules, papules, or nodules on the skin. Can also involve mucous membranes and internal organs. There are four clinical forms: Classic (elderly Mediterranean men), Endemic (African), Iatrogenic (transplant recipients), and AIDS-associated (most common form in the US).",
    diagnosis: "Biopsy is required for diagnosis. Histology shows spindle cell proliferation and slit-like vascular spaces. Immunohistochemistry for HHV-8 (LANA-1) is confirmatory.",
    treatment: "Treatment depends on the subtype and extent of disease. Localized lesions can be treated with cryotherapy, radiation, or intralesional chemotherapy. For AIDS-associated KS, the primary treatment is starting or optimizing antiretroviral therapy (ART). Widespread or visceral disease requires systemic chemotherapy (e.g., liposomal doxorubicin).",
    management: "In AIDS-associated KS, immune reconstitution with ART is the cornerstone of management.",
    prognosis: "Highly variable depending on the subtype. Classic KS is indolent. AIDS-associated KS prognosis has improved dramatically with ART, and now depends more on the patient's underlying immune status.",
    notes: "A vascular neoplasm caused by HHV-8, presenting as purple skin lesions. AIDS-associated KS is the most common form in the US.",
    filters: {
      etiology: ["HHV-8", "Vascular Neoplasm", "Immunosuppression"],
      clinical: ["Violaceous Papules", "Purple Nodules", "AIDS-Associated"],
      diagnosis: ["Biopsy", "Spindle Cells", "HHV-8 Stain"],
      treatment: ["ART", "Chemotherapy", "Radiation"]
    }
  },
  {
    id: "skin54",
    name: "Extramammary Paget Disease (EMPD)",
    etiology: ["Intraepidermal Adenocarcinoma", "Primary or Secondary", "Apocrine Gland Origin"],
    pathogenesis: "A rare intraepidermal adenocarcinoma that occurs in apocrine gland-bearing skin, most commonly the anogenital region. Primary EMPD arises from intraepidermal cells of apocrine lineage. Secondary EMPD represents the epidermotropic spread of an underlying internal malignancy, most often a colorectal or urothelial adenocarcinoma.",
    morphology: "Large, pale-staining malignant cells (Paget cells) with abundant cytoplasm and large nuclei, proliferating as single units and small nests within the epidermis. Paget cells are positive for cytokeratin 7 (CK7) and mucin stains (PAS, Alcian blue). They are negative for melanocytic markers like S100.",
    clinicalFeatures: "Presents as a persistent, erythematous, eczematous, or scaly plaque with crusting and weeping, often in the vulva, scrotum, or perianal area. It is often pruritic and can be mistaken for eczema or tinea for years, leading to delayed diagnosis.",
    diagnosis: "Biopsy is essential for any persistent eczematous rash in the anogenital area. Immunohistochemistry helps distinguish it from melanoma and Bowen disease. For example, primary EMPD is typically CK7+/CK20-, while secondary EMPD from a colorectal source is often CK7-/CK20+.",
    treatment: "Wide local excision or Mohs micrographic surgery is the standard treatment for primary EMPD. Because the disease often has extensive subclinical spread, recurrence rates are high.",
    management: "All patients with EMPD must undergo a thorough workup to search for an associated underlying internal malignancy. This includes colonoscopy, cystoscopy, and imaging based on the location and immunohistochemical profile of the tumor.",
    prognosis: "The prognosis for primary EMPD confined to the epidermis is good. However, if there is dermal invasion or an associated internal malignancy, the prognosis is significantly worse and is determined by the underlying cancer.",
    notes: "An intraepidermal adenocarcinoma presenting as an eczematous patch in the anogenital region; requires biopsy and a workup for underlying internal cancer.",
    filters: {
      etiology: ["Intraepidermal Adenocarcinoma", "Apocrine Gland", "Underlying Malignancy"],
      clinical: ["Eczematous Plaque", "Anogenital", "Persistent Rash"],
      diagnosis: ["Biopsy", "Paget Cells", "CK7 Positive"],
      treatment: ["Mohs Surgery", "Wide Excision", "Cancer Workup"]
    }
  },
  {
    id: "skin55",
    name: "Metastases (to skin)",
    etiology: ["Secondary Malignancy", "Hematogenous/Lymphatic Spread", "Prognostic Sign"],
    pathogenesis: "The spread of a primary internal cancer to the skin via hematogenous or lymphatic routes. The most common cancers to metastasize to the skin are breast cancer in women and lung cancer in men. Melanoma also has a high propensity for skin metastasis.",
    morphology: "The histology mimics that of the primary tumor. Metastatic adenocarcinoma often forms glands and nests in the dermis. Metastatic SCC will show squamous differentiation. The tumor cells are typically found in the dermis and subcutis with a 'bottom-heavy' infiltrate and may show lymphatic or vascular invasion.",
    clinicalFeatures: "Presentation is highly variable. Most commonly, they present as firm, non-tender, skin-colored to violaceous nodules that may grow rapidly. They can occur anywhere, but often appear on the chest (breast cancer), abdomen (colon/ovarian cancer), or scalp (lung/kidney cancer). 'Carcinoma erysipeloides' is an inflammatory-appearing plaque from lymphatic obstruction.",
    diagnosis: "A skin biopsy is required. The histologic features often point to the primary source (e.g., glandular formation for adenocarcinoma). Immunohistochemistry is crucial to determine the site of origin (e.g., TTF-1 for lung, GATA-3 for breast, CDX2 for colon).",
    treatment: "Treatment is directed at the primary systemic cancer. Skin metastases are generally not curable and are treated palliatively with local excision or radiation to control symptoms like pain or bleeding.",
    management: "The appearance of skin metastases often signifies widespread, advanced disease. The workup involves identifying the primary cancer if it is not already known.",
    prognosis: "Poor. The presence of skin metastases is a late-stage finding and is associated with a poor prognosis, with a median survival often measured in months.",
    notes: "The appearance of firm, non-tender nodules may be the first sign of an internal cancer or progression of a known one; biopsy with IHC is key to identifying the primary source.",
    filters: {
      etiology: ["Metastasis", "Internal Cancer", "Hematogenous Spread"],
      clinical: ["Firm Nodule", "Rapid Growth", "Chest Wall"],
      diagnosis: ["Skin Biopsy", "Immunohistochemistry", "Primary Tumor Histology"],
      treatment: ["Systemic Chemotherapy", "Palliative", "Radiation"]
    }
  },
  {
    id: "skin56",
    name: "Vitiligo",
    etiology: ["Autoimmune", "Loss of Melanocytes", "Genetic Predisposition"],
    pathogenesis: "An autoimmune disease characterized by the destruction of epidermal melanocytes by autoreactive cytotoxic T lymphocytes. Genetic factors and environmental triggers play a role. It is associated with other autoimmune diseases, such as autoimmune thyroiditis.",
    morphology: "Complete absence of melanocytes in the affected epidermis. A Fontana-Masson stain (for melanin) will be negative. An inflammatory infiltrate of lymphocytes may be seen at the border of active, progressing lesions.",
    clinicalFeatures: "Well-demarcated, depigmented, 'milk-white' macules and patches. Lesions enlarge and can coalesce. Common sites include periorificial areas (around eyes, mouth), dorsal hands, and axillae. Wood's lamp examination accentuates the depigmentation, making it appear bright blue-white.",
    diagnosis: "Clinical diagnosis based on the characteristic appearance. A Wood's lamp exam can help confirm and identify subtle lesions. A biopsy is rarely needed but will show a lack of melanocytes.",
    treatment: "Treatment aims to halt progression and induce repigmentation. Options include potent topical corticosteroids or calcineurin inhibitors (Tacrolimus). Narrowband UVB phototherapy is effective for widespread disease. Depigmentation of remaining normal skin with monobenzone can be considered in extensive cases for a uniform appearance.",
    management: "Sunscreen is crucial as the depigmented skin has no natural protection and is prone to severe sunburn. Patients should be screened for other autoimmune disorders, particularly thyroid disease.",
    prognosis: "A chronic and progressive disease with an unpredictable course. Repigmentation is possible but often incomplete. The psychological impact can be significant.",
    notes: "Autoimmune destruction of melanocytes leading to well-demarcated, milk-white patches of skin.",
    filters: {
      etiology: ["Autoimmune", "Melanocyte Loss", "Genetic"],
      clinical: ["Depigmented Macules", "Milk-White", "Wood's Lamp Accentuation"],
      diagnosis: ["Clinical Diagnosis", "Wood's Lamp", "Biopsy"],
      treatment: ["Topical Steroids", "Phototherapy", "Sunscreen"]
    }
  },
  {
    id: "skin57",
    name: "Albinism",
    etiology: ["Genetic Disorder", "Melanin Synthesis Defect", "Tyrosinase Deficiency"],
    pathogenesis: "A group of inherited disorders characterized by a congenital absence or reduction of melanin pigment in the skin, hair, and eyes. The most common form, Oculocutaneous Albinism (OCA), is autosomal recessive and usually caused by a deficiency in the enzyme tyrosinase, which is essential for melanin production from tyrosine. Melanocyte numbers are normal.",
    morphology: "Skin biopsy shows a normal number and distribution of melanocytes in the basal layer of the epidermis. However, a Fontana-Masson stain reveals a complete lack of melanin pigment within these cells.",
    clinicalFeatures: "Patients have very fair skin, white or yellow hair, and translucent irises. Ocular findings are prominent and include nystagmus, strabismus, photophobia, and reduced visual acuity due to foveal hypoplasia. The skin is extremely sensitive to sun.",
    diagnosis: "Clinical diagnosis based on the characteristic phenotype. Genetic testing can identify the specific gene mutation and type of albinism.",
    treatment: "There is no cure. Management is focused on protecting the skin and eyes from UV radiation. This includes strict sun avoidance, use of high-SPF broad-spectrum sunscreens, and protective clothing. Regular ophthalmology and dermatology exams are essential.",
    management: "Lifelong surveillance for skin cancer is critical, as patients have a very high risk of developing basal cell and squamous cell carcinomas at a young age.",
    prognosis: "Normal lifespan, but with significant morbidity related to visual impairment and the high risk of skin cancer. With rigorous sun protection, the risk of skin cancer can be greatly reduced.",
    notes: "Genetic lack of melanin synthesis (usually due to tyrosinase deficiency), resulting in normal numbers of melanocytes that do not produce pigment.",
    filters: {
      etiology: ["Genetic", "Tyrosinase Deficiency", "Autosomal Recessive"],
      clinical: ["Lack of Pigment", "White Hair", "Nystagmus"],
      diagnosis: ["Clinical Diagnosis", "Genetic Testing", "Normal Melanocyte Count"],
      treatment: ["Sun Protection", "Ophthalmology Care", "Skin Surveillance"]
    }
  },
  {
    id: "skin58",
    name: "Melasma (Chloasma)",
    etiology: ["Acquired Hyperpigmentation", "Hormonal", "Sun Exposure"],
    pathogenesis: "An acquired disorder of hyperpigmentation, primarily driven by sun exposure and hormonal influences (e.g., pregnancy, oral contraceptives). UV light and hormones stimulate melanocytes to overproduce melanin, which is then transferred to keratinocytes.",
    morphology: "Increased melanin deposition in the basal layer of the epidermis (epidermal type). In some cases, melanin-laden macrophages (melanophages) are present in the dermis (dermal type). Melanocyte numbers are not increased.",
    clinicalFeatures: "Symmetric, blotchy, hyperpigmented macules and patches on sun-exposed areas of the face, particularly the cheeks, forehead, upper lip, and chin. It is much more common in women and individuals with darker skin types (Fitzpatrick III-IV).",
    diagnosis: "Clinical diagnosis. A Wood's lamp can help determine the depth of the pigment; epidermal pigment is enhanced, while dermal pigment is not. This helps predict response to therapy.",
    treatment: "Strict sun protection with broad-spectrum sunscreen is the most important aspect of treatment and prevention. First-line medical therapy is a topical hydroquinone-containing bleaching cream, often in combination with a retinoid and a mild corticosteroid (triple combination cream). Chemical peels and certain lasers can also be used.",
    management: "Discontinuation of oral contraceptives may help. The condition is notoriously difficult to treat and prone to recurrence with sun exposure.",
    prognosis: "A chronic and relapsing cosmetic issue. It may fade after pregnancy or cessation of hormone therapy, but often persists.",
    notes: "Acquired hyperpigmentation ('mask of pregnancy') on the face, exacerbated by sun and hormones, due to melanin overproduction.",
    filters: {
      etiology: ["Hormonal", "Sun Exposure", "Acquired"],
      clinical: ["Facial Hyperpigmentation", "Symmetric Patches", "Mask of Pregnancy"],
      diagnosis: ["Clinical Diagnosis", "Wood's Lamp", "Location"],
      treatment: ["Sunscreen", "Hydroquinone", "Triple Combination Cream"]
    }
  },
  {
    id: "skin59",
    name: "Freckle (Ephelis)",
    etiology: ["Pigmentary Change", "Sun-Induced", "Genetic"],
    pathogenesis: "Freckles are small, hyperpigmented macules that appear in childhood after sun exposure. They are not due to an increase in the number of melanocytes, but rather an increase in the amount of melanin pigment produced by a normal number of melanocytes in response to UV light.",
    morphology: "Increased melanin concentration in the basal keratinocytes. The number and morphology of melanocytes are normal.",
    clinicalFeatures: "Small (1-3 mm), tan to light brown macules that appear on sun-exposed skin, especially the face, arms, and upper trunk. They are more prominent in the summer after sun exposure and fade in the winter. They are most common in fair-skinned, red-haired individuals.",
    diagnosis: "Clinical diagnosis.",
    treatment: "No treatment is necessary. They are benign. Sun protection can prevent their appearance and darkening.",
    management: "Reassurance of their benign nature.",
    prognosis: "Excellent. They are a benign marker of sun exposure and indicate a skin type that is more susceptible to sun damage.",
    notes: "Small, sun-induced macules with increased melanin production but a normal number of melanocytes; they darken with sun and fade without.",
    filters: {
      etiology: ["Sun-Induced", "Genetic", "Benign"],
      clinical: ["Small Tan Macules", "Fade in Winter", "Fair Skin"],
      diagnosis: ["Clinical Diagnosis", "History", "Appearance"],
      treatment: ["Sun Protection", "No Treatment Needed", "Benign"]
    }
  },
  {
    id: "skin60",
    name: "Lentigo (Simple, Solar)",
    etiology: ["Benign Pigmented Lesion", "Melanocyte Hyperplasia", "Sun Damage"],
    pathogenesis: "A benign localized hyperplasia of melanocytes. Unlike a freckle, a lentigo has an increased number of melanocytes. Simple lentigines are idiopathic. Solar lentigines ('age spots' or 'liver spots') are caused by chronic sun exposure.",
    morphology: "Linear (non-nested) hyperplasia of melanocytes along the basal layer of the epidermis, leading to hyperpigmentation of the basal layer. The rete ridges are often elongated and club-shaped.",
    clinicalFeatures: "A small, brown to black, well-demarcated macule or patch. Simple lentigines can occur anywhere on the body, including non-sun-exposed skin and mucous membranes. Solar lentigines occur on chronically sun-damaged skin, such as the face and dorsal hands of older individuals. Unlike freckles, lentigines do not fade in the winter.",
    diagnosis: "Clinical diagnosis. Dermoscopy can be helpful. A biopsy is performed if there is concern for lentigo maligna, which is typically larger, more variegated, and has a more irregular border.",
    treatment: "No treatment is necessary. For cosmetic purposes, solar lentigines can be treated with cryotherapy, lasers, or bleaching creams.",
    management: "The presence of numerous solar lentigines is a marker of significant chronic sun damage and increased risk for skin cancer.",
    prognosis: "Excellent. The lesions are benign.",
    notes: "Benign macule caused by an increased number of melanocytes; unlike a freckle, it does not fade without sun exposure.",
    filters: {
      etiology: ["Melanocyte Hyperplasia", "Sun Damage", "Benign"],
      clinical: ["Age Spot", "Brown Macule", "Does Not Fade"],
      diagnosis: ["Clinical Diagnosis", "Biopsy", "Rete Ridge Elongation"],
      treatment: ["No Treatment Needed", "Cryotherapy", "Laser"]
    }
  }, 
    {
    id: "skin61",
    name: "Abscess / Furuncle / Carbuncle",
    etiology: ["Bacterial Infection", "Staphylococcus aureus", "Hair Follicle"],
    pathogenesis: "These are deeper infections that originate from hair follicles. A furuncle (boil) is an abscess arising from a single hair follicle. A carbuncle is a larger, deeper, and more severe lesion formed by the coalescence of multiple furuncles. Staphylococcus aureus (including MRSA) is the most common causative organism.",
    morphology: "A collection of neutrophils (pus) forming a dermal or subcutaneous abscess. There is extensive tissue necrosis and inflammation. The infection often originates around a hair follicle structure.",
    clinicalFeatures: "A furuncle is a tender, erythematous, fluctuant nodule with a central pustule. A carbuncle is a much larger, multi-headed, inflammatory mass that may drain pus from multiple follicular orifices and is often associated with systemic symptoms like fever and malaise. Common in areas with hair and friction, like the neck, axillae, and buttocks.",
    diagnosis: "Clinical diagnosis. Incision and drainage (I&D) is both diagnostic and therapeutic. A culture of the purulent material is essential to identify the organism and determine antibiotic sensitivities, especially to check for MRSA.",
    treatment: "The primary treatment is incision and drainage. For simple abscesses or furuncles, I&D alone may be sufficient. For large abscesses, carbuncles, or cellulitis, systemic antibiotics are necessary. Antibiotic choice should be guided by culture results, with empiric coverage for MRSA (e.g., Trimethoprim-sulfamethoxazole, Doxycycline) often started pending culture.",
    management: "Warm compresses can promote localization and drainage. Patients with recurrent furunculosis may need evaluation for S. aureus nasal carriage and decolonization protocols.",
    prognosis: "Good with appropriate drainage and antibiotic therapy. Carbuncles can lead to significant scarring.",
    notes: "A furuncle is an abscess of one hair follicle; a carbuncle is a collection of multiple furuncles. Incision and drainage is the primary treatment.",
    filters: {
      etiology: ["Staphylococcus aureus", "MRSA", "Hair Follicle"],
      clinical: ["Furuncle", "Carbuncle", "Fluctuant Nodule"],
      diagnosis: ["Clinical Diagnosis", "Incision and Drainage", "Wound Culture"],
      treatment: ["Incision and Drainage", "Systemic Antibiotics", "TMP-SMX"]
    }
  },
  {
    id: "skin62",
    name: "Herpes Simplex Virus (HSV)",
    etiology: ["Viral Infection", "HSV-1", "HSV-2"],
    pathogenesis: "Infection with HSV-1 (typically orofacial) or HSV-2 (typically genital) leads to viral replication in epidermal cells, causing cell lysis and vesicle formation. The virus then travels up sensory nerves to establish lifelong latency in the dorsal root or trigeminal ganglia. Reactivation, triggered by stress, sun, or illness, causes the virus to travel back down the nerve to the skin, causing recurrent lesions.",
    morphology: "Intraepidermal vesicles. Key features include acantholysis (separation of keratinocytes), ballooning degeneration (cells are swollen and pale), and multinucleated giant cells with nuclear molding and marginated chromatin ('ground glass' appearance). These are known as the '3 M's' of herpesvirus cytopathic effect.",
    clinicalFeatures: "Primary infection may be asymptomatic or cause severe gingivostomatitis (oral) or painful genital ulcers with systemic symptoms. Recurrent infections present as grouped vesicles on an erythematous base ('dewdrops on a rose petal'). Lesions are often preceded by a prodrome of tingling, burning, or pain.",
    diagnosis: "Clinical diagnosis is often sufficient. A Tzanck smear from the base of a vesicle can show multinucleated giant cells. The gold standard for diagnosis is a viral culture or PCR analysis of a swab from the lesion.",
    treatment: "Antiviral medications (Acyclovir, Valacyclovir, Famciclovir) can shorten the duration and severity of outbreaks. They are most effective when started during the prodrome or within 72 hours of lesion onset. Suppressive daily therapy can be used for frequent or severe recurrences.",
    management: "Counseling on the chronic nature of the infection and methods to reduce transmission is important.",
    prognosis: "A chronic, lifelong infection with recurrent outbreaks. Complications like herpetic keratitis or disseminated infection can occur, especially in immunocompromised individuals.",
    notes: "Characterized by grouped vesicles on an erythematous base and lifelong latency in sensory ganglia. Histology shows multinucleated giant cells.",
    filters: {
      etiology: ["HSV-1", "HSV-2", "Viral"],
      clinical: ["Grouped Vesicles", "Prodrome", "Recurrent"],
      diagnosis: ["Tzanck Smear", "PCR", "Multinucleated Giant Cells"],
      treatment: ["Acyclovir", "Valacyclovir", "Suppressive Therapy"]
    }
  },
  {
    id: "skin63",
    name: "Varicella-Zoster Virus (VZV)",
    etiology: ["Viral Infection", "Herpesvirus", "VZV"],
    pathogenesis: "Primary infection with VZV causes varicella (chickenpox). The virus spreads hematogenously to the skin, causing widespread vesicles. Like HSV, VZV establishes lifelong latency in dorsal root ganglia. Reactivation of VZV later in life causes herpes zoster (shingles), a localized, dermatomal eruption.",
    morphology: "The histopathology is identical to that of HSV, showing intraepidermal vesicles with acantholysis, ballooning degeneration, and multinucleated giant cells.",
    clinicalFeatures: "Chickenpox: A pruritic rash of successive crops of macules, papules, and vesicles in various stages of evolution ('stars on a dewy sky'), starting on the trunk and spreading centrifugally. Shingles: A unilateral, dermatomal eruption of grouped vesicles on an erythematous base, preceded by intense neuropathic pain or tingling in that dermatome.",
    diagnosis: "Primarily a clinical diagnosis. A Tzanck smear or direct fluorescent antibody (DFA) test can confirm the diagnosis if uncertain.",
    treatment: "Chickenpox in children is usually self-limited and requires only supportive care. Antivirals (Acyclovir) are used for adults or immunocompromised patients. Shingles should be treated promptly (within 72 hours) with high-dose Acyclovir, Valacyclovir, or Famciclovir to reduce the severity and duration of the rash and decrease the risk of postherpetic neuralgia (PHN).",
    management: "Pain management is critical for shingles. PHN, a chronic, debilitating neuropathic pain in the dermatome after the rash has healed, is the most common complication and can be treated with gabapentin, pregabalin, or tricyclic antidepressants.",
    prognosis: "Good. Vaccination is highly effective at preventing both chickenpox and shingles. PHN can cause long-term morbidity in older adults.",
    notes: "Primary VZV infection causes chickenpox; reactivation causes shingles, a painful, unilateral dermatomal vesicular eruption.",
    filters: {
      etiology: ["VZV", "Herpesvirus", "Reactivation"],
      clinical: ["Chickenpox", "Shingles", "Dermatomal Rash"],
      diagnosis: ["Clinical Diagnosis", "Tzanck Smear", "DFA"],
      treatment: ["Acyclovir", "Valacyclovir", "Vaccination"]
    }
  },
  {
    id: "skin64",
    name: "Candidiasis",
    etiology: ["Fungal Infection", "Candida albicans", "Yeast"],
    pathogenesis: "An infection caused by Candida yeast, which is a normal commensal of the skin, GI tract, and vaginal mucosa. Overgrowth and infection occur when the local or systemic environment is altered, such as by moisture, occlusion, antibiotic use, immunosuppression, or diabetes.",
    morphology: "Budding yeasts and pseudohyphae are seen within the stratum corneum on a PAS or GMS stain. There is often an associated neutrophilic infiltrate and pustule formation.",
    clinicalFeatures: "Presents as beefy-red erythematous patches with overlying 'satellite' pustules or papules in the surrounding skin. It favors warm, moist, intertriginous areas like the axillae, groin (diaper rash), and inframammary folds. Oral candidiasis (thrush) presents as white plaques on the buccal mucosa. Vulvovaginitis presents with thick, white, 'cottage cheese' discharge.",
    diagnosis: "Clinical appearance is often characteristic. A KOH preparation of skin scrapings will reveal budding yeasts and pseudohyphae.",
    treatment: "Keep the area dry. Topical antifungal agents like Nystatin or an azole (e.g., Clotrimazole, Miconazole) are effective. For extensive or refractory disease, oral Fluconazole may be used.",
    management: "Control of underlying predisposing factors is key, such as managing blood sugar in diabetics or ensuring proper inhaler technique to prevent thrush.",
    prognosis: "Excellent with treatment and management of predisposing factors.",
    notes: "Yeast infection causing beefy-red erythema with characteristic 'satellite pustules' in moist, intertriginous areas.",
    filters: {
      etiology: ["Candida albicans", "Yeast", "Immunosuppression"],
      clinical: ["Satellite Pustules", "Beefy-Red Erythema", "Intertriginous"],
      diagnosis: ["KOH Prep", "Pseudohyphae", "Clinical Diagnosis"],
      treatment: ["Topical Antifungals", "Nystatin", "Fluconazole"]
    }
  },
  {
    id: "skin65",
    name: "Scabies",
    etiology: ["Infestation", "Sarcoptes scabiei mite", "Ectoparasite"],
    pathogenesis: "An infestation of the skin by the Sarcoptes scabiei mite. The female mite burrows into the stratum corneum to lay her eggs. The intense pruritus is due to a delayed type IV hypersensitivity reaction to the mite, its eggs, and its feces (scybala).",
    morphology: "A skin scraping mounted in mineral oil can reveal the mite, eggs, or scybala. A biopsy shows a superficial and deep inflammatory infiltrate with numerous eosinophils. The burrow may be seen in the stratum corneum with the mite at the end.",
    clinicalFeatures: "The hallmark is severe, unrelenting pruritus that is classically worse at night. The characteristic lesion is a small, linear burrow, but these are often obscured by excoriations. Other lesions include small, erythematous papules and vesicles. Common sites are finger webs, wrists, axillae, and the genital area. The head is typically spared in adults.",
    diagnosis: "Diagnosis is confirmed by identifying the mite, eggs, or fecal pellets on a skin scraping. A high index of suspicion based on intractable pruritus and involvement of household contacts is often sufficient to treat.",
    treatment: "First-line treatment is topical 5% permethrin cream, applied from the neck down and left on for 8-14 hours, then repeated in one week. Oral ivermectin is an alternative, especially for institutional outbreaks. All household members and close contacts should be treated simultaneously, even if asymptomatic.",
    management: "All bedding, clothing, and towels used in the 3 days prior to treatment should be washed in hot water and dried on high heat. The intense itching may persist for 2-4 weeks after successful treatment due to the ongoing hypersensitivity reaction.",
    prognosis: "Excellent with proper treatment of the patient and all contacts.",
    notes: "Mite infestation causing intense nocturnal pruritus; diagnosis is confirmed by finding the mite or its eggs in a skin scraping of a burrow.",
    filters: {
      etiology: ["Sarcoptes scabiei", "Mite Infestation", "Hypersensitivity"],
      clinical: ["Intense Nocturnal Pruritus", "Burrows", "Finger Webs"],
      diagnosis: ["Skin Scraping", "Mite Identification", "Clinical Suspicion"],
      treatment: ["Permethrin Cream", "Oral Ivermectin", "Treat Contacts"]
    }
  },
  {
    id: "skin66",
    name: "Pediculosis (Lice)",
    etiology: ["Infestation", "Pediculus humanus", "Phthirus pubis"],
    pathogenesis: "An infestation by blood-sucking lice. Pediculus humanus capitis (head louse) infests the scalp, P. humanus corporis (body louse) lives in clothing seams and feeds on the body, and Phthirus pubis (crab louse) infests the pubic hair and other coarse body hair.",
    morphology: "Nits (eggs) are oval, whitish capsules firmly cemented to the hair shaft. Adult lice are 2-4 mm long, six-legged insects visible to the naked eye.",
    clinicalFeatures: "Pruritus is the main symptom, caused by a hypersensitivity reaction to louse saliva. Head lice infestation (pediculosis capitis) is common in school-aged children and presents with scalp itching and visible nits on hair shafts, especially behind the ears and on the nape of the neck. Body lice are associated with poor hygiene and can transmit diseases like epidemic typhus.",
    diagnosis: "Clinical diagnosis made by visualizing live lice or nits on the hair shafts or in clothing seams.",
    treatment: "For head lice, first-line treatment is over-the-counter topical pediculicides containing permethrin or pyrethrins. Malathion and oral ivermectin are prescription options for resistant cases. Wet-combing with a fine-toothed nit comb can help remove nits. For body lice, the key is to discard or wash all clothing and bedding in hot water; topical pediculicides are generally not needed.",
    management: "Examine close contacts and treat if infested. There is no need to fumigate the home or treat pets.",
    prognosis: "Excellent with appropriate treatment.",
    notes: "Lice infestation (head, body, or pubic) diagnosed by seeing live lice or nits (eggs) cemented to hair shafts.",
    filters: {
      etiology: ["Lice", "Ectoparasite", "Infestation"],
      clinical: ["Pruritus", "Nits on Hair", "Scalp Itching"],
      diagnosis: ["Visualization of Lice/Nits", "Clinical Diagnosis", "Nit Comb"],
      treatment: ["Topical Permethrin", "Wet Combing", "Oral Ivermectin"]
    }
  },
  {
    id: "skin67",
    name: "Pityriasis Rosea",
    etiology: ["Papulosquamous Disorder", "Viral Association (HHV-6/7)", "Idiopathic"],
    pathogenesis: "A common, self-limited inflammatory skin condition. It is thought to be a reactive exanthem triggered by a viral infection, with Human Herpesvirus 6 (HHV-6) and 7 (HHV-7) being the most likely candidates. It is not considered contagious.",
    morphology: "Superficial perivascular inflammatory infiltrate of lymphocytes. There is mild epidermal spongiosis and parakeratosis. Extravasated red blood cells in the papillary dermis are a common feature.",
    clinicalFeatures: "Classically begins with a single, larger, oval, pink-to-red patch with a collarette of scale, known as the 'herald patch.' This is followed 1-2 weeks later by a generalized eruption of smaller, similar-appearing oval papules and plaques. On the back, the long axes of these oval lesions tend to align along skin cleavage lines, forming a characteristic 'Christmas tree' or 'fir tree' pattern.",
    diagnosis: "Clinical diagnosis based on the characteristic history and morphology (herald patch followed by Christmas tree distribution). A KOH prep should be done to rule out tinea corporis. Serology for secondary syphilis should be considered as it can mimic pityriasis rosea ('the great imitator').",
    treatment: "The condition is self-limited and typically resolves on its own in 6-8 weeks without scarring. Treatment is for symptomatic relief of pruritus, using oral antihistamines or mild topical corticosteroids. Sunlight or UVB phototherapy may hasten resolution.",
    management: "Reassurance of the benign and self-limited nature of the rash.",
    prognosis: "Excellent. It resolves spontaneously and does not typically recur.",
    notes: "Self-limited rash that starts with a 'herald patch' and is followed by a generalized eruption in a 'Christmas tree' distribution.",
    filters: {
      etiology: ["Viral Exanthem", "HHV-6/7", "Idiopathic"],
      clinical: ["Herald Patch", "Christmas Tree Pattern", "Collarette of Scale"],
      diagnosis: ["Clinical Diagnosis", "Rule out Syphilis", "Rule out Tinea"],
      treatment: ["Self-Limited", "Symptomatic Relief", "Topical Steroids"]
    }
  },
  {
    id: "skin68",
    name: "Lupus Erythematosus (Cutaneous)",
    etiology: ["Autoimmune", "Connective Tissue Disorder", "Interface Dermatitis"],
    pathogenesis: "An autoimmune disease where autoantibodies and immune complexes damage tissue. In cutaneous lupus, UV light induces apoptosis of keratinocytes, which exposes nuclear antigens. This triggers an inflammatory response mediated by autoreactive T-cells and autoantibody deposition (e.g., anti-dsDNA, anti-Ro/SSA) at the dermoepidermal junction, leading to an interface dermatitis.",
    morphology: "Interface dermatitis with a dense perivascular and periadnexal lymphocytic infiltrate. There is vacuolar degeneration of the basal layer, epidermal atrophy, and follicular plugging. Dermal mucin deposition is a key feature. Direct immunofluorescence (DIF) shows granular deposits of IgG and C3 along the DE junction (positive 'lupus band test').",
    clinicalFeatures: "Discoid Lupus (DLE): Indurated, erythematous, scaly plaques that lead to atrophic scarring and dyspigmentation, typically on sun-exposed skin like the face and scalp (can cause scarring alopecia). Subacute Cutaneous Lupus (SCLE): Photosensitive, non-scarring, annular or papulosquamous plaques, strongly associated with anti-Ro/SSA antibodies. Acute Cutaneous Lupus: Malar 'butterfly' rash, a transient erythema over the cheeks and nose, associated with systemic disease flares.",
    diagnosis: "Clinical findings plus a skin biopsy for H&E and DIF. Serologic testing for autoantibodies (ANA, anti-dsDNA, anti-Ro, anti-La) is essential to evaluate for systemic disease.",
    treatment: "Strict sun protection is paramount. First-line medical therapy includes topical or intralesional corticosteroids. For widespread or refractory disease, systemic antimalarials (Hydroxychloroquine) are the treatment of choice. Other immunosuppressants may be needed for severe disease.",
    management: "All patients with cutaneous lupus should be evaluated and monitored for systemic involvement (SLE).",
    prognosis: "DLE is typically limited to the skin (~5% risk of progressing to SLE). SCLE has a stronger association with mild systemic disease (~50% meet criteria for SLE). The prognosis depends on the extent of systemic organ involvement.",
    notes: "Autoimmune interface dermatitis with a positive lupus band test on DIF. DLE causes scarring, while SCLE does not. Hydroxychloroquine is the mainstay of systemic treatment.",
    filters: {
      etiology: ["Autoimmune", "Interface Dermatitis", "Anti-Ro"],
      clinical: ["Discoid Plaques", "Malar Rash", "Photosensitivity"],
      diagnosis: ["Skin Biopsy", "Lupus Band Test", "ANA"],
      treatment: ["Sun Protection", "Hydroxychloroquine", "Topical Steroids"]
    }
  }, 
    {
    id: "skin69",
    name: "Dermatomyositis",
    etiology: ["Autoimmune", "Connective Tissue Disorder", "Paraneoplastic"],
    pathogenesis: "An autoimmune disease characterized by inflammation of the skin and muscles. It is a humorally-mediated microangiopathy where autoantibodies (e.g., anti-Mi-2, anti-Jo-1, anti-p155/140) and complement activation target small blood vessels in muscle and skin, leading to capillary damage, muscle ischemia, and a characteristic interface dermatitis.",
    morphology: "Skin biopsy shows an interface dermatitis similar to cutaneous lupus, with basal vacuolization and a sparse perivascular lymphocytic infiltrate. Increased dermal mucin is also present. Muscle biopsy is key for diagnosis, showing perifascicular atrophy of muscle fibers and perivascular inflammatory infiltrates.",
    clinicalFeatures: "Pathognomonic skin findings include the Heliotrope rash (violaceous discoloration of the eyelids, often with edema) and Gottron's papules (violaceous papules over the knuckles and other extensor surfaces). Patients also develop symmetric proximal muscle weakness. In adults, there is a strong association with internal malignancy (paraneoplastic syndrome), especially ovarian, lung, and colon cancer.",
    diagnosis: "Based on characteristic skin findings, proximal muscle weakness, elevated muscle enzymes (CK, aldolase), and confirmatory muscle biopsy or EMG. A skin biopsy can support the diagnosis. Autoantibody testing helps stratify subsets and risk.",
    treatment: "Systemic corticosteroids (e.g., high-dose Prednisone) are the first-line treatment to control muscle and skin inflammation. Steroid-sparing immunosuppressants like Methotrexate or Azathioprine are often added. Hydroxychloroquine can be used for skin disease.",
    management: "All adults diagnosed with dermatomyositis require a thorough, age-appropriate cancer screening due to the high risk of associated malignancy.",
    prognosis: "Prognosis depends on the severity of muscle disease, interstitial lung disease (a major cause of mortality, associated with anti-Jo-1), and the presence of an underlying malignancy.",
    notes: "Autoimmune disease with pathognomonic skin findings (Heliotrope rash, Gottron's papules) and proximal muscle weakness. Strongly associated with internal malignancy in adults.",
    filters: {
      etiology: ["Autoimmune", "Paraneoplastic", "Microangiopathy"],
      clinical: ["Heliotrope Rash", "Gottron's Papules", "Proximal Weakness"],
      diagnosis: ["Muscle Biopsy", "Elevated CK", "Perifascicular Atrophy"],
      treatment: ["Systemic Corticosteroids", "Immunosuppressants", "Cancer Screening"]
    }
  },
  {
    id: "skin70",
    name: "Scleroderma / Systemic Sclerosis (Morphea)",
    etiology: ["Autoimmune", "Connective Tissue Disorder", "Fibrosis"],
    pathogenesis: "A complex autoimmune disease characterized by three features: vasculopathy, inflammation, and widespread fibrosis of the skin and internal organs. The initial event is thought to be endothelial cell injury, which leads to an inflammatory cascade and activation of fibroblasts, resulting in excessive collagen deposition. Morphea is the term for localized scleroderma, which is confined to the skin and does not involve internal organs.",
    morphology: "Early inflammatory stage shows perivascular lymphocytic infiltrates. The hallmark of the later stage is extensive dermal and subcutaneous fibrosis. The dermis is thickened with dense, hyalinized collagen bundles arranged parallel to the epidermis. Adnexal structures and subcutaneous fat are progressively lost (entrapped).",
    clinicalFeatures: "Morphea: Presents as one or more well-demarcated, indurated, hypo- or hyperpigmented plaques that feel firm or 'hidebound.' Systemic Sclerosis: Begins with Raynaud phenomenon and swollen, puffy fingers, progressing to skin thickening and hardening (sclerodactyly). Can be limited (face and distal extremities) or diffuse (trunk and proximal extremities), with the diffuse form having a higher risk of significant internal organ involvement (lungs, heart, kidneys, GI tract).",
    diagnosis: "Clinical diagnosis based on characteristic skin changes. Skin biopsy confirms fibrosis. Serologic testing for autoantibodies (e.g., anti-Scl-70/topoisomerase I for diffuse disease, anti-centromere for limited disease) is crucial for classification and prognosis.",
    treatment: "There is no cure. Treatment is organ-based and aims to manage symptoms and slow progression. For morphea, potent topical corticosteroids or phototherapy may be used. For systemic disease, immunosuppressants like Mycophenolate Mofetil or Cyclophosphamide are used for lung fibrosis. Vasodilators are used for Raynaud's.",
    management: "Requires a multidisciplinary team to manage organ complications, such as pulmonary hypertension and scleroderma renal crisis.",
    prognosis: "Morphea has a good prognosis. The prognosis of systemic sclerosis is variable and depends on the subtype and extent of internal organ fibrosis, with pulmonary involvement being the leading cause of death.",
    notes: "Characterized by excessive collagen deposition leading to skin fibrosis ('hardening'). Morphea is localized to the skin, while systemic sclerosis involves internal organs.",
    filters: {
      etiology: ["Autoimmune", "Fibrosis", "Vasculopathy"],
      clinical: ["Morphea", "Sclerodactyly", "Raynaud Phenomenon"],
      diagnosis: ["Skin Biopsy", "Anti-Scl-70", "Anti-Centromere"],
      treatment: ["Immunosuppressants", "Mycophenolate", "Supportive"]
    }
  },
  {
    id: "skin71",
    name: "Leukocytoclastic Vasculitis (LCV)",
    etiology: ["Small Vessel Vasculitis", "Immune Complex Deposition", "Drug/Infection Trigger"],
    pathogenesis: "An inflammatory disorder affecting small blood vessels (post-capillary venules) in the skin. It is a type III hypersensitivity reaction where circulating immune complexes (often triggered by drugs, infections, or systemic disease) deposit in vessel walls. This activates complement, which attracts neutrophils. The neutrophils release lytic enzymes, damaging the vessel walls.",
    morphology: "The histologic hallmark is inflammation of small vessel walls with a perivascular infiltrate composed predominantly of neutrophils. Many of these neutrophils are fragmented, a process called leukocytoclasis ('nuclear dust'). Fibrinoid necrosis of the vessel wall and extravasation of red blood cells are also seen.",
    clinicalFeatures: "The classic presentation is 'palpable purpura'—non-blanching, purpuric papules that are often most prominent on the lower extremities and other dependent areas. Lesions can also be urticarial, vesicular, or ulcerative. Systemic symptoms like fever, arthralgias, and myalgias may be present.",
    diagnosis: "A punch biopsy of a new (24-48 hour old) purpuric papule is required for diagnosis and will show the characteristic histologic features. Direct immunofluorescence can show C3 and immunoglobulin deposits in vessel walls.",
    treatment: "Treatment involves identifying and removing the trigger (e.g., stop the offending drug). Mild cases may be managed with rest, leg elevation, and NSAIDs. More severe or persistent cases may require treatment with colchicine, dapsone, or a course of systemic corticosteroids.",
    management: "A workup to look for an underlying cause is essential, including evaluation for infections (e.g., streptococcus, hepatitis), autoimmune diseases (e.g., lupus, rheumatoid arthritis), and malignancy.",
    prognosis: "Most cases of cutaneous LCV are acute and self-limited, resolving in a few weeks once the trigger is removed. Chronic or recurrent disease can occur.",
    notes: "Small vessel vasculitis presenting as palpable purpura on the lower legs; histology shows neutrophilic inflammation and nuclear debris (leukocytoclasis) in vessel walls.",
    filters: {
      etiology: ["Type III Hypersensitivity", "Immune Complex", "Drug-Induced"],
      clinical: ["Palpable Purpura", "Lower Extremities", "Non-Blanching"],
      diagnosis: ["Skin Biopsy", "Leukocytoclasis", "Fibrinoid Necrosis"],
      treatment: ["Remove Trigger", "Corticosteroids", "Colchicine"]
    }
  },
  {
    id: "skin72",
    name: "Henoch-Schönlein Purpura (HSP)",
    etiology: ["IgA Vasculitis", "Small Vessel Vasculitis", "Post-Infectious"],
    pathogenesis: "A specific subtype of leukocytoclastic vasculitis characterized by the deposition of IgA-containing immune complexes in small vessels. It most commonly affects children and is often preceded by an upper respiratory tract infection (especially streptococcal).",
    morphology: "The histology is that of a leukocytoclastic vasculitis. The defining feature is seen on direct immunofluorescence (DIF), which demonstrates granular deposits of IgA within the walls of small dermal vessels.",
    clinicalFeatures: "Defined by a classic tetrad of symptoms: 1) Palpable purpura (identical to LCV), primarily on the buttocks and lower extremities; 2) Arthralgias/arthritis, typically of the knees and ankles; 3) Abdominal pain, which can be colicky and associated with GI bleeding; and 4) Renal disease (glomerulonephritis), which is the most serious potential complication.",
    diagnosis: "Primarily a clinical diagnosis based on the tetrad of symptoms in a child. A skin biopsy with DIF showing IgA deposition is confirmatory. Urinalysis is crucial to monitor for hematuria and proteinuria, indicating kidney involvement.",
    treatment: "Treatment is mainly supportive with rest, hydration, and pain control (NSAIDs). Systemic corticosteroids are used for severe abdominal pain or significant renal disease.",
    management: "Regular monitoring of blood pressure and urinalysis is required for several months after diagnosis to screen for the development or progression of nephritis.",
    prognosis: "Excellent in most children, with the condition being self-limited and resolving within a month. The long-term prognosis is determined by the severity of kidney involvement. A small percentage may develop chronic kidney disease.",
    notes: "The most common childhood vasculitis, characterized by IgA deposition and a tetrad of palpable purpura, arthritis, abdominal pain, and potential nephritis.",
    filters: {
      etiology: ["IgA Vasculitis", "Post-Infectious", "Childhood"],
      clinical: ["Palpable Purpura", "Arthritis", "Abdominal Pain"],
      diagnosis: ["Clinical Diagnosis", "IgA on DIF", "Urinalysis"],
      treatment: ["Supportive Care", "Corticosteroids", "Monitoring"]
    }
  },
  {
    id: "skin73",
    name: "Erythema Nodosum",
    etiology: ["Panniculitis", "Delayed Hypersensitivity", "Reactive"],
    pathogenesis: "A form of panniculitis (inflammation of subcutaneous fat) that is considered a delayed-type hypersensitivity reaction to a variety of underlying stimuli. It is not a true vasculitis. Common triggers include infections (streptococcus, tuberculosis), drugs (oral contraceptives, sulfonamides), systemic inflammatory diseases (sarcoidosis, IBD), and pregnancy.",
    morphology: "The inflammation is centered in the septa of the subcutaneous fat, making it a 'septal panniculitis' without vasculitis. Early lesions show septal edema, fibrin, and a neutrophilic infiltrate. Later lesions show a more lymphocytic and granulomatous infiltrate with septal fibrosis. A deep incisional or excisional biopsy is required to obtain adequate subcutaneous tissue.",
    clinicalFeatures: "Presents as the acute onset of tender, erythematous, non-ulcerated subcutaneous nodules, typically located on the anterior shins. The nodules are often poorly defined and feel like deep bruises. Patients may have associated fever, malaise, and arthralgias.",
    diagnosis: "Primarily a clinical diagnosis. A biopsy is usually not necessary if the presentation is classic. A thorough history, review of systems, and workup (e.g., chest X-ray for sarcoidosis/TB, throat culture for strep) should be performed to identify the underlying trigger.",
    treatment: "Treatment is directed at the underlying cause if one is identified. Symptomatic treatment includes rest, leg elevation, and NSAIDs. Potassium iodide or systemic corticosteroids can be used for severe or persistent cases.",
    management: "Identifying and managing the underlying trigger is the most important aspect of care.",
    prognosis: "Excellent. The condition is self-limited, with lesions typically resolving without scarring over 3-6 weeks, often leaving a bruise-like discoloration.",
    notes: "A septal panniculitis presenting as tender red nodules on the anterior shins; it is a hypersensitivity reaction to an underlying systemic trigger.",
    filters: {
      etiology: ["Septal Panniculitis", "Hypersensitivity", "Reactive"],
      clinical: ["Tender Shin Nodules", "Erythematous", "Subcutaneous"],
      diagnosis: ["Clinical Diagnosis", "Workup for Trigger", "Deep Biopsy"],
      treatment: ["NSAIDs", "Rest", "Treat Underlying Cause"]
    }
  },
  {
    id: "skin74",
    name: "Sarcoidosis (Cutaneous)",
    etiology: ["Granulomatous Disease", "Idiopathic", "Immune Dysregulation"],
    pathogenesis: "A multisystem granulomatous disease of unknown etiology, characterized by the formation of non-caseating granulomas in various organs. It is thought to be caused by an exaggerated T-cell immune response to an unidentified antigen in a genetically susceptible individual. The skin is one of the most commonly affected organs after the lungs and lymph nodes.",
    morphology: "The histologic hallmark is the 'naked' non-caseating granuloma. This is a well-formed, circumscribed collection of epithelioid histiocytes and multinucleated giant cells with only a sparse peripheral rim of lymphocytes (hence, 'naked'). Special stains for fungi and mycobacteria are negative.",
    clinicalFeatures: "Cutaneous manifestations are diverse. Specific lesions show granulomas on biopsy and include reddish-brown papules and plaques, often in an annular configuration or favoring scars ('scar sarcoidosis'). Lupus pernio is a violaceous, indurated plaque on the nose, cheeks, or ears and is pathognomonic for sarcoidosis. Erythema nodosum is a common non-specific (reactive) finding.",
    diagnosis: "Requires a combination of clinical/radiographic findings, histologic evidence of non-caseating granulomas, and exclusion of other granulomatous diseases (like infections). A skin biopsy of a specific lesion is a safe and easy way to obtain tissue for diagnosis.",
    treatment: "Potent topical or intralesional corticosteroids are used for limited skin disease. For disfiguring or widespread cutaneous disease, systemic therapy with antimalarials (hydroxychloroquine), methotrexate, or TNF-alpha inhibitors (infliximab) may be necessary. Systemic corticosteroids are used for significant organ involvement (e.g., pulmonary).",
    management: "All patients with cutaneous sarcoidosis need a full systemic evaluation, including a chest X-ray, pulmonary function tests, and ophthalmology exam, to assess for organ involvement.",
    prognosis: "Highly variable. Many have self-limited disease, while others develop chronic, progressive organ damage. Pulmonary fibrosis is the major cause of morbidity and mortality.",
    notes: "Multisystem disease defined by 'naked' non-caseating granulomas. Lupus pernio (violaceous plaques on the nose/cheeks) is a pathognomonic skin finding.",
    filters: {
      etiology: ["Granulomatous", "Idiopathic", "Immune"],
      clinical: ["Lupus Pernio", "Papules/Plaques", "Scar Sarcoidosis"],
      diagnosis: ["Biopsy", "Non-Caseating Granuloma", "Chest X-Ray"],
      treatment: ["Corticosteroids", "Methotrexate", "Hydroxychloroquine"]
    }
  },
  {
    id: "skin75",
    name: "Neurofibromatosis Type 1 (NF1)",
    etiology: ["Genetic Disorder", "Autosomal Dominant", "NF1 Gene Mutation"],
    pathogenesis: "An autosomal dominant neurocutaneous disorder caused by a mutation in the NF1 gene on chromosome 17. The NF1 gene codes for neurofibromin, a tumor suppressor protein that down-regulates the RAS signaling pathway. Loss of neurofibromin leads to uncontrolled cell growth and the formation of various tumors, particularly of the nervous system.",
    morphology: "Café-au-lait macules show increased melanin in the basal layer. Neurofibromas are benign peripheral nerve sheath tumors composed of a mixture of Schwann cells, perineurial-like cells, and fibroblasts in a loose, myxoid stroma.",
    clinicalFeatures: "Diagnosis is made by clinical criteria. Key cutaneous findings include: 1) Six or more café-au-lait macules; 2) Two or more neurofibromas of any type or one plexiform neurofibroma (a large, deep neurofibroma); 3) Axillary or inguinal freckling (Crowe's sign). Other features include optic pathway gliomas, Lisch nodules (hamartomas of the iris), and distinctive osseous lesions.",
    diagnosis: "Clinical diagnosis based on meeting at least two of the established diagnostic criteria. Genetic testing can confirm the NF1 mutation.",
    treatment: "There is no cure. Management is focused on surveillance and treatment of complications. Neurofibromas can be surgically removed if they are painful, disfiguring, or compressing vital structures. Selumetinib, a MEK inhibitor, is approved for inoperable plexiform neurofibromas.",
    management: "Requires lifelong, multidisciplinary monitoring for complications, including learning disabilities, hypertension, scoliosis, and the development of malignant peripheral nerve sheath tumors (MPNST), which is the leading cause of mortality.",
    prognosis: "Variable. Many individuals have mild disease, but there is a risk of serious complications. Life expectancy is reduced, primarily due to the risk of malignancy (MPNST, leukemia) and vascular disease.",
    notes: "Autosomal dominant disorder with café-au-lait macules, neurofibromas, and axillary freckling (Crowe's sign), caused by an NF1 mutation.",
    filters: {
      etiology: ["Genetic", "Autosomal Dominant", "NF1 Mutation"],
      clinical: ["Café-au-lait Macules", "Neurofibromas", "Crowe's Sign"],
      diagnosis: ["Clinical Criteria", "Genetic Testing", "Lisch Nodules"],
      treatment: ["Surveillance", "Surgical Excision", "Selumetinib"]
    }
  },
  {
    id: "skin76",
    name: "Tuberous Sclerosis (TS)",
    etiology: ["Genetic Disorder", "Autosomal Dominant", "TSC1/TSC2 Mutation"],
    pathogenesis: "An autosomal dominant neurocutaneous disorder caused by mutations in either the TSC1 (hamartin) or TSC2 (tuberin) gene. These proteins form a complex that inhibits the mTOR pathway, a key regulator of cell growth and proliferation. Loss of this inhibition leads to the formation of hamartomas (benign tumors) in multiple organs, including the brain, skin, kidneys, heart, and lungs.",
    morphology: "Angiofibromas are composed of a proliferation of blood vessels and fibrous stroma. Ash-leaf spots are poorly pigmented areas with reduced melanin and giant melanosomes. Shagreen patches are connective tissue hamartomas.",
    clinicalFeatures: "Classic cutaneous findings form a triad: 1) Ash-leaf spots (hypopigmented macules, best seen with a Wood's lamp); 2) Angiofibromas (adenoma sebaceum), which are reddish papules on the central face; and 3) Shagreen patch, a flesh-colored, 'orange-peel' textured plaque, typically on the lower back. Other features include periungual fibromas (Koenen tumors), seizures (infantile spasms), intellectual disability, and renal angiomyolipomas.",
    diagnosis: "Clinical diagnosis based on major and minor criteria. Genetic testing can confirm the mutation.",
    treatment: "There is no cure. Management is focused on surveillance and treatment of complications. Seizures are a major source of morbidity. mTOR inhibitors like Everolimus or Sirolimus are approved to treat specific complications like renal angiomyolipomas and subependymal giant cell astrocytomas (SEGAs).",
    management: "Requires lifelong, multidisciplinary care to monitor for and manage the multisystem manifestations.",
    prognosis: "Highly variable, depending on the severity of neurologic involvement (seizures, cognitive impairment) and other organ complications. Life expectancy can be normal or severely reduced.",
    notes: "Autosomal dominant disorder with a triad of ash-leaf spots, angiofibromas, and shagreen patches, caused by TSC1/TSC2 mutations leading to mTOR pathway activation.",
    filters: {
      etiology: ["Genetic", "Autosomal Dominant", "mTOR Pathway"],
      clinical: ["Ash-Leaf Spots", "Angiofibromas", "Shagreen Patch"],
      diagnosis: ["Clinical Criteria", "Genetic Testing", "Wood's Lamp"],
      treatment: ["Surveillance", "mTOR Inhibitors", "Seizure Control"]
    }
  },
  {
    id: "skin77",
    name: "Xeroderma Pigmentosum (XP)",
    etiology: ["Genetic Disorder", "Autosomal Recessive", "DNA Repair Defect"],
    pathogenesis: "A rare autosomal recessive disorder caused by mutations in genes involved in the nucleotide excision repair (NER) pathway. NER is the primary mechanism for removing UV-induced DNA damage, such as pyrimidine dimers. A defective NER pathway leads to an extreme sensitivity to UV radiation and a massively increased risk of developing skin cancer.",
    morphology: "Skin biopsies show features of severe, premature photodamage. In later stages, biopsies will show various cutaneous malignancies.",
    clinicalFeatures: "Patients present in early childhood with a severe, blistering sunburn after minimal sun exposure. This is followed by the rapid development of freckle-like pigmentation (poikiloderma) on sun-exposed skin. By early childhood, they begin to develop numerous cutaneous malignancies, including basal cell carcinoma, squamous cell carcinoma, and melanoma, at a rate thousands of times higher than the general population. Neurologic degeneration and ocular problems are also common.",
    diagnosis: "Clinical diagnosis based on extreme photosensitivity and early onset of skin cancers. The diagnosis can be confirmed by cellular assays demonstrating defective DNA repair or by genetic testing.",
    treatment: "There is no cure. The cornerstone of management is rigorous, lifelong, extreme protection from all UV light sources (sunlight, certain types of artificial light). This includes protective clothing, high-SPF sunscreens, and avoiding the outdoors during daylight hours.",
    management: "Requires frequent (every 3-6 months) full-body skin examinations by a dermatologist for early detection and treatment of skin cancers. Oral retinoids (isotretinoin) may be used as chemoprophylaxis to reduce the rate of new skin cancer development.",
    prognosis: "Poor. Life expectancy is significantly reduced, with death often occurring in early adulthood due to metastatic skin cancer or neurologic degeneration.",
    notes: "Autosomal recessive defect in nucleotide excision repair (NER), leading to extreme UV sensitivity and a >1000-fold increased risk of skin cancer.",
    filters: {
      etiology: ["Genetic", "DNA Repair Defect", "Autosomal Recessive"],
      clinical: ["Extreme Photosensitivity", "Early Skin Cancers", "Freckling"],
      diagnosis: ["Clinical Diagnosis", "Genetic Testing", "DNA Repair Assay"],
      treatment: ["Strict UV Avoidance", "Frequent Skin Exams", "Oral Retinoids"]
    }
  }
];



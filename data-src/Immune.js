const pathoData = [
  // I. Hypersensitivity Reactions
  {
    id: "immune1",
    name: "Type I Hypersensitivity",
    etiology: ["Allergen Exposure", "Genetic Predisposition", "IgE Production"],
    pathogenesis: "Initial exposure to an allergen primes TH2 cells, which stimulate B cells to class switch and produce IgE. IgE binds to FcεRI receptors on mast cells and basophils. Upon re-exposure, the allergen cross-links the surface-bound IgE, causing mast cell degranulation and release of preformed mediators (histamine, proteases) and newly synthesized mediators (prostaglandins, leukotrienes, cytokines).",
    morphology: "Gross: Vasodilation, edema (wheal and flare), mucus secretion, and smooth muscle contraction (bronchoconstriction). Microscopic: Mast cell degranulation, eosinophil infiltration in late-phase reaction, mucosal and submucosal edema.",
    clinicalFeatures: "Immediate reaction (minutes): Urticaria, angioedema, rhinitis, conjunctivitis, bronchospasm, vomiting, diarrhea. Systemic anaphylaxis: Hypotension (shock), respiratory distress, may be fatal. Late-phase reaction (2-24 hours): Inflammation, tissue destruction.",
    diagnosis: "Clinical history of symptoms following allergen exposure. Skin prick tests to identify specific allergens. Measurement of allergen-specific IgE in serum (RAST).",
    treatment: "Avoidance of known allergens. Antihistamines (e.g., Cetirizine, Loratadine). Cromolyn sodium (mast cell stabilizer). Leukotriene antagonists (e.g., Montelukast). Anaphylaxis: Epinephrine is first-line. Corticosteroids and bronchodilators are adjunctive.",
    management: "Allergen immunotherapy (desensitization) to induce tolerance. Patient education on allergen avoidance and use of emergency epinephrine auto-injectors.",
    prognosis: "Generally good with allergen avoidance and proper management. Anaphylaxis can be life-threatening if not treated promptly.",
    notes: "Key mediators are IgE and mast cells; the reaction is immediate upon re-exposure to a specific allergen.",
    filters: {
      etiology: ["Allergen", "IgE Mediated", "Atopy"],
      clinical: ["Anaphylaxis", "Urticaria", "Allergic Rhinitis"],
      diagnosis: ["Skin Prick Test", "Allergen Specific IgE", "Clinical History"],
      treatment: ["Epinephrine", "Antihistamines", "Corticosteroids"]
    }
  },
  {
    id: "immune2",
    name: "Type II Hypersensitivity",
    etiology: ["Antibody Mediated", "Autoimmune", "Drug Induced"],
    pathogenesis: "IgG or IgM antibodies bind to antigens on the surface of host cells or in the extracellular matrix. This leads to cell destruction or dysfunction via three main mechanisms: 1) Opsonization and phagocytosis by macrophages. 2) Complement activation leading to cell lysis (MAC) or phagocytosis (C3b). 3) Antibody-dependent cell-mediated cytotoxicity (ADCC) by NK cells.",
    morphology: "Varies by disease. Autoimmune hemolytic anemia: Erythrocyte phagocytosis in spleen (extravascular hemolysis) or intravascular hemolysis. Goodpasture syndrome: Linear deposition of IgG and complement along the glomerular and alveolar basement membranes.",
    clinicalFeatures: "Manifestations depend on the target tissue. Hemolytic anemia: Fatigue, jaundice, splenomegaly. Goodpasture syndrome: Hemoptysis, hematuria, renal failure. Myasthenia gravis: Muscle weakness, ptosis. Graves disease: Hyperthyroidism.",
    diagnosis: "Detection of antibodies against target cells or tissues (e.g., Direct Coombs test for AIHA). Immunohistochemistry showing linear antibody deposition (e.g., on renal biopsy for Goodpasture).",
    treatment: "Depends on the specific disorder. Immunosuppression with corticosteroids or other agents (e.g., Rituximab). Plasmapheresis to remove offending antibodies. Supportive care (e.g., blood transfusions for anemia).",
    management: "Long-term immunosuppression may be required. Monitoring for disease activity and treatment side effects.",
    prognosis: "Highly variable depending on the specific disease, target organ, and response to treatment.",
    notes: "Characterized by antibodies (IgG, IgM) binding directly to cell surface or fixed tissue antigens.",
    filters: {
      etiology: ["IgG Mediated", "IgM Mediated", "Autoantibody"],
      clinical: ["Hemolysis", "Nephritis", "Muscle Weakness"],
      diagnosis: ["Direct Coombs Test", "Biopsy", "Antibody Titer"],
      treatment: ["Corticosteroids", "Plasmapheresis", "Immunosuppression"]
    }
  },
  {
    id: "immune3",
    name: "Type III Hypersensitivity",
    etiology: ["Immune Complex Deposition", "Autoimmune", "Persistent Infection"],
    pathogenesis: "Antigen-antibody (immune) complexes form in circulation. When antigen is in slight excess, small, soluble complexes are formed that are not efficiently cleared by phagocytes. These complexes deposit in vessel walls or tissues (e.g., glomeruli, joints). Deposited complexes activate the complement system, leading to recruitment of neutrophils and macrophages which release lysosomal enzymes and ROS, causing tissue damage (vasculitis, glomerulonephritis).",
    morphology: "Fibrinoid necrosis of vessel walls with intense neutrophilic infiltrate (leukocytoclastic vasculitis). Granular ('lumpy-bumpy') deposits of immune complexes and complement seen on immunofluorescence microscopy of affected tissues (e.g., glomeruli in post-streptococcal glomerulonephritis).",
    clinicalFeatures: "Systemic manifestations: Fever, urticaria, arthralgias, lymphadenopathy (classic serum sickness). Vasculitis: Palpable purpura. Glomerulonephritis: Hematuria, proteinuria, edema. Arthritis: Joint pain and swelling.",
    diagnosis: "Clinical presentation. Decreased serum complement levels (C3, C4) due to consumption. Biopsy of affected organ (e.g., skin or kidney) showing immune complex deposition and vasculitis.",
    treatment: "Removal of the offending agent (e.g., drug, infectious agent). Anti-inflammatory drugs (NSAIDs). Corticosteroids for severe manifestations. Immunosuppressive agents in severe or persistent cases.",
    management: "Supportive care and management of organ-specific complications (e.g., renal failure).",
    prognosis: "Often self-limited if the inciting antigen is removed. Can become chronic with persistent antigen exposure (e.g., SLE).",
    notes: "The key pathology is tissue damage from circulating antigen-antibody complexes depositing in small vessels.",
    filters: {
      etiology: ["Immune Complex", "Antigen Excess", "Complement Activation"],
      clinical: ["Serum Sickness", "Vasculitis", "Glomerulonephritis"],
      diagnosis: ["Low C3 C4", "Biopsy", "Granular Immunofluorescence"],
      treatment: ["Anti-inflammatory", "Corticosteroids", "Address Cause"]
    }
  },
  {
    id: "immune4",
    name: "Type IV Hypersensitivity",
    etiology: ["T-Cell Mediated", "Delayed Reaction", "Intracellular Pathogens"],
    pathogenesis: "Mediated by T-lymphocytes, not antibodies. Two main types: 1) Delayed-Type Hypersensitivity (DTH): CD4+ T cells (TH1) are sensitized by an antigen. Upon re-exposure, they secrete cytokines (e.g., IFN-γ) that recruit and activate macrophages, leading to inflammation and tissue injury. 2) T-Cell-Mediated Cytotoxicity: CD8+ cytotoxic T lymphocytes (CTLs) directly kill antigen-expressing target cells.",
    morphology: "Perivascular cuffing by lymphocytes and macrophages. Granuloma formation in cases of persistent antigen (e.g., tuberculosis), characterized by aggregates of epithelioid macrophages, giant cells, and a surrounding rim of lymphocytes. Epidermal cell damage in contact dermatitis.",
    clinicalFeatures: "Reaction is delayed, typically 24-72 hours after antigen exposure. Contact dermatitis (e.g., poison ivy): Erythema, vesicles, itching. Tuberculin (PPD) skin test: Localized induration and erythema. Granulomatous inflammation in TB or sarcoidosis.",
    diagnosis: "Primarily clinical. Patch testing for contact dermatitis. PPD test for TB exposure. Biopsy showing characteristic histopathology (e.g., granulomas).",
    treatment: "Avoidance of the inciting antigen. Topical or systemic corticosteroids to suppress the inflammatory response. Immunosuppressive agents for severe or chronic conditions.",
    management: "Symptomatic relief. Patient education for avoidance of triggers.",
    prognosis: "Generally good if the antigen can be identified and avoided. Chronic diseases like rheumatoid arthritis involve a significant Type IV component and require long-term management.",
    notes: "The only antibody-independent hypersensitivity reaction; it is mediated by CD4+ and/or CD8+ T cells.",
    filters: {
      etiology: ["Cell Mediated", "CD4 T-Cells", "CD8 T-Cells"],
      clinical: ["Contact Dermatitis", "Granuloma", "PPD Test"],
      diagnosis: ["Patch Test", "Biopsy", "Clinical History"],
      treatment: ["Corticosteroids", "Avoidance", "Immunosuppression"]
    }
  },
  // II. Autoimmune Diseases
  {
    id: "immune5",
    name: "Systemic Lupus Erythematosus (SLE)",
    etiology: ["Autoimmune", "Genetic Predisposition", "Environmental Factors"],
    pathogenesis: "A systemic autoimmune disease caused by a failure of self-tolerance, leading to the production of a wide array of autoantibodies, particularly antinuclear antibodies (ANAs). The deposition of immune complexes (Type III hypersensitivity) and binding of antibodies to various cells and tissues (Type II hypersensitivity) cause widespread inflammation and tissue damage.",
    morphology: "Glomerulonephritis (diffuse proliferative is most common and severe), with 'wire loop' lesions on light microscopy and granular immune deposits on IF. Libman-Sacks endocarditis (small, sterile vegetations on both sides of heart valves). Malar 'butterfly' rash. Hematoxylin bodies in tissues.",
    clinicalFeatures: "Highly variable. Constitutional: Fever, fatigue, weight loss. Musculoskeletal: Arthralgia, arthritis. Dermatologic: Malar rash, discoid rash, photosensitivity. Renal: Lupus nephritis (proteinuria, hematuria). Hematologic: Cytopenias. Serositis: Pleuritis, pericarditis.",
    diagnosis: "Based on characteristic clinical findings and presence of autoantibodies. ANA is a sensitive screening test. Anti-dsDNA and Anti-Smith (Anti-Sm) antibodies are highly specific. Low C3/C4 levels often correlate with disease activity.",
    treatment: "Hydroxychloroquine for all patients. NSAIDs for mild symptoms. Corticosteroids for flares. Immunosuppressants (e.g., Mycophenolate Mofetil, Cyclophosphamide, Azathioprine) for major organ involvement (especially nephritis). Belimumab (anti-BAFF) is a biologic option.",
    management: "Sun protection. Regular monitoring for organ damage, especially renal and cardiovascular disease. Management of comorbidities.",
    prognosis: "Variable, with relapsing and remitting course. Renal failure and infections are major causes of death. Prognosis has improved significantly with modern therapies.",
    notes: "Hallmark is the production of autoantibodies, especially anti-dsDNA and anti-Sm, leading to immune complex deposition.",
    filters: {
      etiology: ["Autoimmune", "Anti-dsDNA", "Anti-Sm"],
      clinical: ["Malar Rash", "Lupus Nephritis", "Arthritis"],
      diagnosis: ["ANA Test", "Low Complement", "Specific Antibodies"],
      treatment: ["Hydroxychloroquine", "Corticosteroids", "Immunosuppressants"]
    }
  },
    {
    id: "immune6",
    name: "Rheumatoid Arthritis (RA)",
    etiology: ["Autoimmune", "Genetic Factors (HLA-DR4)", "Environmental Triggers"],
    pathogenesis: "An autoimmune response targets synovial joints. CD4+ T cells activate macrophages, which produce pro-inflammatory cytokines (TNF, IL-1, IL-6). B cells produce autoantibodies, including Rheumatoid Factor (RF, an IgM against the Fc portion of IgG) and anti-citrullinated protein antibodies (ACPA). This chronic inflammation leads to the formation of a pannus—a proliferative, inflammatory synovium—which invades and destroys articular cartilage and bone.",
    morphology: "Symmetric arthritis of small joints (MCP, PIP). Synovial cell hyperplasia, dense inflammatory infiltrates (lymphocytes, plasma cells, macrophages). Increased vascularity. Pannus formation with cartilage erosion and bone destruction. Subcutaneous rheumatoid nodules. Ulnar deviation, swan-neck and boutonnière deformities.",
    clinicalFeatures: "Insidious onset of symmetric polyarthritis, morning stiffness lasting >1 hour. Affects small joints of hands and feet first (spares DIP joints). Systemic symptoms: fatigue, fever. Extra-articular manifestations: rheumatoid nodules, vasculitis, scleritis, interstitial lung disease.",
    diagnosis: "Clinical criteria (joint involvement, duration). Positive RF (sensitive but not specific) and anti-CCP/ACPA (highly specific). Elevated ESR and CRP. Radiographs show joint space narrowing, bony erosions, and juxta-articular osteopenia.",
    treatment: "Disease-modifying antirheumatic drugs (DMARDs) are the cornerstone. Methotrexate is first-line. Biologic DMARDs (e.g., TNF inhibitors like Adalimumab, Etanercept; IL-6 inhibitors like Tocilizumab; B-cell depleters like Rituximab). NSAIDs and corticosteroids for symptom control.",
    management: "Early and aggressive treatment to prevent joint destruction. Physical and occupational therapy. Regular monitoring for disease activity and drug toxicity.",
    prognosis: "Chronic disease leading to progressive joint destruction and disability if untreated. Modern therapies have significantly improved outcomes. Increased risk of cardiovascular disease.",
    notes: "Hallmark is the formation of a pannus that erodes articular cartilage and bone, driven by cytokines like TNF-α.",
    filters: {
      etiology: ["Autoimmune", "HLA-DR4", "Anti-CCP"],
      clinical: ["Symmetric Arthritis", "Morning Stiffness", "Rheumatoid Nodules"],
      diagnosis: ["Rheumatoid Factor", "Anti-CCP Antibodies", "Elevated ESR CRP"],
      treatment: ["Methotrexate", "TNF Inhibitors", "DMARDs"]
    }
  },
  {
    id: "immune7",
    name: "Sjögren Syndrome",
    etiology: ["Autoimmune", "Genetic Predisposition", "Viral Triggers"],
    pathogenesis: "An autoimmune disease characterized by lymphocytic infiltration and destruction of the lacrimal and salivary glands. It is driven by ductal epithelial cells acting as antigen-presenting cells, activating CD4+ T cells and B cells. This results in autoantibody production (anti-SSA/Ro, anti-SSB/La) and glandular fibrosis, leading to decreased secretion.",
    morphology: "Intense lymphocytic and plasma cell infiltration (focal lymphocytic sialadenitis) with destruction of acini in salivary and lacrimal glands. Glandular atrophy and fibrosis. Hyperplasia of ductal lining cells can form 'epimyoepithelial islands'.",
    clinicalFeatures: "Dry eyes (keratoconjunctivitis sicca) and dry mouth (xerostomia). Enlargement of parotid glands. Extraglandular features can occur: arthritis, Raynaud phenomenon, interstitial nephritis, interstitial lung disease, peripheral neuropathy.",
    diagnosis: "Subjective symptoms of dryness. Objective evidence of dry eyes (Schirmer test) or dry mouth (salivary flow measurement). Presence of anti-SSA (Ro) and/or anti-SSB (La) antibodies. Lip biopsy showing focal lymphocytic sialadenitis is the gold standard.",
    treatment: "Symptomatic management is key. Artificial tears, ocular lubricants. Pilocarpine or cevimeline to stimulate saliva production. Hydroxychloroquine for musculoskeletal symptoms. Immunosuppressants (e.g., Rituximab) for severe systemic disease.",
    management: "Meticulous dental hygiene to prevent caries. Regular ophthalmologic follow-up. Monitoring for development of lymphoma.",
    prognosis: "Generally an indolent course, but quality of life can be significantly affected. Patients have a 40-fold increased risk of developing B-cell non-Hodgkin lymphoma.",
    notes: "Key features are dry eyes and dry mouth due to autoimmune destruction of exocrine glands; associated with anti-SSA/Ro and anti-SSB/La antibodies.",
    filters: {
      etiology: ["Autoimmune", "Anti-SSA Ro", "Anti-SSB La"],
      clinical: ["Dry Eyes", "Dry Mouth", "Parotid Enlargement"],
      diagnosis: ["Schirmer Test", "Lip Biopsy", "Autoantibodies"],
      treatment: ["Pilocarpine", "Artificial Tears", "Hydroxychloroquine"]
    }
  },
  {
    id: "immune8",
    name: "Systemic Sclerosis (Scleroderma)",
    etiology: ["Autoimmune", "Genetic Susceptibility", "Environmental Factors"],
    pathogenesis: "Characterized by three core processes: 1) Autoimmunity (e.g., anti-Scl-70, anti-centromere antibodies). 2) Widespread vascular damage, leading to chronic ischemia and endothelial dysfunction. 3) Progressive interstitial and perivascular fibrosis in skin and multiple internal organs, driven by excessive collagen deposition by activated fibroblasts.",
    morphology: "Skin: Dermal fibrosis with loss of adnexal structures. GI tract: Atrophy and fibrosis of muscularis, especially in the esophagus. Lungs: Interstitial fibrosis or pulmonary hypertension. Kidneys: Vascular changes leading to scleroderma renal crisis (fibrinoid necrosis of arterioles).",
    clinicalFeatures: "Diffuse form: Widespread skin thickening, early visceral involvement (lungs, heart, kidneys). Limited form (CREST syndrome): Calcinosis, Raynaud phenomenon, Esophageal dysmotility, Sclerodactyly, Telangiectasias. Raynaud phenomenon is a near-universal finding.",
    diagnosis: "Clinical findings of skin thickening and characteristic organ involvement. Specific autoantibodies are helpful: Anti-Scl-70 (topoisomerase I) is associated with diffuse disease and pulmonary fibrosis. Anti-centromere antibody is associated with limited (CREST) disease.",
    treatment: "No cure; treatment is organ-specific. Calcium channel blockers for Raynaud's. Proton pump inhibitors for GERD. ACE inhibitors for renal crisis. Immunosuppressants (Mycophenolate Mofetil, Cyclophosphamide) for interstitial lung disease. Endothelin receptor antagonists for pulmonary hypertension.",
    management: "Multidisciplinary care. Regular screening for pulmonary hypertension and interstitial lung disease. Blood pressure monitoring.",
    prognosis: "Highly variable. Diffuse disease has a worse prognosis due to early and severe internal organ involvement, particularly pulmonary fibrosis and pulmonary arterial hypertension.",
    notes: "The defining pathology is obliterative vasculopathy and excessive fibrosis of skin and internal organs.",
    filters: {
      etiology: ["Autoimmune", "Fibrosis", "Vascular Damage"],
      clinical: ["Sclerodactyly", "Raynaud Phenomenon", "Pulmonary Fibrosis"],
      diagnosis: ["Anti-Scl-70", "Anti-centromere", "Skin Biopsy"],
      treatment: ["ACE Inhibitors", "Mycophenolate", "PPIs"]
    }
  },
  {
    id: "immune9",
    name: "Inflammatory Myopathies",
    etiology: ["Autoimmune", "Paraneoplastic Syndrome", "Genetic Factors"],
    pathogenesis: "A group of disorders featuring immune-mediated muscle injury. Dermatomyositis: Antibody and complement-mediated damage to microvasculature, leading to muscle ischemia; associated with anti-Mi-2, anti-Jo-1, anti-p155/p140 antibodies. Polymyositis: CD8+ T-cell mediated direct injury to myofibers expressing MHC class I antigens.",
    morphology: "Dermatomyositis: Perifascicular atrophy of muscle fibers, perivascular inflammatory infiltrates (CD4+ T cells, B cells). Polymyositis: Endomysial inflammatory infiltrate with CD8+ T cells invading non-necrotic muscle fibers. Both show myofiber necrosis and regeneration.",
    clinicalFeatures: "Symmetric proximal muscle weakness (difficulty climbing stairs, rising from a chair). Dermatomyositis also has characteristic skin findings: Heliotrope rash (purplish discoloration of upper eyelids), Gottron papules (scaly erythematous papules over knuckles). Dysphagia and interstitial lung disease can occur.",
    diagnosis: "Elevated muscle enzymes (CK, aldolase). Electromyography (EMG) shows myopathic changes. Muscle biopsy is definitive. Autoantibodies (e.g., anti-Jo-1, associated with interstitial lung disease) can aid classification.",
    treatment: "High-dose corticosteroids are the initial treatment. Immunosuppressants like methotrexate or azathioprine are used as steroid-sparing agents or for refractory disease. IVIG may be used.",
    management: "Screening for underlying malignancy is crucial, especially in dermatomyositis. Physical therapy to maintain muscle function. Monitoring for lung and heart complications.",
    prognosis: "Variable. Most patients respond to therapy but may have residual weakness. Associated malignancy or interstitial lung disease worsens the prognosis.",
    notes: "Dermatomyositis involves perifascicular atrophy and skin rashes, while Polymyositis is characterized by endomysial inflammation.",
    filters: {
      etiology: ["Autoimmune", "Muscle Injury", "Paraneoplastic"],
      clinical: ["Proximal Weakness", "Gottron Papules", "Heliotrope Rash"],
      diagnosis: ["Elevated CK", "Muscle Biopsy", "Anti-Jo-1"],
      treatment: ["Corticosteroids", "Methotrexate", "IVIG"]
    }
  },
  {
    id: "immune10",
    name: "Mixed Connective Tissue Disease (MCTD)",
    etiology: ["Autoimmune", "Genetic Factors", "Unknown Triggers"],
    pathogenesis: "Considered an overlap syndrome where features of SLE, systemic sclerosis, and polymyositis coexist. The disease is immunologically characterized by high titers of autoantibodies to U1 ribonucleoprotein (U1 RNP). The pathogenic mechanism is believed to involve these antibodies, but the exact process leading to the diverse clinical manifestations is not fully understood.",
    morphology: "Histologic findings are variable and reflect the overlapping conditions. Biopsies may show features of lupus (immune complex deposition), scleroderma (fibrosis, vascular changes), or myositis (inflammatory infiltrates in muscle). There are no pathognomonic morphological features for MCTD itself.",
    clinicalFeatures: "Presents with overlapping features: Raynaud phenomenon, swollen hands or 'puffy fingers', arthritis/arthralgia, myositis, esophageal dysmotility, and mild features of SLE. Pulmonary hypertension is a serious and common complication.",
    diagnosis: "Based on a combination of clinical features from SLE, systemic sclerosis, and polymyositis. The key serologic marker is a high titer of anti-U1 RNP antibody in the absence of other specific autoantibodies like anti-dsDNA or anti-Scl-70.",
    treatment: "Treatment is tailored to the specific clinical manifestations. NSAIDs or hydroxychloroquine for arthritis. Calcium channel blockers for Raynaud's. Corticosteroids and immunosuppressants for myositis or major organ involvement. Vasodilators (e.g., endothelin receptor antagonists) for pulmonary hypertension.",
    management: "Regular screening for major complications, especially pulmonary hypertension via echocardiography, is critical.",
    prognosis: "Generally better than systemic sclerosis with diffuse disease, but the long-term prognosis is largely determined by the severity of organ involvement, particularly pulmonary hypertension.",
    notes: "The defining feature is the clinical overlap of SLE, scleroderma, and polymyositis, combined with high titers of anti-U1 RNP antibodies.",
    filters: {
      etiology: ["Autoimmune", "Overlap Syndrome", "Anti-U1 RNP"],
      clinical: ["Raynaud Phenomenon", "Puffy Fingers", "Pulmonary Hypertension"],
      diagnosis: ["High Titer Anti-U1 RNP", "Clinical Overlap", "Serology"],
      treatment: ["Corticosteroids", "Immunosuppressants", "Symptom-based"]
    }
  },
  {
    id: "immune11",
    name: "IgG4-Related Disease",
    etiology: ["Immune-Mediated", "Fibroinflammatory", "Unknown"],
    pathogenesis: "A fibroinflammatory condition characterized by tissue infiltration with IgG4-positive plasma cells and T-lymphocytes, particularly T-follicular helper cells. The process leads to tumefactive lesions, storiform fibrosis, and obliterative phlebitis. Elevated serum IgG4 levels are common but not required for diagnosis.",
    morphology: "Hallmarks are a dense lymphoplasmacytic infiltrate rich in IgG4+ plasma cells, storiform ('cartwheel') fibrosis, and obliterative phlebitis. Eosinophils are often present. Affected organs become enlarged and fibrotic.",
    clinicalFeatures: "Can affect virtually any organ, often presenting as tumor-like masses. Common manifestations include autoimmune pancreatitis, sclerosing cholangitis, retroperitoneal fibrosis, tubulointerstitial nephritis, and orbital pseudotumor. Often presents subacutely and can be multifocal.",
    diagnosis: "Based on a combination of characteristic clinical, serologic, and histopathologic findings. Biopsy is crucial and must show the characteristic morphology with an increased number of IgG4+ plasma cells and an elevated IgG4/IgG ratio.",
    treatment: "Corticosteroids are the first-line treatment and typically induce a rapid response. Rituximab (anti-CD20) is highly effective for relapsing or refractory disease. Other immunosuppressants like azathioprine may be used as steroid-sparing agents.",
    management: "Long-term follow-up is necessary due to a high relapse rate. Monitoring of serum IgG4 levels can be useful to track disease activity.",
    prognosis: "Generally good response to treatment, but relapses are common. Organ damage and fibrosis can be irreversible if treatment is delayed.",
    notes: "Key histologic features are storiform fibrosis, obliterative phlebitis, and a dense infiltrate of IgG4-positive plasma cells.",
    filters: {
      etiology: ["IgG4 Plasma Cells", "Fibroinflammatory", "Immune Mediated"],
      clinical: ["Autoimmune Pancreatitis", "Tumefactive Lesions", "Retroperitoneal Fibrosis"],
      diagnosis: ["Biopsy", "Elevated Serum IgG4", "Storiform Fibrosis"],
      treatment: ["Corticosteroids", "Rituximab", "Immunosuppression"]
    }
  },
  {
    id: "immune12",
    name: "Hashimoto Thyroiditis",
    etiology: ["Autoimmune", "Genetic Susceptibility (HLA-DR3, HLA-DR5)", "Environmental Factors"],
    pathogenesis: "An organ-specific autoimmune disease resulting in the destruction of the thyroid gland and gradual thyroid failure. It involves T-cell mediated cytotoxicity (CD8+ T cells kill thyroid follicular cells) and antibody-mediated injury. Autoantibodies, including anti-thyroglobulin (anti-Tg) and anti-thyroid peroxidase (anti-TPO), are produced, though their primary role is thought to be as markers of the autoimmune process.",
    morphology: "Gross: Diffusely enlarged, pale, and firm thyroid. Microscopic: Extensive lymphocytic and plasma cell infiltration with formation of germinal centers. Thyroid follicles are atrophic and lined by Hürthle cells (or Askanazy cells)—metaplastic cells with abundant eosinophilic, granular cytoplasm.",
    clinicalFeatures: "Initially may be euthyroid or have transient hyperthyroidism ('hashitoxicosis') due to follicle rupture. Progresses to hypothyroidism, with symptoms of fatigue, weight gain, cold intolerance, and constipation. Presents as a painless goiter.",
    diagnosis: "Clinical features of hypothyroidism. Elevated TSH and low free T4/T3. Presence of anti-TPO and/or anti-Tg antibodies is highly suggestive. Fine-needle aspiration can confirm diagnosis.",
    treatment: "Levothyroxine (T4) replacement therapy for hypothyroidism. Treatment is lifelong.",
    management: "Regular monitoring of TSH levels to ensure appropriate dosing of levothyroxine.",
    prognosis: "Excellent with hormone replacement therapy. There is a small increased risk of developing primary thyroid B-cell lymphoma.",
    notes: "The most common cause of hypothyroidism in iodine-sufficient regions, characterized by anti-TPO antibodies and Hürthle cell metaplasia.",
    filters: {
      etiology: ["Autoimmune", "Anti-TPO", "Anti-Tg"],
      clinical: ["Hypothyroidism", "Painless Goiter", "Fatigue"],
      diagnosis: ["High TSH", "Low T4", "Thyroid Antibodies"],
      treatment: ["Levothyroxine", "Hormone Replacement", "TSH Monitoring"]
    }
},
  {
    id: "immune13",
    name: "Graves Disease",
    etiology: ["Autoimmune", "Genetic Factors (HLA-DR3)", "Stress"],
    pathogenesis: "Caused by autoantibodies against the TSH receptor (Thyroid-Stimulating Immunoglobulin, TSI). These are Type II hypersensitivity reactions where the antibody functions as an agonist, stimulating the TSH receptor continuously. This leads to uncontrolled production and release of thyroid hormone (T3/T4) and thyroid gland hyperplasia.",
    morphology: "Gross: Diffusely and symmetrically enlarged, beefy-red thyroid. Microscopic: Follicular epithelial cells are tall and columnar, forming small papillae that project into the follicular lumen. Colloid is pale with scalloped margins ('colloid scalloping') due to active resorption.",
    clinicalFeatures: "Triad of: 1) Hyperthyroidism (thyrotoxicosis): heat intolerance, weight loss, palpitations, anxiety. 2) Infiltrative ophthalmopathy (exophthalmos) due to retro-orbital tissue inflammation and edema. 3) Infiltrative dermopathy (pretibial myxedema): scaly thickening of skin over the shins.",
    diagnosis: "Clinical features of hyperthyroidism. Suppressed TSH with elevated free T4 and/or T3. Presence of TSH receptor antibodies (TSI). Diffusely increased radioactive iodine uptake on thyroid scan.",
    treatment: "Anti-thyroid drugs (Methimazole, Propylthiouracil - PTU). Radioiodine ablation (I-131). Thyroidectomy. Beta-blockers (e.g., Propranolol) for symptomatic control.",
    management: "Management of ophthalmopathy may require corticosteroids or surgical decompression. Smoking cessation is critical to reduce risk and severity of eye disease.",
    prognosis: "Remission can be achieved with anti-thyroid drugs, but relapse is common. Radioiodine or surgery provides a definitive cure but results in permanent hypothyroidism requiring lifelong levothyroxine.",
    notes: "The key pathology is TSH receptor-stimulating antibodies (TSI) causing hyperthyroidism.",
    filters: {
      etiology: ["Autoimmune", "TSH Receptor Antibody", "HLA-DR3"],
      clinical: ["Hyperthyroidism", "Exophthalmos", "Pretibial Myxedema"],
      diagnosis: ["Low TSH", "High T4 T3", "TSI Antibody"],
      treatment: ["Methimazole", "Radioiodine Ablation", "Thyroidectomy"]
    }
  },
  {
    id: "immune14",
    name: "Type 1 Diabetes Mellitus",
    etiology: ["Autoimmune", "Genetic Predisposition (HLA-DR3, HLA-DR4)", "Environmental Triggers"],
    pathogenesis: "An autoimmune disease resulting from the selective destruction of insulin-producing beta cells in the pancreatic islets. The process is T-cell mediated, involving both CD4+ T cells reacting against beta-cell antigens and CD8+ T cells directly killing beta cells. Autoantibodies against insulin, GAD (glutamic acid decarboxylase), and other islet antigens are present and serve as markers of the autoimmune process.",
    morphology: "Early stage: Insulitis—a lymphocytic infiltrate in and around the islets. Late stage: Marked reduction in the number and size of islets, with beta cell depletion. Islets may appear atrophic and fibrotic.",
    clinicalFeatures: "Typically presents in childhood or adolescence with hyperglycemia and ketoacidosis. Symptoms include polyuria, polydipsia, polyphagia, and weight loss. Without insulin, diabetic ketoacidosis (DKA) develops, with nausea, vomiting, abdominal pain, and altered mental status.",
    diagnosis: "Based on plasma glucose criteria (e.g., fasting glucose ≥126 mg/dL, random glucose ≥200 mg/dL with symptoms). Hemoglobin A1c (HbA1c) ≥6.5%. Presence of autoantibodies (e.g., anti-GAD65) confirms autoimmune etiology.",
    treatment: "Lifelong insulin replacement therapy, administered via multiple daily injections or a continuous subcutaneous insulin pump. Adult and pediatric approaches both focus on intensive glycemic control.",
    management: "Requires frequent blood glucose monitoring, carbohydrate counting, and management of diet and exercise. Education is critical. Long-term management focuses on preventing complications like retinopathy, nephropathy, and neuropathy.",
    prognosis: "With intensive glycemic control, patients can live long lives, but they are at high risk for microvascular and macrovascular complications.",
    notes: "Caused by T-cell mediated autoimmune destruction of pancreatic beta cells, leading to absolute insulin deficiency.",
    filters: {
      etiology: ["Autoimmune", "Beta Cell Destruction", "HLA-DR3 DR4"],
      clinical: ["Hyperglycemia", "Ketoacidosis", "Polyuria Polydipsia"],
      diagnosis: ["High Blood Glucose", "HbA1c", "Islet Autoantibodies"],
      treatment: ["Insulin Therapy", "Glucose Monitoring", "Insulin Pump"]
    }
  },
  {
    id: "immune15",
    name: "Inflammatory Bowel Disease (IBD)",
    etiology: ["Inappropriate Immune Response", "Gut Microbiota", "Genetic Susceptibility"],
    pathogenesis: "A chronic, relapsing inflammatory disorder of the GI tract resulting from an inappropriate and sustained immune response to commensal gut microbes in a genetically susceptible host. Defects in intestinal epithelial barrier function, innate and adaptive immunity contribute. Crohn's disease is driven by a TH1 and TH17 response, while Ulcerative Colitis is primarily a TH2-mediated response.",
    morphology: "Crohn's: Transmural inflammation, skip lesions, linear ulcers, cobblestoning, creeping fat, non-caseating granulomas. Ulcerative Colitis: Inflammation limited to mucosa and submucosa, continuous colonic involvement beginning in the rectum, pseudopolyps, crypt abscesses.",
    clinicalFeatures: "Relapsing episodes of bloody diarrhea (especially UC), abdominal pain, fever, and weight loss. Crohn's: Can affect any part of GI tract ('gum to bum'), strictures, fistulas. UC: Limited to colon, tenesmus. Extra-intestinal manifestations: arthritis, uveitis, erythema nodosum, primary sclerosing cholangitis (UC).",
    diagnosis: "Based on clinical symptoms, endoscopic findings with biopsy, and radiologic studies. Serologic markers (ASCA for Crohn's, p-ANCA for UC) can be supportive.",
    treatment: "5-aminosalicylates (e.g., Mesalamine) for mild UC. Corticosteroids for acute flares. Immunomodulators (Azathioprine, Methotrexate). Biologic therapies targeting TNF-α (Infliximab, Adalimumab), integrins (Vedolizumab), or IL-12/23 (Ustekinumab). Surgery for complications or refractory disease.",
    management: "Nutritional support. Cancer surveillance (colonoscopy) due to increased risk of colorectal cancer, especially in UC.",
    prognosis: "Chronic, lifelong condition with periods of remission and relapse. Complications can be severe, but most patients have a normal life expectancy.",
    notes: "Crohn's disease features transmural, skip-lesion inflammation with granulomas, while Ulcerative Colitis has continuous, superficial inflammation limited to the colon.",
    filters: {
      etiology: ["Immune Dysregulation", "Gut Microbiota", "Genetic"],
      clinical: ["Bloody Diarrhea", "Abdominal Pain", "Fistulas"],
      diagnosis: ["Colonoscopy", "Biopsy", "Transmural Inflammation"],
      treatment: ["5-ASA", "Corticosteroids", "TNF inhibitors"]
    }
  },
  {
    id: "immune16",
    name: "Myasthenia Gravis",
    etiology: ["Autoimmune", "Acetylcholine Receptor Antibody", "Thymic Abnormalities"],
    pathogenesis: "A Type II hypersensitivity reaction where autoantibodies bind to postsynaptic acetylcholine receptors (AChR) at the neuromuscular junction. This binding blocks acetylcholine from binding, and also causes complement-mediated damage and increased receptor degradation. The result is a reduced number of functional AChRs, leading to inefficient neuromuscular transmission and muscle weakness.",
    morphology: "Light microscopy of muscle is often unremarkable or shows nonspecific fiber atrophy. Electron microscopy shows simplification of the postsynaptic membrane with widened synaptic clefts. Thymic hyperplasia (65%) or thymoma (15%) is common.",
    clinicalFeatures: "Fluctuating, fatigable muscle weakness that worsens with activity and improves with rest. Typically affects extraocular muscles first, causing ptosis and diplopia. Can progress to generalized weakness, including bulbar muscles (dysphagia, dysarthria) and respiratory muscles (myasthenic crisis).",
    diagnosis: "Clinical presentation of fatigable weakness. Edrophonium (Tensilon) test shows transient improvement in strength. Detection of AChR antibodies in serum is highly specific. Repetitive nerve stimulation shows a decremental response in muscle action potentials.",
    treatment: "Acetylcholinesterase inhibitors (e.g., Pyridostigmine) for symptomatic relief. Immunosuppression with corticosteroids, azathioprine, or mycophenolate for long-term control. IVIG or plasmapheresis for myasthenic crisis. Thymectomy is recommended for patients with thymoma and often for other patients as well.",
    management: "Avoidance of drugs that can exacerbate weakness (e.g., certain antibiotics, beta-blockers). Monitoring for and management of myasthenic crisis.",
    prognosis: "With treatment, most patients can lead relatively normal lives. Myasthenic crisis is a life-threatening emergency but is manageable with respiratory support.",
    notes: "Caused by autoantibodies against the postsynaptic acetylcholine receptor, leading to fatigable muscle weakness.",
    filters: {
      etiology: ["Autoimmune", "AChR Antibody", "Postsynaptic"],
      clinical: ["Fatigable Weakness", "Ptosis", "Diplopia"],
      diagnosis: ["AChR Antibody Test", "Tensilon Test", "Repetitive Nerve Stimulation"],
      treatment: ["Pyridostigmine", "Corticosteroids", "Thymectomy"]
    }
  },
  {
    id: "immune17",
    name: "Guillain-Barré Syndrome (GBS)",
    etiology: ["Post-Infectious", "Autoimmune", "Molecular Mimicry"],
    pathogenesis: "An acute, immune-mediated demyelinating polyneuropathy. Often triggered by an antecedent infection (e.g., Campylobacter jejuni, CMV, EBV). The mechanism is thought to be molecular mimicry, where antibodies and T cells directed against microbial antigens cross-react with components of peripheral nerve myelin or axons, leading to demyelination and/or axonal damage.",
    morphology: "Inflammation and segmental demyelination of spinal nerve roots and peripheral nerves. The infiltrate consists of lymphocytes and macrophages. In severe cases, secondary axonal damage occurs.",
    clinicalFeatures: "Rapidly ascending symmetric weakness, typically starting in the legs. Paresthesias are common. Deep tendon reflexes are decreased or absent. Autonomic dysfunction (tachycardia, blood pressure instability) can occur. Respiratory muscle weakness may necessitate mechanical ventilation.",
    diagnosis: "Clinical presentation is key. Cerebrospinal fluid (CSF) analysis shows 'albuminocytologic dissociation': high protein with a normal cell count. Electromyography (EMG) and nerve conduction studies show evidence of demyelination (e.g., slowed conduction velocity).",
    treatment: "Supportive care is critical, including monitoring of respiratory function. Mainstay treatments are high-dose intravenous immunoglobulin (IVIG) or plasmapheresis to remove pathogenic antibodies. Corticosteroids are not effective.",
    management: "Intensive care for patients with respiratory failure or severe autonomic instability. Physical therapy during recovery phase.",
    prognosis: "Most patients recover, but it can take months to years. About 20% have residual disability. Mortality is 2-5%, usually from respiratory failure or autonomic complications.",
    notes: "Characterized by rapidly ascending paralysis and albuminocytologic dissociation in the CSF, often following an infection.",
    filters: {
      etiology: ["Post-Infectious", "Molecular Mimicry", "Demyelination"],
      clinical: ["Ascending Weakness", "Areflexia", "Autonomic Dysfunction"],
      diagnosis: ["Albuminocytologic Dissociation", "Nerve Conduction Study", "High CSF Protein"],
      treatment: ["IVIG", "Plasmapheresis", "Supportive Care"]
    }
  },
  {
    id: "immune18",
    name: "Autoimmune Hemolytic Anemia (AIHA)",
    etiology: ["Autoimmune", "Idiopathic", "Drug-Induced"],
    pathogenesis: "A Type II hypersensitivity reaction where autoantibodies bind to antigens on the surface of red blood cells, leading to their premature destruction (hemolysis). Warm AIHA: IgG antibodies are active at 37°C, leading to opsonization and phagocytosis by splenic macrophages (extravascular hemolysis). Cold AIHA: IgM antibodies bind RBCs at cold temperatures, activating complement and causing intravascular or extravascular hemolysis.",
    morphology: "Peripheral smear shows spherocytes (in warm AIHA) due to partial phagocytosis of the RBC membrane. Polychromasia indicates reticulocytosis. Erythroid hyperplasia in the bone marrow. Splenomegaly is common in warm AIHA.",
    clinicalFeatures: "Symptoms of anemia: fatigue, dyspnea, pallor. Jaundice and splenomegaly from hemolysis. Cold agglutinin disease may feature acrocyanosis (painful, blue fingers/toes) in cold weather.",
    diagnosis: "Signs of hemolysis: low hemoglobin, high LDH, high indirect bilirubin, low haptoglobin. The Direct Antiglobulin Test (DAT) or Direct Coombs test is the key diagnostic test; it detects antibodies attached to the patient's RBCs.",
    treatment: "Warm AIHA: Corticosteroids are first-line. Splenectomy or Rituximab for refractory cases. Cold AIHA: Avoidance of cold is primary. Rituximab may be effective. Corticosteroids are generally not helpful. Blood transfusions may be necessary but can be complicated by autoantibodies.",
    management: "Folic acid supplementation to support erythropoiesis. Monitoring for treatment response and side effects.",
    prognosis: "Variable. Warm AIHA often responds well to treatment but can be chronic. Cold AIHA is often chronic and indolent.",
    notes: "The hallmark is a positive Direct Coombs Test (DAT), which confirms that antibodies are bound to the patient's red blood cells.",
    filters: {
      etiology: ["Autoantibody", "RBC Destruction", "IgG or IgM"],
      clinical: ["Anemia", "Jaundice", "Splenomegaly"],
      diagnosis: ["Direct Coombs Test", "Spherocytes", "High LDH"],
      treatment: ["Corticosteroids", "Rituximab", "Splenectomy"]
    }
  },
  {
    id: "immune19",
    name: "X-Linked Agammaglobulinemia (Bruton's)",
    etiology: ["Primary Immunodeficiency", "Genetic Mutation (BTK gene)", "X-Linked Recessive"],
    pathogenesis: "A mutation in the Bruton Tyrosine Kinase (BTK) gene, which is essential for the maturation of pre-B cells into mature B cells in the bone marrow. This arrest in B-cell development leads to a profound deficiency of all immunoglobulin isotypes (IgG, IgA, IgM, etc.) and an absence of mature B cells and plasma cells.",
    morphology: "Absence or marked reduction of B cells in peripheral blood. Germinal centers in lymph nodes, Peyer's patches, appendix, and tonsils are underdeveloped or absent. Plasma cells are absent from tissues.",
    clinicalFeatures: "Presents in male infants around 6 months of age (as maternal IgG wanes). Recurrent sinopulmonary infections with encapsulated bacteria (e.g., S. pneumoniae, H. influenzae). Also susceptible to enteroviral infections (e.g., polio, coxsackievirus) leading to meningoencephalitis.",
    diagnosis: "Quantitative serum immunoglobulin levels show markedly decreased or absent IgG, IgA, and IgM. Flow cytometry confirms the absence of circulating B cells (CD19+, CD20+). Normal T-cell numbers and function.",
    treatment: "Lifelong intravenous (IVIG) or subcutaneous (SCIG) immunoglobulin replacement therapy.",
    management: "Prompt treatment of infections with antibiotics. Live viral vaccines (e.g., MMR, oral polio) are contraindicated.",
    prognosis: "Good with consistent immunoglobulin replacement therapy, allowing for a near-normal lifespan. Chronic lung disease (bronchiectasis) can be a long-term complication.",
    notes: "Key defect is a failure of B-cell maturation due to BTK gene mutation, leading to an absence of antibodies.",
    filters: {
      etiology: ["BTK Mutation", "X-Linked", "B-Cell Defect"],
      clinical: ["Recurrent Sinopulmonary Infections", "Enteroviral Infections", "Male Infant"],
      diagnosis: ["Absent B-Cells", "Low Immunoglobulins", "Flow Cytometry"],
      treatment: ["IVIG Replacement", "SCIG Replacement", "Antibiotics"]
    }
  },
  {
    id: "immune20",
    name: "Common Variable Immunodeficiency (CVID)",
    etiology: ["Primary Immunodeficiency", "Heterogeneous Genetic Defects", "Idiopathic"],
    pathogenesis: "A heterogeneous group of disorders characterized by impaired B-cell differentiation into plasma cells, leading to low levels of most or all immunoglobulin isotypes. Unlike XLA, B cells are present in normal numbers, but they fail to produce antibodies effectively. The underlying genetic cause is identified in only a minority of patients.",
    morphology: "B-cell areas in lymphoid tissues (germinal centers) are often hyperplastic, reflecting the block in terminal differentiation. However, plasma cells are markedly reduced or absent.",
    clinicalFeatures: "Presents in childhood, adolescence, or adulthood with a wide range of manifestations. Most common is recurrent sinopulmonary infections with encapsulated bacteria. High incidence of autoimmune diseases (e.g., ITP, AIHA), granulomatous disease (resembling sarcoidosis), and increased risk of lymphoma and gastric cancer.",
    diagnosis: "Markedly reduced serum IgG, IgA, and/or IgM levels. Poor or absent antibody response to vaccines (e.g., tetanus, pneumococcus). Normal numbers of circulating B cells. Diagnosis of exclusion after ruling out other causes of hypogammaglobulinemia.",
    treatment: "Lifelong immunoglobulin replacement therapy (IVIG or SCIG).",
    management: "Aggressive treatment of infections. Screening for associated autoimmune conditions and malignancies. Management of granulomatous complications.",
    prognosis: "Variable, depending on the severity of complications like chronic lung disease, autoimmunity, and malignancy. With IG replacement, infections are well-controlled.",
    notes: "The most common symptomatic primary immunodeficiency, characterized by low immunoglobulins despite normal B-cell numbers.",
    filters: {
      etiology: ["B-Cell Dysfunction", "Hypogammaglobulinemia", "Genetic"],
      clinical: ["Recurrent Infections", "Autoimmunity", "Granulomas"],
      diagnosis: ["Low IgG IgA IgM", "Poor Vaccine Response", "Normal B-Cell Count"],
      treatment: ["IVIG Replacement", "SCIG Replacement", "Infection Management"]
    }
  },
  {
    id: "immune21",
    name: "Hyper-IgM Syndrome",
    etiology: ["Primary Immunodeficiency", "Genetic Defect", "Class Switch Recombination Defect"],
    pathogenesis: "A group of disorders characterized by defective B-cell class switch recombination (CSR), leading to normal or elevated IgM levels but severely decreased levels of IgG, IgA, and IgE. The most common form (X-linked) is due to a mutation in the CD40L gene on helper T cells. Without CD40L-CD40 interaction, B cells cannot receive the signal to switch immunoglobulin class.",
    morphology: "Lymph nodes lack germinal centers because T-cell/B-cell collaboration and germinal center formation are dependent on CD40/CD40L interaction.",
    clinicalFeatures: "Presents in infancy or early childhood with recurrent pyogenic sinopulmonary infections (due to lack of opsonizing IgG). Increased susceptibility to opportunistic infections like Pneumocystis jirovecii pneumonia (PJP) due to defective T-cell function (as CD40L is also important for T-cell activation of macrophages).",
    diagnosis: "Serum immunoglobulins show normal or high IgM with very low IgG and IgA. Normal numbers of B and T cells. Flow cytometry can confirm the absence of CD40L expression on activated T cells in the X-linked form.",
    treatment: "Immunoglobulin replacement therapy (IVIG/SCIG). Prophylactic antibiotics, especially trimethoprim-sulfamethoxazole for PJP prophylaxis. Hematopoietic stem cell transplantation (HSCT) is the only curative therapy.",
    management: "Monitoring for liver disease (sclerosing cholangitis) and malignancies, which are increased in this syndrome.",
    prognosis: "Fair with IG replacement and prophylaxis, but long-term survival is challenged by opportunistic infections, liver disease, and cancer. HSCT offers the best long-term outcome.",
    notes: "The classic form is due to a defect in CD40L on T-cells, preventing B-cells from class switching away from IgM.",
    filters: {
      etiology: ["CD40L Defect", "Class Switch Defect", "X-Linked"],
      clinical: ["High IgM", "Low IgG IgA", "Pneumocystis Pneumonia"],
      diagnosis: ["Serum Immunoglobulins", "No CD40L Expression", "No Germinal Centers"],
      treatment: ["IVIG Replacement", "PJP Prophylaxis", "HSCT"]
    }
  },
  {
    id: "immune22",
    name: "DiGeorge Syndrome",
    etiology: ["Congenital Malformation", "22q11.2 Deletion", "Developmental Field Defect"],
    pathogenesis: "Caused by a microdeletion on chromosome 22q11.2, leading to defective development of the 3rd and 4th pharyngeal pouches. This results in thymic hypoplasia or aplasia (leading to T-cell immunodeficiency), parathyroid hypoplasia or aplasia (leading to hypocalcemia), and congenital heart defects.",
    morphology: "Variable thymic hypoplasia to complete aplasia. Parathyroid glands may be absent or hypoplastic. Conotruncal cardiac malformations (e.g., Tetralogy of Fallot, truncus arteriosus, interrupted aortic arch) are common. Facial dysmorphisms (e.g., low-set ears, hypertelorism).",
    clinicalFeatures: "CATCH-22 mnemonic: Cardiac defects, Abnormal facies, Thymic hypoplasia, Cleft palate, Hypocalcemia/Hypoparathyroidism. The immunodeficiency is variable, ranging from mild to severe (complete DiGeorge), depending on the degree of thymic aplasia. Hypocalcemia can cause tetany or seizures in the neonatal period.",
    diagnosis: "Clinical presentation. Detection of the 22q11.2 deletion by fluorescence in situ hybridization (FISH) or chromosomal microarray. Low T-cell counts (especially CD3+). Chest X-ray may show an absent thymic shadow.",
    treatment: "Management is multidisciplinary. Calcium and Vitamin D for hypocalcemia. Surgical correction of cardiac defects. For severe immunodeficiency (complete DiGeorge), thymic transplantation or hematopoietic stem cell transplantation is required. Prophylaxis for PJP.",
    management: "Speech therapy for palatal defects. Management of developmental delay and psychiatric issues which are common in adulthood.",
    prognosis: "Highly variable. Depends on the severity of the cardiac defects and the degree of immunodeficiency. Patients with complete DiGeorge have a poor prognosis without immune reconstitution.",
    notes: "Caused by a 22q11.2 deletion leading to failure of 3rd/4th pharyngeal pouch development, resulting in T-cell deficiency and hypocalcemia.",
    filters: {
      etiology: ["22q11.2 Deletion", "Pharyngeal Pouch Defect", "Congenital"],
      clinical: ["Hypocalcemia", "Cardiac Defects", "T-Cell Deficiency"],
      diagnosis: ["FISH", "Low T-Cells", "Absent Thymic Shadow"],
      treatment: ["Thymus Transplant", "Calcium Supplement", "Cardiac Surgery"]
    }
  },
  {
    id: "immune23",
    name: "Severe Combined Immunodeficiency (SCID)",
    etiology: ["Primary Immunodeficiency", "Multiple Genetic Defects", "T-Cell Abnormality"],
    pathogenesis: "A group of severe genetic disorders characterized by a profound defect in both T-lymphocyte and B-lymphocyte function ('combined'). The most common form is X-linked SCID, caused by a mutation in the common gamma chain (γc) of cytokine receptors (for IL-2, IL-4, IL-7, etc.), which is critical for lymphocyte development. Another common cause is adenosine deaminase (ADA) deficiency, which leads to accumulation of toxic metabolites that kill lymphocytes.",
    morphology: "Marked thymic hypoplasia with depletion of thymocytes. Lymph nodes and other lymphoid tissues are severely depleted of lymphocytes. Absence of germinal centers.",
    clinicalFeatures: "Presents in early infancy ('bubble boy' disease) with failure to thrive, chronic diarrhea, and severe, recurrent infections by a wide range of pathogens, including opportunistic ones (e.g., Candida, PJP). Live attenuated vaccines (e.g., rotavirus, BCG) can cause fatal infections.",
    diagnosis: "Marked lymphopenia, especially of T-cells (low CD3+ count). Newborn screening using T-cell receptor excision circles (TRECs) is now common. T-cells show little to no proliferative response to mitogens in vitro. Immunoglobulin levels are low.",
    treatment: "This is a pediatric emergency. Hematopoietic stem cell transplantation (HSCT) is the definitive treatment. Gene therapy is an option for some types (e.g., ADA-SCID). Enzyme replacement therapy for ADA-SCID. Prophylaxis against PJP is essential.",
    management: "Patient must be kept in protective isolation until immune reconstitution. All blood products must be irradiated to prevent transfusion-associated GVHD. No live vaccines.",
    prognosis: "Fatal in the first 1-2 years of life without treatment. With early diagnosis (via newborn screening) and HSCT, survival rates are >90%.",
    notes: "A pediatric emergency defined by a near-total lack of T-cell function, leading to severe susceptibility to all types of infections.",
    filters: {
      etiology: ["Common Gamma Chain", "ADA Deficiency", "Genetic"],
      clinical: ["Failure to Thrive", "Severe Recurrent Infections", "Opportunistic Infections"],
      diagnosis: ["Lymphopenia", "Absent T-Cells", "TREC Screening"],
      treatment: ["HSCT", "Gene Therapy", "Protective Isolation"]
    }
  },
  {
    id: "immune24",
    name: "Wiskott-Aldrich Syndrome (WAS)",
    etiology: ["Primary Immunodeficiency", "X-Linked Recessive", "WASP Gene Mutation"],
    pathogenesis: "Caused by a mutation in the WASP gene, which codes for a protein crucial for actin cytoskeleton rearrangement in hematopoietic cells. This defect impairs lymphocyte function (both T and B cells) and leads to thrombocytopenia with small, dysfunctional platelets.",
    morphology: "Bone marrow shows normal or increased megakaryocytes, but platelet production is defective. Progressive depletion of T-lymphocytes in peripheral blood and T-cell zones of lymph nodes over time.",
    clinicalFeatures: "Classic triad: Thrombocytopenia (with small platelets), Eczema, and Recurrent infections (pyogenic and opportunistic). Patients present with petechiae, bleeding, and bloody diarrhea in infancy. Increased risk of autoimmune disorders and B-cell lymphomas.",
    diagnosis: "Clinical triad. Laboratory findings show low platelet count with small platelet volume (low MPV). Reduced T-cell function. Definitive diagnosis is by genetic testing for a WASP mutation.",
    treatment: "Hematopoietic stem cell transplantation (HSCT) is the only curative treatment. Supportive care includes IVIG, prophylactic antibiotics, and platelet transfusions for bleeding. Splenectomy may improve platelet counts but increases sepsis risk.",
    management: "Aggressive management of eczema. Surveillance for malignancy.",
    prognosis: "Without HSCT, median survival is poor due to bleeding, infection, or malignancy. With successful HSCT, the long-term outlook is good.",
    notes: "The key triad is Eczema, Recurrent infections, and Thrombocytopenia with characteristically small platelets.",
    filters: {
      etiology: ["WASP Mutation", "X-Linked", "Actin Cytoskeleton"],
      clinical: ["Eczema", "Thrombocytopenia", "Recurrent Infections"],
      diagnosis: ["Small Platelets", "Low MPV", "WASP Gene Test"],
      treatment: ["HSCT", "IVIG", "Splenectomy"]
    }
  },
  {
    id: "immune25",
    name: "Leukocyte Adhesion Deficiency (LAD)",
    etiology: ["Primary Immunodeficiency", "Genetic Defect", "Adhesion Molecule Defect"],
    pathogenesis: "A group of autosomal recessive disorders where phagocytes (neutrophils) cannot migrate to sites of infection. LAD-1, the most common type, is caused by mutations in the gene encoding the β2-integrin subunit (CD18). Without functional integrins, neutrophils cannot adhere firmly to the endothelium and extravasate into tissues.",
    morphology: "Infected tissues show a striking absence of neutrophils, despite a marked neutrophilia in the peripheral blood. Pus formation is absent.",
    clinicalFeatures: "Delayed separation of the umbilical cord stump (>30 days) is a classic sign. Recurrent bacterial and fungal soft tissue infections (skin, gums, respiratory tract) without pus formation. Impaired wound healing. Severe periodontitis.",
    diagnosis: "Clinical presentation. Marked peripheral leukocytosis (neutrophilia), even between infections. Flow cytometry is diagnostic, showing absent or reduced expression of CD18 on the surface of neutrophils.",
    treatment: "Aggressive antibiotic therapy for infections. Hematopoietic stem cell transplantation (HSCT) is the only curative therapy and is indicated for severe disease.",
    management: "Meticulous dental and skin care to prevent infections.",
    prognosis: "Severe LAD-1 is fatal in early childhood without HSCT. Milder forms have a better prognosis but still suffer from significant infectious morbidity.",
    notes: "Characterized by recurrent bacterial infections without pus, delayed cord separation, and high peripheral neutrophil counts due to a failure of leukocyte extravasation.",
    filters: {
      etiology: ["Integrin Defect", "CD18 Mutation", "Autosomal Recessive"],
      clinical: ["Delayed Cord Separation", "No Pus Formation", "Recurrent Infections"],
      diagnosis: ["Leukocytosis", "Absent CD18", "Flow Cytometry"],
      treatment: ["HSCT", "Antibiotics", "Supportive Care"]
    }
  },
  {
    id: "immune26",
    name: "Chronic Granulomatous Disease (CGD)",
    etiology: ["Primary Immunodeficiency", "Genetic Defect", "Phagocyte Dysfunction"],
    pathogenesis: "A genetic disorder of phagocyte function caused by mutations in genes encoding subunits of the phagocyte NADPH oxidase complex. This enzyme is responsible for generating the respiratory burst, which produces superoxide and other reactive oxygen species used to kill ingested pathogens. The defect leads to an inability of neutrophils and macrophages to kill certain bacteria and fungi.",
    morphology: "Widespread granulomas composed of activated macrophages that wall off infections that cannot be cleared. These granulomas can be found in any organ and can cause obstructive symptoms (e.g., in the GI or GU tract).",
    clinicalFeatures: "Recurrent, life-threatening infections with catalase-positive organisms (e.g., Staphylococcus aureus, Aspergillus, Serratia marcescens, Nocardia). Infections commonly involve lungs (pneumonia), skin (abscesses), lymph nodes (lymphadenitis), and liver (abscesses).",
    diagnosis: "Neutrophil function tests are diagnostic. The dihydrorhodamine (DHR) 123 test by flow cytometry is the current standard, showing absent or reduced oxidative burst. The older nitroblue tetrazolium (NBT) test is also used (fails to turn blue).",
    treatment: "Lifelong antibacterial and antifungal prophylaxis (e.g., trimethoprim-sulfamethoxazole and itraconazole). Interferon-gamma (IFN-γ) therapy can boost antimicrobial activity. Hematopoietic stem cell transplantation (HSCT) is curative.",
    management: "Prompt diagnosis and aggressive treatment of active infections. Avoidance of environmental exposures to fungi (e.g., mulch, hay).",
    prognosis: "Prognosis has improved significantly with prophylaxis and better infection management. HSCT offers a cure but has associated risks.",
    notes: "Defect in NADPH oxidase leads to impaired respiratory burst and susceptibility to catalase-positive organisms.",
    filters: {
      etiology: ["NADPH Oxidase Defect", "Phagocyte Dysfunction", "X-Linked"],
      clinical: ["Catalase-Positive Infections", "Granulomas", "Recurrent Abscesses"],
      diagnosis: ["DHR Test", "NBT Test", "Neutrophil Function Assay"],
      treatment: ["Prophylactic Antibiotics", "IFN-gamma", "HSCT"]
    }
  },
  {
    id: "immune27",
    name: "Complement System Deficiencies",
    etiology: ["Primary Immunodeficiency", "Genetic Defect", "Autosomal Recessive"],
    pathogenesis: "Inherited deficiencies of individual complement components (C1-C9) or regulatory proteins. C1, C2, C4 deficiencies impair the classical pathway, leading to immune complex disease (like SLE) and infections with encapsulated bacteria. C3 deficiency impairs all pathways, leading to severe pyogenic infections. C5-C9 deficiencies (MAC complex) lead to a specific susceptibility to recurrent Neisseria infections.",
    morphology: "No specific morphologic findings, other than those related to the resulting infections or autoimmune disease.",
    clinicalFeatures: "C1, C2, C4 deficiency: Increased risk of SLE-like autoimmune disease and sinopulmonary infections. C3 deficiency: Recurrent, severe infections with pyogenic bacteria. C5-C9 deficiency: Recurrent disseminated infections with Neisseria meningitidis or Neisseria gonorrhoeae.",
    diagnosis: "Screening is done with a total hemolytic complement (CH50) assay, which will be low or absent. Specific complement component levels can then be measured.",
    treatment: "Aggressive antibiotic treatment for infections. Immunoglobulin replacement may be helpful in some cases. Vaccinations against encapsulated bacteria (Pneumococcus, Meningococcus, H. influenzae) are crucial.",
    management: "Prophylactic antibiotics may be considered for patients with recurrent severe infections. High index of suspicion for Neisseria infection in patients with MAC deficiency.",
    prognosis: "Variable depending on the specific component deficient. Good with appropriate vaccinations and prompt treatment of infections.",
    notes: "Deficiencies in C5-C9 lead to a unique susceptibility to recurrent Neisseria infections.",
    filters: {
      etiology: ["Genetic", "Complement Defect", "Immune Complex"],
      clinical: ["Recurrent Neisseria Infections", "SLE-like Disease", "Pyogenic Infections"],
      diagnosis: ["Low CH50", "Component Levels", "Functional Assays"],
      treatment: ["Vaccinations", "Antibiotics", "Prophylaxis"]
    }
  },
  {
    id: "immune28",
    name: "HIV/AIDS",
    etiology: ["Secondary Immunodeficiency", "Infection (HIV-1)", "Retrovirus"],
    pathogenesis: "Human Immunodeficiency Virus (HIV) is a retrovirus that infects cells of the immune system, primarily CD4+ T-helper lymphocytes, but also macrophages and dendritic cells. The virus uses reverse transcriptase to create DNA from its RNA genome, which is then integrated into the host cell's DNA. This leads to a progressive depletion of CD4+ T cells, crippling the adaptive immune response and leading to severe immunosuppression (AIDS).",
    morphology: "Early: Lymph node hyperplasia. Late (AIDS): Lymphoid depletion in lymph nodes. Widespread opportunistic infections and neoplasms (e.g., Kaposi sarcoma, CNS lymphoma) with characteristic pathology.",
    clinicalFeatures: "Acute phase: Mononucleosis-like syndrome. Clinical latency: Asymptomatic period, but viral replication and CD4+ cell decline continue. AIDS (CD4+ count < 200 cells/mm³ or presence of an AIDS-defining illness): Severe opportunistic infections (PJP, toxoplasmosis, CMV), malignancies (Kaposi sarcoma, lymphoma), wasting syndrome, and dementia.",
    diagnosis: "Detection of HIV p24 antigen and/or HIV-1/HIV-2 antibodies using a 4th generation immunoassay. Confirmed with a differentiation assay. Viral load (HIV RNA) and CD4+ T-cell count are used to monitor disease progression and treatment response.",
    treatment: "Combination antiretroviral therapy (cART or ART). Standard regimens involve multiple drugs from different classes (e.g., NRTIs, INSTIs, NNRTIs, PIs) to suppress viral replication to undetectable levels. Prophylaxis for opportunistic infections is given based on CD4 count.",
    management: "Lifelong adherence to ART. Regular monitoring of viral load and CD4 count. Management of comorbidities and ART side effects.",
    prognosis: "Untreated, HIV progresses to AIDS and death in ~10 years. With effective ART, viral replication is suppressed, immune function can be restored, and patients can have a near-normal life expectancy.",
    notes: "Caused by HIV infection leading to a profound depletion of CD4+ T-cells, resulting in Acquired Immunodeficiency Syndrome (AIDS).",
    filters: {
      etiology: ["HIV Infection", "Retrovirus", "Acquired"],
      clinical: ["Opportunistic Infections", "Kaposi Sarcoma", "Low CD4 Count"],
      diagnosis: ["HIV Antibody Antigen Test", "Viral Load", "CD4 Count"],
      treatment: ["Antiretroviral Therapy", "cART", "Prophylaxis"]
    }
  },
  // IV. Amyloidosis
  {
    id: "immune29",
    name: "AL (Primary) Amyloidosis",
    etiology: ["Plasma Cell Dyscrasia", "Monoclonal Light Chain", "Protein Misfolding"],
    pathogenesis: "Caused by a clonal population of plasma cells in the bone marrow (as in multiple myeloma or a monoclonal gammopathy) that produces a monoclonal immunoglobulin light chain (usually lambda). This light chain is unstable, misfolds, and aggregates into insoluble beta-pleated sheets (amyloid fibrils) that deposit in various tissues, causing organ dysfunction.",
    morphology: "Gross: Organs are often enlarged, firm, and waxy. Microscopic: Amorphous, eosinophilic, extracellular material on H&E stain. Pathognomonic apple-green birefringence when stained with Congo red and viewed under polarized light. Deposits can be found in any organ, but heart, kidneys, liver, and nerves are common.",
    clinicalFeatures: "Highly variable depending on organ involvement. Renal: Nephrotic syndrome, renal failure. Cardiac: Restrictive cardiomyopathy, heart failure, arrhythmias. Neurologic: Peripheral or autonomic neuropathy. GI: Macroglossia (enlarged tongue), malabsorption.",
    diagnosis: "Biopsy of an affected organ or a surrogate site (e.g., abdominal fat pad, bone marrow) showing amyloid deposits with apple-green birefringence on Congo red stain. Mass spectrometry or immunohistochemistry is then used to confirm the protein type is AL (light chain). Serum/urine protein electrophoresis and free light chain assays identify the underlying plasma cell clone.",
    treatment: "Aimed at the underlying plasma cell clone to stop production of the amyloidogenic light chains. Chemotherapy and/or autologous stem cell transplant, similar to treatments for multiple myeloma. Daratumumab-based regimens are now common. Supportive care for organ dysfunction.",
    management: "Multidisciplinary care to manage organ failure (e.g., diuretics for heart failure, dialysis for renal failure).",
    prognosis: "Poor without treatment, with median survival of ~12 months. Prognosis is heavily dependent on the degree of cardiac involvement. Modern therapies have improved survival.",
    notes: "Caused by deposition of monoclonal immunoglobulin light chains from a plasma cell disorder. Congo red stain shows apple-green birefringence.",
    filters: {
      etiology: ["Light Chain", "Plasma Cell Dyscrasia", "Misfolding"],
      clinical: ["Restrictive Cardiomyopathy", "Nephrotic Syndrome", "Macroglossia"],
      diagnosis: ["Congo Red Stain", "Apple-Green Birefringence", "Fat Pad Biopsy"],
      treatment: ["Chemotherapy", "Stem Cell Transplant", "Daratumumab"]
    }
  },
  {
    id: "immune30",
    name: "AA (Secondary) Amyloidosis",
    etiology: ["Chronic Inflammation", "Chronic Infection", "Protein Misfolding"],
    pathogenesis: "A complication of chronic inflammatory conditions (e.g., rheumatoid arthritis, IBD, familial Mediterranean fever) or chronic infections (e.g., tuberculosis, osteomyelitis). The sustained inflammation leads to high levels of serum amyloid A (SAA), an acute-phase reactant protein produced by the liver. SAA is proteolytically cleaved, and a fragment (the 'A' protein) misfolds and deposits as amyloid fibrils.",
    morphology: "Similar to AL amyloidosis with amorphous extracellular deposits showing apple-green birefringence with Congo red stain. However, the distribution often favors the kidneys, liver, and spleen.",
    clinicalFeatures: "Often presents with renal manifestations, particularly proteinuria or nephrotic syndrome, leading to renal failure. Hepatomegaly, splenomegaly, and cardiac involvement can also occur but are less common than in AL amyloidosis.",
    diagnosis: "Biopsy of an affected organ (e.g., kidney) or surrogate site (fat pad) showing Congo red positive deposits. Typing of the amyloid by mass spectrometry or immunohistochemistry is essential to confirm the protein is AA.",
    treatment: "The primary goal is to treat the underlying chronic inflammatory or infectious disease to reduce the production of SAA. Biologic agents (e.g., TNF inhibitors for RA) have been effective. Colchicine is used for familial Mediterranean fever.",
    management: "Supportive care for organ dysfunction, particularly management of chronic kidney disease.",
    prognosis: "Prognosis depends on the ability to control the underlying inflammatory condition and the extent of organ damage at diagnosis. Renal failure is the major cause of mortality.",
    notes: "Caused by deposition of serum amyloid A (SAA) protein as a complication of chronic inflammatory states.",
    filters: {
      etiology: ["Chronic Inflammation", "Serum Amyloid A", "Secondary"],
      clinical: ["Nephrotic Syndrome", "Proteinuria", "Renal Failure"],
      diagnosis: ["Congo Red Stain", "AA Protein Typing", "Biopsy"],
      treatment: ["Treat Underlying Disease", "Anti-inflammatory", "Colchicine"]
    }
  },
  {
    id: "immune31",
    name: "Dialysis-Associated Amyloidosis (Aβ2M)",
    etiology: ["Chronic Renal Failure", "Long-Term Dialysis", "β2-Microglobulin"],
    pathogenesis: "β2-microglobulin (β2M) is a normal protein component of the MHC class I molecule that is cleared by the kidneys. In patients with end-stage renal disease, particularly those on long-term dialysis, β2M cannot be filtered and its concentration in the blood rises dramatically. The sustained high levels lead to its aggregation and deposition as amyloid fibrils, primarily in osteoarticular structures.",
    morphology: "Amyloid deposits are found predominantly in synovium, joint capsules, tendons, and bone, leading to destructive arthropathy. Deposits can also occur systemically but are less clinically significant. Deposits show classic Congo red staining properties.",
    clinicalFeatures: "Presents with musculoskeletal syndromes. Carpal tunnel syndrome is a very common and early manifestation. Scapulohumeral periarthritis (shoulder pain), destructive spondyloarthropathy (neck/back pain), and bone cysts are also characteristic.",
    diagnosis: "Clinical presentation in a patient on long-term dialysis. Radiologic imaging shows characteristic bone cysts and erosive arthropathy. Biopsy of synovium or bone confirms Aβ2M amyloid deposition.",
    treatment: "Management is largely symptomatic with analgesics and anti-inflammatory drugs. Changing to high-flux dialysis membranes that clear β2M more effectively can help. Kidney transplantation is the most effective treatment as it restores β2M clearance and can lead to regression of symptoms.",
    management: "Surgical interventions like carpal tunnel release or joint replacement may be necessary.",
    prognosis: "The condition is progressive as long as the patient remains on dialysis. Morbidity is significant due to pain and loss of mobility. Kidney transplantation significantly improves the prognosis.",
    notes: "Caused by deposition of β2-microglobulin in patients on long-term dialysis, characteristically causing carpal tunnel syndrome and destructive arthropathy.",
    filters: {
      etiology: ["β2-Microglobulin", "Long-Term Dialysis", "Renal Failure"],
      clinical: ["Carpal Tunnel Syndrome", "Arthropathy", "Shoulder Pain"],
      diagnosis: ["Biopsy", "Radiology", "History of Dialysis"],
      treatment: ["Kidney Transplant", "High-Flux Dialysis", "Symptomatic"]
    }
  },
  {
    id: "immune32",
    name: "Hereditary Amyloidosis (e.g., ATTR)",
    etiology: ["Genetic Mutation", "Protein Misfolding", "Autosomal Dominant"],
    pathogenesis: "Caused by inherited mutations in genes for various proteins, making them prone to misfolding and amyloid deposition. The most common type is transthyretin amyloidosis (ATTR), where a mutation in the TTR gene leads to production of unstable transthyretin protein. This mutant TTR dissociates, misfolds, and deposits as amyloid, primarily in peripheral nerves and the heart. Wild-type TTR can also form amyloid in the elderly (senile systemic amyloidosis).",
    morphology: "Amyloid deposits in peripheral nerves lead to axonal degeneration and loss. In the heart, deposits in the myocardium lead to a restrictive cardiomyopathy. Deposits show classic Congo red staining.",
    clinicalFeatures: "Hereditary ATTR (ATTRm): Presents with progressive peripheral sensorimotor neuropathy and/or autonomic neuropathy. Cardiomyopathy is also common. Wild-type ATTR (ATTRwt): Primarily presents in older men (>70) with restrictive cardiomyopathy.",
    diagnosis: "Biopsy of tissue (e.g., heart, nerve, fat pad) showing amyloid. Genetic testing to identify the TTR mutation is required for hereditary ATTR. Technetium pyrophosphate (PYP) scintigraphy is a non-invasive imaging technique that is highly sensitive and specific for cardiac TTR amyloid.",
    treatment: "For ATTR: TTR stabilizers (Tafamidis, Diflunisal) prevent dissociation. RNA interference agents (Patisiran) or antisense oligonucleotides (Inotersen) reduce the production of TTR protein by the liver. Supportive care for neuropathy and heart failure. Heart and/or liver transplantation may be considered.",
    management: "Multidisciplinary care for cardiac and neurologic complications. Genetic counseling for family members.",
    prognosis: "Progressive and fatal without treatment. Newer TTR-modifying therapies have dramatically improved the prognosis by slowing or halting disease progression.",
    notes: "Most commonly caused by mutations in the transthyretin (TTR) gene, leading to peripheral neuropathy and/or restrictive cardiomyopathy.",
    filters: {
      etiology: ["Transthyretin", "TTR Mutation", "Hereditary"],
      clinical: ["Peripheral Neuropathy", "Restrictive Cardiomyopathy", "Autonomic Dysfunction"],
      diagnosis: ["Genetic Testing", "PYP Scan", "Biopsy"],
      treatment: ["Tafamidis", "Patisiran", "Inotersen"]
    }
  },
  // V. Transplantation Immunology
  {
    id: "immune33",
    name: "Hyperacute Rejection",
    etiology: ["Pre-formed Antibodies", "Type II Hypersensitivity", "ABO Incompatibility"],
    pathogenesis: "Occurs within minutes to hours of transplantation. It is mediated by pre-existing recipient antibodies (e.g., against ABO blood group antigens or allogeneic MHC molecules from prior exposure like pregnancy, transfusion, or previous transplant). These antibodies bind to antigens on the graft endothelium, leading to massive complement activation, endothelial damage, thrombosis, and ischemic necrosis of the graft.",
    morphology: "Gross: The organ becomes cyanotic, mottled, and flaccid. Microscopic: Widespread thrombosis of small vessels (arterioles, capillaries, venules), neutrophilic infiltrate within vessel walls (vasculitis), and fibrinoid necrosis. Ischemic necrosis of the organ parenchyma.",
    clinicalFeatures: "Immediate and irreversible graft failure. For a kidney transplant, the organ immediately stops producing urine and turns blue on the operating table.",
    diagnosis: "Primarily a clinical diagnosis based on the immediate timing and appearance of the graft. Biopsy confirms the widespread thrombosis and necrosis.",
    treatment: "There is no treatment. The rejected graft must be removed immediately.",
    management: "Prevention is key. This is achieved by ABO blood typing and cross-matching the recipient's serum against donor lymphocytes (lymphocyte crossmatch) before transplantation to detect pre-formed antibodies.",
    prognosis: "Graft loss is inevitable.",
    notes: "An immediate, antibody-mediated (Type II) reaction caused by pre-formed antibodies against donor antigens, leading to thrombosis and graft necrosis.",
    filters: {
      etiology: ["Pre-formed Antibody", "ABO Mismatch", "Crossmatch"],
      clinical: ["Immediate Graft Failure", "Cyanosis", "Thrombosis"],
      diagnosis: ["Clinical Timing", "Biopsy", "Vascular Thrombosis"],
      treatment: ["Graft Removal", "No Treatment", "Prevention"]
    }
  },
  {
    id: "immune34",
    name: "Acute Cellular (T-Cell Mediated) Rejection",
    etiology: ["T-Cell Mediated", "Type IV Hypersensitivity", "MHC Mismatch"],
    pathogenesis: "Occurs days to weeks after transplantation and is the most common type of acute rejection. It is a Type IV hypersensitivity reaction mediated by recipient T-cells that recognize donor MHC molecules as foreign. CD8+ cytotoxic T-lymphocytes (CTLs) directly kill graft parenchymal cells and endothelial cells. CD4+ helper T-cells secrete cytokines that recruit and activate macrophages, leading to inflammation and tissue damage.",
    morphology: "Dense mononuclear infiltrate composed primarily of lymphocytes and macrophages within the graft interstitium. In the kidney, this is called tubulointerstitial infiltrate, and lymphocytes can be seen invading the tubules (tubulitis). Endothelialitis (lymphocytic infiltration of vessel intima) may also be present.",
    clinicalFeatures: "Presents with signs of graft dysfunction. For a kidney, this means a rising serum creatinine and decreased urine output. For a liver, rising liver enzymes. Often accompanied by fever and graft tenderness.",
    diagnosis: "Biopsy of the graft is the gold standard, showing the characteristic mononuclear infiltrate and evidence of tissue injury (e.g., tubulitis).",
    treatment: "High-dose corticosteroids (e.g., IV Methylprednisolone) are the first-line treatment. Steroid-resistant rejection is treated with polyclonal anti-lymphocyte antibodies (e.g., anti-thymocyte globulin). Increasing the baseline immunosuppression is also done.",
    management: "Close monitoring of graft function and immunosuppressant drug levels.",
    prognosis: "Usually reversible with treatment, but recurrent or severe episodes can lead to chronic rejection and graft loss.",
    notes: "The most common form of acute rejection, mediated by T-cells attacking the graft parenchyma and vessels (Type IV hypersensitivity).",
    filters: {
      etiology: ["T-Cell Mediated", "MHC Recognition", "Alloreactive T-Cells"],
      clinical: ["Graft Dysfunction", "Rising Creatinine", "Fever"],
      diagnosis: ["Biopsy", "Mononuclear Infiltrate", "Tubulitis"],
      treatment: ["Corticosteroids", "Anti-thymocyte Globulin", "Immunosuppression"]
    }
  },
  {
    id: "immune35",
    name: "Acute Antibody-Mediated (Humoral) Rejection",
    etiology: ["Antibody Mediated", "Type II Hypersensitivity", "Donor Specific Antibodies"],
    pathogenesis: "Can occur days to years after transplantation. It is mediated by anti-donor antibodies (donor-specific antibodies, or DSAs) that are either newly formed after the transplant or were present at low, undetectable levels before. These antibodies bind to graft endothelium (especially peritubular capillaries in the kidney), activate complement, and recruit inflammatory cells, causing endothelial injury, inflammation, and thrombosis.",
    morphology: "Key findings include neutrophils and macrophages in peritubular capillaries (peritubular capillaritis), thrombosis, and endothelial cell injury. Immunofluorescence or immunohistochemistry shows linear deposition of C4d (a complement split product) along peritubular capillaries, which is a hallmark of antibody-mediated injury.",
    clinicalFeatures: "Presents with acute graft dysfunction, often more severe and rapid than cellular rejection. Can be difficult to distinguish from cellular rejection based on clinical signs alone.",
    diagnosis: "Graft biopsy showing microvascular inflammation (capillaritis) and C4d deposition. The diagnosis is confirmed by detecting circulating DSAs in the recipient's serum.",
    treatment: "More difficult to treat than cellular rejection. Therapies are aimed at removing the antibody and suppressing its production. This includes plasmapheresis or immunoadsorption to remove DSAs, intravenous immunoglobulin (IVIG), and drugs targeting B-cells or plasma cells (e.g., Rituximab, Bortezomib).",
    management: "Monitoring for DSA levels post-transplant.",
    prognosis: "Worse than acute cellular rejection. It is a major risk factor for the development of chronic rejection and subsequent graft loss.",
    notes: "Characterized by injury to graft microvasculature (capillaries) due to donor-specific antibodies, with C4d deposition as a key diagnostic marker.",
    filters: {
      etiology: ["Donor Specific Antibody", "Humoral Rejection", "Complement"],
      clinical: ["Acute Graft Dysfunction", "Microvascular Injury", "Severe Rejection"],
      diagnosis: ["C4d Deposition", "Circulating DSA", "Peritubular Capillaritis"],
      treatment: ["Plasmapheresis", "IVIG", "Rituximab"]
    }
  },
  {
    id: "immune36",
    name: "Chronic Rejection",
    etiology: ["Chronic Alloimmune Response", "Recurrent Injury", "Fibrosis"],
    pathogenesis: "An indolent, progressive process occurring months to years after transplantation. It is the leading cause of late graft failure. It results from a combination of chronic immune injury (both cellular and humoral), recurrent subclinical acute rejection, and non-immune factors (e.g., hypertension, drug toxicity). The final common pathway is chronic inflammation, endothelial damage, and proliferation of intimal smooth muscle, leading to vessel occlusion, graft arteriosclerosis, and interstitial fibrosis.",
    morphology: "The dominant lesion is vascular, characterized by concentric intimal thickening and fibrosis (graft arteriosclerosis or transplant vasculopathy), leading to luminal narrowing and chronic ischemia. This results in interstitial fibrosis and parenchymal atrophy. In the kidney, this manifests as Transplant Glomerulopathy and tubular atrophy.",
    clinicalFeatures: "Presents as a slow, progressive, irreversible decline in graft function (e.g., gradually rising serum creatinine over months/years).",
    diagnosis: "Biopsy is required to confirm the characteristic histologic changes of interstitial fibrosis, tubular atrophy, and graft arteriosclerosis. It is often a diagnosis of exclusion after ruling out other causes of graft dysfunction.",
    treatment: "There is no effective treatment to reverse chronic rejection. Management focuses on optimizing immunosuppression and controlling non-immune risk factors like hypertension and hyperlipidemia. Re-transplantation is the only definitive therapy.",
    management: "Aggressive management of blood pressure, diabetes, and lipid levels. Minimizing nephrotoxic drug exposure.",
    prognosis: "Poor. Leads to inevitable graft loss over time.",
    notes: "The leading cause of late graft failure, characterized by progressive fibrosis and a distinctive vascular lesion of concentric intimal thickening (graft arteriosclerosis).",
    filters: {
      etiology: ["Chronic Inflammation", "Fibrosis", "Ischemia"],
      clinical: ["Progressive Graft Failure", "Gradual Decline", "Irreversible"],
      diagnosis: ["Biopsy", "Graft Arteriosclerosis", "Interstitial Fibrosis"],
      treatment: ["No Effective Treatment", "Supportive Care", "Re-transplantation"]
    }
  },
  {
    id: "immune37",
    name: "Graft-versus-Host Disease (GVHD)",
    etiology: ["Donor T-Cell Attack", "Immunocompromised Host", "Allogeneic HSCT"],
    pathogenesis: "A major complication of allogeneic hematopoietic stem cell transplantation (HSCT). It occurs when immunocompetent T-cells from the donor graft recognize the recipient's tissues as foreign and mount an inflammatory attack. This requires an immunocompromised host who cannot reject the donor cells. Acute GVHD (<100 days post-transplant) and Chronic GVHD (>100 days) have different clinical features and underlying pathophysiology.",
    morphology: "Acute GVHD: Characterized by lymphocytic infiltration and apoptosis of epithelial cells in the three main target organs: skin (vacuolar degeneration of basal cells), liver (bile duct destruction), and GI tract (crypt cell apoptosis). Chronic GVHD: Resembles autoimmune diseases like systemic sclerosis, with fibrosis and atrophy of affected organs.",
    clinicalFeatures: "Acute GVHD: Maculopapular rash (skin), jaundice and elevated liver enzymes (liver), and voluminous diarrhea and abdominal pain (GI tract). Chronic GVHD: Can affect almost any organ. Skin changes resembling scleroderma or lichen planus, dry eyes/mouth (like Sjögren's), and obliterative bronchiolitis in the lungs.",
    diagnosis: "Primarily a clinical diagnosis based on characteristic signs and symptoms in the post-HSCT setting. Biopsy of an affected organ (usually skin or GI tract) can confirm the diagnosis by showing characteristic histopathology.",
    treatment: "Prophylaxis with immunosuppressants (e.g., calcineurin inhibitor plus methotrexate) is standard for all allogeneic HSCT. Treatment of established GVHD is with high-dose corticosteroids. Steroid-refractory disease has a poor prognosis and may be treated with other agents like Ruxolitinib or Rituximab.",
    management: "Supportive care for organ dysfunction. Long-term immunosuppression for chronic GVHD.",
    prognosis: "Mild GVHD can be associated with a beneficial graft-versus-leukemia effect. Severe acute or extensive chronic GVHD carries high morbidity and mortality.",
    notes: "Occurs when donor T-cells in a graft (usually HSCT) attack the tissues of the immunocompromised recipient.",
    filters: {
      etiology: ["Donor T-Cells", "HSCT", "Immunocompromised Host"],
      clinical: ["Rash", "Diarrhea", "Jaundice"],
      diagnosis: ["Clinical Diagnosis", "Skin Biopsy", "Post-HSCT"],
      treatment: ["Corticosteroids", "Immunosuppression", "Prophylaxis"]
    }
  },
  // VI. Systemic Inflammatory & Vasculitic Syndromes
  {
    id: "immune38",
    name: "Giant Cell (Temporal) Arteritis",
    etiology: ["Large Vessel Vasculitis", "Age-Related", "T-Cell Mediated"],
    pathogenesis: "A T-cell mediated (Type IV hypersensitivity) inflammatory process targeting large and medium-sized arteries, particularly the cranial branches of the aorta (e.g., temporal, ophthalmic). A response to an unknown antigen in the vessel wall leads to the formation of granulomas and destruction of the arterial wall, particularly the internal elastic lamina.",
    morphology: "Granulomatous inflammation within the vessel wall, often with multinucleated giant cells. A dense infiltrate of lymphocytes and macrophages is present. Fragmentation of the internal elastic lamina is a key feature. The inflammation is segmental ('skip lesions').",
    clinicalFeatures: "Typically affects patients >50 years old. Presents with new-onset headache (usually temporal), jaw claudication (pain with chewing), and visual disturbances (amaurosis fugax, diplopia). Polymyalgia rheumatica (PMR), characterized by stiffness in the neck, shoulders, and hips, is present in about 50% of patients. Constitutional symptoms (fever, fatigue) are common.",
    diagnosis: "Elevated ESR (>50 mm/hr) and CRP are highly suggestive. Temporal artery biopsy is the gold standard for diagnosis, showing granulomatous inflammation. However, a negative biopsy does not rule out disease due to skip lesions. Ultrasound may show a 'halo sign'.",
    treatment: "Considered a medical emergency due to risk of blindness. Immediate high-dose corticosteroids (e.g., Prednisone 40-60mg/day) should be started even before biopsy confirmation. Tocilizumab (IL-6 inhibitor) is also used, especially for relapsing disease or as a steroid-sparing agent.",
    management: "Slow taper of corticosteroids over 1-2 years. Low-dose aspirin to reduce risk of ischemic events.",
    prognosis: "Excellent with prompt treatment. The main risk is irreversible vision loss from ischemic optic neuropathy if treatment is delayed.",
    notes: "The most common vasculitis in older adults, characterized by headache, jaw claudication, and risk of blindness; biopsy shows granulomatous inflammation.",
    filters: {
      etiology: ["Large Vessel", "Granulomatous", "Age > 50"],
      clinical: ["Headache", "Jaw Claudication", "Vision Loss"],
      diagnosis: ["High ESR", "Temporal Artery Biopsy", "Skip Lesions"],
      treatment: ["High-Dose Corticosteroids", "Tocilizumab", "Aspirin"]
    }
  },
  {
    id: "immune39",
    name: "Takayasu Arteritis",
    etiology: ["Large Vessel Vasculitis", "Autoimmune", "Unknown"],
    pathogenesis: "A granulomatous vasculitis of large arteries, primarily affecting the aorta and its major branches. The pathogenesis is not fully understood but involves a T-cell mediated inflammatory response similar to Giant Cell Arteritis, but occurring in a much younger population. The chronic inflammation leads to thickening of the vessel wall, fibrosis, stenosis, and sometimes aneurysm formation.",
    morphology: "Granulomatous inflammation in the media and adventitia of large arteries, with a mononuclear infiltrate and sometimes giant cells. Marked intimal thickening and fibrosis lead to severe luminal narrowing. The gross appearance of the aortic arch may show a 'tree bark' pattern.",
    clinicalFeatures: "Typically affects women under 50 years of age. An early systemic phase includes constitutional symptoms (fever, fatigue, weight loss). A later occlusive phase presents with symptoms of vascular insufficiency, such as limb claudication, blood pressure discrepancies between arms, and neurologic symptoms (dizziness, visual changes). Often called 'pulseless disease' due to weak or absent pulses in the upper extremities.",
    diagnosis: "Based on clinical findings and imaging studies. Angiography (CT or MR) is the primary diagnostic tool, showing stenosis, occlusion, or aneurysms of the aorta and its branches. ESR and CRP are usually elevated.",
    treatment: "High-dose corticosteroids are the mainstay of therapy. Steroid-sparing immunosuppressants like methotrexate or azathioprine are often required. Biologic agents such as TNF inhibitors or Tocilizumab may be used for refractory disease. Surgical or endovascular revascularization may be needed for critical stenosis.",
    management: "Long-term monitoring with imaging to assess for disease progression. Control of cardiovascular risk factors.",
    prognosis: "A chronic, relapsing disease. Prognosis is variable but has improved with immunosuppressive therapy. Mortality is related to complications like stroke, myocardial infarction, or aneurysm rupture.",
    notes: "A large-vessel granulomatous vasculitis in young women (<50), classically affecting the aortic arch and causing a 'pulseless disease'.",
    filters: {
      etiology: ["Large Vessel", "Granulomatous", "Aortic Arch"],
      clinical: ["Pulseless Disease", "BP Discrepancy", "Limb Claudication"],
      diagnosis: ["Angiography", "High ESR", "Age < 50"],
      treatment: ["Corticosteroids", "Methotrexate", "Revascularization"]
    }
  },
  {
    id: "immune40",
    name: "Polyarteritis Nodosa (PAN)",
    etiology: ["Medium Vessel Vasculitis", "Immune Complex Mediated", "Hepatitis B Association"],
    pathogenesis: "A systemic necrotizing vasculitis of medium-sized muscular arteries. It typically spares arterioles, capillaries, and venules. About 30% of cases are associated with chronic Hepatitis B infection, where deposition of HBsAg-HBsAb immune complexes in vessel walls is thought to trigger the inflammation. The cause for non-HBV-associated PAN is unknown.",
    morphology: "Segmental, transmural, necrotizing inflammation of medium-sized arteries. The inflammatory infiltrate includes neutrophils, lymphocytes, and macrophages. Fibrinoid necrosis of the vessel wall is characteristic. The inflammation weakens the wall, leading to microaneurysm formation. Lesions of different ages (acute, healing, and fibrosed) can coexist in the same vessel.",
    clinicalFeatures: "Presents with systemic symptoms and manifestations related to ischemia in affected organs. Common findings include fever, weight loss, myalgias, peripheral neuropathy (mononeuritis multiplex), and skin lesions (livedo reticularis, palpable purpura). Renal involvement is common (renal artery vasculitis causing hypertension), but glomerulonephritis is characteristically absent. Spares the pulmonary circulation.",
    diagnosis: "Biopsy of an affected organ (e.g., skin, nerve, muscle) showing necrotizing vasculitis. Angiography showing microaneurysms in renal, mesenteric, or hepatic arteries is a classic finding.",
    treatment: "For HBV-associated PAN: Antiviral therapy for Hepatitis B, combined with short-course corticosteroids and plasmapheresis. For idiopathic PAN: High-dose corticosteroids and cyclophosphamide for severe disease.",
    management: "Monitoring for and management of hypertension and other ischemic complications.",
    prognosis: "Fatal if untreated. With aggressive immunosuppression, remission can be achieved in >90% of cases.",
    notes: "A medium-vessel vasculitis associated with Hepatitis B, characterized by necrotizing inflammation, microaneurysms, and sparing of the lungs.",
    filters: {
      etiology: ["Medium Vessel", "Hepatitis B", "Immune Complex"],
      clinical: ["Mononeuritis Multiplex", "Livedo Reticularis", "Renal Artery Stenosis"],
      diagnosis: ["Biopsy", "Angiography", "Microaneurysms"],
      treatment: ["Corticosteroids", "Cyclophosphamide", "Antivirals"]
    }
  },
  {
    id: "immune41",
    name: "Kawasaki Disease",
    etiology: ["Medium Vessel Vasculitis", "Post-Infectious", "Unknown"],
    pathogenesis: "An acute, febrile, self-limited illness of infancy and childhood characterized by vasculitis of medium-sized arteries. The etiology is unknown but thought to be an abnormal immune response to an infectious trigger in genetically susceptible children. The principal danger is involvement of the coronary arteries, which can lead to aneurysms.",
    morphology: "A transmural inflammatory infiltrate similar to PAN, but usually less destructive. Involves the entire vascular system but has a predilection for coronary arteries. Aneurysms can develop, which may thrombose or rupture.",
    clinicalFeatures: "Presents in children <5 years old. Diagnosis is clinical, based on fever for ≥5 days plus at least 4 of 5 criteria (CRASH & Burn): Conjunctivitis (bilateral, non-exudative), Rash (polymorphous), Adenopathy (cervical), Strawberry tongue (and other oral mucosal changes), Hand and foot changes (edema, erythema, desquamation). 'Burn' refers to the high fever.",
    diagnosis: "Clinical criteria. Laboratory findings are nonspecific but include elevated ESR/CRP, leukocytosis, and thrombocytosis in the later phase. Echocardiogram is essential to screen for and monitor coronary artery aneurysms.",
    treatment: "High-dose intravenous immunoglobulin (IVIG) and high-dose aspirin are the standard of care. IVIG dramatically reduces the risk of coronary artery aneurysms. Corticosteroids may be used for IVIG-refractory cases.",
    management: "Long-term follow-up with cardiology and serial echocardiograms if coronary aneurysms are present. Low-dose aspirin is continued for its antiplatelet effect.",
    prognosis: "Excellent with prompt treatment. Most children recover fully. The long-term prognosis is determined by the severity of coronary artery involvement.",
    notes: "A childhood vasculitis with a predilection for coronary arteries. Remember the 'CRASH and Burn' mnemonic for diagnosis.",
    filters: {
      etiology: ["Medium Vessel", "Pediatric", "Post-Infectious"],
      clinical: ["CRASH and Burn", "Fever", "Coronary Aneurysm"],
      diagnosis: ["Clinical Criteria", "Echocardiogram", "Thrombocytosis"],
      treatment: ["IVIG", "High-Dose Aspirin", "Corticosteroids"]
    }
  },
  {
    id: "immune42",
    name: "Granulomatosis with Polyangiitis (GPA)",
    etiology: ["ANCA-Associated Vasculitis", "Small Vessel Vasculitis", "Autoimmune"],
    pathogenesis: "A necrotizing vasculitis characterized by the triad of: 1) necrotizing granulomas of the upper and/or lower respiratory tract, 2) necrotizing vasculitis of small to medium-sized vessels, and 3) focal necrotizing glomerulonephritis. Strongly associated with anti-neutrophil cytoplasmic antibodies directed against proteinase-3 (PR3-ANCA or c-ANCA).",
    morphology: "Upper respiratory tract: Granulomas with central necrosis and vasculitis. Lungs: Nodules or cavitary lesions with granulomatous inflammation. Kidneys: Pauci-immune (little or no immune deposits) crescentic glomerulonephritis.",
    clinicalFeatures: "Classic presentation involves the upper respiratory tract (chronic sinusitis, nasal ulcers, saddle-nose deformity), lungs (hemoptysis, cough, dyspnea), and kidneys (hematuria, proteinuria, rapidly progressive renal failure).",
    diagnosis: "Clinical features combined with a positive test for PR3-ANCA (c-ANCA). Biopsy of an affected organ (e.g., lung, kidney) showing necrotizing granulomatous vasculitis or pauci-immune glomerulonephritis is definitive.",
    treatment: "Induction of remission with high-dose corticosteroids plus either Rituximab or Cyclophosphamide. Maintenance of remission with Rituximab, azathioprine, or methotrexate.",
    management: "Prophylaxis for PJP is recommended during intensive immunosuppression. Monitoring for relapse and treatment toxicity.",
    prognosis: "Fatal without treatment. With modern therapy, remission is achieved in most patients, but relapse is common.",
    notes: "Characterized by the triad of upper/lower respiratory tract granulomas and glomerulonephritis, and is strongly associated with PR3-ANCA (c-ANCA).",
    filters: {
      etiology: ["ANCA", "PR3-ANCA", "Small Vessel"],
      clinical: ["Sinusitis", "Hemoptysis", "Glomerulonephritis"],
      diagnosis: ["c-ANCA PR3", "Biopsy", "Pauci-Immune GN"],
      treatment: ["Rituximab", "Cyclophosphamide", "Corticosteroids"]
    }
  },
  {
    id: "immune43",
    name: "Microscopic Polyangiitis (MPA)",
    etiology: ["ANCA-Associated Vasculitis", "Small Vessel Vasculitis", "Autoimmune"],
    pathogenesis: "A necrotizing vasculitis affecting small vessels (capillaries, venules, arterioles) with few or no immune deposits (pauci-immune). Unlike GPA, granulomatous inflammation is absent. Strongly associated with antibodies against myeloperoxidase (MPO-ANCA or p-ANCA).",
    morphology: "Segmental fibrinoid necrosis of the media of small vessels. Infiltrating neutrophils may be present (leukocytoclastic vasculitis). In the kidney, it causes a pauci-immune, necrotizing, and crescentic glomerulonephritis, which is histologically indistinguishable from that seen in GPA.",
    clinicalFeatures: "Major clinical features are glomerulonephritis (present in >90% of cases) and pulmonary capillaritis (causing hemoptysis). This combination is often called a pulmonary-renal syndrome. Skin (palpable purpura) and peripheral nerves (mononeuritis multiplex) are also commonly affected. Nasopharyngeal involvement is characteristically absent.",
    diagnosis: "Clinical features (especially pulmonary-renal syndrome) combined with a positive test for MPO-ANCA (p-ANCA). Biopsy of kidney or lung confirms necrotizing vasculitis or pauci-immune glomerulonephritis.",
    treatment: "Similar to GPA. Induction with high-dose corticosteroids plus either Rituximab or Cyclophosphamide. Maintenance with lower-dose immunosuppressants.",
    management: "Monitoring of renal function and for disease relapse.",
    prognosis: "Similar to GPA. Remission can be achieved, but relapses occur.",
    notes: "A non-granulomatous small-vessel vasculitis strongly associated with MPO-ANCA (p-ANCA), most commonly presenting as a pulmonary-renal syndrome.",
    filters: {
      etiology: ["ANCA", "MPO-ANCA", "Small Vessel"],
      clinical: ["Pulmonary-Renal Syndrome", "Glomerulonephritis", "Palpable Purpura"],
      diagnosis: ["p-ANCA MPO", "Biopsy", "Pauci-Immune GN"],
      treatment: ["Rituximab", "Cyclophosphamide", "Corticosteroids"]
    }
  },
  {
    id: "immune44",
    name: "Eosinophilic Granulomatosis with Polyangiitis (EGPA)",
    etiology: ["ANCA-Associated Vasculitis", "Small Vessel Vasculitis", "Allergic"],
    pathogenesis: "A multisystem disorder characterized by allergic rhinitis, asthma, and prominent peripheral eosinophilia, complicated by a necrotizing vasculitis of small vessels. It is associated with MPO-ANCA (p-ANCA) in about 40% of cases. The pathogenesis involves both eosinophil- and ANCA-mediated injury.",
    morphology: "Granulomatous inflammation rich in eosinophils, often centered on small vessels. Eosinophilic infiltrates are found in multiple organs. A necrotizing, pauci-immune vasculitis similar to MPA or GPA can also be seen.",
    clinicalFeatures: "The disease evolves through three phases: 1) Prodromal phase with asthma and allergic rhinitis. 2) Eosinophilic phase with high peripheral eosinophilia and organ infiltration (lungs, GI tract). 3) Vasculitic phase with systemic vasculitis, often causing skin purpura, mononeuritis multiplex, and cardiac involvement (cardiomyopathy, myocarditis), which is a major cause of mortality.",
    diagnosis: "Clinical history of asthma and allergies, marked peripheral eosinophilia, and evidence of systemic vasculitis. MPO-ANCA is present in a minority. Biopsy showing eosinophil-rich inflammation and granulomas is supportive.",
    treatment: "Corticosteroids are the mainstay. Cyclophosphamide is added for severe, life-threatening disease. Mepolizumab (anti-IL-5) is approved for relapsing or refractory non-severe disease.",
    management: "Monitoring for cardiac involvement is critical.",
    prognosis: "Generally better than GPA or MPA, but cardiac involvement worsens the outlook.",
    notes: "The key features are asthma, peripheral eosinophilia, and a systemic vasculitis. Formerly known as Churg-Strauss syndrome.",
    filters: {
      etiology: ["Eosinophilia", "Asthma", "MPO-ANCA"],
      clinical: ["Asthma", "Peripheral Eosinophilia", "Mononeuritis Multiplex"],
      diagnosis: ["High Eosinophils", "History of Asthma", "Biopsy"],
      treatment: ["Corticosteroids", "Mepolizumab", "Cyclophosphamide"]
    }
  },
  {
    id: "immune45",
    name: "IgA Vasculitis (Henoch-Schönlein Purpura)",
    etiology: ["Immune Complex Mediated", "Small Vessel Vasculitis", "Post-Infectious"],
    pathogenesis: "A systemic vasculitis caused by the deposition of IgA-containing immune complexes in the walls of small vessels. It often follows an upper respiratory tract infection, suggesting a role for an abnormal immune response to an antigen. The deposited IgA immune complexes activate the alternative complement pathway, leading to inflammation.",
    morphology: "Leukocytoclastic vasculitis (LCV) of small vessels in the skin, GI tract, and kidneys. The defining feature is the presence of granular IgA deposits within the vessel walls, demonstrable by immunofluorescence.",
    clinicalFeatures: "The most common vasculitis in children. Presents with a classic tetrad: 1) Palpable purpura, typically on the buttocks and lower extremities. 2) Arthritis or arthralgia, usually of the knees and ankles. 3) Abdominal pain, which can be colicky and associated with GI bleeding. 4) Renal disease (IgA nephropathy), with hematuria and proteinuria.",
    diagnosis: "Primarily a clinical diagnosis based on the characteristic tetrad, especially in a child. Skin biopsy can confirm leukocytoclastic vasculitis with IgA deposition. Renal biopsy may be done for severe nephritis.",
    treatment: "Mainly supportive care with hydration and pain relief (NSAIDs). Corticosteroids may be used for severe abdominal pain or nephritis, although their benefit is debated.",
    management: "Monitoring of blood pressure and urinalysis to screen for nephritis.",
    prognosis: "Excellent. It is typically a self-limited disease, with most patients recovering completely within a few weeks. Long-term prognosis is determined by the severity of renal involvement.",
    notes: "The most common childhood vasculitis, characterized by IgA immune complex deposition and a tetrad of palpable purpura, arthritis, abdominal pain, and renal disease.",
    filters: {
      etiology: ["IgA Immune Complex", "Small Vessel", "Pediatric"],
      clinical: ["Palpable Purpura", "Arthritis", "Abdominal Pain"],
      diagnosis: ["Clinical Tetrad", "Skin Biopsy", "IgA Deposition"],
      treatment: ["Supportive Care", "NSAIDs", "Corticosteroids"]
    }
  },
  // VII. Other Immune-Mediated Disorders
  {
    id: "immune46",
    name: "Sarcoidosis",
    etiology: ["Immune-Mediated", "Unknown Antigen", "Genetic Predisposition"],
    pathogenesis: "A multisystem granulomatous disorder of unknown etiology. It is characterized by an exaggerated CD4+ T-helper cell (TH1) response to an unidentified antigen, leading to the formation of non-caseating granulomas in multiple organs. Cytokines like IFN-γ and TNF are central to granuloma formation.",
    morphology: "The hallmark is the non-caseating granuloma: a discrete collection of epithelioid macrophages and multinucleated giant cells, surrounded by a rim of CD4+ T-cells. Schaumann bodies (laminated concretions of calcium and protein) and asteroid bodies (stellate inclusions) may be seen within giant cells but are not specific.",
    clinicalFeatures: "Highly variable. Bilateral hilar lymphadenopathy and pulmonary infiltrates are present in >90% of patients, causing cough and dyspnea. Skin (erythema nodosum, lupus pernio) and eye (uveitis) involvement are also common. Can affect any organ. Hypercalcemia can occur due to production of 1,25-dihydroxyvitamin D by activated macrophages in granulomas.",
    diagnosis: "Requires a compatible clinical and radiologic picture, histologic evidence of non-caseating granulomas on biopsy, and exclusion of other causes of granulomatous disease (e.g., TB, fungal infection). Elevated serum angiotensin-converting enzyme (ACE) levels can be supportive but are not specific.",
    treatment: "Many patients require no treatment as spontaneous remission is common. Corticosteroids are the mainstay of therapy for symptomatic or progressive disease, especially pulmonary, cardiac, or neurologic involvement. Methotrexate or azathioprine can be used as steroid-sparing agents.",
    management: "Regular monitoring of lung function and for other organ involvement.",
    prognosis: "Variable. Over 60% recover with minimal or no residual manifestations. A minority develop chronic, progressive disease, particularly pulmonary fibrosis.",
    notes: "A multisystem disease defined by the presence of non-caseating granulomas, most commonly affecting the lungs and hilar lymph nodes.",
    filters: {
      etiology: ["Non-caseating Granulomas", "Immune Mediated", "Unknown"],
      clinical: ["Bilateral Hilar Lymphadenopathy", "Uveitis", "Erythema Nodosum"],
      diagnosis: ["Biopsy", "Non-caseating Granuloma", "Elevated ACE"],
      treatment: ["Corticosteroids", "Observation", "Methotrexate"]
    }
  },
  {
    id: "immune47",
    name: "Primary Biliary Cholangitis (PBC)",
    etiology: ["Autoimmune", "Genetic Predisposition", "Environmental Triggers"],
    pathogenesis: "An autoimmune disease characterized by T-cell mediated destruction of small and medium-sized intrahepatic bile ducts. The process is believed to be initiated by an environmental trigger in a genetically susceptible individual, leading to a loss of tolerance to mitochondrial antigens. Over 95% of patients have anti-mitochondrial antibodies (AMA), particularly against the E2 subunit of the pyruvate dehydrogenase complex (PDC-E2).",
    morphology: "The characteristic lesion is a 'florid duct lesion,' which is a dense lymphoplasmacytic and sometimes granulomatous inflammation centered on and destroying an interlobular bile duct. Over time, this leads to ductopenia (loss of bile ducts), cholestasis, portal fibrosis, and eventually cirrhosis.",
    clinicalFeatures: "Predominantly affects middle-aged women. Often asymptomatic at diagnosis, discovered by elevated alkaline phosphatase (ALP). Symptomatic patients present with fatigue and pruritus (itching). Later signs include jaundice, hepatomegaly, and complications of cirrhosis. Associated with other autoimmune conditions, especially Sjögren syndrome.",
    diagnosis: "Based on the presence of two of the following three criteria: 1) Biochemical evidence of cholestasis (elevated ALP). 2) Presence of anti-mitochondrial antibodies (AMA). 3) Histologic evidence of non-suppurative destructive cholangitis on liver biopsy. Biopsy is not always required if the first two criteria are met.",
    treatment: "Ursodeoxycholic acid (UDCA) is the first-line therapy. It is a hydrophilic bile acid that improves bile flow and reduces inflammation, slowing disease progression. Obeticholic acid can be added for patients with an inadequate response to UDCA. Liver transplantation is the only definitive treatment for end-stage liver disease.",
    management: "Management of symptoms (e.g., cholestyramine for pruritus) and fat-soluble vitamin deficiencies (A, D, E, K). Screening for hepatocellular carcinoma and esophageal varices once cirrhosis develops.",
    prognosis: "With UDCA treatment started early, many patients have a normal life expectancy. Prognosis is worse for those who do not respond to medical therapy, leading to cirrhosis and liver failure.",
    notes: "An autoimmune disease of middle-aged women causing destruction of intrahepatic bile ducts, strongly associated with anti-mitochondrial antibodies (AMA).",
    filters: {
      etiology: ["Autoimmune", "Anti-Mitochondrial Ab", "Bile Duct Destruction"],
      clinical: ["Pruritus", "Fatigue", "Elevated ALP"],
      diagnosis: ["AMA Positive", "High Alkaline Phosphatase", "Liver Biopsy"],
      treatment: ["Ursodeoxycholic Acid", "Obeticholic Acid", "Liver Transplant"]
    }
  },
  {
    id: "immune48",
    name: "Autoimmune Hepatitis (AIH)",
    etiology: ["Autoimmune", "Genetic Predisposition (HLA-DR3, HLA-DR4)", "Unknown Triggers"],
    pathogenesis: "A chronic, progressive hepatitis of unknown etiology characterized by a T-cell mediated inflammatory assault on liver parenchymal cells (hepatocytes). It is associated with circulating autoantibodies and high serum globulin levels. The loss of self-tolerance leads to a periportal necroinflammatory process that can progress to cirrhosis.",
    morphology: "The characteristic histologic feature is a dense mononuclear cell (lymphocytes and plasma cells) infiltrate in the portal tracts that spills into the adjacent liver lobule, eroding the limiting plate ('interface hepatitis'). Hepatocyte necrosis or 'rosetting' can be seen. Fibrosis develops and progresses to cirrhosis if untreated.",
    clinicalFeatures: "Presentation is highly variable, from asymptomatic with elevated transaminases to acute liver failure. Most commonly presents with insidious onset of fatigue, jaundice, and anorexia. Can have an acute or relapsing-remitting course. Predominantly affects women.",
    diagnosis: "Based on a combination of findings: elevated AST and ALT, hypergammaglobulinemia (especially IgG), presence of characteristic autoantibodies (ANA, anti-smooth muscle antibody [ASMA] in Type 1; anti-LKM1 in Type 2), and histologic findings of interface hepatitis on liver biopsy. Other causes of hepatitis must be excluded.",
    treatment: "Immunosuppression is the cornerstone of therapy. Initial treatment is with corticosteroids (e.g., Prednisone), often in combination with Azathioprine as a steroid-sparing agent. Treatment induces remission in most patients but is often required long-term.",
    management: "Monitoring of liver enzymes and IgG levels to assess treatment response. Management of complications of cirrhosis if it develops. Liver transplantation for end-stage disease or acute liver failure unresponsive to medical therapy.",
    prognosis: "Excellent response to immunosuppression in most patients. Untreated, severe AIH has a high mortality rate. Long-term prognosis depends on the response to therapy and the degree of fibrosis/cirrhosis at diagnosis.",
    notes: "Characterized by interface hepatitis on biopsy, elevated transaminases, hypergammaglobulinemia, and the presence of autoantibodies like ANA and ASMA.",
    filters: {
      etiology: ["Autoimmune", "Hepatocyte Attack", "Genetic"],
      clinical: ["Elevated AST ALT", "Fatigue", "Jaundice"],
      diagnosis: ["Interface Hepatitis", "High IgG", "ANA ASMA"],
      treatment: ["Corticosteroids", "Azathioprine", "Immunosuppression"]
    }
  }
];

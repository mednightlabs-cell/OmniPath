const pathoData = [
  {
    id: "renal1",
    name: "Renal Agenesis",
    etiology: ["Genetic mutations (e.g., PAX2, EYA1)", "Maternal factors (e.g., diabetes)", "Idiopathic"],
    pathogenesis: "Failure of the ureteric bud to develop or induce differentiation of the metanephric mesenchyme, resulting in the absence of one (unilateral) or both (bilateral) kidneys. Unilateral agenesis is often asymptomatic, with compensatory hypertrophy of the contralateral kidney. Bilateral agenesis is incompatible with extrauterine life.",
    morphology: "Gross: Complete absence of one or both kidneys and their associated ureters. The adrenal gland may be discoid or flattened. In unilateral cases, the remaining kidney is enlarged.",
    clinicalFeatures: "Unilateral: Often an incidental finding; asymptomatic. Bilateral: Presents as Potter sequence with severe oligohydramnios, pulmonary hypoplasia, and characteristic facial and limb deformities. Incompatible with life.",
    diagnosis: "Prenatal ultrasound showing an empty renal fossa and severe oligohydramnios (in bilateral cases). Postnatal ultrasound or CT confirms the absence of the kidney(s).",
    treatment: "Unilateral: No treatment needed, but monitoring of the solitary kidney's function is recommended. Bilateral: No cure; management is supportive care for the neonate, but the condition is fatal.",
    management: "For unilateral agenesis, avoidance of nephrotoxic agents and management of hypertension or proteinuria if they develop.",
    prognosis: "Unilateral: Normal life expectancy. Bilateral: Fatal within hours to days of birth due to respiratory failure from pulmonary hypoplasia.",
    notes: "Bilateral renal agenesis is the most severe cause of Potter sequence and is uniformly fatal.",
    filters: {
      etiology: ["Congenital", "Ureteric Bud Failure", "Genetic"],
      clinical: ["Asymptomatic (Unilateral)", "Potter Sequence (Bilateral)", "Oligohydramnios"],
      diagnosis: ["Prenatal Ultrasound", "Empty Renal Fossa"],
      treatment: ["Monitoring", "Supportive Care"]
    }
  },
  {
    id: "renal2",
    name: "Renal Dysplasia",
    etiology: ["Abnormal metanephric differentiation", "Congenital urinary tract obstruction", "Genetic syndromes"],
    pathogenesis: "An abnormality in renal development where the kidney contains disorganized tissue and undifferentiated structures. It is not a genetic condition itself but results from anomalous differentiation of the metanephric structures. It is the most common cause of a palpable abdominal mass in a newborn.",
    morphology: "Gross: Kidney is usually small and irregularly shaped, but can be large and cystic (multicystic dysplastic kidney). Cut surface shows disorganized architecture with cysts of varying sizes. Microscopic: Presence of primitive, undifferentiated structures, including primitive ducts lined by cuboidal epithelium surrounded by collars of undifferentiated mesenchyme, and islands of metaplastic cartilage.",
    clinicalFeatures: "Can be unilateral or bilateral. Unilateral is often asymptomatic. Bilateral dysplasia leads to renal insufficiency and features of Potter sequence if severe.",
    diagnosis: "Prenatal or postnatal ultrasound showing a distorted kidney, often with multiple non-communicating cysts (in multicystic dysplasia).",
    treatment: "Management of renal insufficiency if present. Unilateral dysplastic kidneys that are asymptomatic are often monitored. Surgical removal may be considered if it causes hypertension or pain.",
    management: "Monitoring for hypertension, UTIs, and progression to chronic kidney disease.",
    prognosis: "Depends on the severity and laterality. Unilateral has a good prognosis. Bilateral severe dysplasia leads to end-stage renal disease in childhood.",
    notes: "The histologic hallmark of renal dysplasia is the presence of primitive ducts and metaplastic cartilage.",
    filters: {
      etiology: ["Developmental Anomaly", "Obstruction"],
      clinical: ["Abdominal Mass (Newborn)", "Renal Insufficiency"],
      diagnosis: ["Ultrasound", "Primitive Ducts", "Metaplastic Cartilage"],
      treatment: ["Monitoring", "Supportive Care"]
    }
  },
  {
    id: "renal3",
    name: "Potter Sequence (Oligohydramnios Sequence)",
    etiology: ["Bilateral renal agenesis", "Severe renal dysplasia", "ARPKD", "Posterior urethral valves"],
    pathogenesis: "A constellation of findings resulting from severe oligohydramnios (deficient amniotic fluid) due to fetal urinary output failure. The lack of amniotic fluid leads to fetal compression by the uterus, causing characteristic physical deformities, and failure of lung development, leading to pulmonary hypoplasia.",
    morphology: "Not a primary renal morphology. The sequence includes: flattened 'Potter' facies (low-set ears, recessed chin, flattened nose), limb deformities (clubfeet), and severe pulmonary hypoplasia. The underlying renal cause (e.g., agenesis, dysplasia) will have its own morphology.",
    clinicalFeatures: "Severe respiratory distress at birth due to pulmonary hypoplasia. Characteristic facial appearance and limb contractures.",
    diagnosis: "Prenatal ultrasound showing severe oligohydramnios and the underlying renal anomaly.",
    treatment: "Management is focused on the severe respiratory failure, but it is often futile. There is no treatment for the underlying sequence.",
    management: "Intensive respiratory support for the neonate. Palliative care is often the most appropriate course.",
    prognosis: "Extremely poor. Most infants die shortly after birth from respiratory failure.",
    notes: "The lethal component of Potter sequence is pulmonary hypoplasia, a direct result of severe, prolonged oligohydramnios.",
    filters: {
      etiology: ["Oligohydramnios", "Renal Failure (Fetal)"],
      clinical: ["Pulmonary Hypoplasia", "Potter Facies", "Limb Deformities"],
      diagnosis: ["Prenatal Ultrasound"],
      treatment: ["Respiratory Support", "Palliative Care"]
    }
  },
  {
    id: "renal4",
    name: "Autosomal Dominant Polycystic Kidney Disease (ADPKD)",
    etiology: ["Mutation in PKD1 (85%) or PKD2 (15%) genes"],
    pathogenesis: "Mutations in PKD1 (encoding polycystin-1) or PKD2 (encoding polycystin-2) lead to defective cilia-mediated signaling in renal tubular cells. This disrupts calcium flux and cell signaling, causing abnormal cell proliferation, fluid secretion, and extracellular matrix deposition, which results in the formation and progressive expansion of cysts throughout the nephron. A 'second hit' (somatic mutation) is thought to be required for cyst formation.",
    morphology: "Gross: Bilaterally enlarged kidneys, sometimes massively, which can weigh up to 4 kg each. The external surface appears to be composed entirely of cysts. The cysts are filled with clear, serous, or hemorrhagic fluid. Microscopic: Cysts arise from any part of the nephron and are lined by a single layer of flattened or cuboidal epithelium. Normal renal parenchyma is compressed and eventually replaced.",
    clinicalFeatures: "Symptoms typically appear in adulthood (30s-40s). Flank pain, hematuria, hypertension, and progressive renal failure. Extrarenal manifestations include liver cysts (most common), berry aneurysms in the circle of Willis, and mitral valve prolapse.",
    diagnosis: "Ultrasound showing multiple bilateral cysts, often combined with a positive family history. Genetic testing can confirm the diagnosis.",
    treatment: "Supportive: strict blood pressure control (ACE inhibitors/ARBs). Tolvaptan (vasopressin receptor antagonist) can slow cyst growth and renal function decline. Management of complications like cyst infections or hemorrhage. Screening for intracranial aneurysms in high-risk patients.",
    management: "Monitoring of renal function and blood pressure. Genetic counseling.",
    prognosis: "Progressive disease leading to end-stage renal disease (ESRD) in most patients by age 50-70. PKD1 mutations are associated with more severe disease and earlier onset of ESRD than PKD2 mutations.",
    notes: "ADPKD is a systemic disease; the most life-threatening extrarenal manifestation is rupture of a berry aneurysm in the circle of Willis.",
    filters: {
      etiology: ["PKD1 Mutation", "PKD2 Mutation", "Autosomal Dominant"],
      clinical: ["Hypertension", "Flank Pain", "Renal Failure", "Berry Aneurysm", "Liver Cysts"],
      diagnosis: ["Ultrasound", "Family History", "Genetic Testing"],
      treatment: ["BP Control", "Tolvaptan", "Supportive Care"]
    }
  },
  {
    id: "renal5",
    name: "Autosomal Recessive Polycystic Kidney Disease (ARPKD)",
    etiology: ["Mutation in the PKHD1 gene"],
    pathogenesis: "Mutations in PKHD1, which encodes fibrocystin, a protein localized to the cilia of renal tubular and biliary ductal cells. The dysfunction of fibrocystin leads to bilateral cystic dilation of the collecting ducts and congenital hepatic fibrosis.",
    morphology: "Gross: Kidneys are symmetrically enlarged with a smooth external surface. The cut surface reveals numerous small, elongated cysts in the cortex and medulla, arranged radially, giving a 'spongy' appearance. Microscopic: The cysts represent dilated collecting ducts. Liver shows portal fibrosis and proliferation of poorly formed biliary channels (congenital hepatic fibrosis).",
    clinicalFeatures: "Presents in infancy or childhood. Perinatal form is most common and severe, with renal failure and pulmonary hypoplasia (Potter sequence). Survivors develop systemic hypertension, progressive renal insufficiency, and complications of congenital hepatic fibrosis, such as portal hypertension.",
    diagnosis: "Prenatal or postnatal ultrasound showing large, echogenic kidneys with poor corticomedullary differentiation. Liver abnormalities are also seen.",
    treatment: "Supportive care. Management of respiratory distress in neonates, aggressive blood pressure control, and management of chronic kidney disease and portal hypertension.",
    management: "Combined renal and liver transplantation may be required.",
    prognosis: "Highly variable. Severe perinatal cases have high mortality. For those who survive infancy, the prognosis is determined by the progression of both renal and liver disease.",
    notes: "ARPKD is always associated with congenital hepatic fibrosis, leading to both renal and liver-related morbidity.",
    filters: {
      etiology: ["PKHD1 Mutation", "Autosomal Recessive"],
      clinical: ["Infantile Presentation", "Potter Sequence", "Congenital Hepatic Fibrosis", "Hypertension"],
      diagnosis: ["Ultrasound", "Echogenic Kidneys"],
      treatment: ["Supportive Care", "BP Control", "Transplantation"]
    }
  },
  {
    id: "renal6",
    name: "Acquired (Dialysis-Associated) Cystic Kidney Disease",
    etiology: ["Prolonged dialysis for end-stage renal disease"],
    pathogenesis: "Development of numerous cortical and medullary cysts in the atrophic native kidneys of patients on long-term dialysis. The exact mechanism is unknown but may relate to tubular obstruction by fibrosis or oxalate crystals, and uremic toxins acting as growth promoters.",
    morphology: "Gross: Native kidneys are often small or normal-sized. Both cortex and medulla contain multiple cysts, typically 0.5 to 2 cm in diameter, which may contain hemorrhagic fluid. Calcium oxalate crystals are common.",
    clinicalFeatures: "Usually asymptomatic. May present with hematuria if a cyst bleeds. The most significant complication is an increased risk of developing renal cell carcinoma (RCC), which can arise within the cyst walls.",
    diagnosis: "Ultrasound or CT scan showing multiple bilateral cysts in a patient with ESRD on dialysis.",
    treatment: "No specific treatment for the cysts. Management is focused on surveillance for the development of RCC.",
    management: "Periodic imaging (ultrasound or CT) to screen for malignant transformation in patients on long-term dialysis.",
    prognosis: "The main concern is the increased risk of RCC, which occurs in approximately 7% of patients after 10 years of dialysis.",
    notes: "The primary clinical significance of acquired cystic kidney disease is the markedly increased incidence of renal cell carcinoma.",
    filters: {
      etiology: ["Long-term Dialysis", "ESRD"],
      clinical: ["Asymptomatic", "Hematuria", "Increased RCC Risk"],
      diagnosis: ["Ultrasound", "CT Scan"],
      treatment: ["Surveillance for RCC"]
    }
  },
  {
    id: "renal7",
    name: "Medullary Sponge Kidney",
    etiology: ["Sporadic developmental anomaly", "Rarely familial"],
    pathogenesis: "A congenital disorder characterized by cystic dilation of the collecting ducts in the medullary pyramids. The pathogenesis is not well understood but involves a malformation of the terminal collecting ducts.",
    morphology: "Gross: Normal or slightly enlarged kidneys. The medullary pyramids contain small cysts and dilated papillary collecting ducts, giving them a 'spongy' appearance on cut section. Papillary calcifications (nephrocalcinosis) are common.",
    clinicalFeatures: "Usually asymptomatic and discovered incidentally in adults. May present with hematuria, recurrent UTIs, or kidney stones due to urinary stasis and calcification within the dilated ducts.",
    diagnosis: "Intravenous pyelogram (IVP) was the classic diagnostic tool, showing a 'brush-like' or 'flower-like' pattern of contrast in the papillary ducts. Today, CT urography is more commonly used.",
    treatment: "No specific treatment. Management is directed at complications: high fluid intake to prevent stones, and antibiotics for UTIs.",
    management: "Patient education on stone prevention strategies.",
    prognosis: "Excellent. Renal function is typically well-preserved throughout life.",
    notes: "A benign congenital condition associated with nephrocalcinosis and recurrent kidney stones, but with preserved renal function.",
    filters: {
      etiology: ["Congenital", "Sporadic"],
      clinical: ["Asymptomatic", "Kidney Stones", "Hematuria", "UTIs"],
      diagnosis: ["CT Urography", "IVP"],
      treatment: ["Hydration", "Treat Complications"]
    }
  },
  {
    id: "renal8",
    name: "Minimal Change Disease (MCD)",
    etiology: ["Idiopathic (most common in children)", "Secondary to drugs (NSAIDs), tumors (Hodgkin lymphoma), infections"],
    pathogenesis: "A T-cell mediated injury to podocytes. Activated T-cells are thought to produce a circulating factor (possibly a cytokine) that causes diffuse effacement (flattening) of the podocyte foot processes. This leads to a loss of the glomerular basement membrane's negative charge, resulting in selective proteinuria (mainly albumin).",
    morphology: "Light Microscopy (LM): Glomeruli appear normal. Immunofluorescence (IF): Negative for immune complex deposition. Electron Microscopy (EM): Diffuse effacement and fusion of podocyte foot processes. This is the pathognomonic finding.",
    clinicalFeatures: "Sudden onset of nephrotic syndrome in a previously healthy child. Massive proteinuria, hypoalbuminemia, generalized edema (anasarca), and hyperlipidemia. Normal blood pressure and renal function.",
    diagnosis: "Clinical presentation is highly suggestive, especially in children. The diagnosis is confirmed by the dramatic response to corticosteroid therapy. Renal biopsy is reserved for atypical cases or steroid resistance.",
    treatment: "Corticosteroids (e.g., prednisone) are the first-line treatment, leading to remission in >90% of children.",
    management: "Management of edema with diuretics and salt restriction. Monitoring for relapses, which are common.",
    prognosis: "Excellent. The disease does not progress to chronic renal failure, although relapses can occur.",
    notes: "The most common cause of nephrotic syndrome in children, characterized by normal glomeruli on light microscopy and dramatic response to steroids.",
    filters: {
      etiology: ["Idiopathic", "T-cell Mediated", "Hodgkin Lymphoma"],
      clinical: ["Childhood Nephrotic Syndrome", "Anasarca", "Selective Proteinuria"],
      diagnosis: ["Normal LM", "Negative IF", "Foot Process Effacement (EM)"],
      treatment: ["Corticosteroids"]
    }
  },
  {
    id: "renal9",
    name: "Focal Segmental Glomerulosclerosis (FSGS)",
    etiology: ["Primary (idiopathic)", "Secondary (HIV, heroin use, sickle cell, obesity, secondary to other glomerulopathies)"],
    pathogenesis: "A pattern of injury characterized by podocyte damage and depletion. The cause of primary FSGS is unknown but may involve a circulating permeability factor. Podocyte injury leads to foot process effacement, detachment, and denudation of the GBM. This triggers sclerosis (scarring) and hyalinosis (deposition of plasma proteins) in segments of some glomeruli.",
    morphology: "Light Microscopy (LM): Sclerosis and hyalinosis in some, but not all, glomeruli (focal), and involving only a portion of the glomerular tuft (segmental). Immunofluorescence (IF): Often negative, but may show nonspecific trapping of IgM and C3 in sclerotic areas. Electron Microscopy (EM): Diffuse effacement of foot processes, similar to MCD, even in non-sclerotic glomeruli.",
    clinicalFeatures: "Presents with nephrotic syndrome. Unlike MCD, it can affect both children and adults, is associated with hypertension and microscopic hematuria, and has a poorer response to steroids. It is the most common cause of nephrotic syndrome in African American adults.",
    diagnosis: "Renal biopsy is required for diagnosis.",
    treatment: "Corticosteroids, calcineurin inhibitors (cyclosporine), and other immunosuppressants. ACE inhibitors or ARBs to control blood pressure and reduce proteinuria.",
    management: "Control of hypertension and proteinuria is key to slowing progression.",
    prognosis: "Variable, but generally poor compared to MCD. Many patients progress to ESRD over 5-10 years. Collapsing variant (associated with HIV) has a particularly poor prognosis.",
    notes: "FSGS is the most common cause of nephrotic syndrome in adults in the US, especially in African Americans, and is defined by sclerosis in parts of some glomeruli.",
    filters: {
      etiology: ["Idiopathic", "HIV", "Heroin Use", "Obesity"],
      clinical: ["Nephrotic Syndrome", "Hypertension", "Hematuria"],
      diagnosis: ["Biopsy", "Focal Sclerosis", "Segmental Sclerosis"],
      treatment: ["Steroids", "Immunosuppressants", "ACE inhibitors"]
    }
  },
  {
    id: "renal10",
    name: "Membranous Nephropathy (MN)",
    etiology: ["Primary/Idiopathic (85%): Autoantibodies against the phospholipase A2 receptor (PLA2R) on podocytes.", "Secondary: Drugs (NSAIDs, penicillamine), infections (Hepatitis B/C), tumors (lung, colon), lupus."],
    pathogenesis: "In primary MN, autoantibodies (IgG4) bind to the PLA2R antigen on podocytes, forming in-situ immune complexes on the subepithelial side of the GBM. This activates complement, leading to podocyte injury and a 'leaky' GBM, causing non-selective proteinuria.",
    morphology: "Light Microscopy (LM): Diffuse, uniform thickening of the glomerular capillary walls. Silver stain (Jones stain) shows 'spikes' of GBM material protruding between immune deposits. Immunofluorescence (IF): Granular deposition of IgG and C3 along the capillary walls. Electron Microscopy (EM): Subepithelial electron-dense deposits, with effacement of overlying podocyte foot processes. The 'spikes' seen on LM correspond to new GBM material laid down between these deposits.",
    clinicalFeatures: "Presents with insidious onset of nephrotic syndrome. It is the most common cause of primary nephrotic syndrome in non-diabetic Caucasian adults. Can be associated with renal vein thrombosis.",
    diagnosis: "Renal biopsy is diagnostic. Serum anti-PLA2R antibody levels can be measured for diagnosis and monitoring.",
    treatment: "Supportive care with ACE inhibitors/ARBs. Immunosuppressive therapy (e.g., steroids, cyclophosphamide, rituximab) is reserved for patients with high risk of progression.",
    management: "Rule of thirds: one-third have spontaneous remission, one-third have persistent proteinuria, and one-third progress to ESRD.",
    prognosis: "Variable. The presence of high anti-PLA2R titers, severe proteinuria, and impaired renal function at presentation are poor prognostic factors.",
    notes: "Characterized by subepithelial immune deposits, a 'spike and dome' appearance on EM, and association with anti-PLA2R antibodies.",
    filters: {
      etiology: ["Anti-PLA2R Antibody", "Hepatitis B", "Lupus", "NSAIDs"],
      clinical: ["Adult Nephrotic Syndrome", "Renal Vein Thrombosis"],
      diagnosis: ["Biopsy", "Thickened GBM", "Subepithelial Deposits", "Spike and Dome"],
      treatment: ["Immunosuppression", "ACE inhibitors"]
    }
  },
  {
    id: "renal11",
    name: "Diabetic Nephropathy",
    etiology: ["Type 1 or Type 2 Diabetes Mellitus"],
    pathogenesis: "Chronic hyperglycemia leads to non-enzymatic glycosylation of proteins, forming advanced glycation end products (AGEs). This causes GBM thickening and increased permeability. Hyperglycemia also activates protein kinase C and other pathways, leading to hemodynamic changes (glomerular hyperfiltration), podocyte injury, and increased production of cytokines and growth factors (like TGF-beta), which drives glomerulosclerosis and interstitial fibrosis.",
    morphology: "Early: Glomerular hyperfiltration and hypertrophy, GBM thickening. Later: Diffuse mesangial sclerosis (expansion of the mesangial matrix). Pathognomonic lesion: Kimmelstiel-Wilson nodules (nodular glomerulosclerosis), which are eosinophilic, PAS-positive nodules of matrix in the mesangial core. Also see hyaline arteriolosclerosis of both afferent and efferent arterioles.",
    clinicalFeatures: "Initial stage is microalbuminuria. Progresses to overt proteinuria (nephrotic range), hypertension, and a steady decline in GFR, eventually leading to ESRD. Diabetic retinopathy is almost always present.",
    diagnosis: "Persistent albuminuria in a patient with diabetes, often with coexisting retinopathy. Biopsy is usually not needed unless atypical features are present.",
    treatment: "Strict glycemic control. Strict blood pressure control, primarily with ACE inhibitors or ARBs, which are renoprotective. SGLT2 inhibitors and GLP-1 agonists have also shown significant renal benefits.",
    management: "Annual screening for microalbuminuria in all diabetic patients.",
    prognosis: "Leading cause of ESRD in the United States. Progression is relentless but can be slowed significantly with optimal management.",
    notes: "The pathognomonic lesion is the Kimmelstiel-Wilson nodule, and hyalinosis of both afferent and efferent arterioles is characteristic.",
    filters: {
      etiology: ["Diabetes Mellitus", "Hyperglycemia"],
      clinical: ["Microalbuminuria", "Proteinuria", "Progressive CKD"],
      diagnosis: ["Persistent Albuminuria", "Kimmelstiel-Wilson Nodules"],
      treatment: ["Glycemic Control", "BP Control", "ACE inhibitors", "SGLT2 inhibitors"]
    }
  },
  {
    id: "renal12",
    name: "Renal Amyloidosis",
    etiology: ["AL (primary) amyloidosis: Deposition of monoclonal immunoglobulin light chains.", "AA (secondary) amyloidosis: Deposition of serum amyloid A, an acute-phase reactant, in chronic inflammatory states (e.g., rheumatoid arthritis, IBD, chronic infections)."],
    pathogenesis: "Extracellular deposition of abnormally folded, insoluble fibrillar proteins (amyloid) in various tissues. In the kidney, amyloid fibrils deposit primarily in the mesangium and glomerular capillary walls, and later in the interstitium and blood vessel walls. This disrupts glomerular architecture and leads to massive proteinuria.",
    morphology: "Gross: Kidneys are often enlarged, pale, and waxy. Light Microscopy (LM): Amorphous, eosinophilic, hyaline material deposited in the glomeruli, interstitium, and vessel walls. This material shows apple-green birefringence with Congo red stain under polarized light. Electron Microscopy (EM): Randomly arranged, non-branching fibrils, 7.5 to 10 nm in diameter.",
    clinicalFeatures: "Presents with nephrotic syndrome. May have signs of amyloid deposition in other organs, such as restrictive cardiomyopathy, hepatomegaly, or macroglossia (especially in AL type).",
    diagnosis: "Renal biopsy with Congo red staining is the gold standard. A fat pad or rectal biopsy can also be used for systemic diagnosis. Serum/urine protein electrophoresis and free light chain assays are needed to diagnose AL amyloidosis.",
    treatment: "AL: Chemotherapy (e.g., bortezomib, melphalan) aimed at the underlying plasma cell clone. AA: Treatment of the underlying chronic inflammatory condition.",
    management: "Supportive care for nephrotic syndrome and renal failure.",
    prognosis: "Poor, especially for AL amyloidosis with cardiac involvement. AA amyloidosis prognosis depends on control of the underlying disease.",
    notes: "The diagnostic hallmark is apple-green birefringence of Congo red-stained deposits under polarized light.",
    filters: {
      etiology: ["AL Amyloid (Myeloma)", "AA Amyloid (Chronic Inflammation)"],
      clinical: ["Nephrotic Syndrome", "Cardiomyopathy", "Macroglossia"],
      diagnosis: ["Congo Red Stain", "Apple-Green Birefringence", "Biopsy"],
      treatment: ["Chemotherapy (AL)", "Treat Underlying Disease (AA)"]
    }
  },
  {
    id: "renal13",
    name: "Post-Streptococcal Glomerulonephritis (PSGN)",
    etiology: ["Group A beta-hemolytic streptococcal infection (nephritogenic strains) of the pharynx or skin (impetigo)."],
    pathogenesis: "An immune complex-mediated disease. It is believed that streptococcal antigens (e.g., SpeB, GAPDH) deposit in the glomeruli, followed by in-situ binding of antibodies, or that circulating immune complexes of strep antigens and antibodies become trapped in the glomeruli. This triggers complement activation (via alternative pathway), inflammation, and proliferation of glomerular cells.",
    morphology: "Light Microscopy (LM): Enlarged, hypercellular, bloodless glomeruli due to proliferation of endothelial and mesangial cells, plus an influx of neutrophils and monocytes. Immunofluorescence (IF): Granular ('lumpy-bumpy') deposits of IgG, IgM, and C3 in the mesangium and along the capillary walls. Electron Microscopy (EM): Large, discrete, subepithelial electron-dense deposits or 'humps'.",
    clinicalFeatures: "Presents 1-4 weeks after a strep infection. Acute onset of nephritic syndrome: oliguria, hematuria ('cola-colored' urine), mild to moderate hypertension, and periorbital edema. Most common in children aged 6-10.",
    diagnosis: "Clinical presentation plus evidence of a recent strep infection (e.g., elevated anti-streptolysin O (ASO) or anti-DNase B titers). Low serum C3 levels are characteristic.",
    treatment: "Supportive care: management of hypertension and fluid overload with diuretics and salt restriction. Antibiotics to eradicate any residual streptococcal infection.",
    management: "Monitoring of blood pressure, fluid status, and renal function.",
    prognosis: "Excellent in children, with >95% recovering fully. Prognosis is worse in adults, with a higher rate of progression to chronic kidney disease.",
    notes: "The classic presentation is a child with nephritic syndrome 1-2 weeks after a sore throat, with low C3 and subepithelial 'humps' on EM.",
    filters: {
      etiology: ["Streptococcal Infection", "Immune Complex Deposition"],
      clinical: ["Nephritic Syndrome", "Cola-Colored Urine", "Periorbital Edema", "Hypertension"],
      diagnosis: ["Low C3", "Elevated ASO Titer", "Subepithelial Humps"],
      treatment: ["Supportive Care", "Diuretics", "Antibiotics"]
    }
  },
  {
    id: "renal14",
    name: "Rapidly Progressive Glomerulonephritis (RPGN)",
    etiology: ["Type I: Anti-GBM antibodies.", "Type II: Immune complex deposition (lupus, PSGN, IgA nephropathy).", "Type III: Pauci-immune (ANCA-associated vasculitis)."],
    pathogenesis: "A clinical syndrome characterized by rapid and progressive loss of renal function, severe oliguria, and signs of nephritic syndrome. The histologic hallmark is extensive crescent formation in the glomeruli. Crescents are formed by the proliferation of parietal epithelial cells and infiltration of monocytes/macrophages into Bowman's space, triggered by severe glomerular injury and breaks in the GBM.",
    morphology: "Light Microscopy (LM): The defining feature is the presence of crescents in most glomeruli. Crescents are masses of cells and fibrin that fill Bowman's space and compress the glomerular tuft. The underlying glomerular appearance depends on the cause.",
    clinicalFeatures: "Rapid decline in GFR over days to weeks. Features of nephritic syndrome (hematuria, red cell casts, proteinuria) are present. Systemic symptoms depend on the underlying cause (e.g., hemoptysis in Goodpasture, sinus/lung disease in GPA).",
    diagnosis: "Urgent renal biopsy is required to confirm crescents. Serologic testing is crucial to determine the type: anti-GBM antibodies (Type I), ANA/C3 levels (Type II), or ANCA (Type III).",
    treatment: "A medical emergency. Aggressive immunosuppression with high-dose corticosteroids, cyclophosphamide, and sometimes plasmapheresis (especially for Type I and ANCA vasculitis).",
    management: "Prompt diagnosis and treatment are essential to prevent irreversible renal failure.",
    prognosis: "Poor without treatment, leading to ESRD or death within weeks. With aggressive therapy, renal function can be preserved or recovered in many patients.",
    notes: "RPGN is a clinical syndrome defined by rapid renal failure and histologically by extensive crescent formation.",
    filters: {
      etiology: ["Anti-GBM", "Immune Complex", "Pauci-Immune (ANCA)"],
      clinical: ["Rapid Renal Failure", "Nephritic Syndrome", "Oliguria"],
      diagnosis: ["Biopsy with Crescents", "Serology (Anti-GBM, ANCA)"],
      treatment: ["High-Dose Steroids", "Cyclophosphamide", "Plasmapheresis"]
    }
  },
  {
    id: "renal15",
    name: "Anti-GBM Antibody Disease (Goodpasture Syndrome)",
    etiology: ["Autoantibodies against the alpha-3 chain of type IV collagen in the GBM and alveolar basement membranes."],
    pathogenesis: "This is Type I RPGN. The binding of anti-GBM antibodies (IgG) to the basement membrane activates complement and triggers a severe inflammatory response, leading to destruction of the glomerular and alveolar capillary walls. This results in glomerulonephritis and pulmonary hemorrhage.",
    morphology: "Light Microscopy (LM): Crescentic glomerulonephritis. Immunofluorescence (IF): The pathognomonic finding is linear, ribbon-like deposition of IgG and C3 along the entire length of the GBM. Electron Microscopy (EM): Disruption of the GBM with no discrete deposits.",
    clinicalFeatures: "Goodpasture syndrome is the combination of RPGN and pulmonary hemorrhage (hemoptysis). Patients are often young adult males. The disease can be limited to the kidney.",
    diagnosis: "Detection of circulating anti-GBM antibodies in serum. Renal biopsy showing linear IF pattern.",
    treatment: "Plasmapheresis to remove circulating anti-GBM antibodies, combined with high-dose corticosteroids and cyclophosphamide to suppress antibody production.",
    management: "Urgent treatment is required to prevent fatal pulmonary hemorrhage and irreversible renal failure.",
    prognosis: "Prognosis has improved dramatically with modern therapy, but mortality and progression to ESRD remain significant.",
    notes: "Characterized by the triad of RPGN, pulmonary hemorrhage, and the pathognomonic linear IgG deposition on immunofluorescence.",
    filters: {
      etiology: ["Anti-GBM Antibody", "Type IV Collagen"],
      clinical: ["RPGN", "Hemoptysis", "Pulmonary Hemorrhage"],
      diagnosis: ["Linear IF", "Circulating Anti-GBM Ab", "Crescents"],
      treatment: ["Plasmapheresis", "Steroids", "Cyclophosphamide"]
    }
  },

  {
    id: "renal16",
    name: "IgA Nephropathy (Berger Disease)",
    etiology: ["Idiopathic", "Secondary to liver disease (impaired IgA clearance) or celiac disease (increased mucosal production)."],
    pathogenesis: "The most common cause of glomerulonephritis worldwide. It is caused by the deposition of abnormally glycosylated IgA1 in the mesangium. These IgA1 molecules are recognized as foreign, leading to the formation of immune complexes that deposit in the mesangium, activate complement (via alternative pathway), and incite glomerular injury and inflammation.",
    morphology: "Light Microscopy (LM): Variable, but most commonly shows mesangial proliferation and matrix expansion. Immunofluorescence (IF): The diagnostic hallmark is mesangial deposition of IgA, often with C3 and properdin. Electron Microscopy (EM): Electron-dense deposits located in the mesangium.",
    clinicalFeatures: "Classic presentation is recurrent episodes of gross hematuria, often following a mucosal infection (upper respiratory or GI). Can also present with microscopic hematuria and mild proteinuria. A subset of patients develop progressive renal failure.",
    diagnosis: "Renal biopsy showing mesangial IgA deposits on IF.",
    treatment: "No specific cure. Management includes blood pressure control with ACE inhibitors or ARBs to reduce proteinuria. Corticosteroids may be used in patients with severe proteinuria or declining renal function.",
    management: "Monitoring of blood pressure, proteinuria, and GFR.",
    prognosis: "Highly variable. Many have a benign course, but 25-50% slowly progress to ESRD over 20-25 years. Poor prognostic factors include hypertension, severe proteinuria, and elevated creatinine at presentation.",
    notes: "The most common glomerulonephritis, defined by mesangial IgA deposits and often presenting as synpharyngitic hematuria.",
    filters: {
      etiology: ["Abnormal IgA Glycosylation", "Mucosal Infection Trigger"],
      clinical: ["Recurrent Gross Hematuria", "Synpharyngitic Hematuria"],
      diagnosis: ["Biopsy", "Mesangial IgA Deposits (IF)"],
      treatment: ["ACE inhibitors", "ARBs", "Steroids"]
    }
  },
  {
    id: "renal17",
    name: "Alport Syndrome",
    etiology: ["Genetic mutations in genes encoding type IV collagen (COL4A3, COL4A4, COL4A5)."],
    pathogenesis: "X-linked form (85%) is due to mutations in COL4A5. Autosomal recessive/dominant forms are due to mutations in COL4A3 or COL4A4. Defective type IV collagen leads to an abnormal GBM that is susceptible to splitting and breakdown, resulting in progressive glomerulosclerosis, interstitial fibrosis, and renal failure. The same collagen chains are present in the cochlea and lens of the eye.",
    morphology: "Light Microscopy (LM): Early on, glomeruli may be normal. Later, shows glomerulosclerosis and interstitial fibrosis with foam cells. Immunofluorescence (IF): Negative. Electron Microscopy (EM): The pathognomonic finding is alternating thickening and thinning of the GBM with splitting and lamination of the lamina densa, creating a 'basket-weave' appearance.",
    clinicalFeatures: "Triad of: 1) Hematuria progressing to chronic renal failure, 2) Sensorineural hearing loss, and 3) Ocular abnormalities (e.g., anterior lenticonus - conical protrusion of the lens, perimacular flecks). Males with X-linked disease are more severely affected and progress to ESRD in adolescence or early adulthood.",
    diagnosis: "Based on family history, clinical triad, and renal biopsy showing characteristic EM findings. Genetic testing is confirmatory.",
    treatment: "No cure. Treatment is supportive, focused on slowing progression with ACE inhibitors or ARBs to control blood pressure and proteinuria. Hearing aids for hearing loss. Renal transplantation is effective for ESRD.",
    management: "Regular monitoring of renal function, hearing, and vision. Genetic counseling for the family.",
    prognosis: "Progressive disease leading to ESRD, typically by age 30 in males with X-linked disease.",
    notes: "The pathognomonic finding is a 'basket-weave' appearance of the GBM on electron microscopy.",
    filters: {
      etiology: ["Type IV Collagen Mutation", "X-linked", "Genetic"],
      clinical: ["Hematuria", "Deafness", "Ocular Defects", "Renal Failure"],
      diagnosis: ["EM Basket-Weave", "Genetic Testing", "Family History"],
      treatment: ["ACE inhibitors", "Supportive Care", "Renal Transplant"]
    }
  },
  {
    id: "renal18",
    name: "Thin Basement Membrane Disease",
    etiology: ["Mutations in COL4A3 or COL4A4 genes (same as autosomal Alport syndrome)."],
    pathogenesis: "Also known as benign familial hematuria. It is a heterozygous carrier state for autosomal recessive Alport syndrome. The mutation results in a structurally sound but abnormally thin glomerular basement membrane.",
    morphology: "Light Microscopy (LM): Glomeruli appear normal. Immunofluorescence (IF): Negative. Electron Microscopy (EM): The diagnostic finding is diffuse, uniform thinning of the GBM to 150-250 nm (normal is 300-400 nm).",
    clinicalFeatures: "Presents with persistent or intermittent microscopic hematuria. Proteinuria is absent or minimal, and renal function and blood pressure are normal. Often discovered incidentally on routine urinalysis. There is no hearing loss or ocular defects.",
    diagnosis: "Renal biopsy with EM is definitive. A strong family history of hematuria is common.",
    treatment: "No treatment is required.",
    management: "Reassurance of the benign nature of the condition. It is important to differentiate it from early Alport syndrome or IgA nephropathy.",
    prognosis: "Excellent. The vast majority of patients have a normal life expectancy with no progression to renal failure.",
    notes: "A common cause of asymptomatic hematuria with an excellent prognosis, diagnosed by diffuse thinning of the GBM on EM.",
    filters: {
      etiology: ["Type IV Collagen Mutation", "Genetic", "Familial"],
      clinical: ["Asymptomatic Microscopic Hematuria"],
      diagnosis: ["EM Thin GBM", "Normal Renal Function"],
      treatment: ["No Treatment", "Reassurance"]
    }
  },
  {
    id: "renal19",
    name: "Membranoproliferative Glomerulonephritis (MPGN)",
    etiology: ["Immune-complex mediated (Hepatitis C/B, lupus, endocarditis)", "Complement-mediated (C3 glomerulopathy)"],
    pathogenesis: "A pattern of glomerular injury caused by the deposition of immune complexes or by dysregulation of the alternative complement pathway. This triggers mesangial and endothelial cell proliferation and infiltration of inflammatory cells. The glomerulus remodels by synthesizing new basement membrane, leading to a 'tram-track' appearance.",
    morphology: "Light Microscopy (LM): Large, hypercellular glomeruli with lobular accentuation. The key feature is thickening and splitting of the GBM, creating a 'tram-track' or double-contour appearance on silver or PAS stains. Immunofluorescence (IF): Varies by cause. Immune-complex MPGN shows granular IgG and C3. C3 glomerulopathy shows dominant C3 deposition. Electron Microscopy (EM): Subendothelial deposits and interposition of mesangial cell processes into the capillary wall are characteristic.",
    clinicalFeatures: "Presents with features of both nephrotic and nephritic syndromes (proteinuria, hematuria, hypertension, edema). Most common in adolescents and young adults.",
    diagnosis: "Renal biopsy is required. Serologic workup for underlying causes (Hepatitis C, lupus, complement factors) is essential.",
    treatment: "Treat the underlying cause if identified (e.g., antiviral therapy for HCV). Immunosuppression with steroids and other agents may be used for idiopathic cases. Eculizumab (complement inhibitor) may be used for C3 glomerulopathy.",
    management: "Control of blood pressure and proteinuria with ACE inhibitors/ARBs.",
    prognosis: "Generally poor, with many patients progressing to ESRD over 10-15 years.",
    notes: "The histologic hallmark of MPGN is the 'tram-track' appearance of the glomerular basement membrane.",
    filters: {
      etiology: ["Hepatitis C", "Lupus", "Complement Dysregulation"],
      clinical: ["Nephritic-Nephrotic Picture", "Hematuria", "Proteinuria"],
      diagnosis: ["Biopsy", "Tram-Track GBM", "Subendothelial Deposits"],
      treatment: ["Treat Underlying Cause", "Immunosuppression", "Eculizumab"]
    }
  },
  {
    id: "renal20",
    name: "Acute Tubular Injury/Necrosis (ATI/ATN)",
    etiology: ["Ischemic: Hypotension, shock, sepsis.", "Nephrotoxic: Aminoglycosides, contrast dye, myoglobin (rhabdomyolysis), hemoglobin, heavy metals (lead), ethylene glycol."],
    pathogenesis: "The most common cause of acute kidney injury (AKI) in hospitalized patients. Ischemic ATI involves tubular cell injury and death, particularly in susceptible segments like the proximal tubule and the thick ascending limb, due to hypoxia. Injured cells detach from the basement membrane, slough into the tubular lumen causing obstruction, and leak fluid back into the interstitium, leading to a rapid fall in GFR. Nephrotoxic ATI involves direct toxic damage to tubular cells.",
    morphology: "Ischemic: Patchy necrosis of tubules, especially proximal straight tubules and thick ascending limbs. Lumina contain granular, eosinophilic 'muddy brown' casts of sloughed cells. Interstitial edema is present. Nephrotoxic: More extensive necrosis, primarily of the proximal convoluted tubules.",
    clinicalFeatures: "Acute kidney injury. Initiation phase: inciting event. Maintenance phase (1-3 weeks): oliguria, uremia, fluid overload, electrolyte abnormalities (hyperkalemia, metabolic acidosis). Recovery phase: polyuria, as regenerating tubules cannot concentrate urine effectively, followed by gradual return of renal function.",
    diagnosis: "Clinical setting of AKI with a rising creatinine. Urinalysis shows muddy brown granular casts, renal tubular epithelial cells, and a fractional excretion of sodium (FENa) >2%.",
    treatment: "Supportive care. Remove the offending agent if toxic. Maintain fluid and electrolyte balance. Dialysis may be required for severe uremia, hyperkalemia, acidosis, or fluid overload.",
    management: "Avoidance of further renal insults (e.g., nephrotoxic drugs, hypotension).",
    prognosis: "Potentially reversible. Tubular epithelium has a remarkable capacity for regeneration. Prognosis depends on the underlying cause and the patient's overall health. Mortality is high (up to 50%) in septic or multi-organ failure patients.",
    notes: "The presence of muddy brown granular casts in the urine is pathognomonic for ATN.",
    filters: {
      etiology: ["Ischemia", "Hypotension", "Sepsis", "Nephrotoxins", "Contrast Dye"],
      clinical: ["Acute Kidney Injury", "Oliguria", "Hyperkalemia"],
      diagnosis: ["Muddy Brown Casts", "High FENa", "Rising Creatinine"],
      treatment: ["Supportive Care", "Dialysis"]
    }
  },
  {
    id: "renal21",
    name: "Acute Interstitial Nephritis (AIN)",
    etiology: ["Drugs (70%): Penicillins, NSAIDs, PPIs, diuretics, sulfonamides.", "Infections: Legionella, CMV.", "Systemic autoimmune diseases: Sarcoidosis, lupus."],
    pathogenesis: "A hypersensitivity reaction to an inciting agent, most commonly a drug. It is a T-cell mediated (Type IV) hypersensitivity reaction. Drugs may act as haptens, binding to tubular components and becoming immunogenic, leading to an inflammatory infiltrate in the renal interstitium.",
    morphology: "Gross: Kidneys may be swollen and pale. Microscopic: The hallmark is interstitial edema and a prominent inflammatory infiltrate composed of lymphocytes, macrophages, plasma cells, and often eosinophils. Tubulitis (lymphocytes infiltrating tubular epithelium) is common. Glomeruli and blood vessels are typically normal.",
    clinicalFeatures: "Classic triad (occurs in only 10-15% of patients): fever, rash, and eosinophilia, occurring about 2 weeks after starting a new drug. Presents with acute renal failure. Urinalysis may show white blood cells (WBCs), WBC casts, and sometimes eosinophiluria.",
    diagnosis: "Clinical suspicion in a patient with AKI after exposure to a new drug. Eosinophilia and eosinophiluria are suggestive but not specific. Renal biopsy is the gold standard for diagnosis.",
    treatment: "Withdrawal of the offending drug is the most important step. A course of corticosteroids may be used if renal function does not improve after stopping the drug.",
    management: "Supportive care for AKI.",
    prognosis: "Good if the offending agent is removed promptly. Most patients recover renal function, but some may have residual chronic kidney disease.",
    notes: "The classic triad for drug-induced AIN is fever, rash, and eosinophilia, but it is rarely seen in full.",
    filters: {
      etiology: ["Drugs", "NSAIDs", "Antibiotics", "PPIs", "Hypersensitivity"],
      clinical: ["Fever", "Rash", "Eosinophilia", "Acute Kidney Injury"],
      diagnosis: ["Biopsy", "Eosinophiluria", "WBC Casts"],
      treatment: ["Stop Offending Drug", "Corticosteroids"]
    }
  },
  {
    id: "renal22",
    name: "Acute Pyelonephritis",
    etiology: ["Bacterial infection, most commonly E. coli.", "Other pathogens: Klebsiella, Proteus, Enterococcus."],
    pathogenesis: "Infection of the kidney parenchyma and renal pelvis. The most common route is an ascending infection from the lower urinary tract (e.g., cystitis). Vesicoureteral reflux (VUR) is a major predisposing factor. Hematogenous spread can also occur, but is less common.",
    morphology: "Gross: Kidneys may be enlarged. Discrete, yellowish, raised abscesses may be visible on the cortical surface. Cut section shows linear streaks of pus in the medulla and cortex. Microscopic: The hallmark is neutrophilic infiltration within the renal interstitium and tubules. Neutrophil casts (WBC casts) in the urine are formed from neutrophils within the tubular lumina.",
    clinicalFeatures: "Systemic signs of infection: high fever, chills, malaise. Localizing signs: flank pain or costovertebral angle (CVA) tenderness. Symptoms of cystitis may also be present (dysuria, frequency, urgency).",
    diagnosis: "Clinical presentation combined with urinalysis showing pyuria (WBCs), bacteriuria, and WBC casts. Urine culture confirms the pathogen.",
    treatment: "Antibiotics (e.g., fluoroquinolones, cephalosporins) for 7-14 days. Hospitalization and IV antibiotics may be needed for severe cases.",
    management: "Imaging (ultrasound or CT) to rule out obstruction or abscess if the patient does not improve with antibiotics.",
    prognosis: "Excellent with prompt antibiotic treatment. Complications include papillary necrosis, perinephric abscess, and sepsis.",
    notes: "The presence of white blood cell (WBC) casts in the urine is pathognomonic for pyelonephritis, as it indicates inflammation within the kidney tubules.",
    filters: {
      etiology: ["E. coli", "Ascending Infection", "VUR"],
      clinical: ["Fever", "Chills", "Flank Pain", "CVA Tenderness"],
      diagnosis: ["WBC Casts", "Pyuria", "Urine Culture"],
      treatment: ["Antibiotics"]
    }
  },
  {
    id: "renal23",
    name: "Chronic Pyelonephritis",
    etiology: ["Recurrent or persistent bacterial infections, often superimposed on urinary tract obstruction or vesicoureteral reflux (VUR)."],
    pathogenesis: "A chronic tubulointerstitial disease characterized by irregular, coarse scarring of the kidney and deformity of the pelvicalyceal system. Reflux Nephropathy: The most common cause, where chronic VUR allows infected urine to reach the kidney, leading to recurrent inflammation and scarring, particularly at the upper and lower poles. Chronic Obstructive Pyelonephritis: Obstruction predisposes to infection and high-pressure backflow, leading to diffuse scarring.",
    morphology: "Gross: Kidneys are asymmetrically scarred and shrunken. Broad, U-shaped cortical scars overlying blunted, dilated calyces are characteristic, especially at the poles in reflux nephropathy. Microscopic: Patchy interstitial fibrosis and a chronic inflammatory infiltrate (lymphocytes, plasma cells). A key feature is 'thyroidization' of the kidney, where atrophic tubules are filled with eosinophilic, colloid-like casts, resembling thyroid follicles.",
    clinicalFeatures: "Often insidious onset. May present with gradual onset of renal insufficiency, hypertension, or recurrent UTIs. Polyuria and nocturia may occur due to tubular dysfunction.",
    diagnosis: "Imaging (ultrasound or voiding cystourethrogram) showing characteristic scarring and calyceal deformities.",
    treatment: "No specific treatment to reverse scarring. Management focuses on preventing further damage by correcting underlying obstruction or reflux (if possible) and treating infections promptly.",
    management: "Long-term monitoring of blood pressure and renal function.",
    prognosis: "Can be a significant cause of chronic kidney disease, sometimes progressing to ESRD.",
    notes: "Characterized by coarse, U-shaped cortical scars and 'thyroidization' of tubules on histology.",
    filters: {
      etiology: ["Recurrent UTIs", "Vesicoureteral Reflux", "Obstruction"],
      clinical: ["Hypertension", "Progressive CKD", "Insidious Onset"],
      diagnosis: ["Cortical Scarring", "Blunted Calyces", "Thyroidization"],
      treatment: ["Correct Obstruction", "Treat Infections"]
    }
  },
  {
    id: "renal24",
    name: "Analgesic Nephropathy",
    etiology: ["Chronic, heavy consumption of analgesic mixtures, classically containing phenacetin.", "Modern cases linked to long-term, high-dose use of NSAIDs, often in combination with acetaminophen."],
    pathogenesis: "A form of chronic interstitial nephritis. The primary injury is papillary necrosis, followed by secondary cortical tubulointerstitial nephritis. Analgesics, particularly phenacetin and NSAIDs, are concentrated in the medullary interstitium. They cause injury by inhibiting prostaglandins (leading to medullary ischemia) and through direct oxidative damage, resulting in necrosis of the renal papillae.",
    morphology: "Gross: The earliest change is papillary necrosis, where the papillae appear yellow-brown and necrotic. The papillae may slough off and be excreted. Over time, the overlying cortex becomes scarred and atrophic. Microscopic: Coagulative necrosis of the renal papillae, with surrounding chronic interstitial nephritis in the cortex.",
    clinicalFeatures: "Insidious onset of chronic renal failure. Hematuria, sterile pyuria, and flank pain can occur when a papilla sloughs. Hypertension is common. Patients are at increased risk for urothelial carcinoma of the renal pelvis or bladder.",
    diagnosis: "History of heavy analgesic use. Imaging (CT) may show shrunken, scarred kidneys with papillary calcifications.",
    treatment: "Cessation of analgesic abuse is the most important step. Supportive management of chronic kidney disease.",
    management: "Screening for urothelial carcinoma.",
    prognosis: "Renal function may stabilize or even improve if analgesics are stopped early. Continued use leads to ESRD.",
    notes: "The primary lesion is papillary necrosis, which leads to chronic tubulointerstitial nephritis. Associated with an increased risk of urothelial carcinoma.",
    filters: {
      etiology: ["Analgesic Abuse", "Phenacetin", "NSAIDs"],
      clinical: ["Chronic Renal Failure", "Papillary Necrosis", "Hematuria"],
      diagnosis: ["History of Abuse", "Papillary Calcification (CT)"],
      treatment: ["Stop Analgesics", "Supportive Care"]
    }
  },
  {
    id: "renal25",
    name: "Multiple Myeloma (Cast Nephropathy)",
    etiology: ["Multiple myeloma, a plasma cell malignancy."],
    pathogenesis: "Kidney injury in multiple myeloma is multifactorial. The most specific lesion is 'myeloma kidney' or cast nephropathy. Malignant plasma cells produce vast amounts of monoclonal immunoglobulin light chains (Bence-Jones proteins). These light chains are filtered by the glomerulus and can be directly toxic to tubular cells. In the distal tubules, they combine with Tamm-Horsfall protein to form large, dense, obstructing casts, leading to tubular obstruction and a surrounding inflammatory reaction.",
    morphology: "Microscopic: The pathognomonic finding is the presence of numerous, large, glassy, fractured-appearing casts in the distal convoluted and collecting tubules. These casts are eosinophilic and often surrounded by a giant cell reaction. Interstitial fibrosis and inflammation are also present.",
    clinicalFeatures: "Presents with acute or chronic renal failure. Other features of multiple myeloma are often present: bone pain, hypercalcemia, anemia. Proteinuria is present, but standard urine dipsticks (which detect albumin) may be negative because the proteinuria is composed of light chains, not albumin.",
    diagnosis: "Diagnosis of multiple myeloma via serum/urine protein electrophoresis (M-spike), free light chain assay, and bone marrow biopsy. Renal biopsy confirms cast nephropathy.",
    treatment: "Treatment is directed at the underlying myeloma with chemotherapy (e.g., bortezomib, lenalidomide) to reduce the production of light chains. Vigorous hydration is crucial. Plasmapheresis may be used to remove light chains.",
    management: "Correction of hypercalcemia and hyperuricemia.",
    prognosis: "Renal failure is a major cause of morbidity and mortality in multiple myeloma. Prognosis depends on the response of the myeloma to chemotherapy.",
    notes: "The key lesion is cast nephropathy, caused by filtered Bence-Jones proteins forming obstructive casts in the distal tubules.",
    filters: {
      etiology: ["Multiple Myeloma", "Bence-Jones Proteins", "Light Chains"],
      clinical: ["Renal Failure", "Bone Pain", "Hypercalcemia"],
      diagnosis: ["M-Spike", "Fractured Casts on Biopsy"],
      treatment: ["Chemotherapy", "Hydration", "Plasmapheresis"]
    }
  },
  {
    id: "renal26",
    name: "Benign Nephrosclerosis",
    etiology: ["Chronic hypertension", "Aging"],
    pathogenesis: "The term for the renal changes associated with long-standing benign hypertension. Chronic high blood pressure leads to hyaline arteriolosclerosis, a thickening and hyalinization of the walls of small arteries and arterioles. This narrows the vessel lumens, causing chronic ischemia of the kidney parenchyma, which results in glomerulosclerosis and tubulointerstitial fibrosis.",
    morphology: "Gross: Kidneys are symmetrically atrophic and have a fine, granular cortical surface ('grain leather' appearance). Microscopic: The key finding is hyaline arteriolosclerosis of afferent arterioles and interlobular arteries. This is seen as a homogeneous, pink, glassy thickening of the vessel walls. Patchy ischemic changes include glomerular sclerosis, tubular atrophy, and interstitial fibrosis.",
    clinicalFeatures: "Usually asymptomatic. May present with mild proteinuria and a slow, progressive decline in renal function over many years. The degree of renal impairment often parallels the severity and duration of hypertension.",
    diagnosis: "A clinical diagnosis in a patient with long-standing hypertension and slowly progressive chronic kidney disease, after other causes have been excluded.",
    treatment: "Strict control of blood pressure is the mainstay of therapy to slow the progression of renal damage.",
    management: "Monitoring of blood pressure, proteinuria, and GFR.",
    prognosis: "Generally slow progression. Only a minority of patients develop clinically significant renal failure.",
    notes: "The characteristic histologic lesion is hyaline arteriolosclerosis, leading to a granular cortical surface.",
    filters: {
      etiology: ["Chronic Hypertension", "Aging"],
      clinical: ["Slowly Progressive CKD", "Mild Proteinuria"],
      diagnosis: ["Clinical Diagnosis", "Hyaline Arteriolosclerosis"],
      treatment: ["Blood Pressure Control"]
    }
  },
  {
    id: "renal27",
    name: "Malignant Hypertension / Malignant Nephrosclerosis",
    etiology: ["Pre-existing benign hypertension", "Underlying renal disease", "Scleroderma"],
    pathogenesis: "A medical emergency defined by severe hypertension (diastolic > 120-130 mmHg) accompanied by evidence of acute end-organ damage (e.g., renal failure, encephalopathy, papilledema). The initial event is vascular injury from the severe hypertension. This leads to increased permeability, fibrinoid necrosis of arterioles, and activation of the coagulation cascade. The resulting ischemia stimulates a marked activation of the renin-angiotensin system, creating a vicious cycle of worsening hypertension and vascular injury.",
    morphology: "Gross: Kidneys may be normal-sized or shrunken, with small, petechial 'flea-bitten' hemorrhages on the cortical surface. Microscopic: Two key findings: 1) Fibrinoid necrosis of arterioles, where the vessel walls are smudgy and eosinophilic due to plasma protein insudation and necrosis. 2) Hyperplastic arteriolosclerosis ('onion-skinning'), which is a concentric, laminated thickening of arteriolar walls due to proliferation of smooth muscle cells.",
    clinicalFeatures: "Presents with diastolic BP > 120 mmHg, papilledema, encephalopathy (headache, confusion, visual disturbances), cardiovascular abnormalities, and acute renal failure.",
    diagnosis: "Clinical presentation of severe hypertension with end-organ damage.",
    treatment: "Urgent but controlled lowering of blood pressure with IV antihypertensive agents (e.g., labetalol, nicardipine). Overly rapid reduction can cause cerebral or myocardial ischemia.",
    management: "Intensive care unit monitoring.",
    prognosis: "Poor without treatment, with >90% mortality at 1 year. With aggressive antihypertensive therapy, the 5-year survival rate is now >50%.",
    notes: "A hypertensive emergency characterized by fibrinoid necrosis and 'onion-skin' hyperplastic arteriolosclerosis.",
    filters: {
      etiology: ["Severe Hypertension"],
      clinical: ["Hypertensive Emergency", "Papilledema", "Acute Renal Failure"],
      diagnosis: ["Fibrinoid Necrosis", "Onion-Skinning"],
      treatment: ["Urgent BP Lowering"]
    }
  },
  {
    id: "renal28",
    name: "Renal Artery Stenosis",
    etiology: ["Atherosclerosis (90%): Affects older men, usually at the origin of the renal artery.", "Fibromuscular dysplasia (FMD) (10%): Affects younger women, involves the distal two-thirds of the renal artery."],
    pathogenesis: "Narrowing of one or both renal arteries leads to decreased renal perfusion. The affected kidney perceives this as systemic hypotension and activates the renin-angiotensin-aldosterone system (RAAS). The resulting high levels of angiotensin II and aldosterone cause severe systemic hypertension (renovascular hypertension) and also promote fibrosis in the contralateral, non-stenotic kidney. The stenotic kidney itself undergoes ischemic atrophy.",
    morphology: "The stenotic kidney is small and atrophic with crowded glomeruli and fibrotic tubules ('ischemic nephropathy'). The contralateral kidney shows changes of hypertensive nephrosclerosis due to the high systemic blood pressure.",
    clinicalFeatures: "Resistant hypertension, often of abrupt onset or worsening. A bruit may be heard over the abdomen or flank. A sudden, significant increase in creatinine after starting an ACE inhibitor is highly suggestive, as these drugs block the angiotensin II needed to maintain GFR in the stenotic kidney.",
    diagnosis: "Doppler ultrasound, CT angiography, or MR angiography are non-invasive screening tests. Renal arteriography is the gold standard for diagnosis.",
    treatment: "Medical management with antihypertensives. Revascularization with angioplasty (with or without stenting) or surgical bypass is considered for FMD or for atherosclerotic disease with uncontrolled hypertension or declining renal function.",
    management: "ACE inhibitors are effective for the hypertension but can precipitate acute renal failure and must be used with extreme caution.",
    prognosis: "Good for FMD after angioplasty. For atherosclerotic disease, the benefit of revascularization over medical therapy alone is controversial.",
    notes: "A classic clue is the onset of acute renal failure after starting an ACE inhibitor.",
    filters: {
      etiology: ["Atherosclerosis", "Fibromuscular Dysplasia"],
      clinical: ["Resistant Hypertension", "Abdominal Bruit", "AKI with ACE inhibitor"],
      diagnosis: ["Doppler Ultrasound", "CTA/MRA", "Arteriography"],
      treatment: ["Angioplasty", "Stenting", "Medical Management"]
    }
  },
  {
    id: "renal29",
    name: "Thrombotic Microangiopathies (TMA)",
    etiology: ["Shiga toxin-producing E. coli (STEC) HUS", "Atypical HUS (complement mutations)", "TTP (ADAMTS13 deficiency)", "Drugs, malignancy, pregnancy (HELLP syndrome)"],
    pathogenesis: "A group of disorders characterized by microvascular thrombosis, microangiopathic hemolytic anemia (MAHA), and thrombocytopenia. Endothelial cell injury is the central event. In STEC-HUS, Shiga toxin damages endothelial cells. In TTP, deficiency of the ADAMTS13 enzyme prevents cleavage of ultra-large von Willebrand factor multimers, which leads to platelet aggregation and thrombosis. The resulting thrombi in small vessels cause mechanical shearing of red blood cells (schistocytes) and organ ischemia, particularly in the kidney and brain.",
    morphology: "Gross: Kidneys may show petechial hemorrhages or cortical necrosis. Microscopic: The characteristic lesion is thrombosis within glomerular capillaries and arterioles. The vessel walls may be thickened and show fibrinoid necrosis. Glomeruli appear bloodless and congested with fragmented red cells.",
    clinicalFeatures: "Classic pentad (more common in TTP): MAHA, thrombocytopenia, fever, renal failure, and neurologic symptoms. HUS typically presents with the triad of MAHA, thrombocytopenia, and AKI, often following an episode of bloody diarrhea (in STEC-HUS).",
    diagnosis: "Peripheral blood smear showing schistocytes (fragmented RBCs). Coombs test is negative. Elevated LDH and low haptoglobin confirm hemolysis. Low platelet count. ADAMTS13 activity level is measured to diagnose TTP.",
    treatment: "TTP is a medical emergency treated with plasmapheresis (plasma exchange) to remove autoantibodies and replenish ADAMTS13. STEC-HUS is treated supportively; antibiotics and anti-motility agents are contraindicated. Atypical HUS is treated with complement inhibitors like eculizumab.",
    management: "Supportive care for renal failure, including dialysis.",
    prognosis: "Untreated TTP is >90% fatal. With plasmapheresis, survival is >80%. Prognosis for HUS is generally better, but a subset develop ESRD.",
    notes: "The key pathologic process is widespread formation of microthrombi, leading to schistocytes on the peripheral smear.",
    filters: {
      etiology: ["Shiga Toxin", "ADAMTS13 Deficiency", "Complement Mutation"],
      clinical: ["MAHA", "Thrombocytopenia", "AKI", "Schistocytes"],
      diagnosis: ["Peripheral Smear", "ADAMTS13 Assay"],
      treatment: ["Plasmapheresis (TTP)", "Eculizumab (aHUS)", "Supportive (HUS)"]
    }
  },
  {
    id: "renal30",
    name: "Nephrolithiasis (Kidney Stones)",
    etiology: ["Calcium Oxalate/Phosphate (70-80%)", "Struvite (Magnesium Ammonium Phosphate) (10-15%)", "Uric Acid (5-10%)", "Cystine (1-2%)"],
    pathogenesis: "Formation of stones within the urinary tract, most commonly in the kidney. The key factor is supersaturation of the urine with stone-forming constituents. Low urine volume, abnormal pH, and a lack of inhibitors (like citrate) promote crystal formation, aggregation, and growth. Calcium stones are associated with hypercalciuria. Struvite stones form in the presence of urea-splitting bacteria (e.g., Proteus) that create an alkaline urine. Uric acid stones form in acidic urine. Cystine stones result from a genetic defect in amino acid transport.",
    morphology: "Stones are unilateral in 80% of cases. They are most often found in the renal pelvis, calyces, or bladder. They can cause obstruction and hydronephrosis. The stones have characteristic appearances (e.g., calcium oxalate are spiky and dark; struvite form large 'staghorn' calculi).",
    clinicalFeatures: "Severe, colicky flank pain (renal colic) that radiates to the groin as the stone passes down the ureter. Gross or microscopic hematuria. Nausea and vomiting are common. Struvite stones may present as recurrent UTIs.",
    diagnosis: "Non-contrast helical CT scan is the gold standard imaging modality. Ultrasound can detect stones and hydronephrosis. Urinalysis shows hematuria and may reveal characteristic crystals.",
    treatment: "Small stones (<5 mm) usually pass spontaneously with hydration and pain management. Larger stones or those causing obstruction may require medical expulsive therapy (e.g., tamsulosin), lithotripsy (ESWL), ureteroscopy, or percutaneous nephrolithotomy.",
    management: "Metabolic workup to identify risk factors. Prevention involves high fluid intake and dietary modifications. Thiazide diuretics for hypercalciuria.",
    prognosis: "Recurrence is common, affecting about 50% of patients within 5 years.",
    notes: "Struvite stones are associated with urea-splitting organisms like Proteus and can form large staghorn calculi that fill the entire renal pelvis.",
    filters: {
      etiology: ["Supersaturation", "Hypercalciuria", "Alkaline/Acidic Urine", "Infection"],
      clinical: ["Renal Colic", "Flank Pain", "Hematuria"],
      diagnosis: ["Non-contrast CT", "Ultrasound", "Urinalysis"],
      treatment: ["Hydration", "Lithotripsy", "Ureteroscopy"]
    }
  },

  {
    id: "renal31",
    name: "Renal Oncocytoma",
    etiology: ["Sporadic", "Arises from intercalated cells of collecting ducts."],
    pathogenesis: "A benign epithelial tumor of the kidney. It is thought to arise from the intercalated cells of the collecting ducts. Characterized by numerous mitochondrial genetic alterations.",
    morphology: "Gross: Well-circumscribed, encapsulated, mahogany-brown tumor, often with a central stellate scar. It does not invade the renal capsule or vein. Microscopic: Composed of large, uniform, polygonal cells with abundant, intensely granular, eosinophilic cytoplasm (due to a vast number of mitochondria). The cells are arranged in nests or acini. There is no significant atypia or necrosis.",
    clinicalFeatures: "Often asymptomatic and discovered incidentally on imaging. May present with the classic triad of flank pain, hematuria, and a palpable mass, similar to RCC.",
    diagnosis: "Imaging (CT/MRI) can suggest the diagnosis, but it cannot be reliably distinguished from malignant RCC preoperatively. Definitive diagnosis is made by histologic examination of the resected tumor.",
    treatment: "Partial or radical nephrectomy, as it cannot be reliably differentiated from RCC before removal. Observation may be an option for small, classic-appearing lesions in elderly or comorbid patients.",
    management: "Post-operative follow-up is generally not required as it is a benign entity.",
    prognosis: "Excellent. It is a benign tumor with no metastatic potential.",
    notes: "A benign tumor characterized by abundant eosinophilic cytoplasm packed with mitochondria and often a central stellate scar on gross examination.",
    filters: {
      etiology: ["Sporadic", "Intercalated Cells"],
      clinical: ["Asymptomatic Mass", "Hematuria", "Flank Pain"],
      diagnosis: ["Biopsy", "Eosinophilic Cells", "Central Scar"],
      treatment: ["Nephrectomy"]
    }
  },
  {
    id: "renal32",
    name: "Angiomyolipoma (AML)",
    etiology: ["Sporadic (most common)", "Associated with Tuberous Sclerosis Complex (TSC)"],
    pathogenesis: "A benign mesenchymal tumor composed of three tissue types: blood vessels (angio), smooth muscle (myo), and adipose tissue (lipoma). Tumors associated with TSC are due to mutations in the TSC1 or TSC2 tumor suppressor genes, leading to constitutive activation of the mTOR pathway and uncontrolled cell growth.",
    morphology: "Gross: Well-circumscribed but non-encapsulated tumor, often with a yellowish appearance due to fat. Microscopic: A variable mixture of thick-walled, poorly formed blood vessels, spindle-shaped smooth muscle cells, and mature adipose tissue.",
    clinicalFeatures: "Often asymptomatic. Can present with flank pain or hematuria. The major risk is spontaneous retroperitoneal hemorrhage (Wunderlich syndrome) due to rupture of the weak-walled aneurysmal vessels within the tumor, which can be life-threatening.",
    diagnosis: "CT scan is diagnostic, showing a renal mass with macroscopic fat density (-10 Hounsfield units or lower).",
    treatment: "Observation for small (<4 cm), asymptomatic lesions. For larger or symptomatic tumors, selective arterial embolization or partial nephrectomy (nephron-sparing surgery) is preferred. mTOR inhibitors (e.g., everolimus) are effective for TSC-associated AMLs.",
    management: "Surveillance imaging to monitor for growth.",
    prognosis: "Benign tumor with no metastatic potential, but risk of life-threatening hemorrhage.",
    notes: "The presence of fat within a renal mass on CT is virtually diagnostic of an angiomyolipoma.",
    filters: {
      etiology: ["Tuberous Sclerosis", "Sporadic", "mTOR pathway"],
      clinical: ["Asymptomatic", "Spontaneous Hemorrhage", "Flank Pain"],
      diagnosis: ["CT Scan", "Fat-containing Mass"],
      treatment: ["Observation", "Embolization", "mTOR inhibitors"]
    }
  },
  {
    id: "renal33",
    name: "Clear Cell Renal Cell Carcinoma (ccRCC)",
    etiology: ["Sporadic (most common)", "Associated with von Hippel-Lindau (VHL) syndrome", "Smoking", "Obesity", "Hypertension"],
    pathogenesis: "The most common type of RCC (~75%). Arises from proximal tubular epithelial cells. The vast majority of cases (both sporadic and VHL-associated) involve deletion or mutation of the VHL tumor suppressor gene on chromosome 3p. Loss of VHL protein leads to stabilization of hypoxia-inducible factor (HIF), which promotes cell growth, angiogenesis (via VEGF), and glucose uptake.",
    morphology: "Gross: Typically a solitary, large, spherical, bright yellow-orange mass due to high lipid content. Often has areas of hemorrhage and necrosis. Microscopic: Composed of cells with clear or granular cytoplasm (rich in glycogen and lipids) arranged in solid sheets or nests with a rich network of branching capillaries.",
    clinicalFeatures: "Classic triad (occurs in <10%): hematuria, palpable flank mass, and flank pain. Often detected incidentally on imaging. Can present with paraneoplastic syndromes: polycythemia (ectopic erythropoietin), hypercalcemia (ectopic PTHrP), hypertension (ectopic renin), and Cushing syndrome (ectopic ACTH).",
    diagnosis: "Contrast-enhanced CT or MRI showing a solid, enhancing renal mass. Biopsy or nephrectomy confirms the diagnosis.",
    treatment: "Surgical resection (partial or radical nephrectomy) for localized disease. For metastatic disease, targeted therapy (tyrosine kinase inhibitors like sunitinib, mTOR inhibitors) and immunotherapy (immune checkpoint inhibitors like nivolumab) are the mainstays.",
    management: "Tends to invade the renal vein, which can extend into the IVC and right atrium.",
    prognosis: "Depends on stage and grade. 5-year survival for localized disease is >90%, but for metastatic disease is <15%.",
    notes: "The most common RCC, associated with VHL gene mutations and characterized by clear cells and a rich vascular network.",
    filters: {
      etiology: ["VHL gene mutation", "Smoking", "Obesity"],
      clinical: ["Hematuria", "Flank Mass", "Paraneoplastic Syndromes", "Polycythemia"],
      diagnosis: ["Contrast-enhanced CT", "Clear Cells"],
      treatment: ["Nephrectomy", "Targeted Therapy", "Immunotherapy"]
    }
  },
  {
    id: "renal34",
    name: "Papillary Renal Cell Carcinoma",
    etiology: ["Sporadic", "Hereditary (MET proto-oncogene mutations)"],
    pathogenesis: "The second most common type of RCC (~15%). Arises from proximal or distal tubular epithelium. Characterized by activating mutations in the MET proto-oncogene (encodes a tyrosine kinase receptor for hepatocyte growth factor), leading to cell proliferation. Often associated with trisomy 7 and 17.",
    morphology: "Gross: Typically well-circumscribed and may be multifocal or bilateral. Hemorrhagic and cystic appearance. Microscopic: Characterized by a papillary or tubulopapillary architecture. The papillary fronds have fibrovascular cores and are lined by cuboidal cells. Psammoma bodies and foamy macrophages within the papillary cores are common.",
    clinicalFeatures: "Similar presentation to clear cell RCC (hematuria, flank pain, mass), but generally considered to have a better prognosis when stage-matched.",
    diagnosis: "Contrast-enhanced CT or MRI. Diagnosis confirmed by histology.",
    treatment: "Surgical resection for localized disease. Tends to be less responsive to standard RCC targeted therapies, but MET inhibitors are a promising area of research.",
    management: "Follow-up imaging for recurrence.",
    prognosis: "Generally better than clear cell RCC. Prognosis depends on subtype (Type 1 has a better prognosis than Type 2) and stage.",
    notes: "Characterized by a papillary architecture and often associated with mutations in the MET proto-oncogene.",
    filters: {
      etiology: ["MET mutation", "Trisomy 7/17"],
      clinical: ["Hematuria", "Flank Mass"],
      diagnosis: ["Biopsy", "Papillary Architecture", "Psammoma Bodies"],
      treatment: ["Nephrectomy"]
    }
  },
  {
    id: "renal35",
    name: "Chromophobe Renal Cell Carcinoma",
    etiology: ["Sporadic", "Associated with Birt-Hogg-Dubé syndrome"],
    pathogenesis: "A less common type of RCC (~5%). Arises from the intercalated cells of the collecting ducts. Characterized by multiple chromosome losses and extreme hypodiploidy.",
    morphology: "Gross: Solid, well-circumscribed, tan-brown tumor. Necrosis is uncommon. Microscopic: Composed of large, polygonal cells arranged in solid sheets. The cells have abundant, pale, eosinophilic cytoplasm with a prominent cell membrane ('plant-like' appearance). A key feature is a perinuclear halo of clearing. Hale's colloidal iron stain is positive.",
    clinicalFeatures: "Similar presentation to other RCCs. Often discovered incidentally.",
    diagnosis: "Imaging followed by histologic confirmation. The characteristic perinuclear halo and positive Hale's colloidal iron stain are diagnostic.",
    treatment: "Surgical resection.",
    management: "Follow-up for recurrence.",
    prognosis: "Excellent. Has the best prognosis of the major RCC subtypes, with a very low risk of metastasis.",
    notes: "Characterized by cells with a perinuclear halo and a 'plant-like' appearance, and has an excellent prognosis.",
    filters: {
      etiology: ["Birt-Hogg-Dubé", "Sporadic"],
      clinical: ["Renal Mass"],
      diagnosis: ["Biopsy", "Perinuclear Halo", "Plant-like cells"],
      treatment: ["Nephrectomy"]
    }
  },
  {
    id: "renal36",
    name: "Wilms Tumor (Nephroblastoma)",
    etiology: ["Sporadic (most common)", "Associated with genetic syndromes (WAGR, Denys-Drash, Beckwith-Wiedemann)"],
    pathogenesis: "The most common primary renal tumor of childhood, typically diagnosed between ages 2 and 5. Arises from nephrogenic rests, which are persistent embryonic kidney precursors. Associated with mutations in the WT1 or WT2 tumor suppressor genes on chromosome 11. WT1 is crucial for normal kidney development.",
    morphology: "Gross: Large, solitary, well-circumscribed mass that is soft, homogeneous, and tan-gray. May have areas of hemorrhage, cyst formation, and necrosis. Microscopic: Characterized by a triphasic pattern attempting to recapitulate nephrogenesis: 1) Blastemal cells (small, round, blue cells), 2) Epithelial structures (primitive tubules and glomeruli), and 3) Stromal cells (fibrocytic or myxoid). Anaplasia is an important prognostic factor.",
    clinicalFeatures: "Presents as a large, palpable abdominal mass in a young child, which does not cross the midline. Abdominal pain and hematuria are also common. Hypertension may be present due to renin production.",
    diagnosis: "Abdominal ultrasound followed by CT or MRI to evaluate the extent of the tumor. Diagnosis is usually confirmed after surgical excision.",
    treatment: "A combination of surgery (nephrectomy), chemotherapy, and sometimes radiation therapy. Treatment is highly effective.",
    management: "Staging is crucial for determining therapy intensity.",
    prognosis: "Excellent, with cure rates exceeding 90% with modern multimodal therapy. The presence of anaplasia is associated with a much poorer prognosis.",
    notes: "The most common renal malignancy in children, characterized by a triphasic histology of blastemal, stromal, and epithelial elements.",
    filters: {
      etiology: ["WT1/WT2 mutation", "WAGR syndrome", "Denys-Drash syndrome"],
      clinical: ["Childhood Abdominal Mass", "Hematuria", "Hypertension"],
      diagnosis: ["Ultrasound/CT", "Triphasic Histology"],
      treatment: ["Nephrectomy", "Chemotherapy"]
    }
  },
  {
    id: "renal37",
    name: "Urothelial Carcinoma of the Renal Pelvis",
    etiology: ["Smoking (most important risk factor)", "Occupational exposure (aromatic amines)", "Analgesic nephropathy", "Lynch syndrome"],
    pathogenesis: "A malignant tumor arising from the urothelium (transitional epithelium) lining the renal pelvis. It is much less common than RCC but shares the same risk factors as bladder cancer. Tumors are often multifocal, with a high risk of synchronous or metachronous tumors in the ureter or bladder ('field effect').",
    morphology: "Gross: Can be papillary (exophytic) or flat (sessile). Papillary tumors are more common. Flat lesions (carcinoma in situ) are more aggressive. The tumor often obstructs the pelvicalyceal system, leading to hydronephrosis. Microscopic: Histologically identical to urothelial carcinoma of the bladder, ranging from low-grade to high-grade.",
    clinicalFeatures: "Presents with painless hematuria. Flank pain can occur due to obstruction and hydronephrosis.",
    diagnosis: "CT urography can identify a filling defect in the renal pelvis. Cytology of urine from the affected side may show malignant cells. Ureteroscopy with biopsy is definitive.",
    treatment: "Radical nephroureterectomy (removal of the kidney, ureter, and a cuff of the bladder) is the standard treatment due to the high risk of recurrence in the downstream urinary tract.",
    management: "Lifelong surveillance of the remaining urothelium (especially the bladder) with cystoscopy is required.",
    prognosis: "Depends on the grade and stage (depth of invasion). Prognosis is generally worse than for bladder cancer of the same stage.",
    notes: "Presents with painless hematuria and is strongly associated with smoking. There is a high risk of 'field cancerization' affecting the entire urothelial tract.",
    filters: {
      etiology: ["Smoking", "Analgesic Nephropathy", "Aromatic Amines"],
      clinical: ["Painless Hematuria", "Hydronephrosis"],
      diagnosis: ["CT Urography", "Ureteroscopy", "Biopsy"],
      treatment: ["Nephroureterectomy"]
    }
  },
  {
    id: "renal38",
    name: "Acute Kidney Injury (AKI)",
    etiology: ["Prerenal (decreased perfusion): Hypovolemia, shock, heart failure.", "Intrinsic (damage to kidney structures): ATN, AIN, glomerulonephritis.", "Postrenal (obstruction): BPH, kidney stones, tumors."],
    pathogenesis: "A clinical syndrome defined by an abrupt decline in renal function (hours to days), resulting in the retention of nitrogenous waste products (azotemia) and dysregulation of fluid and electrolyte balance. The pathogenesis depends on the cause (prerenal, intrinsic, or postrenal).",
    morphology: "Depends on the underlying cause. For example, ATN shows tubular necrosis, while AIN shows interstitial inflammation.",
    clinicalFeatures: "Rise in serum creatinine and BUN. Oliguria or anuria may be present, but non-oliguric AKI is also common. Symptoms are often related to the underlying cause or the consequences of renal failure (e.g., fluid overload, uremia, hyperkalemia).",
    diagnosis: "Based on laboratory findings (rising creatinine/BUN). A thorough history, physical exam, urinalysis, and renal ultrasound are used to determine the cause. Fractional excretion of sodium (FENa) helps differentiate prerenal (<1%) from intrinsic ATN (>2%).",
    treatment: "Directed at the underlying cause: restore perfusion in prerenal, relieve obstruction in postrenal, and treat the specific condition in intrinsic. Supportive care is crucial, including fluid management, electrolyte correction, and avoidance of nephrotoxins. Renal replacement therapy (dialysis) may be necessary.",
    management: "Close monitoring of fluid status, electrolytes, and acid-base balance.",
    prognosis: "Variable. Depends on the cause and the patient's comorbidities. Mortality is high, especially in the setting of sepsis or multi-organ failure.",
    notes: "AKI is categorized into prerenal, intrinsic, and postrenal causes, and determining the category is the first step in management.",
    filters: {
      etiology: ["Prerenal", "Intrinsic", "Postrenal"],
      clinical: ["Rising Creatinine", "Azotemia", "Oliguria"],
      diagnosis: ["FENa", "Urinalysis", "Renal Ultrasound"],
      treatment: ["Treat Underlying Cause", "Supportive Care", "Dialysis"]
    }
  },
  {
    id: "renal39",
    name: "Chronic Kidney Disease (CKD)",
    etiology: ["Diabetes Mellitus (most common)", "Hypertension (second most common)", "Glomerulonephritis", "Polycystic kidney disease"],
    pathogenesis: "Defined as the presence of kidney damage or a decreased GFR (<60 mL/min/1.73m²) for at least 3 months. Regardless of the initial insult, CKD progression involves a common pathway of irreversible nephron loss. Surviving nephrons undergo compensatory hypertrophy and hyperfiltration. This adaptive response is ultimately maladaptive, as it leads to increased intraglomerular pressure, causing further glomerulosclerosis and interstitial fibrosis, creating a vicious cycle of nephron destruction.",
    morphology: "Gross: Kidneys are symmetrically shrunken and atrophic with a granular cortical surface. Microscopic: Advanced disease shows diffuse glomerulosclerosis, tubular atrophy, interstitial fibrosis, and chronic inflammation.",
    clinicalFeatures: "Asymptomatic in early stages. As GFR declines, signs and symptoms of uremia develop: fatigue, nausea, pruritus, fluid overload, hypertension, anemia (due to decreased erythropoietin), metabolic acidosis, and mineral and bone disorders (renal osteodystrophy due to hyperphosphatemia, hypocalcemia, and secondary hyperparathyroidism).",
    diagnosis: "Persistent elevation of serum creatinine, estimated GFR <60, and/or markers of kidney damage (e.g., albuminuria) for >3 months.",
    treatment: "Aimed at slowing progression and managing complications. Key interventions include strict blood pressure control (ACEi/ARBs), glycemic control in diabetics, and dietary protein restriction. Management of anemia (EPO-stimulating agents), bone disease (phosphate binders, vitamin D), and acidosis.",
    management: "Preparation for renal replacement therapy (dialysis or transplantation) as the patient approaches end-stage renal disease.",
    prognosis: "Progressive and irreversible. The rate of decline varies depending on the underlying cause and the effectiveness of management.",
    notes: "The two leading causes of CKD in the developed world are diabetes and hypertension.",
    filters: {
      etiology: ["Diabetes", "Hypertension", "Glomerulonephritis"],
      clinical: ["Uremia", "Anemia", "Renal Osteodystrophy", "Fluid Overload"],
      diagnosis: ["Low GFR > 3 months", "Albuminuria"],
      treatment: ["BP Control", "ACE inhibitors", "Manage Complications"]
    }
  },
  {
    id: "renal40",
    name: "Papillary Necrosis",
    etiology: ["POSTCARD: Pyelonephritis, Obstruction, Sickle cell disease, Tuberculosis, Cirrhosis/Chronic alcoholism, Analgesic nephropathy, Renal vein thrombosis, Diabetes mellitus."],
    pathogenesis: "Coagulative necrosis of the renal papillae. The renal medulla and papillae are relatively hypoxic at baseline, making them vulnerable to ischemic injury. The conditions listed in the etiology all compromise the blood supply to the papillae, leading to necrosis.",
    morphology: "Gross: The tips or entire papillae are necrotic, appearing pale gray-white to yellow. The necrotic tissue may slough off. Microscopic: Coagulative necrosis of the papillary tip, with preservation of tubular outlines but loss of nuclei. A neutrophilic infiltrate may be present at the junction of viable and necrotic tissue.",
    clinicalFeatures: "Can be asymptomatic or present with acute renal failure, flank pain, and gross hematuria, especially when a necrotic papilla sloughs off and causes ureteric obstruction.",
    diagnosis: "Clinical suspicion based on risk factors. Urinalysis may show hematuria and pyuria. CT urography may reveal ring shadows or filling defects in the calyces where papillae have sloughed.",
    treatment: "Management of the underlying condition. Supportive care for renal function.",
    management: "Ensure adequate hydration and avoid nephrotoxins, especially NSAIDs.",
    prognosis: "Depends on the underlying cause and the extent of renal damage.",
    notes: "The mnemonic POSTCARD is useful for remembering the causes of papillary necrosis, with analgesic nephropathy and diabetes being classic examples.",
    filters: {
      etiology: ["Analgesics", "Diabetes", "Sickle Cell", "Obstruction"],
      clinical: ["Hematuria", "Flank Pain", "Renal Failure"],
      diagnosis: ["CT Urography", "Ring Shadow"],
      treatment: ["Treat Underlying Cause"]
    }
  },

  {
    id: "renal41",
    name: "Vesicoureteral Reflux (VUR)",
    etiology: ["Primary VUR: Congenital incompetence of the vesicoureteral valve.", "Secondary VUR: Acquired due to high bladder pressure (e.g., posterior urethral valves, neurogenic bladder)."],
    pathogenesis: "Retrograde flow of urine from the bladder into the ureters and potentially the kidneys. In primary VUR, the ureter inserts into the bladder at an abnormal angle with a short intramural tunnel, leading to an incompetent valve. This allows bacteria from the bladder to ascend to the kidney, causing recurrent pyelonephritis and subsequent renal scarring (reflux nephropathy).",
    morphology: "The primary morphologic changes are those of chronic pyelonephritis: coarse, polar renal scars overlying blunted calyces. The ureters and renal pelvis may be dilated.",
    clinicalFeatures: "Often presents in childhood with recurrent febrile urinary tract infections. In older children or adults, may present with hypertension or signs of chronic kidney disease. It is graded from I (mild) to V (severe).",
    diagnosis: "Voiding cystourethrogram (VCUG) is the gold standard for diagnosis and grading. Renal ultrasound can show scarring or hydronephrosis. A DMSA scan is the most sensitive test for detecting renal scars.",
    treatment: "Low-grade VUR (I-II) often resolves spontaneously and is managed with observation or continuous antibiotic prophylaxis to prevent UTIs. High-grade VUR (IV-V) or VUR that doesn't resolve may require surgical correction (ureteral reimplantation).",
    management: "Monitoring for UTIs, blood pressure, and renal function. Prompt treatment of any febrile UTIs.",
    prognosis: "Depends on the grade of reflux and the extent of renal scarring at diagnosis. Low-grade VUR has an excellent prognosis. High-grade VUR can lead to significant CKD.",
    notes: "VUR is a major risk factor for recurrent pyelonephritis and the development of reflux nephropathy, a key cause of renal scarring.",
    filters: {
      etiology: ["Congenital", "Posterior Urethral Valves", "Neurogenic Bladder"],
      clinical: ["Recurrent UTIs", "Febrile UTI in Child", "Hypertension"],
      diagnosis: ["VCUG", "DMSA Scan", "Renal Scarring"],
      treatment: ["Antibiotic Prophylaxis", "Ureteral Reimplantation"]
    }
  },
  {
    id: "renal42",
    name: "Xanthogranulomatous Pyelonephritis",
    etiology: ["Chronic urinary tract obstruction", "Recurrent bacterial infection (E. coli, Proteus)"],
    pathogenesis: "A rare, severe form of chronic pyelonephritis characterized by a destructive inflammatory process that results in the replacement of renal parenchyma with a mass of lipid-laden macrophages (foam cells). It is almost always associated with chronic obstruction and infection.",
    morphology: "Gross: The kidney is typically enlarged and may contain a collection of yellowish, soft nodules, which can be mistaken for renal cell carcinoma. A large staghorn calculus is often present. Microscopic: The key feature is a diffuse infiltrate of large, foamy macrophages mixed with lymphocytes, plasma cells, and neutrophils. Multinucleated giant cells may also be present.",
    clinicalFeatures: "Presents similarly to a renal tumor or severe pyelonephritis, with flank pain, fever, malaise, weight loss, and a palpable flank mass. Patients often have a long history of recurrent UTIs.",
    diagnosis: "CT scan shows a large, non-functioning kidney with a central staghorn calculus and multiple low-density areas that do not enhance significantly, often with extension of inflammation into the perinephric fat. The appearance can mimic a tumor, making preoperative diagnosis difficult.",
    treatment: "Nephrectomy is almost always required for both treatment and definitive diagnosis.",
    management: "Post-operative antibiotic therapy.",
    prognosis: "Excellent after nephrectomy, as it is a benign inflammatory condition.",
    notes: "An inflammatory condition that grossly mimics renal cell carcinoma, characterized by lipid-laden foamy macrophages.",
    filters: {
      etiology: ["Chronic Obstruction", "Chronic Infection", "Proteus"],
      clinical: ["Flank Mass", "Fever", "Recurrent UTIs"],
      diagnosis: ["CT Scan", "Staghorn Calculus", "Foamy Macrophages"],
      treatment: ["Nephrectomy"]
    }
  },
  {
    id: "renal43",
    name: "End-Stage Renal Disease (ESRD)",
    etiology: ["Complication of any progressive chronic kidney disease (e.g., diabetes, hypertension, glomerulonephritis)."],
    pathogenesis: "The final stage of chronic kidney disease (CKD Stage 5), where renal function has declined to the point that the kidneys can no longer support life. Defined as a GFR < 15 mL/min/1.73m² or the need for renal replacement therapy. The kidneys are unable to excrete waste products, maintain fluid and electrolyte balance, or produce essential hormones.",
    morphology: "Gross: End-stage kidneys are typically small, shrunken, and fibrotic. Microscopic: Widespread, end-stage changes including diffuse glomerulosclerosis, severe tubular atrophy, extensive interstitial fibrosis, and arteriosclerosis. The original underlying disease may no longer be identifiable.",
    clinicalFeatures: "Severe signs and symptoms of uremia: profound fatigue, anorexia, nausea, vomiting, metallic taste, pruritus, encephalopathy (asterixis, confusion, coma), pericarditis, and bleeding diathesis. Severe fluid overload, resistant hypertension, life-threatening hyperkalemia, and severe metabolic acidosis are common.",
    diagnosis: "Clinical diagnosis based on GFR < 15 mL/min/1.73m² and the presence of severe uremic symptoms.",
    treatment: "Renal replacement therapy is required for survival. Options include hemodialysis, peritoneal dialysis, or kidney transplantation.",
    management: "Complex multidisciplinary care involving nephrologists, dietitians, social workers, and surgeons to manage the patient's transition to dialysis or transplantation.",
    prognosis: "Fatal without renal replacement therapy. Kidney transplantation offers the best long-term survival and quality of life.",
    notes: "ESRD represents the irreversible loss of kidney function, requiring dialysis or transplantation for patient survival.",
    filters: {
      etiology: ["Progressive CKD", "Diabetes", "Hypertension"],
      clinical: ["Uremia", "Encephalopathy", "Pericarditis", "Hyperkalemia"],
      diagnosis: ["GFR < 15"],
      treatment: ["Dialysis", "Kidney Transplant"]
    }
  },
  {
    id: "renal44",
    name: "Sickle Cell Nephropathy",
    etiology: ["Sickle cell disease (homozygous HbSS) or trait (HbAS)"],
    pathogenesis: "The hypoxic, hypertonic, and acidic environment of the renal medulla promotes sickling of red blood cells. This leads to microvascular occlusion, ischemia, and infarction, particularly affecting the vasa recta. The earliest manifestation is impaired concentrating ability (hyposthenuria). Other complications include papillary necrosis, hematuria, proteinuria (often progressing to FSGS), and chronic kidney disease.",
    morphology: "Patchy papillary necrosis is common. Glomerular changes can include enlargement (glomerulomegaly) and eventually focal segmental glomerulosclerosis (FSGS). Interstitial fibrosis and tubular atrophy develop over time.",
    clinicalFeatures: "Painless hematuria is a common presenting sign. Hyposthenuria (inability to concentrate urine) leads to polyuria and nocturia. Patients are at high risk for papillary necrosis and can develop nephrotic syndrome (due to FSGS) and progressive CKD.",
    diagnosis: "Clinical diagnosis in a patient with known sickle cell disease presenting with renal manifestations. Renal biopsy may be performed to characterize glomerular disease.",
    treatment: "No specific cure. Management is supportive. ACE inhibitors or ARBs are used to treat proteinuria. Hydroxyurea, which increases fetal hemoglobin (HbF), can reduce sickling crises and may slow the progression of nephropathy. Good hydration is essential.",
    management: "Avoidance of dehydration and nephrotoxins. Regular screening for albuminuria.",
    prognosis: "Renal complications are a major source of morbidity in sickle cell disease, and CKD is a common cause of death in adult patients.",
    notes: "The unique environment of the renal medulla promotes sickling, leading to the hallmark early finding of hyposthenuria.",
    filters: {
      etiology: ["Sickle Cell Disease", "Medullary Hypoxia"],
      clinical: ["Hyposthenuria", "Painless Hematuria", "Papillary Necrosis", "FSGS"],
      diagnosis: ["Clinical Context", "Hemoglobin Electrophoresis"],
      treatment: ["Hydration", "Hydroxyurea", "ACE inhibitors"]
    }
  },
  {
    id: "renal45",
    name: "Renal Cortical Necrosis",
    etiology: ["Obstetric complications (abruptio placentae, septic abortion)", "Sepsis (gram-negative)", "Severe shock/ischemia"],
    pathogenesis: "A rare cause of acute kidney injury characterized by widespread ischemic necrosis of the renal cortex, with relative sparing of the medulla. It is caused by a catastrophic event leading to intense vasospasm of cortical blood vessels and/or disseminated intravascular coagulation (DIC) with thrombosis of the glomerular and cortical vasculature.",
    morphology: "Gross: The cortex appears as a pale, well-demarcated rim, sometimes with hemorrhagic speckling. The medulla is typically congested but preserved. Microscopic: Diffuse coagulative necrosis of all elements of the cortex (glomeruli, tubules, interstitium). Thrombosis of small vessels is common.",
    clinicalFeatures: "Presents as sudden, severe, and often irreversible acute kidney injury with anuria. Often occurs in the setting of a known catastrophic event like septic shock or placental abruption.",
    diagnosis: "Clinical suspicion in the appropriate setting. Contrast-enhanced CT may show a lack of cortical enhancement (cortical rim sign). Renal biopsy is diagnostic but often not performed due to patient instability.",
    treatment: "Supportive care for AKI, including dialysis. Treatment of the underlying cause (e.g., sepsis, DIC).",
    management: "Management of the severe complications of anuric renal failure.",
    prognosis: "Extremely poor. Renal function recovery is rare, and most survivors require lifelong dialysis.",
    notes: "A catastrophic condition resulting in irreversible renal failure due to widespread ischemic death of the renal cortex.",
    filters: {
      etiology: ["Abruptio Placentae", "Sepsis", "Shock", "DIC"],
      clinical: ["Anuria", "Irreversible AKI"],
      diagnosis: ["Clinical Context", "CT Cortical Rim Sign"],
      treatment: ["Supportive Care", "Dialysis"]
    }
  },
  {
    id: "renal46",
    name: "Atheroembolic Renal Disease",
    etiology: ["Dislodgement of cholesterol crystals from atherosclerotic plaques, usually in the aorta."],
    pathogenesis: "Often occurs iatrogenically after an aortic procedure (e.g., angiography, surgery) or can occur spontaneously. Cholesterol crystals embolize to small and medium-sized renal arteries, where they lodge and incite an intense inflammatory and foreign-body giant cell reaction. This leads to mechanical obstruction and ischemic injury.",
    morphology: "Microscopic: The pathognomonic finding is the presence of biconvex, needle-shaped clefts (cholesterol clefts) within the lumen of arcuate or interlobular arteries. These clefts are empty spaces where the cholesterol crystals were dissolved during tissue processing. They are often surrounded by a fibrous reaction and giant cells.",
    clinicalFeatures: "Presents as subacute renal failure developing days to weeks after a precipitating event. Other signs of embolization may be present, such as 'blue toe' syndrome, livedo reticularis on the skin, or eosinophilia.",
    diagnosis: "Clinical suspicion is key. A rising creatinine after an aortic procedure is highly suggestive. Skin or muscle biopsy can show cholesterol clefts. Renal biopsy is definitive but not always necessary.",
    treatment: "There is no specific treatment. Management is supportive, focusing on blood pressure control and managing CKD. Statins may help stabilize atherosclerotic plaques.",
    management: "Avoidance of further aortic instrumentation if possible.",
    prognosis: "Often leads to progressive, irreversible renal failure. Mortality is high due to the associated severe, diffuse atherosclerosis.",
    notes: "The histologic hallmark is cholesterol clefts within small renal arteries.",
    filters: {
      etiology: ["Atherosclerosis", "Aortic Manipulation", "Iatrogenic"],
      clinical: ["Subacute Renal Failure", "Livedo Reticularis", "Blue Toe Syndrome"],
      diagnosis: ["Cholesterol Clefts", "Biopsy", "Eosinophilia"],
      treatment: ["Supportive Care", "Statins"]
    }
  },
  {
    id: "renal47",
    name: "Hydronephrosis",
    etiology: ["Urinary tract obstruction at any level (e.g., kidney stones, BPH, tumors, strictures, posterior urethral valves)."],
    pathogenesis: "Dilation of the renal pelvis and calyces due to obstruction of urine outflow. The obstruction leads to increased pressure within the collecting system, which is transmitted back to the kidney parenchyma. This high pressure causes compression and atrophy of the renal parenchyma, starting in the medulla and progressing to the cortex, leading to a progressive loss of renal function.",
    morphology: "Gross: The kidney is enlarged with dilation of the renal pelvis and calyces. In severe, long-standing cases, the renal parenchyma is thinned to a narrow rim. Microscopic: Early changes include tubular dilation. Later, there is widespread tubular atrophy and interstitial fibrosis. Glomeruli are generally preserved until late in the course.",
    clinicalFeatures: "Depends on the cause, location, and acuity of obstruction. Acute obstruction (e.g., stone) causes severe flank pain. Chronic obstruction (e.g., BPH) may be insidious, presenting with signs of renal failure. Bilateral obstruction can cause anuria and rapid renal failure.",
    diagnosis: "Renal ultrasound is the primary imaging modality, readily showing dilation of the collecting system.",
    treatment: "Prompt relief of the obstruction is the primary goal. This may involve placing a Foley catheter, a ureteric stent, or a percutaneous nephrostomy tube, followed by definitive treatment of the underlying cause.",
    management: "Monitoring for post-obstructive diuresis after the obstruction is relieved.",
    prognosis: "Excellent if the obstruction is relieved quickly. The degree of renal function recovery depends on the severity and duration of the obstruction. Prolonged obstruction leads to irreversible kidney damage.",
    notes: "Hydronephrosis is not a disease itself, but a structural finding that indicates urinary tract obstruction.",
    filters: {
      etiology: ["Obstruction", "Kidney Stones", "BPH", "Tumor"],
      clinical: ["Flank Pain", "Anuria", "Renal Failure"],
      diagnosis: ["Renal Ultrasound", "Dilated Pelvicalyceal System"],
      treatment: ["Relieve Obstruction", "Stent", "Nephrostomy"]
    }
  },

  {
    id: "renal48",
    name: "Retroperitoneal Fibrosis",
    etiology: ["Idiopathic (Ormond's disease, ~70%)", "Secondary: Drugs (methysergide), malignancy (lymphoma), aortic aneurysm, infections, radiation."],
    pathogenesis: "A rare disorder characterized by the development of a dense, fibrous plaque in the retroperitoneum, which encases and obstructs retroperitoneal structures, most notably the ureters. The idiopathic form is now considered part of the spectrum of IgG4-related disease, an autoimmune fibro-inflammatory condition.",
    morphology: "Gross: An ill-defined, white, woody, fibrous mass centered over the anterior surface of the lower lumbar vertebrae. Microscopic: Dense hyalinized fibrous tissue with a chronic inflammatory infiltrate. In IgG4-related cases, the infiltrate is rich in lymphocytes, plasma cells (many IgG4-positive), and eosinophils, often with obliterative phlebitis.",
    clinicalFeatures: "Insidious onset. Dull, non-colicky back, flank, or abdominal pain. Systemic symptoms like malaise, fever, and weight loss may be present. The classic presentation is bilateral ureteral obstruction leading to hydronephrosis and progressive renal failure.",
    diagnosis: "Contrast-enhanced CT or MRI shows a soft-tissue mass encasing the aorta, IVC, and ureters, often with medial deviation of the ureters. Biopsy is often required to rule out malignancy and can confirm IgG4-related disease.",
    treatment: "Corticosteroids are the first-line treatment for idiopathic/IgG4-related disease. Other immunosuppressants like rituximab may be used. Relief of ureteral obstruction is critical, often requiring ureteric stents or surgical ureterolysis.",
    management: "Monitoring for relapse and managing chronic kidney disease.",
    prognosis: "Good with treatment, but relapse is common. The main morbidity comes from obstructive uropathy.",
    notes: "A key cause of bilateral ureteral obstruction, often associated with IgG4-related disease.",
    filters: {
      etiology: ["IgG4-Related Disease", "Idiopathic", "Malignancy", "Drugs"],
      clinical: ["Bilateral Ureteral Obstruction", "Back Pain", "Renal Failure"],
      diagnosis: ["CT/MRI", "Biopsy", "Elevated IgG4"],
      treatment: ["Corticosteroids", "Ureteral Stenting", "Ureterolysis"]
    }
  },
  {
    id: "renal48",
    name: "Retroperitoneal Fibrosis",
    etiology: ["Idiopathic (Ormond's disease, ~70%)", "Secondary: Drugs (methysergide), malignancy (lymphoma), aortic aneurysm, infections, radiation."],
    pathogenesis: "A rare disorder characterized by the development of a dense, fibrous plaque in the retroperitoneum, which encases and obstructs retroperitoneal structures, most notably the ureters. The idiopathic form is now considered part of the spectrum of IgG4-related disease, an autoimmune fibro-inflammatory condition.",
    morphology: "Gross: An ill-defined, white, woody, fibrous mass centered over the anterior surface of the lower lumbar vertebrae. Microscopic: Dense hyalinized fibrous tissue with a chronic inflammatory infiltrate. In IgG4-related cases, the infiltrate is rich in lymphocytes, plasma cells (many IgG4-positive), and eosinophils, often with obliterative phlebitis.",
    clinicalFeatures: "Insidious onset. Dull, non-colicky back, flank, or abdominal pain. Systemic symptoms like malaise, fever, and weight loss may be present. The classic presentation is bilateral ureteral obstruction leading to hydronephrosis and progressive renal failure.",
    diagnosis: "Contrast-enhanced CT or MRI shows a soft-tissue mass encasing the aorta, IVC, and ureters, often with medial deviation of the ureters. Biopsy is often required to rule out malignancy and can confirm IgG4-related disease.",
    treatment: "Corticosteroids are the first-line treatment for idiopathic/IgG4-related disease. Other immunosuppressants like rituximab may be used. Relief of ureteral obstruction is critical, often requiring ureteric stents or surgical ureterolysis.",
    management: "Monitoring for relapse and managing chronic kidney disease.",
    prognosis: "Good with treatment, but relapse is common. The main morbidity comes from obstructive uropathy.",
    notes: "A key cause of bilateral ureteral obstruction, often associated with IgG4-related disease.",
    filters: {
      etiology: ["IgG4-Related Disease", "Idiopathic", "Malignancy", "Drugs"],
      clinical: ["Bilateral Ureteral Obstruction", "Back Pain", "Renal Failure"],
      diagnosis: ["CT/MRI", "Biopsy", "Elevated IgG4"],
      treatment: ["Corticosteroids", "Ureteral Stenting", "Ureterolysis"]
    }
  }
];
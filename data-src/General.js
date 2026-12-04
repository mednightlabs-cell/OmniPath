const pathoData = [
  {
    id: "general1",
    name: "Coagulative Necrosis",
    etiology: ["Ischemia", "Hypoxia", "Toxins"],
    pathogenesis: "Ischemia or hypoxia leads to a drop in intracellular pH and ATP depletion. This denatures structural proteins and enzymes, including lysosomal enzymes, which blocks the proteolysis of the cell. As a result, the basic cellular architecture is preserved for a period.",
    morphology: "Gross: The affected tissue becomes firm and pale. Microscopic: Eosinophilic, anucleated cells with preserved outlines are seen. The tissue architecture is maintained for days. Eventually, inflammatory cells infiltrate to clear the necrotic debris.",
    clinicalFeatures: "Presents as a solid, pale area of dead tissue, often in solid organs like the heart, kidney, or spleen following an infarct. Function of the affected organ is lost.",
    diagnosis: "Based on gross and microscopic examination of the tissue. For example, a wedge-shaped pale area in the kidney or spleen is characteristic of an infarct leading to coagulative necrosis.",
    treatment: "Management is focused on treating the underlying cause, such as restoring blood flow in ischemia, and managing the consequences of organ dysfunction. There is no treatment to reverse the necrosis itself.",
    management: "Surgical removal (debridement) of the necrotic tissue may be necessary to prevent infection or further complications. Supportive care for the affected organ is crucial.",
    prognosis: "Depends on the extent of necrosis and the organ involved. Small areas may be replaced by scar tissue with minimal functional loss, while large areas can lead to organ failure and be fatal.",
    notes: "Coagulative necrosis is the only type of necrosis where the basic cell outline is preserved due to the denaturation of proteolytic enzymes.",
    filters: {
      etiology: ["Ischemia", "Infarction", "Hypoxia"],
      clinical: ["Organ Dysfunction", "Pale Tissue", "Firm Tissue"],
      diagnosis: ["Histopathology", "Gross Examination", "Anucleated Cells"],
      treatment: ["Treat Underlying Cause", "Debridement", "Supportive Care"]
    }
  },
  {
    id: "general2",
    name: "Liquefactive Necrosis",
    etiology: ["Bacterial Infection", "Fungal Infection", "CNS Hypoxia"],
    pathogenesis: "In response to bacterial or fungal infections, neutrophils are recruited and release potent hydrolytic enzymes. These enzymes digest the dead cells, transforming the tissue into a viscous liquid mass. In the central nervous system, hypoxia results in liquefactive necrosis due to the low amount of connective tissue and high lipid content.",
    morphology: "Gross: The affected area is a soft, viscous, liquid-filled cavity, often containing purulent material (pus). Microscopic: The field shows necrotic cell debris and a large number of neutrophils. A cystic space is often formed.",
    clinicalFeatures: "Commonly presents as an abscess, which is a localized collection of pus. In the brain, it results in a fluid-filled cavity after an ischemic stroke.",
    diagnosis: "Clinical signs of abscess (redness, pain, swelling, heat) or neurological deficits. Imaging (CT/MRI) can identify the liquid-filled cavity. Aspiration of pus confirms the diagnosis.",
    treatment: "Drainage of the abscess is the primary treatment, combined with antibiotics to eliminate the underlying infection. In the CNS, management is supportive.",
    management: "Incision and drainage for accessible abscesses. Antibiotic therapy tailored to the causative organism.",
    prognosis: "Good with effective drainage and antibiotic therapy for peripheral abscesses. In the CNS, significant functional deficits can be permanent.",
    notes: "Liquefactive necrosis is characteristic of focal bacterial infections and is the exclusive type of necrosis seen in the brain following hypoxic injury.",
    filters: {
      etiology: ["Bacterial Infection", "Fungal Infection", "CNS Ischemia"],
      clinical: ["Abscess", "Pus", "Neurological Deficit"],
      diagnosis: ["Imaging (CT/MRI)", "Aspiration", "Neutrophilic Infiltrate"],
      treatment: ["Drainage", "Antibiotics", "Supportive Care"]
    }
  },
  {
    id: "general3",
    name: "Caseous Necrosis",
    etiology: ["Mycobacterium tuberculosis", "Systemic Fungi"],
    pathogenesis: "This is a feature of granulomatous inflammation. The immune response, mediated by macrophages and T-cells, attempts to wall off the pathogen. The resulting dead cells are not completely digested, leaving behind a granular, cheese-like debris.",
    morphology: "Gross: The necrotic area is soft, friable, and white-yellow, resembling cottage cheese (caseous). Microscopic: The focus of necrosis is composed of eosinophilic, granular, amorphous debris without any visible cell outlines. This is surrounded by a collar of lymphocytes and activated macrophages (epithelioid cells), forming a granuloma.",
    clinicalFeatures: "Most commonly seen in the lungs of patients with tuberculosis, forming a Ghon focus. Can also be found in lymph nodes and other organs affected by TB or certain fungal infections.",
    diagnosis: "Chest X-ray may show cavitary lesions or nodules. Biopsy and microscopic examination revealing caseating granulomas is definitive. Stains for acid-fast bacilli (Ziehl-Neelsen) can identify M. tuberculosis.",
    treatment: "Treatment is directed at the underlying infection, typically with a multi-drug regimen for tuberculosis (e.g., RIPE: Rifampin, Isoniazid, Pyrazinamide, Ethambutol).",
    management: "Long-term antibiotic therapy is required to eradicate the infection and prevent spread.",
    prognosis: "With appropriate and complete antibiotic therapy, the prognosis for tuberculosis is generally good. Untreated, it can be fatal.",
    notes: "Caseous necrosis is pathognomonic for tuberculosis, combining features of both coagulative and liquefactive necrosis.",
    filters: {
      etiology: ["Tuberculosis", "Fungal Infection", "Granuloma"],
      clinical: ["Lung Cavitation", "Ghon Complex", "Night Sweats"],
      diagnosis: ["Biopsy", "Caseating Granuloma", "Acid-Fast Stain"],
      treatment: ["RIPE Therapy", "Anti-fungal Agents", "Antibiotics"]
    }
  },
  {
    id: "general4",
    name: "Fat Necrosis",
    etiology: ["Acute Pancreatitis", "Trauma to Adipose Tissue"],
    pathogenesis: "In acute pancreatitis, activated pancreatic lipases are released into the pancreas and peritoneal cavity. These enzymes digest the triglycerides in fat cells into fatty acids. The fatty acids then combine with calcium ions to form calcium soaps through a process called saponification.",
    morphology: "Gross: Appears as chalky, white-yellow deposits in adipose tissue. Microscopic: Shows shadowy outlines of necrotic fat cells, with basophilic calcium deposits (saponification) and an associated inflammatory reaction.",
    clinicalFeatures: "In pancreatitis, it is associated with severe abdominal pain. In trauma (e.g., to the breast), it can present as a firm, painless lump that may be mistaken for a tumor.",
    diagnosis: "In pancreatitis, elevated serum amylase and lipase levels are key. In the breast, imaging (mammogram, ultrasound) may show a mass, and biopsy is often required to rule out malignancy.",
    treatment: "Treatment is aimed at the underlying cause. For acute pancreatitis, this involves supportive care (IV fluids, pain control, bowel rest). For traumatic fat necrosis, no treatment is usually needed as it is self-limiting.",
    management: "Supportive care for pancreatitis. For breast lesions, biopsy is often performed for diagnosis, which can also be excisional.",
    prognosis: "Prognosis is tied to the severity of the underlying condition (e.g., acute pancreatitis). Traumatic fat necrosis has an excellent prognosis.",
    notes: "The key process in fat necrosis is saponification, where fatty acids released by lipases combine with calcium to form chalky-white soap deposits.",
    filters: {
      etiology: ["Acute Pancreatitis", "Trauma", "Lipase Activation"],
      clinical: ["Abdominal Pain", "Breast Lump", "Chalky Deposits"],
      diagnosis: ["Elevated Lipase", "Biopsy", "Saponification"],
      treatment: ["Supportive Care", "Bowel Rest", "Excisional Biopsy"]
    }
  },
  {
    id: "general5",
    name: "Fibrinoid Necrosis",
    etiology: ["Immune-mediated Vasculitis", "Severe Hypertension"],
    pathogenesis: "This type of necrosis occurs in blood vessel walls. Immune complexes (antigen-antibody) are deposited in the vessel wall, or severe hypertension causes endothelial injury. This leads to the leakage of plasma proteins, including fibrin, into the vessel wall, causing damage and necrosis.",
    morphology: "Microscopic: The vessel wall shows a bright pink, amorphous, 'fibrin-like' appearance on H&E stain. It is often associated with an inflammatory infiltrate and nuclear debris (karyorrhexis).",
    clinicalFeatures: "Manifestations depend on the affected vessel and organ system. It can lead to vasculitis syndromes like polyarteritis nodosa or immune-mediated diseases like lupus. In malignant hypertension, it can cause end-organ damage (e.g., in the kidney).",
    diagnosis: "Biopsy of the affected tissue (e.g., skin, kidney, nerve) showing fibrinoid necrosis in the vessel walls is diagnostic. Serological tests for autoantibodies may be positive.",
    treatment: "Treatment targets the underlying immune-mediated disease with immunosuppressants (e.g., corticosteroids, cyclophosphamide) or control of severe hypertension with antihypertensive drugs.",
    management: "Aggressive blood pressure control or immunosuppression to prevent further vascular damage and organ failure.",
    prognosis: "Depends on the underlying cause and the extent of vascular damage. Can be severe and life-threatening if not treated promptly.",
    notes: "Fibrinoid necrosis is a microscopic finding, not visible grossly, and is characteristic of immune-complex deposition or severe hypertension in blood vessel walls.",
    filters: {
      etiology: ["Vasculitis", "Malignant Hypertension", "Immune Complexes"],
      clinical: ["End-organ Damage", "Purpura", "Renal Failure"],
      diagnosis: ["Biopsy", "H&E Stain", "Serology"],
      treatment: ["Corticosteroids", "Immunosuppressants", "Antihypertensives"]
    }
  },
  {
    id: "general6",
    name: "Gangrenous Necrosis",
    etiology: ["Severe Ischemia", "Superimposed Bacterial Infection"],
    pathogenesis: "Gangrenous necrosis is not a distinct type of cell death but a clinical term. It usually begins as coagulative necrosis due to ischemia (dry gangrene). If a bacterial infection is superimposed, the action of bacterial enzymes and inflammatory cells causes liquefaction (wet gangrene).",
    morphology: "Dry Gangrene: The tissue is dry, shrunken, and black due to coagulative necrosis and iron sulfide formation. Wet Gangrene: The tissue is moist, swollen, and foul-smelling due to liquefactive necrosis from bacterial infection.",
    clinicalFeatures: "Typically affects the lower limbs, especially in patients with diabetes and peripheral vascular disease. Dry gangrene presents as a mummified limb. Wet gangrene is a medical emergency with signs of infection (fever, swelling, pus).",
    diagnosis: "Clinical appearance is key. Imaging (X-ray, CT) can detect gas formation in gas gangrene (a subtype of wet gangrene caused by Clostridium perfringens). Cultures can identify the infecting organism.",
    treatment: "Dry gangrene may require revascularization or amputation. Wet gangrene is a surgical emergency requiring debridement or amputation, along with broad-spectrum antibiotics.",
    management: "Management of underlying conditions like diabetes and peripheral vascular disease is crucial for prevention. Urgent surgical intervention is needed for wet gangrene.",
    prognosis: "Dry gangrene has a better prognosis if managed before infection. Wet gangrene has a high mortality rate due to sepsis if not treated aggressively.",
    notes: "Dry gangrene is essentially coagulative necrosis of a limb, while wet gangrene is coagulative necrosis plus a superimposed bacterial infection leading to liquefaction.",
    filters: {
      etiology: ["Peripheral Artery Disease", "Diabetes", "Infection"],
      clinical: ["Blackened Limb", "Foul Odor", "Sepsis"],
      diagnosis: ["Clinical Examination", "Imaging", "Bacterial Culture"],
      treatment: ["Amputation", "Debridement", "Antibiotics"]
    }
  },
  {
    id: "general7",
    name: "Apoptosis",
    etiology: ["Physiologic Processes", "Pathologic Stimuli"],
    pathogenesis: "Apoptosis is programmed cell death initiated by two major pathways. The intrinsic (mitochondrial) pathway is triggered by cellular stress (e.g., DNA damage), leading to the release of cytochrome c and activation of caspase-9. The extrinsic (death receptor) pathway is initiated by ligands like TNF or Fas binding to their receptors, activating caspase-8. Both pathways converge to activate executioner caspases (e.g., caspase-3), which dismantle the cell.",
    morphology: "Microscopic: Shows single cells or small clusters of cells. Features include cell shrinkage, chromatin condensation (pyknosis), formation of apoptotic bodies, and phagocytosis by macrophages. There is no significant inflammation.",
    clinicalFeatures: "Physiologic examples include embryogenesis and removal of senescent cells. Pathologic examples include cell death in viral infections (e.g., viral hepatitis) or after DNA damage to eliminate potentially cancerous cells.",
    diagnosis: "Histologic identification of apoptotic bodies. Immunohistochemistry for activated caspases (e.g., cleaved caspase-3) or TUNEL assay which detects DNA fragmentation.",
    treatment: "Therapeutic manipulation of apoptosis is a major focus in cancer treatment (inducing apoptosis) and autoimmune disease (inhibiting apoptosis).",
    management: "Not a condition to be managed directly, but a fundamental process. Cancer therapies like chemotherapy and radiation work by inducing apoptosis in tumor cells.",
    prognosis: "N/A (fundamental cellular process).",
    notes: "Unlike necrosis, apoptosis is an energy-dependent process that affects single cells and does not elicit an inflammatory response.",
    filters: {
      etiology: ["DNA Damage", "Growth Factor Withdrawal", "Fas Ligand"],
      clinical: ["Cell Deletion", "Embryogenesis", "Tumor Regression"],
      diagnosis: ["Apoptotic Bodies", "TUNEL Assay", "Caspase Activation"],
      treatment: ["Chemotherapy", "Radiation", "Targeted Therapy"]
    }
  },
  {
    id: "general8",
    name: "Cellular Atrophy",
    etiology: ["Decreased Workload", "Loss of Innervation", "Diminished Blood Supply", "Inadequate Nutrition", "Loss of Endocrine Stimulation"],
    pathogenesis: "Atrophy is a reduction in the size of an organ or tissue resulting from a decrease in cell size and number. This is achieved through a combination of decreased protein synthesis and increased protein degradation via the ubiquitin-proteasome pathway. Cell number is reduced via apoptosis.",
    morphology: "Gross: The affected organ is smaller than normal. Microscopic: The cells are smaller in size. There may be an increase in autophagic vacuoles and lipofuscin granules (brown atrophy).",
    clinicalFeatures: "Examples include muscle atrophy from disuse (e.g., a limb in a cast), denervation atrophy in polio, and senile atrophy of the brain in aging.",
    diagnosis: "Based on clinical examination (e.g., measuring limb circumference) and imaging studies that show reduced organ or muscle size.",
    treatment: "Treatment involves addressing the underlying cause. For example, physical therapy for disuse atrophy or nutritional support for malnutrition.",
    management: "Reversing the cause is the primary goal. Physical therapy and exercise can be effective for disuse and age-related muscle atrophy.",
    prognosis: "Can be reversible if the underlying cause is removed in time. Prolonged or severe atrophy (e.g., from denervation) can be irreversible.",
    notes: "Atrophy is an adaptive response to stress that reduces the cell's metabolic needs, enhancing its survival.",
    filters: {
      etiology: ["Disuse", "Denervation", "Ischemia", "Malnutrition"],
      clinical: ["Decreased Organ Size", "Muscle Wasting", "Weakness"],
      diagnosis: ["Clinical Measurement", "Imaging", "Biopsy"],
      treatment: ["Physical Therapy", "Nutritional Support", "Hormone Replacement"]
    }
  },
  {
    id: "general9",
    name: "Cellular Hypertrophy",
    etiology: ["Increased Functional Demand", "Hormonal Stimulation"],
    pathogenesis: "Hypertrophy is an increase in the size of cells, resulting in an increase in the size of the organ. It occurs in tissues incapable of cell division (e.g., cardiac and skeletal muscle). The process is driven by mechanical sensors and growth factors that activate signaling pathways (e.g., PI3K/Akt), leading to increased synthesis of proteins and organelles.",
    morphology: "Gross: The organ is enlarged and heavier (e.g., hypertrophied heart). Microscopic: The individual cells are larger, with more cytoplasm and larger nuclei.",
    clinicalFeatures: "Physiologic: Skeletal muscle enlargement with exercise. Pathologic: Cardiac hypertrophy in response to chronic hypertension or aortic stenosis, which can progress to heart failure.",
    diagnosis: "Clinical examination and imaging. For example, an echocardiogram can diagnose left ventricular hypertrophy by measuring the thickness of the heart wall.",
    treatment: "Directed at the underlying cause. For cardiac hypertrophy, this involves controlling hypertension with antihypertensive medications.",
    management: "Managing the stimulus for hypertrophy is key to preventing progression to organ failure.",
    prognosis: "Physiologic hypertrophy is adaptive and beneficial. Pathologic hypertrophy is initially compensatory but often progresses to organ dysfunction.",
    notes: "Hypertrophy is an increase in cell size, not cell number, and is the primary adaptive response of non-dividing cells like myocytes.",
    filters: {
      etiology: ["Hypertension", "Aortic Stenosis", "Exercise"],
      clinical: ["Organ Enlargement", "Increased Muscle Mass", "Heart Failure"],
      diagnosis: ["Echocardiogram", "Imaging", "Biopsy"],
      treatment: ["Antihypertensives", "Valve Replacement", "Treat Underlying Cause"]
    }
  },
  {
    id: "general10",
    name: "Cellular Hyperplasia",
    etiology: ["Hormonal Stimulation", "Chronic Irritation", "Compensatory Mechanisms"],
    pathogenesis: "Hyperplasia is an increase in the number of cells in an organ or tissue, usually resulting in increased mass. It occurs in tissues with cells capable of division. It is driven by growth factors that stimulate quiescent cells to enter the cell cycle and proliferate.",
    morphology: "Gross: The organ or tissue is enlarged. Microscopic: There is an increased number of cells, but they appear architecturally normal.",
    clinicalFeatures: "Physiologic: Proliferation of the glandular epithelium of the female breast at puberty and during pregnancy. Pathologic: Endometrial hyperplasia due to excess estrogen, or benign prostatic hyperplasia (BPH) in older men.",
    diagnosis: "Clinical findings and biopsy to confirm the increased number of cells and rule out malignancy. For example, a prostate biopsy in BPH.",
    treatment: "Aimed at eliminating the stimulus. For endometrial hyperplasia, this may involve progestin therapy to counteract estrogen or hysterectomy. For BPH, medications like alpha-blockers or 5-alpha-reductase inhibitors are used.",
    management: "Hormonal management or surgical removal of the stimulus or excess tissue.",
    prognosis: "Pathologic hyperplasia can create a fertile soil for the development of cancer (e.g., endometrial hyperplasia can lead to endometrial carcinoma).",
    notes: "Hyperplasia is an increase in cell number, and while it is a controlled process, pathologic hyperplasia increases the risk of subsequent malignant transformation.",
    filters: {
      etiology: ["Hormonal Imbalance", "Chronic Injury", "Growth Factors"],
      clinical: ["Organ Enlargement", "Abnormal Bleeding", "Urinary Obstruction"],
      diagnosis: ["Biopsy", "Ultrasound", "Hormone Levels"],
      treatment: ["Hormone Therapy", "Surgery", "5-alpha-reductase inhibitors"]
    }
  },
  {
    id: "general11",
    name: "Cellular Metaplasia",
    etiology: ["Chronic Irritation", "Chronic Inflammation"],
    pathogenesis: "Metaplasia is a reversible change in which one differentiated cell type is replaced by another cell type. It is an adaptive response where a cell type sensitive to a particular stress is replaced by another cell type better able to withstand the adverse environment. This is achieved by reprogramming of local stem cells.",
    morphology: "Microscopic: Replacement of one mature cell type with another. For example, replacement of the normal ciliated columnar epithelium of the respiratory tract with stratified squamous epithelium in a chronic smoker.",
    clinicalFeatures: "Barrett's esophagus is a key example, where squamous epithelium of the esophagus is replaced by intestinal-type columnar epithelium due to chronic acid reflux. This is a premalignant condition.",
    diagnosis: "Biopsy and histologic examination are required for diagnosis.",
    treatment: "Treatment involves removing the driving stressor. For example, smoking cessation or managing GERD with proton pump inhibitors.",
    management: "Removal of the irritant. Surveillance (e.g., regular endoscopy for Barrett's esophagus) is crucial to monitor for dysplasia or malignant transformation.",
    prognosis: "Metaplasia is reversible if the stimulus is removed. However, persistent metaplasia can lead to dysplasia and increase the risk of cancer (e.g., Barrett's esophagus to esophageal adenocarcinoma).",
    notes: "Metaplasia is a 'double-edged sword': it's an adaptive substitution of cells but can lead to malignant transformation if the stimulus persists.",
    filters: {
      etiology: ["Chronic Smoking", "Acid Reflux", "Chronic Inflammation"],
      clinical: ["GERD Symptoms", "Chronic Cough", "Pre-malignant"],
      diagnosis: ["Endoscopy", "Biopsy", "Histopathology"],
      treatment: ["Smoking Cessation", "Proton Pump Inhibitors", "Surveillance"]
    }
  },
  {
    id: "general12",
    name: "Steatosis (Fatty Change)",
    etiology: ["Alcohol Abuse", "Obesity", "Diabetes Mellitus", "Toxins", "Malnutrition"],
    pathogenesis: "Steatosis is the abnormal accumulation of triglycerides within parenchymal cells. In the liver, this can result from increased delivery of fatty acids, increased synthesis of fatty acids, decreased oxidation of fatty acids, or decreased synthesis of apoproteins for lipoprotein export.",
    morphology: "Gross: The liver is enlarged, heavy, yellow, and greasy. Microscopic: Lipid vacuoles are seen in the cytoplasm of hepatocytes. Initially microvesicular, they can coalesce to form large macrovesicular globules that displace the nucleus.",
    clinicalFeatures: "Often asymptomatic. May have mild elevation of liver enzymes (ALT, AST). Hepatomegaly may be present on physical exam. Can progress to steatohepatitis and cirrhosis.",
    diagnosis: "Imaging (ultrasound, CT, MRI) can suggest fatty liver. Liver biopsy is the gold standard for diagnosis and staging the degree of inflammation and fibrosis.",
    treatment: "Directed at the underlying cause: alcohol cessation, weight loss, management of diabetes and hyperlipidemia.",
    management: "Lifestyle modification is the cornerstone of management for non-alcoholic fatty liver disease (NAFLD), including diet, exercise, and weight loss.",
    prognosis: "Simple steatosis is reversible. However, progression to non-alcoholic steatohepatitis (NASH) carries a significant risk of developing cirrhosis and hepatocellular carcinoma.",
    notes: "Alcohol is the most common cause of fatty liver in Western countries, but non-alcoholic fatty liver disease (NAFLD) associated with metabolic syndrome is rapidly increasing.",
    filters: {
      etiology: ["Alcohol", "Obesity", "Metabolic Syndrome"],
      clinical: ["Asymptomatic", "Hepatomegaly", "Elevated LFTs"],
      diagnosis: ["Ultrasound", "Liver Biopsy", "FibroScan"],
      treatment: ["Weight Loss", "Alcohol Cessation", "Diabetes Control"]
    }
  },
  {
    id: "general13",
    name: "Dystrophic Calcification",
    etiology: ["Necrotic Tissue", "Atherosclerosis", "Damaged Heart Valves"],
    pathogenesis: "Dystrophic calcification is the deposition of calcium salts in dying or damaged tissues. It occurs in the setting of normal serum calcium levels. The process is initiated by the exposure of membrane phospholipids in necrotic tissue, which bind calcium, followed by phosphate binding, leading to the formation of calcium phosphate crystals.",
    morphology: "Gross: Appears as fine, white granules or clumps, often felt as gritty deposits. Microscopic: On H&E stain, calcium salts appear as basophilic, amorphous, granular clumps. They can be intracellular, extracellular, or both.",
    clinicalFeatures: "Commonly seen in advanced atherosclerotic plaques, contributing to their hardening. Also causes stiffening and stenosis of aged or damaged heart valves (e.g., aortic stenosis).",
    diagnosis: "Often an incidental finding on imaging (e.g., X-ray, mammogram, CT scan) or histologic examination.",
    treatment: "Generally not treated directly, but the underlying condition is managed. In severe cases, such as calcific aortic stenosis, valve replacement surgery may be necessary.",
    management: "Focuses on managing the underlying tissue damage. For example, lipid-lowering therapy for atherosclerosis.",
    prognosis: "The calcification itself is not the primary problem but a marker of previous cell injury. The clinical significance depends on the location and extent (e.g., aortic stenosis can be life-threatening).",
    notes: "Dystrophic calcification occurs in damaged or necrotic tissue and is associated with NORMAL serum calcium levels.",
    filters: {
      etiology: ["Necrosis", "Atheroma", "Valve Damage"],
      clinical: ["Aortic Stenosis", "Hardened Arteries", "Gritty Deposits"],
      diagnosis: ["X-ray", "CT Scan", "Histopathology"],
      treatment: ["Valve Replacement", "Manage Underlying Disease", "Statins"]
    }
  },
  {
    id: "general14",
    name: "Metastatic Calcification",
    etiology: ["Hypercalcemia"],
    pathogenesis: "Metastatic calcification is the deposition of calcium salts in otherwise normal tissues, caused by hypercalcemia (elevated serum calcium levels). The high calcium levels lead to precipitation of calcium phosphate in tissues throughout the body.",
    morphology: "Calcium deposits can occur widely but principally affect the interstitial tissues of the gastric mucosa, kidneys, lungs, systemic arteries, and pulmonary veins. These tissues excrete acid, creating an internal alkaline compartment that predisposes them to calcification.",
    clinicalFeatures: "Often asymptomatic, but can cause organ dysfunction depending on the location and severity. For example, nephrocalcinosis in the kidney can lead to renal failure.",
    diagnosis: "Diagnosis is based on the presence of hypercalcemia and evidence of calcification in normal tissues on imaging or biopsy. The main causes of hypercalcemia must be investigated (e.g., hyperparathyroidism, bone destruction, vitamin D disorders).",
    treatment: "The primary goal is to correct the hypercalcemia by treating the underlying cause.",
    management: "Management involves hydration, bisphosphonates, and treating the condition causing the high calcium levels (e.g., parathyroidectomy for hyperparathyroidism).",
    prognosis: "Prognosis depends on the underlying cause of hypercalcemia and the extent of organ damage from the calcification.",
    notes: "Metastatic calcification occurs in normal, viable tissue and is caused by HYPERCALCEMIA.",
    filters: {
      etiology: ["Hypercalcemia", "Hyperparathyroidism", "Bone Destruction"],
      clinical: ["Nephrocalcinosis", "Lung Calcification", "Asymptomatic"],
      diagnosis: ["High Serum Calcium", "Imaging", "Biopsy"],
      treatment: ["Treat Hypercalcemia", "Bisphosphonates", "Hydration"]
    }
  },
  {
    id: "general15",
    name: "Acute Inflammation",
    etiology: ["Infections", "Trauma", "Tissue Necrosis", "Foreign Bodies", "Immune Reactions"],
    pathogenesis: "A rapid response to injury or microbes. Key steps are: 1) Recognition of the offending agent by host cells. 2) Vascular changes: transient vasoconstriction followed by vasodilation and increased vascular permeability. 3) Cellular events: recruitment of leukocytes (mainly neutrophils) from the blood to the site of injury, involving margination, rolling, adhesion, and transmigration (diapedesis), followed by chemotaxis to the stimulus.",
    morphology: "Characterized by edema (due to fluid exudation) and a cellular infiltrate predominantly composed of neutrophils.",
    clinicalFeatures: "The five cardinal signs are: Rubor (redness), Tumor (swelling), Calor (heat), Dolor (pain), and Functio laesa (loss of function).",
    diagnosis: "Clinical presentation is usually sufficient. Blood tests may show leukocytosis with a neutrophilic predominance ('left shift') and elevated acute-phase reactants like C-reactive protein (CRP).",
    treatment: "Aimed at eliminating the underlying cause (e.g., antibiotics for infection). Anti-inflammatory drugs (e.g., NSAIDs, corticosteroids) are used to control the symptoms.",
    management: "RICE (Rest, Ice, Compression, Elevation) for traumatic inflammation. Drainage of abscesses.",
    prognosis: "Outcomes include: complete resolution, healing by fibrosis (scarring), abscess formation, or progression to chronic inflammation.",
    notes: "The hallmark of acute inflammation is the accumulation of neutrophils and fluid exudate in the extravascular tissue.",
    filters: {
      etiology: ["Infection", "Injury", "Necrosis"],
      clinical: ["Redness", "Swelling", "Pain", "Heat"],
      diagnosis: ["Leukocytosis", "High CRP", "Clinical Signs"],
      treatment: ["Antibiotics", "NSAIDs", "Drainage"]
    }
  },
  {
    id: "general16",
    name: "Chronic Inflammation",
    etiology: ["Persistent Infections", "Hypersensitivity Diseases", "Prolonged Exposure to Toxic Agents"],
    pathogenesis: "A prolonged inflammatory response (weeks to years) characterized by coexisting inflammation, tissue injury, and attempts at repair. It can follow acute inflammation or arise insidiously. It involves a different set of cells than acute inflammation, primarily macrophages, lymphocytes, and plasma cells.",
    morphology: "Characterized by: 1) Infiltration with mononuclear cells (macrophages, lymphocytes, plasma cells). 2) Tissue destruction, largely directed by the inflammatory cells. 3) Attempts at healing by connective tissue replacement (fibrosis) and angiogenesis.",
    clinicalFeatures: "Symptoms are often less dramatic than acute inflammation but are persistent. Can lead to significant tissue damage and functional loss over time. Examples include rheumatoid arthritis, atherosclerosis, and tuberculosis.",
    diagnosis: "Biopsy and histologic examination showing mononuclear cell infiltrates and fibrosis is key. Serologic markers for autoimmune diseases may be present.",
    treatment: "Focuses on treating the underlying cause and managing the inflammatory process, often with anti-inflammatory and immunosuppressive drugs.",
    management: "Long-term management with disease-modifying drugs (e.g., DMARDs for rheumatoid arthritis) and lifestyle changes.",
    prognosis: "Highly variable. Often leads to progressive tissue damage and permanent loss of function.",
    notes: "The cellular hallmark of chronic inflammation is the mononuclear cell infiltrate, including macrophages, lymphocytes, and plasma cells.",
    filters: {
      etiology: ["Autoimmunity", "Persistent Infection", "Toxins"],
      clinical: ["Tissue Destruction", "Fibrosis", "Mononuclear Infiltrate"],
      diagnosis: ["Biopsy", "Serology", "Mononuclear Cells"],
      treatment: ["Corticosteroids", "DMARDs", "Immunosuppressants"]
    }
  },
  {
    id: "general17",
    name: "Granulomatous Inflammation",
    etiology: ["Tuberculosis", "Sarcoidosis", "Crohn's Disease", "Foreign Body Reaction"],
    pathogenesis: "A distinctive pattern of chronic inflammation characterized by the formation of granulomas. It is a cellular attempt to contain an offending agent that is difficult to eradicate. The process is driven by activated T-lymphocytes, which secrete cytokines (like IFN-γ) to activate macrophages, causing them to transform into epithelioid cells and multinucleated giant cells.",
    morphology: "A granuloma is a collection of activated macrophages (epithelioid cells), often with a collar of lymphocytes. Older granulomas may have a rim of fibroblasts and connective tissue. They can be caseating (e.g., tuberculosis) or non-caseating (e.g., sarcoidosis).",
    clinicalFeatures: "Depends on the underlying disease. For example, in pulmonary TB, it causes cough and hemoptysis. In sarcoidosis, it can affect lungs, lymph nodes, and skin.",
    diagnosis: "Biopsy showing granulomas is essential for diagnosis. Special stains (for microbes) and clinical correlation are needed to determine the cause.",
    treatment: "Directed at the underlying cause (e.g., anti-TB drugs). For immune-mediated causes like sarcoidosis, corticosteroids are the mainstay of therapy.",
    management: "Eradication of infection or immunosuppression for autoimmune causes.",
    prognosis: "Dependent on the underlying etiology.",
    notes: "The key cellular players in a granuloma are activated macrophages (epithelioid cells) and T-lymphocytes.",
    filters: {
      etiology: ["Tuberculosis", "Sarcoidosis", "Foreign Body"],
      clinical: ["Caseating Necrosis", "Non-caseating", "Giant Cells"],
      diagnosis: ["Biopsy", "Epithelioid Macrophages", "Chest X-ray"],
      treatment: ["Anti-TB Drugs", "Corticosteroids", "Immunosuppression"]
    }
  },
  {
    id: "general18",
    name: "Wound Healing by Primary Intention",
    etiology: ["Clean, Uninfected Surgical Incision"],
    pathogenesis: "Healing of a wound where the edges are closely apposed (e.g., by sutures). The process is orderly: 1) A fibrin clot fills the incision. 2) Neutrophils infiltrate within 24 hours. 3) Epithelial cells migrate and proliferate to close the surface. 4) By day 3, neutrophils are replaced by macrophages, and granulation tissue begins to form. 5) Collagen fibers are deposited, and by the end of the first month, a scar is formed.",
    morphology: "Results in a clean, fine scar with minimal tissue disruption. The initial incision is filled with a blood clot, which is then replaced by granulation tissue and finally a fibrous scar.",
    clinicalFeatures: "A clean surgical wound that is sutured closed. Minimal scarring and rapid healing.",
    diagnosis: "Clinical observation of the healing wound.",
    treatment: "Proper surgical technique, suturing, and keeping the wound clean.",
    management: "Wound care, including keeping the area clean and dry. Suture removal at the appropriate time.",
    prognosis: "Excellent, with rapid healing and minimal scarring. Tensile strength of the wound increases over time but may only reach 70-80% of normal skin.",
    notes: "Primary intention healing occurs in clean wounds with apposed edges and results in the smallest possible scar.",
    filters: {
      etiology: ["Surgical Incision", "Clean Laceration"],
      clinical: ["Minimal Scarring", "Apposed Edges", "Rapid Healing"],
      diagnosis: ["Clinical Observation"],
      treatment: ["Sutures", "Wound Closure", "Aseptic Technique"]
    }
  },

  {
    id: "general19",
    name: "Wound Healing by Secondary Intention",
    etiology: ["Large Wounds", "Abscesses", "Ulceration", "Ischemic Necrosis (Infarction)"],
    pathogenesis: "Healing of a large, open wound with significant tissue loss where the edges are not apposed. The process involves more intense inflammation, a greater volume of granulation tissue to fill the defect, and wound contraction. 1) A large fibrin clot forms. 2) A more intense inflammatory response is needed to clear debris. 3) Abundant granulation tissue grows in from the wound base. 4) Myofibroblasts within the granulation tissue contract, pulling the wound edges together. 5) Re-epithelialization occurs slowly from the wound edges.",
    morphology: "Characterized by a large defect filled with granulation tissue, followed by significant scar formation and wound contraction. The resulting scar is larger and more irregular than in primary intention.",
    clinicalFeatures: "Presents as a large, open wound, such as a severe burn, pressure sore, or large laceration left to heal naturally. Healing is slow and results in a prominent scar.",
    diagnosis: "Clinical observation of a large, open wound healing without surgical closure.",
    treatment: "Requires extensive wound care, including regular cleaning, debridement of necrotic tissue, and appropriate dressings to maintain a moist environment. Negative pressure wound therapy may be used.",
    management: "Focuses on preventing infection and promoting granulation tissue formation. Skin grafts may be necessary to close large defects.",
    prognosis: "Healing is slow and results in significant scarring and potential for contractures, which can limit movement, especially over joints.",
    notes: "Secondary intention is characterized by significant tissue loss, abundant granulation tissue, and the key process of wound contraction mediated by myofibroblasts.",
    filters: {
      etiology: ["Large Tissue Defect", "Infection", "Ulcer"],
      clinical: ["Wound Contraction", "Large Scar", "Granulation Tissue"],
      diagnosis: ["Clinical Observation"],
      treatment: ["Debridement", "Wound Care", "Skin Grafting"]
    }
  },
  {
    id: "general20",
    name: "Autosomal Dominant Disorders",
    etiology: ["Mutation in a single allele of a gene"],
    pathogenesis: "The disease manifests in the heterozygous state, meaning only one mutated copy of the gene is sufficient to cause the disorder. The mutated gene typically codes for a structural protein or a receptor. The inheritance pattern shows affected individuals in each generation (vertical transmission). Offspring of an affected heterozygote have a 50% chance of inheriting the disease.",
    morphology: "Varies widely depending on the specific disorder (e.g., cysts in polycystic kidney disease, skeletal abnormalities in Marfan syndrome).",
    clinicalFeatures: "Often characterized by delayed onset of symptoms (appearing in adulthood). Penetrance may be incomplete (not all individuals with the mutation show the disease) and expressivity can be variable (individuals show different features or severity). Examples: Huntington disease, Marfan syndrome, Familial Hypercholesterolemia, Neurofibromatosis Type 1.",
    diagnosis: "Based on family history, clinical presentation, and confirmed by genetic testing (e.g., DNA sequencing) for the specific mutation.",
    treatment: "Generally focused on managing symptoms and complications, as there is often no cure. Gene therapy is an area of active research.",
    management: "Genetic counseling is crucial for affected individuals and their families. Regular screening for complications is often required.",
    prognosis: "Highly variable depending on the specific disorder, ranging from mild to lethal.",
    notes: "Key features are vertical transmission (in every generation), a 50% risk for offspring, and frequent involvement of structural proteins or receptors.",
    filters: {
      etiology: ["Single Allele Mutation", "Genetic"],
      clinical: ["Vertical Transmission", "Variable Expressivity", "Delayed Onset"],
      diagnosis: ["Genetic Testing", "Family History", "Clinical Exam"],
      treatment: ["Symptomatic Management", "Genetic Counseling", "Screening"]
    }
  },
  {
    id: "general21",
    name: "Autosomal Recessive Disorders",
    etiology: ["Mutation in both alleles of a gene"],
    pathogenesis: "The disease manifests only in the homozygous state, meaning both copies of the gene must be mutated. The mutated gene often codes for an enzyme, leading to inborn errors of metabolism. Parents are typically asymptomatic carriers (heterozygotes). The inheritance pattern is horizontal, affecting siblings but not typically seen in previous generations.",
    morphology: "Varies widely depending on the specific disorder (e.g., lung and pancreas damage in cystic fibrosis, abnormal red blood cells in sickle cell anemia).",
    clinicalFeatures: "There is a 25% chance of an affected child if both parents are carriers. Onset is often early in life. Penetrance is usually complete. Examples: Cystic Fibrosis, Sickle Cell Anemia, Phenylketonuria (PKU), Tay-Sachs disease.",
    diagnosis: "Based on clinical findings, biochemical assays (e.g., measuring enzyme activity or metabolite levels), and confirmed by genetic testing.",
    management: "Management often involves dietary restrictions (e.g., PKU), enzyme replacement therapy, or managing symptoms. Newborn screening is critical for early diagnosis and intervention.",
    treatment: "Varies by disorder. For example, lung transplant for cystic fibrosis, dietary modification for PKU.",
    prognosis: "Variable; some disorders are lethal in infancy, while others can be managed for many years with treatment.",
    notes: "Key features are a 25% risk for offspring of two carrier parents, frequent involvement of enzyme deficiencies, and often early age of onset.",
    filters: {
      etiology: ["Two Allele Mutation", "Enzyme Deficiency", "Genetic"],
      clinical: ["Horizontal Transmission", "Early Onset", "Carrier Parents"],
      diagnosis: ["Newborn Screening", "Genetic Testing", "Enzyme Assay"],
      treatment: ["Enzyme Replacement", "Dietary Modification", "Symptomatic Care"]
    }
  },
  {
    id: "general22",
    name: "X-Linked Disorders",
    etiology: ["Mutation in a gene on the X chromosome"],
    pathogenesis: "Most X-linked disorders are recessive. They are fully expressed in males (hemizygous) as they have only one X chromosome. Females are typically asymptomatic carriers but can be mildly affected due to skewed X-inactivation (lyonization). There is no male-to-male transmission. An affected male transmits the gene to all of his daughters, who become carriers.",
    morphology: "Varies by disorder (e.g., muscle fiber loss in Duchenne muscular dystrophy, lack of factor VIII in hemophilia A).",
    clinicalFeatures: "Affects males almost exclusively. Carrier females are usually unaffected but can have variable expression. Examples: Duchenne Muscular Dystrophy, Hemophilia A and B, Glucose-6-Phosphate Dehydrogenase (G6PD) deficiency. X-linked dominant disorders (e.g., Rett syndrome) are rarer.",
    diagnosis: "Family history showing inheritance pattern, clinical presentation, and genetic testing.",
    treatment: "Symptomatic and supportive. For example, factor replacement for hemophilia.",
    management: "Genetic counseling is very important. Carrier testing for female relatives can be offered.",
    prognosis: "Depends on the specific disorder, ranging from mild (G6PD deficiency) to severe and life-limiting (Duchenne muscular dystrophy).",
    notes: "The key inheritance rule for X-linked recessive disorders is the absence of male-to-male transmission.",
    filters: {
      etiology: ["X Chromosome Mutation", "Genetic"],
      clinical: ["Affects Males", "No Male-to-Male Transmission", "Carrier Females"],
      diagnosis: ["Genetic Testing", "Family Pedigree", "Clinical Phenotype"],
      treatment: ["Factor Replacement", "Supportive Care", "Genetic Counseling"]
    }
  },
  {
    id: "general23",
    name: "Trisomy 21 (Down Syndrome)",
    etiology: ["Aneuploidy (presence of an extra chromosome 21)"],
    pathogenesis: "The most common cause is meiotic nondisjunction of chromosome 21 during oogenesis, with the risk increasing with maternal age. The presence of a third copy of chromosome 21 leads to overexpression of genes on that chromosome (e.g., APP, DYRK1A), resulting in a complex phenotype affecting multiple organ systems.",
    morphology: "Characteristic facial features, congenital heart defects (especially atrioventricular septal defects), and neuropathologic changes similar to Alzheimer disease (amyloid plaques) that develop by middle age.",
    clinicalFeatures: "Flat facial profile, upslanting palpebral fissures, single palmar crease (simian crease), intellectual disability, hypotonia. Increased risk of duodenal atresia, Hirschsprung disease, acute lymphoblastic leukemia (ALL), and early-onset Alzheimer disease.",
    diagnosis: "Prenatal screening (ultrasound, maternal serum markers) followed by definitive diagnosis via karyotyping of fetal cells (from amniocentesis or CVS). Postnatal diagnosis is confirmed by karyotyping.",
    treatment: "No cure. Management is supportive and aimed at addressing specific medical issues (e.g., surgery for heart defects, special education).",
    management: "Multidisciplinary approach involving pediatricians, cardiologists, therapists (speech, physical, occupational), and educational support.",
    prognosis: "Life expectancy has increased significantly and is now over 60 years, but depends on the severity of associated conditions, especially congenital heart disease.",
    notes: "Down syndrome is the most common chromosomal disorder and the most common genetic cause of intellectual disability.",
    filters: {
      etiology: ["Trisomy 21", "Nondisjunction", "Advanced Maternal Age"],
      clinical: ["Intellectual Disability", "Flat Facies", "AV Septal Defect"],
      diagnosis: ["Karyotype", "Prenatal Screening", "FISH"],
      treatment: ["Symptomatic", "Surgical Correction", "Supportive Care"]
    }
  },
  {
    id: "general24",
    name: "Trisomy 18 (Edwards Syndrome)",
    etiology: ["Aneuploidy (presence of an extra chromosome 18)"],
    pathogenesis: "Caused by meiotic nondisjunction of chromosome 18, with risk increasing with maternal age. The extra genetic material disrupts normal development, leading to severe, widespread congenital abnormalities.",
    morphology: "Severe malformations including prominent occiput, micrognathia (small jaw), low-set ears, clenched hands with overlapping fingers (index over middle), and rocker-bottom feet. Congenital heart defects are almost universal.",
    clinicalFeatures: "Severe intellectual disability, failure to thrive, microcephaly, and characteristic physical anomalies. Most affected infants have life-threatening medical problems.",
    diagnosis: "Prenatal screening may show abnormalities. Diagnosis is confirmed by karyotyping.",
    treatment: "There is no cure. Care is palliative and supportive, focusing on comfort. Aggressive interventions are usually not pursued due to the grim prognosis.",
    management: "Focuses on supportive care for feeding difficulties, cardiac failure, and other complications. Hospice care is often involved.",
    prognosis: "Extremely poor. More than 90% of affected infants die within the first year of life, often within the first few weeks.",
    notes: "Key features include clenched hands with overlapping fingers and rocker-bottom feet.",
    filters: {
      etiology: ["Trisomy 18", "Nondisjunction"],
      clinical: ["Clenched Hands", "Rocker-Bottom Feet", "Micrognathia"],
      diagnosis: ["Karyotype", "Prenatal Ultrasound"],
      treatment: ["Palliative Care", "Supportive", "Hospice"]
    }
  },
  {
    id: "general25",
    name: "Trisomy 13 (Patau Syndrome)",
    etiology: ["Aneuploidy (presence of an extra chromosome 13)"],
    pathogenesis: "Caused by meiotic nondisjunction of chromosome 13. The extra copy of chromosome 13 leads to severe developmental defects, particularly those involving midline structures.",
    morphology: "Severe midline defects are characteristic: holoprosencephaly (failure of the forebrain to divide), cleft lip and/or palate, microphthalmia/anophthalmia (small/absent eyes), and polydactyly (extra fingers or toes). Severe congenital heart defects are common.",
    clinicalFeatures: "Severe intellectual disability, profound developmental delay, and multiple severe congenital malformations. Seizures and deafness are also common.",
    diagnosis: "Prenatal screening may suggest the diagnosis. Confirmed by karyotyping.",
    treatment: "No cure exists. Treatment is supportive and palliative.",
    management: "Care is focused on managing life-threatening conditions and providing comfort. Most infants do not survive long enough for extensive interventions.",
    prognosis: "Extremely poor. Over 80% of affected infants die within the first month of life.",
    notes: "The hallmark of Patau syndrome is the presence of severe midline defects, such as holoprosencephaly and cleft lip/palate.",
    filters: {
      etiology: ["Trisomy 13", "Nondisjunction"],
      clinical: ["Holoprosencephaly", "Cleft Lip/Palate", "Polydactyly"],
      diagnosis: ["Karyotype", "Prenatal Ultrasound"],
      treatment: ["Palliative Care", "Supportive", "Hospice"]
    }
  },
  {
    id: "general26",
    name: "Klinefelter Syndrome",
    etiology: ["Sex chromosome aneuploidy (presence of an extra X chromosome in a male, 47,XXY)"],
    pathogenesis: "Caused by meiotic nondisjunction of sex chromosomes during either oogenesis or spermatogenesis. The extra X chromosome leads to testicular dysgenesis, causing primary hypogonadism (low testosterone) and infertility.",
    morphology: "Testicular atrophy with hyalinization of seminiferous tubules and prominent Leydig cells. The testes are small and firm.",
    clinicalFeatures: "Tall stature with long limbs, gynecomastia (enlarged breasts), sparse body hair, and small testes. Patients are infertile due to azoospermia. There is an increased risk of learning disabilities, metabolic syndrome, and breast cancer.",
    diagnosis: "Often diagnosed during infertility workups or incidentally. Diagnosis is confirmed by karyotyping showing 47,XXY.",
    treatment: "Testosterone replacement therapy, started at puberty, is the mainstay of treatment. It helps promote development of secondary sexual characteristics, improves bone density, and can have positive effects on mood and energy.",
    management: "Includes testosterone therapy, fertility counseling (sperm extraction may be possible), and screening for associated conditions like breast cancer and diabetes.",
    prognosis: "Normal life expectancy. The main issues are infertility and the psychosocial aspects of hypogonadism.",
    notes: "Klinefelter syndrome is the most common cause of male hypogonadism and infertility.",
    filters: {
      etiology: ["47,XXY", "Sex Chromosome Nondisjunction"],
      clinical: ["Hypogonadism", "Gynecomastia", "Infertility", "Tall Stature"],
      diagnosis: ["Karyotype", "Low Testosterone", "High FSH/LH"],
      treatment: ["Testosterone Replacement", "Fertility Counseling"]
    }
  },
  {
    id: "general27",
    name: "Turner Syndrome",
    etiology: ["Sex chromosome monosomy (absence of one X chromosome in a female, 45,X)"],
    pathogenesis: "Caused by the complete or partial absence of an X chromosome in a female. This is the most common sex chromosome abnormality in females. The loss of genes from the second X chromosome, particularly the SHOX gene, leads to short stature and other developmental abnormalities.",
    morphology: "Streak ovaries (underdeveloped, fibrotic gonads), which leads to primary amenorrhea and infertility. Coarctation of the aorta and bicuspid aortic valve are common cardiac defects.",
    clinicalFeatures: "Short stature, webbed neck (cystic hygroma in infancy), broad chest with widely spaced nipples, and peripheral lymphedema at birth. Patients have primary amenorrhea and are infertile. Increased risk of cardiovascular abnormalities and autoimmune diseases (e.g., Hashimoto thyroiditis).",
    diagnosis: "Suspected based on clinical features. Confirmed by karyotyping showing 45,X or mosaicism (e.g., 45,X/46,XX).",
    treatment: "Growth hormone therapy to improve final height. Estrogen replacement therapy to induce puberty and maintain secondary sexual characteristics.",
    management: "Lifelong monitoring for cardiac, renal, and autoimmune complications. Fertility can sometimes be achieved with oocyte donation.",
    prognosis: "Life expectancy may be slightly reduced, primarily due to cardiovascular complications like aortic dissection. Quality of life is generally good with appropriate medical care.",
    notes: "The most common cause of primary amenorrhea is Turner Syndrome, characterized by streak ovaries.",
    filters: {
      etiology: ["45,X", "Monosomy X", "SHOX gene deletion"],
      clinical: ["Short Stature", "Webbed Neck", "Streak Ovaries", "Primary Amenorrhea"],
      diagnosis: ["Karyotype", "Low Estrogen", "High FSH/LH"],
      treatment: ["Growth Hormone", "Estrogen Replacement"]
    }
  },
  {
    id: "general28",
    name: "Cri-du-chat Syndrome",
    etiology: ["Deletion on the short arm of chromosome 5 (5p-)"],
    pathogenesis: "A partial deletion of the short arm (p arm) of chromosome 5. The loss of this genetic material leads to a constellation of birth defects and developmental issues.",
    morphology: "No specific pathognomonic morphology, but associated with various congenital anomalies.",
    clinicalFeatures: "The most characteristic feature is a high-pitched, cat-like cry in infancy, which is due to abnormal larynx development. Also associated with severe intellectual disability, microcephaly, and characteristic facial features (e.g., widely set eyes, low-set ears).",
    diagnosis: "Suspected based on the characteristic cry and clinical features. Diagnosis is confirmed by karyotyping or FISH analysis showing the 5p deletion.",
    treatment: "No cure. Treatment is supportive and symptomatic, including speech, physical, and occupational therapy.",
    management: "Focuses on maximizing developmental potential through early intervention and educational support.",
    prognosis: "Variable. Life expectancy can be normal if there are no severe organ defects, but individuals require lifelong care and support due to profound intellectual disability.",
    notes: "The name 'Cri-du-chat' (cat's cry) comes from the distinctive, high-pitched cry of affected infants.",
    filters: {
      etiology: ["Deletion 5p", "Chromosomal Deletion"],
      clinical: ["Cat-like Cry", "Intellectual Disability", "Microcephaly"],
      diagnosis: ["Karyotype", "FISH"],
      treatment: ["Supportive Care", "Therapy (Speech, Physical)"]
    }
  },
  {
    id: "general29",
    name: "Trinucleotide Repeat Expansion Disorders",
    etiology: ["Expansion of a segment of DNA containing a repeating sequence of three nucleotides"],
    pathogenesis: "Certain genes contain tandem trinucleotide repeats. In affected individuals, the number of repeats expands beyond a normal threshold. The mechanism of disease depends on the location of the repeat (coding vs. non-coding region) and the specific sequence. A key feature is 'anticipation,' where the disease becomes more severe and has an earlier onset in successive generations, often correlating with further expansion of the repeat.",
    morphology: "Varies by disorder. For example, caudate nucleus atrophy in Huntington disease.",
    clinicalFeatures: "Examples include: 1) Huntington Disease (CAG repeat): progressive neurodegeneration. 2) Myotonic Dystrophy (CTG repeat): muscle weakness and myotonia. 3) Fragile X Syndrome (CGG repeat): intellectual disability. 4) Friedreich Ataxia (GAA repeat): ataxia and cardiomyopathy.",
    diagnosis: "Clinical suspicion confirmed by genetic testing that specifically measures the number of repeats in the relevant gene.",
    treatment: "Generally supportive and symptomatic, as there are no cures.",
    management: "Multidisciplinary care to manage symptoms. Genetic counseling is essential due to the phenomenon of anticipation.",
    prognosis: "Progressive and often debilitating. Varies significantly between disorders.",
    notes: "The phenomenon of anticipation—worsening disease severity and earlier onset in later generations—is characteristic of trinucleotide repeat disorders.",
    filters: {
      etiology: ["Trinucleotide Repeat", "Genetic Expansion", "Anticipation"],
      clinical: ["Neurodegeneration", "Myotonia", "Ataxia", "Intellectual Disability"],
      diagnosis: ["Genetic Testing", "Repeat Number Analysis"],
      treatment: ["Supportive Care", "Symptomatic Management", "Genetic Counseling"]
    }
  },
  {
    id: "general30",
    name: "Genomic Imprinting Disorders",
    etiology: ["Differential expression of a gene depending on the parent of origin"],
    pathogenesis: "For certain genes, only one allele (either the maternal or paternal) is expressed, while the other is silenced by epigenetic mechanisms (imprinting), typically DNA methylation. Disease occurs when the normally expressed allele is deleted or mutated. The same deletion can cause two different diseases depending on whether it's on the maternal or paternal chromosome.",
    morphology: "Varies by syndrome.",
    clinicalFeatures: "Prader-Willi Syndrome: Caused by deletion of the paternal copy of a region on chromosome 15. Characterized by neonatal hypotonia, hyperphagia (insatiable hunger) and obesity in childhood, and intellectual disability. Angelman Syndrome: Caused by deletion of the maternal copy of the same region on chromosome 15. Characterized by severe intellectual disability, inappropriate laughter ('happy puppet'), seizures, and ataxia.",
    diagnosis: "Based on clinical features and confirmed by specialized genetic testing, such as methylation analysis, to detect the parent-of-origin-specific gene expression.",
    treatment: "Symptomatic and supportive. For Prader-Willi, strict dietary management is crucial. For Angelman, seizure control and therapy are key.",
    management: "Multidisciplinary care. Genetic counseling is complex.",
    prognosis: "Both are lifelong conditions requiring significant support.",
    notes: "Prader-Willi and Angelman syndromes are classic examples of imprinting, where deletion of the same genetic region (15q11-q13) causes different diseases depending on the parent of origin.",
    filters: {
      etiology: ["Genomic Imprinting", "Paternal Deletion", "Maternal Deletion", "Chromosome 15"],
      clinical: ["Hyperphagia (Prader-Willi)", "Inappropriate Laughter (Angelman)", "Intellectual Disability"],
      diagnosis: ["Methylation Analysis", "Genetic Testing"],
      treatment: ["Dietary Management", "Seizure Control", "Supportive Care"]
    }
  },
  {
    id: "general31",
    name: "Mitochondrial Inheritance Disorders",
    etiology: ["Mutations in mitochondrial DNA (mtDNA)"],
    pathogenesis: "Mitochondria, and their small circular DNA genome, are inherited exclusively from the mother via the ovum. Therefore, mitochondrial disorders are transmitted by maternal inheritance to all offspring. The severity of the disease can vary widely among family members due to 'heteroplasmy'—the presence of a mixed population of normal and mutant mtDNA within cells.",
    morphology: "Often show 'ragged red fibers' on muscle biopsy (Gomori trichrome stain), which are accumulations of abnormal mitochondria.",
    clinicalFeatures: "These disorders primarily affect tissues with high energy requirements, such as the central nervous system, skeletal muscle, and cardiac muscle. Examples include Leber Hereditary Optic Neuropathy (LHON), which causes progressive bilateral vision loss, and MELAS (Mitochondrial Encephalomyopathy, Lactic Acidosis, and Stroke-like episodes).",
    diagnosis: "Clinical suspicion, elevated lactic acid levels, characteristic muscle biopsy findings (ragged red fibers), and confirmation by genetic testing for mtDNA mutations.",
    treatment: "Largely supportive. No cures exist. Management may include vitamin and co-factor cocktails (e.g., coenzyme Q10) and symptomatic treatment.",
    management: "Focuses on managing symptoms like seizures, diabetes, and heart failure. Genetic counseling is important.",
    prognosis: "Generally poor and progressive.",
    notes: "Mitochondrial disorders are characterized by maternal inheritance and often affect high-energy tissues like muscle and brain.",
    filters: {
      etiology: ["Mitochondrial DNA Mutation", "Maternal Inheritance", "Heteroplasmy"],
      clinical: ["Myopathy", "Encephalopathy", "Lactic Acidosis", "Vision Loss"],
      diagnosis: ["Muscle Biopsy", "Ragged Red Fibers", "mtDNA testing"],
      treatment: ["Supportive Care", "Coenzyme Q10", "Symptomatic"]
    }
  },
  {
    id: "general32",
    name: "Benign vs. Malignant Neoplasms",
    etiology: ["Genetic mutations leading to uncontrolled cell proliferation"],
    pathogenesis: "Neoplasia is abnormal, uncontrolled cell growth. Benign tumors remain localized and cannot spread to distant sites. Malignant tumors (cancers) can invade surrounding tissues and metastasize to distant sites. This distinction is the most important in oncology.",
    morphology: "Benign: Well-differentiated (resemble parent tissue), slow-growing, well-circumscribed, often encapsulated, no metastasis. Malignant: Poorly differentiated (anaplastic), rapid and erratic growth, locally invasive, poorly circumscribed, capable of metastasis.",
    clinicalFeatures: "Benign tumors cause problems by mass effect (compression) or hormone production. Malignant tumors cause local destruction, systemic effects (cachexia, paraneoplastic syndromes), and death via metastasis.",
    diagnosis: "Biopsy and histologic examination is the gold standard to determine if a tumor is benign or malignant based on its microscopic features of differentiation, invasion, and cellular atypia.",
    treatment: "Benign: Often cured by surgical excision. Malignant: Requires more aggressive, multi-modal therapy including surgery, chemotherapy, radiation, and targeted therapies.",
    management: "Benign: Observation or local removal. Malignant: Complex staging, multi-modal treatment, and long-term surveillance.",
    prognosis: "Benign: Excellent. Malignant: Varies widely depending on the cancer type, grade, and stage, but is always more serious.",
    notes: "The defining feature that separates malignant from benign tumors is the ability to metastasize.",
    filters: {
      etiology: ["Uncontrolled Growth", "Genetic Mutation"],
      clinical: ["Localized Mass (Benign)", "Invasion (Malignant)", "Metastasis (Malignant)"],
      diagnosis: ["Biopsy", "Histopathology", "Differentiation"],
      treatment: ["Excision (Benign)", "Chemotherapy (Malignant)", "Radiation (Malignant)"]
    }
  },
  {
    id: "general33",
    name: "Oncogenes (General)",
    etiology: ["Gain-of-function mutations in proto-oncogenes"],
    pathogenesis: "Proto-oncogenes are normal genes that promote cell growth and proliferation. When a proto-oncogene undergoes a gain-of-function mutation, it becomes an oncogene, an altered gene that promotes uncontrolled cell growth. These mutations act in a dominant fashion, meaning only one mutated allele is sufficient to contribute to carcinogenesis. Mechanisms include point mutations, gene amplification, or chromosomal translocations.",
    morphology: "N/A (molecular concept).",
    clinicalFeatures: "Examples: RAS gene point mutations are common in many cancers (pancreas, colon). HER2/NEU (ERBB2) gene amplification in breast cancer. MYC gene translocation in Burkitt lymphoma. BCR-ABL translocation (Philadelphia chromosome) in Chronic Myeloid Leukemia (CML).",
    diagnosis: "Molecular testing of tumor tissue (e.g., sequencing, FISH, PCR) to identify specific oncogenic mutations. This is crucial for targeted therapy.",
    treatment: "Targeted therapies are designed to inhibit the specific protein products of oncogenes. For example, Imatinib for BCR-ABL in CML, or Trastuzumab (Herceptin) for HER2-positive breast cancer.",
    management: "Identifying the driving oncogene is a cornerstone of modern precision oncology.",
    prognosis: "The presence of certain oncogenes can be a prognostic marker and a predictor of response to targeted therapy.",
    notes: "Oncogenes are the 'gas pedals' of cell growth; gain-of-function mutations cause them to be stuck in the 'on' position.",
    filters: {
      etiology: ["Gain-of-function Mutation", "Proto-oncogene Activation"],
      clinical: ["Uncontrolled Proliferation", "RAS mutation", "HER2 amplification", "BCR-ABL fusion"],
      diagnosis: ["FISH", "PCR", "DNA Sequencing"],
      treatment: ["Targeted Therapy", "Imatinib", "Trastuzumab"]
    }
  },
  {
    id: "general34",
    name: "Tumor Suppressor Genes (General)",
    etiology: ["Loss-of-function mutations in genes that regulate cell growth"],
    pathogenesis: "Tumor suppressor genes are normal genes that inhibit cell proliferation, promote apoptosis, or repair DNA. They are the 'brakes' of the cell cycle. For cancer to occur, both alleles of a tumor suppressor gene must be inactivated (loss-of-function), according to Knudson's 'two-hit' hypothesis. This can happen through mutation, deletion, or epigenetic silencing.",
    morphology: "N/A (molecular concept).",
    clinicalFeatures: "Examples: RB gene mutations in retinoblastoma. TP53 ('guardian of the genome') mutations in most human cancers. APC mutations in familial adenomatous polyposis and colon cancer. BRCA1/2 mutations in hereditary breast and ovarian cancer.",
    diagnosis: "Genetic testing can identify germline mutations (e.g., in BRCA1/2) that confer a high lifetime risk of developing cancer.",
    treatment: "There are no direct therapies to replace a lost tumor suppressor. However, some drugs, like PARP inhibitors, are effective in cancers with BRCA mutations by exploiting synthetic lethality.",
    management: "Individuals with germline mutations require intensive surveillance (e.g., frequent mammograms) and may opt for prophylactic surgery (e.g., mastectomy).",
    prognosis: "Loss of key tumor suppressors, especially TP53, is often associated with aggressive tumors and poor prognosis.",
    notes: "Tumor suppressor genes are the 'brakes' for cell growth; loss-of-function mutations in both alleles are required for carcinogenesis (Knudson's two-hit hypothesis).",
    filters: {
      etiology: ["Loss-of-function Mutation", "Two-hit Hypothesis"],
      clinical: ["Loss of Growth Control", "RB mutation", "TP53 mutation", "BRCA mutation"],
      diagnosis: ["Genetic Testing", "Loss of Heterozygosity"],
      treatment: ["PARP Inhibitors", "Prophylactic Surgery", "Surveillance"]
    }
  },
  {
    id: "general35",
    name: "Genes Regulating Apoptosis in Cancer",
    etiology: ["Mutations that allow cancer cells to evade programmed cell death"],
    pathogenesis: "Evasion of apoptosis is a hallmark of cancer. This is often achieved by altering the balance between pro-apoptotic (e.g., BAX, BAK) and anti-apoptotic (e.g., BCL-2, BCL-XL) proteins. Overexpression of anti-apoptotic proteins or inactivation of pro-apoptotic proteins allows cancer cells to survive despite DNA damage and other stresses that would normally trigger cell death.",
    morphology: "N/A (molecular concept).",
    clinicalFeatures: "The classic example is Follicular Lymphoma, characterized by a t(14;18) translocation. This translocation places the BCL-2 gene next to the highly active immunoglobulin heavy chain promoter, leading to overexpression of the anti-apoptotic BCL-2 protein. The lymphoma cells do not proliferate rapidly, but they refuse to die.",
    diagnosis: "Immunohistochemistry can detect overexpression of proteins like BCL-2. FISH can detect the t(14;18) translocation.",
    treatment: "Drugs that target these pathways are being developed. Venetoclax is a BCL-2 inhibitor that promotes apoptosis and is effective in certain leukemias and lymphomas.",
    management: "Targeting apoptosis pathways is a key strategy in cancer therapy.",
    prognosis: "Overexpression of anti-apoptotic proteins can contribute to chemotherapy resistance and is often a poor prognostic factor.",
    notes: "The t(14;18) translocation in follicular lymphoma leads to overexpression of BCL-2, which prevents apoptosis and allows malignant cells to accumulate.",
    filters: {
      etiology: ["Apoptosis Evasion", "BCL-2 Overexpression"],
      clinical: ["Cell Immortality", "Follicular Lymphoma", "Chemoresistance"],
      diagnosis: ["FISH for t(14;18)", "Immunohistochemistry (BCL-2)"],
      treatment: ["BCL-2 Inhibitors", "Venetoclax"]
    }
  },
  {
    id: "general36",
    name: "DNA Repair Genes in Cancer",
    etiology: ["Loss-of-function mutations in genes responsible for repairing DNA damage"],
    pathogenesis: "Defects in DNA repair genes lead to genomic instability, causing a mutator phenotype where mutations accumulate rapidly throughout the genome. This accelerates the rate at which proto-oncogenes are activated and tumor suppressor genes are inactivated. Different repair pathways exist (e.g., mismatch repair, nucleotide excision repair, homologous recombination).",
    morphology: "N/A (molecular concept).",
    clinicalFeatures: "Hereditary Nonpolyposis Colon Cancer (HNPCC or Lynch Syndrome): Caused by germline mutations in mismatch repair genes (e.g., MSH2, MLH1). Leads to microsatellite instability and a high risk of colon, endometrial, and other cancers. Xeroderma Pigmentosum: Defect in nucleotide excision repair, leading to extreme sensitivity to UV light and a very high risk of skin cancer.",
    diagnosis: "Genetic testing for mutations in DNA repair genes. Tumor testing for microsatellite instability (MSI) is a hallmark of mismatch repair deficiency.",
    treatment: "Cancers with mismatch repair defects (MSI-high) are highly responsive to immunotherapy with checkpoint inhibitors (e.g., Pembrolizumab). Cancers with BRCA mutations (defective homologous recombination) are sensitive to PARP inhibitors.",
    management: "Intensive cancer screening for individuals with inherited defects in DNA repair genes.",
    prognosis: "While these defects drive cancer, they also create vulnerabilities (e.g., MSI-high tumors responding to immunotherapy) that can be exploited therapeutically.",
    notes: "Defects in DNA mismatch repair genes (MSH2, MLH1) cause Lynch Syndrome and result in microsatellite instability (MSI).",
    filters: {
      etiology: ["DNA Repair Defect", "Mismatch Repair Deficiency", "Genomic Instability"],
      clinical: ["Lynch Syndrome", "Xeroderma Pigmentosum", "Microsatellite Instability"],
      diagnosis: ["Genetic Testing", "MSI Testing"],
      treatment: ["Immunotherapy", "Checkpoint Inhibitors", "PARP Inhibitors"]
    }
  },

  {
    id: "general37",
    name: "Tumor Angiogenesis",
    etiology: ["Tumor cells stimulating the formation of new blood vessels"],
    pathogenesis: "Tumors cannot grow beyond 1-2 mm in diameter without a dedicated blood supply to provide nutrients and remove waste. To induce angiogenesis, tumor cells undergo an 'angiogenic switch' where they begin to secrete pro-angiogenic factors, most importantly Vascular Endothelial Growth Factor (VEGF). VEGF stimulates the proliferation and migration of endothelial cells, leading to the sprouting of new vessels from existing ones. These new tumor vessels are often leaky, dilated, and haphazardly organized.",
    morphology: "Histologically, tumors show evidence of newly formed blood vessels, which can be highlighted with endothelial markers like CD31.",
    clinicalFeatures: "Angiogenesis is essential for tumor growth and metastasis. The leaky nature of tumor vessels can contribute to peritumoral edema. The presence of a rich vascular supply is often a feature of aggressive cancers.",
    diagnosis: "The degree of angiogenesis (microvessel density) can be assessed on biopsy specimens and sometimes serves as a prognostic factor.",
    treatment: "Anti-angiogenic therapy is a key cancer treatment modality. Bevacizumab is a monoclonal antibody that binds to and neutralizes VEGF. Sunitinib and Sorafenib are small molecule tyrosine kinase inhibitors that block VEGF receptors.",
    management: "Anti-angiogenic agents are used in combination with chemotherapy for various cancers, including colorectal, lung, and renal cell carcinoma.",
    prognosis: "High levels of angiogenesis are generally associated with a poorer prognosis and increased risk of metastasis.",
    notes: "The 'angiogenic switch,' driven primarily by factors like VEGF, is a critical step that allows tumors to grow beyond a microscopic size and to metastasize.",
    filters: {
      etiology: ["VEGF Production", "Hypoxia"],
      clinical: ["Tumor Growth", "Metastasis", "Peritumoral Edema"],
      diagnosis: ["Microvessel Density", "CD31 Stain"],
      treatment: ["Anti-VEGF Therapy", "Bevacizumab", "Tyrosine Kinase Inhibitors"]
    }
  },
  {
    id: "general38",
    name: "Invasion and Metastasis",
    etiology: ["Malignant tumor cells spreading to distant sites"],
    pathogenesis: "Metastasis is the defining feature of malignancy and the primary cause of cancer-related death. It is a multi-step process: 1) Invasion: Malignant cells breach the underlying basement membrane. This involves loosening of cell-cell contacts (e.g., downregulation of E-cadherin) and degradation of the extracellular matrix (ECM) by enzymes like matrix metalloproteinases (MMPs). 2) Intravasation: Tumor cells enter blood vessels or lymphatic channels. 3) Survival in Circulation: Tumor cells must evade immune destruction. 4) Extravasation: Cells exit the circulation at a distant site. 5) Colonization: Cells proliferate and induce angiogenesis to form a new tumor (micrometastasis to macrometastasis).",
    morphology: "Metastatic deposits are secondary tumors found in organs distant from the primary site. Histologically, they typically resemble the primary tumor.",
    clinicalFeatures: "Symptoms depend on the site of metastasis (e.g., bone pain and fractures with bone metastases, seizures with brain metastases, jaundice with liver metastases).",
    diagnosis: "Imaging (CT, PET, MRI) is used to detect metastases. Biopsy of a metastatic lesion confirms the diagnosis and can help identify the primary tumor of origin.",
    treatment: "Metastatic disease is generally considered incurable (with some exceptions) and is treated with systemic therapies like chemotherapy, targeted therapy, or immunotherapy.",
    management: "Treatment is often palliative, aimed at controlling symptoms, slowing disease progression, and improving quality of life.",
    prognosis: "The presence of distant metastases (Stage IV disease) is the most important prognostic factor in cancer and is associated with a poor prognosis.",
    notes: "The metastatic cascade involves invasion of the ECM, intravasation into vessels, survival in circulation, extravasation, and colonization at a distant site.",
    filters: {
      etiology: ["Malignancy", "Loss of E-cadherin"],
      clinical: ["Distant Tumors", "Stage IV Disease", "Organ Failure"],
      diagnosis: ["PET Scan", "CT Scan", "Biopsy of Metastasis"],
      treatment: ["Systemic Chemotherapy", "Palliative Care", "Immunotherapy"]
    }
  },
  {
    id: "general39",
    name: "Chemical Carcinogenesis",
    etiology: ["Exposure to chemical agents that cause genetic mutations"],
    pathogenesis: "A multi-step process involving initiation and promotion. 1) Initiation: A chemical carcinogen (or its active metabolite) causes permanent DNA damage (mutation). This is rapid and irreversible but not sufficient for tumor formation. 2) Promotion: Promoters (e.g., hormones, phenols) are non-mutagenic agents that stimulate the proliferation of the initiated cell, leading to the formation of a clonal population of mutated cells. Promoters' effects are reversible.",
    morphology: "Varies depending on the carcinogen and target tissue (e.g., hepatocellular carcinoma from aflatoxin, lung cancer from polycyclic aromatic hydrocarbons).",
    clinicalFeatures: "Examples: Polycyclic aromatic hydrocarbons in tobacco smoke causing lung cancer. Aflatoxin B1 (produced by Aspergillus) causing hepatocellular carcinoma. Asbestos causing mesothelioma. Naphthylamine in aniline dyes causing bladder cancer.",
    diagnosis: "A strong link is often established through epidemiologic studies. Diagnosis is made by biopsy of the resulting tumor.",
    treatment: "Treatment is for the specific cancer that develops.",
    management: "Prevention is key, involving avoidance of exposure to known carcinogens (e.g., smoking cessation, occupational safety measures).",
    prognosis: "Depends on the cancer type and stage at diagnosis.",
    notes: "Chemical carcinogenesis requires at least two steps: irreversible initiation (DNA mutation) followed by reversible promotion (cell proliferation).",
    filters: {
      etiology: ["Carcinogen Exposure", "DNA Damage", "Initiation and Promotion"],
      clinical: ["Lung Cancer (Smoking)", "Mesothelioma (Asbestos)", "Bladder Cancer (Dyes)"],
      diagnosis: ["Epidemiology", "Biopsy"],
      treatment: ["Prevention", "Smoking Cessation", "Cancer-specific therapy"]
    }
  },
  {
    id: "general40",
    name: "Radiation Carcinogenesis",
    etiology: ["Exposure to radiant energy (UV light, ionizing radiation)"],
    pathogenesis: "Both ultraviolet (UV) and ionizing radiation are carcinogenic. UV radiation (from sunlight) causes the formation of pyrimidine dimers in DNA. If the nucleotide excision repair pathway is overwhelmed or defective (as in xeroderma pigmentosum), mutations can result, leading to skin cancers. Ionizing radiation (from X-rays, nuclear fallout) causes chromosome breakage, translocations, and point mutations, leading to a variety of solid tumors and leukemias.",
    morphology: "Skin cancers (basal cell carcinoma, squamous cell carcinoma, melanoma) on sun-exposed skin. Papillary thyroid carcinoma is strongly associated with ionizing radiation exposure.",
    clinicalFeatures: "Skin cancers are the most common malignancy in humans, strongly linked to UV exposure. There is a latency period of years to decades between radiation exposure and cancer development. Survivors of atomic bombs and nuclear accidents have increased rates of leukemia, thyroid, breast, and lung cancer.",
    diagnosis: "Biopsy of the resulting tumor.",
    treatment: "Treatment is for the specific cancer that develops.",
    management: "Prevention includes sun protection (for UV) and minimizing medical and occupational exposure to ionizing radiation.",
    prognosis: "Depends on the cancer type and stage.",
    notes: "UV radiation causes pyrimidine dimers leading to skin cancer, while ionizing radiation causes chromosome breaks and is strongly associated with leukemias and papillary thyroid cancer.",
    filters: {
      etiology: ["UV Radiation", "Ionizing Radiation", "DNA Damage"],
      clinical: ["Skin Cancer", "Leukemia", "Papillary Thyroid Cancer"],
      diagnosis: ["Biopsy", "History of Exposure"],
      treatment: ["Sun Protection", "Cancer-specific therapy"]
    }
  },
  {
    id: "general41",
    name: "Viral & Microbial Carcinogenesis",
    etiology: ["Infection with oncogenic viruses or bacteria"],
    pathogenesis: "Oncogenic microbes can cause cancer through various mechanisms. Oncogenic DNA viruses (e.g., HPV, EBV, HBV) integrate their DNA into the host genome and produce viral proteins that inactivate tumor suppressors (e.g., HPV E6/E7 proteins inactivating p53/RB) and promote cell proliferation. Oncogenic RNA viruses (e.g., HTLV-1) can produce proteins that activate signaling pathways. The bacterium H. pylori causes chronic inflammation, which leads to gastric adenocarcinoma and MALT lymphoma.",
    morphology: "Varies by microbe and cancer type.",
    clinicalFeatures: "HPV: Cervical, anal, and oropharyngeal cancer. EBV: Burkitt lymphoma, nasopharyngeal carcinoma. HBV/HCV: Hepatocellular carcinoma. HTLV-1: Adult T-cell leukemia/lymphoma. H. pylori: Gastric adenocarcinoma and MALT lymphoma.",
    diagnosis: "Detection of the microbe or its DNA/proteins in tumor tissue. Biopsy of the tumor confirms the cancer diagnosis.",
    treatment: "Prevention through vaccination (e.g., HPV, HBV vaccines). Treatment of the infection can sometimes prevent or treat the cancer (e.g., antibiotics for H. pylori-induced MALT lymphoma). Otherwise, standard cancer therapy is used.",
    management: "Vaccination and screening programs (e.g., Pap smears for HPV-related cervical changes) are critical for prevention.",
    prognosis: "Depends on the specific cancer and stage.",
    notes: "HPV is a major cause of cervical cancer through the actions of its E6 and E7 oncoproteins, which inhibit p53 and RB, respectively.",
    filters: {
      etiology: ["HPV", "EBV", "HBV/HCV", "H. pylori"],
      clinical: ["Cervical Cancer", "Hepatocellular Carcinoma", "Gastric Cancer", "Burkitt Lymphoma"],
      diagnosis: ["PCR", "Serology", "Biopsy"],
      treatment: ["Vaccination", "Antibiotics", "Antivirals", "Cancer-specific therapy"]
    }
  },
  {
    id: "general42",
    name: "Paraneoplastic Syndromes",
    etiology: ["Symptoms in cancer patients not directly caused by tumor invasion or metastasis"],
    pathogenesis: "Caused by substances (hormones, cytokines) secreted by the tumor or by an immune response against the tumor that cross-reacts with normal tissues. These syndromes can be the earliest manifestation of a cancer.",
    morphology: "The morphology relates to the underlying cancer, not the syndrome itself.",
    clinicalFeatures: "Examples: 1) Cushing Syndrome (ectopic ACTH production, often by small cell lung cancer). 2) SIADH (ectopic ADH, often by small cell lung cancer). 3) Hypercalcemia (PTHrP production, often by squamous cell lung cancer). 4) Lambert-Eaton Myasthenic Syndrome (antibodies against presynaptic calcium channels, often with small cell lung cancer). 5) Acanthosis Nigricans (often with gastric adenocarcinoma).",
    diagnosis: "Recognition of the clinical syndrome should prompt a search for an underlying malignancy. Diagnosis involves measuring the ectopic hormone or identifying the specific autoantibody.",
    treatment: "The primary treatment is to treat the underlying cancer. Symptomatic treatment can also be used (e.g., bisphosphonates for hypercalcemia).",
    management: "Managing the paraneoplastic syndrome can be crucial for patient quality of life and may be necessary before cancer treatment can begin.",
    prognosis: "The prognosis is determined by the underlying cancer. The syndrome itself can cause significant morbidity and mortality.",
    notes: "Paraneoplastic syndromes are 'remote effects' of a tumor; for example, small cell lung cancer is notorious for causing Cushing syndrome (ACTH) and SIADH (ADH).",
    filters: {
      etiology: ["Ectopic Hormone", "Autoantibody", "Cytokines"],
      clinical: ["Cushing Syndrome", "SIADH", "Hypercalcemia", "Lambert-Eaton"],
      diagnosis: ["Hormone Levels", "Autoantibody Testing", "Search for Malignancy"],
      treatment: ["Treat Underlying Cancer", "Symptomatic Management"]
    }
  },
  {
    id: "general43",
    name: "Tumor Grading and Staging",
    etiology: ["Systems for classifying cancers to guide treatment and predict prognosis"],
    pathogenesis: "N/A. These are classification systems.",
    morphology: "Grading is based on the microscopic appearance of the tumor. Staging is based on the gross and microscopic spread of the tumor.",
    clinicalFeatures: "Grade: Describes the degree of differentiation of tumor cells. Low-grade (Grade I) tumors are well-differentiated and resemble normal cells. High-grade (Grade III/IV) tumors are poorly differentiated or anaplastic and show little resemblance to normal tissue. Stage: Describes the extent of tumor spread. The TNM system is most common: T for primary Tumor size and invasiveness, N for regional lymph Node involvement, and M for distant Metastasis.",
    diagnosis: "Grading is determined by a pathologist from a biopsy specimen. Staging is determined by a combination of clinical exam, imaging (CT/PET), and pathologic findings from surgery.",
    treatment: "Both grade and stage are critical for determining the treatment plan. For example, a low-grade, early-stage tumor might be cured with surgery alone, while a high-grade, late-stage tumor will require systemic therapy.",
    management: "Staging provides a standardized language for oncologists to assess prognosis and plan therapy.",
    prognosis: "Stage is the single most important prognostic factor for most cancers. Grade is also a significant prognostic factor.",
    notes: "Grade is how 'ugly' the cells look under a microscope (differentiation), while Stage is how far the cancer has spread (TNM). Stage is more important for prognosis.",
    filters: {
      etiology: ["Cancer Classification"],
      clinical: ["Grade (Differentiation)", "Stage (Spread)", "TNM System"],
      diagnosis: ["Pathology (Grade)", "Imaging/Surgery (Stage)"],
      treatment: ["Guides Therapy", "Prognostication"]
    }
  },
  {
    id: "general44",
    name: "Tumor Markers",
    etiology: ["Substances produced by tumor cells or the body in response to a tumor"],
    pathogenesis: "These markers can be enzymes, hormones, or other proteins that are released into the circulation and can be measured in the blood. They are generally not specific or sensitive enough for primary cancer screening in the general population.",
    morphology: "N/A. These are biochemical markers.",
    clinicalFeatures: "Uses: 1) Population screening in high-risk groups (e.g., AFP for hepatocellular carcinoma). 2) Aiding diagnosis in specific contexts. 3) Determining prognosis. 4) Most importantly, monitoring for disease recurrence after treatment or assessing response to therapy. Examples: PSA (Prostate cancer), CEA (Colorectal cancer), AFP (Hepatocellular carcinoma, yolk sac tumors), hCG (Choriocarcinoma, testicular tumors), CA-125 (Ovarian cancer), CA 19-9 (Pancreatic cancer).",
    diagnosis: "Measured via blood tests (immunoassays). Elevated levels must be interpreted in the clinical context, as they can be elevated in benign conditions as well.",
    treatment: "The marker itself is not treated, but its levels guide treatment decisions.",
    management: "Serial measurement of a relevant tumor marker is standard practice for monitoring many cancers after initial treatment.",
    prognosis: "The degree of elevation or the rate of decline after treatment can have significant prognostic value.",
    notes: "Tumor markers are most useful for monitoring disease recurrence, not for initial diagnosis, with PSA being a controversial exception.",
    filters: {
      etiology: ["Tumor Secretion", "Host Response"],
      clinical: ["PSA (Prostate)", "CEA (Colon)", "CA-125 (Ovary)", "AFP (Liver)"],
      diagnosis: ["Blood Test", "Immunoassay"],
      treatment: ["Monitoring Recurrence", "Assessing Response"]
    }
  },

  {
    id: "general45",
    name: "Autophagy",
    etiology: ["Nutrient Deprivation", "Cellular Stress", "Misfolded Proteins"],
    pathogenesis: "Autophagy ('self-eating') is a survival mechanism where a cell degrades its own components within lysosomes. A double-membraned vesicle called an autophagosome forms around a portion of cytoplasm or damaged organelles. This vesicle then fuses with a lysosome, and the contents are degraded and recycled to provide nutrients and energy for the cell. It is a key mechanism for clearing misfolded proteins and damaged organelles.",
    morphology: "Microscopically, the key feature is the presence of autophagic vacuoles (autophagosomes) in the cytoplasm. These can be visualized by electron microscopy or by staining for specific autophagy-related proteins like LC3.",
    clinicalFeatures: "Autophagy plays a role in many physiologic and pathologic processes. It is critical during starvation. Dysregulation of autophagy is implicated in cancer (where it can either promote survival or death of tumor cells), neurodegenerative diseases (like Alzheimer's and Parkinson's, where it fails to clear protein aggregates), and infectious diseases.",
    diagnosis: "Primarily a research tool, diagnosed by electron microscopy or by detecting autophagy markers (e.g., LC3-II) via Western blot or immunohistochemistry.",
    treatment: "Modulation of autophagy is a therapeutic target. For example, Chloroquine and Hydroxychloroquine inhibit autophagy and are used in combination with chemotherapy to enhance tumor cell death.",
    management: "N/A (fundamental cellular process).",
    prognosis: "N/A (fundamental cellular process).",
    notes: "Autophagy is a cellular housekeeping process that recycles damaged organelles and proteins to maintain homeostasis and provide energy during stress.",
    filters: {
      etiology: ["Starvation", "Cell Stress", "Protein Aggregates"],
      clinical: ["Neurodegeneration", "Cancer", "Cell Survival"],
      diagnosis: ["Electron Microscopy", "LC3 Staining"],
      treatment: ["Autophagy Inhibitors", "Chloroquine"]
    }
  },
  {
    id: "general46",
    name: "Intracellular Accumulations",
    etiology: ["Abnormal Metabolism", "Protein Folding Defects", "Lack of Enzyme", "Ingestion of Indigestible Materials"],
    pathogenesis: "Cells may accumulate abnormal amounts of various substances. This can be harmless or cause severe injury. The four main pathways are: 1) Abnormal metabolism, as in fatty liver (steatosis). 2) Defective protein folding and transport, leading to accumulation of abnormal proteins. 3) Lack of a critical enzyme, as in lysosomal storage diseases. 4) Ingestion of indigestible materials, like carbon particles (anthracosis).",
    morphology: "Varies with the substance: Lipid appears as clear vacuoles (steatosis). Glycogen appears as clear vacuoles (in diabetes). Proteins appear as eosinophilic droplets (e.g., Russell bodies in plasma cells). Pigments can be exogenous (carbon) or endogenous (lipofuscin, hemosiderin).",
    clinicalFeatures: "Depends on the substance and location. Steatosis can lead to cirrhosis. Proteinopathies can lead to neurodegeneration. Lysosomal storage diseases cause severe multisystemic issues. Anthracosis is generally harmless.",
    diagnosis: "Histologic examination with special stains is often required. For example, Oil Red O or Sudan Black for lipids, PAS for glycogen, and Prussian blue for iron (hemosiderin).",
    treatment: "Aimed at the underlying cause, if possible (e.g., controlling diabetes to reduce glycogen accumulation).",
    management: "Management of the underlying metabolic or genetic defect.",
    prognosis: "Varies from harmless (lipofuscin) to fatal (some lysosomal storage diseases).",
    notes: "Intracellular accumulations represent a manifestation of metabolic derangement, with steatosis (fat) in the liver being the most common example.",
    filters: {
      etiology: ["Metabolic Defect", "Enzyme Deficiency", "Indigestible Material"],
      clinical: ["Steatosis", "Protein Aggregates", "Pigmentation"],
      diagnosis: ["Histology", "Special Stains", "PAS Stain", "Prussian Blue"],
      treatment: ["Treat Underlying Cause"]
    }
  },
  {
    id: "general47",
    name: "Cellular Aging",
    etiology: ["Multifactorial process involving genetic and environmental factors"],
    pathogenesis: "Cellular aging is the result of a progressive decline in cellular function and viability. Key mechanisms include: 1) DNA Damage: Accumulation of mutations over time. 2) Cellular Senescence: A state of irreversible growth arrest triggered by stresses like telomere shortening. Senescent cells remain metabolically active and secrete pro-inflammatory factors. 3) Telomere Attrition: Progressive shortening of chromosome ends with each cell division, eventually leading to senescence. 4) Defective Protein Homeostasis: Impaired function of chaperones and proteasomes leads to accumulation of misfolded proteins.",
    morphology: "Aged cells may show irregular nuclei, vacuolated mitochondria, and reduced endoplasmic reticulum. Accumulation of lipofuscin pigment ('wear-and-tear' pigment) is common.",
    clinicalFeatures: "Manifests as a decline in organ function, reduced ability to respond to stress, and increased susceptibility to diseases like cancer, heart disease, and neurodegeneration.",
    diagnosis: "N/A (physiologic process).",
    treatment: "No proven anti-aging therapies exist. Research focuses on targeting pathways like telomerase activation or clearing senescent cells (senolytics).",
    management: "Lifestyle interventions like caloric restriction and exercise have been shown to promote healthy aging.",
    prognosis: "Aging is a universal and inevitable process.",
    notes: "A key mechanism of cellular aging is telomere shortening, which limits the number of times a cell can divide (the Hayflick limit) and leads to replicative senescence.",
    filters: {
      etiology: ["DNA Damage", "Telomere Shortening", "Protein Misfolding"],
      clinical: ["Decreased Organ Function", "Senescence", "Lipofuscin"],
      diagnosis: ["N/A"],
      treatment: ["Caloric Restriction", "Exercise", "Senolytics (research)"]
    }
  },
  {
    id: "general48",
    name: "Chemical Mediators of Inflammation",
    etiology: ["Cell or plasma-derived molecules that orchestrate the inflammatory response"],
    pathogenesis: "These mediators are generated or released in response to an inflammatory stimulus. They have short half-lives and are tightly regulated. Key examples include: 1) Vasoactive Amines (Histamine): Released from mast cells; causes vasodilation and increased vascular permeability. 2) Arachidonic Acid Metabolites: Prostaglandins (cause vasodilation, pain, fever) and Leukotrienes (cause vasoconstriction, bronchospasm, increased permeability). 3) Cytokines (TNF, IL-1, IL-6): Proteins that mediate systemic effects like fever and acute-phase protein synthesis. 4) Complement System: Plasma proteins that, when activated, opsonize pathogens, promote inflammation, and form the Membrane Attack Complex (MAC).",
    morphology: "N/A (molecular concept).",
    clinicalFeatures: "These mediators are responsible for the cardinal signs of inflammation: redness and heat (vasodilation by histamine, prostaglandins), swelling (increased permeability by histamine, leukotrienes), pain (prostaglandins, bradykinin), and fever (TNF, IL-1).",
    diagnosis: "Measurement of mediators like C-reactive protein (CRP), an acute-phase protein stimulated by IL-6, is a common clinical test for inflammation.",
    treatment: "Anti-inflammatory drugs target these mediators. NSAIDs inhibit prostaglandin synthesis. Antihistamines block histamine receptors. Corticosteroids have broad anti-inflammatory effects. Biologics can target specific cytokines like TNF.",
    management: "Pharmacologic blockade of these mediators is a cornerstone of treating inflammatory diseases.",
    prognosis: "N/A (fundamental process).",
    notes: "Histamine is the key mediator of the immediate transient phase of increased vascular permeability, while prostaglandins are responsible for pain and fever.",
    filters: {
      etiology: ["Inflammatory Stimulus"],
      clinical: ["Pain", "Fever", "Vasodilation", "Permeability"],
      diagnosis: ["Elevated CRP"],
      treatment: ["NSAIDs", "Antihistamines", "Corticosteroids", "Anti-TNF"]
    }
  },
  {
    id: "general49",
    name: "Outcomes of Acute Inflammation",
    etiology: ["The result of the battle between the injurious agent and the host response"],
    pathogenesis: "Acute inflammation can have several outcomes: 1) Complete Resolution: The ideal outcome, involving neutralization of the stimulus, clearance of mediators and inflammatory cells, and replacement of injured cells, restoring normal function. 2) Healing by Fibrosis (Scarring): Occurs after substantial tissue destruction or in tissues that do not regenerate. The area is filled by connective tissue. 3) Abscess Formation: A localized collection of pus (neutrophils, necrotic cells, edema fluid), typically seen with pyogenic bacterial infections. 4) Progression to Chronic Inflammation: Occurs when the acute response cannot be resolved, due to persistence of the injurious agent or interference with the normal healing process.",
    morphology: "Resolution leaves no trace. Fibrosis results in a scar. An abscess is a cavity filled with pus, often walled off by fibrous tissue. Chronic inflammation shows a mononuclear cell infiltrate.",
    clinicalFeatures: "Resolution leads to return of normal function. A scar may cause functional deficits. An abscess presents as a painful, fluctuant mass. Chronic inflammation leads to persistent, smoldering symptoms.",
    diagnosis: "Based on clinical course and histologic findings.",
    treatment: "Depends on the outcome. Abscesses require drainage. Chronic inflammation may require long-term anti-inflammatory therapy.",
    management: "Guiding the inflammatory process towards resolution is the goal of therapy.",
    prognosis: "Varies from excellent (resolution) to poor (progression to chronic inflammation with organ failure).",
    notes: "The four principal outcomes of acute inflammation are: complete resolution, healing by fibrosis, abscess formation, or progression to chronic inflammation.",
    filters: {
      etiology: ["Acute Inflammatory Process"],
      clinical: ["Resolution", "Scarring", "Abscess", "Chronic Disease"],
      diagnosis: ["Clinical Course", "Histopathology"],
      treatment: ["Drainage", "Anti-inflammatories"]
    }
  },
  {
    id: "general50",
    name: "Tissue Regeneration vs. Repair",
    etiology: ["The body's response to tissue injury"],
    pathogenesis: "The healing of damaged tissue occurs by two processes: 1) Regeneration: The replacement of damaged components to return to a normal state. This occurs in tissues with high proliferative capacity (labile tissues like skin and gut) or in parenchymal organs with stable cell populations (like the liver), provided the connective tissue framework is intact. 2) Repair (Scar Formation): Occurs when injured tissues are incapable of regeneration or when the supporting structures are severely damaged. The damaged area is replaced by connective (fibrous) tissue, resulting in a scar. This provides structural stability but results in loss of function.",
    morphology: "Regeneration restores normal tissue architecture. Repair results in a scar composed of dense collagen.",
    clinicalFeatures: "The ability of tissues to regenerate depends on their cell type: Labile (continuously dividing, e.g., epithelia), Stable (quiescent but can divide, e.g., liver, kidney), and Permanent (non-proliferative, e.g., neurons, cardiac muscle). Permanent tissues heal only by scar formation.",
    diagnosis: "N/A (fundamental process).",
    treatment: "Therapeutic strategies aim to promote regeneration over scarring (e.g., using stem cells or growth factors in research settings).",
    management: "Managing wounds to favor regeneration where possible.",
    prognosis: "Regeneration leads to full functional recovery. Scarring leads to permanent functional loss.",
    notes: "Regeneration restores normal tissue, while repair patches the defect with a fibrous scar. Neurons and cardiac muscle are permanent tissues that heal only by repair.",
    filters: {
      etiology: ["Tissue Injury"],
      clinical: ["Labile Tissues", "Stable Tissues", "Permanent Tissues"],
      diagnosis: ["N/A"],
      treatment: ["Stem Cell Therapy (research)"]
    }
  },
  {
    id: "general51",
    name: "Angiogenesis in Tissue Repair",
    etiology: ["Formation of new blood vessels to support the healing process"],
    pathogenesis: "Angiogenesis is a critical process in healing by repair, as it is essential for the formation of granulation tissue. The process is driven by growth factors, primarily VEGF, released from inflammatory cells and damaged tissue. It involves: 1) Vasodilation and increased permeability of existing vessels. 2) Proteolytic degradation of the basement membrane. 3) Migration and proliferation of endothelial cells toward the injury. 4) Maturation of endothelial cells and formation of capillary tubes.",
    morphology: "Histologically, this is seen as numerous small, thin-walled capillaries within the granulation tissue, which gives it a pink, granular appearance.",
    clinicalFeatures: "Granulation tissue, which is rich in new blood vessels and fibroblasts, is the hallmark of tissue repair. It is soft, pink, and bleeds easily.",
    diagnosis: "Visual inspection of a healing wound shows granulation tissue. Histology confirms the presence of angiogenesis.",
    treatment: "N/A (natural process). In chronic wounds, promoting angiogenesis can be a therapeutic goal.",
    management: "Proper wound care provides an optimal environment for granulation tissue formation.",
    prognosis: "Effective angiogenesis is essential for proper wound healing.",
    notes: "Angiogenesis, driven by VEGF, is a cornerstone of forming granulation tissue, which provides the vascular framework needed for laying down new connective tissue.",
    filters: {
      etiology: ["Tissue Injury", "Hypoxia"],
      clinical: ["Granulation Tissue", "Wound Healing"],
      diagnosis: ["Histology", "Clinical Observation"],
      treatment: ["Wound Care"]
    }
  },
  {
    id: "general52",
    name: "Factors Impeding Repair",
    etiology: ["Local and systemic factors that interfere with the normal healing process"],
    pathogenesis: "Multiple factors can impair wound healing: 1) Infection: The single most important cause of delayed healing. 2) Poor Perfusion: Due to arteriosclerosis, diabetes, or obstruction, reducing the supply of oxygen and nutrients. 3) Foreign Bodies: Such as fragments of steel, glass, or even sutures. 4) Nutritional Deficiency: Especially Vitamin C (collagen synthesis) and protein. 5) Glucocorticoids (Steroids): Have a well-documented anti-inflammatory effect that can inhibit fibrosis. 6) Mechanical Factors: Increased local pressure or torsion can cause wounds to dehisce. 7) Type and Extent of Injury.",
    morphology: "A non-healing wound may appear as a chronic ulcer, with persistent inflammation and lack of mature granulation tissue or re-epithelialization.",
    clinicalFeatures: "Presents as a wound that fails to heal in a timely manner, a wound that breaks down (dehiscence), or a chronic ulcer. Diabetic foot ulcers are a classic example.",
    diagnosis: "Clinical evaluation of the wound and assessment for underlying systemic or local inhibitory factors.",
    treatment: "Treatment involves correcting the underlying problem: debridement and antibiotics for infection, improving perfusion, nutritional support, and optimizing wound care.",
    management: "A holistic approach is required, addressing all factors that may be contributing to poor healing.",
    prognosis: "Depends on the ability to correct the underlying inhibitory factors.",
    notes: "Infection is the most important local factor that delays wound healing, while poor perfusion (e.g., in diabetes) is a critical systemic cause.",
    filters: {
      etiology: ["Infection", "Poor Perfusion", "Malnutrition", "Steroids"],
      clinical: ["Chronic Ulcer", "Wound Dehiscence", "Delayed Healing"],
      diagnosis: ["Clinical Evaluation"],
      treatment: ["Debridement", "Antibiotics", "Nutritional Support"]
    }
  },
  {
    id: "general53",
    name: "Complex Multigenic Disorders",
    etiology: ["Combined effects of multiple genes and environmental factors"],
    pathogenesis: "Also known as multifactorial inheritance, these disorders are caused by the additive effect of several gene variants (polymorphisms), each contributing a small amount to disease risk, combined with environmental influences. The genetic variants are common in the population, but a specific combination in one individual, along with environmental triggers, surpasses a liability threshold and leads to disease.",
    morphology: "Varies widely with the disease (e.g., atherosclerotic plaques in coronary artery disease, joint destruction in rheumatoid arthritis).",
    clinicalFeatures: "These are some of the most common diseases in adults. Examples include hypertension, type 2 diabetes mellitus, coronary artery disease, autoimmune diseases, and psychiatric disorders like schizophrenia. The disorders tend to run in families, but do not follow a simple Mendelian inheritance pattern.",
    diagnosis: "Diagnosis is based on clinical criteria for the specific disease (e.g., blood pressure measurement for hypertension, blood glucose for diabetes). Genetic testing is generally not used for diagnosis but for risk assessment in some cases.",
    treatment: "Treatment is aimed at the disease itself and often involves lifestyle modifications (addressing the environmental component) and pharmacotherapy.",
    management: "Focuses on managing the disease and reducing risk factors.",
    prognosis: "Highly variable. These are typically chronic conditions that require lifelong management.",
    notes: "Complex multigenic disorders, like hypertension and type 2 diabetes, result from a combination of genetic susceptibility and environmental triggers.",
    filters: {
      etiology: ["Multiple Genes", "Environmental Factors", "Polymorphisms"],
      clinical: ["Hypertension", "Type 2 Diabetes", "Coronary Artery Disease"],
      diagnosis: ["Clinical Criteria", "Risk Factor Assessment"],
      treatment: ["Lifestyle Modification", "Pharmacotherapy"]
    }
  },
  {
    id: "general54",
    name: "Molecular Genetic Diagnosis",
    etiology: ["Laboratory techniques used to detect genetic mutations"],
    pathogenesis: "N/A. These are diagnostic methods.",
    morphology: "N/A.",
    clinicalFeatures: "Key techniques include: 1) Karyotyping: Analysis of the entire chromosome complement, stained and organized in order. Used to detect large-scale changes like aneuploidy (Trisomy 21) or major translocations (Philadelphia chromosome). 2) Fluorescence In Situ Hybridization (FISH): Uses fluorescent DNA probes that bind to specific chromosome regions. Used to detect deletions (Cri-du-chat), amplifications (HER2), or translocations with higher resolution than karyotyping. 3) Polymerase Chain Reaction (PCR): Amplifies small fragments of DNA, allowing for detection of specific mutations, infectious agents, or trinucleotide repeat expansions. 4) Microarrays (Comparative Genomic Hybridization - CGH): Can analyze the entire genome for small deletions or duplications (copy number variants).",
    diagnosis: "These tests are used to diagnose genetic disorders, identify carriers, perform prenatal diagnosis, and guide cancer therapy.",
    treatment: "The results of these tests guide treatment decisions, genetic counseling, and prognostic assessment.",
    management: "Integral to modern medicine, especially in pediatrics, oncology, and obstetrics.",
    prognosis: "N/A.",
    notes: "Karyotyping looks at whole chromosomes, FISH looks at specific gene locations, and PCR amplifies specific DNA sequences for detailed analysis.",
    filters: {
      etiology: ["Diagnostic Technique"],
      clinical: ["Detecting Mutations", "Diagnosing Genetic Disease"],
      diagnosis: ["Karyotype", "FISH", "PCR", "Microarray"],
      treatment: ["Guides Therapy", "Genetic Counseling"]
    }
  },
  {
    id: "general55",
    name: "Cancer Epidemiology",
    etiology: ["The study of the distribution and determinants of cancer in populations"],
    pathogenesis: "N/A. This is an epidemiologic field.",
    morphology: "N/A.",
    clinicalFeatures: "Provides insights into cancer causation and prevention. Key findings include: 1) Geographic Variation: Stomach cancer is high in Japan; liver cancer is high in parts of Africa. These differences often point to environmental factors (diet, infections). 2) Environmental Factors: Tobacco use is the single most important environmental factor, linked to 90% of lung cancers. Diet, obesity, alcohol, and reproductive history are also major factors. 3) Age: Cancer incidence increases with age, due to the accumulation of somatic mutations. 4) Heredity: Inherited mutations contribute to 5-10% of cancers (e.g., BRCA1/2).",
    diagnosis: "Epidemiologic studies (cohort, case-control) are used to identify risk factors.",
    treatment: "N/A.",
    management: "The findings from cancer epidemiology are the foundation for public health interventions and prevention strategies (e.g., anti-smoking campaigns, vaccination programs).",
    prognosis: "N/A.",
    notes: "Cancer epidemiology identifies risk factors, with tobacco use being the most significant avoidable cause of cancer death worldwide.",
    filters: {
      etiology: ["Population Study"],
      clinical: ["Geographic Variation", "Environmental Risk Factors", "Age", "Heredity"],
      diagnosis: ["Epidemiologic Studies"],
      treatment: ["Prevention Strategies", "Public Health"]
    }
  }
];

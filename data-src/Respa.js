const pathoData= [
  {
    id: "Resp1",
    name: "Allergic Rhinitis",
    etiology: ["Type I Hypersensitivity", "Environmental Allergens (Pollen, Dust Mites)"],
    pathogenesis: "Allergic rhinitis is an IgE-mediated Type I hypersensitivity reaction to airborne allergens. Initial exposure (sensitization) causes production of IgE specific to the allergen, which then coats the surface of mast cells in the nasal mucosa. Upon re-exposure, the allergen cross-links the IgE on these mast cells, triggering immediate degranulation. This releases pre-formed mediators like histamine and tryptase (early phase), causing vasodilation, increased vascular permeability, and mucus production. This is followed by a late-phase reaction (hours later) involving the recruitment of eosinophils, neutrophils, and T-cells, which sustains the inflammation.",
    morphology: "The nasal mucosa appears pale, boggy, and edematous due to submucosal edema. There is a prominent infiltration of inflammatory cells, most notably eosinophils, as well as mast cells and lymphocytes. The mucus produced is typically thin and watery. Chronic cases can lead to the development of nasal polyps.",
    clinicalFeatures: "Characterized by paroxysms of sneezing, clear and watery nasal discharge (rhinorrhea), and nasal itching. Nasal congestion from mucosal edema is prominent. Itching of the eyes (allergic conjunctivitis), palate, and pharynx is common. Patients may have a horizontal nasal crease from repeatedly rubbing the nose upwards (the 'allergic salute') and dark circles under the eyes ('allergic shiners') due to venous stasis.",
    diagnosis: "Diagnosis is primarily clinical, based on the characteristic history and symptoms. Allergy testing, either via a skin-prick test or serum-specific IgE tests (RAST), can be used to identify the specific causative allergens. A peripheral blood smear may show eosinophilia.",
    treatment: "The primary treatment is allergen avoidance. For symptomatic relief, intranasal corticosteroids (e.g., fluticasone, mometasone) are the most effective first-line therapy. Oral antihistamines (e.g., loratadine, cetirizine) are effective for sneezing, itching, and rhinorrhea but less so for congestion. Other options include leukotriene receptor antagonists (e.g., montelukast) and mast cell stabilizers (e.g., cromolyn sodium). Allergen immunotherapy ('allergy shots') can be used to desensitize patients in severe cases.",
    "management": "Management involves a stepwise approach based on symptom severity. Environmental controls to reduce allergen exposure are fundamental. Patient education on proper use of intranasal sprays is important for efficacy.",
    "prognosis": "The prognosis is excellent. It is a chronic condition that can be effectively managed with medication and avoidance strategies, but it is not curable. It can significantly impact quality of life.",
    "notes": "Allergic rhinitis is a classic example of a Type I (IgE-mediated) hypersensitivity reaction, characterized by a prominent eosinophilic infiltrate in the nasal mucosa.",
    "filters": {
      etiology: ["Type I Hypersensitivity", "IgE Mediated", "Allergen Exposure"],
      "clinical": ["Rhinorrhea", "Sneezing", "Nasal Congestion", "Allergic Salute"],
      diagnosis: ["Clinical History", "Skin Prick Test", "Serum IgE"],
      treatment: ["Intranasal Corticosteroids", "Antihistamines", "Allergen Avoidance"]
    }
  }, 
  
  {
    id: "Resp2",
    name: "Nasal Polyps",
    etiology: ["Chronic Allergic Rhinitis", "Asthma", "Aspirin Sensitivity (Samter's Triad)", "Cystic Fibrosis"],
    pathogenesis: "Nasal polyps are non-neoplastic outgrowths of the nasal or sinus mucosa. They are believed to result from chronic inflammation, which leads to recurrent mucosal edema. This edema prolapses into the nasal cavity, and with time, undergoes stromal hyperplasia and epithelial reorganization to form a polyp. They are heavily infiltrated with inflammatory cells, particularly eosinophils, and are rich in fluid, giving them a soft, gelatinous consistency.",
    morphology: "Grossly, polyps are soft, glistening, gray, translucent, and pear-shaped structures. Microscopically, they consist of a loose, edematous stroma containing scattered mucous glands and a prominent infiltrate of inflammatory cells, with eosinophils being particularly numerous. The surface is covered by respiratory or squamous epithelium, which may show ulceration.",
    clinicalFeatures: "Patients present with chronic nasal obstruction and a diminished sense of smell (anosmia). Postnasal drip and rhinorrhea may also be present. In children, the presence of nasal polyps should raise strong suspicion for cystic fibrosis. The combination of nasal polyps, asthma, and aspirin sensitivity is known as Samter's triad (Aspirin-Exacerbated Respiratory Disease).",
    diagnosis: "Diagnosis is made by direct visualization of the polyps on physical examination (anterior rhinoscopy) or nasal endoscopy. A CT scan of the sinuses is often performed to assess the full extent of the polyps and associated chronic rhinosinusitis.",
    treatment: "The initial treatment is with intranasal corticosteroids to reduce inflammation and shrink the polyps. Short courses of oral corticosteroids may be used for severe symptoms. For large polyps causing significant obstruction, surgical removal (polypectomy) is performed. Biologic agents that target eosinophilic inflammation (e.g., dupilumab) are an option for severe, recurrent disease.",
    "management": "Management focuses on controlling the underlying inflammation (e.g., allergic rhinitis, asthma) to prevent recurrence after surgical removal. Continued use of intranasal steroid sprays is crucial.",
    "prognosis": "The prognosis is good in terms of symptomatic control, but recurrence is very common unless the underlying inflammatory condition is well-managed.",
    "notes": "Nasal polyps are edematous, eosinophil-rich mucosal protrusions. Their presence in a child is highly suggestive of cystic fibrosis, while in an adult, they are often associated with Samter's triad (asthma, aspirin sensitivity, polyps).",
    "filters": {
      etiology: ["Chronic Inflammation", "Allergy", "Cystic Fibrosis", "Samter's Triad"],
      "clinical": ["Nasal Obstruction", "Anosmia", "Postnasal Drip"],
      diagnosis: ["Nasal Endoscopy", "CT Scan", "Visualization"],
      treatment: ["Intranasal Corticosteroids", "Polypectomy", "Dupilumab"]
    }
  },
  {
    id: "Resp3",
    name: "Epistaxis (Nosebleed)",
    etiology: ["Local Trauma (Nose Picking)", "Dry Air", "Allergic Rhinitis", "Hypertension", "Coagulopathy", "Hereditary Hemorrhagic Telangiectasia (HHT)"],
    pathogenesis: "Epistaxis results from the rupture of a blood vessel within the nasal mucosa. Over 90% of cases are anterior bleeds, originating from the Kiesselbach plexus on the anterior nasal septum. This area is a rich anastomosis of several arteries and is vulnerable to drying and trauma. Posterior bleeds are less common but more severe, typically originating from the sphenopalatine artery. These are more common in elderly patients with underlying conditions like hypertension or atherosclerosis.",
    morphology: "N/A. This is a clinical event, not a histopathological diagnosis. The site may show mucosal erosion or ulceration with an exposed, bleeding vessel.",
    clinicalFeatures: "The primary feature is active bleeding from the nostril. Anterior bleeds are usually unilateral and resolve with direct pressure. Posterior bleeds are more profuse, often bilateral, and may present with blood draining into the pharynx, causing nausea or hemoptysis. Patients with coagulopathies or HHT (Osler-Weber-Rendu syndrome) may have recurrent, severe episodes.",
    diagnosis: "Diagnosis is clinical, based on observed bleeding. The key is to identify the bleeding source (anterior vs. posterior) through direct visualization with a nasal speculum and light source. A thorough history should be taken to identify underlying causes (e.g., medications like anticoagulants, history of bleeding disorders).",
    treatment: "For anterior epistaxis, the first step is direct pressure by pinching the soft, fleshy part of the nose for 10-15 minutes. If this fails, topical vasoconstrictors (e.g., oxymetazoline) and chemical cautery with silver nitrate may be used. If bleeding persists, anterior nasal packing is required. For posterior epistaxis, more invasive measures like posterior packing (e.g., with a balloon catheter) are necessary, often requiring hospitalization. Interventional radiology for embolization or surgical ligation of the sphenopalatine artery may be needed for refractory cases.",
    "management": "Management involves treating the underlying cause if one is identified. Patients should be advised to use nasal saline sprays or humidifiers to prevent mucosal drying and to avoid digital trauma.",
    "prognosis": "The prognosis is excellent for the vast majority of anterior bleeds. Posterior bleeds can be more serious and carry a higher risk of complications related to packing (e.g., hypoxia, infection) or the bleed itself.",
    "notes": "Over 90% of nosebleeds are anterior, originating from the Kiesselbach plexus on the nasal septum, and typically respond to direct pressure.",
    "filters": {
      etiology: ["Trauma", "Dry Air", "Hypertension", "Kiesselbach Plexus"],
      "clinical": ["Nasal Bleeding", "Anterior Bleed", "Posterior Bleed"],
      diagnosis: ["Direct Visualization", "Clinical Diagnosis"],
      treatment: ["Direct Pressure", "Cautery", "Nasal Packing", "Embolization"]
    }
  },
  {
    id: "Resp4",
    name: "Laryngitis",
    etiology: ["Viral Infection (most common)", "Vocal Strain", "Gastroesophageal Reflux Disease (GERD)", "Allergens/Irritants (Smoke)"],
    pathogenesis: "Laryngitis is inflammation of the larynx, particularly the vocal cords. In infectious laryngitis, viruses (e.g., rhinovirus, influenza) cause mucosal inflammation, edema, and increased vascular permeability, similar to other upper respiratory infections. In non-infectious cases, vocal abuse leads to mechanical trauma and inflammation, while GERD causes chemical irritation from stomach acid. This inflammation and edema of the vocal cords prevents them from vibrating properly, leading to dysphonia.",
    morphology: "The laryngeal mucosa, especially the vocal cords, appears erythematous and edematous. There may be increased mucus production. In chronic laryngitis (e.g., from smoking or GERD), the epithelium may undergo squamous metaplasia or hyperplasia.",
    clinicalFeatures: "The hallmark symptom is dysphonia (hoarseness) or aphonia (loss of voice). Other symptoms include a dry or sore throat, cough, and a sensation of a lump in the throat. If caused by a viral infection, it is often accompanied by other URI symptoms like rhinorrhea and malaise. Stridor may occur in children due to the smaller airway diameter (as in croup).",
    diagnosis: "Diagnosis is almost always clinical, based on the characteristic hoarseness in the context of a URI or history of vocal strain. Laryngoscopy can be performed if symptoms are severe, persistent (>3 weeks), or if there is suspicion of another pathology (e.g., malignancy), and will show red, swollen vocal cords.",
    treatment: "Treatment is primarily supportive. The most important intervention is voice rest to allow the vocal cords to heal. Increased fluid intake and humidifying the air can be soothing. If a bacterial cause is suspected (rare), antibiotics may be used. For reflux-related laryngitis, treatment with proton pump inhibitors is indicated.",
    "management": "Management involves avoiding irritants like smoke and managing underlying conditions like GERD. Patients with professions requiring heavy voice use (e.g., singers, teachers) may benefit from voice therapy.",
    "prognosis": "Acute viral laryngitis is self-limited and typically resolves within 1-2 weeks with a full recovery. Chronic laryngitis can persist if the underlying irritant is not removed.",
    "notes": "The cardinal symptom of laryngitis is hoarseness (dysphonia), caused by inflammation and edema of the vocal cords, most commonly due to a viral infection or vocal strain.",
    "filters": {
      etiology: ["Viral Infection", "Vocal Strain", "GERD", "Irritants"],
      "clinical": ["Hoarseness", "Dysphonia", "Sore Throat", "Cough"],
      diagnosis: ["Clinical History", "Laryngoscopy"],
      treatment: ["Voice Rest", "Supportive Care", "Hydration", "Treat GERD"]
    }
  },
  {
    id: "Resp5",
    name: "Laryngeal Papillomas",
    etiology: ["Human Papillomavirus (HPV) Types 6 and 11"],
    pathogenesis: "Laryngeal papillomas are benign squamous epithelial tumors caused by infection with low-risk HPV types 6 and 11. The virus is typically acquired during passage through an infected birth canal in children (juvenile onset) or through sexual contact in adults (adult onset). The virus infects the basal cells of the squamous epithelium, leading to benign, finger-like proliferative growths on the true vocal cords.",
    morphology: "Grossly, they appear as soft, raspberry-like or cauliflower-like growths on the vocal cords. Microscopically, they consist of multiple slender, finger-like projections of stratified squamous epithelium supported by a fibrovascular core. Koilocytic change (perinuclear halos, wrinkled nuclei), a cytopathic effect of HPV infection, may be seen in the epithelial cells.",
    clinicalFeatures: "Patients present with progressive hoarseness. In children, this can progress to stridor and life-threatening airway obstruction. The papillomas have a strong tendency to recur after surgical removal. While benign, there is a very rare potential for malignant transformation to squamous cell carcinoma, particularly in smokers.",
    diagnosis: "Diagnosis is made by direct laryngoscopy, which reveals the characteristic wart-like growths on the vocal cords. A biopsy is performed to confirm the diagnosis histologically and to rule out malignancy.",
    treatment: "The primary treatment is surgical excision to debulk the tumors and maintain a patent airway. This is often done with microlaryngeal surgery using lasers or microdebriders. Because the virus persists in the surrounding tissue, recurrence is the rule rather than the exception, often requiring multiple procedures. Adjuvant therapies, such as cidofovir injections or the HPV vaccine, may be used in an attempt to reduce recurrence rates.",
    "management": "Management requires long-term surveillance with regular laryngoscopy to monitor for recurrence and to ensure airway patency, especially in children.",
    "prognosis": "The prognosis is good in terms of survival, but the disease can cause significant morbidity due to the need for repeated surgeries and its impact on voice quality. Spontaneous remission can occur, particularly after puberty in the juvenile-onset form.",
    "notes": "Laryngeal papillomas are benign vocal cord tumors caused by HPV 6 and 11, which present with hoarseness and have a high rate of recurrence after surgical removal.",
    "filters": {
      etiology: ["HPV 6", "HPV 11", "Viral Infection"],
      "clinical": ["Hoarseness", "Stridor (Children)", "Recurrent Growths"],
      diagnosis: ["Laryngoscopy", "Biopsy", "Koilocytes"],
      treatment: ["Surgical Excision", "Laser Ablation", "Cidofovir"]
    }
  },
  {
    id: "Resp6",
    name: "Laryngeal Carcinoma",
    etiology: ["Tobacco Smoke (main risk factor)", "Alcohol Abuse", "Human Papillomavirus (HPV)"],
    pathogenesis: "Nearly all laryngeal carcinomas are squamous cell carcinomas (SCC) that arise from the laryngeal epithelium. Chronic exposure to carcinogens, primarily from tobacco smoke, leads to a sequence of molecular and histologic changes, progressing from squamous metaplasia to dysplasia, then to carcinoma in situ, and finally to invasive carcinoma. Alcohol acts synergistically with tobacco to increase the risk. A smaller subset of laryngeal cancers, particularly in the oropharynx, are driven by high-risk HPV (type 16).",
    morphology: "The tumor typically arises on the vocal cords (glottic carcinoma). Grossly, it can appear as a pearly gray, wrinkled plaque, an ulcerated lesion, or a fungating mass. Microscopically, it is a squamous cell carcinoma, ranging from well-differentiated with keratin pearls and intercellular bridges to poorly differentiated and anaplastic.",
    clinicalFeatures: "The cardinal symptom is persistent hoarseness, as most tumors involve the vocal cords. A change in voice quality lasting more than 2-3 weeks in an adult, especially a smoker, requires investigation. Other symptoms can include dysphagia (difficulty swallowing), odynophagia (painful swallowing), a persistent sore throat, referred ear pain (otalgia), or a neck mass from nodal metastasis.",
    diagnosis: "Diagnosis is made by laryngoscopy and biopsy of the suspicious lesion. A CT or MRI scan of the neck is performed to evaluate the extent of the primary tumor and to look for lymph node metastases. A chest CT is done to rule out synchronous lung cancer or distant metastases.",
    treatment: "Treatment depends on the stage of the tumor. Early-stage glottic cancers (confined to the vocal cord) can often be cured with single-modality therapy, either radiation therapy or voice-sparing surgery (e.g., laser excision, partial laryngectomy), with excellent outcomes and voice preservation. For advanced-stage disease, a combination of chemotherapy and radiation is often the preferred approach to preserve the larynx. Total laryngectomy is reserved for very advanced or recurrent tumors.",
    "management": "Post-treatment management involves close follow-up to monitor for recurrence, speech and swallowing rehabilitation (especially after surgery), and strict counseling for smoking and alcohol cessation.",
    "prognosis": "The prognosis is highly dependent on the stage. For early-stage glottic cancers, the 5-year survival rate is >90%. For advanced disease with nodal metastases, the prognosis is significantly worse.",
    "notes": "Laryngeal carcinoma is typically a squamous cell carcinoma linked to smoking, presenting with persistent hoarseness. Early-stage glottic tumors have an excellent prognosis.",
    "filters": {
      etiology: ["Tobacco", "Alcohol", "HPV", "Squamous Cell Carcinoma"],
      "clinical": ["Persistent Hoarseness", "Dysphagia", "Neck Mass", "Otalgia"],
      diagnosis: ["Laryngoscopy", "Biopsy", "CT/MRI"],
      treatment: ["Radiation Therapy", "Laryngectomy", "Chemotherapy"]
    }
  },
  {
    id: "Resp7",
    name: "Asthma",
    etiology: ["Genetic Predisposition", "Environmental Allergens (Atopic)", "Viral Infections (Non-Atopic)", "Air Pollution"],
    pathogenesis: "Asthma is a chronic inflammatory disorder of the airways characterized by bronchial hyperresponsiveness and reversible airflow obstruction. In atopic asthma (the most common type), it is a Type I IgE-mediated hypersensitivity reaction. Sensitization leads to the development of Th2 cells, which produce cytokines (IL-4, IL-5, IL-13). IL-4 stimulates IgE production, IL-5 activates eosinophils, and IL-13 promotes mucus production and airway remodeling. Upon re-exposure, an early phase reaction (bronchoconstriction via mast cell degranulation) is followed by a late phase reaction (sustained inflammation driven by eosinophils and Th2 cells). This chronic inflammation leads to airway remodeling: smooth muscle hypertrophy, sub-basement membrane fibrosis, and mucous gland hyperplasia.",
    morphology: "Grossly, the lungs are hyperinflated. The airways are occluded by thick, tenacious mucus plugs. Microscopically, these mucus plugs contain shed epithelial cells, eosinophils, and spiral-shaped epithelial casts (Curschmann spirals). Charcot-Leyden crystals (crystalloids of eosinophil proteins) are also present. The bronchial wall shows a dense inflammatory infiltrate (especially eosinophils), thickening of the basement membrane, edema, and hypertrophy of the bronchial smooth muscle.",
    clinicalFeatures: "Characterized by episodic symptoms of wheezing, shortness of breath (dyspnea), chest tightness, and cough, which are often worse at night or in the early morning. Symptoms are triggered by allergens, exercise, cold air, or viral infections. A severe, life-threatening exacerbation is known as status asthmaticus.",
    diagnosis: "Diagnosis is based on a history of characteristic respiratory symptoms and confirmed by spirometry (pulmonary function tests). Spirometry will show an obstructive pattern (decreased FEV1/FVC ratio). The key diagnostic feature is reversibility of the obstruction, defined as a >12% and 200 mL increase in FEV1 after administration of a short-acting bronchodilator (e.g., albuterol). A methacholine challenge test can be used to demonstrate bronchial hyperresponsiveness if spirometry is normal.",
    treatment: "Treatment involves a stepwise approach. Short-acting beta-agonists (SABAs) like albuterol are used as needed for acute symptom relief ('reliever'). The cornerstone of long-term control is an inhaled corticosteroid (ICS) to reduce airway inflammation ('controller'). For more severe asthma, a long-acting beta-agonist (LABA) is added to the ICS. Other options include leukotriene receptor antagonists and biologic agents (e.g., anti-IgE, anti-IL5) for severe, refractory disease.",
    "management": "Management focuses on patient education, trigger avoidance, and regular use of controller medications to prevent exacerbations. An asthma action plan helps patients manage worsening symptoms.",
    "prognosis": "With proper management, most patients can achieve good control of their symptoms and lead a normal life. However, asthma can be a life-threatening disease, and mortality can occur during severe exacerbations.",
    "notes": "Asthma is a chronic inflammatory disease driven by Th2 cells and eosinophils, leading to bronchial hyperresponsiveness and reversible airflow obstruction. Pathologic hallmarks include Curschmann spirals and Charcot-Leyden crystals.",
    "filters": {
      etiology: ["Atopy", "Type I Hypersensitivity", "Th2 Inflammation"],
      "clinical": ["Episodic Wheezing", "Dyspnea", "Cough", "Chest Tightness"],
      diagnosis: ["Spirometry", "Reversible Obstruction", "Methacholine Challenge"],
      treatment: ["Inhaled Corticosteroids (ICS)", "Albuterol (SABA)", "LABA", "Biologics"]
    }
  },
  {
    id: "Resp8",
    name: "Chronic Obstructive Pulmonary Disease (COPD)",
    etiology: ["Tobacco Smoke (main cause)", "Alpha-1 Antitrypsin Deficiency", "Air Pollution", "Occupational Dusts"],
    pathogenesis: "COPD is a common, preventable, and treatable disease characterized by persistent respiratory symptoms and airflow limitation that is due to airway and/or alveolar abnormalities, usually caused by significant exposure to noxious particles or gases. It encompasses two overlapping pathologies: chronic bronchitis and emphysema. Chronic inflammation, driven by neutrophils, macrophages, and CD8+ T-cells, plays a central role. An imbalance between proteases (like elastase, released from neutrophils) and anti-proteases (like alpha-1 antitrypsin) leads to the destruction of elastin and alveolar walls (emphysema). Chronic irritation also leads to mucous gland hyperplasia and fibrosis of small airways (chronic bronchitis/bronchiolitis).",
    morphology: "Chronic Bronchitis: Defined clinically. Morphologically, there is hypertrophy and hyperplasia of the submucosal glands in the large airways, leading to an increased Reid index (>0.4). There is also goblet cell metaplasia and inflammatory infiltration. Emphysema: Grossly, the lungs are voluminous and hyperinflated. Microscopically, there is abnormal, permanent enlargement of the airspaces distal to the terminal bronchiole, accompanied by destruction of their walls without obvious fibrosis.",
    clinicalFeatures: "Patients present with a slowly progressive history of dyspnea, chronic cough, and sputum production. Symptoms are persistent, unlike the episodic nature of asthma. Patients may be described as 'pink puffers' (emphysema-dominant, thin, tachypneic, barrel-chested) or 'blue bloaters' (bronchitis-dominant, cyanotic, obese, edematous from cor pulmonale), though most have overlapping features. Exacerbations, often triggered by infections, are common and lead to clinical deterioration.",
    diagnosis: "Diagnosis should be considered in any patient with dyspnea, chronic cough, or sputum production and a history of exposure to risk factors. The diagnosis is confirmed by post-bronchodilator spirometry showing a fixed airflow obstruction, defined as an FEV1/FVC ratio < 0.70.",
    treatment: "The single most important intervention is smoking cessation. Pharmacologic therapy is used to reduce symptoms and exacerbations. Long-acting bronchodilators, including long-acting beta-agonists (LABAs) and long-acting muscarinic antagonists (LAMAs), are the cornerstone of treatment. Inhaled corticosteroids (ICS) may be added for patients with frequent exacerbations. Supplemental oxygen is indicated for patients with chronic hypoxemia (PaO2 < 55 mmHg) and improves survival.",
    "management": "Management includes pulmonary rehabilitation, treatment of exacerbations (with systemic steroids, antibiotics, and bronchodilators), and vaccinations (influenza, pneumococcal).",
    "prognosis": "COPD is a progressive disease with no cure. The prognosis is variable and depends on the severity of airflow limitation, exacerbation frequency, and presence of comorbidities. Smoking cessation is the only intervention that slows the rate of lung function decline.",
    "notes": "COPD is defined by a post-bronchodilator FEV1/FVC ratio < 0.70. It is primarily caused by smoking and involves both alveolar destruction (emphysema) and small airway disease (chronic bronchitis).",
    "filters": {
      etiology: ["Smoking", "Alpha-1 Antitrypsin Deficiency", "Air Pollution"],
      "clinical": ["Progressive Dyspnea", "Chronic Cough", "Sputum Production", "Exacerbations"],
      diagnosis: ["FEV1/FVC < 0.70", "Post-Bronchodilator Spirometry", "Fixed Obstruction"],
      treatment: ["Smoking Cessation", "LABA", "LAMA", "Supplemental Oxygen"]
    }
  },
  {
    id: "Resp9",
    name: "Chronic Bronchitis",
    etiology: ["Tobacco Smoke (90% of cases)", "Air Pollutants (e.g., sulfur dioxide)"],
    pathogenesis: "Chronic bronchitis is a clinical diagnosis defined as a persistent cough with sputum production for at least 3 months in at least 2 consecutive years, in the absence of other identifiable causes. The primary pathogenetic event is chronic irritation of the airways by inhaled substances, most notably tobacco smoke. This leads to hypertrophy and hyperplasia of the submucosal mucous glands in the large airways and an increase in goblet cells in the small airways. The result is excessive mucus production, which narrows the airways and serves as a nidus for infection. The inflammation also contributes to fibrosis of the small airways (chronic bronchiolitis), which is a major cause of the airflow obstruction.",
    morphology: "The hallmark is hypertrophy of the submucosal glands in the trachea and bronchi. This is quantified by the Reid index (the ratio of the thickness of the mucous gland layer to the thickness of the wall between the epithelium and cartilage), which is increased to >0.4 (normal is <0.4). The airways are infiltrated with inflammatory cells, including neutrophils and lymphocytes. Squamous metaplasia of the bronchial epithelium may also be present.",
    clinicalFeatures: "The cardinal symptom is a persistent, productive cough. Dyspnea on exertion develops as airflow obstruction progresses. Patients are often overweight and cyanotic ('blue bloaters') due to hypoxemia and hypercapnia from ventilation-perfusion mismatch. They are prone to recurrent respiratory infections and may develop cor pulmonale (right heart failure) with peripheral edema.",
    diagnosis: "The diagnosis is clinical, based on the definition of chronic productive cough. Spirometry is used to demonstrate the presence and severity of airflow obstruction, which is the defining feature of COPD.",
    treatment: "As a component of COPD, treatment is focused on smoking cessation, bronchodilators (LABAs, LAMAs) to relieve airflow obstruction, and management of exacerbations with antibiotics and steroids. Mucolytics may provide some benefit.",
    "management": "Management involves pulmonary rehabilitation and vaccinations to prevent infections that can trigger exacerbations.",
    "prognosis": "The prognosis is that of COPD. It is a progressive disease, but its course can be modified by smoking cessation.",
    "notes": "Chronic bronchitis is a clinical diagnosis (productive cough for 3 months in 2 consecutive years) with a pathologic correlate of an increased Reid index (>0.4) due to mucous gland hypertrophy.",
    "filters": {
      etiology: ["Smoking", "Air Pollution", "Chronic Irritation"],
      "clinical": ["Chronic Productive Cough", "Dyspnea", "Cyanosis", "Blue Bloater"],
      diagnosis: ["Clinical Definition", "Increased Reid Index"],
      treatment: ["Smoking Cessation", "Bronchodilators"]
    }
  },
  {
    id: "Resp10",
    name: "Emphysema",
    etiology: ["Tobacco Smoke (Centriacinar)", "Alpha-1 Antitrypsin Deficiency (Panacinar)"],
    pathogenesis: "Emphysema is a pathologic diagnosis defined by permanent enlargement of airspaces distal to the terminal bronchioles, accompanied by destruction of their walls. The dominant hypothesis is the protease-antiprotease imbalance theory. Inhaled pollutants (especially smoke) cause inflammation, attracting neutrophils and macrophages to the lung. These cells release proteases, particularly elastase, which digest elastin in the alveolar walls. Normally, this is counteracted by anti-proteases, primarily alpha-1 antitrypsin (AAT). In smoking, oxidative stress inactivates AAT and the inflammatory burden overwhelms the anti-protease defenses, leading to net destruction. In AAT deficiency, the genetic lack of anti-protease allows even normal levels of elastase to cause damage.",
    morphology: "Grossly, the lungs are pale and voluminous. Microscopically, there is destruction of alveolar septa, leading to large, confluent airspaces with a loss of surface area for gas exchange. There is minimal fibrosis. \n· Centriacinar (Centrilobular) Emphysema: The most common form, strongly associated with smoking. Destruction is focused on the central parts of the acinus (respiratory bronchioles), while the distal alveoli are spared. It is most severe in the upper lobes. \n· Panacinar (Panlobular) Emphysema: Associated with alpha-1 antitrypsin deficiency. The entire acinus is uniformly destroyed. It is most severe in the lower lobes.",
    clinicalFeatures: "The primary symptom is severe, progressive dyspnea. Cough is often minimal with scant sputum. Patients are classically described as 'pink puffers'—they are thin, use accessory muscles to breathe, have a barrel-shaped chest due to hyperinflation, and maintain normal oxygenation at rest by hyperventilating. They often breathe through pursed lips to increase airway pressure and prevent expiratory collapse.",
    diagnosis: "The diagnosis is suspected clinically and supported by imaging. A chest X-ray shows signs of hyperinflation, such as flattened diaphragms and an increased retrosternal air space. A high-resolution CT scan is the most sensitive imaging modality to visualize the alveolar destruction. Spirometry confirms the presence of airflow obstruction (as part of COPD).",
    treatment: "As a component of COPD, treatment includes smoking cessation and bronchodilators. For patients with severe AAT deficiency, augmentation therapy with intravenous AAT is available. Lung volume reduction surgery or lung transplantation may be options for select patients with severe, advanced disease.",
    "management": "Management includes pulmonary rehabilitation and supplemental oxygen for hypoxemia.",
    "prognosis": "Emphysema is an irreversible and progressive disease. Prognosis is poor, and it is a major cause of respiratory disability and death.",
    "notes": "Emphysema is the pathologic destruction of alveolar walls due to a protease-antiprotease imbalance. The centriacinar type affects the upper lobes and is linked to smoking, while the panacinar type affects the lower lobes and is linked to alpha-1 antitrypsin deficiency.",
    "filters": {
      etiology: ["Smoking", "Alpha-1 Antitrypsin Deficiency", "Protease Imbalance"],
      "clinical": ["Severe Dyspnea", "Barrel Chest", "Pursed-Lip Breathing", "Pink Puffer"],
      diagnosis: ["CT Scan", "Hyperinflation on CXR", "Spirometry"],
      treatment: ["Smoking Cessation", "Bronchodilators", "AAT Augmentation Therapy"]
    }
  },
  {
    id: "Resp11",
    name: "Bronchiectasis",
    etiology: ["Cystic Fibrosis (most common severe cause)", "Post-Infectious (e.g., severe pneumonia, TB)", "Bronchial Obstruction (Tumor, Foreign Body)", "Allergic Bronchopulmonary Aspergillosis (ABPA)"],
    pathogenesis: "Bronchiectasis is the permanent, abnormal dilation of the bronchi and bronchioles caused by a destructive cycle of infection and inflammation. An initial insult (e.g., infection, obstruction) impairs mucociliary clearance. This leads to mucus stasis, which fosters chronic bacterial infection. The persistent, robust neutrophilic inflammatory response releases proteases and other mediators that destroy the smooth muscle and elastic tissue in the airway walls, leading to irreversible dilation. This damaged airway is then even more susceptible to infection, perpetuating the 'vicious cycle'.",
    morphology: "Grossly, the affected airways are markedly dilated, sometimes up to four times their normal size, and can be traced almost to the pleural surface. They are often filled with thick, mucopurulent secretions. Microscopically, there is an intense acute and chronic inflammatory infiltrate in the bronchial walls, with areas of epithelial ulceration, squamous metaplasia, and peribronchial fibrosis.",
    clinicalFeatures: "The classic symptom is a severe, persistent cough with expectoration of copious amounts of foul-smelling, purulent sputum, which may be bloody (hemoptysis). The daily volume of sputum can be very large. Patients experience recurrent infections and exacerbations. Dyspnea and wheezing can occur. In severe cases, digital clubbing may be present.",
    diagnosis: "The diagnosis is suspected clinically. A chest X-ray may show 'tram tracks' (thickened bronchial walls) or cystic spaces. The gold standard for diagnosis is a high-resolution computed tomography (HRCT) scan of the chest, which directly visualizes the dilated, thickened airways and lack of tapering.",
    treatment: "Treatment is aimed at breaking the vicious cycle. This involves aggressive airway clearance techniques (e.g., chest physiotherapy, postural drainage) to remove mucus. Antibiotics are used to treat acute exacerbations and may be used long-term (e.g., macrolides) for their anti-inflammatory effects and to suppress chronic infection. Bronchodilators may help with airflow. In cases of massive hemoptysis, bronchial artery embolization may be required. Surgical resection is an option for localized disease.",
    "management": "Management is focused on routine airway clearance, prompt treatment of infections, and vaccinations. Sputum cultures are important to guide antibiotic therapy.",
    "prognosis": "Bronchiectasis is a chronic, progressive disease. The prognosis is variable and depends on the underlying cause and the frequency of exacerbations. It can lead to significant respiratory disability.",
    "notes": "Bronchiectasis is the permanent dilation of airways due to a destructive cycle of infection and inflammation, presenting with a copious productive cough of purulent sputum. HRCT is the diagnostic gold standard.",
    "filters": {
      etiology: ["Cystic Fibrosis", "Infection", "Obstruction", "Vicious Cycle"],
      "clinical": ["Copious Purulent Sputum", "Chronic Cough", "Hemoptysis", "Recurrent Infections"],
      diagnosis: ["High-Resolution CT (HRCT)", "Tram Tracks", "Bronchial Dilation"],
      treatment: ["Airway Clearance", "Antibiotics", "Chest Physiotherapy", "Bronchial Artery Embolization"]
    }
  },

  {
    id: "Resp12",
    name: "Cystic Fibrosis",
    etiology: ["Autosomal Recessive", "CFTR Gene Mutation (most common: ΔF508)"],
    pathogenesis: "Cystic fibrosis (CF) is a multisystem genetic disorder caused by mutations in the cystic fibrosis transmembrane conductance regulator (CFTR) gene. The CFTR protein is an ATP-gated chloride channel present on the apical surface of epithelial cells. Defective CFTR function leads to decreased chloride secretion and increased sodium and water reabsorption across the epithelial surface. This results in the production of abnormally thick, viscous mucus in multiple organs, including the lungs, pancreas, liver, and reproductive tract. In the lungs, this thick mucus impairs mucociliary clearance, leading to airway obstruction, chronic bacterial infections (especially with Pseudomonas aeruginosa), and the development of severe bronchiectasis.",
    morphology: "Lungs: Airways are filled with thick mucus plugs. Severe bronchiectasis, lung abscesses, and peribronchial fibrosis are prominent. Pancreas: Ducts are plugged with mucus, leading to acinar atrophy and fibrosis, resulting in exocrine pancreatic insufficiency. Islets of Langerhans are initially spared but can be destroyed later, causing diabetes. Liver: Bile canaliculi are plugged, leading to biliary cirrhosis. Male Reproductive Tract: Congenital bilateral absence of the vas deferens is common, leading to infertility.",
    clinicalFeatures: "Pulmonary disease is the most common cause of morbidity and mortality, with patients having chronic cough, recurrent pulmonary infections, and progressive obstructive lung disease. Pancreatic insufficiency leads to malabsorption, steatorrhea, and failure to thrive. Other features include meconium ileus in newborns, digital clubbing, and nasal polyps. Diagnosis is often made by newborn screening.",
    diagnosis: "The diagnosis is based on clinical features and confirmed by a sweat chloride test, which will show elevated chloride levels (>60 mEq/L) due to defective reabsorption in sweat ducts. Genetic testing to identify CFTR mutations is the definitive diagnostic standard. Newborn screening often involves measuring immunoreactive trypsinogen (IRT) levels.",
    treatment: "Treatment is multidisciplinary. Pulmonary management includes aggressive airway clearance, antibiotics for infections, and mucolytics like dornase alfa (DNase). Pancreatic enzyme replacement therapy is given for malabsorption. The most significant advance is the development of CFTR modulator therapies (e.g., ivacaftor, lumacaftor, elexacaftor) that correct the function of the defective protein in patients with specific mutations. Lung transplantation is an option for end-stage lung disease.",
    "management": "Lifelong, intensive management is required, focusing on nutrition, airway clearance, and infection control.",
    "prognosis": "Prognosis has improved dramatically. Median survival has increased from childhood to over 50 years in many countries, largely due to advances in care and the advent of CFTR modulators.",
    "notes": "CF is an autosomal recessive disorder of the CFTR chloride channel, leading to thick, viscous mucus. The diagnostic gold standard is an elevated sweat chloride test or genetic confirmation of two CFTR mutations.",
    "filters": {
      etiology: ["Autosomal Recessive", "CFTR Mutation", "ΔF508"],
      "clinical": ["Thick Mucus", "Pancreatic Insufficiency", "Bronchiectasis", "Failure to Thrive"],
      diagnosis: ["Sweat Chloride Test", "Genetic Testing", "High IRT"],
      treatment: ["CFTR Modulators", "Airway Clearance", "Pancreatic Enzymes", "Lung Transplant"]
    }
  },
  {
    id: "Resp13",
    name: "Idiopathic Pulmonary Fibrosis (IPF)",
    etiology: ["Idiopathic", "Associated with Aging", "Genetic Factors", "Smoking"],
    pathogenesis: "IPF is a specific form of chronic, progressive fibrosing interstitial pneumonia of unknown cause. The current model suggests that it results from recurrent cycles of epithelial injury and aberrant wound healing in a genetically susceptible individual. Repeated micro-injuries to the alveolar epithelium trigger a dysregulated repair process, characterized by the proliferation of fibroblasts and myofibroblasts, which form 'fibroblastic foci'. These cells excessively deposit extracellular matrix, primarily collagen, leading to progressive scarring, destruction of the lung architecture, and irreversible loss of function.",
    morphology: "The radiologic and histologic pattern of IPF is called Usual Interstitial Pneumonia (UIP). Grossly, the pleural surfaces are cobblestoned, and cut surfaces show firm, rubbery white areas of fibrosis, most pronounced in the subpleural regions and lower lobes. Microscopically, the key features of UIP are: 1) Patchy interstitial fibrosis, with alternating areas of normal lung and scarred lung. 2) Temporal heterogeneity, meaning there is evidence of both early (fibroblastic foci) and late (dense collagen) fibrosis. 3) Architectural distortion, including 'honeycomb' fibrosis, which consists of cystic fibrotic airspaces lined by bronchiolar epithelium.",
    clinicalFeatures: "Patients are typically older adults (>60 years) who present with the insidious onset of progressive dyspnea on exertion and a persistent, non-productive cough. Physical examination reveals characteristic 'Velcro-like' crackles on inspiration at the lung bases. Digital clubbing is seen in up to 50% of patients.",
    diagnosis: "Diagnosis requires excluding other known causes of interstitial lung disease. A high-resolution CT (HRCT) scan is crucial. A 'definite UIP' pattern on HRCT (subpleural, basal-predominant reticulation with honeycombing) in the right clinical context is sufficient for diagnosis. If the HRCT is indeterminate, a surgical lung biopsy is required to confirm the histologic UIP pattern.",
    treatment: "There is no cure for IPF. Two antifibrotic drugs, pirfenidone and nintedanib, have been shown to slow the rate of functional decline (FVC loss) and are the standard of care. Supportive care includes supplemental oxygen for hypoxemia and pulmonary rehabilitation. Lung transplantation is the only therapy that improves survival and is an important option for eligible patients.",
    "management": "Management involves monitoring for disease progression with regular pulmonary function tests, managing comorbidities, and providing palliative care for symptom control.",
    "prognosis": "The prognosis is poor, with a median survival of only 3-5 years after diagnosis if left untreated. The disease course is variable, with some patients experiencing a slow decline while others have acute exacerbations that lead to rapid deterioration.",
    "notes": "IPF is a progressive fibrotic lung disease of unknown cause, defined by the radiologic and/or histologic pattern of Usual Interstitial Pneumonia (UIP), which is characterized by patchy, subpleural fibrosis and honeycombing.",
    "filters": {
      etiology: ["Idiopathic", "Aberrant Wound Healing", "Repetitive Epithelial Injury"],
      "clinical": ["Progressive Dyspnea", "Non-productive Cough", "Velcro Crackles", "Digital Clubbing"],
      diagnosis: ["UIP Pattern on HRCT", "Honeycombing", "Surgical Lung Biopsy", "Exclusion of other causes"],
      treatment: ["Antifibrotics (Pirfenidone, Nintedanib)", "Lung Transplant", "Supplemental Oxygen"]
    }
  },
  {
    id: "Resp14",
    name: "Nonspecific Interstitial Pneumonia (NSIP)",
    etiology: ["Connective Tissue Disease (e.g., Scleroderma, Myositis)", "Drug-Induced", "Idiopathic"],
    pathogenesis: "NSIP is an interstitial lung disease characterized by a uniform pattern of interstitial inflammation and/or fibrosis. Unlike the patchy and temporally heterogeneous pattern of UIP, NSIP appears uniform in time and space. It is strongly associated with autoimmune connective tissue diseases, suggesting an autoimmune-mediated inflammatory process is central to its development. The inflammation and fibrosis thicken the alveolar walls, leading to impaired gas exchange and a restrictive lung defect.",
    morphology: "The key histologic feature of NSIP is temporal and spatial homogeneity. The interstitial inflammation (lymphocytes, plasma cells) and/or fibrosis appears uniform throughout the biopsy specimen. There are two main patterns: 1) Cellular NSIP, which is dominated by a diffuse interstitial inflammatory infiltrate with minimal fibrosis. 2) Fibrotic NSIP, which has diffuse interstitial fibrosis, but without the fibroblastic foci and honeycombing characteristic of UIP. Honeycombing is characteristically absent.",
    clinicalFeatures: "Patients present with subacute onset of dyspnea and cough over months, which is generally more rapid than the insidious onset of IPF. Symptoms and signs of an underlying connective tissue disease (e.g., rash, arthritis, Raynaud phenomenon) are often present. Fine inspiratory crackles are heard on auscultation.",
    diagnosis: "Diagnosis is suspected in a patient with interstitial lung disease, particularly if they have a known connective tissue disease. The HRCT pattern is characteristic, showing bilateral, symmetric ground-glass opacities and reticulation, often with a lower-lobe predominance and notable 'subpleural sparing'. A surgical lung biopsy is often required for definitive diagnosis and to distinguish it from UIP.",
    treatment: "Unlike IPF, NSIP often responds well to immunosuppressive therapy. The mainstay of treatment is corticosteroids (e.g., prednisone), often in combination with a steroid-sparing agent like mycophenolate mofetil or azathioprine. The cellular subtype has a better response to treatment than the fibrotic subtype.",
    "management": "Management involves treating the underlying connective tissue disease and monitoring the response to immunosuppression with pulmonary function tests and imaging.",
    "prognosis": "The prognosis for NSIP is significantly better than for IPF, especially for the cellular pattern. Many patients stabilize or improve with treatment. The prognosis for fibrotic NSIP is more guarded but still better than IPF.",
    "notes": "NSIP is an interstitial pneumonia defined by a histologically uniform (homogeneous) pattern of inflammation and/or fibrosis, strongly associated with connective tissue diseases, and responsive to corticosteroids.",
    "filters": {
      etiology: ["Connective Tissue Disease", "Autoimmune", "Drug-Induced"],
      "clinical": ["Subacute Dyspnea", "Cough", "Symptoms of CTD"],
      diagnosis: ["Homogeneous Pattern on Biopsy", "Ground-Glass Opacities", "Subpleural Sparing", "Surgical Lung Biopsy"],
      treatment: ["Corticosteroids", "Mycophenolate", "Azathioprine", "Immunosuppression"]
    }
  },
  {
    id: "Resp15",
    name: "Cryptogenic Organizing Pneumonia (COP)",
    etiology: ["Idiopathic (Cryptogenic)", "Secondary to Infection", "Drug Reaction", "Connective Tissue Disease"],
    pathogenesis: "COP, formerly known as Bronchiolitis Obliterans Organizing Pneumonia (BOOP), is a clinicopathologic syndrome characterized by the presence of plugs of granulation tissue within the small airways (bronchioles) and alveolar ducts. It is thought to be a stereotypical, non-specific response to various forms of lung injury. Instead of normal resolution, the inflammatory exudate within the alveoli organizes, with fibroblasts migrating in and forming buds of connective tissue (Masson bodies).",
    morphology: "The histologic hallmark of organizing pneumonia is the presence of polypoid plugs of loose, organizing connective tissue (Masson bodies) within the alveolar ducts, alveoli, and bronchioles. The underlying lung architecture is preserved, and there is no significant interstitial fibrosis or honeycombing. The inflammatory infiltrate is typically mild and consists of lymphocytes and plasma cells.",
    clinicalFeatures: "Patients typically present with a subacute, flu-like illness over several weeks to months, with symptoms of cough, dyspnea, fever, and malaise. The presentation can mimic an infectious pneumonia that fails to respond to antibiotics. Inspiratory crackles are common on examination.",
    diagnosis: "The diagnosis is suspected based on the clinical presentation and imaging. The characteristic HRCT finding is bilateral, patchy consolidations or ground-glass opacities, often with a peripheral or peribronchial distribution. A 'reversed halo' or 'atoll' sign is highly specific but not common. Since the findings are non-specific, a bronchoscopy with transbronchial biopsy or a surgical lung biopsy is often needed to confirm the histologic pattern of organizing pneumonia and exclude other conditions.",
    treatment: "COP is characteristically very responsive to corticosteroid therapy. Patients often experience a rapid and dramatic clinical and radiographic improvement upon starting oral prednisone. Treatment is typically continued for several months with a slow taper to prevent relapse.",
    "management": "Management involves monitoring for relapse as steroids are tapered. If the COP is secondary to a specific cause (like a drug), that trigger must be removed.",
    "prognosis": "The prognosis is generally excellent, with most patients achieving a full recovery with corticosteroid treatment. Relapses can occur but usually respond to restarting steroids.",
    "notes": "COP (formerly BOOP) is a steroid-responsive illness characterized by plugs of granulation tissue (Masson bodies) in the distal airspaces, presenting as a non-resolving pneumonia.",
    "filters": {
      etiology: ["Idiopathic", "Post-Infectious", "Drug-Induced", "Lung Injury Response"],
      "clinical": ["Subacute Flu-like Illness", "Non-resolving Pneumonia", "Cough", "Dyspnea", "Fever"],
      diagnosis: ["Masson Bodies on Biopsy", "Patchy Consolidations on HRCT", "Reversed Halo Sign"],
      treatment: ["Corticosteroids (Prednisone)"]
    }
  },
  {
    id: "Resp16",
    name: "Coal Worker’s Pneumoconiosis (CWP)",
    etiology: ["Inhalation of Coal Dust"],
    pathogenesis: "CWP is a lung disease caused by the chronic inhalation of coal dust. Alveolar macrophages ingest the inhaled dust particles but are unable to clear them effectively. This triggers a low-grade inflammatory response. The dust-laden macrophages accumulate in the respiratory bronchioles and lung interstitium, forming coal macules and nodules. This process leads to focal emphysema and, in a minority of cases, can progress to severe fibrosis.",
    morphology: "The spectrum of disease includes: \n1) Anthracosis: Asymptomatic accumulation of carbon pigment in macrophages along lymphatics and in lymph nodes. A universal finding in urban dwellers. \n2) Simple CWP: Characterized by coal macules (1-2 mm aggregates of dust-laden macrophages) and larger coal nodules, primarily in the upper lobes. Causes focal centriacinar emphysema but minimal functional impairment. \n3) Complicated CWP / Progressive Massive Fibrosis (PMF): Occurs on a background of simple CWP, characterized by the development of large (>2 cm), heavily collagenous, blackened scars. The center of the lesion often undergoes liquefactive necrosis due to ischemia.",
    clinicalFeatures: "Simple CWP is often asymptomatic, with pulmonary function tests being normal or showing only a minor defect. PMF, however, leads to severe, progressive dyspnea and respiratory failure. Patients have a productive cough with black sputum (melanoptysis) if the fibrotic lesions cavitate. Caplan syndrome is the co-existence of CWP with rheumatoid arthritis, characterized by distinctive necrobiotic rheumatoid nodules in the lung.",
    diagnosis: "The diagnosis is based on a history of significant coal dust exposure and characteristic findings on chest imaging. A chest X-ray or CT scan in simple CWP shows small, rounded opacities, predominantly in the upper lung zones. PMF appears as large, dense masses.",
    treatment: "There is no specific treatment for CWP. The most important intervention is cessation of exposure to coal dust. Management is supportive and includes smoking cessation, supplemental oxygen for hypoxemia, and treatment of airflow obstruction with bronchodilators.",
    "management": "Management focuses on preventing further exposure and managing symptoms. Surveillance for tuberculosis is important, as CWP may increase susceptibility.",
    "prognosis": "The prognosis for simple CWP is generally good. However, PMF is a progressive disease that continues to worsen even after exposure ceases, and it carries a poor prognosis.",
    "notes": "CWP is caused by coal dust inhalation, leading to coal macules in the upper lobes. It can progress to Progressive Massive Fibrosis (PMF), which is characterized by large, black, fibrotic scars.",
    "filters": {
      etiology: ["Coal Dust Inhalation", "Occupational Exposure"],
      "clinical": ["Asymptomatic (Simple)", "Progressive Dyspnea (PMF)", "Black Sputum", "Caplan Syndrome"],
      diagnosis: ["Exposure History", "Upper Lobe Nodules on CXR", "Progressive Massive Fibrosis"],
      treatment: ["Cessation of Exposure", "Supportive Care"]
    }
  },
  {
    id: "Resp17",
    name: "Silicosis",
    etiology: ["Inhalation of Crystalline Silica Dust"],
    pathogenesis: "Silicosis is a fibrotic lung disease caused by inhalation of crystalline silica particles (e.g., quartz), commonly encountered in mining, sandblasting, and stone cutting. Inhaled silica particles are phagocytosed by alveolar macrophages. The silica crystals directly activate the inflammasome within the macrophage, causing it to release inflammatory cytokines (like IL-1 and TNF) and undergo apoptosis. This process releases the silica particles to be taken up by other macrophages, perpetuating a cycle of chronic inflammation and triggering a potent fibrogenic response, leading to the formation of characteristic silicotic nodules.",
    morphology: "The classic pathologic lesion is the silicotic nodule. These are tiny, discrete, pale-to-black nodules composed of concentric layers of hyalinized collagen ('whorled' appearance). They are best visualized with polarized light, which reveals the weakly birefringent silica particles within them. These nodules are most prominent in the upper lobes and hilar lymph nodes. The lymph nodes can develop 'eggshell calcification'. The nodules can coalesce to form hard, collagenous scars, leading to progressive massive fibrosis.",
    clinicalFeatures: "Simple nodular silicosis may be asymptomatic for decades. As the disease progresses, patients develop slowly progressive dyspnea on exertion. Silicosis is famously associated with a significantly increased susceptibility to tuberculosis, as silica is thought to impair macrophage function. The risk of lung cancer is also increased.",
    diagnosis: "Diagnosis relies on a history of silica exposure combined with characteristic radiologic findings. A chest X-ray or CT shows multiple, small, well-defined nodules, predominantly in the upper lung zones. Hilar lymph node enlargement with 'eggshell calcification' (a thin rim of calcification around the periphery of the node) is highly characteristic but not always present.",
    treatment: "There is no cure for silicosis. Treatment is supportive and focuses on preventing further exposure. Patients require supplemental oxygen for hypoxemia and bronchodilators for airflow limitation. Smoking cessation is critical.",
    "management": "The most important aspect of management is surveillance for and treatment of tuberculosis. Patients with a positive tuberculin skin test should be considered for latent TB treatment. Whole lung lavage may be used in a rare, acute form of the disease (acute silicoproteinosis).",
    "prognosis": "The disease may remain static or progress slowly. The development of progressive massive fibrosis heralds a poor prognosis. The increased risk of TB and lung cancer also impacts long-term survival.",
    "notes": "Silicosis is the most common chronic occupational disease worldwide, caused by silica inhalation. It is characterized by 'whorled' collagenous nodules in the upper lobes, eggshell calcification of hilar nodes, and an increased risk of tuberculosis.",
    "filters": {
      etiology: ["Silica Dust Inhalation", "Occupational Exposure", "Macrophage Dysfunction"],
      "clinical": ["Progressive Dyspnea", "Increased TB Risk", "Increased Cancer Risk"],
      diagnosis: ["Exposure History", "Upper Lobe Nodules", "Eggshell Calcification"],
      treatment: ["Cessation of Exposure", "Supportive Care", "TB Surveillance"]
    }
  },
  {
    id: "Resp18",
    name: "Asbestosis",
    etiology: ["Inhalation of Asbestos Fibers"],
    pathogenesis: "Asbestosis is a diffuse interstitial fibrosis of the lung caused by the inhalation of asbestos fibers. Unlike silica and coal dust, which primarily affect the upper lobes, asbestosis begins in the lower lobes and subpleural regions. The long, thin asbestos fibers are not easily cleared by macrophages and penetrate deep into the lung interstitium, where they incite a chronic inflammatory and fibrotic reaction. The disease is characterized by the presence of asbestos bodies, which are asbestos fibers coated with an iron-protein complex by macrophages in an attempt to contain them.",
    morphology: "The hallmark histologic finding is diffuse interstitial fibrosis, which looks similar to the UIP pattern. The key feature that distinguishes it from IPF is the presence of asbestos bodies, which appear as golden-brown, fusiform or beaded rods with a translucent center. The fibrosis is most pronounced in the lower lobes and subpleural space. Asbestosis is also strongly associated with pleural disease, particularly the formation of dense, calcified pleural plaques on the parietal pleura and diaphragm.",
    clinicalFeatures: "Patients present with progressively worsening dyspnea on exertion, typically 20-30 years after initial exposure. A non-productive cough and inspiratory crackles are common. Asbestosis significantly increases the risk of lung carcinoma, and this risk is synergistically and dramatically amplified by concurrent tobacco smoking. It is also the only known risk factor for malignant mesothelioma, a separate and distinct cancer of the pleura.",
    diagnosis: "Diagnosis is based on a reliable history of asbestos exposure, evidence of interstitial fibrosis on imaging (irregular linear opacities, especially in the lower lobes), and a restrictive pattern on pulmonary function tests. The presence of calcified pleural plaques on a chest X-ray or CT scan is a highly specific marker of asbestos exposure and strongly supports the diagnosis.",
    treatment: "There is no specific treatment for asbestosis. Management is supportive and includes smoking cessation (which is critical to reduce lung cancer risk), supplemental oxygen, and prompt treatment of respiratory infections.",
    "management": "Management is focused on monitoring for disease progression and screening for associated malignancies, particularly lung cancer and mesothelioma.",
    "prognosis": "The disease may remain static or progress to respiratory failure. The prognosis is guarded, and the development of lung cancer or mesothelioma significantly worsens the outcome.",
    "notes": "Asbestosis is a lower-lobe predominant interstitial fibrosis caused by asbestos inhalation, characterized by asbestos bodies and calcified pleural plaques. It dramatically increases the risk of both lung cancer (especially with smoking) and malignant mesothelioma.",
    "filters": {
      etiology: ["Asbestos Fiber Inhalation", "Occupational Exposure"],
      "clinical": ["Progressive Dyspnea", "Increased Lung Cancer Risk", "Mesothelioma Risk"],
      diagnosis: ["Exposure History", "Lower Lobe Fibrosis", "Pleural Plaques", "Asbestos Bodies"],
      treatment: ["Cessation of Exposure", "Supportive Care", "Cancer Screening"]
    }
  },
  {
    id: "Resp19",
    name: "Sarcoidosis",
    etiology: ["Idiopathic", "Exaggerated CD4+ T-Cell Response"],
    pathogenesis: "Sarcoidosis is a multisystem granulomatous disease of unknown etiology, characterized by the formation of non-caseating granulomas in various organs. The pathogenesis is thought to involve an exaggerated CD4+ T-helper cell (Th1) response to an unidentified antigen in a genetically susceptible individual. Activated T-cells release cytokines, particularly IFN-γ and IL-2, which drive the recruitment and activation of macrophages. These macrophages aggregate and transform into epithelioid histiocytes, forming tight, well-formed, non-necrotizing granulomas. These granulomas can resolve or undergo fibrosis.",
    morphology: "The histologic hallmark is the non-caseating epithelioid granuloma. This is a discrete collection of epithelioid macrophages, often with a rim of lymphocytes and occasional multinucleated giant cells (Langhans or foreign-body type). Two other microscopic features may be present but are not specific: Schaumann bodies (laminated concretions of calcium and protein) and asteroid bodies (stellate inclusions within giant cells). The lungs are the most commonly affected organ, with granulomas distributed along lymphatics.",
    clinicalFeatures: "The clinical presentation is highly variable. Over 90% of patients have lung involvement. Many are asymptomatic and diagnosed incidentally by bilateral hilar lymphadenopathy on a chest X-ray. Symptomatic patients may have insidious onset of cough, dyspnea, and chest pain. Constitutional symptoms like fever, fatigue, and weight loss are common. Extrapulmonary involvement can affect the skin (erythema nodosum, lupus pernio), eyes (uveitis), liver, spleen, and heart (arrhythmias, heart block). Hypercalcemia can occur due to production of 1,25-dihydroxyvitamin D by activated macrophages in the granulomas.",
    diagnosis: "The diagnosis requires three elements: 1) A compatible clinical and radiologic presentation, 2) Histologic evidence of non-caseating granulomas in a biopsy specimen (e.g., from transbronchial lung biopsy or a skin lesion), and 3) Exclusion of other causes of granulomatous disease, especially tuberculosis and fungal infections. Elevated serum angiotensin-converting enzyme (ACE) levels are suggestive but not specific.",
    treatment: "Many asymptomatic patients require no treatment and can be observed, as spontaneous remission is common. For symptomatic or progressive disease, or with involvement of critical organs (eyes, heart, nervous system), the mainstay of treatment is oral corticosteroids. For patients requiring long-term therapy, steroid-sparing immunosuppressants like methotrexate or azathioprine are used.",
    "management": "Management involves regular follow-up with pulmonary function tests and imaging to monitor disease activity and organ function.",
    "prognosis": "The prognosis is generally good, with 60-70% of patients recovering with minimal or no residual manifestations. About 20% have permanent lung dysfunction, and 10-15% have progressive, fibrotic disease.",
    "notes": "Sarcoidosis is a multisystem disease of unknown cause defined by non-caseating granulomas, most commonly presenting with bilateral hilar lymphadenopathy and driven by a CD4+ Th1 cell response.",
    "filters": {
      etiology: ["Idiopathic", "CD4+ T-Cell Driven", "Granulomatous Disease"],
      "clinical": ["Bilateral Hilar Lymphadenopathy", "Dyspnea", "Erythema Nodosum", "Uveitis", "Hypercalcemia"],
      diagnosis: ["Non-caseating Granulomas", "Exclusion of Infection", "Elevated ACE"],
      treatment: ["Observation", "Corticosteroids", "Methotrexate"]
    }
  },
  {
    id: "Resp20",
    name: "Hypersensitivity Pneumonitis (HP)",
    etiology: ["Inhaled Organic Antigens", "Type III and Type IV Hypersensitivity"],
    pathogenesis: "HP, also known as extrinsic allergic alveolitis, is an immune-mediated interstitial lung disease caused by intense or repeated inhalation of an organic antigen in a susceptible individual. Classic examples include 'Farmer's Lung' (from moldy hay) and 'Bird Fancier's Lung' (from avian proteins). The pathogenesis involves a combination of a Type III (immune complex) and Type IV (delayed-type, cell-mediated) hypersensitivity reaction. The inhaled antigen provokes both antibody production and a strong T-cell response, leading to the formation of poorly formed, non-caseating granulomas and an interstitial lymphocytic infiltrate.",
    morphology: "The characteristic histologic triad is: 1) Interstitial pneumonitis, consisting of a prominent lymphocytic infiltrate. 2) Poorly formed, non-caseating interstitial granulomas (in contrast to the well-formed, discrete granulomas of sarcoidosis). 3) Cellular bronchiolitis, with inflammation centered on the small airways. In chronic HP, progressive fibrosis and honeycombing can develop, which may be indistinguishable from UIP.",
    clinicalFeatures: "The presentation depends on the intensity and frequency of exposure. \n· Acute HP: Occurs 4-6 hours after heavy exposure. Patients develop abrupt onset of fever, chills, malaise, cough, and dyspnea, mimicking an infection. Symptoms resolve within days upon removal from the exposure. \n· Chronic HP: Results from continuous, low-level exposure. Patients have an insidious onset of progressive dyspnea, cough, and fatigue. This form often leads to irreversible fibrosis.",
    diagnosis: "A detailed environmental and occupational history is the single most important diagnostic tool. The diagnosis is supported by finding serum precipitating IgG antibodies against the suspected antigen. HRCT in acute/subacute HP often shows diffuse ground-glass opacities and centrilobular nodules. Bronchoalveolar lavage (BAL) fluid typically shows a marked lymphocytosis, with a low CD4/CD8 ratio. A lung biopsy showing the characteristic triad can confirm the diagnosis.",
    treatment: "The most crucial step in treatment is complete avoidance of the inciting antigen. For acute episodes or progressive disease, oral corticosteroids are effective at controlling the inflammation. In chronic fibrotic HP, the response to steroids is poor, and antifibrotics may be considered.",
    "management": "Management is centered on strict and permanent antigen avoidance. This may require a change in occupation or lifestyle.",
    "prognosis": "The prognosis is excellent for acute HP if the antigen is removed. Chronic HP has a more guarded prognosis, as the fibrosis can be progressive and irreversible even after antigen avoidance.",
    "notes": "Hypersensitivity pneumonitis is an immune-mediated lung disease caused by inhaled organic antigens (e.g., 'Farmer's Lung'), characterized histologically by interstitial lymphocytes and poorly formed granulomas. Antigen avoidance is the cornerstone of treatment.",
    "filters": {
      etiology: ["Organic Dust Inhalation", "Type III Hypersensitivity", "Type IV Hypersensitivity", "Farmer's Lung", "Bird Fancier's Lung"],
      "clinical": ["Acute Flu-like Illness", "Progressive Dyspnea (Chronic)", "Cough"],
      diagnosis: ["Exposure History", "Serum IgG Precipitins", "Poorly Formed Granulomas", "BAL Lymphocytosis"],
      treatment: ["Antigen Avoidance", "Corticosteroids"]
    }
  },
  {
    id: "Resp21",
    name: "Drug- and Radiation-Induced Lung Disease",
    etiology: ["Chemotherapy (Bleomycin, Methotrexate)", "Amiodarone", "Radiation Therapy"],
    pathogenesis: "Various drugs and therapeutic radiation can cause lung injury through different mechanisms. \n· Direct Toxicity: Some agents, like the chemotherapy drug bleomycin, cause direct endothelial and epithelial cell injury, leading to an inflammatory response and subsequent fibrosis. \n· Hypersensitivity Reactions: Drugs like methotrexate can induce a hypersensitivity pneumonitis. \n· Amiodarone: This antiarrhythmic drug is lipophilic and accumulates in lung macrophages, causing a phospholipidosis that leads to both direct toxicity and an inflammatory response. \n· Radiation: Radiation therapy to the chest causes acute radiation pneumonitis (1-6 months post-treatment) due to damage to alveolar epithelial cells and an influx of inflammatory cells. This is often followed by late-stage radiation fibrosis (developing after 6 months) as a result of aberrant wound healing and cytokine release.",
    morphology: "The histologic patterns are varied and can mimic other interstitial lung diseases. Common patterns include diffuse alveolar damage (DAD), nonspecific interstitial pneumonia (NSIP), organizing pneumonia (COP), or chronic fibrosis that can be indistinguishable from UIP. Amiodarone toxicity is characterized by foamy macrophages filled with lipid. Radiation changes include atypical, reactive pneumocytes and dense, hyaline fibrosis.",
    clinicalFeatures: "The presentation is variable, ranging from an acute onset of cough, dyspnea, and fever (in hypersensitivity or acute radiation pneumonitis) to an insidious onset of progressive dyspnea and non-productive cough (in chronic fibrosis). A thorough medication and treatment history is paramount.",
    diagnosis: "This is a diagnosis of exclusion, made by correlating a compatible clinical and radiologic pattern with a history of exposure to a known offending agent, after ruling out other causes. The timing of symptom onset relative to the start of the drug or radiation is a key clue. A lung biopsy may be needed to characterize the pattern of injury but is often non-specific.",
    treatment: "The primary treatment is immediate cessation of the offending drug. Corticosteroids are often used to control the inflammatory component, especially in cases of hypersensitivity, organizing pneumonia, or acute radiation pneumonitis. There is no effective treatment for established drug- or radiation-induced fibrosis.",
    "management": "Management involves supportive care, including supplemental oxygen for hypoxemia. Patients receiving drugs known to cause pulmonary toxicity (e.g., amiodarone, bleomycin) require baseline and periodic monitoring with pulmonary function tests and imaging.",
    "prognosis": "The prognosis is highly variable. Acute inflammatory patterns often improve or resolve after drug withdrawal and steroid treatment. Established fibrosis, however, is generally irreversible and may be progressive.",
    "notes": "Drug- and radiation-induced lung disease is a diagnosis of exclusion based on exposure history. Bleomycin, amiodarone, and chest radiation are classic causes, and the resulting injury can mimic a wide range of interstitial lung diseases.",
    "filters": {
      etiology: ["Bleomycin", "Amiodarone", "Methotrexate", "Radiation"],
      "clinical": ["Dyspnea", "Cough", "Fever", "Progressive Fibrosis"],
      diagnosis: ["Exposure History", "Diagnosis of Exclusion", "Variable HRCT Patterns"],
      treatment: ["Stop Offending Agent", "Corticosteroids", "Supportive Care"]
    }
  },

  {
    id: "Resp22",
    name: "Community-Acquired Bacterial Pneumonia (Streptococcus pneumoniae)",
    etiology: ["Streptococcus pneumoniae"],
    pathogenesis: "Streptococcus pneumoniae is the most common cause of community-acquired pneumonia (CAP). The bacteria are often inhaled into the lower respiratory tract. Its polysaccharide capsule is the major virulence factor, protecting it from phagocytosis. In the alveoli, the bacteria multiply rapidly, provoking a potent inflammatory response. This leads to an outpouring of protein-rich edema fluid into the alveolar spaces, followed by massive recruitment of neutrophils and red blood cells. This process spreads contiguously through the pores of Kohn, leading to widespread consolidation of a lobe (lobar pneumonia).",
    morphology: "The classic presentation is a lobar pneumonia, which evolves through four stages: \n1) Congestion (first 24 hours): The lung is heavy, boggy, and red. Alveoli are filled with proteinaceous fluid, bacteria, and scattered neutrophils. \n2) Red Hepatization (days 2-4): The lung lobe has a liver-like consistency. Alveoli are packed with neutrophils, extravasated red blood cells, and fibrin. \n3) Gray Hepatization (days 4-6): The lung is grayish-brown and firm. The red cells have been lysed and degraded, while the alveoli remain filled with a fibrinosuppurative exudate. \n4) Resolution (after day 8): The exudate is enzymatically digested and cleared by macrophages, or coughed up. The lung architecture is restored to normal.",
    clinicalFeatures: "Patients present with the abrupt onset of high fever, shaking chills, and a productive cough with purulent, rust-colored sputum. Pleuritic chest pain (sharp pain on inspiration) is common due to inflammation of the pleura. On examination, there are signs of consolidation, such as bronchial breath sounds, dullness to percussion, and egophony.",
    diagnosis: "Diagnosis is suspected clinically and confirmed by a chest X-ray showing a lobar or segmental consolidation. A Gram stain of the sputum will show numerous neutrophils and gram-positive, lancet-shaped diplococci. A urinary antigen test for S. pneumoniae is a rapid and specific diagnostic tool.",
    treatment: "The treatment of choice is antibiotics. For outpatients, amoxicillin or a macrolide (e.g., azithromycin) may be used. For hospitalized patients, a beta-lactam (e.g., ceftriaxone) plus a macrolide, or a respiratory fluoroquinolone (e.g., levofloxacin) is recommended.",
    "management": "Management includes supportive care with hydration and antipyretics. Prevention through vaccination (PCV13, PPSV23) is highly effective and recommended for children, older adults, and at-risk populations.",
    "prognosis": "With appropriate and timely antibiotic therapy, the prognosis is excellent for most healthy individuals. Mortality is higher in the elderly and those with significant comorbidities.",
    "notes": "S. pneumoniae is the classic cause of lobar pneumonia, which pathologically evolves through four stages: congestion, red hepatization, gray hepatization, and resolution. The polysaccharide capsule is its key virulence factor.",
    "filters": {
      etiology: ["Streptococcus pneumoniae", "Gram-Positive Diplococci"],
      "clinical": ["Abrupt High Fever", "Shaking Chills", "Rust-Colored Sputum", "Pleuritic Chest Pain"],
      diagnosis: ["Lobar Consolidation", "Sputum Gram Stain", "Urinary Antigen Test"],
      treatment: ["Amoxicillin", "Ceftriaxone", "Macrolide", "Vaccination"]
    }
  },
  {
    id: "Resp23",
    name: "Staphylococcus aureus Pneumonia",
    etiology: ["Staphylococcus aureus", "Post-Influenza", "Nosocomial Infection"],
    pathogenesis: "Staphylococcus aureus pneumonia can be community-acquired, often as a severe, necrotizing superinfection following an influenza virus infection. It is also a common cause of hospital-acquired (nosocomial) pneumonia. S. aureus has numerous virulence factors, including toxins like Panton-Valentine leukocidin (PVL), which destroys leukocytes and causes tissue necrosis. The infection leads to the formation of lung abscesses and can spread hematogenously from other sites (e.g., endocarditis).",
    morphology: "The characteristic pattern is a bronchopneumonia, with patchy areas of consolidation centered on bronchioles. There is a strong tendency for abscess formation, leading to destruction of the lung parenchyma and the formation of cavities. In infants, this can lead to the formation of pneumatoceles (thin-walled, air-filled cysts). Empyema (pus in the pleural space) is a common complication.",
    clinicalFeatures: "Patients present with a severe, rapidly progressive illness, especially in the post-influenza setting. Symptoms include high fever, cough with purulent sputum, and dyspnea. The pneumonia is often complicated by bacteremia, septic shock, and metastatic abscesses. It is a common cause of ventilator-associated pneumonia (VAP).",
    diagnosis: "Diagnosis is suspected in high-risk patients (e.g., post-influenza, hospitalized, IV drug user). A chest X-ray or CT scan shows patchy infiltrates, often with multiple cavities or pneumatoceles. Sputum or blood cultures growing S. aureus confirm the diagnosis. Gram stain shows gram-positive cocci in clusters.",
    treatment: "Treatment requires antibiotics with activity against S. aureus. For methicillin-sensitive S. aureus (MSSA), an anti-staphylococcal penicillin (e.g., nafcillin, oxacillin) is used. For methicillin-resistant S. aureus (MRSA), which is common, vancomycin or linezolid is required. Drainage of empyema is often necessary.",
    "management": "Management involves aggressive supportive care for sepsis and respiratory failure. Infection control measures are critical to prevent the spread of MRSA in hospitals.",
    "prognosis": "The prognosis is guarded, with a high mortality rate, particularly for MRSA pneumonia and in the post-influenza setting, due to the necrotizing nature of the infection and the high rate of complications.",
    "notes": "S. aureus pneumonia is a severe, necrotizing pneumonia characterized by the formation of abscesses and pneumatoceles, often occurring after influenza or as a nosocomial infection. Treatment must cover MRSA (vancomycin) in many cases.",
    "filters": {
      etiology: ["Staphylococcus aureus", "Post-Influenza", "Nosocomial", "MRSA"],
      "clinical": ["Necrotizing Pneumonia", "High Fever", "Abscess Formation", "Empyema"],
      diagnosis: ["Cavities on CXR", "Pneumatoceles", "Gram-Positive Cocci in Clusters", "Culture"],
      treatment: ["Vancomycin", "Linezolid", "Nafcillin", "Abscess Drainage"]
    }
  },
  {
    id: "Resp24",
    name: "Klebsiella pneumoniae Pneumonia",
    etiology: ["Klebsiella pneumoniae", "Alcoholism", "Diabetes Mellitus"],
    pathogenesis: "Klebsiella pneumoniae is a gram-negative bacillus that typically causes pneumonia in debilitated or malnourished individuals, particularly chronic alcoholics and diabetics. The organism has a thick polysaccharide capsule that protects it from phagocytosis and contributes to the thick, mucoid nature of the exudate. The infection is often destructive, leading to necrosis and abscess formation.",
    morphology: "Klebsiella typically causes a lobar pneumonia, similar to S. pneumoniae, but it is characterized by a very thick, gelatinous, and mucoid inflammatory exudate due to the organism's abundant capsule. It most commonly affects the upper lobes, particularly the posterior segment of the right upper lobe. The intense inflammation and edema can cause the affected lobe to expand, leading to a characteristic 'bulging fissure' sign on imaging.",
    clinicalFeatures: "The presentation is often acute and severe. Patients have classic pneumonia symptoms like fever and cough, but the sputum is classically described as thick, mucoid, and currant jelly-like (a mixture of blood, mucus, and necrotic lung tissue). Patients are often critically ill with sepsis.",
    diagnosis: "The diagnosis is suspected in a high-risk patient (e.g., alcoholic) with severe pneumonia. A chest X-ray showing a dense lobar consolidation, often in an upper lobe with a bulging fissure, is highly suggestive. Sputum Gram stain shows plump, encapsulated, gram-negative rods. Culture confirms the diagnosis.",
    treatment: "Klebsiella is a gram-negative rod, so treatment requires broad-spectrum antibiotics, typically a third-generation cephalosporin (e.g., ceftriaxone) or a fluoroquinolone. Many hospital-acquired strains are multidrug-resistant (e.g., produce extended-spectrum beta-lactamases, ESBL), requiring carbapenems.",
    "management": "Management involves supportive care for respiratory failure and sepsis, and addressing the underlying predisposing conditions.",
    "prognosis": "The prognosis is poor, with a high mortality rate due to the severity of the illness, the high rate of complications like abscess and empyema, and the debilitated state of the typical host.",
    "notes": "Klebsiella pneumonia is a severe pneumonia of alcoholics and diabetics, classically affecting the upper lobes and producing thick, 'currant jelly' sputum. The bulging fissure sign on X-ray is a characteristic finding.",
    "filters": {
      etiology: ["Klebsiella pneumoniae", "Gram-Negative Rod", "Alcoholism", "Diabetes"],
      "clinical": ["Currant Jelly Sputum", "Upper Lobe Pneumonia", "Abscess"],
      diagnosis: ["Bulging Fissure Sign", "Encapsulated Gram-Negative Rods", "Culture"],
      treatment: ["Third-Gen Cephalosporin", "Carbapenem (for ESBL)"]
    }
  },
  {
    id: "Resp25",
    name: "Mycoplasma pneumoniae Pneumonia",
    etiology: ["Mycoplasma pneumoniae"],
    pathogenesis: "Mycoplasma pneumoniae is a common cause of atypical pneumonia, particularly in children and young adults ('walking pneumonia'). It is a unique bacterium because it lacks a cell wall. It is transmitted by respiratory droplets and attaches to the respiratory epithelium via a specialized P1 adhesion protein. This causes ciliostasis and epithelial cell necrosis, leading to an inflammatory response that is largely confined to the interstitium (the alveolar walls), rather than the alveolar spaces.",
    morphology: "The pattern is an interstitial pneumonitis. The alveolar septa are widened and edematous, with an inflammatory infiltrate of lymphocytes, plasma cells, and macrophages. The alveolar spaces remain largely clear, which is why patients often have less severe respiratory symptoms and physical exam findings compared to typical bacterial pneumonia.",
    clinicalFeatures: "The onset is usually insidious, with low-grade fever, headache, and malaise preceding the respiratory symptoms. The cough is a prominent feature and is typically non-productive or produces only scant sputum. Patients are often described as 'walking around' despite having pneumonia, as they do not appear severely ill. Extrapulmonary manifestations can occur, including erythema multiforme and cold agglutinins (IgM antibodies that agglutinate RBCs at cold temperatures), which can cause a mild hemolytic anemia.",
    diagnosis: "Diagnosis is often clinical. A chest X-ray shows interstitial infiltrates that often appear much worse than the patient's clinical state suggests. Sputum Gram stain is unhelpful as Mycoplasma lacks a cell wall and cannot be visualized. Diagnosis can be confirmed with serology (detecting IgM or rising IgG titers) or PCR testing.",
    treatment: "Since Mycoplasma lacks a cell wall, beta-lactam antibiotics (like penicillin and cephalosporins) are ineffective. The treatment of choice is a macrolide (e.g., azithromycin) or a tetracycline (e.g., doxycycline).",
    "management": "Management is supportive. The illness is typically self-limited.",
    "prognosis": "The prognosis is excellent, with most patients recovering fully without complications.",
    "notes": "Mycoplasma pneumoniae causes 'walking pneumonia,' an atypical interstitial pneumonia common in young adults. It lacks a cell wall, so it is treated with macrolides or tetracyclines, not penicillins. It can be associated with cold agglutinins.",
    "filters": {
      etiology: ["Mycoplasma pneumoniae", "No Cell Wall"],
      "clinical": ["Walking Pneumonia", "Insidious Onset", "Non-productive Cough", "Cold Agglutinins"],
      diagnosis: ["Interstitial Infiltrate", "CXR worse than patient", "Serology", "PCR"],
      treatment: ["Macrolide (Azithromycin)", "Doxycycline"]
    }
  },
  {
    id: "Resp26",
    name: "Legionella pneumophila Pneumonia (Legionnaires' Disease)",
    etiology: ["Legionella pneumophila"],
    pathogenesis: "Legionella pneumophila is a gram-negative rod that causes Legionnaires' disease, a severe form of atypical pneumonia. The organism thrives in aquatic environments (e.g., air conditioning cooling towers, water systems) and is transmitted by inhalation of aerosolized contaminated water. Once in the lung, it is phagocytosed by alveolar macrophages, but it prevents phagosome-lysosome fusion and replicates within the macrophage, eventually killing it and spreading to infect others. This leads to a potent inflammatory response and pneumonia.",
    morphology: "The histologic pattern can be variable, ranging from a bronchopneumonia to a lobar consolidation. The inflammatory exudate is predominantly composed of neutrophils and macrophages. It is a destructive pneumonia, but abscess formation is less common than with S. aureus or Klebsiella.",
    clinicalFeatures: "Legionnaires' disease is a severe, multisystem illness. It presents with very high fever, a cough that may be dry or productive, and prominent extrapulmonary symptoms. These include significant gastrointestinal symptoms (diarrhea, vomiting, abdominal pain) and neurologic symptoms (headache, confusion, delirium). A characteristic laboratory finding is hyponatremia (low serum sodium). A milder, self-limited form of the illness without pneumonia is called Pontiac fever.",
    diagnosis: "The diagnosis is suspected in a patient with pneumonia plus prominent GI or neurologic symptoms and hyponatremia. Sputum Gram stain is not useful as Legionella stains poorly. The preferred diagnostic test is the Legionella urinary antigen test, which is rapid and specific for the most common serogroup. Culture on specialized buffered charcoal yeast extract (BCYE) agar is the gold standard but is slow.",
    treatment: "The treatment of choice is a macrolide (e.g., azithromycin) or a respiratory fluoroquinolone (e.g., levofloxacin). Beta-lactams are not effective as the organism is intracellular.",
    "management": "Management involves supportive care for severe pneumonia and correction of electrolyte abnormalities. Identifying and decontaminating the environmental source is critical for public health.",
    "prognosis": "The prognosis can be poor if not recognized and treated promptly, with a mortality rate of 10-15% in hospitalized patients.",
    "notes": "Legionnaires' disease is a severe atypical pneumonia caused by Legionella, transmitted from contaminated water sources. It is classically associated with high fever, pneumonia, diarrhea, confusion, and hyponatremia. The urinary antigen test is the key diagnostic tool.",
    "filters": {
      etiology: ["Legionella pneumophila", "Contaminated Water", "Intracellular Bacteria"],
      "clinical": ["High Fever", "Pneumonia", "Diarrhea", "Confusion", "Hyponatremia"],
      diagnosis: ["Urinary Antigen Test", "Culture on BCYE Agar", "Poor Gram Stain"],
      treatment: ["Macrolide (Azithromycin)", "Fluoroquinolone (Levofloxacin)"]
    }
  },
  {
    id: "Resp27",
    name: "Chlamydophila pneumoniae Pneumonia",
    etiology: ["Chlamydophila pneumoniae"],
    pathogenesis: "Chlamydophila pneumoniae is an obligate intracellular bacterium and a common cause of atypical pneumonia, particularly in older adults. It is transmitted person-to-person via respiratory droplets. The organism has a unique developmental cycle, alternating between an infectious but metabolically inactive elementary body (EB) and a replicative but non-infectious reticulate body (RB) inside the host cell. Infection of the respiratory epithelium leads to an interstitial inflammatory response.",
    morphology: "The pattern is an interstitial pneumonitis, similar to that caused by Mycoplasma, with a lymphocytic and macrophagic infiltrate in the alveolar walls.",
    clinicalFeatures: "The clinical presentation is typically mild and similar to Mycoplasma pneumonia, with an insidious onset of cough and low-grade fever. Hoarseness or laryngitis is a common preceding symptom. The illness is often biphasic, starting with pharyngitis and hoarseness, followed a week or two later by the onset of pneumonia. It has been associated with atherosclerosis, but a causal link is not definitively established.",
    diagnosis: "Diagnosis is difficult and often clinical. Chest X-ray shows patchy interstitial or subsegmental infiltrates. Serology (microimmunofluorescence) is the most common diagnostic method, looking for IgM or a fourfold rise in IgG titers, but it is often not performed in routine practice. PCR is also available.",
    treatment: "Like Mycoplasma, the treatment of choice is a macrolide (azithromycin) or a tetracycline (doxycycline).",
    "management": "The illness is usually self-limited and managed supportively.",
    "prognosis": "Prognosis is excellent.",
    "notes": "Chlamydophila pneumoniae causes a mild atypical pneumonia, often in older adults, that is frequently preceded by hoarseness or laryngitis.",
    "filters": {
      etiology: ["Chlamydophila pneumoniae", "Obligate Intracellular"],
      "clinical": ["Atypical Pneumonia", "Hoarseness", "Laryngitis", "Biphasic Illness"],
      diagnosis: ["Serology", "PCR", "Interstitial Infiltrate"],
      treatment: ["Macrolide (Azithromycin)", "Doxycycline"]
    }
  },
  {
    id: "Resp28",
    name: "Influenza Pneumonia",
    etiology: ["Influenza Virus (Types A and B)"],
    pathogenesis: "Influenza virus is a major cause of viral pneumonia. The virus has two key surface glycoproteins: hemagglutinin (HA), which binds to sialic acid on respiratory epithelial cells to allow entry, and neuraminidase (NA), which cleaves the sialic acid to allow release of newly formed virions. The virus replicates within these cells, causing cell death and necrosis of the respiratory epithelium. This compromises the physical and mucociliary barriers of the lung, leading to two main types of pneumonia: 1) Primary influenza viral pneumonia, where the virus itself invades the lung parenchyma, causing an interstitial pneumonitis. 2) Secondary bacterial pneumonia (more common), where the damaged airways become superinfected with bacteria, classically S. aureus or S. pneumoniae.",
    morphology: "In primary viral pneumonia, the histology shows an interstitial pneumonitis with a lymphocytic infiltrate in the alveolar walls. In severe cases, it can progress to diffuse alveolar damage (DAD) with hyaline membranes. In secondary bacterial pneumonia, the morphology is that of the bacterial pathogen (e.g., necrotizing bronchopneumonia with S. aureus).",
    clinicalFeatures: "The illness begins with the classic flu syndrome: abrupt onset of fever, headache, myalgias, and malaise, with a non-productive cough. In uncomplicated influenza, these symptoms resolve in about a week. Primary viral pneumonia presents as a rapid worsening of respiratory symptoms with progressive dyspnea and hypoxemia, without an intervening period of improvement. Secondary bacterial pneumonia is characterized by a period of improvement after the initial flu, followed by a clinical relapse with high fever and a productive cough.",
    diagnosis: "Diagnosis is suspected clinically during flu season. Rapid antigen tests on nasopharyngeal swabs are common but have limited sensitivity. The gold standard for diagnosis is reverse transcriptase-polymerase chain reaction (RT-PCR), which is highly sensitive and specific.",
    treatment: "Treatment for influenza is with antiviral drugs that inhibit neuraminidase, such as oseltamivir, zanamivir, or peramivir. These are most effective when started within 48 hours of symptom onset. For secondary bacterial pneumonia, appropriate antibiotics are required (e.g., vancomycin if post-influenza S. aureus is suspected).",
    "management": "The cornerstone of management is prevention through annual vaccination. Supportive care is important for symptomatic relief.",
    "prognosis": "Prognosis is good for uncomplicated influenza. Primary viral pneumonia and secondary bacterial pneumonia carry a significant risk of mortality, especially in high-risk groups (elderly, pregnant women, those with comorbidities).",
    "notes": "Influenza can cause primary viral pneumonia or, more commonly, predispose to a secondary bacterial pneumonia, classically with S. aureus. Treatment is with neuraminidase inhibitors like oseltamivir.",
    "filters": {
      etiology: ["Influenza Virus", "Viral Infection"],
      "clinical": ["Abrupt Fever", "Myalgias", "Headache", "Secondary Bacterial Pneumonia"],
      diagnosis: ["RT-PCR", "Rapid Antigen Test"],
      treatment: ["Oseltamivir", "Neuraminidase Inhibitor", "Vaccination"]
    }
  },
  {
    id: "Resp29",
    name: "COVID-19 (SARS-CoV-2) Pneumonia",
    etiology: ["Severe Acute Respiratory Syndrome Coronavirus 2 (SARS-CoV-2)"],
    pathogenesis: "SARS-CoV-2 is a coronavirus that causes COVID-19. The viral spike (S) protein binds with high affinity to the angiotensin-converting enzyme 2 (ACE2) receptor, which is highly expressed on type II pneumocytes in the lung. After entry, the virus replicates, leading to pneumocyte death and a diffuse inflammatory response. In severe cases, this can trigger a dysregulated immune response or 'cytokine storm,' with massive release of pro-inflammatory cytokines (e.g., IL-6, TNF-α). This leads to diffuse alveolar damage (DAD), endothelial injury, and a prothrombotic state with widespread microthrombi formation, culminating in acute respiratory distress syndrome (ARDS).",
    morphology: "The key pathologic finding in severe COVID-19 pneumonia is diffuse alveolar damage (DAD). This is characterized by interstitial edema, an inflammatory infiltrate of lymphocytes and macrophages, and the formation of hyaline membranes lining the alveolar ducts and spaces. Widespread microthrombi in the pulmonary capillaries are also a characteristic feature. Later stages can show organizing pneumonia and fibrosis.",
    clinicalFeatures: "The clinical spectrum is broad, from asymptomatic infection to critical illness. Common symptoms include fever, cough, fatigue, and loss of taste or smell (anosmia/ageusia). Severe disease is characterized by the onset of dyspnea and hypoxemia about a week after initial symptoms. It can progress to ARDS, sepsis, and multi-organ failure. A notable feature is 'silent hypoxemia,' where patients have very low oxygen saturation without proportional dyspnea. The hypercoagulable state can lead to venous and arterial thromboembolism (e.g., PE, stroke).",
    diagnosis: "The standard diagnostic test is RT-PCR on a nasopharyngeal swab. Chest imaging in symptomatic patients often shows bilateral, peripheral, ground-glass opacities. Laboratory findings in severe disease include lymphopenia, elevated inflammatory markers (CRP, ferritin, D-dimer), and elevated troponin and liver enzymes.",
    treatment: "Treatment depends on severity. For hospitalized patients with hypoxemia, treatment includes the antiviral drug remdesivir, the anti-inflammatory corticosteroid dexamethasone (which improves survival in hypoxic patients), and immunomodulators like baricitinib or tocilizumab (an IL-6 receptor antagonist). Anticoagulation is used to prevent thrombosis. Supportive care, including high-flow nasal cannula, non-invasive ventilation, or mechanical ventilation for ARDS, is critical.",
    "management": "Prevention through vaccination is the most effective public health strategy. Monoclonal antibodies can be used for early treatment in high-risk outpatients to prevent progression.",
    "prognosis": "Prognosis is highly variable and depends on age, comorbidities, vaccination status, and disease severity. While most recover, a significant minority develop severe disease with high mortality. Some survivors experience long-term sequelae ('Long COVID').",
    "notes": "Severe COVID-19 pneumonia is characterized by diffuse alveolar damage (DAD) and a prothrombotic state, driven by a dysregulated immune response to SARS-CoV-2. Dexamethasone is a key treatment that improves survival in hypoxic patients.",
    "filters": {
      etiology: ["SARS-CoV-2", "Coronavirus", "ACE2 Receptor"],
      "clinical": ["Fever", "Cough", "Anosmia", "Dyspnea", "Silent Hypoxemia", "Thrombosis"],
      diagnosis: ["RT-PCR", "Bilateral Ground-Glass Opacities", "Lymphopenia", "High D-Dimer"],
      treatment: ["Dexamethasone", "Remdesivir", "Anticoagulation", "Vaccination"]
    }
  },
  {
    id: "Resp30",
    name: "Respiratory Syncytial Virus (RSV) Pneumonia",
    etiology: ["Respiratory Syncytial Virus (RSV)"],
    pathogenesis: "RSV is the most common cause of lower respiratory tract infection (bronchiolitis and pneumonia) in infants and young children. The virus infects the bronchiolar epithelium, causing cell necrosis and a significant inflammatory response with peribronchiolar lymphocytic infiltration and submucosal edema. The combination of edema, mucus production, and sloughed necrotic epithelial cells obstructs the small airways (bronchioles), leading to air trapping and atelectasis.",
    morphology: "The characteristic lesion is an acute bronchiolitis. The small airways are plugged with mucus and cellular debris. The bronchiolar walls are infiltrated with lymphocytes. A key feature is the formation of syncytia, where infected epithelial cells fuse together to form multinucleated giant cells.",
    clinicalFeatures: "The illness typically begins as an upper respiratory infection with rhinorrhea and congestion. It then progresses over a few days to the lower respiratory tract, causing cough, tachypnea, and prominent wheezing and crackles on auscultation. In young infants, it can cause severe respiratory distress with nasal flaring, intercostal retractions, and hypoxemia. Apnea can be a presenting symptom in very young infants.",
    diagnosis: "Diagnosis is usually clinical, based on the age of the patient and the characteristic symptoms of bronchiolitis during the winter season. It can be confirmed with a rapid antigen test or RT-PCR on a nasopharyngeal swab.",
    treatment: "Treatment is primarily supportive. This includes nasal suctioning to clear the upper airway, hydration, and supplemental oxygen if needed to maintain saturation >90%. Bronchodilators and steroids are generally not recommended as they have not been shown to be effective. For high-risk infants (e.g., premature, congenital heart disease), passive immunization with a monoclonal antibody (palivizumab) can be given during the RSV season to prevent severe disease.",
    "management": "Hospitalization is required for infants with significant respiratory distress, hypoxemia, or dehydration.",
    "prognosis": "The prognosis is excellent for most healthy infants, with recovery in 1-2 weeks. However, it is a major cause of infant hospitalization and can be fatal in high-risk populations. Severe RSV bronchiolitis in infancy is associated with an increased risk of developing asthma later in life.",
    "notes": "RSV is the number one cause of bronchiolitis and pneumonia in infants, causing small airway obstruction due to necrosis and inflammation. Treatment is supportive, and prevention in high-risk infants is with palivizumab.",
    "filters": {
      etiology: ["Respiratory Syncytial Virus", "Viral Infection"],
      "clinical": ["Bronchiolitis", "Wheezing", "Tachypnea", "Respiratory Distress (Infants)"],
      diagnosis: ["Clinical Diagnosis (Infants)", "Rapid Antigen Test", "RT-PCR"],
      treatment: ["Supportive Care", "Oxygen", "Nasal Suctioning", "Palivizumab (Prophylaxis)"]
    }
  },
  {
    id: "Resp31",
    name: "Cytomegalovirus (CMV) Pneumonia",
    etiology: ["Cytomegalovirus (CMV)"],
    pathogenesis: "CMV is a herpesvirus that typically causes asymptomatic or mononucleosis-like illness in immunocompetent hosts. However, it can cause severe, life-threatening disease in immunocompromised individuals, particularly allogeneic hematopoietic stem cell transplant (HSCT) and solid organ transplant recipients. CMV pneumonia results from either reactivation of latent virus in the recipient or primary infection from the donor organ. The virus infects endothelial cells and pneumocytes, leading to an interstitial pneumonitis.",
    morphology: "The histologic pattern is an interstitial pneumonitis with focal or diffuse distribution. The pathognomonic finding is the presence of enlarged cells (cytomegaly) containing a large, eosinophilic intranuclear inclusion surrounded by a clear halo, creating a characteristic 'owl's eye' appearance. Basophilic cytoplasmic inclusions may also be seen.",
    clinicalFeatures: "CMV pneumonia occurs almost exclusively in severely immunocompromised patients. The onset is typically subacute, with fever, non-productive cough, and progressive dyspnea and hypoxemia, usually occurring 1-4 months post-transplant. It can rapidly progress to ARDS.",
    diagnosis: "Diagnosis is suspected in an immunocompromised patient with interstitial pneumonia. The definitive diagnosis requires detection of the virus in lung tissue. Bronchoalveolar lavage (BAL) fluid can be tested for CMV by culture, antigen detection, or quantitative PCR. A lung biopsy showing the characteristic 'owl's eye' viral inclusions is diagnostic but rarely performed. Monitoring of CMV viral load in the blood (by PCR) is used to guide pre-emptive therapy.",
    treatment: "The treatment of choice is intravenous ganciclovir. Foscarnet is a second-line agent used for ganciclovir-resistant strains. Reducing the patient's overall immunosuppression, if possible, is also a key part of management.",
    "management": "Management in high-risk transplant patients focuses on prophylaxis or pre-emptive therapy. Patients are monitored with regular blood CMV PCR tests, and if the viral load rises above a certain threshold, antiviral therapy is initiated to prevent the development of end-organ disease like pneumonia.",
    "prognosis": "Even with treatment, the mortality rate of CMV pneumonia in transplant recipients is high, ranging from 30% to 50%.",
    "notes": "CMV pneumonia is a severe interstitial pneumonia of the immunocompromised host (especially transplant recipients), characterized histologically by 'owl's eye' intranuclear inclusions. Treatment is with ganciclovir.",
    "filters": {
      etiology: ["Cytomegalovirus", "Herpesvirus", "Immunocompromised Host"],
      "clinical": ["Interstitial Pneumonia (Immunocompromised)", "Fever", "Dyspnea"],
      diagnosis: ["Owl's Eye Inclusions", "BAL PCR", "Blood Viral Load", "Biopsy"],
      treatment: ["Ganciclovir", "Foscarnet", "Pre-emptive Therapy"]
    }
  },

  {
    id: "Resp32",
    name: "Histoplasmosis",
    etiology: ["Histoplasma capsulatum"],
    pathogenesis: "Histoplasma capsulatum is a dimorphic fungus that is endemic to the Ohio and Mississippi River valleys. It exists as a mold in the soil, particularly soil enriched with bird or bat droppings. When the soil is disturbed, microconidia are aerosolized and inhaled. In the warmer temperature of the lung, they transform into their yeast form. The yeast are phagocytosed by alveolar macrophages, but they are able to survive and replicate intracellularly, similar to Mycobacterium tuberculosis. In most immunocompetent hosts, a cell-mediated immune response (Th1) contains the infection by forming granulomas.",
    morphology: "The morphology mimics tuberculosis. In primary infection, there is formation of epithelioid granulomas with caseous necrosis, typically in the lung parenchyma (Ghon focus) and hilar lymph nodes (Ghon complex). These granulomas heal by fibrosis and calcification. The yeast form is a small (2-5 μm), oval body seen within macrophages. In immunocompromised hosts, the infection can disseminate, leading to widespread granulomas in the liver, spleen, and bone marrow.",
    clinicalFeatures: "Over 95% of infections in immunocompetent hosts are asymptomatic or result in a mild, self-limited, flu-like illness. Some may develop acute pulmonary histoplasmosis with fever, cough, and hilar adenopathy. Chronic cavitary histoplasmosis can occur in patients with pre-existing lung disease (e.g., emphysema), mimicking reactivation tuberculosis with upper lobe cavities. Progressive disseminated histoplasmosis is a severe, life-threatening illness that occurs in immunocompromised patients (e.g., AIDS, transplant), presenting with fever, weight loss, hepatosplenomegaly, and pancytopenia.",
    diagnosis: "Diagnosis can be made by detecting the Histoplasma polysaccharide antigen in the urine or serum, which is a rapid and sensitive test, especially for disseminated disease. Serology (detecting antibodies) is useful for chronic forms. The definitive diagnosis is by culture (which is slow) or by visualizing the small, intracellular yeast on a tissue biopsy or BAL fluid stain (e.g., GMS or PAS).",
    treatment: "Asymptomatic or mild acute disease in immunocompetent hosts does not require treatment. For moderate to severe acute disease or chronic cavitary disease, the treatment is itraconazole. For severe, life-threatening disseminated disease, treatment is initiated with intravenous amphotericin B, followed by a long course of itraconazole.",
    "management": "Management depends on the clinical syndrome. No follow-up is needed for most primary infections.",
    "prognosis": "Prognosis is excellent for immunocompetent individuals. Disseminated histoplasmosis in the immunocompromised is fatal if not treated.",
    "notes": "Histoplasmosis is a dimorphic fungus from the Ohio/Mississippi River valleys that causes a TB-like illness with caseating granulomas. It is found as small, intracellular yeast within macrophages. Diagnosis is often made with a urine antigen test.",
    "filters": {
      etiology: ["Histoplasma capsulatum", "Dimorphic Fungus", "Bird/Bat Droppings"],
      "clinical": ["Asymptomatic", "TB-like Illness", "Disseminated Disease (Immunocompromised)", "Hepatosplenomegaly"],
      diagnosis: ["Urine Antigen Test", "Intracellular Yeast", "Culture", "Serology"],
      treatment: ["None (Mild)", "Itraconazole", "Amphotericin B (Severe)"]
    }
  },
  {
    id: "Resp33",
    name: "Coccidioidomycosis",
    etiology: ["Coccidioides immitis / posadasii"],
    pathogenesis: "Coccidioides is a dimorphic fungus endemic to the arid regions of the southwestern United States and Mexico ('Valley Fever'). It exists as a mold in the soil, and its infectious arthroconidia are aerosolized by soil disruption (e.g., dust storms, construction). When inhaled, the arthroconidia transform into the tissue form, which is a large, thick-walled spherule. The spherule matures and becomes filled with hundreds of endospores. Rupture of the spherule releases the endospores, which can then develop into new spherules, propagating the infection within the lung. A robust cell-mediated immune response is required to form granulomas and contain the infection.",
    morphology: "Similar to other endemic fungi, the infection elicits a granulomatous inflammatory response. The pathognomonic finding is the large (20-60 μm) spherule, which may be intact and filled with small endospores, or ruptured and releasing them. These are much larger than Histoplasma yeast. The granulomas can be caseating or non-caseating. The infection can leave behind thin-walled cavities or nodules.",
    clinicalFeatures: "About 60% of infections are asymptomatic. Symptomatic primary infection ('Valley Fever') presents as a self-limited, flu-like illness with fever, cough, chest pain, and fatigue. It is often associated with skin findings like erythema nodosum or erythema multiforme. A small percentage of patients develop complications like persistent nodules/cavities or progressive pneumonia. Disseminated disease is rare but severe, occurring in immunocompromised individuals and certain ethnic groups (e.g., Filipinos, African Americans). It can spread to the skin, bones, and most seriously, the meninges, causing a chronic meningitis.",
    diagnosis: "Diagnosis is often made with serology, detecting IgM antibodies for acute infection and rising IgG titers for ongoing infection. The definitive diagnosis is made by visualizing the characteristic large spherules in sputum, BAL fluid, or a tissue biopsy. Culture on Sabouraud agar can confirm the diagnosis but is a biohazard.",
    treatment: "Most primary infections are self-limited and require no treatment. For patients with severe or prolonged primary illness, or those at high risk for dissemination, treatment with an azole antifungal (e.g., fluconazole, itraconazole) is recommended. For severe or disseminated disease, particularly meningitis, treatment is initiated with amphotericin B. Coccidioidal meningitis requires lifelong suppressive therapy with fluconazole.",
    "management": "Management involves monitoring for complications or dissemination in high-risk patients.",
    "prognosis": "Prognosis is excellent for primary Valley Fever. Disseminated disease, especially meningitis, carries significant morbidity and requires lifelong treatment.",
    "notes": "Coccidioidomycosis ('Valley Fever') is a dimorphic fungus from the SW United States, characterized in tissue by large spherules filled with endospores. Dissemination to the meninges is a dreaded complication.",
    "filters": {
      etiology: ["Coccidioides immitis", "Dimorphic Fungus", "Southwestern US"],
      "clinical": ["Valley Fever", "Erythema Nodosum", "Flu-like Illness", "Meningitis (Disseminated)"],
      diagnosis: ["Spherules with Endospores", "Serology (IgM, IgG)", "Culture"],
      treatment: ["None (Mild)", "Fluconazole", "Amphotericin B (Severe)"]
    }
  },
  {
    id: "Resp34",
    name: "Blastomycosis",
    etiology: ["Blastomyces dermatitidis"],
    pathogenesis: "Blastomyces dermatitidis is a dimorphic fungus found in the soil and decaying organic matter in the eastern and central United States, particularly the Ohio-Mississippi River valleys and Great Lakes region. Infection occurs after inhalation of microconidia. In the lung, the fungus converts to its characteristic yeast form. The yeast has a thick, double-contoured wall that makes it resistant to phagocytosis. It elicits a mixed inflammatory response, with collections of neutrophils (suppuration) and granulomas.",
    morphology: "The histologic hallmark is the presence of large (8-15 μm), spherical, thick-walled yeast cells that characteristically reproduce by broad-based budding. The inflammatory response is mixed, with both suppurative (neutrophilic) and granulomatous inflammation. This dual pattern is highly characteristic.",
    clinicalFeatures: "The clinical spectrum is broad. Pulmonary blastomycosis can be asymptomatic, present as an acute pneumonia mimicking a bacterial infection, or as a chronic illness resembling TB or lung cancer. The most common feature of blastomycosis is its tendency to disseminate, even in immunocompetent hosts. The skin is the most frequent site of dissemination, causing characteristic verrucous (wart-like) or ulcerative skin lesions with irregular borders. The bones (osteomyelitis) and genitourinary tract (prostatitis) are other common sites of dissemination.",
    diagnosis: "The diagnosis is most rapidly made by direct microscopic visualization of the characteristic large, broad-based budding yeast in a clinical specimen (sputum, BAL fluid, or pus/biopsy from a skin lesion). Culture is the gold standard but is slow. A urine antigen test is also available and is quite sensitive, especially for disseminated disease.",
    treatment: "For mild to moderate pulmonary disease, the treatment of choice is itraconazole. For severe pulmonary disease or disseminated disease, treatment is initiated with amphotericin B, followed by a step-down to itraconazole.",
    "management": "Patients require a long course of antifungal therapy, typically 6-12 months.",
    "prognosis": "With appropriate antifungal therapy, the prognosis is good. Untreated disseminated disease can be fatal.",
    "notes": "Blastomycosis is a dimorphic fungus from the eastern/central US that causes a mixed suppurative and granulomatous reaction. It is defined by its large yeast form with a single, broad-based bud. It has a strong tendency to disseminate to the skin and bones.",
    "filters": {
      etiology: ["Blastomyces dermatitidis", "Dimorphic Fungus", "Eastern/Central US"],
      "clinical": ["Pneumonia", "Skin Lesions (Verrucous)", "Osteomyelitis", "Disseminated Disease"],
      diagnosis: ["Broad-Based Budding Yeast", "Urine Antigen Test", "Culture", "Biopsy"],
      treatment: ["Itraconazole", "Amphotericin B (Severe)"]
    }
  },
  {
    id: "Resp35",
    name: "Pneumocystis jirovecii Pneumonia (PCP)",
    etiology: ["Pneumocystis jirovecii"],
    pathogenesis: "Pneumocystis jirovecii is a ubiquitous fungus that causes pneumonia almost exclusively in severely immunocompromised individuals, particularly those with advanced HIV/AIDS (CD4 count < 200 cells/mm³), transplant recipients, and patients on chronic high-dose corticosteroids. It is transmitted via the airborne route. In an immunocompromised host, inhaled organisms proliferate in the alveoli. They attach to type I pneumocytes and cause damage, leading to an inflammatory response. The alveoli become filled with a characteristic foamy, proteinaceous exudate composed of proliferating organisms and cellular debris, which severely impairs gas exchange.",
    morphology: "The classic histologic finding is a diffuse interstitial pneumonitis with alveoli filled with a pink, frothy, 'cotton candy' exudate on H&E stain. The organisms themselves are not visible on H&E. Special stains are required for visualization: a silver stain (e.g., GMS) will highlight the cyst walls, making them look like 'crushed ping-pong balls' or indented discs, while a Giemsa stain can visualize the intracystic sporozoites.",
    clinicalFeatures: "Patients present with the subacute onset of the classic triad of progressive dyspnea on exertion, non-productive cough, and low-grade fever. Chest pain is not a prominent feature. Without treatment, it progresses to severe respiratory failure. A key finding is profound hypoxemia that is often disproportionately worse than the findings on chest X-ray.",
    diagnosis: "Diagnosis is suspected in an at-risk patient with the classic triad. A chest X-ray typically shows diffuse, bilateral, interstitial or 'ground-glass' infiltrates starting in the perihilar region. An elevated LDH level is a sensitive but non-specific finding. The definitive diagnosis requires microscopic identification of the organism in a respiratory specimen, most commonly induced sputum or bronchoalveolar lavage (BAL) fluid, using special stains (e.g., silver stain).",
    treatment: "The treatment of choice is high-dose trimethoprim-sulfamethoxazole (TMP-SMX) for 21 days. For patients with significant hypoxemia (PaO2 < 70 mmHg or A-a gradient > 35 mmHg), corticosteroids are added to the regimen to reduce the inflammatory response, which has been shown to improve survival. Alternative treatments for those who cannot tolerate TMP-SMX include clindamycin-primaquine or atovaquone.",
    "management": "Prophylaxis with daily TMP-SMX is indicated for all patients at high risk, including HIV patients with a CD4 count < 200, to prevent primary infection or recurrence.",
    "prognosis": "With treatment, the prognosis has improved significantly, but mortality remains around 10-20% for the first episode.",
    "notes": "PCP is an opportunistic pneumonia in patients with impaired cell-mediated immunity (e.g., AIDS with CD4<200), causing a triad of dyspnea, non-productive cough, and fever. Diagnosis requires visualizing the organism (e.g., on silver stain) in BAL fluid. Treatment is TMP-SMX, with steroids added for hypoxemia.",
    "filters": {
      etiology: ["Pneumocystis jirovecii", "Fungus", "Immunocompromised Host", "AIDS"],
      "clinical": ["Dyspnea on Exertion", "Non-productive Cough", "Fever", "Hypoxemia"],
      diagnosis: ["CD4 < 200", "High LDH", "Bilateral Interstitial Infiltrates", "Silver Stain of BAL"],
      treatment: ["Trimethoprim-Sulfamethoxazole (TMP-SMX)", "Corticosteroids (if hypoxic)"]
    }
  },
  {
    id: "Resp36",
    name: "Tuberculosis (TB)",
    etiology: ["Mycobacterium tuberculosis"],
    pathogenesis: "TB is caused by M. tuberculosis, an acid-fast bacillus transmitted by respiratory droplets. \n· Primary TB: Occurs in a previously unexposed person. Inhaled bacilli are phagocytosed by alveolar macrophages but inhibit phagolysosome fusion and replicate intracellularly. A Th1-mediated immune response develops after 2-4 weeks, activating macrophages to form caseating granulomas, which contain the infection. The initial site of infection is a subpleural granuloma (Ghon focus), which together with involved hilar lymph nodes forms the Ghon complex. In >90% of cases, this is contained and heals, leaving a calcified scar. \n· Secondary (Reactivation) TB: Occurs years later in a previously sensitized host, usually when host immunity wanes. The infection reactivates in the apical/posterior segments of the upper lobes, where high oxygen tension favors mycobacterial growth. The pre-existing immunity leads to a rapid and robust, but also more destructive, tissue response, with large areas of caseous necrosis and cavity formation. This allows the organism to be coughed up, making the patient infectious.",
    morphology: "The hallmark of TB is the caseating granuloma, an aggregate of epithelioid macrophages with central, cheese-like necrosis, surrounded by a rim of lymphocytes. Acid-fast stains (e.g., Ziehl-Neelsen) reveal the slender, red bacilli. In primary TB, this forms the Ghon complex. In secondary TB, there is extensive caseation and cavitation at the lung apex. Miliary TB is the widespread hematogenous dissemination of the organism, resulting in innumerable tiny, millet seed-sized granulomas in multiple organs.",
    clinicalFeatures: "Primary TB is usually asymptomatic. Secondary (reactivation) TB presents with insidious onset of constitutional symptoms: low-grade fever, night sweats, weight loss, and malaise. A chronic, productive cough, often with hemoptysis, is characteristic. Miliary TB presents as a severe systemic illness. Extrapulmonary TB can affect any organ, including lymph nodes (scrofula), vertebrae (Pott's disease), and meninges.",
    diagnosis: "Diagnosis is suspected clinically. A tuberculin skin test (PPD) or interferon-gamma release assay (IGRA) indicates exposure/sensitization but not active disease. A chest X-ray in secondary TB classically shows an apical infiltrate with cavitation. The definitive diagnosis of active disease requires identification of M. tuberculosis in a clinical sample (usually sputum) by acid-fast smear and culture (the gold standard, but slow). PCR-based tests are rapid and sensitive.",
    treatment: "Active TB is treated with a multi-drug regimen to prevent resistance. Standard short-course therapy consists of a 2-month intensive phase with four drugs (Rifampin, Isoniazid, Pyrazinamide, Ethambutol - 'RIPE'), followed by a 4-month continuation phase with two drugs (Rifampin, Isoniazid). Latent TB infection is treated with shorter regimens (e.g., isoniazid for 6-9 months) to prevent reactivation.",
    "management": "Directly observed therapy (DOT) is often used to ensure adherence. Public health measures are critical to trace contacts and control spread.",
    "prognosis": "With full adherence to therapy, the prognosis is excellent. Drug-resistant TB (MDR-TB, XDR-TB) is much more difficult to treat and has a worse prognosis.",
    "notes": "The hallmark of TB is the caseating granuloma. Primary TB is contained in a Ghon complex. Secondary (reactivation) TB occurs at the lung apex, causes cavitation, and presents with night sweats, weight loss, and hemoptysis. Treatment is with multi-drug 'RIPE' therapy.",
    "filters": {
      etiology: ["Mycobacterium tuberculosis", "Acid-Fast Bacillus"],
      "clinical": ["Night Sweats", "Weight Loss", "Hemoptysis", "Apical Cavitation (Secondary)"],
      diagnosis: ["Caseating Granuloma", "Acid-Fast Stain", "Sputum Culture", "PPD/IGRA (Exposure)"],
      treatment: ["RIPE Therapy", "Isoniazid", "Rifampin", "Pyrazinamide", "Ethambutol"]
    }
  },
  {
    id: "Resp37",
    name: "Lung Abscess",
    etiology: ["Aspiration of Oropharyngeal Flora (Anaerobes, e.g., Peptostreptococcus, Bacteroides)", "Complication of Bacterial Pneumonia (S. aureus, Klebsiella)", "Bronchial Obstruction (Cancer)"],
    pathogenesis: "A lung abscess is a localized area of suppurative necrosis within the lung parenchyma. The most common cause is aspiration of oral bacteria, particularly in patients with altered consciousness (e.g., alcoholism, seizures, stroke) or poor dentition. The aspirated material obstructs a bronchus, and the introduced anaerobic and aerobic bacteria cause a destructive, necrotizing pneumonia. An abscess can also arise as a complication of a primary bacterial pneumonia (e.g., S. aureus, Klebsiella) or from septic emboli.",
    morphology: "An abscess is a cavity, which may be single or multiple, filled with purulent debris. The cavity is formed by suppurative destruction of the lung parenchyma. A fibrous wall may form around a chronic abscess. The location depends on the cause: abscesses from aspiration typically occur in the posterior segment of the right upper lobe or the superior segments of the lower lobes, as these are dependent areas when supine.",
    clinicalFeatures: "Patients present with symptoms similar to pneumonia, including cough, fever, and copious amounts of foul-smelling, purulent sputum (a key feature suggesting anaerobic infection). Constitutional symptoms like weight loss and malaise are common, especially with a subacute presentation. Digital clubbing can develop with chronic abscesses.",
    diagnosis: "Diagnosis is made by imaging. A chest X-ray or CT scan will show a cavity in the lung parenchyma, typically with an air-fluid level. Sputum for Gram stain and culture is important, but obtaining a pure sample uncontaminated by oral flora can be difficult. Bronchoscopy may be needed to rule out an obstructing lesion and to obtain samples for culture.",
    treatment: "Prolonged antibiotic therapy is the mainstay of treatment. The regimen must provide good coverage for anaerobic bacteria. Clindamycin has been the traditional drug of choice. A combination of a beta-lactam and beta-lactamase inhibitor (e.g., ampicillin-sulbactam) is also effective. Treatment is typically continued for many weeks until the cavity resolves or stabilizes on imaging. Most abscesses (80-90%) respond to medical therapy alone. Percutaneous drainage or surgical resection is reserved for very large abscesses or those that fail to respond to antibiotics.",
    "management": "Postural drainage and chest physiotherapy can help drain the abscess. Dental evaluation and care are important to reduce the bacterial load in the mouth.",
    "prognosis": "With appropriate antibiotic therapy, the prognosis is generally good.",
    "notes": "A lung abscess is a localized area of necrosis, most commonly caused by aspiration of anaerobic oral flora. It presents with foul-smelling sputum and is diagnosed by a cavity with an air-fluid level on imaging. Treatment is with prolonged antibiotics (e.g., clindamycin).",
    "filters": {
      etiology: ["Aspiration", "Anaerobic Bacteria", "S. aureus", "Klebsiella", "Obstruction"],
      "clinical": ["Foul-Smelling Sputum", "Fever", "Cough", "Weight Loss"],
      diagnosis: ["Cavity with Air-Fluid Level", "Chest CT", "Aspiration Risk Factors"],
      treatment: ["Clindamycin", "Prolonged Antibiotics", "Drainage (Refractory)"]
    }
  },
  {
    id: "Resp38",
    name: "Bronchopneumonia vs. Lobar Pneumonia",
    etiology: ["Bronchopneumonia: S. aureus, H. influenzae, Klebsiella", "Lobar Pneumonia: S. pneumoniae (95%)"],
    pathogenesis: "These terms describe two anatomic patterns of bacterial pneumonia. \n· Lobar Pneumonia: The infection begins in the alveoli and spreads rapidly and contiguously through the pores of Kohn, leading to the consolidation of a large, continuous portion of a lobe, or even an entire lobe. The inflammatory exudate fills the alveolar spaces uniformly. \n· Bronchopneumonia: The infection begins in the terminal bronchioles and spreads locally to the surrounding alveoli. This results in patchy, non-contiguous areas of consolidation that are centered on the bronchioles. The inflammation is often bilateral and involves the lower lobes due to the effects of gravity.",
    morphology: "Lobar Pneumonia: Grossly, a whole lobe or a large part of it is consolidated and airless. Microscopically, it follows the four classic stages: congestion, red hepatization, gray hepatization, and resolution. \nBronchopneumonia: Grossly, there are multiple, focal, slightly elevated, and consolidated lesions, often measuring 3-4 cm in diameter. These are scattered throughout the lung, often bilaterally. Microscopically, there is a neutrophilic exudate centered in the bronchi and bronchioles, which then spills into the adjacent alveolar spaces.",
    clinicalFeatures: "While there is significant overlap, lobar pneumonia (classic S. pneumoniae) often has an abrupt onset with high fever, shaking chills, and pleuritic pain. Bronchopneumonia is more common at the extremes of age (infants and elderly) and may have a more insidious onset. The physical exam findings of consolidation (e.g., bronchial breath sounds, dullness to percussion) are more likely to be localized to a single lobe in lobar pneumonia, whereas crackles may be more diffuse and scattered in bronchopneumonia.",
    diagnosis: "The distinction is made primarily by the pattern seen on chest X-ray. Lobar pneumonia appears as a dense, homogeneous opacity confined to one lobe, often with air bronchograms. Bronchopneumonia appears as patchy, ill-defined opacities scattered throughout the lungs, often bilaterally.",
    treatment: "The treatment is not determined by the radiologic pattern but by the suspected or identified causative organism and local resistance patterns. The empiric antibiotic choice is based on the clinical setting (community- vs. hospital-acquired) and patient risk factors.",
    "management": "Supportive care for pneumonia.",
    "prognosis": "Prognosis depends on the causative organism, host factors, and timeliness of treatment, not the anatomic pattern.",
    "notes": "Lobar pneumonia is the consolidation of an entire lobe (classically S. pneumoniae), while bronchopneumonia is a patchy, airway-centered consolidation (classically S. aureus, H. flu). The distinction is anatomic/radiologic and does not dictate treatment.",
    "filters": {
      etiology: ["S. pneumoniae (Lobar)", "S. aureus (Broncho)", "H. influenzae (Broncho)"],
      "clinical": ["Lobar Consolidation", "Patchy Consolidation"],
      diagnosis: ["Chest X-ray Pattern", "Lobar Opacity", "Patchy Opacities"],
      treatment: ["Antibiotics based on organism"]
    }
  },
  {
    id: "Resp39",
    name: "Pulmonary Embolism (PE)",
    etiology: ["Thrombus from Deep Vein Thrombosis (DVT) (>95%)", "Air Embolism", "Fat Embolism (Long Bone Fracture)", "Amniotic Fluid Embolism"],
    pathogenesis: "A PE occurs when a substance, most commonly a thrombus from a deep vein in the leg, travels through the bloodstream and lodges in the pulmonary arteries. The consequences depend on the size of the embolus and the cardiopulmonary status of the patient. A large embolus can obstruct the main pulmonary artery ('saddle embolus') or major branches, causing a sudden increase in pulmonary artery pressure and acute right ventricular failure, leading to hemodynamic collapse and sudden death. Smaller emboli travel more distally, obstructing smaller vessels. This can cause a pulmonary infarction (hemorrhagic necrosis of lung tissue), but only in about 10% of cases, because the lung has a dual blood supply (pulmonary and bronchial arteries). More commonly, the obstructed but non-infarcted lung segment creates a ventilation-perfusion (V/Q) mismatch, leading to hypoxemia.",
    morphology: "A large saddle embolus may be seen straddling the main pulmonary artery bifurcation. In cases of pulmonary infarction, the area is typically wedge-shaped, hemorrhagic, and based at the pleura. Microscopically, it shows ischemic necrosis of the alveolar walls, septa, and bronchioles, with the alveolar spaces filled with blood.",
    clinicalFeatures: "The presentation is highly variable. The most common symptom is the sudden onset of unexplained dyspnea. Pleuritic chest pain and cough (sometimes with hemoptysis) can occur, especially if there is pulmonary infarction. In massive PE, patients present with syncope, hypotension, and shock. Many small PEs are clinically silent. Signs of DVT (unilateral leg swelling, pain, erythema) may be present.",
    diagnosis: "Diagnosis requires a high index of suspicion. Clinical probability scoring (e.g., Wells' score) is used to guide the workup. In a patient with low probability, a negative D-dimer test can effectively rule out PE. The definitive diagnostic imaging test is a CT pulmonary angiography (CTPA), which directly visualizes the thrombus in the pulmonary arteries. A ventilation-perfusion (V/Q) scan is an alternative, looking for a V/Q mismatch.",
    treatment: "The mainstay of treatment is anticoagulation to prevent further clot formation and allow endogenous fibrinolysis to dissolve the existing clot. This is typically started with heparin (unfractionated or low-molecular-weight) and bridged to an oral anticoagulant like warfarin or a direct oral anticoagulant (DOAC). For patients with massive PE causing hemodynamic instability (shock), thrombolytic therapy (e.g., tPA) or catheter-directed embolectomy is indicated to rapidly dissolve the clot.",
    "management": "For patients with a first unprovoked PE, anticoagulation is typically continued for at least 3-6 months, and often indefinitely. Prevention in high-risk hospitalized patients with prophylactic anticoagulation is critical.",
    "prognosis": "Prognosis depends on the size of the PE and the patient's underlying health. Massive PE has a high mortality rate. With timely treatment, the prognosis for smaller PEs is good.",
    "notes": "PE is most often caused by a thrombus from a DVT. It presents with sudden onset dyspnea and causes hypoxemia due to V/Q mismatch. The diagnostic standard is CT pulmonary angiography. Treatment is anticoagulation, with thrombolysis reserved for massive PE with shock.",
    "filters": {
      etiology: ["Deep Vein Thrombosis (DVT)", "Thromboembolism", "Virchow's Triad"],
      "clinical": ["Sudden Onset Dyspnea", "Pleuritic Chest Pain", "Hemoptysis", "Tachypnea"],
      diagnosis: ["CT Pulmonary Angiography (CTPA)", "V/Q Scan", "High D-Dimer", "Wells' Score"],
      treatment: ["Anticoagulation", "Heparin", "DOACs", "Thrombolysis (Massive PE)"]
    }
  },

  {
    id: "Resp40",
    name: "Pulmonary Hypertension (PH)",
    etiology: ["Idiopathic (Primary)", "Left Heart Disease (most common cause)", "Chronic Lung Disease/Hypoxia", "Chronic Thromboembolic Disease (CTEPH)"],
    pathogenesis: "PH is defined as a mean pulmonary arterial pressure ≥ 25 mmHg at rest. It results from an increase in pulmonary vascular resistance. The pathogenesis involves vasoconstriction, proliferation of endothelial and smooth muscle cells, and in situ thrombosis. This leads to progressive remodeling of the small pulmonary arteries and arterioles, with medial hypertrophy, intimal fibrosis, and the formation of complex plexiform lesions (in severe, long-standing PH). This remodeling narrows the vessel lumens, increasing the workload on the right ventricle, which eventually leads to right ventricular hypertrophy and failure (cor pulmonale).",
    morphology: "The large pulmonary arteries show atherosclerosis. The medium-sized muscular arteries show medial hypertrophy and intimal fibrosis. The small arterioles show thickening and narrowing. The pathognomonic lesion of severe, advanced PH is the plexiform lesion, which is a tuft of capillary channels within a dilated, thin-walled small artery, thought to represent a disorganized attempt at revascularization.",
    clinicalFeatures: "The initial symptoms are non-specific and include progressive dyspnea on exertion, fatigue, and weakness. As the disease progresses and right heart failure develops, patients may experience exertional chest pain, syncope, and signs of right heart failure such as elevated jugular venous pressure (JVP), a loud P2 component of the second heart sound, peripheral edema, and ascites.",
    diagnosis: "The diagnosis is suspected clinically. An echocardiogram is the key screening tool, used to estimate the pulmonary artery pressure and assess right ventricular size and function. The definitive diagnosis requires a right heart catheterization, which directly measures the pulmonary artery pressure and helps to classify the type of PH.",
    treatment: "Treatment is directed at the underlying cause. For PH due to left heart disease or lung disease, the focus is on optimizing the management of those conditions. For idiopathic pulmonary arterial hypertension (PAH, Group 1), treatment involves advanced therapies that target specific pathways: the prostacyclin pathway (e.g., epoprostenol, iloprost), the endothelin pathway (e.g., bosentan, ambrisentan), and the nitric oxide/cGMP pathway (e.g., sildenafil, riociguat). For chronic thromboembolic PH (CTEPH), pulmonary thromboendarterectomy surgery can be curative.",
    "management": "General measures include supplemental oxygen for hypoxemia and diuretics for fluid overload. Anticoagulation is often recommended.",
    "prognosis": "The prognosis for idiopathic PAH was historically very poor, but has improved with the advent of advanced therapies. The prognosis for PH secondary to other conditions is largely determined by the underlying disease.",
    "notes": "Pulmonary hypertension is defined by a mean pulmonary artery pressure ≥ 25 mmHg. It leads to right ventricular failure (cor pulmonale). The plexiform lesion is the pathognomonic histologic finding in severe disease. The most common cause is left heart disease.",
    "filters": {
      etiology: ["Left Heart Disease", "Chronic Lung Disease", "Idiopathic (PAH)", "CTEPH"],
      "clinical": ["Progressive Dyspnea", "Exertional Syncope", "Loud P2", "Right Heart Failure"],
      diagnosis: ["Echocardiogram (Screening)", "Right Heart Catheterization (Gold Standard)", "Plexiform Lesion"],
      treatment: ["Treat Underlying Cause", "Prostacyclins", "Endothelin Receptor Antagonists", "PDE-5 Inhibitors"]
    }
  },
  {
    id: "Resp41",
    name: "Pulmonary Edema",
    etiology: ["Cardiogenic: Left Ventricular Failure (most common)", "Non-Cardiogenic: ARDS, High Altitude, Neurogenic"],
    pathogenesis: "Pulmonary edema is the accumulation of excess fluid in the interstitium and alveolar spaces of the lung. \n· Cardiogenic (Hemodynamic) Edema: Caused by increased hydrostatic pressure in the pulmonary capillaries, most commonly due to left-sided heart failure. The high pressure forces low-protein fluid out of the capillaries and into the interstitium and alveoli. \n· Non-Cardiogenic Edema: Caused by increased permeability of the alveolar-capillary membrane due to microvascular injury (e.g., in ARDS, sepsis). This allows protein-rich fluid to leak into the interstitium and alveoli, even at normal hydrostatic pressures.",
    morphology: "Grossly, the lungs are heavy, wet, and boggy. Fluid and froth exude from the cut surface. Microscopically, in cardiogenic edema, the alveolar capillaries are engorged, and the alveoli are filled with a pale pink, granular, proteinaceous precipitate. In chronic cases of congestion (like in mitral stenosis or chronic heart failure), the repeated small hemorrhages lead to the accumulation of hemosiderin-laden macrophages, known as 'heart failure cells'. In non-cardiogenic edema (ARDS), the key finding is diffuse alveolar damage with hyaline membranes.",
    clinicalFeatures: "Patients present with severe dyspnea, particularly when lying flat (orthopnea) or at night (paroxysmal nocturnal dyspnea). They may have a cough productive of pink, frothy sputum. On examination, there are crackles (rales) at the lung bases, and a third heart sound (S3 gallop) may be heard in cardiogenic edema. Hypoxemia is prominent.",
    diagnosis: "Diagnosis is usually clinical, supported by a chest X-ray. In cardiogenic edema, the CXR shows characteristic findings including cardiomegaly, Kerley B lines (short horizontal lines in the periphery from interstitial edema), pleural effusions, and central, 'bat-wing' or 'butterfly' alveolar opacities. A high B-type natriuretic peptide (BNP) level strongly supports a cardiogenic cause. In non-cardiogenic edema (ARDS), the heart size is normal and the infiltrates are more diffuse and peripheral.",
    treatment: "For cardiogenic pulmonary edema, treatment is aimed at reducing preload and afterload. This includes supplemental oxygen, diuretics (e.g., furosemide) to remove fluid, and vasodilators (e.g., nitroglycerin). For non-cardiogenic edema, treatment is focused on managing the underlying cause (e.g., sepsis) and providing supportive respiratory care for ARDS.",
    "management": "Management involves monitoring oxygenation and fluid balance. In cardiogenic edema, optimizing heart failure management is key.",
    "prognosis": "Prognosis depends entirely on the underlying cause and its severity.",
    "notes": "Cardiogenic pulmonary edema is caused by high hydrostatic pressure (e.g., LV failure) and is associated with high BNP and Kerley B lines. Non-cardiogenic edema is caused by increased capillary permeability (e.g., ARDS) and has a normal heart size and BNP.",
    "filters": {
      etiology: ["Left Ventricular Failure", "ARDS", "Increased Hydrostatic Pressure", "Increased Permeability"],
      "clinical": ["Dyspnea", "Orthopnea", "Pink Frothy Sputum", "Crackles"],
      diagnosis: ["Kerley B Lines", "High BNP", "Bat-wing Opacities", "Heart Failure Cells"],
      treatment: ["Diuretics (Furosemide)", "Nitroglycerin", "Oxygen", "Treat Underlying Cause"]
    }
  },
  {
    id: "Resp42",
    name: "Diffuse Alveolar Hemorrhage (DAH) Syndromes",
    etiology: ["Goodpasture Syndrome", "ANCA-Associated Vasculitis (e.g., GPA, MPA)", "Systemic Lupus Erythematosus (SLE)"],
    pathogenesis: "DAH is a clinical syndrome, not a specific disease, characterized by bleeding into the alveolar spaces from widespread damage to the pulmonary microvasculature (capillaries, arterioles, venules). It is most often caused by capillaritis, an inflammatory process that disrupts the alveolar-capillary basement membrane. This is typically immune-mediated, as seen in Goodpasture syndrome (antibodies to basement membrane) and ANCA-associated vasculitis (autoantibodies against neutrophil enzymes). The result is diffuse flooding of the alveoli with blood.",
    morphology: "The gross appearance is of heavy, blood-filled lungs. The key histologic finding is the presence of fresh red blood cells in numerous alveolar spaces. In later stages, hemosiderin-laden macrophages become abundant. Evidence of the underlying cause may be present, such as capillaritis (neutrophils in alveolar septa) or bland hemorrhage without inflammation. In Goodpasture syndrome, immunofluorescence reveals linear deposits of IgG along the alveolar basement membranes.",
    clinicalFeatures: "The classic presentation is the acute onset of the triad of hemoptysis, anemia, and diffuse pulmonary infiltrates on chest X-ray. Dyspnea and cough are prominent. The amount of hemoptysis can range from blood-streaked sputum to massive, life-threatening hemorrhage. If part of a systemic disease, other features may be present, such as renal failure (glomerulonephritis) in Goodpasture syndrome or granulomatosis with polyangiitis (GPA).",
    diagnosis: "Diagnosis is suspected based on the clinical triad. Bronchoscopy with bronchoalveolar lavage (BAL) is a key diagnostic step; sequential lavage samples that become progressively more bloody are characteristic. The BAL fluid will also show numerous hemosiderin-laden macrophages. Serologic testing is critical to identify the underlying cause (e.g., anti-GBM antibodies for Goodpasture, ANCA for vasculitis, ANA for lupus).",
    treatment: "Treatment is a medical emergency aimed at controlling the hemorrhage and treating the underlying autoimmune disease. High-dose intravenous corticosteroids are the first step. For severe, life-threatening hemorrhage or rapidly progressive glomerulonephritis, aggressive immunosuppression with cyclophosphamide and plasmapheresis (to remove the pathogenic autoantibodies) is initiated.",
    "management": "Management involves intensive supportive care for respiratory failure, often requiring mechanical ventilation. Long-term immunosuppression is typically needed to prevent relapse.",
    "prognosis": "The prognosis depends on the severity of the hemorrhage and the underlying cause, but DAH carries a high mortality rate.",
    "notes": "Diffuse alveolar hemorrhage is a medical emergency presenting with hemoptysis, anemia, and diffuse infiltrates. It is often caused by an underlying autoimmune capillaritis (e.g., Goodpasture, ANCA vasculitis). Diagnosis is confirmed by increasingly bloody BAL.",
    "filters": {
      etiology: ["Goodpasture Syndrome", "ANCA Vasculitis", "SLE", "Capillaritis"],
      "clinical": ["Hemoptysis", "Anemia", "Diffuse Pulmonary Infiltrates", "Dyspnea"],
      diagnosis: ["Bloody BAL", "Hemosiderin-Laden Macrophages", "Anti-GBM Antibodies", "ANCA"],
      treatment: ["High-Dose Corticosteroids", "Cyclophosphamide", "Plasmapheresis"]
    }
  },
  {
    id: "Resp43",
    name: "Acute Respiratory Distress Syndrome (ARDS)",
    etiology: ["Sepsis (most common)", "Severe Pneumonia (e.g., COVID-19)", "Aspiration of Gastric Contents", "Severe Trauma", "Pancreatitis"],
    pathogenesis: "ARDS is a clinical syndrome of acute, severe respiratory failure characterized by diffuse alveolar-capillary damage, regardless of the cause. An initial insult (e.g., sepsis) triggers a massive inflammatory cascade in the lungs. Activated neutrophils and macrophages release a flood of cytokines, proteases, and reactive oxygen species. This causes widespread injury to both the alveolar epithelium (pneumocytes) and the capillary endothelium. The damaged alveolar-capillary membrane becomes highly permeable, allowing protein-rich inflammatory fluid to leak into the interstitium and alveolar spaces, leading to severe, non-cardiogenic pulmonary edema. The loss of type II pneumocytes leads to a surfactant deficiency, causing alveolar collapse (atelectasis).",
    morphology: "The histologic hallmark of ARDS is diffuse alveolar damage (DAD). In the acute, exudative phase, the lungs are heavy, firm, and airless. Microscopically, there is congestion, interstitial and alveolar edema, inflammation, and the pathognomonic finding of hyaline membranes—waxy, pink membranes composed of fibrin-rich edema fluid and necrotic epithelial cell debris lining the alveolar ducts and spaces. In the later, organizing phase, type II pneumocytes proliferate, and fibroblasts organize the exudate, potentially leading to interstitial fibrosis.",
    clinicalFeatures: "ARDS is characterized by the acute onset (within hours to days of the inciting event) of profound dyspnea and tachypnea. Patients rapidly develop severe hypoxemia that is refractory to high concentrations of supplemental oxygen, due to extensive intrapulmonary shunting. Physical exam reveals bilateral crackles. The patient is critically ill and often in shock from the underlying cause.",
    diagnosis: "The diagnosis is clinical, based on the Berlin Definition: 1) Acute onset (within 1 week of a known insult). 2) Bilateral opacities on chest imaging not fully explained by other causes. 3) Respiratory failure not fully explained by cardiac failure or fluid overload. 4) A moderate to severe impairment of oxygenation, quantified by the PaO2/FiO2 ratio (e.g., < 300 mmHg).",
    treatment: "There is no specific pharmacologic cure for ARDS. Treatment is focused on supportive care in an ICU setting. The cornerstone is mechanical ventilation using a lung-protective strategy: low tidal volumes (to prevent ventilator-induced lung injury), and adequate positive end-expiratory pressure (PEEP) to keep alveoli open and improve oxygenation. Prone positioning has also been shown to improve survival. The other critical component is treating the underlying cause (e.g., antibiotics for sepsis).",
    "management": "Management involves careful fluid management, nutritional support, and prevention of ICU-related complications.",
    "prognosis": "The mortality rate for ARDS is high, ranging from 30% to 50%, depending on the severity and the underlying cause. Survivors may have long-term cognitive and physical disability and persistent pulmonary dysfunction.",
    "notes": "ARDS is acute respiratory failure from diffuse alveolar damage (DAD), most commonly caused by sepsis. It is defined by acute bilateral infiltrates, severe refractory hypoxemia (low PaO2/FiO2), and the absence of cardiogenic edema. The histologic hallmark is hyaline membranes.",
    "filters": {
      etiology: ["Sepsis", "Pneumonia", "Trauma", "Aspiration", "Diffuse Alveolar Damage"],
      "clinical": ["Acute Severe Dyspnea", "Refractory Hypoxemia", "Bilateral Crackles"],
      diagnosis: ["Berlin Definition", "Low PaO2/FiO2 Ratio", "Bilateral Opacities", "Hyaline Membranes"],
      treatment: ["Lung-Protective Ventilation", "Low Tidal Volume", "PEEP", "Prone Positioning", "Treat Underlying Cause"]
    }
  },
  {
    id: "Resp44",
    name: "Pleural Effusion",
    etiology: ["Transudate: Congestive Heart Failure, Cirrhosis, Nephrotic Syndrome", "Exudate: Pneumonia, Cancer, Pulmonary Embolism"],
    pathogenesis: "A pleural effusion is an abnormal accumulation of fluid in the pleural space. The fluid can be a transudate or an exudate. \n· Transudate: This is an ultrafiltrate of plasma that results from systemic factors that alter the balance of hydrostatic and oncotic pressures. It is caused either by increased hydrostatic pressure (e.g., in congestive heart failure) or decreased oncotic pressure (e.g., hypoalbuminemia in cirrhosis or nephrotic syndrome). The pleural membrane itself is normal. \n· Exudate: This fluid results from local factors that increase pleural vascular permeability, most commonly inflammation or malignancy. The leaky capillaries allow protein-rich fluid and cells to move into the pleural space.",
    morphology: "A transudate is a clear, straw-colored fluid with low protein and low LDH. An exudate is often cloudy or turbid, with high protein and high LDH. Specific types of exudates include empyema (frank pus), hemothorax (blood), and chylothorax (milky fluid containing chylomicrons).",
    clinicalFeatures: "Small effusions may be asymptomatic. Larger effusions cause dyspnea, as the fluid compresses the lung and restricts its expansion. Pleuritic chest pain may be present if there is underlying pleural inflammation. On physical examination, there is dullness to percussion, decreased tactile fremitus, and decreased or absent breath sounds over the area of the effusion.",
    diagnosis: "Diagnosis is confirmed by chest X-ray, which shows blunting of the costophrenic angle and an upward-curving meniscus of fluid. A lateral decubitus film can detect smaller effusions. The most important diagnostic step is thoracentesis (sampling the pleural fluid) to determine if the fluid is a transudate or an exudate. This is done using Light's criteria: the fluid is an exudate if it meets any one of three criteria (Pleural fluid protein/serum protein > 0.5; Pleural fluid LDH/serum LDH > 0.6; or Pleural fluid LDH > 2/3 the upper limit of normal serum LDH). The fluid is then sent for further analysis (cell count, Gram stain, culture, cytology) to determine the specific cause.",
    treatment: "Treatment is directed at the underlying cause. Small effusions may resolve as the primary condition is treated. Large, symptomatic effusions are treated with therapeutic thoracentesis to drain the fluid and relieve dyspnea. For recurrent malignant effusions, options include placement of an indwelling pleural catheter or pleurodesis (instilling an irritant like talc into the pleural space to cause the visceral and parietal pleura to adhere, obliterating the space).",
    "management": "Managing the underlying condition (e.g., heart failure, pneumonia) is key.",
    "prognosis": "The prognosis is entirely dependent on the underlying etiology.",
    "notes": "Pleural effusions are classified as transudates (systemic causes, low protein) or exudates (local causes, high protein) using Light's criteria. The most common cause of a transudate is heart failure; the most common causes of an exudate are pneumonia and cancer.",
    "filters": {
      etiology: ["Heart Failure (Transudate)", "Pneumonia (Exudate)", "Cancer (Exudate)", "Cirrhosis (Transudate)"],
      "clinical": ["Dyspnea", "Pleuritic Pain", "Dullness to Percussion", "Decreased Breath Sounds"],
      diagnosis: ["Thoracentesis", "Light's Criteria", "Blunting of Costophrenic Angle"],
      treatment: ["Treat Underlying Cause", "Therapeutic Thoracentesis", "Pleurodesis"]
    }
  },
  {
    id: "Resp45",
    name: "Empyema",
    etiology: ["Complication of Bacterial Pneumonia (Parapneumonic Effusion)", "Thoracic Surgery", "Trauma"],
    pathogenesis: "An empyema is a collection of frank pus in the pleural space. It is a severe form of an exudative pleural effusion. The most common cause is a parapneumonic effusion, where a bacterial pneumonia extends to involve the pleura. The process typically evolves in stages: 1) An uncomplicated parapneumonic effusion, which is a sterile, free-flowing exudate. 2) A complicated parapneumonic effusion, where bacteria invade the pleural space, leading to a more intense inflammatory response with high neutrophil counts and a low pH/glucose. 3) An empyema, where there is frank pus and often the formation of fibrinous adhesions and loculations, which trap the fluid.",
    morphology: "Grossly, the pleural space is filled with thick, purulent, and often foul-smelling fluid. The pleural surfaces are coated with a thick, fibrinous rind. Microscopically, the fluid consists of a dense accumulation of neutrophils and cellular debris.",
    clinicalFeatures: "Patients are typically very ill and present with symptoms of a severe, ongoing bacterial pneumonia, such as persistent high fever, cough, and pleuritic chest pain, despite antibiotic therapy. They appear toxic and may be septic.",
    diagnosis: "The diagnosis is suspected in a patient with pneumonia who is not responding to antibiotics. A chest X-ray or CT scan shows a pleural effusion, which may have signs of loculation. The definitive diagnosis is made by thoracentesis. The aspiration of frank pus is diagnostic of an empyema. If the fluid is not frank pus, a Gram stain showing bacteria or a positive culture from the pleural fluid also confirms the diagnosis. A pleural fluid pH < 7.20 is highly suggestive of a complicated effusion or empyema that will require drainage.",
    treatment: "The cornerstone of treatment for empyema is two-fold: appropriate antibiotic therapy and complete drainage of the purulent material. Antibiotics must cover the likely pathogens, including anaerobes. Drainage is essential because antibiotics penetrate poorly into the thick, acidic pus. This is typically accomplished by placing a chest tube (thoracostomy tube). For complex, loculated empyemas, video-assisted thoracoscopic surgery (VATS) may be required to break up the adhesions (decortication) and ensure complete drainage.",
    "management": "Management requires close monitoring of clinical response and chest tube output to ensure adequate drainage.",
    "prognosis": "With prompt and complete drainage and appropriate antibiotics, the prognosis is good. Delayed treatment can lead to sepsis, fibrothorax (trapped lung), and increased mortality.",
    "notes": "An empyema is pus in the pleural space, most often a complication of bacterial pneumonia. The two essential principles of treatment are antibiotics and complete drainage of the pus, usually with a chest tube.",
    "filters": {
      etiology: ["Bacterial Pneumonia", "Parapneumonic Effusion", "Infection"],
      "clinical": ["Persistent Fever", "Pleuritic Pain", "Sepsis", "Non-resolving Pneumonia"],
      diagnosis: ["Pus on Thoracentesis", "Positive Gram Stain/Culture", "Low Pleural Fluid pH", "Loculations"],
      treatment: ["Chest Tube Drainage", "Antibiotics", "VATS Decortication"]
    }
  },
  {
    id: "Resp46",
    name: "Pneumothorax",
    etiology: ["Primary Spontaneous: Rupture of Apical Bleb", "Secondary: Underlying Lung Disease (COPD, Asthma)", "Traumatic", "Iatrogenic"],
    pathogenesis: "A pneumothorax is the presence of air in the pleural space, which breaks the surface tension between the visceral and parietal pleura, allowing the lung to collapse due to its natural elastic recoil. \n· Primary Spontaneous Pneumothorax (PSP): Occurs without underlying lung disease, classically in tall, thin young men. It is caused by the rupture of a small, subpleural apical bleb or bulla. \n· Secondary Spontaneous Pneumothorax (SSP): Occurs as a complication of pre-existing lung disease, most commonly COPD, where rupture of an emphysematous bulla allows air to enter the pleural space. \n· Tension Pneumothorax: A medical emergency where a 'one-way valve' defect allows air to enter the pleural space during inspiration but not exit during expiration. This leads to a progressive build-up of air under positive pressure, which not only collapses the lung but also shifts the mediastinum to the opposite side, compressing the contralateral lung and kinking the great veins, leading to decreased venous return and cardiovascular collapse.",
    morphology: "The pleural space contains air. The lung is partially or completely collapsed. The underlying cause, such as a ruptured bleb in PSP or emphysematous changes in SSP, may be visible.",
    clinicalFeatures: "Patients present with the acute onset of unilateral pleuritic chest pain and dyspnea. Physical examination reveals hyperresonance to percussion, decreased tactile fremitus, and diminished or absent breath sounds on the affected side. In a tension pneumothorax, the patient is in severe respiratory distress and hypotensive, with tracheal deviation away from the affected side and distended neck veins.",
    diagnosis: "The diagnosis is usually confirmed by an upright chest X-ray, which shows the visceral pleural line separated from the chest wall, with no lung markings visible peripheral to the line. In a tension pneumothorax, there will also be contralateral mediastinal shift and flattening of the hemidiaphragm. Tension pneumothorax is a clinical diagnosis, and treatment should not be delayed for radiologic confirmation.",
    treatment: "Treatment depends on the size and type. A small PSP may be observed and resolve on its own. A larger or symptomatic pneumothorax requires drainage of the air, either by simple aspiration or by insertion of a chest tube. For a tension pneumothorax, immediate needle decompression in the second intercostal space at the midclavicular line is a life-saving emergency procedure, followed by formal chest tube placement. For recurrent pneumothoraces, pleurodesis or surgical removal of blebs may be performed.",
    "management": "Patients should be advised to avoid air travel and scuba diving until the pneumothorax is fully resolved and treated.",
    "prognosis": "Prognosis for a simple pneumothorax is excellent. Recurrence is common after a first PSP (~30%). A tension pneumothorax is fatal if not treated immediately.",
    "notes": "A tension pneumothorax is a medical emergency diagnosed clinically (hypotension, tracheal deviation, absent breath sounds) and treated with immediate needle decompression before waiting for an X-ray.",
    "filters": {
      etiology: ["Ruptured Bleb (Primary)", "COPD (Secondary)", "Trauma", "Tension"],
      "clinical": ["Sudden Pleuritic Chest Pain", "Dyspnea", "Hyperresonance", "Absent Breath Sounds", "Tracheal Deviation (Tension)"],
      diagnosis: ["Visceral Pleural Line on CXR", "Mediastinal Shift (Tension)", "Clinical Diagnosis (Tension)"],
      treatment: ["Observation (Small)", "Chest Tube", "Needle Decompression (Tension)", "Pleurodesis"]
    }
  },
  {
    id: "Resp47",
    name: "Pleuritis (Pleurisy)",
    etiology: ["Viral Infection (e.g., Coxsackie B)", "Pneumonia", "Pulmonary Embolism", "Autoimmune Disease (e.g., SLE, RA)"],
    pathogenesis: "Pleuritis is inflammation of the pleura. The inflammation causes the two layers of the pleura to rub against each other during respiration, which stimulates pain receptors on the parietal pleura (the visceral pleura has no pain innervation). The inflammation can be caused by direct infection of the pleura, extension of inflammation from an underlying pneumonia, ischemia from a pulmonary embolism, or an autoimmune process.",
    morphology: "The pleural surfaces appear dull and reddened. A fibrinous exudate may cover the surfaces. Microscopically, there is an acute or chronic inflammatory infiltrate. The underlying cause (e.g., pneumonia, tumor) may be evident.",
    clinicalFeatures: "The hallmark symptom of pleuritis is pleuritic chest pain: a sharp, stabbing, or knife-like pain that is localized and exacerbated by deep breathing, coughing, or sneezing. Patients often take shallow, rapid breaths to minimize the pain. A pleural friction rub—a creaking or grating sound heard on auscultation during both inspiration and expiration—is the pathognomonic physical finding, though it is often transient.",
    diagnosis: "Pleuritis is a clinical diagnosis based on the characteristic pleuritic chest pain and the presence of a pleural friction rub. The main diagnostic challenge is to identify the underlying cause. This involves a thorough history and physical exam, chest X-ray, and further testing as indicated (e.g., CTPA to rule out PE, serologies for autoimmune disease).",
    treatment: "Treatment is directed at the underlying cause (e.g., antibiotics for pneumonia, anticoagulation for PE). Symptomatic relief for the pleuritic pain is achieved with non-steroidal anti-inflammatory drugs (NSAIDs), such as ibuprofen or indomethacin.",
    "management": "Once the underlying cause is treated, the pleuritis typically resolves.",
    "prognosis": "The prognosis is entirely dependent on the underlying cause.",
    "notes": "Pleuritis is inflammation of the pleura causing sharp, localized chest pain worse with inspiration. A pleural friction rub is the pathognomonic sign. Treatment involves NSAIDs for pain and treating the underlying cause.",
    "filters": {
      etiology: ["Viral Infection", "Pneumonia", "Pulmonary Embolism", "Autoimmune"],
      "clinical": ["Pleuritic Chest Pain", "Sharp Pain on Inspiration", "Pleural Friction Rub"],
      diagnosis: ["Clinical Diagnosis", "Pleural Friction Rub", "Investigate Underlying Cause"],
      treatment: ["Treat Underlying Cause", "NSAIDs (Ibuprofen)"]
    }
  },
  {
    id: "Resp48",
    name: "Mesothelioma",
    etiology: ["Asbestos Exposure (almost exclusively)"],
    pathogenesis: "Malignant mesothelioma is a rare, highly aggressive cancer arising from the mesothelial cells that line the pleural cavity (and less commonly, the peritoneum). The only known significant risk factor is exposure to asbestos. There is a very long latency period between exposure and tumor development, typically 30-50 years. The exact mechanism by which asbestos fibers induce malignant transformation is complex but involves chronic inflammation, generation of reactive oxygen species, and direct physical interference with mitosis, leading to chromosomal damage and mutations, particularly in tumor suppressor genes like BAP1.",
    morphology: "Grossly, the tumor typically encases the lung in a thick, firm, white, gelatinous sheet of tumor tissue, obliterating the pleural space. It is a diffuse, spreading cancer rather than a discrete mass. Microscopically, there are three main histologic types: 1) Epithelioid (most common, best prognosis), which resembles adenocarcinoma with cuboidal cells forming tubular or papillary structures. 2) Sarcomatoid (worst prognosis), which consists of spindle-shaped, mesenchymal-like cells. 3) Biphasic (mixed), which has features of both. Immunohistochemical stains (e.g., calretinin, WT-1) are crucial to distinguish epithelioid mesothelioma from metastatic adenocarcinoma.",
    clinicalFeatures: "Patients present with insidious onset of unilateral, non-pleuritic chest pain and dyspnea. A large, unilateral pleural effusion is a very common finding. Weight loss and constitutional symptoms are also common. Unlike asbestosis, smoking does not increase the risk of mesothelioma (though it dramatically increases the risk of asbestos-related lung cancer).",
    diagnosis: "The diagnosis is suspected in a patient with a history of asbestos exposure and a large, unilateral pleural effusion. Chest CT shows nodular pleural thickening and encasement of the lung. Diagnosis requires a tissue biopsy, usually obtained via video-assisted thoracoscopic surgery (VATS), to provide enough tissue for histologic and immunohistochemical analysis to differentiate it from other cancers, especially adenocarcinoma.",
    treatment: "Mesothelioma is very difficult to treat. A multimodality approach is often used for early-stage disease in fit patients, involving a combination of extrapleural pneumonectomy (a radical surgery to remove the lung, pleura, and diaphragm), chemotherapy, and radiation. For most patients with advanced disease, treatment is palliative chemotherapy, typically with a cisplatin and pemetrexed regimen. Immunotherapy has also emerged as a treatment option.",
    "management": "Management is focused on palliative care to control symptoms like pain and dyspnea.",
    "prognosis": "The prognosis is dismal, with a median survival of only about 12-18 months from diagnosis.",
    "notes": "Malignant mesothelioma is a cancer of the pleura almost exclusively caused by asbestos exposure, with a long latency period. It presents with a large unilateral effusion and encases the lung. Prognosis is very poor.",
    "filters": {
      etiology: ["Asbestos Exposure"],
      "clinical": ["Unilateral Pleural Effusion", "Chest Pain", "Dyspnea", "Lung Encasement"],
      diagnosis: ["Asbestos History", "Pleural Thickening on CT", "VATS Biopsy", "Calretinin Positive"],
      treatment: ["Palliative Chemotherapy", "Extrapleural Pneumonectomy", "Immunotherapy"]
    }
  },

  {
    id: "Resp49",
    name: "Lung Hamartoma",
    etiology: ["Idiopathic", "Clonal Neoplasm"],
    pathogenesis: "A pulmonary hamartoma is the most common benign tumor of the lung. It is not a true developmental malformation but rather a benign clonal neoplasm composed of a disorganized mixture of mature tissues that are normally found in the lung, including cartilage, fat, smooth muscle, and respiratory epithelium. Specific chromosomal rearrangements involving genes HMGA2 and HMGA1 are common, supporting its neoplastic nature.",
    morphology: "Grossly, it is a well-circumscribed, firm, round or lobulated mass, typically in the lung periphery. The cut surface is grayish-white and contains glistening, cartilaginous nodules. Microscopically, it is composed of lobules of mature hyaline cartilage mixed with adipose tissue, fibrous tissue, and smooth muscle. These are separated by cleft-like spaces lined by entrapped respiratory epithelium.",
    clinicalFeatures: "Hamartomas are almost always asymptomatic. They are typically discovered as an incidental finding on a chest X-ray or CT scan performed for other reasons. They appear as a solitary pulmonary nodule, often with a smooth border.",
    diagnosis: "The diagnosis is strongly suggested by the characteristic radiologic appearance on CT scan: a well-defined nodule containing both fat and calcification in a 'popcorn' pattern. This combination is virtually pathognomonic. If the imaging is not classic, a biopsy may be needed to confirm its benign nature and rule out malignancy.",
    treatment: "No treatment is necessary if the diagnosis can be confidently made by imaging. If there is any diagnostic uncertainty or if the nodule is growing, surgical resection (e.g., wedge resection) is performed for definitive diagnosis and treatment.",
    "management": "If not resected, they may be followed with serial imaging to ensure stability.",
    "prognosis": "The prognosis is excellent. They have no malignant potential.",
    "notes": "A lung hamartoma is the most common benign lung tumor, appearing as a solitary pulmonary nodule. The pathognomonic CT finding is a nodule containing both fat and 'popcorn' calcification.",
    "filters": {
      etiology: ["Benign Neoplasm", "Clonal"],
      "clinical": ["Asymptomatic", "Incidental Solitary Pulmonary Nodule"],
      diagnosis: ["Popcorn Calcification", "Fat in Nodule", "CT Scan"],
      treatment: ["Observation", "Surgical Resection (if uncertain)"]
    }
  },
  {
    id: "Resp50",
    name: "Lung Adenocarcinoma",
    etiology: ["Tobacco Smoke (weaker association than SCC/SCLC)", "Never-Smokers (most common type in this group)", "Genetic Mutations (EGFR, ALK, KRAS)"],
    pathogenesis: "Adenocarcinoma is the most common type of primary lung cancer overall, and the most common type in women and never-smokers. It arises from the glandular cells of the lung (e.g., type II pneumocytes, Club cells). The pathogenesis is driven by the accumulation of genetic mutations, many of which are 'driver mutations' that can be targeted with therapy. Common driver mutations include those in the epidermal growth factor receptor (EGFR) gene, anaplastic lymphoma kinase (ALK) gene rearrangements, and KRAS gene mutations. These mutations lead to uncontrolled cell growth and proliferation.",
    morphology: "Adenocarcinomas are typically located in the periphery of the lung. Grossly, they are often gray-white masses that may cause puckering of the overlying pleura. They have a tendency to produce mucin. Histologically, they show glandular differentiation (acini, tubules) or mucin production. A precursor lesion is atypical adenomatous hyperplasia (AAH), which can progress to adenocarcinoma in situ (AIS), where neoplastic cells grow along pre-existing alveolar structures without invasion (lepidic growth). This can then become minimally invasive adenocarcinoma (MIA) and then invasive adenocarcinoma with various patterns (acinar, papillary, solid).",
    clinicalFeatures: "Patients may be asymptomatic early on. Symptoms are often related to local growth or metastasis and include cough, dyspnea, and chest pain. Because they are peripheral, they are less likely to cause hemoptysis than central tumors. They are the most common type of lung cancer to present with distant metastases (e.g., to the brain, bone, adrenal glands).",
    diagnosis: "Diagnosis is made by biopsy of the lung mass (e.g., via CT-guided needle biopsy) or a metastatic site. Histology confirms adenocarcinoma. Crucially, all non-squamous lung cancers must undergo molecular testing to look for targetable driver mutations (EGFR, ALK, ROS1, BRAF) and to check for PD-L1 expression, as these results guide first-line therapy.",
    treatment: "Treatment is stage-dependent. Early-stage disease is treated with surgical resection with curative intent. For advanced or metastatic disease, treatment is guided by molecular testing. Patients with EGFR or ALK mutations receive targeted therapy with tyrosine kinase inhibitors (e.g., osimertinib for EGFR, alectinib for ALK), which are highly effective. For patients without targetable mutations, treatment consists of chemotherapy, often combined with immunotherapy (immune checkpoint inhibitors like pembrolizumab).",
    "management": "Management is multidisciplinary, involving surgeons, oncologists, and radiation oncologists.",
    "prognosis": "Prognosis is stage-dependent. The discovery of targeted therapies has dramatically improved survival for patients with advanced disease who have specific driver mutations.",
    "notes": "Adenocarcinoma is the most common lung cancer, especially in never-smokers, and is typically peripheral. It is defined by glandular formation and is driven by mutations like EGFR and ALK, which are treated with targeted therapies.",
    "filters": {
      etiology: ["Never-Smokers", "EGFR Mutation", "ALK Rearrangement", "KRAS Mutation"],
      "clinical": ["Peripheral Mass", "Asymptomatic Nodule", "Metastatic Disease"],
      diagnosis: ["Glandular Formation", "Mucin Production", "Lepidic Growth", "Molecular Testing"],
      treatment: ["Targeted Therapy (Osimertinib, Alectinib)", "Immunotherapy (Pembrolizumab)", "Surgical Resection"]
    }
  },
  {
    id: "Resp51",
    name: "Squamous Cell Carcinoma (Lung)",
    etiology: ["Tobacco Smoke (strongest association)"],
    pathogenesis: "Squamous cell carcinoma (SCC) has the strongest association with smoking of all lung cancer types. Chronic exposure of the bronchial epithelium to carcinogens in tobacco smoke leads to a predictable sequence of molecular and histologic changes. This begins with squamous metaplasia (a reversible change of the normal ciliated columnar epithelium to a more rugged squamous epithelium), which progresses to squamous dysplasia, then to carcinoma in situ, and finally to invasive carcinoma.",
    morphology: "SCC typically arises centrally in the major bronchi. Grossly, it presents as a firm, gray-white mass that grows into the bronchial lumen, often causing obstruction. The tumor may undergo central necrosis and cavitation. Microscopically, the tumor is composed of nests of polygonal cells with eosinophilic cytoplasm and distinct cell borders. The key features of squamous differentiation are the presence of intercellular bridges (desmosomes) and keratinization, often in the form of 'keratin pearls'.",
    clinicalFeatures: "Because of their central location and endobronchial growth, SCCs often present with symptoms of bronchial obstruction earlier than peripheral tumors. These include cough, hemoptysis, and post-obstructive pneumonia. SCC is the most common lung cancer to cause a paraneoplastic syndrome due to the ectopic production of parathyroid hormone-related protein (PTHrP), leading to hypercalcemia.",
    diagnosis: "Diagnosis can often be made by bronchoscopy with biopsy or by obtaining a sputum cytology sample, due to the central location. Histology confirms squamous differentiation (keratinization or intercellular bridges).",
    treatment: "Treatment is stage-dependent. Early-stage disease is treated with surgery. For locally advanced disease, chemoradiation is often used. For metastatic disease, the standard first-line treatment is chemotherapy (typically a platinum doublet) combined with an immune checkpoint inhibitor (e.g., pembrolizumab). Unlike adenocarcinoma, there are fewer common targetable driver mutations.",
    "management": "Smoking cessation is critical. Management of complications like hypercalcemia is important.",
    "prognosis": "Prognosis is stage-dependent and is generally poor for advanced disease.",
    "notes": "Squamous cell carcinoma of the lung is a central tumor strongly linked to smoking. It is characterized by keratin pearls and intercellular bridges and is the most common cause of cancer-associated hypercalcemia (due to PTHrP production).",
    "filters": {
      etiology: ["Tobacco Smoke", "Central Location"],
      "clinical": ["Hemoptysis", "Cough", "Hypercalcemia", "Post-obstructive Pneumonia"],
      diagnosis: ["Central Mass", "Cavitation", "Keratin Pearls", "Intercellular Bridges"],
      treatment: ["Chemotherapy", "Immunotherapy", "Radiation", "Surgery"]
    }
  },
  {
    id: "Resp52",
    name: "Large Cell Carcinoma (Lung)",
    etiology: ["Tobacco Smoke"],
    pathogenesis: "Large cell carcinoma is an undifferentiated non-small cell lung carcinoma. It is essentially a diagnosis of exclusion, representing tumors that lack the cytologic features of small cell carcinoma and the histologic features of squamous cell carcinoma or adenocarcinoma when examined by light microscopy. It is strongly associated with smoking.",
    morphology: "These are typically large, peripheral or central masses with prominent necrosis. Microscopically, the tumor is composed of large, polygonal cells with abundant cytoplasm, vesicular nuclei, and prominent nucleoli. There is a complete lack of glandular or squamous differentiation. Some variants exist, such as large cell neuroendocrine carcinoma (LCNEC), which shows neuroendocrine features but has large cells, distinguishing it from small cell carcinoma.",
    clinicalFeatures: "The clinical features are non-specific and depend on the location and size of the tumor. They can present with cough, dyspnea, or chest pain. They tend to be aggressive tumors with early metastasis.",
    diagnosis: "The diagnosis is made by biopsy showing a malignant epithelial tumor with large cells and no evidence of squamous or glandular differentiation on H&E stain. However, with the routine use of immunohistochemistry, many tumors previously classified as large cell carcinoma are now reclassified as poorly differentiated adenocarcinoma (if TTF-1 positive) or poorly differentiated squamous cell carcinoma (if p40 positive). True large cell carcinoma is now a rare diagnosis.",
    treatment: "Treatment is similar to other non-small cell lung cancers and is based on stage. For advanced disease, this typically involves chemotherapy and immunotherapy.",
    "management": "Multidisciplinary cancer care.",
    "prognosis": "The prognosis is generally poor, reflecting the undifferentiated nature and aggressive behavior of the tumor.",
    "notes": "Large cell carcinoma is an undifferentiated NSCLC that is a diagnosis of exclusion, lacking squamous or glandular features. Many are now reclassified as poorly differentiated adeno- or squamous carcinoma with modern IHC.",
    "filters": {
      etiology: ["Smoking", "Undifferentiated"],
      "clinical": ["Large Mass", "Aggressive Behavior"],
      diagnosis: ["Diagnosis of Exclusion", "Large Cells", "No Differentiation", "IHC needed"],
      treatment: ["Chemotherapy", "Immunotherapy"]
    }
  },
  {
    id: "Resp53",
    name: "Small Cell Lung Carcinoma (SCLC)",
    etiology: ["Tobacco Smoke (strongest association of any tumor type)"],
    pathogenesis: "SCLC is a high-grade neuroendocrine carcinoma with an extremely strong association with smoking; it is almost never seen in never-smokers. It is thought to arise from primitive neuroendocrine precursor cells in the bronchial epithelium. It is characterized by very rapid growth, early metastasis, and the development of numerous paraneoplastic syndromes. The pathogenesis involves mutations in key tumor suppressor genes, including near-universal inactivation of TP53 and RB1.",
    morphology: "SCLC is typically a central mass that extensively infiltrates the submucosa, leading to narrowing of the bronchi without a discrete intraluminal mass. Grossly, it is a soft, white-tan tumor. Microscopically, the tumor is composed of sheets of small, round to fusiform cells with scant cytoplasm, finely granular 'salt-and-pepper' chromatin, and absent or inconspicuous nucleoli. The cells are fragile, leading to prominent crush artifact in biopsy specimens. High mitotic activity and necrosis are characteristic. Immunohistochemistry confirms neuroendocrine differentiation (positive for chromogranin, synaptophysin, CD56).",
    clinicalFeatures: "Patients present with symptoms of a rapidly growing central mass, such as cough, dyspnea, and hemoptysis. Due to its rapid growth, over two-thirds of patients have metastatic disease at diagnosis. SCLC is the cancer most commonly associated with paraneoplastic syndromes, including SIADH (syndrome of inappropriate antidiuretic hormone, causing hyponatremia), Cushing syndrome (ectopic ACTH production), and Lambert-Eaton myasthenic syndrome (antibodies against presynaptic calcium channels).",
    diagnosis: "Diagnosis is made by biopsy, often via bronchoscopy. The histologic features of small cells, scant cytoplasm, salt-and-pepper chromatin, and crush artifact are classic. Immunohistochemistry confirms neuroendocrine origin. SCLC is staged differently from NSCLC: Limited Stage (confined to one hemithorax and regional lymph nodes, encompassable in a single radiation port) and Extensive Stage (spread beyond this).",
    treatment: "SCLC is considered a systemic disease from the outset and is exquisitely sensitive to chemotherapy and radiation, but it almost always recurs. Surgery has almost no role. For Limited Stage disease, the standard is concurrent chemoradiation. For Extensive Stage disease, the standard is chemotherapy (typically platinum-etoposide) combined with immunotherapy (atezolizumab or durvalumab).",
    "management": "Prophylactic cranial irradiation (PCI) is often considered for patients who respond to initial therapy to prevent brain metastases.",
    "prognosis": "The prognosis is very poor. Even with treatment, median survival for extensive stage disease is only about 12-15 months.",
    "notes": "SCLC is a high-grade neuroendocrine tumor of smokers, defined by small cells with 'salt-and-pepper' chromatin. It is known for rapid growth, early metastasis, and causing paraneoplastic syndromes (SIADH, Cushing's, Lambert-Eaton).",
    "filters": {
      etiology: ["Smoking", "Neuroendocrine", "Central Location"],
      "clinical": ["Rapid Growth", "Early Metastasis", "SIADH", "Cushing Syndrome", "Lambert-Eaton Syndrome"],
      diagnosis: ["Small Cells", "Salt-and-Pepper Chromatin", "Crush Artifact", "Synaptophysin/Chromogranin Positive"],
      treatment: ["Chemotherapy (Platinum-Etoposide)", "Radiation", "Immunotherapy"]
    }
  },
  {
    id: "Resp54",
    name: "Carcinoid Tumor (Lung)",
    etiology: ["Idiopathic", "Not associated with smoking"],
    pathogenesis: "Pulmonary carcinoid tumors are low-grade malignant neuroendocrine neoplasms. They are not associated with smoking. They arise from the neuroendocrine cells (Kulchitsky cells) that are normally present in the bronchial epithelium. They are divided into typical and atypical carcinoids based on mitotic activity and the presence of necrosis.",
    morphology: "Carcinoids are typically central, endobronchial masses that grow as finger-like or spherical polypoid masses into the lumen of a bronchus. They are highly vascular. Microscopically, they are composed of nests, ribbons, or trabeculae of uniform, polygonal cells with round to oval nuclei, 'salt-and-pepper' chromatin, and moderate eosinophilic cytoplasm. \n· Typical Carcinoid: Low-grade. <2 mitoses per 2 mm² and no necrosis. \n· Atypical Carcinoid: Intermediate-grade. 2-10 mitoses per 2 mm² and/or foci of necrosis. They have a higher risk of metastasis.",
    clinicalFeatures: "Many patients are asymptomatic. Due to their endobronchial location, they can cause symptoms of bronchial obstruction, such as persistent cough, wheezing, hemoptysis, and recurrent post-obstructive pneumonia. Carcinoid syndrome (flushing, diarrhea, bronchospasm due to serotonin secretion) is rare with bronchial carcinoids (<5%) because the liver metabolizes the hormones before they reach the systemic circulation; it typically only occurs in the setting of extensive liver metastases.",
    diagnosis: "Diagnosis is suspected based on imaging showing a well-defined central mass. Bronchoscopy is key, revealing a vascular, pink or purple polypoid mass in the airway. Biopsy confirms the diagnosis, showing the characteristic neuroendocrine histology. Octreotide scanning (somatostatin receptor scintigraphy) can be used to detect metastases.",
    treatment: "The treatment of choice is complete surgical resection, which is curative for the vast majority of typical carcinoids. Endoscopic resection may be possible for some purely endobronchial tumors. Chemotherapy and radiation are generally not effective but may be used for metastatic disease.",
    "management": "Long-term follow-up is recommended, especially for atypical carcinoids, due to the risk of late recurrence or metastasis.",
    "prognosis": "The prognosis is excellent, especially for typical carcinoids, with a 10-year survival rate of >90%. The prognosis for atypical carcinoids is worse but still significantly better than for high-grade neuroendocrine carcinomas like SCLC.",
    "notes": "Pulmonary carcinoids are low-grade neuroendocrine tumors not related to smoking. They present as central, endobronchial masses causing cough or hemoptysis. They are defined by 'salt-and-pepper' chromatin and are classified as typical (<2 mitoses, no necrosis) or atypical.",
    "filters": {
      etiology: ["Neuroendocrine", "Not Smoking-Related"],
      "clinical": ["Endobronchial Mass", "Hemoptysis", "Recurrent Pneumonia", "Carcinoid Syndrome (Rare)"],
      diagnosis: ["Central Mass", "Salt-and-Pepper Chromatin", "Nests of Uniform Cells", "Bronchoscopy"],
      treatment: ["Surgical Resection"]
    }
  },
  {
    id: "Resp55",
    name: "Metastatic Carcinoma (to Lung)",
    etiology: ["Metastasis from another primary cancer (e.g., Breast, Colon, Kidney, Melanoma)"],
    pathogenesis: "The lungs are a very common site for metastatic disease because they receive the entire cardiac output, acting as a filter for tumor cells traveling through the venous circulation. Tumor cells from a primary cancer elsewhere in the body can invade blood vessels or lymphatics, travel to the lungs, arrest in the small capillaries, and then extravasate into the lung parenchyma to form metastatic deposits.",
    morphology: "The classic radiologic appearance of pulmonary metastases is multiple, bilateral, well-circumscribed, round nodules of varying sizes, often described as 'cannonball' lesions. However, the appearance can be variable, including solitary nodules, diffuse lymphatic spread (lymphangitic carcinomatosis), or pleural effusions. The histology of the metastatic lesion will resemble the primary tumor (e.g., a metastasis from colon cancer will show features of a colonic adenocarcinoma).",
    clinicalFeatures: "Patients may be asymptomatic, with the metastases found on staging scans for a known primary cancer. Symptomatic patients may present with a non-specific cough, dyspnea, or hemoptysis. Lymphangitic spread can cause severe dyspnea. A malignant pleural effusion is a common presentation.",
    diagnosis: "The diagnosis is suspected in a patient with a known history of cancer who develops new pulmonary nodules. In a patient without a known primary, a lung biopsy is performed. The histology will often point towards the primary site (e.g., positive staining for TTF-1 suggests a lung primary or thyroid cancer; positive CDX2 suggests a GI primary). A subsequent workup is then done to find the primary tumor.",
    treatment: "Treatment is directed at the primary cancer and is typically systemic, involving chemotherapy, targeted therapy, or immunotherapy, depending on the primary tumor type and its molecular characteristics. Surgery to resect pulmonary metastases (metastasectomy) may be considered in select cases where the primary tumor is controlled and there are a limited number of lung metastases (oligometastatic disease), most commonly for colorectal or renal cell carcinoma.",
    "management": "Management is palliative in most cases of widespread metastatic disease.",
    "prognosis": "The prognosis is generally poor, as metastatic disease to the lung usually signifies advanced (Stage IV) cancer. However, this is highly dependent on the type of primary cancer.",
    "notes": "The lungs are a common site of metastasis. The classic appearance is multiple, bilateral, peripheral 'cannonball' nodules. Histology of the metastasis resembles the primary tumor.",
    "filters": {
      etiology: ["Metastasis", "Hematogenous Spread"],
      "clinical": ["Multiple Pulmonary Nodules", "Asymptomatic", "Dyspnea"],
      diagnosis: ["Cannonball Lesions", "History of Cancer", "Biopsy resembles primary"],
      treatment: ["Systemic Chemotherapy", "Targeted Therapy", "Metastasectomy (Oligometastatic)"]
    }
  },
  {
    id: "Resp56",
    name: "Atelectasis",
    etiology: ["Resorption/Obstructive", "Compression", "Contraction"],
    pathogenesis: "Atelectasis refers to the incomplete expansion of the lungs (neonatal atelectasis) or the collapse of previously inflated lung tissue. It results in a loss of lung volume and shunting of deoxygenated blood, leading to V/Q mismatch and hypoxemia. There are three main types in adults: \n1) Resorption (Obstructive) Atelectasis: Caused by a complete obstruction of an airway (e.g., by a mucus plug, foreign body, or tumor). The air in the alveoli distal to the obstruction is gradually resorbed into the bloodstream, causing the alveoli to collapse. The mediastinum shifts toward the collapsed lung. \n2) Compression Atelectasis: Occurs when the pleural cavity is filled with fluid (pleural effusion), air (pneumothorax), or blood, which mechanically compresses the adjacent lung tissue. The mediastinum shifts away from the abnormal collection. \n3) Contraction (Cicatrization) Atelectasis: Occurs when local or diffuse fibrosis in the lung or pleura prevents full expansion.",
    morphology: "The atelectatic lung tissue is collapsed, airless, and has a rubbery consistency. Microscopically, the alveoli are collapsed into slit-like spaces.",
    clinicalFeatures: "Small areas of atelectasis may be asymptomatic. Larger areas can cause dyspnea, tachypnea, and hypoxemia. Fever and crackles may be present. On physical exam, there are diminished breath sounds over the affected area.",
    diagnosis: "Diagnosis is made by chest X-ray, which shows opacification (whiteness) of the affected lung region, representing the collapsed, airless lung. There may be signs of volume loss, such as elevation of the hemidiaphragm or shift of the fissures or mediastinum (toward the collapse in resorption, away from the cause in compression).",
    treatment: "Treatment is directed at the underlying cause. For resorption atelectasis, the goal is to relieve the obstruction (e.g., bronchoscopy to remove a mucus plug, chest physiotherapy, deep breathing exercises). For compression atelectasis, the fluid or air must be drained (e.g., thoracentesis, chest tube).",
    "management": "Post-operative atelectasis is common and is managed with incentive spirometry and early mobilization to encourage deep breathing.",
    "prognosis": "Atelectasis is usually reversible if the underlying cause is corrected promptly. If an obstruction persists, it can lead to infection in the collapsed lung.",
    "notes": "Atelectasis is lung collapse. Resorption atelectasis is due to an obstruction and pulls the mediastinum toward the collapse. Compression atelectasis is due to pressure from fluid/air and pushes the mediastinum away.",
    "filters": {
      etiology: ["Obstruction (Resorption)", "Pleural Effusion (Compression)", "Pneumothorax (Compression)", "Fibrosis (Contraction)"],
      "clinical": ["Dyspnea", "Hypoxemia", "Fever", "Decreased Breath Sounds"],
      diagnosis: ["Lung Opacification", "Mediastinal Shift", "Volume Loss on CXR"],
      treatment: ["Chest Physiotherapy", "Incentive Spirometry", "Bronchoscopy", "Drainage"]
    }
  },
  {
    id: "Resp57",
    name: "Respiratory Distress Syndrome of the Newborn (RDS)",
    etiology: ["Surfactant Deficiency", "Prematurity"],
    pathogenesis: "RDS, also known as Hyaline Membrane Disease, is a disease of premature infants caused by a fundamental deficiency of pulmonary surfactant. Surfactant is a complex of lipids and proteins produced by type II pneumocytes, and its function is to reduce surface tension at the air-liquid interface in the alveoli, preventing them from collapsing at the end of expiration. Surfactant production begins around 24-28 weeks of gestation and reaches mature levels only after 35 weeks. In a premature infant, the lack of surfactant leads to high alveolar surface tension, causing widespread alveolar collapse (atelectasis). This results in a stiff, non-compliant lung that is difficult to inflate, leading to severe V/Q mismatch, hypoxemia, and respiratory failure.",
    morphology: "Grossly, the lungs are solid, airless, and reddish-purple, resembling a liver. Microscopically, the hallmark finding is the presence of waxy, eosinophilic hyaline membranes lining the respiratory bronchioles, alveolar ducts, and alveoli. These membranes are composed of fibrin-rich edema fluid mixed with necrotic epithelial cell debris. There is widespread atelectasis.",
    clinicalFeatures: "The infant, who is almost always premature, develops signs of respiratory distress within minutes to hours of birth. This includes tachypnea, expiratory grunting (breathing against a partially closed glottis to generate PEEP), nasal flaring, and severe intercostal and subcostal retractions. Profound cyanosis and hypoxemia develop.",
    diagnosis: "The diagnosis is clinical, based on the presentation in a premature infant. A chest X-ray is characteristic, showing low lung volumes, a diffuse, fine, reticulogranular ('ground-glass') pattern, and prominent air bronchograms.",
    treatment: "The cornerstone of treatment is the administration of exogenous surfactant delivered directly into the lungs via an endotracheal tube. This immediately reduces surface tension and improves lung compliance. Supportive care with mechanical ventilation or continuous positive airway pressure (CPAP) is also critical to maintain oxygenation and prevent alveolar collapse.",
    "management": "The most important management strategy is prevention. If preterm delivery is anticipated, giving the mother antenatal corticosteroids (e.g., betamethasone) accelerates fetal lung maturation and surfactant production, significantly reducing the incidence and severity of RDS.",
    "prognosis": "With modern neonatal care, including surfactant replacement therapy and gentle ventilation, the prognosis for RDS has improved dramatically, with survival rates >90%. However, survivors are at risk for complications like bronchopulmonary dysplasia.",
    "notes": "RDS of the newborn is caused by a deficiency of surfactant in premature infants. This leads to alveolar collapse and the formation of hyaline membranes. Treatment is with exogenous surfactant, and prevention is with antenatal steroids.",
    "filters": {
      etiology: ["Prematurity", "Surfactant Deficiency"],
      "clinical": ["Neonatal Respiratory Distress", "Grunting", "Nasal Flaring", "Retractions"],
      diagnosis: ["Ground-Glass CXR", "Air Bronchograms", "Premature Infant"],
      treatment: ["Exogenous Surfactant", "Antenatal Corticosteroids", "CPAP"]
    }
  }
];



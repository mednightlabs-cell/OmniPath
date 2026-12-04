const pathoData= [
// I. Esophagus
{
  id: "gastro1",
  name: "Achalasia",
  etiology: ["Idiopathic", "Autoimmune", "Viral Trigger", "Chagas Disease"],
  pathogenesis: "Primary achalasia results from the degeneration of inhibitory ganglion cells in the myenteric (Auerbach's) plexus of the distal esophagus and lower esophageal sphincter (LES). This leads to a loss of the neurotransmitters nitric oxide (NO) and vasoactive intestinal peptide (VIP), which are crucial for LES relaxation. The unopposed stimulation from excitatory (cholinergic) neurons results in two key functional defects: failure of the LES to relax upon swallowing and loss of peristalsis in the esophageal body. This creates a functional obstruction, causing progressive dilation of the esophagus proximal to the non-relaxing LES.",
  morphology: "Gross: Dilation of the esophagus, sometimes massively (megaesophagus), with thinning of the esophageal wall above the LES. The LES itself may appear normal or thickened. Retained food and saliva are common. Microscopic: A key finding is the partial or complete absence of myenteric ganglion cells between the circular and longitudinal muscle layers of the distal esophagus and LES. An inflammatory infiltrate, composed primarily of lymphocytes and sometimes eosinophils, may be present in the myenteric plexus, especially in early disease.",
  clinicalFeatures: "Progressive dysphagia to both solids and liquids is the hallmark symptom. Patients often experience regurgitation of bland, undigested food, particularly when lying down. Other common features include retrosternal chest pain during or after meals, heartburn unresponsive to acid suppression, and significant weight loss over time. A nocturnal cough or aspiration can also occur due to retained esophageal contents.",
  diagnosis: "High-resolution manometry is the gold standard for diagnosis, demonstrating aperistalsis in the esophageal body and incomplete LES relaxation. A barium esophagram typically shows a dilated esophagus that tapers to a smooth, beak-like narrowing at the gastroesophageal junction ('bird's beak' sign) with delayed emptying of contrast. Upper endoscopy (EGD) is essential to rule out pseudoachalasia caused by malignancy at the GE junction.",
  treatment: "Treatment aims to reduce LES pressure to alleviate the functional obstruction. Options include: Pneumatic Dilation, which involves endoscopically stretching the LES with a balloon. Laparoscopic Heller Myotomy, a surgical procedure to cut the muscle fibers of the LES, often combined with a partial fundoplication to prevent reflux. Peroral Endoscopic Myotomy (POEM), an endoscopic equivalent of the Heller myotomy. For patients who are poor surgical candidates, options include Botulinum toxin (Botox) injection into the LES to temporarily inhibit cholinergic neurons, or medical therapy with nitrates or calcium channel blockers to reduce LES pressure.",
  management: "Management involves selecting the most appropriate long-term treatment (dilation or myotomy) based on patient age, achalasia subtype, and surgical fitness. Post-treatment, patients require monitoring for symptom recurrence and the development of post-procedure GERD. Because of the increased risk (though small) of developing esophageal squamous cell carcinoma due to chronic stasis and inflammation, some surveillance protocols may be recommended.",
  notes: "The core pathophysiology is the loss of inhibitory ganglion cells in the myenteric plexus, leading to failure of LES relaxation and aperistalsis.",
  filters: {
    etiology: ["Motility Disorder", "Idiopathic", "Neurodegenerative", "Chagas Disease"],
    clinical: ["Dysphagia", "Regurgitation", "Chest Pain", "Weight Loss"],
    diagnosis: ["Manometry", "Barium Swallow", "Bird's Beak Sign", "Endoscopy"],
    treatment: ["Heller Myotomy", "Pneumatic Dilation", "POEM", "Botulinum Toxin"]
  }
},
{
  id: "gastro2",
  name: "Diffuse Esophageal Spasm",
  etiology: ["Idiopathic", "Motility Disorder"],
  pathogenesis: "Diffuse Esophageal Spasm (DES) is a motility disorder characterized by uncoordinated, high-amplitude, non-peristaltic contractions of the esophageal body. Unlike achalasia, LES relaxation is typically normal. The underlying cause is not well understood but is thought to involve impaired inhibitory neural pathways within the esophageal wall, possibly related to defects in nitric oxide signaling. This impairment leads to disorganized and simultaneous contractions of the esophageal smooth muscle in response to a swallow, disrupting the normal sequential peristaltic wave.",
  morphology: "Gross and microscopic findings are generally unremarkable in Diffuse Esophageal Spasm. The esophageal wall may show some muscular hypertrophy (thickening) of the circular and longitudinal layers, but this is not a consistent or specific finding. There is no significant inflammation or loss of ganglion cells as seen in other esophageal disorders.",
  clinicalFeatures: "Patients typically present with intermittent episodes of substernal chest pain that can be severe and mimic angina. Dysphagia for both solids and liquids is also a common complaint. Symptoms are often episodic and can be triggered by stress, anxiety, or consumption of very hot or cold liquids. The sensation of food getting 'stuck' in the chest is frequently reported. Unlike achalasia, significant regurgitation and weight loss are uncommon.",
  diagnosis: "High-resolution manometry is the definitive diagnostic tool. The key finding is the presence of premature, rapidly propagating, and simultaneous contractions in the distal esophagus in at least 20% of test swallows, with normal LES relaxation. A barium esophagram may reveal a 'corkscrew' or 'rosary bead' esophagus due to the irregular, spastic contractions, although the esophagus can also appear normal between episodes. Endoscopy is performed to rule out other structural or inflammatory causes of chest pain and dysphagia.",
  treatment: "First-line treatment is often medical, aimed at relaxing the esophageal smooth muscle. Options include calcium channel blockers (e.g., Diltiazem, Nifedipine) and nitrates (e.g., Isosorbide dinitrate). Tricyclic antidepressants (e.g., Imipramine, Trazodone) in low doses can act as visceral analgesics to help manage chest pain. For refractory symptoms, botulinum toxin injections into the esophageal wall can be attempted. Surgical intervention, such as a long esophageal myotomy, is reserved for very rare and severe cases.",
  management: "Management focuses on symptom control and patient reassurance. Patients are advised to eat slowly, take small bites, and avoid known triggers. Addressing any co-existing anxiety or GERD is also important, as these can exacerbate symptoms. Proton pump inhibitors (PPIs) are often prescribed as GERD can coexist with and trigger DES.",
  notes: "The classic manometric finding is premature, simultaneous contractions in the distal esophagus with normal LES relaxation.",
  filters: {
    etiology: ["Motility Disorder", "Idiopathic", "Neural Dysfunction"],
    clinical: ["Chest Pain", "Dysphagia", "Intermittent Symptoms"],
    diagnosis: ["Manometry", "Corkscrew Esophagus", "Barium Swallow"],
    treatment: ["Calcium Channel Blockers", "Nitrates", "Tricyclic Antidepressants"]
  }
},
{
  id: "gastro3",
  name: "Gastroesophageal Reflux Disease (GERD) / Reflux Esophagitis",
  etiology: ["LES Dysfunction", "Hiatal Hernia", "Delayed Gastric Emptying", "Increased Intra-abdominal Pressure"],
  pathogenesis: "GERD results from the abnormal reflux of gastric contents into the esophagus, primarily due to incompetence of the lower esophageal sphincter (LES). This can be caused by transient LES relaxations (the most common cause), chronically low resting LES pressure, or anatomical disruption like a hiatal hernia. The refluxed material, containing acid and pepsin, injures the esophageal mucosa. The severity of the resulting esophagitis depends on the duration and frequency of reflux episodes. Chronic injury and repair cycles lead to inflammation and characteristic histological changes.",
  morphology: "Gross (Endoscopic): Findings range from simple hyperemia (redness) to linear erosions, ulcerations, and exudates in the distal esophagus. Strictures may develop in chronic cases. Microscopic: The characteristic histologic triad includes: 1) Basal zone hyperplasia (>20% of epithelial thickness). 2) Elongation of the lamina propria papillae into the upper third of the epithelium. 3) Eosinophilic and neutrophilic infiltration into the squamous epithelium. Eosinophils are particularly characteristic.",
  clinicalFeatures: "The most common symptom is heartburn (pyrosis), typically after meals or when lying down. Regurgitation of sour-tasting gastric contents is also very common. Other symptoms include dysphagia (often due to stricture formation), chronic cough, laryngitis, and worsening of asthma. Atypical chest pain can also be a primary manifestation.",
  diagnosis: "Diagnosis is often made clinically based on typical symptoms and response to an empiric trial of proton pump inhibitors (PPIs). Upper endoscopy (EGD) is recommended for patients with alarm symptoms (dysphagia, weight loss, anemia) or those unresponsive to therapy. Ambulatory 24-hour pH monitoring is the most sensitive and specific test for quantifying reflux.",
  treatment: "Lifestyle modifications are foundational: weight loss, elevation of the head of the bed, and avoidance of trigger foods. Medical therapy is centered on acid suppression with proton pump inhibitors (PPIs) like Omeprazole or Pantoprazole. For patients with refractory symptoms or those who do not wish to take long-term medication, surgical intervention (Nissen fundoplication) is an option.",
  management: "Long-term management involves controlling symptoms and preventing complications using the lowest effective dose of PPIs. Patients with complications like severe erosive esophagitis or Barrett esophagus require ongoing endoscopic surveillance.",
  notes: "The histologic triad of reflux esophagitis is basal zone hyperplasia, elongation of lamina propria papillae, and intraepithelial eosinophils/neutrophils.",
  filters: {
    etiology: ["LES Dysfunction", "Hiatal Hernia", "Obesity", "Reflux"],
    clinical: ["Heartburn", "Regurgitation", "Dysphagia", "Chronic Cough"],
    diagnosis: ["Clinical History", "PPI Trial", "Endoscopy", "pH Monitoring"],
    treatment: ["Proton Pump Inhibitors", "Lifestyle Modification", "Nissen Fundoplication"]
  }
},
{
  id: "gastro4",
  name: "Eosinophilic Esophagitis",
  etiology: ["Allergic / Immunologic", "Food Allergens", "Atopic History"],
  pathogenesis: "Eosinophilic Esophagitis (EoE) is a chronic, immune/antigen-mediated disease characterized by a dense eosinophilic infiltration of the esophageal epithelium. It is a Th2-mediated hypersensitivity reaction to food or environmental allergens. Allergens stimulate the esophageal epithelium to produce chemokines like eotaxin-3, which potently recruits eosinophils. These eosinophils degranulate, releasing cytotoxic proteins that cause epithelial damage, fibrosis, and esophageal dysfunction.",
  morphology: "Gross (Endoscopic): Findings include stacked, circular rings ('feline' or 'trachealized' esophagus), linear furrows, and white exudates or papules (eosinophil microabscesses). Strictures may be present. Microscopic: The pathognomonic finding is a dense squamous epithelial infiltrate of eosinophils, typically >15 eosinophils per high-power field (hpf). Eosinophils often cluster at the surface (superficial layering) and form microabscesses.",
  clinicalFeatures: "In adults, the most common symptoms are solid food dysphagia and food impaction. Retrosternal chest pain and refractory heartburn are also common. In children, symptoms include feeding difficulties, vomiting, and failure to thrive. A personal or family history of atopic conditions (asthma, eczema, allergic rhinitis) is common.",
  diagnosis: "Diagnosis requires a combination of clinical symptoms and endoscopic biopsies showing ≥15 eosinophils/hpf. Endoscopy is crucial to observe features and obtain biopsies. A trial of high-dose PPIs for 8 weeks is often used to rule out PPI-responsive esophageal eosinophilia before confirming an EoE diagnosis.",
  treatment: "The three main treatment pillars are Diet, Drugs, and Dilation. Dietary therapy involves an elimination diet (e.g., removing dairy, wheat, soy, eggs). Drug therapy includes swallowed topical corticosteroids (e.g., Fluticasone, Budesonide). Endoscopic dilation is performed to treat established strictures.",
  management: "EoE is a chronic condition requiring long-term management with topical steroids or dietary restrictions to prevent recurrence and progression to fibrosis. Patients should be educated about the risk of food impaction.",
  notes: "The key diagnostic feature is ≥15 eosinophils per high-power field on esophageal biopsy in a patient with esophageal dysfunction.",
  filters: {
    etiology: ["Allergic", "Food Antigens", "Atopy", "Th2 Response"],
    clinical: ["Dysphagia", "Food Impaction", "Heartburn", "Atopic History"],
    diagnosis: ["Endoscopy", "Biopsy", "Eosinophilia >15/hpf", "PPI Trial"],
    treatment: ["Elimination Diet", "Swallowed Steroids", "Dilation", "PPIs"]
  }
},
{
  id: "gastro5",
  name: "Infectious Esophagitis",
  etiology: ["Immunocompromised Host", "Candida albicans", "Herpes Simplex Virus (HSV)", "Cytomegalovirus (CMV)"],
  pathogenesis: "Infectious esophagitis occurs almost exclusively in immunocompromised individuals. Candida invades the superficial mucosa, forming pseudomembranes. HSV infects squamous cells at the ulcer margin, causing cytopathic effects (multinucleation). CMV infects submucosal endothelial and stromal cells, leading to vasculitis, ischemia, and deep ulceration.",
  morphology: "Candida: White, plaque-like pseudomembranes; microscopically shows pseudohyphae and budding yeasts. HSV: Small, punched-out ulcers; microscopically shows multinucleated giant cells and eosinophilic intranuclear inclusions (Cowdry type A) at the ulcer edge. CMV: Large, solitary, linear, deep ulcers; microscopically shows enlarged cells with large basophilic intranuclear inclusions ('owl's eye' appearance) in endothelial/stromal cells at the ulcer base.",
  clinicalFeatures: "The primary symptoms are odynophagia (painful swallowing) and dysphagia. Chest pain and fever may also be present. Oral thrush is common with Candida esophagitis. HSV often has an abrupt onset of severe odynophagia.",
  diagnosis: "Upper endoscopy with biopsy and culture is the gold standard. The gross appearance is often suggestive: Candida (white plaques), HSV ('punched-out' ulcers), CMV (large, linear ulcers). Histologic examination of biopsies confirms the specific pathogen.",
  treatment: "Treatment is directed at the specific pathogen. Candida: Oral or IV Fluconazole. HSV: Acyclovir or Valacyclovir. CMV: Ganciclovir or Valganciclovir. Addressing the underlying immunosuppression is also critical.",
  management: "Focuses on targeted antimicrobial therapy and pain control. Prophylactic therapy may be considered in high-risk immunocompromised patients. Definitive diagnosis via endoscopy and biopsy is crucial.",
  notes: "The causative agent is diagnosed by biopsy: Candida (pseudohyphae), HSV (multinucleated giant cells at ulcer edge), CMV (intranuclear inclusions in endothelial/stromal cells at ulcer base).",
  filters: {
    etiology: ["Immunosuppression", "Candida", "HSV", "CMV"],
    clinical: ["Odynophagia", "Dysphagia", "Chest Pain", "Immunocompromised"],
    diagnosis: ["Endoscopy", "Biopsy", "Viral Inclusions", "Fungal Culture"],
    treatment: ["Antifungals", "Antivirals", "Ganciclovir", "Fluconazole"]
  }
},
{
  id: "gastro6",
  name: "Barrett Esophagus",
  etiology: ["Chronic GERD", "Intestinal Metaplasia"],
  pathogenesis: "Barrett Esophagus is a complication of chronic GERD where the native squamous epithelium of the esophagus is replaced by a more acid-resistant columnar epithelium containing goblet cells (intestinal metaplasia). This metaplastic change is the primary risk factor for esophageal adenocarcinoma. The molecular pathway involves sequential mutations, starting with inactivation of CDKN2A (p16) in low-grade dysplasia, followed by TP53 mutation in high-grade dysplasia and carcinoma.",
  morphology: "Gross (Endoscopic): Appears as tongues of red, velvety mucosa extending proximally from the gastroesophageal junction. Microscopic: The defining feature is the replacement of squamous epithelium with columnar epithelium containing distinct goblet cells (intestinal metaplasia). Dysplasia is graded as negative, indefinite, low-grade, or high-grade.",
  clinicalFeatures: "Barrett Esophagus itself is asymptomatic; patients present with symptoms of chronic GERD. It is most common in middle-aged white males. Its significance is its status as the main risk factor for esophageal adenocarcinoma.",
  diagnosis: "Diagnosis is made by upper endoscopy with biopsy. The endoscopic appearance of columnar mucosa must be confirmed by histologic evidence of intestinal metaplasia (goblet cells). Systematic biopsy protocols are used to screen for dysplasia.",
  treatment: "Management involves treating GERD with PPIs and surveillance for dysplasia. For confirmed dysplasia, endoscopic eradication therapy (e.g., endoscopic mucosal resection (EMR), radiofrequency ablation (RFA)) is recommended. Esophagectomy is reserved for invasive carcinoma or extensive high-grade dysplasia.",
  management: "Patients with non-dysplastic Barrett Esophagus undergo periodic endoscopic surveillance every 3-5 years. The interval shortens if dysplasia is detected. High-grade dysplasia requires immediate intervention.",
  notes: "The key feature is intestinal metaplasia (presence of goblet cells) in the esophageal mucosa, which is the major risk factor for esophageal adenocarcinoma.",
  filters: {
    etiology: ["Chronic GERD", "Metaplasia", "Acid Reflux"],
    clinical: ["GERD Symptoms", "Heartburn", "Asymptomatic Metaplasia"],
    diagnosis: ["Endoscopy", "Biopsy", "Goblet Cells", "Intestinal Metaplasia"],
    treatment: ["PPIs", "Surveillance", "Radiofrequency Ablation", "EMR"]
  }
},
{
  id: "gastro7",
  name: "Esophageal Varices",
  etiology: ["Portal Hypertension", "Cirrhosis", "Schistosomiasis"],
  pathogenesis: "Esophageal varices are dilated submucosal veins that develop as a consequence of portal hypertension (most commonly from cirrhosis). Increased portal pressure shunts blood through collateral pathways, including the left gastric vein, into the submucosal venous plexus of the distal esophagus. These thin-walled veins lie superficially and are prone to rupture and life-threatening hemorrhage.",
  morphology: "Gross: Tortuous, dilated blue veins in the submucosa of the distal esophagus. They may show signs of recent hemorrhage or high-risk stigmata ('red wale' signs). Microscopic: Dilated, thin-walled veins in the submucosa.",
  clinicalFeatures: "Varices are asymptomatic until they rupture, causing massive, often painless, hematemesis. Melena and signs of hemorrhagic shock can occur. Patients almost always have stigmata of underlying liver disease (jaundice, ascites). Rupture is a medical emergency with high mortality.",
  diagnosis: "Upper endoscopy is the diagnostic method of choice, allowing direct visualization and risk assessment. All patients with new-onset cirrhosis should undergo screening endoscopy.",
  treatment: "Acute bleeding: Resuscitation, octreotide infusion, and urgent endoscopic variceal ligation (banding). A TIPS procedure may be necessary for refractory bleeding. Prophylaxis (primary and secondary): Non-selective beta-blockers (e.g., Propranolol, Nadolol) to lower portal pressure and serial endoscopic band ligation.",
  management: "Primary prophylaxis is for patients with medium-to-large varices to prevent a first bleed. Secondary prophylaxis is mandatory after a bleed to prevent recurrence. Management of the underlying liver disease is crucial.",
  notes: "A life-threatening complication of portal hypertension, most commonly due to cirrhosis, presenting with massive hematemesis upon rupture.",
  filters: {
    etiology: ["Portal Hypertension", "Cirrhosis", "Collateral Circulation"],
    clinical: ["Hematemesis", "Painless Bleeding", "Liver Disease Stigmata", "Shock"],
    diagnosis: ["Endoscopy", "Screening in Cirrhosis", "Red Wale Signs"],
    treatment: ["Endoscopic Banding", "Octreotide", "Beta-Blockers", "TIPS"]
  }
},
{
  id: "gastro8",
  name: "Mallory-Weiss Tear",
  etiology: ["Severe Retching", "Vomiting", "Alcoholism"],
  pathogenesis: "A Mallory-Weiss tear is a non-transmural, longitudinal laceration of the mucosa at the gastroesophageal (GE) junction. It is caused by a sudden, forceful increase in intra-abdominal pressure from severe retching or vomiting, which leads to stretching and tearing of the mucosa. Alcoholism is a major predisposing factor.",
  morphology: "Gross: One or more linear, longitudinal mucosal tears oriented parallel to the long axis of the esophagus, typically located at or just below the GE junction. Microscopic: A mucosal and submucosal tear with hemorrhage.",
  clinicalFeatures: "The classic presentation is hematemesis following a bout of severe retching or vomiting. The initial vomitus may be free of blood. Most bleeding is arterial but self-limited in about 80-90% of cases. Epigastric pain may be present.",
  diagnosis: "Upper endoscopy is the diagnostic procedure of choice, allowing direct visualization of the linear mucosal tear.",
  treatment: "Most cases are self-limiting and require only supportive care. For active bleeding, endoscopic therapy is indicated (e.g., injection of epinephrine, thermal coagulation, or hemostatic clips).",
  management: "Patients are monitored, and antiemetics may be given. A proton pump inhibitor (PPI) may be prescribed to promote healing.",
  notes: "A longitudinal mucosal tear at the GE junction caused by forceful vomiting, leading to hematemesis.",
  filters: {
    etiology: ["Vomiting", "Retching", "Increased Abdominal Pressure", "Alcoholism"],
    clinical: ["Hematemesis after Retching", "Epigastric Pain", "Self-Limiting Bleed"],
    diagnosis: ["Endoscopy", "Longitudinal Tear", "GE Junction"],
    treatment: ["Supportive Care", "Endoscopic Hemostasis", "Epinephrine Injection", "Clips"]
  }
},
{
  id: "gastro9",
  name: "Boerhaave Syndrome",
  etiology: ["Forceful Vomiting", "Barotrauma", "Iatrogenic Perforation"],
  pathogenesis: "Boerhaave syndrome is a transmural (full-thickness) rupture of the esophagus from a sudden, massive increase in intraesophageal pressure against a closed glottis. This barotrauma leads to spontaneous perforation, most commonly on the posterolateral aspect of the distal esophagus. The rupture releases gastric contents into the mediastinum, causing severe chemical mediastinitis and infection.",
  morphology: "A full-thickness, linear perforation, most commonly in the left posterolateral wall of the distal esophagus. Gross examination reveals air and food particles in the mediastinum or pleural space with severe inflammation.",
  clinicalFeatures: "Presentation is dramatic: excruciating retrosternal chest pain, odynophagia, dyspnea, and septic shock. The Mackler triad (vomiting, chest pain, and subcutaneous emphysema) is classic but not always present. Subcutaneous emphysema (crepitus) in the neck or chest is a highly suggestive sign.",
  diagnosis: "A CT scan of the chest is the diagnostic study of choice, showing pneumomediastinum and periesophageal fluid. A contrast esophagram using water-soluble contrast can confirm the diagnosis by showing extravasation.",
  treatment: "This is a surgical emergency requiring immediate intervention: fluid resuscitation, broad-spectrum IV antibiotics, and emergency surgical repair of the perforation with drainage of the mediastinum.",
  management: "Post-operative management includes nutritional support and continued antibiotics. Mortality remains high even with prompt treatment.",
  notes: "A transmural esophageal rupture due to forceful vomiting, classically presenting with the Mackler triad (vomiting, chest pain, subcutaneous emphysema).",
  filters: {
    etiology: ["Barotrauma", "Forceful Vomiting", "Transmural Rupture"],
    clinical: ["Severe Chest Pain", "Subcutaneous Emphysema", "Sepsis", "Mackler Triad"],
    diagnosis: ["CT Scan", "Contrast Esophagram", "Pneumomediastinum", "Pleural Effusion"],
    treatment: ["Emergency Surgery", "IV Antibiotics", "Drainage", "Esophageal Stent"]
  }
},
{
  id: "gastro10",
  name: "Esophageal Squamous Cell Carcinoma",
  etiology: ["Alcohol Abuse", "Tobacco Smoking", "Achalasia", "Plummer-Vinson Syndrome", "Hot Liquids"],
  pathogenesis: "Esophageal Squamous Cell Carcinoma (SCC) arises from the native squamous epithelium, driven by chronic mucosal injury from irritants like alcohol and tobacco. These carcinogens damage DNA and promote proliferation. Conditions like achalasia cause chronic inflammation, predisposing to dysplasia. The molecular progression involves mutations in TP53, CDKN2A, and NOTCH1.",
  morphology: "SCC most commonly occurs in the middle third of the esophagus. Grossly, it can be polypoid, ulcerated, or diffusely infiltrative. Microscopically, it ranges from well-differentiated tumors with keratin pearls to poorly differentiated neoplasms.",
  clinicalFeatures: "The most common symptom is progressive dysphagia (solids then liquids). Significant weight loss is very common. Odynophagia, chest pain, and hoarseness (recurrent laryngeal nerve invasion) are later symptoms. A tracheoesophageal fistula can cause coughing with swallowing.",
  diagnosis: "Upper endoscopy with biopsy is the standard for diagnosis. Endoscopic ultrasound (EUS) is the most accurate method for determining T and N stage. CT and PET scans assess for distant metastases.",
  treatment: "Early-stage tumors may be treated with endoscopic resection. For localized disease, the standard is often neoadjuvant chemoradiation followed by surgical esophagectomy. For metastatic disease, treatment is palliative chemotherapy and/or stenting.",
  management: "Management is multidisciplinary. Nutritional support is key. Prognosis is generally poor as most patients present with advanced disease.",
  notes: "Most common in the middle third of the esophagus and strongly associated with alcohol and tobacco use.",
  filters: {
    etiology: ["Alcohol", "Tobacco", "Chronic Irritation", "Achalasia"],
    clinical: ["Progressive Dysphagia", "Weight Loss", "Hoarseness", "Chest Pain"],
    diagnosis: ["Endoscopy with Biopsy", "EUS for Staging", "CT/PET Scan"],
    treatment: ["Chemoradiation", "Esophagectomy", "Palliative Stenting", "EMR"]
  }
},
{
  id: "gastro11",
  name: "Esophageal Adenocarcinoma",
  etiology: ["Barrett Esophagus", "Chronic GERD", "Obesity", "Tobacco Smoking"],
  pathogenesis: "Esophageal Adenocarcinoma arises from the metaplastic columnar epithelium of Barrett Esophagus, driven by chronic injury from GERD. It follows a metaplasia-dysplasia-carcinoma sequence. Early molecular events include inactivation of CDKN2A (p16), followed by a crucial later mutation in TP53, which promotes the transition to invasive carcinoma. Amplification of oncogenes like ERBB2 (HER2) can also occur.",
  morphology: "This tumor occurs almost exclusively in the distal third of the esophagus. Grossly, it evolves from a flat patch to a large, ulcerated mass. Microscopically, it is a mucin-producing glandular tumor arising from a background of Barrett's mucosa.",
  clinicalFeatures: "Symptoms appear late and include progressive dysphagia, significant weight loss, and chest pain. Patients often have a long history of GERD. It predominantly affects white males.",
  diagnosis: "Diagnosis is by upper endoscopy with biopsy. Endoscopic ultrasound (EUS) is the most accurate for assessing T and N stage. CT and PET scans detect distant metastases.",
  treatment: "Early tumors can be treated with endoscopic mucosal resection (EMR). For locally advanced disease, neoadjuvant chemoradiation followed by esophagectomy is standard. For metastatic disease, palliative chemotherapy is the mainstay. Targeted therapy (e.g., Trastuzumab for HER2+ tumors) may be used.",
  management: "A multidisciplinary team approach is essential. Surveillance of patients with Barrett Esophagus is the key strategy for detecting cancer at an early, curable stage.",
  notes: "Arises from pre-existing Barrett Esophagus in the distal third of the esophagus, driven by the metaplasia-dysplasia-carcinoma sequence.",
  filters: {
    etiology: ["Barrett Esophagus", "Chronic GERD", "Obesity", "TP53 Mutation"],
    clinical: ["Progressive Dysphagia", "Weight Loss", "History of GERD"],
    diagnosis: ["Endoscopy with Biopsy", "EUS for Staging", "Distal Esophagus Mass"],
    treatment: ["Esophagectomy", "Chemoradiation", "EMR", "Targeted Therapy"]
  }
},

// II. Stomach
{
  id: "gastro12",
  name: "Acute Gastritis",
  etiology: ["NSAIDs", "Alcohol", "Stress (Shock, Sepsis, Trauma)", "Chemotherapy", "H. pylori (initial)"],
  pathogenesis: "Acute gastritis is an acute inflammatory process involving a breakdown of mucosal defenses and/or an increase in damaging factors. NSAIDs inhibit prostaglandins, reducing mucus, bicarbonate, and blood flow. Alcohol is a direct irritant. Severe physiologic stress causes mucosal ischemia. These insults lead to epithelial damage, erosions, and an acute inflammatory response.",
  morphology: "Gross: Mucosa is hyperemic and edematous with punctate hemorrhages and erosions. Microscopic: The key feature is neutrophils within the surface and foveolar epithelium ('neutrophils above the basement membrane'). The lamina propria is edematous with inflammation.",
  clinicalFeatures: "Symptoms range from asymptomatic to severe epigastric pain, nausea, and vomiting. It can cause significant upper GI bleeding (hematemesis, melena). Symptoms are often transient.",
  diagnosis: "Diagnosis is often clinical (history of NSAID/alcohol use). Upper endoscopy is the most accurate tool, showing mucosal erythema and erosions. Biopsy can confirm inflammation.",
  treatment: "Treatment involves removing the inciting agent (e.g., stopping NSAIDs). Acid suppression with proton pump inhibitors (PPIs) or H2-receptor antagonists promotes healing. Prophylactic PPIs are used for stress gastritis in ICU patients.",
  management: "Focuses on supportive care and removal of the cause. For patients on long-term NSAIDs, co-prescription of a PPI can prevent gastritis.",
  notes: "Characterized by neutrophilic infiltration of the gastric epithelium and caused by a breakdown of mucosal defenses, commonly due to NSAIDs, alcohol, or stress.",
  filters: {
    etiology: ["NSAIDs", "Alcohol", "Stress", "Ischemia"],
    clinical: ["Epigastric Pain", "Nausea", "Vomiting", "GI Bleeding"],
    diagnosis: ["Endoscopy", "Clinical History", "Erosions"],
    treatment: ["Remove Offending Agent", "PPIs", "H2 Blockers", "Supportive Care"]
  }
},
{
  id: "gastro13",
  name: "H. pylori Gastritis",
  etiology: ["Helicobacter pylori Infection"],
  pathogenesis: "H. pylori is a gram-negative bacterium that colonizes the stomach by producing urease to neutralize acid. It causes mucosal damage by inducing intense inflammation, degrading the mucus layer with its enzymes, and releasing toxins like CagA and VacA that directly damage epithelial cells. Chronic inflammation can lead to peptic ulcers, gastric adenocarcinoma, or MALT lymphoma.",
  morphology: "The gastritis is typically antrum-predominant. Gross: Erythematous, nodular mucosa. Microscopic: Superficial inflammatory infiltrate in the lamina propria with neutrophils and plasma cells. Neutrophils infiltrating the epithelium indicate activity. H. pylori organisms are seen in the overlying mucus. Lymphoid aggregates with germinal centers are common.",
  clinicalFeatures: "Most infections are asymptomatic. Symptomatic cases cause epigastric pain, nausea, and dyspepsia. It is the most common cause of peptic ulcer disease and a major risk factor for gastric cancer and MALT lymphoma.",
  diagnosis: "Non-invasive: Urea breath test (active infection), stool antigen test, or serology (exposure). Invasive (via endoscopy): Rapid urease test on a biopsy, or histologic examination to identify the organism.",
  treatment: "Eradication with triple therapy (a PPI plus Clarithromycin and Amoxicillin) or quadruple therapy (PPI, bismuth, Metronidazole, and Tetracycline) for 10-14 days.",
  management: "Confirmation of eradication (e.g., urea breath test) is recommended 4 weeks after therapy. Screening and treating is a key strategy to prevent PUD and gastric cancer.",
  notes: "Antrum-predominant gastritis caused by H. pylori infection, characterized by intraepithelial neutrophils and lymphoid aggregates; it is the primary cause of peptic ulcers and a risk factor for gastric cancer.",
  filters: {
    etiology: ["H. pylori", "Bacterial Infection", "Urease", "CagA/VacA"],
    clinical: ["Epigastric Pain", "Dyspepsia", "Asymptomatic", "Ulcers"],
    diagnosis: ["Urea Breath Test", "Stool Antigen", "Endoscopy with Biopsy", "Rapid Urease Test"],
    treatment: ["Triple Therapy", "Quadruple Therapy", "PPIs", "Antibiotics"]
  }
},
{
  id: "gastro14",
  name: "Autoimmune Metaplastic Atrophic Gastritis (AMAG)",
  etiology: ["Autoimmune", "Antibodies to Parietal Cells", "Antibodies to Intrinsic Factor"],
  pathogenesis: "AMAG is an autoimmune disorder characterized by the destruction of parietal cells, which are located in the body and fundus of the stomach. The pathogenesis involves autoreactive CD4+ T cells directed against components of the parietal cell proton pump (H+,K+-ATPase). This cell-mediated destruction leads to the loss of parietal cells, resulting in two major consequences: 1) Achlorhydria (lack of gastric acid production). 2) Loss of intrinsic factor (IF), which is co-secreted with acid and is essential for vitamin B12 absorption in the terminal ileum. The loss of IF leads to pernicious anemia. The chronic inflammation and achlorhydria also induce G-cell hyperplasia in the antrum, leading to hypergastrinemia, and intestinal metaplasia of the gastric body/fundus, which increases the risk for gastric adenocarcinoma and carcinoid tumors.",
  morphology: "The disease characteristically spares the antrum and involves the body and fundus. Gross: The mucosa of the body/fundus is thinned and rugal folds are lost. Microscopic: The key feature is a deep, lymphoplasmacytic inflammatory infiltrate in the lamina propria of the body and fundus, centered on the gastric glands. This is associated with extensive loss of parietal and chief cells (atrophy). The glands are often replaced by mucus-secreting cells (pyloric metaplasia) or intestinal-type epithelium with goblet cells (intestinal metaplasia). The antral mucosa is typically normal or shows only reactive changes.",
  clinicalFeatures: "Patients are often asymptomatic for years. Symptoms are related to the consequences of B12 deficiency (pernicious anemia), including megaloblastic anemia (fatigue, weakness) and neurologic symptoms (subacute combined degeneration of the spinal cord, causing symmetric paresthesias, ataxia, and cognitive changes). Symptoms of iron deficiency anemia may also occur due to achlorhydria impairing iron absorption. Dyspepsia is less common than in H. pylori gastritis.",
  diagnosis: "Diagnosis is based on a combination of findings. Lab tests show megaloblastic anemia (high MCV), low serum vitamin B12 levels, and elevated methylmalonic acid and homocysteine levels. Serologic testing reveals antibodies against parietal cells (in ~90% of cases) and intrinsic factor (more specific, but less sensitive). Endoscopy with biopsy of the body/fundus confirms the diagnosis by showing atrophy and intestinal metaplasia, while sparing the antrum. Elevated serum gastrin is a characteristic finding.",
  treatment: "There is no treatment to reverse the gastric atrophy. Management focuses on lifelong parenteral (intramuscular) or high-dose oral vitamin B12 replacement to treat and prevent the complications of pernicious anemia. Iron supplementation may also be necessary. Patients require periodic endoscopic surveillance to screen for gastric adenocarcinoma and carcinoid tumors.",
  management: "Long-term surveillance is crucial due to the increased risk of malignancy. Neurologic symptoms of B12 deficiency may be irreversible if not treated promptly. Family members may also be at risk for autoimmune diseases.",
  notes: "Autoimmune destruction of parietal cells in the body/fundus, leading to achlorhydria, loss of intrinsic factor (causing pernicious anemia), and hypergastrinemia.",
  filters: {
    etiology: ["Autoimmune", "Parietal Cell Antibodies", "Intrinsic Factor Antibodies"],
    clinical: ["Pernicious Anemia", "Megaloblastic Anemia", "Neurologic Deficits", "Achlorhydria"],
    diagnosis: ["Low B12", "Parietal Cell Abs", "Endoscopy with Biopsy", "High Gastrin"],
    treatment: ["Vitamin B12 Replacement", "Endoscopic Surveillance"]
  }
}, 
{
  id: "gastro15",
  name: "Peptic Ulcer Disease (PUD)",
  etiology: ["H. pylori Infection", "NSAID Use", "Zollinger-Ellison Syndrome"],
  pathogenesis: "Peptic ulcers are chronic mucosal defects that penetrate the muscularis mucosae, resulting from an imbalance between mucosal defenses and damaging factors (acid, pepsin). H. pylori infection (most common cause) and NSAID use are the primary drivers. H. pylori induces inflammation and disrupts the mucosal barrier. NSAIDs inhibit prostaglandins, which reduces mucus, bicarbonate, and blood flow, making the mucosa vulnerable to acid injury. Duodenal ulcers are almost always caused by H. pylori or NSAIDs. Gastric ulcers can also be caused by these factors, but malignancy must be ruled out.",
  morphology: "Gross: Peptic ulcers are typically round, sharply demarcated ('punched-out') defects. The margins are level with the surrounding mucosa. The base is clean and smooth. They are most common in the proximal duodenum or the lesser curvature of the gastric antrum. Microscopic: The classic active ulcer shows four zones (from surface to deep): 1) Necrotic debris base, 2) A zone of acute inflammation (neutrophils), 3) Granulation tissue, and 4) Fibrous scar tissue.",
  clinicalFeatures: "The hallmark is burning epigastric pain. The timing with meals can differ: gastric ulcer pain often worsens with eating, while duodenal ulcer pain classically improves with eating but recurs 2-3 hours later and may cause nocturnal pain. Complications include bleeding (hematemesis/melena), perforation (leading to peritonitis and free air under the diaphragm), and gastric outlet obstruction.",
  diagnosis: "Upper endoscopy is the gold standard. It allows for direct visualization and enables biopsy to rule out malignancy (mandatory for all gastric ulcers) and to test for H. pylori. All patients with PUD should be tested for H. pylori.",
  treatment: "If H. pylori is present, eradication therapy is the cornerstone. For NSAID-induced ulcers, the NSAID should be discontinued. In all cases, acid suppression with a proton pump inhibitor (PPI) for 4-8 weeks is essential to promote healing. For bleeding ulcers, endoscopic therapy (clips, cautery) is performed.",
  management: "Focuses on ulcer healing and prevention of recurrence by addressing the underlying cause. After H. pylori treatment, eradication should be confirmed. For patients needing chronic NSAIDs, co-therapy with a PPI is recommended.",
  notes: "A 'punched-out' mucosal defect caused primarily by H. pylori or NSAIDs; pain from duodenal ulcers classically improves with meals, while gastric ulcer pain worsens.",
  filters: {
    etiology: ["H. pylori", "NSAIDs", "Acid", "Zollinger-Ellison"],
    clinical: ["Epigastric Pain", "GI Bleeding", "Nocturnal Pain", "Perforation"],
    diagnosis: ["Endoscopy", "Biopsy", "H. pylori Testing", "Punched-Out Ulcer"],
    treatment: ["PPIs", "H. pylori Eradication", "Discontinue NSAIDs", "Endoscopic Hemostasis"]
  }
},
{
  id: "gastro16",
  name: "Stress-Related Mucosal Injury",
  etiology: ["Severe Physiologic Stress", "Shock", "Sepsis", "Severe Burns (Curling's)", "Intracranial Injury (Cushing's)"],
  pathogenesis: "Stress-related mucosal injury refers to acute gastric mucosal defects that develop in patients with severe physiologic stress. The primary mechanism is splanchnic vasoconstriction, leading to reduced gastric blood flow and mucosal ischemia. This compromises the mucosal barrier, making it susceptible to acid-induced injury. Cushing's ulcers (associated with intracranial injury) are a specific type thought to be caused by direct vagal nerve stimulation, leading to gastric acid hypersecretion. Curling's ulcers are associated with severe burns and are due to hypovolemia and ischemia.",
  morphology: "Gross: Typically presents as multiple, small, shallow, well-demarcated erosions and ulcers, most commonly in the fundus and body of the stomach. The ulcers are often stained dark brown by acid-digested blood. Unlike chronic peptic ulcers, there is no significant scarring or thickening of blood vessels.",
  clinicalFeatures: "The most common clinical manifestation is upper gastrointestinal bleeding in a critically ill patient, which can range from occult blood to significant hematemesis. Nausea, vomiting, and epigastric pain can occur but are often masked by the patient's underlying severe illness.",
  diagnosis: "Diagnosis is usually made by upper endoscopy in a critically ill patient who develops GI bleeding. The presence of multiple superficial erosions and ulcers in the proximal stomach is characteristic.",
  treatment: "The primary approach is prophylaxis in high-risk ICU patients (e.g., on mechanical ventilation, with coagulopathy, history of GI bleed). Prophylaxis is achieved with proton pump inhibitors (PPIs) or H2-receptor antagonists. If bleeding occurs, treatment involves aggressive acid suppression with IV PPIs and supportive care. Endoscopic therapy may be required for significant bleeding.",
  management: "Focuses on prevention in at-risk populations. Management of the underlying critical illness is paramount to restoring adequate splanchnic perfusion.",
  notes: "Acute gastric erosions/ulcers due to ischemia from severe physiologic stress. Cushing's ulcer (intracranial injury) involves acid hypersecretion; Curling's ulcer (burns) involves hypovolemia.",
  filters: {
    etiology: ["Stress", "Ischemia", "Shock", "Burns", "Head Injury"],
    clinical: ["GI Bleeding", "Critically Ill Patient", "Hematemesis"],
    diagnosis: ["Endoscopy", "Multiple Shallow Ulcers"],
    treatment: ["Prophylactic PPIs", "IV PPIs", "Supportive Care"]
  }
},
{
  id: "gastro17",
  name: "Ménétrier Disease",
  etiology: ["Idiopathic", "Overproduction of TGF-α"],
  pathogenesis: "Ménétrier disease is a rare, acquired hypertrophic gastropathy. It is caused by excessive signaling of the epidermal growth factor receptor (EGFR) on gastric mucosal cells, driven by the overproduction of one of its ligands, transforming growth factor-alpha (TGF-α). This leads to massive foveolar (mucus-producing cell) hyperplasia and a decrease in the number of parietal and chief cells. The result is a protein-losing gastropathy due to exudation of protein-rich fluid from the hyperplastic, permeable mucosa, along with reduced acid production (hypochlorhydria).",
  morphology: "Gross: Characterized by giant, convoluted, cerebriform (brain-like) enlargement of the gastric rugal folds, primarily involving the body and fundus while sparing the antrum. The mucosa is often slimy due to excess mucus. Microscopic: The hallmark is massive foveolar hyperplasia with elongation and corkscrew-like tortuosity of the gastric pits. The lamina propria may be edematous with a sparse inflammatory infiltrate. There is a marked reduction in the number of parietal and chief cells (glandular atrophy).",
  clinicalFeatures: "The classic triad of symptoms includes epigastric pain, weight loss, and peripheral edema. The edema is a result of severe hypoalbuminemia from the protein-losing gastropathy. Nausea, vomiting, and anorexia are also common. Patients have an increased risk of developing gastric adenocarcinoma.",
  diagnosis: "Diagnosis is suspected based on clinical presentation and endoscopic findings of giant gastric folds. It is confirmed by full-thickness gastric biopsy (often requiring a surgical or deep snare biopsy) showing the characteristic massive foveolar hyperplasia and glandular atrophy. Lab tests reveal hypoalbuminemia and low serum protein.",
  treatment: "Supportive care includes a high-protein diet and albumin infusions. The primary medical therapy is Cetuximab, a monoclonal antibody that blocks EGFR, which can lead to significant clinical and histologic improvement. For refractory or severe cases, partial or total gastrectomy may be necessary.",
  management: "Patients require monitoring for nutritional status and for the development of gastric cancer through periodic endoscopic surveillance.",
  notes: "Caused by TGF-α overproduction leading to EGFR stimulation, resulting in giant cerebriform rugal folds, protein-losing gastropathy (hypoalbuminemia), and hypochlorhydria.",
  filters: {
    etiology: ["TGF-alpha", "EGFR Signaling", "Hypertrophic Gastropathy"],
    clinical: ["Protein-Losing Gastropathy", "Hypoalbuminemia", "Edema", "Giant Rugal Folds"],
    diagnosis: ["Endoscopy", "Full-Thickness Biopsy", "Foveolar Hyperplasia"],
    treatment: ["Cetuximab", "High-Protein Diet", "Gastrectomy"]
  }
},
{
  id: "gastro18",
  name: "Gastric Adenocarcinoma",
  etiology: ["H. pylori", "Chronic Gastritis", "Dietary Nitrosamines", "Smoking", "Genetic (CDH1, FAP)"],
  pathogenesis: "Gastric adenocarcinoma develops through a sequence of precursor lesions, often initiated by chronic inflammation. The most common pathway (intestinal-type) is chronic gastritis -> atrophy -> intestinal metaplasia -> dysplasia -> carcinoma. H. pylori is the strongest risk factor. Dietary factors like N-nitroso compounds and high salt intake also contribute. The diffuse-type is not associated with this sequence and is linked to germline mutations in the E-cadherin gene (CDH1), leading to loss of cell adhesion.",
  morphology: "Two main types: 1) Intestinal-type: Forms bulky, exophytic tumors or ulcerated masses, composed of glandular structures similar to colonic adenocarcinoma. It is more common in the antrum and lesser curvature. 2) Diffuse-type: Infiltrates the stomach wall as scattered, individual 'signet-ring' cells (mucin-filled cells with a peripheral nucleus), causing a desmoplastic reaction that thickens and stiffens the wall (linitis plastica or 'leather bottle' stomach). It is not associated with H. pylori as strongly and has a worse prognosis.",
  clinicalFeatures: "Early-stage gastric cancer is often asymptomatic. As it progresses, symptoms include dyspepsia, weight loss, abdominal pain, anorexia, and early satiety. Anemia from chronic occult bleeding is common. A left supraclavicular node (Virchow's node) or a periumbilical nodule (Sister Mary Joseph nodule) indicates metastatic disease. The diffuse type often presents later and more aggressively.",
  diagnosis: "Upper endoscopy with biopsy is the gold standard for diagnosis. At least 7-8 biopsies of the ulcer edge and base are needed to rule out cancer in a gastric ulcer. Staging is done with endoscopic ultrasound (EUS) to assess depth of invasion (T stage) and nodal status (N stage), and CT/PET scans for metastases.",
  treatment: "Surgical resection (gastrectomy) with lymph node dissection is the only curative treatment for localized disease. Perioperative (neoadjuvant and/or adjuvant) chemotherapy or chemoradiation is often used for stage II and III disease to improve survival. For metastatic or unresectable disease, palliative chemotherapy is the standard of care. Targeted therapies like Trastuzumab (for HER2-positive tumors) and Ramucirumab may be used.",
  management: "Prognosis is highly dependent on the stage at diagnosis. Screening in high-risk populations (e.g., in Japan and Korea) allows for detection of early gastric cancer with excellent prognosis. In Western countries, most patients present with advanced disease and have a poor prognosis.",
  notes: "Two types: Intestinal (glandular, associated with H. pylori and metaplasia) and Diffuse (signet-ring cells, linitis plastica, associated with CDH1 mutations).",
  filters: {
    etiology: ["H. pylori", "Intestinal Metaplasia", "Nitrosamines", "CDH1 Mutation"],
    clinical: ["Weight Loss", "Anemia", "Dyspepsia", "Virchow's Node", "Linitis Plastica"],
    diagnosis: ["Endoscopy with Biopsy", "EUS for Staging", "Signet Ring Cells"],
    treatment: ["Gastrectomy", "Chemotherapy", "Targeted Therapy", "Palliative Care"]
  }
},
{
  id: "gastro19",
  name: "Gastric Lymphoma (MALToma)",
  etiology: ["Chronic H. pylori Infection"],
  pathogenesis: "MALToma (Mucosa-Associated Lymphoid Tissue Lymphoma) is a low-grade B-cell lymphoma that arises from the MALT acquired in the stomach as a result of chronic inflammation, almost always due to H. pylori. The chronic antigenic stimulation by H. pylori drives the polyclonal proliferation of B-cells. Over time, genetic alterations, such as the t(11;18) translocation, can lead to antigen-independent, monoclonal proliferation of B-cells, resulting in lymphoma. The t(11;18) translocation creates a fusion protein (API2-MALT1) that activates NF-κB, promoting B-cell growth and survival.",
  morphology: "Gross: Endoscopic findings can be subtle, ranging from erosions and erythema to thickened folds or ulcerated masses. Microscopic: The hallmark is a dense, diffuse infiltrate of neoplastic lymphocytes (centrocyte-like cells) in the lamina propria. These cells characteristically invade and destroy gastric glands to form lymphoepithelial lesions. The neoplastic cells are CD20+ and CD43+.",
  clinicalFeatures: "Symptoms are often non-specific and mimic chronic gastritis or peptic ulcer disease, including dyspepsia, epigastric pain, nausea, and vomiting. Weight loss and bleeding can occur but are less common than in adenocarcinoma.",
  diagnosis: "Diagnosis is made by upper endoscopy with multiple biopsies. Histologic examination showing the characteristic lymphoepithelial lesions is key. Immunohistochemistry and flow cytometry confirm the B-cell lineage (CD20+) and clonality. Staging with endoscopic ultrasound (EUS) is important to assess the depth of invasion. All patients must be tested for H. pylori.",
  treatment: "For MALTomas that are localized to the stomach and associated with H. pylori (and do not have the t(11;18) translocation), the first-line treatment is H. pylori eradication therapy. This leads to complete remission of the lymphoma in about 75% of cases. For patients who do not respond, or who are H. pylori-negative or have the t(11;18) translocation, treatment involves moderate-dose radiation therapy. Chemotherapy (e.g., Rituximab) is reserved for disseminated disease.",
  management: "After H. pylori eradication, patients require close endoscopic and histologic follow-up to confirm remission, which can take over a year. Long-term surveillance is necessary due to a small risk of recurrence or transformation to a high-grade lymphoma.",
  notes: "A low-grade B-cell lymphoma strongly associated with chronic H. pylori infection; first-line treatment for localized disease is H. pylori eradication.",
  filters: {
    etiology: ["H. pylori", "Chronic Inflammation", "MALT", "t(11;18)"],
    clinical: ["Dyspepsia", "Epigastric Pain", "Non-specific Symptoms"],
    diagnosis: ["Endoscopy with Biopsy", "Lymphoepithelial Lesions", "CD20+", "EUS"],
    treatment: ["H. pylori Eradication", "Radiation Therapy", "Rituximab"]
  }
},
{
  id: "gastro20",
  name: "Gastrointestinal Stromal Tumor (GIST)",
  etiology: ["Gain-of-function Mutation in KIT or PDGFRA"],
  pathogenesis: "GISTs are mesenchymal neoplasms that arise from the Interstitial Cells of Cajal (ICC), the pacemaker cells of the GI tract. The vast majority of GISTs are driven by activating (gain-of-function) mutations in the gene encoding the KIT receptor tyrosine kinase (~80% of cases) or, less commonly, the Platelet-Derived Growth Factor Receptor Alpha (PDGFRA) gene (~10%). These mutations lead to constitutive, ligand-independent activation of the kinase, resulting in uncontrolled cell proliferation and survival.",
  morphology: "GISTs can occur anywhere in the GI tract but are most common in the stomach (~60%). Gross: They are typically solitary, well-circumscribed, fleshy masses arising from the muscularis propria. The overlying mucosa may be intact or ulcerated. Microscopic: Tumors are composed of either spindle cells arranged in fascicles (70%) or epithelioid cells with a more nested pattern (20%). Immunohistochemistry is definitive: tumors are positive for KIT (CD117) in 95% of cases and often for DOG1.",
  clinicalFeatures: "Symptoms depend on the tumor's size and location. Small GISTs are often asymptomatic and found incidentally. Larger tumors can cause abdominal pain, a palpable mass, or GI bleeding due to mucosal ulceration. Anemia from chronic blood loss is common.",
  diagnosis: "Diagnosis is suspected on imaging (CT or MRI) showing a well-circumscribed, enhancing mass arising from the bowel wall. Endoscopic ultrasound (EUS) is excellent for visualizing the tumor's origin from the muscularis propria and for obtaining a fine-needle aspiration (FNA) or biopsy. Definitive diagnosis requires histologic confirmation and positive staining for KIT (CD117). Mutational analysis for KIT and PDGFRA is standard practice as it predicts response to therapy.",
  treatment: "For localized, resectable GISTs, surgical resection is the primary treatment. The cornerstone of medical therapy for metastatic, unresectable, or high-risk resected GISTs is targeted therapy with tyrosine kinase inhibitors (TKIs). Imatinib (Gleevec), which blocks the ATP-binding site of KIT and PDGFRA, is the first-line agent and has revolutionized treatment. Sunitinib and Regorafenib are used for tumors that become resistant to Imatinib.",
  management: "Risk of recurrence or metastasis is stratified based on tumor size, mitotic rate, and location. Patients with high-risk resected GISTs are often given adjuvant Imatinib for at least 3 years. Patients with metastatic disease are on TKI therapy indefinitely.",
  notes: "The most common mesenchymal tumor of the GI tract, defined by gain-of-function mutations in KIT (CD117) or PDGFRA and treated effectively with tyrosine kinase inhibitors like Imatinib.",
  filters: {
    etiology: ["KIT Mutation", "PDGFRA Mutation", "Interstitial Cells of Cajal"],
    clinical: ["GI Bleeding", "Abdominal Mass", "Pain", "Asymptomatic"],
    diagnosis: ["EUS with FNA", "CD117 (KIT) Positive", "Spindle Cells", "Mutational Analysis"],
    treatment: ["Surgical Resection", "Imatinib", "Tyrosine Kinase Inhibitors"]
  }
},
{
  id: "gastro21",
  name: "Carcinoid Tumor (Stomach)",
  etiology: ["Hypergastrinemia (from AMAG or ZES)", "Sporadic"],
  pathogenesis: "Gastric carcinoid tumors (now better termed neuroendocrine tumors or NETs) are neoplasms of enterochromaffin-like (ECL) cells. There are three types: Type 1 (~75%): Associated with chronic atrophic gastritis (AMAG) and pernicious anemia. Achlorhydria leads to profound hypergastrinemia, which drives hyperplastic and then neoplastic growth of ECL cells. These are typically multiple, small, and indolent. Type 2 (~5%): Associated with Zollinger-Ellison syndrome (ZES) in the context of MEN1. Gastrinomas cause hypergastrinemia, leading to ECL cell hyperplasia and tumors. Type 3 (~20%): Sporadic, not associated with hypergastrinemia. These are typically solitary, larger, and more aggressive, with a higher potential for metastasis.",
  morphology: "Gross: Tumors are typically small, yellowish, polypoid lesions located in the body or fundus. They arise from the submucosa but can bulge into the lumen. Type 1 tumors are often multiple. Type 3 tumors are larger and more likely to be ulcerated and deeply invasive. Microscopic: Composed of uniform, monotonous cells with round-to-oval nuclei containing 'salt-and-pepper' chromatin. The cells are arranged in nests, trabeculae, or sheets. They stain positive for neuroendocrine markers like Synaptophysin and Chromogranin A.",
  clinicalFeatures: "Most gastric carcinoids, especially Type 1, are asymptomatic and discovered incidentally during endoscopy for other reasons (e.g., surveillance for AMAG). Larger or metastatic tumors (usually Type 3) can cause local symptoms like pain or bleeding. Carcinoid syndrome (flushing, diarrhea, bronchospasm) is very rare with gastric carcinoids because the hormones they produce are usually metabolized by the liver unless there are extensive liver metastases.",
  diagnosis: "Diagnosis is made by endoscopic biopsy. Lab tests are important for classification: high gastrin and low acid (achlorhydria) suggest Type 1; high gastrin and high acid suggest Type 2 (ZES); normal gastrin suggests Type 3. Serum Chromogranin A is a useful general marker for neuroendocrine tumors. Staging may involve CT/MRI and specialized nuclear imaging like a DOTATATE PET scan.",
  treatment: "Treatment depends on the type. Type 1: Small tumors (<1-2 cm) can be managed with endoscopic resection and surveillance. Antrectomy (surgical removal of the gastrin-producing antrum) can be curative by eliminating the hypergastrinemia stimulus. Type 2: Treatment is focused on resecting the primary gastrinoma. Type 3: These are treated aggressively with wide surgical resection (gastrectomy) and lymph node dissection due to their high metastatic potential. For metastatic disease, somatostatin analogs (e.g., Octreotide) and targeted therapies may be used.",
  management: "Long-term endoscopic surveillance is required for Type 1 and 2 tumors. Patients with metastatic disease require ongoing management by a multidisciplinary team.",
  notes: "A neuroendocrine tumor of ECL cells, most commonly (Type 1) driven by hypergastrinemia secondary to autoimmune atrophic gastritis (AMAG).",
  filters: {
    etiology: ["Hypergastrinemia", "Autoimmune Gastritis", "Zollinger-Ellison", "Sporadic"],
    clinical: ["Asymptomatic", "Incidental Finding", "Carcinoid Syndrome (rare)"],
    diagnosis: ["Endoscopy with Biopsy", "Chromogranin A", "Synaptophysin", "Serum Gastrin"],
    treatment: ["Endoscopic Resection", "Antrectomy", "Gastrectomy", "Somatostatin Analogs"]
  }
},

// III. Small Intestine and Appendix
{
  id: "gastro22",
  name: "Celiac Disease",
  etiology: ["Autoimmune", "Gluten Ingestion", "Genetic (HLA-DQ2/DQ8)"],
  pathogenesis: "Celiac disease is an immune-mediated enteropathy triggered by the ingestion of gluten in genetically predisposed individuals (positive for HLA-DQ2 or HLA-DQ8). When gluten is digested, a component called gliadin is deamidated by tissue transglutaminase (tTG) in the intestinal wall. This modified gliadin is then presented by antigen-presenting cells (via HLA-DQ2/DQ8) to CD4+ T-cells. The activated T-cells orchestrate an inflammatory response, producing cytokines that lead to the characteristic mucosal injury: villous atrophy, crypt hyperplasia, and increased intraepithelial lymphocytes. B-cells also produce antibodies against gliadin and tTG.",
  morphology: "The changes are most prominent in the distal duodenum and proximal jejunum, where gluten exposure is highest. Gross: Endoscopy may show scalloping of duodenal folds, fissures, and a mosaic pattern. Microscopic: The classic histologic triad is: 1) Villous atrophy (blunting or complete loss of villi), 2) Crypt hyperplasia (elongation of the crypts), and 3) Increased number of intraepithelial lymphocytes (IELs). The lamina propria shows an increased infiltrate of plasma cells and lymphocytes.",
  clinicalFeatures: "Presentation is highly variable. In children, it may present as classic malabsorption with diarrhea, steatorrhea, abdominal distention, and failure to thrive. In adults, GI symptoms may be more subtle (chronic diarrhea, bloating) or absent. Atypical presentations are common and include iron deficiency anemia (due to poor absorption), osteoporosis (due to vitamin D/calcium malabsorption), and dermatitis herpetiformis (an intensely pruritic papulovesicular rash).",
  diagnosis: "Initial screening is done with serologic tests for IgA anti-tissue transglutaminase (tTG) antibodies. IgA levels should be checked concurrently, as IgA deficiency can cause a false negative. For definitive diagnosis, an upper endoscopy with multiple duodenal biopsies is required to demonstrate the characteristic histologic findings of villous atrophy and crypt hyperplasia. Genetic testing for HLA-DQ2/DQ8 has a high negative predictive value (absence of these genes essentially rules out celiac disease).",
  treatment: "The only treatment is lifelong, strict adherence to a gluten-free diet (avoiding wheat, barley, and rye). This leads to resolution of symptoms and healing of the intestinal mucosa.",
  management: "Patients require education from a dietitian. Monitoring is done by assessing symptom improvement and normalization of serologic markers. There is an increased risk of malignancy, particularly T-cell lymphoma and small bowel adenocarcinoma, which is reduced with a strict gluten-free diet.",
  notes: "An autoimmune reaction to gluten in HLA-DQ2/DQ8 positive individuals, causing villous atrophy, crypt hyperplasia, and increased intraepithelial lymphocytes, primarily in the duodenum.",
  filters: {
    etiology: ["Gluten", "Autoimmune", "HLA-DQ2", "HLA-DQ8"],
    clinical: ["Malabsorption", "Diarrhea", "Steatorrhea", "Anemia", "Dermatitis Herpetiformis"],
    diagnosis: ["Anti-tTG Antibodies", "Endoscopy with Biopsy", "Villous Atrophy", "Crypt Hyperplasia"],
    treatment: ["Gluten-Free Diet"]
  }
},
{
  id: "gastro23",
  name: "Tropical Sprue",
  etiology: ["Infectious (presumed)", "Environmental", "Endemic to Tropics"],
  pathogenesis: "Tropical sprue is a malabsorption syndrome of unknown etiology that affects residents of or visitors to tropical regions. It is thought to be caused by chronic exposure to one or more infectious agents, leading to persistent intestinal inflammation and overgrowth of coliform bacteria in the small intestine. This chronic injury results in damage to the small bowel mucosa, causing villous atrophy and malabsorption that, unlike celiac disease, typically worsens along the length of the small intestine, leading to prominent folate and vitamin B12 deficiency.",
  morphology: "Histologic changes are similar to, but usually less severe than, celiac disease. Biopsies show partial villous atrophy (blunting), crypt hyperplasia, and an increased infiltrate of lymphocytes in the lamina propria. A key difference is that the injury is present throughout the small bowel, including the jejunum and ileum, whereas celiac disease is most severe in the duodenum.",
  clinicalFeatures: "Patients typically present with chronic diarrhea, steatorrhea, weight loss, and abdominal cramps, usually after visiting an endemic area. Because the entire small bowel is affected, malabsorption of multiple nutrients is common. Megaloblastic anemia due to deficiency of both folate (absorbed in the jejunum) and vitamin B12 (absorbed in the terminal ileum) is a characteristic feature.",
  diagnosis: "The diagnosis is one of exclusion, made in a patient with malabsorption who has lived in or traveled to a tropical region. Celiac disease and other infectious causes must be ruled out. Serology for celiac disease is negative. Small bowel biopsy shows non-specific villous atrophy. The diagnosis is supported by evidence of folate and/or B12 deficiency and is ultimately confirmed by the clinical response to antibiotic therapy.",
  treatment: "Treatment consists of broad-spectrum antibiotics (typically Tetracycline or Doxycycline) for an extended period (3-6 months) and nutritional supplementation, particularly with folic acid and vitamin B12.",
  management: "Most patients respond well to antibiotics and folate supplementation, with resolution of symptoms and mucosal healing.",
  notes: "A malabsorption syndrome in tropical regions, likely infectious, causing villous atrophy throughout the small bowel and characteristically leading to megaloblastic anemia from folate and B12 deficiency.",
  filters: {
    etiology: ["Infectious", "Tropical Exposure", "Bacterial Overgrowth"],
    clinical: ["Malabsorption", "Chronic Diarrhea", "Megaloblastic Anemia", "Folate/B12 Deficiency"],
    diagnosis: ["Exclusion", "Biopsy (Villous Atrophy)", "History of Travel"],
    treatment: ["Antibiotics (Tetracycline)", "Folic Acid", "Vitamin B12"]
  }
},
{
  id: "gastro24",
  name: "Lactose Intolerance",
  etiology: ["Lactase Deficiency (Primary or Secondary)"],
  pathogenesis: "Lactose intolerance is caused by a deficiency of the enzyme lactase, which is located in the brush border of small intestinal enterocytes. Lactase is required to break down lactose (a disaccharide in dairy products) into glucose and galactose for absorption. In lactase deficiency, undigested lactose remains in the intestinal lumen. This osmotically active sugar draws water into the bowel, causing osmotic diarrhea. Furthermore, colonic bacteria ferment the lactose, producing short-chain fatty acids and gases (hydrogen, carbon dioxide, methane), which lead to bloating, flatulence, and abdominal cramps.",
  morphology: "The small intestinal mucosa is morphologically normal. There is no inflammation or villous atrophy. The defect is purely biochemical.",
  clinicalFeatures: "Symptoms occur within hours of ingesting lactose-containing products (e.g., milk, cheese, ice cream). They include abdominal bloating, flatulence, cramping pain, and watery osmotic diarrhea. The severity of symptoms depends on the amount of lactose ingested and the degree of lactase deficiency. Primary (adult-type) lactase deficiency is very common, particularly in non-European populations, and involves a genetically programmed down-regulation of the lactase gene after childhood.",
  diagnosis: "Diagnosis is often made empirically based on symptoms improving with a lactose-free diet. The definitive diagnostic test is the hydrogen breath test. After ingesting a lactose load, an increase in breath hydrogen concentration (produced by bacterial fermentation of malabsorbed lactose) confirms the diagnosis.",
  treatment: "Treatment involves dietary modification: avoiding lactose-containing foods or reducing the amount consumed. Over-the-counter lactase enzyme supplements can be taken with dairy products to aid digestion. For many, fermented dairy products like yogurt and hard cheeses are better tolerated.",
  management: "Management is focused on dietary education and ensuring adequate calcium and vitamin D intake if dairy products are heavily restricted.",
  notes: "Caused by lactase enzyme deficiency, leading to osmotic diarrhea and gas production from bacterial fermentation of undigested lactose. Intestinal morphology is normal.",
  filters: {
    etiology: ["Lactase Deficiency", "Genetic", "Enzyme Deficiency"],
    clinical: ["Bloating", "Flatulence", "Osmotic Diarrhea", "Cramping"],
    diagnosis: ["Hydrogen Breath Test", "Dietary Elimination", "Symptom History"],
    treatment: ["Lactose Avoidance", "Lactase Supplements"]
  }
},
{
  id: "gastro25",
  name: "Whipple Disease",
  etiology: ["Infection with Tropheryma whipplei"],
  pathogenesis: "Whipple disease is a rare, systemic infectious disease caused by the gram-positive actinomycete, Tropheryma whipplei. The organism primarily infects the small intestine but can disseminate to multiple organs. The pathogenesis involves the infiltration of macrophages filled with bacteria into the lamina propria of the small intestine. These bacteria-laden macrophages obstruct lymphatic drainage, leading to malabsorption, particularly of fats (steatorrhea). The systemic nature of the disease is due to the dissemination of these infected macrophages to other sites like joints, the central nervous system, and the heart.",
  morphology: "The hallmark histologic finding on small bowel biopsy is the expansion of the lamina propria by a dense infiltrate of large, foamy macrophages. These macrophages are filled with small, rod-shaped bacilli that are positive on Periodic acid-Schiff (PAS) stain, making them appear magenta. These PAS-positive macrophages are the pathognomonic feature. Villous architecture is blunted or effaced.",
  clinicalFeatures: "The classic presentation is a middle-aged man with the tetrad of malabsorption (diarrhea, steatorrhea, weight loss), migratory arthralgias (joint pain), and neurologic and cardiac symptoms. Neurologic manifestations can include dementia, ophthalmoplegia, and myoclonus, and are often a late and poor prognostic sign. Other systemic signs include fever, lymphadenopathy, and hyperpigmentation.",
  diagnosis: "Diagnosis is established by small bowel endoscopy with biopsy showing the characteristic PAS-positive macrophages in the lamina propria. PCR for T. whipplei DNA on biopsy tissue or other affected fluids (e.g., CSF) can also confirm the diagnosis.",
  treatment: "Treatment requires a long course of antibiotics that can cross the blood-brain barrier to eradicate CNS infection. A typical regimen is initial intravenous ceftriaxone for 2-4 weeks, followed by oral trimethoprim-sulfamethoxazole for at least one year. Without treatment, the disease is fatal.",
  management: "Patients require long-term follow-up to monitor for relapse, especially neurologic relapse. Repeat biopsies may be performed to confirm clearance of the organism.",
  notes: "A systemic infection caused by Tropheryma whipplei, characterized by PAS-positive foamy macrophages in the small intestine lamina propria, leading to malabsorption and systemic symptoms (arthralgias, neurologic).",
  filters: {
    etiology: ["Tropheryma whipplei", "Infectious", "Bacterial"],
    clinical: ["Malabsorption", "Arthralgia", "Neurologic Symptoms", "Weight Loss", "Diarrhea"],
    diagnosis: ["Biopsy", "PAS-Positive Macrophages", "PCR"],
    treatment: ["Long-Term Antibiotics", "Ceftriaxone", "TMP-SMX"]
  }
},
 {
  id: "gastro26",
  name: "Bowel Obstruction",
  etiology: ["Adhesions (post-surgical)", "Hernia (incarcerated)", "Volvulus", "Intussusception", "Neoplasm"],
  pathogenesis: "Bowel obstruction is the mechanical blockage of the small or large intestine. The four most common causes in the small bowel are: 1) Adhesions: Fibrous bands of scar tissue that form after abdominal surgery and can trap or kink the bowel. 2) Hernias: Protrusion of a bowel loop through a defect in the abdominal wall; if trapped (incarcerated), it can obstruct and strangulate. 3) Volvulus: Twisting of a loop of bowel around its mesenteric attachment site, obstructing the lumen and blood supply. 4) Intussusception: Telescoping of a proximal segment of bowel into the adjacent distal segment.",
  morphology: "The bowel proximal to the obstruction becomes dilated with gas and fluid, while the distal segment collapses. The bowel wall becomes edematous and congested. If the blood supply is compromised (strangulation), the bowel becomes ischemic, turning dusky purple to black, and eventually undergoes transmural infarction and perforation.",
  clinicalFeatures: "Patients present with the cardinal symptoms of obstruction: colicky abdominal pain, nausea and vomiting (which may become feculent), abdominal distention, and obstipation (failure to pass stool or gas). On examination, high-pitched 'tinkling' bowel sounds may be heard early on, which later become absent. Peritoneal signs (rebound tenderness, guarding) suggest strangulation or perforation.",
  diagnosis: "Diagnosis is primarily made with imaging. Abdominal X-rays may show dilated loops of small bowel with air-fluid levels. A CT scan of the abdomen and pelvis is the diagnostic modality of choice, as it can confirm the presence of obstruction, identify the location and cause (the 'transition point'), and detect complications like ischemia or perforation.",
  treatment: "Initial management involves supportive care with IV fluids, nasogastric (NG) tube decompression to remove fluid and gas, and bowel rest (NPO). For a partial obstruction or one caused by adhesions, non-operative management may be successful. However, a complete obstruction, or any obstruction with signs of strangulation (fever, tachycardia, peritoneal signs), requires emergency surgical intervention to resect the non-viable bowel and relieve the obstruction.",
  management: "Post-operative care focuses on managing fluid balance and monitoring for the return of bowel function. The most common cause of small bowel obstruction in adults is post-surgical adhesions.",
  notes: "The four cardinal signs are colicky abdominal pain, vomiting, abdominal distention, and obstipation. Adhesions are the most common cause of small bowel obstruction.",
  filters: {
    etiology: ["Adhesions", "Hernia", "Volvulus", "Intussusception"],
    clinical: ["Colicky Pain", "Vomiting", "Distention", "Obstipation"],
    diagnosis: ["CT Scan", "Air-Fluid Levels", "Transition Point"],
    treatment: ["NG Decompression", "IV Fluids", "Emergency Surgery"]
  }
},
{
  id: "gastro27",
  name: "Ischemic Bowel Disease",
  etiology: ["Arterial Thrombosis/Embolism (e.g., from AFib)", "Venous Thrombosis", "Non-occlusive Ischemia (low flow state)", "Strangulation"],
  pathogenesis: "Ischemic bowel disease results from insufficient blood flow to the intestine, leading to hypoxic injury. It can be acute or chronic. Acute mesenteric ischemia is a surgical emergency, often caused by an embolism to the superior mesenteric artery (SMA), thrombosis of an atherosclerotic vessel, or a low-flow state (non-occlusive ischemia, NOMI) in critically ill patients. The resulting hypoxia first damages the superficial mucosa (most metabolically active) and can progress to full-thickness (transmural) infarction if blood flow is not restored. Transmural infarction leads to necrosis, loss of barrier function, bacterial translocation, sepsis, and perforation.",
  morphology: "The severity depends on the duration and degree of ischemia. Mucosal infarction: Necrosis is limited to the mucosa. Mural infarction: Involves mucosa and submucosa. Transmural infarction: A full-thickness coagulative necrosis. Grossly, the affected bowel segment is dusky, purple-to-black, and edematous. The demarcation between viable and non-viable bowel can be sharp. Microscopically, there is epithelial necrosis, edema, hemorrhage, and eventually a neutrophilic infiltrate.",
  clinicalFeatures: "The classic presentation of acute mesenteric ischemia is severe, acute abdominal pain that is strikingly out of proportion to the findings on physical examination (which may be benign initially). Nausea, vomiting, and diarrhea (which may become bloody) follow. As infarction progresses, peritoneal signs, sepsis, and shock develop. Chronic mesenteric ischemia presents as 'intestinal angina': dull, crampy postprandial abdominal pain that leads to a fear of eating ('food fear') and weight loss.",
  diagnosis: "A high index of suspicion is critical. The gold standard for diagnosing acute arterial ischemia is a CT angiogram (CTA) of the abdomen, which can show the occlusion or stenosis in the mesenteric vessels. Laboratory findings like a markedly elevated lactate level and leukocytosis are suggestive but non-specific and often late findings.",
  treatment: "Acute mesenteric ischemia requires emergency intervention. Treatment involves fluid resuscitation, broad-spectrum antibiotics, and urgent revascularization via angiography with thrombolysis/stenting or surgical embolectomy/bypass. Any non-viable, infarcted bowel must be surgically resected. NOMI is treated by correcting the underlying low-flow state. Chronic ischemia is treated with elective revascularization.",
  management: "Mortality for acute mesenteric ischemia is very high (>50%) because diagnosis is often delayed. Prompt recognition and intervention are key.",
  notes: "Classic presentation is severe abdominal pain out of proportion to physical exam findings. The gold standard for diagnosis is CT angiography.",
  filters: {
    etiology: ["SMA Embolism", "Thrombosis", "Low Flow State", "Ischemia"],
    clinical: ["Pain Out of Proportion", "Intestinal Angina", "Food Fear", "Bloody Diarrhea"],
    diagnosis: ["CT Angiography", "Elevated Lactate", "Thumbprinting (X-ray)"],
    treatment: ["Emergency Surgery", "Revascularization", "Bowel Resection"]
  }
},
{
  id: "gastro28",
  name: "Infectious Enterocolitis",
  etiology: ["Viral (Norovirus, Rotavirus)", "Bacterial (Salmonella, Campylobacter, Shigella, E. coli, C. diff)", "Protozoal (Giardia, Entamoeba)"],
  pathogenesis: "Infectious enterocolitis is intestinal inflammation caused by a microbial agent. The mechanisms of diarrhea vary: 1) Secretory Diarrhea: Caused by enterotoxins (e.g., Cholera, ETEC) that increase intestinal fluid secretion, leading to voluminous watery diarrhea without significant inflammation. 2) Inflammatory/Invasive Diarrhea: Caused by organisms that invade the intestinal wall (e.g., Salmonella, Campylobacter, Shigella) or produce cytotoxins (e.g., EHEC, C. difficile), leading to mucosal destruction, inflammation, and a dysenteric syndrome (fever, abdominal pain, bloody/mucoid diarrhea).",
  morphology: "Findings vary. Secretory diarrhea may show minimal histologic changes. Inflammatory colitis shows acute inflammation with neutrophils in the lamina propria and epithelium (cryptitis, crypt abscesses). Specific findings include pseudomembranes in C. difficile (fibrinopurulent exudate erupting from crypts) and flask-shaped ulcers in Entamoeba histolytica.",
  clinicalFeatures: "Presentation depends on the mechanism. Secretory diarrhea is typically watery, large-volume, and without blood or fever. Inflammatory diarrhea (dysentery) is characterized by fever, tenesmus, abdominal cramps, and frequent, small-volume stools containing blood and mucus. Norovirus is a common cause of gastroenteritis outbreaks (cruise ships, schools). Campylobacter is a common cause of bacterial diarrhea. C. difficile is associated with prior antibiotic use.",
  diagnosis: "Diagnosis is often clinical. Stool studies are indicated for severe, prolonged, or bloody diarrhea. These can include stool culture (for Salmonella, Shigella, Campylobacter), toxin assays (for C. difficile, EHEC), and ova and parasite examination. A stool white blood cell count can help differentiate inflammatory from non-inflammatory diarrhea.",
  treatment: "Most cases of viral and many bacterial enterocolitis are self-limited and require only supportive care with fluid and electrolyte replacement. Antibiotics are indicated for specific situations, such as severe disease, immunocompromised hosts, or certain pathogens (e.g., Shigella, Giardia). C. difficile is treated with oral Vancomycin or Fidaxomicin. Antidiarrheal agents should be avoided in inflammatory diarrhea as they can worsen the disease.",
  management: "Prevention through hand hygiene and proper food handling is key. Rehydration is the cornerstone of therapy, especially in children and the elderly.",
  notes: "Can be secretory (watery diarrhea, e.g., Cholera) or inflammatory (bloody diarrhea/dysentery, e.g., Shigella, Campylobacter). C. difficile is associated with antibiotic use and forms pseudomembranes.",
  filters: {
    etiology: ["Viral", "Bacterial", "Protozoal", "Toxin-mediated"],
    clinical: ["Diarrhea", "Dysentery", "Vomiting", "Abdominal Cramps"],
    diagnosis: ["Stool Culture", "Toxin Assay", "Ova and Parasites"],
    treatment: ["Supportive Care", "Rehydration", "Antibiotics", "Vancomycin"]
  }
},
{
  id: "gastro29",
  name: "Crohn Disease",
  etiology: ["Idiopathic", "Immune-mediated", "Genetic Predisposition (NOD2)", "Gut Microbiome Dysbiosis"],
  pathogenesis: "Crohn disease is a chronic, relapsing inflammatory bowel disease (IBD) resulting from an inappropriate and sustained immune response to gut microbes in a genetically susceptible host. Mutations in the NOD2 gene are strongly associated, impairing the innate immune response to bacterial products. This leads to a dysregulated adaptive immune response, dominated by Th1 and Th17 cells, which produce pro-inflammatory cytokines (TNF-α, IFN-γ). This chronic inflammation is transmural (affects the entire bowel wall), leading to deep ulcers, fibrosis, strictures, and fistulas.",
  morphology: "Can affect any part of the GI tract from mouth to anus ('gum to bum'), but most commonly involves the terminal ileum and colon. The inflammation is characterized by skip lesions (segments of diseased bowel interrupted by normal bowel). Gross: Early lesions are aphthous ulcers, which coalesce into long, serpentine or linear ulcers. The bowel wall is thickened and rubbery due to transmural edema and fibrosis. The mesentery is often thickened and 'creeps' over the serosal surface ('creeping fat'). Strictures are common. Microscopic: The inflammation is transmural, with lymphoid aggregates. The hallmark finding, present in ~50% of cases, is non-caseating granulomas. Crypt abscesses and architectural distortion are also seen.",
  clinicalFeatures: "Presentation is highly variable, with periods of active disease and remission. Common symptoms include intermittent, colicky right lower quadrant pain, non-bloody diarrhea, weight loss, and low-grade fever. Perianal disease (fistulas, abscesses, skin tags) is common. Extraintestinal manifestations include migratory polyarthritis, erythema nodosum, pyoderma gangrenosum, uveitis, and primary sclerosing cholangitis (more common in UC). Malabsorption and anemia are frequent.",
  diagnosis: "Diagnosis is based on a combination of clinical, endoscopic, radiologic, and histologic findings. Colonoscopy with biopsy is key, showing skip lesions, cobblestoning, and linear ulcers. Biopsies may show non-caseating granulomas. Capsule endoscopy or CT/MR enterography can visualize the small bowel. Serologic markers like ASCA (anti-Saccharomyces cerevisiae antibodies) are more common in Crohn's but are not diagnostic.",
  treatment: "Treatment is aimed at inducing and maintaining remission. For mild disease, budesonide or aminosalicylates (e.g., mesalamine) may be used. For moderate to severe disease, systemic corticosteroids are used for acute flares. Maintenance therapy relies on immunomodulators (e.g., Azathioprine, 6-MP) and biologic agents, particularly anti-TNF-α therapies (e.g., Infliximab, Adalimumab). Surgery is not curative and is reserved for complications like strictures, fistulas, or perforation.",
  management: "Crohn's is a chronic disease requiring lifelong management. Patients need monitoring for disease activity, nutritional deficiencies, and complications. There is an increased risk of colorectal cancer, requiring surveillance colonoscopy.",
  notes: "Characterized by transmural inflammation, skip lesions, and non-caseating granulomas. It can affect any part of the GI tract ('gum to bum'), with the terminal ileum being the most common site.",
  filters: {
    etiology: ["Immune-mediated", "Genetic (NOD2)", "IBD"],
    clinical: ["RLQ Pain", "Non-bloody Diarrhea", "Weight Loss", "Fistulas", "Skip Lesions"],
    diagnosis: ["Colonoscopy", "Biopsy", "Non-caseating Granulomas", "Transmural Inflammation"],
    treatment: ["Anti-TNF therapy", "Immunomodulators", "Corticosteroids", "Surgery for Complications"]
  }
},
{
  id: "gastro30",
  name: "Acute Appendicitis",
  etiology: ["Obstruction of the Appendiceal Lumen", "Fecalith", "Lymphoid Hyperplasia"],
  pathogenesis: "Acute appendicitis is acute inflammation of the appendix, almost always caused by obstruction of its lumen. The most common cause is a fecalith (a hard stool pellet) in adults, and lymphoid hyperplasia (often following a viral infection) in children and young adults. Obstruction leads to the continued secretion of mucus within a closed space, causing increased intraluminal pressure. This pressure compromises venous outflow, leading to congestion, ischemia, and subsequent bacterial overgrowth and invasion of the appendiceal wall. If untreated, this progresses to gangrene, perforation, and peritonitis.",
  morphology: "Gross: The appendix appears swollen, erythematous, and is covered by a fibrinous exudate. The lumen is filled with pus. Perforation leads to a contained abscess or generalized peritonitis. Microscopic: The diagnostic hallmark is neutrophilic infiltration of the muscularis propria. Mucosal ulceration, luminal exudate, and serosal inflammation are also present.",
  clinicalFeatures: "The classic presentation is periumbilical abdominal pain that migrates to the right lower quadrant (RLQ) over 12-24 hours. The pain becomes constant and is localized at McBurney's point (one-third of the distance from the anterior superior iliac spine to the umbilicus). This is typically associated with anorexia, nausea, and vomiting. Low-grade fever is common. On exam, there is tenderness, guarding, and rebound tenderness in the RLQ.",
  diagnosis: "Diagnosis is often clinical, especially with a classic presentation. The Alvarado score can aid in risk stratification. In equivocal cases, imaging is used to confirm the diagnosis and rule out other causes. A CT scan of the abdomen and pelvis is the most accurate imaging modality, showing a dilated, thick-walled appendix, periappendiceal fat stranding, and possibly a fecalith. Ultrasound is preferred in children and pregnant women.",
  treatment: "The standard treatment is prompt surgical removal of the appendix (appendectomy), which is curative. Laparoscopic appendectomy is the most common approach. Patients are given preoperative antibiotics, which are continued post-operatively if perforation has occurred.",
  management: "Prompt diagnosis and surgery are key to preventing perforation and its associated complications, such as abscess formation and sepsis.",
  notes: "The key histologic finding is neutrophils in the muscularis propria. The classic clinical sign is periumbilical pain migrating to the RLQ (McBurney's point).",
  filters: {
    etiology: ["Obstruction", "Fecalith", "Lymphoid Hyperplasia"],
    clinical: ["RLQ Pain", "Pain Migration", "Anorexia", "Fever", "McBurney's Point"],
    diagnosis: ["Clinical Exam", "CT Scan", "Ultrasound", "Leukocytosis"],
    treatment: ["Appendectomy", "Antibiotics"]
  }
},
{
  id: "gastro31",
  name: "Appendiceal Mucocele",
  etiology: ["Mucinous Neoplasm (e.g., Mucinous Cystadenoma)", "Obstruction"],
  pathogenesis: "An appendiceal mucocele is a descriptive term for the gross distention of the appendix by an accumulation of sterile, thick mucus. It is most often caused by a mucin-producing neoplasm of the appendix, ranging from a benign mucinous cystadenoma to a malignant mucinous cystadenocarcinoma. Less commonly, it can be caused by a non-neoplastic obstruction (like a fecalith) leading to mucus retention. The primary concern is the potential for rupture.",
  morphology: "Gross: The appendix is markedly dilated and tense, with a smooth outer surface. The lumen is filled with a large amount of gelatinous, glistening mucus. The underlying neoplasm may be visible. Microscopic: The wall may be thinned and fibrotic. The lining epithelium determines the underlying cause, ranging from benign flattened epithelium to the atypical cells of a low-grade appendiceal mucinous neoplasm (LAMN) or the frankly malignant cells of a mucinous adenocarcinoma.",
  clinicalFeatures: "Most mucoceles are asymptomatic and found incidentally on imaging or during surgery for other reasons. When symptomatic, they can present as chronic or intermittent right lower quadrant pain, a palpable mass, or mimic acute appendicitis if secondarily inflamed. A change in bowel habits or signs of obstruction can also occur.",
  diagnosis: "Diagnosis is typically made by imaging. Ultrasound shows a cystic, encapsulated mass in the location of the appendix. CT scan is more definitive, showing a well-circumscribed, fluid-filled, tubular structure arising from the cecum. The presence of calcification in the wall is suggestive. Colonoscopy may show a smooth bulge at the appendiceal orifice ('volcano sign').",
  treatment: "The treatment is surgical resection. A simple appendectomy is sufficient for benign mucoceles. However, because of the risk of malignancy and rupture, great care must be taken to avoid spilling the mucinous contents into the peritoneum. For large mucoceles or those suspicious for malignancy, a right hemicolectomy may be necessary to ensure complete removal and adequate margins.",
  management: "The primary goal of management is to prevent rupture. If a mucocele ruptures, the mucin-producing cells can implant throughout the peritoneal cavity, leading to a condition called pseudomyxoma peritonei, which is very difficult to treat.",
  notes: "A mucus-filled, dilated appendix, most often caused by a mucinous neoplasm. Rupture can lead to pseudomyxoma peritonei.",
  filters: {
    etiology: ["Mucinous Neoplasm", "LAMN", "Obstruction"],
    clinical: ["Asymptomatic", "Incidental Finding", "RLQ Pain", "Palpable Mass"],
    diagnosis: ["CT Scan", "Ultrasound", "Cystic Mass"],
    treatment: ["Appendectomy", "Right Hemicolectomy", "Avoid Rupture"]
  }
},
{
  id: "gastro32",
  name: "Appendiceal Neoplasms",
  etiology: ["Sporadic", "Mucinous Neoplasms", "Neuroendocrine (Carcinoid) Tumors"],
  pathogenesis: "The most common neoplasm of the appendix is a neuroendocrine tumor (NET), also known as a carcinoid tumor. These arise from subepithelial neuroendocrine cells. The second most common group are mucinous neoplasms, which range from benign adenomas to low-grade appendiceal mucinous neoplasms (LAMN) to invasive mucinous adenocarcinomas. These cause mucoceles and can lead to pseudomyxoma peritonei if they rupture. Conventional (non-mucinous) adenocarcinoma is rare.",
  morphology: "Carcinoid (NET): Typically a small (<1 cm), solid, yellow-tan, firm nodule located at the distal tip of the appendix. Microscopically, they show classic neuroendocrine features ('salt-and-pepper' chromatin, positive for synaptophysin/chromogranin). Mucinous Neoplasms: Cause mucocele formation with characteristic histologic features depending on their grade (see Appendiceal Mucocele).",
  clinicalFeatures: "Most appendiceal neoplasms are asymptomatic and found incidentally in appendectomy specimens removed for suspected appendicitis. Carcinoid tumors at the tip are almost always benign and incidental. Larger tumors or those at the base can cause obstruction and present as acute appendicitis. Mucinous neoplasms present as mucoceles. Carcinoid syndrome is extremely rare with appendiceal NETs because they are small and rarely metastasize to the liver.",
  diagnosis: "The diagnosis is almost always made post-operatively by the pathologist examining an appendectomy specimen. Occasionally, a large tumor may be identified on pre-operative imaging (CT/ultrasound).",
  treatment: "Treatment depends on the tumor type, size, and location. For carcinoid tumors <1-2 cm at the tip, a simple appendectomy is curative. For larger tumors, tumors at the base, or those with high-risk features, a right hemicolectomy is recommended to remove regional lymph nodes. For mucinous neoplasms, treatment ranges from simple appendectomy to right hemicolectomy, with the primary goal of complete excision without rupture.",
  management: "Prognosis is excellent for most incidental carcinoid tumors. The prognosis for mucinous neoplasms depends on the grade and whether rupture has occurred. Follow-up is based on the final pathology.",
  notes: "The most common appendiceal tumor is the carcinoid tumor (NET), typically a small, incidental finding at the tip. Mucinous neoplasms are the second most common.",
  filters: {
    etiology: ["Neuroendocrine", "Carcinoid", "Mucinous Neoplasm"],
    clinical: ["Asymptomatic", "Incidental Finding", "Acute Appendicitis"],
    diagnosis: ["Pathology of Appendectomy", "Incidentaloma"],
    treatment: ["Appendectomy", "Right Hemicolectomy"]
  }
},

// IV. Colon
{
  id: "gastro33",
  name: "Hirschsprung Disease",
  etiology: ["Congenital", "Failure of Neural Crest Cell Migration", "RET gene mutation"],
  pathogenesis: "Hirschsprung disease is a congenital disorder characterized by the absence of ganglion cells (both Meissner's submucosal and Auerbach's myenteric plexuses) in a segment of the distal colon. This results from a failure of neural crest cells to migrate caudally during embryogenesis. The aganglionic segment is unable to relax, leading to a functional obstruction. The colon proximal to the affected segment becomes progressively dilated with retained stool (megacolon). Mutations in the RET proto-oncogene are the most common genetic cause.",
  morphology: "The disease always involves the rectum and extends proximally for a variable distance (most are short-segment). Grossly, the affected aganglionic segment appears narrow and constricted, while the normally innervated proximal bowel is massively dilated (megacolon). There is a sharp transition between the narrow and dilated segments. Microscopic: The key diagnostic finding is the complete absence of ganglion cells in the submucosal and myenteric plexuses of the affected segment. Hypertrophied nerve trunks are often seen.",
  clinicalFeatures: "The cardinal symptom is failure to pass meconium within the first 24-48 hours of life. This is followed by signs of distal intestinal obstruction in the newborn, such as abdominal distention, bilious vomiting, and constipation. In milder, short-segment cases, it may present later in childhood with chronic constipation. A major complication is Hirschsprung-associated enterocolitis, a life-threatening diarrheal illness.",
  diagnosis: "Diagnosis is suspected in any neonate with failure to pass meconium. A contrast enema may show the narrow distal segment and the dilated proximal colon (transition zone). Anorectal manometry can show failure of the internal anal sphincter to relax. The gold standard for diagnosis is a rectal suction biopsy, which allows for histologic examination of the submucosa to confirm the absence of ganglion cells.",
  treatment: "The treatment is surgical. It involves a 'pull-through' procedure where the aganglionic segment is resected and the normal, ganglionic colon is pulled down and anastomosed to the anus.",
  management: "Most children have good long-term outcomes after surgery, but some may experience ongoing issues with constipation or incontinence.",
  notes: "Congenital absence of ganglion cells in the distal colon due to failed neural crest cell migration, leading to functional obstruction and failure to pass meconium in a newborn.",
  filters: {
    etiology: ["Congenital", "Neural Crest Migration Failure", "RET Mutation"],
    clinical: ["Failure to Pass Meconium", "Bilious Vomiting", "Abdominal Distention", "Megacolon"],
    diagnosis: ["Rectal Suction Biopsy", "Absence of Ganglion Cells", "Contrast Enema"],
    treatment: ["Surgical Pull-Through"]
  }
},
{
  id: "gastro34",
  name: "Diverticular Disease",
  etiology: ["Low-Fiber Diet", "Increased Intraluminal Pressure", "Age"],
  pathogenesis: "Diverticulosis is the presence of diverticula, which are small, flask-like outpouchings of the colonic mucosa and submucosa that herniate through the muscularis propria. They are 'false' diverticula as they do not involve all layers of the bowel wall. They are thought to form due to elevated intraluminal pressure, often from a low-fiber diet requiring straining during defecation. This pressure pushes the mucosa through weak points in the colonic wall where nutrient arteries (vasa recta) penetrate the muscularis. Diverticulitis occurs when a diverticulum becomes obstructed (e.g., by a fecalith), leading to microperforation, inflammation, and infection in the surrounding pericolic fat.",
  morphology: "Diverticula are most common in the sigmoid colon (~95% of cases). Gross: They appear as small, 5-10 mm outpouchings, often arranged in rows. In diverticulitis, the surrounding colonic wall is thickened and the pericolic fat is inflamed and indurated. An abscess may be present. Microscopic: The diverticulum wall consists of mucosa, submucosa, and serosa, but lacks a proper muscularis propria.",
  clinicalFeatures: "Diverticulosis is asymptomatic in ~80% of people. It can cause painless hematochezia (bright red blood per rectum) when an artery within a diverticulum erodes; this is the most common cause of lower GI bleeding in the elderly. Diverticulitis presents with steady, aching left lower quadrant (LLQ) abdominal pain, fever, and leukocytosis. It is sometimes called 'left-sided appendicitis'. Nausea and changes in bowel habits are common.",
  diagnosis: "Diverticulosis is often an incidental finding on colonoscopy or CT scan. The best imaging modality for diagnosing acute diverticulitis is a CT scan of the abdomen and pelvis with contrast, which will show segmental colonic wall thickening, pericolic fat stranding, and may reveal complications like an abscess or perforation. Colonoscopy is contraindicated during an acute diverticulitis episode due to the risk of perforation.",
  treatment: "Asymptomatic diverticulosis is treated with a high-fiber diet. Uncomplicated acute diverticulitis can often be managed on an outpatient basis with clear liquids and oral antibiotics. Complicated diverticulitis (e.g., with abscess, perforation, obstruction) requires hospitalization, IV antibiotics, and possibly percutaneous drainage of an abscess or emergency surgery (bowel resection).",
  management: "After an episode of diverticulitis resolves, a colonoscopy is recommended to rule out underlying malignancy. Elective surgical resection of the affected colon segment may be considered for patients with recurrent or severe episodes.",
  notes: "Diverticulosis: asymptomatic outpouchings, common cause of lower GI bleed. Diverticulitis: inflammation of a diverticulum, presents as LLQ pain and fever ('left-sided appendicitis').",
  filters: {
    etiology: ["Low-Fiber Diet", "Increased Pressure", "Age"],
    clinical: ["Asymptomatic", "Painless GI Bleed", "LLQ Pain", "Fever"],
    diagnosis: ["CT Scan", "Colonoscopy (contraindicated in acute)", "Fat Stranding"],
    treatment: ["High-Fiber Diet", "Antibiotics", "Bowel Resection"]
  }
},
{
  id: "gastro35",
  name: "Ulcerative Colitis",
  etiology: ["Idiopathic", "Immune-mediated", "Genetic Predisposition", "Gut Microbiome Dysbiosis"],
  pathogenesis: "Ulcerative Colitis (UC) is a chronic, relapsing inflammatory bowel disease (IBD) that causes diffuse mucosal inflammation limited to the colon. Like Crohn's, it results from a dysregulated immune response to gut flora in a genetically susceptible host. The inflammation is superficial, involving only the mucosa and submucosa. It is characterized by a Th2-mediated response and the production of autoantibodies like p-ANCA (perinuclear anti-neutrophil cytoplasmic antibody) is common, though their role is unclear.",
  morphology: "UC always involves the rectum (proctitis) and extends proximally in a continuous, circumferential fashion without skip lesions. The terminal ileum is spared ('backwash ileitis' is rare). Gross: The mucosa is erythematous, granular, and friable, with broad-based ulcers. Remnant islands of regenerating mucosa may bulge into the lumen, forming 'pseudopolyps'. In severe cases, toxic megacolon can occur, where inflammation extends to the muscularis propria, causing cessation of motility and massive colonic dilation. Microscopic: The inflammation is limited to the mucosa and submucosa. Key features include crypt abscesses (neutrophils filling crypts), crypt distortion (branching, irregular shapes), and a diffuse basal plasma cell infiltrate.",
  clinicalFeatures: "The hallmark symptom is bloody diarrhea, often with mucus. Other symptoms include tenesmus (rectal urgency), lower abdominal cramps, and frequent, small-volume stools. The disease follows a relapsing-remitting course. Extraintestinal manifestations are similar to Crohn's, but primary sclerosing cholangitis (PSC) has a particularly strong association with UC. The most feared complication is toxic megacolon, which presents with fever, tachycardia, severe pain, and marked colonic dilation on X-ray, carrying a high risk of perforation.",
  diagnosis: "Diagnosis is based on clinical symptoms and endoscopic findings. Colonoscopy reveals continuous, circumferential inflammation starting in the rectum, with loss of vascular markings, friability, and ulceration. Biopsies confirm the diagnosis by showing features of chronic mucosal injury like crypt distortion and crypt abscesses, with inflammation limited to the mucosa.",
  treatment: "Treatment depends on severity and extent. First-line therapy for mild-to-moderate disease is 5-aminosalicylic acid (5-ASA) preparations like mesalamine (topical or oral). Corticosteroids are used for acute flares. For moderate-to-severe or refractory disease, immunomodulators (Azathioprine) and biologic agents (anti-TNF, anti-integrin like Vedolizumab, JAK inhibitors like Tofacitinib) are used. Since the disease is limited to the colon, total proctocolectomy is curative and eliminates the risk of colon cancer.",
  management: "Patients with long-standing UC have a significantly increased risk of developing colorectal adenocarcinoma. Surveillance colonoscopy with multiple biopsies is recommended starting 8-10 years after diagnosis.",
  notes: "Characterized by continuous, circumferential, mucosal/submucosal inflammation starting in the rectum. Hallmark symptom is bloody diarrhea. Associated with p-ANCA and PSC. Colectomy is curative.",
  filters: {
    etiology: ["Immune-mediated", "IBD", "Genetic"],
    clinical: ["Bloody Diarrhea", "Tenesmus", "Continuous Inflammation", "Toxic Megacolon"],
    diagnosis: ["Colonoscopy", "Biopsy", "Crypt Abscesses", "Mucosal Inflammation"],
    treatment: ["5-ASA (Mesalamine)", "Corticosteroids", "Anti-TNF", "Colectomy"]
  }
},
{
  id: "gastro36",
  name: "Pseudomembranous Colitis",
  etiology: ["Clostridioides difficile (C. diff) Infection", "Antibiotic Use"],
  pathogenesis: "Pseudomembranous colitis is caused by the overgrowth of the spore-forming, gram-positive anaerobic bacterium C. difficile, almost always following a course of antibiotics (especially clindamycin, cephalosporins, fluoroquinolones) that disrupts the normal protective colonic flora. The pathogenic strains of C. diff produce two main exotoxins: Toxin A (an enterotoxin) and Toxin B (a cytotoxin). These toxins disrupt the epithelial cytoskeleton, leading to cell death, increased mucosal permeability, and a profound inflammatory response. This results in the formation of the characteristic pseudomembranes.",
  morphology: "Gross: Endoscopy reveals multiple, discrete to confluent, yellow-white plaques (pseudomembranes) adherent to the colonic mucosa. The underlying mucosa is erythematous and friable. Microscopic: The pathognomonic lesion is a pseudomembrane composed of an exudate of fibrin, mucin, and necrotic inflammatory cells (neutrophils) erupting from a single colonic crypt, resembling a mushroom or volcano.",
  clinicalFeatures: "The primary symptom is profuse, watery, foul-smelling diarrhea, which can be bloody in severe cases. Other symptoms include lower abdominal cramping, fever, and leukocytosis. The onset is typically 5-10 days after starting antibiotics but can occur weeks later. Severe complications include toxic megacolon, sepsis, and colonic perforation.",
  diagnosis: "Diagnosis is made by detecting C. difficile toxin or the toxin gene in a stool sample. The preferred method is a nucleic acid amplification test (NAAT) for the C. diff toxin B gene, which is highly sensitive and specific. Enzyme immunoassays (EIA) for toxins A and B are faster but less sensitive.",
  treatment: "The offending antibiotic should be discontinued if possible. The first-line treatment for an initial episode is oral Fidaxomicin or oral Vancomycin. Metronidazole is no longer a first-line agent. For severe, fulminant disease, high-dose oral Vancomycin, sometimes with IV Metronidazole, is used. Fecal microbiota transplantation (FMT) is a highly effective treatment for recurrent C. diff infection.",
  management: "Strict contact precautions (hand washing with soap and water, not alcohol-based sanitizers) are essential in healthcare settings to prevent spore transmission.",
  notes: "Caused by C. difficile toxins after antibiotic use. Characterized by volcano-like pseudomembranes of fibrin and neutrophils erupting from colonic crypts.",
  filters: {
    etiology: ["C. difficile", "Antibiotic-associated", "Toxin A/B"],
    clinical: ["Watery Diarrhea", "Fever", "Leukocytosis", "Abdominal Cramps"],
    diagnosis: ["Stool Toxin Assay", "NAAT", "Pseudomembranes on Endoscopy"],
    treatment: ["Oral Vancomycin", "Fidaxomicin", "Fecal Transplant"]
  }
},
{
  id: "gastro37",
  name: "Microscopic Colitis",
  etiology: ["Idiopathic", "Immune-mediated", "Possible drug association (NSAIDs, PPIs, SSRIs)"],
  pathogenesis: "Microscopic colitis is a common cause of chronic watery diarrhea, characterized by normal-appearing colonic mucosa on endoscopy but distinct histologic abnormalities on biopsy. It encompasses two main subtypes: Collagenous colitis and Lymphocytic colitis. The pathogenesis is poorly understood but is thought to be an immune-mediated inflammatory reaction to a luminal antigen in susceptible individuals. There is a strong association with other autoimmune diseases (e.g., celiac disease, thyroiditis) and certain medications, particularly NSAIDs.",
  morphology: "Gross (Endoscopic): The colonic mucosa appears entirely normal, which is a key feature. Diagnosis relies solely on biopsy. Microscopic: Both subtypes show increased intraepithelial lymphocytes (IELs) and a chronic inflammatory infiltrate in the lamina propria. The distinguishing features are: 1) Collagenous colitis: A thickened subepithelial collagen band (>10 micrometers). 2) Lymphocytic colitis: A significantly higher number of IELs (>20 per 100 epithelial cells) without the thickened collagen band.",
  clinicalFeatures: "The hallmark symptom is chronic, non-bloody, watery diarrhea, which is often secretory in nature and can be profuse and debilitating. Abdominal cramping, urgency, and nocturnal diarrhea are common. The course is typically relapsing-remitting or chronic. It predominantly affects middle-aged to elderly women.",
  diagnosis: "The diagnosis should be suspected in any patient with chronic watery diarrhea and a normal colonoscopy. The diagnosis is confirmed by histologic examination of random biopsies taken from a normal-appearing colon. It is crucial for the endoscopist to take biopsies even if the mucosa looks normal.",
  treatment: "The first step is to stop any potentially offending medications (e.g., NSAIDs). The most effective treatment for inducing remission is oral Budesonide, a corticosteroid with high first-pass metabolism that minimizes systemic side effects. Antidiarrheal agents like loperamide can be used for symptomatic relief. For refractory cases, immunomodulators like azathioprine may be considered.",
  management: "Management focuses on controlling the chronic diarrhea. The condition does not increase the risk of colorectal cancer and does not typically lead to severe structural complications.",
  notes: "A cause of chronic watery diarrhea with a normal colonoscopy; diagnosis is made by biopsy showing either a thickened subepithelial collagen layer (collagenous) or increased intraepithelial lymphocytes (lymphocytic).",
  filters: {
    etiology: ["Idiopathic", "Immune-mediated", "Drug-induced"],
    clinical: ["Chronic Watery Diarrhea", "Non-bloody", "Nocturnal Diarrhea"],
    diagnosis: ["Normal Colonoscopy", "Biopsy", "Thick Collagen Band", "Intraepithelial Lymphocytes"],
    treatment: ["Budesonide", "Loperamide", "Stop Offending Drugs"]
  }
},
{
  id: "gastro38",
  name: "Colonic Polyps (Non-Neoplastic)",
  etiology: ["Hyperplastic", "Inflammatory", "Hamartomatous (e.g., Peutz-Jeghers, Juvenile)"],
  pathogenesis: "Non-neoplastic polyps have no or very low malignant potential. 1) Hyperplastic Polyps: The most common type (~90% of all polyps). They result from delayed shedding of surface epithelial cells, leading to a 'piling up' of mature goblet and absorptive cells. They are benign. 2) Inflammatory Polyps: Formed by cycles of mucosal injury and regeneration, as seen in IBD. They are composed of inflamed, regenerating mucosa and are not neoplastic. 3) Hamartomatous Polyps: Disorganized but benign growths of tissue elements native to the colon. They are associated with genetic syndromes like Peutz-Jeghers syndrome (arborizing smooth muscle) and Juvenile Polyposis (dilated cystic glands).",
  morphology: "Hyperplastic Polyps: Typically small (<5 mm), smooth, sessile nodules, most common in the rectosigmoid colon. Microscopically, they have serrated ('sawtooth') architecture in the upper portion of the crypts, with mature goblet cells. Inflammatory Polyps: Variable shape, representing islands of inflamed but regenerating mucosa (also known as pseudopolyps in IBD). Hamartomatous Polyps: Juvenile polyps are reddish, rounded lesions with cystic glands filled with mucin. Peutz-Jeghers polyps have a characteristic arborizing (tree-like) network of smooth muscle extending into the polyp.",
  clinicalFeatures: "Most non-neoplastic polyps are asymptomatic and found incidentally on colonoscopy. Larger polyps can occasionally cause bleeding.",
  diagnosis: "Diagnosis is made by colonoscopy and histologic examination of the removed polyp.",
  treatment: "Small hyperplastic polyps in the rectosigmoid may not require removal. However, it can be difficult to distinguish them from sessile serrated polyps (which are premalignant) endoscopically, so most polyps are removed ('polypectomy') for histologic confirmation.",
  management: "For isolated non-neoplastic polyps, no special surveillance is needed beyond standard colorectal cancer screening guidelines. Patients with hamartomatous polyp syndromes require specialized surveillance protocols.",
  notes: "Hyperplastic polyps are the most common type of colonic polyp and are benign, showing a serrated architecture limited to the upper crypts.",
  filters: {
    etiology: ["Hyperplastic", "Inflammatory", "Hamartomatous"],
    clinical: ["Asymptomatic", "Incidental Finding"],
    diagnosis: ["Colonoscopy", "Biopsy", "Histology"],
    treatment: ["Polypectomy", "Observation"]
  }
},
{
  id: "gastro39",
  name: "Colonic Polyps (Neoplastic - Adenoma)",
  etiology: ["Sporadic", "Genetic (APC gene mutation)"],
  pathogenesis: "Adenomatous polyps (adenomas) are benign neoplasms that are the direct precursors to most colorectal adenocarcinomas. They arise as a result of epithelial proliferative dysplasia. The development of an adenoma is the key step in the 'adenoma-carcinoma sequence'. This pathway is most often initiated by a 'first hit' mutation in the APC tumor suppressor gene. Subsequent mutations in other genes like KRAS and TP53 drive the progression from a small adenoma to a larger, more dysplastic lesion, and finally to invasive carcinoma.",
  morphology: "Adenomas are characterized by the presence of cytologic dysplasia (enlarged, hyperchromatic, elongated nuclei). They are classified by their architecture: 1) Tubular Adenomas: The most common (~75%). They are composed of small, rounded or tubular glands. They are often small and pedunculated. 2) Villous Adenomas: The least common (~10%). They are covered by long, slender, finger-like villi. They are often large, sessile, and have a higher risk of containing high-grade dysplasia or carcinoma. 3) Tubulovillous Adenomas: A mixture of tubular and villous elements.",
  clinicalFeatures: "Most adenomas are asymptomatic. Larger adenomas can cause occult bleeding, leading to iron deficiency anemia, or frank hematochezia. Large villous adenomas can rarely cause a secretory diarrhea leading to hypokalemia.",
  diagnosis: "Adenomas are detected and removed during colonoscopy. The risk of cancer in an adenoma is related to three features: size (>1 cm), histologic architecture (villous features), and severity of dysplasia (high-grade dysplasia).",
  treatment: "The treatment is complete removal of the adenoma (polypectomy) during colonoscopy. This is the cornerstone of colorectal cancer prevention.",
  management: "After polypectomy, patients require surveillance colonoscopy at shortened intervals (typically 3-5 years, depending on the number, size, and histology of the removed polyps) to detect new or missed polyps.",
  notes: "The precursor lesion for most colorectal cancers, arising from the adenoma-carcinoma sequence initiated by APC mutation. Malignant risk is highest in large, sessile, villous adenomas with high-grade dysplasia.",
  filters: {
    etiology: ["APC Mutation", "Neoplastic", "Dysplasia"],
    clinical: ["Asymptomatic", "Occult Bleeding", "Anemia"],
    diagnosis: ["Colonoscopy", "Biopsy", "Dysplasia"],
    treatment: ["Polypectomy", "Surveillance Colonoscopy"]
  }
},
{
  id: "gastro40",
  name: "Colorectal Carcinoma",
  etiology: ["Sporadic", "Familial Syndromes (FAP, Lynch)", "IBD", "Dietary Factors"],
  pathogenesis: "Most colorectal cancers (CRCs) arise from pre-existing adenomatous polyps via the chromosomal instability pathway (adenoma-carcinoma sequence), involving sequential mutations in APC, KRAS, and TP53. A second major pathway is the microsatellite instability (MSI) pathway, which underlies Lynch syndrome and ~15% of sporadic CRCs. This pathway is caused by defects in DNA mismatch repair (MMR) genes (e.g., MSH2, MLH1), leading to the accumulation of mutations in short, repetitive DNA sequences (microsatellites).",
  morphology: "Tumors in the proximal (right) colon tend to be large, exophytic, polypoid masses that rarely cause obstruction but often bleed, leading to iron deficiency anemia. Tumors in the distal (left) colon tend to be annular, constricting lesions that infiltrate the bowel wall, causing a classic 'apple-core' or 'napkin-ring' appearance on imaging and leading to changes in bowel habits, obstruction, and hematochezia.",
  clinicalFeatures: "Symptoms depend on location. Right-sided cancers often present with fatigue, weakness, and iron deficiency anemia from occult blood loss. Left-sided cancers are more likely to present with overt rectal bleeding, a change in bowel habits (e.g., decreased stool caliber), and signs of obstruction. Rectal cancers can cause tenesmus. Weight loss is a late sign.",
  diagnosis: "Colonoscopy with biopsy is the gold standard for diagnosis. A carcinoembryonic antigen (CEA) level is checked as a baseline tumor marker for monitoring, not for screening. Staging is performed with CT scans of the chest, abdomen, and pelvis to look for metastatic disease (most commonly to the liver and lungs).",
  treatment: "The primary treatment for localized colon cancer (stages I-III) is surgical resection of the tumor-bearing segment of colon and regional lymph nodes. Adjuvant chemotherapy is given for stage III and high-risk stage II disease to reduce the risk of recurrence. For rectal cancer, neoadjuvant (preoperative) chemoradiation is often used to shrink the tumor and reduce local recurrence rates. For metastatic (stage IV) disease, palliative chemotherapy and biologic agents (e.g., anti-VEGF like Bevacizumab, anti-EGFR like Cetuximab for RAS wild-type tumors) are the mainstays of treatment.",
  management: "Screening for CRC with colonoscopy, starting at age 45 for average-risk individuals, is critical for detecting and removing precursor adenomas and for finding cancer at an early, curable stage.",
  notes: "Right-sided tumors present with iron deficiency anemia; left-sided tumors present with obstruction and changes in bowel habits ('apple-core' lesion). Arises from two main pathways: APC/adenoma-carcinoma sequence and the microsatellite instability pathway.",
  filters: {
    etiology: ["Adenoma-Carcinoma Sequence", "Microsatellite Instability", "FAP", "Lynch Syndrome"],
    clinical: ["Iron Deficiency Anemia", "Change in Bowel Habits", "Rectal Bleeding", "Obstruction"],
    diagnosis: ["Colonoscopy with Biopsy", "CEA", "CT for Staging"],
    treatment: ["Surgical Resection", "Chemotherapy", "Biologic Agents"]
  }
},
{
  id: "gastro41",
  name: "Familial Adenomatous Polyposis (FAP)",
  etiology: ["Autosomal Dominant", "Germline mutation in APC gene"],
  pathogenesis: "FAP is an autosomal dominant disorder caused by a germline mutation in the adenomatous polyposis coli (APC) gene on chromosome 5. APC is a tumor suppressor gene. Individuals inherit one mutated copy ('first hit'). The development of thousands of adenomas occurs when the second, normal copy of the APC gene is lost somatically ('second hit') in countless individual colonic epithelial cells. This initiates the adenoma-carcinoma sequence throughout the colon.",
  morphology: "The defining feature is the presence of at least 100, and typically thousands, of adenomatous polyps carpeting the mucosal surface of the colon and rectum. These polyps begin to appear in adolescence. Histologically, they are tubular or tubulovillous adenomas.",
  clinicalFeatures: "If left untreated, the risk of developing colorectal adenocarcinoma is nearly 100%, usually by age 40. Patients may be asymptomatic or have rectal bleeding or diarrhea. FAP is also associated with extra-colonic manifestations, including congenital hypertrophy of the retinal pigment epithelium (CHRPE), osteomas of the skull or mandible, desmoid tumors (aggressive fibromatosis), and an increased risk of other cancers (e.g., duodenal, thyroid, pancreas). Gardner syndrome and Turcot syndrome are variants of FAP with prominent extra-colonic features.",
  diagnosis: "Diagnosis is made by colonoscopy showing the characteristic profusion of polyps. Genetic testing for a germline APC mutation confirms the diagnosis and allows for screening of at-risk family members.",
  treatment: "Because the cancer risk is nearly 100%, the standard treatment is prophylactic proctocolectomy (surgical removal of the entire colon and rectum), typically performed in the late teens or early twenties. Patients also require lifelong upper endoscopy surveillance for duodenal adenomas.",
  management: "First-degree relatives of an affected individual should undergo genetic counseling and testing. If positive, they should begin annual colonoscopy screening starting at age 10-12.",
  notes: "Autosomal dominant inheritance of a germline APC mutation, leading to thousands of colonic adenomas and a near 100% lifetime risk of colorectal cancer if not treated with prophylactic colectomy.",
  filters: {
    etiology: ["APC Gene Mutation", "Autosomal Dominant", "Germline Mutation"],
    clinical: ["Hundreds of Polyps", "100% Cancer Risk", "Desmoid Tumors", "Osteomas"],
    diagnosis: ["Colonoscopy", "Genetic Testing"],
    treatment: ["Prophylactic Colectomy", "Upper Endoscopy Surveillance"]
  }
},
{
  id: "gastro42",
  name: "Lynch Syndrome (HNPCC)",
  etiology: ["Autosomal Dominant", "Germline mutation in DNA Mismatch Repair (MMR) genes"],
  pathogenesis: "Lynch syndrome, also known as Hereditary Non-Polyposis Colorectal Cancer (HNPCC), is an autosomal dominant disorder caused by a germline mutation in one of the DNA mismatch repair (MMR) genes (most commonly MLH1, MSH2, MSH6, or PMS2). These genes are responsible for correcting errors during DNA replication. A germline mutation ('first hit') followed by a somatic loss of the second allele leads to a defective MMR system. This results in microsatellite instability (MSI), where errors accumulate in repetitive DNA sequences, accelerating the mutation rate in other genes (like TGF-β receptor II) and promoting carcinogenesis.",
  morphology: "Unlike FAP, patients with Lynch syndrome develop only a few adenomas, but these polyps progress to cancer much more rapidly than sporadic adenomas. The resulting tumors are often located in the right colon, are poorly differentiated, and have a mucinous histology with a prominent tumor-infiltrating lymphocyte response.",
  clinicalFeatures: "Lynch syndrome is the most common cause of inherited colorectal cancer. It is characterized by the development of colorectal cancer at a young age (average ~45 years). It also confers a significantly increased lifetime risk for other cancers, most notably endometrial cancer in women, as well as ovarian, stomach, small bowel, and urothelial cancers.",
  diagnosis: "Suspicion is based on clinical criteria (Amsterdam criteria or revised Bethesda guidelines) which consider family history and age of cancer onset. Tumor tissue from an affected individual is tested for microsatellite instability (MSI-H) or loss of MMR protein expression by immunohistochemistry (IHC). If the tumor is MSI-high or shows loss of an MMR protein, germline genetic testing for mutations in the MMR genes is performed to confirm the diagnosis.",
  treatment: "For a patient with Lynch syndrome who develops colon cancer, the recommended surgery is often a total abdominal colectomy with ileorectal anastomosis (rather than a segmental resection) due to the very high risk of developing a second, metachronous colon cancer. Women require screening for endometrial and ovarian cancer and may consider prophylactic hysterectomy and oophorectomy.",
  management: "Affected individuals and at-risk family members require intensive cancer surveillance. This includes colonoscopy every 1-2 years starting at age 20-25, as well as screening for extra-colonic cancers.",
  notes: "Autosomal dominant inheritance of a germline mutation in a DNA mismatch repair (MMR) gene, leading to microsatellite instability (MSI) and a high lifetime risk of early-onset colorectal and endometrial cancer.",
  filters: {
    etiology: ["MMR Gene Mutation", "Autosomal Dominant", "Microsatellite Instability"],
    clinical: ["Early Onset CRC", "Endometrial Cancer Risk", "Right-Sided Colon Cancer"],
    diagnosis: ["MSI/IHC Testing", "Genetic Testing", "Amsterdam Criteria"],
    treatment: ["Total Colectomy", "Cancer Surveillance"]
  }
},
{
  id: "gastro43",
  name: "Angiodysplasia",
  etiology: ["Acquired", "Degenerative", "Age-related"],
  pathogenesis: "Angiodysplasia refers to acquired, degenerative vascular malformations of the colon. They are not congenital. The pathogenesis is thought to involve chronic, intermittent, low-grade obstruction of submucosal veins as they penetrate the muscularis propria. Over many years, this obstruction leads to dilation and tortuosity of the overlying submucosal and mucosal venules and capillaries. These dilated, thin-walled vessels are fragile and prone to rupture, causing bleeding.",
  morphology: "Gross (Endoscopic): Appears as a small (usually <5 mm), flat or slightly raised, bright red, fern-like or starburst-like vascular lesion. They are most common in the cecum and right colon. Microscopic: Characterized by dilated, thin-walled, ectatic nests of venules and capillaries in the mucosa and submucosa.",
  clinicalFeatures: "Angiodysplasia is a common cause of lower gastrointestinal bleeding, particularly in the elderly. The bleeding is typically chronic, low-grade, and occult, leading to iron deficiency anemia. It can also present as recurrent episodes of painless hematochezia. The bleeding is venous in origin and usually stops spontaneously, but often recurs.",
  diagnosis: "Diagnosis is made by colonoscopy, which allows for direct visualization of the characteristic vascular lesion. In cases of active bleeding where colonoscopy is non-diagnostic, a tagged red blood cell scan or angiography may be used to localize the bleeding site.",
  treatment: "Asymptomatic, non-bleeding angiodysplasia found incidentally does not require treatment. For lesions that are bleeding or presumed to be the cause of anemia, the treatment is endoscopic ablation, most commonly using argon plasma coagulation (APC) to cauterize the abnormal vessels. For severe or refractory bleeding, angiographic embolization or, rarely, surgical resection (right hemicolectomy) may be necessary.",
  management: "Patients are often managed with iron supplementation for anemia. Recurrence of bleeding is common even after endoscopic treatment.",
  notes: "Acquired, degenerative, dilated vascular lesions most common in the right colon of the elderly. A common cause of chronic, occult lower GI bleeding and iron deficiency anemia.",
  filters: {
    etiology: ["Acquired", "Degenerative", "Vascular"],
    clinical: ["Lower GI Bleed", "Iron Deficiency Anemia", "Painless Hematochezia", "Elderly"],
    diagnosis: ["Colonoscopy", "Vascular Ectasia"],
    treatment: ["Argon Plasma Coagulation (APC)", "Iron Supplementation", "Hemicolectomy"]
  }
},
{
  id: "gastro44",
  name: "Ischemic Colitis",
  etiology: ["Hypoperfusion", "Low Flow State", "Atherosclerosis"],
  pathogenesis: "Ischemic colitis is the most common form of ischemic bowel disease and typically results from a transient episode of non-occlusive hypoperfusion to the colon. Unlike acute mesenteric ischemia of the small bowel, it is rarely caused by an acute arterial occlusion. It occurs when systemic blood flow is reduced (e.g., due to shock, heart failure, dehydration) in the setting of underlying atherosclerosis. The injury is most common in 'watershed' areas of the colon, which are regions at the boundary of two arterial territories and are thus most vulnerable to hypoperfusion. The most common site is the splenic flexure (watershed between SMA and IMA territories).",
  morphology: "The injury is typically mucosal or mural, and transmural infarction is uncommon. Gross: The mucosa is hemorrhagic and edematous. Linear ulceration ('single stripe sign') can be seen. Microscopic: There is superficial necrosis of the surface epithelium and hemorrhage into the lamina propria. A key feature is the preservation of the crypts, which allows for regeneration. In chronic cases, fibrosis can lead to stricture formation.",
  clinicalFeatures: "The classic presentation is the rapid onset of mild, crampy, left-sided abdominal pain, followed by rectal bleeding or bloody diarrhea within 24 hours. The severity is generally much milder than that of acute small bowel ischemia.",
  diagnosis: "Diagnosis is suspected based on the clinical presentation in an at-risk patient (elderly, with vascular disease). A CT scan of the abdomen may show segmental thickening of the colonic wall ('thumbprinting') and pericolic fat stranding. Colonoscopy is the most sensitive test, revealing a segmental pattern of hemorrhagic, edematous, and ulcerated mucosa, typically sparing the rectum. Biopsies confirm the ischemic injury.",
  treatment: "The vast majority of cases are transient and resolve with supportive care alone. Treatment consists of bowel rest, IV fluids, and observation. Broad-spectrum antibiotics may be given to prevent bacterial translocation. Surgery is rarely needed and is reserved only for the small percentage of patients who develop complications like transmural necrosis, perforation, or fulminant colitis.",
  management: "The underlying cause of hypoperfusion should be addressed. Most patients recover fully within 1-2 weeks. A follow-up colonoscopy may be done to document healing and rule out chronic stricture.",
  notes: "Caused by transient hypoperfusion, most commonly affecting watershed areas like the splenic flexure. Presents with rapid onset of mild abdominal pain followed by bloody diarrhea.",
  filters: {
    etiology: ["Hypoperfusion", "Low Flow State", "Watershed Area"],
    clinical: ["Crampy Abdominal Pain", "Bloody Diarrhea", "Left-Sided Pain"],
    diagnosis: ["Colonoscopy", "CT Scan", "Thumbprinting", "Splenic Flexure"],
    treatment: ["Supportive Care", "IV Fluids", "Bowel Rest"]
  }
},
// V. Liver
{
  id: "gastro45",
  name: "Acute Liver Failure",
  etiology: ["Acetaminophen Overdose", "Viral Hepatitis (A, B)", "Autoimmune Hepatitis", "Drug-Induced Liver Injury (DILI)", "Ischemic Hepatopathy"],
  pathogenesis: "Acute liver failure (ALF) is defined as the development of severe acute liver injury with encephalopathy and an impaired synthetic function (INR ≥1.5) in a patient without pre-existing cirrhosis or liver disease. It results from massive necrosis of hepatocytes, overwhelming the liver's regenerative capacity. The most common cause in the US is acetaminophen toxicity, which depletes glutathione stores, leading to the accumulation of a toxic metabolite (NAPQI) that causes centrilobular necrosis. In other causes, massive hepatocyte death is often immune-mediated (viral, autoimmune) or due to direct toxicity.",
  morphology: "Gross: The liver can be normal-sized or shrunken, with a soft, flabby consistency and a wrinkled capsule. The cut surface shows mottled areas of red (hemorrhage), yellow (necrosis), and green (bile staining). Microscopic: The hallmark is massive hepatic necrosis, often involving entire lobules (panacinar necrosis) or bridging between portal tracts and central veins (bridging necrosis). There is a variable inflammatory infiltrate. In survivors, evidence of regeneration (ductular reaction, hepatocyte proliferation) may be seen.",
  clinicalFeatures: "The presentation is rapid and dramatic. Patients develop jaundice, nausea, and vomiting, which quickly progresses to hepatic encephalopathy (confusion, asterixis, coma). A key finding is coagulopathy (elevated INR) due to failed synthesis of clotting factors. Cerebral edema is a life-threatening complication, leading to increased intracranial pressure. Patients are also at risk for renal failure (hepatorenal syndrome), hypoglycemia, and sepsis.",
  diagnosis: "Diagnosis is based on the clinical triad of acute jaundice, coagulopathy (INR ≥1.5), and hepatic encephalopathy in a patient without prior liver disease. An extensive workup is required to determine the etiology, including toxicology screens (acetaminophen level), viral hepatitis serologies, and autoimmune markers.",
  treatment: "Patients require immediate transfer to a specialized center with liver transplant capabilities. Treatment is largely supportive, occurring in an ICU setting. This includes managing coagulopathy with fresh frozen plasma, monitoring for and treating cerebral edema (e.g., with mannitol), and managing electrolyte and glucose abnormalities. For acetaminophen-induced ALF, N-acetylcysteine (NAC) is a specific antidote that replenishes glutathione and is most effective when given early. For many other causes, the only definitive treatment is emergency liver transplantation.",
  management: "Prognosis is poor without transplantation, with mortality rates exceeding 50%. The King's College Criteria or MELD score are used to stratify risk and prioritize patients for transplant.",
  notes: "A clinical syndrome of rapid liver dysfunction defined by encephalopathy and coagulopathy (INR ≥1.5) in a patient without pre-existing cirrhosis. Acetaminophen toxicity is the most common cause.",
  filters: {
    etiology: ["Acetaminophen", "Viral Hepatitis", "DILI", "Autoimmune"],
    clinical: ["Hepatic Encephalopathy", "Coagulopathy (High INR)", "Jaundice", "Cerebral Edema"],
    diagnosis: ["Clinical Triad", "INR >1.5", "Acetaminophen Level"],
    treatment: ["Liver Transplant", "N-acetylcysteine (NAC)", "ICU Support"]
  }
},
{
  id: "gastro46",
  name: "Cirrhosis",
  etiology: ["Chronic Alcohol Abuse", "Chronic Viral Hepatitis (B, C)", "Non-alcoholic Fatty Liver Disease (NAFLD)", "Hemochromatosis"],
  pathogenesis: "Cirrhosis is the final common pathway of chronic liver injury. It is defined by three key characteristics: 1) Bridging fibrous septa: Fibrosis that links portal tracts to each other and to central veins. 2) Parenchymal nodules: Hepatocytes are encircled by fibrosis, leading to their disorganized regeneration into nodules. 3) Disruption of the entire liver architecture. The central event is the activation of hepatic stellate cells (located in the space of Disse), which transform into myofibroblast-like cells that produce massive amounts of collagen, leading to progressive fibrosis.",
  morphology: "Gross: The liver may be enlarged initially but is typically shrunken, hard, and nodular in the end stage. Micronodular cirrhosis (<3 mm nodules) is classic for alcoholic liver disease, while macronodular cirrhosis (>3 mm nodules) is typical for viral hepatitis. Microscopic: The defining feature is fibrous septa surrounding regenerative nodules of hepatocytes, completely disrupting the normal lobular architecture.",
  clinicalFeatures: "Cirrhosis may be asymptomatic for years (compensated). Decompensated cirrhosis presents with signs of liver failure and portal hypertension. These include jaundice, coagulopathy, hypoalbuminemia (leading to ascites and peripheral edema), palmar erythema, spider angiomata, gynecomastia (due to hyperestrogenism), and hepatic encephalopathy. Portal hypertension leads to esophageal varices, splenomegaly, and ascites. The most feared long-term complication is the development of hepatocellular carcinoma (HCC).",
  diagnosis: "Diagnosis is suspected based on clinical stigmata and laboratory abnormalities (e.g., elevated LFTs, thrombocytopenia, high INR, low albumin). Imaging (ultrasound, CT, MRI) may show a nodular liver, splenomegaly, and ascites. Transient elastography (FibroScan) can measure liver stiffness to non-invasively assess the degree of fibrosis. Liver biopsy is the gold standard for confirming the diagnosis and assessing etiology but is not always necessary.",
  treatment: "There is no cure for cirrhosis itself. Treatment is aimed at managing the underlying cause (e.g., antivirals for hepatitis C, alcohol cessation) and preventing and treating the complications. This includes diuretics for ascites, beta-blockers for portal hypertension, and lactulose for encephalopathy. Patients require regular screening (ultrasound every 6 months) for hepatocellular carcinoma. Liver transplantation is the only definitive treatment for end-stage liver disease.",
  management: "Focuses on complication management, nutritional support, and HCC surveillance. The MELD score is used to assess the severity of liver disease and prioritize patients for transplantation.",
  notes: "The end-stage of chronic liver disease, defined by bridging fibrosis, regenerative nodules, and architectural disruption. The key pathogenic event is the activation of hepatic stellate cells.",
  filters: {
    etiology: ["Alcohol", "Viral Hepatitis", "NAFLD", "Fibrosis"],
    clinical: ["Portal Hypertension", "Ascites", "Varices", "Encephalopathy", "Jaundice"],
    diagnosis: ["Biopsy", "FibroScan", "Clinical Stigmata", "Nodular Liver"],
    treatment: ["Manage Complications", "HCC Surveillance", "Liver Transplant"]
  }
},
{
  id: "gastro47",
  name: "Viral Hepatitis",
  etiology: ["Hepatitis Viruses A, B, C, D, E"],
  pathogenesis: "Hepatitis viruses cause liver injury primarily through host immune-mediated damage rather than direct viral cytopathic effects (except for HCV). In acute hepatitis B and A, cytotoxic CD8+ T-cells recognize and kill infected hepatocytes, leading to inflammation and necrosis. In chronic hepatitis B and C, a persistent but ineffective T-cell response leads to smoldering, low-grade hepatocyte injury and progressive fibrosis over decades, eventually causing cirrhosis and increasing the risk of hepatocellular carcinoma (HCC).",
  morphology: "Acute Hepatitis: Characterized by panlobular inflammation, hepatocyte ballooning degeneration, and spotty necrosis. Apoptotic hepatocytes form eosinophilic Councilman bodies. Chronic Hepatitis: The hallmark is a mononuclear inflammatory infiltrate confined to the portal tracts. The severity is graded by the degree of interface hepatitis (inflammation spilling out of the portal tract and attacking adjacent hepatocytes) and staged by the degree of fibrosis, which can progress from portal fibrosis to bridging fibrosis and finally cirrhosis.",
  clinicalFeatures: "Acute: Presents with malaise, fever, nausea, RUQ pain, followed by jaundice and dark urine. Most cases of HAV and HEV are self-limited. HBV becomes chronic in ~5% of adults. Chronic: Often asymptomatic for decades until complications of cirrhosis develop. HCV is the most common cause of chronic viral hepatitis and becomes chronic in >80% of cases. HDV requires co-infection with HBV to replicate and leads to more severe disease ('superinfection').",
  diagnosis: "Diagnosis is made by serologic testing for viral antigens and antibodies. For example: HBsAg indicates active HBV infection. Anti-HBs indicates immunity. Anti-HCV indicates exposure to HCV, and HCV RNA PCR confirms active infection. Liver enzymes (ALT, AST) are markedly elevated in the acute phase.",
  treatment: "HAV/HEV: Supportive care. Acute HBV: Supportive care. Chronic HBV: Antiviral therapy (e.g., Entecavir, Tenofovir) to suppress viral replication, not curative. Chronic HCV: Curable with highly effective direct-acting antiviral (DAA) regimens (e.g., Sofosbuvir/Velpatasvir) taken for 8-12 weeks.",
  management: "Vaccination is available and effective for HAV and HBV. Patients with chronic hepatitis require monitoring for disease progression and screening for HCC.",
  notes: "HAV/HEV are fecal-oral and cause acute hepatitis only. HBV/HCV/HDV are blood-borne and can cause chronic hepatitis, cirrhosis, and HCC. HCV is now curable with direct-acting antivirals.",
  filters: {
    etiology: ["HAV", "HBV", "HCV", "HDV", "HEV"],
    clinical: ["Jaundice", "Elevated ALT/AST", "Asymptomatic Chronic", "Cirrhosis"],
    diagnosis: ["Serology", "HBsAg", "Anti-HCV", "HCV RNA"],
    treatment: ["Supportive Care", "Antivirals (HBV)", "Direct-Acting Antivirals (HCV)"]
  }
},
{
  id: "gastro48",
  name: "Alcoholic and Non-Alcoholic Fatty Liver Disease",
  etiology: ["Alcohol Abuse (AFLD)", "Metabolic Syndrome (NAFLD) - Obesity, T2DM, Dyslipidemia"],
  pathogenesis: "Both AFLD and NAFLD exist on a spectrum from simple steatosis to steatohepatitis (NASH/ASH) to cirrhosis. Steatosis: Alcohol and insulin resistance lead to increased synthesis and reduced breakdown of fatty acids in the liver, causing accumulation of triglycerides in hepatocytes. Steatohepatitis (Inflammation): This 'first hit' of fat accumulation makes the liver vulnerable to a 'second hit' of oxidative stress, which leads to hepatocyte injury, inflammation, and fibrosis. In ASH, alcohol metabolism generates reactive oxygen species. In NASH, factors like gut-derived endotoxins and adipocytokines drive inflammation.",
  morphology: "1) Steatosis (Fatty Liver): Hepatocytes are filled with lipid vacuoles. Grossly, the liver is large, soft, and yellow. This stage is reversible. 2) Steatohepatitis (ASH/NASH): In addition to steatosis, there is hepatocyte ballooning degeneration, lobular inflammation (neutrophils in ASH, mononuclear cells in NASH), and often fibrosis. A key feature of ASH is the presence of Mallory-Denk bodies - eosinophilic cytoplasmic inclusions of damaged keratin filaments in hepatocytes. 3) Cirrhosis: Progressive fibrosis leads to a classic micronodular (Laennec) cirrhosis in the alcoholic setting.",
  clinicalFeatures: "Simple steatosis is usually asymptomatic with mild elevations in liver enzymes. Steatohepatitis may cause fatigue, malaise, and RUQ discomfort. Patients with NAFLD often have features of metabolic syndrome. Alcoholic hepatitis can present acutely after a binge with jaundice, fever, and tender hepatomegaly. AST is typically elevated more than ALT (AST:ALT ratio > 2:1) in alcoholic liver disease, whereas ALT > AST is more common in NAFLD.",
  diagnosis: "Diagnosis is suspected based on risk factors and elevated liver enzymes. Ultrasound can detect steatosis. The distinction between simple steatosis and steatohepatitis often requires a liver biopsy, which is the gold standard for grading and staging the disease.",
  treatment: "For AFLD, the cornerstone is complete abstinence from alcohol. For NAFLD, the primary treatment is lifestyle modification: weight loss through diet and exercise, and management of diabetes and dyslipidemia. There are no approved pharmacologic therapies specifically for NASH, though some diabetes medications (e.g., pioglitazone, GLP-1 agonists) have shown benefit.",
  management: "Patients with steatohepatitis require monitoring for progression to cirrhosis and screening for HCC if cirrhosis develops.",
  notes: "AFLD and NAFLD represent a spectrum from steatosis to steatohepatitis to cirrhosis. An AST:ALT ratio > 2:1 is characteristic of alcoholic liver disease. Mallory-Denk bodies are a key feature of alcoholic steatohepatitis.",
  filters: {
    etiology: ["Alcohol", "Obesity", "Insulin Resistance", "Metabolic Syndrome"],
    clinical: ["Asymptomatic", "Elevated LFTs", "Hepatomegaly", "AST:ALT > 2"],
    diagnosis: ["Ultrasound", "Liver Biopsy", "FibroScan"],
    treatment: ["Alcohol Abstinence", "Weight Loss", "Lifestyle Modification"]
  }
},
{
  id: "gastro49",
  name: "Autoimmune Hepatitis",
  etiology: ["Autoimmune", "Genetic Predisposition (HLA-DR3, -DR4)"],
  pathogenesis: "Autoimmune hepatitis (AIH) is a chronic, progressive hepatitis of unknown etiology, characterized by a T-cell mediated autoimmune attack against hepatocytes. It is associated with a loss of tolerance to self-antigens. The disease is characterized by the presence of autoantibodies, hypergammaglobulinemia (especially elevated IgG), and a histologic picture of interface hepatitis. It predominantly affects women.",
  morphology: "The histologic findings can be indistinguishable from chronic viral hepatitis. The key feature is a dense mononuclear (lymphoplasmacytic) infiltrate in the portal tracts that spills out into the surrounding lobule, causing erosion of the limiting plate (interface hepatitis). Severe cases show hepatocyte necrosis and bridging fibrosis, which can rapidly progress to cirrhosis.",
  clinicalFeatures: "Presentation is highly variable, ranging from asymptomatic with elevated LFTs to an acute or even fulminant hepatitis. More commonly, it presents insidiously with fatigue, jaundice, and amenorrhea. About 25% of patients have another concurrent autoimmune disorder (e.g., thyroiditis, rheumatoid arthritis, ulcerative colitis).",
  diagnosis: "Diagnosis is based on a combination of findings: 1) Elevated ALT and AST, 2) Elevated total IgG levels (hypergammaglobulinemia), 3) The presence of characteristic autoantibodies, and 4) Histologic findings of interface hepatitis on liver biopsy. Viral hepatitis must be excluded. Type 1 AIH (most common) is characterized by anti-nuclear antibodies (ANA) and/or anti-smooth muscle antibodies (ASMA). Type 2 AIH (rare, affects children) is characterized by anti-liver/kidney microsomal-1 (anti-LKM1) antibodies.",
  treatment: "The mainstay of treatment is immunosuppression to control the inflammation. Treatment is typically initiated with corticosteroids (e.g., prednisone) to induce remission, followed by a long-term maintenance regimen with a steroid-sparing agent like azathioprine. Treatment is usually lifelong, as relapse is common after withdrawal.",
  management: "The goal is to achieve biochemical and histologic remission to prevent progression to cirrhosis. Patients require regular monitoring of LFTs and IgG levels.",
  notes: "A chronic hepatitis characterized by a lymphoplasmacytic infiltrate with interface hepatitis, hypergammaglobulinemia (high IgG), and autoantibodies (ANA, ASMA in Type 1). Responds well to immunosuppression.",
  filters: {
    etiology: ["Autoimmune", "Genetic"],
    clinical: ["Fatigue", "Jaundice", "Elevated LFTs", "Other Autoimmune Disease"],
    diagnosis: ["High IgG", "ANA/ASMA antibodies", "Liver Biopsy", "Interface Hepatitis"],
    treatment: ["Corticosteroids", "Azathioprine", "Immunosuppression"]
  }
},
{
  id: "gastro50",
  name: "Primary Biliary Cholangitis (PBC)",
  etiology: ["Autoimmune", "Genetic Predisposition"],
  pathogenesis: "PBC is a chronic, progressive autoimmune liver disease characterized by the immune-mediated destruction of small and medium-sized intrahepatic bile ducts. The pathogenesis involves autoreactive T-cells that target bile duct epithelial cells (cholangiocytes). This leads to chronic inflammation, ductopenia (loss of bile ducts), and cholestasis (impaired bile flow). The retained toxic bile acids cause further liver injury, leading to fibrosis and eventually cirrhosis.",
  morphology: "The pathognomonic histologic lesion is the florid duct lesion, which is a dense, granulomatous, lymphoplasmacytic infiltrate centered on and destroying an interlobular bile duct. Over time, there is progressive loss of bile ducts (ductopenia) and progression from portal fibrosis to bridging fibrosis and biliary cirrhosis.",
  clinicalFeatures: "The disease has a strong predilection for middle-aged women (>90% of cases). Many patients are asymptomatic at diagnosis, identified by an incidental finding of elevated alkaline phosphatase (ALP). The classic presenting symptoms are fatigue and pruritus (itching), which can be debilitating. As the disease progresses, signs of cholestasis (jaundice, xanthomas) and complications of cirrhosis appear. It is associated with other autoimmune conditions, particularly Sjögren's syndrome.",
  diagnosis: "The diagnosis is established in a patient with cholestatic liver enzymes (markedly elevated ALP) by the presence of the highly specific anti-mitochondrial antibody (AMA), which is positive in ~95% of patients. A liver biopsy can confirm the diagnosis by showing the characteristic florid duct lesion but is not always required if the clinical and serologic picture is classic.",
  treatment: "The first-line medical therapy is Ursodeoxycholic acid (UDCA). UDCA is a hydrophilic bile acid that replaces the more toxic endogenous bile acids, reduces inflammation, and improves bile flow. It slows disease progression and improves survival. For patients with an inadequate response to UDCA, Obeticholic acid can be added. Liver transplantation is the only treatment for end-stage disease.",
  management: "Management involves lifelong UDCA therapy and monitoring for disease progression. Symptoms like pruritus and fatigue are managed supportively. Patients need screening for osteoporosis due to chronic cholestasis.",
  notes: "An autoimmune disease of middle-aged women characterized by granulomatous destruction of intrahepatic bile ducts. Hallmark findings are elevated ALP and a positive anti-mitochondrial antibody (AMA).",
  filters: {
    etiology: ["Autoimmune", "Bile Duct Destruction"],
    clinical: ["Fatigue", "Pruritus", "Elevated ALP", "Jaundice", "Xanthomas"],
    diagnosis: ["Anti-Mitochondrial Antibody (AMA)", "High ALP", "Liver Biopsy"],
    treatment: ["Ursodeoxycholic Acid (UDCA)", "Liver Transplant"]
  }
},
{
  id: "gastro51",
  name: "Primary Sclerosing Cholangitis (PSC)",
  etiology: ["Idiopathic", "Immune-mediated", "Strong association with IBD"],
  pathogenesis: "PSC is a chronic, progressive cholestatic liver disease characterized by inflammation, fibrosis, and stricturing of both intrahepatic and extrahepatic bile ducts. The cause is unknown but is thought to be immune-mediated. There is a very strong association with inflammatory bowel disease (IBD), particularly ulcerative colitis, which is present in ~70% of PSC patients. The inflammation leads to concentric, 'onion-skin' fibrosis around the bile ducts, eventually obliterating them and leading to cholestasis, biliary cirrhosis, and liver failure.",
  morphology: "The characteristic histologic finding on liver biopsy is periductal 'onion-skin' fibrosis around a small bile duct. However, this is only seen in a minority of biopsies. More common findings are ductopenia and portal edema/fibrosis. The diagnosis is primarily made by cholangiography (MRCP or ERCP), which shows the pathognomonic multifocal strictures and segmental dilations of the intra- and extrahepatic bile ducts, creating a 'beads on a string' appearance.",
  clinicalFeatures: "The disease predominantly affects men, with a mean age of onset around 40. Many are asymptomatic with elevated ALP. Symptoms include progressive fatigue, pruritus, and recurrent episodes of ascending cholangitis (fever, RUQ pain, jaundice). A major complication and cause of death is the development of cholangiocarcinoma, for which PSC is a major risk factor.",
  diagnosis: "Diagnosis is suspected in a patient with a cholestatic liver enzyme profile (high ALP), especially if they have underlying ulcerative colitis. The gold standard for diagnosis is cholangiography (MRCP is the preferred non-invasive method) demonstrating the characteristic 'beads on a string' appearance of the biliary tree. p-ANCA is positive in many patients but is non-specific.",
  treatment: "There is no effective medical therapy that has been proven to halt disease progression or improve survival. UDCA may improve liver enzymes but does not change the long-term outcome. Management focuses on treating complications, such as endoscopic dilation or stenting of dominant strictures and treatment of bacterial cholangitis. Patients require annual surveillance for cholangiocarcinoma with imaging and/or ERCP with brushings. Liver transplantation is the only definitive treatment for end-stage disease.",
  management: "All patients with PSC should have a colonoscopy to screen for IBD if not already diagnosed. Lifelong surveillance for both cholangiocarcinoma and colorectal cancer (if IBD is present) is critical.",
  notes: "Characterized by inflammation and 'onion-skin' fibrosis of intra- and extrahepatic bile ducts, leading to a 'beads on a string' appearance on cholangiography. Strongly associated with ulcerative colitis and carries a high risk of cholangiocarcinoma.",
  filters: {
    etiology: ["Idiopathic", "Immune-mediated", "Ulcerative Colitis"],
    clinical: ["Fatigue", "Pruritus", "Cholangitis", "High ALP"],
    diagnosis: ["MRCP/ERCP", "Beads on a String", "Onion-Skin Fibrosis", "p-ANCA"],
    treatment: ["No effective medical therapy", "Surveillance", "Liver Transplant"]
  }
},
{
  id: "gastro52",
  name: "Hereditary Hemochromatosis",
  etiology: ["Autosomal Recessive", "HFE gene mutation (C282Y, H63D)"],
  pathogenesis: "Hereditary hemochromatosis is an autosomal recessive disorder of iron metabolism caused by mutations in the HFE gene. The HFE protein normally interacts with the transferrin receptor to regulate the production of hepcidin, the master iron-regulatory hormone. Mutations in HFE lead to inappropriately low hepcidin levels. Low hepcidin results in increased iron absorption from the gut and increased iron release from macrophages, leading to a state of systemic iron overload. The excess iron is deposited in the parenchymal cells of various organs, where it catalyzes free radical formation and causes oxidative injury, fibrosis, and organ failure.",
  morphology: "The key finding is the deposition of hemosiderin (an iron storage complex) in multiple organs, particularly the liver, pancreas, heart, and skin. In the liver, iron first accumulates in periportal hepatocytes. This leads to fibrosis and eventually the development of a deeply pigmented, micronodular cirrhosis. The iron can be visualized with a Prussian blue stain. The pancreas shows islet cell destruction, and the heart shows myocyte damage.",
  clinicalFeatures: "Symptoms typically manifest in men after age 40, when iron stores become significant (women are relatively protected by menstrual iron loss). The classic triad of established disease is cirrhosis, diabetes mellitus ('bronze diabetes'), and skin hyperpigmentation. Other major manifestations include cardiomyopathy (leading to heart failure), arthropathy (especially in the 2nd and 3rd MCP joints), and hypogonadism (due to pituitary iron deposition). Patients have a markedly increased risk of developing hepatocellular carcinoma.",
  diagnosis: "Initial screening involves measuring serum iron studies, which show an elevated serum ferritin and a high transferrin saturation (>45%). If these are elevated, genetic testing for HFE gene mutations (C282Y, H63D) is performed to confirm the diagnosis. MRI can also quantify liver iron content. Liver biopsy with iron staining was the old gold standard but is now usually reserved for assessing the degree of fibrosis.",
  treatment: "The cornerstone of treatment is iron removal by scheduled therapeutic phlebotomy (blood donation). The goal is to de-iron the patient and maintain normal iron levels (ferritin <50 ng/mL). This can prevent the development of complications if started early and can improve cardiac function and skin pigmentation. However, it does not reverse established cirrhosis or cure diabetes. Chelation therapy is a second-line option.",
  management: "Patients require lifelong phlebotomy and monitoring of iron studies. They should be screened for hepatocellular carcinoma if they have cirrhosis. Family members should be screened.",
  notes: "An autosomal recessive disorder caused by HFE gene mutation leading to low hepcidin and systemic iron overload. Classic triad: cirrhosis, 'bronze diabetes', and skin pigmentation. Treatment is therapeutic phlebotomy.",
  filters: {
    etiology: ["HFE Gene Mutation", "Autosomal Recessive", "Iron Overload", "Low Hepcidin"],
    clinical: ["Cirrhosis", "Diabetes Mellitus", "Skin Pigmentation", "Cardiomyopathy", "Arthropathy"],
    diagnosis: ["High Ferritin", "High Transferrin Saturation", "Genetic Testing"],
    treatment: ["Therapeutic Phlebotomy", "Chelation Therapy"]
  }
},
{
  id: "gastro53",
  name: "Wilson Disease",
  etiology: ["Autosomal Recessive", "ATP7B gene mutation"],
  pathogenesis: "Wilson disease is an autosomal recessive disorder of copper metabolism caused by mutations in the ATP7B gene. The ATP7B protein is a copper-transporting ATPase in hepatocytes with two main functions: 1) incorporating copper into ceruloplasmin (the main copper-carrying protein in blood), and 2) excreting excess copper into bile. A defective ATP7B protein impairs both processes. This leads to a failure of copper excretion and its accumulation in the liver. When the liver's storage capacity is overwhelmed, copper is released into the circulation and deposits in other tissues, particularly the brain (basal ganglia) and cornea, where it causes oxidative damage via free radical production.",
  morphology: "Liver findings are variable and can mimic fatty liver disease, chronic hepatitis, or cirrhosis. Copper accumulation can be demonstrated with a rhodanine stain. In the brain, there is atrophy and neuronal loss, particularly in the putamen of the basal ganglia. The pathognomonic finding in the eye is Kayser-Fleischer rings: greenish-brown deposits of copper in Descemet's membrane at the limbus of the cornea.",
  clinicalFeatures: "Presentation is highly variable and typically occurs between ages 6 and 40. It can present as acute or chronic liver disease (of any type). The other major presentation is with neuropsychiatric symptoms due to copper deposition in the basal ganglia. These can include a Parkinsonism-like movement disorder (tremor, rigidity, dysarthria), dystonia, and psychiatric disturbances (depression, psychosis). Kayser-Fleischer rings are present in >95% of patients with neurologic symptoms. A Coombs-negative hemolytic anemia can also occur.",
  diagnosis: "Diagnosis is based on a combination of findings. Key laboratory tests include a low serum ceruloplasmin level (due to impaired synthesis) and an elevated 24-hour urinary copper excretion. A slit-lamp examination is needed to look for Kayser-Fleischer rings. Liver biopsy to quantify hepatic copper content is the most sensitive and specific test.",
  treatment: "The mainstay of treatment is lifelong therapy with copper chelating agents, which promote urinary excretion of copper. The primary agents are D-penicillamine and Trientine. An alternative strategy is to block intestinal copper absorption with oral zinc salts. Liver transplantation is curative and is indicated for patients with fulminant hepatic failure or decompensated cirrhosis unresponsive to medical therapy.",
  management: "Patients require lifelong therapy and monitoring. Family members should be screened. With early diagnosis and treatment, prognosis is excellent.",
  notes: "An autosomal recessive disorder caused by ATP7B mutation leading to impaired copper excretion and copper overload in the liver, brain (basal ganglia), and cornea (Kayser-Fleischer rings).",
  filters: {
    etiology: ["ATP7B Gene Mutation", "Autosomal Recessive", "Copper Overload"],
    clinical: ["Liver Disease", "Neuropsychiatric Symptoms", "Kayser-Fleischer Rings", "Parkinsonism"],
    diagnosis: ["Low Ceruloplasmin", "High Urinary Copper", "Liver Biopsy"],
    treatment: ["Copper Chelators (Penicillamine)", "Zinc", "Liver Transplant"]
  }
},
{
  id: "gastro54",
  name: "Alpha-1 Antitrypsin Deficiency",
  etiology: ["Autosomal Codominant", "SERPINA1 gene mutation (PiZ allele)"],
  pathogenesis: "Alpha-1 antitrypsin (AAT) is a protease inhibitor (Pi) produced by the liver that primarily functions to protect the lungs from damage by neutrophil elastase. In AAT deficiency, mutations in the SERPINA1 gene lead to misfolding of the AAT protein within the endoplasmic reticulum of hepatocytes. The most common severe mutation is the PiZ allele. This misfolding has two consequences: 1) Liver disease: The accumulation of the abnormal AAT protein in hepatocytes is toxic and leads to chronic liver injury, fibrosis, and cirrhosis through a 'gain-of-function' mechanism. 2) Lung disease: The failure to secrete AAT leads to low serum levels, resulting in unchecked neutrophil elastase activity in the lungs, which destroys alveolar walls and causes panacinar emphysema through a 'loss-of-function' mechanism.",
  morphology: "The pathognomonic histologic finding in the liver is the presence of round, eosinophilic, cytoplasmic globular inclusions within periportal hepatocytes. These globules are PAS-positive and diastase-resistant, and represent the accumulated abnormal AAT protein. The liver disease can range from neonatal hepatitis to chronic hepatitis and cirrhosis in adults.",
  clinicalFeatures: "The classic presentation is a patient who develops panacinar emphysema at an early age (<45), particularly in a non-smoker. Liver disease can present in neonates as cholestatic jaundice, or in children and adults as chronic hepatitis, cirrhosis, and an increased risk for hepatocellular carcinoma. Not all individuals with the PiZZ genotype develop clinically significant liver disease.",
  diagnosis: "Diagnosis is suspected in patients with early-onset emphysema or unexplained chronic liver disease. The initial test is to measure the serum AAT level, which will be low. This is followed by AAT protein phenotyping or genotyping to identify the specific alleles (e.g., PiZZ). A liver biopsy showing the characteristic PAS-positive, diastase-resistant globules confirms the hepatic involvement.",
  treatment: "There is no specific treatment for the liver disease other than supportive care and liver transplantation for end-stage disease. For the lung disease, treatment includes smoking cessation (critical), bronchodilators, and intravenous augmentation therapy with pooled human AAT to raise serum levels and protect the lungs. Augmentation therapy does not help the liver disease.",
  management: "Patients require monitoring of both lung and liver function. They should be vaccinated against hepatitis A and B and should avoid alcohol. Family screening is recommended.",
  notes: "Caused by a mutation leading to misfolding and accumulation of AAT protein in hepatocytes (causing liver disease) and low serum levels of AAT (causing panacinar emphysema). The histologic hallmark is PAS-positive, diastase-resistant globules in hepatocytes.",
  filters: {
    etiology: ["SERPINA1 Mutation", "PiZZ Genotype", "Autosomal Codominant"],
    clinical: ["Panacinar Emphysema", "Cirrhosis", "Neonatal Hepatitis", "Early Onset COPD"],
    diagnosis: ["Low AAT Level", "Genotyping", "Liver Biopsy", "PAS-positive globules"],
    treatment: ["Liver Transplant", "AAT Augmentation Therapy (for lungs)"]
  }
},
{
  id: "gastro55",
  name: "Hepatocellular Carcinoma (HCC)",
  etiology: ["Cirrhosis (from any cause)", "Chronic Hepatitis B/C", "Aflatoxin", "Alcoholic Liver Disease", "NAFLD"],
  pathogenesis: "HCC develops in the setting of chronic liver injury and inflammation, with cirrhosis being the strongest risk factor. The pathogenesis involves repeated cycles of hepatocyte necrosis and regeneration, which promotes the accumulation of genetic mutations. Chronic hepatitis B is a unique risk factor as the HBV DNA can integrate directly into the host genome, acting as a direct oncogene, and can cause HCC even in the absence of cirrhosis. Key molecular pathways involved include activation of β-catenin and inactivation of TP53.",
  morphology: "Grossly, HCC can appear as a large, solitary mass; as multiple nodules; or as a diffusely infiltrative tumor. It is often pale and may have areas of hemorrhage, necrosis, or green bile staining. A key feature is its tendency for vascular invasion, particularly of the portal vein. Microscopically, tumors range from well-differentiated (composed of cells that resemble normal hepatocytes, forming trabeculae) to poorly differentiated anaplastic tumors. The tumor cells may produce bile, which is pathognomonic for HCC.",
  clinicalFeatures: "In a patient with cirrhosis, the development of HCC may present as a sudden clinical decompensation, such as worsening ascites, jaundice, or encephalopathy. Other symptoms include cachexia, tender hepatomegaly, and a palpable mass. An arterial bruit may be heard over the liver due to increased vascularity. Paraneoplastic syndromes can occur, such as hypoglycemia, erythrocytosis, and hypercalcemia.",
  diagnosis: "Diagnosis is primarily made through imaging in high-risk (cirrhotic) patients. A multiphasic CT or MRI scan showing a lesion with characteristic arterial phase hyperenhancement followed by venous or delayed phase 'washout' is diagnostic for HCC, and a biopsy is often not needed. The serum tumor marker alpha-fetoprotein (AFP) is elevated in about 50% of cases and can support the diagnosis, but it is not sensitive or specific enough for screening.",
  treatment: "Treatment is complex and depends on tumor stage, underlying liver function, and patient performance status. Potentially curative options for early-stage disease include surgical resection, liver transplantation, or local ablation (e.g., radiofrequency ablation). For intermediate-stage disease, the standard treatment is transarterial chemoembolization (TACE). For advanced disease with vascular invasion or metastases, systemic therapy with tyrosine kinase inhibitors (e.g., Sorafenib, Lenvatinib) and/or immunotherapy (e.g., Atezolizumab plus Bevacizumab) is used.",
  management: "The cornerstone of management is surveillance. All patients with cirrhosis should undergo screening with an abdominal ultrasound, with or without AFP, every 6 months to detect HCC at an early, potentially curable stage.",
  notes: "The most common primary liver cancer, strongly associated with cirrhosis and chronic hepatitis B. Diagnosis is made by characteristic imaging findings (arterial hyperenhancement and washout). Tends to invade the portal vein.",
  filters: {
    etiology: ["Cirrhosis", "Hepatitis B", "Hepatitis C", "Aflatoxin"],
    clinical: ["Decompensated Cirrhosis", "Hepatomegaly", "High AFP", "Cachexia"],
    diagnosis: ["Multiphasic CT/MRI", "Arterial Enhancement", "Washout", "AFP"],
    treatment: ["Resection", "Transplant", "TACE", "Sorafenib", "Immunotherapy"]
  }
},
{
  id: "gastro56",
  name: "Cholangiocarcinoma",
  etiology: ["Primary Sclerosing Cholangitis (PSC)", "Liver Fluke Infection (Opisthorchis, Clonorchis)", "Choledochal Cysts", "Chronic Biliary Inflammation"],
  pathogenesis: "Cholangiocarcinoma is a malignancy of the bile duct epithelium (cholangiocytes). It arises in the setting of chronic inflammation and cholestasis of the biliary tree. Conditions like PSC and liver fluke infestation cause persistent injury and proliferation of cholangiocytes, leading to the accumulation of mutations (e.g., in TP53, KRAS, IDH1/2) and progression to carcinoma. It is an adenocarcinoma characterized by a dense, desmoplastic (fibrous) stroma.",
  morphology: "Cholangiocarcinomas are classified by location: 1) Intrahepatic: Arise within the liver parenchyma. 2) Perihilar (Klatskin tumor): Arise at the bifurcation of the right and left hepatic ducts; this is the most common type. 3) Distal: Arise in the common bile duct. Grossly, they are firm, gritty, gray-white masses. Microscopically, they are adenocarcinomas forming glandular or tubular structures embedded in an abundant desmoplastic stroma. They do not produce bile.",
  clinicalFeatures: "Presentation depends on location. Perihilar and distal tumors typically present with signs of biliary obstruction: painless, progressive jaundice, pruritus, dark urine, and pale stools. Intrahepatic tumors may be asymptomatic until they are large, presenting with vague RUQ pain, weight loss, and hepatomegaly. Cholangitis can occur if the obstruction becomes infected. Courvoisier's sign (a palpable, non-tender gallbladder with jaundice) may be present with distal tumors.",
  diagnosis: "Diagnosis involves a combination of imaging and tissue sampling. A CT or MRI/MRCP will show the location and extent of the tumor and biliary dilation. ERCP allows for direct visualization, brush cytology or biopsy of the stricture, and placement of a stent to relieve the obstruction. The tumor markers CA 19-9 and CEA are often elevated but are not specific.",
  treatment: "Surgical resection is the only potentially curative treatment, but most tumors are unresectable at diagnosis due to local invasion or metastasis. For perihilar tumors, this may involve a major hepatectomy with bile duct resection. For unresectable or metastatic disease, the treatment is palliative and includes biliary stenting (to relieve jaundice) and systemic chemotherapy (typically Gemcitabine and Cisplatin).",
  management: "Prognosis is generally very poor, with 5-year survival rates below 10%. Patients with PSC undergo surveillance to detect tumors early. Liver transplantation may be an option for very select, early-stage unresectable perihilar tumors.",
  notes: "An adenocarcinoma of bile duct epithelium associated with chronic biliary inflammation (especially PSC) and characterized by a dense desmoplastic stroma. Most common type is the perihilar Klatskin tumor.",
  filters: {
    etiology: ["PSC", "Liver Flukes", "Chronic Inflammation", "Bile Duct"],
    clinical: ["Painless Jaundice", "Pruritus", "Weight Loss", "High CA 19-9"],
    diagnosis: ["MRCP/ERCP", "Biopsy", "Biliary Dilation"],
    treatment: ["Surgical Resection", "Palliative Stenting", "Chemotherapy"]
  }
},
{
  id: "gastro57",
  name: "Budd-Chiari Syndrome",
  etiology: ["Hepatic Vein Thrombosis", "Hypercoagulable States (e.g., Polycythemia Vera, Factor V Leiden)", "Oral Contraceptives", "Tumor Invasion"],
  pathogenesis: "Budd-Chiari syndrome is a rare condition caused by the thrombotic or non-thrombotic obstruction of hepatic venous outflow. The obstruction can be in the small or large hepatic veins, the inferior vena cava, or the right atrium. The most common cause is thrombosis of the hepatic veins, often due to an underlying hypercoagulable state. The obstruction of venous outflow leads to a massive increase in sinusoidal pressure and congestion of the liver. This causes ischemic injury to hepatocytes, particularly in the centrilobular region (Zone 3), leading to necrosis, hemorrhage, and rapid development of portal hypertension and liver failure.",
  morphology: "Gross: The liver is swollen, tense, and has a reddish-purple, congested appearance. The cut surface shows a characteristic 'nutmeg liver' pattern due to severe centrilobular congestion and hemorrhage, contrasted with paler periportal areas. The caudate lobe is often spared and hypertrophied because its venous drainage may be separate and directly into the IVC. Microscopic: There is severe centrilobular sinusoidal congestion and hemorrhagic necrosis.",
  clinicalFeatures: "The classic presentation is the acute onset of tender, painful hepatomegaly, jaundice, and ascites. This triad in a patient with known risk factors for thrombosis is highly suggestive. A fulminant course with rapid progression to liver failure can occur. A more chronic, insidious presentation is also possible.",
  diagnosis: "The diagnostic imaging modality of choice is a Doppler ultrasound, which can directly visualize the thrombus or absence of flow in the hepatic veins. A multiphasic CT or MRI can also demonstrate the obstruction and the characteristic mottled pattern of hepatic enhancement. A workup for an underlying hypercoagulable state is essential.",
  treatment: "Treatment is aimed at restoring hepatic outflow and managing complications. This includes anticoagulation to prevent thrombus propagation, management of ascites with diuretics, and decompression of the portal system. For acute cases, thrombolysis may be attempted. If this fails, the standard treatment is the creation of a transjugular intrahepatic portosystemic shunt (TIPS) to bypass the obstruction and decompress the sinusoids. Liver transplantation is indicated for fulminant failure or end-stage disease.",
  management: "Lifelong anticoagulation is typically required. The underlying myeloproliferative or hypercoagulable disorder must be managed.",
  notes: "Caused by obstruction of hepatic venous outflow, most commonly due to thrombosis. Classic triad is tender hepatomegaly, ascites, and jaundice. The caudate lobe is often spared.",
  filters: {
    etiology: ["Hepatic Vein Thrombosis", "Hypercoagulable State", "Polycythemia Vera"],
    clinical: ["Tender Hepatomegaly", "Ascites", "Jaundice", "Abdominal Pain"],
    diagnosis: ["Doppler Ultrasound", "Nutmeg Liver", "Caudate Lobe Hypertrophy"],
    treatment: ["Anticoagulation", "TIPS", "Liver Transplant"]
  }
},

// VI. Gallbladder & Biliary Tree
{
  id: "gastro58",
  name: "Cholelithiasis (Gallstones)",
  etiology: ["Cholesterol Stones", "Pigment Stones (Bilirubinate, Black)"],
  pathogenesis: "Gallstones form when certain solutes in bile precipitate out of solution. 1) Cholesterol Stones (most common in the West): Form when bile becomes supersaturated with cholesterol. This is promoted by four factors (the '4 F's'): Female, Fat (obesity), Fertile (multiparity, estrogen), and Forty (age). Estrogen increases cholesterol synthesis and gallbladder hypomotility promotes nucleation. 2) Pigment Stones: Composed of calcium bilirubinate. Black pigment stones form in the setting of sterile bile and chronic hemolysis (e.g., sickle cell disease), due to increased unconjugated bilirubin. Brown pigment stones form in the setting of biliary infection, where bacterial enzymes deconjugate bilirubin.",
  morphology: "Cholesterol stones are typically yellow, ovoid, and may be solitary or multiple. They are radiolucent. Black pigment stones are small, black, hard, and numerous; they are often radiopaque due to calcium content. Brown pigment stones are soft, earthy, and greasy, and are found within the bile ducts.",
  clinicalFeatures: "Most gallstones (>80%) are asymptomatic. The classic symptom is biliary colic: an intense, steady, dull pain in the right upper quadrant (RUQ) or epigastrium that occurs when a stone temporarily obstructs the cystic duct. The pain often radiates to the right shoulder or back, lasts for several hours, and is often precipitated by a fatty meal. Complications include acute cholecystitis, choledocholithiasis (stone in the common bile duct), gallstone pancreatitis, and cholangitis.",
  diagnosis: "Abdominal ultrasound is the gold standard for detecting gallstones in the gallbladder, with a sensitivity >95%.",
  treatment: "For asymptomatic gallstones, no treatment is needed. For symptomatic gallstones (biliary colic), the definitive treatment is elective laparoscopic cholecystectomy (surgical removal of the gallbladder).",
  management: "Patients are advised to follow a low-fat diet while awaiting surgery to minimize episodes of biliary colic.",
  notes: "Two main types: Cholesterol stones (associated with the 4 F's: Female, Fat, Fertile, Forty) and Pigment stones (associated with hemolysis or infection). Ultrasound is the diagnostic test of choice.",
  filters: {
    etiology: ["Cholesterol Supersaturation", "Hemolysis", "Biliary Infection", "4 F's"],
    clinical: ["Asymptomatic", "Biliary Colic", "RUQ Pain"],
    diagnosis: ["Abdominal Ultrasound"],
    treatment: ["Laparoscopic Cholecystectomy"]
  }
},
{
  id: "gastro59",
  name: "Acute Cholecystitis",
  etiology: ["Gallstone impaction in cystic duct (Calculous)", "Gallbladder stasis in critically ill patients (Acalculous)"],
  pathogenesis: "Acute cholecystitis is acute inflammation of the gallbladder wall. 90% of cases are calculous cholecystitis, caused by a gallstone becoming impacted in the cystic duct, leading to obstruction. The obstruction causes increased pressure, impaired blood flow, and chemical irritation of the mucosa by concentrated bile salts, leading to inflammation. Bacterial superinfection often follows. Acalculous cholecystitis occurs in critically ill patients (e.g., with trauma, burns, sepsis) and is caused by gallbladder stasis and ischemia, leading to inflammation without stone obstruction.",
  morphology: "Gross: The gallbladder is enlarged, tense, and erythematous. The serosa may be covered by a fibrinous exudate. The lumen is often filled with pus (empyema). In severe cases, the wall can become gangrenous and perforate. Microscopic: The wall is edematous and infiltrated by neutrophils.",
  clinicalFeatures: "The cardinal symptom is constant, severe right upper quadrant (RUQ) pain lasting more than 6 hours. This is associated with fever, nausea, vomiting, and leukocytosis. A key physical finding is a positive Murphy's sign: inspiratory arrest upon deep palpation of the RUQ. Mild jaundice may be present due to inflammation compressing the common bile duct.",
  diagnosis: "Diagnosis is suspected clinically. An abdominal ultrasound is the initial imaging test of choice, showing gallstones, gallbladder wall thickening (>4 mm), pericholecystic fluid, and a sonographic Murphy's sign. If the ultrasound is equivocal, a HIDA scan (cholescintigraphy) is the most specific test. A positive HIDA scan shows non-visualization of the gallbladder, confirming cystic duct obstruction.",
  treatment: "Initial treatment involves supportive care with IV fluids, pain control, and IV antibiotics. The definitive treatment is cholecystectomy. Early laparoscopic cholecystectomy (within 24-72 hours of admission) is the preferred approach. For patients who are too unstable for surgery, percutaneous cholecystostomy (placing a drainage tube into the gallbladder) can be performed as a temporizing measure.",
  management: "Acalculous cholecystitis has a much higher morbidity and mortality rate due to the underlying critical illness of the patient.",
  notes: "Acute inflammation of the gallbladder, usually due to cystic duct obstruction by a gallstone. Presents with constant RUQ pain, fever, and a positive Murphy's sign.",
  filters: {
    etiology: ["Cystic Duct Obstruction", "Gallstone", "Ischemia", "Stasis"],
    clinical: ["Constant RUQ Pain", "Fever", "Leukocytosis", "Murphy's Sign"],
    diagnosis: ["Ultrasound", "HIDA Scan", "Wall Thickening"],
    treatment: ["Cholecystectomy", "IV Antibiotics", "Cholecystostomy"]
  }
},
{
  id: "gastro60",
  name: "Porcelain Gallbladder",
  etiology: ["Chronic Cholecystitis", "Intramural Calcification"],
  pathogenesis: "Porcelain gallbladder is a rare condition characterized by extensive calcium deposition within the wall of the gallbladder. It is a manifestation of severe chronic cholecystitis. The chronic inflammation leads to scarring, fibrosis, and dystrophic calcification of the gallbladder wall.",
  morphology: "Gross: The gallbladder wall is brittle, hard, and has a bluish-white, porcelain-like appearance. The calcification can be patchy or completely encircle the gallbladder. Microscopic: There is extensive dystrophic calcification within the fibrotic and scarred gallbladder wall.",
  clinicalFeatures: "Porcelain gallbladder is usually asymptomatic and is typically discovered as an incidental finding on an abdominal X-ray or CT scan, which shows the calcified gallbladder wall.",
  diagnosis: "The diagnosis is made by imaging. A plain abdominal X-ray or a CT scan clearly demonstrates the calcification of the gallbladder wall.",
  treatment: "Porcelain gallbladder was historically thought to be associated with a very high risk of gallbladder adenocarcinoma (up to 25%), and prophylactic cholecystectomy was universally recommended. However, more recent studies suggest the cancer risk is much lower, particularly for incomplete, patchy calcification. Nevertheless, due to the (albeit small) risk of malignancy and the fact that it represents end-stage inflammatory disease, cholecystectomy is still generally recommended for patients who are good surgical candidates.",
  management: "The decision for surgery is individualized based on the pattern of calcification and the patient's overall health.",
  notes: "Extensive calcification of the gallbladder wall due to chronic cholecystitis. It is associated with an increased risk of gallbladder adenocarcinoma, and cholecystectomy is generally recommended.",
  filters: {
    etiology: ["Chronic Cholecystitis", "Dystrophic Calcification"],
    clinical: ["Asymptomatic", "Incidental Finding"],
    diagnosis: ["X-ray", "CT Scan", "Calcified Wall"],
    treatment: ["Cholecystectomy"]
  }
},

// VII. Exocrine Pancreas
{
  id: "gastro61",
  name: "Acute Pancreatitis",
  etiology: ["Gallstones", "Alcohol Abuse", "Hypertriglyceridemia", "ERCP", "Trauma"],
  pathogenesis: "Acute pancreatitis is acute inflammation and autodigestion of the pancreas. It is initiated by an event that injures acinar cells and leads to the inappropriate, premature activation of pancreatic digestive enzymes (particularly trypsin) within the pancreas itself. Activated trypsin then activates other proenzymes (e.g., proelastase, prophospholipase), leading to a cascade of enzymatic digestion of the pancreatic parenchyma and peripancreatic fat. This causes an intense inflammatory response, edema, fat necrosis, and hemorrhage.",
  morphology: "The morphologic changes depend on the severity. Mild (edematous) pancreatitis is characterized by interstitial edema and focal fat necrosis (chalky white deposits from saponification). Severe (necrotizing) pancreatitis is marked by extensive necrosis of pancreatic parenchyma and hemorrhage. Fat necrosis is caused by lipases breaking down triglycerides into fatty acids, which then combine with calcium to form soap (saponification), leading to hypocalcemia.",
  clinicalFeatures: "The cardinal symptom is the acute onset of severe, constant, boring epigastric abdominal pain that often radiates to the back. The pain is typically relieved by leaning forward. Nausea and vomiting are common. On exam, there is epigastric tenderness. In severe cases, patients can be hypotensive and tachycardic. Cullen's sign (periumbilical ecchymosis) and Grey Turner's sign (flank ecchymosis) are rare signs of retroperitoneal hemorrhage in severe necrotizing pancreatitis.",
  diagnosis: "The diagnosis requires two of the following three criteria: 1) Characteristic acute epigastric pain radiating to the back, 2) Serum amylase and/or lipase levels elevated to ≥3 times the upper limit of normal (lipase is more specific), and 3) Characteristic findings of pancreatitis on cross-sectional imaging (CT or MRI). A contrast-enhanced CT scan is the best imaging modality for assessing severity and detecting complications like necrosis or pseudocysts.",
  treatment: "Treatment is supportive. The cornerstones are aggressive intravenous fluid resuscitation to maintain organ perfusion, pain control (with IV opioids), and bowel rest (NPO). Most cases are mild and resolve with supportive care in a few days. Patients with severe necrotizing pancreatitis require ICU admission for management of systemic complications like ARDS and renal failure. If the cause is gallstones, cholecystectomy should be performed after recovery.",
  management: "Complications include the formation of a pancreatic pseudocyst (a collection of fluid and necrotic debris encapsulated by fibrous tissue, not epithelium), pancreatic abscess, and systemic inflammatory response syndrome (SIRS).",
  notes: "Caused by premature activation of trypsin, leading to autodigestion. Presents with severe epigastric pain radiating to the back and elevated lipase. Gallstones and alcohol are the most common causes.",
  filters: {
    etiology: ["Gallstones", "Alcohol", "Hypertriglyceridemia", "Autodigestion"],
    clinical: ["Epigastric Pain Radiating to Back", "Nausea/Vomiting", "Elevated Lipase"],
    diagnosis: ["High Lipase/Amylase", "CT Scan", "Clinical Criteria"],
    treatment: ["IV Fluids", "Pain Control", "Bowel Rest (NPO)"]
  }
},
{
  id: "gastro62",
  name: "Chronic Pancreatitis",
  etiology: ["Alcohol Abuse (most common)", "Idiopathic", "Genetic (CFTR, PRSS1)", "Ductal Obstruction"],
  pathogenesis: "Chronic pancreatitis is a progressive inflammatory condition characterized by irreversible destruction of the exocrine and, later, endocrine pancreas, and its replacement with fibrous tissue. In alcoholic chronic pancreatitis, alcohol is thought to have a direct toxic effect and also to increase the protein concentration of pancreatic secretions, leading to the formation of protein plugs that obstruct small ducts. This obstruction, combined with recurrent episodes of acute inflammation, leads to progressive fibrosis, acinar cell loss, and distortion of the pancreatic ducts.",
  morphology: "Gross: The pancreas is hard, shrunken, and fibrotic. The pancreatic duct is often dilated and contains calcified protein plugs (pancreatic calculi). Cysts or pseudocysts may be present. Microscopic: The key features are extensive fibrosis, a chronic inflammatory infiltrate, and a marked loss of acinar cells. The islets of Langerhans are relatively spared until late in the disease.",
  clinicalFeatures: "The classic triad of symptoms is chronic epigastric pain, pancreatic exocrine insufficiency (leading to malabsorption and steatorrhea), and diabetes mellitus (due to islet cell destruction). The pain can be constant or intermittent and is the most common and debilitating symptom. Weight loss is common due to both malabsorption and fear of eating. Patients have an increased risk of developing pancreatic adenocarcinoma.",
  diagnosis: "Diagnosis can be challenging in early stages. The most specific finding on imaging is the presence of pancreatic calcifications, best seen on a CT scan. MRCP or ERCP can show characteristic ductal changes like strictures and dilations ('chain of lakes' appearance). Tests for exocrine insufficiency, such as a fecal elastase test, can support the diagnosis. Amylase and lipase may be normal or only mildly elevated.",
  treatment: "Treatment is focused on managing the three main complications. Pain management is complex and may involve analgesics, celiac plexus block, or surgical drainage procedures (e.g., Puestow procedure). Exocrine insufficiency is treated with oral pancreatic enzyme replacement therapy (PERT). Diabetes is managed with insulin. Absolute alcohol cessation is critical.",
  management: "Patients require long-term, multidisciplinary care to manage pain, nutrition, and diabetes. They should be monitored for the development of pancreatic cancer.",
  notes: "Irreversible fibrosis and destruction of the pancreas, most commonly due to alcohol abuse. Classic triad is chronic abdominal pain, malabsorption/steatorrhea (exocrine failure), and diabetes (endocrine failure). Pancreatic calcifications on CT are a key finding.",
  filters: {
    etiology: ["Alcohol Abuse", "Idiopathic", "Genetic", "Fibrosis"],
    clinical: ["Chronic Abdominal Pain", "Steatorrhea", "Diabetes Mellitus", "Weight Loss"],
    diagnosis: ["Pancreatic Calcifications (CT)", "MRCP/ERCP", "Fecal Elastase"],
    treatment: ["Pain Management", "Pancreatic Enzyme Replacement", "Insulin", "Alcohol Cessation"]
  }
},
{
  id: "gastro63",
  name: "Pancreatic Ductal Adenocarcinoma",
  etiology: ["Smoking (strongest environmental risk factor)", "Chronic Pancreatitis", "Diabetes Mellitus", "Genetic (BRCA2, Peutz-Jeghers)"],
  pathogenesis: "Pancreatic ductal adenocarcinoma (PDAC) is a highly aggressive malignancy arising from the ductal epithelium of the pancreas. It develops from precursor lesions called pancreatic intraepithelial neoplasias (PanINs). The progression is driven by the accumulation of key mutations, most notably an activating mutation in the KRAS oncogene (present in >95% of cases), followed by inactivation of tumor suppressor genes like CDKN2A (p16), TP53, and SMAD4.",
  morphology: "Most tumors (~70%) arise in the head of the pancreas. Grossly, they are ill-defined, firm, gritty, gray-white masses. They are highly invasive and elicit a strong desmoplastic (fibrous) stromal reaction, which contributes to their aggressive behavior. Microscopically, they are adenocarcinomas composed of poorly formed glands or individual cells embedded in a dense fibrous stroma. Perineural invasion is a characteristic feature.",
  clinicalFeatures: "Symptoms appear late, and the disease is usually advanced at diagnosis. Tumors in the head of the pancreas typically present with painless, progressive jaundice due to obstruction of the common bile duct. This is often associated with a palpable, non-tender gallbladder (Courvoisier's sign). Other symptoms include weight loss, anorexia, and new-onset diabetes. Tumors in the body or tail present even later with weight loss and abdominal pain that may radiate to the back. Trousseau's syndrome (migratory thrombophlebitis) is a classic paraneoplastic sign.",
  diagnosis: "A multiphasic, thin-slice CT scan of the abdomen is the primary imaging modality for diagnosis and staging. It can show the pancreatic mass, ductal dilation, vascular invasion, and metastases. The tumor marker CA 19-9 is often elevated and is useful for monitoring response to therapy, but not for screening. EUS with fine-needle aspiration can be used to obtain a tissue diagnosis.",
  treatment: "Surgical resection (typically a Whipple procedure/pancreaticoduodenectomy for head of pancreas tumors) is the only potentially curative treatment, but only 15-20% of patients are candidates at diagnosis. For resectable disease, adjuvant chemotherapy (e.g., FOLFIRINOX) is given after surgery. For locally advanced, unresectable disease, chemoradiation may be used. For metastatic disease, palliative chemotherapy (FOLFIRINOX or Gemcitabine-based regimens) is the standard of care.",
  management: "Prognosis is extremely poor, with a 5-year survival rate of less than 10%. Palliative care, including pain management and biliary stenting to relieve jaundice, is a critical component of management.",
  notes: "Highly aggressive adenocarcinoma arising from ductal cells, most commonly in the head of the pancreas. Presents late with painless jaundice (head) or weight loss/pain (body/tail). KRAS mutation is nearly universal. Prognosis is dismal.",
  filters: {
    etiology: ["Smoking", "Chronic Pancreatitis", "KRAS Mutation"],
    clinical: ["Painless Jaundice", "Weight Loss", "Abdominal Pain", "Courvoisier's Sign", "High CA 19-9"],
    diagnosis: ["CT Scan", "EUS with FNA", "CA 19-9"],
    treatment: ["Whipple Procedure", "Chemotherapy (FOLFIRINOX)", "Palliative Care"]
  }
},

// VIII. Peritoneum
{
  id: "gastro64",
  name: "Ascites",
  etiology: ["Portal Hypertension (from Cirrhosis)", "Peritoneal Carcinomatosis", "Heart Failure", "Nephrotic Syndrome", "Tuberculosis"],
  pathogenesis: "Ascites is the pathologic accumulation of fluid in the peritoneal cavity. The most common cause is cirrhosis, which leads to portal hypertension. This increases hydrostatic pressure in the portal system, pushing fluid out of the sinusoids. This is compounded by splanchnic vasodilation and activation of the renin-angiotensin-aldosterone system, which causes sodium and water retention. Low oncotic pressure due to hypoalbuminemia (from liver failure or nephrotic syndrome) also contributes. In peritoneal carcinomatosis, tumor cells studding the peritoneum exude protein-rich fluid.",
  morphology: "The peritoneal cavity contains an excess of serous fluid, which can range from a few hundred milliliters to many liters. The character of the fluid helps determine the cause. Fluid from portal hypertension is a transudate (low protein, low cell count). Fluid from malignancy or infection is an exudate (high protein, high cell count).",
  clinicalFeatures: "Patients present with increasing abdominal girth, a feeling of fullness or bloating, and weight gain. Large volumes of fluid can cause shortness of breath due to elevation of the diaphragm. On physical exam, there is abdominal distention, shifting dullness to percussion, and a fluid wave.",
  diagnosis: "The presence of ascites is usually confirmed by abdominal ultrasound. The most important diagnostic step is a paracentesis (aspiration of ascitic fluid) for analysis. Key tests on the fluid include a cell count and differential (to look for infection), albumin, and total protein. The serum-ascites albumin gradient (SAAG) is crucial for determining the cause. A SAAG ≥ 1.1 g/dL is highly indicative of portal hypertension, while a SAAG < 1.1 g/dL suggests other causes like malignancy or TB.",
  treatment: "Treatment is directed at the underlying cause. For ascites due to portal hypertension, the mainstays of treatment are dietary sodium restriction (<2 g/day) and oral diuretics (a combination of spironolactone and furosemide). For large-volume or refractory ascites, therapeutic large-volume paracentesis can be performed. A transjugular intrahepatic portosystemic shunt (TIPS) may be considered for refractory cases.",
  management: "A major complication of ascites is spontaneous bacterial peritonitis (SBP), which requires prompt diagnosis and treatment.",
  notes: "Pathologic fluid in the peritoneal cavity, most commonly caused by portal hypertension secondary to cirrhosis. The SAAG (serum-ascites albumin gradient) is the most useful test to determine its etiology (SAAG ≥ 1.1 suggests portal hypertension).",
  filters: {
    etiology: ["Cirrhosis", "Portal Hypertension", "Malignancy", "Heart Failure"],
    clinical: ["Abdominal Distention", "Shifting Dullness", "Fluid Wave", "Weight Gain"],
    diagnosis: ["Ultrasound", "Paracentesis", "SAAG"],
    treatment: ["Sodium Restriction", "Diuretics (Spironolactone)", "Paracentesis", "TIPS"]
  }
},
{
  id: "gastro65",
  name: "Spontaneous Bacterial Peritonitis (SBP)",
  etiology: ["Infection of ascitic fluid", "E. coli", "Klebsiella pneumoniae", "Streptococcus"],
  pathogenesis: "SBP is an acute bacterial infection of ascitic fluid that occurs in the absence of an intra-abdominal source of infection (like a perforated bowel). It is a common and life-threatening complication in patients with cirrhosis and ascites. The pathogenesis is thought to be translocation of gut bacteria across the bowel wall into the mesenteric lymph nodes and then into the bloodstream, followed by seeding of the susceptible ascitic fluid. The most common causative organisms are gram-negative enteric bacteria.",
  morphology: "The ascitic fluid appears cloudy. Microscopically, there is an intense neutrophilic infiltrate.",
  clinicalFeatures: "The presentation can be subtle. Classic signs include fever, abdominal pain, and tenderness. However, many patients present with only a change in mental status (worsening encephalopathy), acute kidney injury, or general clinical deterioration without specific abdominal signs. A high index of suspicion is required in any cirrhotic patient with ascites who becomes unwell.",
  diagnosis: "The diagnosis is made by diagnostic paracentesis. The definitive criterion for SBP is an ascitic fluid absolute neutrophil count (PMN count) of ≥ 250 cells/mm³. An ascitic fluid culture should also be sent, but it is often negative, and treatment should not be delayed while waiting for the result.",
  treatment: "SBP is a medical emergency requiring prompt treatment with broad-spectrum intravenous antibiotics. The empiric treatment of choice is a third-generation cephalosporin (e.g., Cefotaxime or Ceftriaxone). Intravenous albumin administration has also been shown to reduce the risk of renal failure and improve survival in patients with SBP.",
  management: "Patients who survive an episode of SBP have a very high recurrence rate and should be started on long-term antibiotic prophylaxis (e.g., daily ciprofloxacin or trimethoprim-sulfamethoxazole). SBP is an indication to consider a patient for liver transplantation.",
  notes: "An infection of pre-existing ascitic fluid without an apparent source. Diagnosed by an ascitic fluid neutrophil count ≥ 250 cells/mm³. Requires a high index of suspicion in any deteriorating patient with cirrhosis.",
  filters: {
    etiology: ["Bacterial Translocation", "E. coli", "Cirrhosis", "Ascites"],
    clinical: ["Fever", "Abdominal Pain", "Worsening Encephalopathy", "Renal Failure"],
    diagnosis: ["Paracentesis", "Ascitic Fluid PMN Count >250"],
    treatment: ["Third-Gen Cephalosporin", "IV Albumin", "Prophylactic Antibiotics"]
  }
},
{
  id: "gastro66",
  name: "Pseudomyxoma Peritonei",
  etiology: ["Rupture of a mucinous neoplasm of the appendix", "Low-Grade Appendiceal Mucinous Neoplasm (LAMN)"],
  pathogenesis: "Pseudomyxoma peritonei (PMP) is a rare clinical syndrome characterized by the extensive accumulation of mucinous, gelatinous material ('jelly belly') within the peritoneal cavity. It is almost always caused by the rupture of a mucinous neoplasm of the appendix, most commonly a low-grade appendiceal mucinous neoplasm (LAMN). When the appendix ruptures, the neoplastic mucin-producing cells are disseminated throughout the peritoneum. These cells implant on peritoneal surfaces and continue to produce copious amounts of mucin, which gradually fills the abdominal cavity, compressing organs and causing bowel obstruction.",
  morphology: "Gross: The peritoneal cavity is filled with massive amounts of gelatinous, semi-solid mucus. The omentum is often replaced by a large, cake-like mass of tumor and mucin ('omental caking'). Multiple tumor implants are seen on the peritoneal surfaces. Microscopic: The mucus contains scant strips of bland, well-differentiated, mucinous epithelial cells, consistent with the low-grade nature of the underlying appendiceal neoplasm.",
  clinicalFeatures: "The presentation is often insidious, with patients developing progressive, painless abdominal distention, often mistaken for simple weight gain or ascites. It may be discovered incidentally on imaging or during a hernia repair. Eventually, it can cause symptoms of bowel obstruction or compression of other organs.",
  diagnosis: "Diagnosis is suspected based on imaging (CT or MRI) which shows characteristic scalloping of the liver and spleen margins by the mucinous deposits, along with complex, loculated ascites. The diagnosis is confirmed by histologic examination of the mucinous material and tumor implants obtained at surgery.",
  treatment: "The standard of care is a highly specialized and aggressive treatment approach combining cytoreductive surgery (CRS) with hyperthermic intraperitoneal chemotherapy (HIPEC). CRS involves meticulously removing all visible tumor and mucinous deposits from the peritoneal cavity, which may require resection of multiple organs. This is immediately followed by HIPEC, where heated chemotherapy is circulated throughout the abdomen for 60-90 minutes to kill any remaining microscopic cancer cells.",
  management: "PMP is a slow-growing but ultimately fatal disease if left untreated. The CRS-HIPEC procedure is a major undertaking with significant morbidity but offers the only chance for long-term survival.",
  notes: "A clinical syndrome of 'jelly belly' caused by the rupture of a mucinous neoplasm of the appendix, leading to diffuse peritoneal mucin accumulation. Treatment is aggressive cytoreductive surgery plus HIPEC.",
  filters: {
    etiology: ["Appendiceal Mucinous Neoplasm", "Rupture", "LAMN"],
    clinical: ["Jelly Belly", "Abdominal Distention", "Omental Caking"],
    diagnosis: ["CT Scan", "Scalloping of Liver", "Biopsy"],
    treatment: ["Cytoreductive Surgery (CRS)", "HIPEC"]
  }
}
];
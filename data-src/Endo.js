  const pathoData= [
    // Pituitary Gland Disorders
    // Anterior Pituitary (Adenohypophysis)
    // Hyperpituitarism (Pituitary Adenomas)
  
    {
      id: "Endo1",
      name: "Prolactinoma",
      etiology: ["Pituitary Adenoma", "Sporadic Mutation", "MEN1 Syndrome"],
      pathogenesis: "Prolactinomas arise from a monoclonal expansion of anterior pituitary lactotroph cells, often due to a somatic mutation. These neoplastic cells autonomously secrete prolactin, escaping the normal inhibitory control of dopamine from the hypothalamus. The resulting hyperprolactinemia suppresses the hypothalamic-pituitary-gonadal axis by inhibiting GnRH release, which leads to hypogonadism and infertility.",
      morphology: "Gross: Prolactinomas are classified as microadenomas (<10 mm) or macroadenomas (≥10 mm). They are typically soft, well-circumscribed, and may be tan-brown. Microscopic: The tumor is composed of monomorphic, polygonal cells arranged in sheets or cords with sparse vascularity. The cytoplasm is typically acidophilic or chromophobic. Immunohistochemical staining confirms the presence of prolactin.",
      clinicalFeatures: "In premenopausal women: galactorrhea, amenorrhea, and infertility. In men and postmenopausal women: decreased libido, erectile dysfunction, and symptoms related to mass effect as tumors are often larger at diagnosis. Mass effect from macroadenomas can cause headaches, visual field defects (classically bitemporal hemianopsia), and cranial nerve palsies.",
      diagnosis: "The initial test is a measurement of serum prolactin; levels are typically markedly elevated and proportional to tumor size (>200 ng/mL is highly suggestive). A pituitary MRI with gadolinium is the preferred imaging modality to visualize the adenoma. Formal visual field testing is required if the tumor abuts the optic chiasm. Other causes of hyperprolactinemia (pregnancy, drugs, hypothyroidism) must be excluded.",
      treatment: "First-line treatment is medical therapy with dopamine agonists, which suppress prolactin secretion and shrink the tumor. Cabergoline is preferred due to higher efficacy and a better side-effect profile (e.g., 0.5mg once or twice weekly). Bromocriptine is an alternative. Transsphenoidal surgery is reserved for patients intolerant or resistant to medical therapy, or those with acute complications like pituitary apoplexy. Radiation therapy is a rare third-line option.",
      management: "Management involves regular monitoring of serum prolactin levels and periodic MRI scans to assess tumor response. For women with microadenomas not desiring fertility, oral contraceptives can manage menstrual irregularities. If hypopituitarism is present due to tumor compression, hormone replacement therapy may be necessary. Patients should be monitored for a decrease in bone mineral density.",
      prognosis: "The prognosis is generally excellent. Medical therapy normalizes prolactin levels and shrinks the tumor in the majority of patients. For microadenomas, surgical cure rates are high (around 80-90%), though recurrence is possible. Macroadenomas have a lower surgical cure rate but often respond well to long-term medical management.",
      notes: "Prolactinoma is the most common type of hormone-producing pituitary tumor, accounting for up to 40% of all pituitary adenomas.",
      "filters": {
        etiology: ["Pituitary Adenoma", "Lactotroph Hyperplasia", "MEN1"],
        "clinical": ["Galactorrhea", "Amenorrhea", "Infertility", "Visual Field Defect"],
        diagnosis: ["Serum Prolactin", "Pituitary MRI", "Visual Field Testing"],
        treatment: ["Dopamine Agonists", "Cabergoline", "Transsphenoidal Surgery"]
      }
    },
    {
      id: "Endo2",
      name: "Growth Hormone (GH) Secreting Adenoma",
      etiology: ["Pituitary Adenoma", "Sporadic GNAS1 Mutation", "MEN1 Syndrome", "McCune-Albright Syndrome"],
      pathogenesis: "These adenomas arise from somatotroph cells of the anterior pituitary. About 40% are caused by a somatic activating mutation in the GNAS1 gene, which encodes the alpha subunit of the Gs protein (Gsα). This mutation leads to constitutive activation of adenylyl cyclase and high levels of intracellular cAMP, resulting in uncontrolled cell proliferation and autonomous secretion of Growth Hormone (GH). Persistent GH excess stimulates the liver to produce high levels of insulin-like growth factor 1 (IGF-1), which mediates most of the systemic effects.",
      morphology: "Gross: GH-secreting adenomas are often macroadenomas (≥10 mm) at the time of diagnosis. They are typically well-circumscribed but can be locally invasive. Microscopic: The tumor consists of monomorphic, eosinophilic (acidophilic) cells arranged in sheets or cords. Immunohistochemistry confirms the presence of GH. Some tumors are bimorphous, co-secreting both GH and prolactin.",
      clinicalFeatures: "In children (pre-pubertal): Gigantism, characterized by a generalized increase in body size with disproportionately long arms and legs. In adults (post-pubertal): Acromegaly, featuring insidious onset of soft tissue swelling, enlarged hands and feet (acral enlargement), coarsening of facial features (frontal bossing, prognathism), macroglossia, and deep voice. Systemic effects include hypertension, cardiomegaly, glucose intolerance or overt diabetes mellitus, and degenerative arthritis. Mass effect can cause headaches and visual field defects.",
      diagnosis: "The initial screening test is measurement of serum IGF-1 levels, which are elevated and more stable than pulsatile GH levels. The most specific diagnostic test is the oral glucose tolerance test (OGTT); failure to suppress serum GH levels to <1 ng/mL after a 75g glucose load confirms the diagnosis. Pituitary MRI with gadolinium is used to localize and define the extent of the adenoma.",
      treatment: "The primary treatment is transsphenoidal surgery to resect the adenoma, which is curative in many cases, especially for microadenomas. Medical therapy is used for patients who are not surgical candidates or have persistent disease post-operatively. Options include somatostatin analogs (Octreotide, Lanreotide), GH receptor antagonists (Pegvisomant), and dopamine agonists (Cabergoline). Stereotactic radiosurgery is a third-line option for refractory cases.",
      management: "Long-term management involves monitoring IGF-1 levels to assess for remission or recurrence. Patients require regular evaluation and management of comorbidities, including cardiovascular disease, diabetes, sleep apnea, and arthropathies. Hormone replacement may be needed if surgery causes hypopituitarism.",
      prognosis: "Surgical cure rates are high for microadenomas but lower for macroadenomas. With treatment, life expectancy can approach that of the general population, but mortality is increased if GH/IGF-1 levels are not controlled, primarily due to cardiovascular and cerebrovascular complications.",
      notes: "The failure of GH suppression during an oral glucose tolerance test is the gold standard for diagnosing acromegaly.",
      "filters": {
        etiology: ["GNAS1 Mutation", "Pituitary Adenoma", "Somatotroph Adenoma"],
        "clinical": ["Acromegaly", "Gigantism", "Coarse Facial Features", "Cardiomegaly"],
        diagnosis: ["IGF-1 Level", "Glucose Suppression Test", "Pituitary MRI"],
        treatment: ["Transsphenoidal Surgery", "Octreotide", "Pegvisomant"]
      }
    },
    {
      id: "Endo3",
      name: "ACTH Secreting Adenoma (Cushing Disease)",
      etiology: ["Pituitary Adenoma", "Corticotroph Cell Tumor", "Sporadic Mutation"],
      pathogenesis: "Cushing disease is caused by a pituitary adenoma composed of corticotroph cells that autonomously secrete ACTH. This leads to chronic overstimulation of the adrenal cortices, resulting in bilateral adrenal hyperplasia and excessive production of cortisol. The neoplastic corticotrophs are resistant to the normal negative feedback inhibition by high cortisol levels. This distinguishes it from other causes of Cushing syndrome.",
      morphology: "Gross: These are typically microadenomas (<10 mm) at the time of diagnosis. Microscopic: The adenoma is composed of basophilic cells. Immunohistochemical staining is positive for ACTH. A characteristic finding in the non-neoplastic anterior pituitary is Crooke hyaline change, where keratin filaments accumulate in the cytoplasm of normal corticotrophs due to feedback from high cortisol levels.",
      clinicalFeatures: "Features are due to excess cortisol (Cushing syndrome): central obesity, 'moon' facies, 'buffalo hump,' purple abdominal striae, proximal muscle weakness, hypertension, hyperglycemia, and easy bruising. Other signs include osteoporosis, acne, hirsutism, and menstrual irregularities. Patients may also experience neuropsychiatric symptoms like depression and anxiety.",
      diagnosis: "First, confirm hypercortisolism (e.g., 24-hour urinary free cortisol, late-night salivary cortisol, or low-dose dexamethasone suppression test). Second, determine if it is ACTH-dependent by measuring plasma ACTH (will be normal or elevated). Third, differentiate pituitary from ectopic sources using a high-dose (8 mg) dexamethasone suppression test; suppression of cortisol suggests a pituitary source. Pituitary MRI is performed for localization. If MRI is negative, bilateral inferior petrosal sinus sampling (BIPSS) is the gold standard to confirm a central source of ACTH.",
      treatment: "The first-line treatment is transsphenoidal surgery to selectively resect the adenoma. If surgery fails, options include medical therapy to inhibit steroidogenesis (e.g., Ketoconazole, Metyrapone) or pituitary-directed drugs (Pasireotide). Bilateral adrenalectomy provides a definitive cure for hypercortisolism but requires lifelong hormone replacement and risks Nelson syndrome (growth of the pituitary adenoma). Stereotactic radiosurgery is a third-line option.",
      management: "Post-operative management involves monitoring for remission, indicated by transient adrenal insufficiency. Patients require careful glucocorticoid replacement and tapering. Lifelong follow-up is necessary to monitor for recurrence and manage comorbidities like diabetes, hypertension, and osteoporosis.",
      prognosis: "Surgical remission rates are approximately 70-90% for microadenomas. Untreated Cushing disease is associated with high morbidity and a 5-fold increase in mortality, primarily from cardiovascular events and infections.",
      notes: "Cushing disease specifically refers to Cushing syndrome caused by a pituitary ACTH-secreting adenoma, accounting for about 70% of endogenous Cushing syndrome cases.",
      "filters": {
        etiology: ["Pituitary Adenoma", "Corticotroph Adenoma", "ACTH Overproduction"],
        "clinical": ["Central Obesity", "Moon Facies", "Purple Striae", "Hypertension"],
        diagnosis: ["High-Dose Dexamethasone", "BIPSS", "Urinary Free Cortisol", "ACTH Level"],
        treatment: ["Transsphenoidal Surgery", "Ketoconazole", "Bilateral Adrenalectomy"]
      }
    },
    {
      id: "Endo4",
      name: "TSH Secreting Adenoma",
      etiology: ["Pituitary Adenoma", "Thyrotroph Cell Tumor", "Sporadic Mutation"],
      pathogenesis: "A rare pituitary adenoma arising from thyrotroph cells, which autonomously secrete Thyroid-Stimulating Hormone (TSH). This secretion is not subject to the normal negative feedback by thyroid hormones (T3/T4). The persistent TSH stimulation leads to diffuse hyperplasia of the thyroid gland and excessive production of thyroid hormones, resulting in secondary hyperthyroidism.",
      morphology: "Gross: These are almost always macroadenomas (≥10 mm) at diagnosis, often showing invasive growth. Microscopic: The tumor is composed of chromophobic or basophilic cells. Immunohistochemistry is required to confirm the presence of the TSH beta-subunit.",
      clinicalFeatures: "Patients present with signs and symptoms of hyperthyroidism (thyrotoxicosis), such as weight loss, heat intolerance, palpitations, anxiety, and tremor. A goiter is almost always present. Due to the large tumor size, mass effect symptoms like headaches and visual field defects (bitemporal hemianopsia) are common.",
      diagnosis: "The key diagnostic finding is an elevated serum free T4 and/or T3 level in the setting of a normal or elevated TSH level (inappropriate TSH secretion). This contrasts with primary hyperthyroidism where TSH is suppressed. The alpha-subunit to TSH molar ratio is typically >1. Pituitary MRI with gadolinium is essential to identify the adenoma.",
      treatment: "The primary treatment is transsphenoidal surgery to resect the adenoma. Pre-operatively, patients are often treated with somatostatin analogs (Octreotide, Lanreotide) to control hyperthyroidism and sometimes shrink the tumor. If surgery is not curative, medical therapy with somatostatin analogs is the main treatment. Stereotactic radiosurgery is a third-line option.",
      management: "Post-treatment management involves monitoring thyroid function tests (TSH, free T4) and pituitary imaging to detect recurrence. Patients may develop hypopituitarism after surgery or radiation and require hormone replacement therapy.",
      prognosis: "Surgical remission is achieved in about 60-70% of cases, but is lower for highly invasive tumors. Long-term control of hyperthyroidism is possible for most patients with a combination of surgery, medical therapy, and/or radiation.",
      notes: "This condition represents a rare cause of hyperthyroidism (<1%) and is characterized by the paradoxical finding of high thyroid hormones with a non-suppressed TSH.",
      "filters": {
        etiology: ["Pituitary Adenoma", "Thyrotroph Adenoma", "Inappropriate TSH"],
        "clinical": ["Hyperthyroidism", "Goiter", "Visual Field Defect", "Headache"],
        diagnosis: ["Elevated TSH", "Elevated Free T4", "Pituitary MRI"],
        treatment: ["Transsphenoidal Surgery", "Octreotide", "Radiosurgery"]
      }
    },
  
    // Hypopituitarism
  
    {
      id: "Endo5",
      name: "Hypopituitarism",
      etiology: ["Pituitary Adenoma (Mass Effect)", "Pituitary Surgery/Radiation", "Sheehan Syndrome", "Pituitary Apoplexy", "Infiltrative Disease"],
      pathogenesis: "Hypopituitarism is the deficient secretion of one or more hormones produced by the anterior pituitary. It can result from diseases of the pituitary itself or the hypothalamus. Non-functioning pituitary adenomas are the most common cause in adults, compressing and destroying adjacent normal pituitary tissue. Other causes include iatrogenic damage from surgery or radiation, ischemic necrosis (Sheehan syndrome), hemorrhage (apoplexy), or infiltrative diseases like sarcoidosis or hemochromatosis.",
      morphology: "The morphology depends on the underlying cause. In cases of non-functioning adenomas, a large, destructive tumor is seen. Sheehan syndrome shows an ischemic, shrunken, and fibrotic gland. Pituitary apoplexy is characterized by sudden hemorrhage and necrosis within a pre-existing adenoma.",
      clinicalFeatures: "Clinical features depend on the specific hormones that are deficient. GH deficiency: growth failure (children), central obesity (adults). Gonadotropin (LH/FSH) deficiency: amenorrhea, infertility, decreased libido. TSH deficiency: features of secondary hypothyroidism (fatigue, cold intolerance). ACTH deficiency: features of secondary adrenal insufficiency (fatigue, weakness, postural hypotension); notably, hyperpigmentation is absent. Prolactin deficiency: failure to lactate postpartum.",
      diagnosis: "Diagnosis involves basal hormone measurements (e.g., TSH with free T4, ACTH with cortisol, LH/FSH with testosterone/estradiol). Dynamic or provocative tests are often required to confirm deficiencies, such as the insulin tolerance test (gold standard for GH and ACTH) or ACTH stimulation test (cosyntropin test). Pituitary MRI is crucial to identify the underlying cause.",
      treatment: "Treatment consists of lifelong replacement of the deficient target gland hormones. This includes: glucocorticoids (hydrocortisone, prednisone) for ACTH deficiency, levothyroxine for TSH deficiency, testosterone or estrogen/progestin for gonadotropin deficiency, and recombinant human GH (rhGH) for GH deficiency. The underlying cause, if treatable, should be addressed.",
      management: "Requires careful, lifelong monitoring and dose adjustments of hormone replacement therapies. Patients with ACTH deficiency need education on stress dosing of glucocorticoids during illness or surgery.",
      prognosis: "With appropriate hormone replacement therapy, the prognosis is generally good, and life expectancy can be near-normal. However, quality of life may be affected, and mortality can be slightly increased.",
      notes: "The typical sequence of hormone loss in pituitary compression is 'Go Look For The Adenoma': GH, then LH/FSH, then TSH, then ACTH.",
      "filters": {
        etiology: ["Pituitary Tumor", "Sheehan Syndrome", "Pituitary Apoplexy", "Iatrogenic"],
        "clinical": ["Hormone Deficiency", "Fatigue", "Hypogonadism", "Hypothyroidism"],
        diagnosis: ["Hormone Stimulation Test", "Pituitary MRI", "Low Cortisol"],
        treatment: ["Hormone Replacement", "Hydrocortisone", "Levothyroxine", "Testosterone"]
      }
    },
    {
      id: "Endo6",
      name: "Sheehan Syndrome",
      etiology: ["Postpartum Hemorrhage", "Hypotension", "Ischemic Necrosis"],
      pathogenesis: "Sheehan syndrome is postpartum ischemic necrosis of the anterior pituitary. During pregnancy, the anterior pituitary enlarges due to lactotroph hyperplasia, but its blood supply from the low-pressure hypophyseal portal system does not increase proportionally. If significant postpartum hemorrhage and hypotension occur, the enlarged gland is vulnerable to ischemia and infarction. The posterior pituitary, which has a direct arterial supply, is typically spared.",
      morphology: "Acutely, the anterior pituitary shows coagulative necrosis and hemorrhage. Chronically, the gland becomes shrunken and fibrotic, often leading to an 'empty sella' on imaging.",
      clinicalFeatures: "The classic initial presentation is failure to lactate postpartum (due to prolactin deficiency) and failure to resume menses (amenorrhea, due to gonadotropin deficiency). Other symptoms of hypopituitarism, such as fatigue, cold intolerance (TSH deficiency), and anorexia (ACTH deficiency), may develop insidiously over months or years. Acute adrenal crisis is a rare but life-threatening presentation.",
      diagnosis: "Diagnosis is based on a history of postpartum hemorrhage followed by symptoms of hypopituitarism. Hormone testing will reveal low levels of anterior pituitary hormones and their corresponding target hormones (e.g., low TSH and low T4). Provocative hormone testing may be necessary. Pituitary MRI often shows a partially or completely empty sella turcica.",
      treatment: "Treatment is lifelong hormone replacement therapy for the deficient hormones, including glucocorticoids, levothyroxine, and estrogen/progestin. GH replacement may also be considered in adults.",
      management: "Requires regular monitoring of hormone levels and dose adjustments. Patients need education on stress dosing of glucocorticoids during illness.",
      prognosis: "With timely diagnosis and proper hormone replacement, the prognosis is excellent. The main risk is from undiagnosed adrenal insufficiency, which can be fatal.",
      notes: "The key to diagnosis is the clinical history: a woman who suffers significant blood loss during childbirth and subsequently cannot breastfeed.",
      "filters": {
        etiology: ["Postpartum Hemorrhage", "Pituitary Ischemia", "Hypovolemic Shock"],
        "clinical": ["Failure to Lactate", "Postpartum Amenorrhea", "Hypopituitarism"],
        diagnosis: ["Hormone Panel", "Empty Sella MRI", "Clinical History"],
        treatment: ["Hormone Replacement", "Glucocorticoids", "Levothyroxine"]
      }
    },
    {
      id: "Endo7",
      name: "Pituitary Apoplexy",
      etiology: ["Pituitary Adenoma", "Hemorrhage", "Infarction"],
      pathogenesis: "Pituitary apoplexy is a clinical syndrome caused by sudden hemorrhage or infarction within a pre-existing pituitary adenoma. The rapid expansion of the tumor within the fixed bony sella turcica compresses surrounding structures, including the optic chiasm, cranial nerves in the cavernous sinus, and the remaining normal pituitary tissue, leading to acute hypopituitarism.",
      morphology: "The sella contains an enlarged pituitary gland with extensive hemorrhage and necrosis, typically within a pre-existing adenoma.",
      clinicalFeatures: "This is a medical emergency. The classic presentation is the sudden onset of an excruciating headache ('thunderclap headache'), diplopia (due to cranial nerve III, IV, or VI palsy), and visual disturbances, including bitemporal hemianopsia or complete blindness. Patients may have altered mental status and signs of meningeal irritation. Acute adrenal insufficiency due to ACTH deficiency can cause cardiovascular collapse.",
      diagnosis: "Diagnosis is made clinically and confirmed with imaging. A non-contrast CT scan of the head may show hemorrhage in the sella. Pituitary MRI is the most sensitive imaging modality, showing a sellar mass with signs of hemorrhage and necrosis. Endocrine evaluation should be performed urgently to assess for adrenal insufficiency (low cortisol) and other pituitary hormone deficiencies.",
      treatment: "Immediate management focuses on hemodynamic stabilization and administration of high-dose glucocorticoids (e.g., IV hydrocortisone 100 mg) to treat or prevent acute adrenal crisis. Urgent surgical decompression via a transsphenoidal approach is indicated for patients with severe or worsening neuro-ophthalmologic signs. Patients without severe deficits may be managed conservatively with close monitoring.",
      management: "After the acute phase, all patients require a complete endocrine evaluation and long-term hormone replacement for any persistent pituitary deficiencies. Regular follow-up with imaging is necessary.",
      prognosis: "Prognosis depends on the severity of the initial presentation and the timeliness of treatment. Mortality is low with modern management, but permanent hypopituitarism is common. Visual and cranial nerve function can recover significantly after surgical decompression.",
      notes: "Pituitary apoplexy is a neurosurgical and endocrine emergency, often occurring in a patient with a previously undiagnosed pituitary macroadenoma.",
      "filters": {
        etiology: ["Adenoma Hemorrhage", "Pituitary Infarction", "Sellar Expansion"],
        "clinical": ["Thunderclap Headache", "Diplopia", "Visual Loss", "Adrenal Crisis"],
        diagnosis: ["Pituitary MRI", "Low Cortisol", "Clinical Presentation"],
        treatment: ["High-Dose Steroids", "Surgical Decompression", "Hormone Replacement"]
      }
    },
  
    // Posterior Pituitary (Neurohypophysis)
  
    {
      id: "Endo8",
      name: "Diabetes Insipidus (Central)",
      etiology: ["Idiopathic", "Head Trauma", "Pituitary Surgery", "Hypothalamic Tumor"],
      pathogenesis: "Central Diabetes Insipidus (CDI) results from deficient secretion of antidiuretic hormone (ADH, vasopressin) from the posterior pituitary. ADH normally acts on V2 receptors in the renal collecting ducts to promote water reabsorption via aquaporin-2 channels. Without ADH, the collecting ducts are impermeable to water, leading to the excretion of large volumes of dilute urine (polyuria) and a compensatory increase in thirst (polydipsia).",
      morphology: "The morphology depends on the underlying cause. In cases of trauma or surgery, there may be damage to the hypothalamus or pituitary stalk. Tumors like craniopharyngiomas may be present. In idiopathic cases, there may be lymphocytic inflammation of the stalk and posterior pituitary (lymphocytic infundibuloneurohypophysitis).",
      clinicalFeatures: "The hallmark symptoms are intense polyuria (excretion of 4 to 20 liters of urine per day) and extreme polydipsia, with a craving for cold water. If the thirst mechanism is intact and water is accessible, serum sodium remains near-normal. If water intake is inadequate, severe hypernatremia and dehydration can develop, leading to confusion, seizures, and coma.",
      diagnosis: "Diagnosis involves documenting polyuria with a low urine osmolality (<300 mOsm/kg) in the presence of a high-normal or elevated plasma osmolality and serum sodium. The key diagnostic test is the water deprivation test. In CDI, the patient continues to produce a large volume of dilute urine despite dehydration. The test is followed by administration of desmopressin (an ADH analog); a subsequent increase in urine osmolality (>50%) confirms a central cause.",
      treatment: "Treatment is with hormone replacement using desmopressin (DDAVP), a synthetic analog of ADH. It can be administered orally, intranasally, or parenterally. Dosing is titrated to control polyuria without causing hyponatremia.",
      management: "Management involves patient education on balancing fluid intake with desmopressin dosage. Patients should be monitored for signs of hyponatremia (from over-treatment) or hypernatremia (from under-treatment). The underlying cause of CDI should be investigated and treated if possible.",
      prognosis: "The prognosis is excellent with desmopressin replacement therapy. Morbidity and mortality are related to the underlying cause or to complications from severe hypernatremia in patients with impaired thirst or access to water.",
      notes: "The defining feature of Central DI is the excretion of large volumes of dilute urine that concentrates appropriately after the administration of desmopressin.",
      "filters": {
        etiology: ["ADH Deficiency", "Head Trauma", "Pituitary Surgery", "Idiopathic"],
        "clinical": ["Polyuria", "Polydipsia", "Hypernatremia", "Dilute Urine"],
        diagnosis: ["Water Deprivation Test", "Desmopressin Challenge", "Low Urine Osmolality"],
        treatment: ["Desmopressin (DDAVP)", "Hormone Replacement", "Fluid Management"]
      }
    },
    {
      id: "Endo9",
      name: "Syndrome of Inappropriate ADH (SIADH)",
      etiology: ["Ectopic ADH Production (Small Cell Lung Cancer)", "CNS Disorders", "Pulmonary Disease", "Drugs (e.g., SSRIs, Carbamazepine)"],
      pathogenesis: "SIADH is characterized by excessive secretion of ADH from the posterior pituitary or an ectopic source, which is not suppressed by low plasma osmolality. The continuous release of ADH leads to excessive water reabsorption in the renal collecting ducts. This results in a dilutional hyponatremia, plasma hypo-osmolality, and an inappropriately concentrated urine. Despite water retention, volume expansion is minimal due to natriuretic mechanisms, so patients are typically euvolemic.",
      morphology: "There are no specific morphologic changes in the pituitary or kidney. The underlying cause, such as a small cell lung carcinoma, may be identified.",
      clinicalFeatures: "Symptoms are primarily related to hyponatremia and the resulting cerebral edema. Mild or chronic hyponatremia may be asymptomatic or cause nausea and malaise. As sodium levels fall further or more rapidly, symptoms progress to headache, confusion, lethargy, and eventually seizures, coma, and death. Patients are clinically euvolemic (no edema or ascites).",
      diagnosis: "The diagnosis of SIADH is based on the Bartter-Schwartz criteria: 1) Hyponatremia (serum Na+ <135 mEq/L) with corresponding plasma hypo-osmolality (<275 mOsm/kg). 2) Inappropriately concentrated urine (urine osmolality >100 mOsm/kg). 3) Clinical euvolemia. 4) Elevated urinary sodium concentration (>40 mEq/L) on a normal salt diet. Normal adrenal, thyroid, and renal function must be confirmed.",
      treatment: "The cornerstone of treatment is addressing the underlying cause. The primary therapy for SIADH itself is free water restriction (<800-1000 mL/day). For severe symptomatic hyponatremia, hypertonic saline (3% NaCl) may be administered cautiously. Other treatments include salt tablets, loop diuretics, and vasopressin receptor antagonists (e.g., Tolvaptan).",
      management: "Management involves careful monitoring of serum sodium, plasma and urine osmolality, and fluid balance. The rate of correction of chronic hyponatremia should be slow (e.g., <10 mEq/L in 24 hours) to avoid the neurologic complication of osmotic demyelination syndrome (central pontine myelinolysis).",
      prognosis: "The prognosis depends entirely on the underlying cause. SIADH caused by self-limiting conditions or drugs is reversible. When associated with malignancy, the prognosis is often poor.",
      notes: "SIADH is a diagnosis of exclusion characterized by euvolemic hyponatremia with inappropriately concentrated urine.",
      "filters": {
        etiology: ["Ectopic ADH", "Small Cell Lung Cancer", "CNS Disorder", "Drugs"],
        "clinical": ["Hyponatremia", "Euvolemia", "Neurologic Symptoms", "Concentrated Urine"],
        diagnosis: ["Low Serum Osmolality", "High Urine Osmolality", "High Urine Sodium"],
        treatment: ["Fluid Restriction", "Hypertonic Saline", "Tolvaptan"]
      }
    },
  
    // Thyroid Gland Disorders
    // Hyperthyroidism (Thyrotoxicosis)
  
    {
      id: "Endo10",
      name: "Graves Disease",
      etiology: ["Autoimmune", "Genetic Predisposition (HLA-DR3)", "Environmental Factors"],
      pathogenesis: "Graves disease is an autoimmune disorder caused by the production of Thyroid-Stimulating Immunoglobulin (TSI), an IgG antibody that acts as an agonist at the TSH receptor on thyroid follicular cells. Binding of TSI mimics the action of TSH, leading to both uncontrolled production and release of thyroid hormones (T3/T4) and proliferation of thyroid follicular cells (diffuse goiter). The process is not subject to negative feedback. The pathogenesis of ophthalmopathy involves autoimmune inflammation of the extraocular muscles and retro-orbital connective tissue.",
      morphology: "Gross: The thyroid gland is symmetrically enlarged with a beefy-red appearance due to increased vascularity. Microscopic: Follicles are lined by tall, crowded columnar epithelial cells that form small papillae projecting into the colloid. The colloid is pale and scalloped at the margins, reflecting active resorption. A diffuse lymphocytic infiltrate, often with germinal centers, is present in the stroma.",
      clinicalFeatures: "Presents with features of hyperthyroidism: nervousness, heat intolerance, palpitations, weight loss despite increased appetite, and tremor. A diffuse, non-tender goiter is typically present. The three classic extrathyroidal manifestations are: 1) Graves' ophthalmopathy (proptosis, exophthalmos, lid lag), 2) Pretibial myxedema (scaly thickening of skin over the shins), and 3) Thyroid acropachy (digital clubbing).",
      diagnosis: "Diagnosis is confirmed by laboratory tests showing a high serum free T4 and/or T3 with a suppressed TSH level (<0.01 mU/L). The presence of TSH receptor antibodies (TSI or TRAb) is highly specific for Graves' disease. A radioactive iodine uptake (RAIU) scan will show high, diffuse uptake throughout the gland.",
      treatment: "Treatment options include: 1) Anti-thyroid drugs (Thionamides) like Methimazole or Propylthiouracil (PTU). 2) Radioactive iodine (I-131) ablation. 3) Thyroidectomy. Beta-blockers (e.g., Propranolol) are used for symptomatic control. Ophthalmopathy may require glucocorticoids or surgical decompression.",
      management: "Choice of therapy depends on patient age, preference, and severity of disease. After I-131 or surgery, patients will require lifelong levothyroxine replacement for resultant hypothyroidism.",
      prognosis: "The prognosis is generally good with treatment. Remission can be achieved with anti-thyroid drugs in about 50% of patients, but relapse is common. I-131 and surgery offer definitive control but result in permanent hypothyroidism.",
      notes: "Graves' disease is the most common cause of endogenous hyperthyroidism and is defined by the triad of thyrotoxicosis, ophthalmopathy, and dermopathy (pretibial myxedema).",
      "filters": {
        etiology: ["Autoimmune", "TSH Receptor Antibody", "HLA-DR3"],
        "clinical": ["Hyperthyroidism", "Diffuse Goiter", "Exophthalmos", "Pretibial Myxedema"],
        diagnosis: ["Suppressed TSH", "Elevated Free T4", "TSI Antibodies", "RAIU Scan"],
        treatment: ["Methimazole", "Radioactive Iodine", "Thyroidectomy", "Beta-blockers"]
      }
    },
  // here

    {
      id: "Endo11",
      name: "Toxic Multinodular Goiter",
      etiology: ["Chronic Iodine Deficiency", "Somatic Mutations", "Long-standing Goiter"],
      pathogenesis: "Toxic multinodular goiter (TMNG) arises from a long-standing simple goiter. Recurrent episodes of follicular cell hyperplasia and involution lead to the formation of multiple nodules. Over time, some of these nodules develop somatic mutations (most commonly in the TSH receptor gene) that confer autonomous function. These 'hot' nodules produce thyroid hormone independent of TSH stimulation, eventually leading to hyperthyroidism when hormone output exceeds the body's needs.",
      morphology: "Gross: The thyroid gland is markedly enlarged, asymmetric, and nodular. The nodules vary in size and may show areas of hemorrhage, fibrosis, and calcification. Microscopic: The appearance is variable, with some nodules composed of colloid-rich, flattened follicles and others showing features of hyperplasia, but without the diffuse changes or lymphocytic infiltrate of Graves' disease.",
      clinicalFeatures: "Patients are typically older (>50 years) with a long history of goiter. The onset of hyperthyroidism is insidious. Symptoms are often milder than in Graves' disease and are frequently cardiovascular (atrial fibrillation, palpitations) or constitutional (weight loss, fatigue). Obstructive symptoms from the large goiter, such as dysphagia, dyspnea, or stridor, can occur. Extrathyroidal manifestations like ophthalmopathy are absent.",
      diagnosis: "Lab tests show a suppressed TSH with elevated or high-normal free T4/T3 levels. TSH receptor antibodies are absent. A radioactive iodine uptake (RAIU) scan is the key diagnostic imaging test, revealing a patchy uptake pattern with multiple areas of increased uptake ('hot' nodules) and suppression of the surrounding non-autonomous tissue.",
      treatment: "Definitive treatments are radioactive iodine (I-131) ablation or surgery (total or near-total thyroidectomy). I-131 is often preferred in elderly patients. Surgery is preferred for patients with large goiters causing compressive symptoms or if there is a suspicion of malignancy. Anti-thyroid drugs (Methimazole) can be used to control hyperthyroidism pre-operatively or if definitive therapy is contraindicated.",
      management: "Patients treated with I-131 or surgery will likely develop hypothyroidism and require lifelong levothyroxine replacement. Beta-blockers can be used for symptom control.",
      prognosis: "The prognosis is excellent with definitive treatment. The main risks are related to untreated hyperthyroidism (e.g., atrial fibrillation, osteoporosis) or complications from the large goiter.",
      notes: "TMNG is a cause of hyperthyroidism in older individuals, characterized by autonomously functioning nodules developing in a pre-existing multinodular goiter.",
      "filters": {
        etiology: ["Long-standing Goiter", "Somatic Mutation", "Iodine Deficiency"],
        "clinical": ["Hyperthyroidism", "Multinodular Goiter", "Atrial Fibrillation", "Compressive Symptoms"],
        diagnosis: ["Suppressed TSH", "Patchy RAIU Scan", "Nodular Goiter"],
        treatment: ["Radioactive Iodine", "Thyroidectomy", "Methimazole"]
      }
    },
    {
      id: "Endo12",
      name: "Toxic Adenoma",
      etiology: ["Somatic Mutation (TSH Receptor, GNAS)", "Follicular Neoplasm"],
      pathogenesis: "A toxic adenoma is a solitary, autonomously functioning thyroid nodule that produces excess thyroid hormone. It is a benign neoplasm (a follicular adenoma) that has acquired a somatic activating mutation in the TSH signaling pathway, most commonly in the TSH receptor gene or the GNAS gene. This mutation leads to constitutive hormone production independent of TSH stimulation. The excess T3/T4 suppresses pituitary TSH, which in turn suppresses the function of the surrounding normal thyroid tissue.",
      morphology: "Gross: A solitary, well-demarcated, encapsulated nodule is seen, distinct from the surrounding compressed, non-neoplastic thyroid parenchyma. Microscopic: The adenoma is composed of uniform follicles that are often different in appearance from the adjacent normal thyroid tissue. There is no capsular or vascular invasion.",
      clinicalFeatures: "Patients present with signs and symptoms of mild to moderate hyperthyroidism. A single, palpable thyroid nodule may be noted on physical exam. Extrathyroidal manifestations of Graves' disease are absent.",
      diagnosis: "Laboratory findings include a suppressed TSH with an elevated free T4 and/or T3. The key imaging study is a radioactive iodine uptake (RAIU) scan, which classically shows a focal area of intense uptake corresponding to the nodule (a 'hot' nodule) with diminished or absent uptake in the rest of the gland ('cold' surrounding tissue).",
      treatment: "Definitive treatment options are radioactive iodine (I-131) ablation or surgical removal of the nodule (lobectomy or thyroidectomy). I-131 is effective as the 'hot' nodule preferentially takes up the iodine, destroying it while sparing the suppressed surrounding tissue. Surgery is also curative. Percutaneous ethanol injection or radiofrequency ablation are less common alternatives.",
      management: "After I-131, the suppressed normal thyroid tissue often recovers function, and many patients remain euthyroid. After a lobectomy, the remaining lobe is usually sufficient to maintain euthyroidism. Lifelong levothyroxine is required after a total thyroidectomy.",
      prognosis: "The prognosis is excellent, as the condition is benign and curable with definitive treatment.",
      notes: "The classic finding for a toxic adenoma is a solitary 'hot' nodule on a radioactive iodine scan.",
      "filters": {
        etiology: ["Somatic Mutation", "Follicular Adenoma", "TSH Receptor Mutation"],
        "clinical": ["Hyperthyroidism", "Solitary Thyroid Nodule", "Palpable Nodule"],
        diagnosis: ["Suppressed TSH", "Hot Nodule on RAIU", "Focal Iodine Uptake"],
        treatment: ["Radioactive Iodine", "Surgical Lobectomy", "Radiofrequency Ablation"]
      }
    },
    {
      id: "Endo13",
      name: "Subacute (Granulomatous) Thyroiditis (de Quervain)",
      etiology: ["Viral Infection", "Post-viral Inflammation", "URI Prodrome"],
      pathogenesis: "Subacute thyroiditis is believed to be triggered by a viral infection (e.g., Coxsackievirus, mumps) that leads to an inflammatory process in the thyroid gland. The inflammation causes damage to thyroid follicular cells, resulting in the unregulated release of large quantities of pre-formed thyroid hormone into the circulation. This causes a transient hyperthyroid phase. As hormone stores are depleted and the gland recovers, a transient hypothyroid phase may follow before a return to normal function.",
      morphology: "Gross: The gland may be unilaterally or bilaterally enlarged and firm. Microscopic: The characteristic feature is extensive disruption of thyroid follicles with an inflammatory infiltrate containing neutrophils, lymphocytes, and plasma cells. Most importantly, there are multinucleated giant cells surrounding fragments of colloid, forming granuloma-like structures. Fibrosis occurs in later stages.",
      clinicalFeatures: "The hallmark is a painful, tender, and enlarged thyroid gland, with pain often radiating to the jaw or ear. It is often preceded by an upper respiratory infection. The clinical course follows distinct phases: 1) Hyperthyroid phase (weeks): abrupt onset of neck pain and thyrotoxic symptoms. 2) Euthyroid phase. 3) Hypothyroid phase (weeks to months). 4) Recovery phase.",
      diagnosis: "During the hyperthyroid phase, TSH is suppressed, and T4/T3 are elevated. Inflammatory markers like ESR and CRP are markedly elevated. A key diagnostic feature is a very low or absent radioactive iodine uptake (RAIU) during the thyrotoxic phase, reflecting the damaged follicular cells' inability to trap iodine.",
      treatment: "Treatment is supportive. For mild to moderate pain, high-dose NSAIDs are used. For severe pain, corticosteroids (e.g., Prednisone 40mg/day with a slow taper) provide rapid relief. Beta-blockers can be used to manage hyperthyroid symptoms. Anti-thyroid drugs are not effective as the hyperthyroidism is due to hormone release, not overproduction. Levothyroxine may be needed temporarily during the hypothyroid phase.",
      management: "The condition is self-limited, and management involves monitoring thyroid function tests through the different phases. Most patients recover normal thyroid function within a year.",
      prognosis: "The prognosis is excellent. Over 95% of patients have a complete recovery. Permanent hypothyroidism is rare.",
      notes: "The key features are a painful thyroid gland, markedly elevated ESR, and a near-absent radioactive iodine uptake during the initial hyperthyroid phase.",
      "filters": {
        etiology: ["Viral Infection", "Post-viral", "Inflammatory"],
        "clinical": ["Painful Thyroid", "Neck Pain", "Transient Hyperthyroidism", "Fever"],
        diagnosis: ["Elevated ESR", "Low RAIU", "Suppressed TSH"],
        treatment: ["NSAIDs", "Corticosteroids", "Beta-blockers"]
      }
    },
  
    // Hypothyroidism
  
    {
      id: "Endo14",
      name: "Hashimoto's Thyroiditis",
      etiology: ["Autoimmune", "Genetic Predisposition (HLA-DR3, HLA-DR5)"],
      pathogenesis: "Hashimoto's is an autoimmune disease resulting in progressive destruction of thyroid follicular cells and gradual thyroid failure. It is mediated by autoreactive CD8+ cytotoxic T cells, cytokine-mediated cell death (via CD4+ T cells), and anti-thyroid antibodies (anti-thyroid peroxidase and anti-thyroglobulin). This leads to infiltration of the gland by lymphocytes and plasma cells, follicular cell destruction (apoptosis), and eventual fibrosis, causing hypothyroidism. An initial transient hyperthyroid phase ('Hashitoxicosis') can occur due to follicular cell rupture.",
      morphology: "Gross: The thyroid is diffusely and symmetrically enlarged, with a pale, tan, firm, and rubbery cut surface. Microscopic: The key features are extensive lymphocytic and plasma cell infiltration with germinal center formation. Thyroid follicles are atrophic and lined by Hürthle cells (or oncocytes)—enlarged epithelial cells with abundant, eosinophilic, granular cytoplasm. Interstitial fibrosis is also present.",
      clinicalFeatures: "The most common cause of hypothyroidism in iodine-sufficient regions. Patients, typically middle-aged women, present with a painless goiter and features of hypothyroidism: fatigue, weight gain, cold intolerance, constipation, and dry skin. Hashitoxicosis may present initially with transient hyperthyroidism.",
      diagnosis: "Diagnosis is confirmed by laboratory tests showing an elevated TSH and a low free T4 level. The presence of high titers of anti-thyroid peroxidase (anti-TPO) and/or anti-thyroglobulin (anti-Tg) antibodies is characteristic. Low RAIU is expected.",
      treatment: "Treatment is lifelong hormone replacement therapy with levothyroxine (synthetic T4). The dose is adjusted to normalize the serum TSH level.",
      management: "Annual monitoring of TSH levels is recommended once a stable dose of levothyroxine is achieved. Patients should be monitored for other associated autoimmune conditions.",
      prognosis: "Prognosis is excellent with levothyroxine replacement. There is a small increased risk of developing other autoimmune disorders and primary thyroid B-cell lymphoma (MALT lymphoma).",
      notes: "The histologic hallmark is extensive lymphocytic infiltration with germinal centers and Hürthle cell metaplasia.",
      "filters": {
        etiology: ["Autoimmune", "Genetic", "HLA-DR5"],
        "clinical": ["Hypothyroidism", "Painless Goiter", "Fatigue", "Weight Gain"],
        diagnosis: ["Elevated TSH", "Low Free T4", "Anti-TPO Antibodies"],
        treatment: ["Levothyroxine", "Hormone Replacement"]
      }
    },
    {
      id: "Endo15",
      name: "Cretinism (Congenital Hypothyroidism)",
      etiology: ["Iodine Deficiency (Endemic)", "Thyroid Dysgenesis (Sporadic)", "Inborn Errors of Thyroid Synthesis"],
      pathogenesis: "Cretinism refers to hypothyroidism that develops in infancy or early childhood. The lack of thyroid hormone, which is critical for normal development of the skeletal and central nervous systems, leads to severe and irreversible consequences if not treated promptly. Endemic cretinism is caused by maternal iodine deficiency, while sporadic cretinism is most often due to developmental defects of the thyroid gland (thyroid dysgenesis).",
      morphology: "The thyroid gland may be absent (athyreosis), hypoplastic, or located ectopically (e.g., lingual thyroid) in cases of dysgenesis. In endemic goiter, the gland is often enlarged.",
      clinicalFeatures: "Infants may appear normal at birth due to maternal T4. Symptoms develop over weeks to months and include feeding problems, failure to thrive, coarse facial features, a protruding tongue (macroglossia), and an umbilical hernia. The most severe manifestations are profound intellectual disability and impaired skeletal development, resulting in short stature.",
      diagnosis: "Diagnosis is made through newborn screening programs that measure TSH or T4 levels from a heel-prick blood spot. A high TSH and low T4 confirm primary hypothyroidism. Thyroid scans can identify dysgenesis.",
      treatment: "Immediate and lifelong treatment with levothyroxine is essential to prevent irreversible intellectual disability. Dosing is based on weight and adjusted frequently in the first few years of life to maintain TSH and T4 levels in the normal range for age.",
      management: "Requires close monitoring of growth, development, and thyroid function tests to ensure adequate hormone replacement.",
      prognosis: "With early diagnosis through newborn screening and prompt treatment, the prognosis for normal growth and cognitive development is excellent. Delayed treatment results in permanent disability.",
      notes: "The prevention of severe intellectual disability is the primary goal of newborn screening programs for congenital hypothyroidism.",
      "filters": {
        etiology: ["Iodine Deficiency", "Thyroid Dysgenesis", "Congenital"],
        "clinical": ["Intellectual Disability", "Short Stature", "Coarse Facial Features", "Macroglossia"],
        diagnosis: ["Newborn Screening", "Elevated TSH", "Low T4"],
        treatment: ["Levothyroxine", "Hormone Replacement"]
      }
    },
    {
      id: "Endo16",
      name: "Riedel Thyroiditis",
      etiology: ["Fibroinflammatory Process", "IgG4-Related Disease", "Idiopathic"],
      pathogenesis: "Riedel thyroiditis is a rare disorder of unknown etiology, now considered by many to be a manifestation of the systemic IgG4-related disease spectrum. It is characterized by an intense fibrosing inflammatory process that begins in the thyroid and extends into adjacent neck structures, including muscles, nerves, and the trachea. This is a process of destruction and replacement, not an autoimmune attack on follicular cells.",
      morphology: "Gross: The thyroid is replaced by hard, fixed, pale-gray fibrous tissue, making it feel 'rock-hard' or 'woody' and adherent to surrounding structures. Microscopic: The normal thyroid architecture is replaced by dense, fibrous tissue with a sparse inflammatory infiltrate of lymphocytes, plasma cells, and eosinophils. Staining for IgG4 may be positive.",
      clinicalFeatures: "Patients present with a rapidly growing, painless, 'rock-hard' neck mass that is fixed to adjacent tissues. Compressive symptoms are common and include dysphagia, dyspnea, stridor, and hoarseness. Patients are often euthyroid but can become hypothyroid. It can be associated with fibrosis in other parts of the body (e.g., retroperitoneal fibrosis).",
      diagnosis: "The clinical presentation of a fixed, hard goiter often raises suspicion for anaplastic carcinoma. Diagnosis requires an open surgical biopsy to obtain adequate tissue and demonstrate the characteristic fibrosis. Lab tests are non-specific, though inflammatory markers and IgG4 levels may be elevated. TSH is usually normal.",
      treatment: "Treatment is challenging. The primary goal is to relieve compressive symptoms. Surgery is limited to wedge resection to relieve tracheal or esophageal compression, as complete resection is often impossible due to the extensive fibrosis. Medical therapy with corticosteroids is the first-line treatment. Tamoxifen and other immunosuppressive agents (e.g., Rituximab) have also been used.",
      management: "Management focuses on controlling the inflammatory process and monitoring for compressive symptoms. Levothyroxine is given if the patient becomes hypothyroid.",
      prognosis: "The disease is typically slowly progressive but can be self-limiting. The prognosis is variable, with morbidity primarily related to local compressive effects.",
      notes: "Clinically, Riedel thyroiditis is important because it mimics anaplastic thyroid carcinoma due to its hard, fixed nature.",
      "filters": {
        etiology: ["IgG4-Related Disease", "Fibroinflammatory", "Idiopathic"],
        "clinical": ["Rock-hard Goiter", "Fixed Neck Mass", "Compressive Symptoms", "Painless"],
        diagnosis: ["Surgical Biopsy", "Fibrosis", "Elevated IgG4"],
        treatment: ["Corticosteroids", "Tamoxifen", "Surgical Decompression"]
      }
    },
  
    // Thyroid Neoplasms
  
    {
      id: "Endo17",
      name: "Follicular Adenoma",
      etiology: ["Benign Neoplasm", "Somatic Mutations (RAS, TSHR, GNAS)"],
      pathogenesis: "A follicular adenoma is a benign, encapsulated neoplasm showing follicular differentiation. They often arise from somatic mutations in the TSH signaling pathway (TSHR, GNAS) or the RAS proto-oncogene. These mutations lead to clonal proliferation of follicular cells to form a nodule. By definition, they lack the features of malignancy, which are capsular and/or vascular invasion.",
      morphology: "Gross: A solitary, well-circumscribed, encapsulated nodule with a uniform, tan cut surface. The capsule is complete and separates the adenoma from the surrounding normal thyroid tissue. Microscopic: The adenoma is composed of uniform follicles that are distinct from the adjacent non-neoplastic thyroid. The key diagnostic feature is the absence of capsular and vascular invasion, which must be confirmed by extensive sampling of the tumor-capsule interface.",
      clinicalFeatures: "Patients typically present with a painless, palpable, solitary thyroid nodule. The vast majority are non-functional ('cold' nodules). Rarely, they can be hyperfunctioning ('toxic adenoma'), causing thyrotoxicosis.",
      diagnosis: "Diagnosis of a follicular neoplasm is often made by fine-needle aspiration (FNA), but FNA cannot distinguish between a follicular adenoma and a follicular carcinoma because this distinction requires evaluation of the capsule for invasion. Therefore, FNA results often read 'follicular neoplasm' or 'suspicious for follicular neoplasm,' necessitating surgical excision for definitive diagnosis.",
      treatment: "The standard treatment for a nodule diagnosed as a follicular neoplasm on FNA is a diagnostic thyroid lobectomy (removal of the affected lobe). If the final pathology confirms follicular adenoma, no further treatment is needed. If follicular carcinoma is found, a completion thyroidectomy is often performed.",
      management: "After lobectomy for a confirmed adenoma, patients are typically monitored clinically. The remaining lobe is usually sufficient for normal thyroid function.",
      prognosis: "The prognosis is excellent, as this is a benign tumor. There is no risk of metastasis.",
      notes: "The definitive distinction between a follicular adenoma and follicular carcinoma cannot be made on FNA cytology; it requires histologic examination of the entire capsule to rule out invasion.",
      "filters": {
        etiology: ["Benign Neoplasm", "RAS Mutation", "Follicular Cells"],
        "clinical": ["Solitary Nodule", "Painless Mass", "Cold Nodule"],
        diagnosis: ["FNA (Follicular Neoplasm)", "Histology", "Intact Capsule"],
        treatment: ["Thyroid Lobectomy", "Surgical Excision"]
      }
    },
    {
      id: "Endo18",
      name: "Papillary Thyroid Carcinoma",
      etiology: ["Radiation Exposure", "Genetic Mutations (BRAF, RET/PTC)"],
      pathogenesis: "Papillary thyroid carcinoma (PTC) is the most common form of thyroid cancer. The major risk factor is exposure to ionizing radiation, particularly in childhood. The most common genetic alterations are activating mutations in the BRAF gene or chromosomal rearrangements involving the RET or NTRK1 proto-oncogenes (e.g., RET/PTC rearrangements). These mutations activate the MAP kinase signaling pathway, promoting cell growth and proliferation.",
      morphology: "Gross: May be solitary or multifocal, well-circumscribed or infiltrative, and may contain cystic changes and calcification. Microscopic: The diagnosis is made based on characteristic nuclear features, regardless of architecture. These include: finely dispersed chromatin giving an optically clear or 'ground-glass' appearance ('Orphan Annie eye' nuclei), nuclear grooves (longitudinal invaginations), and intranuclear cytoplasmic inclusions (pseudoinclusions). Papillary architecture is common but not required. Psammoma bodies (laminated calcifications) are often present.",
      clinicalFeatures: "Typically presents as a painless, palpable thyroid nodule or a neck mass due to lymph node metastasis. It can be discovered incidentally on imaging. Hoarseness or dysphagia may occur with local invasion.",
      diagnosis: "Fine-needle aspiration (FNA) is highly accurate for diagnosing PTC, as the characteristic nuclear features are visible on cytology. Ultrasound often shows a hypoechoic solid nodule with microcalcifications and irregular margins.",
      treatment: "Treatment typically involves a total or near-total thyroidectomy, often followed by radioactive iodine (I-131) ablation to destroy any remnant thyroid tissue and micrometastases. A central neck lymph node dissection is often performed. Patients require lifelong levothyroxine to suppress TSH (which can stimulate tumor growth) and replace thyroid function.",
      management: "Post-treatment monitoring includes regular physical exams, ultrasound of the neck, and measurement of serum thyroglobulin (Tg) levels, which should be undetectable after total thyroidectomy and I-131 ablation.",
      prognosis: "The prognosis is excellent, with a 10-year survival rate exceeding 95%. Prognosis is less favorable in older patients and those with extensive invasion or distant metastases. PTC has a propensity to spread via lymphatics to cervical lymph nodes, but this does not significantly worsen the generally excellent prognosis.",
      notes: "The diagnosis of papillary carcinoma is based on its unique nuclear features ('Orphan Annie eye' nuclei, grooves, pseudoinclusions), and it is strongly associated with prior radiation exposure.",
      "filters": {
        etiology: ["Radiation Exposure", "BRAF Mutation", "RET/PTC Rearrangement"],
        "clinical": ["Painless Nodule", "Cervical Lymphadenopathy", "Palpable Mass"],
        diagnosis: ["FNA Cytology", "Orphan Annie Eye Nuclei", "Psammoma Bodies"],
        treatment: ["Thyroidectomy", "Radioactive Iodine", "TSH Suppression"]
      }
    },
    {
      id: "Endo19",
      name: "Follicular Thyroid Carcinoma",
      etiology: ["Iodine Deficiency", "Genetic Mutations (RAS, PAX8-PPARG)"],
      pathogenesis: "Follicular thyroid carcinoma (FTC) is the second most common thyroid cancer. Its incidence is higher in areas of dietary iodine deficiency. The most common genetic alterations are mutations in the RAS family of proto-oncogenes or a characteristic t(2;3) chromosomal translocation that creates a PAX8-PPARG fusion gene. These alterations drive neoplastic growth.",
      morphology: "Gross: Appears as a solitary, encapsulated nodule, similar to a follicular adenoma. Microscopic: Composed of relatively uniform cells forming small follicles, resembling normal thyroid. The definitive diagnosis of carcinoma requires the demonstration of capsular invasion (tumor penetrating the full thickness of the capsule) and/or vascular invasion (tumor cells within blood vessels in or beyond the capsule). Based on the extent of invasion, they are classified as minimally invasive or widely invasive.",
      clinicalFeatures: "Usually presents as a slow-growing, painless thyroid nodule. Unlike papillary carcinoma, it tends to metastasize via the bloodstream (hematogenous spread) to distant sites, most commonly bone, lungs, and liver. Lymph node involvement is uncommon.",
      diagnosis: "Fine-needle aspiration (FNA) can identify a 'follicular neoplasm' but cannot distinguish benign from malignant. Definitive diagnosis requires surgical excision (lobectomy or thyroidectomy) and histologic examination of the capsule and surrounding vessels for invasion.",
      treatment: "Treatment typically involves total thyroidectomy, followed by radioactive iodine (I-131) ablation, as follicular cells (even malignant ones) retain the ability to take up iodine. Lifelong TSH suppression with levothyroxine is required.",
      management: "Monitoring is similar to papillary carcinoma, using serum thyroglobulin levels and imaging to detect recurrence or distant metastases.",
      prognosis: "Prognosis depends heavily on the extent of invasion. Minimally invasive FTC has an excellent prognosis, similar to PTC. Widely invasive FTC has a higher rate of distant metastasis and a more guarded prognosis.",
      notes: "Follicular carcinoma is defined by capsular and/or vascular invasion and has a propensity for hematogenous spread, in contrast to the lymphatic spread of papillary carcinoma.",
      "filters": {
        etiology: ["Iodine Deficiency", "RAS Mutation", "PAX8-PPARG Fusion"],
        "clinical": ["Solitary Nodule", "Hematogenous Metastasis", "Bone Metastasis"],
        diagnosis: ["Capsular Invasion", "Vascular Invasion", "Histology after Excision"],
        treatment: ["Total Thyroidectomy", "Radioactive Iodine", "TSH Suppression"]
      }
    },
    {
      id: "Endo20",
      name: "Medullary Thyroid Carcinoma",
      etiology: ["Neuroendocrine Tumor", "Parafollicular C-cells", "RET Proto-oncogene Mutation"],
      pathogenesis: "Medullary thyroid carcinoma (MTC) is a neuroendocrine neoplasm derived from the parafollicular C-cells of the thyroid, which produce calcitonin. Approximately 75-80% of cases are sporadic, while 20-25% are familial, occurring as part of Multiple Endocrine Neoplasia (MEN) syndromes 2A or 2B, or as familial MTC. All familial cases and a subset of sporadic cases are caused by germline or somatic activating mutations in the RET proto-oncogene, respectively.",
      morphology: "Gross: Can be solitary nodules (sporadic) or multifocal and bilateral (familial). Tumors are firm, pale, tan-to-yellow, and may be infiltrative. Microscopic: Composed of polygonal to spindle-shaped cells forming nests, trabeculae, or follicles. A characteristic feature is the presence of acellular amyloid deposits in the stroma, which consist of altered calcitonin molecules. Immunohistochemistry is positive for calcitonin. In familial cases, C-cell hyperplasia is seen in the surrounding thyroid tissue.",
      clinicalFeatures: "May present as a solitary thyroid nodule or as part of a MEN syndrome. The tumor secretes calcitonin, which can cause diarrhea and flushing (paraneoplastic syndrome). It can also produce other hormones like ACTH (causing Cushing syndrome) or VIP. It spreads via both lymphatic and hematogenous routes.",
      diagnosis: "Fine-needle aspiration (FNA) can be suggestive, showing spindle cells and amyloid. The definitive diagnostic marker is an elevated serum calcitonin level, which is highly sensitive and specific. A provocative test with calcium or pentagastrin stimulation can be used in equivocal cases. All patients with MTC should undergo genetic testing for RET mutations to rule out a familial syndrome.",
      treatment: "The primary treatment is total thyroidectomy with comprehensive central and lateral neck lymph node dissection. MTC does not take up iodine, so radioactive iodine therapy is ineffective. External beam radiation may be used for unresectable local disease. For advanced, metastatic disease, targeted therapy with tyrosine kinase inhibitors (e.g., Vandetanib, Cabozantinib) that inhibit RET may be used.",
      management: "Post-operative monitoring relies on serial measurement of serum calcitonin and carcinoembryonic antigen (CEA) levels to detect residual or recurrent disease. If a germline RET mutation is found, family members should be screened. Prophylactic thyroidectomy in childhood is recommended for individuals with high-risk RET mutations (e.g., MEN 2B).",
      prognosis: "Prognosis is variable. Patients with MEN 2A-associated MTC have a better prognosis than those with sporadic disease, while MEN 2B-associated MTC is the most aggressive. The stage at diagnosis is the most important prognostic factor.",
      notes: "Medullary carcinoma arises from parafollicular C-cells, produces calcitonin (which serves as a tumor marker), and is associated with RET proto-oncogene mutations and MEN syndromes 2A and 2B.",
      "filters": {
        etiology: ["RET Mutation", "MEN 2A", "MEN 2B", "Parafollicular C-cells"],
        "clinical": ["Thyroid Nodule", "Diarrhea", "Flushing", "Elevated Calcitonin"],
        diagnosis: ["Serum Calcitonin", "RET Gene Testing", "Amyloid Deposits"],
        treatment: ["Total Thyroidectomy", "Neck Dissection", "Tyrosine Kinase Inhibitors"]
      }
    },
  
    {
      id: "Endo21",
      name: "Anaplastic Thyroid Carcinoma",
      etiology: ["Undifferentiated Malignancy", "Pre-existing Goiter or Carcinoma", "TP53, RAS, BRAF Mutations"],
      pathogenesis: "Anaplastic thyroid carcinoma (ATC) is one of the most aggressive human cancers. It is an undifferentiated tumor composed of malignant thyroid follicular cells. It often arises from a pre-existing, more differentiated thyroid carcinoma (like PTC or FTC) or a long-standing goiter, through the accumulation of additional mutations. Common mutations include those in TP53, BRAF, and RAS, often in combination. This genetic instability drives rapid, uncontrolled growth.",
      morphology: "Gross: Tumors are typically large, bulky, necrotic, and hemorrhagic, with rapid growth and extensive invasion into adjacent neck structures. Microscopic: The tumor is composed of highly anaplastic, pleomorphic cells. Three main patterns can be seen: (1) large, pleomorphic giant cells, (2) spindle cells resembling a sarcoma, and (3) squamoid cells. High mitotic activity, necrosis, and vascular invasion are prominent.",
      clinicalFeatures: "Presents as a rapidly enlarging, bulky neck mass in an older individual (mean age 65). Symptoms of local invasion are common and include dyspnea, dysphagia, hoarseness, and neck pain. The tumor is often fixed and firm on examination. Distant metastases, particularly to the lungs, are present in up to 50% of patients at diagnosis.",
      diagnosis: "Diagnosis is often made by incisional or core needle biopsy, as FNA may only show necrotic or atypical cells. The clinical history of a rapidly expanding mass in an elderly patient is highly suggestive. Imaging (CT/PET) is used to assess the extent of local invasion and distant disease.",
      treatment: "ATC is a medical emergency. Due to its aggressiveness and advanced stage at presentation, treatment is rarely curative and is primarily palliative. The tumor is not responsive to TSH suppression or radioactive iodine. A multimodal approach may be attempted, including: debulking surgery (if feasible) to relieve airway compression, external beam radiation therapy, and systemic chemotherapy. For tumors with a BRAF V600E mutation, targeted therapy with BRAF/MEK inhibitors (Dabrafenib/Trametinib) can provide significant responses.",
      management: "Management is focused on palliation of symptoms, particularly maintaining a patent airway (may require tracheostomy). Hospice and palliative care are central to management.",
      prognosis: "The prognosis is dismal, with a median survival of only 3-6 months. Nearly all patients die from aggressive local disease or distant metastases within a year of diagnosis.",
      notes: "Anaplastic carcinoma is an extremely aggressive malignancy of the elderly that presents as a rapidly growing neck mass and has a very poor prognosis.",
      "filters": {
        etiology: ["Undifferentiated", "TP53 Mutation", "Dedifferentiation"],
        "clinical": ["Rapidly Enlarging Mass", "Compressive Symptoms", "Elderly Patient"],
        diagnosis: ["Biopsy", "Pleomorphic Cells", "Necrosis"],
        treatment: ["Palliative Care", "Radiation", "Chemotherapy", "BRAF Inhibitors"]
      }
    },
  
    // Other Thyroid Disorders
  
    {
      id: "Endo22",
      name: "Goiter (Diffuse and Multinodular)",
      etiology: ["Iodine Deficiency", "Goitrogens", "Autoimmune (Hashimoto's, Graves')", "Genetic Defects"],
      pathogenesis: "A goiter is an enlargement of the thyroid gland. It reflects impaired synthesis of thyroid hormone, most commonly due to dietary iodine deficiency. Low hormone levels lead to a compensatory rise in TSH, which stimulates follicular cell hypertrophy and hyperplasia, causing diffuse goiter. Over time, with fluctuating TSH levels and variable cellular responses, recurrent cycles of hyperplasia and involution lead to the formation of a multinodular goiter (MNG). Some nodules may become autonomous and produce excess hormone, leading to toxic multinodular goiter.",
      morphology: "Diffuse (Simple) Goiter: The gland is symmetrically enlarged and smooth. Microscopically, follicles are initially lined by tall columnar cells with colloid depletion (hyperplastic phase), later becoming large and colloid-filled (colloid involution phase). Multinodular Goiter: The gland is asymmetrically enlarged and nodular. The cut surface shows multiple nodules of varying sizes, some with cystic change, hemorrhage, or calcification. The microscopic appearance is highly variable.",
      clinicalFeatures: "Most patients are euthyroid and present with a visible or palpable neck mass. The main clinical consequences are due to mass effects from the enlarged gland, which can cause airway compression (dyspnea, stridor), esophageal compression (dysphagia), and cosmetic concerns. A large MNG can extend retrosternally. Patients may be euthyroid, hypothyroid (if the underlying cause is Hashimoto's), or hyperthyroid (toxic MNG).",
      diagnosis: "Diagnosis is primarily clinical. Thyroid function tests (TSH, free T4) are performed to assess functional status. Thyroid ultrasound is the primary imaging modality to evaluate the size of the gland and the characteristics of the nodules. Fine-needle aspiration (FNA) may be performed on suspicious nodules to rule out malignancy.",
      treatment: "Asymptomatic, euthyroid patients with small goiters may be observed. Levothyroxine can be used in an attempt to suppress TSH and reduce goiter size, particularly in iodine-deficient areas. Treatment is indicated for compressive symptoms, suspicion of malignancy, or hyperthyroidism. The definitive treatment is surgery (total or subtotal thyroidectomy). Radioactive iodine can be used to reduce gland volume, especially in poor surgical candidates.",
      management: "Management involves monitoring the size of the goiter with ultrasound and assessing for the development of compressive symptoms or thyroid dysfunction.",
      prognosis: "The prognosis for goiter is generally excellent. The main concerns are the small risk of malignancy within a nodule and the development of compressive symptoms or thyrotoxicosis.",
      notes: "Worldwide, iodine deficiency is the most common cause of goiter. In iodine-sufficient areas, Hashimoto's thyroiditis is the most common cause.",
      "filters": {
        etiology: ["Iodine Deficiency", "TSH Stimulation", "Autoimmune"],
        "clinical": ["Thyroid Enlargement", "Neck Mass", "Compressive Symptoms", "Euthyroid"],
        diagnosis: ["Ultrasound", "TSH Level", "FNA"],
        treatment: ["Observation", "Thyroidectomy", "Radioactive Iodine"]
      }
    },
    {
      id: "Endo23",
      name: "Thyroglossal Duct Cyst",
      etiology: ["Congenital Anomaly", "Embryologic Remnant"],
      pathogenesis: "During embryonic development, the thyroid gland descends from the foramen cecum at the base of the tongue to its final position in the neck. This descent creates a transient tube called the thyroglossal duct. Normally, this duct atrophies and disappears. If a portion of the duct persists, its epithelial lining can secrete fluid, leading to the formation of a thyroglossal duct cyst.",
      morphology: "Gross: A well-circumscribed, unilocular cyst filled with mucoid material. Microscopic: The cyst is lined by stratified squamous epithelium (near the tongue base) or pseudostratified columnar epithelium (lower in the neck). The cyst wall often contains thyroid follicles and a prominent lymphocytic infiltrate.",
      clinicalFeatures: "Presents as a painless, mobile, midline neck mass, typically in a child or young adult. The cyst is characteristically located at or below the level of the hyoid bone. A pathognomonic sign is that the cyst moves upward with protrusion of the tongue or with swallowing, due to its attachment to the base of the tongue via the remnant duct tract. The cyst can become infected, leading to pain, tenderness, and swelling.",
      diagnosis: "Diagnosis is primarily clinical, based on the characteristic location and movement of the mass. Ultrasound can confirm the cystic nature of the mass. CT or MRI may be used to further define the anatomy before surgery.",
      treatment: "The standard treatment is the Sistrunk procedure, which involves surgical excision of the cyst, the central portion of the hyoid bone, and the entire thyroglossal duct tract up to the foramen cecum. Removal of the hyoid bone and the full tract is crucial to prevent recurrence.",
      management: "Management is surgical. If the cyst is infected, it is first treated with antibiotics and possibly incision and drainage before definitive surgical excision.",
      prognosis: "The prognosis is excellent. With a properly performed Sistrunk procedure, the recurrence rate is very low (<5%). There is a very small risk (<1%) of carcinoma (usually papillary carcinoma) arising within the cyst, primarily in adults.",
      notes: "The classic clinical sign is a midline neck mass that elevates upon tongue protrusion.",
      "filters": {
        etiology: ["Congenital", "Embryologic Remnant", "Duct Persistence"],
        "clinical": ["Midline Neck Mass", "Moves with Swallowing", "Pediatric Mass"],
        diagnosis: ["Clinical Exam", "Ultrasound", "Sistrunk Procedure"],
        treatment: ["Sistrunk Procedure", "Surgical Excision"]
      }
    },
  
    // Parathyroid Gland Disorders
  
    {
      id: "Endo24",
      name: "Primary Hyperparathyroidism",
      etiology: ["Parathyroid Adenoma", "Parathyroid Hyperplasia", "Parathyroid Carcinoma"],
      pathogenesis: "Primary hyperparathyroidism is caused by the autonomous overproduction of parathyroid hormone (PTH). In 85-95% of cases, the cause is a solitary parathyroid adenoma. In 5-10% of cases, it is due to diffuse hyperplasia of all four glands. Carcinoma is rare (<1%). The excess PTH leads to hypercalcemia by: (1) increasing bone resorption by osteoclasts, (2) increasing renal tubular reabsorption of calcium, and (3) increasing the synthesis of 1,25-dihydroxyvitamin D, which enhances intestinal calcium absorption.",
      morphology: "Adenoma: A solitary, well-circumscribed, encapsulated, reddish-brown nodule composed of chief cells, with suppression of the remaining parathyroid glands. Hyperplasia: All four glands are enlarged, though often asymmetrically. Microscopically, there is an increase in the number of chief cells, often in a nodular or diffuse pattern.",
      clinicalFeatures: "Most patients are asymptomatic and diagnosed by routine blood tests showing hypercalcemia. Symptomatic disease is classically described as 'bones, stones, groans, and psychiatric overtones.' This includes: bone pain and fractures from osteoporosis or osteitis fibrosa cystica ('brown tumors'); recurrent kidney stones (nephrolithiasis); abdominal pain, constipation, and pancreatitis; and depression, lethargy, and confusion.",
      diagnosis: "The hallmark is hypercalcemia in the setting of an elevated or inappropriately normal serum PTH level. Serum phosphate is typically low, and urinary calcium is high. Pre-operative localization studies, such as a sestamibi scan or ultrasound, are used to identify the location of the adenoma or hyperplastic glands before surgery.",
      treatment: "The only definitive treatment is surgery (parathyroidectomy). Surgery is recommended for all symptomatic patients and for asymptomatic patients who meet certain criteria (e.g., significant hypercalcemia, age <50, reduced bone density, or impaired renal function). For patients who are not surgical candidates, medical management with cinacalcet (a calcimimetic) can lower PTH and calcium levels.",
      management: "Post-operatively, patients are monitored for 'hungry bone syndrome,' a rapid influx of calcium into the bone causing profound hypocalcemia. Calcium and vitamin D supplementation may be required.",
      prognosis: "Surgical cure rates are very high (>95%), especially with pre-operative localization. Bone density often improves after successful surgery.",
      notes: "Primary hyperparathyroidism is the most common cause of hypercalcemia in the outpatient setting.",
      "filters": {
        etiology: ["Parathyroid Adenoma", "Parathyroid Hyperplasia", "Autonomous PTH"],
        "clinical": ["Hypercalcemia", "Kidney Stones", "Bone Pain", "Asymptomatic"],
        diagnosis: ["Elevated PTH", "Hypercalcemia", "Sestamibi Scan"],
        treatment: ["Parathyroidectomy", "Cinacalcet", "Surgical Resection"]
      }
    },
    {
      id: "Endo25",
      name: "Secondary Hyperparathyroidism",
      etiology: ["Chronic Kidney Disease", "Vitamin D Deficiency", "Malabsorption"],
      pathogenesis: "Secondary hyperparathyroidism is a compensatory hypersecretion of PTH in response to chronic hypocalcemia. The most common cause is chronic kidney disease (CKD). In CKD, decreased phosphate excretion leads to hyperphosphatemia, which directly stimulates PTH secretion and complexes with calcium, lowering serum calcium. Additionally, damaged kidneys cannot adequately synthesize 1,25-dihydroxyvitamin D, leading to decreased intestinal calcium absorption. The resulting chronic hypocalcemia causes all four parathyroid glands to become hyperplastic and secrete excess PTH.",
      morphology: "All four parathyroid glands are symmetrically or asymmetrically enlarged (chief cell hyperplasia). The skeletal changes of excess PTH, known as renal osteodystrophy, are prominent.",
      clinicalFeatures: "The clinical features are dominated by the underlying condition (e.g., CKD). Bone and joint pain are common. Unlike primary hyperparathyroidism, serum calcium is low or normal. Serum phosphate is high (in CKD) or low (in vitamin D deficiency). PTH levels are markedly elevated.",
      diagnosis: "Diagnosis is made by finding a markedly elevated PTH level in the setting of low or normal serum calcium and clinical evidence of a cause, such as CKD or severe vitamin D deficiency.",
      treatment: "Treatment is directed at the underlying cause. In CKD, this involves dietary phosphate restriction, phosphate binders (e.g., sevelamer), and supplementation with active vitamin D analogs (e.g., calcitriol). Cinacalcet can be used to decrease PTH secretion. Parathyroidectomy is reserved for severe, refractory cases.",
      management: "Management involves monitoring and controlling serum calcium, phosphate, and PTH levels to prevent the complications of renal osteodystrophy.",
      prognosis: "Prognosis is tied to the management of the underlying chronic disease. Uncontrolled secondary hyperparathyroidism contributes significantly to morbidity and mortality in CKD patients, particularly through cardiovascular calcification.",
      notes: "Secondary hyperparathyroidism is a physiological, compensatory response to chronic hypocalcemia, most commonly seen in chronic kidney disease.",
      "filters": {
        etiology: ["Chronic Kidney Disease", "Vitamin D Deficiency", "Hypocalcemia"],
        "clinical": ["Renal Osteodystrophy", "Bone Pain", "High Phosphate"],
        diagnosis: ["Elevated PTH", "Low/Normal Calcium", "High Phosphate"],
        treatment: ["Phosphate Binders", "Calcitriol", "Cinacalcet"]
      }
    },
    {
      id: "Endo26",
      name: "Tertiary Hyperparathyroidism",
      etiology: ["Prolonged Secondary Hyperparathyroidism", "Chronic Kidney Disease"],
      pathogenesis: "Tertiary hyperparathyroidism occurs when the parathyroid glands, after a long period of stimulation in secondary hyperparathyroidism (usually from end-stage renal disease), develop autonomous function. One or more of the hyperplastic glands undergoes clonal mutation and begins to secrete PTH excessively, independent of serum calcium levels. This results in hypercalcemia, often in a patient who has received a renal transplant (which restores vitamin D synthesis and resolves hyperphosphatemia).",
      morphology: "The morphology is that of irregular, nodular hyperplasia in all four glands, with one or more glands often becoming markedly larger, resembling an adenoma.",
      clinicalFeatures: "The key feature is the development of hypercalcemia in a patient with a history of long-standing secondary hyperparathyroidism. PTH levels are very high. The clinical presentation is similar to primary hyperparathyroidism.",
      diagnosis: "The diagnosis is made by the presence of hypercalcemia with a markedly elevated PTH level in a patient with a history of chronic kidney disease, especially post-renal transplant.",
      treatment: "Treatment is surgical. A subtotal parathyroidectomy (removal of 3.5 glands) or total parathyroidectomy with autotransplantation of a small piece of gland into the forearm is typically performed.",
      management: "Management involves controlling the severe hypercalcemia and preparing the patient for surgery.",
      prognosis: "Surgical treatment is usually curative for the hypercalcemia.",
      notes: "Tertiary hyperparathyroidism represents the development of autonomous PTH secretion and hypercalcemia from long-standing, previously compensatory, parathyroid hyperplasia.",
      "filters": {
        etiology: ["Chronic Secondary HPT", "Autonomous Function", "Post-Renal Transplant"],
        "clinical": ["Hypercalcemia", "Very High PTH", "History of CKD"],
        diagnosis: ["Hypercalcemia with High PTH", "History of Secondary HPT"],
        treatment: ["Subtotal Parathyroidectomy", "Total Parathyroidectomy"]
      }
    },
    {
      id: "Endo27",
      name: "Hypoparathyroidism",
      etiology: ["Surgical Excision (Thyroidectomy)", "Autoimmune Destruction", "DiGeorge Syndrome", "Genetic Mutations"],
      pathogenesis: "Hypoparathyroidism is characterized by deficient PTH secretion, leading to hypocalcemia and hyperphosphatemia. The most common cause by far is iatrogenic, due to the inadvertent removal of or damage to the parathyroid glands during thyroid or neck surgery. Other causes include autoimmune destruction of the glands and congenital absence of the glands, as seen in DiGeorge syndrome (22q11.2 deletion syndrome), which involves failure of the 3rd and 4th pharyngeal pouches to develop.",
      morphology: "In surgical cases, the glands are absent or show postsurgical scarring and fibrosis. In autoimmune cases, there is lymphocytic infiltration. In DiGeorge syndrome, the glands are absent (aplasia).",
      clinicalFeatures: "Symptoms are due to hypocalcemia and neuromuscular irritability. This includes perioral numbness, tingling in the hands and feet (paresthesias), and muscle cramps. Severe hypocalcemia can lead to tetany (carpopedal spasm), laryngospasm, and seizures. Two classic clinical signs are Chvostek's sign (facial muscle twitching when tapping the facial nerve) and Trousseau's sign (carpal spasm induced by inflating a blood pressure cuff). Chronic hypocalcemia can lead to cataracts and basal ganglia calcifications.",
      diagnosis: "The diagnosis is established by finding low serum calcium with a low or undetectable PTH level. Serum phosphate is typically elevated.",
      treatment: "Treatment involves lifelong supplementation with calcium and an active form of vitamin D (e.g., calcitriol), as PTH is required to activate standard vitamin D. The goal is to maintain serum calcium in the low-normal range to avoid hypercalciuria. Recombinant human PTH is available for refractory cases.",
      management: "Requires regular monitoring of serum and urinary calcium levels to balance symptomatic control of hypocalcemia against the risk of kidney stones from hypercalciuria.",
      prognosis: "With careful management, the prognosis is good. The main risks are acute, life-threatening hypocalcemia and long-term complications of therapy, such as renal damage.",
      notes: "The most common cause of hypoparathyroidism is inadvertent surgical removal during thyroidectomy.",
      "filters": {
        etiology: ["Surgical Removal", "Autoimmune", "DiGeorge Syndrome"],
        "clinical": ["Hypocalcemia", "Tetany", "Paresthesias", "Chvostek's Sign"],
        diagnosis: ["Low Calcium", "Low PTH", "High Phosphate"],
        treatment: ["Calcium Supplementation", "Calcitriol", "Recombinant PTH"]
      }
    },
    {
      id: "Endo28",
      name: "Parathyroid Adenoma",
      etiology: ["Benign Neoplasm", "Sporadic", "MEN1 Syndrome", "Cyclin D1 Inversion"],
      pathogenesis: "A parathyroid adenoma is a benign neoplasm of the parathyroid chief cells and is the most common cause (~85-95%) of primary hyperparathyroidism. Most are sporadic and caused by somatic mutations. A key mutation in about 20-30% of cases is a chromosomal inversion that places the Cyclin D1 gene under the control of the PTH gene promoter, leading to overexpression of Cyclin D1 and uncontrolled cell proliferation. They can also be a component of MEN syndromes.",
      morphology: "Gross: Typically a solitary, well-circumscribed, encapsulated, reddish-brown nodule. The remaining three parathyroid glands are usually shrunken and atrophic due to suppression by hypercalcemia. Microscopic: Composed of uniform, polygonal chief cells arranged in sheets or cords, with little to no intervening fat. A rim of compressed, normal parathyroid tissue is often seen outside the capsule.",
      clinicalFeatures: "The clinical features are those of primary hyperparathyroidism, which are most often asymptomatic hypercalcemia. If symptomatic, features include nephrolithiasis, bone pain, osteoporosis, constipation, and neuropsychiatric symptoms ('bones, stones, groans, and psychiatric overtones').",
      diagnosis: "The diagnosis is made in the context of primary hyperparathyroidism (hypercalcemia with elevated or inappropriately normal PTH). Pre-operative localization studies like sestamibi scan and neck ultrasound are used to identify the adenoma's location. Definitive diagnosis is histologic after surgical removal.",
      treatment: "The treatment is focused parathyroidectomy—the surgical removal of the adenomatous gland. This is curative.",
      management: "Intraoperative PTH monitoring is often used to confirm successful removal of all hyperfunctioning tissue. Post-operatively, patients are monitored for hypocalcemia.",
      prognosis: "The prognosis is excellent, with surgical cure rates exceeding 95%.",
      notes: "A parathyroid adenoma is the single most common cause of primary hyperparathyroidism.",
      "filters": {
        etiology: ["Benign Neoplasm", "Cyclin D1", "MEN1"],
        "clinical": ["Primary Hyperparathyroidism", "Hypercalcemia", "Asymptomatic"],
        diagnosis: ["Sestamibi Scan", "Ultrasound", "Elevated PTH"],
        treatment: ["Parathyroidectomy", "Surgical Resection"]
      }
    },
    {
      id: "Endo29",
      name: "Parathyroid Carcinoma",
      etiology: ["Malignant Neoplasm", "Rare", "CDC73/HRPT2 Mutation"],
      pathogenesis: "Parathyroid carcinoma is a rare cause of primary hyperparathyroidism (<1% of cases). It is often associated with mutations in the CDC73 (also known as HRPT2) tumor suppressor gene, which can occur sporadically or as part of the hyperparathyroidism-jaw tumor syndrome. The malignancy leads to profound hypersecretion of PTH.",
      morphology: "Gross: Typically larger than adenomas, appearing as a gray-white, irregular, and firm mass that is often adherent to or invasive into surrounding tissues like the thyroid or strap muscles. Microscopic: The diagnosis of malignancy is challenging and relies on definitive features such as invasion of surrounding tissues (capsular, vascular, or perineural invasion) or the presence of metastases to lymph nodes or distant sites. Histologically, they may show a trabecular pattern, fibrous bands, and increased mitotic activity.",
      clinicalFeatures: "Patients usually present with a more severe form of primary hyperparathyroidism compared to those with adenomas. This includes markedly elevated serum calcium (>14 mg/dL) and PTH levels. A palpable neck mass is present in about 50% of cases, which is uncommon with benign disease. Both bone disease (osteitis fibrosa cystica) and kidney disease are more common and severe.",
      diagnosis: "Parathyroid carcinoma is suspected in a patient with severe hypercalcemia, a very high PTH level, and a palpable neck mass. The diagnosis is confirmed by histology after surgery, based on findings of invasion or metastasis.",
      treatment: "The primary treatment is en bloc surgical resection, which involves removing the tumor along with the ipsilateral thyroid lobe and any involved surrounding tissues. Radical neck dissection may be required if lymph nodes are involved. Recurrence is common.",
      management: "Management of hypercalcemia in recurrent or metastatic disease is challenging and may involve repeated surgeries, radiation therapy, and medical therapy with calcimimetics (cinacalcet) and bisphosphonates.",
      prognosis: "The prognosis is variable. It is an indolent but progressive disease. The 5-year survival rate is approximately 85%, but this drops significantly if distant metastases are present. Recurrence can occur many years after initial surgery.",
      notes: "Parathyroid carcinoma should be suspected in cases of primary hyperparathyroidism with very high calcium levels and a palpable neck mass.",
      "filters": {
        etiology: ["Malignant Neoplasm", "CDC73 Mutation", "HRPT2"],
        "clinical": ["Severe Hypercalcemia", "Palpable Neck Mass", "High PTH"],
        diagnosis: ["Invasion on Histology", "Metastasis", "En Bloc Resection"],
        treatment: ["En Bloc Resection", "Cinacalcet", "Bisphosphonates"]
      }
    },
  
    // Adrenal Gland Disorders
    // Adrenal Cortex - Hyperfunction
  
  
    {
      id: "Endo30",
      name: "Cushing Syndrome",
      etiology: ["Exogenous Glucocorticoids (Iatrogenic)", "ACTH-secreting Pituitary Adenoma (Cushing Disease)", "Ectopic ACTH Production", "Adrenal Adenoma/Carcinoma"],
      pathogenesis: "Cushing syndrome refers to the clinical features resulting from chronic exposure to excess cortisol. It can be ACTH-dependent or ACTH-independent. The most common cause overall is iatrogenic, from the administration of exogenous glucocorticoids. Among endogenous causes, Cushing disease (an ACTH-secreting pituitary adenoma) is the most common (~70%). Ectopic ACTH production (e.g., by small cell lung cancer) and primary adrenal neoplasms (adenoma or carcinoma) that autonomously secrete cortisol are other causes.",
      morphology: "In exogenous/primary adrenal causes, high cortisol suppresses pituitary ACTH, leading to bilateral atrophy of the adrenal cortices (zona fasciculata and reticularis). In Cushing disease or ectopic ACTH, high ACTH causes bilateral diffuse or nodular hyperplasia of the adrenal cortices. A primary adrenal adenoma or carcinoma will be present in ACTH-independent cases, with atrophy of the contralateral adrenal gland.",
      clinicalFeatures: "Central obesity, 'moon' facies, posterior neck fat pad ('buffalo hump'), purple abdominal striae, proximal muscle weakness and wasting, easy bruising, and skin thinning. Systemic effects include hypertension, hyperglycemia or overt diabetes, osteoporosis, and increased risk of infection. Hirsutism and menstrual irregularities can occur. Neuropsychiatric symptoms are common.",
      diagnosis: "Step 1: Confirm hypercortisolism using at least two different first-line tests (e.g., 24-hour urinary free cortisol, late-night salivary cortisol, 1-mg overnight dexamethasone suppression test). Step 2: Determine the source by measuring plasma ACTH. A low/suppressed ACTH level indicates an ACTH-independent adrenal source. A normal or high ACTH level indicates an ACTH-dependent process (pituitary or ectopic). Step 3: If ACTH-dependent, a high-dose dexamethasone suppression test and/or pituitary MRI are used to differentiate a pituitary from an ectopic source.",
      treatment: "Treatment depends on the cause. For iatrogenic Cushing's, gradually taper the glucocorticoid dose. For Cushing disease, transsphenoidal surgery is first-line. For adrenal adenomas/carcinomas, surgical resection (adrenalectomy) is the treatment. For ectopic ACTH syndrome, resect the source tumor if possible. Medical therapy to inhibit steroidogenesis (e.g., ketoconazole, metyrapone) can be used in unresectable cases or as a bridge to surgery.",
      management: "Management involves treating the underlying cause and managing the comorbidities (diabetes, hypertension, osteoporosis). After curative surgery, patients may require temporary or permanent glucocorticoid replacement.",
      prognosis: "Prognosis varies widely with the cause. It is excellent for benign adrenal or pituitary adenomas that are successfully resected. It is poor for adrenal carcinoma and ectopic ACTH from an aggressive malignancy.",
      notes: "The most common cause of Cushing syndrome overall is iatrogenic steroid use; the most common endogenous cause is an ACTH-secreting pituitary adenoma (Cushing disease).",
      "filters": {
        etiology: ["Exogenous Steroids", "Cushing Disease", "Ectopic ACTH", "Adrenal Tumor"],
        "clinical": ["Central Obesity", "Moon Facies", "Purple Striae", "Hypertension"],
        diagnosis: ["Dexamethasone Suppression", "Urinary Free Cortisol", "ACTH Level"],
        treatment: ["Taper Steroids", "Transsphenoidal Surgery", "Adrenalectomy"]
      }
    },
    {
      id: "Endo31",
      name: "Hyperaldosteronism (Conn Syndrome)",
      etiology: ["Adrenal Adenoma (Conn Syndrome)", "Bilateral Adrenal Hyperplasia", "Familial Hyperaldosteronism"],
      pathogenesis: "Primary hyperaldosteronism is characterized by autonomous, excessive secretion of aldosterone from the adrenal cortex, independent of the renin-angiotensin system (RAS). This leads to suppression of plasma renin. The most common cause is a solitary aldosterone-producing adenoma (Conn syndrome), followed by bilateral idiopathic hyperplasia. The excess aldosterone acts on the renal collecting ducts to increase sodium reabsorption (leading to hypertension and volume expansion) and potassium and hydrogen ion excretion (leading to hypokalemia and metabolic alkalosis).",
      morphology: "An aldosterone-producing adenoma is typically a small (<2 cm), solitary, well-circumscribed, golden-yellow nodule. A characteristic feature on microscopy is the presence of spironolactone bodies (eosinophilic, laminated cytoplasmic inclusions) in patients treated with spironolactone. In bilateral hyperplasia, both glands show diffuse or focal hyperplasia.",
      clinicalFeatures: "The classic presentation is the triad of hypertension (often moderate to severe and resistant to treatment), hypokalemia, and metabolic alkalosis. However, many patients may have normal potassium levels. Symptoms of hypokalemia include muscle weakness, fatigue, and paresthesias. Patients do not have significant edema due to the 'aldosterone escape' phenomenon.",
      diagnosis: "The initial screening test is measurement of the plasma aldosterone concentration (PAC) and plasma renin activity (PRA). A high PAC with a suppressed PRA, resulting in a high PAC/PRA ratio (e.g., >20), is suggestive. Confirmatory testing involves demonstrating a lack of aldosterone suppression after a salt load (oral or IV). Once confirmed, a high-resolution adrenal CT scan is performed to distinguish between a unilateral adenoma and bilateral hyperplasia. Adrenal venous sampling may be required if imaging is equivocal.",
      treatment: "For a unilateral adenoma (Conn syndrome), the treatment of choice is unilateral laparoscopic adrenalectomy, which can cure the hypertension and hypokalemia. For bilateral hyperplasia, the treatment is medical, using mineralocorticoid receptor antagonists like spironolactone or eplerenone.",
      management: "Management involves controlling blood pressure and correcting hypokalemia. Patients treated medically require lifelong therapy and monitoring.",
      prognosis: "Prognosis is excellent with appropriate treatment. Surgical removal of an adenoma is often curative. Medical therapy can effectively control the disease in patients with bilateral hyperplasia.",
      notes: "Primary hyperaldosteronism is the most common cause of secondary hypertension and should be suspected in patients with resistant hypertension, especially if accompanied by hypokalemia.",
      "filters": {
        etiology: ["Adrenal Adenoma", "Bilateral Hyperplasia", "Autonomous Aldosterone"],
        "clinical": ["Resistant Hypertension", "Hypokalemia", "Metabolic Alkalosis"],
        diagnosis: ["High Aldosterone", "Low Renin", "High PAC/PRA Ratio", "Adrenal Venous Sampling"],
        treatment: ["Adrenalectomy", "Spironolactone", "Eplerenone"]
      }
    },
    {
      id: "Endo32",
      name: "Congenital Adrenal Hyperplasia (CAH)",
      etiology: ["Autosomal Recessive", "Enzyme Deficiency in Steroidogenesis", "21-Hydroxylase Deficiency"],
      pathogenesis: "CAH is a group of autosomal recessive disorders caused by a deficiency of an enzyme required for cortisol biosynthesis in the adrenal cortex. Over 90% of cases are due to 21-hydroxylase deficiency. The block in cortisol production leads to a loss of negative feedback on the pituitary, resulting in a compensatory increase in ACTH secretion. This causes continuous stimulation and hyperplasia of the adrenal glands and drives the overproduction of steroid precursors proximal to the enzymatic block. These precursors are shunted into the androgen synthesis pathway, leading to excess androgens.",
      morphology: "The adrenal glands are bilaterally hyperplastic, with a thickened, nodular cortex that is often brown due to lipid depletion.",
      clinicalFeatures: "The clinical spectrum depends on the specific enzyme defect and its severity. In classic 21-hydroxylase deficiency: 1) Salt-wasting form (most severe): complete lack of cortisol and aldosterone, leading to life-threatening adrenal crisis, hyponatremia, hyperkalemia, and dehydration in the first few weeks of life. 2) Simple virilizing form: sufficient aldosterone production but androgen excess. Female infants are born with ambiguous genitalia (virilization). Males have normal genitalia but present later in childhood with precocious puberty. 3) Non-classic (late-onset) form: mild deficiency presenting in adolescence or adulthood with hirsutism, acne, or menstrual irregularities in females.",
      diagnosis: "Diagnosis is made by newborn screening or by measuring steroid precursors. For 21-hydroxylase deficiency, the key diagnostic marker is a markedly elevated level of 17-hydroxyprogesterone (17-OHP). An ACTH stimulation test can be used in milder cases.",
      treatment: "Treatment is lifelong hormone replacement with glucocorticoids (e.g., hydrocortisone) to replace cortisol and suppress pituitary ACTH, thereby reducing androgen overproduction. In the salt-wasting form, a mineralocorticoid (fludrocortisone) is also required. Surgical correction of ambiguous genitalia may be performed in females.",
      management: "Requires careful monitoring of growth, development, and hormone levels to balance androgen suppression against the side effects of glucocorticoid excess.",
      prognosis: "With early diagnosis and proper treatment, individuals can have a normal life expectancy. Fertility may be reduced.",
      notes: "The most common form of CAH is 21-hydroxylase deficiency, which is characterized by cortisol deficiency, with or without aldosterone deficiency, and androgen excess.",
      "filters": {
        etiology: ["21-Hydroxylase Deficiency", "Autosomal Recessive", "Enzyme Defect"],
        "clinical": ["Ambiguous Genitalia", "Salt Wasting", "Precocious Puberty", "Hirsutism"],
        diagnosis: ["Elevated 17-OHP", "Newborn Screening", "ACTH Stimulation"],
        treatment: ["Glucocorticoids", "Fludrocortisone", "Hormone Replacement"]
      }
    },
  
    // Adrenal Cortex - Hypofunction
  
    {
      id: "Endo33",
      name: "Addison Disease (Primary Adrenal Insufficiency)",
      etiology: ["Autoimmune Adrenalitis", "Tuberculosis", "Metastatic Cancer", "Adrenal Hemorrhage"],
      pathogenesis: "Addison disease is primary adrenal insufficiency, caused by progressive destruction of the entire adrenal cortex. In developed countries, the most common cause (>80%) is autoimmune adrenalitis. Other causes include infections (especially tuberculosis), metastatic cancer (e.g., from lung), and adrenal hemorrhage. The destruction of all three cortical layers leads to a combined deficiency of glucocorticoids (cortisol), mineralocorticoids (aldosterone), and adrenal androgens.",
      morphology: "In autoimmune adrenalitis, the glands are irregularly shrunken and atrophic, with a lymphocytic infiltrate. In tuberculosis, the glands are enlarged and show caseating granulomas. In metastatic disease, the glands are effaced by tumor.",
      clinicalFeatures: "Symptoms are often insidious and non-specific: progressive weakness, fatigue, weight loss, and gastrointestinal disturbances (nausea, vomiting, abdominal pain). A key feature is hyperpigmentation of the skin and mucous membranes, caused by increased pituitary secretion of ACTH and its precursor, POMC (which also contains melanocyte-stimulating hormone activity). Mineralocorticoid deficiency leads to hyponatremia, hyperkalemia, and postural hypotension. An acute adrenal crisis (Addisonian crisis) is a life-threatening emergency triggered by stress (e.g., infection, surgery), presenting with shock, hypotension, and severe abdominal pain.",
      diagnosis: "The diagnosis is confirmed with the ACTH stimulation test (cosyntropin test). A low basal cortisol level with a failure to increase significantly after administration of synthetic ACTH confirms primary adrenal insufficiency. Other lab findings include a high plasma ACTH level, hyponatremia, and hyperkalemia. Anti-21-hydroxylase antibodies are present in most autoimmune cases.",
      treatment: "Treatment is lifelong hormone replacement with both a glucocorticoid (e.g., hydrocortisone, typically given in divided doses to mimic diurnal rhythm) and a mineralocorticoid (fludrocortisone). Patients must be educated to increase their glucocorticoid dose during times of illness or stress ('stress dosing').",
      management: "Patients should wear a medical alert bracelet. Management involves regular clinical follow-up to monitor for signs of over- or under-replacement.",
      prognosis: "With appropriate hormone replacement and patient education, the prognosis is excellent and life expectancy is normal. The main risk is a fatal adrenal crisis if the condition is unrecognized or improperly managed during stress.",
      notes: "Hyperpigmentation and hyperkalemia are key features that distinguish primary adrenal insufficiency (Addison disease) from secondary (pituitary) adrenal insufficiency.",
      "filters": {
        etiology: ["Autoimmune", "Tuberculosis", "Adrenal Destruction"],
        "clinical": ["Hyperpigmentation", "Hypotension", "Fatigue", "Hyperkalemia", "Adrenal Crisis"],
        diagnosis: ["ACTH Stimulation Test", "High ACTH", "Low Cortisol"],
        treatment: ["Hydrocortisone", "Fludrocortisone", "Stress Dosing"]
      }
    },
    {
      id: "Endo34",
      name: "Waterhouse-Friderichsen Syndrome",
      etiology: ["Neisseria meningitidis Sepsis", "Bacterial Sepsis", "Adrenal Hemorrhage"],
      pathogenesis: "Waterhouse-Friderichsen syndrome is a catastrophic condition characterized by overwhelming bacterial sepsis (classically due to Neisseria meningitidis) leading to massive, bilateral adrenal hemorrhage and infarction. The pathogenesis is thought to involve endotoxin-induced disseminated intravascular coagulation (DIC) and vasculitis, resulting in thrombosis of adrenal vessels and hemorrhagic necrosis of the glands. This causes a sudden loss of all adrenocortical function, leading to acute adrenal crisis.",
      morphology: "Gross: The adrenal glands are massively enlarged and converted into sacs of clotted blood, with near-total effacement of the normal cortical architecture.",
      clinicalFeatures: "The condition presents with the rapid onset of severe septic shock in a previously healthy individual, often a child. This includes high fever, rigors, hypotension, and tachycardia. A characteristic feature is the development of a widespread purpuric rash (purpura fulminans) due to DIC. The patient rapidly progresses to cardiovascular collapse and coma due to the acute adrenal insufficiency.",
      diagnosis: "The diagnosis is primarily clinical, based on the rapid progression of septic shock with a purpuric rash. Blood cultures are critical. Laboratory tests will show evidence of DIC (thrombocytopenia, elevated D-dimer) and adrenal insufficiency (hypoglycemia, hyponatremia, hyperkalemia), although there may not be time to perform a formal ACTH stimulation test.",
      treatment: "This is a medical emergency requiring immediate and aggressive intervention. Treatment includes high-dose intravenous antibiotics, intensive hemodynamic support with fluids and vasopressors, and immediate administration of high-dose glucocorticoids (e.g., IV hydrocortisone) to treat the adrenal crisis.",
      management: "Management occurs in an intensive care unit setting, focusing on reversing shock, treating the infection, and managing DIC.",
      prognosis: "The prognosis is extremely poor, with a very high mortality rate even with aggressive treatment.",
      notes: "This syndrome is defined by massive bilateral adrenal hemorrhage in the setting of overwhelming sepsis, classically caused by Neisseria meningitidis.",
      "filters": {
        etiology: ["Neisseria meningitidis", "Sepsis", "Adrenal Hemorrhage", "DIC"],
        "clinical": ["Septic Shock", "Purpuric Rash", "Adrenal Crisis", "Hypotension"],
        diagnosis: ["Clinical Presentation", "Blood Cultures", "DIC Panel"],
        treatment: ["High-Dose Antibiotics", "IV Steroids", "ICU Support"]
      }
    },
  
    // Adrenal Cortex - Neoplasms
  
    {
      id: "Endo35",
      name: "Adrenocortical Adenoma",
      etiology: ["Benign Neoplasm", "Sporadic"],
      pathogenesis: "Adrenocortical adenomas are benign neoplasms of the adrenal cortex. Most are non-functioning and discovered incidentally on imaging ('incidentalomas'). Functioning adenomas can autonomously produce cortisol (causing Cushing syndrome), aldosterone (causing Conn syndrome), or, rarely, androgens. Their pathogenesis is often linked to sporadic mutations that promote cell growth.",
      morphology: "Gross: Typically solitary, well-circumscribed, encapsulated nodules, usually less than 5 cm in diameter. The cut surface is characteristically homogenous and bright yellow due to high lipid content. Microscopic: Composed of cells that closely resemble normal adrenal cortical cells, arranged in nests or cords. There is no evidence of invasion or necrosis.",
      clinicalFeatures: "If non-functioning, they are asymptomatic. If functioning, the clinical features depend on the hormone produced: Cushing syndrome (cortisol), primary hyperaldosteronism (aldosterone), or virilization (androgens).",
      diagnosis: "Incidentalomas require evaluation to determine if they are functional (hormonal workup) and to assess malignant potential (imaging characteristics). A hormonal workup includes a 1-mg dexamethasone suppression test and measurement of plasma metanephrines and PAC/PRA ratio. On CT, adenomas are typically small (<4 cm), homogenous, and have low density (<10 Hounsfield units) due to high lipid content.",
      treatment: "Functioning adenomas and those with suspicious imaging features should be surgically removed (adrenalectomy). Small (<4 cm), non-functioning adenomas with benign imaging features can be monitored with serial imaging.",
      management: "Post-operative management for a cortisol-producing adenoma requires glucocorticoid replacement until the suppressed contralateral gland recovers.",
      prognosis: "The prognosis for benign adenomas is excellent. Surgical removal is curative.",
      notes: "Most adrenal adenomas are non-functioning 'incidentalomas' discovered on imaging.",
      "filters": {
        etiology: ["Benign Neoplasm", "Sporadic", "Incidentaloma"],
        "clinical": ["Asymptomatic", "Cushing Syndrome", "Conn Syndrome"],
        diagnosis: ["Incidental Finding on CT", "Hormonal Workup", "Low Density on CT"],
        treatment: ["Adrenalectomy", "Observation"]
      }
    },
    {
      id: "Endo36",
      name: "Adrenocortical Carcinoma",
      etiology: ["Malignant Neoplasm", "Sporadic", "Li-Fraumeni Syndrome", "Beckwith-Wiedemann Syndrome"],
      pathogenesis: "Adrenocortical carcinoma (ACC) is a rare but highly aggressive malignancy. Most are sporadic, but they can be associated with hereditary cancer syndromes like Li-Fraumeni (TP53 mutation) and Beckwith-Wiedemann. The majority of ACCs in adults are functional, often co-secreting multiple hormones, with cortisol and androgens being the most common.",
      morphology: "Gross: ACCs are typically large, bulky tumors (>5-6 cm) at diagnosis. They are poorly circumscribed and often show extensive necrosis, hemorrhage, and cystic change. The cut surface is variegated in color (yellow, red, brown). Invasion into surrounding structures, adrenal vein, or vena cava is common. Microscopic: Composed of pleomorphic, anaplastic cells with high mitotic activity. The presence of invasion and metastasis confirms malignancy.",
      clinicalFeatures: "Patients may present with symptoms of a rapidly progressing hormonal excess (e.g., Cushing syndrome plus virilization) or with symptoms related to the large tumor mass, such as abdominal pain or fullness. Non-functioning tumors often present later with metastatic disease.",
      diagnosis: "ACC is suspected in a patient with a large (>4 cm) adrenal mass, especially with heterogeneous appearance, necrosis, or calcification on CT/MRI. A hormonal workup is essential. Biopsy is generally avoided due to the risk of tumor seeding. Diagnosis is confirmed by histology after surgical resection.",
      treatment: "The only potentially curative treatment is complete surgical resection (en bloc adrenalectomy). Adjuvant therapy with mitotane, an adrenolytic agent, is often given. For metastatic or unresectable disease, systemic chemotherapy and mitotane are used for palliation.",
      management: "Requires a multidisciplinary team. Post-operative surveillance for recurrence is critical, using imaging and tumor markers (if the tumor was hormone-secreting).",
      prognosis: "The prognosis is generally poor. The 5-year survival rate is highly dependent on the stage at diagnosis, ranging from >80% for localized disease to <15% for metastatic disease. Recurrence is common even after complete resection.",
      notes: "Adrenocortical carcinoma is a rare, aggressive cancer that typically presents as a large, functional adrenal mass.",
      "filters": {
        etiology: ["Malignant Neoplasm", "Li-Fraumeni Syndrome", "TP53 Mutation"],
        "clinical": ["Large Adrenal Mass", "Rapid Cushing's", "Virilization", "Abdominal Pain"],
        diagnosis: ["Large Heterogeneous Mass", "Histology after Resection", "Hormonal Excess"],
        treatment: ["En Bloc Adrenalectomy", "Mitotane", "Chemotherapy"]
      }
    },
  
    // Adrenal Medulla
  
    {
      id: "Endo37",
      name: "Pheochromocytoma",
      etiology: ["Neuroendocrine Tumor", "Chromaffin Cells", "Hereditary Syndromes (MEN2, VHL, NF1)"],
      pathogenesis: "A pheochromocytoma is a neoplasm of chromaffin cells of the adrenal medulla that synthesizes and secretes catecholamines (epinephrine, norepinephrine). While most are sporadic, up to 40% are associated with hereditary syndromes, including MEN 2A/2B (RET gene), von Hippel-Lindau disease (VHL gene), and Neurofibromatosis type 1 (NF1 gene). The excess catecholamines cause significant hemodynamic and metabolic effects.",
      morphology: "Gross: Tumors are typically well-demarcated, yellow-tan, and may be hemorrhagic or necrotic. The 'Rule of 10s' is a classic (but outdated) description: 10% are extra-adrenal (paragangliomas), 10% are bilateral, 10% are malignant, and 10% occur in children. (The rates of bilaterality and malignancy are higher in hereditary cases). Microscopic: Composed of polygonal to spindle-shaped cells arranged in nests or 'Zellballen', surrounded by a rich vascular network. The cytoplasm is granular and eosinophilic.",
      clinicalFeatures: "The classic triad of symptoms is episodic headaches, sweating, and tachycardia (palpitations). These are often accompanied by severe hypertension, which can be sustained or paroxysmal. Other symptoms include anxiety, tremor, and pallor. A hypertensive crisis can be precipitated by surgery, anesthesia, or certain drugs.",
      diagnosis: "The initial biochemical diagnosis is made by measuring fractionated metanephrines (catecholamine metabolites) in plasma or a 24-hour urine collection. These tests have high sensitivity. Once biochemical evidence is confirmed, imaging with CT or MRI of the abdomen is used to localize the tumor. MIBG scintigraphy or PET scanning can be used to detect extra-adrenal or metastatic disease.",
      treatment: "The definitive treatment is surgical resection of the tumor. Pre-operative medical management is crucial to prevent a life-threatening hypertensive crisis during surgery. This involves: 1) Alpha-adrenergic blockade (e.g., phenoxybenzamine, prazosin) for 10-14 days to control blood pressure and allow for volume expansion. 2) Beta-adrenergic blockade (e.g., propranolol) is added only AFTER adequate alpha-blockade is achieved, to control tachycardia. (Unopposed alpha-stimulation can cause a hypertensive crisis).",
      management: "All patients should be offered genetic testing due to the high rate of hereditary causes. Lifelong follow-up is recommended to monitor for recurrence or new tumors.",
      prognosis: "The prognosis for benign, resected pheochromocytomas is excellent. For malignant (metastatic) pheochromocytoma, the 5-year survival is around 50-60%.",
      notes: "The rule for pre-operative management is 'alpha-blockade before beta-blockade'.",
      "filters": {
        etiology: ["Chromaffin Cell Tumor", "MEN2", "VHL", "NF1"],
        "clinical": ["Episodic Headaches", "Sweating", "Tachycardia", "Hypertension"],
        diagnosis: ["Plasma Metanephrines", "Urine Metanephrines", "Adrenal Mass on CT"],
        treatment: ["Alpha-blockade then Beta-blockade", "Surgical Resection", "Adrenalectomy"]
      }
    },
    {
      id: "Endo38",
      name: "Neuroblastoma",
      etiology: ["Neural Crest Cells", "Sympathetic Nervous System", "N-MYC Amplification"],
      pathogenesis: "Neuroblastoma is a malignant tumor of primitive neural crest cells that form the sympathetic nervous system. It is the most common extracranial solid tumor of childhood, with a median age at diagnosis of 18 months. It can arise anywhere along the sympathetic chain, but most commonly originates in the adrenal medulla. A key genetic factor associated with aggressive disease and poor prognosis is amplification of the N-MYC (MYCN) proto-oncogene.",
      morphology: "Gross: Tumors are soft, lobulated, and gray-tan, often with areas of necrosis, hemorrhage, and calcification. Microscopic: The classic finding is a tumor composed of small, round, blue cells with scant cytoplasm and dark nuclei. A pathognomonic feature is the presence of Homer-Wright rosettes, where tumor cells arrange themselves in a circle around a central space filled with neuropil (neuritic processes).",
      clinicalFeatures: "Presentation is highly variable. Most children present with an abdominal mass, which may be associated with fever, weight loss, and pain. The tumor can metastasize widely, leading to bone pain, periorbital ecchymoses ('raccoon eyes' from orbital metastases), and skin nodules. Some tumors secrete catecholamines, causing hypertension or diarrhea. A unique paraneoplastic syndrome is opsoclonus-myoclonus-ataxia ('dancing eyes, dancing feet').",
      diagnosis: "Diagnosis is suspected based on imaging (CT/MRI) of a mass. It is confirmed by measuring elevated levels of urinary catecholamine metabolites (vanillylmandelic acid, VMA, and homovanillic acid, HVA) and by tissue biopsy. Bone marrow aspiration is performed to check for metastasis.",
      treatment: "Treatment is risk-stratified based on age, stage, and N-MYC status. Low-risk disease may be treated with surgery alone or even observation (as some tumors spontaneously regress). High-risk disease requires intensive multimodal therapy, including induction chemotherapy, surgery, myeloablative chemotherapy with autologous stem cell rescue, radiation, and immunotherapy with anti-GD2 antibodies.",
      management: "Requires a specialized pediatric oncology team. Long-term follow-up is needed to monitor for recurrence and late effects of treatment.",
      prognosis: "Prognosis is highly variable. Children with low-risk disease have an excellent prognosis (>95% survival). Children with high-risk disease (e.g., metastatic disease over 18 months of age, N-MYC amplification) have a much poorer prognosis, with survival rates around 50%.",
      notes: "Neuroblastoma is the most common extracranial solid tumor of childhood, characterized by small round blue cells and elevated urinary VMA/HVA.",
      "filters": {
        etiology: ["Neural Crest Tumor", "N-MYC Amplification", "Pediatric Cancer"],
        "clinical": ["Abdominal Mass", "Raccoon Eyes", "Opsoclonus-Myoclonus", "Elevated VMA/HVA"],
        diagnosis: ["Urinary VMA/HVA", "Biopsy", "Homer-Wright Rosettes", "N-MYC Status"],
        treatment: ["Chemotherapy", "Surgery", "Stem Cell Transplant", "Immunotherapy"]
      }
    },
  
    // Endocrine Pancreas (Islets of Langerhans)
  
    {
      id: "Endo39",
      name: "Type 1 Diabetes Mellitus",
      etiology: ["Autoimmune", "Genetic Predisposition (HLA-DR3, HLA-DR4)", "Environmental Triggers"],
      pathogenesis: "Type 1 Diabetes (T1DM) is an autoimmune disease characterized by the selective destruction of insulin-producing beta cells in the pancreatic islets. This is a T-cell mediated process involving autoreactive CD4+ and CD8+ T cells. A genetic predisposition (strongest association with HLA class II genes DR3 and DR4) combined with a putative environmental trigger (e.g., viral infection) initiates the autoimmune attack. The progressive loss of beta cells leads to an absolute deficiency of insulin.",
      morphology: "The characteristic histologic lesion is insulitis—a lymphocytic infiltrate in and around the islets. Over time, the islets become atrophic and fibrotic, with a marked reduction or absence of beta cells. The exocrine pancreas is normal.",
      clinicalFeatures: "Typically presents in childhood or adolescence with the acute onset of symptoms due to hyperglycemia and ketoacidosis. The classic triad is polyuria (osmotic diuresis), polydipsia (thirst from dehydration), and polyphagia (hunger from cellular starvation). Weight loss is common. The most severe presentation is diabetic ketoacidosis (DKA), a life-threatening state of hyperglycemia, ketosis, and metabolic acidosis, presenting with nausea, vomiting, abdominal pain, Kussmaul respirations, and altered mental status.",
      diagnosis: "Diagnosis is based on one of the following: a fasting plasma glucose ≥126 mg/dL, a random plasma glucose ≥200 mg/dL with symptoms, an oral glucose tolerance test (OGTT) with a 2-hour glucose ≥200 mg/dL, or an HbA1c ≥6.5%. The presence of autoantibodies (e.g., anti-GAD65, anti-islet cell antibodies) can confirm the autoimmune etiology.",
      treatment: "The cornerstone of treatment is lifelong insulin replacement therapy. This is administered via multiple daily injections or a continuous subcutaneous insulin pump. Dosing regimens are designed to provide both basal (long-acting) and prandial (rapid-acting) insulin coverage. Patient education on glucose monitoring, carbohydrate counting, and managing hypoglycemia is critical.",
      management: "Requires a multidisciplinary team. The goal is to maintain blood glucose levels as close to normal as possible to prevent long-term microvascular (retinopathy, nephropathy, neuropathy) and macrovascular (atherosclerosis) complications.",
      prognosis: "With intensive glycemic control, the risk of long-term complications is significantly reduced. However, the disease still carries significant morbidity and a reduced life expectancy compared to the general population.",
      notes: "T1DM is caused by autoimmune destruction of pancreatic beta cells, leading to an absolute insulin deficiency.",
      "filters": {
        etiology: ["Autoimmune", "Beta Cell Destruction", "HLA-DR3/DR4"],
        "clinical": ["Polyuria", "Polydipsia", "Polyphagia", "Diabetic Ketoacidosis (DKA)"],
        diagnosis: ["Hyperglycemia", "HbA1c", "Islet Autoantibodies", "Low C-peptide"],
        treatment: ["Insulin Therapy", "Insulin Pump", "Glucose Monitoring"]
      }
    },
    {
      id: "Endo40",
      name: "Type 2 Diabetes Mellitus",
      etiology: ["Insulin Resistance", "Relative Insulin Deficiency", "Genetic Predisposition", "Obesity"],
      pathogenesis: "Type 2 Diabetes (T2DM) is a complex metabolic disorder characterized by two core defects: (1) Insulin resistance in peripheral tissues (liver, muscle, fat), meaning that normal levels of insulin produce a subnormal biological response. (2) Beta-cell dysfunction, an inability of the pancreas to adequately increase insulin secretion to compensate for the insulin resistance. The pathogenesis involves a strong genetic predisposition combined with environmental factors, most importantly obesity and a sedentary lifestyle. Over time, the sustained demand on beta cells leads to their gradual failure and a relative, then absolute, insulin deficiency.",
      morphology: "The morphologic changes in the pancreas are subtle. A characteristic finding is the deposition of amyloid in the islets. Mild fibrosis may also be present. The long-term complications affect blood vessels throughout the body, leading to macrovascular disease (atherosclerosis) and microvascular disease (hyaline arteriolosclerosis, basement membrane thickening).",
      clinicalFeatures: "Onset is typically insidious in adults, and many patients are asymptomatic for years. It is often discovered on routine screening. Classic symptoms like polyuria and polydipsia may be present but are often mild. Patients are often overweight or obese. A major risk is the development of long-term complications: cardiovascular disease (MI, stroke), nephropathy (leading to end-stage renal disease), retinopathy (leading to blindness), and neuropathy (leading to foot ulcers and amputations). A severe acute complication is Hyperosmolar Hyperglycemic State (HHS), characterized by extreme hyperglycemia and dehydration without significant ketoacidosis.",
      diagnosis: "Diagnostic criteria are the same as for T1DM (fasting glucose ≥126, random glucose ≥200 with symptoms, OGTT ≥200, or HbA1c ≥6.5%).",
      treatment: "The cornerstone of treatment is lifestyle modification, including diet, exercise, and weight loss. If this is insufficient, oral hypoglycemic agents are added. Metformin is the first-line agent; it primarily reduces hepatic glucose production. Other classes include sulfonylureas, GLP-1 receptor agonists, SGLT2 inhibitors, and DPP-4 inhibitors. Many patients eventually require insulin therapy as beta-cell function declines.",
      management: "Focuses on glycemic control (targeting an HbA1c <7%), blood pressure control, and lipid management to reduce the risk of long-term complications. Regular screening for retinopathy, nephropathy, and neuropathy is essential.",
      prognosis: "Prognosis depends on the degree of glycemic control and management of cardiovascular risk factors. T2DM is a major cause of morbidity and mortality worldwide, primarily due to cardiovascular disease.",
      notes: "T2DM is defined by the combination of peripheral insulin resistance and inadequate insulin secretion from beta cells.",
      "filters": {
        etiology: ["Insulin Resistance", "Beta Cell Dysfunction", "Obesity", "Genetic"],
        "clinical": ["Asymptomatic Hyperglycemia", "Obesity", "Cardiovascular Disease", "Neuropathy"],
        diagnosis: ["Hyperglycemia", "HbA1c", "OGTT"],
        treatment: ["Metformin", "Lifestyle Modification", "GLP-1 Agonists", "Insulin"]
      }
    },
  
    // Multiple Endocrine Neoplasia (MEN) Syndromes
  
    {
      id: "Endo41",
      name: "MEN Type 1 (MEN-1)",
      etiology: ["Autosomal Dominant", "Germline MEN1 Gene Mutation", "Tumor Suppressor Gene"],
      pathogenesis: "MEN-1, or Wermer syndrome, is an autosomal dominant disorder caused by a germline inactivating mutation in the MEN1 gene on chromosome 11, which encodes the tumor suppressor protein menin. According to the two-hit hypothesis, a second, somatic mutation inactivates the remaining normal allele in a susceptible endocrine cell, leading to loss of tumor suppression and subsequent neoplastic growth. This results in the development of tumors in multiple endocrine glands.",
      morphology: "The morphology is that of the component tumors. Parathyroid: Multiglandular hyperplasia or multiple adenomas are seen in >90% of patients. Pancreas: Pancreatic neuroendocrine tumors (PNETs) are common, with gastrinomas and insulinomas being the most frequent. Pituitary: Anterior pituitary adenomas, most commonly prolactinomas, occur in about 30-40% of patients.",
      clinicalFeatures: "The clinical presentation is highly variable and depends on which tumors develop and what hormones they secrete. The classic triad is the '3 Ps': 1) Parathyroid tumors (Primary hyperparathyroidism, the most common and earliest manifestation, >90%). 2) Pancreatic neuroendocrine tumors (e.g., gastrinomas causing Zollinger-Ellison syndrome, insulinomas causing hypoglycemia). 3) Pituitary adenomas (e.g., prolactinomas causing galactorrhea/amenorrhea, GH-secreting tumors causing acromegaly). Other associated tumors include carcinoid tumors and adrenal cortical adenomas.",
      diagnosis: "The clinical diagnosis is made in a patient with tumors in two of the three main MEN-1-related endocrine glands. Genetic testing for a germline MEN1 mutation confirms the diagnosis and allows for screening of at-risk family members. Biochemical screening for hyperparathyroidism, hyperprolactinemia, and PNETs (e.g., gastrin, insulin, chromogranin A) is performed in affected individuals and carriers.",
      treatment: "Treatment is directed at the individual tumors. Primary hyperparathyroidism is typically treated with a subtotal (3.5 gland) parathyroidectomy. Pituitary adenomas are treated with medication (e.g., cabergoline for prolactinomas) or surgery. PNETs are managed with surgery and/or medical therapy to control hormone excess (e.g., proton pump inhibitors for gastrinomas).",
      management: "Requires lifelong, regular biochemical and imaging surveillance for the development of new tumors in individuals with a known MEN1 mutation.",
      prognosis: "Life expectancy is reduced, with mortality often related to malignant PNETs or complications from hormonal excess. Surveillance aims to detect and treat tumors at an early stage.",
      notes: "MEN-1 is characterized by the '3 Ps': Parathyroid hyperplasia (>90%), Pancreatic neuroendocrine tumors, and Pituitary adenomas.",
      "filters": {
        etiology: ["MEN1 Gene Mutation", "Autosomal Dominant", "Tumor Suppressor"],
        "clinical": ["Hyperparathyroidism", "Gastrinoma", "Prolactinoma", "3 Ps"],
        diagnosis: ["Genetic Testing", "Biochemical Screening", "Family History"],
        treatment: ["Tumor Resection", "Surveillance", "Medical Management"]
      }
    },
    {
      id: "Endo42",
      name: "MEN Type 2A (MEN-2A)",
      etiology: ["Autosomal Dominant", "Germline RET Proto-oncogene Mutation"],
      pathogenesis: "MEN-2A, or Sipple syndrome, is an autosomal dominant disorder caused by a germline activating (gain-of-function) mutation in the RET proto-oncogene on chromosome 10. RET is a receptor tyrosine kinase. The activating mutation leads to constitutive signaling and the development of specific tumors in endocrine glands.",
      morphology: "The morphology is that of the component tumors. Thyroid: All patients develop medullary thyroid carcinoma (MTC), which is typically bilateral and multifocal, arising from a background of C-cell hyperplasia. Adrenal Medulla: Pheochromocytomas develop in about 50% of patients and are often bilateral. Parathyroid: Primary hyperparathyroidism due to hyperplasia occurs in 10-20% of patients.",
      clinicalFeatures: "Medullary thyroid carcinoma is the first and most common manifestation, occurring in 100% of untreated individuals. It may present as a neck mass or be detected by screening with calcitonin levels. Pheochromocytoma occurs in about 50% of patients, presenting with hypertension and the classic triad of headaches, palpitations, and sweating. Primary hyperparathyroidism (10-20%) presents with hypercalcemia. A rare variant of MEN-2A includes cutaneous lichen amyloidosis.",
      diagnosis: "The diagnosis should be suspected in any patient with MTC or pheochromocytoma, especially if bilateral or at a young age. Genetic testing for a germline RET mutation is the definitive diagnostic test. This allows for predictive testing of at-risk family members. Biochemical screening for MTC (calcitonin), pheochromocytoma (metanephrines), and hyperparathyroidism (calcium, PTH) is performed.",
      treatment: "The cornerstone of management is prophylactic thyroidectomy, typically performed in early childhood (by age 5) in individuals who test positive for the RET mutation, to prevent the development of metastatic MTC. Pheochromocytomas are treated with pre-operative alpha-blockade followed by surgical resection. Hyperparathyroidism is treated with parathyroidectomy.",
      management: "Involves genetic counseling and predictive testing for family members. Affected individuals require lifelong surveillance for the development of pheochromocytomas and hyperparathyroidism.",
      prognosis: "Prognosis is excellent if a prophylactic thyroidectomy is performed before the development of metastatic MTC. Once MTC has metastasized, the prognosis is less favorable.",
      notes: "MEN-2A is defined by the triad of Medullary thyroid carcinoma (100%), Pheochromocytoma (50%), and Parathyroid hyperplasia (20%). It is caused by an activating mutation in the RET proto-oncogene.",
      "filters": {
        etiology: ["RET Mutation", "Autosomal Dominant", "Proto-oncogene"],
        "clinical": ["Medullary Thyroid Carcinoma", "Pheochromocytoma", "Hyperparathyroidism"],
        diagnosis: ["RET Gene Testing", "Serum Calcitonin", "Plasma Metanephrines"],
        treatment: ["Prophylactic Thyroidectomy", "Adrenalectomy", "Surveillance"]
      }
    },
    {
      id: "Endo43",
      name: "MEN Type 2B (MEN-2B)",
      etiology: ["Autosomal Dominant", "Germline RET Proto-oncogene Mutation"],
      pathogenesis: "MEN-2B is an autosomal dominant disorder also caused by a germline activating mutation in the RET proto-oncogene, but it is a specific mutation (most commonly M918T) that differs from those in MEN-2A. This specific mutation results in a more aggressive clinical phenotype and a distinct set of associated features.",
      morphology: "Thyroid: Medullary thyroid carcinoma (MTC) is universal and more aggressive than in MEN-2A. Adrenal Medulla: Pheochromocytomas occur in 50% of patients. A key distinguishing feature is the presence of multiple mucosal neuromas—benign tumors of nerve tissue—on the lips, tongue, and eyelids. The gastrointestinal tract shows ganglioneuromatosis. Parathyroid hyperplasia is notably absent.",
      clinicalFeatures: "Patients have a characteristic Marfanoid habitus, with long limbs and joint laxity. The pathognomonic feature is the presence of mucosal neuromas on the tongue, lips, and conjunctiva, which are often present from infancy. Medullary thyroid carcinoma develops in all patients and at an earlier age and is more aggressive than in MEN-2A. Pheochromocytoma occurs in 50% of patients. Parathyroid disease is not a feature of MEN-2B.",
      diagnosis: "The diagnosis is often made clinically in infancy or childhood based on the characteristic physical features (mucosal neuromas, Marfanoid habitus). Genetic testing for the specific RET mutation confirms the diagnosis. Biochemical screening for MTC and pheochromocytoma should be performed.",
      treatment: "Due to the aggressive nature of MTC in MEN-2B, prophylactic thyroidectomy is recommended even earlier than in MEN-2A, often within the first year of life. Pheochromocytomas are resected after appropriate alpha-blockade.",
      management: "Involves early genetic diagnosis and prophylactic surgery. Lifelong surveillance for pheochromocytoma is required.",
      prognosis: "The prognosis is determined by the stage of MTC at the time of thyroidectomy. With very early prophylactic surgery, the prognosis can be good, but historically it has been worse than MEN-2A due to the aggressiveness of the MTC.",
      notes: "MEN-2B is characterized by Medullary thyroid carcinoma, Pheochromocytoma, Mucosal neuromas, and a Marfanoid habitus. Parathyroid disease is absent.",
      "filters": {
        etiology: ["RET Mutation (M918T)", "Autosomal Dominant", "Proto-oncogene"],
        "clinical": ["Mucosal Neuromas", "Marfanoid Habitus", "Medullary Thyroid Carcinoma", "Pheochromocytoma"],
        diagnosis: ["RET Gene Testing", "Clinical Phenotype", "Serum Calcitonin"],
        treatment: ["Early Prophylactic Thyroidectomy", "Adrenalectomy", "Surveillance"]
      }
    },
  
    // Other Endocrine-Related Disorders
  
    {
      id: "Endo44",
      name: "Autoimmune Polyendocrine Syndromes (APS)",
      etiology: ["Autoimmune", "Genetic (AIRE gene for APS-1)"],
      pathogenesis: "APS are a group of rare autoimmune disorders characterized by the sequential or simultaneous development of multiple endocrine gland insufficiencies, along with non-endocrine autoimmune diseases. APS-1 (or APECED) is an autosomal recessive disorder caused by mutations in the AIRE gene, which is critical for central T-cell tolerance. APS-2 is more common, polygenic (associated with HLA haplotypes), and involves a different constellation of diseases.",
      morphology: "The affected endocrine glands (e.g., adrenal cortex, parathyroids, pancreas) show lymphocytic infiltration and progressive destruction, leading to atrophy and fibrosis.",
      clinicalFeatures: "APS-1 presents in childhood with the classic triad of: (1) Chronic mucocutaneous candidiasis, (2) Hypoparathyroidism, and (3) Addison's disease (adrenal insufficiency). At least two of these are required for diagnosis. APS-2 (Schmidt syndrome) presents in adulthood (30s-40s) and is defined by the presence of Addison's disease along with autoimmune thyroid disease (Hashimoto's or Graves') and/or Type 1 Diabetes.",
      diagnosis: "Diagnosis is clinical, based on the presence of the characteristic combination of component diseases. Serologic testing for organ-specific autoantibodies (e.g., anti-21-hydroxylase for Addison's, anti-GAD for T1DM) is supportive. Genetic testing for AIRE mutations can confirm APS-1.",
      treatment: "Treatment involves hormone replacement therapy for each of the deficient endocrine glands (e.g., hydrocortisone/fludrocortisone for Addison's, levothyroxine for hypothyroidism, insulin for diabetes). Antifungal agents are used for candidiasis.",
      management: "Requires lifelong hormone replacement and regular screening for the development of new autoimmune conditions, as they can appear over time.",
      prognosis: "Prognosis depends on the specific component diseases and the quality of management. Undiagnosed Addison's disease presents the greatest risk of mortality from adrenal crisis.",
      notes: "APS-1 is defined by the triad of chronic candidiasis, hypoparathyroidism, and Addison's disease, caused by AIRE gene mutations. APS-2 is Addison's plus autoimmune thyroid disease and/or Type 1 Diabetes.",
      "filters": {
        etiology: ["Autoimmune", "AIRE Gene Mutation", "Genetic"],
        "clinical": ["Multiple Endocrine Failure", "Addison's Disease", "Hypoparathyroidism", "Candidiasis"],
        diagnosis: ["Component Diseases", "Autoantibodies", "AIRE Gene Testing"],
        treatment: ["Hormone Replacement", "Antifungals", "Surveillance"]
      }
    },
    {
      id: "Endo45",
      name: "Ectopic Hormone Production",
      etiology: ["Paraneoplastic Syndrome", "Malignant Neoplasms"],
      pathogenesis: "Ectopic hormone production is a paraneoplastic syndrome where a non-endocrine tumor synthesizes and secretes a hormone or hormone-like substance that is not native to its tissue of origin. This leads to an endocrine syndrome. The classic example is small cell lung cancer (SCLC), a neuroendocrine tumor that can ectopically produce ACTH (causing Cushing syndrome) or ADH (causing SIADH).",
      morphology: "The morphology is that of the underlying cancer. The endocrine gland that is the target of the ectopic hormone may show hyperplasia (e.g., bilateral adrenal hyperplasia from ectopic ACTH) or may be functionally suppressed.",
      clinicalFeatures: "The clinical features are those of the specific hormone excess syndrome. Ectopic ACTH: Rapid onset of Cushing syndrome, often with severe hypokalemia and hyperpigmentation, but less prominent classic Cushingoid features. Ectopic ADH (SIADH): Euvolemic hyponatremia with neurologic symptoms. Humoral Hypercalcemia of Malignancy (HHM): The most common paraneoplastic endocrine syndrome, caused by tumor secretion of Parathyroid Hormone-related Protein (PTHrP), most often from squamous cell carcinomas (lung, head/neck). This causes hypercalcemia with a suppressed PTH level.",
      diagnosis: "Diagnosis is suspected when a patient with a known or suspected malignancy presents with an endocrine syndrome. Key diagnostic features include: for ectopic ACTH, very high ACTH levels that do not suppress with high-dose dexamethasone; for SIADH, euvolemic hyponatremia; for HHM, hypercalcemia with a suppressed PTH level and an elevated PTHrP level.",
      treatment: "The most effective treatment is to treat the underlying malignancy (e.g., with chemotherapy, surgery, or radiation). Medical therapy can be used to manage the hormone excess symptomatically (e.g., ketoconazole for ectopic Cushing's, fluid restriction for SIADH, bisphosphonates for hypercalcemia).",
      management: "Management focuses on controlling the underlying cancer and the metabolic derangements caused by the ectopic hormone.",
      prognosis: "The prognosis is generally poor, as ectopic hormone production is a sign of malignancy, which is often advanced at the time of diagnosis.",
      notes: "The most common cause of ectopic ACTH and ADH secretion is small cell lung cancer. The most common cause of paraneoplastic hypercalcemia is secretion of PTHrP by squamous cell carcinomas.",
      "filters": {
        etiology: ["Paraneoplastic Syndrome", "Small Cell Lung Cancer", "Squamous Cell Carcinoma"],
        "clinical": ["Ectopic Cushing's", "SIADH", "Hypercalcemia of Malignancy"],
        diagnosis: ["High ACTH", "Hyponatremia", "High Calcium with Low PTH"],
        treatment: ["Treat Underlying Cancer", "Symptomatic Management", "Bisphosphonates"]
      }
    },
    {
      id: "Endo46",
      name: "Carcinoid Syndrome",
      etiology: ["Metastatic Carcinoid Tumor", "Neuroendocrine Tumor"],
      pathogenesis: "Carcinoid tumors are well-differentiated neuroendocrine neoplasms that arise most commonly in the gastrointestinal tract (especially the small intestine) and bronchopulmonary system. They can produce a variety of bioactive amines and peptides, most notably serotonin. Carcinoid syndrome occurs when these vasoactive substances, secreted by the tumor, escape hepatic degradation and enter the systemic circulation. This typically only happens when the tumor has metastasized to the liver, as hormones secreted by GI carcinoids are metabolized by the liver (first-pass effect).",
      morphology: "The primary tumors are typically small, submucosal, yellow-tan nodules. Liver metastases are often multiple and large. A characteristic feature of carcinoid syndrome is carcinoid heart disease, which involves the development of fibrous plaques on the right-sided heart valves (tricuspid and pulmonic), leading to regurgitation and/or stenosis. The left-sided valves are spared because the lungs metabolize the vasoactive substances.",
      clinicalFeatures: "The syndrome is characterized by episodic cutaneous flushing (often triggered by alcohol or stress), secretory diarrhea (watery and explosive), abdominal cramping, and bronchospasm (wheezing). Right-sided cardiac valvular disease can lead to signs of right heart failure (e.g., edema, ascites).",
      diagnosis: "The diagnosis is confirmed by measuring an elevated level of the serotonin metabolite, 5-hydroxyindoleacetic acid (5-HIAA), in a 24-hour urine collection. Imaging studies, such as CT scans and somatostatin receptor scintigraphy (OctreoScan), are used to locate the primary tumor and identify the extent of metastatic disease.",
      treatment: "For localized tumors, surgical resection is curative. For patients with carcinoid syndrome from metastatic disease, treatment is aimed at symptom control and slowing tumor progression. Somatostatin analogs (e.g., octreotide, lanreotide) are the cornerstone of medical therapy; they inhibit hormone release from the tumor, controlling flushing and diarrhea. Surgical debulking of liver metastases may also be performed. For carcinoid heart disease, valve replacement may be necessary.",
      management: "Management involves controlling symptoms with somatostatin analogs and monitoring for tumor progression and complications of heart disease.",
      prognosis: "Carcinoid tumors are often slow-growing, and even with metastatic disease, patients can have long survival times. The prognosis is highly variable and depends on the primary site, grade, and extent of disease.",
      notes: "Carcinoid syndrome (flushing, diarrhea, bronchospasm) typically occurs only after a carcinoid tumor has metastasized to the liver, allowing vasoactive substances like serotonin to bypass hepatic first-pass metabolism.",
      "filters": {
        etiology: ["Metastatic Carcinoid", "Neuroendocrine Tumor", "Serotonin Excess"],
        "clinical": ["Flushing", "Diarrhea", "Bronchospasm", "Carcinoid Heart Disease"],
        diagnosis: ["Urine 5-HIAA", "OctreoScan", "Chromogranin A"],
        treatment: ["Octreotide", "Surgical Resection", "Symptom Control"]
      }
    }
  ];
  

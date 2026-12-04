const pathoData = [
  {
    id: "Gyn1",
    name: "Bartholin Cyst",
    etiology: ["Ductal Obstruction", "Infection"],
    pathogenesis: "Obstruction of the Bartholin gland duct prevents the outflow of glandular secretions, leading to fluid accumulation and cystic dilation. The obstruction can be caused by inflammation, trauma, or inspissated mucus. Secondary infection of the cyst can lead to an abscess.",
    morphology: "Gross: Unilateral, tense, and fluctuant swelling on the posterolateral aspect of the vaginal introitus, ranging from 1 to 5 cm. The cyst contains clear or purulent fluid. Microscopic: The cyst is lined by transitional or squamous epithelium. In cases of abscess, there is a dense neutrophilic infiltrate and necrosis.",
    clinicalFeatures: "Asymptomatic if small. Larger cysts cause pain, tenderness, and dyspareunia. If an abscess forms, it presents as an acute, painful, erythematous swelling. May spontaneously rupture.",
    diagnosis: "Primarily clinical, based on physical examination revealing a palpable mass at the 4 or 8 o'clock position of the vulva. Biopsy is recommended in postmenopausal women to rule out carcinoma.",
    treatment: "Asymptomatic cysts may not require treatment. Symptomatic cysts are treated with incision and drainage, often with Word catheter placement to maintain patency and prevent recurrence. Marsupialization may be performed for recurrent cysts. Antibiotics are indicated for abscesses.",
    management: "Sitz baths for comfort. For recurrent abscesses, excision of the gland may be considered. Culture of purulent material can guide antibiotic therapy.",
    prognosis: "Excellent with proper drainage. Recurrence is common if the ductal opening re-occludes.",
    notes: "In women over 40, biopsy of a Bartholin gland mass is crucial to exclude the rare possibility of Bartholin gland carcinoma.",
    filters: {
      etiology: ["Ductal Obstruction", "Inflammation"],
      clinical: ["Vulvar Mass", "Pain", "Dyspareunia"],
      diagnosis: ["Clinical Exam", "Biopsy in Postmenopausal"],
      treatment: ["Incision and Drainage", "Word Catheter", "Marsupialization"]
    }
  },
  {
    id: "Gyn2",
    name: "Lichen Sclerosus",
    etiology: ["Autoimmune", "Genetic Predisposition", "Hormonal Factors"],
    pathogenesis: "The exact pathogenesis is unknown but is thought to be an autoimmune process. An increase in T-cell infiltrates, specifically CD4+ and CD8+ T-cells, is observed. There is evidence of autoantibodies against extracellular matrix protein 1 (ECM1), leading to inflammation and subsequent sclerotic changes in the dermis.",
    morphology: "Gross: Thin, white, parchment-like plaques on the vulva, often in a figure-eight or keyhole distribution around the labia and perineum. The skin appears atrophic and fragile. Microscopic: Thinning of the epidermis (atrophy), hydropic degeneration of the basal cell layer, and a band-like lymphocytic infiltrate in the upper dermis, followed by extensive dermal fibrosis (sclerosis).",
    clinicalFeatures: "Intense pruritus (itching). Dyspareunia (painful intercourse). Skin fragility leading to fissures and ecchymosis. Progressive architectural changes, including fusion of the labia minora and phimosis of the clitoral hood.",
    diagnosis: "Clinical appearance is highly suggestive. Diagnosis is confirmed by a vulvar punch biopsy to assess for characteristic histologic changes and to rule out associated squamous cell carcinoma.",
    treatment: "High-potency topical corticosteroids (e.g., Clobetasol propionate 0.05%) are the first-line treatment to control inflammation and symptoms. Treatment is long-term to prevent progression and scarring.",
    management: "Regular follow-up to monitor for treatment response and to screen for malignancy. Emollients can help with dryness and fragility. Patient education on vulvar care is essential.",
    prognosis: "A chronic, progressive condition. While symptoms can be managed, the architectural changes are often irreversible. There is a small but significant increased risk (1-5%) of developing squamous cell carcinoma.",
    notes: "Lichen sclerosus is a chronic inflammatory condition, not an infection, and is characterized by thinning of the epidermis and dermal fibrosis. [34]",
    filters: {
      etiology: ["Autoimmune", "Chronic Inflammation"],
      clinical: ["Pruritus", "White Plaques", "Atrophy"],
      diagnosis: ["Punch Biopsy", "Clinical Appearance"],
      treatment: ["Topical Corticosteroids", "Clobetasol"]
    }
  },
  {
    id: "Gyn3",
    name: "Squamous Cell Hyperplasia",
    etiology: ["Chronic Irritation", "Inflammation"],
    pathogenesis: "A non-neoplastic epithelial disorder resulting from a cycle of chronic irritation and scratching (pruritus). [7] The persistent rubbing and scratching lead to an acanthotic (thickening) response of the squamous epithelium as a protective mechanism.",
    morphology: "Gross: Appears as a localized, well-defined, white or grayish, thickened, leathery plaque (leukoplakia). [7] Fissures or excoriations may be present due to scratching. Microscopic: Characterized by acanthosis (thickening of the epidermis), hyperkeratosis (thickening of the stratum corneum), and a variable chronic inflammatory infiltrate in the dermis. [7] There is no cellular atypia.",
    clinicalFeatures: "Presents with significant vulvar pruritus and burning. The skin may feel thick and leathery to the touch. [7]",
    diagnosis: "Diagnosis is made by vulvar biopsy to differentiate it from lichen sclerosus and, most importantly, from vulvar intraepithelial neoplasia (VIN) or invasive carcinoma. The key histologic feature is epithelial thickening without atypia.",
    treatment: "Breaking the itch-scratch cycle is key. Mid-potency topical corticosteroids are used to reduce inflammation and pruritus. Emollients and proper vulvar hygiene are also recommended.",
    management: "Patient education on avoiding irritants and managing the itch-scratch cycle. Regular follow-up to ensure resolution and to monitor for any changes.",
    prognosis: "Good with appropriate treatment. It is a benign condition and is not considered a premalignant lesion, meaning it does not, by itself, increase the risk of squamous cell carcinoma. [34]",
    notes: "Formerly known as hyperplastic dystrophy, this condition is characterized by epithelial thickening (acanthosis) due to chronic irritation and lacks malignant potential. [18, 34]",
    filters: {
      etiology: ["Chronic Irritation", "Itch-Scratch Cycle"],
      clinical: ["Leukoplakia", "Pruritus", "Thickened Skin"],
      diagnosis: ["Biopsy", "Acanthosis without Atypia"],
      treatment: ["Topical Corticosteroids", "Emollients"]
    }
  },
  {
    id: "Gyn4",
    name: "Vulvar Intraepithelial Neoplasia (VIN)",
    etiology: ["HPV Infection", "Chronic Dermatoses"],
    pathogenesis: "There are two main pathways. The most common is HPV-related (usual-type VIN), driven by high-risk HPV types (16, 18). The viral oncoproteins E6 and E7 inactivate tumor suppressors p53 and Rb, respectively, leading to uncontrolled cell proliferation and dysplasia. The second pathway is HPV-independent (differentiated-type VIN), often arising in the setting of chronic inflammatory disorders like lichen sclerosus and associated with p53 mutations. [1, 22]",
    morphology: "Gross: Lesions can be white (hyperkeratotic), red, or pigmented (brown/black). They may be flat, papular, or warty. Microscopic: Characterized by dysplastic changes in the squamous epithelium, including nuclear atypia, loss of maturation, and increased mitotic activity. Usual-type VIN shows basaloid or warty features, while differentiated-type VIN shows basal layer atypia with overlying eosinophilic, well-differentiated cells.",
    clinicalFeatures: "Often asymptomatic. May present with vulvar pruritus, irritation, or a palpable abnormality. Pigmented lesions are common.",
    diagnosis: "Colposcopy with acetic acid application can highlight abnormal areas. Diagnosis is confirmed by a targeted biopsy of suspicious lesions. p16 immunohistochemistry is strongly positive in HPV-related usual-type VIN.",
    treatment: "Treatment depends on the size, location, and type of lesion. Options include wide local excision, laser ablation, or topical therapy with imiquimod. The goal is to eradicate the lesion while preserving vulvar function and cosmetic appearance.",
    management: "Long-term follow-up is essential due to the risk of recurrence and progression to invasive carcinoma. Patients should be monitored every 6-12 months.",
    prognosis: "The risk of progression to invasive squamous cell carcinoma is higher for high-grade (VIN 3) and differentiated-type VIN. With adequate treatment, the prognosis is good, but recurrence is common.",
    notes: "VIN is the precursor lesion to vulvar squamous cell carcinoma and is divided into HPV-associated (usual type) and HPV-independent (differentiated type) pathways. [22, 23]",
    filters: {
      etiology: ["HPV", "Lichen Sclerosus", "p53 Mutation"],
      clinical: ["Vulvar Plaque", "Pruritus", "Pigmented Lesion"],
      diagnosis: ["Biopsy", "Colposcopy", "p16 Staining"],
      treatment: ["Wide Local Excision", "Laser Ablation", "Imiquimod"]
    }
  },
  {
    id: "Gyn5",
    name: "Squamous Cell Carcinoma (of Vulva)",
    etiology: ["HPV Infection", "Lichen Sclerosus", "Immunosuppression"],
    pathogenesis: "Follows two distinct pathways. The HPV-related pathway (30% of cases) arises from usual-type VIN in younger women and is driven by HPV oncoproteins E6/E7. [1, 27] The HPV-independent pathway (70% of cases) arises from differentiated-type VIN in older women, often in the context of long-standing lichen sclerosus, and is associated with TP53 mutations. [1, 31]",
    morphology: "Gross: Can be exophytic (fungating, polypoid) or endophytic (ulcerated, infiltrative). Lesions are most common on the labia majora. Microscopic: HPV-related tumors are often basaloid or warty. HPV-independent tumors are typically keratinizing squamous cell carcinomas. [1, 23]",
    clinicalFeatures: "Presents as a persistent vulvar lump or ulcer. Symptoms include pruritus, pain, bleeding, or discharge. May be asymptomatic in early stages. [25]",
    diagnosis: "A suspicious lesion requires a biopsy for definitive diagnosis. Staging involves clinical examination, imaging (MRI/CT) to assess local and distant spread, and potentially sentinel lymph node biopsy.",
    treatment: "Treatment is primarily surgical, involving wide local excision of the primary tumor and inguinal lymph node dissection or sentinel node biopsy. Radiation and/or chemotherapy may be used for advanced or recurrent disease.",
    management: "A multidisciplinary team approach is crucial. Post-treatment surveillance is necessary to detect recurrence. Psychological and sexual health support is important.",
    prognosis: "Prognosis is highly dependent on tumor stage, particularly the status of the inguinal lymph nodes. Five-year survival is high for node-negative disease but drops significantly with nodal metastasis.",
    notes: "Vulvar SCC has two main etiologic pathways: an HPV-driven path in younger women and an HPV-independent path associated with lichen sclerosus and p53 mutations in older women. [22, 31]",
    filters: {
      etiology: ["HPV", "Lichen Sclerosus", "TP53 Mutation"],
      clinical: ["Vulvar Ulcer", "Vulvar Mass", "Pruritus"],
      diagnosis: ["Biopsy", "Sentinel Node Biopsy"],
      treatment: ["Wide Local Excision", "Lymphadenectomy", "Radiation"]
    }
  },
  {
    id: "Gyn6",
    name: "Extramammary Paget Disease of the Vulva",
    etiology: ["Intraepidermal Neoplasia", "Underlying Adenocarcinoma"],
    pathogenesis: "Represents a malignant intraepithelial adenocarcinoma. It can be primary (arising from apocrine gland-bearing skin) or secondary (resulting from the epidermotropic spread of an underlying adenocarcinoma, such as anorectal or urothelial). The neoplastic cells (Paget cells) proliferate within the epidermis.",
    morphology: "Gross: Presents as a well-demarcated, erythematous, eczematous, or crusted plaque, often with areas of scaling or ulceration. It can be mistaken for a benign inflammatory dermatosis. Microscopic: Characterized by the presence of large, pale-staining Paget cells with abundant cytoplasm and atypical nuclei, scattered singly or in small clusters within the epidermis and adnexal structures.",
    clinicalFeatures: "Presents with intense pruritus and soreness. The lesion is typically located on the labia majora and may spread to adjacent areas. The appearance is often described as 'red, weeping, or crusted'.",
    diagnosis: "Diagnosis requires a full-thickness skin biopsy. Immunohistochemical stains are crucial: Paget cells are typically positive for Cytokeratin 7 (CK7) and negative for CK20 and S100. A positive CK20 stain suggests an underlying colorectal source.",
    treatment: "Wide local excision with frozen section margin control is the standard treatment. Mohs micrographic surgery may also be used. High rates of recurrence are common due to the multifocal nature of the disease.",
    management: "Thorough investigation is required to rule out an associated underlying invasive adenocarcinoma of the skin adnexa or a primary cancer from the gastrointestinal or genitourinary tract. Long-term surveillance is necessary.",
    prognosis: "Prognosis is excellent for disease confined to the epidermis. If an underlying invasive adenocarcinoma is present, the prognosis is determined by the stage of the invasive component.",
    notes: "A key diagnostic feature is the presence of intraepithelial malignant glandular cells (Paget cells) that are CK7 positive.",
    filters: {
      etiology: ["Intraepithelial Adenocarcinoma", "Apocrine Gland Origin"],
      clinical: ["Eczematous Plaque", "Pruritus", "Erythema"],
      diagnosis: ["Biopsy", "CK7 Positive", "CK20 Negative"],
      treatment: ["Wide Local Excision", "Mohs Surgery"]
    }
  },
  {
    id: "Gyn7",
    name: "Endocervical and Nabothian Cysts",
    etiology: ["Ductal Obstruction"],
    pathogenesis: "Nabothian cysts develop when the stratified squamous epithelium of the ectocervix grows over the simple columnar epithelium of the endocervix (squamous metaplasia). This process can block the crypts of the endocervical glands, causing mucus to accumulate and form a cyst.",
    morphology: "Gross: Smooth, rounded, translucent or yellowish nodules on the surface of the cervix, ranging from a few millimeters to several centimeters in diameter. Microscopic: Cysts are lined by a single layer of mucus-secreting columnar epithelial cells and are filled with mucin.",
    clinicalFeatures: "Almost always asymptomatic and are typically discovered incidentally during a routine pelvic examination. Very large cysts may cause a sensation of fullness or pressure.",
    diagnosis: "Diagnosis is made by visual inspection during a speculum examination. They have a characteristic appearance on colposcopy. No further investigation is usually needed.",
    treatment: "Generally, no treatment is required as they are benign and asymptomatic. If a cyst is very large and causing symptoms, it can be drained or excised.",
    management: "Reassurance is the primary management. If the diagnosis is uncertain or if the cyst has an atypical appearance, a biopsy may be performed to rule out rare malignancies like adenoma malignum.",
    prognosis: "Excellent. Nabothian cysts are benign and have no malignant potential.",
    notes: "These are common, benign retention cysts of the cervix resulting from the blockage of endocervical glands.",
    filters: {
      etiology: ["Glandular Obstruction", "Squamous Metaplasia"],
      clinical: ["Asymptomatic", "Cervical Nodules"],
      diagnosis: ["Speculum Exam", "Visual Inspection"],
      treatment: ["No Treatment", "Reassurance"]
    }
  },
  {
    id: "Gyn8",
    name: "Cervical Polyps",
    etiology: ["Chronic Inflammation", "Hormonal Influence"],
    pathogenesis: "The exact cause is unclear, but they are thought to arise from focal hyperplasia of the endocervical columnar epithelium. [6] Chronic inflammation and an abnormal response to estrogen, which can cause localized congestion of cervical vasculature, are believed to be contributing factors. [6, 16]",
    morphology: "Gross: Smooth or lobulated, red or purplish, pedunculated growths arising from the endocervical canal, often protruding through the external os. They are typically less than 3 cm in size. Microscopic: Composed of a fibrovascular stromal core covered by mucus-secreting endocervical-type columnar epithelium. [16] Chronic inflammation and squamous metaplasia are common.",
    clinicalFeatures: "Often asymptomatic. When symptomatic, they typically cause intermenstrual or postcoital bleeding. A watery, mucoid vaginal discharge may also occur. [6]",
    diagnosis: "Usually diagnosed by direct visualization during a speculum examination. While most are benign, all polyps should be removed and sent for histopathological examination to rule out malignancy.",
    treatment: "Simple removal in an outpatient setting via grasping forceps and twisting (polypectomy). Cautery may be applied to the base to prevent bleeding and recurrence.",
    management: "Histopathological evaluation of the removed polyp is mandatory. No further management is needed if benign.",
    prognosis: "Excellent. Malignant change is very rare (less than 1%). Recurrence is possible.",
    notes: "Cervical polyps are benign, focal hyperplastic protrusions of the endocervical mucosa. [20]",
    filters: {
      etiology: ["Focal Hyperplasia", "Estrogen Response", "Inflammation"],
      clinical: ["Postcoital Bleeding", "Intermenstrual Bleeding"],
      diagnosis: ["Visual Inspection", "Histopathology"],
      treatment: ["Polypectomy", "Cauterization"]
    }
  },
  {
    id: "Gyn9",
    name: "Cervicitis",
    etiology: ["Infectious Agents", "Mechanical/Chemical Irritation"],
    pathogenesis: "Inflammation of the uterine cervix. Infectious cervicitis is most commonly caused by ascending infection from Chlamydia trachomatis or Neisseria gonorrhoeae. Non-infectious causes include trauma (e.g., from tampons, diaphragms) or chemical irritation (e.g., douching, spermicides). The inflammation leads to epithelial disruption and a stromal inflammatory infiltrate. [10]",
    morphology: "Gross: The cervix appears erythematous, edematous, and friable. A mucopurulent discharge from the endocervical canal is characteristic. Microscopic: Acute cervicitis shows a neutrophilic infiltrate, while chronic cervicitis is characterized by lymphocytes, plasma cells, and macrophages. [10]",
    clinicalFeatures: "Many women are asymptomatic. Symptoms can include purulent or mucopurulent vaginal discharge, intermenstrual or postcoital bleeding, and dyspareunia. On examination, there is cervical friability and mucopurulent discharge.",
    diagnosis: "Diagnosis is based on clinical findings (purulent discharge, friability) and laboratory testing. Nucleic acid amplification tests (NAATs) on vaginal or endocervical swabs are used to detect Chlamydia and Gonorrhea.",
    treatment: "Treatment is directed at the underlying cause. For infectious cervicitis, antibiotics are prescribed based on the identified pathogen (e.g., Azithromycin or Doxycycline for Chlamydia; Ceftriaxone for Gonorrhea).",
    management: "Partner notification and treatment are crucial to prevent reinfection. Patients should be advised to abstain from intercourse until they and their partners have completed treatment.",
    prognosis: "Good with appropriate and timely antibiotic treatment. Untreated cervicitis can lead to pelvic inflammatory disease (PID), infertility, and ectopic pregnancy.",
    notes: "Cervicitis is inflammation of the cervix, often caused by sexually transmitted infections like Chlamydia trachomatis, and presents with mucopurulent discharge. [10]",
    filters: {
      etiology: ["Chlamydia", "Gonorrhea", "Trauma"],
      clinical: ["Mucopurulent Discharge", "Cervical Friability", "Postcoital Bleeding"],
      diagnosis: ["NAAT", "Clinical Exam"],
      treatment: ["Antibiotics", "Ceftriaxone", "Azithromycin"]
    }
  },
  {
    id: "Gyn10",
    name: "Cervical Intraepithelial Neoplasia (CIN) / Squamous Intraepithelial Lesion (SIL)",
    etiology: ["Persistent HPV Infection"],
    pathogenesis: "Caused by persistent infection with high-risk HPV types (16, 18, 31, 33). The viral oncoproteins E6 and E7 interfere with host cell cycle regulation by inactivating tumor suppressor proteins p53 and Rb, respectively. This leads to uncontrolled cellular proliferation and the accumulation of genetic mutations, resulting in squamous epithelial dysplasia. [30]",
    morphology: "Gross: Lesions are often invisible to the naked eye but can be visualized with colposcopy after acetic acid application, appearing as 'acetowhite' areas. Microscopic: Characterized by a spectrum of dysplastic changes, including loss of epithelial maturation, nuclear atypia (enlargement, hyperchromasia, irregular contours), and increased mitotic figures. SIL is graded as Low-Grade (LSIL/CIN 1) or High-Grade (HSIL/CIN 2-3) based on the extent of epithelial involvement. [26]",
    clinicalFeatures: "Almost always asymptomatic. Detected through routine cervical cancer screening with Pap tests and/or HPV testing.",
    diagnosis: "An abnormal Pap test is followed by colposcopy and directed cervical biopsies for histologic confirmation. p16 immunohistochemistry is a useful adjunct marker for high-grade lesions, as it is overexpressed in HPV-transformed cells.",
    treatment: "LSIL (CIN 1) often regresses spontaneously and is typically managed with observation. HSIL (CIN 2, 3) has a higher risk of progression to cancer and is treated with excisional procedures (e.g., LEEP, cold knife conization) or ablative therapies. [37]",
    management: "Post-treatment follow-up with co-testing (Pap and HPV) is critical to monitor for recurrence. HPV vaccination is a primary prevention strategy.",
    prognosis: "Excellent with appropriate surveillance and treatment of high-grade lesions. The vast majority of CIN does not progress to invasive cancer.",
    notes: "SIL/CIN is a precursor to squamous cell carcinoma of the cervix, caused by persistent high-risk HPV infection. [30]",
    filters: {
      etiology: ["High-Risk HPV", "HPV 16", "HPV 18"],
      clinical: ["Asymptomatic", "Abnormal Pap Smear"],
      diagnosis: ["Colposcopy", "Biopsy", "p16 Staining"],
      treatment: ["LEEP", "Conization", "Observation"]
    }
  },
  {
    id: "Gyn11",
    name: "Squamous Cell Carcinoma (of Cervix)",
    etiology: ["Persistent High-Risk HPV Infection"],
    pathogenesis: "Arises from untreated high-grade squamous intraepithelial lesions (HSIL/CIN 3). Persistent expression of HPV oncoproteins E6 and E7 leads to genomic instability and the accumulation of mutations, eventually resulting in the breach of the basement membrane and stromal invasion. [11, 30]",
    morphology: "Gross: Tumors can be exophytic (fungating), ulcerative, or infiltrative. They most commonly arise in the transformation zone. Microscopic: Composed of nests and tongues of malignant squamous epithelium invading the cervical stroma. It is graded based on differentiation into keratinizing (well-differentiated), non-keratinizing (moderately differentiated), and basaloid/undifferentiated (poorly differentiated) types. [11, 26]",
    clinicalFeatures: "Early-stage disease may be asymptomatic. Symptoms include postcoital bleeding, intermenstrual bleeding, and watery, foul-smelling vaginal discharge. Advanced disease can cause pelvic pain, leg swelling, and urinary or bowel symptoms. [11]",
    diagnosis: "Diagnosis is made by cervical biopsy. Clinical staging (FIGO staging) is based on physical examination, colposcopy, and imaging (MRI, CT, PET/CT) to determine the extent of the tumor. [32]",
    treatment: "Treatment depends on the stage. Early-stage (microinvasive) disease may be treated with conization or simple hysterectomy. Invasive but localized cancer is treated with radical hysterectomy or primary chemoradiation. Advanced or metastatic disease is treated with chemoradiation and/or systemic chemotherapy. [8, 32]",
    management: "Prevention through HPV vaccination and regular screening (Pap/HPV tests) is key. Post-treatment surveillance is crucial for detecting recurrence.",
    prognosis: "Prognosis is strongly correlated with the stage at diagnosis. Five-year survival is over 90% for stage I but drops to less than 20% for stage IV disease. [8]",
    notes: "The vast majority of cervical squamous cell carcinomas are caused by persistent high-risk HPV infection and arise from precursor lesions (HSIL). [3, 11]",
    filters: {
      etiology: ["High-Risk HPV", "Untreated HSIL"],
      clinical: ["Postcoital Bleeding", "Vaginal Discharge", "Pelvic Pain"],
      diagnosis: ["Cervical Biopsy", "FIGO Staging"],
      treatment: ["Radical Hysterectomy", "Chemoradiation"]
    }
  },
  {
    id: "Gyn12",
    name: "Adenocarcinoma in situ (AIS) and Invasive Adenocarcinoma (of Cervix)",
    etiology: ["Persistent High-Risk HPV Infection"],
    pathogenesis: "Similar to squamous cell carcinoma, most cervical adenocarcinomas are driven by persistent high-risk HPV infection, particularly HPV 18. AIS is the precursor lesion, where malignant glandular cells replace the normal endocervical epithelium without stromal invasion. Progression to invasive adenocarcinoma occurs with the breach of the basement membrane.",
    morphology: "Gross: AIS is not visible grossly. Invasive adenocarcinoma may appear as a mass, ulcer, or have a barrel-shaped cervix. Microscopic: AIS is characterized by endocervical glands lined by atypical columnar cells with enlarged, hyperchromatic, stratified nuclei and increased mitotic activity. Invasive adenocarcinoma shows malignant glands infiltrating the cervical stroma. [8]",
    clinicalFeatures: "AIS is asymptomatic and detected on Pap tests. Invasive adenocarcinoma may present with abnormal bleeding, watery discharge, or postcoital bleeding. It is often less symptomatic than squamous cell carcinoma in early stages.",
    diagnosis: "An abnormal Pap test (glandular abnormalities) prompts colposcopy and endocervical sampling. Diagnosis of AIS or invasive cancer requires a cone biopsy (conization) to evaluate the entire lesion and rule out invasion. [26]",
    treatment: "For AIS in women desiring fertility, a cone biopsy with negative margins is sufficient. Otherwise, a simple hysterectomy is curative. Treatment for invasive adenocarcinoma is stage-dependent and similar to squamous cell carcinoma, involving radical hysterectomy or chemoradiation. [8]",
    management: "AIS requires careful follow-up with Pap tests and HPV testing after conization due to the risk of skip lesions and recurrence. Invasive cancer requires long-term oncologic surveillance.",
    prognosis: "Prognosis for AIS is excellent after complete excision. For invasive adenocarcinoma, the prognosis is stage-dependent but is generally considered slightly worse than for squamous cell carcinoma of the same stage.",
    notes: "Cervical adenocarcinoma is also primarily driven by high-risk HPV, especially type 18, and arises from its precursor, adenocarcinoma in situ (AIS). [8]",
    filters: {
      etiology: ["High-Risk HPV", "HPV 18"],
      clinical: ["Abnormal Bleeding", "Watery Discharge", "Asymptomatic"],
      diagnosis: ["Cone Biopsy", "Endocervical Curettage"],
      treatment: ["Conization", "Hysterectomy", "Chemoradiation"]
    }
  },
  {
    id: "Gyn13",
    name: "Endometritis (Acute and Chronic)",
    etiology: ["Bacterial Infection", "Retained Products of Conception"],
    pathogenesis: "Inflammation of the endometrium. Acute endometritis is typically caused by ascending infection following delivery or abortion, often polymicrobial. [4, 12] Chronic endometritis is a more subtle inflammatory state, often associated with chronic pelvic inflammatory disease, intrauterine devices, or retained products of conception, characterized by the presence of plasma cells in the endometrial stroma. [12, 21]",
    morphology: "Gross: The endometrium may appear hyperemic and edematous. In acute cases, purulent material may be present. Microscopic: Acute endometritis is defined by the presence of neutrophils within the endometrial glands and stroma. Chronic endometritis is histologically defined by the presence of plasma cells in the endometrial stroma. [12, 36]",
    clinicalFeatures: "Acute endometritis presents with fever, lower abdominal pain, and uterine tenderness, typically postpartum or post-abortion. [21] Chronic endometritis is often asymptomatic or may cause subtle symptoms like abnormal uterine bleeding, pelvic pain, or infertility. [21]",
    diagnosis: "Acute endometritis is a clinical diagnosis based on symptoms in a postpartum/post-procedural setting. Chronic endometritis requires an endometrial biopsy to identify plasma cells in the stroma. Hysteroscopy may show micro-polyps or stromal edema.",
    treatment: "Acute endometritis is treated with broad-spectrum intravenous antibiotics (e.g., Clindamycin and Gentamicin). Chronic endometritis is treated with oral antibiotics, typically Doxycycline for 14 days.",
    management: "For acute endometritis, ensure adequate uterine drainage. For chronic endometritis, a follow-up endometrial biopsy may be needed to confirm resolution of inflammation, especially in cases of infertility.",
    prognosis: "Prognosis for acute endometritis is excellent with prompt antibiotic therapy. Chronic endometritis can be a treatable cause of infertility and recurrent pregnancy loss.",
    notes: "The histologic hallmark of chronic endometritis is the presence of plasma cells in the endometrial stroma. [12]",
    filters: {
      etiology: ["Polymicrobial Infection", "Postpartum", "IUD"],
      clinical: ["Fever", "Uterine Tenderness", "Abnormal Bleeding"],
      diagnosis: ["Clinical Diagnosis (Acute)", "Endometrial Biopsy (Chronic)"],
      treatment: ["IV Antibiotics", "Doxycycline"]
    }
  },
  {
    id: "Gyn14",
    name: "Endometriosis and Adenomyosis",
    etiology: ["Ectopic Endometrial Tissue"],
    pathogenesis: "Endometriosis: Presence of endometrial glands and stroma outside the uterus. Theories include retrograde menstruation, metaplastic transformation, and lymphatic/vascular dissemination. This ectopic tissue is hormonally responsive, leading to cyclic bleeding, inflammation, and fibrosis. [5, 14] Adenomyosis: Presence of endometrial tissue within the myometrium, likely from downgrowth of the endometrium into the uterine muscle. [9, 15]",
    morphology: "Endometriosis: Grossly appears as red, blue, or black 'powder-burn' lesions, fibrous adhesions, or ovarian cysts filled with old blood ('chocolate cysts' or endometriomas). Microscopic: Requires the presence of both endometrial glands and stroma. [5] Adenomyosis: Grossly, the uterus is enlarged, globular, and boggy. The myometrium appears thickened with small, hemorrhagic, or cystic areas. Microscopic: Nests of endometrial glands and stroma are seen within the myometrial muscle, at least 2.5 mm from the basalis layer.",
    clinicalFeatures: "Endometriosis: Classic triad of dysmenorrhea, dyspareunia, and infertility. Chronic pelvic pain is common. [5] Adenomyosis: Presents with menorrhagia (heavy menstrual bleeding) and severe dysmenorrhea. The uterus is often tender and symmetrically enlarged. [9]",
    diagnosis: "Endometriosis: Definitive diagnosis is by laparoscopy with biopsy. Imaging (ultrasound, MRI) can identify endometriomas. Adenomyosis: Often a presumptive clinical diagnosis. Transvaginal ultrasound or MRI can be highly suggestive, showing a thickened junctional zone. Definitive diagnosis is histologic, after hysterectomy.",
    treatment: "Endometriosis: Medical management includes NSAIDs and hormonal therapies (OCPs, progestins, GnRH agonists) to suppress ovulation. Surgical treatment involves excision or ablation of lesions. Adenomyosis: Medical treatment is similar to endometriosis. The only definitive treatment is hysterectomy.",
    management: "Aims to manage pain, preserve fertility, and prevent progression. A multidisciplinary approach involving gynecology, pain management, and physical therapy is often needed.",
    prognosis: "Both are chronic conditions that typically regress after menopause. They can significantly impact quality of life and fertility.",
    notes: "Endometriosis is endometrial tissue outside the uterus, while adenomyosis is endometrial tissue inside the myometrium. [5, 9, 15, 24]",
    filters: {
      etiology: ["Retrograde Menstruation", "Ectopic Tissue"],
      clinical: ["Dysmenorrhea", "Infertility", "Menorrhagia"],
      diagnosis: ["Laparoscopy", "Transvaginal Ultrasound", "MRI"],
      treatment: ["Hormonal Therapy", "Surgery", "Hysterectomy"]
    }
  },

  {
    id: "Gyn15",
    name: "Endometrial Hyperplasia",
    etiology: ["Unopposed Estrogen"],
    pathogenesis: "Prolonged and excessive estrogen stimulation of the endometrium without the counteracting effects of progesterone. This leads to the proliferation of endometrial glands, increasing the gland-to-stroma ratio. Sources of unopposed estrogen include anovulatory cycles, obesity (peripheral conversion of androgens), and estrogen-producing tumors.",
    morphology: "Gross: The endometrium may appear thickened and lush. Microscopic: Characterized by an increased proliferation of endometrial glands relative to the stroma. It is classified based on architectural complexity and the presence or absence of nuclear atypia. The most important distinction is 'hyperplasia without atypia' vs. 'atypical hyperplasia / endometrioid intraepithelial neoplasia (EIN)'.",
    clinicalFeatures: "Presents as abnormal uterine bleeding, which can be heavy, prolonged, or intermenstrual. It is a common cause of postmenopausal bleeding.",
    diagnosis: "Diagnosis is made via endometrial sampling (biopsy or D&C). Transvaginal ultrasound may show a thickened endometrial stripe (>4-5 mm in postmenopausal women), prompting biopsy.",
    treatment: "Hyperplasia without atypia is managed medically with progestin therapy (oral or IUD) to counteract the estrogen effect. Atypical hyperplasia (EIN) has a high risk of coexistent or subsequent carcinoma and is typically treated with hysterectomy. Fertility-sparing management with high-dose progestins is an option for select young patients after thorough evaluation.",
    management: "Follow-up endometrial sampling is necessary for patients treated medically to ensure regression of the hyperplasia. Weight loss is encouraged in obese patients.",
    prognosis: "The risk of progression to carcinoma is low (<5%) for hyperplasia without atypia but high (around 30-40%) for atypical hyperplasia/EIN.",
    notes: "Atypical hyperplasia (also called Endometrioid Intraepithelial Neoplasia - EIN) is the direct precursor to endometrioid endometrial carcinoma.",
    filters: {
      etiology: ["Unopposed Estrogen", "Obesity", "Anovulation"],
      clinical: ["Abnormal Uterine Bleeding", "Postmenopausal Bleeding"],
      diagnosis: ["Endometrial Biopsy", "Thickened Endometrium"],
      treatment: ["Progestin Therapy", "Hysterectomy"]
    }
  },
  {
    id: "Gyn16",
    name: "Endometrial Carcinoma",
    etiology: ["Unopposed Estrogen", "Genetic Mutations"],
    pathogenesis: "Two main types exist. Type I (Endometrioid, ~80%) is estrogen-dependent, arises from atypical hyperplasia, and is associated with mutations in PTEN, PIK3CA, and KRAS. It typically occurs in perimenopausal women with risk factors like obesity and diabetes. Type II (Serous, ~15%) is estrogen-independent, arises in a background of endometrial atrophy, is aggressive, and is associated with TP53 mutations. It typically occurs in older, postmenopausal women.",
    morphology: "Type I (Endometrioid): Grossly appears as a polypoid mass. Microscopically, it resembles normal endometrial glands (back-to-back glands with little stroma). Type II (Serous): Grossly can be a large, bulky tumor or deeply invasive. Microscopically, it shows papillary structures with marked nuclear atypia and pleomorphism.",
    clinicalFeatures: "Presents with abnormal uterine bleeding, especially postmenopausal bleeding. May also cause pelvic pain or a palpable mass in later stages.",
    diagnosis: "Endometrial biopsy or D&C provides a tissue diagnosis. Staging is surgical (FIGO staging) and involves hysterectomy, bilateral salpingo-oophorectomy, and lymph node assessment.",
    treatment: "Primary treatment is total hysterectomy with bilateral salpingo-oophorectomy. Depending on the stage, grade, and histologic type, adjuvant radiation and/or chemotherapy may be required. Type II tumors are treated more aggressively.",
    management: "Post-treatment surveillance for recurrence. Genetic counseling for patients with family history suggestive of Lynch syndrome (associated with Type I).",
    prognosis: "Prognosis depends on stage and histologic type. Type I carcinomas are often diagnosed at an early stage and have a good prognosis. Type II carcinomas are aggressive, often diagnosed at a late stage, and have a poor prognosis.",
    notes: "Endometrial carcinoma is divided into Type I (estrogen-related, endometrioid, PTEN mutations) and Type II (atrophy-related, serous, p53 mutations).",
    filters: {
      etiology: ["Unopposed Estrogen", "PTEN Mutation", "TP53 Mutation"],
      clinical: ["Postmenopausal Bleeding", "Abnormal Bleeding"],
      diagnosis: ["Endometrial Biopsy", "Surgical Staging"],
      treatment: ["Hysterectomy", "Chemoradiation"]
    }
  },
  {
    id: "Gyn17",
    name: "Leiomyoma (Fibroid)",
    etiology: ["Hormonal Stimulation", "Genetic Factors"],
    pathogenesis: "Benign monoclonal tumors of myometrial smooth muscle cells. Their growth is estrogen and progesterone dependent, causing them to enlarge during pregnancy and regress after menopause. Specific somatic mutations, particularly in the MED12 gene, are found in a majority of fibroids.",
    morphology: "Gross: Sharply circumscribed, discrete, round, firm, gray-white tumors with a characteristic whorled cut surface. They can be located within the myometrium (intramural), beneath the endometrium (submucosal), or beneath the serosa (subserosal). Microscopic: Composed of bundles of uniform, spindle-shaped smooth muscle cells with eosinophilic cytoplasm and oval nuclei.",
    clinicalFeatures: "Often asymptomatic. When symptomatic, they cause menorrhagia (heavy menstrual bleeding), which can lead to anemia. They can also cause a feeling of pelvic pressure, pain, and reproductive dysfunction (infertility, recurrent pregnancy loss).",
    diagnosis: "Pelvic examination may reveal an enlarged, mobile, irregular uterus. Pelvic ultrasound is the primary imaging modality for diagnosis and characterization.",
    treatment: "Asymptomatic fibroids are observed. Symptomatic treatment includes hormonal therapies (e.g., GnRH agonists, progestins) to reduce bleeding and size. Surgical options include myomectomy (removal of fibroids) for those desiring fertility, or hysterectomy for definitive treatment. Uterine artery embolization is another option.",
    management: "Management is tailored to symptoms, fibroid size/location, and the patient's desire for fertility.",
    prognosis: "Excellent. They are benign and do not transform into leiomyosarcomas. Symptoms resolve after menopause.",
    notes: "Leiomyomas are extremely common benign smooth muscle tumors of the myometrium with a characteristic whorled appearance.",
    filters: {
      etiology: ["Estrogen Dependent", "MED12 Mutation"],
      clinical: ["Menorrhagia", "Pelvic Pressure", "Anemia"],
      diagnosis: ["Pelvic Ultrasound", "Clinical Exam"],
      treatment: ["Myomectomy", "Hysterectomy", "Hormonal Therapy"]
    }
  },
  {
    id: "Gyn18",
    name: "Leiomyosarcoma",
    etiology: ["Spontaneous Mutation"],
    pathogenesis: "A malignant tumor of myometrial smooth muscle that arises de novo from mesenchymal cells, not from pre-existing leiomyomas. The pathogenesis involves complex karyotypes and mutations in genes like TP53 and RB, distinct from the mutations found in benign fibroids.",
    morphology: "Gross: Typically solitary, large, fleshy masses that invade the uterine wall. They often show areas of necrosis and hemorrhage, and have poorly defined, infiltrative borders. They lack the whorled appearance of leiomyomas. Microscopic: Diagnosis rests on a combination of three features: coagulative tumor cell necrosis, significant cytologic atypia (pleomorphism, hyperchromasia), and high mitotic activity (>10 mitoses per 10 high-power fields).",
    clinicalFeatures: "Most commonly presents in postmenopausal women with abnormal uterine bleeding, pelvic pain, or a rapidly enlarging uterine mass. Symptoms can be indistinguishable from those of a benign fibroid.",
    diagnosis: "Diagnosis is rarely made preoperatively. It is often an unexpected finding after hysterectomy or myomectomy for presumed fibroids. Imaging cannot reliably distinguish between a benign and malignant lesion.",
    treatment: "Total hysterectomy is the primary treatment. The role of adjuvant chemotherapy or radiation is controversial but may be used for advanced disease. They are generally resistant to therapy.",
    management: "Staging is done at the time of surgery. Close surveillance for recurrence, which is common and often occurs in the lungs.",
    prognosis: "Poor. Leiomyosarcomas are aggressive tumors with a high rate of recurrence and metastasis. The 5-year survival rate is approximately 40%.",
    notes: "Leiomyosarcomas are malignant smooth muscle tumors that arise de novo and are defined by the triad of necrosis, atypia, and high mitotic index.",
    filters: {
      etiology: ["De Novo Mutation", "Mesenchymal Origin"],
      clinical: ["Postmenopausal Bleeding", "Rapidly Enlarging Mass"],
      diagnosis: ["Histopathology", "Necrosis", "Atypia", "Mitoses"],
      treatment: ["Hysterectomy", "Chemotherapy"]
    }
  },
  {
    id: "Gyn19",
    name: "Follicular and Corpus Luteum Cysts",
    etiology: ["Hormonal Dysfunction"],
    pathogenesis: "These are functional, non-neoplastic cysts related to the ovulatory cycle. Follicular cysts occur when a mature ovarian follicle fails to ovulate or regress, continuing to fill with fluid. Corpus luteum cysts form when the corpus luteum fails to involute after ovulation and becomes enlarged or hemorrhagic.",
    morphology: "Follicular Cyst: Grossly, a thin-walled, unilocular cyst filled with clear serous fluid, usually <5 cm. Microscopically, it is lined by granulosa cells. Corpus Luteum Cyst: Grossly, may have a thicker, yellowish wall and can contain blood (hemorrhagic corpus luteum). Microscopically, it is lined by luteinized granulosa and theca cells.",
    clinicalFeatures: "Usually asymptomatic and resolve spontaneously. Can cause mild pelvic pain, menstrual irregularities, or dyspareunia. Rupture can cause acute, severe abdominal pain and hemoperitoneum, mimicking a surgical emergency.",
    diagnosis: "Pelvic ultrasound is the diagnostic tool of choice, showing a simple (thin-walled, anechoic) unilocular cyst.",
    treatment: "Most require no treatment and are managed with observation and a follow-up ultrasound in 1-2 menstrual cycles to ensure resolution. Oral contraceptives may be prescribed to prevent the formation of new cysts.",
    management: "For a ruptured cyst with significant hemoperitoneum and hemodynamic instability, surgical intervention (laparoscopy) may be necessary.",
    prognosis: "Excellent. These are benign, self-limited conditions.",
    notes: "These are the most common cause of ovarian enlargement and are functional cysts related to disturbances in the normal ovulatory cycle.",
    filters: {
      etiology: ["Anovulation", "Hormonal Imbalance"],
      clinical: ["Asymptomatic", "Pelvic Pain", "Menstrual Irregularity"],
      diagnosis: ["Pelvic Ultrasound", "Simple Cyst"],
      treatment: ["Observation", "Oral Contraceptives"]
    }
  },
  {
    id: "Gyn20",
    name: "Ovarian Surface Epithelial Tumors (General)",
    etiology: ["Epithelial Invagination", "Genetic Factors"],
    pathogenesis: "Derived from the coelomic mesothelium that covers the ovarian surface. Repeated ovulation and repair cause this epithelium to invaginate into the ovarian cortex, forming inclusion cysts that can undergo metaplastic and neoplastic transformation. Key types include serous, mucinous, and endometrioid. Genetic factors like BRCA1/BRCA2 mutations are significant, especially for high-grade serous carcinoma.",
    morphology: "Varies by type. Serous tumors have watery fluid and papillary architecture. Mucinous tumors are filled with thick mucin and are often multiloculated. Endometrioid tumors resemble endometrial glands. They are classified as benign (cystadenoma), borderline (low malignant potential), or malignant (carcinoma) based on epithelial proliferation, atypia, and invasion.",
    clinicalFeatures: "Often asymptomatic until large. Symptoms are vague and include abdominal bloating, pelvic pressure, urinary frequency, and early satiety. Acute pain can occur from torsion or rupture. Ascites is common with malignant tumors.",
    diagnosis: "Pelvic ultrasound is the initial imaging test. The tumor marker CA-125 is often elevated in malignant cases but is not specific. Definitive diagnosis and staging are surgical.",
    treatment: "Benign tumors may be removed via cystectomy. Borderline and malignant tumors require surgical staging, which includes hysterectomy, bilateral salpingo-oophorectomy, omentectomy, and lymph node sampling. Chemotherapy is the mainstay for advanced-stage carcinoma.",
    management: "A multidisciplinary oncology approach is essential for malignant tumors. Genetic counseling is important for patients with high-grade serous carcinoma due to the association with BRCA mutations.",
    prognosis: "Highly dependent on histologic type and stage at diagnosis. Benign and borderline tumors have excellent prognoses. Malignant tumors, often diagnosed late, have a poor prognosis.",
    notes: "These are the most common group of ovarian tumors and are classified into benign, borderline, and malignant categories.",
    filters: {
      etiology: ["BRCA1", "BRCA2", "Repeated Ovulation"],
      clinical: ["Abdominal Bloating", "Pelvic Mass", "Ascites"],
      diagnosis: ["Pelvic Ultrasound", "CA-125", "Surgical Staging"],
      treatment: ["Cystectomy", "Surgical Staging", "Chemotherapy"]
    }
  },

  {
    id: "Gyn21",
    name: "Serous Tumors (Ovarian)",
    etiology: ["BRCA1/BRCA2 Mutations", "Fallopian Tube Origin"],
    pathogenesis: "Benign and borderline tumors arise from ovarian surface epithelium. High-grade serous carcinoma (HGSC), the most common and aggressive type, is now believed to originate primarily from precursor lesions (serous tubal intraepithelial carcinoma, or STIC) in the fimbriated end of the fallopian tube. These are strongly associated with TP53 mutations, followed by BRCA1/BRCA2 inactivation.",
    morphology: "Gross: Cysts filled with clear, watery (serous) fluid. Benign tumors have smooth walls. Borderline and malignant tumors have complex papillary (cauliflower-like) growths. HGSC often presents as a solid, necrotic mass with extensive peritoneal spread. Microscopic: Lined by ciliated and non-ciliated columnar cells resembling fallopian tube epithelium. Benign (cystadenoma) has a single cell layer. Borderline shows stratification and mild atypia without stromal invasion. Carcinoma shows destructive stromal invasion and high-grade nuclear atypia. Psammoma bodies (laminated calcifications) are common.",
    clinicalFeatures: "Vague abdominal symptoms: bloating, pelvic pain, early satiety. Often presents at a late stage with ascites and widespread peritoneal implants.",
    diagnosis: "Pelvic ultrasound followed by CT scan for staging. CA-125 is typically markedly elevated in HGSC. Diagnosis is confirmed by histology after surgical removal.",
    treatment: "Benign: Simple cystectomy. Borderline: Surgical staging. Malignant (HGSC): Aggressive cytoreductive (debulking) surgery followed by platinum-based chemotherapy (e.g., Carboplatin/Paclitaxel). PARP inhibitors (e.g., Olaparib) are effective maintenance therapy, especially in BRCA-mutated cases.",
    management: "Genetic testing for BRCA mutations is standard for all patients with HGSC. Prophylactic salpingo-oophorectomy is recommended for BRCA carriers.",
    prognosis: "Benign/Borderline: Excellent. HGSC: Generally poor due to late-stage diagnosis. 5-year survival for advanced disease is ~30%, though improving with targeted therapies.",
    notes: "High-grade serous carcinoma is the most common malignant ovarian cancer, originates from the fallopian tube, and is strongly associated with TP53 and BRCA mutations.",
    filters: {
      etiology: ["Fallopian Tube Origin", "BRCA1/BRCA2", "TP53 Mutation"],
      clinical: ["Ascites", "Bloating", "High CA-125"],
      diagnosis: ["STIC lesion", "Psammoma Bodies", "Surgical Staging"],
      treatment: ["Cytoreductive Surgery", "Platinum Chemotherapy", "PARP Inhibitors"]
    }
  },
  {
    id: "Gyn22",
    name: "Mucinous Tumors (Ovarian)",
    etiology: ["KRAS Mutation"],
    pathogenesis: "Arise from metaplastic transformation of the ovarian surface epithelium into endocervical-type or intestinal-type mucin-producing cells. Most are driven by mutations in the KRAS proto-oncogene. Unlike serous tumors, they are not associated with BRCA mutations.",
    morphology: "Gross: Can be enormous, often filling the entire abdomen. They are typically multiloculated cysts filled with thick, gelatinous mucin. Microscopic: Lined by tall columnar epithelial cells with apical mucin and basal nuclei, resembling gastric or intestinal epithelium. Benign (cystadenoma) has a single cell layer. Borderline shows glandular complexity and mild atypia. Carcinoma shows stromal invasion.",
    clinicalFeatures: "Presents as a large abdominal mass, pressure, or pain. If the tumor ruptures, it can lead to pseudomyxoma peritonei, a condition where the abdomen fills with mucinous material and tumor implants.",
    diagnosis: "Ultrasound and CT show a large, multiseptated cystic mass. Tumor markers like CEA and CA 19-9 may be elevated. It is critical to exclude a primary gastrointestinal (especially appendiceal) tumor that has metastasized to the ovary.",
    treatment: "Surgical removal is the primary treatment. For borderline and malignant tumors, comprehensive surgical staging is performed. Unlike serous carcinoma, mucinous carcinomas are often less responsive to platinum-based chemotherapy.",
    management: "Careful intraoperative inspection of the appendix and GI tract is mandatory to rule out a primary GI source.",
    prognosis: "Prognosis for benign and borderline tumors confined to the ovary is excellent. Malignant tumors have a worse prognosis. Pseudomyxoma peritonei has a poor long-term prognosis.",
    notes: "Mucinous tumors can become very large and are associated with KRAS mutations and the risk of pseudomyxoma peritonei.",
    filters: {
      etiology: ["KRAS Mutation", "Metaplasia"],
      clinical: ["Large Abdominal Mass", "Pseudomyxoma Peritonei"],
      diagnosis: ["Multiloculated Cyst", "CEA Elevation", "Rule out GI primary"],
      treatment: ["Surgical Removal", "Staging"]
    }
  },
  {
    id: "Gyn23",
    name: "Endometrioid Tumors (Ovarian)",
    etiology: ["Endometriosis", "PTEN/PIK3CA Mutations"],
    pathogenesis: "Believed to arise from endometriosis in about 15-20% of cases. The molecular pathogenesis is similar to Type I (endometrioid) endometrial carcinoma, involving mutations in PTEN, PIK3CA, and ARID1A. There is a strong association with synchronous endometrioid carcinoma of the endometrium.",
    morphology: "Gross: Can be cystic, containing hemorrhagic fluid, or solid. They arise in a background of endometriosis. Microscopic: Composed of tubular glands that closely resemble benign or malignant endometrium. They are graded from 1 to 3 based on glandular architecture.",
    clinicalFeatures: "Presents as a pelvic mass. May have a history of endometriosis with chronic pelvic pain. Can present with abnormal uterine bleeding if a synchronous endometrial primary is present.",
    diagnosis: "Pelvic ultrasound shows a complex cystic and solid mass. CA-125 may be elevated. Diagnosis is confirmed by histology. Endometrial sampling should be performed to rule out a synchronous primary.",
    treatment: "Treatment is surgical staging (hysterectomy, bilateral salpingo-oophorectomy, etc.), similar to other epithelial ovarian cancers. They are generally chemosensitive to platinum-based regimens.",
    management: "Evaluation of the endometrium is crucial due to the high rate of synchronous primary endometrial cancer.",
    prognosis: "Prognosis is generally better than for serous carcinoma of a similar stage, as they are often low-grade and diagnosed at an earlier stage.",
    notes: "Endometrioid tumors of the ovary are associated with endometriosis and synchronous endometrial cancer, and share molecular features (e.g., PTEN mutations) with uterine endometrioid carcinoma.",
    filters: {
      etiology: ["Endometriosis", "PTEN Mutation", "Lynch Syndrome"],
      clinical: ["Pelvic Mass", "History of Endometriosis"],
      diagnosis: ["Histology", "Endometrial Sampling"],
      treatment: ["Surgical Staging", "Chemotherapy"]
    }
  },
  {
    id: "Gyn24",
    name: "Clear Cell Carcinoma (Ovarian)",
    etiology: ["Endometriosis", "ARID1A/PIK3CA Mutations"],
    pathogenesis: "Like endometrioid tumors, clear cell carcinomas are strongly associated with endometriosis, suggesting it as a precursor lesion. They are characterized by mutations in ARID1A and PIK3CA. They are not typically associated with BRCA mutations.",
    morphology: "Gross: Usually presents as a large, unilocular cyst containing a solid mural nodule. Microscopic: Characterized by large epithelial cells with abundant clear cytoplasm (due to glycogen) arranged in solid, papillary, or tubulocystic patterns. 'Hobnail' cells, with nuclei that bulge into the lumen, are a classic feature.",
    clinicalFeatures: "Presents as a pelvic mass. It has the highest association with paraneoplastic hypercalcemia and venous thromboembolism among all ovarian cancers.",
    diagnosis: "Imaging shows a complex adnexal mass. Diagnosis is made by histology.",
    treatment: "Standard surgical staging is the primary treatment. However, these tumors are known to be relatively resistant to standard platinum-based chemotherapy, leading to poorer outcomes compared to other histologic types at similar stages.",
    management: "Management of paraneoplastic syndromes like hypercalcemia and prophylaxis for thromboembolism are important considerations.",
    prognosis: "When confined to the ovary (Stage I), the prognosis is good. However, for advanced-stage disease, the prognosis is poor due to chemoresistance.",
    notes: "Clear cell carcinoma is associated with endometriosis, hypercalcemia, and thromboembolism, and is characterized by hobnail cells and clear cytoplasm.",
    filters: {
      etiology: ["Endometriosis", "ARID1A Mutation"],
      clinical: ["Pelvic Mass", "Hypercalcemia", "Thromboembolism"],
      diagnosis: ["Hobnail Cells", "Clear Cytoplasm", "Histology"],
      treatment: ["Surgical Staging", "Chemoresistance"]
    }
  },
  {
    id: "Gyn25",
    name: "Teratoma (Mature/Dermoid Cyst)",
    etiology: ["Germ Cell Origin"],
    pathogenesis: "Benign germ cell tumors that arise from the totipotent germ cells of the ovary. They differentiate along multiple somatic cell lines, forming tissues from all three germ layers (ectoderm, mesoderm, endoderm). They are the most common ovarian germ cell tumor, typically occurring in young women.",
    morphology: "Gross: Unilocular cyst containing a greasy mix of sebaceous material and hair. A solid protuberance called the 'Rokitansky nodule' or 'dermoid plug' is often present, containing tissues like teeth, bone, and cartilage. Microscopic: A wide variety of mature tissues can be seen, with skin and skin adnexal structures (hair follicles, sebaceous glands) being most common. Thyroid tissue may be present (struma ovarii).",
    clinicalFeatures: "Often asymptomatic and found incidentally. Can cause pelvic pain or pressure. They are prone to ovarian torsion due to their weight and mobility, presenting as acute, severe abdominal pain.",
    diagnosis: "Pelvic ultrasound is highly characteristic, showing a complex cyst with hyperechoic components (sebaceous material), calcifications (teeth), and echogenic lines (hair). CT can also clearly visualize fat and calcifications.",
    treatment: "Surgical removal, typically by ovarian cystectomy to preserve ovarian tissue, is the treatment of choice to prevent torsion and confirm the diagnosis.",
    management: "Careful inspection for immature elements is needed, although this is rare. In about 1% of cases, malignant transformation (usually to squamous cell carcinoma) can occur, typically in older women.",
    prognosis: "Excellent. It is a benign condition.",
    notes: "Mature cystic teratomas (dermoid cysts) are benign germ cell tumors containing tissues from all three germ layers, most commonly skin, hair, and teeth.",
    filters: {
      etiology: ["Germ Cell"],
      clinical: ["Asymptomatic", "Ovarian Torsion", "Pelvic Pain"],
      diagnosis: ["Ultrasound with Calcifications", "Fat on CT"],
      treatment: ["Ovarian Cystectomy"]
    }
  },
  {
    id: "Gyn26",
    name: "Dysgerminoma",
    etiology: ["Germ Cell Origin", "KIT Mutations"],
    pathogenesis: "A malignant tumor composed of undifferentiated germ cells, analogous to seminoma in the testis. It is the most common malignant ovarian germ cell tumor. Mutations in the KIT gene are common. Some cases arise in patients with gonadal dysgenesis (e.g., Swyer syndrome).",
    morphology: "Gross: Solid, fleshy, tan or cream-colored lobulated mass. Microscopic: Composed of large, uniform 'fried egg' cells with distinct cell borders, clear cytoplasm (glycogen), and central nuclei. The tumor cells are arranged in sheets or nests separated by fibrous septa containing a prominent lymphocytic infiltrate.",
    clinicalFeatures: "Typically presents in adolescents and young women as a rapidly growing abdominal mass and pelvic pain. It produces tumor markers such as LDH (lactate dehydrogenase) and sometimes a small amount of hCG.",
    diagnosis: "Ultrasound shows a solid adnexal mass. Tumor markers (LDH, hCG, AFP) should be checked. Diagnosis is confirmed by histology post-surgery.",
    treatment: "Unilateral salpingo-oophorectomy is the primary treatment for disease confined to one ovary, preserving fertility. Dysgerminomas are extremely sensitive to both radiation and chemotherapy. Platinum-based chemotherapy is used for advanced disease.",
    management: "Surgical staging is performed at the time of initial surgery. Surveillance with imaging and tumor markers follows treatment.",
    prognosis: "Excellent. With modern therapy, cure rates are over 95%, even for advanced-stage disease, due to high chemosensitivity.",
    notes: "The ovarian counterpart to testicular seminoma, dysgerminoma is a malignant germ cell tumor composed of 'fried egg' cells, produces LDH, and is highly radiosensitive and chemosensitive.",
    filters: {
      etiology: ["Germ Cell", "KIT Mutation", "Gonadal Dysgenesis"],
      clinical: ["Rapidly Growing Mass", "Elevated LDH"],
      diagnosis: ["Fried Egg Cells", "Lymphocytic Infiltrate", "Histology"],
      treatment: ["Unilateral Salpingo-oophorectomy", "Chemotherapy"]
    }
  },
  {
    id: "Gyn27",
    name: "Yolk Sac Tumor (Endodermal Sinus Tumor)",
    etiology: ["Germ Cell Origin"],
    pathogenesis: "A malignant germ cell tumor that differentiates towards extraembryonic yolk sac structures. It is the second most common malignant germ cell tumor, typically affecting children and young women.",
    morphology: "Gross: Large, solid mass with prominent areas of necrosis and hemorrhage. Microscopic: Characterized by a lace-like or reticular network of medium-sized cuboidal cells. The pathognomonic feature is the Schiller-Duval body, a structure resembling a primitive glomerulus with a central blood vessel surrounded by tumor cells in a cystic space. Eosinophilic, hyaline globules that are positive for alpha-fetoprotein (AFP) are also characteristic.",
    clinicalFeatures: "Presents as a rapidly enlarging abdominal mass with pain. It almost always produces high levels of alpha-fetoprotein (AFP), which serves as a crucial tumor marker.",
    diagnosis: "Pelvic ultrasound shows a complex, predominantly solid mass. A markedly elevated serum AFP level in a young woman with an adnexal mass is highly suggestive. Diagnosis is confirmed by histology.",
    treatment: "Surgery (unilateral salpingo-oophorectomy and staging) followed by mandatory combination chemotherapy (e.g., BEP: Bleomycin, Etoposide, Cisplatin) is standard for all stages. These tumors are aggressive and not treated with surgery alone.",
    management: "Serum AFP is used to monitor for response to therapy and for recurrence.",
    prognosis: "Prognosis was once dismal but has improved dramatically with the advent of effective chemotherapy. Cure rates are now high.",
    notes: "Yolk sac tumors are aggressive germ cell tumors that produce AFP and are histologically defined by the presence of Schiller-Duval bodies.",
    filters: {
      etiology: ["Germ Cell"],
      clinical: ["Abdominal Pain", "Elevated AFP"],
      diagnosis: ["Schiller-Duval Body", "High AFP", "Histology"],
      treatment: ["Surgery plus Chemotherapy", "BEP Regimen"]
    }
  },
  {
    id: "Gyn28",
    name: "Granulosa Cell Tumor",
    etiology: ["Sex Cord-Stromal Origin", "FOXL2 Mutation"],
    pathogenesis: "A low-grade malignant tumor of sex cord-stromal origin, composed of granulosa cells from the ovarian follicle. The vast majority of adult-type tumors have a specific somatic mutation in the FOXL2 gene. These tumors are hormonally active and produce large amounts of estrogen.",
    morphology: "Gross: Can be solid or cystic, often with a yellow cut surface due to lipid content. Microscopic: Composed of small, cuboidal cells with scant cytoplasm and grooved, 'coffee-bean' nuclei. The pathognomonic feature is the Call-Exner body, a small, rosette-like structure where tumor cells are arranged around an eosinophilic fluid-filled space. Inhibin is a key immunohistochemical marker.",
    clinicalFeatures: "Presents differently based on age. In postmenopausal women, estrogen production causes postmenopausal bleeding (due to endometrial hyperplasia/carcinoma). In prepubertal girls, it causes precocious puberty. Can also present as an adnexal mass.",
    diagnosis: "Ultrasound shows a complex or solid adnexal mass. High serum levels of inhibin and estrogen are highly suggestive. Endometrial biopsy is mandatory in cases of postmenopausal bleeding. Diagnosis is confirmed by histology.",
    treatment: "Primarily surgical, with unilateral salpingo-oophorectomy for young patients with early-stage disease, or full staging with hysterectomy for older patients. They are not very sensitive to chemotherapy.",
    management: "Long-term follow-up is essential as these tumors are known for late recurrences (10-20 years after diagnosis). Serum inhibin is used as a tumor marker for surveillance.",
    prognosis: "Generally good for early-stage disease, but late recurrences are a significant concern.",
    notes: "Granulosa cell tumors are estrogen-producing stromal tumors characterized by Call-Exner bodies and 'coffee-bean' nuclei, and are associated with FOXL2 mutations.",
    filters: {
      etiology: ["Sex Cord-Stromal", "FOXL2 Mutation"],
      clinical: ["Postmenopausal Bleeding", "Precocious Puberty", "Elevated Inhibin"],
      diagnosis: ["Call-Exner Bodies", "Coffee Bean Nuclei", "High Inhibin"],
      treatment: ["Surgical Removal", "Long-term Surveillance"]
    }
  },
  {
    id: "Gyn29",
    name: "Sertoli-Leydig Cell Tumor",
    etiology: ["Sex Cord-Stromal Origin", "DICER1 Mutation"],
    pathogenesis: "A rare sex cord-stromal tumor composed of Sertoli cells, Leydig cells, and primitive gonadal stroma in varying proportions. They differentiate along a testicular lineage. A significant proportion are associated with germline or somatic mutations in the DICER1 gene.",
    morphology: "Gross: Solid, yellow-to-brown mass. Microscopic: Shows a variable pattern. Well-differentiated tumors form tubules composed of Sertoli cells, with clusters of large, eosinophilic Leydig cells in the stroma. Poorly differentiated tumors may be composed of primitive spindle cells.",
    clinicalFeatures: "These tumors are hormonally active, producing androgens. This leads to virilization (masculinization) in women, causing hirsutism, acne, deepening of the voice, and clitoromegaly. Oligomenorrhea or amenorrhea is common.",
    diagnosis: "Clinical presentation of virilization with an adnexal mass. Laboratory tests show elevated serum testosterone and DHEA levels. Diagnosis is confirmed by histology after surgical removal.",
    treatment: "Unilateral salpingo-oophorectomy is the treatment for most cases, preserving fertility. Full surgical staging is performed for poorly differentiated or advanced tumors. The role of chemotherapy is limited.",
    management: "Monitoring for recurrence. Genetic counseling for DICER1 mutation if suspected.",
    prognosis: "Prognosis is generally good and depends on the degree of differentiation and stage. Well-differentiated tumors are almost always benign.",
    notes: "Sertoli-Leydig cell tumors are androgen-producing stromal tumors that cause virilization and are associated with DICER1 mutations.",
    filters: {
      etiology: ["Sex Cord-Stromal", "DICER1 Mutation"],
      clinical: ["Virilization", "Hirsutism", "High Testosterone"],
      diagnosis: ["Histology", "Elevated Testosterone"],
      treatment: ["Unilateral Salpingo-oophorectomy"]
    }
  },
  {
    id: "Gyn30",
    name: "Salpingitis (PID)",
    etiology: ["Ascending Infection", "Polymicrobial"],
    pathogenesis: "Inflammation of the fallopian tube, almost always caused by an ascending infection from the lower genital tract. It is the major component of Pelvic Inflammatory Disease (PID). The most common causative organisms are Neisseria gonorrhoeae and Chlamydia trachomatis, but it is often a polymicrobial infection. The infection damages the ciliated tubal epithelium, leading to inflammation, scarring, and adhesions.",
    morphology: "Gross: In acute salpingitis, the fallopian tubes are swollen, red, and covered with a purulent exudate. The fimbriae may become sealed, leading to a pus-filled tube (pyosalpinx). Over time, this can resolve into a sterile, fluid-filled tube (hydrosalpinx). Microscopic: Acute inflammation with a dense neutrophilic infiltrate in the tubal wall and lumen. Chronic inflammation shows a plasma cell and lymphocytic infiltrate.",
    clinicalFeatures: "Pelvic pain, fever, vaginal discharge, and cervical motion tenderness ('chandelier sign'). However, many cases, especially those caused by Chlamydia, can be 'silent' or subclinical.",
    diagnosis: "Primarily a clinical diagnosis based on a low threshold of suspicion. Criteria include lower abdominal pain plus cervical motion, uterine, or adnexal tenderness. NAAT testing for Gonorrhea and Chlamydia is essential.",
    treatment: "Prompt treatment with broad-spectrum antibiotics (e.g., Ceftriaxone plus Doxycycline) is crucial to prevent long-term complications. Hospitalization and IV antibiotics may be required for severe cases.",
    management: "Treatment of sexual partners is necessary. Patients should be educated about the risk of long-term sequelae.",
    prognosis: "Good with early and appropriate treatment. However, long-term complications are common, including chronic pelvic pain, infertility (due to tubal scarring), and a significantly increased risk of ectopic pregnancy.",
    notes: "Salpingitis is a key part of PID, most often caused by ascending STIs, and can lead to infertility and ectopic pregnancy.",
    filters: {
      etiology: ["Neisseria gonorrhoeae", "Chlamydia trachomatis", "Ascending Infection"],
      clinical: ["Pelvic Pain", "Cervical Motion Tenderness", "Fever"],
      diagnosis: ["Clinical Diagnosis", "NAAT testing"],
      treatment: ["Broad-Spectrum Antibiotics", "Ceftriaxone", "Doxycycline"]
    }
  },
  {
    id: "Gyn31",
    name: "Ectopic Pregnancy",
    etiology: ["Impaired Tubal Transport", "PID"],
    pathogenesis: "Implantation of a fertilized ovum outside of the uterine endometrial cavity. Over 90% of cases occur in the fallopian tube (tubal pregnancy). Any condition that scars or damages the fallopian tube, impairing the transport of the embryo to the uterus, is a major risk factor. The most important risk factor is prior Pelvic Inflammatory Disease (PID), which causes tubal scarring. Other risks include prior tubal surgery, endometriosis, and IUD use.",
    morphology: "Gross: The fallopian tube is distended and may appear violaceous or ruptured. A gestational sac is identified within the tubal lumen. There is often significant hemorrhage. Microscopic: Chorionic villi and trophoblastic tissue are seen invading the tubal wall.",
    clinicalFeatures: "Classic triad is amenorrhea, vaginal bleeding, and abdominal pain, occurring about 6-8 weeks after the last menstrual period. A ruptured ectopic pregnancy is a medical emergency, presenting with severe abdominal pain, signs of shock (hypotension, tachycardia), and peritoneal signs from hemoperitoneum.",
    diagnosis: "Diagnosis is based on a positive pregnancy test (serum β-hCG) combined with a transvaginal ultrasound that fails to show an intrauterine pregnancy. An adnexal mass may be seen. A β-hCG level above the 'discriminatory zone' (~1500-2000 mIU/mL) without an IUP is highly suggestive.",
    treatment: "Medical management with Methotrexate is an option for stable patients with an early, unruptured ectopic. Surgical management (laparoscopic salpingostomy or salpingectomy) is required for ruptured ectopics, unstable patients, or those who are not candidates for methotrexate.",
    management: "Rh(D) immune globulin should be given to Rh-negative women. Serial β-hCG monitoring is required after treatment to ensure resolution.",
    prognosis: "Good for the mother if diagnosed and treated before rupture. It is a leading cause of maternal mortality in the first trimester. Future fertility may be impaired.",
    notes: "The single most important risk factor for ectopic pregnancy is prior PID, which causes tubal scarring and impairs embryo transport.",
    filters: {
      etiology: ["PID", "Tubal Scarring", "Prior Ectopic"],
      clinical: ["Abdominal Pain", "Amenorrhea", "Vaginal Bleeding"],
      diagnosis: ["Transvaginal Ultrasound", "Serum hCG", "No IUP"],
      treatment: ["Methotrexate", "Salpingectomy", "Salpingostomy"]
    }
  },
  {
    id: "Gyn32",
    name: "Hydatidiform Mole (Complete vs. Partial)",
    etiology: ["Aberrant Fertilization"],
    pathogenesis: "A type of gestational trophoblastic disease resulting from abnormal fertilization. A Complete Mole occurs when an empty ovum (no maternal DNA) is fertilized by one sperm (which then duplicates) or two sperm, resulting in a diploid karyotype that is entirely paternal in origin (e.g., 46,XX or 46,XY). A Partial Mole occurs when a normal ovum is fertilized by two sperm, resulting in a triploid karyotype (e.g., 69,XXY).",
    morphology: "Complete Mole: Grossly, the uterus is filled with edematous, grape-like vesicles with no fetal parts. Microscopically, there is diffuse, circumferential trophoblastic proliferation and marked hydropic swelling of all chorionic villi. Partial Mole: Grossly, contains some fetal parts and less prominent vesicular swelling. Microscopically, there is only focal trophoblastic proliferation and variable hydropic swelling of villi; fetal tissues are present.",
    clinicalFeatures: "Presents with vaginal bleeding in the first trimester. Uterine size is larger than expected for gestational age in complete moles. Serum β-hCG levels are extremely high in complete moles. Preeclampsia before 20 weeks is a classic sign of a complete mole.",
    diagnosis: "Ultrasound of a complete mole shows a 'snowstorm' pattern with no fetus. A partial mole shows a fetus (often with growth restriction) and a cystic placenta. Markedly elevated β-hCG confirms suspicion. Diagnosis is confirmed by histopathology of uterine contents.",
    treatment: "Suction curettage to evacuate the uterus.",
    management: "Serial monitoring of serum β-hCG levels after evacuation is mandatory to ensure they fall to zero. Persistent elevation suggests persistent/invasive disease or choriocarcinoma.",
    prognosis: "Complete moles have a ~2-3% risk of progressing to choriocarcinoma. Partial moles have a much lower risk. With appropriate follow-up, the prognosis is excellent.",
    notes: "Complete mole = empty egg + 1 or 2 sperm -> 46,XX/XY (all paternal), very high hCG, no fetus, 2% cancer risk. Partial mole = normal egg + 2 sperm -> 69,XXY, some fetal parts, lower hCG, minimal cancer risk.",
    filters: {
      etiology: ["Paternal-only DNA", "Triploidy", "Aberrant Fertilization"],
      clinical: ["Very High hCG", "Uterus Large for Dates", "Preeclampsia <20wks"],
      diagnosis: ["Snowstorm Ultrasound", "Histopathology", "Karyotyping"],
      treatment: ["Suction Curettage", "hCG Monitoring"]
    }
  },
  {
    id: "Gyn33",
    name: "Choriocarcinoma",
    etiology: ["Gestational Trophoblastic Neoplasia"],
    pathogenesis: "A highly malignant neoplasm of trophoblastic cells (cytotrophoblasts and syncytiotrophoblasts) that lacks chorionic villi. About 50% arise from complete hydatidiform moles, 25% from prior abortions, and 25% from normal pregnancies. It is characterized by its aggressive nature and tendency for early hematogenous spread, especially to the lungs and brain.",
    morphology: "Gross: Fleshy, yellow-white tumor with large areas of necrosis and hemorrhage. Microscopic: Composed of mixed sheets of anaplastic cytotrophoblasts and syncytiotrophoblasts. Crucially, no chorionic villi are formed. There is extensive invasion of blood vessels.",
    clinicalFeatures: "Can present with irregular vaginal bleeding after a pregnancy or mole. More often, it presents with symptoms of metastatic disease, such as dyspnea or hemoptysis (lung mets) or neurologic deficits (brain mets). Serum β-hCG is always elevated and serves as the tumor marker.",
    diagnosis: "A persistently rising or plateauing β-hCG level after any pregnancy event is highly suspicious. Imaging (CT chest/abdomen/pelvis, MRI brain) is used to stage the disease and identify metastases. Diagnosis is confirmed by histology if tissue is available, but treatment is often started based on clinical and radiographic findings.",
    treatment: "Choriocarcinoma is remarkably sensitive to chemotherapy. Non-metastatic and low-risk metastatic disease is treated with single-agent chemotherapy (Methotrexate). High-risk metastatic disease is treated with multi-agent chemotherapy. Hysterectomy may be performed in some cases.",
    management: "Serum β-hCG is used to monitor treatment response and for long-term surveillance.",
    prognosis: "Excellent. Even with widespread metastases, cure rates are very high with appropriate chemotherapy.",
    notes: "Choriocarcinoma is a malignant tumor of trophoblasts without villi, has a propensity for widespread hematogenous metastasis, produces high levels of hCG, and is exquisitely sensitive to chemotherapy.",
    filters: {
      etiology: ["Complete Mole", "Prior Pregnancy"],
      clinical: ["Metastatic Symptoms", "Hemoptysis", "Elevated hCG"],
      diagnosis: ["High hCG post-pregnancy", "Lung Metastases", "No Villi"],
      treatment: ["Chemotherapy", "Methotrexate"]
    }
  },
  {
    id: "Gyn34",
    name: "Acute Mastitis",
    etiology: ["Bacterial Infection", "Lactation"],
    pathogenesis: "An infection of the breast tissue, most commonly occurring during the first few weeks of breastfeeding (lactational mastitis). Cracks and fissures in the nipple allow skin flora, primarily Staphylococcus aureus, to enter the breast ducts. Stasis of milk provides a culture medium for bacterial growth, leading to infection and inflammation.",
    morphology: "Gross: The affected area of the breast is erythematous, swollen, and indurated. An abscess may form, which is a localized collection of pus. Microscopic: There is a dense neutrophilic infiltrate in the breast stroma and ducts, along with tissue necrosis in the case of an abscess.",
    clinicalFeatures: "Presents with a focal, painful, erythematous, and warm area on the breast, almost always unilateral. Systemic symptoms like fever, chills, and myalgias are common.",
    diagnosis: "Primarily a clinical diagnosis based on physical examination in a lactating woman.",
    treatment: "Treatment involves antibiotics that cover S. aureus (e.g., Dicloxacillin, Cephalexin). Crucially, patients should be encouraged to continue breastfeeding or pumping from the affected breast to ensure effective milk drainage and prevent abscess formation. If an abscess develops, it requires drainage via needle aspiration or incision.",
    management: "Proper breastfeeding technique can help prevent nipple trauma and milk stasis. Warm compresses can aid comfort and milk flow.",
    prognosis: "Excellent with prompt antibiotic treatment and effective milk removal. Recurrence is possible.",
    notes: "Acute mastitis is most commonly caused by S. aureus infection during lactation and is treated with antibiotics and continued milk drainage.",
    filters: {
      etiology: ["Staphylococcus aureus", "Lactation", "Milk Stasis"],
      clinical: ["Breast Pain", "Erythema", "Fever"],
      diagnosis: ["Clinical Diagnosis"],
      treatment: ["Antibiotics", "Continued Breastfeeding", "Abscess Drainage"]
    }
  },
  {
    id: "Gyn35",
    name: "Periductal Mastitis",
    etiology: ["Smoking", "Vitamin A Deficiency"],
    pathogenesis: "An inflammatory condition of the subareolar ducts, strongly associated with smoking. It is thought that toxic substances in tobacco smoke damage the ductal epithelium, leading to squamous metaplasia. The keratinizing squamous epithelium blocks the duct, causing dilation and rupture. An intense chronic and granulomatous inflammatory response ensues against the keratin debris.",
    morphology: "Gross: A painful, erythematous subareolar mass. A fistula tract may form, draining at the edge of the areola. Nipple retraction can occur due to underlying fibrosis. Microscopic: The key feature is keratinizing squamous metaplasia of the lining of the subareolar ducts. There is duct dilation, rupture, and a prominent chronic granulomatous inflammatory reaction to keratin.",
    clinicalFeatures: "Presents as a painful, erythematous, palpable subareolar mass in a smoker (typically female). It can form a recurrent abscess or a chronic draining fistula. Nipple retraction is a common and important finding.",
    diagnosis: "Clinical presentation in a smoker is highly suggestive. Ultrasound can show a subareolar inflammatory mass or abscess. Biopsy may be needed to confirm the diagnosis and rule out cancer.",
    treatment: "Antibiotics for acute inflammation. Incision and drainage for abscesses. The definitive treatment for recurrent disease is surgical excision of the affected duct and fistula tract.",
    management: "Smoking cessation is the single most important intervention to prevent recurrence.",
    prognosis: "The condition has a very high rate of recurrence if the patient continues to smoke.",
    notes: "Periductal mastitis is strongly linked to smoking and is caused by squamous metaplasia of the subareolar ducts, leading to a painful mass and nipple retraction.",
    filters: {
      etiology: ["Smoking", "Squamous Metaplasia"],
      clinical: ["Subareolar Mass", "Nipple Retraction", "Fistula"],
      diagnosis: ["Clinical History", "Biopsy"],
      treatment: ["Surgical Excision", "Smoking Cessation"]
    }
  },

  {
    id: "Gyn36",
    name: "Mammary Duct Ectasia",
    etiology: ["Idiopathic", "Aging"],
    pathogenesis: "A condition characterized by the dilation (ectasia) of the large subareolar ducts. The cause is not well understood but is thought to be related to aging and involutional changes in the breast. The dilated ducts fill with granular debris and lipid-laden macrophages. Rupture of the duct releases this material into the stroma, inciting a periductal chronic inflammatory reaction, often with a predominance of plasma cells.",
    morphology: "Gross: A poorly defined periareolar mass may be palpable. A thick, cheesy, or multicolored (white, green, brown) nipple discharge is characteristic. Fibrosis can cause skin and nipple retraction. Microscopic: Marked dilation of ducts, which are filled with eosinophilic, granular debris and numerous foam cells (macrophages). The periductal stroma shows a heavy infiltrate of lymphocytes and, characteristically, numerous plasma cells.",
    clinicalFeatures: "Typically occurs in multiparous women in their 40s and 50s. Presents as a palpable periareolar mass, nipple retraction, and/or a thick, sticky nipple discharge. Pain may be present. It is not associated with smoking.",
    diagnosis: "Clinical presentation can mimic carcinoma due to the mass and nipple retraction, so imaging (mammogram, ultrasound) is required. Biopsy is often necessary for definitive diagnosis and to exclude malignancy. The key histologic feature is dilated ducts with a prominent plasma cell infiltrate.",
    treatment: "If symptomatic, treatment is surgical excision of the affected duct.",
    management: "Reassurance and symptomatic care. No specific management is needed if asymptomatic and cancer has been ruled out.",
    prognosis: "Excellent. It is a benign inflammatory condition.",
    notes: "Mammary duct ectasia is a benign condition of older women characterized by dilated ducts, a thick nipple discharge, and a prominent plasma cell infiltrate on histology.",
    filters: {
      etiology: ["Duct Dilation", "Involution"],
      clinical: ["Thick Nipple Discharge", "Periareolar Mass", "Nipple Retraction"],
      diagnosis: ["Biopsy", "Plasma Cell Infiltrate"],
      treatment: ["Surgical Excision"]
    }
  },
  {
    id: "Gyn37",
    name: "Fat Necrosis (Breast)",
    etiology: ["Trauma", "Surgery", "Radiation"],
    pathogenesis: "Necrosis of breast adipose tissue, most commonly initiated by trauma (accidental or surgical). The disruption of fat cells releases lipids into the interstitial space, triggering a localized, brisk inflammatory and histiocytic reaction. This is followed by a reparative process involving fibrosis and calcification.",
    morphology: "Gross: Early lesions are hemorrhagic and contain liquefied fat. Later, they become firm, gray-white, nodular masses with chalky-white foci of calcification. Fibrosis can cause scarring and skin retraction. Microscopic: Early lesions show necrotic fat cells with a neutrophilic infiltrate. This is replaced by lipid-laden macrophages (lipophages), lymphocytes, and giant cells. Later stages show fibrosis, hemosiderin deposition, and dystrophic calcification.",
    clinicalFeatures: "Presents as a painless, palpable, firm mass. Skin retraction or dimpling may be present. The patient may or may not recall a specific traumatic event. It is important because it can clinically and radiologically mimic breast cancer.",
    diagnosis: "Mammography often shows a spiculated mass or suspicious microcalcifications (dystrophic calcifications), making it indistinguishable from carcinoma. Ultrasound may show an irregular mass or cystic changes. Biopsy is almost always required to rule out malignancy.",
    treatment: "No treatment is necessary as it is a benign, self-limited process. Excisional biopsy is often performed for diagnosis.",
    management: "Reassurance after a definitive benign diagnosis is made.",
    prognosis: "Excellent. It has no malignant potential.",
    notes: "Fat necrosis is a benign inflammatory process often secondary to trauma that can produce a mass and calcifications, closely mimicking breast cancer on physical exam and mammogram.",
    filters: {
      etiology: ["Trauma", "Surgery"],
      clinical: ["Painless Breast Mass", "Skin Retraction"],
      diagnosis: ["Mammogram Calcifications", "History of Trauma", "Biopsy"],
      treatment: ["No Treatment Required", "Excisional Biopsy"]
    }
  },
  {
    id: "Gyn38",
    name: "Fibrocystic Changes",
    etiology: ["Hormonal Fluctuation"],
    pathogenesis: "A group of non-proliferative breast changes that occur in response to the cyclical hormonal fluctuations of the menstrual cycle, particularly estrogen dominance over progesterone. It involves the development of cysts (from dilation of lobules), fibrosis (from cyst rupture and inflammation), and adenosis (increase in the number of acini per lobule).",
    morphology: "Gross: Cysts are common, often with a blue-dome appearance, filled with serous fluid. The breast tissue is dense and fibrotic. Microscopic: Characterized by a triad of findings: 1) Cyst formation, often with apocrine metaplasia (lining cells become large with abundant eosinophilic cytoplasm); 2) Stromal fibrosis; 3) Adenosis.",
    clinicalFeatures: "Extremely common, especially in women aged 20-50. Presents as bilateral, multifocal breast lumpiness and tenderness, particularly in the upper outer quadrants. Symptoms often worsen during the premenstrual phase of the cycle.",
    diagnosis: "Diagnosis is often clinical. Ultrasound is useful to confirm simple cysts. A palpable mass that persists may require biopsy to rule out carcinoma.",
    treatment: "Symptomatic management. Reducing caffeine intake and wearing a supportive bra may help. For severe cyclical pain, oral contraceptives or other hormonal modulators can be considered.",
    management: "Reassurance that this is a benign condition and does not, by itself, increase the risk of breast cancer.",
    prognosis: "Excellent. It is a benign condition.",
    notes: "Fibrocystic change is a benign, hormone-mediated condition characterized by cysts, fibrosis, and adenosis, and does not increase cancer risk.",
    filters: {
      etiology: ["Hormonal Cycle", "Estrogen Dominance"],
      clinical: ["Cyclical Breast Pain", "Lumpy Breasts", "Bilateral"],
      diagnosis: ["Clinical Exam", "Ultrasound"],
      treatment: ["Symptomatic Relief", "Reassurance"]
    }
  },
  {
    id: "Gyn39",
    name: "Sclerosing Adenosis",
    etiology: ["Proliferative Breast Disease"],
    pathogenesis: "A proliferative lesion characterized by an increased number of acini (adenosis) that are compressed and distorted by dense stromal fibrosis (sclerosis). It is a component of proliferative fibrocystic change. The proliferation involves both the epithelial and myoepithelial components of the lobule.",
    morphology: "Gross: Can form a firm, rubbery, palpable mass. Microscopic: Shows a swirling pattern of compressed and distorted glands within a fibrotic stroma. A key feature for distinguishing it from invasive carcinoma is the preservation of the two-cell layer (luminal epithelial cells and outer myoepithelial cells), which can be highlighted with immunohistochemical stains (e.g., p63, smooth muscle actin). Calcifications are common.",
    clinicalFeatures: "May present as a palpable mass or be detected as a suspicious density or microcalcifications on a mammogram. It can mimic invasive carcinoma both clinically and radiologically.",
    diagnosis: "Mammogram may show a spiculated mass or calcifications. Biopsy is required for diagnosis. Immunohistochemistry to confirm the presence of a myoepithelial layer is crucial to differentiate it from invasive carcinoma.",
    treatment: "No treatment is required after a definitive diagnosis is made by biopsy.",
    management: "Reassurance. It is considered a benign lesion.",
    prognosis: "Benign. It is associated with a slight (1.5 to 2 times) increase in the subsequent risk of developing breast cancer.",
    notes: "Sclerosing adenosis is a benign proliferative lesion that mimics invasive carcinoma radiologically and histologically, but is distinguished by the preservation of the myoepithelial cell layer.",
    filters: {
      etiology: ["Proliferation", "Fibrosis"],
      clinical: ["Palpable Mass", "Mammographic Calcifications"],
      diagnosis: ["Biopsy", "Preserved Myoepithelial Layer", "IHC Stains"],
      treatment: ["Reassurance after Biopsy"]
    }
  },
  {
    id: "Gyn40",
    name: "Intraductal Papilloma",
    etiology: ["Proliferative Breast Disease"],
    pathogenesis: "A benign, papillary tumor that grows within a dilated breast duct. It consists of multiple branching fibrovascular cores lined by both epithelial and myoepithelial cells. Most are solitary and located in a large subareolar duct.",
    morphology: "Gross: A small, delicate, branching growth within a dilated duct. Microscopic: A central fibrovascular core lined by two cell layers: an inner luminal epithelial layer and an outer myoepithelial layer. The presence of the myoepithelial layer is the key feature distinguishing it from papillary carcinoma.",
    clinicalFeatures: "The most common cause of spontaneous, unilateral, bloody or serosanguineous nipple discharge. It is typically too small to be palpated.",
    diagnosis: "Mammogram or ultrasound may show a dilated duct or a small intraductal mass. Ductography can help localize the lesion. Biopsy is necessary to confirm the diagnosis and, most importantly, to rule out papillary carcinoma.",
    treatment: "Surgical excision of the involved duct is the standard treatment to resolve the discharge and provide a definitive histologic diagnosis.",
    management: "Excision is both diagnostic and therapeutic.",
    prognosis: "Benign. Solitary papillomas do not significantly increase breast cancer risk. However, multiple papillomas, which occur in smaller ducts, are associated with a slightly increased risk.",
    notes: "A solitary intraductal papilloma is the most common cause of bloody nipple discharge and is distinguished from papillary carcinoma by the presence of a myoepithelial cell layer.",
    filters: {
      etiology: ["Ductal Proliferation"],
      clinical: ["Bloody Nipple Discharge", "Serous Nipple Discharge"],
      diagnosis: ["Ductography", "Biopsy", "Myoepithelial Layer"],
      treatment: ["Duct Excision"]
    }
  }, 
  
  {
    id: "Gyn41",
    name: "Atypical Ductal Hyperplasia (ADH)",
    etiology: ["Clonal Proliferation", "Genetic Mutations"],
    pathogenesis: "A clonal proliferation of epithelial cells within breast ducts that has some, but not all, of the histologic features required for a diagnosis of low-grade ductal carcinoma in situ (DCIS). It is considered a precursor lesion to DCIS and invasive carcinoma. It shares molecular alterations with low-grade DCIS, such as loss of heterozygosity at 16q and 17p.",
    morphology: "Microscopic: Characterized by a monomorphic population of evenly spaced, round cells that partially fill a duct. The architecture can show cribriform patterns (cookie-cutter like spaces) or solid growth, but the lesion is defined by being limited in extent (less than 2 mm or only partially involving two duct spaces). It lacks the full extent and complexity of low-grade DCIS.",
    clinicalFeatures: "ADH is not palpable and has no clinical signs. It is an incidental microscopic finding in a breast biopsy performed for other reasons, such as calcifications on a mammogram.",
    diagnosis: "Diagnosis is made by core needle biopsy or excisional biopsy. The key is distinguishing it from both usual ductal hyperplasia (which is polyclonal and has irregular, slit-like spaces) and DCIS (which is more extensive).",
    treatment: "Because a core needle biopsy showing ADH is associated with an 'upgrade' to DCIS or invasive cancer in a significant percentage of cases (10-30%) upon surgical excision, the standard recommendation is a surgical excisional biopsy of the area.",
    management: "After excision confirms only ADH, management involves risk reduction strategies. This includes increased surveillance (e.g., annual mammograms, clinical exams) and consideration of chemoprevention with agents like Tamoxifen or Raloxifene.",
    prognosis: "ADH is a marker of increased risk. A woman with ADH has a 4 to 5 times increased relative risk of developing invasive breast cancer in either breast over her lifetime.",
    notes: "ADH is a high-risk lesion and a direct precursor to low-grade DCIS, conferring a 4-5x increased risk for breast cancer. Diagnosis on core biopsy warrants surgical excision.",
    filters: {
      etiology: ["Clonal Proliferation", "Precursor Lesion"],
      clinical: ["Asymptomatic", "Incidental Finding"],
      diagnosis: ["Biopsy", "Limited Extent", "Cribriform Pattern"],
      treatment: ["Surgical Excision", "Chemoprevention", "Surveillance"]
    }
  },
  {
    id: "Gyn42",
    name: "Atypical Lobular Hyperplasia (ALH)",
    etiology: ["Clonal Proliferation", "CDH1 Inactivation"],
    pathogenesis: "A clonal proliferation of small, discohesive cells within the acini of a breast lobule. It is part of the spectrum of lobular neoplasia and is characterized by the loss of E-cadherin (CDH1) expression, which is a cell adhesion protein. This loss leads to the characteristic discohesive growth pattern. It is considered a precursor to lobular carcinoma.",
    morphology: "Microscopic: The acini of a lobule are partially filled and distended by a uniform population of small, round cells with scant cytoplasm and round nuclei. The cells are discohesive. ALH is diagnosed when the acini are less than 50% filled and distended by this cell population. If more than 50% of the acini are filled, it is classified as Lobular Carcinoma in Situ (LCIS).",
    clinicalFeatures: "Like ADH, ALH is an incidental microscopic finding and does not produce a palpable mass or specific mammographic changes, though it may be found in a biopsy of nearby calcifications.",
    diagnosis: "Diagnosis is made by biopsy. The key features are the monomorphic, discohesive cells partially filling lobular units. A negative E-cadherin stain confirms the lobular nature of the lesion.",
    treatment: "Historically, excisional biopsy was recommended. However, management is evolving, and for pure ALH found on core biopsy, observation with risk-reduction strategies is increasingly considered acceptable.",
    management: "Management focuses on risk reduction, including enhanced surveillance and consideration of chemoprevention (e.g., Tamoxifen), as it confers a similar risk level to ADH.",
    prognosis: "ALH is a marker of increased risk, conferring a 4 to 5 times increased relative risk of developing invasive cancer in either breast.",
    notes: "ALH is a high-risk lesion characterized by a loss of E-cadherin and is a non-obligate precursor to invasive cancer, conferring a 4-5x increased risk.",
    filters: {
      etiology: ["Lobular Neoplasia", "E-cadherin Loss", "CDH1"],
      clinical: ["Incidental Finding", "Asymptomatic"],
      diagnosis: ["Biopsy", "Discohesive Cells", "Negative E-cadherin"],
      treatment: ["Surveillance", "Chemoprevention"]
    }
  },
  {
    id: "Gyn43",
    name: "Lobular Carcinoma in situ (LCIS)",
    etiology: ["Clonal Proliferation", "CDH1 Inactivation"],
    pathogenesis: "LCIS is a clonal proliferation of discohesive cells within breast lobules, identical to the cells in ALH but more extensive. It is also characterized by the loss of the cell adhesion protein E-cadherin (due to CDH1 gene mutation/inactivation). It is considered both a risk factor and a non-obligate precursor for invasive carcinoma, particularly invasive lobular carcinoma.",
    morphology: "Microscopic: The acini of the breast lobules are completely filled and distended by a uniform population of small, discohesive, monomorphic cells. There is no invasion of the basement membrane. A negative E-cadherin stain is a hallmark diagnostic feature.",
    clinicalFeatures: "LCIS is almost always an incidental finding on a biopsy done for another reason. It does not form a mass or cause mammographic calcifications. It is often multifocal and bilateral.",
    diagnosis: "Diagnosis is made by biopsy. The distinction from ALH is quantitative: in LCIS, the lobular units are filled and expanded by the neoplastic cells.",
    treatment: "Management is controversial and evolving. Options range from active surveillance to excisional biopsy (to rule out co-existing invasive cancer) to, rarely, bilateral prophylactic mastectomy for very high-risk patients (e.g., strong family history).",
    management: "Risk-reduction strategies are key. This includes annual mammography, consideration of breast MRI, and chemoprevention with Tamoxifen or an aromatase inhibitor.",
    prognosis: "LCIS significantly increases the risk of subsequent breast cancer (relative risk of 8 to 10 times). The subsequent cancer can be ductal or lobular and can occur in either breast.",
    notes: "LCIS is a high-risk lesion and a precursor to invasive cancer, characterized by E-cadherin loss and conferring an 8-10x increased risk of cancer in either breast.",
    filters: {
      etiology: ["E-cadherin Loss", "CDH1", "Lobular Neoplasia"],
      clinical: ["Incidental Finding", "Multifocal", "Bilateral"],
      diagnosis: ["Biopsy", "Distended Lobules", "Discohesive Cells"],
      treatment: ["Surveillance", "Chemoprevention", "Excision"]
    }
  },
  {
    id: "Gyn44",
    name: "Ductal Carcinoma in situ (DCIS)",
    etiology: ["Clonal Proliferation", "Precursor to Invasive Cancer"],
    pathogenesis: "A malignant clonal proliferation of epithelial cells confined to the breast ducts and lobules, without invasion of the basement membrane. DCIS is a direct precursor to invasive ductal carcinoma. It is heterogeneous and is graded (low, intermediate, high) based on nuclear features and the presence of necrosis.",
    morphology: "Microscopic: DCIS has several architectural patterns, including comedo (high-grade DCIS with central necrosis and calcification), cribriform (cookie-cutter spaces), solid, papillary, and micropapillary. The neoplastic cells are contained within the duct by the basement membrane and surrounding myoepithelial cells.",
    clinicalFeatures: "Most cases of DCIS are detected by mammography as suspicious microcalcifications (especially the comedo type). It does not typically form a palpable mass.",
    diagnosis: "Diagnosis is made by biopsy of suspicious mammographic findings. Grading (low vs. high) is critical as high-grade DCIS is more likely to recur and progress to invasive cancer.",
    treatment: "Treatment is aimed at preventing progression to invasive cancer. The standard is breast-conserving surgery (lumpectomy) to achieve negative margins, followed by radiation therapy to reduce the risk of local recurrence. Mastectomy is an option for extensive or multifocal DCIS. Adjuvant endocrine therapy (e.g., Tamoxifen) is often recommended for ER-positive DCIS.",
    management: "Post-treatment surveillance with annual mammography.",
    prognosis: "Excellent. With treatment, the vast majority of women with DCIS will not develop invasive cancer. The primary risk is local recurrence, which can be in situ or invasive.",
    notes: "DCIS is a non-invasive breast cancer confined to the ducts. The comedo subtype is high-grade and characterized by central necrosis and calcification on mammogram.",
    filters: {
      etiology: ["Precursor Lesion", "Clonal Proliferation"],
      clinical: ["Mammographic Calcifications", "Asymptomatic"],
      diagnosis: ["Biopsy", "Comedo Necrosis", "Cribriform Pattern"],
      treatment: ["Lumpectomy", "Radiation", "Endocrine Therapy"]
    }
  },
  {
    id: "Gyn45",
    name: "Paget Disease of the Nipple",
    etiology: ["Underlying DCIS"],
    pathogenesis: "A rare manifestation of breast cancer where malignant ductal cells (Paget cells) from an underlying DCIS or invasive carcinoma spread up the lactiferous ducts and infiltrate the epidermis of the nipple and areola. It is not a primary skin cancer.",
    morphology: "Gross: Presents as a unilateral, erythematous, crusted, or scaly lesion of the nipple and areola, often mistaken for eczema. Microscopic: Large, pale-staining malignant cells (Paget cells) with abundant cytoplasm and atypical nuclei are seen scattered within the epidermis. These cells are positive for HER2 and cytokeratin 7 (CK7).",
    clinicalFeatures: "Presents with nipple itching, burning, redness, scaling, or ulceration that does not respond to topical steroids. A palpable breast mass is present in about 50-60% of cases, which usually indicates an underlying invasive carcinoma.",
    diagnosis: "A full-thickness punch or wedge biopsy of the nipple is required for diagnosis. Imaging (mammogram, ultrasound, MRI) is mandatory to evaluate for the underlying breast cancer.",
    treatment: "Treatment is directed at the underlying carcinoma. If only DCIS is present, breast-conserving surgery (central lumpectomy including the nipple-areolar complex) followed by radiation is an option. If an invasive cancer is present or if the disease is extensive, mastectomy is often required.",
    management: "The management and prognosis are determined entirely by the stage and characteristics of the underlying breast cancer, not by the nipple changes themselves.",
    prognosis: "Prognosis depends on the underlying cancer. If no palpable mass is present (usually DCIS only), the prognosis is excellent. If a mass is present (usually invasive cancer), the prognosis depends on the stage of that cancer.",
    notes: "Paget disease of the nipple is an eczematous nipple lesion that signifies an underlying DCIS or invasive breast cancer.",
    filters: {
      etiology: ["Ductal Carcinoma In Situ", "Epidermal Spread"],
      clinical: ["Eczematous Nipple", "Nipple Itching", "Crusting"],
      diagnosis: ["Nipple Biopsy", "Paget Cells", "Underlying Cancer"],
      treatment: ["Mastectomy", "Lumpectomy", "Radiation"]
    }
  },

  {
    id: "Gyn46",
    name: "Invasive Ductal Carcinoma (NOS)",
    etiology: ["Progression from DCIS", "Genetic/Hormonal Factors"],
    pathogenesis: "The most common type of invasive breast cancer (~80%). It arises from the malignant epithelial cells of DCIS that have breached the basement membrane and invaded the surrounding stroma. The term 'Not Otherwise Specified' (NOS) or 'No Special Type' (NST) is used because it lacks the differentiating features of the special histologic types (e.g., tubular, lobular, mucinous).",
    morphology: "Gross: A hard, irregular, gritty-feeling mass with spiculated borders that infiltrates the surrounding fat. On cut section, it is gray-white and firm. Microscopic: Shows cords, nests, and sheets of malignant ductal cells infiltrating a dense, fibrotic (desmoplastic) stroma. Glandular or duct-like formation is variable. It is graded from 1 to 3 (well, moderately, and poorly differentiated) based on tubule formation, nuclear pleomorphism, and mitotic rate.",
    clinicalFeatures: "Presents as a hard, fixed, palpable breast mass. Mammography typically shows a spiculated, irregular density, often with associated microcalcifications.",
    diagnosis: "Diagnosis is made by core needle biopsy of a palpable mass or suspicious imaging finding.",
    treatment: "Treatment is multimodal and depends on stage and biomarker status (ER, PR, HER2). It typically involves surgery (lumpectomy or mastectomy), sentinel lymph node biopsy or axillary dissection, followed by adjuvant radiation, chemotherapy, endocrine therapy (for ER/PR+), and/or HER2-targeted therapy (for HER2+).",
    management: "A multidisciplinary team approach is essential. Management is guided by tumor stage, grade, and molecular subtype.",
    prognosis: "Prognosis is highly dependent on the tumor's grade, stage (size and nodal status), and molecular subtype.",
    notes: "Also called Invasive Carcinoma of No Special Type (NST), this is the most common type of breast cancer, characterized by a hard, gritty mass with a desmoplastic stromal response.",
    filters: {
      etiology: ["DCIS Progression", "Sporadic Mutation"],
      clinical: ["Hard Palpable Mass", "Spiculated Mass on Mammogram"],
      diagnosis: ["Core Needle Biopsy", "Desmoplastic Stroma"],
      treatment: ["Surgery", "Radiation", "Chemotherapy", "Endocrine Therapy"]
    }
  },
  {
    id: "Gyn47",
    name: "Invasive Lobular Carcinoma",
    etiology: ["Progression from LCIS/ALH", "CDH1 Inactivation"],
    pathogenesis: "The second most common type of invasive breast cancer (~10-15%). It is defined by the loss of the cell adhesion protein E-cadherin, leading to discohesive tumor cells that infiltrate the stroma individually rather than forming glands. It arises from the cells of lobular neoplasia (ALH/LCIS).",
    morphology: "Gross: Often subtle and ill-defined, with a rubbery or firm texture. It may not form a discrete, hard mass like ductal carcinoma. Microscopic: The hallmark is the presence of discohesive, single-file strands of tumor cells ('Indian files') infiltrating the stroma. The cells are often small and uniform with scant cytoplasm. They may encircle normal ducts and lobules in a 'targetoid' pattern. E-cadherin immunohistochemical stain is negative.",
    clinicalFeatures: "Presents as a vague, ill-defined area of thickening or fullness rather than a distinct lump. It is notoriously difficult to detect on mammography because it does not typically form a dense mass or calcify. It is more often multifocal and bilateral than ductal carcinoma.",
    diagnosis: "Diagnosis is made by biopsy. Breast MRI is often more sensitive than mammography for detecting the full extent of the disease. A negative E-cadherin stain confirms the diagnosis.",
    treatment: "Treatment principles are similar to invasive ductal carcinoma, involving surgery and adjuvant therapies. However, due to its diffuse nature, achieving negative surgical margins can be more challenging, and mastectomy rates are higher. The vast majority are ER-positive and treated with endocrine therapy.",
    management: "Preoperative MRI is often used for surgical planning. Close attention to surgical margins is critical.",
    prognosis: "Prognosis is generally similar to invasive ductal carcinoma of the same stage, although some studies suggest a slightly worse outcome in the long term.",
    notes: "Invasive lobular carcinoma is defined by the loss of E-cadherin, leading to the classic 'Indian file' single-cell infiltration pattern.",
    filters: {
      etiology: ["LCIS Progression", "E-cadherin Loss", "CDH1"],
      clinical: ["Vague Thickening", "Poorly Defined Mass"],
      diagnosis: ["Indian File Pattern", "Negative E-cadherin", "Biopsy"],
      treatment: ["Surgery", "Endocrine Therapy"]
    }
  },
  {
    id: "Gyn48",
    name: "Tubular Carcinoma",
    etiology: ["Well-Differentiated Ductal Origin"],
    pathogenesis: "A special, well-differentiated subtype of invasive ductal carcinoma. It is composed of well-formed tubules that closely resemble normal breast ducts. It is associated with a favorable prognosis.",
    morphology: "Gross: A small (<1 cm), firm, spiculated mass. Microscopic: Characterized by well-formed, open, angulated tubules haphazardly infiltrating a desmoplastic stroma. A key diagnostic feature is that the tubules are lined by a single layer of epithelial cells and lack an outer myoepithelial layer (which distinguishes them from benign sclerosing lesions).",
    clinicalFeatures: "Presents as a small, spiculated mass on mammography. It is rarely palpable.",
    diagnosis: "Diagnosis is made by biopsy. Immunohistochemistry to confirm the absence of a myoepithelial layer (e.g., negative p63 stain) is essential.",
    treatment: "Treated with surgery (lumpectomy) and sentinel node biopsy. Adjuvant radiation is often given. Because these tumors are almost universally ER-positive and HER2-negative, endocrine therapy is standard. Chemotherapy is rarely needed.",
    management: "Standard breast cancer follow-up.",
    prognosis: "Excellent. Lymph node metastases are rare, and the long-term survival rate is very high.",
    notes: "Tubular carcinoma is a well-differentiated cancer with an excellent prognosis, characterized by well-formed tubules lacking a myoepithelial layer.",
    filters: {
      etiology: ["Well-Differentiated"],
      clinical: ["Small Spiculated Mass"],
      diagnosis: ["Well-formed Tubules", "No Myoepithelial Layer", "Biopsy"],
      treatment: ["Lumpectomy", "Endocrine Therapy"]
    }
  },
  {
    id: "Gyn49",
    name: "Mucinous (Colloid) Carcinoma",
    etiology: ["Well-Differentiated Ductal Origin"],
    pathogenesis: "A special subtype of invasive ductal carcinoma characterized by the production of large amounts of extracellular mucin. It typically occurs in older women and has a favorable prognosis.",
    morphology: "Gross: A soft, gelatinous, pale gray-blue mass with well-circumscribed borders. Microscopic: Composed of small clusters of bland-looking tumor cells floating in large pools of extracellular mucin. For a 'pure' mucinous carcinoma diagnosis, this pattern should comprise >90% of the tumor.",
    clinicalFeatures: "Presents as a palpable, soft, or rubbery mass, or as a well-circumscribed density on mammogram. It is more common in older women (>60 years).",
    diagnosis: "Diagnosis is made by biopsy. The gelatinous appearance on gross examination and pools of mucin on histology are characteristic.",
    treatment: "Treatment is primarily surgical. These tumors are almost always ER-positive and HER2-negative, so endocrine therapy is standard. The need for chemotherapy is rare.",
    management: "Standard breast cancer follow-up.",
    prognosis: "Excellent for pure mucinous carcinomas. The risk of lymph node metastasis is low.",
    notes: "Mucinous carcinoma is a slow-growing tumor of older women with an excellent prognosis, characterized by tumor cells floating in pools of extracellular mucin.",
    filters: {
      etiology: ["Extracellular Mucin"],
      clinical: ["Soft Mass", "Gelatinous Texture", "Older Women"],
      diagnosis: ["Pools of Mucin", "Biopsy"],
      treatment: ["Surgery", "Endocrine Therapy"]
    }
  },
  {
    id: "Gyn50",
    name: "Medullary Carcinoma",
    etiology: ["BRCA1 Association"],
    pathogenesis: "A rare, special subtype of breast cancer historically defined by a distinct histologic appearance. It is often associated with BRCA1 mutations. The term is now used less frequently, with many such tumors now classified as high-grade triple-negative breast cancers with 'medullary features'.",
    morphology: "Gross: A well-circumscribed, soft, fleshy mass. Microscopic: The classic triad is 1) Solid, syncytial sheets of large, pleomorphic tumor cells; 2) A prominent lymphoplasmacytic infiltrate surrounding and within the tumor; and 3) Pushing (non-infiltrative) borders.",
    clinicalFeatures: "Tends to occur in younger women and can grow rapidly. Despite its high-grade appearance, it has a better prognosis than typical high-grade ductal carcinomas.",
    diagnosis: "Diagnosis is made by biopsy, identifying the characteristic histologic triad.",
    treatment: "Treatment typically involves chemotherapy due to its high grade and frequent triple-negative status. Surgery and radiation are also part of the standard approach.",
    management: "Genetic testing for BRCA1 is often recommended.",
    prognosis: "Relatively favorable compared to other high-grade, triple-negative cancers, possibly due to the robust anti-tumor immune response (lymphocytic infiltrate).",
    notes: "Medullary carcinoma is a high-grade tumor with a paradoxically good prognosis, characterized by a prominent lymphocytic infiltrate and often associated with BRCA1 mutations.",
    filters: {
      etiology: ["BRCA1 Mutation", "High-Grade"],
      clinical: ["Fleshy Mass", "Younger Women"],
      diagnosis: ["Lymphocytic Infiltrate", "Syncytial Growth", "Biopsy"],
      treatment: ["Chemotherapy"]
    }
  },
  {
    id: "Gyn51",
    name: "ER/PR Positive Breast Cancer",
    etiology: ["Hormonal Stimulation"],
    pathogenesis: "This is the most common molecular subtype of breast cancer (~70%). The cancer cells have estrogen receptors (ER) and/or progesterone receptors (PR). The growth of these tumors is driven by estrogen. They are typically lower-grade, slower-growing, and arise in postmenopausal women.",
    morphology: "Histology can be variable, but many are well-differentiated ductal or lobular carcinomas. The defining feature is the positive immunohistochemical staining for ER and/or PR in the tumor cell nuclei.",
    clinicalFeatures: "Presentation is typical for breast cancer (e.g., palpable mass). These tumors are the target of screening mammography and are often found at an early stage.",
    diagnosis: "Diagnosis is made by biopsy, with mandatory immunohistochemical testing for ER and PR status. A result of >1% positive staining cells is considered positive.",
    treatment: "The cornerstone of treatment is endocrine (hormone) therapy, which blocks the effects of estrogen. Options include Tamoxifen (a selective estrogen receptor modulator) for pre- and postmenopausal women, and Aromatase Inhibitors (which block estrogen production) for postmenopausal women. Chemotherapy may also be used for higher-risk tumors (e.g., large size, node-positive).",
    management: "Endocrine therapy is typically given for 5-10 years. Adherence is critical.",
    prognosis: "Generally has a good prognosis, especially with endocrine therapy. However, there is a persistent risk of late recurrence (after 5 years).",
    notes: "ER/PR positive cancers are hormone-driven tumors whose growth can be blocked by endocrine therapies like Tamoxifen and Aromatase Inhibitors.",
    filters: {
      etiology: ["Hormone Receptor Positive"],
      clinical: ["Postmenopausal", "Palpable Mass"],
      diagnosis: ["IHC for ER/PR"],
      treatment: ["Endocrine Therapy", "Tamoxifen", "Aromatase Inhibitors"]
    }
  },
  {
    id: "Gyn52",
    name: "HER2/neu Positive Breast Cancer",
    etiology: ["HER2 Gene Amplification"],
    pathogenesis: "This subtype (~15-20% of breast cancers) is characterized by the amplification of the HER2 (Human Epidermal Growth Factor Receptor 2) gene, leading to overexpression of the HER2 protein on the cell surface. This results in uncontrolled cell proliferation and aggressive tumor behavior.",
    morphology: "These tumors are often high-grade ductal carcinomas and may be associated with extensive DCIS. The defining feature is overexpression of HER2, detected by immunohistochemistry (IHC) or fluorescence in situ hybridization (FISH).",
    clinicalFeatures: "Historically associated with more aggressive disease, higher recurrence rates, and increased mortality before the advent of targeted therapies.",
    diagnosis: "Diagnosis is made by biopsy with mandatory HER2 testing. IHC is used for screening (scored 0 to 3+). A score of 3+ is positive. A score of 2+ (equivocal) requires confirmation with FISH, which directly counts the number of HER2 gene copies.",
    treatment: "The cornerstone of treatment is HER2-targeted therapy. Trastuzumab (Herceptin) is a monoclonal antibody that blocks the HER2 receptor. It is given in combination with chemotherapy and has dramatically improved outcomes. Other HER2-targeted agents include Pertuzumab and antibody-drug conjugates like T-DM1.",
    management: "Cardiac function must be monitored during treatment with Trastuzumab, as it can cause cardiotoxicity.",
    prognosis: "Prognosis was once poor, but with the addition of HER2-targeted therapies, it has improved significantly and is now comparable to or better than that of some hormone-receptor-positive cancers.",
    notes: "HER2-positive breast cancer is an aggressive subtype caused by HER2 gene amplification that is effectively treated with targeted therapies like Trastuzumab.",
    filters: {
      etiology: ["HER2 Gene Amplification"],
      clinical: ["Aggressive Tumor"],
      diagnosis: ["IHC 3+", "FISH Amplification"],
      treatment: ["Trastuzumab", "Pertuzumab", "Targeted Therapy"]
    }
  },
  {
    id: "Gyn53",
    name: "Triple-Negative Breast Carcinoma (TNBC)",
    etiology: ["BRCA1 Association", "Basal-like Origin"],
    pathogenesis: "Defined by what it lacks: it is negative for estrogen receptors (ER), progesterone receptors (PR), and HER2 (~15% of breast cancers). It is a heterogeneous group, but most have a 'basal-like' molecular profile. A significant proportion of TNBCs are associated with germline BRCA1 mutations. They are aggressive, high-grade tumors.",
    morphology: "Typically high-grade invasive ductal carcinomas with a high mitotic rate, pleomorphic nuclei, and geographic necrosis. A prominent lymphocytic infiltrate can be seen.",
    clinicalFeatures: "Tends to affect younger women, African American women, and women with BRCA1 mutations. They often present as rapidly growing palpable masses and have a higher risk of early recurrence and metastasis to visceral organs like the brain and lungs.",
    diagnosis: "Diagnosis is made by biopsy, with IHC confirming the negative status for ER, PR, and HER2.",
    treatment: "The only systemic treatment option has historically been chemotherapy, as these tumors lack targets for endocrine or HER2 therapy. More recently, for tumors that express PD-L1, immunotherapy (immune checkpoint inhibitors like Pembrolizumab) in combination with chemotherapy has become a standard of care. PARP inhibitors are effective for TNBCs with BRCA mutations.",
    management: "Genetic testing for BRCA mutations is strongly recommended for all patients with TNBC.",
    prognosis: "Has the worst prognosis of the major breast cancer subtypes due to its aggressive nature and limited targeted treatment options. Recurrence tends to happen early (within the first 5 years).",
    notes: "TNBC is an aggressive cancer defined by the lack of ER, PR, and HER2 receptors, often affecting younger women and BRCA1 carriers, and primarily treated with chemotherapy.",
    filters: {
      etiology: ["ER Negative", "PR Negative", "HER2 Negative", "BRCA1"],
      clinical: ["Aggressive", "Younger Women", "Rapid Growth"],
      diagnosis: ["Negative IHC", "Biopsy"],
      treatment: ["Chemotherapy", "Immunotherapy", "PARP Inhibitors"]
    }
  },
  {
    id: "Gyn54",
    name: "BRCA1 and BRCA2 Mutations",
    etiology: ["Germline Genetic Mutation"],
    pathogenesis: "BRCA1 and BRCA2 are tumor suppressor genes involved in DNA repair, specifically homologous recombination. An inherited germline mutation in one of these genes significantly impairs a cell's ability to repair DNA damage, leading to genomic instability and a markedly increased lifetime risk of developing certain cancers, most notably breast and ovarian cancer.",
    morphology: "BRCA1-associated breast cancers are typically high-grade, triple-negative (ER-, PR-, HER2-) invasive ductal carcinomas with 'medullary features'. BRCA2-associated breast cancers are more heterogeneous but are more likely to be ER-positive than BRCA1 cancers.",
    clinicalFeatures: "Associated with hereditary breast and ovarian cancer (HBOC) syndrome. Key features include cancer at a young age (<50), triple-negative breast cancer, male breast cancer (especially BRCA2), ovarian cancer (especially BRCA1), pancreatic cancer (BRCA2), and prostate cancer (BRCA2). Multiple affected family members.",
    diagnosis: "Genetic testing (sequencing of the BRCA1 and BRCA2 genes) is performed on a blood or saliva sample for individuals who meet specific personal or family history criteria.",
    treatment: "For cancer treatment, PARP inhibitors (e.g., Olaparib, Talazoparib) are highly effective in BRCA-mutated cancers, as they exploit the underlying DNA repair defect (synthetic lethality). Platinum-based chemotherapy is also particularly effective.",
    management: "For unaffected carriers, management involves intensive surveillance (e.g., annual breast MRI and mammogram) and risk-reducing strategies, including chemoprevention (Tamoxifen) and risk-reducing surgery (prophylactic bilateral mastectomy and bilateral salpingo-oophorectomy).",
    prognosis: "The prognosis of a BRCA-related cancer is generally determined by its subtype and stage, but the availability of targeted PARP inhibitors has improved outcomes.",
    notes: "BRCA1/2 are DNA repair genes; germline mutations lead to a high lifetime risk of breast (often triple-negative for BRCA1) and ovarian cancer, and can be targeted with PARP inhibitors.",
    filters: {
      etiology: ["Hereditary Mutation", "DNA Repair Defect"],
      clinical: ["Young Age at Diagnosis", "Ovarian Cancer", "Male Breast Cancer"],
      diagnosis: ["Genetic Testing"],
      treatment: ["PARP Inhibitors", "Risk-Reducing Surgery", "Intensive Surveillance"]
    }
  }
];




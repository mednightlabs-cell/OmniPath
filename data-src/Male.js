const pathoData = [
  {
    id: "male1",
    name: "Balanitis and Balanoposthitis",
    etiology: ["Infection (Candida albicans, bacteria)", "Poor hygiene", "Phimosis"],
    pathogenesis: "Inflammation of the glans penis (balanitis) and overlying prepuce (posthitis), often occurring together. Caused by an overgrowth of organisms, commonly Candida albicans or anaerobic bacteria, secondary to poor local hygiene in uncircumcised males. Smegma accumulation acts as a local irritant.",
    morphology: "Gross: Redness, swelling, and sometimes purulent discharge on the glans and prepuce. Microscopic: Nonspecific inflammation with epithelial changes and a dermal infiltrate of lymphocytes and plasma cells.",
    clinicalFeatures: "Pain, tenderness, and irritation of the glans penis. Purulent discharge may be present. Can lead to scarring and phimosis if chronic.",
    diagnosis: "Primarily clinical diagnosis based on physical examination. Swabs for culture can identify the causative organism.",
    treatment: "Topical antifungal or antibiotic creams. Improved local hygiene. Circumcision may be recommended for recurrent cases or if associated with phimosis.",
    management: "Daily washing of the prepuce and glans. In diabetic patients, glycemic control is crucial.",
    prognosis: "Excellent with appropriate treatment and hygiene. Recurrence is common if underlying factors are not addressed.",
    notes: "Most cases are associated with poor hygiene in uncircumcised males and can be a sign of underlying phimosis.",
    filters: {
      etiology: ["Infection", "Poor Hygiene", "Phimosis"],
      clinical: ["Penile Pain", "Irritation", "Discharge"],
      diagnosis: ["Clinical Examination", "Microbial Culture"],
      treatment: ["Topical Antimicrobials", "Hygiene", "Circumcision"]
    }
  },
  {
    id: "male2",
    name: "Condyloma Acuminatum (HPV)",
    etiology: ["Human Papillomavirus (HPV)", "HPV types 6 and 11"],
    pathogenesis: "Benign sexually transmitted tumor caused by HPV infection, most commonly types 6 and 11. The virus infects basal epithelial cells, leading to cellular proliferation and the formation of a papillary (warty) growth.",
    morphology: "Gross: Single or multiple sessile or pedunculated, red papillary excrescences. Can range from millimeters to several centimeters. Microscopic: Papillary architecture with acanthosis, parakeratosis, and hyperkeratosis. Characteristic cellular change is koilocytosis (perinuclear cytoplasmic vacuolization and wrinkled nuclei).",
    clinicalFeatures: "Warty growths on the external genitalia or perineal areas. May be asymptomatic, pruritic, or cause bleeding.",
    diagnosis: "Clinical appearance is often sufficient. Biopsy confirms the diagnosis and shows characteristic koilocytic atypia.",
    treatment: "Modalities include cryotherapy, topical agents (podophyllin, imiquimod), laser ablation, or surgical excision. Recurrence is common.",
    management: "Patient education on safe sex practices. HPV vaccination can prevent infection.",
    prognosis: "Benign lesion with no malignant potential, but can be persistent and recurrent. HPV types 6 and 11 are low-risk for carcinoma.",
    notes: "The hallmark histologic feature is koilocytosis, which is virtually diagnostic of HPV infection.",
    filters: {
      etiology: ["HPV", "Sexual Transmission", "HPV 6 and 11"],
      clinical: ["Genital Warts", "Papillary Lesions"],
      diagnosis: ["Clinical Appearance", "Biopsy", "Koilocytosis"],
      treatment: ["Cryotherapy", "Topical Agents", "Surgical Excision"]
    }
  },
  {
    id: "male3",
    name: "Phimosis and Paraphimosis",
    etiology: ["Congenital", "Chronic inflammation", "Scarring from balanoposthitis"],
    pathogenesis: "Phimosis: The prepuce cannot be retracted easily over the glans penis, often due to a congenitally narrow orifice or scarring from chronic inflammation. Paraphimosis: A retracted prepuce develops swelling and cannot be returned to its normal position over the glans, leading to constriction, pain, and potential vascular compromise.",
    morphology: "Phimosis: Fibrous scarring of the preputial orifice. Paraphimosis: Edema and congestion of the glans and prepuce distal to the constricting ring.",
    clinicalFeatures: "Phimosis: Inability to retract the foreskin, may predispose to infection and carcinoma. Paraphimosis: Painful swelling of the glans penis, forming a constricting band. It is a urologic emergency as it can lead to urinary obstruction and ischemic necrosis of the glans.",
    diagnosis: "Clinical examination.",
    treatment: "Phimosis: May not require treatment if asymptomatic; steroid creams or circumcision if problematic. Paraphimosis: Manual reduction is attempted first. If unsuccessful, a dorsal slit incision or emergency circumcision is required.",
    management: "Proper hygiene to prevent infections. Prompt medical attention for paraphimosis.",
    prognosis: "Good with appropriate and timely intervention. Untreated paraphimosis can lead to serious complications.",
    notes: "Paraphimosis is a urologic emergency requiring immediate intervention to prevent necrosis of the glans.",
    filters: {
      etiology: ["Congenital Anomaly", "Scarring", "Inflammation"],
      clinical: ["Irretractable Foreskin", "Painful Swelling", "Constricting Band"],
      diagnosis: ["Clinical Examination"],
      treatment: ["Manual Reduction", "Circumcision", "Dorsal Slit"]
    }
  },
  {
    id: "male4",
    name: "Penile Intraepithelial Neoplasia (PeIN)",
    etiology: ["Human Papillomavirus (HPV)", "Chronic inflammation", "Lichen sclerosus"],
    pathogenesis: "A precursor lesion to invasive squamous cell carcinoma of the penis. There are two main pathways: HPV-related (undifferentiated PeIN), associated with high-risk HPV types (16, 18), and non-HPV-related (differentiated PeIN), often associated with chronic inflammatory conditions like lichen sclerosus and phimosis.",
    morphology: "Gross: May present as a white plaque (leukoplakia) or a red, velvety plaque (erythroplasia of Queyrat). Bowen disease refers to PeIN on the shaft of the penis. Microscopic: Dysplastic cells with nuclear atypia confined to the epithelium. Undifferentiated PeIN shows full-thickness atypia with hyperchromatic nuclei and numerous mitoses. Differentiated PeIN shows basal layer atypia with overlying keratinized cells.",
    clinicalFeatures: "Solitary or multiple plaques on the glans or shaft. Can be asymptomatic or cause itching and bleeding.",
    diagnosis: "Biopsy is required for diagnosis.",
    treatment: "Topical chemotherapy (5-fluorouracil), imiquimod, laser ablation, or surgical excision.",
    management: "Close follow-up is necessary due to the risk of progression to invasive carcinoma.",
    prognosis: "Good if treated, but has a significant risk of progressing to invasive squamous cell carcinoma if left untreated.",
    notes: "Bowen disease, Bowenoid papulosis, and Erythroplasia of Queyrat are all clinical variants of PeIN.",
    filters: {
      etiology: ["HPV", "Lichen Sclerosus", "Chronic Inflammation"],
      clinical: ["Penile Plaque", "Erythroplasia", "Leukoplakia"],
      diagnosis: ["Biopsy", "Epithelial Atypia"],
      treatment: ["Topical Chemotherapy", "Laser Ablation", "Surgical Excision"]
    }
  },
  {
    id: "male5",
    name: "Squamous Cell Carcinoma (in situ and invasive)",
    etiology: ["High-risk HPV (16, 18)", "Phimosis", "Poor hygiene", "Smoking", "UV radiation"],
    pathogenesis: "Malignant tumor arising from the squamous epithelium of the penis. Develops from precursor lesions (PeIN). HPV-associated tumors often arise from undifferentiated PeIN, while non-HPV tumors arise from differentiated PeIN linked to chronic inflammation. [10] Invasion through the basement membrane defines invasive carcinoma.",
    morphology: "Gross: Papillary or flat ulcerative lesion, most commonly on the glans or inner surface of the prepuce. [36] Microscopic: Invasive nests and islands of malignant squamous cells with varying degrees of keratinization and atypia. [21, 29]",
    clinicalFeatures: "A non-healing ulcer or a fungating mass on the penis. [36] May be painless initially. Inguinal lymph node enlargement can be due to metastasis or inflammation. [36]",
    diagnosis: "Biopsy is mandatory for diagnosis. Staging involves assessing the depth of invasion and nodal status.",
    treatment: "Depends on stage. Local excision, partial or total penectomy. Lymph node dissection for nodal metastasis. Radiation and chemotherapy for advanced disease. [21]",
    management: "Prevention includes HPV vaccination and good hygiene. Circumcision reduces risk.",
    prognosis: "Prognosis is highly dependent on the stage at diagnosis, particularly the presence or absence of lymph node metastasis. [36]",
    notes: "Circumcision performed in infancy confers protection against penile cancer.",
    filters: {
      etiology: ["HPV", "Phimosis", "Smoking"],
      clinical: ["Penile Ulcer", "Fungating Mass", "Inguinal Lymphadenopathy"],
      diagnosis: ["Biopsy", "Histopathology"],
      treatment: ["Penectomy", "Lymph Node Dissection", "Chemotherapy"]
    }
  },
  {
    id: "male6",
    name: "Verrucous Carcinoma",
    etiology: ["Unknown", "Not associated with HPV", "Chronic inflammation"],
    pathogenesis: "A rare, well-differentiated variant of squamous cell carcinoma characterized by slow, locally destructive growth. [33] It is not associated with HPV infection. [9] It pushes into underlying tissue with a 'pushing border' rather than overtly infiltrating.",
    morphology: "Gross: Large, exophytic, cauliflower-like mass resembling a giant condyloma (Buschke-Löwenstein tumor). [9, 12] Microscopic: Exceedingly well-differentiated squamous epithelium with papillary architecture and minimal cytologic atypia. [9] Diagnosis can be difficult on superficial biopsy. [33]",
    clinicalFeatures: "Large, fungating, cauliflower-like tumor on the penis that displaces and destroys local structures by compression. [9]",
    diagnosis: "Deep and abundant biopsy is necessary to differentiate from condyloma acuminatum and typical squamous cell carcinoma. [9, 33]",
    treatment: "Wide local excision is the treatment of choice. [9] It is resistant to radiation therapy.",
    management: "Close follow-up is required due to the risk of local recurrence if excision is incomplete. [27]",
    prognosis: "Excellent prognosis with complete excision, as it rarely metastasizes. [27, 33]",
    notes: "Also known as Buschke-Löwenstein tumor, it is locally aggressive but has a very low metastatic potential. [9]",
    filters: {
      etiology: ["Chronic Inflammation", "Non-HPV"],
      clinical: ["Cauliflower-like Mass", "Locally Destructive"],
      diagnosis: ["Deep Biopsy", "Well-differentiated SCC"],
      treatment: ["Wide Local Excision"]
    }
  },
  {
    id: "male7",
    name: "Cryptorchidism (Undescended Testis)",
    etiology: ["Multifactorial", "Hormonal abnormalities", "Genetic factors", "Prematurity"],
    pathogenesis: "A condition where one or both testes fail to descend from the abdomen into the scrotum. The undescended testis shows progressive histologic changes starting around 2 years of age, including arrested germ cell development, hyalinization, and thickening of the basement membrane of the seminiferous tubules.",
    morphology: "Gross: Small, firm testis. Microscopic: Atrophy of seminiferous tubules with decreased germ cells, prominent Leydig cells, and tubular hyalinization. These changes become more pronounced with age.",
    clinicalFeatures: "Empty scrotum on one or both sides. Most undescended testes are located in the inguinal canal.",
    diagnosis: "Physical examination at birth and during infancy. Ultrasound may help locate a non-palpable testis.",
    treatment: "Orchiopexy (surgical placement of the testis in the scrotum), typically performed between 6 and 18 months of age. This improves fertility potential and allows for easier examination for tumors.",
    management: "Long-term follow-up is needed due to increased risks of testicular cancer and infertility, even after orchiopexy.",
    prognosis: "Increased risk of testicular germ cell tumors (3 to 5 times higher) and infertility. Orchiopexy reduces but does not eliminate the cancer risk.",
    notes: "Cryptorchidism is a major risk factor for the development of testicular germ cell tumors, particularly seminoma. [17]",
    filters: {
      etiology: ["Congenital", "Hormonal", "Prematurity"],
      clinical: ["Empty Scrotum", "Inguinal Mass"],
      diagnosis: ["Physical Examination", "Ultrasound"],
      treatment: ["Orchiopexy"]
    }
  },
  {
    id: "male8",
    name: "Epididymitis and Orchitis",
    etiology: ["Bacterial infection", "Mumps virus", "Autoimmune disease"],
    pathogenesis: "Inflammation of the epididymis (epididymitis) and/or testis (orchitis). In younger, sexually active men, it's often caused by C. trachomatis and N. gonorrhoeae. In older men, urinary tract pathogens like E. coli and Pseudomonas are common. Mumps virus is a classic cause of orchitis in post-pubertal males.",
    morphology: "Gross: Swollen, congested, and tender epididymis and/or testis. Abscess formation can occur. Microscopic: Interstitial inflammation with neutrophils, lymphocytes, and plasma cells. In bacterial infections, neutrophils predominate within tubules. Mumps orchitis shows a primarily lymphocytic infiltrate.",
    clinicalFeatures: "Testicular pain and tenderness, scrotal swelling and redness. Fever and urinary symptoms may be present. Mumps orchitis typically develops about 1 week after parotitis.",
    diagnosis: "Clinical presentation, urinalysis, and urine culture. Doppler ultrasound is used to rule out testicular torsion by showing increased blood flow.",
    treatment: "Antibiotics appropriate for the likely pathogen. Supportive care includes rest, scrotal support, and analgesics.",
    management: "Treatment of sexual partners if caused by an STI. Mumps vaccination is preventative.",
    prognosis: "Generally good with prompt treatment. Complications can include abscess, testicular infarction, and impaired fertility, especially with bilateral mumps orchitis.",
    notes: "In contrast to testicular torsion which shows absent blood flow, epididymo-orchitis is characterized by increased blood flow on Doppler ultrasound.",
    filters: {
      etiology: ["Bacterial", "Viral (Mumps)", "STI"],
      clinical: ["Testicular Pain", "Scrotal Swelling", "Fever"],
      diagnosis: ["Doppler Ultrasound", "Urinalysis"],
      treatment: ["Antibiotics", "Supportive Care"]
    }
  },
  {
    id: "male9",
    name: "Seminoma",
    etiology: ["Germ cell neoplasia in situ (GCNIS)", "Cryptorchidism", "Genetic factors (isochromosome 12p)"],
    pathogenesis: "The most common type of testicular germ cell tumor, arising from germ cell neoplasia in situ (GCNIS). [7] It is composed of primitive, uniform germ cells that resemble primordial germ cells. It is the male counterpart to dysgerminoma in the ovary. [7]",
    morphology: "Gross: Well-demarcated, pale, fleshy, homogeneous, lobulated mass that bulges from the cut surface. Necrosis and hemorrhage are uncommon. [2] Microscopic: Sheets of uniform 'fried egg' cells with clear cytoplasm (due to glycogen) and a central nucleus with a prominent nucleolus. Fibrous septa with a lymphocytic infiltrate are characteristic. [2, 7]",
    clinicalFeatures: "Painless testicular mass is the most common presentation. [17] Serum hCG may be mildly elevated in a minority of cases due to syncytiotrophoblastic giant cells, but AFP is always normal. [7]",
    diagnosis: "Scrotal ultrasound followed by radical inguinal orchiectomy. Serum tumor markers (AFP, hCG, LDH) are crucial. AFP elevation rules out pure seminoma. [17]",
    treatment: "Highly sensitive to radiation and chemotherapy. Treatment depends on stage but includes orchiectomy followed by surveillance, radiation, or chemotherapy. [2]",
    management: "Excellent prognosis with cure rates exceeding 95% for early-stage disease. [2]",
    prognosis: "Excellent; extremely radiosensitive and chemosensitive tumor. [2]",
    notes: "Seminomas are characterized by uniform cells with clear cytoplasm and are AFP negative; any AFP elevation indicates a non-seminomatous component. [17]",
    filters: {
      etiology: ["GCNIS", "Cryptorchidism", "Isochromosome 12p"],
      clinical: ["Painless Testicular Mass", "Normal AFP"],
      diagnosis: ["Ultrasound", "Orchiectomy", "Tumor Markers"],
      treatment: ["Orchiectomy", "Radiotherapy", "Chemotherapy"]
    }
  },
  {
    id: "male10",
    name: "Embryonal Carcinoma",
    etiology: ["Germ cell neoplasia in situ (GCNIS)", "Isochromosome 12p"],
    pathogenesis: "An aggressive, undifferentiated malignant germ cell tumor composed of primitive epithelial cells. It is considered a more primitive tumor than seminoma and often occurs as part of a mixed germ cell tumor. [1]",
    morphology: "Gross: Poorly demarcated, variegated mass with extensive hemorrhage and necrosis. Microscopic: Highly pleomorphic cells arranged in glandular, papillary, or solid patterns. Cells have large, hyperchromatic nuclei with prominent nucleoli and indistinct cell borders. High mitotic activity and apoptosis are common.",
    clinicalFeatures: "Presents as a painful or painless testicular mass that may be rapidly enlarging. Serum hCG and/or AFP are often elevated. Metastases occur early via lymphatic and hematogenous routes.",
    diagnosis: "Orchiectomy for histologic confirmation. Serum tumor markers and imaging for staging.",
    treatment: "Radical orchiectomy followed by aggressive chemotherapy (e.g., BEP: bleomycin, etoposide, cisplatin). Retroperitoneal lymph node dissection may be required.",
    management: "Requires aggressive treatment due to its high metastatic potential.",
    prognosis: "Prognosis is worse than pure seminoma but has improved significantly with modern chemotherapy regimens.",
    notes: "Characterized by hemorrhage and necrosis on gross examination and highly pleomorphic cells microscopically.",
    filters: {
      etiology: ["GCNIS", "Isochromosome 12p"],
      clinical: ["Testicular Mass", "Elevated AFP/hCG", "Hemorrhage and Necrosis"],
      diagnosis: ["Orchiectomy", "Tumor Markers"],
      treatment: ["Chemotherapy", "Orchiectomy", "RPLND"]
    }
  },
  {
    id: "male11",
    name: "Yolk Sac Tumor",
    etiology: ["Germ cell origin", "Isochromosome 12p"],
    pathogenesis: "A germ cell tumor that differentiates towards extraembryonic yolk sac structures. It is the most common testicular tumor in infants and young children (under 3 years), where it usually occurs in pure form and has a good prognosis. [15, 5] In adults, it is typically a component of a mixed germ cell tumor. [5]",
    morphology: "Gross: Non-encapsulated, homogeneous, yellow-white, mucinous appearance. [20] Microscopic: Various patterns (reticular, microcystic, papillary). The pathognomonic feature is the Schiller-Duval body, a glomerulus-like structure with a central capillary surrounded by tumor cells. Eosinophilic hyaline globules containing AFP are also characteristic. [3, 5]",
    clinicalFeatures: "In children, it presents as a painless testicular mass. [5] In adults, it's part of a mixed tumor. Serum AFP is almost always markedly elevated. [15]",
    diagnosis: "Orchiectomy and measurement of serum AFP. The presence of Schiller-Duval bodies is diagnostic. [3]",
    treatment: "In children, orchiectomy alone is often curative for stage I disease. In adults, treatment is dictated by the other components of the mixed GCT, usually involving chemotherapy.",
    management: "Serum AFP is used for diagnosis and monitoring treatment response.",
    prognosis: "Excellent in prepubertal children. [20] In adults, the prognosis depends on the overall composition of the mixed germ cell tumor.",
    notes: "The most common testicular tumor in boys under 3, characterized by elevated AFP and Schiller-Duval bodies. [15]",
    filters: {
      etiology: ["Germ Cell", "Pediatric"],
      clinical: ["Painless Testicular Mass", "Elevated AFP"],
      diagnosis: ["Schiller-Duval Bodies", "AFP Measurement"],
      treatment: ["Orchiectomy", "Chemotherapy"]
    }
  },
  {
    id: "male12",
    name: "Choriocarcinoma",
    etiology: ["Germ cell origin", "Isochromosome 12p"],
    pathogenesis: "A highly malignant germ cell tumor composed of syncytiotrophoblasts and cytotrophoblasts, mimicking placental tissue. It is rare in its pure form and more commonly found as a component of a mixed germ cell tumor. [1, 23] It is characterized by extensive vascular invasion and early hematogenous metastasis.",
    morphology: "Gross: Small, non-palpable primary tumor with extensive hemorrhage and necrosis. Microscopic: Composed of two cell types: syncytiotrophoblasts (large, multinucleated cells with eosinophilic cytoplasm) and cytotrophoblasts (polygonal cells with clear cytoplasm and distinct borders).",
    clinicalFeatures: "Often presents with symptoms of metastatic disease (e.g., hemoptysis from lung mets, neurologic symptoms from brain mets) rather than a testicular mass. Serum hCG is always markedly elevated. Gynecomastia may be present due to high hCG levels.",
    diagnosis: "Extremely high serum hCG levels. Histologic confirmation from orchiectomy or metastatic site biopsy.",
    treatment: "Aggressive systemic chemotherapy is the mainstay of treatment due to early dissemination. The primary testicular lesion may be small and 'burned out'.",
    management: "Monitor serum hCG levels to assess treatment response.",
    prognosis: "Poor prognosis due to its aggressive nature and early hematogenous spread, particularly to the lungs and brain.",
    notes: "Characterized by widespread hematogenous metastasis, often with a small or regressed primary testicular tumor, and markedly elevated serum hCG.",
    filters: {
      etiology: ["Germ Cell", "Trophoblastic Differentiation"],
      clinical: ["Metastatic Symptoms", "Markedly Elevated hCG", "Gynecomastia"],
      diagnosis: ["High hCG", "Biopsy"],
      treatment: ["Systemic Chemotherapy"]
    }
  },
  {
    id: "male13",
    name: "Teratoma (Mature vs. Immature)",
    etiology: ["Germ cell origin", "Isochromosome 12p"],
    pathogenesis: "A germ cell tumor composed of various differentiated tissues from two or more germ cell layers (ectoderm, mesoderm, endoderm). Mature teratomas contain fully differentiated, adult-type tissues. Immature teratomas contain incompletely differentiated, fetal-type tissues. In post-pubertal males, all teratomas are considered malignant with metastatic potential.",
    morphology: "Gross: Large, heterogeneous mass with solid and cystic areas. May contain cartilage, bone, hair, or teeth. Microscopic: Mature teratoma shows a disorganized collection of adult tissues (e.g., neural tissue, cartilage, squamous epithelium, glandular structures). Immature teratoma contains primitive neuroectoderm (small, blue cells forming rosettes).",
    clinicalFeatures: "Presents as a firm, painless testicular mass. Tumor markers (AFP, hCG) may be elevated if mixed with other GCT components, but are typically normal in pure teratomas.",
    diagnosis: "Orchiectomy for diagnosis. Imaging can reveal calcifications (from bone/teeth) or cystic areas.",
    treatment: "Radical orchiectomy. Teratomas are resistant to chemotherapy and radiation. Surgical resection of metastatic disease (e.g., retroperitoneal lymph node dissection) is often necessary.",
    management: "Unlike in females, teratomas in post-pubertal males are always considered malignant.",
    prognosis: "Prognosis for pure teratoma is good if surgically removed. In mixed GCTs, the prognosis is determined by the other components.",
    notes: "In post-pubertal males, teratomas are considered malignant regardless of being mature or immature, and they are chemoresistant.",
    filters: {
      etiology: ["Germ Cell", "Multiple Germ Layers"],
      clinical: ["Testicular Mass", "Heterogeneous Appearance"],
      diagnosis: ["Orchiectomy", "Histopathology"],
      treatment: ["Orchiectomy", "Surgical Resection"]
    }
  },
  {
    id: "male14",
    name: "Mixed Germ Cell Tumor",
    etiology: ["Germ cell neoplasia in situ (GCNIS)", "Isochromosome 12p"],
    pathogenesis: "The most common type of non-seminomatous germ cell tumor (NSGCT), composed of more than one germ cell tumor component. [14, 34] The behavior and prognosis are determined by the most aggressive component present.",
    morphology: "Gross: Large, heterogeneous mass with areas of hemorrhage and necrosis, reflecting the different components. [14] Microscopic: A combination of two or more GCT types, such as embryonal carcinoma, yolk sac tumor, teratoma, and seminoma. [23]",
    clinicalFeatures: "Presents as a testicular mass. Serum tumor markers (AFP, hCG, LDH) are often elevated, and the pattern of elevation can suggest the constituent components. [28]",
    diagnosis: "Orchiectomy is required for definitive diagnosis and staging. The pathology report will specify the percentage of each component. [23]",
    treatment: "Radical orchiectomy followed by chemotherapy (e.g., BEP) and/or retroperitoneal lymph node dissection, based on the components and stage.",
    management: "Treatment is guided by the non-seminomatous elements, which are generally more aggressive than seminoma.",
    prognosis: "Variable, depending on the types and proportions of the components, as well as the stage of the disease.",
    notes: "The most frequent combination is embryonal carcinoma, teratoma, and yolk sac tumor. Treatment and prognosis are dictated by the most malignant element. [14]",
    filters: {
      etiology: ["GCNIS", "Multiple GCT types"],
      clinical: ["Testicular Mass", "Elevated Tumor Markers"],
      diagnosis: ["Orchiectomy", "Histopathology"],
      treatment: ["Orchiectomy", "Chemotherapy", "RPLND"]
    }
  },
  {
    id: "male15",
    name: "Leydig Cell Tumor",
    etiology: ["Unknown", "Sex cord-stromal origin"],
    pathogenesis: "A tumor arising from the interstitial Leydig cells of the testis. [24] These tumors are often hormonally active, producing androgens or estrogens. Most are benign, but about 10% are malignant in adults. [25, 38]",
    morphology: "Gross: Well-circumscribed, golden-brown, homogeneous nodule. [25] Microscopic: Sheets of large, polygonal cells with abundant eosinophilic, granular cytoplasm and round nuclei. Rod-shaped crystalloids of Reinke are pathognomonic but found in less than half of cases. [4, 25]",
    clinicalFeatures: "In children, presents with isosexual precocious puberty due to androgen production. [24] In adults, may present as a testicular mass, gynecomastia (due to estrogen production), or loss of libido. [24, 38]",
    diagnosis: "Clinical presentation, hormonal evaluation (testosterone, estrogen levels), and scrotal ultrasound. Tumor markers (AFP, hCG) are negative. [19]",
    treatment: "Radical orchiectomy is the standard treatment and is curative for benign tumors. Malignant tumors have a poor response to chemotherapy and radiation.",
    management: "Long-term follow-up for malignant cases to monitor for metastasis.",
    prognosis: "Excellent for benign tumors. Poor for the 10% of adult cases that are malignant and metastasize. [19]",
    notes: "Hormonally active tumor that can cause precocious puberty in boys or gynecomastia in men; look for crystalloids of Reinke on histology. [25]",
    filters: {
      etiology: ["Sex Cord-Stromal", "Leydig Cell"],
      clinical: ["Precocious Puberty", "Gynecomastia", "Testicular Mass"],
      diagnosis: ["Hormonal Assay", "Ultrasound", "Crystalloids of Reinke"],
      treatment: ["Orchiectomy"]
    }
  },
  {
    id: "male16",
    name: "Sertoli Cell Tumor",
    etiology: ["Unknown", "Sex cord-stromal origin", "Association with Peutz-Jeghers and Carney complex"],
    pathogenesis: "A rare tumor of the sex cord-stromal group arising from Sertoli cells within the seminiferous tubules. [40] Most are benign, but about 10% are malignant. [39] They are typically hormonally silent but can sometimes produce estrogen. [39, 43]",
    morphology: "Gross: Well-circumscribed, firm, lobulated, yellow-tan or white nodule. [39] Microscopic: Tumor cells are arranged in tubules, cords, or sheets, resembling immature seminiferous tubules. Cells are columnar or polygonal with pale, often vacuolated cytoplasm. [8, 39]",
    clinicalFeatures: "Usually presents as a painless testicular mass. Gynecomastia may occur in about 20% of cases due to estrogen production. [39]",
    diagnosis: "Scrotal ultrasound and orchiectomy for histologic confirmation. Tumor markers are negative. Immunohistochemistry for inhibin, SF-1, and WT1 is positive. [40, 44]",
    treatment: "Radical orchiectomy is the treatment of choice. Malignant variants are not very responsive to chemotherapy or radiation.",
    management: "Follow-up to monitor for recurrence or metastasis in malignant cases.",
    prognosis: "Good for benign tumors. Malignant tumors have a guarded prognosis.",
    notes: "A rare sex cord-stromal tumor that forms structures resembling seminiferous tubules. [39]",
    filters: {
      etiology: ["Sex Cord-Stromal", "Sertoli Cell", "Peutz-Jeghers"],
      clinical: ["Testicular Mass", "Gynecomastia"],
      diagnosis: ["Ultrasound", "Orchiectomy", "Inhibin Positive"],
      treatment: ["Orchiectomy"]
    }
  },
  {
    id: "male17",
    name: "Lymphoma",
    etiology: ["Metastatic disease", "Primary extranodal lymphoma"],
    pathogenesis: "The most common testicular neoplasm in men over 60. [48] It is usually a manifestation of disseminated non-Hodgkin lymphoma, most commonly diffuse large B-cell lymphoma (DLBCL). [18, 41] Primary testicular lymphoma is rare but aggressive. [48]",
    morphology: "Gross: Diffuse enlargement of the testis, often without a discrete mass. [11] The parenchyma is replaced by a homogeneous, gray-white infiltrate. Microscopic: Interstitial infiltrate of malignant lymphoid cells that surrounds and invades seminiferous tubules without destroying them initially.",
    clinicalFeatures: "Painless testicular enlargement. Systemic 'B' symptoms (fever, night sweats, weight loss) may be present. Bilateral involvement is common (either at presentation or later). [41]",
    diagnosis: "Orchiectomy for diagnosis. Staging workup (CT scans, bone marrow biopsy) is essential to determine the extent of disease.",
    treatment: "Systemic chemotherapy (e.g., R-CHOP) is the primary treatment, often combined with prophylactic CNS irradiation and radiation to the contralateral testis. [48]",
    management: "High risk of CNS and contralateral testicular relapse requires prophylactic therapy.",
    prognosis: "Prognosis is generally poorer than for germ cell tumors and depends on the lymphoma subtype and stage.",
    notes: "The most common testicular tumor in men older than 60, often bilateral, and typically a diffuse large B-cell lymphoma. [11, 48]",
    filters: {
      etiology: ["Lymphoid Neoplasm", "DLBCL"],
      clinical: ["Painless Enlargement", "Older Male", "Bilateral Involvement"],
      diagnosis: ["Orchiectomy", "Staging Workup"],
      treatment: ["Systemic Chemotherapy", "Radiotherapy"]
    }
  },
  {
    id: "male18",
    name: "Testicular Torsion",
    etiology: ["Anatomic defect ('bell-clapper' deformity)", "Trauma"],
    pathogenesis: "Twisting of the spermatic cord, which cuts off the venous drainage and subsequently the arterial supply to the testis. [13] This leads to intense vascular congestion, edema, and hemorrhagic infarction of the testis if not corrected promptly. [47]",
    morphology: "Gross: Enlarged, intensely hemorrhagic and necrotic testis. Microscopic: Ranges from intense vascular congestion and interstitial hemorrhage to coagulative necrosis of the entire testis, depending on the duration of torsion. [47]",
    clinicalFeatures: "Sudden onset of severe testicular pain, often with nausea and vomiting. [37] The affected testis is swollen, tender, and often high-riding with a horizontal lie. The cremasteric reflex is absent. [46]",
    diagnosis: "Primarily a clinical diagnosis. Color Doppler ultrasound is the imaging modality of choice, showing absent or reduced blood flow to the affected testis. [46]",
    treatment: "Urologic emergency requiring immediate surgical exploration. Manual detorsion may be attempted. Surgery involves detorsion and orchiopexy (fixation) of both testes to prevent recurrence. If the testis is non-viable, orchiectomy is performed. [47]",
    management: "Time is critical. Testicular salvage rates are high (>90%) if surgery is performed within 6 hours of symptom onset, but drop dramatically thereafter. [37]",
    prognosis: "Depends on the duration of torsion. Prompt treatment leads to testicular salvage. Delayed treatment results in testicular loss and may affect fertility. [42]",
    notes: "A surgical emergency characterized by sudden, severe pain and an absent cremasteric reflex; Doppler ultrasound shows absent blood flow. [46]",
    filters: {
      etiology: ["Bell-Clapper Deformity", "Trauma"],
      clinical: ["Acute Testicular Pain", "Absent Cremasteric Reflex", "High-Riding Testis"],
      diagnosis: ["Clinical Diagnosis", "Doppler Ultrasound", "Absent Blood Flow"],
      treatment: ["Surgical Exploration", "Orchiopexy", "Detorsion"]
    }
  },
  {
    id: "male19",
    name: "Hydrocele, Spermatocele, Varicocele",
    etiology: ["Patent processus vaginalis (hydrocele)", "Ductal obstruction (spermatocele)", "Venous valve incompetence (varicocele)"],
    pathogenesis: "Hydrocele: Accumulation of serous fluid within the tunica vaginalis, often due to a patent processus vaginalis in infants or secondary to inflammation or tumor in adults. Spermatocele: A painless, cystic dilation of an efferent ductule in the epididymis containing sperm. Varicocele: Dilation of the pampiniform plexus of veins in the spermatic cord, usually on the left side, due to incompetent venous valves.",
    morphology: "Hydrocele: A fluid-filled sac surrounding the testis. Spermatocele: A thin-walled cyst attached to the epididymis, filled with cloudy fluid containing spermatozoa. Varicocele: A mass of dilated, tortuous veins in the spermatic cord.",
    clinicalFeatures: "Hydrocele: Painless scrotal swelling that transilluminates. Spermatocele: Painless, mobile cystic mass at the head of the epididymis, superior to the testis. Varicocele: Often asymptomatic, may cause a dull ache or a feeling of heaviness. Described as a 'bag of worms' on palpation. Associated with infertility.",
    diagnosis: "Physical examination and scrotal ultrasound. Hydroceles and spermatoceles transilluminate; varicoceles do not.",
    treatment: "Hydrocele/Spermatocele: Often no treatment needed unless large or symptomatic, then surgical excision. Varicocele: Surgical ligation or embolization is indicated for pain or infertility.",
    management: "Observation for asymptomatic cases. Varicocele evaluation is a key part of the male infertility workup.",
    prognosis: "All are benign conditions. Varicocele repair can improve fertility in some men.",
    notes: "A varicocele feels like a 'bag of worms' on palpation and is a common correctable cause of male infertility.",
    filters: {
      etiology: ["Fluid Accumulation", "Venous Dilation", "Cystic Dilation"],
      clinical: ["Scrotal Swelling", "Bag of Worms", "Transillumination"],
      diagnosis: ["Physical Exam", "Ultrasound"],
      treatment: ["Surgical Excision", "Observation", "Embolization"]
    }
  },
  {
    id: "male20",
    name: "Prostatitis",
    etiology: ["Bacterial infection (E. coli)", "Non-bacterial inflammation", "Chronic pain syndrome"],
    pathogenesis: "Inflammation of the prostate gland. Acute Bacterial: Infection by typical uropathogens, often via intraprostatic reflux of urine. Chronic Bacterial: Recurrent UTIs with the same organism persisting in the prostate. Chronic Pelvic Pain Syndrome (CPPS): Most common type; inflammatory or non-inflammatory, with no identifiable bacteria. Etiology is poorly understood.",
    morphology: "Acute: Gland is swollen and boggy. Microscopic: Dense neutrophilic infiltrate within prostatic acini and stroma; may have abscesses. Chronic: Lymphocytic and plasma cell infiltrate.",
    clinicalFeatures: "Acute: Fever, chills, dysuria, and a very tender prostate on DRE. Chronic Bacterial: Recurrent UTIs, low back pain, perineal discomfort. CPPS: Perineal or suprapubic pain, pain on ejaculation, voiding symptoms, without evidence of infection.",
    diagnosis: "Acute: Clinical symptoms, urinalysis, and urine culture. DRE is performed gently. Chronic: Analysis of prostatic secretions (Meares-Stamey 4-glass test) or post-prostatic massage urine culture. CPPS is a diagnosis of exclusion.",
    treatment: "Acute: Prolonged course of antibiotics (e.g., fluoroquinolones, TMP-SMX) for 4-6 weeks. Chronic Bacterial: 6-12 weeks of antibiotics. CPPS: Difficult to treat; may involve alpha-blockers, anti-inflammatories, and lifestyle changes.",
    management: "Sitz baths and analgesics for symptomatic relief. Avoidance of prostatic massage in acute prostatitis to prevent bacteremia.",
    prognosis: "Acute prostatitis usually resolves with antibiotics. Chronic forms can be difficult to cure and may have relapsing symptoms.",
    notes: "Vigorous digital rectal examination in acute bacterial prostatitis is contraindicated due to the risk of inducing sepsis.",
    filters: {
      etiology: ["Bacterial Infection", "Chronic Inflammation", "Pain Syndrome"],
      clinical: ["Dysuria", "Fever", "Perineal Pain", "Tender Prostate"],
      diagnosis: ["Urinalysis", "Urine Culture", "DRE"],
      treatment: ["Antibiotics", "Alpha-blockers", "Anti-inflammatories"]
    }
  },

  {
    id: "male21",
    name: "Benign Prostatic Hyperplasia (BPH)",
    etiology: ["Age-related", "Hormonal (DHT)", "Androgen-dependent growth"],
    pathogenesis: "Non-malignant proliferation of prostatic stromal and epithelial cells, leading to enlargement of the prostate gland. The key pathogenetic molecule is dihydrotestosterone (DHT), which is converted from testosterone by 5-alpha reductase type 2 in stromal cells. DHT has a higher affinity for the androgen receptor and is a more potent inducer of growth factors, leading to nodular hyperplasia, primarily in the transitional zone of the prostate.",
    morphology: "Gross: Enlarged prostate with a firm, rubbery consistency and a nodular cut surface, mainly in the transitional and periurethral zones. The nodules can be solid (stromal) or cystic (glandular). Microscopic: Nodules composed of proliferating glands and fibromuscular stroma. Glands are well-formed, lined by two layers of cells (inner columnar, outer cuboidal basal), and may show papillary infoldings.",
    clinicalFeatures: "Obstructive symptoms: difficulty initiating urination, weak stream, incomplete emptying, straining. Irritative symptoms: frequency, urgency, nocturia. The enlarged gland compresses the prostatic urethra.",
    diagnosis: "Digital rectal exam (DRE) reveals a symmetrically enlarged, non-tender, rubbery prostate. Prostate-Specific Antigen (PSA) may be mildly elevated. Uroflowmetry can quantify the obstruction. Ultrasound can measure prostate volume.",
    treatment: "Alpha-1 adrenergic blockers (e.g., Tamsulosin, Terazosin) to relax smooth muscle. 5-alpha reductase inhibitors (e.g., Finasteride, Dutasteride) to reduce prostate size by blocking DHT conversion. Surgical intervention (e.g., TURP - Transurethral Resection of the Prostate) for severe symptoms.",
    management: "Lifestyle modifications like reducing fluid intake before bed. Regular monitoring of symptoms.",
    prognosis: "Benign condition that does not lead to cancer, but can significantly impact quality of life and lead to complications like acute urinary retention, UTIs, and bladder stones.",
    notes: "BPH originates in the central/transitional zone of the prostate, leading to urethral compression and urinary symptoms.",
    filters: {
      etiology: ["DHT", "Aging", "Hormonal"],
      clinical: ["Urinary Frequency", "Nocturia", "Weak Stream", "Urinary Hesitancy"],
      diagnosis: ["DRE", "Elevated PSA", "Uroflowmetry"],
      treatment: ["Alpha-blockers", "5-alpha Reductase Inhibitors", "TURP"]
    }
  },
  {
    id: "male22",
    name: "Prostatic Intraepithelial Neoplasia (PIN)",
    etiology: ["Unknown", "Considered a precursor to adenocarcinoma"],
    pathogenesis: "A condition characterized by cellular proliferation and cytologic atypia within pre-existing prostatic acini and ducts. It is considered the most likely precursor to invasive prostatic adenocarcinoma. High-grade PIN (HGPIN) is clinically significant, showing architectural and cytologic features that approach carcinoma but without stromal invasion (basal cell layer is intact).",
    morphology: "Microscopic: Prostatic acini are lined by atypical cells with prominent nucleoli, nuclear enlargement, and hyperchromasia, similar to cancer cells. However, a fragmented basal cell layer is still present, which can be highlighted by immunohistochemical stains for basal cell markers (e.g., p63, high-molecular-weight cytokeratin). Low-grade PIN is not clinically significant.",
    clinicalFeatures: "Asymptomatic and not detectable by DRE or imaging. It is an incidental finding on prostate biopsy performed for other reasons, such as an elevated PSA.",
    diagnosis: "Histologic diagnosis on prostate biopsy specimens. The key is to differentiate it from invasive carcinoma by identifying the presence of a basal cell layer.",
    treatment: "No specific treatment is required for HGPIN itself. However, its presence, especially if extensive, increases the likelihood of finding concurrent or subsequent adenocarcinoma, warranting closer follow-up and possible repeat biopsy.",
    management: "Active surveillance with periodic PSA testing and consideration of repeat biopsies.",
    prognosis: "HGPIN is a strong risk factor for the development of prostatic adenocarcinoma.",
    notes: "High-grade PIN is the main precursor lesion for prostatic adenocarcinoma, but it is not cancer itself because the basal cell layer surrounding the glands remains intact.",
    filters: {
      etiology: ["Precursor Lesion", "Genetic Alterations"],
      clinical: ["Asymptomatic"],
      diagnosis: ["Biopsy", "Intact Basal Cell Layer", "p63 stain"],
      treatment: ["Active Surveillance", "Repeat Biopsy"]
    }
  },
  {
    id: "male23",
    name: "Adenocarcinoma of the Prostate",
    etiology: ["Age", "Race (African American > Caucasian > Asian)", "Family history", "Androgens", "Diet"],
    pathogenesis: "Malignant proliferation of prostatic acinar cells, typically arising in the peripheral zone of the prostate. Development is linked to androgens, genetic mutations (e.g., BRCA2), and epigenetic changes. Most tumors arise from a precursor lesion, high-grade PIN. The peripheral location explains why it is often palpable on DRE but causes urinary symptoms late in the disease course.",
    morphology: "Gross: Ill-defined, firm, gritty, yellow-white lesion, most often in the peripheral zone. Microscopic: Crowded, small glands that lack the outer basal cell layer. Cells have large nuclei with prominent nucleoli. Perineural invasion is a common and important diagnostic feature.",
    clinicalFeatures: "Often asymptomatic in early stages. May be detected by elevated PSA or a palpable nodule on DRE. Advanced disease can cause urinary obstruction (less common than BPH), bone pain from metastases (especially to the lumbar spine), and weight loss.",
    diagnosis: "Elevated PSA is a sensitive but not specific marker. DRE may reveal a hard nodule. Definitive diagnosis requires transrectal ultrasound-guided biopsy.",
    treatment: "Depends on stage, grade, and patient's age/health. Options include active surveillance, radical prostatectomy, radiation therapy (external beam or brachytherapy), and androgen deprivation therapy (ADT) for advanced/metastatic disease.",
    management: "Screening with PSA and DRE is common but controversial. Treatment decisions are complex and require shared decision-making.",
    prognosis: "Highly variable. Most are indolent and slow-growing. Prognosis is determined by the Gleason score and clinical stage at diagnosis.",
    notes: "Most prostate adenocarcinomas arise in the peripheral zone, making them palpable on DRE, and characteristically metastasize to the lumbar spine causing osteoblastic lesions.",
    filters: {
      etiology: ["Androgens", "Genetics", "Age"],
      clinical: ["Asymptomatic", "Palpable Nodule", "Bone Pain", "Elevated PSA"],
      diagnosis: ["Prostate Biopsy", "Elevated PSA", "DRE"],
      treatment: ["Prostatectomy", "Radiation Therapy", "Androgen Deprivation"]
    }
  },
  {
    id: "male24",
    name: "Gleason Score and Grade Groups",
    etiology: ["Not applicable; it is a grading system"],
    pathogenesis: "The Gleason system is a histologic grading system for prostatic adenocarcinoma based on its architectural pattern of growth. The score is calculated by adding the two most common patterns (primary + secondary), each graded from 1 to 5. A higher score indicates a more poorly differentiated, more aggressive tumor. The Grade Group system (1-5) was introduced to simplify and more accurately stratify risk.",
    morphology: "Gleason Pattern 1-2: Well-formed, distinct glands (rarely used in modern practice). Pattern 3: Discrete, well-formed glands of varying sizes. Pattern 4: Fused glands, cribriform pattern, or poorly formed glands. Pattern 5: No glandular differentiation; sheets of cells, single cells, or central necrosis.",
    clinicalFeatures: "Not applicable. The score is a pathologic finding that predicts prognosis and guides treatment.",
    diagnosis: "Determined by a pathologist examining biopsy or prostatectomy specimens. Grade Group 1: Gleason score ≤ 6. Grade Group 2: Gleason score 3+4=7. Grade Group 3: Gleason score 4+3=7. Grade Group 4: Gleason score 8. Grade Group 5: Gleason score 9-10.",
    treatment: "A key factor in treatment decisions. Low Gleason scores (e.g., 6) may be managed with active surveillance, while high scores (8-10) require aggressive treatment like surgery or radiation.",
    management: "The distinction between Gleason 3+4=7 and 4+3=7 is critical, as the latter has a significantly worse prognosis.",
    prognosis: "Directly correlates with prognosis. Higher Gleason scores and Grade Groups are associated with a higher risk of progression and mortality.",
    notes: "The Gleason score is the single most important prognostic factor for localized prostate cancer, based on glandular architecture.",
    filters: {
      etiology: ["Pathologic Grading"],
      clinical: ["Prognostic Factor"],
      diagnosis: ["Histopathology", "Architectural Pattern"],
      treatment: ["Guides Therapy"]
    }
  },
  {
    id: "male25",
    name: "Prostate-Specific Antigen (PSA)",
    etiology: ["Not applicable; it is a biomarker"],
    pathogenesis: "PSA is a serine protease produced by prostatic epithelial cells (both benign and malignant) whose function is to liquefy the seminal coagulum. In normal prostates, very little PSA enters the circulation. In cancer, BPH, or prostatitis, the disruption of the normal gland architecture allows more PSA to leak into the bloodstream, elevating serum levels.",
    morphology: "Not applicable.",
    clinicalFeatures: "Elevated serum PSA is a potential indicator of prostate pathology, including cancer. It is not a cancer-specific marker.",
    diagnosis: "Used as a screening tool for prostate cancer. Levels > 4.0 ng/mL are often used as a threshold for biopsy, but there is significant overlap between BPH and cancer. PSA density (PSA/prostate volume) and PSA velocity (rate of change) can improve specificity.",
    treatment: "Used to monitor response to treatment (e.g., surgery, radiation, ADT) and to detect recurrence. A rising PSA after definitive treatment suggests recurrent disease.",
    management: "The use of PSA for screening is controversial due to a high rate of false positives, leading to overdiagnosis and overtreatment of indolent cancers.",
    prognosis: "Pre-treatment PSA level is a prognostic factor for prostate cancer. Post-treatment PSA levels are critical for surveillance.",
    notes: "PSA is organ-specific but not cancer-specific, as levels can be elevated in BPH, prostatitis, and after ejaculation.",
    filters: {
      etiology: ["Biomarker"],
      clinical: ["Elevated Serum Level"],
      diagnosis: ["Screening Tool", "Blood Test"],
      treatment: ["Monitoring Recurrence"]
    }
  },
  {
    id: "male26",
    name: "Azoospermia and Oligospermia",
    etiology: ["Pre-testicular (e.g., hypogonadism)", "Testicular (e.g., Klinefelter, varicocele)", "Post-testicular (obstructive)"],
    pathogenesis: "Azoospermia is the complete absence of sperm in the ejaculate. Oligospermia is a low sperm concentration (<15 million/mL). Causes can be pre-testicular (impaired hormonal drive), testicular (impaired sperm production), or post-testicular (ductal obstruction). Testicular failure can result from genetic defects, toxins, radiation, or varicocele-induced hyperthermia. Obstructive causes block sperm transport.",
    morphology: "Testicular biopsy may show various patterns: normal spermatogenesis (suggesting obstruction), maturation arrest (spermatogenesis halts at a specific stage), or Sertoli cell-only syndrome (complete absence of germ cells).",
    clinicalFeatures: "Infertility is the presenting complaint. Patients may have signs of hypogonadism, small testes, or a varicocele.",
    diagnosis: "Semen analysis is the cornerstone of diagnosis. Hormonal evaluation (FSH, LH, testosterone) helps differentiate causes. High FSH suggests primary testicular failure. Normal FSH and testosterone with azoospermia suggest obstruction. Genetic testing (e.g., for Klinefelter syndrome, Y-chromosome microdeletions) may be indicated.",
    treatment: "Depends on the cause. Hormonal therapy for hypogonadism. Surgical correction for varicocele or obstruction (e.g., vasovasostomy). Assisted reproductive technologies (ART) like IVF with intracytoplasmic sperm injection (ICSI) can be used, sometimes with sperm retrieved directly from the testis (TESE).",
    management: "Comprehensive evaluation to identify a treatable cause is essential.",
    prognosis: "Variable. Obstructive causes have a better prognosis for fertility restoration than primary testicular failure.",
    notes: "Elevated FSH levels strongly suggest primary testicular failure as the cause of azoospermia, indicating a problem with sperm production itself.",
    filters: {
      etiology: ["Hypogonadism", "Obstruction", "Testicular Failure", "Varicocele"],
      clinical: ["Infertility"],
      diagnosis: ["Semen Analysis", "Hormonal Assay", "Testicular Biopsy"],
      treatment: ["ART", "Hormone Therapy", "Surgical Correction"]
    }
  }
];

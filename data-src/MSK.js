const pathoData = [
  {
    id: "msk1",
    name: "Achondroplasia",
    pathogenesis: "Achondroplasia is the most common form of dwarfism, resulting from a gain-of-function mutation in the Fibroblast Growth Factor Receptor 3 (FGFR3) gene. This mutation constitutively activates the receptor, which leads to the inhibition of chondrocyte proliferation and differentiation in the growth plates of long bones. Consequently, endochondral ossification is severely suppressed, resulting in shortened long bones, while intramembranous ossification (affecting flat bones like the skull) remains unaffected.",
    morphology: "Grossly, individuals exhibit shortened proximal extremities (rhizomelia), a trunk of relatively normal length, and an enlarged head (macrocephaly) with a prominent forehead. Microscopically, the cartilage growth plates are narrowed, disorganized, and show a reduced zone of proliferation and hypertrophy.",
    clinicalFeatures: "Short stature, disproportionately short limbs compared to the trunk. Macrocephaly with frontal bossing and midface hypoplasia. Trident hand (divergence of the 3rd and 4th fingers). Normal intelligence and lifespan. Increased risk of spinal stenosis and hydrocephalus.",
    diagnosis: "Diagnosis is often made prenatally via ultrasound or postnatally based on clinical features. It is confirmed with genetic testing for the FGFR3 mutation.",
    treatment: "Management is focused on addressing complications. This includes monitoring for and surgically correcting spinal stenosis, managing obstructive sleep apnea, and addressing orthopedic issues like genu varum (bowlegs). Growth hormone therapy has limited efficacy. Vosoritide, a C-type natriuretic peptide analog, is approved to increase linear growth.",
    highYieldNote: "Achondroplasia is an autosomal dominant disorder, but over 80% of cases are due to a new (sporadic) mutation in the FGFR3 gene, which is strongly associated with advanced paternal age.",
    filters: {
      etiology: ["Genetic Mutation", "FGFR3 Gene", "Autosomal Dominant"],
      clinical: ["Dwarfism", "Short Limbs", "Macrocephaly", "Trident Hand"],
      diagnosis: ["Genetic Testing", "Clinical Features", "Radiographs"],
      treatment: ["Symptomatic Management", "Surgical Correction", "Vosoritide"]
    }
  },
  {
    id: "msk2",
    name: "Osteogenesis Imperfecta",
    pathogenesis: "Also known as 'brittle bone disease,' this is a group of genetic disorders caused by mutations in the genes encoding for type I collagen (COL1A1 or COL1A2). These mutations lead to either a quantitative defect (insufficient production of normal collagen) or a qualitative defect (production of abnormal collagen). Since type I collagen is the primary structural protein in bone, skin, sclerae, and dentin, its deficiency or dysfunction results in extreme skeletal fragility and other systemic manifestations.",
    morphology: "Bones are thin and prone to fracture with minimal trauma. The cortices are thinned, and the trabeculae are delicate and reduced in number. Histologically, there is a marked reduction in bone mass.",
    clinicalFeatures: "Extreme skeletal fragility leading to multiple, recurrent fractures. Blue sclerae due to the translucency of the thin scleral collagen revealing the underlying choroidal veins. Hearing loss from fractures of the middle ear ossicles. Dental imperfections (dentinogenesis imperfecta). Joint laxity.",
    diagnosis: "Diagnosis is based on clinical findings and can be confirmed by genetic testing for type I collagen mutations. Radiographs show osteopenia, thin cortices, and evidence of multiple fractures in various stages of healing.",
    treatment: "There is no cure. Management is supportive and aims to reduce fracture rates and manage symptoms. Bisphosphonates (e.g., pamidronate) are used to increase bone mass and reduce fracture incidence, especially in children. Orthopedic management includes fracture care and surgical rod placement to stabilize long bones.",
    highYieldNote: "The classic triad of Osteogenesis Imperfecta is recurrent fractures, blue sclerae, and hearing loss.",
    filters: {
      etiology: ["Genetic Mutation", "Type I Collagen", "COL1A1/COL1A2"],
      clinical: ["Recurrent Fractures", "Blue Sclerae", "Hearing Loss", "Brittle Bones"],
      diagnosis: ["Clinical Triad", "Genetic Testing", "Radiographs"],
      treatment: ["Bisphosphonates", "Supportive Care", "Orthopedic Surgery"]
    }
  },
  {
    id: "msk3",
    name: "Osteopetrosis",
    pathogenesis: "Also known as 'marble bone disease,' Osteopetrosis is a rare genetic disorder characterized by reduced bone resorption due to defective osteoclast function. The underlying mutations affect genes critical for the acidification of the resorption pit by osteoclasts (e.g., carbonic anhydrase II). Without this acidic environment, osteoclasts cannot dissolve bone mineral, leading to a failure of bone resorption and remodeling. As a result, bones become dense and sclerotic but are structurally weak and prone to fracture.",
    morphology: "Bones are diffusely sclerotic and dense, with a 'marble-like' appearance on radiographs. The medullary cavity is filled with bone, obliterating the marrow space. Histologically, there is an overabundance of primary spongiosa that has not been remodeled into mature trabecular bone. An 'Erlenmeyer flask' deformity (bulbous ends) is seen in long bones.",
    clinicalFeatures: "Pancytopenia due to bone marrow obliteration, leading to anemia, infections, and bleeding. Extramedullary hematopoiesis causing hepatosplenomegaly. Cranial nerve palsies (e.g., deafness, blindness) due to foraminal narrowing. Pathologic fractures ('chalkstick' fractures). Hydrocephalus.",
    diagnosis: "Diagnosis is made via radiographs showing diffuse, symmetric sclerosis of the skeleton. Genetic testing can confirm the specific mutation. Bone marrow biopsy shows replacement of marrow with bone.",
    treatment: "The only curative treatment for severe, infantile forms is allogeneic hematopoietic stem cell transplantation (HSCT), which provides healthy osteoclast precursors. Supportive care includes transfusions for pancytopenia and management of fractures and infections. Interferon-gamma can improve osteoclast function in some subtypes.",
    highYieldNote: "The fundamental defect in osteopetrosis is the failure of osteoclasts to resorb bone, leading to dense, brittle bones and obliteration of the bone marrow.",
    filters: {
      etiology: ["Genetic Mutation", "Osteoclast Dysfunction", "Carbonic Anhydrase II"],
      clinical: ["Pancytopenia", "Fractures", "Cranial Nerve Palsy", "Hepatosplenomegaly"],
      diagnosis: ["Radiographs", "Sclerotic Bones", "Erlenmeyer Flask Deformity"],
      treatment: ["Stem Cell Transplant", "Supportive Care", "Interferon Gamma"]
    }
  },
  {
    id: "msk4",
    name: "Fibrous Dysplasia",
    pathogenesis: "Fibrous Dysplasia is a benign, non-inherited developmental anomaly of bone where normal bone is replaced by fibrous tissue and immature, woven bone. It is caused by a somatic, post-zygotic gain-of-function mutation in the GNAS1 gene. This mutation leads to constitutive activation of Gs-alpha protein, resulting in increased intracellular cAMP levels. This dysregulates the differentiation of osteoblasts, which proliferate but fail to mature, producing disorganized spicules of woven bone within a fibrous stroma.",
    morphology: "Grossly, the lesions are well-circumscribed, intramedullary, and have a gritty, gray-white appearance. Microscopically, it is characterized by curvilinear or 'Chinese character' shaped trabeculae of woven bone that are not rimmed by osteoblasts, set within a moderately cellular fibroblastic stroma.",
    clinicalFeatures: "Can be monostotic (affecting one bone, 70% of cases) or polyostotic (multiple bones). Often asymptomatic and found incidentally. May present with pain, swelling, pathologic fracture, or bone deformity (e.g., 'Shepherd's crook' deformity of the femur). Polyostotic disease has an earlier onset and is more severe.",
    diagnosis: "Radiographs show a 'ground-glass' or hazy intramedullary lesion with well-defined borders. Biopsy confirms the diagnosis by showing the characteristic histology of fibrous stroma and woven bone without osteoblastic rimming.",
    treatment: "Asymptomatic lesions are often monitored. Symptomatic lesions may be treated with curettage and bone grafting. Bisphosphonates can be used to manage pain. Surgical intervention is required for fractures or significant deformities.",
    highYieldNote: "The key histologic feature is curvilinear trabeculae of woven bone resembling Chinese characters, lacking osteoblastic rimming, within a fibrous stroma.",
    filters: {
      etiology: ["Somatic Mutation", "GNAS1 Gene", "Developmental Anomaly"],
      clinical: ["Bone Pain", "Pathologic Fracture", "Shepherd's Crook Deformity"],
      diagnosis: ["Ground-Glass Radiograph", "Biopsy", "Chinese Characters Histology"],
      treatment: ["Observation", "Curettage", "Bisphosphonates"]
    }
  },
  {
    id: "msk5",
    name: "McCune-Albright Syndrome",
    pathogenesis: "McCune-Albright Syndrome is a severe form of fibrous dysplasia caused by a somatic mutation in the GNAS1 gene that occurs very early in embryogenesis, leading to mosaicism. The syndrome is defined by a clinical triad: 1) Polyostotic fibrous dysplasia, 2) Café-au-lait skin macules, and 3) Autonomous endocrine hyperfunction. The GNAS1 mutation leads to constitutive Gs-alpha activation and elevated cAMP in affected tissues (melanocytes, bone, and endocrine glands), causing their overactivity.",
    morphology: "Bone lesions are identical to polyostotic fibrous dysplasia. Skin lesions (café-au-lait spots) are large, unilateral, and have irregular 'coast of Maine' borders. Endocrine glands may show hyperplasia or adenomas.",
    clinicalFeatures: "Triad: 1) Polyostotic fibrous dysplasia with risk of severe deformities and fractures. 2) Large, unilateral café-au-lait spots with irregular borders. 3) Endocrine abnormalities, most commonly precocious puberty in girls. Other possibilities include hyperthyroidism, pituitary gigantism (excess GH), and Cushing syndrome.",
    diagnosis: "Diagnosis is clinical, based on the presence of at least two features of the triad. Genetic testing of affected tissue can confirm the GNAS1 mutation. Radiographs and bone scans assess the extent of skeletal involvement.",
    treatment: "Management is multidisciplinary. Orthopedic care for fibrous dysplasia is the same as for the isolated form (bisphosphonates, surgery for fractures/deformities). Endocrine hyperfunction is managed with specific hormone antagonists (e.g., aromatase inhibitors for precocious puberty).",
    highYieldNote: "The classic triad is polyostotic fibrous dysplasia, café-au-lait spots with 'coast of Maine' borders, and precocious puberty (or other endocrinopathy).",
    filters: {
      etiology: ["Somatic GNAS1 Mutation", "Mosaicism", "Endocrine Hyperfunction"],
      clinical: ["Precocious Puberty", "Polyostotic Fibrous Dysplasia", "Café-au-lait Spots"],
      diagnosis: ["Clinical Triad", "Genetic Testing", "Radiographs"],
      treatment: ["Multidisciplinary", "Bisphosphonates", "Hormone Antagonists"]
    }
  },
  {
    id: "msk6",
    name: "Osteoporosis",
    pathogenesis: "Osteoporosis is a metabolic bone disease characterized by reduced bone mass and microarchitectural deterioration, leading to increased skeletal fragility. The core imbalance is an increase in bone resorption by osteoclasts relative to bone formation by osteoblasts. This results from various factors, including postmenopausal estrogen deficiency (which normally inhibits osteoclasts), age-related decreases in osteoblast function, and secondary causes like corticosteroid use, which both decreases bone formation and increases resorption.",
    morphology: "The hallmark is thinning of the bone cortex and a reduction in the number and thickness of trabeculae in cancellous bone. This loss is most prominent in areas with high surface area, such as the vertebral bodies and femoral neck. The remaining bone is histologically normal but quantitatively deficient.",
    clinicalFeatures: "Osteoporosis is often called a 'silent disease' as it is asymptomatic until a fracture occurs. The most common presentations are vertebral compression fractures (leading to loss of height and kyphosis), femoral neck fractures, and distal radius (Colles') fractures. These are often 'fragility fractures,' occurring from a fall from standing height or less.",
    diagnosis: "The gold standard for diagnosis is Dual-Energy X-ray Absorptiometry (DEXA) scan, which measures bone mineral density (BMD). A T-score of -2.5 or lower is diagnostic of osteoporosis. A T-score between -1.0 and -2.5 indicates osteopenia. Lab tests (calcium, phosphate, PTH) are typically normal in primary osteoporosis.",
    treatment: "Management includes lifestyle modifications like weight-bearing exercise and adequate calcium/vitamin D intake. First-line pharmacologic agents are bisphosphonates (e.g., Alendronate, Risedronate), which inhibit osteoclast activity. Other options include denosumab (RANKL inhibitor), teriparatide (recombinant PTH, anabolic), and selective estrogen receptor modulators (SERMs).",
    highYieldNote: "Osteoporosis is characterized by low bone mass with normal bone mineralization, leading to fragility fractures. Serum calcium, phosphate, and PTH levels are typically normal.",
    filters: {
      etiology: ["Estrogen Deficiency", "Aging", "Corticosteroid Use"],
      clinical: ["Fragility Fracture", "Vertebral Compression", "Loss of Height", "Kyphosis"],
      diagnosis: ["DEXA Scan", "T-score ≤ -2.5", "Normal Labs"],
      treatment: ["Bisphosphonates", "Calcium Vitamin D", "Denosumab", "Teriparatide"]
    }
  },
  {
    id: "msk7",
    name: "Osteomalacia & Rickets",
    pathogenesis: "Osteomalacia (in adults) and Rickets (in children) are characterized by defective mineralization of newly formed bone matrix (osteoid). The most common cause is Vitamin D deficiency, which impairs the absorption of dietary calcium and phosphate. The resulting hypocalcemia triggers a secondary hyperparathyroidism, which further depletes phosphate by increasing renal excretion. The lack of mineral (calcium and phosphate) prevents the proper mineralization of osteoid in adults and both bone and growth plate cartilage in children.",
    morphology: "The key histologic feature is an accumulation of unmineralized osteoid, which appears as thickened osteoid seams on bone surfaces. In Rickets, there is also disruption of endochondral ossification at the growth plates, leading to an excess of disorganized, unmineralized cartilage and characteristic skeletal deformities.",
    clinicalFeatures: "In adults (Osteomalacia): Diffuse bone pain, muscle weakness, and increased risk of fracture. In children (Rickets): Skeletal deformities such as bowed legs (genu varum), rachitic rosary (beading at the costochondral junctions), pigeon breast deformity, and craniotabes (softening of skull bones). Delayed fontanelle closure and growth retardation are also common.",
    diagnosis: "Laboratory findings are key: low serum calcium, low serum phosphate, high serum alkaline phosphatase (reflecting osteoblast activity), and high serum parathyroid hormone (PTH). Vitamin D levels (25-hydroxyvitamin D) are low. Radiographs in children show widening and fraying of the growth plates.",
    treatment: "Treatment involves replenishment of Vitamin D and calcium. High-dose Vitamin D (e.g., Ergocalciferol or Cholecalciferol) is administered until levels normalize, followed by a maintenance dose. Calcium supplementation is also provided.",
    highYieldNote: "The core defect is impaired mineralization of osteoid due to Vitamin D deficiency, leading to high PTH, low calcium, and low phosphate.",
    filters: {
      etiology: ["Vitamin D Deficiency", "Low Calcium", "Low Phosphate"],
      clinical: ["Bone Pain", "Bowed Legs", "Rachitic Rosary", "Muscle Weakness"],
      diagnosis: ["Low Vitamin D", "High PTH", "High ALP", "Growth Plate Fraying"],
      treatment: ["Vitamin D Supplement", "Calcium Supplement"]
    }
  },
  {
    id: "msk8",
    name: "Paget Disease of Bone (Osteitis Deformans)",
    pathogenesis: "Paget disease is a chronic disorder of localized, excessive, and disordered bone remodeling. It is thought to be caused by a combination of environmental factors (possibly a slow virus infection like paramyxovirus in genetically susceptible individuals, e.g., with SQSTM1 gene mutations). The disease progresses through three phases: 1) an initial, intense osteolytic phase with frenzied osteoclast activity; 2) a mixed osteoclastic-osteoblastic phase with rapid, disorganized bone formation; and 3) a final, burnt-out osteosclerotic phase where bone formation dominates, resulting in dense, but structurally weak, mosaic-patterned bone.",
    morphology: "The hallmark histologic feature is a 'mosaic' or 'jigsaw puzzle' pattern of lamellar bone, with prominent cement lines that demarcate the haphazardly arranged units of bone. In the lytic phase, numerous, oversized osteoclasts are seen. The final sclerotic bone is enlarged, poorly mineralized, and highly vascular.",
    clinicalFeatures: "Often asymptomatic and discovered incidentally due to elevated serum alkaline phosphatase or on radiographs. When symptomatic, it can cause bone pain, arthritis in adjacent joints, bone deformities (e.g., bowing of the tibia, skull enlargement), and warmth over the affected bone due to hypervascularity. Complications include pathologic fractures, cranial nerve compression (leading to hearing loss), and high-output cardiac failure. There is a small risk (<1%) of malignant transformation to osteosarcoma.",
    diagnosis: "Markedly elevated serum alkaline phosphatase (ALP) with normal serum calcium and phosphate is the classic laboratory finding. Radiographs show characteristic changes, including lytic lesions ('osteoporosis circumscripta' in the skull), cortical thickening, and bone enlargement. A bone scan is the most sensitive test to determine the extent of skeletal involvement.",
    treatment: "Treatment is indicated for symptomatic patients to reduce pain and prevent complications. The primary treatment is with potent bisphosphonates (e.g., Zoledronic acid, Alendronate), which suppress the excessive osteoclast activity.",
    highYieldNote: "Key features are elevated alkaline phosphatase with normal calcium/phosphate, a 'mosaic' pattern of lamellar bone on histology, and a risk of high-output heart failure or secondary osteosarcoma.",
    filters: {
      etiology: ["SQSTM1 Mutation", "Paramyxovirus", "Unknown"],
      clinical: ["Bone Pain", "Elevated ALP", "Hearing Loss", "Bone Deformity"],
      diagnosis: ["High ALP", "Bone Scan", "Radiographs", "Mosaic Pattern Histology"],
      treatment: ["Bisphosphonates", "Zoledronic Acid"]
    }
  },
  {
    id: "msk9",
    name: "Hyperparathyroid Bone Disease (Osteitis Fibrosa Cystica)",
    pathogenesis: "This condition results from excessive levels of parathyroid hormone (PTH), either primary (due to a parathyroid adenoma) or secondary (due to chronic kidney disease or vitamin D deficiency). Persistently high PTH levels lead to uncontrolled osteoclast activation via the RANKL pathway. This causes rampant, generalized bone resorption, which is then followed by a reparative process involving the ingrowth of fibrous tissue and macrophages into the resorption cavities.",
    morphology: "The classic lesion is the 'brown tumor,' which is not a true neoplasm but a localized mass of reactive tissue. Grossly, these are brown, cystic-appearing lesions filled with hemosiderin-laden macrophages (hence the color), giant cells, and fibrovascular stroma. Microscopically, the bone shows increased numbers of osteoclasts boring into trabeculae ('dissecting osteitis'), thinning of cortices, and marrow spaces replaced by fibrous tissue.",
    clinicalFeatures: "Patients present with symptoms of hypercalcemia (in primary hyperparathyroidism) such as 'bones, stones, groans, and psychiatric overtones.' Bone-specific symptoms include bone pain, pathologic fractures, and skeletal deformities. The classic, severe form known as osteitis fibrosa cystica with brown tumors is now rare due to earlier diagnosis of hyperparathyroidism.",
    diagnosis: "Diagnosis is based on laboratory findings of elevated PTH. In primary hyperparathyroidism, there is hypercalcemia and hypophosphatemia. In secondary hyperparathyroidism (due to renal failure), there is hypocalcemia and hyperphosphatemia. Radiographs may show subperiosteal bone resorption (pathognomonic, especially in the phalanges), salt-and-pepper skull, and brown tumors.",
    treatment: "Treatment targets the underlying cause. For primary hyperparathyroidism, the definitive treatment is parathyroidectomy. For secondary hyperparathyroidism, management involves treating the renal disease, using phosphate binders, and administering vitamin D analogs.",
    highYieldNote: "Caused by excess PTH, leading to massive osteoclast-mediated bone resorption, marrow fibrosis, and the formation of 'brown tumors' (masses of osteoclasts, giant cells, and hemosiderin).",
    filters: {
      etiology: ["High PTH", "Parathyroid Adenoma", "Renal Failure"],
      clinical: ["Bone Pain", "Fractures", "Hypercalcemia Symptoms", "Brown Tumor"],
      diagnosis: ["High PTH", "Subperiosteal Resorption", "Salt-and-Pepper Skull"],
      treatment: ["Parathyroidectomy", "Phosphate Binders", "Vitamin D Analogs"]
    }
  },
  {
    id: "msk10",
    name: "Fracture Healing",
    pathogenesis: "Fracture healing is a physiologic process of bone repair that occurs in overlapping stages. 1) Hematoma Formation (first hours-days): The fracture disrupts blood vessels, leading to a hematoma that fills the fracture gap, providing a fibrin mesh scaffold. 2) Soft Callus Formation (days-weeks): Inflammatory cells are replaced by fibroblasts and chondroblasts, which form a fibrocartilaginous 'soft' callus that bridges the fracture ends, providing initial stability. 3) Hard Callus Formation (weeks-months): The soft callus undergoes endochondral ossification, where it is replaced by immature woven bone, forming a 'hard' callus that rigidly immobilizes the fracture. 4) Bone Remodeling (months-years): The hard callus is gradually remodeled by the coordinated action of osteoclasts and osteoblasts, replacing woven bone with mature lamellar bone and restoring the original bone contour.",
    morphology: "Hematoma: Clotted blood. Soft Callus: Fibrocartilage. Hard Callus: Woven bone, visible on x-ray as a fusiform density. Remodeled Bone: Lamellar bone, with restoration of the medullary cavity.",
    clinicalFeatures: "Pain, swelling, deformity, and loss of function at the fracture site. Crepitus may be felt. The goal of treatment (reduction and immobilization) is to align the bone ends to facilitate this natural healing process.",
    diagnosis: "Diagnosis is made by physical examination and confirmed with radiographs (x-rays), which show the fracture line and, over time, the progression of callus formation and healing.",
    treatment: "The principle of fracture management is reduction (aligning the bone fragments) followed by immobilization (using casts, splints, or surgical fixation with plates, screws, or rods) to hold the fragments in place while the body heals the bone.",
    highYieldNote: "The four stages of fracture healing are: 1) Hematoma, 2) Soft Callus (fibrocartilage), 3) Hard Callus (woven bone), and 4) Remodeling (lamellar bone).",
    filters: {
      etiology: ["Trauma", "Pathologic Condition"],
      clinical: ["Pain", "Swelling", "Deformity", "Crepitus"],
      diagnosis: ["Radiograph", "X-ray", "Callus Formation"],
      treatment: ["Reduction", "Immobilization", "Casting", "Surgical Fixation"]
    }
  },
  {
    id: "msk11",
    name: "Complications of Fractures",
    pathogenesis: "Fracture complications arise from inadequate healing or from secondary events related to the injury. Non-union: The fracture fails to heal completely, often due to poor blood supply, excessive motion, or infection, resulting in a fibrous union. Malunion: The fracture heals in a deformed or misaligned position. Osteomyelitis: The bone becomes infected, usually by open fractures or surgical fixation, with S. aureus being the most common pathogen. Fat Embolism Syndrome: Following fractures of long bones (like the femur), fat globules from the bone marrow enter torn veins and embolize to the lungs and other organs, causing a triad of respiratory distress, neurologic symptoms, and a petechial rash.",
    morphology: "Non-union: A fibrous pseudoarthrosis (false joint) may form at the fracture site. Malunion: Healed bone with an angular or rotational deformity. Osteomyelitis: Inflammation, necrosis, and sequestrum (necrotic bone) formation. Fat Embolism: Fat globules seen in pulmonary capillaries and other microvasculature.",
    clinicalFeatures: "Non-union/Malunion: Persistent pain, instability, or visible deformity. Osteomyelitis: Localized pain, fever, and drainage. Fat Embolism Syndrome: Typically occurs 1-3 days after injury with dyspnea, confusion, and a petechial rash on the chest and axillae.",
    diagnosis: "Non-union/Malunion: Persistent fracture line or deformity on serial x-rays. Osteomyelitis: Elevated inflammatory markers (ESR, CRP), positive blood cultures, and imaging (MRI is most sensitive). Fat Embolism: Clinical diagnosis based on the classic triad in the setting of a long bone fracture.",
    treatment: "Non-union: Often requires surgical intervention, such as bone grafting and improved fixation. Malunion: May require corrective osteotomy. Osteomyelitis: Long-term antibiotics and surgical debridement. Fat Embolism: Supportive care, primarily respiratory support.",
    highYieldNote: "Fat Embolism Syndrome is a classic complication of long bone fractures, presenting with the triad of respiratory failure, neurologic symptoms, and a petechial rash.",
    filters: {
      etiology: ["Poor Healing", "Infection", "Misalignment", "Marrow Emboli"],
      clinical: ["Persistent Pain", "Deformity", "Fever", "Respiratory Distress", "Petechial Rash"],
      diagnosis: ["Serial X-rays", "MRI", "Clinical Triad"],
      treatment: ["Bone Grafting", "Antibiotics", "Debridement", "Supportive Care"]
    }
  },  
  {
    id: "msk6",
    name: "Osteoporosis",
    pathogenesis: "Osteoporosis is a metabolic bone disease characterized by reduced bone mass and microarchitectural deterioration, leading to increased skeletal fragility. The core imbalance is an increase in bone resorption by osteoclasts relative to bone formation by osteoblasts. This results from various factors, including postmenopausal estrogen deficiency (which normally inhibits osteoclasts), age-related decreases in osteoblast function, and secondary causes like corticosteroid use, which both decreases bone formation and increases resorption.",
    morphology: "The hallmark is thinning of the bone cortex and a reduction in the number and thickness of trabeculae in cancellous bone. This loss is most prominent in areas with high surface area, such as the vertebral bodies and femoral neck. The remaining bone is histologically normal but quantitatively deficient.",
    clinicalFeatures: "Osteoporosis is often called a 'silent disease' as it is asymptomatic until a fracture occurs. The most common presentations are vertebral compression fractures (leading to loss of height and kyphosis), femoral neck fractures, and distal radius (Colles') fractures. These are often 'fragility fractures,' occurring from a fall from standing height or less.",
    diagnosis: "The gold standard for diagnosis is Dual-Energy X-ray Absorptiometry (DEXA) scan, which measures bone mineral density (BMD). A T-score of -2.5 or lower is diagnostic of osteoporosis. A T-score between -1.0 and -2.5 indicates osteopenia. Lab tests (calcium, phosphate, PTH) are typically normal in primary osteoporosis.",
    treatment: "Management includes lifestyle modifications like weight-bearing exercise and adequate calcium/vitamin D intake. First-line pharmacologic agents are bisphosphonates (e.g., Alendronate, Risedronate), which inhibit osteoclast activity. Other options include denosumab (RANKL inhibitor), teriparatide (recombinant PTH, anabolic), and selective estrogen receptor modulators (SERMs).",
    highYieldNote: "Osteoporosis is characterized by low bone mass with normal bone mineralization, leading to fragility fractures. Serum calcium, phosphate, and PTH levels are typically normal.",
    filters: {
      etiology: ["Estrogen Deficiency", "Aging", "Corticosteroid Use"],
      clinical: ["Fragility Fracture", "Vertebral Compression", "Loss of Height", "Kyphosis"],
      diagnosis: ["DEXA Scan", "T-score ≤ -2.5", "Normal Labs"],
      treatment: ["Bisphosphonates", "Calcium Vitamin D", "Denosumab", "Teriparatide"]
    }
  },
  {
    id: "msk7",
    name: "Osteomalacia & Rickets",
    pathogenesis: "Osteomalacia (in adults) and Rickets (in children) are characterized by defective mineralization of newly formed bone matrix (osteoid). The most common cause is Vitamin D deficiency, which impairs the absorption of dietary calcium and phosphate. The resulting hypocalcemia triggers a secondary hyperparathyroidism, which further depletes phosphate by increasing renal excretion. The lack of mineral (calcium and phosphate) prevents the proper mineralization of osteoid in adults and both bone and growth plate cartilage in children.",
    morphology: "The key histologic feature is an accumulation of unmineralized osteoid, which appears as thickened osteoid seams on bone surfaces. In Rickets, there is also disruption of endochondral ossification at the growth plates, leading to an excess of disorganized, unmineralized cartilage and characteristic skeletal deformities.",
    clinicalFeatures: "In adults (Osteomalacia): Diffuse bone pain, muscle weakness, and increased risk of fracture. In children (Rickets): Skeletal deformities such as bowed legs (genu varum), rachitic rosary (beading at the costochondral junctions), pigeon breast deformity, and craniotabes (softening of skull bones). Delayed fontanelle closure and growth retardation are also common.",
    diagnosis: "Laboratory findings are key: low serum calcium, low serum phosphate, high serum alkaline phosphatase (reflecting osteoblast activity), and high serum parathyroid hormone (PTH). Vitamin D levels (25-hydroxyvitamin D) are low. Radiographs in children show widening and fraying of the growth plates.",
    treatment: "Treatment involves replenishment of Vitamin D and calcium. High-dose Vitamin D (e.g., Ergocalciferol or Cholecalciferol) is administered until levels normalize, followed by a maintenance dose. Calcium supplementation is also provided.",
    highYieldNote: "The core defect is impaired mineralization of osteoid due to Vitamin D deficiency, leading to high PTH, low calcium, and low phosphate.",
    filters: {
      etiology: ["Vitamin D Deficiency", "Low Calcium", "Low Phosphate"],
      clinical: ["Bone Pain", "Bowed Legs", "Rachitic Rosary", "Muscle Weakness"],
      diagnosis: ["Low Vitamin D", "High PTH", "High ALP", "Growth Plate Fraying"],
      treatment: ["Vitamin D Supplement", "Calcium Supplement"]
    }
  },
  {
    id: "msk8",
    name: "Paget Disease of Bone (Osteitis Deformans)",
    pathogenesis: "Paget disease is a chronic disorder of localized, excessive, and disordered bone remodeling. It is thought to be caused by a combination of environmental factors (possibly a slow virus infection like paramyxovirus in genetically susceptible individuals, e.g., with SQSTM1 gene mutations). The disease progresses through three phases: 1) an initial, intense osteolytic phase with frenzied osteoclast activity; 2) a mixed osteoclastic-osteoblastic phase with rapid, disorganized bone formation; and 3) a final, burnt-out osteosclerotic phase where bone formation dominates, resulting in dense, but structurally weak, mosaic-patterned bone.",
    morphology: "The hallmark histologic feature is a 'mosaic' or 'jigsaw puzzle' pattern of lamellar bone, with prominent cement lines that demarcate the haphazardly arranged units of bone. In the lytic phase, numerous, oversized osteoclasts are seen. The final sclerotic bone is enlarged, poorly mineralized, and highly vascular.",
    clinicalFeatures: "Often asymptomatic and discovered incidentally due to elevated serum alkaline phosphatase or on radiographs. When symptomatic, it can cause bone pain, arthritis in adjacent joints, bone deformities (e.g., bowing of the tibia, skull enlargement), and warmth over the affected bone due to hypervascularity. Complications include pathologic fractures, cranial nerve compression (leading to hearing loss), and high-output cardiac failure. There is a small risk (<1%) of malignant transformation to osteosarcoma.",
    diagnosis: "Markedly elevated serum alkaline phosphatase (ALP) with normal serum calcium and phosphate is the classic laboratory finding. Radiographs show characteristic changes, including lytic lesions ('osteoporosis circumscripta' in the skull), cortical thickening, and bone enlargement. A bone scan is the most sensitive test to determine the extent of skeletal involvement.",
    treatment: "Treatment is indicated for symptomatic patients to reduce pain and prevent complications. The primary treatment is with potent bisphosphonates (e.g., Zoledronic acid, Alendronate), which suppress the excessive osteoclast activity.",
    highYieldNote: "Key features are elevated alkaline phosphatase with normal calcium/phosphate, a 'mosaic' pattern of lamellar bone on histology, and a risk of high-output heart failure or secondary osteosarcoma.",
    filters: {
      etiology: ["SQSTM1 Mutation", "Paramyxovirus", "Unknown"],
      clinical: ["Bone Pain", "Elevated ALP", "Hearing Loss", "Bone Deformity"],
      diagnosis: ["High ALP", "Bone Scan", "Radiographs", "Mosaic Pattern Histology"],
      treatment: ["Bisphosphonates", "Zoledronic Acid"]
    }
  },
  {
    id: "msk9",
    name: "Hyperparathyroid Bone Disease (Osteitis Fibrosa Cystica)",
    pathogenesis: "This condition results from excessive levels of parathyroid hormone (PTH), either primary (due to a parathyroid adenoma) or secondary (due to chronic kidney disease or vitamin D deficiency). Persistently high PTH levels lead to uncontrolled osteoclast activation via the RANKL pathway. This causes rampant, generalized bone resorption, which is then followed by a reparative process involving the ingrowth of fibrous tissue and macrophages into the resorption cavities.",
    morphology: "The classic lesion is the 'brown tumor,' which is not a true neoplasm but a localized mass of reactive tissue. Grossly, these are brown, cystic-appearing lesions filled with hemosiderin-laden macrophages (hence the color), giant cells, and fibrovascular stroma. Microscopically, the bone shows increased numbers of osteoclasts boring into trabeculae ('dissecting osteitis'), thinning of cortices, and marrow spaces replaced by fibrous tissue.",
    clinicalFeatures: "Patients present with symptoms of hypercalcemia (in primary hyperparathyroidism) such as 'bones, stones, groans, and psychiatric overtones.' Bone-specific symptoms include bone pain, pathologic fractures, and skeletal deformities. The classic, severe form known as osteitis fibrosa cystica with brown tumors is now rare due to earlier diagnosis of hyperparathyroidism.",
    diagnosis: "Diagnosis is based on laboratory findings of elevated PTH. In primary hyperparathyroidism, there is hypercalcemia and hypophosphatemia. In secondary hyperparathyroidism (due to renal failure), there is hypocalcemia and hyperphosphatemia. Radiographs may show subperiosteal bone resorption (pathognomonic, especially in the phalanges), salt-and-pepper skull, and brown tumors.",
    treatment: "Treatment targets the underlying cause. For primary hyperparathyroidism, the definitive treatment is parathyroidectomy. For secondary hyperparathyroidism, management involves treating the renal disease, using phosphate binders, and administering vitamin D analogs.",
    highYieldNote: "Caused by excess PTH, leading to massive osteoclast-mediated bone resorption, marrow fibrosis, and the formation of 'brown tumors' (masses of osteoclasts, giant cells, and hemosiderin).",
    filters: {
      etiology: ["High PTH", "Parathyroid Adenoma", "Renal Failure"],
      clinical: ["Bone Pain", "Fractures", "Hypercalcemia Symptoms", "Brown Tumor"],
      diagnosis: ["High PTH", "Subperiosteal Resorption", "Salt-and-Pepper Skull"],
      treatment: ["Parathyroidectomy", "Phosphate Binders", "Vitamin D Analogs"]
    }
  },
  {
    id: "msk10",
    name: "Fracture Healing",
    pathogenesis: "Fracture healing is a physiologic process of bone repair that occurs in overlapping stages. 1) Hematoma Formation (first hours-days): The fracture disrupts blood vessels, leading to a hematoma that fills the fracture gap, providing a fibrin mesh scaffold. 2) Soft Callus Formation (days-weeks): Inflammatory cells are replaced by fibroblasts and chondroblasts, which form a fibrocartilaginous 'soft' callus that bridges the fracture ends, providing initial stability. 3) Hard Callus Formation (weeks-months): The soft callus undergoes endochondral ossification, where it is replaced by immature woven bone, forming a 'hard' callus that rigidly immobilizes the fracture. 4) Bone Remodeling (months-years): The hard callus is gradually remodeled by the coordinated action of osteoclasts and osteoblasts, replacing woven bone with mature lamellar bone and restoring the original bone contour.",
    morphology: "Hematoma: Clotted blood. Soft Callus: Fibrocartilage. Hard Callus: Woven bone, visible on x-ray as a fusiform density. Remodeled Bone: Lamellar bone, with restoration of the medullary cavity.",
    clinicalFeatures: "Pain, swelling, deformity, and loss of function at the fracture site. Crepitus may be felt. The goal of treatment (reduction and immobilization) is to align the bone ends to facilitate this natural healing process.",
    diagnosis: "Diagnosis is made by physical examination and confirmed with radiographs (x-rays), which show the fracture line and, over time, the progression of callus formation and healing.",
    treatment: "The principle of fracture management is reduction (aligning the bone fragments) followed by immobilization (using casts, splints, or surgical fixation with plates, screws, or rods) to hold the fragments in place while the body heals the bone.",
    highYieldNote: "The four stages of fracture healing are: 1) Hematoma, 2) Soft Callus (fibrocartilage), 3) Hard Callus (woven bone), and 4) Remodeling (lamellar bone).",
    filters: {
      etiology: ["Trauma", "Pathologic Condition"],
      clinical: ["Pain", "Swelling", "Deformity", "Crepitus"],
      diagnosis: ["Radiograph", "X-ray", "Callus Formation"],
      treatment: ["Reduction", "Immobilization", "Casting", "Surgical Fixation"]
    }
  },
  {
    id: "msk11",
    name: "Complications of Fractures",
    pathogenesis: "Fracture complications arise from inadequate healing or from secondary events related to the injury. Non-union: The fracture fails to heal completely, often due to poor blood supply, excessive motion, or infection, resulting in a fibrous union. Malunion: The fracture heals in a deformed or misaligned position. Osteomyelitis: The bone becomes infected, usually by open fractures or surgical fixation, with S. aureus being the most common pathogen. Fat Embolism Syndrome: Following fractures of long bones (like the femur), fat globules from the bone marrow enter torn veins and embolize to the lungs and other organs, causing a triad of respiratory distress, neurologic symptoms, and a petechial rash.",
    morphology: "Non-union: A fibrous pseudoarthrosis (false joint) may form at the fracture site. Malunion: Healed bone with an angular or rotational deformity. Osteomyelitis: Inflammation, necrosis, and sequestrum (necrotic bone) formation. Fat Embolism: Fat globules seen in pulmonary capillaries and other microvasculature.",
    clinicalFeatures: "Non-union/Malunion: Persistent pain, instability, or visible deformity. Osteomyelitis: Localized pain, fever, and drainage. Fat Embolism Syndrome: Typically occurs 1-3 days after injury with dyspnea, confusion, and a petechial rash on the chest and axillae.",
    diagnosis: "Non-union/Malunion: Persistent fracture line or deformity on serial x-rays. Osteomyelitis: Elevated inflammatory markers (ESR, CRP), positive blood cultures, and imaging (MRI is most sensitive). Fat Embolism: Clinical diagnosis based on the classic triad in the setting of a long bone fracture.",
    treatment: "Non-union: Often requires surgical intervention, such as bone grafting and improved fixation. Malunion: May require corrective osteotomy. Osteomyelitis: Long-term antibiotics and surgical debridement. Fat Embolism: Supportive care, primarily respiratory support.",
    highYieldNote: "Fat Embolism Syndrome is a classic complication of long bone fractures, presenting with the triad of respiratory failure, neurologic symptoms, and a petechial rash.",
    filters: {
      etiology: ["Poor Healing", "Infection", "Misalignment", "Marrow Emboli"],
      clinical: ["Persistent Pain", "Deformity", "Fever", "Respiratory Distress", "Petechial Rash"],
      diagnosis: ["Serial X-rays", "MRI", "Clinical Triad"],
      treatment: ["Bone Grafting", "Antibiotics", "Debridement", "Supportive Care"]
    }
  },
    {
    id: "msk12",
    name: "Pyogenic Osteomyelitis",
    pathogenesis: "Pyogenic osteomyelitis is an infection of the bone, most commonly caused by bacteria. Staphylococcus aureus is the culprit in 80-90% of cases. Bacteria can reach the bone via three routes: 1) Hematogenous spread (most common in children, affecting the metaphysis of long bones), 2) Contiguous spread from an adjacent infection (e.g., diabetic foot ulcer), or 3) Direct implantation from trauma or surgery. Once in the bone, the bacteria proliferate, inducing an acute inflammatory response and causing necrosis. Pus formation increases intramedullary pressure, compromising blood supply and leading to further ischemic necrosis. This results in a fragment of dead bone called a sequestrum, which can be surrounded by a reactive shell of new bone called an involucrum.",
    morphology: "Acute: Neutrophilic infiltrate, pus, and necrotic bone. Chronic: The hallmark is the presence of a sequestrum (necrotic bone fragment) within a cavity, surrounded by an involucrum (sclerotic new bone). Sinus tracts may form, draining pus to the skin surface.",
    clinicalFeatures: "Acute: Abrupt onset of high fever, chills, malaise, and intense, localized bone pain. There may be swelling, erythema, and warmth over the affected area. Chronic: May present with recurrent pain, persistent drainage from a sinus tract, and low-grade fever.",
    diagnosis: "Elevated white blood cell count (WBC), Erythrocyte Sedimentation Rate (ESR), and C-reactive protein (CRP). Blood cultures are often positive. Radiographs may be normal initially but later show soft tissue swelling, periosteal reaction, and lytic areas. MRI is the most sensitive imaging modality for early detection. Bone biopsy for culture and histology is the definitive diagnostic test.",
    treatment: "Requires a combination of long-term intravenous antibiotics (typically for 4-6 weeks) and surgical debridement to remove all necrotic tissue, including the sequestrum. The choice of antibiotic is guided by culture results.",
    highYieldNote: "Staphylococcus aureus is the most common cause. The hallmark of chronic osteomyelitis is the presence of a sequestrum (dead bone) surrounded by an involucrum (new bone).",
    filters: {
      etiology: ["Staphylococcus aureus", "Hematogenous Spread", "Contiguous Spread"],
      clinical: ["Localized Bone Pain", "Fever", "Sinus Tract", "Malaise"],
      diagnosis: ["High ESR CRP", "MRI", "Bone Biopsy", "Sequestrum"],
      treatment: ["IV Antibiotics", "Surgical Debridement"]
    }
  },
  {
    id: "msk13",
    name: "Tuberculous Osteomyelitis (Pott's Disease)",
    pathogenesis: "Tuberculous osteomyelitis is caused by the hematogenous spread of Mycobacterium tuberculosis from a primary site of infection, usually the lungs. The bacteria have a predilection for the thoracic and lumbar spine. The infection typically starts in the anterior part of a vertebral body, then spreads under the anterior longitudinal ligament to adjacent vertebrae. It causes caseating granulomatous inflammation, leading to bone destruction, vertebral collapse, and potential extension into the surrounding soft tissues to form a 'cold abscess' (an abscess without acute inflammation).",
    morphology: "The characteristic lesion is a caseating granuloma with central necrosis, epithelioid macrophages, Langhans giant cells, and a surrounding rim of lymphocytes. Bone destruction and necrosis are prominent. In the spine (Pott's disease), this leads to vertebral collapse and anterior angulation (kyphosis).",
    clinicalFeatures: "Insidious onset of localized back pain, low-grade fever, night sweats, and weight loss. Spinal involvement (Pott's disease) can lead to a sharp posterior angulation of the spine (gibbus deformity), and neurologic deficits from spinal cord compression. A 'cold abscess' may track along tissue planes to present as a mass (e.g., psoas abscess).",
    diagnosis: "Imaging (MRI) is crucial to show bone destruction, vertebral collapse, and associated soft tissue abscesses. Diagnosis is confirmed by identifying acid-fast bacilli on a smear or by culturing M. tuberculosis from a biopsy of the affected bone or abscess. A positive PPD or IGRA test supports the diagnosis.",
    treatment: "Treatment requires long-term multi-drug antituberculous therapy (e.g., RIPE: Rifampin, Isoniazid, Pyrazinamide, Ethambutol) for 9-12 months. Surgical intervention may be necessary for spinal decompression, drainage of abscesses, or stabilization of the spine.",
    highYieldNote: "Tuberculous osteomyelitis most commonly affects the thoracic and lumbar spine (Pott's disease), causing vertebral destruction, kyphosis, and potential spinal cord compression.",
    filters: {
      etiology: ["Mycobacterium tuberculosis", "Hematogenous Spread"],
      clinical: ["Back Pain", "Night Sweats", "Kyphosis", "Psoas Abscess", "Neurologic Deficits"],
      diagnosis: ["MRI", "Acid-Fast Bacilli", "Caseating Granuloma", "Biopsy Culture"],
      treatment: ["Antituberculous Therapy", "RIPE", "Surgical Decompression"]
    }
  },
  {
    id: "msk14",
    name: "Avascular Necrosis (Osteonecrosis)",
    pathogenesis: "Avascular necrosis (AVN) is the ischemic death of bone and bone marrow components due to a compromised blood supply. The most common sites are those with tenuous vascular supplies, such as the femoral head, scaphoid bone, and humeral head. Causes can be traumatic (fracture of the femoral neck or scaphoid) or non-traumatic. Non-traumatic causes include corticosteroid use (most common), alcoholism, sickle cell disease (due to sludging of sickled cells), and Caisson disease ('the bends,' where nitrogen bubbles obstruct vessels). The ischemic injury leads to the death of osteocytes, followed by a repair process where new bone is laid down on top of the dead trabeculae.",
    morphology: "Grossly, the necrotic area appears as a wedge-shaped, subchondral infarct that is yellow and opaque. Microscopically, the hallmark is dead bone characterized by empty lacunae (loss of osteocytes), surrounded by areas of fat necrosis. Over time, creeping substitution occurs, where new bone is formed over the dead trabeculae. The overlying articular cartilage remains viable as it is nourished by synovial fluid.",
    clinicalFeatures: "Initially asymptomatic. The first symptom is typically pain related to activity, which progresses to pain at rest. If the subchondral bone collapses, it leads to a sudden increase in pain, joint dysfunction, and secondary osteoarthritis. This is common in the hip.",
    diagnosis: "Radiographs may be normal in the early stages. Later, they can show increased density, a subchondral crescent sign (fracture line beneath the articular surface), and eventual collapse of the femoral head. MRI is the most sensitive imaging modality for detecting early AVN before changes are visible on x-ray.",
    treatment: "Early-stage (pre-collapse) treatment may involve core decompression to relieve pressure and improve blood flow. For advanced disease with collapse of the femoral head, the definitive treatment is total hip arthroplasty (joint replacement).",
    highYieldNote: "AVN is ischemic death of bone, most commonly affecting the femoral head. Corticosteroid use is the most common non-traumatic cause. MRI is the most sensitive diagnostic tool.",
    filters: {
      etiology: ["Corticosteroids", "Trauma", "Alcoholism", "Sickle Cell Disease"],
      clinical: ["Hip Pain", "Activity-Related Pain", "Joint Dysfunction"],
      diagnosis: ["MRI", "Crescent Sign", "Radiographs"],
      treatment: ["Core Decompression", "Total Hip Arthroplasty"]
    }
  },
  {
    id: "msk15",
    name: "Osteochondroma",
    pathogenesis: "Osteochondroma is the most common benign bone tumor. It is not a true neoplasm but rather a developmental anomaly where a portion of the growth plate cartilage grows sideways, forming a cartilage-capped bony projection (exostosis) on the external surface of a bone. It arises from the metaphysis of long bones, particularly around the knee.",
    morphology: "Grossly, it is a mushroom-shaped bony stalk with a cap of hyaline cartilage that is typically less than 2 cm thick. The cortex and medullary cavity of the osteochondroma are continuous with those of the underlying bone, which is a pathognomonic feature.",
    clinicalFeatures: "Usually discovered in late adolescence or early adulthood. Often asymptomatic. May present as a slow-growing, painless mass. Symptoms can arise from irritation of overlying nerves or tendons, or if the stalk fractures. Multiple osteochondromas can occur in an autosomal dominant syndrome (Multiple Hereditary Exostosis). There is a very small (<1%) risk of malignant transformation of the cartilage cap into a chondrosarcoma, which should be suspected if the cap grows rapidly or becomes painful in an adult.",
    diagnosis: "Diagnosis is made by radiographs, which show a bony projection with a cortex and medulla that are continuous with the host bone. The cartilage cap is not visible on x-ray but can be measured with MRI or CT.",
    treatment: "Asymptomatic lesions are observed. Surgical excision is performed for symptomatic lesions or if there is suspicion of malignant transformation (e.g., a cartilage cap thicker than 2 cm in an adult).",
    highYieldNote: "The most common benign bone tumor, characterized by a cartilage-capped bony projection where the cortex and medulla are continuous with the host bone.",
    filters: {
      etiology: ["Developmental Anomaly", "Exostosis"],
      clinical: ["Painless Mass", "Knee Region", "Asymptomatic"],
      diagnosis: ["Radiograph", "Continuous Cortex", "Cartilage Cap"],
      treatment: ["Observation", "Surgical Excision"]
    }
  },
  {
    id: "msk16",
    name: "Enchondroma",
    pathogenesis: "An enchondroma is a benign tumor composed of mature hyaline cartilage that develops within the medullary cavity of a bone (intramedullary). It is thought to arise from rests of growth plate cartilage that fail to ossify. They are most commonly found in the small bones of the hands and feet (phalanges, metacarpals).",
    morphology: "Grossly, the lesions are well-circumscribed, gray-blue, and translucent nodules of cartilage. Microscopically, they consist of mature hyaline cartilage with benign-appearing chondrocytes in lacunae. In syndromes like Ollier disease (multiple enchondromas) or Maffucci syndrome (enchondromas + soft tissue hemangiomas), the cartilage may appear more cellular and atypical, increasing the risk of malignant transformation.",
    clinicalFeatures: "Most are asymptomatic and discovered incidentally on x-rays. They can present with a pathologic fracture or, less commonly, pain and swelling. The presence of multiple enchondromas (Ollier disease) or enchondromas with hemangiomas (Maffucci syndrome) carries a significantly higher risk of transformation to chondrosarcoma.",
    diagnosis: "Radiographs show a well-defined, lytic lesion in the medulla with central, punctate, or 'O-ring' calcifications. In the hands and feet, they cause endosteal scalloping and cortical expansion.",
    treatment: "Asymptomatic lesions are typically observed with serial x-rays. Symptomatic lesions or those with aggressive features on imaging are treated with curettage and bone grafting.",
    highYieldNote: "A benign intramedullary cartilage tumor, most common in the small bones of the hands and feet, showing 'O-ring' calcifications on x-ray.",
    filters: {
      etiology: ["Cartilage Rest", "Benign Tumor"],
      clinical: ["Asymptomatic", "Pathologic Fracture", "Hand/Foot Lesion"],
      diagnosis: ["Radiograph", "O-ring Calcification", "Lytic Lesion"],
      treatment: ["Observation", "Curettage"]
    }
  },
  {
    id: "msk17",
    name: "Osteoid Osteoma",
    pathogenesis: "An osteoid osteoma is a small, benign bone-forming tumor. It is characterized by the production of high levels of prostaglandins (specifically PGE2) by the tumor cells, which accounts for the classic clinical presentation. The tumor consists of a central, highly vascularized core of interconnected trabeculae of woven bone (the 'nidus'), surrounded by a thick rim of reactive sclerotic bone.",
    morphology: "The key feature is the nidus, which is a round, well-demarcated lesion, typically less than 1.5 cm in diameter. Microscopically, the nidus is composed of haphazardly arranged trabeculae of woven bone rimmed by prominent osteoblasts, set in a loose, vascular connective tissue stroma. This is surrounded by a zone of dense, reactive cortical bone.",
    clinicalFeatures: "Typically occurs in adolescents and young adults (males > females). The classic presentation is severe, nocturnal bone pain that is dramatically relieved by NSAIDs (like aspirin), which block prostaglandin synthesis. It most commonly affects the cortex of long bones, such as the femur and tibia.",
    diagnosis: "Radiographs show a small, round lucency (the nidus) with a thick rim of surrounding sclerotic bone. A CT scan is the best imaging modality to visualize the small nidus.",
    treatment: "Historically, treatment was surgical excision. The current standard of care is minimally invasive radiofrequency ablation (RFA), which uses heat to destroy the nidus, providing immediate pain relief.",
    highYieldNote: "Presents with nocturnal bone pain that is characteristically relieved by aspirin/NSAIDs, due to prostaglandin production by the small (<1.5 cm) nidus.",
    filters: {
      etiology: ["Benign Tumor", "Prostaglandin Production"],
      clinical: ["Nocturnal Pain", "NSAID Relief", "Adolescent Male"],
      diagnosis: ["CT Scan", "Nidus", "Reactive Sclerosis"],
      treatment: ["Radiofrequency Ablation", "Surgical Excision"]
    }
  },
  {
    id: "msk18",
    name: "Osteoblastoma",
    pathogenesis: "An osteoblastoma is a benign bone-forming tumor that is histologically identical to an osteoid osteoma. However, it is distinguished by its larger size (greater than 2 cm) and its clinical behavior. It does not induce the same degree of reactive bone sclerosis and does not produce prostaglandins as intensely, so the pain is different.",
    morphology: "Microscopically, it is identical to an osteoid osteoma, showing interconnected trabeculae of woven bone rimmed by osteoblasts. Grossly, the lesion is larger than 2 cm and lacks the significant surrounding reactive sclerosis seen in osteoid osteoma.",
    clinicalFeatures: "Presents with a dull, achy pain that is not typically nocturnal and is not reliably relieved by NSAIDs. It most commonly affects the posterior elements (lamina, pedicles) of the spine. When in the spine, it can cause painful scoliosis or neurologic symptoms from nerve root or spinal cord compression.",
    diagnosis: "Radiographs and CT show a well-defined lytic or mixed lytic-sclerotic lesion larger than 2 cm, often with a thin sclerotic rim. Biopsy is required to confirm the diagnosis and differentiate it from more aggressive tumors.",
    treatment: "Treatment is typically surgical, involving curettage or complete excision. Unlike osteoid osteoma, it has a higher rate of local recurrence if not completely removed. Some aggressive variants exist that can be locally destructive.",
    highYieldNote: "Essentially a large (>2 cm) osteoid osteoma, most commonly found in the posterior spine, with pain that is NOT relieved by NSAIDs.",
    filters: {
      etiology: ["Benign Tumor", "Bone-Forming"],
      clinical: ["Dull Pain", "Spine Lesion", "Scoliosis", "No NSAID Relief"],
      diagnosis: ["Large Lesion >2cm", "CT Scan", "Biopsy"],
      treatment: ["Surgical Curettage", "Excision"]
    }
  },
  {
    id: "msk19",
    name: "Giant Cell Tumor of Bone",
    pathogenesis: "Giant Cell Tumor (GCT) is a locally aggressive neoplasm that arises in the epiphysis of long bones, typically after the growth plates have closed. The tumor is composed of two main cell types: 1) numerous, large osteoclast-like giant cells (which are reactive and non-neoplastic) and 2) a background of neoplastic mononuclear stromal cells. The stromal cells express high levels of RANKL (Receptor Activator of Nuclear Factor kappa-B Ligand), which drives the recruitment and fusion of precursors into the characteristic osteoclast-like giant cells. These giant cells are responsible for the bone destruction.",
    morphology: "Grossly, the tumor is a large, red-brown mass with cystic and hemorrhagic changes. It destroys the epiphysis and often extends to the subchondral bone plate. Microscopically, it is characterized by a sea of multinucleated, osteoclast-like giant cells evenly distributed among a background of plump, mononuclear stromal cells.",
    clinicalFeatures: "Occurs in young adults (20s-40s). Presents with pain, swelling, and limited range of motion in the adjacent joint, mimicking arthritis. It most commonly affects the distal femur and proximal tibia (around the knee). Pathologic fractures can occur. While considered benign, it is locally aggressive, has a high recurrence rate, and can rarely metastasize to the lungs.",
    diagnosis: "Radiographs show a large, expansile, purely lytic ('soap bubble') lesion in the epiphysis of a skeletally mature long bone that abuts the articular surface. Biopsy confirms the diagnosis.",
    treatment: "Standard treatment is thorough curettage. To reduce the high recurrence rate, adjuvant therapies like phenol or liquid nitrogen are often used in the cavity. Denosumab, a monoclonal antibody against RANKL, is effective in shrinking the tumor and is used for unresectable or recurrent cases.",
    highYieldNote: "A locally aggressive tumor in the epiphysis of long bones (around the knee) in young adults, characterized by a 'soap bubble' appearance on x-ray and numerous osteoclast-like giant cells.",
    filters: {
      etiology: ["Neoplastic Stromal Cells", "RANKL Expression"],
      clinical: ["Knee Pain", "Arthritis-like Symptoms", "Young Adult"],
      diagnosis: ["Epiphyseal Lesion", "Soap Bubble X-ray", "Biopsy"],
      treatment: ["Curettage", "Denosumab"]
    }
  },
  {
    id: "msk20",
    name: "Chondroblastoma",
    pathogenesis: "Chondroblastoma is a rare, benign but sometimes locally aggressive cartilaginous tumor that characteristically arises in the epiphysis of long bones in skeletally immature patients (adolescents). It is composed of sheets of chondroblasts, which are primitive cartilage-producing cells.",
    morphology: "Grossly, it is a well-circumscribed, granular, gray-pink lesion. Microscopically, it is highly cellular, composed of compact sheets of polygonal chondroblasts with well-defined cell borders, coffee-bean shaped nuclei, and eosinophilic cytoplasm. Scattered osteoclast-like giant cells are common. A pathognomonic feature is the presence of 'chicken-wire' calcification, which is a network of calcification surrounding individual tumor cells.",
    clinicalFeatures: "Occurs almost exclusively in adolescents (10-25 years), before the growth plates close. Presents with chronic, localized pain in the joint adjacent to the affected epiphysis. The most common locations are the proximal humerus, proximal tibia, and distal femur. Joint stiffness and swelling may be present.",
    diagnosis: "Radiographs show a well-defined, lytic lesion located in the epiphysis, often with a thin sclerotic rim. It may contain fine, stippled calcifications. MRI is excellent for showing the lesion and associated bone marrow edema. Biopsy is required for definitive diagnosis.",
    treatment: "Treatment is surgical curettage and bone grafting. Recurrence is possible but uncommon. It is generally considered a benign tumor with a good prognosis.",
    highYieldNote: "A rare benign cartilage tumor of the epiphysis in adolescents, characterized histologically by sheets of chondroblasts and 'chicken-wire' calcification.",
    filters: {
      etiology: ["Benign Cartilage Tumor", "Chondroblasts"],
      clinical: ["Epiphyseal Pain", "Adolescent", "Joint Pain"],
      diagnosis: ["Epiphyseal Lytic Lesion", "Chicken-Wire Calcification", "Biopsy"],
      treatment: ["Curettage", "Bone Grafting"]
    }
  },
  {
    id: "msk21",
    name: "Osteosarcoma",
    pathogenesis: "Osteosarcoma is the most common primary malignant tumor of bone. It is a bone-producing mesenchymal neoplasm where the malignant cells (osteoblasts) produce osteoid (unmineralized bone) or immature bone. Most cases are primary (conventional) and occur in adolescents during their growth spurt, suggesting a link to rapid bone proliferation. It has a bimodal age distribution, with a primary peak in adolescence (10-20 years) and a smaller secondary peak in the elderly, often arising from pre-existing conditions like Paget disease or radiation exposure.",
    morphology: "Grossly, it is a large, destructive, gritty, gray-white tumor that arises in the metaphysis of long bones, most commonly around the knee (distal femur or proximal tibia). It frequently breaks through the cortex, lifts the periosteum (forming a Codman's triangle), and invades surrounding soft tissues. Microscopically, the hallmark is the direct production of pink, lace-like osteoid by malignant, pleomorphic tumor cells.",
    clinicalFeatures: "Presents as a progressively painful, enlarging mass. Pathologic fractures can occur. It is a highly aggressive tumor that metastasizes early, most commonly to the lungs via the bloodstream.",
    diagnosis: "Radiographs show a large, destructive lesion in the metaphysis with mixed lytic and blastic features. A 'sunburst' pattern of periosteal reaction (due to radiating spicules of tumor bone) and a Codman's triangle (periosteal elevation) are classic findings. Biopsy is mandatory to confirm the diagnosis and shows malignant cells producing osteoid.",
    treatment: "Current standard of care is multi-agent neoadjuvant chemotherapy (pre-operative) followed by limb-sparing surgical resection, and then adjuvant chemotherapy (post-operative). This approach has dramatically improved survival rates from <20% to 60-70%.",
    highYieldNote: "The most common primary malignant bone tumor, occurring in the metaphysis of long bones in adolescents, characterized by the production of osteoid by malignant cells and a 'sunburst' pattern on x-ray.",
    filters: {
      etiology: ["Malignant Osteoblasts", "Genetic Factors (RB, p53)"],
      clinical: ["Bone Pain", "Enlarging Mass", "Adolescent", "Knee Region"],
      diagnosis: ["Sunburst Pattern", "Codman's Triangle", "Osteoid Production", "Biopsy"],
      treatment: ["Chemotherapy", "Limb-Sparing Surgery"]
    }
  },
  {
    id: "msk22",
    name: "Chondrosarcoma",
    pathogenesis: "Chondrosarcoma is a malignant tumor of cartilage-producing cells. It can be primary (arising de novo) or secondary (arising from a pre-existing benign cartilage tumor like an enchondroma or osteochondroma). It is a tumor of adulthood and old age, most commonly affecting the central skeleton (pelvis, shoulder, ribs). The tumor's grade (from 1 to 3) is the most important prognostic factor and is based on cellularity, nuclear atypia, and mitotic activity.",
    morphology: "Grossly, the tumor is a large, bulky mass composed of nodules of glistening, gray-white, translucent cartilage. It often shows areas of necrosis and cystic change. Microscopically, the key is identifying malignant chondrocytes. Unlike benign enchondromas, chondrosarcomas show increased cellularity, pleomorphism, and infiltration of the surrounding bone marrow spaces ('permeation').",
    clinicalFeatures: "Presents as a painful, progressively enlarging mass in an adult. Tumors arising in the pelvis can grow to a very large size before being detected. Unlike osteosarcoma, it tends to be slow-growing and metastasizes late, primarily to the lungs.",
    diagnosis: "Radiographs show a large, lytic lesion with characteristic 'endosteal scalloping' and scattered 'popcorn' or ring-and-arc calcifications. Differentiating a low-grade chondrosarcoma from a benign enchondroma can be very difficult on both imaging and biopsy, often relying on clinical context (pain in an adult) and evidence of aggressive growth.",
    treatment: "Chondrosarcomas are notoriously resistant to chemotherapy and radiation. The mainstay of treatment is wide surgical excision. The prognosis is directly related to the histologic grade and the adequacy of the surgical resection.",
    highYieldNote: "A malignant cartilage-producing tumor in adults, commonly in the central skeleton (pelvis), that is treated with wide surgical excision as it is chemo- and radio-resistant.",
    filters: {
      etiology: ["Malignant Chondrocytes", "Secondary to Benign Tumor"],
      clinical: ["Painful Mass", "Adult", "Pelvis/Shoulder"],
      diagnosis: ["Endosteal Scalloping", "Ring-and-Arc Calcification", "Biopsy"],
      treatment: ["Wide Surgical Excision"]
    }
  },
  {
    id: "msk23",
    name: "Ewing Sarcoma / PNET",
    pathogenesis: "Ewing Sarcoma is a highly malignant, small round blue cell tumor of bone and soft tissue. It is defined by a characteristic chromosomal translocation, most commonly t(11;22), which fuses the EWS gene on chromosome 22 with the FLI1 gene on chromosome 11. The resulting EWS-FLI1 fusion protein is an aberrant transcription factor that drives oncogenesis. It is the second most common bone sarcoma in children and young adults, after osteosarcoma.",
    morphology: "Arises in the diaphysis (shaft) of long bones, such as the femur, and also in flat bones like the pelvis. Grossly, it is a soft, tan-white tumor that invades the cortex and forms a large soft tissue mass. Microscopically, it is composed of uniform, small, round, blue cells with scant cytoplasm, resembling lymphocytes. The cells contain glycogen, which is positive with a PAS stain.",
    clinicalFeatures: "Presents with a painful, warm, swollen mass, often accompanied by systemic symptoms like fever, anemia, and elevated ESR, mimicking an infection (osteomyelitis). It is an aggressive tumor with a high propensity for early metastasis, particularly to the lungs, other bones, and bone marrow.",
    diagnosis: "Radiographs show a destructive lytic lesion in the diaphysis with a characteristic 'onion-skin' periosteal reaction, caused by reactive bone forming in concentric layers. Biopsy shows small round blue cells. The diagnosis is confirmed by demonstrating the t(11;22) translocation via FISH or RT-PCR.",
    treatment: "Treatment involves a combination of multi-agent chemotherapy, surgery, and/or radiation. With this aggressive multimodal approach, the 5-year survival rate has improved to approximately 75% for patients with localized disease.",
    highYieldNote: "A small round blue cell tumor of the diaphysis in children, associated with the t(11;22) translocation and an 'onion-skin' periosteal reaction on x-ray.",
    filters: {
      etiology: ["t(11;22) Translocation", "EWS-FLI1 Fusion Gene"],
      clinical: ["Painful Mass", "Fever", "Mimics Infection", "Child/Adolescent"],
      diagnosis: ["Onion-Skin Reaction", "Diaphyseal Lesion", "Small Round Blue Cells", "FISH"],
      treatment: ["Chemotherapy", "Surgery", "Radiation"]
    }
  },
  {
    id: "msk24",
    name: "Malignant Giant Cell Tumor",
    pathogenesis: "Malignant Giant Cell Tumor (MGCT) is a rare and aggressive sarcoma that can arise in one of two ways: 1) Primary MGCT, which is a high-grade sarcoma that contains benign osteoclast-like giant cells from the outset, or 2) Secondary MGCT, which is a sarcoma that develops at the site of a previously treated, conventional (benign) Giant Cell Tumor, often many years later and sometimes following radiation therapy.",
    morphology: "The tumor is a high-grade sarcoma, most often resembling a fibrosarcoma or an osteosarcoma, but it is interspersed with the characteristic benign, multinucleated osteoclast-like giant cells that are seen in conventional GCT. The key is that the mononuclear stromal component is overtly malignant and pleomorphic, unlike in a conventional GCT.",
    clinicalFeatures: "Patients are typically older than those with conventional GCT. They present with a rapidly enlarging, painful mass at the site of a previous GCT or as a de novo tumor. The behavior is that of a high-grade sarcoma, with a high risk of local recurrence and distant metastasis, primarily to the lungs.",
    diagnosis: "Imaging shows a large, destructive mass with aggressive features (cortical destruction, soft tissue extension) in the epiphysis of a long bone. Biopsy is essential to identify the frankly malignant stromal cells in addition to the giant cells, distinguishing it from a conventional GCT.",
    treatment: "Treatment follows the protocols for other high-grade sarcomas. It involves wide surgical resection and often includes chemotherapy. The prognosis is generally poor, significantly worse than for conventional GCT.",
    highYieldNote: "A high-grade sarcoma (often fibrosarcoma or osteosarcoma) that contains benign osteoclast-like giant cells, arising either de novo or from a pre-existing conventional GCT.",
    filters: {
      etiology: ["High-Grade Sarcoma", "Secondary to GCT"],
      clinical: ["Rapidly Enlarging Mass", "Pain", "Older Adult"],
      diagnosis: ["Aggressive Lesion", "Malignant Stroma", "Biopsy"],
      treatment: ["Wide Surgical Excision", "Chemotherapy"]
    }
  },
  {
    id: "msk25",
    name: "Unicameral (Simple) Bone Cyst",
    pathogenesis: "A unicameral bone cyst (UBC) is a common, benign, fluid-filled cavity within a bone. It is not a true neoplasm but a tumor-like lesion. The exact cause is unknown, but it is thought to be related to a localized disturbance in bone growth or venous obstruction that leads to the accumulation of serous fluid within the medullary cavity.",
    morphology: "It is a single (unicameral) cavity lined by a thin fibrous membrane and filled with clear, straw-colored fluid. It is typically located in the metaphysis of long bones, immediately adjacent to the growth plate. The most common sites are the proximal humerus and proximal femur.",
    clinicalFeatures: "Most common in children and adolescents (5-15 years). Usually asymptomatic until a pathologic fracture occurs, which is the most common presentation. As the bone grows, the cyst appears to 'migrate' down the diaphysis away from the growth plate. A 'fallen leaf' sign on an x-ray, where a fragment of fractured cortical bone has fallen to the bottom of the fluid-filled cyst, is pathognomonic.",
    diagnosis: "Radiographs show a well-defined, central, lytic lesion in the metaphysis with thinning of the cortex. It is typically wider at the metaphyseal end. The 'fallen leaf' sign, if present, confirms the diagnosis. Aspiration of the cyst yields clear yellow fluid.",
    treatment: "Many cysts, especially if asymptomatic, can be observed and may heal spontaneously after a fracture. For active or symptomatic cysts, treatment often involves aspiration of the fluid followed by injection of corticosteroids (methylprednisolone) into the cyst cavity to promote healing. Curettage and bone grafting may be required for persistent or large cysts.",
    highYieldNote: "A fluid-filled metaphyseal cyst in a child, most commonly in the proximal humerus, that often presents with a pathologic fracture. The 'fallen leaf' sign is pathognomonic.",
    filters: {
      etiology: ["Tumor-like Lesion", "Venous Obstruction"],
      clinical: ["Pathologic Fracture", "Asymptomatic", "Child/Adolescent"],
      diagnosis: ["Metaphyseal Lytic Lesion", "Fallen Leaf Sign", "Radiograph"],
      treatment: ["Observation", "Steroid Injection", "Curettage"]
    }
  },
  {
    id: "msk26",
    name: "Aneurysmal Bone Cyst",
    pathogenesis: "An aneurysmal bone cyst (ABC) is a benign but rapidly expanding, blood-filled cystic lesion of bone. Despite its name, it is not a true cyst (lacks an epithelial lining) nor an aneurysm. It is a true neoplasm characterized by a specific chromosomal translocation involving the USP6 gene, which leads to upregulation of matrix metalloproteinases that destroy the bone and create the blood-filled spaces. About 30% are secondary, arising in a pre-existing bone lesion.",
    morphology: "Grossly, it is a multi-loculated, blood-filled cystic mass with a 'blood-soaked sponge' appearance. Microscopically, it consists of multiple blood-filled spaces separated by fibrous septa. The septa contain bland fibroblasts, inflammatory cells, and scattered osteoclast-like giant cells.",
    clinicalFeatures: "Typically occurs in adolescents and young adults (<20 years). Presents with the rapid onset of pain and swelling. It causes eccentric, expansile ballooning of the bone. Most common in the metaphysis of long bones and the posterior elements of the spine.",
    diagnosis: "Radiographs show a characteristic eccentric, expansile, lytic lesion with a thin shell of reactive bone. CT and MRI are excellent for showing the multiple fluid-fluid levels within the cystic spaces, which is a highly characteristic feature resulting from sedimentation of red blood cells.",
    treatment: "Treatment is typically surgical curettage and bone grafting. Due to its vascularity, pre-operative embolization may be used to reduce bleeding. Recurrence is common. Denosumab or sclerotherapy can be used for difficult-to-access lesions.",
    highYieldNote: "A rapidly expanding, blood-filled neoplasm in adolescents, characterized by an eccentric, expansile lytic lesion on x-ray and fluid-fluid levels on MRI.",
    filters: {
      etiology: ["USP6 Gene Rearrangement", "Neoplasm"],
      clinical: ["Rapid Pain/Swelling", "Adolescent", "Expansile Lesion"],
      diagnosis: ["Fluid-Fluid Levels on MRI", "Expansile Lytic Lesion", "Biopsy"],
      treatment: ["Curettage", "Embolization", "Sclerotherapy"]
    }
  },
  {
    id: "msk27",
    name: "Non-Ossifying Fibroma (Fibrous Cortical Defect)",
    pathogenesis: "Non-ossifying fibroma (NOF) and fibrous cortical defect (FCD) are identical, extremely common benign developmental defects, not true neoplasms. They are thought to arise from a focal error in periosteal ossification, leading to the proliferation of benign fibrous tissue instead of bone. FCD refers to smaller (<2 cm) lesions confined to the cortex, while NOF refers to larger lesions extending into the medulla. They are found in up to 50% of children.",
    morphology: "Grossly, they are well-circumscribed, firm, yellow-brown lesions. Microscopically, they are composed of bland, spindle-shaped fibroblasts arranged in a storiform (pinwheel) pattern. Interspersed are scattered osteoclast-like giant cells and clusters of lipid-laden macrophages (foam cells or xanthoma cells).",
    clinicalFeatures: "Almost always asymptomatic and discovered incidentally on x-rays in children and adolescents. They are typically located eccentrically in the metaphysis of long bones, most commonly the distal femur and proximal tibia. The vast majority spontaneously resolve and ossify as the child matures. Pathologic fracture is a rare complication if the lesion is very large (>50% of the bone diameter).",
    diagnosis: "Radiographs show a pathognomonic appearance: an eccentric, well-circumscribed, cortically based lytic lesion with a thin, sclerotic border and a 'bubbly' or multi-loculated appearance. Biopsy is almost never needed due to the classic radiographic findings.",
    treatment: "No treatment is necessary. The appropriate management is observation, as they involute spontaneously over time.",
    highYieldNote: "An extremely common, asymptomatic, self-resolving developmental defect in children, with a classic eccentric, multi-loculated, lytic appearance with a sclerotic rim on x-ray.",
    filters: {
      etiology: ["Developmental Defect", "Fibrous Proliferation"],
      clinical: ["Asymptomatic", "Incidental Finding", "Child/Adolescent"],
      diagnosis: ["Eccentric Lytic Lesion", "Sclerotic Rim", "Bubbly Appearance", "Radiograph"],
      treatment: ["Observation", "No Treatment"]
    }
  },
  {
    id: "msk28",
    name: "Osteoarthritis (Degenerative Joint Disease)",
    pathogenesis: "Osteoarthritis (OA) is the most common form of arthritis, characterized by the progressive degeneration and loss of articular cartilage, accompanied by structural and remodeling changes in the underlying bone. It is primarily a 'wear and tear' disease driven by mechanical stress and aging, leading to chondrocyte injury and death. Injured chondrocytes release degradative enzymes (matrix metalloproteinases) that break down the collagen and proteoglycan matrix, leading to cartilage softening, fibrillation, and eventual full-thickness loss. This exposes the subchondral bone, which becomes sclerotic and thickened.",
    morphology: "Hallmarks include: 1) Fibrillation and cracking of articular cartilage. 2) Eburnation: Polished, ivory-like appearance of exposed subchondral bone. 3) Osteophytes: Bony outgrowths at the joint margins (bone spurs). 4) Subchondral cysts: Fluid-filled cysts in the bone beneath the cartilage. 5) Joint mice: Dislodged fragments of cartilage and bone in the joint space.",
    clinicalFeatures: "Insidious onset of deep, achy joint pain that worsens with use and is relieved by rest. Morning stiffness is minimal (<30 minutes). Crepitus (a grating sound) may be present with joint motion. Primarily affects weight-bearing joints (hips, knees, lumbar spine) and the small joints of the hands (DIP and PIP joints, forming Heberden's and Bouchard's nodes, respectively). It characteristically spares the MCP joints.",
    diagnosis: "Diagnosis is primarily clinical and radiographic. Radiographs show joint space narrowing, subchondral sclerosis, osteophyte formation, and subchondral cysts. Laboratory tests are not useful and are typically normal.",
    treatment: "Management focuses on pain control and maintaining function. This includes lifestyle changes (weight loss, exercise), physical therapy, and analgesics (acetaminophen, NSAIDs). Intra-articular corticosteroid or hyaluronic acid injections can provide temporary relief. For end-stage disease with severe pain and disability, joint replacement surgery (arthroplasty) is the definitive treatment.",
    highYieldNote: "Characterized by joint pain that worsens with activity, minimal morning stiffness, and radiographic findings of joint space narrowing and osteophytes. Heberden's (DIP) and Bouchard's (PIP) nodes are classic signs in the hands.",
    filters: {
      etiology: ["Wear and Tear", "Mechanical Stress", "Aging"],
      clinical: ["Pain Worsens with Use", "Minimal Morning Stiffness", "Crepitus", "Heberden's Nodes"],
      diagnosis: ["Joint Space Narrowing", "Osteophytes", "Subchondral Sclerosis", "Radiograph"],
      treatment: ["NSAIDs", "Weight Loss", "Physical Therapy", "Joint Replacement"]
    }
  },
  {
    id: "msk29",
    name: "Rheumatoid Arthritis",
    pathogenesis: "Rheumatoid Arthritis (RA) is a chronic, systemic autoimmune inflammatory disorder that primarily attacks the synovial joints. The process is initiated by the activation of CD4+ T-cells against an unknown antigen, leading to a cascade of inflammation. These T-cells stimulate B-cells to produce autoantibodies (Rheumatoid Factor and anti-CCP) and macrophages to release pro-inflammatory cytokines (TNF-α, IL-1, IL-6). This results in synovial cell hyperplasia and the formation of a pannus—an invasive mass of inflamed synovium, granulation tissue, and fibroblasts that grows over the articular cartilage, eroding it and the underlying bone.",
    morphology: "Early changes include synovial edema and dense inflammatory infiltrates of lymphocytes and plasma cells. The hallmark is the pannus, which erodes cartilage and bone. This leads to joint space narrowing, bony erosions, and eventual ankylosis (joint fusion). Rheumatoid nodules, a classic extra-articular finding, are firm subcutaneous masses with central fibrinoid necrosis surrounded by palisading histiocytes.",
    clinicalFeatures: "Insidious onset of symmetric polyarthritis affecting small joints of the hands (MCP, PIP) and feet, characteristically sparing the DIP joints. Presents with pain, swelling, and prolonged morning stiffness (>1 hour) that improves with activity. Systemic symptoms like fever, fatigue, and weight loss are common. Ulnar deviation of the fingers and swan-neck/boutonnière deformities are classic late findings.",
    diagnosis: "Diagnosis is based on clinical criteria, radiographic findings, and serology. Positive Rheumatoid Factor (RF, an IgM against the Fc portion of IgG) and anti-citrullinated protein antibodies (anti-CCP, more specific) are key. Elevated ESR and CRP indicate inflammation. Radiographs show soft tissue swelling, periarticular osteopenia, joint space narrowing, and marginal erosions.",
    treatment: "The goal is to control inflammation and prevent joint damage. Treatment involves Disease-Modifying Antirheumatic Drugs (DMARDs), with Methotrexate being the first-line agent. Biologic DMARDs, such as TNF-α inhibitors (e.g., Adalimumab, Etanercept), are used for more severe disease. NSAIDs and corticosteroids are used for symptom control.",
    highYieldNote: "A symmetric, inflammatory polyarthritis with prolonged morning stiffness, caused by a pannus that erodes cartilage and bone. Positive RF and anti-CCP are key serologic markers.",
    filters: {
      etiology: ["Autoimmune", "TNF-alpha", "Pannus Formation"],
      clinical: ["Symmetric Polyarthritis", "Morning Stiffness >1hr", "Ulnar Deviation", "Rheumatoid Nodules"],
      diagnosis: ["Rheumatoid Factor", "Anti-CCP", "Marginal Erosions", "Elevated ESR/CRP"],
      treatment: ["Methotrexate", "DMARDs", "TNF-alpha Inhibitors"]
    }
  },
  {
    id: "msk30",
    name: "Juvenile Idiopathic Arthritis",
    pathogenesis: "Juvenile Idiopathic Arthritis (JIA) is a heterogeneous group of chronic arthritides of unknown cause that begin before the age of 16. It is an autoimmune disorder, but unlike adult RA, the pathogenesis varies between subtypes. The general mechanism involves genetic predisposition and environmental triggers leading to an uncontrolled inflammatory response within the joints, driven by cytokines like TNF-α and IL-6.",
    morphology: "Synovial changes are similar to RA, with chronic synovitis, inflammatory cell infiltration, and pannus formation leading to cartilage and bone erosion. However, JIA can also affect growth, leading to growth disturbances either locally (epiphyseal overgrowth or premature closure) or systemically.",
    clinicalFeatures: "JIA is classified into several subtypes. The most common is oligoarticular JIA (<5 joints), often affecting large joints like the knee and associated with a high risk of asymptomatic uveitis. Polyarticular JIA (≥5 joints) resembles adult RA. Systemic JIA (Still's disease) presents with spiking fevers, a salmon-pink rash, and organ involvement (hepatosplenomegaly, serositis) in addition to arthritis.",
    diagnosis: "Diagnosis is clinical, requiring arthritis in one or more joints for at least 6 weeks in a child under 16, after other causes are excluded. Lab tests are variable; RF is usually negative (except in RF-positive polyarticular JIA). ANA is often positive in the oligoarticular subtype and is a marker for uveitis risk. Elevated ESR/CRP are common.",
    treatment: "A multidisciplinary team approach is essential. Treatment includes NSAIDs, intra-articular corticosteroids, and DMARDs (Methotrexate is first-line). Biologic agents, especially TNF-α and IL-6 inhibitors, are highly effective. Regular ophthalmologic screening for uveitis is critical, especially for ANA-positive patients.",
    highYieldNote: "The most common arthritis in children (<16 years). Oligoarticular form is most common and is associated with a high risk of chronic uveitis, especially if ANA is positive.",
    filters: {
      etiology: ["Autoimmune", "Idiopathic", "Childhood Onset"],
      clinical: ["Arthritis <16 years", "Uveitis", "Spiking Fevers", "Salmon-colored Rash"],
      diagnosis: ["Clinical Diagnosis", "ANA Positive", "RF Negative (usually)"],
      treatment: ["Methotrexate", "NSAIDs", "Biologics", "Ophthalmology Screening"]
    }
  },
  {
    id: "msk31",
    name: "Ankylosing Spondylitis",
    pathogenesis: "Ankylosing Spondylitis (AS) is a chronic inflammatory seronegative spondyloarthropathy that primarily affects the axial skeleton, especially the sacroiliac (SI) joints and spine. There is a very strong genetic association with the HLA-B27 allele. The exact mechanism is unclear but involves an autoimmune response targeting fibrocartilaginous sites (entheses), leading to inflammation (enthesitis), bone erosion, and subsequent reactive bone formation (syndesmophytes), which bridges the vertebral bodies.",
    morphology: "The initial lesion is chronic inflammation at the entheses (sites of ligamentous insertion). This leads to erosion of the sacroiliac joints followed by bony fusion (ankylosis). In the spine, inflammation of the annulus fibrosus leads to the formation of vertical bony growths called syndesmophytes. Progressive fusion of the vertebral bodies by these syndesmophytes creates a 'bamboo spine'.",
    clinicalFeatures: "Presents in late adolescence or early adulthood, more commonly in males. The hallmark is chronic inflammatory low back pain and stiffness that improves with exercise and is not relieved by rest. Pain is often worse in the morning. Over time, there is a progressive loss of spinal mobility. Extra-articular manifestations include anterior uveitis (most common), aortitis (leading to aortic regurgitation), and restrictive lung disease (due to costovertebral fusion).",
    diagnosis: "Diagnosis is based on clinical features and imaging. Radiographs of the sacroiliac joints show sclerosis, erosions, and eventual fusion. Spinal x-rays reveal squaring of vertebral bodies and the formation of syndesmophytes, leading to the classic 'bamboo spine' appearance in late disease. HLA-B27 is positive in >90% of patients but is not diagnostic. ESR and CRP are often elevated.",
    treatment: "The cornerstone of management is physical therapy and exercise to maintain posture and flexibility. NSAIDs are the first-line pharmacologic treatment for pain and stiffness. For patients with persistent axial disease, TNF-α inhibitors (e.g., Infliximab, Adalimumab) are highly effective.",
    highYieldNote: "Inflammatory back pain in a young male, strongly associated with HLA-B27, leading to sacroiliac joint fusion and a 'bamboo spine' on x-ray. Anterior uveitis is the most common extra-articular feature.",
    filters: {
      etiology: ["HLA-B27", "Autoimmune", "Enthesitis"],
      clinical: ["Inflammatory Back Pain", "Improves with Exercise", "Anterior Uveitis", "Aortitis"],
      diagnosis: ["Sacroiliitis", "Bamboo Spine", "Syndesmophytes", "HLA-B27 Positive"],
      treatment: ["NSAIDs", "Physical Therapy", "TNF-alpha Inhibitors"]
    }
  },
  {
    id: "msk32",
    name: "Reactive Arthritis (Reiter Syndrome)",
    pathogenesis: "Reactive arthritis is an acute, sterile, inflammatory arthritis that develops as a reaction to an infection elsewhere in the body. It is a seronegative spondyloarthropathy strongly associated with HLA-B27. The arthritis is 'reactive,' not infectious, meaning no viable organisms are present in the joint. It typically follows a gastrointestinal infection (e.g., Salmonella, Shigella, Campylobacter, Yersinia) or a genitourinary infection (Chlamydia trachomatis).",
    morphology: "The synovial findings are non-specific acute or chronic inflammation. The characteristic enthesitis (inflammation at tendon/ligament insertions) is common, particularly at the Achilles tendon insertion.",
    clinicalFeatures: "The classic triad (Reiter Syndrome) is: 1) Arthritis, 2) Urethritis, and 3) Conjunctivitis. The arthritis is typically an asymmetric oligoarthritis, predominantly affecting the large joints of the lower extremities (knees, ankles). Other features include enthesitis (e.g., 'sausage digits' or dactylitis) and mucocutaneous lesions like circinate balanitis and keratoderma blennorrhagicum. The onset is typically 1-4 weeks after the initial infection.",
    diagnosis: "Diagnosis is clinical, based on the characteristic features in the setting of a preceding infection. There are no specific diagnostic tests. Synovial fluid analysis shows an inflammatory aspirate but is culture-negative. Testing for Chlamydia or stool cultures may identify the triggering pathogen. HLA-B27 is supportive but not required.",
    treatment: "NSAIDs are the first-line treatment for arthritis. If the triggering infection is still present (e.g., Chlamydia), it should be treated with antibiotics. For persistent or severe arthritis, intra-articular corticosteroids or systemic DMARDs (like sulfasalazine) may be used.",
    highYieldNote: "The classic triad is 'Can't see, can't pee, can't climb a tree' (conjunctivitis, urethritis, arthritis), occurring after a GI or GU infection in an HLA-B27 positive individual.",
    filters: {
      etiology: ["Post-Infectious", "HLA-B27", "Chlamydia", "GI Pathogens"],
      clinical: ["Asymmetric Oligoarthritis", "Conjunctivitis", "Urethritis", "Dactylitis"],
      diagnosis: ["Clinical Triad", "Preceding Infection", "Sterile Synovial Fluid"],
      treatment: ["NSAIDs", "Antibiotics for trigger", "DMARDs"]
    }
  },
  {
    id: "msk33",
    name: "Psoriatic Arthritis",
    pathogenesis: "Psoriatic Arthritis (PsA) is a chronic inflammatory seronegative spondyloarthropathy that occurs in about 10-30% of patients with the skin condition psoriasis. The pathogenesis involves a complex interplay of genetic factors (including HLA-B27 and other HLA alleles), immune dysregulation (driven by T-cells and cytokines like TNF-α, IL-17, IL-23), and environmental triggers. Inflammation occurs at the synovium, entheses, and skin.",
    morphology: "Synovitis is similar to RA but can be less severe. A key feature is extensive bone proliferation adjacent to erosions, leading to bony ankylosis. In the distal interphalangeal (DIP) joints, severe erosion and resorption can lead to a 'pencil-in-cup' deformity.",
    clinicalFeatures: "Presents with a heterogeneous pattern of arthritis. The most common pattern is an asymmetric oligoarthritis. Other patterns include a symmetric polyarthritis resembling RA, arthritis mutilans (a severe deforming type), spondylitis, and a pattern predominantly affecting the DIP joints. Dactylitis ('sausage digit') and enthesitis are very common. In most patients, the psoriasis skin rash precedes the arthritis.",
    diagnosis: "Diagnosis is clinical, based on the presence of arthritis in a patient with psoriasis. There are no specific lab tests. RF is negative. Radiographs are key, showing a lack of periarticular osteopenia (unlike RA), bony proliferation, and the classic 'pencil-in-cup' deformity of the DIP joints.",
    treatment: "Treatment is similar to RA. NSAIDs for mild symptoms. Methotrexate is a good choice as it treats both skin and joint disease. Biologic agents, particularly TNF-α inhibitors and IL-17/IL-23 inhibitors, are highly effective for moderate to severe disease.",
    highYieldNote: "An inflammatory arthritis in a patient with psoriasis, often involving the DIP joints and characterized by 'sausage digits' and 'pencil-in-cup' deformity on x-ray.",
    filters: {
      etiology: ["Psoriasis", "Autoimmune", "HLA-B27"],
      clinical: ["Asymmetric Arthritis", "DIP Joint Involvement", "Dactylitis", "Psoriatic Rash"],
      diagnosis: ["Pencil-in-Cup Deformity", "RF Negative", "Clinical Diagnosis"],
      treatment: ["NSAIDs", "Methotrexate", "TNF-alpha Inhibitors", "IL-17 Inhibitors"]
    }
  },
  {
    id: "msk34",
    name: "Enteropathic Arthritis",
    pathogenesis: "Enteropathic arthritis refers to a form of chronic, inflammatory arthritis associated with inflammatory bowel disease (IBD), specifically Crohn's disease and Ulcerative Colitis. It is a seronegative spondyloarthropathy. The pathogenesis is thought to involve an abnormal immune response to gut bacteria, where activated immune cells and inflammatory mediators from the inflamed gut 'leak' into the systemic circulation and traffic to the joints, causing synovitis. There is an association with HLA-B27, particularly for the axial (spondylitis) form.",
    morphology: "The synovial inflammation is typically non-specific and non-erosive in the peripheral form. The axial form is morphologically identical to ankylosing spondylitis.",
    clinicalFeatures: "There are two main patterns: 1) A peripheral arthritis that is typically a non-deforming, asymmetric oligoarthritis of large, lower-extremity joints. The activity of this peripheral arthritis often parallels the activity of the underlying bowel disease. 2) An axial arthritis (spondylitis) that is clinically and radiographically identical to ankylosing spondylitis. Its activity is independent of the bowel disease activity.",
    diagnosis: "The diagnosis is made in a patient with known IBD who develops characteristic inflammatory arthritis. There are no specific biomarkers. HLA-B27 may be present, especially in those with axial disease. Imaging of the spine and SI joints in axial disease will resemble ankylosing spondylitis.",
    treatment: "Treatment of the underlying IBD is paramount. Many therapies for IBD, such as sulfasalazine and TNF-α inhibitors, are also effective for the arthritis. NSAIDs should be used with caution as they can exacerbate the underlying IBD. Physical therapy is important for axial disease.",
    highYieldNote: "An inflammatory arthritis occurring in patients with IBD (Crohn's or Ulcerative Colitis). Peripheral arthritis activity mirrors bowel disease activity, while axial disease activity is independent.",
    filters: {
      etiology: ["Inflammatory Bowel Disease", "Gut Inflammation", "HLA-B27"],
      clinical: ["IBD", "Asymmetric Oligoarthritis", "Spondylitis"],
      diagnosis: ["Clinical Diagnosis in IBD", "Radiographs of Spine"],
      treatment: ["Treat IBD", "TNF-alpha Inhibitors", "Sulfasalazine"]
    }
  },
  {
    id: "msk35",
    name: "Gout",
    pathogenesis: "Gout is a crystal-induced arthropathy caused by the deposition of monosodium urate (MSU) crystals in and around joints. It results from hyperuricemia (elevated uric acid in the blood), which can be due to overproduction (e.g., from high cell turnover, purine-rich diet) or, more commonly, underexcretion of uric acid by the kidneys. When MSU crystals precipitate in the joint, they are phagocytosed by macrophages, which triggers the activation of the inflammasome and the release of potent inflammatory cytokines, especially IL-1β. This leads to the recruitment of neutrophils and an intensely painful acute inflammatory response.",
    morphology: "Acute Gout: Dense neutrophilic infiltrate in the synovium and synovial fluid. MSU crystals are visible as needle-shaped, negatively birefringent crystals under polarized light. Chronic Tophaceous Gout: The hallmark is the tophus—a large, aggregate of MSU crystals surrounded by a chronic granulomatous inflammatory reaction. Tophi can form in cartilage, ligaments, tendons, and soft tissues.",
    clinicalFeatures: "Presents as recurrent episodes of acute, excruciatingly painful monoarthritis. The first metatarsophalangeal joint (big toe) is the classic location (podagra) in about 50% of initial attacks. The joint is red, hot, swollen, and exquisitely tender. Attacks are often nocturnal and can be triggered by alcohol, trauma, or a large meal. Chronic gout leads to tophi formation and destructive arthritis.",
    diagnosis: "The gold standard for diagnosis is the aspiration of synovial fluid from the affected joint and demonstration of needle-shaped, negatively birefringent MSU crystals under polarized light microscopy. Serum uric acid levels are often elevated but can be normal during an acute attack.",
    treatment: "Acute attack: NSAIDs (e.g., Indomethacin), colchicine, or corticosteroids. Chronic management (prophylaxis): Urate-lowering therapy with xanthine oxidase inhibitors (e.g., Allopurinol, Febuxostat) to decrease production, or uricosuric agents (e.g., Probenecid) to increase excretion.",
    highYieldNote: "Caused by deposition of monosodium urate crystals, presenting as acute, painful monoarthritis (podagra). Diagnosis is confirmed by finding needle-shaped, negatively birefringent crystals in synovial fluid.",
    filters: {
      etiology: ["Hyperuricemia", "MSU Crystal Deposition", "IL-1"],
      clinical: ["Podagra", "Excruciating Pain", "Red Hot Joint", "Tophi"],
      diagnosis: ["Needle-shaped Crystals", "Negative Birefringence", "Synovial Fluid Analysis"],
      treatment: ["NSAIDs", "Colchicine", "Allopurinol"]
    }
  },
  {
    id: "msk36",
    name: "Pseudogout (CPPD)",
    pathogenesis: "Pseudogout, also known as Calcium Pyrophosphate Dihydrate (CPPD) crystal deposition disease, is a crystal-induced arthropathy caused by the deposition of CPPD crystals in articular cartilage (chondrocalcinosis) and synovium. The reason for crystal formation is unknown but is associated with aging, trauma, and metabolic diseases (e.g., hyperparathyroidism, hemochromatosis). Similar to gout, the shedding of these crystals into the joint space triggers an acute inflammatory response mediated by macrophages and neutrophils.",
    morphology: "CPPD crystals are deposited within the cartilage matrix. When shed, they induce an acute synovitis with a neutrophilic infiltrate. The crystals themselves are rhomboid-shaped and exhibit weak positive birefringence under polarized light. The deposition of crystals in cartilage is termed chondrocalcinosis.",
    clinicalFeatures: "Can present in several ways. The most dramatic is an acute monoarthritis or oligoarthritis that mimics gout ('pseudogout'), most commonly affecting the knee and wrist. It can also present as a chronic, degenerative arthritis resembling osteoarthritis but in atypical joints (e.g., wrist, MCP joints). Many patients are asymptomatic with only radiographic evidence of chondrocalcinosis.",
    diagnosis: "The definitive diagnosis is made by joint aspiration and analysis of synovial fluid, which reveals rhomboid-shaped, weakly positively birefringent CPPD crystals. Radiographs are also key, showing chondrocalcinosis—linear, radio-dense deposits within the cartilage of joints like the knee menisci or the triangular fibrocartilage of the wrist.",
    treatment: "Treatment for acute attacks is similar to gout and includes NSAIDs, colchicine, or intra-articular/systemic corticosteroids. There is no effective treatment to remove the underlying crystal deposits, so long-term management focuses on treating symptoms as they arise.",
    highYieldNote: "Mimics gout but is caused by CPPD crystals. Diagnosis is confirmed by finding rhomboid-shaped, positively birefringent crystals in synovial fluid. Radiographs show chondrocalcinosis (cartilage calcification).",
    filters: {
      etiology: ["CPPD Crystal Deposition", "Idiopathic", "Aging"],
      clinical: ["Knee/Wrist Pain", "Mimics Gout", "Chondrocalcinosis"],
      diagnosis: ["Rhomboid-shaped Crystals", "Positive Birefringence", "Chondrocalcinosis on X-ray"],
      treatment: ["NSAIDs", "Colchicine", "Corticosteroids"]
    }
  },
  {
    id: "msk37",
    name: "Septic (Bacterial) Arthritis",
    pathogenesis: "Septic arthritis is an infection of a joint space, which constitutes a rheumatologic emergency as it can rapidly destroy the joint. Bacteria typically reach the joint via hematogenous spread. The synovium is highly vascular and lacks a limiting basement membrane, allowing organisms to easily seed the joint space. Once inside, bacteria trigger a massive purulent inflammatory response. The resulting pus and inflammatory enzymes (proteases) from neutrophils rapidly digest articular cartilage, leading to irreversible joint destruction within days.",
    morphology: "The joint is filled with purulent fluid (pus). The synovium is edematous, hyperemic, and densely infiltrated with neutrophils. The articular cartilage shows rapid necrosis and erosion.",
    clinicalFeatures: "Presents as an acute, painful, hot, swollen monoarticular arthritis with a markedly decreased range of motion. The knee is the most commonly affected joint. Systemic symptoms like fever, chills, and leukocytosis are common. In sexually active young adults, Neisseria gonorrhoeae is a common cause, often presenting as a migratory polyarthralgia that settles in one joint, sometimes with associated tenosynovitis and skin pustules. In other adults and children, Staphylococcus aureus is the most common cause.",
    diagnosis: "The essential diagnostic step is immediate arthrocentesis (joint aspiration). The synovial fluid will be purulent (opaque, high WBC count >50,000, predominantly neutrophils). A Gram stain and culture of the fluid will identify the causative organism. Blood cultures should also be drawn as they are often positive.",
    treatment: "This is a medical emergency. Treatment involves prompt joint drainage (via needle aspiration, arthroscopy, or open surgery) to remove the destructive purulent material, combined with empiric intravenous antibiotics that are later tailored to culture results. Delays in treatment can lead to permanent joint destruction and sepsis.",
    highYieldNote: "A rheumatologic emergency presenting as an acute, hot, swollen, painful single joint. Diagnosis is by arthrocentesis showing purulent fluid (>50,000 WBCs). S. aureus is the most common cause overall; N. gonorrhoeae is common in young, sexually active adults.",
    filters: {
      etiology: ["Bacterial Infection", "S. aureus", "N. gonorrhoeae", "Hematogenous Spread"],
      clinical: ["Acute Monoarthritis", "Hot Swollen Joint", "Fever", "Medical Emergency"],
      diagnosis: ["Arthrocentesis", "Synovial WBC >50,000", "Gram Stain and Culture"],
      treatment: ["Emergency Drainage", "IV Antibiotics"]
    }
  },
  {
    id: "msk38",
    name: "Lipoma",
    pathogenesis: "A lipoma is a benign tumor composed of mature adipose tissue (fat cells). It is the most common soft tissue tumor in adults. The exact cause is unknown, but some are associated with specific chromosomal rearrangements. They are simple proliferations of mature adipocytes.",
    morphology: "Grossly, a lipoma is a well-encapsulated, soft, mobile, yellow mass that is identical in appearance to normal subcutaneous fat. Microscopically, it consists of sheets of mature, univacuolated adipocytes with no cellular atypia or mitotic activity.",
    clinicalFeatures: "Presents as a soft, painless, slow-growing, mobile, subcutaneous nodule. They can occur anywhere on the body but are most common on the trunk, neck, and proximal extremities. They are almost always benign and do not transform into malignant tumors.",
    diagnosis: "Diagnosis is almost always clinical, based on the characteristic soft, mobile, subcutaneous nature of the mass. If there is any doubt (e.g., large size, deep location, rapid growth), imaging (MRI) or biopsy can be performed.",
    treatment: "No treatment is necessary unless the lipoma is cosmetically bothersome, painful (e.g., compressing a nerve), or the diagnosis is uncertain. Treatment is simple surgical excision.",
    highYieldNote: "The most common benign soft tissue tumor, presenting as a soft, mobile, painless subcutaneous mass of mature fat.",
    filters: {
      etiology: ["Benign Adipose Tumor"],
      clinical: ["Soft Painless Mass", "Mobile", "Subcutaneous"],
      diagnosis: ["Clinical Examination", "Characteristic Feel"],
      treatment: ["Observation", "Surgical Excision"]
    }
  },
  {
    id: "msk39",
    name: "Angioma (Hemangioma, Lymphangioma)",
    pathogenesis: "Angiomas are benign tumors composed of blood vessels (hemangioma) or lymphatic vessels (lymphangioma). They are generally considered developmental anomalies or hamartomas rather than true neoplasms. Hemangiomas are extremely common, especially in infancy ('strawberry hemangioma').",
    morphology: "Hemangiomas are classified by the size of the vessels. Capillary hemangiomas are composed of small, capillary-sized vessels. Cavernous hemangiomas are composed of large, dilated, blood-filled vascular channels. Lymphangiomas are the lymphatic counterpart, composed of cystic, endothelium-lined spaces containing pale fluid.",
    clinicalFeatures: "Capillary hemangiomas of infancy are common, appearing as bright red nodules that grow rapidly and then typically involute spontaneously over several years. Cavernous hemangiomas are less common, form larger masses, and do not regress; they can be part of von Hippel-Lindau disease when found in the cerebellum or retina. Lymphangiomas (cystic hygromas) often occur in the neck or axilla of children and can be associated with Turner syndrome.",
    diagnosis: "Diagnosis is usually clinical based on appearance. Imaging (MRI) can be used to assess the extent of deeper or larger lesions.",
    treatment: "Most infantile hemangiomas are observed as they regress spontaneously. Propranolol is effective for complicated or large lesions. Cavernous hemangiomas and lymphangiomas that are symptomatic may require surgical excision or sclerotherapy.",
    highYieldNote: "Benign tumors of vessels. Infantile (strawberry) hemangiomas are common, grow, and then spontaneously regress. Cystic hygroma (a lymphangioma) is associated with Turner syndrome.",
    filters: {
      etiology: ["Vascular Anomaly", "Hamartoma"],
      clinical: ["Strawberry Hemangioma", "Cystic Hygroma", "Port-Wine Stain"],
      diagnosis: ["Clinical Appearance", "Imaging for deep lesions"],
      treatment: ["Observation", "Propranolol", "Surgical Excision"]
    }
  },
  {
    id: "msk40",
    name: "Nodular Fasciitis",
    pathogenesis: "Nodular fasciitis is a benign, self-limited, reactive fibroblastic proliferation that is often mistaken for a sarcoma due to its rapid growth and high cellularity. It is thought to be a reactive process, possibly secondary to local trauma. A characteristic translocation involving the MYH9-USP6 genes has been identified, placing it in the same genetic family as aneurysmal bone cyst.",
    morphology: "Grossly, it is a poorly defined, nodular mass, often in the subcutaneous tissue or fascia. Microscopically, it is highly cellular and composed of plump, immature-looking fibroblasts and myofibroblasts arranged in short, intersecting fascicles or a storiform pattern, set in a myxoid (gelatinous) stroma. Mitotic figures are common and can be numerous, but they are not atypical. A 'tissue culture-like' appearance is classic.",
    clinicalFeatures: "Presents as a solitary, rapidly growing, and sometimes tender mass that develops over a few weeks. It typically occurs in young adults on the forearm, chest, or back. Despite its alarming clinical and histologic features, it is completely benign and self-limited.",
    diagnosis: "The rapid growth and cellular, mitotic histology often lead to an initial concern for sarcoma. However, the classic 'tissue culture' appearance, lack of significant atypia, and clinical context of a young adult with a recent-onset small mass should suggest the diagnosis. Immunohistochemistry can help differentiate it from sarcomas.",
    treatment: "Simple surgical excision is curative. Even if incompletely excised, many lesions will regress spontaneously.",
    highYieldNote: "A benign, self-limited reactive proliferation that mimics sarcoma due to its rapid growth and high mitotic activity. Histology has a classic 'tissue culture-like' appearance.",
    filters: {
      etiology: ["Reactive Proliferation", "MYH9-USP6 Fusion"],
      clinical: ["Rapidly Growing Mass", "Tender Nodule", "Young Adult"],
      diagnosis: ["Mimics Sarcoma", "Tissue Culture Histology", "High Mitotic Rate"],
      treatment: ["Surgical Excision", "Spontaneous Regression"]
    }
  },
  {
    id: "msk41",
    name: "Fibromatoses (Desmoid Tumor)",
    pathogenesis: "Fibromatoses are a group of benign but locally aggressive and infiltrative fibroblastic proliferations. They do not metastasize but have a high rate of local recurrence. They are classified as superficial (e.g., palmar fibromatosis/Dupuytren contracture) or deep (desmoid tumors). Desmoid tumors are driven by mutations in the APC or β-catenin genes, leading to increased Wnt signaling and fibroblast proliferation. They can be sporadic or associated with familial adenomatous polyposis (FAP), which is known as Gardner syndrome when desmoids are present.",
    morphology: "Grossly, they are firm, gray-white, poorly demarcated masses that have a rubbery texture and infiltrate surrounding muscle and soft tissue. Microscopically, they are composed of broad, sweeping fascicles of bland, uniform fibroblasts with minimal pleomorphism and low mitotic activity, set in an abundant collagenous matrix. The appearance is deceptively benign.",
    clinicalFeatures: "Presents as a large, firm, painless or minimally painful infiltrative mass. Deep fibromatoses (desmoids) can occur in the abdominal wall (common in women post-partum), within the abdomen (mesentery, often in Gardner syndrome), or extra-abdominally (shoulder, chest wall). Despite being benign, they can cause significant morbidity and even mortality by compressing or invading vital structures.",
    diagnosis: "Diagnosis is made by imaging (MRI is best to show the infiltrative nature) and biopsy. The key is recognizing the bland histology in the context of an aggressive, infiltrative growth pattern.",
    treatment: "Management is complex. Asymptomatic or slow-growing tumors may be managed with active surveillance. For progressive or symptomatic tumors, treatment options include surgery (wide excision), radiation, and systemic therapies like NSAIDs, hormone therapy (tamoxifen), or chemotherapy for unresectable cases.",
    highYieldNote: "A benign but locally aggressive and highly recurrent fibroblastic tumor that does not metastasize. It is associated with APC/β-catenin mutations and Gardner syndrome.",
    filters: {
      etiology: ["APC/Beta-catenin Mutation", "Fibroblastic Proliferation"],
      clinical: ["Locally Aggressive", "Painless Firm Mass", "High Recurrence", "Gardner Syndrome"],
      diagnosis: ["Infiltrative Mass on MRI", "Bland Fibroblasts", "Biopsy"],
      treatment: ["Observation", "Wide Excision", "Radiation"]
    }
  },
  {
    id: "msk42",
    name: "Liposarcoma",
    pathogenesis: "Liposarcoma is a malignant tumor of adipocytes (fat cells) and is one of the most common sarcomas of adulthood. It arises in the deep soft tissues of the proximal extremities and retroperitoneum. There are several subtypes with distinct genetic alterations. Well-differentiated liposarcoma is characterized by amplification of the MDM2 gene (an inhibitor of p53). Myxoid liposarcoma is defined by a t(12;16) translocation, creating a FUS-DDIT3 fusion protein.",
    morphology: "Subtypes vary. Well-differentiated liposarcoma resembles a lipoma but contains atypical, hyperchromatic stromal cells and scattered lipoblasts (primitive fat cells with scalloped nuclei and cytoplasmic lipid vacuoles). Myxoid liposarcoma has a gelatinous matrix with a prominent branching vascular pattern and primitive non-lipogenic cells. Pleomorphic liposarcoma is a high-grade sarcoma with numerous bizarre lipoblasts.",
    clinicalFeatures: "Typically presents as a large, deep-seated, painless mass in an adult (50-70 years old). Retroperitoneal tumors can grow to an enormous size before causing symptoms like abdominal fullness or obstruction. The prognosis is highly dependent on the subtype; well-differentiated tumors are low-grade and recur locally, while pleomorphic tumors are high-grade and frequently metastasize.",
    diagnosis: "Imaging (MRI or CT) shows a large, deep fatty mass, often with non-fatty components. Definitive diagnosis requires biopsy to identify lipoblasts and determine the subtype. The MDM2 amplification (for well-differentiated) or t(12;16) translocation (for myxoid) can be confirmed by FISH.",
    treatment: "The mainstay of treatment is surgical excision with wide margins. Radiation therapy is often used before or after surgery to reduce recurrence. Chemotherapy may be used for high-grade or metastatic disease.",
    highYieldNote: "A common adult sarcoma, often in the retroperitoneum. Key subtypes are well-differentiated (MDM2 amplification) and myxoid (t(12;16) translocation). The lipoblast is the hallmark cell.",
    filters: {
      etiology: ["Malignant Adipocytes", "MDM2 Amplification", "t(12;16) Translocation"],
      clinical: ["Large Deep Mass", "Retroperitoneum", "Adult"],
      diagnosis: ["Lipoblast", "Biopsy", "FISH", "MRI"],
      treatment: ["Wide Surgical Excision", "Radiation"]
    }
  },
  {
    id: "msk43",
    name: "Leiomyosarcoma",
    pathogenesis: "Leiomyosarcoma is a malignant neoplasm of smooth muscle cells. It can arise from the smooth muscle in any part of the body, but it is most common in the deep soft tissues of the extremities, the retroperitoneum, and the walls of large blood vessels (e.g., inferior vena cava). Uterine leiomyosarcomas are a distinct entity. The pathogenesis involves complex karyotypes with numerous genetic alterations.",
    morphology: "Grossly, it is a firm, fleshy, gray-white mass, often with areas of hemorrhage and necrosis. Microscopically, it is characterized by malignant spindle cells with cigar-shaped nuclei arranged in interweaving fascicles at right angles to one another. The diagnosis of malignancy is based on the presence of nuclear atypia, a high mitotic rate, and coagulative necrosis.",
    clinicalFeatures: "Presents as a firm, painless mass in adults, most commonly in the 50-70 age range. Retroperitoneal tumors can become very large and cause non-specific symptoms. Tumors arising from blood vessels can cause obstruction or bleeding. They are aggressive tumors that metastasize hematogenously, most often to the lungs.",
    diagnosis: "Diagnosis is made by biopsy. Immunohistochemistry is crucial, as the tumor cells stain positive for smooth muscle markers such as smooth muscle actin (SMA) and desmin.",
    treatment: "Treatment is primarily wide surgical excision. Adjuvant radiation may be used to improve local control. Chemotherapy is used for metastatic or unresectable disease.",
    highYieldNote: "A malignant tumor of smooth muscle, presenting as a firm mass in adults. Histology shows malignant spindle cells with cigar-shaped nuclei arranged in fascicles. Positive for SMA and desmin.",
    filters: {
      etiology: ["Malignant Smooth Muscle"],
      clinical: ["Firm Painless Mass", "Retroperitoneum", "Uterus"],
      diagnosis: ["Cigar-Shaped Nuclei", "High Mitotic Rate", "SMA Positive", "Desmin Positive"],
      treatment: ["Wide Surgical Excision", "Chemotherapy"]
    }
  },
  {
    id: "msk44",
    name: "Rhabdomyosarcoma",
    pathogenesis: "Rhabdomyosarcoma is a malignant neoplasm of skeletal muscle origin and is the most common soft tissue sarcoma of childhood and adolescence. There are three main subtypes: Embryonal, Alveolar, and Pleomorphic. Alveolar rhabdomyosarcoma is characterized by specific translocations, most commonly t(2;13), which fuses the PAX3 gene with the FOXO1 gene, creating a potent oncogenic transcription factor. Embryonal rhabdomyosarcoma has more variable genetic abnormalities.",
    morphology: "The hallmark cell is the rhabdomyoblast, a malignant cell showing evidence of skeletal muscle differentiation (e.g., eosinophilic cytoplasm containing cross-striations). Embryonal subtype: Resembles developing fetal muscle; includes the 'sarcoma botryoides' variant which grows as a polypoid, 'grape-like' mass in hollow organs like the vagina or bladder. Alveolar subtype: Cells grow in aggregates that resemble pulmonary alveoli. Pleomorphic subtype: High-grade sarcoma with bizarre, large tumor cells (rare, seen in adults).",
    clinicalFeatures: "Presents as a rapidly growing, infiltrative mass. The location depends on the subtype. Embryonal RMS is most common in the head and neck, and genitourinary tract (vagina, bladder) of young children. Alveolar RMS occurs in the deep musculature of the extremities in adolescents and has a worse prognosis. Pleomorphic RMS occurs in the deep soft tissue of adults.",
    diagnosis: "Diagnosis is by biopsy. The presence of rhabdomyoblasts is key. Immunohistochemistry is essential, with tumor cells staining positive for skeletal muscle markers like desmin, myogenin, and MyoD1. The t(2;13) translocation can be detected by FISH to confirm the alveolar subtype.",
    treatment: "Treatment is aggressive and multimodal, involving a combination of chemotherapy, surgical resection, and radiation therapy. This approach has significantly improved survival rates, especially for embryonal RMS.",
    highYieldNote: "The most common soft tissue sarcoma in children. The alveolar subtype is associated with a t(2;13) PAX3-FOXO1 fusion and has a worse prognosis. The rhabdomyoblast is the diagnostic cell.",
    filters: {
      etiology: ["Malignant Skeletal Muscle", "t(2;13) Translocation", "PAX3-FOXO1 Fusion"],
      clinical: ["Childhood Sarcoma", "Head and Neck Mass", "Sarcoma Botryoides", "Adolescent"],
      diagnosis: ["Rhabdomyoblast", "Cross-Striations", "Myogenin Positive", "Desmin Positive"],
      treatment: ["Chemotherapy", "Surgery", "Radiation"]
    }
  },
  {
    id: "msk45",
    name: "Undifferentiated Pleomorphic Sarcoma (MFH)",
    pathogenesis: "Undifferentiated Pleomorphic Sarcoma (UPS), formerly known as Malignant Fibrous Histiocytoma (MFH), is a diagnosis of exclusion for a high-grade sarcoma that lacks any discernible line of differentiation (i.e., it doesn't form bone, cartilage, muscle, or fat). It is one of the more common sarcomas in middle-aged and older adults, typically arising in the deep soft tissues of the extremities, especially the thigh.",
    morphology: "Grossly, it is a large, fleshy, gray-white mass, often with extensive necrosis and hemorrhage. Microscopically, it is the epitome of a high-grade, pleomorphic sarcoma. It is composed of sheets of large, bizarre, anaplastic spindle and polygonal cells with marked nuclear pleomorphism, hyperchromasia, and numerous atypical mitotic figures. A storiform (pinwheel) pattern may be present, along with inflammatory cells and giant cells.",
    clinicalFeatures: "Presents as a large, rapidly growing, painless mass in an older adult. It is an aggressive tumor with a high risk of local recurrence and distant metastasis, primarily to the lungs.",
    diagnosis: "The diagnosis is made by biopsy showing a high-grade pleomorphic sarcoma. An extensive panel of immunohistochemical stains is performed to rule out other types of sarcoma (e.g., liposarcoma, leiomyosarcoma, melanoma). If all markers for specific lines of differentiation are negative, a diagnosis of UPS is made.",
    treatment: "Treatment consists of wide surgical excision, often combined with radiation therapy to improve local control. Chemotherapy is used for metastatic or large, high-risk tumors.",
    highYieldNote: "A high-grade sarcoma of older adults that is a diagnosis of exclusion, characterized by pleomorphic, anaplastic cells with no specific line of differentiation.",
    filters: {
      etiology: ["Undifferentiated Sarcoma", "Diagnosis of Exclusion"],
      clinical: ["Large Painless Mass", "Older Adult", "Thigh"],
      diagnosis: ["Pleomorphic Anaplastic Cells", "High Mitotic Rate", "Negative IHC Panel"],
      treatment: ["Wide Surgical Excision", "Radiation", "Chemotherapy"]
    }
  },
  {
    id: "msk46",
    name: "Synovial Sarcoma",
    pathogenesis: "Synovial sarcoma is a malignant soft tissue tumor of uncertain origin that, despite its name, does not arise from synovial cells and is rarely intra-articular. It is defined by a specific chromosomal translocation, t(X;18), which fuses the SS18 gene on chromosome 18 with one of several SSX genes on the X chromosome. The resulting SS18-SSX fusion protein is an aberrant transcription factor that drives the cancer. It typically affects adolescents and young adults.",
    morphology: "The classic form is 'biphasic,' containing two distinct cell types: 1) spindle cells arranged in fascicles (mesenchymal component) and 2) gland-like structures lined by cuboidal epithelial cells (epithelial component). A 'monophasic' variant, consisting only of the spindle cells, is more common. The cells are typically uniform with scant cytoplasm and dark nuclei.",
    clinicalFeatures: "Presents as a deep-seated, slow-growing mass that may have been present for years. It most commonly occurs in the deep soft tissues of the extremities, often near a large joint like the knee. It can be painful. Despite its often slow growth, it is an aggressive sarcoma with a high rate of late recurrence and metastasis, primarily to the lungs, bone, and lymph nodes.",
    diagnosis: "Imaging may show a well-circumscribed, often calcified mass near a joint. Biopsy showing the characteristic biphasic or monophasic pattern is suggestive. The diagnosis is confirmed by demonstrating the pathognomonic t(X;18) translocation by FISH or RT-PCR.",
    treatment: "Treatment involves aggressive wide surgical excision, often with adjuvant radiation therapy. Chemotherapy is typically used due to the high risk of distant metastasis.",
    highYieldNote: "A sarcoma of young adults, often near the knee, defined by the t(X;18) translocation. The name is a misnomer as it does not arise from synovium.",
    filters: {
      etiology: ["t(X;18) Translocation", "SS18-SSX Fusion", "Uncertain Origin"],
      clinical: ["Young Adult", "Deep Mass Near Knee", "Slow-growing"],
      diagnosis: ["Biphasic Histology", "FISH for t(X;18)", "Biopsy"],
      treatment: ["Wide Surgical Excision", "Radiation", "Chemotherapy"]
    }
  },
  {
    id: "msk47",
    name: "Angiosarcoma",
    pathogenesis: "Angiosarcoma is a rare, highly aggressive malignant neoplasm of endothelial cells (the cells lining blood vessels). It can occur anywhere but is most common in the skin and soft tissue. Specific causes include chronic lymphedema (e.g., in the arm after mastectomy and lymph node dissection, known as Stewart-Treves syndrome), radiation exposure, and exposure to certain chemicals (e.g., vinyl chloride causing hepatic angiosarcoma).",
    morphology: "The appearance ranges from well-differentiated tumors that form recognizable vascular channels to poorly differentiated tumors that grow as solid sheets of anaplastic cells. Grossly, they are often ill-defined, hemorrhagic masses. Microscopically, the malignant endothelial cells are pleomorphic and hyperchromatic, and they dissect through collagen bundles.",
    clinicalFeatures: "Cutaneous angiosarcoma of the head and neck in the elderly is a common presentation, appearing as a bruise-like, purpuric lesion that expands and ulcerates. Stewart-Treves syndrome presents as multiple purple nodules on a lymphedematous arm. They are highly aggressive tumors that metastasize early and widely.",
    diagnosis: "Diagnosis is made by biopsy. Immunohistochemistry is essential to confirm the endothelial origin, with tumor cells staining positive for vascular markers such as CD31, CD34, and ERG.",
    treatment: "Treatment is very difficult due to the infiltrative nature of the tumor. Wide surgical excision is the primary treatment, but achieving clear margins is challenging. Radiation and chemotherapy are also used, but the prognosis is generally poor.",
    highYieldNote: "A highly malignant tumor of endothelial cells. Associated with chronic lymphedema (Stewart-Treves syndrome) and radiation. Stains positive for CD31.",
    filters: {
      etiology: ["Malignant Endothelial Cells", "Chronic Lymphedema", "Radiation"],
      clinical: ["Bruise-like Skin Lesion", "Stewart-Treves Syndrome", "Elderly Scalp"],
      diagnosis: ["CD31 Positive", "CD34 Positive", "Biopsy"],
      treatment: ["Wide Surgical Excision", "Poor Prognosis"]
    }
  },
  {
    id: "msk48",
    name: "Kaposi Sarcoma",
    pathogenesis: "Kaposi Sarcoma (KS) is a vascular neoplasm caused by infection with Human Herpesvirus 8 (HHV-8). It is not a true sarcoma but rather a virus-induced proliferation of endothelial cells. HHV-8 encodes viral proteins that promote cell proliferation and angiogenesis while blocking apoptosis. There are four clinical forms: 1) Classic (elderly Mediterranean men), 2) Endemic (African), 3) Iatrogenic (transplant recipients), and 4) AIDS-associated (most common form in the US).",
    morphology: "KS progresses through three stages: Patch, Plaque, and Nodule. Grossly, the lesions are reddish-purple macules, plaques, or nodules on the skin. Microscopically, the lesions consist of proliferating spindle cells forming slit-like vascular spaces, extravasated red blood cells, and hemosiderin deposition. A chronic inflammatory infiltrate is also present.",
    clinicalFeatures: "Presents as painless, non-pruritic, reddish-purple to brown skin lesions. They can be solitary or multiple and can occur anywhere on the skin or mucosal surfaces (e.g., oral cavity, GI tract). In AIDS-associated KS, visceral involvement (lungs, liver, GI tract) is common and can be life-threatening.",
    diagnosis: "Diagnosis is usually made clinically in the appropriate context, and confirmed by skin biopsy. The biopsy shows characteristic spindle cell proliferation and slit-like vascular spaces. Staining for HHV-8 (LANA-1) is confirmatory.",
    treatment: "Treatment depends on the subtype and extent of disease. For limited skin disease, local therapies (cryotherapy, radiation) can be used. For AIDS-associated KS, the primary treatment is to initiate or optimize antiretroviral therapy (ART), which often causes the lesions to regress. Systemic chemotherapy is reserved for widespread or visceral disease.",
    highYieldNote: "A vascular neoplasm caused by HHV-8, presenting as purple skin lesions. Strongly associated with AIDS, and treatment involves initiating ART.",
    filters: {
      etiology: ["HHV-8", "Endothelial Proliferation", "AIDS"],
      clinical: ["Purple Skin Lesions", "Plaques", "Nodules", "AIDS-associated"],
      diagnosis: ["Biopsy", "HHV-8 Staining", "Spindle Cells"],
      treatment: ["Antiretroviral Therapy (ART)", "Chemotherapy", "Local Therapy"]
    }
  },
  {
    id: "msk49",
    name: "Duchenne Muscular Dystrophy",
    pathogenesis: "Duchenne Muscular Dystrophy (DMD) is a severe, X-linked recessive genetic disorder caused by a mutation (usually a deletion or frameshift) in the dystrophin gene (DMD). This leads to a complete absence of the dystrophin protein. Dystrophin is a critical structural protein that links the intracellular actin cytoskeleton of muscle fibers to the extracellular matrix, providing mechanical stability during muscle contraction. Without dystrophin, muscle fibers are fragile and easily damaged by the stress of contraction, leading to progressive muscle fiber necrosis and replacement by fat and fibrous tissue.",
    morphology: "Histology shows ongoing muscle fiber necrosis and regeneration, with marked variation in muscle fiber size. In later stages, there is extensive replacement of muscle tissue with fibrofatty tissue. This fatty infiltration is responsible for the characteristic pseudohypertrophy of the calf muscles.",
    clinicalFeatures: "Presents in early childhood (age 3-5) with progressive symmetric muscle weakness, starting in the pelvic girdle. Boys develop a waddling gait, have difficulty climbing stairs, and use their hands to push off their thighs to stand up (Gower's sign). Calf pseudohypertrophy (enlargement due to fat replacement) is classic. The weakness is relentless, leading to wheelchair dependency by age 12. Death occurs in the late teens or 20s from respiratory failure or cardiomyopathy.",
    diagnosis: "Diagnosis is suspected based on clinical features and a markedly elevated serum creatine kinase (CK) level (often >10,000). The diagnosis is confirmed by genetic testing showing a mutation in the DMD gene. Muscle biopsy, showing absent dystrophin staining, can also be used.",
    treatment: "There is no cure. Management is supportive, including physical therapy and orthopedic care. Glucocorticoids (e.g., Prednisone) are the standard of care as they can slow the progression of weakness. Newer gene-based therapies (e.g., exon-skipping drugs, micro-dystrophin gene therapy) are emerging but are not curative.",
    highYieldNote: "An X-linked disorder caused by the absence of dystrophin protein, leading to progressive muscle weakness, calf pseudohypertrophy, and a positive Gower's sign in young boys.",
    filters: {
      etiology: ["X-linked Recessive", "Dystrophin Gene Mutation", "Absent Dystrophin"],
      clinical: ["Gower's Sign", "Calf Pseudohypertrophy", "Progressive Weakness", "Young Boy"],
      diagnosis: ["High Creatine Kinase", "Genetic Testing", "Absent Dystrophin Stain"],
      treatment: ["Corticosteroids", "Supportive Care", "Gene Therapy"]
    }
  },
  {
    id: "msk50",
    name: "Becker Muscular Dystrophy",
    pathogenesis: "Becker Muscular Dystrophy (BMD) is an X-linked recessive disorder that is also caused by a mutation in the dystrophin gene. However, unlike Duchenne MD, the mutation in BMD is typically an in-frame deletion, which allows for the production of a truncated but partially functional dystrophin protein. The presence of some functional dystrophin makes BMD a much milder disease than DMD.",
    morphology: "Muscle biopsy findings are similar to DMD but are less severe and progress more slowly. There is variation in fiber size, necrosis, and regeneration, with eventual fibrofatty replacement. Dystrophin staining is reduced or shows an abnormal pattern, but it is not completely absent.",
    clinicalFeatures: "BMD has a later onset and slower, more variable progression than DMD. Patients typically present with muscle weakness in late childhood or adolescence. They may remain ambulatory into their 30s or beyond. Cardiomyopathy is a common and often disproportionately severe feature that can be the presenting symptom and the primary cause of mortality.",
    diagnosis: "Diagnosis is suspected in a male with a milder muscular dystrophy phenotype. Serum creatine kinase (CK) is elevated but usually not as high as in DMD. Genetic testing confirms an in-frame mutation in the dystrophin gene. Muscle biopsy shows reduced, not absent, dystrophin.",
    treatment: "Management is supportive, focusing on physical therapy, mobility aids, and close monitoring of cardiac function. Patients with cardiomyopathy require standard heart failure therapies (e.g., ACE inhibitors, beta-blockers).",
    highYieldNote: "A milder, X-linked muscular dystrophy caused by a mutation that produces a partially functional dystrophin protein. Onset is later and progression is slower than in Duchenne MD.",
    filters: {
      etiology: ["X-linked Recessive", "Dystrophin Gene Mutation", "Reduced Dystrophin"],
      clinical: ["Milder Muscle Weakness", "Later Onset", "Cardiomyopathy"],
      diagnosis: ["Elevated CK", "Genetic Testing", "Reduced Dystrophin Stain"],
      treatment: ["Supportive Care", "Cardiac Management"]
    }
  },
  {
    id: "msk51",
    name: "Myotonic Dystrophy",
    pathogenesis: "Myotonic Dystrophy is an autosomal dominant multisystem disorder characterized by myotonia (sustained involuntary muscle contraction) and progressive muscle weakness. The most common form, Type 1 (DM1), is caused by a CTG trinucleotide repeat expansion in the DMPK gene. This expanded RNA transcript is toxic, sequestering muscle-splicing proteins and leading to the mis-splicing of multiple other gene products, which explains the wide range of systemic symptoms. The disease exhibits anticipation, where it becomes more severe and has an earlier onset in successive generations.",
    morphology: "Muscle biopsy shows variation in fiber size, an increased number of internal nuclei, and, most characteristically, selective atrophy of Type 1 muscle fibers. Ring fibers may also be seen.",
    clinicalFeatures: "The classic presentation is muscle weakness and wasting that predominantly affects the distal muscles of the hands, feet, and face (leading to a 'hatchet-faced' appearance with ptosis). Myotonia is a key feature, often demonstrated by difficulty releasing a grip ('grip myotonia'). Systemic features are prominent and include cataracts, cardiac conduction defects, frontal balding, gonadal atrophy, and insulin resistance.",
    diagnosis: "Diagnosis is suspected based on the clinical picture of distal weakness and myotonia. Electromyography (EMG) shows characteristic myotonic discharges ('dive-bomber' sound). The diagnosis is confirmed by genetic testing showing the CTG repeat expansion in the DMPK gene.",
    treatment: "There is no cure. Management is symptomatic and multidisciplinary. This includes physical therapy, ankle-foot orthoses for foot drop, and regular monitoring for cataracts and cardiac arrhythmias (a pacemaker may be required). Myotonia can be treated with drugs like mexiletine.",
    highYieldNote: "Autosomal dominant disorder with CTG repeat expansion, showing anticipation. Characterized by myotonia (can't let go of handshake), distal muscle weakness, cataracts, and cardiac conduction defects.",
    filters: {
      etiology: ["Autosomal Dominant", "CTG Trinucleotide Repeat", "DMPK Gene", "Anticipation"],
      clinical: ["Myotonia", "Distal Weakness", "Cataracts", "Arrhythmias", "Hatchet Face"],
      diagnosis: ["Genetic Testing", "EMG with Myotonic Discharges"],
      treatment: ["Symptomatic", "Pacemaker", "Cataract Surgery"]
    }
  },
  {
    id: "msk52",
    name: "Dermatomyositis",
    pathogenesis: "Dermatomyositis is an autoimmune inflammatory myopathy that affects the skin and muscles. It is characterized by damage to small blood vessels, which is thought to be the primary event. The pathogenesis involves the deposition of complement (specifically the membrane attack complex) in the capillaries of muscle and skin. This leads to capillary necrosis, microinfarcts, and ischemic injury to the muscle fibers, particularly at the periphery of the fascicles (perifascicular atrophy). It is a humorally-mediated process.",
    morphology: "The pathognomonic histologic finding on muscle biopsy is perifascicular atrophy, where muscle fibers at the edge of the fascicles are smaller than those in the center. There is also an inflammatory infiltrate composed of CD4+ T-cells and B-cells that is characteristically located around blood vessels (perivascular) and in the connective tissue septa, rather than within the muscle fascicles themselves.",
    clinicalFeatures: "Presents with symmetric proximal muscle weakness (difficulty climbing stairs, combing hair) and characteristic skin findings. These include a heliotrope rash (purple discoloration of the upper eyelids), Gottron's papules (red, scaly papules over the knuckles), and a 'shawl and face' rash. Dysphagia is common. There is a strong association with underlying malignancy in adults (paraneoplastic syndrome), especially lung, ovarian, and GI cancers.",
    diagnosis: "Diagnosis is based on the combination of proximal weakness, characteristic skin rash, elevated muscle enzymes (CK, aldolase), and specific autoantibodies (e.g., anti-Jo-1, anti-Mi-2). Muscle biopsy showing perifascicular atrophy is confirmatory. EMG shows myopathic changes.",
    treatment: "First-line treatment is high-dose corticosteroids (e.g., Prednisone). Immunosuppressants like methotrexate or azathioprine are often added as steroid-sparing agents. All adults with dermatomyositis require a thorough age-appropriate cancer screening.",
    highYieldNote: "An autoimmune myopathy with a characteristic skin rash (heliotrope rash, Gottron's papules). Muscle biopsy shows perifascicular atrophy. Strongly associated with malignancy in adults.",
    filters: {
      etiology: ["Autoimmune", "Humoral", "Complement Deposition"],
      clinical: ["Proximal Weakness", "Heliotrope Rash", "Gottron's Papules", "Paraneoplastic"],
      diagnosis: ["Perifascicular Atrophy", "Elevated CK", "Anti-Mi-2", "Biopsy"],
      treatment: ["Corticosteroids", "Immunosuppressants", "Cancer Screening"]
    }
  },
  {
    id: "msk53",
    name: "Polymyositis",
    pathogenesis: "Polymyositis is an autoimmune inflammatory myopathy characterized by a cell-mediated immune response directly against muscle fibers. Unlike dermatomyositis, there is no significant vascular injury. The pathogenesis involves cytotoxic CD8+ T-cells that recognize and invade healthy, MHC class I-expressing muscle fibers, inducing necrosis and apoptosis. It is a T-cell mediated process.",
    morphology: "Muscle biopsy shows endomysial inflammation, where inflammatory cells (predominantly CD8+ T-cells and macrophages) are seen surrounding, invading, and destroying individual, non-necrotic muscle fibers. There is scattered muscle fiber necrosis and regeneration throughout the fascicle, without the perifascicular pattern of dermatomyositis.",
    clinicalFeatures: "Presents with symmetric proximal muscle weakness, identical to that seen in dermatomyositis, but without the characteristic skin rash. The onset is typically subacute, over weeks to months. Dysphagia and muscle pain (myalgias) can occur. The association with malignancy is much weaker than in dermatomyositis.",
    diagnosis: "Diagnosis is based on proximal weakness, elevated muscle enzymes (CK, aldolase), and myopathic EMG findings. Specific autoantibodies may be present (e.g., anti-Jo-1). Muscle biopsy showing endomysial inflammation with CD8+ T-cells invading muscle fibers is the key diagnostic feature. It is important to exclude other causes of myopathy.",
    treatment: "Treatment is similar to dermatomyositis, with high-dose corticosteroids being the first-line therapy, often followed by other immunosuppressants like methotrexate or azathioprine.",
    highYieldNote: "An autoimmune myopathy presenting with proximal weakness without a rash. It is a cell-mediated process where CD8+ T-cells directly attack muscle fibers, causing endomysial inflammation.",
    filters: {
      etiology: ["Autoimmune", "Cell-mediated", "CD8+ T-cells"],
      clinical: ["Symmetric Proximal Weakness", "No Rash", "Dysphagia"],
      diagnosis: ["Endomysial Inflammation", "Elevated CK", "Biopsy"],
      treatment: ["Corticosteroids", "Immunosuppressants"]
    }
  },
  {
    id: "msk54",
    name: "Inclusion Body Myositis",
    pathogenesis: "Inclusion Body Myositis (IBM) is the most common inflammatory myopathy in adults over 50. Its pathogenesis is complex and thought to involve both an inflammatory component (similar to polymyositis, with CD8+ T-cells invading muscle fibers) and a degenerative component. The degenerative aspect is characterized by the abnormal intracellular accumulation and aggregation of proteins (like beta-amyloid and tau), similar to what is seen in neurodegenerative diseases like Alzheimer's.",
    morphology: "Muscle biopsy shows several features: 1) Endomysial inflammation with CD8+ T-cells invading non-necrotic fibers (like polymyositis). 2) The pathognomonic finding of 'rimmed vacuoles'—intracellular vacuoles lined by basophilic granular material. 3) Eosinophilic cytoplasmic inclusions and filamentous inclusions (containing amyloid and tau) visible on electron microscopy.",
    clinicalFeatures: "Presents with an insidious onset of slowly progressive muscle weakness in older adults (>50). A key distinguishing feature is the pattern of weakness, which is often asymmetric and involves both proximal and distal muscles. Characteristic involvement includes the quadriceps (leading to falls) and the finger flexors (leading to weak grip). Dysphagia is very common and can be severe.",
    diagnosis: "Diagnosis is suspected in an older patient with slowly progressive, asymmetric weakness affecting quadriceps and finger flexors. Serum CK is only mildly elevated or can be normal. EMG shows mixed myopathic and neurogenic features. Muscle biopsy showing rimmed vacuoles and endomysial inflammation is diagnostic.",
    treatment: "Unlike dermatomyositis and polymyositis, Inclusion Body Myositis is notoriously resistant to immunosuppressive therapy. Corticosteroids and other immunosuppressants are generally ineffective. Management is supportive, focusing on physical and occupational therapy to maintain function and prevent falls.",
    highYieldNote: "The most common myopathy in patients over 50. Characterized by slowly progressive, asymmetric weakness of quadriceps and finger flexors. It is refractory to immunosuppressive therapy.",
    filters: {
      etiology: ["Inflammatory", "Degenerative", "Protein Aggregation"],
      clinical: ["Older Adult >50", "Asymmetric Weakness", "Finger Flexor Weakness", "Quadriceps Weakness"],
      diagnosis: ["Rimmed Vacuoles", "Normal/Mildly High CK", "Biopsy"],
      treatment: ["Refractory to Steroids", "Supportive Care"]
    }
  },
  {
    id: "msk55",
    name: "Denervation Atrophy",
    pathogenesis: "Denervation atrophy is the process of muscle fiber atrophy resulting from the loss of its connection to the lower motor neuron. Normal muscle fiber health and size are dependent on continuous neural input. When this input is lost (due to motor neuron disease like ALS, nerve root compression, or peripheral nerve injury), the muscle fiber loses its trophic support and undergoes profound atrophy.",
    morphology: "The histologic hallmark is group atrophy. Motor neurons innervate muscle fibers in a scattered, checkerboard pattern (Type 1 and Type 2 fibers are intermixed). When a motor neuron dies, all the fibers it innervates (its 'motor unit') will atrophy together, creating a cluster or group of atrophic fibers. Over time, surviving adjacent neurons can 'reinnervate' these denervated fibers, leading to 'fiber type grouping,' where large areas of the muscle are all of the same fiber type, instead of the normal checkerboard pattern.",
    clinicalFeatures: "Presents with muscle weakness, fasciculations (muscle twitches), and visible atrophy in the distribution of the affected nerve or motor neurons. Deep tendon reflexes are diminished or absent in the affected muscles.",
    diagnosis: "Electromyography (EMG) and Nerve Conduction Studies (NCS) are key for diagnosis. They show evidence of denervation (e.g., fibrillations, positive sharp waves) and can localize the lesion to the motor neuron, nerve root, or peripheral nerve. Muscle biopsy showing group atrophy and fiber type grouping is diagnostic.",
    treatment: "Treatment is directed at the underlying cause of the denervation, if possible. There is no treatment to reverse the muscle atrophy itself, other than reinnervation if the nerve can recover or be repaired. Physical therapy is used to maintain range of motion.",
    highYieldNote: "Muscle atrophy due to loss of nerve supply. The histologic hallmark is group atrophy, where clusters of muscle fibers atrophy together.",
    filters: {
      etiology: ["Loss of Innervation", "Motor Neuron Disease", "Nerve Injury"],
      clinical: ["Weakness", "Fasciculations", "Muscle Atrophy", "Decreased Reflexes"],
      diagnosis: ["Group Atrophy", "Fiber Type Grouping", "EMG/NCS"],
      treatment: ["Treat Underlying Cause", "Physical Therapy"]
    }
  },
  {
    id: "msk56",
    name: "Rhabdomyolysis",
    pathogenesis: "Rhabdomyolysis is a syndrome characterized by the rapid breakdown (lysis) of skeletal muscle fibers, leading to the release of intracellular contents, including myoglobin and creatine kinase (CK), into the bloodstream. It can be caused by a wide range of insults, including severe trauma (crush injury), extreme exertion, heat stroke, seizures, certain drugs (e.g., statins, cocaine), and infections. The massive release of myoglobin can overwhelm the kidneys' filtering capacity, leading to precipitation in the renal tubules, obstruction, and acute kidney injury (AKI).",
    morphology: "Muscle biopsy, if performed, shows widespread acute muscle fiber necrosis without a significant inflammatory infiltrate.",
    clinicalFeatures: "The classic triad is muscle pain (myalgias), weakness, and dark, reddish-brown urine (myoglobinuria). However, this triad is not always present. The most serious complication is acute kidney injury, which can be life-threatening. Other complications include severe hyperkalemia (from potassium release) leading to cardiac arrhythmias, and compartment syndrome.",
    diagnosis: "The hallmark laboratory finding is a massively elevated serum creatine kinase (CK) level, typically greater than 5,000 U/L and often exceeding 100,000 U/L. Urinalysis is positive for 'blood' on the dipstick (which detects heme), but microscopic analysis shows no red blood cells, indicating the presence of myoglobin. Serum potassium and creatinine should be closely monitored.",
    treatment: "The cornerstone of management is aggressive intravenous fluid resuscitation to maintain high urine output, flush out the myoglobin, and prevent acute kidney injury. Correction of electrolyte abnormalities (especially hyperkalemia) is critical. Dialysis may be required for severe AKI.",
    highYieldNote: "Rapid muscle breakdown leading to massive CK elevation and myoglobinuria. The most feared complication is myoglobin-induced acute kidney injury.",
    filters: {
      etiology: ["Crush Injury", "Extreme Exertion", "Statins", "Seizures"],
      clinical: ["Muscle Pain", "Weakness", "Dark Urine", "Acute Kidney Injury"],
      diagnosis: ["Massive CK Elevation", "Myoglobinuria", "Positive Blood on Dipstick"],
      treatment: ["IV Fluid Resuscitation", "Dialysis"]
    }
  },
  {
    id: "msk57",
    name: "Scoliosis",
    pathogenesis: "Scoliosis is a three-dimensional deformity of the spine characterized by a lateral curvature, typically combined with rotation of the vertebrae. The vast majority of cases (80%) are 'idiopathic,' meaning the cause is unknown, and this type most commonly develops in adolescent girls. Other causes can be congenital (due to malformed vertebrae), neuromuscular (e.g., in cerebral palsy or muscular dystrophy), or degenerative (in older adults).",
    morphology: "The spine shows a lateral curve in the coronal plane and a rotational component in the transverse plane. This results in asymmetry of the trunk, such as uneven shoulder heights, a prominent scapula, and an uneven waistline. The severity is measured by the Cobb angle on radiographs.",
    clinicalFeatures: "Most cases of idiopathic scoliosis are asymptomatic and are detected on routine school screenings or noticed by parents as trunk asymmetry. A prominent rib hump on one side when bending forward (Adam's forward bend test) is a classic sign. If severe (>50 degrees), it can lead to back pain, and very severe curves (>80-90 degrees) can cause restrictive lung disease and pulmonary hypertension.",
    diagnosis: "Diagnosis is made by physical examination (Adam's forward bend test) and confirmed with standing full-spine radiographs. The Cobb angle is measured on the x-ray to quantify the curve's magnitude and guide treatment.",
    treatment: "Treatment depends on the severity of the curve and the patient's skeletal maturity. Mild curves (<25 degrees) are typically observed. Moderate curves (25-45 degrees) in skeletally immature patients are treated with bracing to prevent progression. Severe curves (>45-50 degrees) often require surgical correction and spinal fusion.",
    highYieldNote: "A lateral curvature of the spine. Most cases are idiopathic in adolescent girls. The Adam's forward bend test is a key screening maneuver.",
    filters: {
      etiology: ["Idiopathic", "Congenital", "Neuromuscular"],
      clinical: ["Spinal Curvature", "Uneven Shoulders", "Rib Hump", "Asymptomatic"],
      diagnosis: ["Adam's Forward Bend Test", "Cobb Angle", "Radiograph"],
      treatment: ["Observation", "Bracing", "Spinal Fusion"]
    }
  },
  {
    id: "msk58",
    name: "Carpal Tunnel Syndrome",
    pathogenesis: "Carpal Tunnel Syndrome is the most common entrapment neuropathy, caused by the compression of the median nerve as it passes through the carpal tunnel in the wrist. The carpal tunnel is a narrow passageway formed by the carpal bones and the transverse carpal ligament. Any condition that reduces the size of the tunnel or increases the volume of its contents (e.g., inflammation of the flexor tendons, fluid retention in pregnancy, obesity, hypothyroidism, rheumatoid arthritis) can lead to increased pressure and compression of the nerve.",
    morphology: "Chronic compression leads to segmental demyelination of the median nerve, followed by axonal damage and wallerian degeneration in severe cases. The thenar muscles (abductor pollicis brevis, opponens pollicis) may show denervation atrophy.",
    clinicalFeatures: "Presents with pain, numbness, and tingling (paresthesias) in the distribution of the median nerve: the thumb, index finger, middle finger, and the radial half of the ring finger. Symptoms are often worse at night and can be relieved by shaking the hand ('flick sign'). In advanced cases, there is weakness of thumb abduction and opposition, and visible atrophy of the thenar eminence.",
    diagnosis: "Diagnosis is often clinical. Provocative tests like Phalen's maneuver (wrist flexion) and Tinel's sign (tapping over the nerve) can reproduce the symptoms. The definitive diagnostic test is nerve conduction studies (NCS), which will show slowed nerve conduction velocity across the wrist.",
    treatment: "Initial treatment is conservative, including wrist splinting (especially at night) and corticosteroid injections into the carpal tunnel to reduce inflammation. If conservative measures fail or there is evidence of thenar atrophy or nerve damage, surgical decompression by cutting the transverse carpal ligament (carpal tunnel release) is indicated.",
    highYieldNote: "Compression of the median nerve in the wrist, causing numbness and tingling in the first 3.5 digits. Symptoms are often worse at night. Nerve conduction studies are diagnostic.",
    filters: {
      etiology: ["Median Nerve Compression", "Entrapment Neuropathy"],
      clinical: ["Numbness in Digits 1-3.5", "Worse at Night", "Thenar Atrophy", "Flick Sign"],
      diagnosis: ["Phalen's Maneuver", "Tinel's Sign", "Nerve Conduction Studies"],
      treatment: ["Wrist Splinting", "Steroid Injection", "Surgical Release"]
    }
  },
  {
    id: "msk59",
    name: "Dupuytren Contracture",
    pathogenesis: "Dupuytren contracture is a progressive, benign fibroproliferative disorder of the palmar fascia of the hand. It is a form of superficial fibromatosis. The pathogenesis involves the transformation of normal fibroblasts into myofibroblasts, which then proliferate and deposit excess type III collagen. This process leads to the formation of nodules and thick cords in the palmar fascia, which gradually shorten and pull the fingers into a fixed flexed position.",
    morphology: "Grossly, there are firm nodules and thick, cord-like bands in the palmar fascia. Microscopically, early lesions are highly cellular with plump myofibroblasts (similar to nodular fasciitis), while later lesions become densely collagenous and hypocellular cords.",
    clinicalFeatures: "Typically affects older men of Northern European descent. It begins as a painless nodule in the palm, which slowly progresses to form a palpable cord. This cord contracts over time, pulling the affected finger (most commonly the ring and little fingers) into a flexion contracture at the MCP and PIP joints, making it impossible to straighten the finger. It is not typically painful.",
    diagnosis: "Diagnosis is purely clinical, based on the presence of the characteristic palmar nodules, cords, and flexion contractures.",
    treatment: "Treatment is indicated when the contracture becomes functionally limiting (e.g., the patient cannot place their hand flat on a table). Options include enzymatic fasciotomy (injection of collagenase to dissolve the cord), needle aponeurotomy, or surgical fasciectomy (excision of the diseased fascia).",
    highYieldNote: "A benign fibromatosis of the palmar fascia, leading to nodules, cords, and progressive flexion contractures of the ring and little fingers in older men.",
    filters: {
      etiology: ["Superficial Fibromatosis", "Myofibroblast Proliferation"],
      clinical: ["Palmar Nodule", "Flexion Contracture", "Ring/Little Finger", "Older Male"],
      diagnosis: ["Clinical Examination", "Palpable Cord"],
      treatment: ["Collagenase Injection", "Surgical Fasciectomy"]
    }
  },
  {
    id: "msk60",
    name: "Ganglion Cyst",
    pathogenesis: "A ganglion cyst is a non-neoplastic, fluid-filled sac that arises from a joint capsule or tendon sheath. It is the most common soft tissue mass of the hand and wrist. The pathogenesis is thought to involve myxoid degeneration of the connective tissue of the joint capsule or tendon sheath, which allows synovial fluid to leak out and collect in a cystic structure. The cyst has a one-way valve mechanism, allowing fluid in but not out.",
    morphology: "It is a firm, smooth, well-circumscribed cyst filled with thick, gelatinous, clear fluid. Importantly, it is a pseudocyst, as it lacks a true epithelial or synovial cell lining. The wall is composed of dense, compressed fibrous tissue.",
    clinicalFeatures: "Presents as a smooth, firm, round, non-tender lump, most commonly on the dorsal aspect of the wrist. The size may fluctuate, and it can cause aching pain, especially with wrist motion. It may also cause weakness or sensory changes if it compresses an adjacent nerve.",
    diagnosis: "Diagnosis is usually clinical. The cyst will transilluminate (light will pass through it). Ultrasound can confirm the cystic nature. Aspiration of the cyst yields the characteristic thick, gelatinous fluid.",
    treatment: "Many ganglion cysts are asymptomatic and can be observed, as some resolve spontaneously. If symptomatic, treatment options include aspiration (often combined with a steroid injection), which has a high recurrence rate, or surgical excision of the cyst and its stalk, which is more definitive.",
    highYieldNote: "The most common mass in the hand, typically a fluid-filled pseudocyst on the dorsal wrist, arising from myxoid degeneration of a joint capsule.",
    filters: {
      etiology: ["Myxoid Degeneration", "Joint Capsule/Tendon Sheath"],
      clinical: ["Wrist Mass", "Fluctuating Size", "Transilluminates"],
      diagnosis: ["Clinical Examination", "Ultrasound", "Aspiration of Gelatinous Fluid"],
      treatment: ["Observation", "Aspiration", "Surgical Excision"]
    }
  },
  {
    id: "msk61",
    name: "Tenosynovial Giant Cell Tumor (PVNS / GCTTS)",
    pathogenesis: "Tenosynovial Giant Cell Tumor (TGCT) is a benign but locally aggressive neoplasm of the synovium of joints, bursae, or tendon sheaths. It is driven by a specific translocation, t(1;2), which fuses the collagen VI alpha-3 gene (COL6A3) to the M-CSF gene (CSF1). This leads to a small population of neoplastic cells overexpressing CSF1, which then recruits a massive influx of non-neoplastic, CSF1-receptor-expressing cells (macrophages, osteoclast-like giant cells) that form the bulk of the tumor.",
    morphology: "There are two forms: 1) Diffuse type (formerly Pigmented Villonodular Synovitis, PVNS), which involves the entire synovium of a large joint (like the knee) with long, tangled, villous projections that are red-brown due to extensive hemosiderin deposition. 2) Localized type (formerly Giant Cell Tumor of Tendon Sheath, GCTTS), which forms a discrete, well-circumscribed nodule, typically on a tendon in the hand. Microscopically, both are composed of mononuclear cells, macrophages, foam cells, and multinucleated giant cells.",
    clinicalFeatures: "Diffuse type (PVNS) presents in a large joint (knee) with pain, swelling, and limited motion. Recurrent hemarthrosis (bleeding into the joint) is common. It is locally destructive to cartilage and bone. Localized type (GCTTS) presents as a slow-growing, painless, firm nodule on a finger.",
    diagnosis: "MRI is the imaging of choice, showing a synovial mass with characteristic low signal 'blooming' artifact on gradient-echo sequences due to the hemosiderin deposition. Biopsy confirms the diagnosis.",
    treatment: "Treatment is surgical synovectomy (for diffuse type) or simple excision (for localized type). Recurrence is common, especially for the diffuse type. Pexidartinib, a CSF1R inhibitor, is approved for symptomatic TGCT where surgery is not a good option.",
    highYieldNote: "A benign synovial neoplasm driven by CSF1 overexpression. The diffuse form (PVNS) affects large joints, while the localized form (GCTTS) affects finger tendons. Hemosiderin deposition is a key feature.",
    filters: {
      etiology: ["CSF1 Overexpression", "t(1;2) Translocation", "Synovial Neoplasm"],
      clinical: ["Knee Swelling", "Hemarthrosis", "Painless Finger Nodule"],
      diagnosis: ["Hemosiderin on MRI", "Biopsy", "Giant Cells"],
      treatment: ["Synovectomy", "Excision", "Pexidartinib"]
    }
  },
  {
    id: "msk62",
    name: "Intervertebral Disc Herniation",
    pathogenesis: "An intervertebral disc consists of a gelatinous central core (nucleus pulposus) surrounded by a tough, fibrous outer ring (annulus fibrosus). With age, the nucleus pulposus dehydrates and the annulus fibrosus develops degenerative tears. A disc herniation occurs when a fragment of the nucleus pulposus is extruded through a tear in the annulus, usually in the posterolateral direction where the annulus is weakest. This herniated material can then impinge upon or compress an adjacent spinal nerve root.",
    morphology: "The herniated disc material is a fragment of degenerated fibrocartilage and nucleus pulposus. Chronic nerve root compression can lead to inflammation, edema, and eventual fibrosis of the nerve root.",
    clinicalFeatures: "The most common sites are L4-L5 and L5-S1 in the lumbar spine, and C5-C6 and C6-C7 in the cervical spine. Lumbar herniation causes radiculopathy (nerve root pain), often presenting as sciatica—a sharp, shooting pain that radiates from the buttock down the posterior or lateral leg in the distribution of the affected nerve root. This can be associated with numbness, weakness (e.g., foot drop with an L5 radiculopathy), and diminished reflexes. The pain is often worsened by coughing, sneezing, or bending.",
    diagnosis: "Diagnosis is often clinical. The straight leg raise test is a sensitive provocative maneuver for lumbar radiculopathy. MRI is the gold standard imaging modality to visualize the disc herniation and its effect on the nerve roots.",
    treatment: "The vast majority of cases resolve with conservative management, including activity modification, physical therapy, and NSAIDs or oral steroids. Epidural steroid injections can provide significant pain relief. Surgery (microdiscectomy) is reserved for patients with progressive neurologic deficits (like worsening weakness) or intractable pain that fails conservative therapy.",
    highYieldNote: "Extrusion of the nucleus pulposus through the annulus fibrosus, most commonly posterolaterally, causing compression of a spinal nerve root and radicular pain (sciatica).",
    filters: {
      etiology: ["Disc Degeneration", "Nerve Root Compression"],
      clinical: ["Sciatica", "Radiculopathy", "Numbness", "Weakness", "Foot Drop"],
      diagnosis: ["Straight Leg Raise", "MRI"],
      treatment: ["Conservative Care", "Physical Therapy", "Epidural Injection", "Microdiscectomy"]
    }
  },
  {
    id: "msk63",
    name: "Hypertrophic Osteoarthropathy",
    pathogenesis: "Hypertrophic Osteoarthropathy (HOA) is a syndrome characterized by the triad of 1) digital clubbing, 2) periostitis (painful new bone formation on long bones), and 3) arthritis. It is most commonly a paraneoplastic syndrome, strongly associated with intrathoracic malignancies, especially non-small cell lung cancer. The pathogenesis is not fully understood but is thought to involve the release of growth factors (like PDGF and VEGF) from the tumor or from megakaryocytes that bypass the pulmonary circulation and impact the distal extremities, stimulating periosteal and connective tissue growth.",
    morphology: "Digital clubbing is the bulbous enlargement of the distal phalanges. Periostitis involves the deposition of new, reactive woven bone along the diaphysis of long bones like the tibia, fibula, radius, and ulna. The arthritis is a symmetric, non-erosive synovitis.",
    clinicalFeatures: "Presents with the gradual or rapid onset of digital clubbing and a deep, burning pain in the distal extremities, particularly the shins. The affected bones are tender to palpation. A symmetric polyarthritis, often affecting the ankles, knees, and wrists, may also be present. The onset of HOA may be the first sign of an underlying lung cancer.",
    diagnosis: "The diagnosis is suspected based on the clinical triad. Radiographs are key, showing the characteristic bilateral, symmetric, solid or lamellated periosteal reaction along the diaphysis of long bones. A chest x-ray or CT scan is mandatory to search for an underlying intrathoracic cause.",
    treatment: "Treatment is directed at the underlying cause. Successful treatment of the associated lung cancer often leads to a rapid resolution of the pain and radiographic changes of HOA. Symptomatic treatment includes NSAIDs.",
    highYieldNote: "A paraneoplastic syndrome (especially with lung cancer) causing the triad of digital clubbing, painful periostitis of long bones, and arthritis.",
    filters: {
      etiology: ["Paraneoplastic Syndrome", "Lung Cancer", "Growth Factors"],
      clinical: ["Digital Clubbing", "Periostitis", "Bone Pain", "Arthritis"],
      diagnosis: ["Periosteal Reaction on X-ray", "Chest X-ray/CT"],
      treatment: ["Treat Underlying Cancer", "NSAIDs"]
    }
  }
];

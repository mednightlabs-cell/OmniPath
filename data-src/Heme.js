const pathoData= 
[
  {
    id: "Heme1",
    name: "Iron Deficiency Anemia",
    etiology: ["Dietary Lack", "Blood Loss", "Malabsorption", "Increased Demand"],
    pathogenesis: "Iron is a critical component of heme, which in turn is essential for hemoglobin synthesis. Iron deficiency leads to decreased heme production, resulting in inadequate hemoglobin synthesis. This causes red blood cell progenitor cells in the bone marrow to undergo an extra division to try and maintain hemoglobin concentration, leading to the formation of small (microcytic) and pale (hypochromic) red blood cells. The deficiency progresses through stages: first, depletion of storage iron (decreased ferritin), followed by depletion of serum iron (decreased serum iron and % saturation), leading initially to a normocytic anemia and finally to a microcytic, hypochromic anemia.",
    morphology: "Gross: Pallor of skin and mucous membranes. Microscopic: On a peripheral blood smear, red blood cells are microcytic (MCV < 80 fL) and hypochromic (pale central area). There is an increased red cell distribution width (RDW), reflecting significant variation in RBC size (anisocytosis). Pencil cells (cigar-shaped RBCs) may be seen. The bone marrow shows erythroid hyperplasia with poorly hemoglobinized normoblasts.",
    clinicalFeatures: "Symptoms are related to hypoxia and include weakness, fatigue, and dyspnea. Other findings include pale conjunctiva and skin, headache, and lightheadedness. Specific signs associated with severe, long-standing iron deficiency include koilonychia (spoon-shaped nails), pica (craving for non-food substances like ice), and Plummer-Vinson syndrome (esophageal webs, atrophic glossitis, and anemia).",
    diagnosis: "Diagnosis is based on laboratory findings. The complete blood count (CBC) shows microcytic, hypochromic anemia with an increased RDW. Iron studies are key: low serum ferritin (most specific marker), low serum iron, high total iron-binding capacity (TIBC), and low transferrin saturation (<20%). Free erythrocyte protoporphyrin (FEP) is elevated.",
    treatment: "Treatment involves identifying and correcting the underlying cause of iron loss and replenishing iron stores. Oral iron supplementation with ferrous sulfate (e.g., 325 mg, providing 65 mg elemental iron, one to three times daily) is the standard first-line treatment. For patients who cannot tolerate or absorb oral iron, or in cases of severe anemia, intravenous iron preparations (e.g., ferric carboxymaltose, sodium ferric gluconate) are used. Blood transfusion is reserved for severe, symptomatic anemia or hemodynamic instability.",
    management: "Management focuses on correcting the underlying cause, such as treating gastrointestinal bleeding (e.g., from peptic ulcers or colon cancer) or managing menorrhagia in women. Dietary counseling may be beneficial, though dietary changes alone are often insufficient to correct an established deficiency. Follow-up iron studies are necessary to confirm repletion of iron stores, which may take several months after hemoglobin levels normalize.",
    prognosis: "The prognosis is generally excellent with iron supplementation, provided the underlying cause of the iron deficiency is identified and managed. Hemoglobin levels typically begin to rise within 1-2 weeks of starting treatment and normalize in 6-8 weeks. Failure to respond suggests non-compliance, malabsorption, or an incorrect diagnosis.",
    notes: "Iron deficiency is the most common nutritional deficiency and the most common cause of anemia worldwide.",
    filters: {
      etiology: ["Blood Loss", "Poor Diet", "Malabsorption"],
      "clinical": ["Fatigue", "Pallor", "Koilonychia", "Pica"],
      diagnosis: ["Low Ferritin", "High TIBC", "Microcytic Anemia", "Increased RDW"],
      treatment: ["Ferrous Sulfate", "IV Iron", "Correct Underlying Cause"]
    }
  },
  {
    id: "Heme2",
    name: "Anemia of Chronic Disease",
    etiology: ["Chronic Inflammation", "Autoimmune Disease", "Malignancy", "Chronic Infection"],
    pathogenesis: "Chronic inflammatory states trigger the release of cytokines like IL-6, which stimulates the liver to produce hepcidin. Hepcidin is the central regulator and works by degrading ferroportin, the protein that exports iron from enterocytes and macrophages. This 'iron sequestration' traps iron in macrophages and reduces its absorption from the gut, making it unavailable for erythropoiesis despite adequate body stores. Inflammatory cytokines also suppress erythropoietin (EPO) production and blunt the bone marrow's response to EPO, further impairing red blood cell production.",
    morphology: "Initially, the anemia is normocytic and normochromic. As the condition persists, it can evolve into a microcytic, hypochromic anemia, mimicking iron deficiency. The peripheral smear itself may appear unremarkable. Bone marrow examination reveals abundant stainable iron within macrophages, but this iron is absent from developing erythroblasts, reflecting the sequestration block.",
    clinicalFeatures: "Clinical features are primarily those of the underlying chronic disease (e.g., infection, autoimmune disorder, or cancer). The anemia itself is often mild to moderate and may cause non-specific symptoms like fatigue and weakness, which can be difficult to distinguish from the symptoms of the primary illness.",
    diagnosis: "Diagnosis requires the presence of a chronic inflammatory condition. Iron studies are key to differentiating it from iron deficiency anemia: serum iron and transferrin saturation are low, but in contrast to iron deficiency, serum ferritin is normal or increased (as it is an acute phase reactant) and total iron-binding capacity (TIBC) is low. The reticulocyte count is typically low.",
    treatment: "The primary goal is to treat the underlying chronic disease. The anemia itself often does not require direct treatment unless severe. In specific cases, such as anemia related to chronic kidney disease or chemotherapy, erythropoiesis-stimulating agents (ESAs) like recombinant erythropoietin may be used. Iron supplementation is generally not effective and should be avoided unless a concurrent true iron deficiency is also diagnosed.",
    management: "Management is focused on controlling the primary inflammatory or malignant condition. Blood transfusions are reserved for patients with severe, symptomatic anemia. It is critical to differentiate from true iron deficiency, as giving iron to a patient with anemia of chronic disease can be ineffective.",
    prognosis: "The prognosis is tied to the severity and manageability of the underlying chronic disease. The anemia typically resolves or improves if the primary condition is effectively treated. It is the second most common type of anemia worldwide, after iron deficiency anemia.",
    notes: "The key pathogenetic mechanism is increased hepcidin from the liver, which blocks iron transport by degrading ferroportin, leading to iron sequestration in macrophages.",
    filters: {
      etiology: ["Chronic Inflammation", "Malignancy", "Autoimmune", "Infection"],
      "clinical": ["Fatigue", "Weakness", "Symptoms of Underlying Disease"],
      diagnosis: ["High Ferritin", "Low TIBC", "Low Serum Iron", "Normocytic Anemia"],
      treatment: ["Treat Underlying Disease", "Erythropoietin", "ESAs"]
    }
  },
  {
    id: "Heme3",
    name: "Sideroblastic Anemia",
    etiology: ["Genetic (e.g., ALAS2 mutation)", "Acquired (Myelodysplastic Syndrome)", "Reversible (Alcohol, Lead, Isoniazid, Copper Deficiency)"],
    pathogenesis: "Sideroblastic anemia results from defective protoporphyrin synthesis, a key component of heme. This defect prevents the incorporation of iron into protoporphyrin to form heme. Consequently, iron accumulates in the mitochondria of erythroid precursors. This process can be due to congenital defects in enzymes like ALA synthase (the rate-limiting step in porphyrin synthesis) or acquired causes such as alcohol, lead poisoning, or myelodysplastic syndromes that disrupt heme synthesis.",
    morphology: "The pathognomonic finding is the presence of ring sideroblasts in the bone marrow, which are erythroblasts with iron-laden mitochondria encircling the nucleus, visible with a Prussian blue stain. The peripheral blood smear can show a dimorphic population of red blood cells: both normocytic and microcytic cells. Basophilic stippling and Pappenheimer bodies (iron-containing inclusions) may also be seen in red blood cells.",
    clinicalFeatures: "Symptoms are typical of anemia, including fatigue, weakness, and dyspnea. Due to iron overload, patients may develop signs of hemochromatosis, such as liver damage (cirrhosis), heart problems, and diabetes mellitus. Acquired forms in the elderly may be associated with features of myelodysplastic syndrome.",
    diagnosis: "Diagnosis is confirmed by a bone marrow biopsy showing ring sideroblasts (≥15% of erythroblasts). Iron studies are characteristic of iron overload: high serum iron, high serum ferritin, and high transferrin saturation. In contrast, total iron-binding capacity (TIBC) is normal or decreased. The anemia can be microcytic (especially in congenital forms) or macrocytic (common in acquired forms).",
    treatment: "Treatment depends on the cause. For reversible causes, removal of the offending agent (e.g., stopping alcohol or isoniazid) is key. Some congenital forms, particularly X-linked sideroblastic anemia, may respond to high doses of pyridoxine (Vitamin B6), a cofactor for ALA synthase. For severe anemia, blood transfusions may be necessary, which requires management of subsequent iron overload with chelation therapy. Allogeneic stem cell transplantation is a potential curative option for severe congenital forms or high-risk MDS.",
    management: "Management involves supportive care, including transfusions for symptomatic anemia and iron chelation (e.g., deferoxamine, deferasirox) to prevent organ damage from iron overload. Genetic counseling is important for hereditary forms. Patients with acquired sideroblastic anemia as part of a myelodysplastic syndrome require monitoring for transformation to acute myeloid leukemia.",
    prognosis: "The prognosis is highly variable. Reversible forms have a good prognosis once the toxin is removed. Patients with congenital forms responsive to pyridoxine can have a normal life expectancy. Those with myelodysplastic syndrome-related sideroblastic anemia have a more guarded prognosis, with a risk of progression to acute leukemia.",
    notes: "The hallmark of sideroblastic anemia is the ring sideroblast, an erythroid precursor with iron-loaded mitochondria forming a perinuclear ring, resulting from defective protoporphyrin synthesis.",
    filters: {
      etiology: ["ALAS2 Mutation", "Myelodysplastic Syndrome", "Alcohol Abuse", "Lead Poisoning"],
      "clinical": ["Anemia Symptoms", "Iron Overload", "Hepatosplenomegaly"],
      diagnosis: ["Ring Sideroblasts", "High Ferritin", "High Serum Iron", "Prussian Blue Stain"],
      treatment: ["Pyridoxine (B6)", "Stop Offending Agent", "Blood Transfusion", "Chelation Therapy"]
    }
  },
  {
    id: "Heme4",
    name: "Alpha-Thalassemia",
    etiology: ["Gene Deletion", "Inherited Genetic Disorder"],
    pathogenesis: "Alpha-thalassemia is caused by gene deletions on chromosome 16, leading to decreased or absent synthesis of alpha-globin chains. A deficiency in alpha chains leads to an excess of other chains. In adults, excess beta chains form unstable tetramers called Hemoglobin H (β4). In fetuses, excess gamma chains form Hemoglobin Barts (γ4). These abnormal tetramers are unstable, precipitate within red cells, and cause membrane damage, leading to ineffective erythropoiesis and extravascular hemolysis by splenic macrophages.",
    morphology: "Peripheral blood smear shows microcytic, hypochromic red blood cells with significant anisocytosis and poikilocytosis, including target cells. In Hemoglobin H disease, Heinz bodies (precipitated β4 tetramers) can be visualized with supravital stains. In Hydrops Fetalis, the blood is filled with erythroblasts. Bone marrow shows marked erythroid hyperplasia.",
    clinicalFeatures: "Clinical severity directly correlates with the number of deleted alpha-globin genes (out of four total): \n· 1 gene deletion (α-thalassemia minima): Asymptomatic silent carrier. \n· 2 gene deletions (α-thalassemia minor/trait): Mild microcytic anemia, usually asymptomatic. \n· 3 gene deletions (Hemoglobin H Disease): Moderate to severe microcytic, hypochromic anemia, splenomegaly, and jaundice. Patients experience chronic hemolytic anemia. \n· 4 gene deletions (Hydrops Fetalis/Hb Barts): Incompatible with extrauterine life. Severe fetal anemia leads to massive edema, ascites, and death in utero or shortly after birth.",
    diagnosis: "Diagnosis is based on CBC showing microcytic anemia with a normal or low RDW. Iron studies are normal. Hemoglobin electrophoresis is normal in 1 and 2 gene deletion carriers. Diagnosis of HbH disease is made by seeing a fast-migrating HbH band on electrophoresis. Genetic testing (DNA analysis) is the definitive method to confirm the diagnosis and determine the number of gene deletions.",
    treatment: "1 and 2 gene deletion carriers require no treatment, but genetic counseling is important. Patients with Hemoglobin H disease require supportive care, including folate supplementation and avoidance of oxidative drugs. Blood transfusions are needed during periods of increased stress or severe anemia. Splenectomy may be considered if splenomegaly is severe. Hydrops fetalis is lethal.",
    management: "Management for HbH disease involves regular monitoring of hemoglobin levels, managing iron overload from transfusions with chelation therapy, and genetic counseling for family planning. Avoidance of sulfonamides and other oxidative stressors is recommended.",
    prognosis: "Prognosis is excellent for silent carriers and those with alpha-thalassemia trait. Patients with HbH disease have a variable course but generally have a good prognosis with appropriate supportive care. Hydrops fetalis is fatal.",
    notes: "Alpha-thalassemia is primarily caused by gene deletions, and its clinical severity is directly proportional to the number of alpha-globin genes deleted (from one to four).",
    filters: {
      etiology: ["Gene Deletion", "Chromosome 16", "Inherited"],
      "clinical": ["Microcytic Anemia", "Splenomegaly", "Hydrops Fetalis", "Asymptomatic Carrier"],
      diagnosis: ["Normal Electrophoresis (Trait)", "HbH on Electrophoresis", "DNA Analysis", "Microcytosis"],
      treatment: ["Folate", "Blood Transfusion", "Splenectomy", "Genetic Counseling"]
    }
  },
  {
    id: "Heme5",
    name: "Beta-Thalassemia",
    etiology: ["Point Mutations", "Inherited Genetic Disorder"],
    pathogenesis: "Beta-thalassemia is caused by point mutations in the beta-globin gene on chromosome 11, leading to reduced (β+) or absent (β0) synthesis of beta-globin chains. The resulting deficiency in beta chains causes a relative excess of alpha-globin chains. These unpaired alpha chains are highly unstable, precipitate within erythroid precursors in the bone marrow, and form insoluble inclusions. This leads to severe membrane damage, causing massive ineffective erythropoiesis (intramedullary destruction of RBC precursors) and extravascular hemolysis of mature RBCs in the spleen.",
    morphology: "Peripheral smear in β-thalassemia major shows severe microcytic, hypochromic anemia with extreme anisopoikilocytosis, including prominent target cells, teardrop cells, and basophilic stippling. Nucleated red blood cells are common. Skull X-rays may show a 'crewcut' appearance due to massive erythroid hyperplasia expanding the marrow space. Hepatosplenomegaly is prominent.",
    clinicalFeatures: "· Beta-Thalassemia Minor (Trait, one mutant allele): Usually asymptomatic with mild microcytic anemia. \n· Beta-Thalassemia Major (Cooley Anemia, two mutant alleles): Presents in infancy (around 6 months) as fetal hemoglobin (HbF) declines. Severe, transfusion-dependent anemia, jaundice, and massive hepatosplenomegaly. Marrow expansion leads to skeletal deformities ('chipmunk facies'). Without transfusions, death occurs in early childhood. With transfusions, iron overload (hemosiderosis) is the major cause of morbidity and mortality.",
    diagnosis: "Diagnosis is suspected with severe microcytic anemia (MCV < 70). Hemoglobin electrophoresis is key: \n· Beta-Thalassemia Minor: Shows an increased level of HbA2 (>3.5%) and sometimes slightly elevated HbF. \n· Beta-Thalassemia Major: Shows little to no HbA, with HbF being the predominant hemoglobin, and a variable amount of HbA2. Genetic testing confirms the specific mutations.",
    treatment: "Beta-thalassemia minor requires no treatment, only genetic counseling. Beta-thalassemia major requires lifelong, regular blood transfusions. This inevitably leads to iron overload, which must be managed with aggressive iron chelation therapy (e.g., deferoxamine, deferasirox). Splenectomy may be performed to reduce transfusion requirements. Allogeneic hematopoietic stem cell transplantation is the only curative option.",
    management: "Long-term management of β-thalassemia major involves a multidisciplinary team to manage transfusions, chelation, and complications of iron overload (e.g., cardiac failure, endocrinopathies). Regular monitoring of iron levels (ferritin, liver MRI) is crucial.",
    prognosis: "Prognosis for the minor form is excellent. For the major form, with modern transfusion and chelation therapy, survival has dramatically improved into the 3rd to 5th decades, but morbidity from iron overload remains high.",
    notes: "The key pathophysiology in β-thalassemia is the precipitation of excess, unpaired alpha-globin chains, leading to massive ineffective erythropoiesis in the bone marrow.",
    filters: {
      etiology: ["Point Mutation", "Chromosome 11", "Inherited"],
      "clinical": ["Severe Microcytic Anemia", "Hepatosplenomegaly", "Crewcut Skull X-ray", "Chipmunk Facies"],
      diagnosis: ["Increased HbA2 (Minor)", "Increased HbF (Major)", "Hemoglobin Electrophoresis", "Microcytosis"],
      treatment: ["Blood Transfusion", "Iron Chelation", "Stem Cell Transplant", "Splenectomy"]
    }
  },
  {
    id: "Heme6",
    name: "Megaloblastic Anemia (B12 Deficiency)",
    etiology: ["Pernicious Anemia", "Malabsorption (Crohn's)", "Gastrectomy", "Insufficient Intake (Veganism)", "Diphyllobothrium latum"],
    pathogenesis: "Vitamin B12 (cobalamin) is a cofactor for two reactions: the conversion of methylmalonyl-CoA to succinyl-CoA and the conversion of homocysteine to methionine, which regenerates tetrahydrofolate (THF). A deficiency of B12 leads to impaired DNA synthesis due to a 'folate trap'—folate becomes trapped as methyl-THF. This causes nuclear-cytoplasmic asynchrony in rapidly dividing cells, leading to their enlargement (megaloblasts) and intramedullary death (ineffective erythropoiesis). The buildup of methylmalonyl-CoA is thought to cause abnormal fatty acid synthesis in the myelin sheath, leading to neurological deficits.",
    morphology: "The peripheral blood smear shows macro-ovalocytes (large, oval-shaped RBCs) and hypersegmented neutrophils (nuclei with 6 or more lobes). The MCV is typically >100 fL. The bone marrow is hypercellular and contains megaloblasts, which are large erythroid precursors with fine, immature-appearing chromatin despite mature cytoplasm.",
    clinicalFeatures: "Patients present with symptoms of anemia (fatigue, weakness, dyspnea). They may also have a sore, beefy-red tongue (atrophic glossitis). The hallmark of B12 deficiency is subacute combined degeneration of the spinal cord, causing symmetric numbness, tingling, loss of vibration and position sense, and spastic paresis. Dementia or neuropsychiatric changes can also occur.",
    diagnosis: "Diagnosis is based on a CBC showing macrocytic anemia (MCV > 100) and a peripheral smear with hypersegmented neutrophils. Serum B12 levels will be low. Elevated levels of both serum methylmalonic acid (MMA) and homocysteine are highly specific for B12 deficiency. For pernicious anemia, antibodies against intrinsic factor or parietal cells can be detected.",
    treatment: "Treatment involves parenteral or high-dose oral vitamin B12 supplementation. Intramuscular injections of cyanocobalamin or hydroxocobalamin are traditionally used, especially when neurological symptoms are present. Treatment is lifelong for conditions like pernicious anemia. Neurological symptoms may be irreversible if treatment is delayed.",
    management: "Management includes identifying and addressing the underlying cause (e.g., dietary changes for vegans). It is critical to rule out B12 deficiency before treating a megaloblastic anemia with folate alone, as this can correct the anemia but allow the neurological damage to progress.",
    prognosis: "The hematologic abnormalities are completely reversible with treatment. The prognosis for neurological symptoms is variable and depends on their duration and severity before treatment was initiated.",
    notes: "B12 deficiency is unique among anemias for causing subacute combined degeneration of the spinal cord due to the accumulation of methylmalonic acid, which disrupts myelin synthesis.",
    filters: {
      etiology: ["Pernicious Anemia", "Vegan Diet", "Gastrectomy", "Crohn's Disease"],
      "clinical": ["Macrocytic Anemia", "Hypersegmented Neutrophils", "Neurological Deficits", "Glossitis"],
      diagnosis: ["Low Serum B12", "High MMA", "High Homocysteine", "Anti-Intrinsic Factor Ab"],
      treatment: ["Parenteral B12", "IM Cobalamin", "High-Dose Oral B12"]
    }
  },
  {
    id: "Heme7",
    name: "Megaloblastic Anemia (Folate Deficiency)",
    etiology: ["Inadequate Diet (Alcoholism)", "Increased Demand (Pregnancy, Hemolysis)", "Malabsorption (Celiac Disease)", "Drugs (Methotrexate, Phenytoin)"],
    pathogenesis: "Folate (Vitamin B9) is essential for the synthesis of purines and thymidylate, which are building blocks for DNA. A deficiency of folate directly impairs DNA replication and cell division. This leads to a nuclear-cytoplasmic asynchrony in rapidly dividing cells, resulting in megaloblastic changes and ineffective erythropoiesis in the bone marrow, identical to that seen in B12 deficiency. Unlike B12 deficiency, folate deficiency does not lead to a buildup of methylmalonic acid, and therefore does not cause neurological damage.",
    morphology: "The morphological findings are identical to those of vitamin B12 deficiency. The peripheral blood smear shows macro-ovalocytes and hypersegmented neutrophils. The MCV is >100 fL. The bone marrow is hypercellular with prominent megaloblasts.",
    clinicalFeatures: "Patients present with non-specific symptoms of anemia, such as fatigue, pallor, and shortness of breath. They may also have glossitis (a sore, red tongue). Crucially, there are no neurological symptoms, which distinguishes it clinically from B12 deficiency. Folate deficiency in pregnancy is a major risk factor for neural tube defects (e.g., spina bifida) in the developing fetus.",
    diagnosis: "Diagnosis is based on a CBC showing macrocytic anemia and a peripheral smear with hypersegmented neutrophils. Serum folate levels are low. Red cell folate is a better indicator of body stores. Serum homocysteine levels are elevated, but serum methylmalonic acid (MMA) levels are normal. This pattern (normal MMA, high homocysteine) is diagnostic for folate deficiency.",
    treatment: "Treatment consists of oral folic acid supplementation. The response is usually rapid. It is critical to rule out a coexisting B12 deficiency before starting folate, as folate can mask the hematologic signs of B12 deficiency while allowing the neurological damage to progress.",
    management: "Management involves correcting the underlying cause, such as improving diet, managing malabsorption, or adjusting medications. Prophylactic folate is given during pregnancy to prevent neural tube defects. Patients with chronic hemolytic anemias may also require supplementation.",
    prognosis: "The prognosis is excellent, and the anemia is fully corrected with supplementation.",
    notes: "Folate deficiency causes a megaloblastic anemia identical to B12 deficiency but is distinguished by the absence of neurological symptoms and a normal methylmalonic acid (MMA) level.",
    filters: {
      etiology: ["Poor Diet", "Alcoholism", "Pregnancy", "Methotrexate"],
      "clinical": ["Macrocytic Anemia", "Hypersegmented Neutrophils", "Glossitis", "No Neurologic Symptoms"],
      diagnosis: ["Low Serum Folate", "Normal MMA", "High Homocysteine", "Macrocytosis"],
      treatment: ["Oral Folic Acid", "Dietary Improvement"]
    }
  },
  {
    id: "Heme8",
    name: "Non-Megaloblastic Macrocytic Anemia",
    etiology: ["Liver Disease", "Alcoholism", "Hypothyroidism", "Reticulocytosis"],
    pathogenesis: "This is a heterogeneous group of disorders where macrocytosis (high MCV) occurs without impaired DNA synthesis (i.e., non-megaloblastic). In liver disease and alcoholism, the mechanism is thought to involve alterations in red cell membrane lipids, specifically an increase in cholesterol and phospholipids, which expands the membrane surface area and results in a larger cell. In hypothyroidism, the mechanism is poorly understood. Reticulocytosis causes a high MCV because reticulocytes are inherently larger than mature RBCs.",
    morphology: "The key feature distinguishing it from megaloblastic anemia is the appearance of the red blood cells and neutrophils. The RBCs are large but typically round (macrocytes), not oval (macro-ovalocytes). Crucially, hypersegmented neutrophils are absent. In liver disease, target cells (codocytes) and acanthocytes (spur cells) may be present.",
    clinicalFeatures: "Clinical features are dominated by the underlying condition (e.g., signs of liver failure like jaundice and ascites, or symptoms of hypothyroidism like cold intolerance and fatigue). The anemia itself is usually mild to moderate and may be asymptomatic. Alcoholism can also cause macrocytosis directly, independent of liver disease or folate deficiency.",
    diagnosis: "The diagnosis is one of exclusion after ruling out B12 and folate deficiencies. The CBC shows an elevated MCV (>100 fL). The peripheral smear is critical, showing large, round macrocytes without hypersegmented neutrophils. Vitamin B12, folate, MMA, and homocysteine levels are all normal. Liver function tests, thyroid stimulating hormone (TSH) levels, and a reticulocyte count should be performed to identify the underlying cause.",
    treatment: "Treatment is directed at the underlying disorder. This may include alcohol cessation, management of liver disease, or thyroid hormone replacement for hypothyroidism. The macrocytosis will resolve if the primary condition is successfully treated.",
    management: "Management focuses entirely on the primary cause. For example, in a patient with alcohol-induced macrocytosis, the most important intervention is abstinence from alcohol.",
    prognosis: "The prognosis depends entirely on the underlying condition. The macrocytosis itself is a laboratory finding and does not independently affect prognosis.",
    notes: "The defining feature of non-megaloblastic macrocytic anemia is the presence of large, round macrocytes on the peripheral smear without the hypersegmented neutrophils that characterize megaloblastic anemias.",
    filters: {
      etiology: ["Liver Disease", "Alcoholism", "Hypothyroidism", "Reticulocytosis"],
      "clinical": ["Round Macrocytes", "No Hypersegmented Neutrophils", "Symptoms of Underlying Disease"],
      diagnosis: ["High MCV", "Normal B12/Folate", "Normal MMA", "Absence of Hypersegmented Neutrophils"],
      treatment: ["Treat Underlying Cause", "Alcohol Cessation", "Thyroid Replacement"]
    }
  },
  {
    id: "Heme9",
    name: "Aplastic Anemia",
    etiology: ["Idiopathic (Autoimmune)", "Drugs (Chloramphenicol)", "Chemicals (Benzene)", "Viral Infections (Parvovirus B19, Hepatitis)", "Inherited (Fanconi Anemia)"],
    pathogenesis: "Aplastic anemia is a bone marrow failure syndrome characterized by pancytopenia and marrow hypoplasia. The most common cause is idiopathic and thought to be autoimmune, where autoreactive T-cells target and destroy hematopoietic stem cells. An activated Th1-type T-cell response leads to the production of cytokines like interferon-gamma (IFN-γ) and tumor necrosis factor (TNF), which induce the apoptosis of hematopoietic stem and progenitor cells. Direct injury to stem cells by drugs, radiation, or viruses can also be a cause.",
    morphology: "The hallmark is a profoundly hypocellular or 'empty' bone marrow, where hematopoietic tissue is largely replaced by fat cells. The peripheral blood smear shows pancytopenia: severe normocytic, normochromic anemia; neutropenia; and thrombocytopenia. Reticulocyte count is near zero (reticulocytopenia). There are no abnormal or malignant cells present in the blood or marrow.",
    clinicalFeatures: "Clinical manifestations are a direct result of pancytopenia. \n· Anemia leads to progressive weakness, pallor, and dyspnea. \n· Thrombocytopenia causes petechiae, ecchymoses, and mucosal bleeding (e.g., gingival bleeding, epistaxis). \n· Neutropenia leads to recurrent, severe infections, often with fever and chills. Splenomegaly is characteristically absent.",
    diagnosis: "Diagnosis is suspected in a patient with pancytopenia. The reticulocyte count must be low. The definitive diagnosis is made by bone marrow biopsy, which demonstrates marked hypocellularity (e.g., <25% cellularity) with a predominance of fat cells. It is crucial to exclude other causes of pancytopenia, such as myelodysplastic syndromes or marrow infiltration.",
    treatment: "Treatment depends on age and severity. For young patients (<50 years) with a matched sibling donor, allogeneic hematopoietic stem cell transplantation (HSCT) is the treatment of choice. For older patients or those without a donor, the standard treatment is immunosuppressive therapy (IST) with a combination of anti-thymocyte globulin (ATG) and cyclosporine. Supportive care with blood transfusions and prophylactic antibiotics is critical.",
    management: "Management involves rigorous supportive care to manage the complications of pancytopenia, including transfusions, and prompt, aggressive treatment of infections. Patients undergoing IST require monitoring for drug toxicity and response. Iron overload from chronic transfusions may require chelation therapy.",
    prognosis: "Without treatment, severe aplastic anemia is rapidly fatal. With HSCT, cure rates can exceed 80-90% in younger patients. Immunosuppressive therapy can lead to remission in 60-70% of patients, but relapse and evolution to myelodysplastic syndrome or PNH can occur.",
    notes: "Aplastic anemia is defined by pancytopenia in the peripheral blood and a hypocellular, fatty bone marrow, most commonly caused by an autoimmune T-cell attack on hematopoietic stem cells.",
    filters: {
      etiology: ["Autoimmune", "Idiopathic", "Drugs", "Fanconi Anemia"],
      "clinical": ["Pancytopenia", "Bleeding", "Infections", "Fatigue"],
      diagnosis: ["Hypocellular Marrow", "Empty Marrow", "Pancytopenia", "Low Reticulocytes"],
      treatment: ["Stem Cell Transplant", "Immunosuppressive Therapy", "ATG", "Cyclosporine"]
    }
  },

  {
    id: "Heme10",
    name: "Hereditary Spherocytosis",
    etiology: ["Inherited Genetic Disorder", "Autosomal Dominant"],
    pathogenesis: "Hereditary spherocytosis is caused by inherited defects in proteins that form the red blood cell membrane skeleton, such as ankyrin, spectrin, or band 3. These proteins are essential for maintaining the biconcave shape of the RBC. The defect destabilizes the lipid bilayer, causing the cell to lose membrane fragments over time. This progressive membrane loss forces the cell to assume the shape with the lowest surface area-to-volume ratio: a sphere. These rigid, non-deformable spherocytes are trapped and destroyed by macrophages in the cords of Billroth of the spleen, leading to extravascular hemolysis.",
    morphology: "The hallmark of the peripheral blood smear is the presence of spherocytes—small, dark-staining (hyperchromic) red blood cells that lack central pallor. The mean corpuscular hemoglobin concentration (MCHC) is characteristically elevated due to membrane loss and dehydration. Reticulocytosis is present. The bone marrow shows normoblastic erythroid hyperplasia.",
    clinicalFeatures: "The classic triad of symptoms is anemia, splenomegaly, and jaundice. The severity is highly variable. Many patients have mild, compensated hemolysis. Complications include aplastic crises (often triggered by parvovirus B19 infection) and the formation of bilirubin gallstones (cholelithiasis) due to chronic hyperbilirubinemia.",
    diagnosis: "Diagnosis is suspected based on the presence of spherocytes on the smear and a family history. The MCHC is typically high. The definitive diagnostic test is the osmotic fragility test, which shows increased RBC fragility in hypotonic saline solutions. Newer tests like flow cytometry with eosin-5-maleimide (EMA) binding are more specific.",
    treatment: "For mild cases, no treatment may be necessary other than folate supplementation. For moderate to severe cases, splenectomy is the definitive treatment. Removing the spleen eliminates the primary site of hemolysis, which corrects the anemia. However, the spherocytes persist, and patients become susceptible to overwhelming sepsis from encapsulated bacteria (e.g., Streptococcus pneumoniae).",
    management: "Management includes folate supplementation for all patients. Post-splenectomy management is critical and involves lifelong prophylactic antibiotics (especially in children) and vaccinations against encapsulated organisms. Patients should be monitored for complications like gallstones.",
    prognosis: "The prognosis is generally excellent. With splenectomy, patients with severe disease can lead a normal life, albeit with an increased risk of infection.",
    notes: "The core defect is in RBC membrane skeleton proteins (e.g., ankyrin, spectrin), leading to the formation of non-deformable spherocytes that are destroyed in the spleen (extravascular hemolysis).",
    filters: {
      etiology: ["Ankyrin Defect", "Spectrin Defect", "Autosomal Dominant", "Inherited"],
      "clinical": ["Spherocytes", "Splenomegaly", "Jaundice", "High MCHC"],
      diagnosis: ["Osmotic Fragility Test", "High MCHC", "EMA Binding Test", "Spherocytes"],
      treatment: ["Splenectomy", "Folate Supplementation", "Vaccinations"]
    }
  },
  {
    id: "Heme11",
    name: "Hereditary Elliptocytosis",
    etiology: ["Inherited Genetic Disorder", "Autosomal Dominant"],
    pathogenesis: "Hereditary elliptocytosis (HE) is caused by mutations in genes encoding red blood cell membrane skeletal proteins, most commonly spectrin or protein 4.1. These defects disrupt the horizontal interactions within the cytoskeleton, impairing the ability of the RBC to deform and then recoil back to its normal biconcave shape. As RBCs pass through capillaries, they are stretched into an elliptical shape but fail to return to normal, becoming permanently elongated. In most cases, these elliptocytes are not significantly fragile and hemolysis is mild or absent. In more severe forms, the membrane is unstable, leading to fragmentation and extravascular hemolysis in the spleen.",
    morphology: "The defining feature on the peripheral blood smear is the presence of elliptocytes or ovalocytes, which are elongated, cigar-shaped red blood cells. In the majority of cases (>90%), this is the only finding. In more severe, hemolytic variants, poikilocytosis with RBC fragments and spherocytes may also be seen.",
    clinicalFeatures: "Over 90% of individuals with HE are asymptomatic, and the condition is an incidental finding on a blood smear. A minority of patients (~10%) have a chronic hemolytic anemia of variable severity, with symptoms like anemia, jaundice, and splenomegaly. A rare, severe variant called hereditary pyropoikilocytosis (HPP) presents in infancy with a severe, transfusion-dependent hemolytic anemia and bizarre RBC morphology.",
    diagnosis: "Diagnosis is made by identifying the characteristic elliptocytes on the peripheral blood smear, often in the context of a positive family history. The osmotic fragility test is usually normal, distinguishing it from spherocytosis. Molecular genetic testing can identify the specific mutation but is not typically required for diagnosis.",
    treatment: "The vast majority of patients require no treatment. For the small subset of patients with significant chronic hemolysis, treatment is similar to hereditary spherocytosis: folate supplementation to support erythropoiesis and splenectomy for severe, symptomatic anemia. Splenectomy is effective at reducing hemolysis and correcting the anemia.",
    management: "Most individuals require no specific management. For those with hemolytic disease, management involves folate supplementation and post-splenectomy precautions (vaccinations, prophylactic antibiotics) if a splenectomy is performed. Genetic counseling may be offered.",
    prognosis: "The prognosis for the common, asymptomatic form is excellent with a normal lifespan. For those with hemolytic disease, the prognosis is also very good, especially if managed with splenectomy.",
    notes: "Hereditary elliptocytosis is a defect in RBC cytoskeletal proteins (usually spectrin) that impairs membrane recoil, resulting in elongated, elliptical red blood cells; it is asymptomatic in over 90% of cases.",
    filters: {
      etiology: ["Spectrin Defect", "Protein 4.1 Defect", "Autosomal Dominant", "Inherited"],
      "clinical": ["Elliptocytes", "Asymptomatic", "Hemolytic Anemia (Rare)", "Splenomegaly (Rare)"],
      diagnosis: ["Elliptocytes on Smear", "Normal Osmotic Fragility", "Family History"],
      treatment: ["No Treatment (Usually)", "Folate", "Splenectomy (Severe Cases)"]
    }
  },
  {
    id: "Heme12",
    name: "Glucose-6-Phosphate Dehydrogenase (G6PD) Deficiency",
    etiology: ["X-Linked Recessive", "Inherited Enzyme Deficiency"],
    pathogenesis: "G6PD is the rate-limiting enzyme in the pentose phosphate pathway, the only source of NADPH in red blood cells. NADPH is essential for regenerating reduced glutathione (GSH), which protects the cell from oxidative damage. In G6PD deficiency, low levels of NADPH impair this protective mechanism. When exposed to an oxidative stressor (e.g., certain drugs, infections, or fava beans), hemoglobin becomes oxidized and precipitates within the RBCs to form Heinz bodies. These Heinz bodies damage the cell membrane, leading to intravascular hemolysis. Additionally, splenic macrophages 'pluck out' the Heinz bodies, creating 'bite cells' and contributing to extravascular hemolysis.",
    morphology: "During a hemolytic episode, the peripheral blood smear shows RBC fragments (schistocytes) and 'bite cells' (degmacytes), which are RBCs with a semicircular portion of the membrane removed. Heinz bodies are not visible on a standard Wright-Giemsa stain but can be seen with a supravital stain like crystal violet. Between episodes, the blood smear is typically normal.",
    clinicalFeatures: "Most individuals are asymptomatic until exposed to an oxidative trigger. The classic presentation is an acute episode of hemolysis 2-3 days after exposure, leading to sudden onset of jaundice, dark urine (hemoglobinuria), back pain, and anemia. The severity depends on the specific G6PD variant. The African variant (G6PD A-) results in milder hemolysis affecting older RBCs, while the Mediterranean variant is more severe.",
    diagnosis: "Diagnosis is suspected in a patient with acute hemolysis after an oxidative trigger. The key is to measure G6PD enzyme activity. Importantly, this test can be falsely normal during or immediately after a hemolytic episode because the older, G6PD-deficient cells have been destroyed, and the circulating young reticulocytes have higher enzyme levels. Therefore, testing should be repeated several weeks after the episode has resolved. The presence of Heinz bodies and bite cells on the smear is highly suggestive.",
    treatment: "The most important treatment is avoidance of known oxidative triggers, including fava beans, antimalarials (primaquine), sulfonamides, and dapsone. Acute hemolytic episodes are self-limited. Supportive care, including hydration, is usually sufficient. Blood transfusions may be necessary in cases of severe, life-threatening anemia.",
    management: "Management is centered on patient education about avoiding triggers. Screening before prescribing certain drugs is important in high-prevalence populations. Genetic counseling can be offered.",
    prognosis: "The prognosis is excellent as long as triggers are avoided. The hemolytic episodes, while dramatic, are typically self-resolving.",
    notes: "G6PD deficiency provides a protective advantage against Plasmodium falciparum malaria. The key pathology is oxidative damage to RBCs leading to Heinz body formation and hemolysis.",
    filters: {
      etiology: ["X-Linked Recessive", "Enzyme Deficiency", "Oxidative Stress"],
      "clinical": ["Episodic Hemolysis", "Jaundice", "Dark Urine", "Bite Cells", "Heinz Bodies"],
      diagnosis: ["Low G6PD Activity", "Heinz Body Stain", "Bite Cells on Smear"],
      treatment: ["Avoid Triggers", "Supportive Care", "Blood Transfusion (Severe)"]
    }
  },
  {
    id: "Heme13",
    name: "Pyruvate Kinase Deficiency",
    etiology: ["Autosomal Recessive", "Inherited Enzyme Deficiency"],
    pathogenesis: "Pyruvate kinase (PK) is a key enzyme in the glycolytic pathway, catalyzing the final step that produces ATP. Red blood cells, lacking mitochondria, are entirely dependent on glycolysis for their ATP supply. ATP is crucial for maintaining ion gradients across the RBC membrane via the Na+/K+ ATPase pump. In PK deficiency, reduced ATP production leads to pump failure, causing an efflux of potassium and water from the cell. This cellular dehydration results in rigid, contracted RBCs that are subsequently destroyed by macrophages in the spleen and liver (extravascular hemolysis).",
    morphology: "The peripheral blood smear is often unremarkable but may show polychromasia due to marked reticulocytosis. Echinocytes (burr cells) may be seen due to cellular dehydration. Unlike G6PD deficiency, there are no Heinz bodies or bite cells. The bone marrow shows marked erythroid hyperplasia.",
    clinicalFeatures: "PK deficiency causes a chronic, lifelong hemolytic anemia of variable severity, ranging from mild and fully compensated to severe and transfusion-dependent. Symptoms include neonatal jaundice (which can be severe enough to cause kernicterus), anemia, splenomegaly, and an increased risk of bilirubin gallstones. Unlike G6PD deficiency, hemolysis is chronic, not episodic.",
    diagnosis: "Diagnosis is suspected in a patient with a chronic non-spherocytic hemolytic anemia. The key diagnostic test is a direct measurement of pyruvate kinase enzyme activity in red blood cells. A very high reticulocyte count in the face of a stable anemia is a classic clue. Genetic testing can identify the specific mutations.",
    treatment: "Treatment is largely supportive. Folate supplementation is important to fuel the high rate of erythropoiesis. Blood transfusions are given as needed for severe anemia. Splenectomy can be beneficial in reducing hemolysis and transfusion requirements, but it does not cure the disease. Allogeneic hematopoietic stem cell transplant is a curative option for the most severe cases.",
    management: "Management involves regular monitoring for complications such as iron overload from transfusions (requiring chelation) and gallstones. Post-splenectomy patients require appropriate vaccinations and infection precautions.",
    prognosis: "Prognosis is variable. Most patients have a mild to moderate anemia and a normal lifespan. Those with severe disease requiring frequent transfusions face more complications related to iron overload.",
    notes: "PK deficiency is the most common enzymatic defect of the glycolytic pathway and causes a chronic extravascular hemolytic anemia due to failed ATP production in RBCs.",
    filters: {
      etiology: ["Autosomal Recessive", "Enzyme Deficiency", "Glycolysis Defect"],
      "clinical": ["Chronic Hemolysis", "Splenomegaly", "Jaundice", "High Reticulocytes"],
      diagnosis: ["Low PK Enzyme Activity", "Chronic Non-Spherocytic Hemolysis"],
      treatment: ["Supportive Care", "Transfusions", "Splenectomy", "Folate"]
    }
  },
  {
    id: "Heme14",
    name: "Sickle Cell Disease",
    etiology: ["Autosomal Recessive", "Point Mutation (HbS)"],
    pathogenesis: "Sickle cell disease is caused by a single point mutation in the beta-globin gene, leading to the substitution of glutamic acid with valine at the 6th position, forming hemoglobin S (HbS). Under conditions of deoxygenation, HbS molecules polymerize into long, rigid fibers that deform the red blood cell into a characteristic sickle shape. This sickling has two major consequences: 1) Chronic hemolysis: The rigid, damaged sickle cells have a shortened lifespan and are destroyed in the spleen and circulation. 2) Vaso-occlusion: The inflexible sickle cells clog small blood vessels, leading to ischemia, pain crises, and end-organ damage.",
    morphology: "The peripheral blood smear shows sickle cells (drepanocytes), which are elongated, crescent-shaped red blood cells. Target cells and Howell-Jolly bodies (nuclear remnants indicating functional asplenia) are also characteristic. Reticulocytosis is present. Over time, repeated splenic infarcts lead to autosplenectomy, resulting in a shrunken, fibrotic spleen.",
    clinicalFeatures: "Manifestations begin in infancy as HbF levels decline. Patients suffer from chronic hemolytic anemia. The hallmark is recurrent, severe pain crises (vaso-occlusive crises) affecting bones, chest, and abdomen. Complications include: Acute chest syndrome (a leading cause of death), stroke, avascular necrosis of bone, priapism, renal papillary necrosis, and increased susceptibility to infection by encapsulated organisms (due to functional asplenia).",
    diagnosis: "Diagnosis is often made via newborn screening. Hemoglobin electrophoresis is the gold standard, showing predominantly HbS and no HbA in sickle cell anemia (HbSS). Sickle cell trait (HbAS) will show both HbA and HbS. A sickle solubility test can be used for rapid screening, but it does not distinguish between disease and trait.",
    treatment: "Management is complex and multidisciplinary. Hydroxyurea is a mainstay of treatment; it increases levels of protective HbF, reducing sickling and crises. Chronic blood transfusions are used for stroke prevention and severe disease. Acute pain crises are managed with hydration, oxygen, and aggressive opioid analgesia. Allogeneic hematopoietic stem cell transplantation is the only curative therapy but is limited by donor availability and toxicity.",
    management: "Prophylactic penicillin in children until age 5 and routine vaccinations (especially for encapsulated bacteria) are critical to prevent sepsis. Folic acid supplementation is given. Patients are monitored for organ damage (e.g., via transcranial doppler for stroke risk).",
    prognosis: "Prognosis has improved significantly, with many patients now living into their 40s and 50s. However, morbidity from chronic organ damage remains high, and lifespan is still significantly reduced compared to the general population.",
    notes: "The fundamental problem is the polymerization of deoxygenated HbS, leading to both chronic hemolysis and acute vaso-occlusion. Heterozygous state (sickle cell trait) confers protection against malaria.",
    filters: {
      etiology: ["Autosomal Recessive", "Beta-Globin Mutation", "HbS"],
      "clinical": ["Vaso-occlusive Crisis", "Pain Crisis", "Acute Chest Syndrome", "Autosplenectomy"],
      diagnosis: ["Hemoglobin Electrophoresis", "Sickle Cells", "Howell-Jolly Bodies"],
      treatment: ["Hydroxyurea", "Blood Transfusion", "Stem Cell Transplant", "Opioids"]
    }
  },
  {
    id: "Heme15",
    name: "Paroxysmal Nocturnal Hemoglobinuria (PNH)",
    etiology: ["Acquired Somatic Mutation", "PIGA Gene Mutation"],
    pathogenesis: "PNH is caused by an acquired somatic mutation in the PIGA gene in a hematopoietic stem cell. The PIGA gene is essential for synthesizing glycosylphosphatidylinositol (GPI) anchors, which tether dozens of proteins to the cell surface. The absence of GPI anchors leads to a deficiency of complement-regulating proteins, most importantly CD55 (decay-accelerating factor) and CD59 (membrane inhibitor of reactive lysis). Without these protectors, red blood cells (and other blood cells) are highly susceptible to destruction by the complement system, leading to chronic, complement-mediated intravascular hemolysis.",
    morphology: "The peripheral blood smear is often non-specific, showing normocytic anemia. Evidence of hemolysis (polychromasia, spherocytes) may be present. Bone marrow is often hypocellular, as PNH frequently arises in the setting of aplastic anemia. Hemosiderinuria (iron in urine) is common due to chronic intravascular hemolysis.",
    clinicalFeatures: "The classic triad is: 1) Intravascular hemolytic anemia: Can cause fatigue, dyspnea, and characteristic dark (cola-colored) urine in the morning due to nocturnal hemolysis. 2) Thrombosis: A leading cause of death. Venous thromboses occur in unusual sites like hepatic (Budd-Chiari syndrome), portal, or cerebral veins. 3) Pancytopenia: Due to underlying bone marrow failure, leading to infections and bleeding.",
    diagnosis: "The gold standard for diagnosis is flow cytometry on peripheral blood, which demonstrates the absence of GPI-anchored proteins (like CD55 and CD59) on the surface of red blood cells and granulocytes. The presence of a PNH clone on two different cell lines (e.g., granulocytes and monocytes) is required for diagnosis.",
    treatment: "Eculizumab (and newer long-acting versions like ravulizumab) is a monoclonal antibody that binds to complement protein C5, preventing its cleavage and the formation of the membrane attack complex. This effectively stops the intravascular hemolysis and dramatically reduces thrombosis risk. Supportive care includes iron and folate supplementation. Anticoagulation is used to treat or prevent thrombosis. Allogeneic stem cell transplantation is the only curative therapy and is reserved for severe cases with significant bone marrow failure.",
    management: "Patients on C5 inhibitors require vaccination against Neisseria meningitidis, as they are at high risk for infection. Management also involves monitoring for thrombotic events and progression of bone marrow failure.",
    prognosis: "Before C5 inhibitors, the median survival was 10-15 years, with thrombosis being the main cause of death. With eculizumab, hemolysis is controlled, quality of life improves, and survival is now approaching that of the general population.",
    notes: "PNH is the only hemolytic anemia caused by an acquired genetic defect, resulting in the absence of complement-protective GPI-anchored proteins (CD55, CD59) on blood cells.",
    filters: {
      etiology: ["PIGA Mutation", "Acquired", "Somatic Mutation"],
      "clinical": ["Intravascular Hemolysis", "Thrombosis", "Pancytopenia", "Dark Urine"],
      diagnosis: ["Flow Cytometry", "Absent CD55", "Absent CD59"],
      treatment: ["Eculizumab", "C5 Inhibitor", "Stem Cell Transplant", "Anticoagulation"]
    }
  },
  {
    id: "Heme16",
    name: "Microangiopathic Hemolytic Anemia (MAHA)",
    etiology: ["TTP", "HUS", "DIC", "HELLP Syndrome", "Malignant Hypertension", "Cancer"],
    pathogenesis: "MAHA is a form of intravascular hemolysis resulting from mechanical shearing of red blood cells as they pass through obstructed small blood vessels (arterioles and capillaries). The underlying pathology involves the formation of microthrombi, composed of platelets and fibrin, within the microvasculature. As RBCs are forced through these partially occluded vessels at high shear stress, they are fragmented, leading to the formation of schistocytes. This process consumes platelets, often resulting in concurrent thrombocytopenia.",
    morphology: "The pathognomonic finding on the peripheral blood smear is the presence of schistocytes (red blood cell fragments), which may appear as helmet cells, triangles, or other bizarre shapes. Polychromasia (due to reticulocytosis) and thrombocytopenia are also typically seen. Signs of hemolysis are present: increased LDH, low haptoglobin, and increased unconjugated bilirubin.",
    clinicalFeatures: "Clinical features depend on the underlying cause (e.g., fever, neurologic symptoms, and renal failure in TTP; renal failure and bloody diarrhea in HUS). All forms share evidence of intravascular hemolysis (anemia, jaundice, hemoglobinuria) and often thrombocytopenia (petechiae, bleeding). The severity can range from mild to life-threatening.",
    diagnosis: "The diagnosis of MAHA is made by identifying schistocytes on the peripheral blood smear in a patient with anemia and thrombocytopenia. A negative direct antiglobulin test (Coombs test) is crucial to rule out autoimmune hemolytic anemia. Laboratory tests will show signs of intravascular hemolysis (high LDH, low haptoglobin). Further investigation is required to determine the specific underlying cause (e.g., ADAMTS13 activity for TTP, Shiga toxin assay for HUS).",
    treatment: "Treatment is directed at the underlying cause. For TTP, the cornerstone is plasma exchange (plasmapheresis) to remove autoantibodies and replenish ADAMTS13. For typical HUS, treatment is supportive, focusing on renal function. For DIC, the priority is treating the underlying trigger (e.g., sepsis, trauma). Platelet transfusions are generally contraindicated in TTP and HUS as they can 'fuel the fire' and worsen thrombosis.",
    management: "Management involves urgent identification and treatment of the primary disorder. Supportive care includes red blood cell transfusions for severe anemia and management of organ dysfunction (e.g., dialysis for renal failure).",
    prognosis: "Prognosis is highly dependent on the underlying cause and the speed of diagnosis and treatment. Untreated TTP has a mortality rate of over 90%, which drops to 10-20% with prompt plasma exchange. Prognosis for typical HUS in children is generally good with supportive care.",
    notes: "The hallmark of MAHA is the presence of schistocytes on the peripheral blood smear, which are fragmented RBCs caused by mechanical shearing in thrombotic-occluded small vessels.",
    filters: {
      etiology: ["TTP", "HUS", "DIC", "Mechanical Shearing"],
      "clinical": ["Schistocytes", "Thrombocytopenia", "Anemia", "Renal Failure"],
      diagnosis: ["Schistocytes on Smear", "Negative Coombs Test", "High LDH", "Low Haptoglobin"],
      treatment: ["Plasma Exchange (TTP)", "Supportive Care (HUS)", "Treat Underlying Cause"]
    }
  },
  {
    id: "Heme17",
    name: "Macroangiopathic Hemolytic Anemia",
    etiology: ["Mechanical Heart Valve", "Left Ventricular Assist Device (LVAD)", "Aortic Stenosis"],
    pathogenesis: "This is a form of traumatic, intravascular hemolysis caused by mechanical shearing of red blood cells as they pass over a damaged or artificial surface in the large vessels or heart. High-velocity blood flow and turbulence across a prosthetic valve or stenotic native valve generate sufficient shear stress to physically rupture the RBCs. This is distinct from MAHA, as it does not involve microthrombi in small vessels.",
    morphology: "The peripheral blood smear shows schistocytes (RBC fragments), similar to MAHA, though they may be less numerous. Polychromasia from reticulocytosis is present. Unlike most causes of MAHA, the platelet count is typically normal.",
    clinicalFeatures: "Patients may be asymptomatic or present with symptoms of anemia (fatigue, dyspnea). Jaundice and dark urine (hemoglobinuria) can occur with significant hemolysis. A new or worsening heart murmur may be present, particularly in cases of paravalvular leak around a prosthetic valve.",
    diagnosis: "Diagnosis is suspected in a patient with a prosthetic heart valve or severe valvular disease who develops signs of intravascular hemolysis. The key findings are schistocytes on the peripheral smear, elevated LDH, low haptoglobin, and a normal platelet count. A direct Coombs test is negative. Echocardiography is essential to evaluate the structure and function of the valve or device.",
    treatment: "Treatment for mild, compensated hemolysis is often observation with iron and folate supplementation. For severe, transfusion-dependent hemolysis, the only definitive treatment is surgical correction of the underlying cardiac issue, such as repairing a paravalvular leak or replacing a malfunctioning prosthetic valve.",
    management: "Management involves monitoring the degree of hemolysis and anemia. Blood transfusions are given as needed. Medical management to reduce cardiac workload (e.g., afterload reduction) may provide some benefit but is not curative.",
    prognosis: "The prognosis is generally good if the hemolysis is mild. In severe cases requiring surgical intervention, the prognosis depends on the risks and success of the cardiac surgery.",
    notes: "Macroangiopathic hemolysis is characterized by mechanical RBC fragmentation from high shear stress in the heart or great vessels (e.g., prosthetic valves), leading to schistocytes with a normal platelet count.",
    filters: {
      etiology: ["Prosthetic Heart Valve", "Aortic Stenosis", "LVAD", "Shear Stress"],
      "clinical": ["Schistocytes", "Anemia", "Normal Platelet Count", "Heart Murmur"],
      diagnosis: ["Schistocytes on Smear", "Normal Platelets", "Echocardiogram"],
      treatment: ["Valve Replacement", "Surgical Repair", "Supportive Care"]
    }
  },
  {
    id: "Heme18",
    name: "Polycythemia Vera (Primary)",
    etiology: ["Somatic Mutation (JAK2 V617F)", "Myeloproliferative Neoplasm"],
    pathogenesis: "Polycythemia Vera (PV) is a myeloproliferative neoplasm (MPN) characterized by the clonal proliferation of hematopoietic stem cells, leading to overproduction of all three myeloid lineages, but most prominently red blood cells (erythrocytosis). Over 95% of cases are caused by a specific activating point mutation in the JAK2 gene (V617F). The JAK2 kinase is a critical signaling molecule for the erythropoietin (EPO) receptor. The mutation makes the hematopoietic progenitors hypersensitive to or independent of growth factors like EPO, leading to uncontrolled proliferation.",
    morphology: "The peripheral blood shows an absolute increase in red blood cell mass (erythrocytosis), often accompanied by thrombocytosis (high platelets) and leukocytosis (high WBCs). The bone marrow is hypercellular for age, showing panmyelosis (hyperplasia of erythroid, granulocytic, and megakaryocytic precursors).",
    clinicalFeatures: "Many patients are asymptomatic at diagnosis. Symptoms are often related to hyperviscosity from the increased red cell mass and include headache, dizziness, tinnitus, and visual disturbances. A classic symptom is aquagenic pruritus (intense itching after a warm bath or shower), thought to be related to mast cell degranulation. Patients may present with thrombosis (e.g., stroke, MI, Budd-Chiari syndrome) or bleeding. A ruddy complexion (plethora) and splenomegaly are common physical findings.",
    diagnosis: "Diagnosis is based on WHO criteria, which require: 1) High hemoglobin/hematocrit. 2) Hypercellular bone marrow with panmyelosis. 3) Presence of the JAK2 V617F mutation. A key supportive finding is a very low or undetectable serum erythropoietin (EPO) level, as the endogenous EPO production is suppressed by the high red cell count.",
    treatment: "The primary goal is to reduce the risk of thrombosis. The mainstay of treatment is therapeutic phlebotomy to maintain a target hematocrit below 45%. Low-dose aspirin is given to all patients to inhibit platelet aggregation. For high-risk patients (e.g., age >60 or history of thrombosis), cytoreductive therapy with hydroxyurea is added. JAK inhibitors like ruxolitinib may be used for patients with refractory symptoms or significant splenomegaly.",
    management: "Management involves lifelong monitoring of blood counts, controlling cardiovascular risk factors (hypertension, hyperlipidemia), and managing symptoms like pruritus. There is a long-term risk of transformation to myelofibrosis or acute myeloid leukemia (AML).",
    prognosis: "PV is an indolent but chronic disease. With treatment, median survival is prolonged, often exceeding 15-20 years. Thrombosis is the major cause of morbidity and mortality.",
    notes: "PV is a JAK2 mutation-driven myeloproliferative neoplasm causing absolute erythrocytosis, characterized by a low serum EPO level and a high risk of thrombosis.",
    filters: {
      etiology: ["JAK2 V617F Mutation", "Myeloproliferative Neoplasm"],
      "clinical": ["High Hematocrit", "Aquagenic Pruritus", "Thrombosis", "Splenomegaly", "Plethora"],
      diagnosis: ["JAK2 Mutation", "Low Serum EPO", "High Hemoglobin", "Hypercellular Marrow"],
      treatment: ["Phlebotomy", "Low-Dose Aspirin", "Hydroxyurea", "Ruxolitinib"]
    }
  },

  {
    id: "Heme19",
    name: "Secondary Polycythemia",
    etiology: ["Hypoxia (High Altitude, COPD)", "EPO-Secreting Tumors", "Exogenous EPO Use"],
    pathogenesis: "Secondary polycythemia is an absolute increase in red blood cell mass caused by elevated levels of erythropoietin (EPO). It can be divided into two types: \n1) Appropriate (Physiologic): An adaptive response to systemic hypoxia. Conditions like chronic lung disease (COPD), cyanotic heart disease, or living at high altitude cause low blood oxygen, which stimulates the kidneys to produce more EPO to increase the oxygen-carrying capacity of the blood. \n2) Inappropriate (Pathologic): EPO levels are high for non-physiologic reasons, most commonly due to an EPO-secreting tumor (e.g., renal cell carcinoma, hepatocellular carcinoma, hemangioblastoma) or exogenous administration of EPO (doping).",
    morphology: "The peripheral blood shows erythrocytosis (increased red blood cells). Unlike Polycythemia Vera, the white blood cell and platelet counts are typically normal. The bone marrow shows isolated erythroid hyperplasia, not the panmyelosis seen in PV.",
    clinicalFeatures: "Symptoms are related to hyperviscosity and the underlying cause. Patients may experience headache, dizziness, and plethora. In appropriate polycythemia, signs of the underlying hypoxic condition (e.g., dyspnea in COPD) will be prominent. In inappropriate polycythemia, symptoms of the underlying tumor (e.g., hematuria in renal cell carcinoma) may be present. Aquagenic pruritus and significant splenomegaly are generally absent, distinguishing it from PV.",
    diagnosis: "The key to diagnosis is demonstrating an elevated red cell mass with a high serum EPO level. This immediately distinguishes it from Polycythemia Vera, where EPO is suppressed. The JAK2 mutation is absent. Once high EPO is confirmed, the next step is to determine if the cause is appropriate (measure blood oxygen saturation) or inappropriate (abdominal imaging to look for tumors).",
    treatment: "Treatment is focused on the underlying cause. For hypoxia-driven polycythemia, this may involve oxygen therapy for COPD or moving to a lower altitude. For tumor-related polycythemia, resection of the tumor can be curative. If the underlying cause cannot be corrected and the patient is symptomatic from hyperviscosity, therapeutic phlebotomy may be used cautiously.",
    management: "Management involves addressing the primary condition. For example, optimizing pulmonary function in a COPD patient. Monitoring hematocrit levels is important, especially if phlebotomy is required.",
    prognosis: "The prognosis is entirely dependent on the underlying cause. It is generally good if the hypoxia can be corrected or the tumor can be removed. The erythrocytosis itself is a secondary phenomenon.",
    notes: "Secondary polycythemia is an EPO-driven increase in red cell mass, which is confirmed by finding a high serum EPO level, in contrast to the low EPO level seen in Polycythemia Vera.",
    filters: {
      etiology: ["Hypoxia", "COPD", "High Altitude", "Renal Cell Carcinoma", "EPO Secreting Tumor"],
      "clinical": ["High Hematocrit", "Symptoms of Hypoxia", "Normal Platelets"],
      diagnosis: ["High Serum EPO", "Negative JAK2", "Normal WBC/Platelets"],
      treatment: ["Treat Underlying Cause", "Oxygen Therapy", "Tumor Resection", "Phlebotomy"]
    }
  },
  {
    id: "Heme20",
    name: "Leukocytosis",
    etiology: ["Infection", "Inflammation", "Corticosteroids", "Stress", "Malignancy"],
    pathogenesis: "Leukocytosis is an increase in the total number of white blood cells in the circulation. The mechanism depends on the specific cell type: \n· Neutrophilia: Most common. Caused by bacterial infections or inflammation, which trigger release of neutrophils from the bone marrow post-mitotic pool and stimulate production via cytokines (G-CSF). Corticosteroids cause demargination of neutrophils from the vessel walls. \n· Lymphocytosis: Typically caused by viral infections (e.g., EBV, CMV), where T-cells proliferate in response to infected cells. \n· Eosinophilia: Associated with allergic reactions (Type I hypersensitivity) and parasitic infections, driven by IL-5.",
    morphology: "The peripheral blood smear shows an increased number of the specific leukocyte type. In neutrophilia due to infection, 'left shift' (increased bands and earlier precursors), toxic granulations, and Döhle bodies may be seen in the neutrophils, indicating a robust marrow response.",
    clinicalFeatures: "Clinical features are those of the underlying condition. For example, fever and localized pain in a bacterial infection, or wheezing and hives in an allergic reaction. The leukocytosis itself is a laboratory finding and does not typically cause symptoms unless extreme (hyperleukocytosis), which can lead to hyperviscosity and leukostasis.",
    diagnosis: "Diagnosis is made by a complete blood count (CBC) with differential, which shows an elevated WBC count and identifies the specific cell line that is increased (neutrophils, lymphocytes, etc.). The clinical context is essential to interpret the finding. A peripheral smear review is important to assess for reactive changes (like toxic granulations) versus blast cells that would suggest leukemia.",
    treatment: "Treatment is directed at the underlying cause of the leukocytosis. This involves antibiotics for bacterial infections, management of inflammatory conditions, or removal of an offending drug. The leukocyte count will normalize as the primary condition resolves.",
    management: "Management consists of identifying and treating the primary disorder. No specific management is needed for the leukocytosis itself, as it is a reactive and appropriate physiological response.",
    prognosis: "The prognosis depends entirely on the underlying cause.",
    notes: "Leukocytosis is a reactive increase in white blood cells, most commonly neutrophilia in response to bacterial infection or inflammation. It is a sign of an underlying condition, not a disease in itself.",
    filters: {
      etiology: ["Bacterial Infection", "Viral Infection", "Allergy", "Corticosteroids", "Inflammation"],
      "clinical": ["High WBC Count", "Fever", "Symptoms of Infection"],
      diagnosis: ["CBC with Differential", "Peripheral Smear", "Left Shift"],
      treatment: ["Treat Underlying Cause", "Antibiotics"]
    }
  },
  {
    id: "Heme21",
    name: "Leukopenia",
    etiology: ["Drugs (Chemotherapy)", "Severe Infection (Sepsis)", "Aplastic Anemia", "Autoimmune Disease (Lupus)", "Hypersplenism"],
    pathogenesis: "Leukopenia is a decrease in the total number of circulating white blood cells. The mechanism depends on the cause: \n· Decreased Production: Bone marrow can be suppressed by cytotoxic drugs (chemotherapy), radiation, or infiltrated by tumors. Aplastic anemia involves stem cell failure. \n· Increased Destruction/Consumption: In severe infections (sepsis), consumption of neutrophils can outpace production. Autoimmune conditions (e.g., SLE, Felty syndrome) can involve autoantibodies against neutrophils. \n· Sequestration: Hypersplenism can lead to trapping of all blood cell types, including WBCs, in an enlarged spleen.",
    morphology: "The peripheral blood smear confirms a reduced number of white blood cells, most commonly neutrophils (neutropenia). The morphology of the remaining cells may be normal or show features of the underlying disease. A bone marrow biopsy is often necessary to assess cellularity and rule out primary marrow disorders.",
    clinicalFeatures: "The most significant clinical feature is an increased risk of infection, particularly when the absolute neutrophil count (ANC) falls below 500 cells/μL (severe neutropenia). Patients may present with fever, mouth sores (mucositis), and frequent or severe bacterial and fungal infections. If other cell lines are also low (pancytopenia), symptoms of anemia and thrombocytopenia will also be present.",
    diagnosis: "Diagnosis is made by a CBC with differential showing a low WBC count. Calculating the absolute neutrophil count (ANC = WBC x %neutrophils) is critical for risk stratification. The clinical history (e.g., recent chemotherapy) is vital. A bone marrow aspirate and biopsy are often required to evaluate the cause, distinguishing between decreased production and peripheral destruction.",
    treatment: "Treatment is directed at the underlying cause. If drug-induced, the offending agent should be stopped. In cases of severe neutropenia with fever (febrile neutropenia), this is a medical emergency requiring immediate broad-spectrum antibiotics. Granulocyte colony-stimulating factor (G-CSF, e.g., filgrastim) can be used to stimulate neutrophil production in the bone marrow, particularly in the setting of chemotherapy.",
    management: "Management focuses on infection prevention and prompt treatment. This includes patient education on hygiene, avoiding sick contacts, and seeking immediate medical attention for fever. In severe cases, prophylactic antibiotics or antifungals may be used.",
    prognosis: "Prognosis depends on the cause, severity, and duration of the leukopenia. Drug-induced neutropenia is often reversible, while neutropenia from aplastic anemia or advanced leukemia has a more guarded prognosis.",
    notes: "Neutropenia is the most common and clinically significant form of leukopenia, placing patients at high risk for severe bacterial and fungal infections. An absolute neutrophil count (ANC) < 500 is considered severe.",
    filters: {
      etiology: ["Chemotherapy", "Sepsis", "Aplastic Anemia", "Autoimmune"],
      "clinical": ["Infections", "Fever", "Mucositis", "Low ANC"],
      diagnosis: ["Low WBC Count", "Low ANC", "Bone Marrow Biopsy"],
      treatment: ["Stop Offending Drug", "Antibiotics", "G-CSF (Filgrastim)"]
    }
  },
  {
    id: "Heme22",
    name: "Leukemoid Reaction",
    etiology: ["Severe Infection (e.g., C. difficile)", "Sepsis", "Malignancy (Paraneoplastic)", "Severe Hemorrhage/Hemolysis"],
    pathogenesis: "A leukemoid reaction is an extreme, reactive neutrophilic leukocytosis (WBC count typically > 50,000/μL) that mimics chronic myeloid leukemia (CML). It is a benign, exaggerated bone marrow response to a significant physiologic stress, such as a severe infection, inflammation, or malignancy. The stress triggers a massive release of cytokines (like G-CSF), leading to a profound stimulation of granulopoiesis and the release of not only mature neutrophils but also earlier precursors ('left shift') into the blood.",
    morphology: "The peripheral blood smear shows a very high WBC count with marked neutrophilia and a 'left shift' (increased bands, metamyelocytes, and myelocytes). However, unlike CML, very early precursors like blasts and promyelocytes are rare (<1-2%). The neutrophils often show prominent toxic granulations and Döhle bodies, which are signs of a reactive process and are typically absent in CML. The bone marrow is hypercellular but shows orderly maturation.",
    clinicalFeatures: "The clinical features are those of the severe underlying condition causing the reaction (e.g., high fever and diarrhea in C. difficile colitis, or signs of malignancy). The extreme leukocytosis itself is usually asymptomatic.",
    diagnosis: "The key diagnostic challenge is distinguishing a leukemoid reaction from CML. The leukocyte alkaline phosphatase (LAP) score is a crucial test: it is high in a leukemoid reaction (as the reactive neutrophils are functionally active) but very low in CML. The presence of toxic granulations and Döhle bodies also favors a reactive process. Definitive exclusion of CML is done by testing for the BCR-ABL fusion gene (Philadelphia chromosome), which is present in CML and absent in a leukemoid reaction.",
    treatment: "No direct treatment is needed for the leukemoid reaction itself. The focus is entirely on identifying and aggressively treating the underlying cause (e.g., antibiotics for sepsis, surgery for a tumor). The WBC count will rapidly return to normal once the underlying stimulus is removed.",
    management: "Management is centered on the primary disease. The WBC count is monitored to ensure it resolves with treatment of the underlying condition.",
    prognosis: "The prognosis is determined by the underlying cause, which is often a severe, life-threatening illness.",
    notes: "A leukemoid reaction is a benign, massive neutrophilia (>50,000) that is distinguished from CML by a high LAP score and the absence of the BCR-ABL fusion gene.",
    filters: {
      etiology: ["Severe Infection", "Sepsis", "Malignancy", "Paraneoplastic"],
      "clinical": ["Very High WBC (>50k)", "Left Shift", "Symptoms of Underlying Disease"],
      diagnosis: ["High LAP Score", "BCR-ABL Negative", "Toxic Granulation"],
      treatment: ["Treat Underlying Cause"]
    }
  },
  {
    id: "Heme23",
    name: "Pelger-Huët Anomaly",
    etiology: ["Autosomal Dominant", "Lamin B Receptor (LBR) Gene Mutation"],
    pathogenesis: "Pelger-Huët anomaly is a benign, inherited condition caused by a mutation in the gene for the lamin B receptor, which is involved in nuclear membrane organization and chromatin structure. This mutation leads to failed segmentation of the neutrophil nucleus. As a result, the nucleus of mature neutrophils remains bilobed (resembling pince-nez glasses) or, in rare homozygous cases, completely unsegmented (round, Stodtmeister type).",
    morphology: "The defining feature on the peripheral blood smear is that the vast majority of neutrophils are hyposegmented. Most will have a bilobed nucleus connected by a thin filament of chromatin ('pince-nez' form). Some may be non-segmented with a round or oval nucleus. The chromatin is notably mature and condensed, distinguishing them from immature band forms. The cytoplasm is normal.",
    clinicalFeatures: "Pelger-Huët anomaly is completely asymptomatic. The neutrophils, despite their abnormal nuclear shape, function perfectly normally. Individuals with this anomaly have no increased risk of infection and have a normal lifespan. Its only significance is that it can be mistaken for a 'left shift' or a myelodysplastic syndrome (a condition called pseudo-Pelger-Huët anomaly).",
    diagnosis: "Diagnosis is made by observing the characteristic hyposegmented neutrophils on a peripheral blood smear. The key is recognizing that this is the morphology of almost all neutrophils, not just a fraction as in a left shift. A family history is often present. No further workup is needed once the benign anomaly is recognized.",
    treatment: "No treatment is required. The most important intervention is recognition of the benign nature of the finding to avoid unnecessary and extensive workup for a hematologic malignancy.",
    management: "No management is necessary. The individual should be made aware of the condition so they can inform future healthcare providers.",
    prognosis: "The prognosis is excellent, with a normal life expectancy and no associated health problems.",
    notes: "Pelger-Huët anomaly is a benign inherited condition where neutrophils are hyposegmented (typically bilobed 'pince-nez' shape), which must be distinguished from a reactive left shift or myelodysplasia.",
    filters: {
      etiology: ["Autosomal Dominant", "LBR Gene Mutation", "Inherited"],
      "clinical": ["Asymptomatic", "Bilobed Neutrophils", "Hyposegmented Neutrophils"],
      diagnosis: ["Peripheral Smear", "Pince-Nez Neutrophils", "Family History"],
      treatment: ["No Treatment", "Reassurance"]
    }
  },
  {
    id: "Heme24",
    name: "Immune Thrombocytopenic Purpura (ITP)",
    etiology: ["Autoimmune", "Idiopathic", "Secondary (e.g., HIV, HCV, SLE, CLL)"],
    pathogenesis: "ITP is an autoimmune disorder characterized by the production of IgG autoantibodies against platelet membrane glycoproteins, most commonly GPIIb/IIIa. These antibody-coated platelets are recognized by Fc receptors on splenic macrophages, leading to their premature destruction (peripheral destruction). The autoantibodies can also target megakaryocytes in the bone marrow, impairing platelet production. The result is an isolated thrombocytopenia.",
    morphology: "The peripheral blood smear shows marked thrombocytopenia, often with the presence of giant platelets, reflecting a robust but ineffective bone marrow response. The red and white blood cell lineages are normal. The bone marrow biopsy reveals a normal or increased number of megakaryocytes, confirming that the problem is peripheral destruction, not decreased production.",
    clinicalFeatures: "The primary manifestation is mucocutaneous bleeding. Patients present with petechiae (pinpoint hemorrhages), purpura (larger bruises), and ecchymoses. Gingival bleeding, epistaxis, and menorrhagia are common. Splenomegaly is characteristically absent. The risk of severe, life-threatening hemorrhage (e.g., intracranial hemorrhage) is low but increases as the platelet count drops below 10,000/μL. Children often present with an acute, self-limited form following a viral infection, while adults typically have a chronic course.",
    diagnosis: "ITP is a diagnosis of exclusion. The key findings are isolated thrombocytopenia (platelet count < 100,000/μL) with an otherwise normal CBC and peripheral smear (aside from giant platelets). A bone marrow biopsy is not always required but can be performed to rule out other causes like leukemia or MDS, especially in older patients or those with atypical features.",
    treatment: "Treatment is indicated for patients with significant bleeding or a very low platelet count (e.g., <30,000/μL). First-line therapy is corticosteroids (e.g., prednisone, dexamethasone) to suppress the autoimmune response. Intravenous immunoglobulin (IVIG) or Anti-D immunoglobulin can be used for a rapid but temporary increase in platelet count. For refractory or chronic ITP, second-line options include splenectomy (removes the primary site of platelet destruction), thrombopoietin (TPO) receptor agonists (e.g., romiplostim, eltrombopag) to stimulate platelet production, or rituximab (anti-CD20 antibody).",
    management: "Management involves monitoring platelet counts and tailoring treatment to bleeding risk. Patients should avoid antiplatelet drugs like aspirin and NSAIDs. In children, the acute form often resolves spontaneously within 6 months and may only require observation.",
    prognosis: "In children, over 80% experience a full and spontaneous recovery. In adults, the disease is typically chronic, but with modern therapies, life-threatening bleeding is rare and the long-term prognosis is generally good.",
    notes: "ITP is an autoimmune disorder of isolated thrombocytopenia caused by IgG autoantibodies against platelet glycoproteins (e.g., GPIIb/IIIa), leading to macrophage-mediated destruction in the spleen.",
    filters: {
      etiology: ["Autoimmune", "Anti-GPIIb/IIIa Antibodies", "Idiopathic"],
      "clinical": ["Petechiae", "Purpura", "Mucosal Bleeding", "Isolated Thrombocytopenia"],
      diagnosis: ["Diagnosis of Exclusion", "Isolated Thrombocytopenia", "Normal Bone Marrow"],
      treatment: ["Corticosteroids", "IVIG", "Splenectomy", "TPO Agonists", "Rituximab"]
    }
  },
  {
    id: "Heme25",
    name: "Heparin-Induced Thrombocytopenia (HIT)",
    etiology: ["Drug-Induced (Heparin)", "Autoimmune"],
    pathogenesis: "HIT is a life-threatening, immune-mediated complication of heparin therapy. It occurs when IgG antibodies form against the heparin-platelet factor 4 (PF4) complex. This antibody-heparin-PF4 immune complex then binds to and cross-links Fc receptors on the surface of platelets, causing massive platelet activation and aggregation. This leads to two paradoxical events: 1) Thrombocytopenia, as the activated platelets are consumed and cleared from circulation, and 2) A prothrombotic state, as the widespread platelet activation leads to the formation of venous and arterial thrombi.",
    morphology: "The key laboratory finding is a falling platelet count, typically a >50% drop from baseline, occurring 5-10 days after starting heparin. The peripheral smear itself is non-specific beyond showing thrombocytopenia. The bone marrow is normal.",
    clinicalFeatures: "The hallmark of HIT is the paradoxical combination of thrombocytopenia and thrombosis. Patients may develop new or worsening venous thromboembolism (DVT, PE) or arterial thrombosis (limb ischemia, stroke, MI). Skin necrosis at heparin injection sites can also occur. Bleeding is rare despite the low platelet count.",
    diagnosis: "A high clinical suspicion is key, often calculated using the '4Ts' score (Thrombocytopenia, Timing of onset, Thrombosis, and oTher causes). The initial laboratory test is an immunoassay (e.g., ELISA) to detect HIT antibodies. If positive, the diagnosis should be confirmed with a functional assay, such as the serotonin release assay (SRA), which is the gold standard and detects the ability of the patient's antibodies to activate platelets in the presence of heparin.",
    treatment: "HIT is a medical emergency. The first and most critical step is to immediately stop all forms of heparin (including flushes and heparin-coated catheters). The patient must then be started on an alternative, non-heparin anticoagulant at a therapeutic dose, even if no thrombosis is present. Options include direct thrombin inhibitors (e.g., argatroban, bivalirudin) or fondaparinux. Warfarin should not be started until the platelet count has recovered, as it can precipitate venous limb gangrene. Platelet transfusions should be avoided.",
    management: "Patients require anticoagulation for at least 3-6 months. They should be educated that they have a lifelong allergy to heparin and this should be clearly marked in their medical records.",
    prognosis: "Without prompt recognition and treatment, the risk of thrombosis is >50% and mortality is high. With immediate heparin cessation and initiation of an alternative anticoagulant, the prognosis improves significantly, though morbidity from thrombotic events can be substantial.",
    notes: "HIT is a prothrombotic disorder caused by IgG antibodies to the heparin-PF4 complex, leading to widespread platelet activation and the paradoxical combination of thrombocytopenia and thrombosis.",
    filters: {
      etiology: ["Heparin", "Anti-PF4 Antibody", "Drug-Induced"],
      "clinical": ["Thrombocytopenia", "Thrombosis", "5-10 Day Onset", ">50% Platelet Drop"],
      diagnosis: ["4Ts Score", "HIT Antibody ELISA", "Serotonin Release Assay (SRA)"],
      treatment: ["Stop Heparin", "Argatroban", "Direct Thrombin Inhibitor", "Fondaparinux"]
    }
  },
  {
    id: "Heme26",
    name: "Thrombotic Thrombocytopenic Purpura (TTP)",
    etiology: ["Autoimmune", "ADAMTS13 Deficiency", "Genetic (Upshaw-Schülman)"],
    pathogenesis: "TTP is a life-threatening microangiopathic hemolytic anemia caused by a severe deficiency of the enzyme ADAMTS13. This enzyme is a metalloprotease that cleaves ultra-large von Willebrand factor (ULvWF) multimers into smaller, less active forms. In acquired TTP (most common), autoantibodies inhibit or clear ADAMTS13. Without functional ADAMTS13, ULvWF multimers accumulate in the circulation. These multimers spontaneously bind to platelets, causing the formation of platelet-rich microthrombi in small vessels throughout the body. This process consumes platelets (thrombocytopenia) and shears red blood cells (MAHA).",
    morphology: "The peripheral blood smear is critical and shows the two hallmark features of a microangiopathic hemolytic anemia: schistocytes (fragmented RBCs) and severe thrombocytopenia. The bone marrow shows reactive erythroid hyperplasia and an increased number of megakaryocytes.",
    clinicalFeatures: "The classic pentad of TTP is: 1) Microangiopathic hemolytic anemia, 2) Thrombocytopenia, 3) Neurologic symptoms (headache, confusion, stroke, seizure), 4) Renal failure (usually mild), and 5) Fever. However, the full pentad is rare. The most common presentation is the triad of MAHA, thrombocytopenia, and neurologic abnormalities. Patients are typically adults and present with acute, severe illness.",
    diagnosis: "Diagnosis is a clinical emergency and should be suspected in any patient with unexplained MAHA and thrombocytopenia. The definitive diagnostic test is measurement of ADAMTS13 activity, which will be severely deficient (<10%). An inhibitor assay can confirm the presence of autoantibodies. A PLASMIC score can be used to assess the pre-test probability of severe ADAMTS13 deficiency.",
    treatment: "TTP is a medical emergency requiring immediate treatment. The cornerstone of therapy is therapeutic plasma exchange (PEX or plasmapheresis). PEX works by removing the autoantibodies and replenishing functional ADAMTS13 from the donor plasma. High-dose corticosteroids are given concurrently to suppress the autoimmune response. Rituximab is often added to target B-cells and prevent relapse. Caplacizumab, an anti-vWF nanobody, can be used to rapidly inhibit platelet aggregation. Platelet transfusions are strongly contraindicated as they can worsen thrombosis.",
    management: "Daily PEX is continued until the platelet count normalizes and signs of hemolysis resolve. Patients require long-term follow-up for relapse, which is common. ADAMTS13 levels can be monitored.",
    prognosis: "Untreated TTP has a mortality rate exceeding 90%. With immediate plasma exchange, survival rates are now 80-90%. However, patients can have long-term neurologic sequelae and a significant risk of relapse.",
    notes: "TTP is caused by a severe deficiency of ADAMTS13, leading to the accumulation of ultra-large vWF multimers, which causes platelet-rich microthrombi, MAHA, and thrombocytopenia.",
    filters: {
      etiology: ["ADAMTS13 Deficiency", "Autoimmune", "Anti-ADAMTS13 Antibody"],
      "clinical": ["MAHA", "Thrombocytopenia", "Neurologic Symptoms", "Fever", "Renal Failure"],
      diagnosis: ["Low ADAMTS13 Activity", "Schistocytes", "PLASMIC Score"],
      treatment: ["Plasma Exchange", "Corticosteroids", "Rituximab", "Caplacizumab"]
    }
  },
  {
    id: "Heme27",
    name: "Hemolytic Uremic Syndrome (HUS)",
    etiology: ["Shiga Toxin-Producing E. coli (STEC)", "Atypical (Complement Dysregulation)"],
    pathogenesis: "HUS is a form of thrombotic microangiopathy characterized by endothelial damage. \n· Typical HUS (>90% of cases, mainly in children): Caused by infection with Shiga toxin-producing bacteria, most commonly E. coli O157:H7. The toxin is absorbed from the gut, enters the circulation, and binds to receptors (Gb3) on glomerular endothelial cells, causing injury, apoptosis, and inflammation. This localized endothelial damage triggers the formation of platelet-fibrin thrombi in the renal microvasculature. \n· Atypical HUS (aHUS): Caused by genetic or acquired defects in the regulation of the alternative complement pathway, leading to uncontrolled complement activation and widespread endothelial damage.",
    morphology: "The peripheral blood smear shows microangiopathic hemolytic anemia (MAHA) with schistocytes and thrombocytopenia. The kidneys are the primary organ affected. Grossly, they may show cortical necrosis. Microscopically, glomerular and arteriolar microthrombi are seen.",
    clinicalFeatures: "The classic triad is: 1) Microangiopathic hemolytic anemia, 2) Thrombocytopenia, and 3) Acute kidney injury (AKI). \n· Typical HUS: Typically affects children and is preceded by a prodrome of bloody diarrhea, abdominal cramps, and vomiting. The AKI is often severe, frequently requiring dialysis. Neurologic involvement is less common than in TTP. \n· Atypical HUS: Can occur at any age, often has a relapsing course, and is not associated with diarrhea. It carries a worse renal prognosis than typical HUS.",
    diagnosis: "Diagnosis is clinical, based on the triad of MAHA, thrombocytopenia, and AKI. In typical HUS, the history of bloody diarrhea is a key clue, and stool culture or Shiga toxin assay can confirm STEC infection. ADAMTS13 activity is normal, distinguishing it from TTP. For aHUS, genetic testing for complement mutations is performed.",
    treatment: "· Typical HUS: Treatment is primarily supportive. This includes meticulous management of fluids and electrolytes, dialysis for severe AKI, and red blood cell transfusions for anemia. Antibiotics and anti-motility agents are contraindicated as they may increase toxin release and worsen the disease. \n· Atypical HUS: Treatment is with complement inhibitors like eculizumab, which blocks the terminal complement pathway and prevents endothelial damage.",
    management: "Supportive care is the cornerstone for typical HUS. Long-term follow-up is needed to monitor for chronic kidney disease, which can develop in some survivors. Management of aHUS involves long-term complement blockade.",
    prognosis: "For typical HUS in children, the prognosis is generally good with supportive care, with >95% survival and most recovering normal renal function. Atypical HUS has a much poorer prognosis without treatment, with many progressing to end-stage renal disease.",
    notes: "HUS is a thrombotic microangiopathy dominated by acute kidney injury. Typical HUS is caused by Shiga toxin-producing E. coli and is preceded by bloody diarrhea.",
    filters: {
      etiology: ["Shiga Toxin", "E. coli O157:H7", "Complement Dysregulation (Atypical)"],
      "clinical": ["Acute Kidney Injury", "MAHA", "Thrombocytopenia", "Bloody Diarrhea"],
      diagnosis: ["Clinical Triad", "Stool Toxin Assay", "Normal ADAMTS13"],
      treatment: ["Supportive Care", "Dialysis", "Eculizumab (Atypical)"]
    }
  },

  {
    id: "Heme28",
    name: "Essential Thrombocythemia (Primary)",
    etiology: ["Myeloproliferative Neoplasm", "JAK2 Mutation", "CALR Mutation", "MPL Mutation"],
    pathogenesis: "Essential thrombocythemia (ET) is a myeloproliferative neoplasm (MPN) characterized by the clonal proliferation of megakaryocytes in the bone marrow, leading to a sustained, markedly elevated platelet count in the peripheral blood. It is driven by acquired somatic mutations in one of three main driver genes: JAK2 (V617F) in ~50-60% of cases, CALR (calreticulin) in ~20-30%, or MPL (thrombopoietin receptor) in ~5%. These mutations all lead to constitutive activation of the JAK-STAT signaling pathway, resulting in growth factor-independent proliferation of megakaryocytes.",
    morphology: "The peripheral blood smear shows marked thrombocytosis (platelet count > 450,000/μL, often >1,000,000/μL), with platelets that can be abnormally large or aggregated. The bone marrow is characterized by a striking proliferation of large, mature-appearing megakaryocytes, which may form clusters. Erythroid and granulocytic lineages are not significantly increased.",
    clinicalFeatures: "Many patients are asymptomatic. When symptoms occur, they are related to either thrombosis or bleeding. Vasomotor symptoms like headache, dizziness, visual disturbances, and erythromelalgia (burning pain and redness in hands/feet) are common. Both arterial and venous thromboses are major risks. Paradoxically, bleeding can occur at very high platelet counts (>1,000,000/μL) due to an acquired von Willebrand syndrome, where the excess platelets adsorb and clear vWF from the plasma.",
    diagnosis: "ET is a diagnosis of exclusion. WHO criteria require: 1) Sustained platelet count > 450,000/μL. 2) Bone marrow biopsy showing proliferation of megakaryocytes. 3) Not meeting criteria for other MPNs like PV, CML, or myelofibrosis. 4) Presence of a clonal marker (JAK2, CALR, or MPL mutation). It is crucial to rule out reactive thrombocytosis (e.g., from iron deficiency, infection, or inflammation).",
    treatment: "Treatment is risk-stratified to prevent thrombosis. Low-risk patients (younger, no history of thrombosis) may be managed with low-dose aspirin alone. High-risk patients (age >60 or prior thrombosis) require cytoreductive therapy to lower the platelet count, most commonly with hydroxyurea. Anagrelide or interferon-alfa are second-line options.",
    management: "Management involves lifelong monitoring and control of cardiovascular risk factors. Patients with extreme thrombocytosis are monitored for bleeding and may require cytoreduction.",
    prognosis: "ET is typically an indolent disorder with a near-normal life expectancy for many patients. The main causes of morbidity and mortality are thrombotic events. There is a small long-term risk of transformation to myelofibrosis or acute myeloid leukemia (AML).",
    notes: "ET is a clonal MPN causing isolated, marked thrombocytosis, driven by mutations in JAK2, CALR, or MPL. It presents a dual risk of both thrombosis and, at extreme counts, bleeding.",
    filters: {
      etiology: ["JAK2 Mutation", "CALR Mutation", "MPL Mutation", "Myeloproliferative Neoplasm"],
      "clinical": ["Thrombocytosis", "Thrombosis", "Bleeding", "Erythromelalgia"],
      diagnosis: ["Platelets >450k", "Bone Marrow Biopsy", "Driver Mutation", "Exclusion of Reactive Causes"],
      treatment: ["Low-Dose Aspirin", "Hydroxyurea", "Anagrelide"]
    }
  },
  {
    id: "Heme29",
    name: "Reactive Thrombocytosis (Secondary)",
    etiology: ["Iron Deficiency Anemia", "Chronic Inflammation (e.g., RA)", "Infection", "Post-Splenectomy", "Malignancy"],
    pathogenesis: "Reactive (or secondary) thrombocytosis is an elevated platelet count caused by an underlying condition, not a primary bone marrow disorder. The mechanism involves increased production of thrombopoietin (TPO) or other inflammatory cytokines (like IL-6) that stimulate megakaryocyte proliferation and platelet production. For example, in inflammation, IL-6 stimulates the liver to produce TPO. After splenectomy, platelets that would normally be sequestered in the spleen remain in circulation, leading to a higher count.",
    morphology: "The peripheral blood shows a moderately elevated platelet count, typically < 1,000,000/μL. The platelets are morphologically normal. The bone marrow may show a slight increase in megakaryocytes, but they are not the large, dysplastic, clustered forms seen in Essential Thrombocythemia.",
    clinicalFeatures: "The clinical features are those of the underlying disorder (e.g., anemia symptoms in iron deficiency, joint pain in rheumatoid arthritis). The thrombocytosis itself is almost always asymptomatic and does not typically increase the risk of thrombosis or bleeding. This is a key distinction from Essential Thrombocythemia.",
    diagnosis: "The diagnosis is made by identifying an underlying cause for the elevated platelet count. Inflammatory markers like C-reactive protein (CRP) and ESR are often elevated. Iron studies should be performed to rule out iron deficiency. Driver mutations (JAK2, CALR, MPL) are absent. The platelet count usually normalizes once the underlying condition is treated.",
    treatment: "No treatment is needed for the thrombocytosis itself. The focus is entirely on treating the primary underlying condition (e.g., iron supplementation for iron deficiency, antibiotics for infection). Antiplatelet agents like aspirin are not indicated.",
    management: "Management consists of identifying and treating the primary disorder. The platelet count can be monitored to ensure it resolves as the underlying condition improves.",
    prognosis: "The prognosis is determined by the underlying cause. The thrombocytosis itself is a benign finding.",
    notes: "Reactive thrombocytosis is a non-clonal, secondary elevation of platelets due to an underlying inflammatory, infectious, or other condition, and it does not carry the thrombotic risk seen in Essential Thrombocythemia.",
    filters: {
      etiology: ["Inflammation", "Infection", "Iron Deficiency", "Post-Splenectomy"],
      "clinical": ["Asymptomatic Thrombocytosis", "Symptoms of Underlying Disease"],
      diagnosis: ["Normal Platelet Morphology", "Elevated CRP/ESR", "Absence of Driver Mutations"],
      treatment: ["Treat Underlying Cause"]
    }
  },
  {
    id: "Heme30",
    name: "Bernard-Soulier Syndrome",
    etiology: ["Autosomal Recessive", "Inherited Platelet Disorder"],
    pathogenesis: "Bernard-Soulier syndrome is a rare inherited disorder of platelet adhesion. It is caused by a genetic deficiency of the glycoprotein Ib (GPIb) complex (specifically GPIb-IX-V), which serves as the platelet receptor for von Willebrand factor (vWF). This receptor is essential for the initial step of hemostasis, where platelets adhere to exposed subendothelial collagen in areas of high shear stress. Without functional GPIb, platelets cannot bind to vWF, leading to a severe defect in primary hemostasis.",
    morphology: "The hallmark findings on the peripheral blood smear are moderate to severe thrombocytopenia and the presence of strikingly large, 'giant' platelets, which can sometimes be the size of red blood cells. The bone marrow shows a normal number of megakaryocytes.",
    clinicalFeatures: "Patients present in infancy or early childhood with a lifelong, severe bleeding tendency. The bleeding pattern is characteristic of a platelet disorder: mucocutaneous bleeding, including epistaxis, gingival bleeding, easy bruising (purpura), and prolonged bleeding from minor cuts. Menorrhagia can be severe in females.",
    diagnosis: "Diagnosis is suspected based on the combination of thrombocytopenia, giant platelets, and a severe bleeding history. Platelet aggregation studies are key: there is a characteristic failure of platelets to aggregate in response to ristocetin, and this defect is not corrected by the addition of normal plasma (distinguishing it from von Willebrand disease). The definitive diagnosis is made by flow cytometry, which shows a marked reduction or absence of GPIb (CD42b) on the platelet surface.",
    treatment: "Treatment is primarily supportive. Bleeding episodes are managed with platelet transfusions. Antifibrinolytic agents like tranexamic acid can be helpful for mucosal bleeding. Patients must strictly avoid all antiplatelet medications (aspirin, NSAIDs). Recombinant factor VIIa may be used for severe, life-threatening bleeding.",
    management: "Management involves patient education to avoid trauma and antiplatelet drugs. Genetic counseling is important. Prophylactic platelet transfusions may be needed before surgical procedures.",
    prognosis: "While the bleeding risk is lifelong and can be severe, with careful management and access to supportive care like platelet transfusions, patients can have a relatively normal lifespan.",
    notes: "Bernard-Soulier syndrome is a defect in platelet adhesion due to a deficiency of the GPIb receptor, leading to thrombocytopenia, giant platelets, and failure to aggregate with ristocetin.",
    filters: {
      etiology: ["Autosomal Recessive", "GPIb Deficiency", "Adhesion Defect"],
      "clinical": ["Severe Bleeding", "Giant Platelets", "Thrombocytopenia", "Mucocutaneous Bleeding"],
      diagnosis: ["No Ristocetin Aggregation", "Flow Cytometry for GPIb", "Giant Platelets on Smear"],
      treatment: ["Platelet Transfusion", "Tranexamic Acid", "Avoid NSAIDs"]
    }
  },
  {
    id: "Heme31",
    name: "Glanzmann Thrombasthenia",
    etiology: ["Autosomal Recessive", "Inherited Platelet Disorder"],
    pathogenesis: "Glanzmann thrombasthenia is a rare inherited disorder of platelet aggregation. It is caused by a genetic deficiency or dysfunction of the glycoprotein IIb/IIIa (GPIIb/IIIa) complex. This complex is the platelet receptor for fibrinogen. Following platelet activation, the GPIIb/IIIa receptor undergoes a conformational change that allows it to bind fibrinogen, which then acts as a bridge, linking adjacent platelets together to form a stable primary hemostatic plug. Without functional GPIIb/IIIa, platelets cannot aggregate, leading to a severe defect in primary hemostasis.",
    morphology: "In contrast to Bernard-Soulier syndrome, the platelet count and platelet morphology (size) are completely normal. The peripheral blood smear is unremarkable. The defect is purely functional.",
    clinicalFeatures: "The clinical presentation is very similar to Bernard-Soulier syndrome, with a lifelong, severe mucocutaneous bleeding tendency that begins in infancy. This includes severe epistaxis, gingival bleeding, purpura, and prolonged bleeding after trauma or surgery. Menorrhagia is a major problem for affected females.",
    diagnosis: "Diagnosis is suspected in a patient with a severe bleeding history but a normal platelet count and size. Platelet aggregation studies are the cornerstone of diagnosis: there is a characteristic absence of aggregation in response to all platelet agonists (ADP, epinephrine, collagen, thrombin), but, importantly, aggregation in response to ristocetin is normal (as the GPIb-vWF interaction is intact). The diagnosis is confirmed by flow cytometry showing a deficiency of GPIIb/IIIa (CD41/CD61) on the platelet surface.",
    treatment: "Management of bleeding episodes relies on platelet transfusions. Antifibrinolytic agents (tranexamic acid, aminocaproic acid) are very useful for controlling mucosal bleeding. Recombinant factor VIIa can be used for severe bleeding. All antiplatelet drugs must be avoided.",
    management: "Management is focused on preventing bleeding by avoiding trauma and antiplatelet medications. Excellent dental hygiene is important to prevent gingival bleeding. Genetic counseling is offered.",
    prognosis: "The prognosis is similar to Bernard-Soulier syndrome. With appropriate supportive care and avoidance of triggers, patients can have a good quality of life and a near-normal lifespan.",
    notes: "Glanzmann thrombasthenia is a defect in platelet aggregation due to a deficiency of the GPIIb/IIIa receptor, leading to a normal platelet count but absent aggregation to all agonists except ristocetin.",
    filters: {
      etiology: ["Autosomal Recessive", "GPIIb/IIIa Deficiency", "Aggregation Defect"],
      "clinical": ["Severe Bleeding", "Normal Platelet Count", "Normal Platelet Size", "Mucocutaneous Bleeding"],
      diagnosis: ["No Aggregation (except Ristocetin)", "Flow Cytometry for GPIIb/IIIa"],
      treatment: ["Platelet Transfusion", "Tranexamic Acid", "Recombinant Factor VIIa"]
    }
  },
  {
    id: "Heme32",
    name: "Hemophilia A",
    etiology: ["X-Linked Recessive", "Factor VIII Deficiency", "Inherited Coagulation Disorder"],
    pathogenesis: "Hemophilia A is an X-linked recessive bleeding disorder caused by a deficiency or dysfunction of coagulation Factor VIII (FVIII). FVIII is a cofactor for Factor IXa in the intrinsic pathway of the coagulation cascade. Together, they form the tenase complex, which activates Factor X. This is a critical amplification step in the generation of thrombin. A deficiency in FVIII severely impairs the ability to generate a stable fibrin clot, leading to a characteristic pattern of delayed, deep-tissue bleeding.",
    morphology: "Laboratory tests are key. The platelet count and prothrombin time (PT) are normal. The hallmark finding is a prolonged activated partial thromboplastin time (aPTT), reflecting a defect in the intrinsic pathway. A mixing study, where patient plasma is mixed with normal plasma, will show correction of the aPTT. The definitive diagnosis is made by a specific factor assay showing low FVIII activity.",
    clinicalFeatures: "The severity of bleeding correlates with the level of FVIII activity. Patients with severe hemophilia (<1% activity) present in early childhood with spontaneous bleeding, most characteristically into large joints (hemarthrosis) and soft tissues (deep hematomas). Recurrent hemarthrosis leads to a debilitating chronic arthropathy. Bleeding after trauma or surgery is severe and can be delayed. Intracranial hemorrhage is the most serious complication. Patients with mild hemophilia may only bleed after significant trauma or surgery.",
    diagnosis: "Diagnosis is suspected in a male patient with a history of deep-tissue bleeding and a prolonged aPTT. A family history is present in about two-thirds of cases. The diagnosis is confirmed by finding a low FVIII activity level with a normal von Willebrand factor (vWF) level (to distinguish from von Willebrand disease).",
    treatment: "The mainstay of treatment is replacement of the deficient factor. This is done with recombinant or plasma-derived FVIII concentrates. Treatment can be given on-demand for acute bleeds or prophylactically (e.g., 2-3 times per week) to prevent bleeding, which is the standard of care for severe hemophilia. Desmopressin (DDAVP), which releases FVIII from endothelial stores, can be used for mild cases. Emicizumab, a bispecific antibody that mimics the function of FVIII, is a newer, highly effective subcutaneous therapy.",
    management: "Management is best provided by a comprehensive hemophilia treatment center. It includes prophylactic factor replacement, physical therapy to maintain joint health, and management of complications like chronic arthropathy and the development of inhibitors (antibodies against infused FVIII).",
    prognosis: "With modern prophylactic factor replacement therapy, patients can have a near-normal life expectancy and significantly reduced joint disease. The development of inhibitors remains a major challenge.",
    notes: "Hemophilia A is an X-linked FVIII deficiency causing deep-tissue bleeding (especially hemarthrosis) and is characterized by a prolonged aPTT that corrects with a mixing study.",
    filters: {
      etiology: ["X-Linked Recessive", "Factor VIII Deficiency", "Inherited"],
      "clinical": ["Hemarthrosis", "Deep Hematomas", "Delayed Bleeding", "Spontaneous Bleeding"],
      diagnosis: ["Prolonged aPTT", "Low FVIII Activity", "Normal PT", "Corrected Mixing Study"],
      treatment: ["Factor VIII Concentrate", "Prophylaxis", "DDAVP (Mild)", "Emicizumab"]
    }
  },
  {
    id: "Heme33",
    name: "Hemophilia B (Christmas Disease)",
    etiology: ["X-Linked Recessive", "Factor IX Deficiency", "Inherited Coagulation Disorder"],
    pathogenesis: "Hemophilia B, also known as Christmas disease, is an X-linked recessive bleeding disorder caused by a deficiency or dysfunction of coagulation Factor IX (FIX). Factor IX is a vitamin K-dependent serine protease that, once activated to FIXa, complexes with its cofactor, Factor VIIIa, to activate Factor X in the intrinsic pathway. A deficiency in FIX, therefore, has the same downstream effect as a deficiency in FVIII, severely impairing thrombin generation and the formation of a stable fibrin clot.",
    morphology: "The laboratory findings are identical to Hemophilia A. The platelet count and prothrombin time (PT) are normal. The activated partial thromboplastin time (aPTT) is prolonged. A mixing study with normal plasma corrects the aPTT. The specific diagnosis is made by a factor assay showing low FIX activity.",
    clinicalFeatures: "The clinical presentation of Hemophilia B is clinically indistinguishable from Hemophilia A. The type and severity of bleeding are determined by the level of residual FIX activity. Patients with severe disease experience spontaneous bleeding into joints (hemarthrosis) and deep soft tissues. The long-term complications, such as chronic joint disease, are also the same.",
    diagnosis: "Diagnosis is suspected in a male with a clinical picture of hemophilia (deep bleeding, prolonged aPTT). When the initial workup reveals a prolonged aPTT, specific factor assays are performed. Finding a low Factor IX level confirms the diagnosis of Hemophilia B. It is about 5 times less common than Hemophilia A.",
    treatment: "Treatment is analogous to Hemophilia A and involves replacement of the deficient factor. This is done with recombinant or plasma-derived Factor IX concentrates. Prophylactic therapy is the standard of care for severe disease to prevent bleeds and joint damage. Unlike FVIII concentrates, FIX concentrates have a longer half-life, allowing for less frequent dosing (e.g., 1-2 times per week). Gene therapy has recently become an approved and potentially curative option for adults with Hemophilia B.",
    management: "Care at a comprehensive hemophilia treatment center is essential. This includes managing prophylaxis, treating acute bleeds, physical therapy, and monitoring for the development of inhibitors (which are rarer but more complicated than in Hemophilia A).",
    prognosis: "The prognosis is excellent with prophylactic factor replacement, with a near-normal life expectancy and improved joint outcomes. The advent of gene therapy offers the potential for a cure.",
    notes: "Hemophilia B is an X-linked Factor IX deficiency that is clinically indistinguishable from Hemophilia A, presenting with deep-tissue bleeding and a prolonged aPTT.",
    filters: {
      etiology: ["X-Linked Recessive", "Factor IX Deficiency", "Christmas Disease"],
      "clinical": ["Hemarthrosis", "Deep Hematomas", "Delayed Bleeding"],
      diagnosis: ["Prolonged aPTT", "Low FIX Activity", "Normal PT"],
      treatment: ["Factor IX Concentrate", "Prophylaxis", "Gene Therapy"]
    }
  },
  {
    id: "Heme34",
    name: "von Willebrand Disease (vWD)",
    etiology: ["Autosomal Dominant (most common)", "Inherited Coagulation Disorder"],
    pathogenesis: "von Willebrand Disease is the most common inherited bleeding disorder, caused by a quantitative or qualitative defect in von Willebrand factor (vWF). vWF has two main functions in hemostasis: 1) It acts as a bridge between platelets (via their GPIb receptor) and exposed subendothelial collagen, mediating platelet adhesion. 2) It serves as a carrier protein for Factor VIII, protecting it from rapid clearance from the circulation. A defect in vWF therefore impairs both primary hemostasis (platelet plug formation) and, to a lesser extent, secondary hemostasis (fibrin clot formation).",
    morphology: "The peripheral blood smear and platelet count are typically normal. Coagulation studies can be variable. The aPTT may be prolonged if the FVIII level is significantly low, but it can also be normal. The PT is normal. The bleeding time or platelet function analyzer (PFA-100) is prolonged, reflecting the defect in primary hemostasis.",
    clinicalFeatures: "The hallmark of vWD is mucocutaneous bleeding. This includes easy bruising, epistaxis, gingival bleeding, and menorrhagia (which can be the sole presenting symptom in women). Bleeding after surgery or dental procedures is common. Unlike hemophilia, spontaneous deep-tissue bleeding and hemarthrosis are rare, except in the most severe form (Type 3). The severity is highly variable. \n· Type 1 (most common, ~75%): Autosomal dominant, mild quantitative deficiency of vWF. \n· Type 2: Autosomal dominant, qualitative defect in vWF function. \n· Type 3: Autosomal recessive, severe quantitative deficiency with virtually no vWF.",
    diagnosis: "Diagnosis is suspected in patients with a lifelong history of mucocutaneous bleeding. The initial workup includes a CBC, aPTT, and PT. The key diagnostic tests are the vWF panel, which includes: 1) vWF antigen (measures quantity), 2) vWF activity (e.g., ristocetin cofactor assay, measures function), and 3) Factor VIII activity. A low vWF antigen and/or activity confirms the diagnosis.",
    treatment: "Treatment depends on the type and severity. For mild to moderate Type 1, desmopressin (DDAVP) can be used to stimulate the release of endogenous vWF and FVIII from endothelial cells. For Type 2 and 3, or for major bleeding in Type 1, replacement therapy with plasma-derived vWF-containing concentrates is required. Antifibrinolytic agents like tranexamic acid are very effective for mucosal bleeding.",
    management: "Management involves avoiding antiplatelet drugs. Patients may require prophylactic treatment before surgery. Women with menorrhagia may benefit from hormonal therapies or antifibrinolytics.",
    prognosis: "The prognosis for most patients with vWD is excellent. With appropriate diagnosis and management, they can lead normal lives. Morbidity is primarily related to bleeding episodes and anemia from blood loss.",
    notes: "vWD is the most common inherited bleeding disorder, typically presenting with mucocutaneous bleeding due to a defect in vWF, which is crucial for both platelet adhesion and carrying Factor VIII.",
    filters: {
      etiology: ["Autosomal Dominant", "vWF Deficiency", "Inherited"],
      "clinical": ["Mucocutaneous Bleeding", "Epistaxis", "Menorrhagia", "Easy Bruising"],
      diagnosis: ["Low vWF Antigen", "Low vWF Activity", "Prolonged PFA-100"],
      treatment: ["DDAVP", "vWF Concentrate", "Tranexamic Acid"]
    }
  },
  {
    id: "Heme35",
    name: "Vitamin K Deficiency",
    etiology: ["Poor Diet", "Malabsorption", "Antibiotic Use", "Newborns", "Liver Failure"],
    pathogenesis: "Vitamin K is a fat-soluble vitamin required for the gamma-carboxylation of glutamate residues on specific coagulation factors. This post-translational modification is essential for Factors II (prothrombin), VII, IX, and X, as well as the anticoagulant proteins C and S, to be able to bind calcium and phospholipid surfaces to participate in the coagulation cascade. A deficiency of vitamin K leads to the production of inactive, non-carboxylated clotting factors, impairing both the intrinsic and extrinsic pathways of coagulation.",
    morphology: "The hallmark laboratory finding is a prolonged prothrombin time (PT), which is highly sensitive to the level of Factor VII (the factor with the shortest half-life). As the deficiency becomes more severe, the activated partial thromboplastin time (aPTT) will also become prolonged due to effects on Factors II, IX, and X. The platelet count and fibrinogen level are normal.",
    clinicalFeatures: "The clinical presentation is bleeding. This can range from mild easy bruising and mucosal bleeding to severe, life-threatening hemorrhage. Newborns are particularly susceptible and can present with hemorrhagic disease of the newborn, including intracranial hemorrhage. In adults, bleeding may be seen after surgery or trauma, or spontaneously in severe deficiency.",
    diagnosis: "Diagnosis is suspected in a patient with a prolonged PT (and later, aPTT) and a clinical risk factor for deficiency (e.g., malnutrition, antibiotic therapy, malabsorption). The diagnosis is confirmed by demonstrating that the prolonged PT/aPTT corrects after administration of vitamin K. Specific factor assays will show decreased levels of factors II, VII, IX, and X.",
    treatment: "Treatment is with vitamin K supplementation. This can be given orally (phytonadione) for non-urgent cases or intravenously for rapid reversal in cases of active bleeding. For life-threatening hemorrhage, immediate reversal is achieved by administering fresh frozen plasma (FFP) or prothrombin complex concentrates (PCC), which provide a direct source of the functional clotting factors, along with IV vitamin K.",
    management: "Management involves correcting the underlying cause of the deficiency. Prophylactic vitamin K is routinely given to all newborns at birth to prevent hemorrhagic disease of the newborn.",
    prognosis: "The prognosis is excellent, as the bleeding disorder is completely reversible with vitamin K administration.",
    notes: "Vitamin K deficiency impairs the synthesis of factors II, VII, IX, X, and proteins C and S, leading to a prolonged PT (first) and then aPTT, which is correctable with vitamin K administration.",
    filters: {
      etiology: ["Malnutrition", "Antibiotics", "Newborn", "Malabsorption"],
      "clinical": ["Bleeding", "Easy Bruising", "Prolonged PT"],
      diagnosis: ["Prolonged PT", "Prolonged aPTT (severe)", "Correction with Vitamin K"],
      treatment: ["Vitamin K (Phytonadione)", "Fresh Frozen Plasma (FFP)", "Prothrombin Complex Concentrate (PCC)"]
    }
  },

  {
    id: "Heme36",
    name: "Liver Disease Coagulopathy",
    etiology: ["Cirrhosis", "Acute Liver Failure", "Hepatitis"],
    pathogenesis: "The coagulopathy of liver disease is complex and affects all aspects of hemostasis. The primary mechanism is decreased synthesis of both pro-coagulant and anti-coagulant factors, as most are produced in the liver. This includes Factors II, V, VII, IX, X, XI, fibrinogen, protein C, protein S, and antithrombin. Additionally, hypersplenism secondary to portal hypertension leads to sequestration and destruction of platelets (thrombocytopenia). Dysfibrinogenemia (abnormal fibrinogen) can also occur. The result is a re-balanced but unstable hemostatic state, where patients are at risk for both bleeding and thrombosis.",
    morphology: "Laboratory tests reflect the global dysfunction. The prothrombin time (PT) and activated partial thromboplastin time (aPTT) are typically prolonged due to the deficiency of multiple factors. The thrombin time (TT) may be prolonged due to low or dysfunctional fibrinogen. Thrombocytopenia is common. The peripheral smear may show target cells.",
    clinicalFeatures: "Patients may present with signs of liver failure (jaundice, ascites, encephalopathy). Bleeding is a common complication, often from esophageal varices, but can also manifest as easy bruising, epistaxis, or gastrointestinal bleeding. Despite the prolonged coagulation times, patients are also at a significant risk for thrombosis, particularly portal vein thrombosis, due to low levels of natural anticoagulants and endothelial dysfunction.",
    diagnosis: "Diagnosis is made in the context of known liver disease with characteristic laboratory abnormalities (prolonged PT/aPTT, thrombocytopenia). The PT/INR is often used to monitor the synthetic function of the liver. Specific factor assays will show multiple deficiencies. A mixing study will show partial or no correction, as it is a multi-factor deficiency, not a single factor inhibitor.",
    treatment: "For active bleeding, treatment aims to replace the deficient components. This includes fresh frozen plasma (FFP) to provide all clotting factors, cryoprecipitate for a concentrated source of fibrinogen, and platelet transfusions for severe thrombocytopenia. Vitamin K should be administered to rule out any contribution from deficiency. Recombinant Factor VIIa may be used in life-threatening hemorrhage. For thrombosis, anticoagulation is used cautiously.",
    management: "Management focuses on treating the underlying liver disease. Prophylactic treatment may be needed before invasive procedures. This involves raising the platelet count and correcting the INR with FFP or cryoprecipitate. It is a delicate balance to avoid both bleeding and thrombotic complications.",
    prognosis: "The prognosis is determined by the severity of the underlying liver disease. The development of coagulopathy is a poor prognostic sign, indicating significant synthetic failure of the liver.",
    notes: "Coagulopathy of liver disease is characterized by a deficiency of nearly all clotting factors and anticoagulants, leading to prolonged PT and aPTT and a paradoxical risk of both bleeding and thrombosis.",
    filters: {
      etiology: ["Liver Failure", "Cirrhosis", "Decreased Factor Synthesis"],
      "clinical": ["Bleeding", "Thrombosis", "Prolonged PT/aPTT", "Thrombocytopenia"],
      diagnosis: ["Prolonged PT", "Prolonged aPTT", "Low Fibrinogen", "Thrombocytopenia"],
      treatment: ["Fresh Frozen Plasma (FFP)", "Cryoprecipitate", "Platelet Transfusion", "Vitamin K"]
    }
  },
  {
    id: "Heme37",
    name: "Disseminated Intravascular Coagulation (DIC)",
    etiology: ["Sepsis", "Trauma", "Malignancy (e.g., APML)", "Obstetric Complications (e.g., Abruption)", "Pancreatitis"],
    pathogenesis: "DIC is a catastrophic thrombo-hemorrhagic disorder resulting from the systemic and pathologic activation of the coagulation cascade. A massive trigger (e.g., tissue factor from trauma, endotoxin from sepsis) leads to widespread, uncontrolled thrombin generation. This causes diffuse microvascular thrombosis, leading to ischemia and organ failure. Simultaneously, this process consumes massive amounts of platelets and coagulation factors. As a secondary response, the fibrinolytic system is activated to break down the clots, generating fibrin degradation products (FDPs) which themselves have anticoagulant properties. The net result is a consumptive coagulopathy leading to simultaneous thrombosis and severe bleeding.",
    morphology: "The peripheral blood smear shows microangiopathic hemolytic anemia (MAHA) with schistocytes and severe thrombocytopenia. Laboratory tests show global derangement of coagulation: prolonged PT, prolonged aPTT, low fibrinogen, and markedly elevated D-dimer and FDPs.",
    clinicalFeatures: "The clinical presentation is dramatic and reflects both thrombosis and hemorrhage. Patients may have bleeding from multiple sites (e.g., IV catheter sites, incisions, mucosal surfaces) and widespread purpura (purpura fulminans). Concurrently, they may have signs of organ damage from microvascular thrombosis, such as renal failure, respiratory distress (ARDS), or neurologic changes. The patient is typically critically ill with the underlying trigger condition.",
    diagnosis: "DIC is a clinical and laboratory diagnosis made in a patient with a plausible trigger. There is no single diagnostic test. The diagnosis is supported by a constellation of findings: thrombocytopenia, prolonged PT/aPTT, low fibrinogen, and a very high D-dimer level. Scoring systems (e.g., ISTH score) can aid in diagnosis.",
    treatment: "The most critical step is to vigorously treat the underlying cause (e.g., antibiotics for sepsis, delivery for placental abruption). The coagulopathy itself is managed with supportive care. This involves replacement of consumed components based on the clinical picture: platelet transfusions for severe thrombocytopenia and bleeding, cryoprecipitate to replace fibrinogen, and fresh frozen plasma (FFP) to replace other clotting factors. Heparin may be used in rare cases where thrombosis predominates, but this is controversial.",
    management: "Management requires intensive care unit (ICU) support to manage the underlying disorder and the resulting organ failure. Frequent monitoring of coagulation parameters and blood counts is essential to guide component replacement therapy.",
    prognosis: "The prognosis for DIC is poor and depends heavily on the severity of the underlying disorder and the degree of organ failure. Mortality rates are high.",
    notes: "DIC is a consumptive coagulopathy triggered by systemic activation of coagulation, leading to the paradoxical state of widespread microvascular thrombosis and simultaneous catastrophic bleeding.",
    filters: {
      etiology: ["Sepsis", "Trauma", "Malignancy", "Obstetric Complications"],
      "clinical": ["Bleeding", "Thrombosis", "Organ Failure", "Purpura Fulminans"],
      diagnosis: ["High D-Dimer", "Low Fibrinogen", "Prolonged PT/aPTT", "Thrombocytopenia", "Schistocytes"],
      treatment: ["Treat Underlying Cause", "Platelets", "Cryoprecipitate", "FFP"]
    }
  },
  {
    id: "Heme38",
    name: "Factor V Leiden Mutation",
    etiology: ["Autosomal Dominant", "Inherited Thrombophilia", "Point Mutation"],
    pathogenesis: "Factor V Leiden is the most common inherited risk factor for thrombosis. It is caused by a specific point mutation in the Factor V gene (G1691A), which results in the substitution of arginine with glutamine at position 506 (R506Q). This specific arginine residue is the primary cleavage site for activated protein C (APC). Protein C is a natural anticoagulant that inactivates Factor Va and Factor VIIIa. The mutated Factor Va (Factor V Leiden) is resistant to this cleavage and inactivation by APC. As a result, Factor Va persists for longer in the circulation, leading to increased thrombin generation and a lifelong hypercoagulable state.",
    morphology: "There are no specific morphologic findings in the blood or bone marrow. The diagnosis is made through genetic or functional testing.",
    clinicalFeatures: "The primary clinical manifestation is an increased risk of venous thromboembolism (VTE), including deep vein thrombosis (DVT) and pulmonary embolism (PE). The risk is most pronounced in heterozygous individuals (3-8 fold increased risk) and much higher in rare homozygous individuals (50-80 fold increased risk). It does not significantly increase the risk of arterial thrombosis (MI, stroke). Thrombotic events are often provoked by other risk factors like surgery, pregnancy, or oral contraceptive use.",
    diagnosis: "Diagnosis is suspected in patients with VTE at a young age (<50), recurrent VTE, or a strong family history of thrombosis. The initial screening test is a functional assay for APC resistance. If the APC resistance test is positive, the diagnosis is confirmed with a specific genetic test (PCR) for the Factor V Leiden mutation.",
    treatment: "Asymptomatic carriers do not require routine anticoagulation. The main decision is the duration of anticoagulation after a first VTE event. While Factor V Leiden status may influence the decision towards longer-term or indefinite anticoagulation, this is often considered in the context of other factors (e.g., whether the clot was provoked or unprovoked). Standard anticoagulants (e.g., heparin, warfarin, DOACs) are effective for treatment.",
    management: "Management involves counseling patients about their increased risk, especially during periods of high risk like surgery or pregnancy, where prophylactic anticoagulation may be indicated. They should also be advised about lifestyle modifications and avoiding other VTE risk factors (e.g., smoking, estrogen-containing contraceptives).",
    prognosis: "The prognosis is generally excellent. While the relative risk of VTE is increased, the absolute annual risk for an asymptomatic carrier is still low. Life expectancy is normal.",
    notes: "Factor V Leiden is a mutated form of Factor V that is resistant to cleavage and inactivation by Activated Protein C (APC), leading to a hypercoagulable state and increased risk of VTE.",
    filters: {
      etiology: ["Inherited Thrombophilia", "Point Mutation", "Autosomal Dominant"],
      "clinical": ["Venous Thromboembolism", "DVT", "PE", "Recurrent VTE"],
      diagnosis: ["APC Resistance Assay", "Factor V Leiden PCR", "Genetic Test"],
      treatment: ["Anticoagulation (for VTE)", "Prophylaxis (High-Risk Situations)"]
    }
  },
  {
    id: "Heme39",
    name: "Prothrombin G20210A Mutation",
    etiology: ["Autosomal Dominant", "Inherited Thrombophilia", "Point Mutation"],
    pathogenesis: "The prothrombin G20210A mutation is the second most common inherited thrombophilia. It is a point mutation in the 3' untranslated region of the prothrombin (Factor II) gene. This mutation does not alter the prothrombin protein itself but leads to increased stability of the prothrombin messenger RNA (mRNA). This results in more efficient translation and consequently, elevated plasma levels of prothrombin (hyperprothrombinemia). The increased concentration of prothrombin leads to increased thrombin generation upon activation of the coagulation cascade, creating a mild prothrombotic state.",
    morphology: "There are no specific morphologic findings. The diagnosis is made by genetic testing.",
    clinicalFeatures: "The clinical manifestation is an increased risk of venous thromboembolism (VTE), including DVT and PE. The risk increase is modest, approximately 2-3 fold higher than in the general population. Similar to Factor V Leiden, it does not typically increase the risk of arterial thrombosis. The risk is compounded by other factors like surgery, trauma, pregnancy, or co-inheritance of another thrombophilia like Factor V Leiden.",
    diagnosis: "Testing is considered in patients with unprovoked VTE, VTE at a young age, or a strong family history. The diagnosis is made exclusively by a specific DNA-based test (PCR) that detects the G20210A mutation. Prothrombin levels can be measured and are often mildly elevated, but this is not used for primary diagnosis.",
    treatment: "The management is identical to that for Factor V Leiden. Asymptomatic carriers do not require treatment. After a VTE event, the presence of the mutation may influence the decision regarding the duration of anticoagulation, but this is weighed against the bleeding risk and other clinical factors. Standard anticoagulants are effective.",
    management: "Management involves patient counseling regarding the increased risk and the importance of thromboprophylaxis during high-risk periods (e.g., surgery, prolonged immobility).",
    prognosis: "The prognosis is excellent with a normal life expectancy. The absolute risk of a first VTE in a carrier is low.",
    notes: "The prothrombin G20210A mutation leads to elevated levels of prothrombin in the plasma, resulting in a mild hypercoagulable state and a 2-3 fold increased risk of venous thromboembolism.",
    filters: {
      etiology: ["Inherited Thrombophilia", "Point Mutation", "Autosomal Dominant"],
      "clinical": ["Venous Thromboembolism", "DVT", "PE"],
      diagnosis: ["Prothrombin Gene PCR", "Genetic Test"],
      treatment: ["Anticoagulation (for VTE)", "Prophylaxis"]
    }
  },
  {
    id: "Heme40",
    name: "Antithrombin III Deficiency",
    etiology: ["Autosomal Dominant", "Inherited Thrombophilia"],
    pathogenesis: "Antithrombin (formerly Antithrombin III) is a crucial natural anticoagulant synthesized by the liver. It is a serine protease inhibitor (serpin) that inactivates several coagulation enzymes, most importantly thrombin (Factor IIa) and Factor Xa. The anticoagulant activity of heparin and low-molecular-weight heparin is entirely dependent on antithrombin, as heparin works by binding to antithrombin and dramatically accelerating its inhibitory activity. An inherited deficiency of antithrombin leads to a significant reduction in this natural anticoagulant capacity, resulting in a potent hypercoagulable state.",
    morphology: "There are no specific morphologic findings. Diagnosis is based on functional assays.",
    clinicalFeatures: "Antithrombin deficiency is a rare but severe thrombophilia. It confers a high risk for venous thromboembolism (VTE), including DVT and PE. Unlike Factor V Leiden, it is also associated with thrombosis in unusual sites (e.g., mesenteric, cerebral veins). A key clinical clue is apparent 'heparin resistance,' where patients with a VTE require unusually high doses of heparin to achieve a therapeutic aPTT, because there is insufficient antithrombin for the heparin to act upon.",
    diagnosis: "Diagnosis is suspected in patients with severe or recurrent VTE, VTE at a young age, or a strong family history. The diagnosis is made by a functional antithrombin activity assay. Levels can be transiently low in acute thrombosis or liver disease, so testing should ideally be performed when the patient is stable and off heparin. Antigenic levels can also be measured to distinguish between quantitative (Type I) and qualitative (Type II) defects.",
    treatment: "For an acute VTE, patients are treated with anticoagulants. If heparin is used, higher doses may be needed. In severe cases or during high-risk procedures, antithrombin concentrate can be administered. Long-term or lifelong anticoagulation is often recommended after a single unprovoked VTE event due to the high risk of recurrence.",
    management: "Management involves lifelong vigilance for thrombosis. Prophylactic anticoagulation is critical during high-risk periods like surgery and pregnancy. Family members should be screened.",
    prognosis: "The prognosis depends on the prevention of recurrent, life-threatening VTE. With appropriate anticoagulation and management, the prognosis is good, but the lifetime risk of thrombosis is high (up to 50%).",
    notes: "Antithrombin deficiency is a rare, potent inherited thrombophilia that leads to a high risk of VTE and is characterized by potential heparin resistance.",
    filters: {
      etiology: ["Inherited Thrombophilia", "Autosomal Dominant", "Anticoagulant Deficiency"],
      "clinical": ["High-Risk VTE", "Recurrent VTE", "Heparin Resistance", "Unusual Site Thrombosis"],
      diagnosis: ["Low Antithrombin Activity", "Functional Assay"],
      treatment: ["Lifelong Anticoagulation", "Antithrombin Concentrate"]
    }
  },
  {
    id: "Heme41",
    name: "Protein C Deficiency",
    etiology: ["Autosomal Dominant", "Inherited Thrombophilia"],
    pathogenesis: "Protein C is a vitamin K-dependent natural anticoagulant synthesized in the liver. It is activated by the thrombin-thrombomodulin complex on the surface of endothelial cells. Activated protein C (APC), along with its cofactor protein S, inactivates coagulation Factors Va and VIIIa, thus downregulating thrombin generation. A deficiency in protein C impairs this negative feedback loop, leading to a hypercoagulable state. A severe, homozygous deficiency in newborns leads to a catastrophic condition called purpura fulminans.",
    morphology: "There are no specific morphologic findings. Diagnosis is based on functional assays.",
    clinicalFeatures: "Heterozygous deficiency presents with an increased risk of venous thromboembolism (VTE), similar in magnitude to Factor V Leiden. A characteristic, though rare, complication is warfarin-induced skin necrosis. When starting warfarin, there is a transient prothrombotic state because warfarin rapidly depletes protein C (which has a short half-life) before it depletes the pro-coagulant factors. In a protein C deficient individual, this can lead to thrombosis in the dermal microvasculature, causing skin necrosis. Homozygous deficiency presents in newborns as neonatal purpura fulminans, with widespread thrombosis and DIC, which is fatal without immediate treatment.",
    diagnosis: "Diagnosis is made by measuring protein C activity (functional assay). Levels can be affected by acute thrombosis, liver disease, and warfarin therapy, so testing should be done at a stable baseline. Antigenic levels can also be measured.",
    treatment: "For an acute VTE, standard anticoagulation is used. For warfarin-induced skin necrosis, warfarin must be stopped, vitamin K given, and full-dose heparin started. For long-term management, the decision for indefinite anticoagulation after a first VTE is based on the clinical context. Neonatal purpura fulminans is a medical emergency treated with protein C concentrate or FFP.",
    management: "Management involves counseling and thromboprophylaxis during high-risk situations. When starting warfarin in a known deficient patient, it should be bridged with heparin until a therapeutic INR is achieved to avoid skin necrosis.",
    prognosis: "Prognosis for heterozygous individuals is good. The risk of neonatal purpura fulminans highlights the critical role of protein C in hemostatic balance.",
    notes: "Protein C deficiency is an inherited thrombophilia that increases VTE risk and is classically associated with warfarin-induced skin necrosis.",
    filters: {
      etiology: ["Inherited Thrombophilia", "Autosomal Dominant", "Anticoagulant Deficiency"],
      "clinical": ["Venous Thromboembolism", "Warfarin-Induced Skin Necrosis", "Neonatal Purpura Fulminans"],
      diagnosis: ["Low Protein C Activity", "Functional Assay"],
      treatment: ["Anticoagulation", "Protein C Concentrate (Severe)"]
    }
  },
  {
    id: "Heme42",
    name: "Protein S Deficiency",
    etiology: ["Autosomal Dominant", "Inherited Thrombophilia"],
    pathogenesis: "Protein S is a vitamin K-dependent glycoprotein that serves as the essential cofactor for activated protein C (APC). The APC-protein S complex is what actually inactivates Factors Va and VIIIa. Protein S circulates in two forms: a free form (~40%) and a form bound to C4b-binding protein (C4bBP), an acute phase reactant. Only the free form is functionally active as a cofactor. A deficiency in protein S (either total or free) impairs the function of the protein C anticoagulant pathway, leading to a hypercoagulable state.",
    morphology: "There are no specific morphologic findings. Diagnosis is based on functional and antigenic assays.",
    clinicalFeatures: "The clinical presentation is identical to protein C deficiency, with an increased risk for venous thromboembolism (VTE). Warfarin-induced skin necrosis can also occur. The risk of thrombosis is similar to that seen in other common thrombophilias.",
    diagnosis: "Diagnosis is complex because of the bound and free forms. The initial test should be a free protein S antigen or functional assay, as this reflects the active form. Total protein S antigen can also be measured. Because C4bBP is an acute phase reactant, levels of free protein S can be transiently low during inflammatory states, acute thrombosis, or pregnancy, making timing of the test important.",
    treatment: "Treatment for an acute VTE is with standard anticoagulants. The decision for long-term anticoagulation after a first event is based on the overall clinical picture. As with protein C deficiency, warfarin should be started with a heparin bridge.",
    management: "Management involves patient counseling about VTE risk and the need for prophylaxis during high-risk periods.",
    prognosis: "The prognosis for heterozygous individuals is excellent, with a normal life expectancy.",
    notes: "Protein S is the cofactor for activated protein C; its deficiency impairs the inactivation of Factors Va and VIIIa, leading to an increased risk of VTE.",
    filters: {
      etiology: ["Inherited Thrombophilia", "Autosomal Dominant", "Anticoagulant Deficiency"],
      "clinical": ["Venous Thromboembolism", "Warfarin-Induced Skin Necrosis"],
      diagnosis: ["Low Free Protein S", "Functional Assay"],
      treatment: ["Anticoagulation", "Heparin Bridge with Warfarin"]
    }
  },
  {
    id: "Heme43",
    name: "Antiphospholipid Syndrome (APS)",
    etiology: ["Autoimmune", "Acquired Thrombophilia", "Primary or Secondary (e.g., SLE)"],
    pathogenesis: "APS is a systemic autoimmune disorder characterized by thrombosis and/or pregnancy morbidity in the presence of persistent antiphospholipid antibodies (aPL). The main antibodies are: 1) Lupus anticoagulant (LA), 2) Anti-cardiolipin antibodies, and 3) Anti-β2 glycoprotein I antibodies. These antibodies are directed against plasma proteins that bind to anionic phospholipids. The exact prothrombotic mechanism is complex but involves antibody-mediated activation of endothelial cells, platelets, and monocytes, as well as interference with natural anticoagulant pathways, leading to a potent hypercoagulable state affecting both arteries and veins.",
    morphology: "The key laboratory finding is the presence of one or more antiphospholipid antibodies. Paradoxically, the lupus anticoagulant interferes with phospholipid-dependent in vitro clotting tests, causing a prolonged aPTT that does not correct with a mixing study. This in vitro anticoagulant effect is a laboratory artifact; in vivo, the antibody is strongly prothrombotic.",
    clinicalFeatures: "The hallmark of APS is thrombosis. This can be venous (DVT, PE) or arterial (stroke, MI). Any vascular bed can be affected. Pregnancy morbidity is also a key feature, including recurrent early miscarriages, fetal death, pre-eclampsia, and placental insufficiency. A catastrophic form (CAPS) involves widespread small vessel thrombosis and multi-organ failure. Livedo reticularis is a common skin finding.",
    diagnosis: "Diagnosis requires meeting at least one clinical criterion (thrombosis or pregnancy morbidity) and one laboratory criterion (persistent presence of LA, anti-cardiolipin, or anti-β2 glycoprotein I antibodies). The laboratory tests must be positive on two occasions at least 12 weeks apart to confirm persistence.",
    treatment: "For a patient with thrombosis, the treatment is long-term or lifelong anticoagulation, typically with warfarin, targeting an INR of 2.0-3.0. DOACs are generally not recommended, especially in high-risk patients. For pregnancy morbidity, the standard treatment is a combination of low-dose aspirin and prophylactic-dose heparin. For catastrophic APS, treatment is aggressive with anticoagulation, high-dose steroids, and plasma exchange or IVIG.",
    management: "Management involves aggressive control of other cardiovascular risk factors. Patients must be educated about the high risk of recurrent thrombosis.",
    prognosis: "Prognosis is variable. With effective anticoagulation, the risk of recurrent thrombosis is reduced but remains significant. Catastrophic APS has a high mortality rate. Pregnancy outcomes are significantly improved with treatment.",
    notes: "APS is an autoimmune disorder causing both arterial and venous thrombosis, characterized by the paradoxical laboratory finding of a lupus anticoagulant that prolongs the aPTT in vitro.",
    filters: {
      etiology: ["Autoimmune", "Acquired Thrombophilia", "Lupus Anticoagulant"],
      "clinical": ["Arterial Thrombosis", "Venous Thrombosis", "Recurrent Miscarriage", "Stroke"],
      diagnosis: ["Lupus Anticoagulant", "Anti-Cardiolipin Ab", "Anti-β2 Glycoprotein I Ab", "Prolonged aPTT (artifact)"],
      treatment: ["Lifelong Warfarin", "Aspirin", "Heparin (Pregnancy)"]
    }
  },
  {
    id: "Heme44",
    name: "Myelodysplastic Syndromes (MDS)",
    etiology: ["Idiopathic (de novo)", "Therapy-related (Chemotherapy/Radiation)", "Environmental Exposure (Benzene)"],
    pathogenesis: "MDS are a group of clonal hematopoietic stem cell disorders characterized by ineffective hematopoiesis. The clonal stem cell acquires somatic mutations that lead to disordered differentiation and maturation (dysplasia) and an increased rate of apoptosis of hematopoietic precursors within the bone marrow. This results in a paradox: a hypercellular bone marrow that is unable to produce a sufficient number of mature, functional cells, leading to peripheral blood cytopenias. MDS is a pre-malignant condition with a variable risk of transformation to acute myeloid leukemia (AML).",
    morphology: "The hallmark of MDS is dysplasia in one or more myeloid lineages. \n· Erythroid: Ring sideroblasts, nuclear budding, megaloblastoid changes. \n· Granulocytic: Hyposegmented neutrophils (pseudo-Pelger-Huët), hypogranular cytoplasm. \n· Megakaryocytic: Micromegakaryocytes, monolobated or multilobated nuclei. \nThe bone marrow is typically hypercellular but produces few mature cells. The percentage of blasts in the marrow is critical for classification and prognosis (<20% by definition).",
    clinicalFeatures: "Most patients are elderly and present with symptoms related to their cytopenias. Anemia is most common, causing fatigue, weakness, and dyspnea. Neutropenia can lead to recurrent infections. Thrombocytopenia can cause bleeding. Some patients are asymptomatic and diagnosed incidentally on a routine blood count.",
    diagnosis: "Diagnosis is suspected in an older adult with persistent cytopenias. A peripheral smear may show dysplastic cells (e.g., ovalomacrocytes, pseudo-Pelger-Huët cells). The definitive diagnosis requires a bone marrow aspirate and biopsy to assess cellularity, dysplasia, and blast percentage. Cytogenetics (chromosome analysis) and molecular studies for specific mutations are essential for classification and risk stratification (e.g., using the IPSS-R scoring system).",
    treatment: "Treatment is risk-stratified based on the IPSS-R score. \n· Lower-risk MDS: Treatment is primarily supportive, aimed at improving quality of life and managing cytopenias. This includes blood transfusions, erythropoiesis-stimulating agents (ESAs), and G-CSF. Lenalidomide is highly effective for patients with the del(5q) subtype. \n· Higher-risk MDS: The goal is to alter the disease course and delay progression to AML. The main treatment is with hypomethylating agents (e.g., azacitidine, decitabine). For younger, fit patients, allogeneic hematopoietic stem cell transplantation is the only potentially curative option.",
    management: "Management involves regular monitoring of blood counts, managing transfusion-related iron overload with chelation therapy, and providing prompt treatment for infections.",
    prognosis: "Prognosis is highly variable, with median survival ranging from many years for low-risk patients to less than a year for very high-risk patients. The IPSS-R score, which incorporates blast percentage, cytogenetics, and depth of cytopenias, is the best predictor of outcome.",
    notes: "MDS is a clonal stem cell disorder of the elderly, defined by the paradox of a hypercellular, dysplastic bone marrow leading to peripheral cytopenias, with an inherent risk of transforming to AML.",
    filters: {
      etiology: ["Clonal Stem Cell Disorder", "Idiopathic", "Therapy-Related"],
      "clinical": ["Cytopenias", "Anemia", "Infections", "Bleeding"],
      diagnosis: ["Bone Marrow Biopsy", "Dysplasia", "Blasts <20%", "Cytogenetics (IPSS-R)"],
      treatment: ["Supportive Care", "ESAs", "Lenalidomide (del(5q))", "Hypomethylating Agents", "Stem Cell Transplant"]
    }
  },
  {
    id: "Heme45",
    name: "Blood Group Antigens (ABO, Rh)",
    etiology: ["Inherited Mendelian Genetics"],
    pathogenesis: "Blood group antigens are genetically determined glycoproteins and glycolipids on the surface of red blood cells. The ABO and Rh systems are the most important for transfusion medicine. \n· ABO System: Based on A and B antigens. The gene encodes a glycosyltransferase. Group A has A antigen, Group B has B antigen, Group AB has both, and Group O has neither (has H antigen precursor). Individuals naturally develop IgM antibodies ('isohemagglutinins') against the ABO antigens they lack. \n· Rh System: Based primarily on the D antigen. Individuals are either Rh-positive (have D antigen) or Rh-negative (lack D antigen). Unlike the ABO system, antibodies to the D antigen (anti-D) are not naturally occurring; they are IgG antibodies formed only after exposure of an Rh-negative person to Rh-positive blood (e.g., via transfusion or pregnancy).",
    morphology: "N/A. These are serologic and genetic properties, not morphologic features.",
    clinicalFeatures: "The clinical significance lies entirely in the context of blood transfusion and pregnancy. Transfusing ABO-incompatible blood (e.g., Group A blood to a Group O recipient) causes a severe, acute hemolytic transfusion reaction because the recipient's pre-formed IgM antibodies rapidly activate complement and destroy the donor RBCs (intravascular hemolysis). In pregnancy, an Rh-negative mother carrying an Rh-positive fetus can become sensitized and produce anti-D IgG. In a subsequent Rh-positive pregnancy, these IgG antibodies can cross the placenta and cause hemolytic disease of the fetus and newborn (HDFN).",
    diagnosis: "Blood typing is performed using serologic tests. 'Forward typing' uses known antibodies to detect the antigens on the patient's RBCs. 'Reverse typing' uses known RBCs to detect the isohemagglutinins in the patient's plasma. Rh(D) status is determined by testing for the D antigen.",
    treatment: "N/A. These are inherent traits. Management is focused on preventing immune reactions.",
    management: "Transfusion management requires strict adherence to compatibility testing (type and screen, crossmatch) to ensure ABO-compatible blood is given. For the Rh system, the key management is preventing HDFN by administering Rh immune globulin (RhoGAM) to Rh-negative mothers at ~28 weeks gestation and after delivery of an Rh-positive baby. RhoGAM is anti-D IgG that clears any fetal Rh-positive RBCs from the maternal circulation before the mother can mount her own immune response.",
    prognosis: "N/A.",
    notes: "The ABO system is defined by naturally occurring IgM antibodies against absent antigens. The Rh system is defined by the D antigen, with IgG antibodies (anti-D) only forming after exposure in Rh-negative individuals.",
    filters: {
      etiology: ["Genetics", "Inherited"],
      "clinical": ["Transfusion Reaction", "Hemolytic Disease of Newborn"],
      diagnosis: ["Forward Typing", "Reverse Typing", "Serology"],
      treatment: ["Compatibility Testing", "RhoGAM"]
    }
  }, 
  
  {
    id: "Heme46",
    name: "Hemolytic Transfusion Reactions",
    etiology: ["ABO Incompatibility (Acute)", "Alloantibodies to Minor Antigens (Delayed)"],
    pathogenesis: "A hemolytic transfusion reaction is the destruction of transfused red blood cells by recipient antibodies. \n· Acute Hemolytic Transfusion Reaction (AHTR): A medical emergency, typically caused by ABO incompatibility (e.g., clerical error). Pre-formed recipient IgM antibodies bind to donor RBCs, leading to massive, rapid complement activation and intravascular hemolysis. This releases free hemoglobin and triggers a systemic inflammatory response with cytokine storm, shock, and DIC. \n· Delayed Hemolytic Transfusion Reaction (DHTR): Occurs 3-14 days post-transfusion. It is caused by an anamnestic response in a patient previously sensitized to a minor RBC antigen (e.g., Kidd, Duffy). Pre-existing, low-titer IgG antibodies are boosted by the transfusion. These IgG-coated RBCs are then cleared by macrophages in the spleen and liver, causing a more gradual, extravascular hemolysis.",
    morphology: "AHTR: Lab findings show signs of acute intravascular hemolysis: hemoglobinemia (pink/red plasma), hemoglobinuria (red/brown urine), markedly elevated LDH, and low/absent haptoglobin. The direct antiglobulin test (DAT, or Coombs test) is positive. DHTR: Lab findings are more subtle, showing a gradual drop in hemoglobin, rising bilirubin, and spherocytes on the smear. The DAT is positive.",
    clinicalFeatures: "AHTR: Presents within minutes of starting the transfusion. Symptoms include fever, chills, flank/back pain, hypotension, and dyspnea. Can rapidly progress to shock, acute renal failure (due to hemoglobinuria), and DIC. \nDHTR: Often mild or asymptomatic, detected only by a falling hemoglobin level post-transfusion. Patients may have low-grade fever, jaundice, and mild anemia. It is typically self-limited.",
    diagnosis: "Diagnosis is suspected based on clinical signs during or after a transfusion. The first step is to immediately stop the transfusion and perform a clerical check. A blood sample is sent to the blood bank to repeat typing, crossmatching, and perform a DAT. Evidence of hemolysis (hemoglobinemia, hemoglobinuria, high LDH/bilirubin) confirms the diagnosis.",
    treatment: "AHTR: Immediately stop the transfusion. The cornerstone of treatment is aggressive supportive care to maintain blood pressure and renal perfusion with intravenous fluids and vasopressors if needed. The goal is to prevent acute tubular necrosis. \nDHTR: Usually requires no specific treatment other than monitoring. Further transfusions should be with antigen-negative blood.",
    management: "Management is focused on prevention through meticulous patient identification and blood compatibility testing. For DHTR, the newly identified antibody must be documented, and all future transfusions must be with blood lacking that specific antigen.",
    prognosis: "AHTR has a high mortality rate if not recognized and managed immediately. DHTR has an excellent prognosis and is often self-resolving.",
    notes: "Acute hemolytic reactions are a medical emergency caused by ABO incompatibility leading to intravascular hemolysis. Delayed reactions are due to anamnestic IgG responses to minor antigens, causing extravascular hemolysis.",
    filters: {
      etiology: ["ABO Incompatibility", "Minor Antigen Alloantibody", "Clerical Error"],
      "clinical": ["Fever", "Flank Pain", "Hypotension", "Jaundice", "Hemoglobinuria"],
      diagnosis: ["Positive DAT (Coombs)", "Hemoglobinemia", "High LDH", "Low Haptoglobin"],
      treatment: ["Stop Transfusion", "Supportive Care", "IV Fluids"]
    }
  },
  {
    id: "Heme47",
    name: "Transfusion-Related Acute Lung Injury (TRALI)",
    etiology: ["Donor Antibodies", "Recipient Neutrophil Activation"],
    pathogenesis: "TRALI is a form of non-cardiogenic pulmonary edema occurring during or shortly after a transfusion. The most accepted 'two-hit' model proposes: 1) The recipient has an underlying inflammatory condition (e.g., infection, surgery) that 'primes' their pulmonary neutrophils, causing them to adhere to the lung endothelium. 2) The transfused blood product contains either anti-leukocyte antibodies (anti-HLA or anti-HNA) from a previously pregnant donor, or bioactive lipids that have accumulated during storage. These factors then activate the primed neutrophils, which release inflammatory mediators, causing endothelial damage, capillary leak, and acute pulmonary edema.",
    morphology: "The key finding is diffuse bilateral pulmonary infiltrates on chest X-ray, identical to Acute Respiratory Distress Syndrome (ARDS). Pathologically, it shows diffuse alveolar damage with protein-rich fluid in the alveolar spaces and neutrophil sequestration in the lung capillaries.",
    clinicalFeatures: "TRALI is characterized by the acute onset of respiratory distress, severe hypoxemia, and hypotension during or within 6 hours of a transfusion. Patients develop tachypnea, dyspnea, and frothy sputum. Fever and chills may be present. Importantly, there are no signs of circulatory overload (e.g., elevated JVP), which distinguishes it from transfusion-associated circulatory overload (TACO).",
    diagnosis: "The diagnosis is clinical, based on the development of acute lung injury (new bilateral infiltrates on CXR, PaO2/FiO2 ratio < 300) with no other identifiable cause, temporally related to a transfusion. It is crucial to exclude cardiogenic pulmonary edema (TACO), for which a normal BNP level can be a helpful clue.",
    treatment: "The first step is to stop the transfusion. Treatment is entirely supportive, identical to the management of ARDS. This includes aggressive respiratory support with supplemental oxygen, and in severe cases, mechanical ventilation with a lung-protective strategy (low tidal volumes). Unlike TACO, diuretics are not indicated and can worsen hypotension.",
    management: "Prevention is key. Blood banks have significantly reduced the incidence of TRALI by preferentially using plasma from male donors or never-pregnant female donors for transfusion, as multiparous women are the most common source of the causative antibodies. When TRALI is diagnosed, the implicated donor is identified and deferred from future donations.",
    prognosis: "Although dramatic, TRALI is usually self-limited, with most patients showing significant improvement within 48-96 hours. The mortality rate is approximately 5-10%.",
    notes: "TRALI is the leading cause of transfusion-related mortality, presenting as non-cardiogenic pulmonary edema caused by donor antibodies or bioactive lipids activating recipient neutrophils in the lungs.",
    filters: {
      etiology: ["Donor Antibodies", "Anti-HLA", "Anti-HNA", "Two-Hit Model"],
      "clinical": ["Acute Respiratory Distress", "Hypoxemia", "Hypotension", "Bilateral Infiltrates"],
      diagnosis: ["Clinical Diagnosis", "Timing with Transfusion", "Exclusion of TACO", "Normal BNP"],
      treatment: ["Stop Transfusion", "Supportive Care", "Mechanical Ventilation"]
    }
  },
  {
    id: "Heme48",
    name: "Transfusion-Associated Graft-versus-Host Disease (TA-GVHD)",
    etiology: ["Transfused Donor Lymphocytes", "Immunocompromised Host"],
    pathogenesis: "TA-GVHD is a rare but almost universally fatal complication of transfusion. It occurs when viable T-lymphocytes from the donor blood engraft in the recipient and mount an immune attack against the recipient's tissues. The recipient's immune system is unable to recognize and destroy the donor lymphocytes. This happens in two main scenarios: 1) A severely immunocompromised recipient (e.g., congenital immunodeficiency, stem cell transplant patient) cannot reject the donor cells. 2) An immunocompetent recipient receives blood from a donor who is homozygous for an HLA haplotype for which the recipient is heterozygous (e.g., blood from a close relative). The recipient's immune system sees the donor cells as 'self' and does not attack, but the donor lymphocytes see the recipient's non-shared haplotype as foreign and launch an attack.",
    morphology: "The primary target of the donor T-cells is the recipient's bone marrow, leading to profound marrow aplasia and pancytopenia. Skin biopsy shows a characteristic lichenoid interface dermatitis with lymphocyte infiltration. Liver and gut biopsies show apoptosis of epithelial cells.",
    clinicalFeatures: "Symptoms typically appear 8-10 days after transfusion. The classic triad is: 1) Fever, 2) A characteristic erythematous maculopapular skin rash that can progress to bullae and desquamation, and 3) Diarrhea (often profuse and watery). Liver dysfunction with elevated bilirubin and transaminases is also common. The most devastating feature is irreversible bone marrow failure, leading to severe pancytopenia.",
    diagnosis: "Diagnosis is suspected based on the clinical triad in a patient who recently received a transfusion. It is confirmed by demonstrating chimerism, where genetic testing (e.g., short tandem repeat analysis) shows the presence of donor DNA in the recipient's blood or tissue (e.g., skin biopsy). The bone marrow biopsy confirms aplasia.",
    treatment: "There is no effective treatment for established TA-GVHD. The condition is unresponsive to immunosuppressive therapies, including high-dose steroids. It is almost uniformly fatal, with death typically occurring within 1-3 weeks of symptom onset due to infection or hemorrhage from the pancytopenia.",
    management: "Management is entirely focused on prevention. TA-GVHD can be completely prevented by gamma irradiation or pathogen reduction technology of cellular blood products (RBCs and platelets). Irradiation cross-links the DNA of the donor lymphocytes, rendering them unable to replicate, without significantly damaging the red cells or platelets. This is mandatory for at-risk patients (immunocompromised, recipients of directed donations from relatives).",
    prognosis: "The prognosis is dismal, with a mortality rate of over 90-100%.",
    notes: "TA-GVHD is a fatal complication where transfused donor T-cells attack the recipient's tissues, most critically the bone marrow, leading to irreversible aplasia. It is completely preventable by irradiating blood products.",
    filters: {
      etiology: ["Donor T-Lymphocytes", "Immunocompromised Host", "HLA Mismatch"],
      "clinical": ["Fever", "Rash", "Diarrhea", "Pancytopenia", "Marrow Aplasia"],
      diagnosis: ["Clinical Triad", "Bone Marrow Biopsy", "Chimerism"],
      treatment: ["No Effective Treatment", "Prevention is Key"]
    }
  },
  {
    id: "Heme49",
    name: "Hemoglobin C Disease",
    etiology: ["Autosomal Recessive", "Point Mutation (HbC)"],
    pathogenesis: "Hemoglobin C disease is a hemoglobinopathy caused by a point mutation in the beta-globin gene that results in the substitution of glutamic acid with lysine at the 6th position (in contrast to the valine substitution in sickle cell disease). This change in amino acid charge reduces the solubility of deoxygenated HbC, causing it to crystallize within the red blood cell. This crystallization increases RBC rigidity and cellular dehydration, leading to a mild to moderate chronic extravascular hemolytic anemia as the abnormal cells are cleared by the spleen.",
    morphology: "The peripheral blood smear is characteristic. It shows numerous target cells (codocytes) and, pathognomonically, rhomboid or hexagonal-shaped HbC crystals, which are often seen within the RBC membrane. Spherocytes may also be present. Unlike sickle cell disease, sickled cells are absent.",
    clinicalFeatures: "Patients with homozygous HbC disease (HbCC) are often asymptomatic or have only a mild, well-compensated chronic hemolytic anemia. Mild jaundice and splenomegaly may be present. Vaso-occlusive crises, the hallmark of sickle cell disease, do not occur. Patients with heterozygous HbC trait (HbAC) are clinically asymptomatic. The compound heterozygous state, Hemoglobin SC disease (HbSC), is more severe than HbC disease but generally milder than sickle cell anemia (HbSS), though patients can still experience vaso-occlusive events.",
    diagnosis: "Diagnosis is made by hemoglobin electrophoresis, which will show predominantly HbC (over 90%) and no HbA in homozygous (HbCC) individuals. The peripheral smear showing HbC crystals is highly suggestive.",
    treatment: "No specific treatment is required for most patients with homozygous HbC disease or heterozygous HbC trait. Folic acid supplementation may be given to support erythropoiesis in the setting of chronic hemolysis.",
    management: "Management is supportive. Patients should be monitored for potential complications like gallstones, which can arise from chronic hemolysis. Genetic counseling is important.",
    prognosis: "The prognosis is excellent, with a normal life expectancy.",
    notes: "HbC disease is a mild hemolytic anemia caused by a lysine substitution in beta-globin, leading to RBC crystallization. The peripheral smear pathognomonically shows rhomboid HbC crystals and target cells.",
    filters: {
      etiology: ["Autosomal Recessive", "Beta-Globin Mutation", "HbC"],
      "clinical": ["Mild Hemolytic Anemia", "Splenomegaly", "Asymptomatic"],
      diagnosis: ["Hemoglobin Electrophoresis", "HbC Crystals", "Target Cells"],
      treatment: ["Supportive Care", "Folate"]
    }
  },
  {
    id: "Heme50",
    name: "Myelophthisis",
    etiology: ["Metastatic Cancer (Breast, Lung, Prostate)", "Myelofibrosis", "Granulomatous Disease (TB, Sarcoidosis)", "Gaucher Disease"],
    pathogenesis: "Myelophthisis, or myelophthisic anemia, refers to the replacement of normal hematopoietic tissue in the bone marrow by an infiltrating, non-hematopoietic process. This can be fibrosis, tumor cells, or granulomas. The infiltration disrupts the normal bone marrow architecture and crowds out the hematopoietic stem and progenitor cells, leading to decreased production of all blood cell lineages (pancytopenia). The disruption of the marrow microenvironment also leads to the premature release of immature hematopoietic cells into the peripheral circulation.",
    morphology: "The hallmark peripheral blood smear finding is a leukoerythroblastic reaction. This is defined by the presence of both immature red blood cells (nucleated RBCs) and immature white blood cells (e.g., myelocytes, metamyelocytes) in the circulation. Teardrop-shaped red blood cells (dacryocytes) are also characteristic, thought to be formed as RBCs are squeezed out of the fibrotic, infiltrated marrow. Pancytopenia is typically present. The bone marrow biopsy is diagnostic and shows the infiltrating process (e.g., metastatic carcinoma, fibrosis, granulomas).",
    clinicalFeatures: "Clinical features are due to both the pancytopenia and the underlying disease. Anemia causes fatigue and weakness. Thrombocytopenia can cause bleeding. Neutropenia can lead to infections. Massive splenomegaly is often present, as the spleen takes over blood production (extramedullary hematopoiesis) to compensate for the failing marrow. Patients may also have symptoms related to their primary cancer or disease, such as bone pain.",
    diagnosis: "The diagnosis is suspected when a leukoerythroblastic smear with dacryocytes is seen, particularly in a patient with pancytopenia and splenomegaly. A bone marrow aspirate is often 'dry' (unsuccessful) due to the fibrosis or packed tumor cells. A bone marrow biopsy is essential to identify the underlying infiltrative process.",
    treatment: "Treatment is directed at the underlying cause. For metastatic cancer, this involves chemotherapy or hormonal therapy. For granulomatous disease, it involves treating the infection (e.g., anti-tuberculous therapy) or inflammation. For primary myelofibrosis, treatment may involve JAK inhibitors or stem cell transplant. Supportive care with blood transfusions is often necessary.",
    management: "Management involves treating the primary disease and providing supportive care for the resulting cytopenias.",
    prognosis: "The prognosis is generally poor as it is determined by the underlying disease, which is often advanced metastatic cancer or a severe marrow disorder. The presence of myelophthisis itself is a sign of advanced disease.",
    notes: "Myelophthisis is the replacement of bone marrow by an infiltrating process, classically presenting with a leukoerythroblastic peripheral smear (immature WBCs + nucleated RBCs) and dacryocytes.",
    filters: {
      etiology: ["Marrow Infiltration", "Metastatic Cancer", "Myelofibrosis", "Granuloma"],
      "clinical": ["Pancytopenia", "Splenomegaly", "Bone Pain", "Leukoerythroblastosis"],
      diagnosis: ["Leukoerythroblastic Smear", "Dacryocytes (Teardrop Cells)", "Bone Marrow Biopsy", "Dry Tap"],
      treatment: ["Treat Underlying Cause", "Supportive Care", "Transfusions"]
    }
  },
  {
    id: "Heme51",
    name: "Monoclonal Gammopathy of Undetermined Significance (MGUS)",
    etiology: ["Idiopathic", "Clonal Plasma Cell Proliferation"],
    pathogenesis: "MGUS is a pre-malignant plasma cell disorder, defined by the presence of a monoclonal protein (M-protein) in the serum or urine without evidence of end-organ damage characteristic of multiple myeloma or other related malignancies. It results from the clonal expansion of a small population of plasma cells in the bone marrow that secrete a uniform, monoclonal immunoglobulin. The exact trigger for this initial clonal expansion is unknown, but it is considered the earliest, asymptomatic stage in the spectrum of plasma cell dyscrasias that can lead to multiple myeloma.",
    morphology: "The bone marrow biopsy shows a small, clonal population of plasma cells, which must constitute less than 10% of the total marrow cellularity. The peripheral blood smear may show rouleaux formation (RBCs stacked like coins) due to the high protein level, but is otherwise normal. There are no lytic bone lesions.",
    clinicalFeatures: "By definition, MGUS is an asymptomatic condition. It is almost always discovered as an incidental finding when a serum protein electrophoresis (SPEP) is performed for other reasons, revealing a monoclonal spike (M-spike). Patients have no signs of end-organ damage, such as hypercalcemia, renal failure, anemia, or bone lesions (CRAB criteria).",
    diagnosis: "The diagnosis of MGUS requires meeting three specific criteria: 1) The presence of a serum M-protein at a concentration < 3 g/dL. 2) The percentage of clonal plasma cells in the bone marrow is < 10%. 3) There is no evidence of myeloma-defining end-organ damage (no CRAB criteria) or other related B-cell disorders.",
    treatment: "No treatment is required for MGUS itself. The management is active surveillance.",
    management: "The key aspect of management is lifelong monitoring to detect progression to a malignant condition, most commonly multiple myeloma. The risk of progression is approximately 1% per year. Patients are typically followed with periodic blood tests (CBC, creatinine, calcium, and SPEP) to monitor the size of the M-protein and check for signs of end-organ damage. The risk of progression can be stratified based on the M-protein size, type of M-protein (IgG vs. non-IgG), and the free light chain ratio.",
    prognosis: "The prognosis is excellent, as most individuals with MGUS will never progress to multiple myeloma. However, they are at a lifelong, small but steady risk. It is an extremely common condition, present in over 3% of the population over age 50.",
    notes: "MGUS is the most common plasma cell disorder, defined as an asymptomatic, pre-malignant state with a small M-protein (<3 g/dL) and low-level marrow plasmacytosis (<10%), carrying a 1% per year risk of progression to multiple myeloma.",
    filters: {
      etiology: ["Pre-Malignant", "Clonal Plasma Cells", "Idiopathic"],
      "clinical": ["Asymptomatic", "Incidental Finding"],
      diagnosis: ["M-protein <3 g/dL", "Marrow Plasma Cells <10%", "No CRAB Criteria"],
      treatment: ["No Treatment", "Observation", "Monitoring"]
    }
  }
];


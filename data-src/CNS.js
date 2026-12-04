
const pathoData= [
  // I. Developmental & Pediatric Disorders
  // 1. Anencephaly
  {
    id: "neuro1",
    name: "Anencephaly",
    etiology: ["Folate Deficiency", "Genetic Factors", "Maternal Diabetes"],
    pathogenesis: "Anencephaly results from the failure of the anterior (rostral) neural tube to close between the 23rd and 26th day of gestation. This developmental arrest prevents the formation of the forebrain (prosencephalon) and the overlying skull (calvarium). The etiology is multifactorial, with maternal folate deficiency being a key preventable risk factor. Genetic mutations, particularly in folate metabolism pathways (e.g., MTHFR gene), and maternal factors like diabetes also contribute.",
    morphology: "Grossly, there is an absence of the cerebral hemispheres and calvarium. The remaining brain tissue, a flattened, disorganized, hemorrhagic mass of glial tissue, blood vessels, and choroid plexus, is termed the 'area cerebrovasculosa' and is exposed to the environment. The brainstem and cerebellum may be present but are often rudimentary. Polyhydramnios is common due to impaired fetal swallowing.",
    clinicalFeatures: "The condition is incompatible with life. Most affected pregnancies result in spontaneous abortion or stillbirth. Live-born infants are unconscious, unable to see or hear, and cannot feel pain. Primitive brainstem reflexes like breathing and startle responses may be present. Physical examination reveals the absence of the cranial vault and exposed neural tissue.",
    diagnosis: "Prenatal diagnosis is made via ultrasound, which can detect the absence of the calvarium as early as the first trimester. Elevated maternal serum alpha-fetoprotein (MSAFP) is a key screening finding, as AFP leaks from the open neural tube defect into the amniotic fluid and maternal circulation. Postnatal diagnosis is confirmed by physical examination.",
    treatment: "There is no cure or treatment for anencephaly. Management is focused on supportive care for the family. Prenatal diagnosis allows for counseling and discussion of options, including pregnancy termination. For pregnancies carried to term, delivery management avoids heroic measures, and neonatal care is palliative, focusing on comfort.",
    management: "Management is centered on prevention and family support. Pre-conceptional and early pregnancy supplementation with high-dose folic acid (4mg/day) is recommended for women with a prior NTD-affected pregnancy to reduce recurrence risk. For diagnosed cases, genetic counseling and psychological support for the parents are critical components of care.",
    prognosis: "Anencephaly is uniformly fatal. A significant number of affected fetuses are stillborn. Live-born infants typically survive for only a few hours to days.",
    notes: "Failure of the rostral (anterior) neuropore to close, leading to an exposed, disorganized brain and absent skull. Preventable with maternal folate supplementation.",
    filters: {
      etiology: ["Neural Tube Defect", "Folate Deficiency", "Congenital Malformation"],
      clinical: ["Absent Calvarium", "Exposed Brain Tissue", "Polyhydramnios"],
      diagnosis: ["Ultrasound", "Elevated MSAFP", "Amniocentesis"],
      treatment: ["Supportive Care", "Palliative Care", "Pregnancy Termination"]
    }
  },
  // 2. Spina Bifida (Occulta, Meningocele, Myelomeningocele)
  {
    id: "neuro2",
    name: "Spina Bifida (Occulta, Meningocele, Myelomeningocele)",
    etiology: ["Folate Deficiency", "Genetic Factors", "Maternal Anticonvulsants"],
    pathogenesis: "Spina bifida is a neural tube defect resulting from the failure of the caudal neuropore to close during the 4th week of embryonic development. This leads to an incomplete formation of the vertebral arch. The defect's severity depends on the degree of involvement of the meninges and neural tissue. Like other NTDs, the cause is multifactorial, with maternal folate deficiency being a major risk factor. Genetic predisposition and certain maternal medications (e.g., valproate) also play a role.",
    morphology: "The defect most commonly occurs in the lumbosacral region. The three main types are: 1) Spina Bifida Occulta: The mildest form, involving a vertebral arch defect with no herniation; the overlying skin is intact, sometimes with a tuft of hair or dimple. 2) Meningocele: The meninges herniate through the vertebral defect, forming a CSF-filled sac, but the spinal cord remains in its normal position. 3) Myelomeningocele: The most severe form, where both the meninges and a malformed spinal cord (neural placode) herniate through the defect. This form is often associated with an Arnold-Chiari II malformation and hydrocephalus.",
    clinicalFeatures: "Spina Bifida Occulta: Usually asymptomatic and an incidental finding. May be associated with a tethered cord. Meningocele: Often asymptomatic or may have minor deficits. Myelomeningocele: Results in significant neurological deficits below the level of the lesion, including lower extremity paralysis, sensory loss, and neurogenic bladder and bowel dysfunction. Hydrocephalus is present in over 80% of cases.",
    diagnosis: "Prenatal diagnosis for open defects (meningocele, myelomeningocele) is made via elevated maternal serum alpha-fetoprotein (MSAFP) and confirmed with fetal ultrasound, which may show the 'lemon sign' and 'banana sign'. Spina bifida occulta is typically not detected prenatally and may be found on postnatal imaging (X-ray, MRI).",
    treatment: "Spina Bifida Occulta: No treatment unless associated with a symptomatic tethered cord (surgical release). Meningocele & Myelomeningocele: Surgical closure of the defect is performed within 24-72 hours of birth to prevent infection. Hydrocephalus almost always requires treatment with a ventriculoperitoneal (VP) shunt.",
    management: "Management is lifelong and multidisciplinary. It includes urologic management for neurogenic bladder (e.g., clean intermittent catheterization), orthopedic care for scoliosis and foot deformities, physical therapy, and bowel management programs. Regular monitoring for shunt malfunction and tethered cord syndrome is required.",
    prognosis: "Occulta and Meningocele: Prognosis is generally excellent. Myelomeningocele: Prognosis depends on the lesion level. Survival into adulthood is common, but individuals face lifelong challenges with mobility, and bladder/bowel control, and may have cognitive impairments.",
    notes: "Myelomeningocele is the most severe form, characterized by herniation of both meninges and spinal cord, and is almost always associated with an Arnold-Chiari II malformation and hydrocephalus.",
    filters: {
      etiology: ["Neural Tube Defect", "Folate Deficiency", "Congenital Malformation"],
      clinical: ["Vertebral Defect", "Neurogenic Bladder", "Lower Limb Paralysis", "Hydrocephalus"],
      diagnosis: ["Ultrasound", "Elevated MSAFP", "Lemon and Banana Sign"],
      treatment: ["Surgical Closure", "VP Shunt", "Intermittent Catheterization"]
    }
  },
  // 3. Holoprosencephaly
  {
    id: "neuro3",
    name: "Holoprosencephaly",
    etiology: ["Genetic Mutations (SHH)", "Trisomy 13", "Maternal Diabetes"],
    pathogenesis: "Holoprosencephaly (HPE) is a developmental field defect of the forebrain (prosencephalon) where it fails to cleave into two separate cerebral hemispheres during the 4th to 8th week of gestation. The Sonic Hedgehog (SHH) signaling pathway is critical for this process, and mutations in the SHH gene are a well-established cause. The defect is also strongly associated with chromosomal abnormalities, particularly Trisomy 13 (Patau syndrome), and maternal factors like severe diabetes and alcohol use.",
    morphology: "In alobar HPE, the most severe form, there is a single, undivided cerebral hemisphere (holosphere) with a single common ventricle (holoventricle). The thalamus is fused, and olfactory bulbs and tracts are absent (arhinencephaly). This is associated with severe midline facial defects, such as cyclopia, proboscis, and a midline cleft lip/palate. The severity of the facial defect often predicts the severity of the brain malformation.",
    clinicalFeatures: "Alobar HPE: Infants have severe intellectual disability, seizures, pituitary dysfunction (e.g., diabetes insipidus), and difficulty with feeding and breathing. Facial anomalies are prominent. Semilobar/Lobar HPE: Milder forms present with less severe intellectual disability, spasticity, and more subtle facial features like a single maxillary central incisor or hypotelorism.",
    diagnosis: "Prenatal diagnosis is made via fetal ultrasound, which can identify the single ventricle and associated facial anomalies. Postnatal diagnosis is confirmed with brain MRI. Karyotyping is essential to identify associated chromosomal abnormalities like Trisomy 13.",
    treatment: "There is no cure. Treatment is supportive and symptomatic, including managing seizures with anticonvulsant medications, placing a gastrostomy tube for feeding difficulties, and managing endocrine problems. A ventriculoperitoneal (VP) shunt may be required if hydrocephalus develops.",
    management: "Management is multidisciplinary, involving neurologists, endocrinologists, surgeons, and therapists. Genetic counseling is crucial for parents to discuss recurrence risk.",
    prognosis: "The prognosis is generally poor, especially for the alobar form, which is often fatal within the first year of life. Individuals with milder (lobar) forms may survive into adulthood but with significant neurological impairments.",
    notes: "Failure of forebrain (prosencephalon) cleavage into two hemispheres, strongly associated with Trisomy 13 and defects in the Sonic Hedgehog (SHH) pathway. Facial anomalies predict brain malformation severity.",
    filters: {
      etiology: ["Genetic Mutation (SHH)", "Trisomy 13", "Forebrain Malformation"],
      clinical: ["Cyclopia", "Cleft Lip/Palate", "Seizures", "Single Ventricle"],
      diagnosis: ["Fetal Ultrasound", "Brain MRI", "Karyotype"],
      treatment: ["Supportive Care", "Anticonvulsants", "VP Shunt"]
    }
  },
  // 4. Lissencephaly
  {
    id: "neuro4",
    name: "Lissencephaly",
    etiology: ["Genetic Mutations (LIS1, DCX)", "Neuronal Migration Disorder"],
    pathogenesis: "Lissencephaly ('smooth brain') is a severe neuronal migration disorder characterized by the absence (agyria) or reduction (pachygyria) of normal cerebral convolutions. It results from a failure of post-mitotic neuroblasts to migrate from the ventricular zone to the cortical plate during the 12th to 24th week of gestation. This leads to a thickened, disorganized cortex, typically with four layers instead of the normal six. The most common causes are mutations in genes like LIS1 (in Miller-Dieker syndrome) and DCX (Doublecortin, an X-linked gene).",
    morphology: "Grossly, the brain surface is smooth or has very broad, simplified gyri. The brain is often small (microcephaly). On cross-section, the cortex is markedly thickened and poorly organized, replaced by a primitive four-layered cortex. In X-linked lissencephaly (DCX mutation), males typically have lissencephaly, while heterozygous females have subcortical band heterotopia ('double cortex').",
    clinicalFeatures: "Infants present with severe neurodevelopmental delay, profound intellectual disability, and early-onset, often intractable epilepsy (infantile spasms are common). Other features include marked hypotonia evolving into spastic quadriparesis, microcephaly, and feeding difficulties. Miller-Dieker syndrome (LIS1 deletion) has a characteristic facial appearance.",
    diagnosis: "Diagnosis is made by brain MRI, which demonstrates the characteristic smooth brain surface (agyria/pachygyria) and a thickened cortex. Genetic testing for mutations in LIS1, DCX, and other associated genes confirms the specific etiology. EEG is used to characterize seizure activity.",
    treatment: "There is no cure. Treatment is focused on supportive care and symptom management. Seizures are managed with anticonvulsant medications, though they are often difficult to control. A gastrostomy tube is frequently required for nutritional support due to severe dysphagia.",
    management: "A multidisciplinary team approach is essential, including physical, occupational, and speech therapy to manage spasticity and feeding issues. Palliative care may be involved to address quality of life. Genetic counseling is important for families.",
    prognosis: "The prognosis is poor. Life expectancy is significantly reduced, with many children not surviving past the first decade due to complications like aspiration pneumonia or status epilepticus. The degree of disability is severe.",
    notes: "A 'smooth brain' due to failed neuronal migration, resulting in a thickened four-layered cortex. Associated with severe epilepsy and profound intellectual disability. Caused by mutations in LIS1 or DCX genes.",
    filters: {
      etiology: ["Neuronal Migration Disorder", "Genetic Mutation (LIS1, DCX)", "Congenital Malformation"],
      clinical: ["Smooth Brain (Agyria)", "Severe Epilepsy", "Microcephaly", "Spastic Quadriparesis"],
      diagnosis: ["Brain MRI", "Genetic Testing", "EEG"],
      treatment: ["Anticonvulsants", "Supportive Care", "Gastrostomy Tube"]
    }
  },
  // 5. Polymicrogyria
  {
    id: "neuro5",
    name: "Polymicrogyria",
    etiology: ["Intrauterine Ischemia/Infection", "Genetic Mutations", "Metabolic Disorders"],
    pathogenesis: "Polymicrogyria is a malformation of cortical development where the brain surface is irregular and characterized by an excessive number of small, abnormally folded gyri. The underlying defect is in the late stages of neuronal migration and, more importantly, post-migrational cortical organization. The cortex is improperly layered, often appearing unlayered or having four layers instead of six. Causes are heterogeneous and include disruptions to the fetal brain such as intrauterine ischemia (e.g., MCA territory), infections (e.g., CMV), and various genetic mutations.",
    morphology: "Grossly, the affected cortical surface has a bumpy, 'cobblestone' appearance due to the fusion of many small gyral folds. Microscopically, the normal six-layered cortical lamination is lost and replaced by a disorganized, often unlayered or four-layered cortex. The distribution can be focal, multifocal, or diffuse. A common pattern is bilateral perisylvian polymicrogyria.",
    clinicalFeatures: "The clinical presentation is highly variable and depends on the extent and location of the affected cortex. Common features include epilepsy (often intractable), developmental delay, intellectual disability, and spastic motor deficits. Bilateral perisylvian polymicrogyria classically presents with pseudobulbar palsy, leading to difficulties with speaking, chewing, and swallowing, along with epilepsy and cognitive impairment.",
    diagnosis: "Brain MRI is the primary diagnostic tool. It reveals the characteristic irregular cortical surface with an excessive number of small gyri and often a thickened appearance of the cortex. Genetic testing may identify an underlying monogenic cause.",
    treatment: "Treatment is symptomatic and supportive. The mainstay of medical management is the control of seizures with anticonvulsant drugs. Epilepsy surgery (e.g., focal cortical resection) may be an option for select cases of drug-resistant focal epilepsy. A gastrostomy tube may be necessary for patients with severe swallowing difficulties.",
    management: "Management requires a multidisciplinary team. Physical and occupational therapy are used to manage motor deficits and spasticity. Speech therapy is critical, especially for patients with perisylvian syndrome. Genetic counseling is offered to families.",
    prognosis: "Prognosis is highly variable. Individuals with focal, unilateral polymicrogyria may have only mild epilepsy and near-normal intelligence. Those with diffuse or bilateral forms face more severe disability, including intractable epilepsy and severe motor and cognitive impairment.",
    notes: "Malformation of late cortical organization leading to 'many small gyri' and an unlayered cortex. Caused by intrauterine insults (ischemia, CMV) or genetic defects. Bilateral perisylvian syndrome is a classic presentation.",
    filters: {
      etiology: ["Cortical Dysplasia", "Intrauterine Ischemia", "CMV Infection", "Genetic"],
      clinical: ["Epilepsy", "Developmental Delay", "Spasticity", "Pseudobulbar Palsy"],
      diagnosis: ["Brain MRI", "Genetic Testing"],
      treatment: ["Anticonvulsants", "Epilepsy Surgery", "Supportive Care"]
    }
  },
  // 6. Arnold-Chiari Malformation (Type I, Type II)
  {
    id: "neuro6",
    name: "Arnold-Chiari Malformation (Type I, Type II)",
    etiology: ["Congenital", "Small Posterior Fossa", "Associated with Myelomeningocele"],
    pathogenesis: "Chiari malformations are deformities of the posterior fossa. Chiari Type I involves the downward displacement of the cerebellar tonsils (>5 mm) below the foramen magnum, thought to result from a congenitally small posterior fossa. Chiari Type II (Arnold-Chiari) is more complex and is almost invariably associated with a lumbosacral myelomeningocele. It involves the caudal displacement of the cerebellar vermis, tonsils, and brainstem, leading to hydrocephalus due to aqueductal stenosis or CSF outflow obstruction.",
    morphology: "Type I: Herniation of peg-like cerebellar tonsils through the foramen magnum. This can obstruct CSF flow, leading to syringomyelia. Type II: In addition to tonsillar herniation, there is caudal displacement of the cerebellar vermis, a beaked tectal plate, and a small posterior fossa. It is associated with a myelomeningocele, hydrocephalus, and frequently, syringomyelia.",
    clinicalFeatures: "Type I: Often asymptomatic. Symptoms typically manifest in adolescence or adulthood and include suboccipital headache (worse with Valsalva), neck pain, and symptoms of syringomyelia (cape-like loss of pain and temperature). Type II: Presents in infancy with symptoms related to the myelomeningocele and hydrocephalus. Brainstem dysfunction can cause stridor, apnea, and difficulty swallowing.",
    diagnosis: "Brain and cervical spine MRI is the gold standard for diagnosis. It visualizes the extent of tonsillar herniation, brainstem compression, and any associated hydrocephalus or syringomyelia. Cine MRI can assess CSF flow dynamics.",
    treatment: "Type I: Asymptomatic patients are observed. For symptomatic patients, posterior fossa decompression surgery is the standard treatment. Type II: Management is complex. The myelomeningocele is closed shortly after birth. Hydrocephalus almost always requires a VP shunt. Posterior fossa decompression may be needed for symptomatic brainstem compression.",
    management: "Lifelong, multidisciplinary follow-up is required, especially for Type II, to monitor for shunt malfunction, tethered cord syndrome, and progression of syringomyelia.",
    prognosis: "Type I: Surgical outcomes are generally good for relieving headaches and stabilizing syrinx symptoms. Type II: Prognosis is dictated by the severity of the myelomeningocele and complications. Most individuals survive into adulthood but have significant lifelong disabilities.",
    notes: "Type I: Cerebellar tonsillar herniation, presents in adults with headache and syringomyelia. Type II: Cerebellar vermian herniation with myelomeningocele, presents in neonates with hydrocephalus and brainstem dysfunction.",
    filters: {
      etiology: ["Posterior Fossa Malformation", "Congenital", "Myelomeningocele"],
      clinical: ["Occipital Headache", "Syringomyelia", "Hydrocephalus", "Apnea"],
      diagnosis: ["Brain MRI", "Cervical Spine MRI", "Cine MRI"],
      treatment: ["Posterior Fossa Decompression", "VP Shunt", "Surgical Closure"]
    }
  },
  // 7. Dandy-Walker Malformation
  {
    id: "neuro7",
    name: "Dandy-Walker Malformation",
    etiology: ["Congenital", "Genetic Syndromes", "Maternal Exposures"],
    pathogenesis: "The Dandy-Walker malformation is a congenital brain malformation of the posterior fossa characterized by a classic triad: 1) Agenesis or hypoplasia of the cerebellar vermis, 2) Cystic dilation of the fourth ventricle, and 3) Enlargement of the posterior fossa. The underlying cause is thought to be a developmental failure of the roof of the fourth ventricle, leading to obstruction of the foramina of Luschka and Magendie. This causes the fourth ventricle to balloon out, forming a large posterior fossa cyst.",
    morphology: "Gross examination reveals a very large posterior fossa. The cerebellar hemispheres are often small and displaced laterally by a large, ependyma-lined cyst that occupies the space where the vermis should be. The cerebellar vermis is either completely absent or severely hypoplastic. Hydrocephalus affecting the lateral and third ventricles is present in about 80% of cases. Other CNS anomalies, such as agenesis of the corpus callosum, are common.",
    clinicalFeatures: "Presentation is typically in the first year of life. The most common sign is a progressive enlargement of the head (macrocephaly) due to hydrocephalus. Infants may show signs of increased intracranial pressure (irritability, vomiting). Developmental delay, hypotonia, and poor head control are also common. Older children may show ataxia and spasticity.",
    diagnosis: "Prenatal diagnosis can be made with fetal ultrasound. Postnatal diagnosis is confirmed with brain MRI or CT, which clearly demonstrates the complete triad of an enlarged posterior fossa, cystic dilation of the fourth ventricle, and cerebellar vermian agenesis/hypoplasia.",
    treatment: "The primary treatment is for the associated hydrocephalus, typically with a ventriculoperitoneal (VP) shunt. An alternative is to shunt the posterior fossa cyst itself (cystoperitoneal shunt). Endoscopic third ventriculostomy (ETV) is sometimes considered.",
    management: "Long-term management is multidisciplinary and focuses on developmental therapies (physical, occupational, speech). Regular follow-up is needed to monitor for shunt complications.",
    prognosis: "The prognosis is highly variable and depends on the severity of vermian hypoplasia and associated anomalies. Survivors often have significant intellectual and motor disabilities, although a minority may have near-normal development.",
    notes: "A triad of: 1) Agenesis of cerebellar vermis, 2) Cystic dilation of the 4th ventricle, and 3) Enlarged posterior fossa. Presents in infancy with macrocephaly due to hydrocephalus.",
    filters: {
      etiology: ["Posterior Fossa Malformation", "Congenital", "Cerebellar Agenesis"],
      clinical: ["Hydrocephalus", "Macrocephaly", "Ataxia", "Developmental Delay"],
      diagnosis: ["Fetal Ultrasound", "Brain MRI", "Posterior Fossa Cyst"],
      treatment: ["VP Shunt", "Cystoperitoneal Shunt", "ETV"]
    }
  },
  // 8. Neurofibromatosis (Type 1, Type 2)
  {
    id: "neuro8",
    name: "Neurofibromatosis (Type 1, Type 2)",
    etiology: ["Autosomal Dominant", "NF1 Gene Mutation", "NF2 Gene Mutation"],
    pathogenesis: "Neurofibromatoses are autosomal dominant genetic disorders. Neurofibromatosis Type 1 (NF1) is caused by a mutation in the NF1 gene on chromosome 17, which encodes neurofibromin, a tumor suppressor that downregulates RAS. Neurofibromatosis Type 2 (NF2) is caused by a mutation in the NF2 gene on chromosome 22, which encodes the tumor suppressor protein merlin (schwannomin). Loss of these proteins leads to uncontrolled cell growth and tumor formation.",
    morphology: "NF1: Characterized by multiple neurofibromas (cutaneous, plexiform), café-au-lait spots, Lisch nodules (iris hamartomas), and optic pathway gliomas. Malignant peripheral nerve sheath tumors (MPNST) can arise from plexiform neurofibromas. NF2: The hallmark is bilateral vestibular schwannomas (acoustic neuromas). Patients also develop multiple schwannomas on other cranial and spinal nerves, as well as multiple meningiomas and spinal ependymomas.",
    clinicalFeatures: "NF1: Diagnosis based on clinical criteria (≥6 café-au-lait macules, ≥2 neurofibromas, axillary freckling, optic glioma, ≥2 Lisch nodules). Learning disabilities are common. NF2: Presents with hearing loss, tinnitus, and balance problems in late teens/early twenties due to bilateral vestibular schwannomas. The mnemonic MISME (Multiple Inherited Schwannomas, Meningiomas, and Ependymomas) is used.",
    diagnosis: "Diagnosis for both is primarily clinical. Brain and spine MRI with gadolinium is essential to screen for tumors. Genetic testing for NF1 and NF2 mutations can confirm the diagnosis. Slit-lamp examination detects Lisch nodules (NF1) and cataracts (NF2).",
    treatment: "NF1: Surveillance and symptomatic treatment. MEK inhibitors (e.g., Selumetinib) are approved for inoperable plexiform neurofibromas. NF2: Management involves surveillance with serial MRIs. Treatment for vestibular schwannomas includes observation, stereotactic radiosurgery, or surgical resection. Bevacizumab can shrink tumors and improve hearing.",
    management: "Both require lifelong, multidisciplinary care with regular screening for tumor development and complications. Genetic counseling is vital.",
    prognosis: "NF1: Life expectancy is reduced, primarily due to malignancy (MPNST). NF2: Prognosis is variable; tumor burden is the main determinant of morbidity and mortality. Hearing loss is nearly universal.",
    notes: "NF1: Café-au-lait spots, neurofibromas, Lisch nodules, optic gliomas (Chromosome 17, neurofibromin). NF2: Bilateral vestibular schwannomas (Chromosome 22, merlin). Both are autosomal dominant.",
    filters: {
      etiology: ["Autosomal Dominant", "Neurocutaneous Disorder", "Tumor Suppressor Gene"],
      clinical: ["Cafe-au-lait Spots", "Neurofibromas", "Vestibular Schwannoma", "Optic Glioma"],
      diagnosis: ["Clinical Criteria", "Brain MRI", "Genetic Testing", "Slit-Lamp Exam"],
      treatment: ["Surgical Resection", "MEK Inhibitors (Selumetinib)", "Bevacizumab", "Radiosurgery"]
    }
  },
  // 9. Tuberous Sclerosis
  {
    id: "neuro9",
    name: "Tuberous Sclerosis",
    etiology: ["Autosomal Dominant", "TSC1/TSC2 Gene Mutation"],
    pathogenesis: "Tuberous Sclerosis Complex (TSC) is an autosomal dominant neurocutaneous disorder caused by mutations in either the TSC1 (hamartin) or TSC2 (tuberin) gene. These proteins form a complex that inhibits the mTOR pathway, a key regulator of cell growth. Loss of function leads to hyperactivation of mTOR and the development of hamartomas in multiple organs.",
    morphology: "Brain: Cortical tubers, subependymal nodules, and subependymal giant cell astrocytomas (SEGA). Kidneys: Angiomyolipomas. Skin: Hypomelanotic macules ('ash-leaf spots'), facial angiofibromas, shagreen patches, and ungual fibromas. Heart: Cardiac rhabdomyomas, often present at birth and may regress spontaneously.",
    clinicalFeatures: "The classic triad of seizures, intellectual disability, and facial angiofibromas is seen in less than half of patients. Epilepsy is the most common neurologic feature, often presenting as infantile spasms. Cognitive impairment and autism spectrum disorder are also very common. Renal angiomyolipomas can lead to hemorrhage.",
    diagnosis: "Diagnosis is based on major and minor clinical criteria. Major features include cortical tubers, SEGA, multiple renal angiomyolipomas, and skin lesions. Brain MRI is essential to identify tubers and SEGA. Renal ultrasound screens for angiomyolipomas. Genetic testing for TSC1/TSC2 mutations can confirm.",
    treatment: "Epilepsy is managed with anticonvulsants (vigabatrin for infantile spasms). mTOR inhibitors, such as everolimus, are a cornerstone of therapy for treating SEGA, renal angiomyolipomas, and refractory seizures. Surgical resection is used for growing SEGAs that cause hydrocephalus.",
    management: "Lifelong, multidisciplinary surveillance is required to monitor for new or progressive lesions, including regular brain MRIs, renal imaging, and developmental assessments. Genetic counseling is important.",
    prognosis: "Prognosis is highly variable. Some individuals have mild disease, while others have severe, intractable epilepsy and profound intellectual disability. mTOR inhibitors have significantly improved the management of many TSC-related complications.",
    notes: "Autosomal dominant disorder of TSC1/TSC2 genes leading to mTOR pathway hyperactivity. Characterized by hamartomas in multiple organs (brain, skin, kidneys). mTOR inhibitors (e.g., everolimus) are a key treatment.",
    filters: {
      etiology: ["Autosomal Dominant", "TSC1/TSC2 Mutation", "mTOR Pathway"],
      clinical: ["Epilepsy (Infantile Spasms)", "Ash-leaf Spots", "Angiofibromas", "Renal Angiomyolipoma", "SEGA"],
      diagnosis: ["Clinical Criteria", "Brain MRI", "Renal Ultrasound", "Genetic Testing"],
      treatment: ["mTOR Inhibitors (Everolimus)", "Anticonvulsants (Vigabatrin)", "Surgical Resection"]
    }
  },
  // 10. Von Hippel-Lindau Disease
  {
    id: "neuro10",
    name: "Von Hippel-Lindau Disease",
    etiology: ["Autosomal Dominant", "VHL Gene Mutation"],
    pathogenesis: "Von Hippel-Lindau (VHL) disease is an autosomal dominant disorder caused by a germline mutation in the VHL tumor suppressor gene on chromosome 3. The VHL protein targets hypoxia-inducible factors (HIFs) for degradation. When VHL is non-functional, HIFs accumulate, leading to overexpression of targets like VEGF. This drives angiogenesis and proliferation, resulting in highly vascular tumors and cysts.",
    morphology: "The characteristic lesions are hemangioblastomas, most common in the cerebellum, retina, and spinal cord. Other major manifestations include clear cell renal cell carcinoma (RCC), pheochromocytomas, pancreatic neuroendocrine tumors, and endolymphatic sac tumors. Cysts in the kidneys, pancreas, and epididymis are also common.",
    clinicalFeatures: "Cerebellar hemangioblastomas cause ataxia, headache, and hydrocephalus. Retinal hemangioblastomas can lead to vision loss. Pheochromocytomas cause episodic hypertension. Renal cell carcinoma is a major cause of mortality and may be asymptomatic until late stages.",
    diagnosis: "Diagnosis is made based on clinical criteria (e.g., retinal or CNS hemangioblastoma, clear cell RCC) and family history, or multiple characteristic lesions. Genetic testing for a VHL mutation is the gold standard. Surveillance includes brain/spine MRI, ophthalmologic exam, and abdominal imaging.",
    treatment: "Treatment involves surgical resection of symptomatic tumors. For RCC, nephron-sparing surgery is preferred. The HIF-2α inhibitor Belzutifan is approved for treating VHL-associated RCC, CNS hemangioblastomas, and pancreatic neuroendocrine tumors.",
    management: "Lifelong, regular surveillance for tumor development is the cornerstone of management, aiming for early detection and treatment. Genetic counseling is offered to all patients and at-risk family members.",
    prognosis: "With systematic surveillance, life expectancy has significantly improved. The main causes of mortality are complications from renal cell carcinoma and cerebellar hemangioblastomas.",
    notes: "Autosomal dominant mutation in VHL gene on chromosome 3, leading to accumulation of HIF and angiogenesis. Characterized by hemangioblastomas (cerebellum, retina), clear cell renal cell carcinoma, and pheochromocytomas.",
    filters: {
      etiology: ["Autosomal Dominant", "VHL Gene Mutation", "Tumor Suppressor Gene"],
      clinical: ["Cerebellar Hemangioblastoma", "Retinal Angioma", "Renal Cell Carcinoma", "Pheochromocytoma"],
      diagnosis: ["Genetic Testing", "Brain MRI", "Abdominal CT", "Ophthalmology Exam"],
      treatment: ["Surgical Resection", "Laser Photocoagulation", "HIF-2a Inhibitor (Belzutifan)"]
    }
  },
  // 11. Sturge-Weber Syndrome
  {
    id: "neuro11",
    name: "Sturge-Weber Syndrome",
    etiology: ["Somatic Mosaic Mutation (GNAQ)", "Neurocutaneous Disorder"],
    pathogenesis: "Sturge-Weber Syndrome (SWS) is a congenital disorder caused by a somatic mosaic mutation in the GNAQ gene. This mutation is not inherited but occurs post-fertilization. The GNAQ gene is involved in signaling pathways that regulate blood vessel development. The mutation leads to the development of capillary malformations (angiomas) affecting the face, brain, and eye.",
    morphology: "The syndrome is defined by a triad: 1) A facial capillary malformation (port-wine stain) in the ophthalmic (V1) distribution of the trigeminal nerve. 2) An ipsilateral leptomeningeal angioma (a vascular malformation over the brain surface, typically parieto-occipital). The underlying cortex often shows progressive calcification and atrophy due to chronic venous ischemia. 3) Glaucoma, affecting the ipsilateral eye.",
    clinicalFeatures: "The port-wine stain is present at birth. Neurological manifestations include seizures (often focal, starting in the first year), developmental delay, intellectual disability, and contralateral hemiparesis. Headaches are common. Glaucoma can lead to vision loss.",
    diagnosis: "Diagnosis is suspected based on the V1 port-wine stain. Contrast-enhanced brain MRI demonstrates the leptomeningeal angioma. Skull X-rays or non-contrast CT may show 'tram-track' calcifications in the cortex. A comprehensive ophthalmologic exam is mandatory to screen for glaucoma.",
    treatment: "Treatment is symptomatic. Seizures are managed with anticonvulsants. Low-dose aspirin is often recommended to reduce the risk of stroke-like episodes and seizures. Glaucoma is treated with eye drops or surgery. Laser therapy can lighten the port-wine stain.",
    management: "Requires a multidisciplinary team. Regular neurologic and ophthalmologic follow-up is essential. Physical therapy and educational support are important for developmental issues.",
    prognosis: "Prognosis is highly variable. The severity of neurologic involvement (especially intractable epilepsy) is the main determinant of long-term outcome. Some individuals have minimal symptoms, while others have severe disability.",
    notes: "Somatic GNAQ mutation causing a triad of facial port-wine stain (V1 distribution), ipsilateral leptomeningeal angioma, and glaucoma. Associated with seizures and 'tram-track' calcifications on imaging.",
    filters: {
      etiology: ["Somatic GNAQ Mutation", "Neurocutaneous Disorder", "Congenital"],
      clinical: ["Port-Wine Stain", "Leptomeningeal Angioma", "Seizures", "Glaucoma"],
      diagnosis: ["Brain MRI with Contrast", "Ophthalmology Exam", "Tram-Track Calcifications"],
      treatment: ["Anticonvulsants", "Low-Dose Aspirin", "Laser Therapy", "Glaucoma Surgery"]
    }
  },
  // 12. Cerebral Palsy

  // 12. Cerebral Palsy
  {
    id: "neuro12",
    name: "Cerebral Palsy",
    etiology: ["Prematurity", "Perinatal Hypoxia/Ischemia", "Intrauterine Infection", "Perinatal Stroke"],
    pathogenesis: "Cerebral palsy (CP) is a non-progressive disorder of motor function caused by a lesion or anomaly of the developing fetal or infant brain. It is a clinical description, not a single disease. The injury can occur prenatally, perinatally, or postnatally. The most common underlying cause is related to prematurity, which predisposes the brain to injury, particularly periventricular leukomalacia (damage to white matter near the ventricles). Other causes include intrauterine hypoxia, infections (chorioamnionitis), stroke, and congenital malformations. The resulting damage to motor pathways (e.g., corticospinal tracts) leads to the characteristic motor impairments.",
    morphology: "The neuropathologic findings are variable and reflect the underlying cause. Common findings include periventricular leukomalacia (PVL), which appears as chalky yellow plaques of white matter necrosis and subsequent gliosis or cystic lesions near the lateral ventricles. Other findings can include evidence of remote infarcts (ulegyria - mushroom-shaped gyri from perinatal ischemia), multicystic encephalopathy following global hypoxia-ischemia, or gross brain malformations.",
    clinicalFeatures: "CP is characterized by abnormal muscle tone, posture, and movement. It is classified by the predominant motor pattern: Spastic (most common, ~80%), Dyskinetic (athetoid/dystonic), Ataxic, or Mixed. The distribution can be hemiplegia, diplegia (legs > arms), or quadriplegia. Associated conditions are common, including intellectual disability, epilepsy, visual and hearing impairments, and feeding difficulties. The motor deficit is non-progressive, but clinical manifestations may change over time.",
    diagnosis: "Diagnosis is primarily clinical, based on a history of delayed motor milestones and the findings of an abnormal neurologic exam (abnormal tone, persistent primitive reflexes). Brain MRI is the most important imaging study to identify the underlying structural abnormality (e.g., PVL, stroke) and confirm the diagnosis. The diagnosis is often not confirmed until after 6-12 months of age as the motor system matures.",
    treatment: "There is no cure. Treatment is supportive and aims to maximize function and quality of life. This includes physical, occupational, and speech therapy. Spasticity is managed with oral medications (Baclofen, Diazepam), botulinum toxin injections, or intrathecal baclofen pumps. Orthopedic surgery may be required to correct contractures or deformities. Management of associated conditions like epilepsy is critical.",
    management: "A lifelong, multidisciplinary team approach is essential, involving pediatricians, neurologists, orthopedic surgeons, physiatrists, and therapists. Educational support and social services are key components of comprehensive care.",
    prognosis: "Prognosis is highly variable. Children with mild spastic diplegia may live independently with a normal lifespan. Those with severe spastic quadriplegia, profound intellectual disability, and medical comorbidities have a reduced life expectancy and require lifelong care. The ability to ambulate is a key prognostic indicator.",
    notes: "A non-progressive motor disorder from a static injury to the developing brain. Spasticity is the most common type, and prematurity is the single most important risk factor, often associated with periventricular leukomalacia.",
    filters: {
      etiology: ["Perinatal Brain Injury", "Prematurity", "Hypoxia-Ischemia"],
      clinical: ["Spasticity", "Motor Delay", "Abnormal Tone", "Non-Progressive"],
      diagnosis: ["Clinical Diagnosis", "Brain MRI", "Delayed Milestones"],
      treatment: ["Physical Therapy", "Baclofen", "Botulinum Toxin", "Orthopedic Surgery"]
    }
  },
  // 13. Periventricular Leukomalacia
  {
    id: "neuro13",
    name: "Periventricular Leukomalacia",
    etiology: ["Prematurity", "Hypoxia-Ischemia", "Inflammation"],
    pathogenesis: "Periventricular leukomalacia (PVL) is the principal ischemic brain injury in premature infants. It is characterized by the necrosis of white matter adjacent to the lateral ventricles. The periventricular white matter is a watershed zone, making it vulnerable to drops in cerebral blood flow (hypoperfusion). Furthermore, the oligodendrocyte precursors in this region are particularly susceptible to injury from hypoxia-ischemia and excitotoxicity. Maternal-fetal inflammation (e.g., chorioamnionitis) can also sensitize the developing white matter to injury.",
    morphology: "Acutely, there are focal areas of necrosis in the periventricular white matter, which appear as chalky yellow plaques. Microscopically, these areas show coagulation necrosis, axonal swelling, and macrophage infiltration. Over time, these necrotic areas may either resolve into glial scars (non-cystic PVL) or cavitate to form multiple small cysts (cystic PVL). There is a subsequent reduction in the volume of cerebral white matter and thinning of the corpus callosum. Ventriculomegaly ex vacuo (enlargement of the ventricles due to loss of brain tissue) is a common sequela.",
    clinicalFeatures: "In the neonatal period, infants with PVL may be asymptomatic or show subtle signs like hypotonia, apnea, or seizures. The major clinical manifestation is cerebral palsy, specifically spastic diplegia, which becomes apparent later in infancy. This is because the descending fibers of the corticospinal tracts that control the legs pass through the affected periventricular region. Cognitive and visual impairments can also occur.",
    diagnosis: "Cranial ultrasound is the primary modality for diagnosis in the neonatal intensive care unit (NICU). It can show increased periventricular echodensities in the acute phase and the development of cysts over weeks. Brain MRI is more sensitive, especially for detecting non-cystic PVL, and is the gold standard for assessing the long-term extent of white matter injury.",
    treatment: "There is no specific treatment to reverse the brain injury of PVL. Management is focused on prevention by optimizing perinatal care to reduce premature birth and managing hypotension and hypoxia in premature infants. Once PVL has occurred, treatment is supportive and directed at the resulting complications, primarily cerebral palsy.",
    management: "Long-term management involves a multidisciplinary team to manage the motor, cognitive, and sensory deficits associated with cerebral palsy. This includes intensive physical, occupational, and speech therapy.",
    prognosis: "The presence of cystic PVL on imaging is a strong predictor of significant motor and cognitive disability. Spastic diplegia is the classic outcome. The severity of the outcome correlates with the extent of white matter damage seen on MRI.",
    notes: "Ischemic injury (white matter necrosis) in the periventricular watershed area of premature infants. It is the major neuropathologic substrate for spastic diplegia, the most common form of cerebral palsy.",
    filters: {
      etiology: ["Prematurity", "Hypoxia-Ischemia", "Watershed Infarct"],
      clinical: ["Spastic Diplegia", "Cerebral Palsy", "Developmental Delay"],
      diagnosis: ["Cranial Ultrasound", "Brain MRI", "Ventriculomegaly"],
      treatment: ["Supportive Care", "Prevention of Prematurity", "Physical Therapy"]
    }
  },
  // II. Cerebrovascular Disease (Stroke)
  // 14. Global Cerebral Ischemia (Hypoxic/Ischemic Encephalopathy)
  {
    id: "neuro14",
    name: "Global Cerebral Ischemia (Hypoxic/Ischemic Encephalopathy)",
    etiology: ["Cardiac Arrest", "Shock", "Severe Hypotension"],
    pathogenesis: "Global cerebral ischemia occurs when there is a widespread reduction of cerebral blood flow, most commonly due to cardiac arrest or profound hypotension (shock). The severity of brain injury depends on the duration and severity of the insult. Certain neuronal populations are selectively vulnerable to hypoxic-ischemic injury. These include the pyramidal neurons of the hippocampus (CA1 region, Sommer sector), cerebellar Purkinje cells, and pyramidal neurons in layers 3, 5, and 6 of the cerebral cortex (leading to laminar necrosis).",
    morphology: "Early changes (12-24 hours) include 'red neurons' (eosinophilic cytoplasm, pyknotic nuclei). Subacute changes (24 hours to 2 weeks) involve necrosis, influx of neutrophils and then macrophages, and vascular proliferation. Late changes (after 2 weeks) show removal of necrotic tissue, loss of normal architecture, and gliosis. In watershed areas (border zones between arterial territories), damage can result in wedge-shaped infarcts. Severe global ischemia can lead to widespread necrosis and a 'respirator brain,' where the brain liquefies.",
    clinicalFeatures: "Mild cases may result in only a transient post-ischemic confusional state with full recovery. Severe, irreversible damage results in a persistent vegetative state or brain death. Patients who survive may have focal neurologic deficits reflecting the selectively vulnerable areas, such as memory impairment (hippocampal damage) or movement disorders. Widespread cortical injury leads to dementia and seizures.",
    diagnosis: "Diagnosis is based on the clinical context of a global hypoxic-ischemic event (e.g., witnessed cardiac arrest). Brain CT or MRI in the acute phase may be normal or show subtle loss of gray-white differentiation. Later imaging shows diffuse cerebral edema, followed by cortical enhancement and eventual diffuse atrophy with ventricular enlargement. EEG can show a range of abnormalities from slowing to burst-suppression or electrocerebral silence.",
    treatment: "Acute management focuses on restoring systemic circulation and oxygenation. Therapeutic hypothermia (cooling the body to 32-36°C for 24 hours) is a neuroprotective strategy used in comatose adult survivors of out-of-hospital cardiac arrest to improve neurologic outcomes. Otherwise, treatment is supportive, including management of cerebral edema and seizures.",
    management: "Long-term management involves rehabilitation for persistent neurologic deficits. For patients with severe, irreversible brain damage, this involves discussions about goals of care and potential withdrawal of life-sustaining treatment.",
    prognosis: "Prognosis is generally poor. The duration of the ischemic insult is the most critical factor. Poor prognostic signs include prolonged coma, absent pupillary or corneal reflexes, and myoclonic status epilepticus.",
    notes: "Brain injury from widespread hypoperfusion (e.g., cardiac arrest). Selectively vulnerable areas include hippocampal CA1 neurons, cerebellar Purkinje cells, and cortical watershed zones. Therapeutic hypothermia can improve outcomes.",
    filters: {
      etiology: ["Cardiac Arrest", "Hypotension", "Hypoxia-Ischemia"],
      clinical: ["Coma", "Persistent Vegetative State", "Seizures", "Memory Loss"],
      diagnosis: ["Clinical Context", "Brain MRI/CT", "EEG"],
      treatment: ["Therapeutic Hypothermia", "Supportive Care", "Restore Circulation"]
    }
  },
  // 15. Focal Cerebral Ischemia (Infarction)
  {
    id: "neuro15",
    name: "Focal Cerebral Ischemia (Infarction)",
    etiology: ["Thrombosis", "Embolism", "Vasculitis"],
    pathogenesis: "Focal cerebral ischemia, or ischemic stroke, results from the occlusion of a cerebral artery, leading to infarction (tissue death) in a specific vascular territory. The core of the infarct suffers irreversible damage within minutes. Surrounding this core is a zone of borderline-perfused tissue called the ischemic penumbra, which is potentially salvageable if blood flow is restored promptly. The two main mechanisms are: 1) Thrombotic Stroke: Occlusion due to a thrombus forming on an underlying atherosclerotic plaque, typically in large vessels like the carotid artery or middle cerebral artery. 2) Embolic Stroke: Occlusion by an embolus that travels from a distant site, most commonly the heart (e.g., in atrial fibrillation), carotid arteries, or aortic arch.",
    morphology: "Gross changes evolve over time. <12 hours: No visible change. 12-24 hours: Tissue becomes pale, soft, and swollen. 2-10 days: Brain becomes gelatinous and friable, with a clear boundary between normal and infarcted tissue. 10 days to 3 weeks: Tissue liquefies, eventually leaving a fluid-filled cystic cavity lined by glial scars. Microscopic changes begin with 'red neurons' (12-24 hrs), followed by neutrophilic infiltration (1-3 days), then macrophage/microglial infiltration to phagocytose debris (3-7 days), and finally gliosis (astrocytes forming a glial scar) around the cystic cavity (>2 weeks).",
    clinicalFeatures: "The clinical presentation is a sudden onset of focal neurologic deficits corresponding to the affected arterial territory. Common examples include: Middle Cerebral Artery (MCA) stroke: Contralateral hemiparesis and sensory loss (face and arm > leg), aphasia (if dominant hemisphere), hemineglect (if non-dominant). Anterior Cerebral Artery (ACA) stroke: Contralateral hemiparesis and sensory loss (leg > arm). Posterior Cerebral Artery (PCA) stroke: Contralateral homonymous hemianopia.",
    diagnosis: "Diagnosis is a clinical emergency. Non-contrast head CT is the crucial initial imaging test to exclude hemorrhage. A CT or MR angiogram can identify the vessel occlusion. Diffusion-weighted MRI (DWI) is the most sensitive test for detecting an acute infarct, showing restricted diffusion within minutes of onset.",
    treatment: "Acute treatment aims to restore blood flow (reperfusion). Intravenous thrombolysis with alteplase (tPA) is effective if given within a 3 to 4.5-hour window from symptom onset. Mechanical thrombectomy (endovascular clot retrieval) is the standard of care for large vessel occlusions (e.g., MCA, internal carotid) and can be performed up to 24 hours after onset in select patients. Long-term secondary prevention includes antiplatelet agents (aspirin, clopidogrel), statins, and management of risk factors (hypertension, diabetes, atrial fibrillation).",
    management: "Post-stroke care involves rehabilitation (physical, occupational, speech therapy) to maximize functional recovery. Management of complications such as cerebral edema, aspiration pneumonia, and deep vein thrombosis is critical in the acute phase.",
    prognosis: "Prognosis depends on the size and location of the infarct, the patient's age and comorbidities, and the timeliness of reperfusion therapy. About one-third of patients recover well, one-third are left with significant disability, and one-third die.",
    notes: "Sudden focal neurologic deficit from arterial occlusion. Non-contrast CT is vital to rule out hemorrhage. Treatment is time-sensitive reperfusion with tPA or mechanical thrombectomy. The ischemic penumbra is the target of acute therapy.",
    filters: {
      etiology: ["Thrombosis", "Embolism", "Atherosclerosis", "Atrial Fibrillation"],
      clinical: ["Sudden Focal Deficit", "Hemiparesis", "Aphasia", "Hemineglect"],
      diagnosis: ["Non-Contrast CT", "Diffusion-Weighted MRI", "CT Angiography"],
      treatment: ["Alteplase (tPA)", "Mechanical Thrombectomy", "Antiplatelets"]
    }
  },
  // 16. Intraparenchymal Hemorrhage (Hypertensive Hemorrhage)
  {
    id: "neuro16",
    name: "Intraparenchymal Hemorrhage (Hypertensive Hemorrhage)",
    etiology: ["Hypertension", "Cerebral Amyloid Angiopathy", "AVM"],
    pathogenesis: "Intraparenchymal hemorrhage is bleeding directly into the brain parenchyma. The most common cause is chronic hypertension, which leads to the development of Charcot-Bouchard microaneurysms in small, penetrating arteries. Rupture of these microaneurysms causes hemorrhage. The most common locations for hypertensive hemorrhages are the basal ganglia (putamen, ~50%), thalamus, pons, and cerebellum. In older, normotensive individuals, cerebral amyloid angiopathy (CAA) is a common cause, leading to 'lobar' hemorrhages (in the cortex/subcortical white matter) due to weakening of vessel walls by amyloid deposition.",
    morphology: "Acutely, there is a central core of clotted blood which displaces and compresses the adjacent brain parenchyma. A rim of edema surrounds the hematoma. Over time, the clot is gradually resolved by macrophages, which become filled with hemosiderin. Eventually, the hemorrhage is replaced by a slit-like, brownish cavity lined with hemosiderin-laden macrophages and reactive astrocytes.",
    clinicalFeatures: "Symptoms evolve over minutes to hours and are related to the location and size of the bleed. They typically include focal neurologic deficits similar to ischemic stroke but are often accompanied by signs of increased intracranial pressure (ICP) such as headache, vomiting, and a progressively decreasing level of consciousness. Large hemorrhages can cause herniation and death. Pontine hemorrhage classically causes pinpoint pupils, coma, and decerebrate posturing. Cerebellar hemorrhage causes ataxia, vomiting, and inability to stand.",
    diagnosis: "Non-contrast head CT is the gold standard for diagnosis. It immediately shows hyperdense (bright) blood within the brain parenchyma. CT angiography may be performed to look for an underlying vascular malformation, especially in younger patients or those with lobar hemorrhages.",
    treatment: "Treatment is primarily medical and supportive. The most critical intervention is aggressive blood pressure control (e.g., target systolic BP <140 mmHg) to prevent hematoma expansion. Reversal of any coagulopathy is essential. For patients with large hematomas causing significant mass effect or hydrocephalus (e.g., cerebellar hemorrhage >3 cm), surgical evacuation of the clot may be life-saving.",
    management: "Patients are managed in an intensive care unit for close neurologic monitoring and ICP management. This may include osmotic therapy (mannitol, hypertonic saline) and temporary CSF diversion (external ventricular drain) for hydrocephalus.",
    prognosis: "Prognosis is generally poor, with a 30-day mortality rate of 30-50%. The initial volume of the hemorrhage and the patient's level of consciousness (Glasgow Coma Scale score) are the strongest predictors of outcome.",
    notes: "Bleeding into brain parenchyma, most commonly caused by hypertension leading to rupture of Charcot-Bouchard microaneurysms in deep brain structures (basal ganglia, thalamus, pons). Non-contrast CT is diagnostic.",
    filters: {
      etiology: ["Hypertension", "Charcot-Bouchard Aneurysm", "Cerebral Amyloid Angiopathy"],
      clinical: ["Headache", "Vomiting", "Decreased Consciousness", "Focal Deficit"],
      diagnosis: ["Non-Contrast CT", "Hyperdense Blood"],
      treatment: ["Blood Pressure Control", "Surgical Evacuation", "Reverse Coagulopathy"]
    }
  },
  // 17. Subarachnoid Hemorrhage (Saccular Aneurysm / Berry Aneurysm)
  {
    id: "neuro17",
    name: "Subarachnoid Hemorrhage (Saccular Aneurysm / Berry Aneurysm)",
    etiology: ["Ruptured Saccular Aneurysm", "Trauma", "AVM"],
    pathogenesis: "Subarachnoid hemorrhage (SAH) is bleeding into the subarachnoid space. The most common non-traumatic cause (~85% of cases) is the rupture of a saccular (berry) aneurysm. These aneurysms are thin-walled outpouchings that occur at arterial branch points in the circle of Willis, where there is a congenital absence of the internal elastic lamina and smooth muscle media. They are not present at birth but develop over time under the stress of hypertension. Risk factors for rupture include hypertension, smoking, and certain genetic conditions (e.g., ADPKD, Ehlers-Danlos syndrome).",
    morphology: "Saccular aneurysms are typically rounded, thin-walled structures. The most common location is the anterior circulation, particularly at the junction of the anterior communicating artery (ACom) with the anterior cerebral artery (ACA). Rupture leads to extravasation of blood under arterial pressure into the subarachnoid space, bathing the surface of the brain and spinal cord. The blood can irritate the meninges and cerebral vessels, leading to vasospasm.",
    clinicalFeatures: "The classic presentation is the sudden onset of a severe, explosive headache, often described as 'the worst headache of my life'. This is frequently accompanied by nuchal rigidity (stiff neck), photophobia, vomiting, and a brief loss of consciousness. A 'sentinel headache' from a minor leak may precede the major rupture in some cases.",
    diagnosis: "A non-contrast head CT is the initial test of choice and shows hyperdense blood in the subarachnoid space (e.g., basal cisterns, sulci, Sylvian fissure) in over 90% of cases within the first 24 hours. If the CT is negative but clinical suspicion is high, a lumbar puncture (LP) must be performed. The LP will show an elevated opening pressure, high red blood cell count, and xanthochromia (yellowish discoloration of the CSF due to bilirubin from RBC breakdown), which confirms the diagnosis. Once SAH is confirmed, a CT angiogram is performed to identify the ruptured aneurysm.",
    treatment: "The primary goal is to secure the aneurysm to prevent re-bleeding, which has a high mortality rate. This is done either by endovascular coiling (placing platinum coils into the aneurysm via catheter) or surgical clipping (placing a metal clip across the neck of the aneurysm via craniotomy). Coiling is now the preferred method for most aneurysms. Nimodipine, a calcium channel blocker, is given to all patients to reduce the risk of delayed cerebral ischemia from vasospasm, which is a major cause of morbidity and mortality occurring 4-14 days after the initial bleed.",
    management: "Patients are managed in a neuro-ICU. Management includes blood pressure control, ICP monitoring, and surveillance for vasospasm using transcranial Doppler or angiography. Hydrocephalus is a common complication and may require an external ventricular drain or permanent shunt.",
    prognosis: "Despite modern treatment, SAH remains a devastating condition with a mortality rate of 25-50%. Of the survivors, about half are left with persistent neurologic deficits. Re-bleeding and vasospasm are the most feared complications.",
    notes: "Caused by rupture of a saccular (berry) aneurysm in the circle of Willis. Presents with a 'thunderclap headache' or 'worst headache of life'. Diagnosis is by non-contrast CT, or LP showing xanthochromia. Treatment is coiling or clipping the aneurysm and giving nimodipine to prevent vasospasm.",
    filters: {
      etiology: ["Ruptured Berry Aneurysm", "Circle of Willis", "ADPKD"],
      clinical: ["Thunderclap Headache", "Worst Headache of Life", "Nuchal Rigidity"],
      diagnosis: ["Non-Contrast CT", "Lumbar Puncture", "Xanthochromia", "CT Angiography"],
      treatment: ["Endovascular Coiling", "Surgical Clipping", "Nimodipine"]
    }
  },
  // 18. Arteriovenous Malformation (AVM)
  {
    id: "neuro18",
    name: "Arteriovenous Malformation (AVM)",
    etiology: ["Congenital Vascular Anomaly"],
    pathogenesis: "An arteriovenous malformation (AVM) is a congenital developmental anomaly of blood vessels characterized by a direct connection between arteries and veins, bypassing the normal intervening capillary bed. This creates a high-flow, low-resistance shunt. The core of the AVM is a tangled mass of abnormal vessels called the nidus. The feeding arteries are often enlarged and tortuous, and the draining veins are engorged and thickened due to exposure to high arterial pressure. The vessels within the nidus are prone to rupture because they are structurally abnormal, lacking a normal muscularis layer and internal elastic lamina.",
    morphology: "Grossly, an AVM appears as a tangled 'bag of worms' of tortuous blood vessels. They most commonly occur in the cerebral hemispheres, often in the territory of the middle cerebral artery. Microscopically, the nidus consists of a mixture of malformed arteries and veins separated by gliotic brain tissue, which often contains evidence of prior hemorrhage (hemosiderin).",
    clinicalFeatures: "AVMs can present in several ways. The most common and devastating presentation is intracranial hemorrhage (intraparenchymal or subarachnoid), which occurs in about 50% of patients, typically between the ages of 10 and 30. Other presentations include seizures (due to irritation of the adjacent cortex), recurrent headaches, or focal neurologic deficits due to a 'steal phenomenon' where blood is shunted away from normal brain tissue into the low-resistance AVM.",
    diagnosis: "CT angiography (CTA) or MR angiography (MRA) can identify the AVM. However, conventional digital subtraction angiography (DSA) is the gold standard for diagnosis and characterization. It provides detailed information about the feeding arteries, the structure of the nidus, and the pattern of venous drainage, which is essential for treatment planning.",
    treatment: "The goal of treatment is to obliterate the AVM and eliminate the risk of hemorrhage. The main treatment options, used alone or in combination, are: 1) Microsurgical excision: Complete surgical removal of the AVM. This offers an immediate cure but carries risks depending on the AVM's size and location. 2) Stereotactic radiosurgery (e.g., Gamma Knife): A focused dose of radiation is delivered to the nidus, causing progressive thrombosis and obliteration over 1-3 years. It is best for small, deep-seated AVMs. 3) Endovascular embolization: A catheter is used to inject a glue-like substance into the feeding arteries to block blood flow to the nidus. It is often used as an adjunct to reduce the size of the AVM before surgery or radiosurgery.",
    management: "The decision to treat an unruptured AVM is complex and involves weighing the cumulative lifetime risk of hemorrhage against the immediate risks of intervention. The Spetzler-Martin grading scale is used to estimate surgical risk based on size, location (eloquent vs. non-eloquent cortex), and venous drainage pattern.",
    prognosis: "The annual risk of hemorrhage from an untreated AVM is about 2-4%. Following a rupture, the risk of re-bleeding is higher in the first year. Successful obliteration of the AVM eliminates the risk of future hemorrhage.",
    notes: "A congenital 'tangle of vessels' with direct artery-to-vein shunting, bypassing capillaries. Presents with hemorrhage in young adults, seizures, or headaches. Digital subtraction angiography is the gold standard for diagnosis.",
    filters: {
      etiology: ["Congenital Vascular Malformation", "High-Flow Shunt"],
      clinical: ["Intracranial Hemorrhage", "Seizures", "Headache", "Steal Phenomenon"],
      diagnosis: ["Digital Subtraction Angiography", "CTA/MRA", "Nidus"],
      treatment: ["Surgical Excision", "Stereotactic Radiosurgery", "Embolization"]
    }
  },
  // 19. Lacunar Infarcts
  {
    id: "neuro19",
    name: "Lacunar Infarcts",
    etiology: ["Hypertension", "Diabetes Mellitus", "Lipohyalinosis"],
    pathogenesis: "Lacunar infarcts are small (<15 mm) ischemic strokes that occur in the deep structures of the brain, such as the basal ganglia, thalamus, internal capsule, and pons. They are caused by the occlusion of a single, small penetrating artery. The most common underlying pathology is lipohyalinosis, a degenerative change in the vessel wall characterized by hyaline thickening and fibrinoid necrosis, which is strongly associated with chronic hypertension and diabetes. This process narrows the vessel lumen, making it prone to occlusion.",
    morphology: "Acutely, there is a small area of liquefactive necrosis. Over time, this necrotic tissue is removed by macrophages, leaving behind a small, fluid-filled cavity, or 'lacune' (lake). These lacunes are the characteristic pathologic finding. Multiple lacunes can accumulate over time, contributing to vascular dementia.",
    clinicalFeatures: "Lacunar infarcts cause specific, well-defined clinical syndromes depending on their location. The five classic lacunar syndromes are: 1) Pure Motor Stroke: Contralateral hemiparesis (face, arm, and leg equally) from an infarct in the posterior limb of the internal capsule or pons. 2) Pure Sensory Stroke: Contralateral sensory loss from an infarct in the thalamus. 3) Ataxic Hemiparesis: A combination of cerebellar and motor symptoms on the same side of the body. 4) Dysarthria-Clumsy Hand Syndrome. 5) Sensorimotor Stroke. Importantly, these strokes do not cause 'cortical signs' such as aphasia, neglect, or visual field deficits.",
    diagnosis: "Brain MRI, particularly diffusion-weighted imaging (DWI), is the best modality to visualize the small, acute infarct. A head CT may be negative due to the small size of the lesion. The diagnosis is often made clinically based on the presence of a classic lacunar syndrome in a patient with vascular risk factors.",
    treatment: "Acute treatment is the same as for other ischemic strokes, although intravenous tPA is less commonly used as patients may present outside the time window or with mild symptoms. The cornerstone of treatment is aggressive long-term secondary prevention, including strict blood pressure control, antiplatelet therapy (aspirin or clopidogrel), statins, and management of diabetes.",
    management: "Focuses on risk factor modification to prevent recurrent strokes. As lacunar infarcts accumulate, they can lead to significant cognitive and motor disability (e.g., vascular parkinsonism, pseudobulbar affect).",
    prognosis: "The short-term prognosis for a single lacunar infarct is generally good, with significant recovery often occurring. However, the long-term prognosis depends on the control of underlying vascular risk factors, as the cumulative burden of multiple lacunes can lead to progressive neurologic decline and vascular dementia.",
    notes: "Small, deep infarcts (<15mm) caused by occlusion of a single penetrating artery due to lipohyalinosis from chronic hypertension. Cause pure motor or pure sensory strokes without cortical signs. Leave behind lacunes (small cavities).",
    filters: {
      etiology: ["Hypertension", "Lipohyalinosis", "Small Vessel Disease"],
      clinical: ["Pure Motor Stroke", "Pure Sensory Stroke", "No Cortical Signs"],
      diagnosis: ["Brain MRI (DWI)", "Clinical Syndrome"],
      treatment: ["Blood Pressure Control", "Antiplatelets", "Statins"]
    }
  },
  // 20. Slit Hemorrhages
  {
    id: "neuro20",
    name: "Slit Hemorrhages",
    etiology: ["Chronic Hypertension"],
    pathogenesis: "Slit hemorrhages are small, old hemorrhages found in the deep brain structures (basal ganglia, thalamus, white matter). They are a marker of severe, chronic hypertensive cerebrovascular disease. The pathogenesis involves the rupture of small, penetrating blood vessels that have been weakened by hypertension. The resulting small bleed dissects along white matter tracts. Over time, the blood is resorbed, leaving behind a 'slit-like' cavity.",
    morphology: "Microscopically, a slit hemorrhage appears as a narrow, linear cavity surrounded by brownish discoloration. The discoloration is due to residual hemosiderin-laden macrophages. There is also evidence of surrounding gliosis. These lesions are often found in conjunction with other signs of hypertensive damage, such as lacunar infarcts and arteriolosclerosis.",
    clinicalFeatures: "Slit hemorrhages themselves are typically clinically silent and are a pathologic finding. However, their presence indicates severe, long-standing small vessel disease due to hypertension. Patients with these findings are at high risk for lacunar strokes and may have signs of subcortical vascular dementia, such as gait abnormalities, cognitive slowing, and pseudobulbar affect.",
    diagnosis: "Slit hemorrhages are not typically diagnosed clinically in isolation. They may be visible on advanced MRI sequences (like gradient echo or susceptibility-weighted imaging) as small, linear areas of signal loss, representing hemosiderin deposition. However, they are primarily a histopathologic diagnosis.",
    treatment: "There is no treatment for the slit hemorrhages themselves. Management is focused on the aggressive control of the underlying cause, which is chronic hypertension. This includes lifestyle modifications and antihypertensive medications.",
    management: "Management is centered on secondary prevention of further cerebrovascular events by controlling blood pressure and other vascular risk factors.",
    prognosis: "The presence of slit hemorrhages is a marker of advanced cerebrovascular disease and is associated with a poor long-term prognosis, including an increased risk of future stroke and cognitive decline.",
    notes: "Slit-like cavities in the deep brain resulting from the resorption of small, old hemorrhages. They are a pathologic marker of severe chronic hypertension.",
    filters: {
      etiology: ["Chronic Hypertension", "Small Vessel Disease"],
      clinical: ["Clinically Silent", "Marker of Vascular Dementia"],
      diagnosis: ["Pathologic Finding", "MRI (Gradient Echo)"],
      treatment: ["Blood Pressure Control"]
    }
  },

  // 21. Hypertensive Encephalopathy
  {
    id: "neuro21",
    name: "Hypertensive Encephalopathy",
    etiology: ["Malignant Hypertension", "Renal Failure", "Eclampsia"],
    pathogenesis: "Hypertensive encephalopathy is an acute syndrome caused by a sudden, severe elevation in blood pressure that overwhelms the brain's autoregulatory capacity. When mean arterial pressure rises above ~150 mmHg, cerebral arterioles are forced to dilate, leading to a breakdown of the blood-brain barrier. This causes extravasation of plasma and macromolecules into the brain parenchyma, resulting in diffuse vasogenic edema. The posterior circulation is often preferentially affected due to its less robust sympathetic innervation, leading to the common clinical-radiologic syndrome known as Posterior Reversible Encephalopathy Syndrome (PRES).",
    morphology: "The brain is grossly edematous, particularly in the parieto-occipital regions. Microscopically, there is widespread vasogenic edema in the white matter, fibrinoid necrosis of arterioles, and petechial hemorrhages. There is no true infarction unless the condition is complicated by secondary ischemia.",
    clinicalFeatures: "The onset is subacute (hours to days). The classic presentation includes severe headache, confusion, vomiting, visual disturbances (blurred vision, cortical blindness), and seizures, all in the context of severely elevated blood pressure (e.g., >220/120 mmHg). Papilledema (swelling of the optic disc) is a key finding on funduscopic exam, indicating increased intracranial pressure. If untreated, it can progress to stupor, coma, and death.",
    diagnosis: "Diagnosis is clinical, based on characteristic neurologic symptoms in a patient with malignant hypertension, and the improvement of symptoms with blood pressure reduction. Brain MRI is the imaging modality of choice and classically shows symmetric T2/FLAIR hyperintensities (indicating vasogenic edema) in the subcortical white matter of the posterior cerebral hemispheres (parieto-occipital lobes), consistent with PRES.",
    treatment: "This is a medical emergency. The goal is to carefully lower the blood pressure. The mean arterial pressure should be reduced by no more than 20-25% within the first few hours to avoid inducing cerebral ischemia. Intravenous antihypertensive agents such as labetalol, nicardipine, or clevidipine are used. Anticonvulsants are given to control seizures.",
    management: "Patients require admission to an ICU for continuous blood pressure monitoring with an arterial line and frequent neurologic assessments during controlled blood pressure reduction.",
    prognosis: "If recognized and treated promptly, the condition is fully reversible, and patients can make a complete neurologic recovery within days to weeks. Delay in treatment can lead to irreversible brain damage from hemorrhage or infarction, coma, and death.",
    notes: "Acute, reversible brain dysfunction due to malignant hypertension overwhelming cerebral autoregulation, leading to vasogenic edema. Presents with headache, confusion, seizures, and papilledema. MRI often shows posterior reversible encephalopathy syndrome (PRES).",
    filters: {
      etiology: ["Malignant Hypertension", "Autoregulation Failure", "PRES"],
      clinical: ["Headache", "Confusion", "Seizures", "Papilledema", "Visual Disturbance"],
      diagnosis: ["Clinical Diagnosis", "Brain MRI", "Posterior Edema"],
      treatment: ["IV Antihypertensives", "Labetalol", "Nicardipine", "ICU Admission"]
    }
  },
  // III. Trauma
  // 22. Epidural Hematoma
  {
    id: "neuro22",
    name: "Epidural Hematoma",
    etiology: ["Head Trauma", "Skull Fracture", "Middle Meningeal Artery Tear"],
    pathogenesis: "An epidural hematoma (EDH) is a collection of blood in the potential space between the dura mater and the inner surface of the skull. It is almost always caused by a skull fracture, typically of the thin temporal bone, which tears the underlying middle meningeal artery. Because the bleeding is arterial, the hematoma can expand rapidly and exert significant mass effect on the brain.",
    morphology: "The hematoma is composed of clotted arterial blood. On cross-section, it appears as a biconvex or lens-shaped collection of blood that is sharply demarcated and does not cross suture lines, because the dura is tightly attached to the skull at these points. The underlying brain is compressed.",
    clinicalFeatures: "The classic presentation is a 'lucid interval'. The patient suffers head trauma with a brief initial loss of consciousness, followed by a period of being conscious and alert (the lucid interval), which can last for several hours. As the hematoma expands and intracranial pressure rises, the patient's level of consciousness rapidly deteriorates, progressing to coma. Uncal herniation can occur, causing an ipsilateral fixed and dilated pupil ('blown pupil') and contralateral hemiparesis.",
    diagnosis: "Non-contrast head CT is the diagnostic study of choice. It demonstrates a hyperdense, biconvex (lens-shaped) collection of blood adjacent to the skull that does not cross suture lines.",
    treatment: "An epidural hematoma is a neurosurgical emergency. The definitive treatment is prompt surgical evacuation of the clot, typically via a craniotomy, and ligation of the bleeding vessel (the middle meningeal artery). Small, stable hematomas in asymptomatic patients may occasionally be managed with close observation.",
    management: "Pre-operative management focuses on stabilizing the patient and managing intracranial pressure. If signs of herniation are present, emergency measures like hyperventilation and osmotic therapy (mannitol) may be used as a bridge to surgery.",
    prognosis: "Prognosis is excellent if the hematoma is evacuated before significant neurologic deterioration occurs. If treatment is delayed and the patient becomes comatose, the prognosis is much poorer, with high rates of mortality and severe disability.",
    notes: "Arterial bleed (middle meningeal artery) between the dura and skull, often from a temporal bone fracture. Classic presentation includes a 'lucid interval'. CT shows a biconvex (lens-shaped) hematoma that does not cross sutures. Requires emergency surgical evacuation.",
    filters: {
      etiology: ["Trauma", "Skull Fracture", "Middle Meningeal Artery"],
      clinical: ["Lucid Interval", "Blown Pupil", "Decreased Consciousness"],
      diagnosis: ["Non-Contrast CT", "Biconvex Hematoma", "Lens-Shaped"],
      treatment: ["Surgical Evacuation", "Craniotomy", "Neurosurgical Emergency"]
    }
  },
  // 23. Subdural Hematoma
  {
    id: "neuro23",
    name: "Subdural Hematoma",
    etiology: ["Head Trauma", "Cerebral Atrophy", "Torn Bridging Veins"],
    pathogenesis: "A subdural hematoma (SDH) is a collection of blood in the space between the dura mater and the arachnoid mater. It is caused by the tearing of bridging veins that cross the subdural space to drain from the surface of the brain into the dural venous sinuses. These veins are vulnerable to shear injury, especially in the context of cerebral atrophy (as seen in the elderly or in alcoholics), where the brain has more room to move within the skull. Even minor trauma can cause an SDH in these individuals. Because the bleeding is venous, it is often slower to develop than an epidural hematoma.",
    morphology: "The hematoma is composed of venous blood. On cross-section, it appears as a crescent-shaped collection of blood that spreads out over the surface of the hemisphere. It can cross suture lines but does not cross dural reflections (like the falx cerebri). SDHs are classified by timing: Acute (<3 days, hyperdense on CT), Subacute (3 days-3 weeks, isodense), and Chronic (>3 weeks, hypodense). Chronic SDHs often develop a fibrous membrane.",
    clinicalFeatures: "Acute SDH: Presents after significant trauma with a progressive decline in consciousness. There is no lucid interval. Subacute/Chronic SDH: More common in the elderly. The onset is insidious, with fluctuating or slowly progressive symptoms like headache, confusion, cognitive decline, and focal deficits, often mimicking dementia or stroke.",
    diagnosis: "Non-contrast head CT is the diagnostic study of choice. It shows a crescent-shaped collection of blood over the cerebral convexity. The density of the hematoma depends on its age (acute is hyperdense, chronic is hypodense).",
    treatment: "Treatment depends on the size of the hematoma and the patient's clinical status. Large acute SDHs causing significant mass effect and neurologic decline require emergency surgical evacuation (craniotomy). Small acute SDHs and most chronic SDHs can be managed more electively, often with drainage through one or more burr holes.",
    management: "Supportive care and management of intracranial pressure are key. Reversal of any coagulopathy is important. Patients with chronic SDH have a high recurrence rate.",
    prognosis: "The prognosis for acute SDH is often poor because it is associated with significant underlying brain injury (contusions, axonal injury). The mortality rate is high. The prognosis for chronic SDH is generally better, especially if treated before severe neurologic decline.",
    notes: "Venous bleed (torn bridging veins) between the dura and arachnoid. Common in the elderly and alcoholics due to brain atrophy. CT shows a crescent-shaped hematoma that can cross sutures. Presentation can be acute (trauma) or chronic (insidious decline).",
    filters: {
      etiology: ["Trauma", "Bridging Veins", "Cerebral Atrophy", "Elderly"],
      clinical: ["Progressive Decline", "Headache", "Confusion", "Fluctuating Symptoms"],
      diagnosis: ["Non-Contrast CT", "Crescent-Shaped Hematoma"],
      treatment: ["Surgical Evacuation", "Burr Holes", "Craniotomy"]
    }
  },
  // 24. Cerebral Contusion
  {
    id: "neuro24",
    name: "Cerebral Contusion",
    etiology: ["Head Trauma", "Coup-Contrecoup Injury"],
    pathogenesis: "A cerebral contusion is a 'bruise' of the brain parenchyma caused by direct trauma. It involves disruption of small blood vessels and extravasation of blood into the brain tissue. Contusions are common at the site of impact (a 'coup' injury) and at a point opposite the impact (a 'contrecoup' injury), which occurs as the brain strikes the inside of the skull. They most frequently occur in the frontal and temporal lobes, where the brain impacts the rough, irregular surfaces of the anterior and middle cranial fossae.",
    morphology: "Contusions are wedge-shaped, with the base of the wedge on the cortical surface and the apex pointing into the white matter. Acutely, they consist of edema and hemorrhage. Over time, the blood is resorbed by macrophages, leaving behind a depressed, yellowish-brown (hemosiderin-stained) glial scar on the surface of the brain. These old contusions are known as 'plaque jaune' and can be epileptogenic.",
    clinicalFeatures: "The clinical presentation depends on the size and location of the contusions. Small contusions may be asymptomatic. Larger contusions can cause focal neurologic deficits, seizures, or a decreased level of consciousness due to mass effect from edema and hemorrhage. 'Blossoming' of contusions, where they enlarge due to continued bleeding in the first 24-48 hours, is a common and dangerous phenomenon.",
    diagnosis: "Non-contrast head CT is the standard initial imaging test. It shows focal areas of hyperdensity (blood) mixed with hypodensity (edema) within the brain parenchyma, typically in the inferior frontal and temporal lobes. Follow-up CT scans are often performed to monitor for blossoming.",
    treatment: "Management is typically non-surgical and supportive. It focuses on monitoring and controlling intracranial pressure (ICP) in an ICU setting. This may involve sedation, osmotic therapy (mannitol), and in severe cases, decompressive craniectomy. Anticonvulsants may be used for seizure prophylaxis.",
    management: "Close neurologic monitoring and serial CT scans are essential in the first 48 hours to detect any enlargement of the contusions or worsening cerebral edema.",
    prognosis: "Prognosis is variable and depends on the extent of the contusions and associated injuries (e.g., diffuse axonal injury). Patients are at long-term risk for post-traumatic epilepsy.",
    notes: "A 'bruise' of the brain from direct impact, most common in frontal and temporal lobes. Coup (at impact site) and contrecoup (opposite impact site) injuries are characteristic. Old contusions ('plaque jaune') are epileptogenic foci.",
    filters: {
      etiology: ["Trauma", "Coup-Contrecoup"],
      clinical: ["Focal Deficit", "Seizures", "Decreased Consciousness"],
      diagnosis: ["Non-Contrast CT", "Parenchymal Hemorrhage", "Edema"],
      treatment: ["ICP Management", "Supportive Care", "Decompressive Craniectomy"]
    }
  },
  // 25. Diffuse Axonal Injury
  {
    id: "neuro25",
    name: "Diffuse Axonal Injury",
    etiology: ["Traumatic Brain Injury", "Rotational Acceleration/Deceleration"],
    pathogenesis: "Diffuse axonal injury (DAI) is a severe form of traumatic brain injury caused by rapid rotational acceleration and deceleration forces, such as those seen in motor vehicle accidents or shaken baby syndrome. The shearing forces stretch and damage long axons in the white matter tracts of the brain. The primary injury is not immediate transection, but rather a disruption of the axonal cytoskeleton, which triggers a cascade of events over hours to days, leading to impaired axoplasmic transport, axonal swelling ('axonal spheroids'), and eventual disconnection.",
    morphology: "DAI is a microscopic diagnosis. The characteristic finding is the presence of axonal spheroids (retraction balls), which are swollen, eosinophilic ends of damaged axons, best seen with silver stains or amyloid precursor protein (APP) immunohistochemistry. These changes are most prominent at the gray-white matter junction, in the corpus callosum, and in the brainstem.",
    clinicalFeatures: "DAI is the primary cause of unconsciousness and persistent vegetative state after head trauma. Patients typically present in a coma immediately following the injury, without a lucid interval. The severity of the coma and the long-term outcome correlate with the extent of axonal injury.",
    diagnosis: "DAI is a clinical-radiologic diagnosis. Non-contrast CT is often normal or may show only a few small petechial hemorrhages at the gray-white junction or in the corpus callosum. MRI is much more sensitive, especially gradient echo (GRE) or susceptibility-weighted imaging (SWI) sequences, which can detect microhemorrhages associated with the shearing injury. Diffusion tensor imaging (DTI) is an advanced MRI technique that can directly assess the integrity of white matter tracts.",
    treatment: "There is no specific treatment for DAI. Management is supportive and focused on preventing secondary brain injury. This involves intensive care unit management to control intracranial pressure, maintain cerebral perfusion, and provide nutritional support.",
    management: "Long-term management involves extensive rehabilitation for patients who regain consciousness, addressing the profound cognitive, physical, and behavioral deficits.",
    prognosis: "The prognosis for severe DAI is poor. It is a major cause of long-term disability after trauma. Many patients remain in a persistent vegetative state or have severe neurologic impairments.",
    notes: "Widespread axonal damage from traumatic shearing forces (rotational acceleration). The primary cause of immediate and prolonged coma after trauma. MRI (especially SWI) is more sensitive than CT and shows microhemorrhages at the gray-white junction and corpus callosum. The pathologic hallmark is the axonal spheroid.",
    filters: {
      etiology: ["Trauma", "Shearing Forces", "Rotational Acceleration"],
      clinical: ["Immediate Coma", "Persistent Vegetative State", "Post-Traumatic Deficits"],
      diagnosis: ["MRI (SWI/GRE)", "Microhemorrhages", "Axonal Spheroids"],
      treatment: ["Supportive Care", "ICP Management", "Rehabilitation"]
    }
  },
  // IV. Infections (Meningoencephalitis)
  // 26. Acute Bacterial Meningitis
  {
    id: "neuro26",
    name: "Acute Bacterial Meningitis",
    etiology: ["S. pneumoniae", "N. meningitidis", "H. influenzae", "E. coli", "Listeria"],
    pathogenesis: "Acute bacterial meningitis is an infection of the leptomeninges (arachnoid and pia mater) and the cerebrospinal fluid (CSF). Bacteria typically colonize the nasopharynx, enter the bloodstream, and then seed the meninges. The most common organisms vary by age: Group B Strep/E. coli/Listeria in neonates; S. pneumoniae/N. meningitidis in children and adults; H. influenzae type b (now rare due to vaccination); Listeria monocytogenes in the elderly and immunocompromised. The bacterial infection triggers a massive inflammatory response in the subarachnoid space, leading to cerebral edema, increased intracranial pressure, and potential vasculitis, which can cause ischemic stroke.",
    morphology: "Grossly, there is a purulent exudate (pus) within the subarachnoid space, most prominently over the cerebral convexities and in the basal cisterns. The meninges are congested and opaque. Microscopically, the subarachnoid space is filled with neutrophils. In severe cases, inflammation can extend into the brain parenchyma (cerebritis) or obstruct CSF flow, causing hydrocephalus.",
    clinicalFeatures: "The classic triad is fever, nuchal rigidity (stiff neck), and altered mental status. Other symptoms include severe headache, photophobia, and vomiting. Positive Kernig's sign (resistance to knee extension when hip is flexed) and Brudzinski's sign (flexion of hips and knees in response to passive neck flexion) indicate meningeal irritation. In N. meningitidis infection, a petechial or purpuric rash may be present.",
    diagnosis: "Diagnosis is confirmed by lumbar puncture (LP) and CSF analysis. A bacterial profile shows: elevated opening pressure, high white blood cell count with a neutrophilic predominance (>1000 cells/μL), very low glucose (<40 mg/dL or <40% of serum glucose), and high protein (>100 mg/dL). CSF Gram stain and culture will identify the causative organism.",
    treatment: "Bacterial meningitis is a medical emergency. Treatment should be initiated immediately after the LP is performed (or even before, if there will be a delay). Empiric antibiotic therapy is based on the patient's age and risk factors (e.g., Ceftriaxone + Vancomycin for most adults; add Ampicillin for infants/elderly to cover Listeria). Dexamethasone is often given just before or with the first dose of antibiotics in adults with suspected pneumococcal meningitis to reduce inflammation and neurologic complications like hearing loss.",
    management: "Patients require hospitalization for IV antibiotics and supportive care. Complications such as seizures, hydrocephalus, and septic shock must be managed.",
    prognosis: "Despite antibiotic therapy, mortality and morbidity remain high. Neurologic sequelae are common in survivors and include hearing loss, seizures, cognitive impairment, and focal neurologic deficits.",
    notes: "Pus in the subarachnoid space. Presents with fever, nuchal rigidity, and altered mental status. Diagnosis is by LP showing neutrophilic pleocytosis, low glucose, and high protein. Treat immediately with empiric antibiotics and dexamethasone.",
    filters: {
      etiology: ["Bacterial Infection", "S. pneumoniae", "N. meningitidis"],
      clinical: ["Fever", "Nuchal Rigidity", "Altered Mental Status", "Headache"],
      diagnosis: ["Lumbar Puncture", "CSF Neutrophils", "Low CSF Glucose", "High CSF Protein"],
      treatment: ["Empiric Antibiotics", "Ceftriaxone", "Vancomycin", "Dexamethasone"]
    }
  },
  // 27. Aseptic (Viral) Meningitis
  {
    id: "neuro27",
    name: "Aseptic (Viral) Meningitis",
    etiology: ["Enteroviruses (Coxsackie)", "HSV-2", "Arboviruses"],
    pathogenesis: "Aseptic meningitis refers to inflammation of the meninges not caused by pyogenic bacteria. The vast majority of cases are caused by viruses, most commonly enteroviruses (like coxsackievirus). Other causes include HSV-2 (associated with genital herpes), arboviruses, and HIV. The term 'aseptic' comes from the fact that routine bacterial cultures of the CSF are negative. The inflammatory response is less intense than in bacterial meningitis.",
    morphology: "There are no specific gross findings. Microscopically, there is a lymphocytic infiltrate in the leptomeninges, in contrast to the neutrophilic infiltrate of bacterial meningitis. The inflammation is generally mild.",
    clinicalFeatures: "The presentation is similar to but usually less severe than bacterial meningitis. Patients present with headache, fever, and signs of meningeal irritation (nuchal rigidity, photophobia). However, altered mental status is much less common, and patients generally appear less ill. A viral prodrome (e.g., rash, sore throat, diarrhea) may be present.",
    diagnosis: "Diagnosis is made by lumbar puncture and CSF analysis. A viral profile shows: normal or slightly elevated opening pressure, a moderately elevated white blood cell count (pleocytosis, typically <500 cells/μL) with a lymphocytic predominance, normal glucose, and normal or mildly elevated protein. PCR analysis of the CSF can identify the specific viral pathogen (e.g., enterovirus, HSV).",
    treatment: "Viral meningitis is typically a self-limited illness. Treatment is primarily supportive, including analgesics for headache and antiemetics for nausea. For meningitis caused by HSV, specific antiviral therapy with acyclovir is indicated.",
    management: "Most patients can be managed as outpatients unless symptoms are severe. Hospitalization may be required to rule out bacterial meningitis until CSF results are available.",
    prognosis: "The prognosis is excellent, with most patients making a full recovery within 7-10 days without any long-term neurologic sequelae.",
    notes: "Meningeal inflammation with a negative bacterial culture. Most commonly caused by enteroviruses. Presents as a milder version of meningitis (headache, fever, stiff neck). LP shows lymphocytic pleocytosis with normal glucose. Treatment is supportive.",
    filters: {
      etiology: ["Viral Infection", "Enterovirus", "HSV-2"],
      clinical: ["Headache", "Fever", "Nuchal Rigidity", "Photophobia"],
      diagnosis: ["Lumbar Puncture", "CSF Lymphocytes", "Normal CSF Glucose"],
      treatment: ["Supportive Care", "Analgesics", "Acyclovir (for HSV)"]
    }
  },
  // 28. Encephalitis
  {
    id: "neuro28",
    name: "Encephalitis",
    etiology: ["Herpes Simplex Virus (HSV)", "Arboviruses", "JC Virus (PML)"],
    pathogenesis: "Encephalitis is inflammation of the brain parenchyma itself, often occurring with meningitis (meningoencephalitis). It is most commonly caused by viruses. Herpes Simplex Virus Type 1 (HSV-1) is the most common cause of sporadic, fatal encephalitis in the US. It has a unique predilection for the temporal and inferior frontal lobes. Arboviruses (e.g., West Nile Virus, Eastern Equine Encephalitis) are transmitted by insect bites and can cause epidemic encephalitis. Other viruses like JC virus cause Progressive Multifocal Leukoencephalopathy (PML) in immunocompromised hosts.",
    morphology: "Grossly, the brain shows edema, congestion, and often hemorrhagic necrosis, particularly in the temporal lobes in HSV encephalitis. Microscopically, the key finding is perivascular and parenchymal infiltrates of lymphocytes and microglia. Microglial nodules and neuronophagia (phagocytosis of neurons by microglia) are common. In HSV, intranuclear viral inclusion bodies (Cowdry bodies) may be seen in neurons and glia.",
    clinicalFeatures: "The hallmark of encephalitis is the presence of neurologic dysfunction, which distinguishes it from pure meningitis. This includes altered mental status (confusion, delirium, coma), seizures, and focal neurologic deficits (e.g., aphasia, hemiparesis). These symptoms are accompanied by fever and headache. HSV encephalitis often presents with bizarre behavior, personality changes, and olfactory hallucinations due to its temporal lobe tropism.",
    diagnosis: "Brain MRI is a key diagnostic tool and is often abnormal, showing T2/FLAIR hyperintensity and swelling in the affected brain regions (e.g., medial temporal lobes in HSV). Lumbar puncture and CSF analysis typically show a lymphocytic pleocytosis with normal glucose, similar to viral meningitis. The definitive diagnosis is made by PCR analysis of the CSF for the specific viral DNA (e.g., HSV DNA), which is highly sensitive and specific.",
    treatment: "Viral encephalitis is a medical emergency. For suspected HSV encephalitis, empiric treatment with intravenous acyclovir must be started immediately without waiting for diagnostic confirmation, as delay can be fatal. Treatment for other viral causes is largely supportive.",
    management: "Patients require hospitalization, often in an ICU, for supportive care, management of seizures, and control of intracranial pressure.",
    prognosis: "The prognosis varies by etiology. Untreated HSV encephalitis has a mortality rate of over 70%; with acyclovir, it is reduced to about 20%, but many survivors have severe neurologic deficits. Arboviral encephalitides, like EEE, can also have very high mortality rates.",
    notes: "Inflammation of the brain parenchyma, causing altered mental status and focal neurologic deficits. HSV-1 is the most common cause of sporadic fatal encephalitis, with a predilection for the temporal lobes. Diagnosis is by MRI and CSF PCR. Treat suspected HSV immediately with IV acyclovir.",
    filters: {
      etiology: ["Viral Infection", "HSV-1", "Arbovirus", "West Nile Virus"],
      clinical: ["Altered Mental Status", "Seizures", "Focal Deficits", "Fever"],
      diagnosis: ["Brain MRI", "Temporal Lobe Hyperintensity", "CSF PCR"],
      treatment: ["IV Acyclovir", "Supportive Care", "ICU"]
    }
  },
  // 29. Prion Diseases (Creutzfeldt-Jakob Disease)
  {
    id: "neuro29",
    name: "Prion Diseases (CJD, vCJD)",
    etiology: ["Prion Protein (PrPSc)", "Sporadic", "Familial", "Iatrogenic", "Infectious (vCJD)"],
    pathogenesis: "Prion diseases are a group of fatal neurodegenerative disorders caused by the conversion of the normal cellular prion protein (PrPC), which has an alpha-helical structure, into an abnormal, misfolded beta-pleated sheet isoform called PrPSc (scrapie). PrPSc is resistant to degradation and can induce the conformational change in other PrPC molecules, leading to a self-propagating chain reaction and the accumulation of abnormal protein in the brain. This accumulation causes neuronal death and results in the characteristic spongiform change. Most cases of CJD are sporadic (~85%), while some are familial (due to mutations in the PRNP gene) or iatrogenic (from contaminated surgical instruments or grafts). Variant CJD (vCJD) is caused by exposure to the prion responsible for bovine spongiform encephalopathy (BSE or 'mad cow disease').",
    morphology: "The key pathologic finding is spongiform encephalopathy: the gray matter shows diffuse neuronal loss, reactive gliosis, and the presence of many small, empty-looking vacuoles in the neuropil, which gives the tissue a sponge-like appearance. In some cases, particularly vCJD, amyloid plaques composed of PrPSc (known as Kuru plaques) can be seen.",
    clinicalFeatures: "Sporadic CJD (sCJD): Typically affects older adults (average age ~60s) and is characterized by a rapidly progressive dementia, often accompanied by myoclonus (sudden, brief muscle jerks, especially when startled). Ataxia and visual disturbances are also common. The disease progresses relentlessly to death, usually within one year. Variant CJD (vCJD): Affects younger patients and has a more prominent psychiatric or behavioral presentation initially, followed by ataxia and dementia later. The course is slightly longer than sCJD.",
    diagnosis: "Diagnosis is challenging. Brain MRI often shows characteristic high signal intensity in the putamen/caudate or diffuse cortical ribboning on diffusion-weighted imaging (DWI). EEG may show periodic sharp wave complexes. CSF analysis for 14-3-3 protein is a supportive but non-specific marker of rapid neuronal injury. A definitive diagnosis requires brain biopsy or autopsy, but a highly specific and sensitive CSF test called Real-Time Quaking-Induced Conversion (RT-QuIC) can detect minute amounts of PrPSc and has become a key diagnostic tool.",
    treatment: "There is no cure or effective treatment for prion diseases. Care is entirely supportive and palliative.",
    management: "Management focuses on symptom control (e.g., clonazepam for myoclonus) and providing comfort. Strict infection control measures are required for any invasive procedures due to the resistance of prions to standard sterilization.",
    prognosis: "Prion diseases are uniformly fatal. The median survival for sCJD is about 6 months from symptom onset.",
    notes: "Caused by the conversion of normal PrPC to abnormal, beta-pleated PrPSc. Leads to spongiform encephalopathy (vacuolation of neuropil). Classic sCJD presents with rapidly progressive dementia and myoclonus. MRI (DWI) and CSF RT-QuIC are key diagnostic tests.",
    filters: {
      etiology: ["Prion Protein", "Sporadic", "Misfolded Protein"],
      clinical: ["Rapidly Progressive Dementia", "Myoclonus", "Ataxia"],
      diagnosis: ["Spongiform Change", "MRI (DWI)", "CSF RT-QuIC", "14-3-3 Protein"],
      treatment: ["Supportive Care", "Palliative"]
    }
  },
  // V. Demyelinating Diseases
  // 30. Multiple Sclerosis (MS)
  {
    id: "neuro30",
    name: "Multiple Sclerosis (MS)",
    etiology: ["Autoimmune", "Genetic Predisposition (HLA-DR2)", "Environmental (EBV, Vitamin D)"],
    pathogenesis: "Multiple sclerosis is a chronic, T-cell mediated autoimmune disease of the central nervous system (CNS). It is characterized by inflammation, demyelination, and subsequent axonal damage. The process is initiated by autoreactive CD4+ T-cells (Th1 and Th17 subtypes) that cross the blood-brain barrier, recognize myelin antigens, and orchestrate an inflammatory attack involving B-cells, antibodies, complement, and macrophages. This attack destroys oligodendrocytes (the myelin-producing cells of the CNS) and strips myelin from axons, leading to a conduction block and neurologic deficits. Over time, repeated attacks lead to gliosis (scarring) and irreversible axonal loss.",
    morphology: "The hallmark lesion is the MS plaque, a well-demarcated, gray-tan area of demyelination in the white matter. Plaques are commonly found in the periventricular white matter, corpus callosum, optic nerves, brainstem, and spinal cord. Active plaques show perivascular lymphocytic infiltrates and macrophages containing myelin debris. Inactive (chronic) plaques are gliotic scars with little to no inflammation and a sharp border with the surrounding normal white matter.",
    clinicalFeatures: "MS is a disease of 'lesions disseminated in time and space'. It typically presents in young adults (20-40 years), more commonly in women. The most common course is relapsing-remitting (RRMS), with episodes of new or worsening neurologic deficits followed by periods of partial or complete recovery. Common presentations include: unilateral optic neuritis (painful vision loss), internuclear ophthalmoplegia (INO, a gaze palsy from a lesion in the MLF), transverse myelitis (spinal cord syndrome), and focal sensory or motor deficits. Lhermitte's sign (electric shock-like sensation down the spine on neck flexion) is characteristic.",
    diagnosis: "Diagnosis is based on clinical presentation and supported by MRI and CSF analysis. The McDonald criteria are used, requiring demonstration of dissemination of lesions in both space (e.g., periventricular and spinal cord lesions on MRI) and time (e.g., a new lesion on a follow-up MRI or simultaneous presence of enhancing and non-enhancing lesions). Brain MRI with gadolinium is the most important test, showing ovoid periventricular plaques ('Dawson's fingers'). CSF analysis shows oligoclonal bands of IgG, which are present in >90% of patients and indicate intrathecal antibody production.",
    treatment: "Acute relapses are treated with high-dose intravenous corticosteroids (e.g., methylprednisolone 1g/day for 3-5 days). Long-term treatment involves disease-modifying therapies (DMTs) which reduce the frequency and severity of relapses. Options range from injectable medications (interferon-beta, glatiramer acetate) to oral drugs and highly effective monoclonal antibody infusions (e.g., natalizumab, ocrelizumab).",
    management: "Management is multidisciplinary and includes symptomatic treatment for fatigue, spasticity (baclofen), neuropathic pain (gabapentin), and bladder dysfunction. Physical therapy is crucial for maintaining function.",
    prognosis: "The course is highly variable. Most patients with RRMS will eventually transition to a secondary progressive phase with steady accumulation of disability. Factors associated with a poorer prognosis include male sex, older age at onset, and a high relapse rate early in the disease.",
    notes: "Autoimmune demyelination of the CNS. Lesions are disseminated in time and space. Presents in young women with relapsing-remitting neurologic deficits (e.g., optic neuritis, INO). MRI shows periventricular plaques. CSF shows oligoclonal bands.",
    filters: {
      etiology: ["Autoimmune", "Demyelination", "HLA-DR2"],
      clinical: ["Optic Neuritis", "Internuclear Ophthalmoplegia", "Lhermitte's Sign", "Relapsing-Remitting"],
      diagnosis: ["MRI Periventricular Plaques", "Oligoclonal Bands", "McDonald Criteria"],
      treatment: ["Corticosteroids", "Disease-Modifying Therapy", "Interferon", "Natalizumab"]
    }
  },
  // VI. Neurodegenerative & Dementias

  // 31. Alzheimer Disease
  {
    id: "neuro31",
    name: "Alzheimer Disease",
    etiology: ["Sporadic (late-onset)", "Familial (early-onset)", "APOE4 gene", "APP, PSEN1, PSEN2 mutations"],
    pathogenesis: "Alzheimer disease (AD) is the most common cause of dementia. The pathogenesis revolves around the extracellular deposition of amyloid-beta (Aβ) peptides and the intracellular accumulation of hyperphosphorylated tau protein. Aβ peptides are derived from the abnormal cleavage of amyloid precursor protein (APP) by beta-secretase and gamma-secretase. These peptides aggregate into oligomers and eventually form insoluble amyloid plaques, which are believed to be neurotoxic. In parallel, the tau protein, which normally stabilizes microtubules, becomes hyperphosphorylated and aggregates into neurofibrillary tangles (NFTs) inside neurons, leading to cytoskeletal disruption and neuronal death.",
    morphology: "Grossly, the brain shows diffuse cortical atrophy, particularly in the medial temporal lobes (hippocampus, entorhinal cortex), leading to widened sulci and narrowed gyri. The ventricles are enlarged due to tissue loss (hydrocephalus ex vacuo). Microscopically, the two cardinal findings are: 1) Senile plaques: Extracellular spherical collections of Aβ peptides, often with a central amyloid core, surrounded by dystrophic neurites and reactive glia. 2) Neurofibrillary tangles (NFTs): Intraneuronal flame-shaped bundles of hyperphosphorylated tau protein, best seen with silver stains. Cerebral amyloid angiopathy (CAA), the deposition of Aβ in vessel walls, is also common.",
    clinicalFeatures: "The hallmark of AD is an insidious onset and gradual progression of memory impairment, specifically anterograde amnesia (difficulty forming new memories). This is followed by deficits in other cognitive domains, such as language (anomia), visuospatial function (getting lost), and executive function (planning, judgment). In later stages, patients develop behavioral changes, motor deficits, and become dependent for all activities of daily living.",
    diagnosis: "Diagnosis is primarily clinical, based on the characteristic history and neurologic exam. Neuropsychological testing can quantify the cognitive deficits. Brain MRI shows cortical atrophy, especially in the medial temporal lobes, but this is not specific. Definitive diagnosis requires histopathologic examination at autopsy. In specialized settings, CSF analysis (showing low Aβ42 and high tau/p-tau) and amyloid PET imaging can support the diagnosis by detecting the underlying pathology in vivo.",
    treatment: "There is no cure. Symptomatic treatment includes cholinesterase inhibitors (e.g., Donepezil, Rivastigmine) and NMDA receptor antagonists (Memantine), which may provide modest, temporary improvement in cognitive symptoms. Recently, anti-amyloid monoclonal antibodies (e.g., Lecanemab, Donanemab) have been approved as disease-modifying therapies for early-stage AD, showing a modest slowing of cognitive decline but with risks of side effects like ARIA (amyloid-related imaging abnormalities).",
    management: "Management is supportive, focusing on safety, managing behavioral symptoms, and providing support and education for caregivers. Addressing comorbidities and promoting a healthy lifestyle are also important.",
    prognosis: "The disease is progressive and fatal. The average survival after diagnosis is 8-10 years. Death is usually due to complications of immobility, such as aspiration pneumonia or sepsis.",
    notes: "Most common cause of dementia. Pathologic hallmarks are extracellular amyloid-beta plaques and intracellular neurofibrillary tangles (hyperphosphorylated tau). Presents with insidious onset of short-term memory loss followed by other cognitive deficits. Medial temporal lobe atrophy is a key imaging feature.",
    filters: {
      etiology: ["Amyloid-Beta", "Hyperphosphorylated Tau", "APOE4"],
      clinical: ["Memory Loss", "Dementia", "Anomia", "Visuospatial Dysfunction"],
      diagnosis: ["Clinical Diagnosis", "Medial Temporal Atrophy", "CSF (Low Aβ, High Tau)", "Amyloid PET"],
      treatment: ["Cholinesterase Inhibitors", "Memantine", "Anti-Amyloid Antibodies"]
    }
  },
  // 32. Vascular (Multi-Infarct) Dementia
  {
    id: "neuro32",
    name: "Vascular (Multi-Infarct) Dementia",
    etiology: ["Cerebrovascular Disease", "Hypertension", "Diabetes", "Atherosclerosis"],
    pathogenesis: "Vascular dementia is the second most common cause of dementia. It is caused by the cumulative effect of cerebrovascular disease on cognitive function. The underlying mechanisms include: 1) Multi-infarct dementia, resulting from multiple large-vessel cortical strokes. 2) Strategic infarct dementia, caused by a single infarct in a functionally critical brain region (e.g., thalamus, angular gyrus). 3) Subcortical vascular dementia (Bingswanger's disease), resulting from chronic ischemia and multiple lacunar infarcts in the subcortical white matter and deep gray matter due to small vessel disease (arteriolosclerosis) from chronic hypertension.",
    morphology: "The brain shows evidence of cerebrovascular disease. This can include multiple, discrete, old cortical infarcts (cystic cavities); single, strategically located infarcts; or diffuse areas of myelin and axonal loss in the subcortical white matter (leukoaraiosis) with multiple lacunes and arteriolosclerosis.",
    clinicalFeatures: "The classic presentation is a 'stepwise' decline in cognitive function, where deficits appear abruptly after a stroke and remain stable until the next event. However, a gradual, progressive decline is also common, especially in subcortical small vessel disease. The cognitive profile often features prominent deficits in executive function (planning, problem-solving, processing speed) and attention, with memory impairment being less severe initially compared to Alzheimer's disease. Focal neurologic signs from prior strokes (e.g., hemiparesis, dysarthria) are often present.",
    diagnosis: "Diagnosis is based on the presence of dementia, evidence of cerebrovascular disease on neuroimaging (CT or MRI), and a temporal relationship between the two. Brain MRI is the key diagnostic tool, showing evidence of prior infarcts, lacunes, or extensive white matter ischemic changes (leukoaraiosis).",
    treatment: "There is no specific treatment to reverse the cognitive decline. The cornerstone of management is aggressive secondary prevention of further strokes by controlling vascular risk factors. This includes strict blood pressure control, antiplatelet agents (aspirin, clopidogrel), statins, management of diabetes, and smoking cessation. Cholinesterase inhibitors may provide modest benefit in some patients.",
    management: "Management involves rehabilitation for stroke-related deficits and supportive care for dementia. Caregiver support and education are crucial.",
    prognosis: "Prognosis is related to the severity of the underlying vascular disease and the risk of recurrent stroke. The progression can be slowed with effective risk factor management.",
    notes: "Dementia caused by cerebrovascular disease. Can present with a stepwise decline (multi-infarct) or gradual progression (small vessel disease). Executive dysfunction is often prominent. Brain MRI showing infarcts or white matter changes is key to diagnosis. Treatment focuses on controlling vascular risk factors.",
    filters: {
      etiology: ["Cerebrovascular Disease", "Hypertension", "Stroke", "Small Vessel Disease"],
      clinical: ["Stepwise Decline", "Executive Dysfunction", "Focal Neurologic Signs"],
      diagnosis: ["Brain MRI", "Infarcts", "Leukoaraiosis", "Lacunes"],
      treatment: ["Risk Factor Control", "Blood Pressure Control", "Antiplatelets", "Statins"]
    }
  },
  // 33. Frontotemporal Dementia (Pick Disease)
  {
    id: "neuro33",
    name: "Frontotemporal Dementia (Pick Disease)",
    etiology: ["Tau mutations (MAPT)", "Progranulin mutations (GRN)", "C9orf72 repeat expansion"],
    pathogenesis: "Frontotemporal dementia (FTD) is a clinical and pathologic group of neurodegenerative disorders characterized by the selective atrophy of the frontal and/or temporal lobes. It is a common cause of early-onset dementia (<65 years). The underlying pathology is heterogeneous, but most cases are characterized by the accumulation of abnormal proteins. The main subtypes are: 1) FTLD-Tau, where the inclusions are composed of hyperphosphorylated tau protein (e.g., Pick disease). 2) FTLD-TDP, where the inclusions are composed of TDP-43 protein. This is the most common pathology and is associated with progranulin mutations and the C9orf72 expansion, which also causes ALS.",
    morphology: "Grossly, there is pronounced, often asymmetric, atrophy of the frontal and temporal lobes, which can be so severe as to give a 'knife-edge' appearance to the gyri. In contrast, the parietal and occipital lobes are relatively spared. Microscopically, there is severe neuronal loss and gliosis in the affected regions. The specific finding is the presence of intraneuronal protein inclusions. In classic Pick disease (a subtype of FTLD-Tau), these are spherical, silver-staining tau inclusions known as Pick bodies.",
    clinicalFeatures: "FTD presents with two main clinical syndromes: 1) Behavioral variant FTD (bvFTD): The most common form, characterized by early and progressive changes in personality, behavior, and social conduct. Symptoms include social disinhibition, apathy, loss of empathy, compulsive behaviors, and hyperorality (changes in eating habits). 2) Primary Progressive Aphasia (PPA): Characterized by a progressive loss of language function. This can be further divided into a non-fluent/agrammatic variant and a semantic variant (loss of word meaning). In contrast to Alzheimer's, memory and visuospatial skills are relatively preserved in the early stages.",
    diagnosis: "Diagnosis is clinical, based on the characteristic behavioral or language changes. Neuropsychological testing reveals prominent executive or language dysfunction with relatively spared memory. Brain MRI or CT shows focal atrophy of the frontal and/or temporal lobes. Genetic testing may be useful in familial cases.",
    treatment: "There are no disease-modifying treatments. Management is symptomatic. SSRIs may be used to manage some behavioral symptoms like disinhibition and compulsivity. Atypical antipsychotics may be needed for agitation but must be used with caution. Speech therapy is important for patients with PPA.",
    management: "Management is challenging and heavily reliant on caregiver education and support to manage the difficult behaviors. Environmental modifications and structured routines are helpful.",
    prognosis: "FTD is a progressive disease with a variable course. The average survival is similar to Alzheimer's, around 8-10 years from diagnosis.",
    notes: "Dementia characterized by focal atrophy of frontal and temporal lobes. Presents with early changes in personality and behavior (bvFTD) or language (PPA). Memory is relatively spared early on. Pathologic inclusions can be Tau (Pick bodies) or TDP-43.",
    filters: {
      etiology: ["Tauopathy", "TDP-43 Proteinopathy", "C9orf72", "Progranulin"],
      clinical: ["Behavioral Changes", "Disinhibition", "Apathy", "Primary Progressive Aphasia"],
      diagnosis: ["Clinical Diagnosis", "Frontotemporal Atrophy", "Neuropsychological Testing"],
      treatment: ["Symptomatic", "SSRIs", "Supportive Care"]
    }
  },
  // 34. Lewy Body Dementia
  {
    id: "neuro34",
    name: "Lewy Body Dementia",
    etiology: ["Alpha-synuclein aggregation"],
    pathogenesis: "Lewy body dementia (LBD) is the second most common degenerative dementia after Alzheimer's. It is an alpha-synucleinopathy, pathologically related to Parkinson's disease. The key event is the aggregation of misfolded alpha-synuclein protein into spherical, eosinophilic intracytoplasmic inclusions called Lewy bodies. In LBD, these Lewy bodies are found not only in the brainstem (like in Parkinson's disease) but are also widespread throughout the cerebral cortex. Their presence in the cortex is responsible for the cognitive and psychiatric symptoms.",
    morphology: "Grossly, the brain may show mild cortical atrophy, but often less than in Alzheimer's disease. There is often pallor of the substantia nigra and locus ceruleus, similar to Parkinson's disease. The definitive microscopic finding is the presence of Lewy bodies (intracytoplasmic, eosinophilic, spherical inclusions with a dense core and a pale halo) in cortical and brainstem neurons.",
    clinicalFeatures: "LBD is defined by a core clinical triad: 1) Fluctuating cognition: Spontaneous and unpredictable variations in attention and alertness, with episodes of confusion alternating with periods of near-lucidity. 2) Recurrent visual hallucinations: Typically well-formed and detailed images of people or animals. 3) Spontaneous parkinsonism: Bradykinesia, rigidity, and postural instability. The 'one-year rule' is used to distinguish LBD from Parkinson's disease dementia (PDD): if dementia develops before or within one year of the onset of motor symptoms, the diagnosis is LBD. If dementia develops more than one year after established motor symptoms, it is PDD. Other core features include REM sleep behavior disorder (acting out dreams) and severe neuroleptic sensitivity.",
    diagnosis: "Diagnosis is clinical, based on the presence of the core features. There are no specific diagnostic biomarkers. Brain MRI is often non-specific. Dopamine transporter (DAT) scan can be useful, as it shows reduced dopamine transporter uptake in the basal ganglia, similar to Parkinson's disease, which can help distinguish LBD from Alzheimer's disease.",
    treatment: "Treatment is symptomatic and complex. Cholinesterase inhibitors (e.g., Rivastigmine) are the mainstay for cognitive and psychiatric symptoms and can be more effective than in AD. Levodopa can be used for parkinsonism, but it may worsen hallucinations. A key feature is severe sensitivity to antipsychotics (neuroleptics), which can cause a dramatic worsening of parkinsonism and sedation; if needed, low-potency atypical antipsychotics like quetiapine or pimavanserin are preferred.",
    management: "A multidisciplinary approach is essential. Physical therapy is important for motor symptoms. Caregiver education about fluctuating cognition and medication sensitivity is critical.",
    prognosis: "The disease is progressive, with a more rapid decline and shorter survival than Alzheimer's disease.",
    notes: "Alpha-synucleinopathy with widespread cortical Lewy bodies. Core features are fluctuating cognition, visual hallucinations, and parkinsonism. REM sleep behavior disorder and severe neuroleptic sensitivity are also key. The 'one-year rule' distinguishes it from Parkinson's disease dementia.",
    filters: {
      etiology: ["Alpha-synuclein", "Lewy Bodies"],
      clinical: ["Fluctuating Cognition", "Visual Hallucinations", "Parkinsonism", "REM Sleep Behavior Disorder"],
      diagnosis: ["Clinical Diagnosis", "One-Year Rule", "DAT Scan"],
      treatment: ["Cholinesterase Inhibitors", "Levodopa (cautiously)", "Avoid Neuroleptics"]
    }
  },
  // 35. Parkinson Disease
  {
    id: "neuro35",
    name: "Parkinson Disease",
    etiology: ["Idiopathic (sporadic)", "Genetic mutations (SNCA, LRRK2, Parkin)"],
    pathogenesis: "Parkinson disease (PD) is a progressive neurodegenerative movement disorder. It is an alpha-synucleinopathy, characterized by the loss of dopaminergic neurons in the substantia nigra pars compacta of the midbrain. The underlying cause is the misfolding and aggregation of alpha-synuclein protein into Lewy bodies within these neurons. The loss of dopaminergic neurons leads to a depletion of dopamine in the striatum (caudate and putamen). This disrupts the balance of the basal ganglia motor circuits, specifically reducing the activity of the direct pathway and increasing the activity of the indirect pathway, which results in an overall inhibition of movement.",
    morphology: "Grossly, there is pallor (depigmentation) of the substantia nigra and locus ceruleus. Microscopically, the cardinal findings are: 1) Loss of pigmented, dopaminergic neurons in the substantia nigra pars compacta. 2) The presence of Lewy bodies, which are intracytoplasmic, eosinophilic, spherical inclusions of aggregated alpha-synuclein, within the remaining neurons.",
    clinicalFeatures: "The classic clinical tetrad is TRAP: Tremor (a resting, 'pill-rolling' tremor that improves with voluntary movement), Rigidity ('cogwheel' or 'lead-pipe' rigidity on passive movement), Akinesia/Bradykinesia (slowness of movement, difficulty initiating movement), and Postural instability (impaired balance, leading to falls, typically a later feature). The onset is typically asymmetric. Other features include a shuffling gait, masked facies (reduced facial expression), and micrographia (small handwriting). Non-motor symptoms like constipation, anosmia (loss of smell), and REM sleep behavior disorder often precede the motor symptoms by years. Dementia can develop late in the disease course (Parkinson's disease dementia).",
    diagnosis: "Diagnosis is clinical, based on the presence of bradykinesia plus either tremor or rigidity. A robust and sustained response to levodopa therapy is highly supportive of the diagnosis. There are no specific blood tests or imaging to confirm idiopathic PD, although a DAT scan can show reduced dopamine transporter uptake.",
    treatment: "Treatment is symptomatic and aims to replace or mimic the effect of dopamine. Levodopa (combined with carbidopa to prevent peripheral breakdown) is the most effective medication for motor symptoms. Other options include dopamine agonists (e.g., pramipexole, ropinirole), MAO-B inhibitors (e.g., selegiline, rasagiline), and COMT inhibitors (e.g., entacapone). For advanced disease with motor fluctuations, deep brain stimulation (DBS) of the subthalamic nucleus or globus pallidus internus can be highly effective.",
    management: "A multidisciplinary approach including physical, occupational, and speech therapy is essential. Management of non-motor symptoms is also a key part of care.",
    prognosis: "The disease is slowly progressive over decades. Treatment can control symptoms for many years, but does not halt the underlying neurodegeneration. Late-stage disease is characterized by treatment-related complications (dyskinesias, motor fluctuations) and non-levodopa-responsive symptoms like falls and dementia.",
    notes: "Caused by the loss of dopaminergic neurons in the substantia nigra. Pathologic hallmarks are neuronal loss and intracytoplasmic Lewy bodies (alpha-synuclein). Clinical features are Tremor (resting), Rigidity, Akinesia/bradykinesia, and Postural instability (TRAP). Levodopa is the primary treatment.",
    filters: {
      etiology: ["Alpha-synuclein", "Lewy Bodies", "Dopamine Depletion"],
      clinical: ["Resting Tremor", "Rigidity", "Bradykinesia", "Postural Instability", "TRAP"],
      diagnosis: ["Clinical Diagnosis", "Response to Levodopa", "DAT Scan"],
      treatment: ["Levodopa/Carbidopa", "Dopamine Agonists", "Deep Brain Stimulation"]
    }
  },
  // 36. Huntington Disease
  {
    id: "neuro36",
    name: "Huntington Disease",
    etiology: ["Autosomal Dominant", "CAG Trinucleotide Repeat Expansion"],
    pathogenesis: "Huntington disease (HD) is an autosomal dominant neurodegenerative disorder caused by an expansion of a CAG (cytosine-adenine-guanine) trinucleotide repeat in the huntingtin (HTT) gene on chromosome 4. Normal individuals have <26 repeats, while individuals with >40 repeats will develop the disease. The expanded CAG repeat codes for an abnormally long polyglutamine tract in the huntingtin protein. This mutant protein misfolds, aggregates, and is toxic to neurons, particularly the medium spiny neurons of the striatum (caudate and putamen). The loss of these GABAergic neurons, especially those in the indirect pathway, leads to a loss of inhibition on the thalamus, resulting in the characteristic hyperkinetic movements (chorea).",
    morphology: "The most striking gross finding is severe atrophy of the caudate nucleus and, to a lesser extent, the putamen. This results in a characteristic 'boxcar' appearance of the lateral ventricles on imaging due to the flattened head of the caudate. There is also later, more diffuse cortical atrophy. Microscopically, there is severe loss of medium spiny neurons and reactive gliosis in the striatum. Intranuclear inclusions of mutant huntingtin protein can be seen.",
    clinicalFeatures: "The classic triad is a movement disorder, cognitive decline, and psychiatric illness. The hallmark movement disorder is chorea (involuntary, jerky, dance-like movements). As the disease progresses, this may be replaced by dystonia and parkinsonism. The cognitive decline is a progressive dementia, with prominent executive dysfunction. Psychiatric manifestations are very common and can precede motor symptoms; they include depression, anxiety, irritability, and psychosis. The age of onset is typically 30-50 years and is inversely correlated with the number of CAG repeats (more repeats = earlier onset), a phenomenon known as anticipation.",
    diagnosis: "Diagnosis is confirmed by genetic testing that directly measures the number of CAG repeats in the HTT gene. Brain MRI can show the characteristic caudate atrophy, which supports the diagnosis.",
    treatment: "There is no cure or disease-modifying therapy. Treatment is symptomatic. Chorea can be treated with dopamine-depleting agents like tetrabenazine or deutetrabenazine. Atypical antipsychotics may also help with chorea and psychosis. SSRIs are used for depression and anxiety. Genetic counseling is a critical component of care for patients and their at-risk family members.",
    management: "A multidisciplinary team approach is required to manage the complex motor, cognitive, and psychiatric symptoms. Physical, occupational, and speech therapy are important.",
    prognosis: "The disease is relentlessly progressive, leading to death typically 15-20 years after symptom onset, usually from complications like pneumonia or falls.",
    notes: "Autosomal dominant disorder caused by a CAG repeat expansion in the huntingtin gene. Leads to severe atrophy of the caudate nucleus. Presents with a triad of chorea, dementia, and psychiatric illness. Genetic testing is diagnostic.",
    filters: {
      etiology: ["Autosomal Dominant", "CAG Repeat Expansion", "Huntingtin Gene"],
      clinical: ["Chorea", "Dementia", "Psychiatric Illness", "Caudate Atrophy"],
      diagnosis: ["Genetic Testing", "Caudate Atrophy on MRI"],
      treatment: ["Symptomatic", "Tetrabenazine", "Antipsychotics", "SSRIs"]
    }
  },
  // 37. Amyotrophic Lateral Sclerosis (ALS)
  {
    id: "neuro37",
    name: "Amyotrophic Lateral Sclerosis (ALS)",
    etiology: ["Idiopathic (sporadic, ~90%)", "Familial (~10%)", "C9orf72 repeat expansion", "SOD1 mutation"],
    pathogenesis: "Amyotrophic lateral sclerosis (ALS), or Lou Gehrig's disease, is a relentlessly progressive neurodegenerative disease characterized by the loss of both upper motor neurons (UMNs) in the motor cortex and lower motor neurons (LMNs) in the brainstem and spinal cord. The exact cause is unknown in most cases, but proposed mechanisms include excitotoxicity, oxidative stress, and abnormal protein aggregation. In familial cases, the most common genetic cause is a hexanucleotide repeat expansion in the C9orf72 gene (which can also cause FTD). Mutations in the SOD1 (superoxide dismutase 1) gene are another well-known cause. The degeneration of motor neurons leads to denervation and atrophy of skeletal muscles.",
    morphology: "Grossly, there is thinning of the anterior (motor) roots of the spinal cord and atrophy of the precentral (motor) gyrus. Microscopically, there is a marked loss of motor neurons in the anterior horns of thespinal cord, motor nuclei of the brainstem, and the motor cortex. The remaining neurons may contain protein inclusions, such as Bunina bodies or TDP-43 positive inclusions. There is also degeneration and gliosis of the corticospinal tracts in the lateral portion of the spinal cord, which gives the disease its name ('lateral sclerosis').",
    clinicalFeatures: "ALS presents with a combination of UMN and LMN signs. LMN signs include asymmetric limb weakness, muscle atrophy, and fasciculations (muscle twitches). UMN signs include spasticity, hyperreflexia, and a positive Babinski sign. The disease can begin in the limbs ('limb-onset') or with muscles of speech and swallowing ('bulbar-onset'), which presents with dysarthria and dysphagia and has a worse prognosis. A key feature of ALS is the relentless progression of weakness. Sensation, eye movements, and bowel/bladder function are characteristically spared. Cognitive impairment, often a frontotemporal syndrome, occurs in up to 50% of patients.",
    diagnosis: "Diagnosis is clinical, based on the presence of co-occurring UMN and LMN signs in multiple body regions, along with progressive weakness. Electromyography (EMG) and nerve conduction studies are crucial to confirm widespread denervation and to rule out other conditions. MRI of the brain and spine is done to exclude structural mimics.",
    treatment: "There is no cure. Two medications have been shown to modestly slow progression: Riluzole (an anti-glutamatergic agent) and Edaravone (an antioxidant). Otherwise, treatment is supportive and multidisciplinary. This includes nutritional support (often requiring a PEG tube), respiratory support (non-invasive ventilation, eventually tracheostomy), and management of symptoms like spasticity and sialorrhea (excessive drooling).",
    management: "A multidisciplinary ALS clinic provides comprehensive care involving neurology, pulmonology, physical/occupational/speech therapy, and palliative care. End-of-life discussions are an important part of management.",
    prognosis: "ALS is uniformly fatal. The median survival from diagnosis is 3-5 years, typically due to respiratory failure.",
    notes: "Progressive neurodegenerative disease affecting both upper and lower motor neurons. Presents with a combination of spasticity/hyperreflexia (UMN) and weakness/atrophy/fasciculations (LMN). Sensation and eye movements are spared. Riluzole can modestly prolong survival.",
    filters: {
      etiology: ["Motor Neuron Degeneration", "C9orf72", "SOD1"],
      clinical: ["UMN Signs (Spasticity)", "LMN Signs (Atrophy, Fasciculations)", "Progressive Weakness", "Bulbar Onset"],
      diagnosis: ["Clinical Diagnosis", "EMG/NCS", "Widespread Denervation"],
      treatment: ["Riluzole", "Edaravone", "Supportive Care", "Non-invasive Ventilation"]
    }
  },
  // 38. Myasthenia Gravis
  {
    id: "neuro38",
    name: "Myasthenia Gravis",
    etiology: ["Autoimmune", "Anti-AChR Antibodies", "Anti-MuSK Antibodies"],
    pathogenesis: "Myasthenia gravis (MG) is an autoimmune disorder of the neuromuscular junction. It is caused by autoantibodies that target components of the postsynaptic membrane. In most patients (~85%), these are IgG antibodies against the nicotinic acetylcholine receptor (AChR). These antibodies cause disease by: 1) Blocking acetylcholine from binding to the receptor, 2) Causing complement-mediated damage to the postsynaptic membrane, and 3) Increasing the internalization and degradation of the receptors. This leads to a reduced number of available AChRs, resulting in a failure of neuromuscular transmission, especially with repeated muscle contraction. The thymus is implicated in the pathogenesis, with most patients having thymic hyperplasia or a thymoma.",
    morphology: "The key pathology is at the neuromuscular junction. Electron microscopy shows simplification of the postsynaptic membrane, with flattened junctional folds and a reduced number of AChRs. There is no significant inflammation or damage to the muscle fiber itself. The thymus often shows follicular hyperplasia (in 65% of patients) or a thymoma (a tumor of thymic epithelial cells, in 15%).",
    clinicalFeatures: "The hallmark of MG is fluctuating, fatigable weakness of skeletal muscles that worsens with activity and improves with rest. The weakness typically affects specific muscle groups. Ocular muscles are involved first in over 50% of cases, causing ptosis (drooping eyelids) and diplopia (double vision). Bulbar muscle weakness causes difficulty chewing, swallowing (dysphagia), and speaking (dysarthria). Limb weakness is typically proximal. A myasthenic crisis is a life-threatening exacerbation where weakness of the respiratory muscles leads to respiratory failure.",
    diagnosis: "Diagnosis is supported by several tests. The presence of anti-AChR antibodies in the serum is highly specific. For patients who are seronegative, testing for anti-MuSK (muscle-specific kinase) antibodies is performed. Electrophysiologic testing (repetitive nerve stimulation) shows a decremental response (a progressive decrease in muscle action potential amplitude with repeated stimuli). Single-fiber EMG is the most sensitive test. The edrophonium (Tensilon) test, where a short-acting acetylcholinesterase inhibitor causes transient improvement in strength, is now rarely used. A chest CT or MRI is mandatory to screen for thymoma.",
    treatment: "Symptomatic treatment is with acetylcholinesterase inhibitors (e.g., Pyridostigmine), which increase the amount of acetylcholine in the synaptic cleft. Chronic immunosuppressive therapy is the mainstay for controlling the underlying autoimmune process; this includes corticosteroids (prednisone) and steroid-sparing agents (e.g., azathioprine, mycophenolate mofetil). For acute myasthenic crisis or severe exacerbations, rapid therapies like plasmapheresis or intravenous immunoglobulin (IVIg) are used. Thymectomy is recommended for all patients with a thymoma and is often considered for other young, AChR-positive patients to induce remission.",
    management: "Patients need to avoid medications that can exacerbate weakness (e.g., certain antibiotics like aminoglycosides, beta-blockers). Regular follow-up is needed to monitor for medication side effects and disease activity.",
    prognosis: "With modern treatment, most patients with MG can lead relatively normal lives. Mortality from myasthenic crisis is now rare.",
    notes: "Autoimmune disease caused by antibodies against the acetylcholine receptor (AChR) at the neuromuscular junction. Hallmark is fluctuating, fatigable weakness that worsens with use. Ocular (ptosis, diplopia) and bulbar symptoms are common. Associated with thymoma. Treatment includes pyridostigmine and immunosuppressants.",
    filters: {
      etiology: ["Autoimmune", "Anti-AChR Antibody", "Thymoma"],
      clinical: ["Fatigable Weakness", "Ptosis", "Diplopia", "Myasthenic Crisis"],
      diagnosis: ["Anti-AChR Antibodies", "Repetitive Nerve Stimulation", "Single-Fiber EMG", "Chest CT"],
      treatment: ["Pyridostigmine", "Corticosteroids", "Plasmapheresis/IVIg", "Thymectomy"]
    }
  },
  // 39. Lambert-Eaton Myasthenic Syndrome
  {
    id: "neuro39",
    name: "Lambert-Eaton Myasthenic Syndrome",
    etiology: ["Paraneoplastic (Small Cell Lung Cancer)", "Autoimmune", "Anti-VGCC Antibodies"],
    pathogenesis: "Lambert-Eaton myasthenic syndrome (LEMS) is an autoimmune disorder of the presynaptic terminal of the neuromuscular junction. It is caused by autoantibodies against the P/Q-type voltage-gated calcium channels (VGCCs) on the presynaptic motor nerve terminal. These channels are necessary for the influx of calcium that triggers the release of acetylcholine vesicles. The antibodies block these channels, leading to reduced acetylcholine release from the nerve terminal. LEMS is strongly associated with malignancy, particularly small cell lung cancer (SCLC), in about 50-60% of cases (paraneoplastic LEMS). The VGCCs expressed on SCLC cells are thought to trigger the initial autoimmune response.",
    morphology: "There are no specific morphologic changes in the muscle or nerve terminal on standard light microscopy. The underlying pathology is the functional blocking of the presynaptic calcium channels.",
    clinicalFeatures: "LEMS presents with proximal muscle weakness, particularly of the lower limbs, causing difficulty rising from a chair or climbing stairs. A key distinguishing feature from myasthenia gravis is that strength may transiently improve with brief, repeated muscle contraction (post-exercise facilitation or 'warming up'). Ocular and bulbar symptoms are less common and milder than in MG. Autonomic dysfunction is common and includes dry mouth, constipation, and erectile dysfunction. Deep tendon reflexes are typically reduced or absent.",
    diagnosis: "The diagnosis is confirmed by electrophysiologic studies. Repetitive nerve stimulation at low frequencies shows a decremental response (like MG), but high-frequency stimulation (or brief, maximal voluntary contraction) produces a marked incremental response (>100% increase in amplitude), which is pathognomonic. The presence of anti-VGCC antibodies in the serum confirms the diagnosis. All patients diagnosed with LEMS must undergo a thorough workup for an underlying malignancy, especially small cell lung cancer (e.g., chest CT).",
    treatment: "The primary goal is to treat the underlying cancer if one is found, as this can lead to improvement of the neurologic symptoms. Symptomatic treatment aims to increase acetylcholine release. This can be done with drugs like 3,4-diaminopyridine (Amifampridine), which blocks presynaptic potassium channels to prolong the action potential and enhance calcium influx. Acetylcholinesterase inhibitors like pyridostigmine are less effective than in MG but can be used as an adjunct. For severe weakness, immunosuppressive therapy with corticosteroids, azathioprine, or IVIg/plasmapheresis is used.",
    management: "Ongoing cancer screening is necessary for several years after diagnosis if no tumor is initially found.",
    prognosis: "The prognosis is largely determined by the presence and stage of the underlying small cell lung cancer, which is an aggressive malignancy. In non-paraneoplastic LEMS, the prognosis is better, but it is a chronic condition.",
    notes: "Presynaptic disorder caused by antibodies against voltage-gated calcium channels (VGCCs), leading to reduced ACh release. Strongly associated with small cell lung cancer. Presents with proximal weakness that improves with brief exercise. High-frequency repetitive nerve stimulation shows a marked incremental response.",
    filters: {
      etiology: ["Paraneoplastic", "Small Cell Lung Cancer", "Anti-VGCC Antibody"],
      clinical: ["Proximal Weakness", "Post-Exercise Facilitation", "Autonomic Dysfunction", "Areflexia"],
      diagnosis: ["Incremental Response (RNS)", "Anti-VGCC Antibodies", "Cancer Screening"],
      treatment: ["Treat Cancer", "3,4-Diaminopyridine", "Immunosuppression"]
    }
  },
  
  // 40. Duchenne Muscular Dystrophy
  {
    id: "neuro40",
    name: "Duchenne Muscular Dystrophy",
    etiology: ["X-linked Recessive", "Dystrophin Gene Deletion/Frameshift Mutation"],
    pathogenesis: "Duchenne muscular dystrophy (DMD) is a severe, X-linked recessive disorder of muscle. It is caused by mutations (most commonly large deletions or frameshift mutations) in the dystrophin gene on the X chromosome, which result in a complete absence of the dystrophin protein. Dystrophin is a large structural protein that links the intracellular actin cytoskeleton of muscle fibers to the extracellular matrix via the dystrophin-glycoprotein complex. Its absence leads to mechanical instability of the sarcolemma (muscle cell membrane), making it susceptible to damage during muscle contraction. This results in a cascade of myonecrosis, inflammation, and progressive replacement of muscle tissue with fat and fibrous tissue.",
    morphology: "Microscopically, there is marked variation in muscle fiber size, with a mix of hypertrophic, atrophic, and degenerating/regenerating fibers. There is a prominent endomysial infiltrate of inflammatory cells and, most importantly, extensive replacement of muscle with fibrofatty tissue. Immunostaining for dystrophin shows a complete absence of the protein at the sarcolemma.",
    clinicalFeatures: "DMD affects only boys. Symptoms begin in early childhood (age 3-5) with progressive proximal muscle weakness. This manifests as clumsiness, frequent falls, and difficulty running or climbing stairs. A classic finding is Gower's sign, where the child uses their hands to push off their legs to stand up. Pseudohypertrophy of the calf muscles is characteristic, where the muscle is enlarged due to replacement by fat and connective tissue. The weakness is relentless, leading to loss of ambulation by age 12. Cardiomyopathy and respiratory failure due to weakness of the diaphragm and intercostal muscles develop in the teenage years.",
    diagnosis: "Diagnosis is suspected based on clinical findings and a markedly elevated serum creatine kinase (CK) level (often >10,000 U/L). The diagnosis is confirmed by genetic testing showing a mutation in the dystrophin gene. If genetic testing is inconclusive, a muscle biopsy can be performed, which will show the characteristic histologic changes and absent dystrophin staining on immunohistochemistry.",
    treatment: "There is no cure. Corticosteroids (e.g., prednisone, deflazacort) are the standard of care; they slow the progression of weakness and delay the loss of ambulation. Exon-skipping therapies (e.g., Eteplirsen) are a newer class of drugs that can restore a partially functional dystrophin protein in a subset of patients with specific mutations. Supportive care is critical, including physical therapy, orthopedic management of scoliosis, and management of cardiac and respiratory complications.",
    management: "A multidisciplinary approach is essential, with regular monitoring of cardiac function (echocardiogram) and respiratory function (pulmonary function tests). Non-invasive ventilation is used to support breathing, especially at night.",
    prognosis: "DMD is uniformly fatal. Death typically occurs in the late teens or twenties from respiratory or cardiac failure.",
    notes: "X-linked disorder due to absent dystrophin protein. Presents in young boys with proximal weakness, Gower's sign, and calf pseudohypertrophy. Markedly elevated CK. Death in 20s from cardiorespiratory failure.",
    filters: {
      etiology: ["X-linked Recessive", "Dystrophin Gene", "Genetic Deletion"],
      clinical: ["Proximal Weakness", "Gower's Sign", "Calf Pseudohypertrophy", "Cardiomyopathy"],
      diagnosis: ["Elevated Creatine Kinase", "Genetic Testing", "Muscle Biopsy"],
      treatment: ["Corticosteroids", "Supportive Care", "Exon-Skipping Drugs"]
    }
  },
  // 41. Becker Muscular Dystrophy
  {
    id: "neuro41",
    name: "Becker Muscular Dystrophy",
    etiology: ["X-linked Recessive", "Dystrophin Gene In-Frame Mutation"],
    pathogenesis: "Becker muscular dystrophy (BMD) is a milder allelic variant of Duchenne muscular dystrophy. It is also an X-linked recessive disorder caused by mutations in the dystrophin gene. However, in BMD, the mutations (typically in-frame deletions) allow for the production of a truncated but still partially functional dystrophin protein. The presence of some functional dystrophin makes the disease course much milder and more variable than in DMD.",
    morphology: "The microscopic findings are similar to but less severe than in DMD. There is variation in muscle fiber size, degeneration and regeneration, and endomysial fibrosis. The key difference is seen on immunohistochemistry, which shows reduced or abnormal staining for dystrophin at the sarcolemma, but not a complete absence as in DMD.",
    clinicalFeatures: "BMD has a later onset and slower progression than DMD. Symptoms of proximal weakness typically begin in late childhood or adolescence, but some individuals may not become symptomatic until adulthood. Patients often remain ambulatory into their 30s or beyond. Calf pseudohypertrophy is common. The clinical spectrum is wide. Cardiomyopathy is a prominent feature and can be the presenting symptom, often being more severe than the skeletal muscle weakness.",
    diagnosis: "Diagnosis is suspected in a male patient with proximal weakness and elevated creatine kinase (CK) levels, which are high but usually not as markedly elevated as in DMD. The diagnosis is confirmed by genetic testing showing an in-frame mutation in the dystrophin gene. Muscle biopsy with dystrophin staining can differentiate it from DMD by showing reduced, rather than absent, protein.",
    treatment: "There is no cure. Management is supportive and focuses on maintaining mobility and function through physical therapy. The management of cardiomyopathy is a critical aspect of care and involves regular cardiac surveillance and treatment with ACE inhibitors and/or beta-blockers.",
    management: "Lifelong multidisciplinary care is required, with a strong emphasis on cardiology follow-up to monitor for and treat heart failure.",
    prognosis: "The prognosis is highly variable. Many patients have a near-normal lifespan, although morbidity from cardiac disease is significant. Some individuals with severe BMD may have a course that overlaps with mild DMD.",
    notes: "Milder, X-linked muscular dystrophy due to a partially functional, truncated dystrophin protein. Later onset and slower progression than DMD. Cardiomyopathy is a major cause of morbidity and mortality.",
    filters: {
      etiology: ["X-linked Recessive", "Dystrophin Gene", "In-Frame Mutation"],
      clinical: ["Proximal Weakness", "Later Onset", "Cardiomyopathy"],
      diagnosis: ["Elevated Creatine Kinase", "Genetic Testing", "Reduced Dystrophin"],
      treatment: ["Supportive Care", "Cardiac Management", "Physical Therapy"]
    }
  },
  // 42. Myotonic Dystrophy
  {
    id: "neuro42",
    name: "Myotonic Dystrophy",
    etiology: ["Autosomal Dominant", "CTG Trinucleotide Repeat Expansion"],
    pathogenesis: "Myotonic dystrophy type 1 (DM1) is an autosomal dominant multisystem disorder caused by an expansion of a CTG trinucleotide repeat in the DMPK gene. The pathogenesis is due to a toxic gain-of-function of the mutant RNA. The expanded CUG repeats in the transcribed RNA accumulate in the nucleus and sequester RNA-binding proteins, particularly muscleblind-like 1 (MBNL1). This leads to widespread dysregulation of alternative splicing of many different pre-mRNAs, resulting in the diverse systemic manifestations of the disease. The key muscular feature, myotonia, is caused by abnormal splicing of a chloride channel (CLCN1), leading to delayed muscle relaxation.",
    morphology: "Microscopically, there is variation in fiber size, an increased number of internal nuclei (centrally located nuclei), and selective atrophy of type 1 muscle fibers. Ring fibers and sarcoplasmic masses may also be seen.",
    clinicalFeatures: "DM1 is a multisystem disease. The hallmark is myotonia, which is the sustained involuntary contraction of a group of muscles (i.e., delayed relaxation), often demonstrated by difficulty releasing a handshake (grip myotonia). There is progressive muscle weakness and wasting, characteristically affecting the face ('hatchet facies'), neck flexors, and distal limb muscles. Other systemic features include cataracts, cardiac conduction abnormalities, frontal balding, testicular atrophy, and insulin resistance. The phenomenon of anticipation (disease becomes more severe and has an earlier onset in successive generations) is prominent.",
    diagnosis: "Diagnosis is suspected based on the clinical picture of distal weakness and myotonia. Electromyography (EMG) can confirm myotonia, showing characteristic 'dive-bomber' discharges. The diagnosis is definitively confirmed by genetic testing showing an expanded CTG repeat in the DMPK gene.",
    treatment: "There is no cure. Management is symptomatic and multidisciplinary. Myotonia can be treated with medications like mexiletine. Physical therapy and ankle-foot orthoses can help with weakness. Regular monitoring for systemic complications is crucial, especially cardiac involvement, which requires annual ECG and sometimes pacemaker placement for conduction block. Cataracts are treated with surgery.",
    management: "Focuses on surveillance for and management of the multisystem complications, particularly cardiac arrhythmias, which are a major cause of mortality.",
    prognosis: "The disease is slowly progressive. Lifespan is reduced, with death often due to cardiac arrhythmias or respiratory failure.",
    notes: "Autosomal dominant disorder caused by a CTG repeat expansion. Hallmark is myotonia (delayed muscle relaxation) and progressive distal weakness. Multisystemic, affecting eyes (cataracts), heart (conduction defects), and endocrine systems. Exhibits anticipation.",
    filters: {
      etiology: ["Autosomal Dominant", "CTG Repeat Expansion", "DMPK Gene"],
      clinical: ["Myotonia", "Distal Weakness", "Cataracts", "Cardiac Conduction Defects", "Hatchet Facies"],
      diagnosis: ["Genetic Testing", "EMG (Myotonic Discharges)"],
      treatment: ["Symptomatic", "Mexiletine", "Pacemaker", "Supportive Care"]
    }
  },
  // 43. Dermatomyositis
  {
    id: "neuro43",
    name: "Dermatomyositis",
    etiology: ["Autoimmune", "Paraneoplastic", "Anti-Mi-2, Anti-Jo-1, Anti-p155/140 Antibodies"],
    pathogenesis: "Dermatomyositis is an autoimmune inflammatory myopathy with characteristic skin manifestations. It is thought to be a humorally-mediated process where autoantibodies and complement are directed against small blood vessels in muscle and skin. The primary site of injury is the microvasculature. Complement-mediated damage to capillaries leads to endothelial cell necrosis, reduced capillary density, and perifascicular muscle ischemia and damage. This contrasts with polymyositis, where the primary attack is T-cell mediated and directed against the muscle fibers themselves. In adults, dermatomyositis can be a paraneoplastic syndrome, associated with underlying malignancies (e.g., lung, ovarian, colon cancer).",
    morphology: "The key histopathologic finding on muscle biopsy is perifascicular atrophy: muscle fibers at the periphery of the fascicles are smaller and show more evidence of degeneration and regeneration than those in the center. There is also a perivascular inflammatory infiltrate composed mainly of CD4+ T-cells and B-cells, located in the perimysial connective tissue around blood vessels, rather than within the fascicles.",
    clinicalFeatures: "The disease presents with a combination of symmetric proximal muscle weakness and characteristic skin findings. The weakness causes difficulty with tasks like rising from a chair, climbing stairs, or lifting objects. The pathognomonic skin rashes are: 1) Heliotrope rash: A purplish discoloration of the upper eyelids, often with edema. 2) Gottron's papules: Erythematous to violaceous papules over the extensor surfaces of the knuckles, elbows, and knees. A 'shawl sign' (rash over the shoulders, upper chest, and back) may also be present. Dysphagia and interstitial lung disease (especially in patients with anti-Jo-1 antibodies) are other important features.",
    diagnosis: "Diagnosis is based on the combination of proximal weakness and a characteristic rash. Serum creatine kinase (CK) is elevated. Specific autoantibodies (e.g., anti-Mi-2, anti-Jo-1) can support the diagnosis and provide prognostic information. EMG shows myopathic changes. The definitive diagnosis is made by muscle biopsy showing perifascicular atrophy.",
    treatment: "Corticosteroids (e.g., high-dose prednisone) are the first-line treatment. Most patients also require a steroid-sparing immunosuppressant, such as azathioprine or mycophenolate mofetil. For refractory disease, IVIg or rituximab may be used. All adults with dermatomyositis should undergo age-appropriate cancer screening.",
    management: "Sun protection is important as the rash is photosensitive. Physical therapy is used to maintain muscle strength and function.",
    prognosis: "The prognosis is generally good with immunosuppressive therapy, although it is a chronic disease. The presence of an underlying malignancy significantly worsens the prognosis.",
    notes: "Autoimmune myopathy with skin manifestations. Pathognomonic findings are heliotrope rash and Gottron's papules. Muscle biopsy shows perifascicular atrophy and perivascular inflammation. Can be a paraneoplastic syndrome in adults.",
    filters: {
      etiology: ["Autoimmune", "Paraneoplastic", "Complement-Mediated Vasculopathy"],
      clinical: ["Proximal Weakness", "Heliotrope Rash", "Gottron's Papules", "Shawl Sign"],
      diagnosis: ["Perifascicular Atrophy", "Elevated Creatine Kinase", "Myositis-Specific Antibodies"],
      treatment: ["Corticosteroids", "Immunosuppressants", "Cancer Screening"]
    }
  },
  // 44. Polymyositis
  {
    id: "neuro44",
    name: "Polymyositis",
    etiology: ["Autoimmune", "Idiopathic"],
    pathogenesis: "Polymyositis is an autoimmune inflammatory myopathy characterized by a cell-mediated immune response directed against muscle fibers. It is a T-cell mediated process where cytotoxic CD8+ T-cells directly invade and destroy muscle fibers that are expressing MHC class I antigens on their surface. This is in contrast to dermatomyositis, which is a humorally-mediated attack on the microvasculature. Polymyositis is a diagnosis of exclusion, and many cases previously labeled as polymyositis are now recognized as other conditions, such as inclusion body myositis.",
    morphology: "The characteristic finding on muscle biopsy is an endomysial inflammatory infiltrate, meaning the inflammatory cells (predominantly CD8+ T-cells and macrophages) are scattered throughout the muscle fascicle and are seen surrounding and invading individual, non-necrotic muscle fibers. There are scattered necrotic and regenerating muscle fibers throughout the fascicle, without the perifascicular pattern seen in dermatomyositis.",
    clinicalFeatures: "Polymyositis presents with the subacute onset of symmetric proximal muscle weakness, affecting the shoulder and pelvic girdles. This causes difficulty with activities like climbing stairs, rising from a chair, or lifting objects overhead. Myalgias (muscle pain) may be present. Unlike dermatomyositis, there are no skin manifestations. The disease typically affects adults, and a paraneoplastic association is much weaker than in dermatomyositis.",
    diagnosis: "Diagnosis is suspected in a patient with proximal weakness and elevated serum creatine kinase (CK). EMG shows myopathic features. The diagnosis is confirmed by muscle biopsy showing the characteristic endomysial inflammation with CD8+ T-cells invading muscle fibers. It is important to exclude other causes of myopathy, particularly inclusion body myositis and toxic myopathies.",
    treatment: "The mainstay of treatment is immunosuppression, starting with high-dose corticosteroids (prednisone). A steroid-sparing agent like azathioprine or methotrexate is usually added. Patients who do not respond well may be treated with other agents like IVIg or rituximab.",
    management: "Physical therapy is an important component of treatment to improve muscle strength and function. Response to treatment should be monitored by assessing strength and CK levels.",
    prognosis: "Most patients respond well to immunosuppressive therapy, but it is often a chronic condition requiring long-term treatment. Some patients may be left with residual weakness.",
    notes: "Autoimmune myopathy caused by CD8+ T-cell mediated attack on muscle fibers. Presents with symmetric proximal weakness without a rash. Muscle biopsy shows endomysial inflammation with invasion of muscle fibers. It is a diagnosis of exclusion.",
    filters: {
      etiology: ["Autoimmune", "Cell-Mediated Immunity", "CD8+ T-Cells"],
      clinical: ["Symmetric Proximal Weakness", "No Rash", "Myalgias"],
      diagnosis: ["Endomysial Inflammation", "Elevated Creatine Kinase", "Muscle Biopsy"],
      treatment: ["Corticosteroids", "Immunosuppressants", "Azathioprine"]
    }
  },
  // 45. Inclusion Body Myositis
  {
    id: "neuro45",
    name: "Inclusion Body Myositis",
    etiology: ["Idiopathic", "Degenerative and Inflammatory"],
    pathogenesis: "Inclusion body myositis (IBM) is the most common inflammatory myopathy in adults over 50. Its pathogenesis is complex and thought to involve both an autoimmune inflammatory component and a primary degenerative process. Similar to polymyositis, there is a T-cell mediated inflammation with CD8+ T-cells invading muscle fibers. However, a key feature is the presence of protein aggregates within muscle fibers, similar to neurodegenerative diseases. These aggregates contain proteins like beta-amyloid and phosphorylated tau, suggesting a degenerative component that may be resistant to immunosuppression.",
    morphology: "The muscle biopsy has a unique combination of findings: 1) Endomysial inflammation with CD8+ T-cells invading non-necrotic muscle fibers (similar to polymyositis). 2) The pathognomonic feature: 'rimmed vacuoles', which are intracellular vacuoles lined with basophilic granular material. 3) Eosinophilic cytoplasmic inclusions and filamentous intranuclear inclusions (protein aggregates) that can be seen on electron microscopy.",
    clinicalFeatures: "IBM has a distinct clinical pattern. It presents with the insidious onset of slowly progressive weakness in older adults (typically >50 years). A key feature is the asymmetric weakness and involvement of both proximal and distal muscles. Characteristic findings include weakness of the quadriceps (leading to falls) and the deep finger flexors (leading to impaired grip strength). Dysphagia due to esophageal muscle involvement is also common. Unlike other inflammatory myopathies, IBM is largely unresponsive to immunosuppressive therapy.",
    diagnosis: "Diagnosis is suspected in an older patient with the characteristic pattern of weakness (quadriceps and finger flexors). Serum creatine kinase (CK) is only mildly elevated or can be normal. EMG can show a mix of myopathic and neurogenic features. The definitive diagnosis is made by muscle biopsy demonstrating the combination of endomysial inflammation and rimmed vacuoles.",
    treatment: "There is no effective treatment for IBM. It is characteristically resistant to corticosteroids and other immunosuppressive therapies, which distinguishes it from polymyositis. Management is supportive and focuses on safety and maintaining function through physical therapy, assistive devices, and fall prevention.",
    management: "Supportive care is the mainstay. This includes exercise programs, use of canes or walkers, and evaluation for dysphagia to prevent aspiration.",
    prognosis: "The disease is slowly but relentlessly progressive, leading to significant disability over many years. It does not typically shorten the lifespan but severely impacts quality of life.",
    notes: "Most common myopathy in adults >50. Involves both inflammation and degeneration. Presents with asymmetric weakness of distal (finger flexors) and proximal (quadriceps) muscles. Muscle biopsy shows endomysial inflammation and rimmed vacuoles. Unresponsive to immunosuppression.",
    filters: {
      etiology: ["Degenerative", "Inflammatory", "Protein Aggregation"],
      clinical: ["Asymmetric Weakness", "Finger Flexor Weakness", "Quadriceps Weakness", "Dysphagia"],
      diagnosis: ["Rimmed Vacuoles", "Endomysial Inflammation", "Normal/Mildly Elevated CK"],
      treatment: ["Supportive Care", "Physical Therapy", "No Effective Treatment"]
    }
  },
  // X. Peripheral Neuropathy
  // 46. Diabetic Neuropathy
  {
    id: "neuro46",
    name: "Diabetic Neuropathy",
    etiology: ["Diabetes Mellitus", "Hyperglycemia", "Metabolic and Vascular Factors"],
    pathogenesis: "Diabetic neuropathy is nerve damage caused by chronic hyperglycemia. The pathogenesis is multifactorial. Metabolic factors include the accumulation of advanced glycation end products (AGEs) and sorbitol (via the polyol pathway), which disrupt axonal transport and nerve function. Vascular factors also play a key role; hyperglycemia damages the small blood vessels (vasa nervorum) that supply the nerves, leading to ischemic nerve injury. This combination of metabolic and ischemic damage leads to progressive axonal loss and segmental demyelination.",
    morphology: "The primary pathologic finding is a distal, symmetric axonal neuropathy. Nerve biopsy shows a reduction in the density of both myelinated and unmyelinated nerve fibers. There is also evidence of segmental demyelination and remyelination. The walls of the endoneurial arterioles are often thickened and hyalinized.",
    clinicalFeatures: "The most common form is distal symmetric polyneuropathy, also known as a 'stocking-glove' neuropathy. It presents with sensory symptoms that start in the toes and ascend up the legs before affecting the hands. Symptoms include numbness, tingling, and pain (often described as burning or electric shocks), as well as a loss of sensation, proprioception, and vibration sense. This sensory loss increases the risk of foot ulcers and Charcot arthropathy. Autonomic neuropathy is also common, causing gastroparesis, orthostatic hypotension, and erectile dysfunction.",
    diagnosis: "Diagnosis is primarily clinical, based on the characteristic symptoms and signs in a patient with diabetes. Nerve conduction studies (NCS) and EMG can confirm the presence of a predominantly axonal, length-dependent sensorimotor polyneuropathy and are used to rule out other causes.",
    treatment: "The most important treatment is strict glycemic control to slow the progression of the neuropathy. There is no treatment to reverse existing nerve damage. Management focuses on symptomatic relief of neuropathic pain with medications such as gabapentin, pregabalin, duloxetine, or tricyclic antidepressants (e.g., amitriptyline).",
    management: "Patient education on foot care is critical to prevent ulcers and amputations. This includes daily foot inspection, proper footwear, and regular podiatry visits. Management of autonomic symptoms like orthostatic hypotension is also important.",
    prognosis: "Diabetic neuropathy is a chronic and progressive condition. While glycemic control can slow its progression, it often leads to significant morbidity, including pain, disability, and increased risk of amputations.",
    notes: "Most common complication of diabetes. A distal, symmetric, 'stocking-glove' sensorimotor polyneuropathy. Caused by metabolic and vascular damage to nerves from chronic hyperglycemia. Treatment is strict glycemic control and symptomatic management of pain.",
    filters: {
      etiology: ["Diabetes Mellitus", "Hyperglycemia", "Small Vessel Ischemia"],
      clinical: ["Stocking-Glove Neuropathy", "Numbness", "Burning Pain", "Autonomic Dysfunction"],
      diagnosis: ["Clinical Diagnosis", "Nerve Conduction Studies", "Axonal Neuropathy"],
      treatment: ["Glycemic Control", "Gabapentin", "Pregabalin", "Duloxetine"]
    }
  },
  // XI. Seizure Disorders
  // 47. Epilepsy
  {
    id: "neuro47",
    name: "Epilepsy",
    etiology: ["Genetic", "Structural (Tumor, Stroke)", "Infectious", "Metabolic", "Idiopathic"],
    pathogenesis: "Epilepsy is a chronic neurologic disorder characterized by a predisposition to generate recurrent, unprovoked seizures. A seizure is a transient occurrence of signs and/or symptoms due to abnormal, excessive, or synchronous neuronal activity in the brain. The pathogenesis involves a disruption of the normal balance between neuronal excitation (mediated by glutamate) and inhibition (mediated by GABA), leading to a state of hyperexcitability. The underlying causes are diverse and can include genetic mutations in ion channels, structural brain lesions (e.g., tumors, scars from stroke or trauma), infections, or metabolic disturbances.",
    morphology: "There are no universal morphologic findings for epilepsy. In cases of epilepsy secondary to a structural lesion, the underlying pathology (e.g., tumor, cortical dysplasia, hippocampal sclerosis) will be present. Hippocampal sclerosis, characterized by neuronal loss and gliosis in the hippocampus, is the most common pathology found in patients with temporal lobe epilepsy.",
    clinicalFeatures: "Seizures are classified based on their onset: Focal Onset (originating in one hemisphere) or Generalized Onset (originating in and rapidly engaging bilateral networks). Focal seizures can be aware or have impaired awareness, and may have motor or non-motor features. They can also evolve into a bilateral tonic-clonic seizure. Generalized onset seizures include absence ('staring spells'), myoclonic (brief muscle jerks), tonic-clonic ('grand mal'), and atonic ('drop attacks'). The specific clinical manifestations depend on the area of the brain where the seizure originates.",
    diagnosis: "The diagnosis of epilepsy is clinical, defined as having two or more unprovoked seizures occurring >24 hours apart, or one unprovoked seizure with a high risk of recurrence. The electroencephalogram (EEG) is the most important diagnostic test; it records the brain's electrical activity and can show interictal (between seizures) epileptiform discharges or capture a seizure itself, helping to classify the seizure type and locate its origin. Brain MRI is essential to identify any underlying structural cause.",
    treatment: "The mainstay of treatment is long-term therapy with anti-seizure medications (ASMs). The choice of medication depends on the seizure type, epilepsy syndrome, and patient-specific factors. For focal seizures, options include levetiracetam, lamotrigine, and carbamazepine. For generalized seizures, valproic acid, levetiracetam, and lamotrigine are common choices. For patients with drug-resistant epilepsy, other options include epilepsy surgery (resection of the seizure focus), neurostimulation devices (e.g., vagus nerve stimulator, responsive neurostimulation), or a ketogenic diet.",
    management: "Management includes counseling on seizure precautions, such as driving restrictions and avoiding triggers. Adherence to medication is critical.",
    prognosis: "With appropriate medication, about two-thirds of patients can achieve seizure freedom. For the remaining one-third with drug-resistant epilepsy, the prognosis is more guarded, but surgery or neurostimulation can be effective options.",
    notes: "A disorder of recurrent, unprovoked seizures due to neuronal hyperexcitability. Classified as focal or generalized onset. EEG is the key diagnostic tool to detect epileptiform activity. Brain MRI is used to find structural causes. Treatment is with anti-seizure medications.",
    filters: {
      etiology: ["Hyperexcitability", "Structural Lesion", "Genetic", "Idiopathic"],
      clinical: ["Seizures", "Focal Onset", "Generalized Onset", "Tonic-Clonic"],
      diagnosis: ["Clinical Diagnosis", "EEG", "Brain MRI"],
      treatment: ["Anti-Seizure Medications", "Levetiracetam", "Epilepsy Surgery", "VNS"]
    }
  },
  // 48. Status Epilepticus
  {
    id: "neuro48",
    name: "Status Epilepticus",
    etiology: ["Medication Non-adherence", "Stroke", "Hypoxia", "Metabolic Derangement"],
    pathogenesis: "Status epilepticus (SE) is a neurologic emergency defined as a single seizure lasting more than 5 minutes, or two or more seizures without a return to baseline consciousness between them. It represents a state of prolonged, continuous seizure activity. The pathogenesis involves a failure of the mechanisms that normally terminate a seizure, leading to a self-sustaining cycle of neuronal hyperexcitability. Prolonged seizure activity can cause systemic complications (e.g., hyperthermia, acidosis, rhabdomyolysis) and direct excitotoxic neuronal injury and death.",
    morphology: "Prolonged, untreated status epilepticus can lead to ischemic-hypoxic neuronal damage, particularly in vulnerable areas like the hippocampus, cerebellum, and cortex. This can result in permanent brain damage.",
    clinicalFeatures: "The most dramatic presentation is generalized convulsive status epilepticus (GCSE), with continuous tonic-clonic movements. However, SE can also be non-convulsive, presenting with a prolonged confusional state, altered mental status, or subtle motor signs (e.g., eye twitching). Any patient with an unexplained, prolonged alteration in consciousness should be evaluated for non-convulsive SE with an EEG.",
    diagnosis: "The diagnosis of convulsive SE is clinical. For non-convulsive SE, an urgent EEG is required to confirm the presence of continuous seizure activity. Laboratory studies should be performed to identify any underlying metabolic cause (e.g., hypoglycemia, hyponatremia). A head CT or MRI may be needed to look for an acute structural cause.",
    treatment: "This is a medical emergency requiring rapid intervention to stop the seizure and prevent brain damage. The treatment protocol is stepwise: 1) First-line therapy (0-5 mins): Benzodiazepines (e.g., IV lorazepam, IM midazolam). 2) Second-line therapy (if seizures continue): An intravenous anti-seizure medication such as fosphenytoin, valproic acid, or levetiracetam. 3) Third-line therapy (refractory SE): If seizures persist, the patient is intubated and placed in a medically induced coma with continuous EEG monitoring, using anesthetic agents like midazolam, propofol, or pentobarbital.",
    management: "Simultaneously with seizure treatment, the ABCs (airway, breathing, circulation) must be secured. The underlying cause of the status epilepticus should be identified and treated.",
    prognosis: "The prognosis depends on the underlying cause and the duration of the seizure activity. Mortality rates are high (up to 20%), and many survivors are left with permanent neurologic deficits. Prompt treatment is critical to improving outcomes.",
    notes: "A seizure lasting >5 minutes or multiple seizures without recovery in between. A neurologic emergency. Treat immediately with benzodiazepines (lorazepam), followed by an IV anti-seizure drug (fosphenytoin, levetiracetam). Untreated SE can cause permanent brain damage.",
    filters: {
      etiology: ["Prolonged Seizure", "Failed Termination Mechanisms"],
      clinical: ["Continuous Convulsions", "Prolonged Confusion", "Altered Consciousness"],
      diagnosis: ["Clinical Diagnosis", "EEG"],
      treatment: ["Benzodiazepines (Lorazepam)", "Fosphenytoin", "Anesthetic Coma"]
    }
  },
  // XII. Headache Disorders
  // 49. Migraine
  {
    id: "neuro49",
    name: "Migraine",
    etiology: ["Neurovascular Disorder", "Genetic Predisposition"],
    pathogenesis: "Migraine is a primary headache disorder with a complex neurovascular pathophysiology. It is not simply a vascular headache. The current theory involves the activation of the trigeminovascular system. An inciting trigger leads to the release of vasoactive neuropeptides, particularly calcitonin gene-related peptide (CGRP), from trigeminal nerve endings that innervate cranial blood vessels. CGRP causes vasodilation and dural plasma extravasation, leading to neurogenic inflammation and the sensation of throbbing pain. The migraine aura is thought to be caused by a wave of neuronal and glial depolarization that spreads across the cerebral cortex, known as cortical spreading depression.",
    morphology: "Migraine is a functional disorder, and there are no specific structural or morphologic changes in the brain.",
    clinicalFeatures: "A migraine attack typically lasts 4-72 hours. The headache is usually unilateral, throbbing or pulsatile in quality, of moderate to severe intensity, and is aggravated by routine physical activity. It is associated with nausea and/or vomiting, and photophobia (sensitivity to light) and phonophobia (sensitivity to sound). About one-third of patients experience a transient, reversible neurologic symptom called an aura, which precedes or accompanies the headache. The most common aura is visual, such as seeing flashing lights, zig-zag lines (fortification spectra), or blind spots (scotomas).",
    diagnosis: "Diagnosis is clinical, based on the patient's history and fulfillment of the International Classification of Headache Disorders (ICHD) criteria. A normal neurologic exam is expected. Neuroimaging is not necessary for patients with a typical history but should be considered if there are atypical features or 'red flags' (e.g., thunderclap onset, new onset over age 50, focal neurologic signs).",
    treatment: "Treatment is divided into acute (abortive) and preventive. Acute treatment aims to stop an attack and includes NSAIDs, triptans (serotonin 5-HT1B/1D agonists, e.g., sumatriptan), and CGRP antagonists (e.g., ubrogepant, rimegepant). Preventive treatment is used for patients with frequent or debilitating attacks and includes beta-blockers (propranolol), anticonvulsants (topiramate, valproic acid), antidepressants (amitriptyline), and monoclonal antibodies that target CGRP or its receptor (e.g., erenumab, fremanezumab).",
    management: "Management includes identifying and avoiding triggers (e.g., certain foods, stress, lack of sleep), and maintaining a regular lifestyle. A headache diary can be helpful.",
    prognosis: "Migraine is a chronic condition, but its frequency and severity can change over a person's lifetime. It is a major cause of disability worldwide.",
    notes: "Primary headache disorder involving activation of the trigeminovascular system and release of CGRP. Presents as unilateral, throbbing headache with nausea, photophobia, and phonophobia. May be preceded by an aura. Triptans and CGRP antagonists are key treatments.",
    filters: {
      etiology: ["Neurovascular", "Trigeminovascular System", "CGRP"],
      clinical: ["Unilateral", "Throbbing/Pulsatile", "Nausea/Vomiting", "Photophobia", "Aura"],
      diagnosis: ["Clinical Criteria (ICHD)"],
      treatment: ["Triptans", "NSAIDs", "CGRP Antagonists", "Propranolol", "Topiramate"]
    }
  },

  // 50. Cluster Headache
  {
    id: "neuro50",
    name: "Cluster Headache",
    etiology: ["Trigeminal Autonomic Cephalalgia", "Hypothalamic Dysfunction"],
    pathogenesis: "Cluster headache is a primary headache disorder and the most common of the trigeminal autonomic cephalalgias (TACs). The pathogenesis is not fully understood but is thought to involve dysfunction of the posterior hypothalamus, which acts as a 'master clock' and may explain the striking circadian and circannual periodicity of the attacks. This hypothalamic activation leads to secondary activation of the trigeminal-autonomic reflex, causing the severe pain and cranial autonomic symptoms.",
    morphology: "Cluster headache is a functional disorder with no known structural brain changes.",
    clinicalFeatures: "Cluster headache is characterized by attacks of excruciatingly severe, strictly unilateral pain, typically located in or around the eye (periorbital) or in the temple. The pain is often described as sharp, boring, or burning. Attacks are relatively short, lasting 15-180 minutes. A key feature is the presence of ipsilateral cranial autonomic symptoms during the attack, such as conjunctival injection (red eye), lacrimation (tearing), nasal congestion, rhinorrhea, eyelid edema, and a partial Horner's syndrome (ptosis, miosis). During an attack, patients are typically agitated and restless, often pacing or rocking. The headaches occur in 'clusters' or bouts, with frequent attacks (up to 8 per day) for weeks to months, followed by remission periods that can last for months or years.",
    diagnosis: "Diagnosis is clinical, based on the highly characteristic history and symptoms. The stereotypical nature of the attacks, including their timing, duration, associated autonomic features, and the patient's restlessness, is key. Neuroimaging (MRI) is recommended at least once to rule out underlying pituitary or cavernous sinus pathology.",
    treatment: "Acute treatment aims for rapid relief. The most effective abortive therapies are 100% oxygen inhalation via a non-rebreather mask and subcutaneous sumatriptan. Preventive therapy is essential to manage a cluster bout. The first-line preventive agent is verapamil (a calcium channel blocker). Corticosteroids (e.g., a prednisone taper) can be used as a 'bridge' therapy to provide rapid relief while a long-term preventive like verapamil takes effect.",
    management: "Patients should be educated about the nature of the disorder and how to use acute treatments effectively. Avoidance of known triggers during a cluster bout, such as alcohol, is important.",
    prognosis: "Cluster headache is a lifelong condition for most patients. While individual attacks are debilitating, the disease does not cause long-term neurologic damage. The pattern of cluster and remission periods can change over time.",
    notes: "Excruciating, unilateral, periorbital pain lasting 15-180 minutes, associated with ipsilateral autonomic features (tearing, red eye, nasal congestion). Patients are restless during attacks. Acute treatment is 100% oxygen or subcutaneous sumatriptan. Verapamil is used for prevention.",
    filters: {
      etiology: ["Trigeminal Autonomic Cephalalgia", "Hypothalamus"],
      clinical: ["Severe Unilateral Pain", "Periorbital Pain", "Autonomic Symptoms", "Restlessness", "Periodicity"],
      diagnosis: ["Clinical History", "Stereotypical Attacks"],
      treatment: ["100% Oxygen", "Subcutaneous Sumatriptan", "Verapamil", "Corticosteroids"]
    }
  },
  // 51. Tension Headache
  {
    id: "neuro51",
    name: "Tension Headache",
    etiology: ["Idiopathic", "Pericranial Muscle Tenderness", "Central Sensitization"],
    pathogenesis: "Tension-type headache (TTH) is the most common type of primary headache. The pathophysiology is not fully understood but is thought to involve both peripheral and central mechanisms. In episodic TTH, increased tenderness of pericranial muscles (the muscles of the head and neck) may play a role. In chronic TTH, a central mechanism involving sensitization of trigeminal pathways in the brainstem and thalamus is thought to be more important, leading to a lower pain threshold. It is not primarily a disorder of muscle tension or contraction.",
    morphology: "Tension-type headache is a functional disorder with no specific morphologic changes in the brain.",
    clinicalFeatures: "TTH is described as a bilateral, non-throbbing, 'dull ache' or 'pressure' of mild to moderate intensity. The pain is often described as a 'tight band' or 'vise' around the head (band-like distribution). Unlike migraine, it is not typically aggravated by routine physical activity, and there is no associated nausea, vomiting, or aura. Patients may report either photophobia or phonophobia, but not both. TTH is classified as infrequent episodic, frequent episodic, or chronic (occurring ≥15 days per month).",
    diagnosis: "The diagnosis is clinical, based on the headache characteristics and the absence of features suggestive of migraine or other headache disorders. A normal neurologic exam is essential. The key is the lack of 'red flag' symptoms and the absence of more prominent features like throbbing, severe intensity, nausea, or aggravation by activity.",
    treatment: "Acute treatment for episodic TTH involves simple analgesics like acetaminophen or NSAIDs (e.g., ibuprofen, naproxen). For frequent or chronic TTH, preventive therapy is indicated. The first-line and most effective preventive treatment is amitriptyline, a tricyclic antidepressant. Other options include other TCAs or SNRIs like venlafaxine.",
    management: "Management of chronic TTH often involves non-pharmacologic approaches, including stress management, relaxation techniques, biofeedback, and physical therapy to address any pericranial muscle tenderness.",
    prognosis: "Episodic TTH is a common, benign condition. Chronic TTH can be debilitating and significantly impact quality of life, but it is not life-threatening.",
    notes: "Most common primary headache. Presents as a bilateral, non-throbbing, 'tight band-like' pressure of mild-moderate intensity. Not associated with nausea or aggravated by activity. Amitriptyline is the first-line preventive treatment for chronic TTH.",
    filters: {
      etiology: ["Primary Headache", "Central Sensitization"],
      clinical: ["Bilateral", "Dull Ache", "Pressure", "Band-like", "No Nausea"],
      diagnosis: ["Clinical History", "Absence of Migraine Features"],
      treatment: ["NSAIDs", "Acetaminophen", "Amitriptyline", "Stress Management"]
    }
  }
];

const pathoData = [

  // Congenital Heart Disease
  {
    id: "Cardio1",
    name: "Atrial Septal Defect (ASD)",
    etiology: ["Incomplete formation of the atrial septum", "Failure of the foramen ovale to close"],
    pathogenesis: "A defect in the interatrial septum allows pulmonary venous return from the left atrium to flow into the right atrium, causing right atrial and ventricular volume overload. This leads to a left-to-right shunt. Over time, this can cause pulmonary hypertension, which may lead to shunt reversal (Eisenmenger syndrome).",
    morphology: "Gross: Defect in the atrial septum, most commonly at the location of the fossa ovalis (secundum ASD). Sinus venosus and primum ASDs are less common. Right atrial and ventricular dilation and hypertrophy are present. The pulmonary artery is also dilated.",
    clinicalFeatures: "Often asymptomatic until adulthood. A systolic ejection murmur, best heard at the upper left sternal border, is caused by increased flow across the pulmonic valve. A wide, fixed splitting of the second heart sound (S2) is characteristic. Can lead to paradoxical emboli.",
    diagnosis: "Echocardiography with bubble study is the primary diagnostic tool, showing the defect and the left-to-right shunt. Chest X-ray may show cardiomegaly and increased pulmonary vascular markings.",
    treatment: "Surgical or percutaneous transcatheter closure is recommended for hemodynamically significant shunts to prevent right-sided heart failure and pulmonary hypertension. Small, asymptomatic defects may be monitored.",
    management: "Post-closure, lifelong endocarditis prophylaxis is not typically required unless there is a residual defect. Management of complications like atrial arrhythmias or pulmonary hypertension may be necessary.",
    prognosis: "Excellent with timely closure. If left untreated, significant ASDs can lead to irreversible pulmonary hypertension, right heart failure, and atrial arrhythmias in mid-adulthood.",
    notes: "The hallmark auscultatory finding is a wide, fixed split S2.",
    filters: {
      etiology: ["Congenital Defect", "Septal Formation Failure"],
      clinical: ["Fixed Split S2", "Systolic Murmur", "Paradoxical Emboli"],
      diagnosis: ["Echocardiography", "Bubble Study", "Chest X-ray"],
      treatment: ["Surgical Closure", "Transcatheter Closure"]
    }
  },
  {
    id: "Cardio2",
    name: "Ventricular Septal Defect (VSD)",
    etiology: ["Incomplete formation of the interventricular septum", "Congenital"],
    pathogenesis: "A defect in the interventricular septum allows blood to flow from the high-pressure left ventricle to the low-pressure right ventricle, creating a left-to-right shunt. The size of the defect determines the hemodynamic significance. Large defects cause significant volume overload on the right ventricle and increased pulmonary blood flow, leading to pulmonary hypertension and eventually Eisenmenger syndrome.",
    morphology: "Gross: Defect located in the membranous (most common) or muscular portion of the interventricular septum. Left ventricular hypertrophy is present due to volume overload. Right ventricular hypertrophy develops if pulmonary hypertension occurs.",
    clinicalFeatures: "Small VSDs may be asymptomatic. Large VSDs present in infancy with failure to thrive, feeding difficulties, and signs of heart failure. A harsh, holosystolic murmur is best heard at the lower left sternal border.",
    diagnosis: "Echocardiography is diagnostic, showing the location and size of the defect and quantifying the shunt. Cardiac catheterization can measure pulmonary artery pressures.",
    treatment: "Small, restrictive VSDs often close spontaneously in childhood. Larger, symptomatic VSDs require surgical patch closure to prevent irreversible pulmonary vascular disease and heart failure.",
    management: "Medical management of heart failure with diuretics and ACE inhibitors may be used pre-operatively. Nutritional support is critical in infants with failure to thrive.",
    prognosis: "Excellent for small VSDs or those surgically corrected. Untreated large VSDs lead to irreversible pulmonary hypertension (Eisenmenger syndrome) and a poor prognosis.",
    notes: "VSD is the most common congenital heart defect at birth.",
    filters: {
      etiology: ["Congenital Defect", "Septal Malformation"],
      clinical: ["Holosystolic Murmur", "Failure to Thrive", "Left-to-Right Shunt"],
      diagnosis: ["Echocardiography", "Doppler Flow"],
      treatment: ["Surgical Closure", "Diuretics"]
    }
  },
  {
    id: "Cardio3",
    name: "Patent Ductus Arteriosus (PDA)",
    etiology: ["Failure of the ductus arteriosus to close after birth", "Associated with prematurity and congenital rubella"],
    pathogenesis: "The ductus arteriosus is a fetal vessel connecting the pulmonary artery to the aorta, bypassing the lungs. After birth, it should close. If it remains patent, high-pressure aortic blood shunts into the low-pressure pulmonary artery (left-to-right shunt). This leads to increased pulmonary blood flow and volume overload on the left heart.",
    morphology: "A persistent connection between the proximal left pulmonary artery and the descending aorta. Left atrial and ventricular hypertrophy are present due to increased pulmonary venous return.",
    clinicalFeatures: "A continuous, 'machine-like' murmur is heard best at the left infraclavicular area. Patients may have a wide pulse pressure and bounding peripheral pulses. Large PDAs can cause heart failure and poor feeding in infants.",
    diagnosis: "Echocardiography is diagnostic, visualizing the patent vessel and the left-to-right shunt. Chest X-ray may show cardiomegaly and increased pulmonary vascular markings.",
    treatment: "Closure is recommended to prevent complications. In premature infants, prostaglandin synthesis inhibitors like Indomethacin or Ibuprofen are used to induce closure. In term infants and adults, percutaneous transcatheter device closure is the standard of care. Surgery is an alternative.",
    management: "Maintain patency with Prostaglandin E1 (PGE1) in ductal-dependent congenital heart diseases. For closure, medical or interventional approaches are used.",
    prognosis: "Excellent with timely closure. Untreated large PDAs can lead to heart failure, infective endarteritis, and Eisenmenger syndrome.",
    notes: "Associated with a continuous 'machine-like' murmur and congenital rubella syndrome.",
    filters: {
      etiology: ["Ductus Arteriosus Failure", "Prematurity", "Congenital Rubella"],
      clinical: ["Machine-like Murmur", "Wide Pulse Pressure", "Bounding Pulses"],
      diagnosis: ["Echocardiography", "Doppler"],
      treatment: ["Indomethacin", "Transcatheter Closure", "Surgical Ligation"]
    }
  },
  {
    id: "Cardio4",
    name: "Tetralogy of Fallot",
    etiology: ["Anteriosuperior displacement of the infundibular septum during development"],
    pathogenesis: "The displaced septum causes four cardinal features: 1) Ventricular Septal Defect (VSD), 2) Subpulmonic stenosis (Right Ventricular Outflow Tract Obstruction), 3) Overriding Aorta (aorta overrides the VSD), and 4) Right Ventricular Hypertrophy (RVH). The degree of pulmonic stenosis determines the clinical severity by directing the shunt. Severe stenosis causes a right-to-left shunt, leading to cyanosis.",
    morphology: "Gross: 'Boot-shaped' heart on chest X-ray due to RVH. The four anatomical defects are present. The heart is often enlarged.",
    clinicalFeatures: "Cyanosis is the hallmark ('blue baby'). 'Tet spells' are hypercyanotic episodes, often during crying or feeding, caused by increased right-to-left shunting. Patients may squat to increase systemic vascular resistance, which decreases the right-to-left shunt and improves oxygenation. A harsh systolic ejection murmur from pulmonic stenosis is present.",
    diagnosis: "Echocardiography provides a definitive diagnosis by visualizing all four abnormalities. Chest X-ray shows a 'boot-shaped' heart and decreased pulmonary vascular markings.",
    treatment: "Initial management of tet spells includes knee-to-chest position and oxygen. Complete surgical repair, which involves closing the VSD and relieving the RV outflow obstruction, is performed in early infancy.",
    management: "Prostaglandin E1 (PGE1) may be used in newborns with severe pulmonic stenosis to keep the ductus arteriosus open, providing a source of pulmonary blood flow. Long-term follow-up is needed to monitor for arrhythmias and pulmonary regurgitation.",
    prognosis: "Untreated, most patients die by early adulthood. With surgical repair, long-term survival is greater than 90%, though re-operation for pulmonary valve replacement is common.",
    notes: "Most common cause of cyanotic congenital heart disease. Squatting during cyanotic spells is a classic clinical sign.",
    filters: {
      etiology: ["Septal Displacement", "Congenital"],
      clinical: ["Cyanosis", "Tet Spells", "Squatting", "Boot-Shaped Heart"],
      diagnosis: ["Echocardiography", "Chest X-ray"],
      treatment: ["Surgical Repair", "PGE1"]
    }
  },
  // ... (Additional entries for the rest of the list would follow the same detailed format)


// Example of how to access an entry
// console.log(cardiovascularDiseases.find(d => d.id === "Cardio1"));

  // Congenital Heart Disease (Continued from previous response)
  {
    id: "Cardio5",
    name: "Transposition of the Great Arteries (TGA)",
    etiology: ["Failure of the aorticopulmonary septum to spiral during development"],
    pathogenesis: "Results in two separate, parallel circuits. The aorta arises from the right ventricle, sending deoxygenated blood to the body. The pulmonary artery arises from the left ventricle, sending oxygenated blood back to the lungs. This is incompatible with life unless a shunt (ASD, VSD, or PDA) exists to allow mixing of oxygenated and deoxygenated blood.",
    morphology: "Gross: Aorta arises anteriorly and to the right of the pulmonary artery from the right ventricle. Pulmonary artery arises from the left ventricle. Right ventricular hypertrophy is present as it is the systemic ventricle.",
    clinicalFeatures: "Presents with severe cyanosis within the first few hours of life. Tachypnea and a single, loud S2 sound are common. If a large VSD is present, cyanosis may be less severe, but signs of heart failure develop within weeks.",
    diagnosis: "Echocardiography is the definitive diagnostic tool, showing the abnormal ventriculoarterial connections. Chest X-ray may show an 'egg on a string' appearance due to the narrow superior mediastinum.",
    treatment: "Immediate management involves creating or maintaining an interatrial shunt. Prostaglandin E1 (PGE1) is given to keep the ductus arteriosus open. A balloon atrial septostomy (Rashkind procedure) may be performed to create a larger ASD. Definitive treatment is an arterial switch operation (Jatene procedure) performed within the first few weeks of life.",
    management: "Stabilization with PGE1 and ensuring adequate mixing are critical prior to surgical correction. Post-operative care focuses on myocardial function and monitoring for coronary artery complications.",
    prognosis: "Without intervention, 90% of infants die within the first year. With timely arterial switch surgery, the long-term survival rate is over 90%.",
    notes: "The key to survival is the presence of a shunt (PDA, VSD, or ASD) for mixing blood between the two parallel circuits.",
    filters: {
      etiology: ["Aorticopulmonary Septum Failure", "Congenital"],
      clinical: ["Severe Neonatal Cyanosis", "Tachypnea", "Egg on a String X-ray"],
      diagnosis: ["Echocardiography", "Parallel Circulation"],
      treatment: ["Arterial Switch", "PGE1", "Rashkind Procedure"]
    }
  },
  {
    id: "Cardio6",
    name: "Coarctation of the Aorta",
    etiology: ["Congenital narrowing of the aorta, typically distal to the left subclavian artery"],
    pathogenesis: "The narrowing obstructs blood flow to the lower body, causing hypertension in the upper extremities and hypotension in the lower extremities. The heart must pump against increased afterload, leading to left ventricular hypertrophy. Collateral circulation develops via the intercostal and internal thoracic arteries to bypass the obstruction.",
    morphology: "A discrete ridge-like infolding of the aortic media and intima, located in the aortic arch. Can be 'infantile' (preductal) with a tubular hypoplasia or 'adult' (juxtaductal) with a discrete constriction. Left ventricular hypertrophy is prominent.",
    clinicalFeatures: "In adults: Asymptomatic hypertension or headaches. Upper extremity hypertension with lower extremity hypotension and weak/delayed femoral pulses (brachial-femoral delay). A systolic murmur may be heard over the back. In infants: Severe coarctation presents with heart failure and shock when the ductus arteriosus closes.",
    diagnosis: "Blood pressure discrepancy between upper and lower limbs is a key clinical finding. Echocardiography can visualize the coarctation. CT or MRI angiography provides detailed anatomical images. Chest X-ray may show 'rib notching' from erosion by enlarged intercostal arteries and a '3' sign from aortic indentation.",
    treatment: "In neonates with critical coarctation, PGE1 is given to maintain ductal patency and flow to the descending aorta. Definitive treatment is surgical repair or balloon angioplasty with or without stenting.",
    management: "Lifelong follow-up is required to monitor for recoarctation, aneurysm formation, and persistent hypertension.",
    prognosis: "Excellent with timely correction. If untreated, patients may die from hypertension-related complications (e.g., aortic dissection, stroke, LV failure) by age 40-50.",
    notes: "Associated with Turner syndrome. The hallmark finding is upper extremity hypertension with lower extremity hypotension.",
    filters: {
      etiology: ["Congenital Aortic Narrowing", "Turner Syndrome"],
      clinical: ["Brachial-Femoral Delay", "Rib Notching", "Upper Extremity Hypertension"],
      diagnosis: ["Blood Pressure Discrepancy", "Echocardiography", "CT Angiography"],
      treatment: ["Surgical Repair", "Balloon Angioplasty", "PGE1"]
    }
  },
  {
    id: "Cardio7",
    name: "Truncus Arteriosus",
    etiology: ["Failure of the truncus arteriosus to divide into the aorta and pulmonary artery due to failed aorticopulmonary septum formation."],
    pathogenesis: "A single great vessel (the truncus) arises from the heart, supplying the systemic, pulmonary, and coronary circulations. A VSD is always present. Blood from both ventricles mixes in the common trunk, leading to systemic cyanosis and pulmonary overcirculation (volume and pressure overload), causing early and severe pulmonary hypertension.",
    morphology: "A single large artery exits the heart, overriding a VSD. The truncal valve is often thickened and dysplastic, and may be stenotic or regurgitant. The number and origin of the pulmonary arteries from the common trunk are variable.",
    clinicalFeatures: "Presents in the neonatal period with cyanosis and signs of congestive heart failure (tachypnea, poor feeding). A single, loud S2 and a harsh systolic murmur are common.",
    diagnosis: "Echocardiography is diagnostic, showing the single great artery, VSD, and truncal valve anatomy.",
    treatment: "Early surgical repair (within the first few months of life) is required. The procedure involves closing the VSD to direct LV output to the truncus, and creating a conduit (Rastelli procedure) from the right ventricle to the pulmonary arteries.",
    management: "Pre-operative management focuses on controlling heart failure with diuretics. Post-operatively, patients require lifelong follow-up, as the RV-to-PA conduit will need to be replaced over time.",
    prognosis: "Without surgery, mortality is very high in the first year. With successful surgical repair, survival into adulthood is expected, but re-operations are common.",
    notes: "Strongly associated with DiGeorge syndrome (22q11 deletion). A VSD is always present.",
    filters: {
      etiology: ["Aorticopulmonary Septum Failure", "DiGeorge Syndrome"],
      clinical: ["Neonatal Cyanosis", "Heart Failure", "Single S2"],
      diagnosis: ["Echocardiography", "Single Great Artery"],
      treatment: ["Surgical Repair", "Rastelli Procedure"]
    }
  },
  {
    id: "Cardio8",
    name: "Tricuspid Atresia",
    etiology: ["Complete agenesis of the tricuspid valve, resulting in no direct communication between the right atrium and right ventricle."],
    pathogenesis: "Systemic venous return is trapped in the right atrium and must cross an interatrial defect (ASD or PFO) to the left atrium, where it mixes with oxygenated blood. A VSD is also necessary for blood to reach the pulmonary artery from the left ventricle. The right ventricle is hypoplastic. Survival depends on both an ASD and a VSD.",
    morphology: "Absence of the tricuspid valve with a dimple or fibrous tissue in its place. The right atrium is enlarged, and the right ventricle is hypoplastic. An ASD and VSD are present.",
    clinicalFeatures: "Presents with severe cyanosis in the newborn period. A single S2 is heard (due to an absent RV contribution). A VSD murmur may be present.",
    diagnosis: "Echocardiography is diagnostic, demonstrating the absent tricuspid valve, hypoplastic RV, and the associated ASD and VSD.",
    treatment: "Initial management includes PGE1 to maintain ductal patency for pulmonary blood flow. A multi-stage surgical approach is required, culminating in the Fontan procedure, which diverts systemic venous return directly to the pulmonary arteries, bypassing the hypoplastic right ventricle.",
    management: "The surgical pathway involves a Blalock-Taussig shunt (or similar) initially, followed by a Glenn shunt, and finally the Fontan completion. This creates a single-ventricle circulation.",
    prognosis: "Surgical palliation allows survival into adulthood, but long-term complications of the Fontan circulation (e.g., liver disease, arrhythmias, protein-losing enteropathy) are common.",
    notes: "A form of single-ventricle heart disease where survival is dependent on both an ASD and a VSD.",
    filters: {
      etiology: ["Congenital Valve Agenesis"],
      clinical: ["Neonatal Cyanosis", "Single S2", "Hypoplastic RV"],
      diagnosis: ["Echocardiography", "Absent Tricuspid Valve"],
      treatment: ["Fontan Procedure", "PGE1", "Staged Surgery"]
    }
  },
  // Ischemic Heart Disease
  {
    id: "Cardio9",
    name: "Angina Pectoris",
    etiology: ["Myocardial ischemia due to coronary artery obstruction, typically from atherosclerosis"],
    pathogenesis: "Stable Angina: Increased myocardial oxygen demand (e.g., during exertion) exceeds the oxygen supply capabilities of stenosed coronary arteries (>70% stenosis). Unstable Angina: Acute plaque change (rupture, erosion) with superimposed thrombosis causes a sudden, subtotal occlusion, leading to ischemia at rest or with minimal exertion. Prinzmetal/Variant Angina: Episodic coronary artery vasospasm, unrelated to exertion.",
    morphology: "No myocardial necrosis occurs in angina. The underlying pathology is typically a fixed atherosclerotic plaque in stable angina, or a disrupted plaque with a non-occlusive thrombus in unstable angina.",
    clinicalFeatures: "Substernal chest pain, pressure, or discomfort, often described as crushing or squeezing. May radiate to the left arm, jaw, or back. Stable: predictable, brought on by exertion, relieved by rest or nitroglycerin. Unstable: occurs at rest, is new-onset, or has a crescendo pattern; a medical emergency. Prinzmetal: occurs at rest, often at night.",
    diagnosis: "ECG may show ST-segment depression (subendocardial ischemia) during pain in stable/unstable angina, or transient ST-segment elevation in Prinzmetal angina. Cardiac biomarkers (troponins) are NOT elevated. Stress testing can provoke ischemia in stable angina. Coronary angiography is the gold standard to visualize stenosis.",
    treatment: "Stable: Nitroglycerin for acute episodes, beta-blockers, calcium channel blockers, and aspirin for long-term management. Unstable: Hospitalization, antiplatelet therapy (aspirin, clopidogrel), anticoagulation (heparin), beta-blockers, and nitrates. Urgent angiography and revascularization (PCI or CABG) are often required. Prinzmetal: Calcium channel blockers and nitrates.",
    management: "Risk factor modification is crucial: smoking cessation, lipid-lowering (statins), blood pressure control, and diabetes management.",
    prognosis: "Stable angina has a good prognosis with medical management. Unstable angina carries a high risk of progressing to myocardial infarction.",
    notes: "Angina is chest pain due to ischemia without myocyte death; cardiac biomarkers are negative.",
    filters: {
      etiology: ["Atherosclerosis", "Coronary Vasospasm", "Thrombosis"],
      clinical: ["Chest Pain", "Exertional Discomfort", "Pain at Rest"],
      diagnosis: ["ECG ST Depression", "Stress Test", "Coronary Angiography"],
      treatment: ["Nitroglycerin", "Beta-Blockers", "Antiplatelets"]
    }
  },
  // ... The list would continue with Myocardial Infarction, Sudden Cardiac Death, etc., following the same detailed format.

  // ... (Previous entries from Cardio1 to Cardio9)

  // Ischemic Heart Disease (Continued)
  {
    id: "Cardio10",
    name: "Myocardial Infarction (MI)",
    etiology: ["Acute coronary artery occlusion, most commonly due to coronary artery thrombosis at a site of a ruptured atherosclerotic plaque."],
    pathogenesis: "Plaque rupture exposes thrombogenic material, leading to formation of an occlusive thrombus. Cessation of blood flow causes irreversible myocyte injury (necrosis) if not restored promptly. The location of the infarct depends on the vessel occluded (e.g., LAD -> anterior wall, RCA -> inferior wall). Ischemia is most pronounced in the subendocardium.",
    morphology: "Gross changes evolve over time. <12 hrs: no change. 12-24 hrs: dark mottling. 1-3 days: mottling with yellow-tan infarct center. 3-7 days: hyperemic border with central yellow-tan softening. 1-2 weeks: yellow-tan, soft, with depressed red-tan margins. >2 months: dense collagenous scar. Microscopic: Coagulative necrosis, followed by neutrophil infiltration, then macrophage-mediated removal of debris, and finally granulation tissue formation and fibrosis.",
    clinicalFeatures: "Severe, prolonged (>30 min) substernal chest pain, unrelieved by rest or nitroglycerin. May be associated with diaphoresis, nausea, dyspnea, and sense of impending doom. Some MIs are silent (common in diabetics).",
    diagnosis: "Diagnosis requires at least two of the following: 1) Characteristic clinical symptoms, 2) Rise and fall of cardiac biomarkers (Troponin I or T are most specific), 3) Typical ECG changes (ST-segment elevation [STEMI] or depression/T-wave inversion [NSTEMI], development of Q waves).",
    treatment: "Immediate reperfusion therapy for STEMI is critical (PCI is preferred, thrombolysis if not available). For all acute coronary syndromes: antiplatelet therapy (aspirin + P2Y12 inhibitor like clopidogrel), anticoagulation (heparin), beta-blockers, nitrates for pain, and high-intensity statins. NSTEMI is managed with anticoagulation and antiplatelets, with angiography and revascularization based on risk stratification.",
    management: "Long-term management includes dual antiplatelet therapy (for a period), beta-blockers, ACE inhibitors/ARBs (especially with LV dysfunction), and statins. Cardiac rehabilitation and lifestyle modification are key.",
    prognosis: "Depends on infarct size, location, and timeliness of reperfusion. Complications include arrhythmias (most common cause of death pre-hospital), cardiogenic shock, myocardial rupture, ventricular aneurysm, and heart failure.",
    notes: "Cardiac troponins are the most sensitive and specific biomarkers for myocardial necrosis and can remain elevated for 7-10 days.",
    filters: {
      etiology: ["Plaque Rupture", "Coronary Thrombosis", "Atherosclerosis"],
      clinical: ["Prolonged Chest Pain", "Diaphoresis", "Dyspnea"],
      diagnosis: ["Troponin Elevation", "ECG ST Elevation", "Q Waves"],
      treatment: ["PCI", "Thrombolysis", "Aspirin", "Statins"]
    }
  },
  {
    id: "Cardio11",
    name: "Sudden Cardiac Death (SCD)",
    etiology: ["Unexpected death from cardiac causes within 1 hour of symptom onset. Most commonly caused by a lethal arrhythmia (e.g., ventricular fibrillation)."],
    pathogenesis: "The underlying cause is most often severe coronary artery disease (atherosclerosis), which creates an irritable myocardial substrate prone to arrhythmias. Acute plaque disruption can trigger ischemia that precipitates the event. Other causes include hereditary channelopathies, cardiomyopathies (HCM, ARVC), and myocarditis.",
    morphology: "Findings are those of the underlying disease. In 80-90% of cases, severe atherosclerotic coronary artery disease with >75% stenosis in one or more vessels is found. Evidence of acute plaque disruption or recent thrombosis may be present. Healed remote MIs are common.",
    clinicalFeatures: "The presentation is abrupt loss of consciousness and collapse. There may be a prodrome of chest pain, dyspnea, or palpitations, but often there is no warning.",
    diagnosis: "Diagnosis is often made postmortem. In survivors of a sudden cardiac arrest, extensive workup is needed to identify the underlying cause, including ECG, echocardiography, coronary angiography, and possibly electrophysiology studies.",
    treatment: "Immediate CPR and defibrillation are the only effective treatments for an ongoing event. For survivors at high risk of recurrence, an implantable cardioverter-defibrillator (ICD) is the primary therapy for secondary prevention.",
    management: "Primary prevention in high-risk individuals (e.g., post-MI with severe LV dysfunction) involves medical therapy (beta-blockers) and consideration of an ICD. Management of the underlying heart disease is critical.",
    prognosis: "Extremely poor unless the event is witnessed and CPR/defibrillation are performed immediately. Survival to hospital discharge is low.",
    notes: "The most common underlying cause of SCD is coronary artery disease, and the most common mechanism is a lethal arrhythmia like ventricular fibrillation.",
    filters: {
      etiology: ["Coronary Artery Disease", "Arrhythmia", "Cardiomyopathy"],
      clinical: ["Abrupt Collapse", "Loss of Consciousness"],
      diagnosis: ["Autopsy", "Coronary Angiography", "Electrophysiology Study"],
      treatment: ["Defibrillation", "CPR", "ICD"]
    }
  },
  {
    id: "Cardio12",
    name: "Chronic Ischemic Heart Disease",
    etiology: ["Progressive heart failure due to ischemic myocardial damage. Represents the late consequence of coronary atherosclerosis."],
    pathogenesis: "Repeated episodes of ischemia or a prior MI lead to myocyte loss and fibrosis. The remaining viable myocardium undergoes compensatory hypertrophy and dilation. Over time, this progressive remodeling leads to diffuse myocardial dysfunction and congestive heart failure.",
    morphology: "Gross: Cardiomegaly with left ventricular hypertrophy and dilation. Evidence of prior MIs (fibrotic scars), diffuse subendocardial fibrosis, and severe coronary atherosclerosis are present. Mural thrombi may be found within the ventricles.",
    clinicalFeatures: "Presents as insidious onset of congestive heart failure (dyspnea on exertion, orthopnea, paroxysmal nocturnal dyspnea, peripheral edema). Angina may or may not be present. Arrhythmias are common.",
    diagnosis: "Based on clinical history of IHD and signs/symptoms of heart failure. Echocardiography shows cardiomegaly, LV dysfunction (low ejection fraction), and regional wall motion abnormalities. Coronary angiography confirms severe CAD.",
    treatment: "Management is focused on treating congestive heart failure and preventing further ischemic events. This includes diuretics, ACE inhibitors/ARBs, beta-blockers, and aldosterone antagonists. Revascularization (PCI or CABG) may be considered. In end-stage disease, cardiac transplantation or a left ventricular assist device (LVAD) may be necessary.",
    management: "Includes management of arrhythmias, consideration of anticoagulation for mural thrombi or atrial fibrillation, and risk factor control.",
    prognosis: "Poor, with progressive decline due to worsening heart failure and risk of sudden cardiac death.",
    notes: "Essentially end-stage, ischemic cardiomyopathy leading to congestive heart failure.",
    filters: {
      etiology: ["Severe CAD", "Prior MI", "Myocardial Fibrosis"],
      clinical: ["Congestive Heart Failure", "Dyspnea", "Cardiomegaly"],
      diagnosis: ["Echocardiography", "Low Ejection Fraction", "Coronary Angiography"],
      treatment: ["Heart Failure Meds", "Revascularization", "Transplantation"]
    }
  },
  // Valvular Heart Disease
  {
    id: "Cardio13",
    name: "Aortic Stenosis",
    etiology: ["Calcification and degeneration of a normal or congenitally bicuspid aortic valve (most common in older adults). Rheumatic heart disease is a less common cause."],
    pathogenesis: "Obstruction of left ventricular outflow leads to a large pressure gradient across the aortic valve. The LV must generate higher pressures to eject blood, causing concentric left ventricular hypertrophy. Over time, the LV can no longer compensate, leading to LV failure, decreased cardiac output, and myocardial ischemia.",
    morphology: "Heaped-up calcified masses on the aortic cusps that prevent them from opening fully. In bicuspid valves, calcification occurs earlier. In rheumatic disease, there is fusion of the commissures.",
    clinicalFeatures: "Long asymptomatic period. The classic triad of late-stage symptoms is: 1) Angina (due to LVH and increased O2 demand), 2) Syncope (especially on exertion, due to decreased cerebral perfusion), and 3) Dyspnea (from heart failure). A harsh, crescendo-decrescendo systolic ejection murmur is heard at the right upper sternal border, radiating to the carotids. Pulses are weak and delayed (pulsus parvus et tardus).",
    diagnosis: "Echocardiography is the gold standard for diagnosis, allowing visualization of the calcified valve, measurement of the valve area, and estimation of the pressure gradient.",
    treatment: "Aortic valve replacement (AVR) is the only effective treatment for symptomatic, severe aortic stenosis. Surgical AVR (SAVR) or transcatheter AVR (TAVR) are options depending on patient age and surgical risk.",
    management: "Medical therapy is ineffective for the stenosis itself. Patients should avoid strenuous activity. Once symptoms develop, intervention is critical.",
    prognosis: "Once symptoms appear, the prognosis is grim without valve replacement. Average survival is 2 years for CHF, 3 years for syncope, and 5 years for angina.",
    notes: "The classic symptomatic triad is Angina, Syncope, and Dyspnea (A-S-D). Onset of symptoms is a critical indication for valve replacement.",
    filters: {
      etiology: ["Calcific Degeneration", "Bicuspid Aortic Valve", "Rheumatic Heart Disease"],
      clinical: ["Syncope", "Angina", "Dyspnea", "Systolic Murmur"],
      diagnosis: ["Echocardiography", "Pulsus Parvus et Tardus"],
      treatment: ["Aortic Valve Replacement", "TAVR", "SAVR"]
    }
  },
  // ... The list would continue with Mitral Stenosis, Infective Endocarditis, etc., following the same detailed format.

  // ... (Previous entries from Cardio1 to Cardio13)

  // Valvular Heart Disease (Continued)
  {
    id: "Cardio14",
    name: "Mitral Stenosis",
    etiology: ["Almost always a consequence of chronic rheumatic heart disease."],
    pathogenesis: "Rheumatic fever leads to chronic inflammation and fibrosis of the mitral valve, causing thickening of the leaflets, fusion of the commissures, and shortening of the chordae tendineae. This obstructs blood flow from the left atrium (LA) to the left ventricle (LV) during diastole. The LA pressure rises, leading to LA dilation, pulmonary congestion, and pulmonary hypertension. The LV is typically normal or small.",
    morphology: "Valve leaflets are thickened and fibrotic. Commissural fusion creates a 'fish mouth' or 'buttonhole' stenosis. The chordae tendineae are thickened and fused. The left atrium is markedly dilated and may contain thrombi.",
    clinicalFeatures: "Dyspnea on exertion (due to pulmonary congestion), orthopnea, and paroxysmal nocturnal dyspnea. Hemoptysis can occur from rupture of congested bronchial veins. Atrial fibrillation is a common complication due to LA dilation, leading to risk of thromboembolism and stroke. An opening snap in early diastole followed by a low-pitched, rumbling diastolic murmur is characteristic.",
    diagnosis: "Echocardiography is the gold standard, showing the thickened, immobile mitral valve, LA enlargement, and allowing measurement of the valve area and pressure gradient.",
    treatment: "For symptomatic patients, percutaneous balloon mitral valvuloplasty is the preferred treatment if the valve morphology is suitable. Mitral valve replacement is performed for patients who are not candidates for valvuloplasty or if significant mitral regurgitation is also present. Medical management includes diuretics for congestion and anticoagulation for atrial fibrillation.",
    management: "Rate control (beta-blockers, calcium channel blockers) and anticoagulation are critical for patients who develop atrial fibrillation.",
    prognosis: "Slowly progressive. Once symptoms develop, the course accelerates. Atrial fibrillation and thromboembolism are major sources of morbidity.",
    notes: "The most common cause is rheumatic heart disease. Leads to left atrial dilation, which can cause atrial fibrillation and dysphagia (by compressing the esophagus) or hoarseness (Ortner syndrome, by compressing the recurrent laryngeal nerve).",
    filters: {
      etiology: ["Rheumatic Heart Disease"],
      clinical: ["Diastolic Murmur", "Opening Snap", "Atrial Fibrillation", "Dyspnea"],
      diagnosis: ["Echocardiography", "Left Atrial Enlargement"],
      treatment: ["Balloon Valvuloplasty", "Valve Replacement", "Anticoagulation"]
    }
  },
  {
    id: "Cardio15",
    name: "Aortic Regurgitation",
    etiology: ["Acute: Infective endocarditis, aortic dissection. Chronic: Aortic root dilation (e.g., Marfan syndrome, syphilis) or primary valve leaflet disease (e.g., bicuspid valve, rheumatic disease)."],
    pathogenesis: "Incompetence of the aortic valve allows backflow of blood from the aorta into the left ventricle during diastole. This causes LV volume overload. The LV compensates by undergoing both hypertrophy and dilation (eccentric hypertrophy) to maintain stroke volume. The large stroke volume ejected into the aorta leads to a high systolic pressure, while the diastolic backflow causes a rapid drop in diastolic pressure, resulting in a wide pulse pressure.",
    morphology: "Depends on the cause. Aortic root dilation is common in chronic cases. The LV shows significant hypertrophy and dilation, leading to a massively enlarged heart ('cor bovinum').",
    clinicalFeatures: "Chronic AR is often asymptomatic for decades. Symptoms of LV failure (dyspnea, orthopnea) appear late. Patients may be aware of their heartbeat (pounding sensation). A high-pitched, blowing, early diastolic decrescendo murmur is heard at the left sternal border. Numerous eponymic signs are associated with the wide pulse pressure (e.g., water-hammer pulse, de Musset sign, Quincke pulses).",
    diagnosis: "Echocardiography is diagnostic, showing the regurgitant jet, assessing LV size and function, and evaluating the aortic root.",
    treatment: "Aortic valve replacement is indicated for symptomatic patients or asymptomatic patients with evidence of LV dysfunction or severe LV dilation. Medical therapy with vasodilators (e.g., ACE inhibitors) can reduce the regurgitant fraction and delay the need for surgery in chronic asymptomatic patients.",
    management: "Acute, severe AR is a surgical emergency requiring immediate valve replacement.",
    prognosis: "Good in asymptomatic patients with preserved LV function. Once symptoms or LV dysfunction develop, prognosis worsens without surgical intervention.",
    notes: "Characterized by a wide pulse pressure and a blowing early diastolic murmur.",
    filters: {
      etiology: ["Aortic Root Dilation", "Infective Endocarditis", "Aortic Dissection"],
      clinical: ["Diastolic Murmur", "Wide Pulse Pressure", "Water-Hammer Pulse"],
      diagnosis: ["Echocardiography", "LV Dilation"],
      treatment: ["Aortic Valve Replacement", "Vasodilators"]
    }
  },
  {
    id: "Cardio16",
    name: "Mitral Regurgitation",
    etiology: ["Abnormalities of the mitral valve apparatus (leaflets, annulus, chordae tendineae, papillary muscles). Most common cause is mitral valve prolapse. Other causes include ischemic heart disease (papillary muscle rupture/dysfunction), infective endocarditis, and rheumatic heart disease."],
    pathogenesis: "Incompetence of the mitral valve allows blood to flow back from the LV into the LA during systole. This volume overload affects both the LA and LV, leading to dilation and eccentric hypertrophy of both chambers. In acute MR (e.g., papillary muscle rupture post-MI), the LA is noncompliant, leading to a rapid rise in LA pressure and acute pulmonary edema.",
    morphology: "Varies with cause. In mitral valve prolapse, leaflets are myxomatous and redundant. In ischemic MR, there may be papillary muscle fibrosis or rupture. The LA and LV are dilated.",
    clinicalFeatures: "Chronic MR may be asymptomatic for years. Symptoms include dyspnea, fatigue, and orthopnea. Atrial fibrillation is common. A holosystolic, high-pitched, 'blowing' murmur is best heard at the apex and radiates to the axilla.",
    diagnosis: "Echocardiography is the primary diagnostic tool, confirming the diagnosis, quantifying the severity, and identifying the underlying cause.",
    treatment: "Mitral valve repair is preferred over replacement and is indicated for symptomatic patients or asymptomatic patients with evidence of LV dysfunction or dilation. Medical therapy for chronic MR includes afterload reduction (ACE inhibitors) and management of heart failure.",
    management: "Acute, severe MR is a surgical emergency.",
    prognosis: "Depends on the underlying cause and LV function. Valve repair has better long-term outcomes than replacement.",
    notes: "The characteristic murmur is a holosystolic murmur best heard at the apex with radiation to the axilla.",
    filters: {
      etiology: ["Mitral Valve Prolapse", "Ischemic Heart Disease", "Rheumatic Heart Disease"],
      clinical: ["Holosystolic Murmur", "Dyspnea", "Atrial Fibrillation"],
      diagnosis: ["Echocardiography", "LA and LV Dilation"],
      treatment: ["Valve Repair", "Valve Replacement"]
    }
  },
  {
    id: "Cardio17",
    name: "Mitral Valve Prolapse (MVP)",
    etiology: ["Myxomatous degeneration of the mitral valve leaflets and chordae tendineae. Can be familial (e.g., associated with Marfan or Ehlers-Danlos syndrome) or sporadic."],
    pathogenesis: "During systole, one or both mitral leaflets balloon or 'prolapse' back into the left atrium. The myxomatous degeneration involves attenuation of the fibrosa layer and thickening of the spongiosa layer with deposition of mucoid material. This can lead to progressive mitral regurgitation, infective endocarditis, arrhythmias, or (rarely) sudden death.",
    morphology: "Gross: Soft, floppy, redundant mitral leaflets with a 'hooded' appearance. Chordae tendineae are often elongated and thinned. Microscopic: Deposition of myxoid (mucopolysaccharide) material in the valve's spongiosa layer.",
    clinicalFeatures: "Most patients are asymptomatic. Some may experience palpitations, atypical chest pain, or dyspnea. The characteristic auscultatory finding is a mid-systolic click (from tensing of the redundant leaflet), which may be followed by a late systolic murmur if regurgitation is present. Maneuvers that decrease LV volume (e.g., standing, Valsalva) make the click and murmur occur earlier.",
    diagnosis: "Echocardiography is diagnostic, showing the posterior displacement of the mitral leaflet(s) into the LA during systole.",
    treatment: "Most patients require no treatment, only reassurance and routine follow-up. Beta-blockers may be used for palpitations or chest pain. Endocarditis prophylaxis is no longer routinely recommended. If severe mitral regurgitation develops, valve repair or replacement is indicated.",
    management: "Serial echocardiography to monitor for the development or progression of mitral regurgitation.",
    prognosis: "Excellent in most cases. A small subset of patients develops severe complications, primarily severe MR.",
    notes: "The hallmark is a mid-systolic click. Myxomatous degeneration is the key pathologic finding.",
    filters: {
      etiology: ["Myxomatous Degeneration", "Marfan Syndrome", "Ehlers-Danlos"],
      clinical: ["Mid-systolic Click", "Late Systolic Murmur", "Palpitations"],
      diagnosis: ["Echocardiography"],
      treatment: ["Reassurance", "Beta-Blockers", "Valve Repair"]
    }
  },
  {
    id: "Cardio18",
    name: "Infective Endocarditis (IE)",
    etiology: ["Microbial infection of the heart valves or mural endocardium. Acute IE: often caused by high-virulence organisms like Staphylococcus aureus, affecting normal valves. Subacute IE: caused by low-virulence organisms like Viridans streptococci, typically seeding abnormal or damaged valves."],
    pathogenesis: "Endothelial injury allows for the formation of a sterile platelet-fibrin thrombus (nonbacterial thrombotic endocarditis). Transient bacteremia allows microbes to adhere to this thrombus, proliferate, and form destructive, friable vegetations composed of bacteria, platelets, and fibrin.",
    morphology: "Friable, bulky, destructive vegetations on the heart valves (most commonly mitral and aortic). These can embolize, causing infarcts and abscesses in distant organs (e.g., brain, spleen, kidneys). The valve can be eroded, perforated, or destroyed.",
    clinicalFeatures: "Fever is the most common symptom. Other findings include new or changing heart murmur, petechiae, splinter hemorrhages (under nails), Janeway lesions (painless erythematous lesions on palms/soles), Osler nodes (painful violaceous nodules on fingers/toes), and Roth spots (retinal hemorrhages).",
    diagnosis: "Based on Duke criteria, which incorporate blood cultures (to identify the organism) and echocardiography (to visualize vegetations).",
    treatment: "Prolonged course of high-dose intravenous antibiotics (e.g., Vancomycin plus Ceftriaxone, tailored to organism and sensitivities). Surgical valve replacement is indicated for valve destruction causing heart failure, persistent infection despite antibiotics, or recurrent emboli.",
    management: "Prophylactic antibiotics before certain dental or surgical procedures are recommended for high-risk patients (e.g., those with prosthetic valves or a prior history of IE).",
    prognosis: "Depends on the causative organism and presence of complications. S. aureus endocarditis has a high mortality rate.",
    notes: "Staphylococcus aureus is the most common cause in IV drug users (often affecting the tricuspid valve) and in acute IE. Viridans streptococci are a classic cause of subacute IE after dental procedures.",
    filters: {
      etiology: ["Bacterial Infection", "Staphylococcus aureus", "Viridans streptococci"],
      clinical: ["Fever", "New Murmur", "Janeway Lesions", "Osler Nodes"],
      diagnosis: ["Blood Cultures", "Echocardiography", "Duke Criteria"],
      treatment: ["IV Antibiotics", "Valve Surgery"]
    }
  },
  // ... The list would continue with NBTE, Libman-Sacks Endocarditis, Myocarditis, etc.

  // ... (Previous entries from Cardio1 to Cardio18)

  // Valvular Heart Disease (Continued)
  {
    id: "Cardio19",
    name: "Nonbacterial Thrombotic Endocarditis (NBTE)",
    etiology: ["Deposition of small, sterile thrombi on the leaflets of cardiac valves. Associated with hypercoagulable states and malignancy (especially mucinous adenocarcinomas), earning it the name 'marantic endocarditis'."],
    pathogenesis: "The pathogenesis is not fully understood but is thought to involve endothelial injury combined with a hypercoagulable state. Circulating immune complexes or cytokines in cancer or other chronic diseases may damage the valve endothelium, leading to the deposition of sterile platelet and fibrin thrombi.",
    morphology: "Gross: Small (1-5 mm), single or multiple, non-destructive, sterile vegetations, typically located along the lines of valve closure. The mitral valve is most commonly affected. Unlike infective endocarditis, there is no inflammation or valve damage. Microscopic: Bland thrombus (fibrin and platelets) without microorganisms or inflammation.",
    clinicalFeatures: "Often clinically silent. The main significance is the risk of systemic embolization, which can cause infarcts in the brain, kidneys, or other organs. It may be the first manifestation of an underlying cancer. No specific cardiac symptoms or murmurs are typically produced by the vegetations themselves.",
    diagnosis: "Echocardiography may reveal the small vegetations. The diagnosis is often made incidentally during an evaluation for an embolic event or at autopsy. A workup for an underlying malignancy or hypercoagulable state is warranted.",
    treatment: "The primary treatment is anticoagulation (e.g., with heparin) to prevent further thrombus formation and embolization. The most important aspect is to treat the underlying condition (e.g., cancer).",
    management: "Focuses on managing the underlying disorder and preventing embolic complications.",
    prognosis: "The prognosis is determined by the underlying disease, which is often severe.",
    notes: "Also known as marantic endocarditis, strongly associated with mucinous adenocarcinomas and other hypercoagulable states. The vegetations are sterile and non-destructive.",
    filters: {
      etiology: ["Hypercoagulable State", "Mucinous Adenocarcinoma", "Malignancy"],
      clinical: ["Systemic Embolism", "Stroke", "Clinically Silent"],
      diagnosis: ["Echocardiography", "Negative Blood Cultures"],
      treatment: ["Anticoagulation", "Treat Underlying Cancer"]
    }
  },
  {
    id: "Cardio20",
    name: "Libman-Sacks Endocarditis",
    etiology: ["A form of sterile endocarditis specifically associated with Systemic Lupus Erythematosus (SLE)."],
    pathogenesis: "Immune complex deposition (DNA/anti-DNA complexes) and complement activation on the valve endothelium lead to inflammation and the formation of sterile vegetations. This is a manifestation of the systemic autoimmune process of SLE.",
    morphology: "Gross: Small to medium-sized, pink, warty (verrucous) vegetations that can be located on either side of the valve leaflets (mitral and tricuspid most common), the chordae, or the mural endocardium. They are more inflammatory and fibrotic than NBTE vegetations. Can lead to valve scarring, thickening, and dysfunction (regurgitation or, rarely, stenosis) over time.",
    clinicalFeatures: "Often clinically silent. If valve dysfunction becomes significant, it can produce a murmur and symptoms of valvular heart disease. Embolization can occur but is less common than with NBTE or IE.",
    diagnosis: "Made in a patient with known SLE who has evidence of valvular abnormalities on echocardiography. The vegetations can be difficult to distinguish from other types.",
    treatment: "There is no specific treatment for the vegetations themselves. Management is directed at controlling the underlying SLE with corticosteroids and other immunosuppressive agents. If severe valve dysfunction develops, valve surgery may be required.",
    management: "Focuses on optimal management of SLE.",
    prognosis: "Determined by the overall severity of the patient's SLE and the degree of valvular dysfunction.",
    notes: "The key feature is sterile, verrucous vegetations that can be on either side of the valve, characteristic of SLE.",
    filters: {
      etiology: ["Systemic Lupus Erythematosus", "Autoimmune", "Immune Complex Deposition"],
      clinical: ["Valvular Dysfunction", "Murmur in SLE patient"],
      diagnosis: ["Echocardiography in SLE", "Verrucous Vegetations"],
      treatment: ["Corticosteroids", "Immunosuppression", "Treat SLE"]
    }
  },

  // Myocardial and Pericardial Disease
  {
    id: "Cardio21",
    name: "Myocarditis",
    etiology: ["Inflammation of the heart muscle. In the US, viral infections are the most common cause (e.g., Coxsackievirus A and B, parvovirus B19). Other causes include non-infectious inflammatory diseases (e.g., giant cell myocarditis, sarcoidosis), toxins (e.g., cocaine), and hypersensitivity reactions (e.g., to drugs)."],
    pathogenesis: "The mechanism can be direct myocyte injury by the infectious agent or, more commonly, an immune-mediated reaction to the pathogen or toxin. T-lymphocytes play a central role in the myocyte damage.",
    morphology: "Gross: The heart may be normal or dilated and flabby. Microscopic: An interstitial inflammatory infiltrate (typically lymphocytic) with associated myocyte necrosis or damage. The specific type of infiltrate can suggest the cause (e.g., eosinophils in hypersensitivity, giant cells in giant cell myocarditis).",
    clinicalFeatures: "Highly variable presentation. Can be asymptomatic, cause fatigue and chest pain, or present with acute heart failure, arrhythmias, or sudden death. Often follows a recent viral illness.",
    diagnosis: "Diagnosis can be challenging. ECG may show diffuse ST changes or arrhythmias. Cardiac troponins are often elevated. Cardiac MRI can show inflammation and edema. Endomyocardial biopsy is the gold standard for definitive diagnosis but is reserved for severe cases due to its invasiveness.",
    treatment: "Treatment is primarily supportive, including standard heart failure therapies (diuretics, ACE inhibitors, beta-blockers). Specific therapies are used for non-viral causes (e.g., corticosteroids for giant cell myocarditis or sarcoidosis). Strenuous exercise should be avoided.",
    management: "Monitoring for arrhythmias and progressive heart failure. Some cases resolve completely, while others progress to dilated cardiomyopathy.",
    prognosis: "Variable. Many viral cases resolve spontaneously. Fulminant myocarditis has a poor short-term prognosis but better long-term recovery if the patient survives the acute phase. Chronic myocarditis can lead to dilated cardiomyopathy.",
    notes: "Most commonly caused by viral infections, especially Coxsackievirus. Can be a cause of sudden death in young adults.",
    filters: {
      etiology: ["Viral Infection", "Coxsackievirus", "Autoimmune"],
      clinical: ["Chest Pain", "Heart Failure", "Arrhythmias", "Recent Viral Illness"],
      diagnosis: ["Endomyocardial Biopsy", "Cardiac MRI", "Elevated Troponin"],
      treatment: ["Supportive Care", "Heart Failure Meds", "Corticosteroids"]
    }
  },
  {
    id: "Cardio22",
    name: "Dilated Cardiomyopathy (DCM)",
    etiology: ["Characterized by progressive cardiac dilation and contractile (systolic) dysfunction. Can be genetic (~30-50%), post-myocarditis, toxic (e.g., alcohol abuse, doxorubicin), or idiopathic. Peripartum cardiomyopathy is a specific subtype."],
    pathogenesis: "The final common pathway is ineffective contraction of myocardial muscle fibers, leading to a decreased ejection fraction (<40%). The heart dilates to maintain stroke volume (via Frank-Starling mechanism), but this is ultimately maladaptive, leading to progressive heart failure and secondary mitral regurgitation due to annular dilation.",
    morphology: "Gross: The heart is enlarged, heavy, and flabby due to dilation of all four chambers. Mural thrombi are common and can be a source of emboli. Microscopic: Myocytes are hypertrophied but stretched and thin. There is often extensive interstitial and endocardial fibrosis. No specific diagnostic features are seen.",
    clinicalFeatures: "Presents with signs and symptoms of slowly progressive congestive heart failure (dyspnea, orthopnea, edema). Mitral and tricuspid regurgitation murmurs and an S3 gallop are common.",
    diagnosis: "Echocardiography is key, showing left ventricular dilation and severely reduced systolic function (low ejection fraction).",
    treatment: "Management is focused on standard heart failure therapy: diuretics, ACE inhibitors/ARBs, beta-blockers, and aldosterone antagonists. Anticoagulation is used if atrial fibrillation or mural thrombi are present. In advanced disease, an ICD for arrhythmia prevention, LVAD, or cardiac transplantation may be necessary.",
    management: "Address reversible causes (e.g., cessation of alcohol). Genetic counseling may be appropriate.",
    prognosis: "Variable, but generally poor. Death can occur from progressive heart failure or arrhythmia. Only about 25% of patients survive longer than 5 years without transplantation.",
    notes: "The most common type of cardiomyopathy. It is a diagnosis of exclusion characterized by systolic dysfunction and four-chamber dilation.",
    filters: {
      etiology: ["Genetic", "Alcohol", "Post-viral", "Idiopathic"],
      clinical: ["Systolic Heart Failure", "Dyspnea", "Cardiomegaly", "S3 Gallop"],
      diagnosis: ["Echocardiography", "Low Ejection Fraction", "LV Dilation"],
      treatment: ["Heart Failure Meds", "Transplantation", "LVAD"]
    }
  },
  {
    id: "Cardio23",
    name: "Hypertrophic Cardiomyopathy (HCM)",
    etiology: ["A genetic disorder caused by mutations in genes encoding sarcomeric proteins (e.g., beta-myosin heavy chain, myosin-binding protein C). It is typically inherited in an autosomal dominant pattern."],
    pathogenesis: "The fundamental abnormality is impaired diastolic function (impaired relaxation and filling) due to massive myocardial hypertrophy, which is often asymmetric (disproportionate septal thickening). In about 25% of cases, this septal hypertrophy causes dynamic left ventricular outflow tract (LVOT) obstruction during systole. Myocardial ischemia is also common due to increased demand and compression of small coronary arteries.",
    morphology: "Gross: Massive myocardial hypertrophy without ventricular dilation. Asymmetric septal hypertrophy is classic. Microscopic: The hallmark is extensive myocyte hypertrophy, haphazard disarray of myocyte bundles, and interstitial fibrosis.",
    clinicalFeatures: "Variable presentation. Many are asymptomatic. Symptoms can include dyspnea on exertion, angina, fatigue, syncope (especially post-exertional), and palpitations. It is a major cause of sudden cardiac death in young athletes, often due to ventricular fibrillation. A harsh systolic ejection murmur may be heard, which increases with maneuvers that decrease LV volume (e.g., Valsalva, standing).",
    diagnosis: "Echocardiography is the primary tool, demonstrating unexplained LV hypertrophy, particularly asymmetric septal hypertrophy. Genetic testing can confirm the diagnosis.",
    treatment: "Therapy is aimed at improving diastolic filling and reducing LVOT obstruction. Beta-blockers and calcium channel blockers (verapamil) are first-line. Diuretics and vasodilators should be used with caution as they can worsen the outflow obstruction. For refractory symptoms, surgical myectomy or alcohol septal ablation can be performed. An ICD is implanted in patients at high risk for sudden cardiac death.",
    management: "Avoidance of intense competitive sports, dehydration, and certain medications (e.g., digoxin, nitrates).",
    prognosis: "Highly variable. Most patients have a normal lifespan, but a subset is at high risk for sudden death, heart failure, or stroke.",
    notes: "The most common genetic cardiovascular disease. Characterized by diastolic dysfunction, myocardial disarray, and being a leading cause of sudden cardiac death in young athletes.",
    filters: {
      etiology: ["Genetic", "Sarcomere Protein Mutation", "Autosomal Dominant"],
      clinical: ["Diastolic Dysfunction", "Sudden Cardiac Death", "Syncope", "Dyspnea"],
      diagnosis: ["Echocardiography", "Asymmetric Septal Hypertrophy", "Myocardial Disarray"],
      treatment: ["Beta-Blockers", "Myectomy", "ICD"]
    }
  },
  // ... The list would continue with Restrictive Cardiomyopathy, Pericarditis, etc.

  // ... (Previous entries from Cardio1 to Cardio18)

  // Valvular Heart Disease (Continued)
  {
    id: "Cardio19",
    name: "Nonbacterial Thrombotic Endocarditis (NBTE)",
    etiology: ["Deposition of small, sterile thrombi on the leaflets of cardiac valves. Associated with hypercoagulable states and malignancy (especially mucinous adenocarcinomas), earning it the name 'marantic endocarditis'."],
    pathogenesis: "The pathogenesis is not fully understood but is thought to involve endothelial injury combined with a hypercoagulable state. Circulating immune complexes or cytokines in cancer or other chronic diseases may damage the valve endothelium, leading to the deposition of sterile platelet and fibrin thrombi.",
    morphology: "Gross: Small (1-5 mm), single or multiple, non-destructive, sterile vegetations, typically located along the lines of valve closure. The mitral valve is most commonly affected. Unlike infective endocarditis, there is no inflammation or valve damage. Microscopic: Bland thrombus (fibrin and platelets) without microorganisms or inflammation.",
    clinicalFeatures: "Often clinically silent. The main significance is the risk of systemic embolization, which can cause infarcts in the brain, kidneys, or other organs. It may be the first manifestation of an underlying cancer. No specific cardiac symptoms or murmurs are typically produced by the vegetations themselves.",
    diagnosis: "Echocardiography may reveal the small vegetations. The diagnosis is often made incidentally during an evaluation for an embolic event or at autopsy. A workup for an underlying malignancy or hypercoagulable state is warranted.",
    treatment: "The primary treatment is anticoagulation (e.g., with heparin) to prevent further thrombus formation and embolization. The most important aspect is to treat the underlying condition (e.g., cancer).",
    management: "Focuses on managing the underlying disorder and preventing embolic complications.",
    prognosis: "The prognosis is determined by the underlying disease, which is often severe.",
    notes: "Also known as marantic endocarditis, strongly associated with mucinous adenocarcinomas and other hypercoagulable states. The vegetations are sterile and non-destructive.",
    filters: {
      etiology: ["Hypercoagulable State", "Mucinous Adenocarcinoma", "Malignancy"],
      clinical: ["Systemic Embolism", "Stroke", "Clinically Silent"],
      diagnosis: ["Echocardiography", "Negative Blood Cultures"],
      treatment: ["Anticoagulation", "Treat Underlying Cancer"]
    }
  },
  {
    id: "Cardio20",
    name: "Libman-Sacks Endocarditis",
    etiology: ["A form of sterile endocarditis specifically associated with Systemic Lupus Erythematosus (SLE)."],
    pathogenesis: "Immune complex deposition (DNA/anti-DNA complexes) and complement activation on the valve endothelium lead to inflammation and the formation of sterile vegetations. This is a manifestation of the systemic autoimmune process of SLE.",
    morphology: "Gross: Small to medium-sized, pink, warty (verrucous) vegetations that can be located on either side of the valve leaflets (mitral and tricuspid most common), the chordae, or the mural endocardium. They are more inflammatory and fibrotic than NBTE vegetations. Can lead to valve scarring, thickening, and dysfunction (regurgitation or, rarely, stenosis) over time.",
    clinicalFeatures: "Often clinically silent. If valve dysfunction becomes significant, it can produce a murmur and symptoms of valvular heart disease. Embolization can occur but is less common than with NBTE or IE.",
    diagnosis: "Made in a patient with known SLE who has evidence of valvular abnormalities on echocardiography. The vegetations can be difficult to distinguish from other types.",
    treatment: "There is no specific treatment for the vegetations themselves. Management is directed at controlling the underlying SLE with corticosteroids and other immunosuppressive agents. If severe valve dysfunction develops, valve surgery may be required.",
    management: "Focuses on optimal management of SLE.",
    prognosis: "Determined by the overall severity of the patient's SLE and the degree of valvular dysfunction.",
    notes: "The key feature is sterile, verrucous vegetations that can be on either side of the valve, characteristic of SLE.",
    filters: {
      etiology: ["Systemic Lupus Erythematosus", "Autoimmune", "Immune Complex Deposition"],
      clinical: ["Valvular Dysfunction", "Murmur in SLE patient"],
      diagnosis: ["Echocardiography in SLE", "Verrucous Vegetations"],
      treatment: ["Corticosteroids", "Immunosuppression", "Treat SLE"]
    }
  },

  // Myocardial and Pericardial Disease
  {
    id: "Cardio21",
    name: "Myocarditis",
    etiology: ["Inflammation of the heart muscle. In the US, viral infections are the most common cause (e.g., Coxsackievirus A and B, parvovirus B19). Other causes include non-infectious inflammatory diseases (e.g., giant cell myocarditis, sarcoidosis), toxins (e.g., cocaine), and hypersensitivity reactions (e.g., to drugs)."],
    pathogenesis: "The mechanism can be direct myocyte injury by the infectious agent or, more commonly, an immune-mediated reaction to the pathogen or toxin. T-lymphocytes play a central role in the myocyte damage.",
    morphology: "Gross: The heart may be normal or dilated and flabby. Microscopic: An interstitial inflammatory infiltrate (typically lymphocytic) with associated myocyte necrosis or damage. The specific type of infiltrate can suggest the cause (e.g., eosinophils in hypersensitivity, giant cells in giant cell myocarditis).",
    clinicalFeatures: "Highly variable presentation. Can be asymptomatic, cause fatigue and chest pain, or present with acute heart failure, arrhythmias, or sudden death. Often follows a recent viral illness.",
    diagnosis: "Diagnosis can be challenging. ECG may show diffuse ST changes or arrhythmias. Cardiac troponins are often elevated. Cardiac MRI can show inflammation and edema. Endomyocardial biopsy is the gold standard for definitive diagnosis but is reserved for severe cases due to its invasiveness.",
    treatment: "Treatment is primarily supportive, including standard heart failure therapies (diuretics, ACE inhibitors, beta-blockers). Specific therapies are used for non-viral causes (e.g., corticosteroids for giant cell myocarditis or sarcoidosis). Strenuous exercise should be avoided.",
    management: "Monitoring for arrhythmias and progressive heart failure. Some cases resolve completely, while others progress to dilated cardiomyopathy.",
    prognosis: "Variable. Many viral cases resolve spontaneously. Fulminant myocarditis has a poor short-term prognosis but better long-term recovery if the patient survives the acute phase. Chronic myocarditis can lead to dilated cardiomyopathy.",
    notes: "Most commonly caused by viral infections, especially Coxsackievirus. Can be a cause of sudden death in young adults.",
    filters: {
      etiology: ["Viral Infection", "Coxsackievirus", "Autoimmune"],
      clinical: ["Chest Pain", "Heart Failure", "Arrhythmias", "Recent Viral Illness"],
      diagnosis: ["Endomyocardial Biopsy", "Cardiac MRI", "Elevated Troponin"],
      treatment: ["Supportive Care", "Heart Failure Meds", "Corticosteroids"]
    }
  },
  {
    id: "Cardio22",
    name: "Dilated Cardiomyopathy (DCM)",
    etiology: ["Characterized by progressive cardiac dilation and contractile (systolic) dysfunction. Can be genetic (~30-50%), post-myocarditis, toxic (e.g., alcohol abuse, doxorubicin), or idiopathic. Peripartum cardiomyopathy is a specific subtype."],
    pathogenesis: "The final common pathway is ineffective contraction of myocardial muscle fibers, leading to a decreased ejection fraction (<40%). The heart dilates to maintain stroke volume (via Frank-Starling mechanism), but this is ultimately maladaptive, leading to progressive heart failure and secondary mitral regurgitation due to annular dilation.",
    morphology: "Gross: The heart is enlarged, heavy, and flabby due to dilation of all four chambers. Mural thrombi are common and can be a source of emboli. Microscopic: Myocytes are hypertrophied but stretched and thin. There is often extensive interstitial and endocardial fibrosis. No specific diagnostic features are seen.",
    clinicalFeatures: "Presents with signs and symptoms of slowly progressive congestive heart failure (dyspnea, orthopnea, edema). Mitral and tricuspid regurgitation murmurs and an S3 gallop are common.",
    diagnosis: "Echocardiography is key, showing left ventricular dilation and severely reduced systolic function (low ejection fraction).",
    treatment: "Management is focused on standard heart failure therapy: diuretics, ACE inhibitors/ARBs, beta-blockers, and aldosterone antagonists. Anticoagulation is used if atrial fibrillation or mural thrombi are present. In advanced disease, an ICD for arrhythmia prevention, LVAD, or cardiac transplantation may be necessary.",
    management: "Address reversible causes (e.g., cessation of alcohol). Genetic counseling may be appropriate.",
    prognosis: "Variable, but generally poor. Death can occur from progressive heart failure or arrhythmia. Only about 25% of patients survive longer than 5 years without transplantation.",
    notes: "The most common type of cardiomyopathy. It is a diagnosis of exclusion characterized by systolic dysfunction and four-chamber dilation.",
    filters: {
      etiology: ["Genetic", "Alcohol", "Post-viral", "Idiopathic"],
      clinical: ["Systolic Heart Failure", "Dyspnea", "Cardiomegaly", "S3 Gallop"],
      diagnosis: ["Echocardiography", "Low Ejection Fraction", "LV Dilation"],
      treatment: ["Heart Failure Meds", "Transplantation", "LVAD"]
    }
  },
  {
    id: "Cardio23",
    name: "Hypertrophic Cardiomyopathy (HCM)",
    etiology: ["A genetic disorder caused by mutations in genes encoding sarcomeric proteins (e.g., beta-myosin heavy chain, myosin-binding protein C). It is typically inherited in an autosomal dominant pattern."],
    pathogenesis: "The fundamental abnormality is impaired diastolic function (impaired relaxation and filling) due to massive myocardial hypertrophy, which is often asymmetric (disproportionate septal thickening). In about 25% of cases, this septal hypertrophy causes dynamic left ventricular outflow tract (LVOT) obstruction during systole. Myocardial ischemia is also common due to increased demand and compression of small coronary arteries.",
    morphology: "Gross: Massive myocardial hypertrophy without ventricular dilation. Asymmetric septal hypertrophy is classic. Microscopic: The hallmark is extensive myocyte hypertrophy, haphazard disarray of myocyte bundles, and interstitial fibrosis.",
    clinicalFeatures: "Variable presentation. Many are asymptomatic. Symptoms can include dyspnea on exertion, angina, fatigue, syncope (especially post-exertional), and palpitations. It is a major cause of sudden cardiac death in young athletes, often due to ventricular fibrillation. A harsh systolic ejection murmur may be heard, which increases with maneuvers that decrease LV volume (e.g., Valsalva, standing).",
    diagnosis: "Echocardiography is the primary tool, demonstrating unexplained LV hypertrophy, particularly asymmetric septal hypertrophy. Genetic testing can confirm the diagnosis.",
    treatment: "Therapy is aimed at improving diastolic filling and reducing LVOT obstruction. Beta-blockers and calcium channel blockers (verapamil) are first-line. Diuretics and vasodilators should be used with caution as they can worsen the outflow obstruction. For refractory symptoms, surgical myectomy or alcohol septal ablation can be performed. An ICD is implanted in patients at high risk for sudden cardiac death.",
    management: "Avoidance of intense competitive sports, dehydration, and certain medications (e.g., digoxin, nitrates).",
    prognosis: "Highly variable. Most patients have a normal lifespan, but a subset is at high risk for sudden death, heart failure, or stroke.",
    notes: "The most common genetic cardiovascular disease. Characterized by diastolic dysfunction, myocardial disarray, and being a leading cause of sudden cardiac death in young athletes.",
    filters: {
      etiology: ["Genetic", "Sarcomere Protein Mutation", "Autosomal Dominant"],
      clinical: ["Diastolic Dysfunction", "Sudden Cardiac Death", "Syncope", "Dyspnea"],
      diagnosis: ["Echocardiography", "Asymmetric Septal Hypertrophy", "Myocardial Disarray"],
      treatment: ["Beta-Blockers", "Myectomy", "ICD"]
    }
  },
  // ... The list would continue with Restrictive Cardiomyopathy, Pericarditis, etc.

  // ... (Previous entries from Cardio1 to Cardio23)

  // Myocardial and Pericardial Disease (Continued)
  {
    id: "Cardio24",
    name: "Restrictive Cardiomyopathy",
    etiology: ["Characterized by a primary decrease in ventricular compliance (abnormally rigid ventricles), leading to impaired diastolic filling. Causes include amyloidosis, sarcoidosis, hemochromatosis, radiation-induced fibrosis, and endomyocardial fibrosis."],
    pathogenesis: "The stiff, noncompliant ventricular walls resist diastolic filling. This leads to elevated filling pressures and backup of blood into the atria, causing marked biatrial enlargement. Systolic function (contractility) is often preserved until late in the disease.",
    morphology: "Gross: Ventricles are of approximately normal size or slightly enlarged, and the myocardium is firm. The atria are typically massively dilated. Microscopic: Varies by cause. Amyloidosis shows deposition of amorphous pink material (amyloid). Hemochromatosis shows iron deposition (Prussian blue stain). Sarcoidosis shows non-caseating granulomas. Interstitial fibrosis is common.",
    clinicalFeatures: "Presents with signs of right-sided and left-sided heart failure (dyspnea, peripheral edema, ascites) with preserved ejection fraction. Kussmaul sign (paradoxical rise in jugular venous pressure on inspiration) may be present. Can be difficult to distinguish from constrictive pericarditis.",
    diagnosis: "Echocardiography shows non-dilated, often thickened ventricles with preserved systolic function but evidence of diastolic dysfunction and biatrial enlargement. Cardiac MRI can be characteristic for amyloid or iron overload. Endomyocardial biopsy is often required for definitive diagnosis.",
    treatment: "Treatment is difficult and generally aimed at the underlying cause (e.g., chelation for hemochromatosis, immunosuppression for sarcoidosis). Diuretics are used cautiously for symptom relief. There are no specific treatments to reverse the stiffness. Heart transplantation may be an option in select cases.",
    management: "Focuses on symptom control and treating the specific underlying etiology.",
    prognosis: "Generally poor, determined by the underlying cause.",
    notes: "The key feature is diastolic dysfunction with preserved systolic function. Amyloidosis is a classic cause.",
    filters: {
      etiology: ["Amyloidosis", "Sarcoidosis", "Radiation", "Hemochromatosis"],
      clinical: ["Diastolic Heart Failure", "Preserved Ejection Fraction", "Kussmaul Sign"],
      diagnosis: ["Echocardiography", "Endomyocardial Biopsy", "Cardiac MRI"],
      treatment: ["Treat Underlying Cause", "Diuretics", "Transplantation"]
    }
  },
  {
    id: "Cardio25",
    name: "Arrhythmogenic Right Ventricular Cardiomyopathy (ARVC)",
    etiology: ["A genetic disorder, usually autosomal dominant, caused by mutations in genes encoding desmosomal proteins (e.g., plakoglobin, desmoplakin). These proteins are crucial for cell-to-cell adhesion."],
    pathogenesis: "Defective desmosomes lead to myocyte detachment and death, particularly in the right ventricle which is under high wall stress. The dead myocytes are progressively replaced by fatty and fibrous tissue. This fibrofatty replacement creates a substrate for life-threatening ventricular arrhythmias.",
    morphology: "Gross: Severe thinning of the right ventricular free wall with extensive fatty and fibrous tissue replacement. The RV may be dilated with aneurysmal bulges. Microscopic: Transmural fibrofatty replacement of the RV myocardium.",
    clinicalFeatures: "Presents in young adults and athletes with palpitations, syncope, or sudden cardiac death due to ventricular tachycardia originating from the right ventricle. It is a significant cause of sudden death in young people.",
    diagnosis: "Based on a combination of criteria including ECG abnormalities (e.g., epsilon wave, T-wave inversions in V1-V3), structural and functional RV abnormalities on imaging (echocardiography or cardiac MRI), arrhythmias, and family history/genetic testing.",
    treatment: "The primary goal is prevention of sudden cardiac death. An implantable cardioverter-defibrillator (ICD) is the mainstay of therapy for high-risk patients. Beta-blockers and antiarrhythmic drugs (e.g., sotalol, amiodarone) are used to suppress arrhythmias. Strenuous physical activity is restricted.",
    management: "Family screening is important due to the genetic nature of the disease.",
    prognosis: "Variable, but the risk of sudden death is significant without an ICD.",
    notes: "A genetic disease of desmosomes leading to fibrofatty replacement of the right ventricle and a high risk of ventricular arrhythmias and sudden death.",
    filters: {
      etiology: ["Genetic", "Desmosome Mutation", "Autosomal Dominant"],
      clinical: ["Ventricular Arrhythmias", "Sudden Death in Athletes", "Palpitations"],
      diagnosis: ["Cardiac MRI", "Epsilon Wave on ECG", "Genetic Testing"],
      treatment: ["ICD", "Beta-Blockers", "Exercise Restriction"]
    }
  },
  {
    id: "Cardio26",
    name: "Pericarditis",
    etiology: ["Inflammation of the pericardium. Acute: Most commonly idiopathic (presumed viral), but also caused by MI (Dressler syndrome), uremia, autoimmune disease (SLE), radiation, or malignancy. Constrictive: A chronic sequela of healing pericarditis, leading to a fibrotic, scarred pericardium. Tuberculosis is a classic cause."],
    pathogenesis: "Acute: Inflammation of the pericardial layers. If an exudate forms, it can be serous, fibrinous, or purulent. Constrictive: The healing process results in a rigid, noncompliant pericardial sac that encases the heart and restricts diastolic filling of all four chambers.",
    morphology: "Acute: Fibrinous pericarditis shows a 'bread and butter' appearance with a shaggy fibrinous exudate. Constrictive: The pericardium is thickened, fibrotic, and often calcified, obliterating the pericardial space.",
    clinicalFeatures: "Acute: Sharp, pleuritic chest pain that is worse when supine and relieved by sitting up and leaning forward. A pericardial friction rub is the pathognomonic physical finding. Constrictive: Signs of chronic right-sided heart failure (JVD, edema, ascites) with preserved LV function. Kussmaul sign and a 'pericardial knock' (an early diastolic sound) may be present.",
    diagnosis: "Acute: Classic ECG finding is diffuse ST-segment elevation and PR depression. Echocardiography may show a pericardial effusion. Constrictive: Echocardiography and cardiac catheterization show evidence of impaired and interdependent ventricular filling. Chest X-ray may show pericardial calcification.",
    treatment: "Acute: NSAIDs (e.g., ibuprofen) and colchicine are first-line therapy. Corticosteroids are used for refractory cases. Constrictive: The only definitive treatment is surgical removal of the pericardium (pericardiectomy).",
    management: "Treat the underlying cause if identified. Monitor for development of cardiac tamponade in acute pericarditis.",
    prognosis: "Acute viral pericarditis is usually self-limited. Constrictive pericarditis has a poor prognosis without surgery.",
    notes: "Hallmark of acute pericarditis is pleuritic chest pain relieved by leaning forward and a friction rub. Constrictive pericarditis mimics restrictive cardiomyopathy.",
    filters: {
      etiology: ["Viral", "Idiopathic", "Uremia", "Tuberculosis"],
      clinical: ["Pleuritic Chest Pain", "Friction Rub", "Kussmaul Sign", "JVD"],
      diagnosis: ["Diffuse ST Elevation", "Echocardiography", "Pericardial Calcification"],
      treatment: ["NSAIDs", "Colchicine", "Pericardiectomy"]
    }
  },
  {
    id: "Cardio27",
    name: "Pericardial Effusion & Cardiac Tamponade",
    etiology: ["Accumulation of fluid in the pericardial space (effusion). Can be caused by any cause of pericarditis, trauma, or malignancy. Cardiac tamponade is a life-threatening condition that occurs when the effusion accumulates rapidly or is large enough to compress the heart and severely restrict diastolic filling."],
    pathogenesis: "The pericardial space normally contains <50 mL of fluid. As fluid accumulates, intrapericardial pressure rises. When this pressure equals or exceeds diastolic ventricular pressures, the chambers cannot fill adequately. This leads to decreased stroke volume, decreased cardiac output, and obstructive shock.",
    morphology: "Fluid accumulation in the pericardial sac. The nature of the fluid (serous, serosanguinous, chylous, purulent) depends on the cause.",
    clinicalFeatures: "Effusion: May be asymptomatic or cause dull chest ache. Tamponade: Presents with Beck's Triad: 1) Hypotension (due to low cardiac output), 2) Distended Neck Veins (JVD, due to impaired venous return), and 3) Muffled or Distant Heart Sounds. Pulsus paradoxus (an exaggerated >10 mmHg drop in systolic blood pressure during inspiration) is a key sign.",
    diagnosis: "Echocardiography is the diagnostic test of choice. It shows the effusion and, in tamponade, signs of cardiac compression like diastolic collapse of the right atrium and ventricle.",
    treatment: "Small, asymptomatic effusions may be monitored. Large or symptomatic effusions, and all cases of tamponade, require urgent drainage via pericardiocentesis or a surgical pericardial window.",
    management: "Intravenous fluids can be given temporarily to increase venous pressure and improve filling while preparing for drainage. The underlying cause of the effusion must be identified and treated.",
    prognosis: "Excellent if tamponade is recognized and treated promptly. If untreated, it is rapidly fatal.",
    notes: "Cardiac tamponade is a clinical diagnosis characterized by Beck's Triad and pulsus paradoxus. It is a form of obstructive shock requiring immediate drainage.",
    filters: {
      etiology: ["Pericarditis", "Malignancy", "Trauma"],
      clinical: ["Beck's Triad", "Hypotension", "JVD", "Pulsus Paradoxus"],
      diagnosis: ["Echocardiography", "Diastolic RV Collapse"],
      treatment: ["Pericardiocentesis", "Pericardial Window"]
    }
  },

  // Vascular Disease
  {
    id: "Cardio28",
    name: "Atherosclerosis",
    etiology: ["A chronic inflammatory and healing response of the arterial wall to endothelial injury. Major risk factors include hyperlipidemia (high LDL), hypertension, smoking, and diabetes."],
    pathogenesis: "1) Endothelial injury/dysfunction increases permeability and leukocyte adhesion. 2) Lipoproteins (especially LDL) accumulate in the vessel wall and are oxidized. 3) Monocytes adhere, migrate into the intima, and transform into macrophages, which engulf the oxidized lipids to become foam cells. 4) Smooth muscle cells migrate from the media to the intima and proliferate, synthesizing extracellular matrix. This forms a fibrofatty plaque, or atheroma.",
    morphology: "The characteristic lesion is the atheromatous plaque, composed of a fibrous cap (smooth muscle cells, collagen) overlying a necrotic core (lipids, cell debris, foam cells). Plaques can become complicated by calcification, rupture, thrombosis, or hemorrhage.",
    clinicalFeatures: "Asymptomatic for decades. Symptoms arise from end-organ ischemia due to: 1) Stenosis from plaque growth (e.g., stable angina, claudication), 2) Acute occlusion from plaque rupture and thrombosis (e.g., MI, stroke), or 3) Aneurysm formation from weakening of the vessel wall.",
    diagnosis: "Diagnosed based on its clinical manifestations. Angiography can visualize stenoses. Non-invasive tests like carotid ultrasound or coronary calcium scoring can detect plaques.",
    treatment: "Primary and secondary prevention are key. Lifestyle modification (diet, exercise) and medical therapy to control risk factors: statins for hyperlipidemia, antihypertensives, and antiplatelet agents (aspirin). Revascularization (stenting, bypass) is used for critical stenoses or acute occlusions.",
    management: "Aggressive risk factor management is the cornerstone of care.",
    prognosis: "A leading cause of morbidity and mortality worldwide, responsible for most cases of IHD, stroke, and peripheral artery disease.",
    notes: "The fundamental lesion is the atheroma, a fibrofatty plaque. Plaque rupture with thrombosis is the cause of most acute clinical events.",
    filters: {
      etiology: ["Hyperlipidemia", "Hypertension", "Smoking", "Diabetes"],
      clinical: ["Angina", "Myocardial Infarction", "Stroke", "Claudication"],
      diagnosis: ["Angiography", "Lipid Panel"],
      treatment: ["Statins", "Aspirin", "Lifestyle Modification"]
    }
  },
  // ... The list would continue with Aneurysms, Vasculitis, etc.

  // ... (Previous entries from Cardio1 to Cardio28)

  // Vascular Disease (Continued)
  {
    id: "Cardio29",
    name: "Abdominal Aortic Aneurysm (AAA)",
    etiology: ["A localized, abnormal dilation of the abdominal aorta. The most important underlying cause is atherosclerosis, which weakens the vessel wall. Male gender, smoking, and age >50 are major risk factors."],
    pathogenesis: "Atherosclerosis and inflammation in the aortic wall lead to degradation of extracellular matrix proteins (elastin and collagen) by proteases (like MMPs) released from inflammatory cells. This causes progressive weakening and expansion of the aortic wall.",
    morphology: "Gross: A saccular or fusiform dilation of the aorta, typically located infrarenally (below the renal arteries). The lumen often contains a large, laminated mural thrombus. The wall is thinned and shows severe, complicated atherosclerosis.",
    clinicalFeatures: "Most are asymptomatic and found incidentally on imaging. May present as a pulsatile abdominal mass. Symptoms, if present, can include abdominal or back pain. The most feared complication is rupture, which presents as sudden, severe abdominal/back pain, hypotension, and a pulsatile mass—a surgical emergency with high mortality.",
    diagnosis: "Abdominal ultrasound is the standard screening and diagnostic tool. CT angiography is used for precise measurement and pre-operative planning.",
    treatment: "Watchful waiting with serial ultrasound for small aneurysms (<5.5 cm). Elective surgical or endovascular aneurysm repair (EVAR) is recommended for aneurysms >5.5 cm in diameter, those that are rapidly expanding, or those that are symptomatic, to prevent rupture.",
    management: "Strict blood pressure control and smoking cessation are critical to reduce the risk of expansion and rupture.",
    prognosis: "The risk of rupture increases with aneurysm size. Elective repair has a low mortality rate (<5%), whereas emergency repair for rupture has a very high mortality rate (>50%).",
    notes: "The primary cause is atherosclerosis. Most are located below the renal arteries. Rupture is a catastrophic event.",
    filters: {
      etiology: ["Atherosclerosis", "Smoking", "Genetic Factors"],
      clinical: ["Pulsatile Abdominal Mass", "Abdominal Pain", "Hypotension on Rupture"],
      diagnosis: ["Abdominal Ultrasound", "CT Angiography"],
      treatment: ["Endovascular Repair (EVAR)", "Surgical Repair"]
    }
  },
  {
    id: "Cardio30",
    name: "Thoracic Aortic Aneurysm",
    etiology: ["Dilation of the thoracic aorta. The most common associated condition is hypertension. Other causes include genetic disorders affecting connective tissue (e.g., Marfan syndrome, Loeys-Dietz syndrome) and tertiary syphilis."],
    pathogenesis: "Hypertension causes narrowing of the vasa vasorum, leading to ischemic injury of the aortic media. In Marfan syndrome, mutations in the fibrillin-1 gene lead to defective elastin and cystic medial degeneration. This weakening of the media leads to progressive dilation.",
    morphology: "Gross: Dilation of the thoracic aorta, most commonly the ascending aorta. Microscopic: Cystic medial degeneration, characterized by loss of smooth muscle cells and elastic fibers and their replacement by an amorphous proteoglycan-rich matrix.",
    clinicalFeatures: "Often asymptomatic. Symptoms arise from compression of adjacent structures: respiratory difficulties, dysphagia (esophagus), persistent cough (recurrent laryngeal nerve), or bone pain (erosion of ribs/vertebrae). Aortic valve regurgitation or rupture can occur.",
    diagnosis: "Chest X-ray may show a widened mediastinum. CT or MRI angiography are the definitive diagnostic imaging modalities.",
    treatment: "Surgical repair with a graft is indicated based on aneurysm size (typically >5.5-6.0 cm, or smaller in Marfan patients), rate of expansion, or presence of symptoms.",
    management: "Aggressive blood pressure control, particularly with beta-blockers, to reduce hemodynamic stress on the aortic wall.",
    prognosis: "Depends on the underlying cause and size. Risk of life-threatening dissection or rupture is high with large aneurysms.",
    notes: "Hypertension is the main risk factor. Marfan syndrome is a classic genetic cause associated with cystic medial degeneration.",
    filters: {
      etiology: ["Hypertension", "Marfan Syndrome", "Cystic Medial Degeneration"],
      clinical: ["Mediastinal Widening", "Dysphagia", "Cough"],
      diagnosis: ["CT Angiography", "MRI"],
      treatment: ["Surgical Repair", "Beta-Blockers"]
    }
  },
  {
    id: "Cardio31",
    name: "Aortic Dissection",
    etiology: ["A tear in the aortic intima allows blood to enter and dissect through the media, creating a false lumen. The single greatest risk factor is hypertension. It is also associated with connective tissue diseases (e.g., Marfan syndrome) and can be iatrogenic."],
    pathogenesis: "The initial event is an intimal tear. Pressurized blood then surges into the media, splitting it longitudinally. The underlying pathology is often cystic medial degeneration, which weakens the aortic wall. The dissection can propagate proximally (towards the heart) or distally.",
    morphology: "An intimal tear, usually in the ascending aorta within 10 cm of the aortic valve. A false lumen is created within the media. Stanford Type A involves the ascending aorta (surgical emergency). Stanford Type B involves only the descending aorta.",
    clinicalFeatures: "Sudden onset of excruciating, 'tearing' or 'ripping' chest pain, often radiating to the back between the scapulae. The location of pain may migrate as the dissection propagates. Can cause aortic regurgitation, cardiac tamponade, or occlusion of branch arteries leading to MI, stroke, or limb ischemia.",
    diagnosis: "CT angiography is the diagnostic standard of care. Transesophageal echocardiography (TEE) is also excellent, especially for unstable patients.",
    treatment: "Type A Dissection: Surgical emergency requiring immediate repair of the ascending aorta to prevent cardiac tamponade or aortic rupture. Type B Dissection: Typically managed medically with aggressive blood pressure and heart rate control (IV beta-blockers, nitroprusside). Surgery is reserved for complications.",
    management: "Lifelong, strict blood pressure control is mandatory for all survivors.",
    prognosis: "Extremely high mortality for untreated Type A dissections. With prompt surgery, survival improves significantly. Medically managed Type B dissections have a better prognosis.",
    notes: "The key risk factor is hypertension. The classic symptom is tearing chest pain radiating to the back. Type A dissections are surgical emergencies.",
    filters: {
      etiology: ["Hypertension", "Marfan Syndrome", "Cystic Medial Degeneration"],
      clinical: ["Tearing Chest Pain", "Radiating to Back", "Unequal Pulses"],
      diagnosis: ["CT Angiography", "TEE"],
      treatment: ["Surgical Repair (Type A)", "Medical Management (Type B)"]
    }
  },
  {
    id: "Cardio32",
    name: "Giant Cell (Temporal) Arteritis",
    etiology: ["A chronic, granulomatous vasculitis of large to small arteries, with a predilection for the temporal, vertebral, and ophthalmic arteries. It affects older adults (>50 years)."],
    pathogenesis: "A T-cell mediated autoimmune response against unknown vessel wall antigens. Pro-inflammatory cytokines, particularly from Th1 cells, drive the formation of granulomas and damage the vessel wall.",
    morphology: "Segmental, nodular thickening of the vessel with reduction of the lumen. Microscopic: Granulomatous inflammation within the inner media, often centered on the internal elastic lamina. Fragmentation of the elastic lamina and infiltration by lymphocytes, macrophages, and multinucleated giant cells are characteristic.",
    clinicalFeatures: "Headache (often temporal), jaw claudication (pain with chewing), and constitutional symptoms (fever, fatigue). The most feared complication is irreversible blindness due to ophthalmic artery occlusion. Polymyalgia rheumatica (stiffness and pain in the neck, shoulders, and hips) is frequently associated.",
    diagnosis: "Elevated Erythrocyte Sedimentation Rate (ESR) and C-reactive protein (CRP) are highly suggestive. The gold standard for diagnosis is a temporal artery biopsy showing granulomatous inflammation. However, a negative biopsy does not rule it out due to segmental involvement ('skip lesions').",
    treatment: "Considered a medical emergency. Immediate high-dose corticosteroids (e.g., Prednisone 40-60mg/day) should be started upon clinical suspicion to prevent blindness, even before biopsy results are available.",
    management: "Long, slow taper of corticosteroids over 1-2 years. Tocilizumab (an IL-6 receptor antagonist) may be used as a steroid-sparing agent.",
    prognosis: "Excellent with prompt treatment, but visual loss can be permanent if treatment is delayed.",
    notes: "Most common vasculitis in older adults. Presents with headache, jaw claudication, and risk of blindness. Treat immediately with corticosteroids.",
    filters: {
      etiology: ["Autoimmune", "T-cell Mediated"],
      clinical: ["Headache", "Jaw Claudication", "Visual Loss", "Polymyalgia Rheumatica"],
      diagnosis: ["Elevated ESR", "Temporal Artery Biopsy", "Skip Lesions"],
      treatment: ["High-Dose Corticosteroids"]
    }
  },
  {
    id: "Cardio33",
    name: "Takayasu Arteritis",
    etiology: ["A granulomatous vasculitis of medium and large arteries, primarily affecting the aortic arch and its major branches. It typically affects women younger than 50."],
    pathogenesis: "An autoimmune etiology is presumed, similar to Giant Cell Arteritis, involving a T-cell mediated attack on the vessel wall.",
    morphology: "Transmural fibrous thickening of the aorta and its branches, leading to severe luminal narrowing or occlusion. Histology shows granulomatous inflammation with giant cells, similar to GCA.",
    clinicalFeatures: "Early 'pre-pulseless' phase has nonspecific constitutional symptoms (fever, fatigue, weight loss). The late 'pulseless' phase is characterized by vascular insufficiency symptoms depending on the arteries involved: weak or absent pulses in the upper extremities ('pulseless disease'), blood pressure discrepancies, limb claudication, and neurologic symptoms (e.g., visual defects, stroke).",
    diagnosis: "Based on clinical findings and imaging (CT or MR angiography) showing stenosis or occlusion of the aorta and its branches. ESR and CRP are elevated.",
    treatment: "Corticosteroids are the mainstay of therapy to control inflammation. Steroid-sparing immunosuppressants (e.g., methotrexate, azathioprine) are often required. Surgical or endovascular revascularization may be needed for critical stenoses.",
    management: "Long-term monitoring for disease progression and complications.",
    prognosis: "Variable. It is a chronic, relapsing disease. Mortality is related to complications like stroke, MI, or severe hypertension.",
    notes: "Often called 'pulseless disease' due to its predilection for the aortic arch branches. It is essentially the GCA of younger women.",
    filters: {
      etiology: ["Autoimmune", "Granulomatous"],
      clinical: ["Pulseless Disease", "Unequal BP", "Claudication"],
      diagnosis: ["Angiography", "Elevated ESR"],
      treatment: ["Corticosteroids", "Immunosuppressants"]
    }
  },
  // ... The list would continue with PAN, Kawasaki Disease, etc.

  // ... (Previous entries from Cardio1 to Cardio33)

  // Vascular Disease (Continued)
  {
    id: "Cardio34",
    name: "Polyarteritis Nodosa (PAN)",
    etiology: ["A systemic vasculitis of small or medium-sized muscular arteries. It characteristically spares the pulmonary circulation. About 30% of cases are associated with chronic Hepatitis B infection."],
    pathogenesis: "The classic form is associated with immune complex deposition (HBsAg-HBsAb complexes in Hepatitis B-related cases), leading to complement activation and necrotizing inflammation of the vessel wall.",
    morphology: "Segmental, transmural, necrotizing inflammation of arteries. The lesions are often at branch points. All stages of activity (acute inflammation, fibrosis, thrombosis) may coexist in different vessels or even in the same vessel. This leads to weakening of the wall and formation of small aneurysms ('nodosa'). Fibrinoid necrosis is a key histologic feature.",
    clinicalFeatures: "A disease of young adults with protean manifestations. Common findings include constitutional symptoms (fever, weight loss), myalgias, peripheral neuropathy (mononeuritis multiplex), and skin lesions (livedo reticularis, palpable purpura). Renal involvement (arteritis, not glomerulonephritis) is common and causes hypertension. Abdominal pain (mesenteric ischemia) is also frequent.",
    diagnosis: "Based on clinical features and either biopsy (e.g., from skin or sural nerve) showing necrotizing vasculitis or angiography showing microaneurysms in visceral arteries (e.g., renal, mesenteric). ANCA is typically negative.",
    treatment: "High-dose corticosteroids and cyclophosphamide for severe disease. For Hepatitis B-associated PAN, treatment involves antiviral therapy and plasmapheresis in addition to immunosuppression.",
    management: "Monitoring for disease flares and treatment side effects.",
    prognosis: "Fatal if untreated. With aggressive immunosuppression, remission can be achieved in >90% of cases.",
    notes: "Spares the lungs and is not associated with ANCA. Strongly associated with Hepatitis B. Histology shows 'beads on a string' appearance of vessels due to aneurysms and fibrosis.",
    filters: {
      etiology: ["Hepatitis B", "Immune Complex", "Idiopathic"],
      clinical: ["Fever", "Myalgia", "Mononeuritis Multiplex", "Renal Hypertension"],
      diagnosis: ["Biopsy", "Angiography", "Negative ANCA"],
      treatment: ["Corticosteroids", "Cyclophosphamide", "Plasmapheresis"]
    }
  },
  {
    id: "Cardio35",
    name: "Kawasaki Disease",
    etiology: ["An acute, febrile, self-limited illness of infancy and childhood (<4 years old) characterized by a vasculitis of medium-sized arteries. The etiology is unknown but thought to be a delayed-type hypersensitivity reaction to an unidentified infectious agent in genetically susceptible individuals."],
    pathogenesis: "An immune response triggers widespread inflammation of medium-sized arteries throughout the body. The coronary arteries are characteristically involved, which is the source of its major morbidity.",
    morphology: "Transmural inflammation of medium-sized arteries, similar to PAN. The key feature is a predilection for the coronary arteries, which can develop aneurysms, thrombosis, and stenosis, leading to MI.",
    clinicalFeatures: "Diagnosis is clinical, based on fever for at least 5 days plus at least 4 of the following 5 criteria (CRASH and Burn): Conjunctivitis (bilateral, non-exudative), Rash (polymorphous), Adenopathy (cervical, unilateral), Strawberry tongue (and other oral mucosal changes), and Hand/foot changes (edema, erythema, desquamation).",
    diagnosis: "Clinical diagnosis based on the 'CRASH and Burn' criteria. Echocardiography is essential to screen for and monitor coronary artery aneurysms.",
    treatment: "Intravenous immunoglobulin (IVIG) and high-dose aspirin are the standard of care. This regimen dramatically reduces the risk of developing coronary artery aneurysms from ~25% to <5%.",
    management: "Long-term follow-up with cardiology and serial echocardiograms is required for patients who develop coronary artery changes.",
    prognosis: "Excellent with prompt treatment. Death is rare and usually results from MI due to coronary artery thrombosis.",
    notes: "A leading cause of acquired heart disease in children in developed countries. The major complication is coronary artery aneurysm.",
    filters: {
      etiology: ["Unknown", "Post-infectious", "Autoimmune"],
      clinical: ["Fever", "Conjunctivitis", "Rash", "Strawberry Tongue", "Hand Edema"],
      diagnosis: ["Clinical Criteria", "Echocardiography"],
      treatment: ["IVIG", "Aspirin"]
    }
  },
  {
    id: "Cardio36",
    name: "Microscopic Polyangiitis (MPA)",
    etiology: ["A necrotizing vasculitis that generally affects small vessels (capillaries, venules, arterioles). It is strongly associated with anti-neutrophil cytoplasmic antibodies (ANCA), most commonly perinuclear ANCA (p-ANCA) targeting myeloperoxidase (MPO)."],
    pathogenesis: "ANCAs are thought to play a direct role by activating neutrophils, which then degranulate and release enzymes that damage endothelial cells, leading to necrotizing inflammation. All lesions tend to be of the same age.",
    morphology: "Segmental fibrinoid necrosis of the media and transmural necrotizing lesions, but without granulomatous inflammation. Involves small vessels. Pauci-immune glomerulonephritis (necrotizing glomerulonephritis with few or no immune deposits) is a hallmark feature.",
    clinicalFeatures: "Presentation is highly variable. Key features include palpable purpura on the skin, hemoptysis (due to pulmonary capillaritis), and hematuria/proteinuria from rapidly progressive glomerulonephritis. Myalgias, arthralgias, and fever are also common.",
    diagnosis: "Based on clinical features, positive MPO-ANCA (p-ANCA), and biopsy (e.g., from skin or kidney) showing pauci-immune necrotizing small-vessel vasculitis.",
    treatment: "High-dose corticosteroids and cyclophosphamide or rituximab to induce remission. Maintenance therapy with less intensive immunosuppression follows.",
    prognosis: "Serious disease, particularly due to renal and pulmonary involvement, but remission can be achieved with aggressive therapy.",
    notes: "An ANCA-associated small-vessel vasculitis. Key features are necrotizing glomerulonephritis and pulmonary capillaritis. No granulomas.",
    filters: {
      etiology: ["ANCA-associated", "MPO-ANCA", "p-ANCA"],
      clinical: ["Palpable Purpura", "Glomerulonephritis", "Hemoptysis"],
      diagnosis: ["MPO-ANCA Test", "Biopsy", "Pauci-immune GN"],
      treatment: ["Corticosteroids", "Cyclophosphamide", "Rituximab"]
    }
  },
  {
    id: "Cardio37",
    name: "Granulomatosis with Polyangiitis (Wegener's)",
    etiology: ["A necrotizing vasculitis characterized by a triad of: 1) Necrotizing granulomas of the upper and/or lower respiratory tract, 2) Necrotizing or granulomatous vasculitis of small to medium-sized vessels, and 3) Focal necrotizing glomerulonephritis. Strongly associated with cytoplasmic ANCA (c-ANCA) targeting proteinase-3 (PR3)."],
    pathogenesis: "A T-cell mediated hypersensitivity to an inhaled microbial or environmental agent is hypothesized to trigger the disease, with PR3-ANCA (c-ANCA) playing a key pathogenic role in amplifying the inflammation.",
    morphology: "Upper respiratory tract lesions show necrotizing granulomas with vasculitis. Lungs show large, nodular cavitary lesions with both granulomas and vasculitis. Kidneys show focal necrotizing, often crescentic, glomerulonephritis.",
    clinicalFeatures: "Classic presentation involves the upper respiratory tract (chronic sinusitis, epistaxis, nasal septal perforation causing saddle-nose deformity), lungs (cough, hemoptysis, dyspnea), and kidneys (hematuria, renal failure). Constitutional symptoms are common.",
    diagnosis: "Based on clinical triad, positive PR3-ANCA (c-ANCA), and biopsy of an involved organ (e.g., lung) showing necrotizing granulomatous inflammation.",
    treatment: "High-dose corticosteroids combined with cyclophosphamide or rituximab for remission induction.",
    management: "Long-term immunosuppression is required for maintenance of remission.",
    prognosis: "Highly fatal if untreated, but remission rates are high with aggressive therapy.",
    notes: "The classic triad involves the upper respiratory tract, lower respiratory tract, and kidneys. Strongly associated with PR3-ANCA (c-ANCA).",
    filters: {
      etiology: ["ANCA-associated", "PR3-ANCA", "c-ANCA"],
      clinical: ["Sinusitis", "Saddle-Nose", "Hemoptysis", "Hematuria", "Cavitary Lung Lesions"],
      diagnosis: ["PR3-ANCA Test", "Biopsy", "Granulomas"],
      treatment: ["Corticosteroids", "Cyclophosphamide", "Rituximab"]
    }
  },
  {
    id: "Cardio38",
    name: "Thromboangiitis Obliterans (Buerger Disease)",
    etiology: ["A segmental, thrombosing, acute and chronic inflammation of medium and small arteries, principally the tibial and radial arteries. It occurs almost exclusively in heavy cigarette smokers, usually before the age of 35."],
    pathogenesis: "Direct endothelial toxicity from tobacco components or a hypersensitivity reaction to tobacco is thought to trigger inflammation and thrombosis. It is not an atherosclerotic process.",
    morphology: "Segmental acute and chronic vasculitis with luminal thrombosis. The thrombus contains small microabscesses composed of neutrophils. The inflammation extends into contiguous veins and nerves (superficial nodular phlebitis). The vessel wall itself is spared.",
    clinicalFeatures: "Presents with severe pain, often at rest, due to vascular insufficiency. Raynaud phenomenon is common. Can lead to chronic ulceration of the digits and eventually frank gangrene. Instep claudication (foot pain with walking) is characteristic.",
    diagnosis: "A clinical diagnosis in a young smoker with distal extremity ischemia and characteristic angiographic findings (e.g., 'corkscrew' collaterals), in the absence of atherosclerosis or an embolic source.",
    treatment: "Absolute and permanent smoking cessation is the only effective treatment to halt disease progression. No immunosuppressive therapy is effective.",
    management: "Wound care for ulcers. Amputation may be necessary for gangrene.",
    prognosis: "The disease can be arrested if the patient stops smoking, but tissue loss is irreversible.",
    notes: "Occurs exclusively in heavy smokers. The only effective treatment is smoking cessation.",
    filters: {
      etiology: ["Heavy Smoking"],
      clinical: ["Instep Claudication", "Digit Gangrene", "Raynaud Phenomenon"],
      diagnosis: ["Clinical Diagnosis", "Angiography"],
      treatment: ["Smoking Cessation"]
    }
  },
  // ... The list would continue with Hypertension, Raynaud Phenomenon, etc.

  // ... (Previous entries from Cardio1 to Cardio38)

  // Vascular Disease (Continued)
  {
    id: "Cardio39",
    name: "Hypertension",
    etiology: ["Sustained elevation of systemic arterial blood pressure. Essential (Primary) Hypertension (~95% of cases) has no identifiable cause, resulting from a complex interplay of genetic and environmental factors. Secondary Hypertension (~5%) is caused by an underlying condition, such as renal disease, adrenal disorders (e.g., pheochromocytoma, hyperaldosteronism), or coarctation of the aorta."],
    pathogenesis: "In essential hypertension, factors like reduced renal sodium excretion, increased vascular resistance from vasoconstriction and structural changes, and genetic predisposition lead to elevated pressure. Malignant Hypertension is a severe, rapidly accelerating form where high pressure itself causes endothelial injury, leading to fibrinoid necrosis of arterioles and a vicious cycle of further pressure elevation.",
    morphology: "Benign Hypertension: Leads to hyaline arteriolosclerosis (pink, glassy thickening of arteriole walls) and concentric hypertrophy of the left ventricle. Malignant Hypertension: Causes hyperplastic arteriolosclerosis ('onion-skinning' of arterioles due to smooth muscle proliferation) and fibrinoid necrosis.",
    clinicalFeatures: "Largely asymptomatic ('silent killer'). May be discovered incidentally. Chronic hypertension is a major risk factor for atherosclerosis, MI, stroke, heart failure, aortic dissection, and chronic kidney disease. Malignant hypertension presents with severe headache, visual disturbances, and renal failure.",
    diagnosis: "Based on repeated, reproducible measurements of elevated blood pressure (e.g., >130/80 mmHg). Workup for secondary causes is indicated in young patients or those with resistant hypertension.",
    treatment: "Lifestyle modifications (diet, exercise, sodium restriction) are foundational. Pharmacologic therapy includes diuretics, ACE inhibitors/ARBs, calcium channel blockers, and beta-blockers. Malignant hypertension is a medical emergency requiring urgent IV antihypertensive therapy.",
    management: "Lifelong management and monitoring to prevent end-organ damage.",
    prognosis: "Good with adequate control. Uncontrolled hypertension significantly shortens life expectancy due to its complications.",
    notes: "Essential hypertension is the most common form. It is a major risk factor for numerous cardiovascular diseases. Malignant hypertension is characterized by fibrinoid necrosis and onion-skinning.",
    filters: {
      etiology: ["Idiopathic", "Genetic", "Renal Disease", "Adrenal Disease"],
      clinical: ["Asymptomatic", "Headache", "End-organ Damage"],
      diagnosis: ["Blood Pressure Measurement"],
      treatment: ["Lifestyle Modification", "Antihypertensives", "Diuretics"]
    }
  },
  {
    id: "Cardio40",
    name: "Raynaud Phenomenon",
    etiology: ["An exaggerated vasoconstrictive response of digital arteries and arterioles to cold or emotional stress. Primary Raynaud Phenomenon (Raynaud disease) is idiopathic. Secondary Raynaud Phenomenon is associated with an underlying disease, typically an autoimmune condition like scleroderma or SLE, or Buerger disease."],
    pathogenesis: "The mechanism in the primary form is unclear but involves functional hyperreactivity of digital vessels. In the secondary form, the underlying disease causes structural changes in the vessel walls that amplify the vasoconstrictive response.",
    morphology: "Long-standing primary Raynaud disease shows minimal to no structural changes. In secondary Raynaud, the findings are those of the underlying disease. Chronic, severe cases can lead to atrophy of the skin and digits, and rarely, ulceration or ischemic gangrene.",
    clinicalFeatures: "Characterized by sharply demarcated, sequential color changes of the digits (fingers and toes): white (vasoconstriction), then blue (cyanosis), then red (reperfusion). The changes are often accompanied by numbness or pain.",
    diagnosis: "A clinical diagnosis based on the characteristic history. The key is to distinguish primary from secondary forms by screening for underlying autoimmune or vascular diseases (e.g., with an ANA test).",
    treatment: "For primary Raynaud, avoidance of cold and other triggers is key. If pharmacotherapy is needed, dihydropyridine calcium channel blockers (e.g., nifedipine) are first-line. For secondary Raynaud, treatment is directed at the underlying disorder.",
    management: "Patient education on keeping extremities warm.",
    prognosis: "Primary Raynaud is benign and does not cause significant tissue damage. The prognosis of secondary Raynaud depends on the underlying condition.",
    notes: "The classic triphasic color change (white-blue-red) is the hallmark. It is crucial to differentiate benign primary disease from secondary phenomenon, which suggests an underlying systemic illness.",
    filters: {
      etiology: ["Idiopathic", "Cold Exposure", "Scleroderma", "SLE"],
      clinical: ["Triphasic Color Change", "Digital Pain", "Numbness"],
      diagnosis: ["Clinical History", "ANA Test"],
      treatment: ["Cold Avoidance", "Calcium Channel Blockers"]
    }
  },
  {
    id: "Cardio41",
    name: "Varicose Veins",
    etiology: ["Abnormally dilated, tortuous veins produced by prolonged, increased intraluminal pressure and loss of vessel wall support. Most commonly affects the superficial veins of the legs. Risk factors include obesity, pregnancy, and prolonged standing."],
    pathogenesis: "Increased pressure within the superficial leg veins leads to venous dilation and incompetence of the venous valves. This valvular failure allows blood to pool, further increasing pressure and exacerbating the dilation in a vicious cycle.",
    morphology: "Dilated, tortuous, elongated superficial veins. Microscopically, there is variation in the thickness of the vein wall with medial thinning and muscular disorganization.",
    clinicalFeatures: "Often asymptomatic but a cosmetic concern. Can cause stasis, congestion, edema, pain, and thrombosis. Chronic stasis can lead to stasis dermatitis and skin ulcerations, particularly around the medial malleolus.",
    diagnosis: "Clinical diagnosis based on physical examination.",
    treatment: "Conservative management includes leg elevation, exercise, and compression stockings. For more severe or symptomatic cases, procedures like sclerotherapy, laser ablation, or surgical ligation and stripping can be performed.",
    management: "Lifestyle changes to reduce risk factors.",
    prognosis: "Generally a benign condition, but complications like ulceration can cause significant morbidity.",
    notes: "Caused by venous valve incompetence in the superficial leg veins. Stasis dermatitis is a common complication.",
    filters: {
      etiology: ["Venous Valve Incompetence", "Increased Venous Pressure"],
      clinical: ["Dilated Tortuous Veins", "Leg Edema", "Stasis Dermatitis"],
      diagnosis: ["Physical Examination"],
      treatment: ["Compression Stockings", "Sclerotherapy", "Ablation"]
    }
  },
  {
    id: "Cardio42",
    name: "Thrombophlebitis & Deep Vein Thrombosis (DVT)",
    etiology: ["Thrombosis and inflammation within a vein. Thrombophlebitis usually refers to superficial veins, while DVT affects the deep veins of the legs. The major predisposing factors are described by Virchow's Triad: 1) Endothelial injury, 2) Stasis or turbulent blood flow, and 3) Hypercoagulability."],
    pathogenesis: "The interplay of factors from Virchow's triad (e.g., post-surgery immobility causing stasis, underlying cancer causing hypercoagulability) leads to the formation of a thrombus within a deep vein, most commonly in the calf.",
    morphology: "An occlusive thrombus within a deep vein, which elicits an inflammatory response in the vein wall. The thrombus may propagate, resolve, organize and recanalize, or embolize.",
    clinicalFeatures: "DVT can be asymptomatic. When symptomatic, it presents with unilateral leg pain, swelling, warmth, and erythema. Homan's sign (calf pain on dorsiflexion) is an unreliable clinical finding. The most serious complication is pulmonary embolism (PE), which can present with sudden-onset dyspnea, pleuritic chest pain, and tachypnea.",
    diagnosis: "Compression ultrasound is the standard diagnostic test for DVT. D-dimer is a sensitive but non-specific screening test; a negative result makes DVT unlikely in low-risk patients.",
    treatment: "Anticoagulation (e.g., with heparin followed by an oral anticoagulant like warfarin or a DOAC) is the mainstay of treatment to prevent thrombus extension and PE.",
    management: "Prophylaxis with anticoagulants or mechanical compression is used in high-risk situations (e.g., post-operative patients).",
    prognosis: "Good with treatment, but post-thrombotic syndrome (chronic leg swelling and pain) can occur. PE carries a significant risk of mortality.",
    notes: "Virchow's Triad describes the risk factors. The major complication is pulmonary embolism.",
    filters: {
      etiology: ["Virchow's Triad", "Stasis", "Hypercoagulability"],
      clinical: ["Unilateral Leg Swelling", "Calf Pain", "Pulmonary Embolism"],
      diagnosis: ["Compression Ultrasound", "D-dimer"],
      treatment: ["Anticoagulation", "Heparin", "DOACs"]
    }
  },
  // Tumors
  {
    id: "Cardio43",
    name: "Myxoma",
    etiology: ["The most common primary tumor of the adult heart. It is a benign neoplasm of primitive mesenchymal cells."],
    pathogenesis: "Arises from multipotent mesenchymal cells. Most are sporadic, but some are associated with Carney complex, an autosomal dominant syndrome of myxomas, spotty pigmentation, and endocrine overactivity.",
    morphology: "Gross: Typically a single, sessile or pedunculated mass, ranging from 1 to 10 cm. It has a soft, gelatinous, often hemorrhagic and friable surface. About 90% arise in the atria, with the vast majority (~75%) in the left atrium, often at the fossa ovalis. Microscopic: Stellate or globular myxoma cells embedded in an abundant, loose myxoid stroma rich in mucopolysaccharides.",
    clinicalFeatures: "Symptoms are due to 1) Valvular obstruction ('ball-valve' effect), causing syncope or symptoms mimicking mitral stenosis, 2) Embolization of tumor fragments, causing stroke or other systemic infarcts, or 3) Constitutional symptoms (fever, malaise) due to cytokine production.",
    diagnosis: "Echocardiography is the primary diagnostic modality, showing a mobile intracardiac mass.",
    treatment: "Prompt surgical excision is curative and necessary to prevent embolic complications or sudden death from obstruction.",
    management: "Post-operative echocardiography to ensure complete removal.",
    prognosis: "Excellent with complete surgical removal.",
    notes: "Most common primary heart tumor in adults. Usually in the left atrium. Can cause 'ball-valve' obstruction or systemic emboli.",
    filters: {
      etiology: ["Mesenchymal Neoplasm", "Carney Complex"],
      clinical: ["Ball-valve Obstruction", "Syncope", "Systemic Emboli"],
      diagnosis: ["Echocardiography"],
      treatment: ["Surgical Excision"]
    }
  },
  {
    id: "Cardio44",
    name: "Rhabdomyoma",
    etiology: ["The most common primary heart tumor in infants and children. It is a benign hamartoma of cardiac muscle. There is a very strong association with tuberous sclerosis."],
    pathogenesis: "Caused by mutations in the TSC1 or TSC2 tumor suppressor genes, the same genes responsible for tuberous sclerosis. These mutations lead to unregulated cell growth and differentiation.",
    morphology: "Gross: Small, gray-white myocardial masses, often multiple, that protrude into the ventricular chambers. Microscopic: Composed of large, rounded, polygonal cells containing abundant glycogen, separated by strands of cytoplasm extending to the cell membrane ('spider cells').",
    clinicalFeatures: "May be asymptomatic or cause obstruction of a valve or outflow tract, leading to heart failure or arrhythmias. Many are discovered on prenatal ultrasound in a fetus with other signs of tuberous sclerosis.",
    diagnosis: "Echocardiography shows one or more bright, homogeneous masses within the myocardium.",
    treatment: "Most rhabdomyomas spontaneously regress over time and do not require treatment. Surgery is reserved for cases with severe, life-threatening obstruction or intractable arrhythmias.",
    management: "A diagnosis of cardiac rhabdomyoma warrants a full evaluation for tuberous sclerosis.",
    prognosis: "Excellent, as most tumors regress on their own.",
    notes: "Most common heart tumor in children. Strongly associated with tuberous sclerosis. Characterized by 'spider cells' and often regresses spontaneously.",
    filters: {
      etiology: ["Tuberous Sclerosis", "TSC1/TSC2 Mutation"],
      clinical: ["Outflow Obstruction", "Arrhythmias in Infant"],
      diagnosis: ["Echocardiography in Infant", "Spider Cells"],
      treatment: ["Observation", "Surgical Excision (if obstructive)"]
    }
  },
  {
    id: "Cardio45",
    name: "Metastatic Tumors to the Heart",
    etiology: ["Metastases to the heart are much more common than primary cardiac tumors. Virtually any cancer can metastasize to the heart, but the most common primary sources are lung cancer, breast cancer, melanoma, leukemia, and lymphoma."],
    pathogenesis: "Tumors can reach the heart via 1) Retrograde lymphatic extension (especially lung cancer), 2) Hematogenous spread, 3) Direct contiguous invasion (from lung or esophageal cancer), or 4) Intracavitary extension via the vena cava (e.g., renal cell carcinoma).",
    morphology: "Metastases most often involve the pericardium, leading to pericardial effusion, which may be hemorrhagic and can cause cardiac tamponade. Myocardial involvement appears as small, nodular deposits.",
    clinicalFeatures: "Often clinically silent. When symptomatic, the most common presentation is a pericardial effusion and tamponade. Can also cause arrhythmias, heart block, or signs of cardiac compression.",
    diagnosis: "Echocardiography is the initial test, often revealing a pericardial effusion or, less commonly, a discrete mass. Cytology of pericardial fluid obtained via pericardiocentesis can confirm the diagnosis.",
    treatment: "Treatment is palliative and directed at the primary malignancy. Pericardiocentesis or a pericardial window may be performed to relieve tamponade.",
    management: "Systemic chemotherapy or radiation for the underlying cancer.",
    prognosis: "Poor, as cardiac metastasis signifies advanced, widespread malignant disease.",
    notes: "Metastases are the most common tumors involving the heart. Lung cancer is the most frequent primary source. Pericardial effusion is the most common clinical manifestation.",
    filters: {
      etiology: ["Lung Cancer", "Breast Cancer", "Melanoma", "Lymphoma"],
      clinical: ["Pericardial Effusion", "Cardiac Tamponade", "Arrhythmias"],
      diagnosis: ["Echocardiography", "Pericardial Fluid Cytology"],
      treatment: ["Palliative", "Pericardiocentesis", "Chemotherapy"]
    }
  }
 
  ];









package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

// Paediatrics, infectious disease and trauma score definitions, split out of ClinicalScoreLibrary.kt in the v61 Phase 1 remainder (pure move, names and content unchanged).

// ═══════════ Library extension C: paediatrics, infectious disease, trauma ═══════════

// Library extension C: paediatrics, infectious disease, trauma (10 each).

internal val scoresPaedIdTrauma: List<ScoreDef> = listOf(
    // ───────── Paediatrics ─────────
    ScoreDef(
        G_PAED, "Paediatric Glasgow Coma Scale", "Consciousness in infants and children",
        listOf(
            pk("Eye opening", "4 · Spontaneous" to 4, "3 · To voice" to 3, "2 · To pain" to 2, "1 · None" to 1, def = 0),
            pk(
                "Verbal response",
                "5 · Smiles, coos, orientated (≥2 y: orientated)" to 5, "4 · Cries but consolable (≥2 y: confused)" to 4,
                "3 · Persistent irritability (≥2 y: inappropriate words)" to 3, "2 · Restless, agitated (≥2 y: incomprehensible sounds)" to 2, "1 · None" to 1, def = 0
            ),
            pk(
                "Motor response", "6 · Spontaneous or obeys commands" to 6, "5 · Localises pain (infant: withdraws to touch)" to 5, "4 · Withdraws from pain" to 4,
                "3 · Abnormal flexion" to 3, "2 · Extension" to 2, "1 · None" to 1, def = 0
            )
        ),
        "Use the verbal scale that matches the child's age (the label gives both). Sedation and intubation limit assessment.",
        "GCS = eye (1–4) + verbal (1–5) + motor (1–6)."
    ) { v ->
        val t = v.sum()
        val text = if (t >= 13) "Mild impairment (13–15)." else if (t >= 9) "Moderate impairment (9–12): close monitoring." else "Severe impairment (≤8): airway protection and urgent senior care."
        ScoreOutcome("Paediatric GCS ${fmtScore(t)}", text)
    },
    additive(
        G_PAED, "Westley croup score", "Severity of croup",
        listOf(
            pk("Stridor", "None" to 0, "When agitated" to 1, "At rest" to 2),
            pk("Retractions", "None" to 0, "Mild" to 1, "Moderate" to 2, "Severe" to 3),
            pk("Air entry", "Normal" to 0, "Decreased" to 1, "Markedly decreased" to 2),
            pk("Cyanosis", "None" to 0, "With agitation" to 4, "At rest" to 5),
            pk("Level of consciousness", "Normal" to 0, "Disoriented" to 5)
        ),
        "Reassess after treatment. Consider alternative diagnoses (epiglottitis, foreign body, tracheitis).", 17.0,
        interpret = bands(12.0 to "Impending respiratory failure (≥12): nebulised adrenaline, oxygen, steroid, urgent senior and airway review.", 6.0 to "Severe (6–11): steroid plus nebulised adrenaline; admit.", 3.0 to "Moderate (3–5): oral dexamethasone; observe; adrenaline if distress.", -1000.0 to "Mild (0–2): single-dose dexamethasone; home with safety-net advice.")
    ),
    additive(
        G_PAED, "Paediatric Appendicitis Score", "Likelihood of appendicitis in children",
        listOf(
            ck("Pain on cough, percussion or hopping (2)", 2.0), ck("Anorexia"), ck("Fever ≥38 °C"), ck("Nausea or vomiting"),
            ck("Tenderness in the right iliac fossa (2)", 2.0), ck("Migration of pain"), ck("Leukocytosis >10,000/µL"), ck("Neutrophilia (>75%)")
        ),
        "Use with examination and ultrasound; repeated review improves accuracy.", 10.0,
        interpret = bands(7.0 to "High likelihood (≥7): surgical review.", 4.0 to "Equivocal (4–6): observation, ultrasound and repeat examination.", -1000.0 to "Low (≤3): appendicitis unlikely; safety-net and review if worsening.")
    ),
    additive(
        G_PAED, "Silverman-Anderson index", "Neonatal respiratory distress",
        listOf(
            pk("Upper chest movement", "0 · Synchronised with abdomen" to 0, "1 · Lag on inspiration" to 1, "2 · See-saw" to 2),
            pk("Lower chest (intercostal retraction)", "0 · None" to 0, "1 · Just visible" to 1, "2 · Marked" to 2),
            pk("Xiphoid retraction", "0 · None" to 0, "1 · Just visible" to 1, "2 · Marked" to 2),
            pk("Nasal flaring", "0 · None" to 0, "1 · Minimal" to 1, "2 · Marked" to 2),
            pk("Expiratory grunt", "0 · None" to 0, "1 · Heard with stethoscope" to 1, "2 · Heard without stethoscope" to 2)
        ),
        "Reassess often; respond to the trend and to SpO₂.", 10.0,
        interpret = bands(7.0 to "Severe distress (≥7): impending respiratory failure; respiratory support.", 4.0 to "Moderate distress (4–6): oxygen and consider CPAP.", 1.0 to "Mild distress (1–3): close observation.", -1000.0 to "No respiratory distress (0).")
    ),
    rule(
        G_PAED, "Rochester criteria", "Low-risk febrile infant (≤60 days)",
        listOf(
            ck("Appears generally well"), ck("Previously healthy (term, no perinatal antibiotics, no chronic illness)"), ck("No focal skin, soft-tissue, bone, joint or ear infection"),
            ck("WBC 5,000–15,000/µL"), ck("Absolute band count ≤1,500/µL"), ck("Urinalysis ≤10 WBC/hpf and no bacteria"), ck("Stool ≤5 WBC/hpf (if diarrhoea)")
        ),
        "Younger infants (<28 days) are generally managed with a full sepsis work-up. Follow your local febrile infant pathway.",
        "Low risk only if all seven criteria are met."
    ) { v ->
        if (v.sum() == 7.0) ScoreOutcome("Low risk", "All criteria met: negative predictive value about 98–99% for serious bacterial infection; close follow-up or observation per local policy.")
        else ScoreOutcome("Not low risk", "At least one criterion is not met: full sepsis evaluation, empiric antibiotics and admission per local pathway.")
    },
    classify(
        G_PAED, "Kramer jaundice zones", "Visual estimate of neonatal bilirubin", "Extent of jaundice",
        listOf(
            Triple("Zone 1 · Head and neck", 1, "Roughly 4–8 mg/dL (70–140 µmol/L)."),
            Triple("Zone 2 · Down to the umbilicus", 2, "Roughly 5–12 mg/dL (85–205 µmol/L)."),
            Triple("Zone 3 · Down to the knees", 3, "Roughly 8–16 mg/dL (135–275 µmol/L)."),
            Triple("Zone 4 · Down to the ankles and wrists", 4, "Roughly 10–18 mg/dL (170–305 µmol/L)."),
            Triple("Zone 5 · Palms and soles", 5, "Above about 15 mg/dL (>255 µmol/L).")
        ),
        "Visual assessment is unreliable. Always measure transcutaneous or serum bilirubin and plot on the age-in-hours nomogram."
    ),
    additive(
        G_PAED, "PRAM score", "Paediatric Respiratory Assessment Measure (asthma)",
        listOf(
            pk("Suprasternal retraction", "Absent" to 0, "Present" to 2), pk("Scalene muscle contraction", "Absent" to 0, "Present" to 2),
            pk("Air entry", "Normal" to 0, "Decreased at the bases" to 1, "Decreased at apex and bases" to 2, "Minimal or absent" to 3),
            pk("Wheezing", "Absent" to 0, "Expiratory only" to 1, "Inspiratory and expiratory" to 2, "Audible without stethoscope or silent chest" to 3),
            pk("Oxygen saturation", "≥95%" to 0, "92–94%" to 1, "<92%" to 2)
        ),
        "Reassess after each treatment step.", 12.0,
        interpret = bands(8.0 to "Severe (8–12): back-to-back bronchodilators, steroid, consider magnesium and ICU review.", 4.0 to "Moderate (4–7): bronchodilator and steroid; reassess.", -1000.0 to "Mild (0–3): bronchodilator; consider discharge if improved.")
    ),
    additive(
        G_PAED, "Clinical Dehydration Scale", "Dehydration in children with gastroenteritis",
        listOf(
            pk("General appearance", "Normal" to 0, "Thirsty, restless or lethargic but irritable when touched" to 1, "Drowsy, limp, cold or sweaty" to 2),
            pk("Eyes", "Normal" to 0, "Slightly sunken" to 1, "Very sunken" to 2),
            pk("Mucous membranes (tongue)", "Moist" to 0, "Sticky" to 1, "Dry" to 2),
            pk("Tears", "Present" to 0, "Decreased" to 1, "Absent" to 2)
        ),
        "Validated for ages 1 month to 5 years. Weigh the child and review fluid losses.", 8.0,
        interpret = bands(5.0 to "Moderate to severe dehydration (5–8): IV or nasogastric rehydration; consider admission.", 1.0 to "Some dehydration (1–4): oral rehydration solution with small frequent volumes.", -1000.0 to "No dehydration (0).")
    ),
    rule(
        G_PAED, "Kawasaki disease criteria", "Diagnostic criteria (AHA)",
        listOf(
            ck("Fever for ≥5 days"), ck("Bilateral non-purulent conjunctival injection"), ck("Oral changes (red cracked lips, strawberry tongue, erythema)"),
            ck("Polymorphous rash"), ck("Cervical lymphadenopathy ≥1.5 cm (usually unilateral)"), ck("Extremity changes (erythema, oedema, periungual desquamation)")
        ),
        "Incomplete forms are common in infants; use laboratory criteria and echocardiography.",
        "Complete Kawasaki = fever ≥5 days plus at least 4 of the 5 principal features."
    ) { v ->
        val fever = v[0] == 1.0
        val features = v.drop(1).sum()
        when {
            fever && features >= 4 -> ScoreOutcome("Complete Kawasaki disease", "Treat promptly: IVIG and aspirin per protocol; echocardiography; cardiology follow-up.")
            fever && features >= 2 -> ScoreOutcome("Possible incomplete Kawasaki", "Check CRP, ESR, albumin, ALT, WBC, platelets, urinalysis and echocardiogram; treat if criteria are met.")
            else -> ScoreOutcome("Criteria not met", "Consider other febrile illnesses; review if fever persists or features evolve.")
        }
    },
    classify(
        G_PAED, "Tanner stage (breast / genital)", "Pubertal development", "Stage",
        listOf(
            Triple("Stage 1 · Prepubertal", 1, "No breast tissue or testicular enlargement."),
            Triple("Stage 2 · Early puberty", 2, "Breast bud, or testicular enlargement and scrotal change. Girls about 8–13 years, boys about 9–14."),
            Triple("Stage 3 · Mid puberty", 3, "Further breast enlargement, or penile lengthening with testicular growth."),
            Triple("Stage 4 · Late puberty", 4, "Areolar mound (girls), or penile broadening and darker scrotum (boys)."),
            Triple("Stage 5 · Adult", 5, "Adult breast contour, or adult genitalia.")
        ),
        "Puberty before 8 years (girls) or 9 years (boys) is precocious; absence by 13 (girls) or 14 (boys) is delayed."
    ),

    // ───────── Infectious disease ─────────
    rule(
        G_ID, "IDSA/ATS severe CAP criteria", "Need for ICU admission in community-acquired pneumonia",
        listOf(
            ck("Major: septic shock requiring vasopressors"), ck("Major: respiratory failure requiring mechanical ventilation"),
            ck("Minor: respiratory rate ≥30/min"), ck("Minor: PaO₂/FiO₂ ≤250"), ck("Minor: multilobar infiltrates"), ck("Minor: confusion or disorientation"),
            ck("Minor: uraemia (BUN ≥20 mg/dL)"), ck("Minor: leukopenia (WBC <4,000/µL)"), ck("Minor: thrombocytopenia (<100,000/µL)"),
            ck("Minor: hypothermia (<36 °C)"), ck("Minor: hypotension needing aggressive fluid resuscitation")
        ),
        "Use with CURB-65 or PSI and clinical judgement.",
        "Severe CAP if at least 1 major criterion or at least 3 minor criteria."
    ) { v ->
        val major = v.take(2).sum()
        val minor = v.drop(2).sum()
        if (major >= 1 || minor >= 3) ScoreOutcome("Severe CAP", "Criteria met (${fmtScore(major)} major, ${fmtScore(minor)} minor): ICU or high-dependency admission; early broad antibiotics per local guideline.")
        else ScoreOutcome("Does not meet severe CAP criteria", "${fmtScore(minor)} minor criteria. Use CURB-65 / PSI and clinical judgement for the care setting.")
    },
    rule(
        G_ID, "Modified Duke criteria", "Infective endocarditis diagnosis",
        listOf(
            ck("Major: typical organisms in two separate blood cultures (or persistently positive)"), ck("Major: evidence of endocardial involvement (echo vegetation, abscess, new regurgitation)"),
            ck("Minor: predisposing heart condition or injection drug use"), ck("Minor: fever ≥38.0 °C"), ck("Minor: vascular phenomena (emboli, mycotic aneurysm, Janeway lesions)"),
            ck("Minor: immunological phenomena (glomerulonephritis, Osler nodes, Roth spots, rheumatoid factor)"), ck("Minor: microbiological evidence not meeting a major criterion")
        ),
        "The 2023 Duke-ISCVID criteria add items (e.g. new imaging and surgical findings). Use cardiology and ID input.",
        "Definite: 2 major, or 1 major + 3 minor, or 5 minor. Possible: 1 major + 1 minor, or 3 minor."
    ) { v ->
        val major = v.take(2).sum()
        val minor = v.drop(2).sum()
        when {
            major >= 2 || (major == 1.0 && minor >= 3) || minor >= 5 -> ScoreOutcome("Definite endocarditis", "Duke criteria met (${fmtScore(major)} major, ${fmtScore(minor)} minor): admit; targeted IV antibiotics and cardiac surgery review.")
            (major == 1.0 && minor >= 1) || minor >= 3 -> ScoreOutcome("Possible endocarditis", "Further imaging (TOE, PET-CT) and repeat cultures; treat empirically if clinically suspected.")
            else -> ScoreOutcome("Endocarditis rejected / unlikely", "Criteria not met; consider alternative diagnoses and repeat if suspicion persists.")
        }
    },
    additive(
        G_ID, "FeverPAIN", "Streptococcal sore throat",
        listOf(ck("Fever in the last 24 h"), ck("Purulence (pharyngeal or tonsillar exudate)"), ck("Attend rapidly (≤3 days)"), ck("Severely inflamed tonsils"), ck("No cough or coryza")),
        "Follow local guidance. Seek urgent review for quinsy, airway concern or systemic illness.", 5.0,
        interpret = bands(4.0 to "4–5: about 62–65% likelihood of streptococcus; immediate antibiotic or short delayed prescription.", 2.0 to "2–3: about 34–40%; consider delayed antibiotic prescription.", -1000.0 to "0–1: about 13–18%; antibiotics not needed.")
    ),
    additive(
        G_ID, "Bacterial Meningitis Score", "Children with CSF pleocytosis (2 months–19 years)",
        listOf(ck("CSF Gram stain positive"), ck("CSF absolute neutrophil count ≥1,000/µL"), ck("CSF protein ≥80 mg/dL"), ck("Peripheral blood ANC ≥10,000/µL"), ck("Seizure at or before presentation")),
        "Not for antibiotic-pretreated children, ill-appearing children, or immunocompromised patients.", 5.0,
        interpret = bands(1.0 to "Score ≥1: not very low risk; treat as bacterial meningitis until proven otherwise.", -1000.0 to "Score 0: very low risk of bacterial meningitis (negative predictive value about 98–99%).")
    ),
    ScoreDef(
        G_ID, "MASCC risk index", "Febrile neutropenia: low-risk patients",
        listOf(
            pk("Burden of illness", "No or mild symptoms (5)" to 5, "Moderate symptoms (3)" to 3, "Severe symptoms (0)" to 0, def = 0),
            ck("No hypotension (SBP >90 mmHg) (5)", 5.0), ck("No COPD (4)", 4.0), ck("Solid tumour, or haematological malignancy with no prior fungal infection (4)", 4.0),
            ck("No dehydration requiring IV fluids (3)", 3.0), ck("Outpatient at onset of fever (3)", 3.0), ck("Age <60 years (2)", 2.0)
        ),
        "Tick each favourable feature that applies. Use with local febrile neutropenia policy; low risk still needs close follow-up.",
        "Score = burden of illness points + points for each favourable feature (maximum 26)."
    ) { v ->
        val t = v.sum()
        val text = if (t >= 21) "Low risk (≥21): outpatient or early-discharge oral antibiotic therapy may be considered." else "High risk (<21): inpatient IV broad-spectrum antibiotics."
        ScoreOutcome("MASCC ${fmtScore(t)} / 26", text)
    },
    rule(
        G_ID, "C. difficile severity (IDSA/SHEA)", "Severity of Clostridioides difficile infection",
        listOf(ck("WBC ≥15,000/µL"), ck("Serum creatinine >1.5 mg/dL (133 µmol/L)"), ck("Hypotension or shock"), ck("Ileus"), ck("Megacolon")),
        "Review local antimicrobial guideline; stop unnecessary antibiotics and review PPI.",
        "Fulminant if hypotension/shock, ileus or megacolon; severe if WBC ≥15,000 or creatinine >1.5 mg/dL; otherwise non-severe."
    ) { v ->
        when {
            v[2] + v[3] + v[4] >= 1 -> ScoreOutcome("Fulminant C. difficile", "Oral vancomycin high dose (± IV metronidazole; rectal vancomycin if ileus), surgical and ICU review.")
            v[0] + v[1] >= 1 -> ScoreOutcome("Severe C. difficile", "Oral vancomycin or fidaxomicin (10 days); monitor closely.")
            else -> ScoreOutcome("Non-severe C. difficile", "Oral vancomycin or fidaxomicin per guideline; review progress at 48–72 hours.")
        }
    },
    additive(
        G_ID, "Kocher criteria", "Septic arthritis of the hip in children",
        listOf(ck("Non-weight-bearing on the affected side"), ck("ESR >40 mm/h"), ck("Fever >38.5 °C"), ck("WBC >12,000/µL")),
        "Validated for hip joint; local prevalence changes predictive values. Consider ultrasound and aspiration when suspicion is high.", 4.0
    ) { t ->
        val p = listOf(0.2, 3.0, 40.0, 93.1, 99.6)[t.toInt().coerceIn(0, 4)]
        "Predicted probability of septic arthritis about ${fmtScore(p)}%. Score ≥2 warrants urgent orthopaedic review."
    },
    classify(
        G_ID, "Eron classification", "Cellulitis severity and setting of care", "Clinical picture",
        listOf(
            Triple("Class I · No systemic toxicity, no comorbidity", 1, "Oral antibiotics, outpatient management."),
            Triple("Class II · Systemic illness or comorbidity", 2, "Comorbidity (diabetes, obesity, venous insufficiency): oral or outpatient IV antibiotics; consider observation."),
            Triple("Class III · Significant toxicity or unstable comorbidity", 3, "Admit for IV antibiotics; limb-threatening infection is possible."),
            Triple("Class IV · Sepsis or life-threatening infection", 4, "Sepsis syndrome, necrotising fasciitis concern: ICU, resuscitation, urgent surgical review.")
        ),
        "Reassess at 48 hours; consider abscess, necrotising infection and deep venous thrombosis if not improving."
    ),
    classify(
        G_ID, "IWGDF/IDSA diabetic foot infection", "Severity of diabetic foot infection", "Findings",
        listOf(
            Triple("Uninfected · No purulence or inflammation", 1, "No antibiotics; manage the ulcer, offloading and vascular status."),
            Triple("Mild · ≥2 inflammation signs, erythema ≤2 cm, skin only", 2, "Oral antibiotics targeted to staphylococci and streptococci; outpatient care."),
            Triple("Moderate · Erythema >2 cm or deeper structures, no SIRS", 3, "Consider osteomyelitis, abscess; imaging, debridement and broader antibiotics."),
            Triple("Severe · Infection with ≥2 SIRS criteria", 4, "Admit, IV broad antibiotics, urgent surgical review and vascular assessment.")
        ),
        "Always check for peripheral arterial disease and osteomyelitis (probe-to-bone, MRI)."
    ),
    rule(
        G_ID, "WHO dengue classification (2009)", "Dengue severity",
        listOf(
            ck("Warning: abdominal pain or tenderness"), ck("Warning: persistent vomiting"), ck("Warning: clinical fluid accumulation"), ck("Warning: mucosal bleeding"),
            ck("Warning: lethargy or restlessness"), ck("Warning: liver enlargement >2 cm"), ck("Warning: rising haematocrit with rapidly falling platelets"),
            ck("Severe: plasma leakage causing shock or respiratory distress"), ck("Severe: severe bleeding"), ck("Severe: severe organ involvement (AST/ALT ≥1000, CNS, heart)")
        ),
        "Look for dengue in travellers with fever. Fluid management is the cornerstone; avoid NSAIDs.",
        "Severe if any severe sign; with warning signs if any warning sign; otherwise without warning signs."
    ) { v ->
        val warning = v.take(7).sum()
        val severe = v.drop(7).sum()
        when {
            severe >= 1 -> ScoreOutcome("Severe dengue", "Emergency care: intravenous fluids, close monitoring, ICU/HDU, and blood products if major bleeding.")
            warning >= 1 -> ScoreOutcome("Dengue with warning signs", "Admit for observation and IV fluids; monitor haematocrit and platelets.")
            else -> ScoreOutcome("Dengue without warning signs", "Oral hydration, paracetamol, daily review with a clear return plan.")
        }
    },

    // ───────── Trauma ─────────
    rule(
        G_TRAUMA, "NEXUS C-spine criteria", "Cervical spine imaging decision",
        listOf(ck("Posterior midline cervical tenderness"), ck("Focal neurological deficit"), ck("Altered level of alertness"), ck("Evidence of intoxication"), ck("Painful distracting injury")),
        "Not for children under 1 year or penetrating trauma; use with clinical judgement.",
        "Low risk only if all five criteria are absent."
    ) { v ->
        if (v.sum() == 0.0) ScoreOutcome("Low risk", "All NEXUS criteria absent: cervical spine imaging is not required (sensitivity about 99%).")
        else ScoreOutcome("Imaging indicated", "At least one NEXUS criterion present: image the cervical spine (CT) and keep immobilised until cleared.")
    },
    rule(
        G_TRAUMA, "Canadian C-spine rule", "Cervical spine imaging in alert, stable trauma patients",
        listOf(
            ck("High risk: age ≥65 years"), ck("High risk: dangerous mechanism (fall ≥1 m or 5 stairs, axial load, high-speed or rollover MVC, ejection, bicycle collision)"),
            ck("High risk: paraesthesias in the extremities"),
            ck("Low risk factor present (simple rear-end MVC, sitting in ED, ambulatory, delayed neck pain onset, no midline tenderness)"),
            ck("Able to actively rotate neck 45° to the left and right")
        ),
        "For alert (GCS 15), stable patients aged ≥16 with neck pain. Not for penetrating injury or known vertebral disease.",
        "Image if any high-risk factor; otherwise image if no low-risk factor is present or if the patient cannot rotate the neck 45° each way."
    ) { v ->
        val high = v[0] + v[1] + v[2] >= 1
        when {
            high -> ScoreOutcome("Radiography indicated", "A high-risk factor is present: image the cervical spine.")
            v[3] == 0.0 -> ScoreOutcome("Radiography indicated", "No low-risk factor allowing safe range-of-motion assessment: image the cervical spine.")
            v[4] == 0.0 -> ScoreOutcome("Radiography indicated", "Unable to rotate the neck 45° both ways: image the cervical spine.")
            else -> ScoreOutcome("No imaging required", "Low risk with full rotation: the cervical spine can be cleared clinically.")
        }
    },
    rule(
        G_TRAUMA, "Canadian CT head rule", "CT in minor head injury (GCS 13–15)",
        listOf(
            ck("High risk: GCS <15 at 2 hours after injury"), ck("High risk: suspected open or depressed skull fracture"), ck("High risk: sign of basal skull fracture"),
            ck("High risk: vomiting ≥2 episodes"), ck("High risk: age ≥65 years"),
            ck("Medium risk: amnesia before impact ≥30 minutes"), ck("Medium risk: dangerous mechanism (pedestrian struck, ejected, fall >1 m or 5 stairs)")
        ),
        "For witnessed loss of consciousness, amnesia or disorientation with GCS 13–15. Not for anticoagulated patients, seizures or age <16.",
        "High risk: any of the first five. Medium risk: either of the last two."
    ) { v ->
        val high = v.take(5).sum()
        val medium = v.drop(5).sum()
        when {
            high >= 1 -> ScoreOutcome("High risk of neurosurgical intervention", "CT head is indicated.")
            medium >= 1 -> ScoreOutcome("Medium risk of brain injury on CT", "CT head is indicated.")
            else -> ScoreOutcome("Low risk", "CT head not required by this rule; give head-injury advice and safety-net.")
        }
    },
    classify(
        G_TRAUMA, "ATLS haemorrhage class", "Estimated blood loss and physiological response", "Findings",
        listOf(
            Triple("Class I · <15% (<750 mL)", 1, "Heart rate normal, BP normal, RR 14–20. Minimal effect; observe."),
            Triple("Class II · 15–30% (750–1500 mL)", 2, "HR 100–120, BP normal, narrowed pulse pressure, RR 20–30. Crystalloid; may need blood."),
            Triple("Class III · 30–40% (1500–2000 mL)", 3, "HR 120–140, low BP, RR 30–40, confusion. Blood products and surgical control."),
            Triple("Class IV · >40% (>2000 mL)", 4, "HR >140, markedly low BP, lethargy. Immediate massive transfusion and haemorrhage control.")
        ),
        "Estimates assume a 70 kg adult; older adults and those on beta-blockers may not mount a tachycardia."
    ),
    additive(
        G_TRAUMA, "Paediatric Trauma Score", "Injury severity in children",
        listOf(
            pk("Size", ">20 kg" to 2, "10–20 kg" to 1, "<10 kg" to -1, def = 0),
            pk("Airway", "Normal" to 2, "Maintainable" to 1, "Unmaintainable (intubated)" to -1, def = 0),
            pk("Systolic BP", ">90 mmHg" to 2, "50–90 mmHg" to 1, "<50 mmHg" to -1, def = 0),
            pk("Central nervous system", "Awake" to 2, "Obtunded or any loss of consciousness" to 1, "Coma or decerebrate" to -1, def = 0),
            pk("Open wound", "None" to 2, "Minor" to 1, "Major or penetrating" to -1, def = 0),
            pk("Skeletal", "None" to 2, "Closed fracture" to 1, "Open or multiple fractures" to -1, def = 0)
        ),
        "Do not delay resuscitation or transfer to calculate the score.", 12.0,
        interpret = bands(9.0 to "Score 9–12: low risk of mortality; manage at an appropriate paediatric facility.", 1.0 to "Score ≤8 (1–8): consider paediatric trauma centre; higher risk of morbidity.", -1000.0 to "Score ≤0: very high mortality risk; trauma-centre care.")
    ),
    rule(
        G_TRAUMA, "Injury Severity Score", "Anatomical severity from AIS regional scores",
        listOf(
            pk("Head and neck (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("Face (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("Chest (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("Abdomen / pelvic contents (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("Extremities / pelvic girdle (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("External (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6)
        ),
        "Needs AIS coding of each injury (worst per region). Calculated after assessment, not at triage.",
        "ISS = sum of the squares of the three highest AIS region scores; any AIS 6 sets ISS to 75."
    ) { v ->
        val iss = if (v.any { it == 6.0 }) 75.0 else v.sortedDescending().take(3).sumOf { it * it }
        val text = when {
            iss >= 75 -> "ISS 75: injury judged unsurvivable by AIS 6."
            iss >= 25 -> "Very severe / critical (≥25): high mortality; trauma-centre care."
            iss > 15 -> "Major trauma (16–24)."
            iss >= 9 -> "Moderate (9–15)."
            else -> "Minor (1–8)."
        }
        ScoreOutcome("ISS ${fmtScore(iss)}", text)
    },
    rule(
        G_TRAUMA, "Ottawa ankle and foot rules", "Radiography after ankle or midfoot injury",
        listOf(
            ck("Pain in the malleolar zone"), ck("Bone tenderness at the posterior edge or tip of the lateral malleolus"), ck("Bone tenderness at the posterior edge or tip of the medial malleolus"),
            ck("Pain in the midfoot zone"), ck("Bone tenderness at the base of the 5th metatarsal"), ck("Bone tenderness at the navicular"),
            ck("Unable to bear weight for four steps (immediately and in the ED)")
        ),
        "Not for age <18 (modified rules), intoxication, multiple injuries or reduced sensation.",
        "Ankle series if malleolar pain plus lateral/medial malleolus tenderness or inability to bear weight. Foot series if midfoot pain plus 5th metatarsal/navicular tenderness or inability to bear weight."
    ) { v ->
        val ankle = v[0] == 1.0 && (v[1] == 1.0 || v[2] == 1.0 || v[6] == 1.0)
        val foot = v[3] == 1.0 && (v[4] == 1.0 || v[5] == 1.0 || v[6] == 1.0)
        when {
            ankle && foot -> ScoreOutcome("Ankle and foot radiographs indicated", "Both rules are positive.")
            ankle -> ScoreOutcome("Ankle radiographs indicated", "The ankle rule is positive.")
            foot -> ScoreOutcome("Foot radiographs indicated", "The midfoot rule is positive.")
            else -> ScoreOutcome("Radiographs not required", "Fracture is unlikely (sensitivity near 100%); give advice and follow-up.")
        }
    },
    rule(
        G_TRAUMA, "Ottawa knee rule", "Radiography after acute knee injury",
        listOf(ck("Age ≥55 years"), ck("Isolated tenderness of the patella"), ck("Tenderness at the head of the fibula"), ck("Unable to flex the knee to 90°"), ck("Unable to bear weight for four steps (immediately and in the ED)")),
        "Not for age <18, isolated skin injury or altered sensorium.",
        "Radiograph if any one criterion is present."
    ) { v ->
        if (v.sum() >= 1) ScoreOutcome("Knee radiograph indicated", "At least one Ottawa knee criterion present.")
        else ScoreOutcome("Radiograph not required", "No criteria present: fracture very unlikely (sensitivity near 100%).")
    },
    rule(
        G_TRAUMA, "ABC score", "Assessment of Blood Consumption: massive transfusion prediction",
        listOf(ck("Penetrating mechanism"), ck("Systolic BP ≤90 mmHg in the ED"), ck("Heart rate ≥120/min in the ED"), ck("Positive FAST")),
        "Use alongside clinical judgement and local massive transfusion protocol triggers.",
        "Score = number of positive items (0–4); ≥2 predicts massive transfusion."
    ) { v ->
        val t = v.sum()
        if (t >= 2) ScoreOutcome("ABC ${fmtScore(t)} / 4", "Score ≥2: massive transfusion likely. Activate the massive transfusion protocol and plan haemorrhage control.")
        else ScoreOutcome("ABC ${fmtScore(t)} / 4", "Score <2: massive transfusion less likely; reassess frequently.")
    },
    classify(
        G_TRAUMA, "ASIA impairment scale", "Spinal cord injury completeness", "Grade",
        listOf(
            Triple("A · Complete", 1, "No sensory or motor function preserved in the sacral segments S4–S5."),
            Triple("B · Sensory incomplete", 2, "Sensory but not motor function preserved below the neurological level, including S4–S5."),
            Triple("C · Motor incomplete", 3, "Motor function preserved below the level; more than half of key muscles below the level have a grade <3."),
            Triple("D · Motor incomplete", 4, "Motor function preserved; at least half of key muscles below the level have a grade ≥3."),
            Triple("E · Normal", 5, "Sensory and motor function normal.")
        ),
        "Complete the full ISNCSCI examination to define the neurological level and grade."
    )
)


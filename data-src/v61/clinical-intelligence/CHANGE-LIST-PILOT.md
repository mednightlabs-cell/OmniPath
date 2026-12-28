# Change list: pilot graphs, this pass vs the files sent with seq1055-1057

Generated from the file diffs. The "Why" lines are my notes on each edit, not part of the diff. Amounts of drug or fluid are shown as [dose omitted].
Changed items: 149. New items: 17. No item was removed. The next five graphs are unchanged.

## acute-appendicitis: 27 changed, 5 added
old sha256 547817419596a1c80cae27c650133452402dfa6be46b973850de1dfacccf9e0d
new sha256 c2048b23548cfba9f72817ee9de8913aad8e630a77d4cc23e9ef058b57b18498

Gap list rewritten (full new list is in the JSON and CONFLICTS-AND-GAPS.md).

### acute-appendicitis:44 (new)
Why: closes a declared gap. Antibiotics around appendicectomy
- explanation: A single preoperative dose of a broad-spectrum antibiotic is recommended, with none afterwards for uncomplicated appendicitis. For complicated disease with adequate source control, do not go beyond 3 to 5 days after surgery.
- evidence: "Recommendation 7.1 We recommend a single preoperative dose of broad-spectrum antibiotics in patients with acute appendicitis undergoing appendectomy." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence: "We recommend against postoperative antibiotics for patients with uncomplicated appendicitis [QoE: High; Strength of recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence: "Recommendation 7.2 We recommend against prolonging antibiotics longer than 3–5 days postoperatively in case of complicated appendicitis with adequate source-control [QoE: High; Strength of recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- locators: WSES2020: Recommendation 7.1; WSES2020: Recommendation 7.2

### acute-appendicitis:42 (new)
Why: closes a declared gap. Periappendicular abscess
- explanation: Where laparoscopic expertise is not available, WSES suggests antibiotics with percutaneous drainage if available. Where advanced laparoscopic expertise is available, it suggests laparoscopy for phlegmon or abscess, with a low threshold to convert.
- evidence: "Recommendation 6.1 We suggest non-operative management with antibiotics and—if available—percutaneous drainage for complicated appendicitis with periappendicular abscess, in settings where laparoscopic expertise is not available [QoE: Moderate; Strength of recommendation: Weak; 2B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence: "Recommendation 6.2 We suggest the laparoscopic approach as treatment of choice for patients with complicated appendicitis with phlegmon or abscess where advanced laparoscopic expertise is available, with a low threshold for conversion." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- locators: WSES2020: Recommendation 6.1; WSES2020: Recommendation 6.2

### acute-appendicitis:43 (new)
Why: closes a declared gap. Interval appendicectomy
- explanation: WSES recommends against routine interval appendicectomy after non-operative treatment of complicated appendicitis in adults under 40 and in children; operate if symptoms recur.
- evidence: "Recommendation 6.3 We recommend against routine interval appendectomy after NOM for complicated appendicitis in young adults (< 40 years old) and children." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence: "Interval appendectomy is recommended for those patients with recurrent symptoms [QoE: Moderate; Strength of recommendation: Strong; 1B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- locators: WSES2020: Recommendation 6.3

### acute-appendicitis:46 (new)
Why: closes a declared gap. Nil by mouth and intravenous fluid
- explanation: Keep the patient nil by mouth and give intravenous crystalloid fluid while the diagnosis is being worked out.
- evidence: "The patient must be kept nil per os (NPO) in the emergency department and hydrated intravenously with crystalloid fluid." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence: "While the patient is undergoing investigation, intravenous access should be contained and fluids administered; the patient should be kept NPO until a definitive diagnosis is made." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- locators: spAPP: History and Physical; spAPP: Enhancing Healthcare Team Outcomes

### acute-appendicitis:45 (new)
Why: closes a declared gap. Histology and follow-up of treated patients aged 40 or over
- explanation: Send every removed appendix for histopathology. In people aged 40 or over treated without surgery, WSES suggests colonoscopy and an interval full-dose contrast CT.
- evidence: "Recommendation 5.1 We recommend routine histopathology after appendectomy [QoE: Moderate; Strength of recommendation: Strong; 1B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence: "Recommendation 6.4 We suggest both colonic screening with colonoscopy and interval full-dose contrast-enhanced CT scan for patients with appendicitis treated non-operatively if ≥ 40 years old [QoE: Low; Strength of recommendation: Weak; 2C]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- locators: WSES2020: Recommendation 5.1; WSES2020: Recommendation 6.4

### acute-appendicitis:01
Why: Added saved source sentences; text unchanged.
- evidence added: "Appendicitis is primarily caused by obstruction of the appendiceal lumen leading to inflammation." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "Regardless of its cause, appendiceal luminal obstruction causes a rise in both intraluminal and intramural pressure." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "As lymphatic and vascular compromise continues to progress, the wall of the appendix undergoes ischemia and necrosis." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "In addition, bacterial overgrowth occurs within the obstructed appendix, initially dominated by aerobic organisms during the early stages of appendicitis and later transitioning to a mixture of aerobic and anaerobic bacteria as the disease progresses." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "Once significant inflammation and necrosis develop, the appendix becomes susceptible to perforation, which can form a localized abscess." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- source locator removed: spPAPP: Etiology
- source locator added: spAPP: Pathophysiology

### acute-appendicitis:02
Why: Tied to adults and to the uncomplicated case the source describes.
- evidence added: "The obstruction can be due to various factors such as appendicoliths, appendiceal tumors, intestinal parasites, or hypertrophied lymphatic tissues." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "In adults, acute appendicitis is commonly attributed to various causes, including infections, fecaliths, or tumors." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "Recommendation 2.1.1 We recommend discussing NOM with antibiotics as a safe alternative to surgery in selected patients with uncomplicated acute appendicitis and absence of appendicolith, advising of the possibility of failure and misdiagnosing complicated appendicitis [QoE: High; Strength of Recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- explanation before: A common obstructing agent. It also matters for treatment: non-operative management is less suitable when one is present.
- explanation after: A common cause of obstruction in adults. It matters for treatment: WSES recommends discussing antibiotics instead of surgery when the disease is uncomplicated and there is no appendicolith.

### acute-appendicitis:03
Why: Added saved source sentences; text unchanged.
- evidence added: "Appendicitis most commonly results from obstruction of the appendiceal lumen, which may be caused by lymphoid hyperplasia, fecaliths, foreign bodies, or, less commonly, tumors.[4][5] The appendix contains abundant lymphoid tissue in the mucosa and submucosa, especially in children and adolescents, making it particularly susceptible to lymphoid hyperplasia." (https://www.ncbi.nlm.nih.gov/books/NBK441864/)

### acute-appendicitis:04
Why: Added a saved sentence for a listed source.
- evidence added: "Appendicitis most commonly results from obstruction of the appendiceal lumen, which may be caused by lymphoid hyperplasia, fecaliths, foreign bodies, or, less commonly, tumors.[4][5] The appendix contains abundant lymphoid tissue in the mucosa and submucosa, especially in children and adolescents, making it particularly susceptible to lymphoid hyperplasia." (https://www.ncbi.nlm.nih.gov/books/NBK441864/)

### acute-appendicitis:05
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "The primary symptom of acute appendicitis typically begins as a diffuse or periumbilical abdominal pain that eventually becomes localized to the right lower quadrant." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "Patients may experience pain that awakens them from sleep or intensifies when walking or coughing." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- explanation before: Vague periumbilical or epigastric pain first (visceral), then right lower quadrant pain once the parietal peritoneum is irritated. Worse on walking or coughing.
- explanation after: Pain typically begins as diffuse or periumbilical and later localises to the right lower quadrant. It may intensify on walking or coughing.

### acute-appendicitis:06
Why: Added saved source sentences; text unchanged.
- evidence added: "Abdominal pain often precedes vomiting and may be accompanied by anorexia and fever." (https://www.ncbi.nlm.nih.gov/books/NBK441864/)
- evidence added: "Alongside abdominal pain, individuals may also present with anorexia, nausea with or without vomiting, diarrhea, malaise, and urinary frequency or urgency." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)

### acute-appendicitis:10
Why: Added a saved sentence for a listed source.
- evidence added: "The differential diagnosis of acute appendicitis includes but is not limited to Crohn ileitis, mesenteric adenitis, complicated cecal diverticulum, mittelschmerz, salpingitis, ruptured ovarian cyst, ectopic pregnancy, tubo-ovarian abscess, musculoskeletal disorders, endometriosis, pelvic inflammatory disease, gastroenteritis, right-sided colitis, renal colic, kidney stones, irritable bowel disease, testicular torsion, ovarian torsion, round ligament syndrome, and epididymitis." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)

### acute-appendicitis:12
Why: Added a saved sentence for a listed source.
- evidence added: "The differential diagnosis of acute appendicitis includes but is not limited to Crohn ileitis, mesenteric adenitis, complicated cecal diverticulum, mittelschmerz, salpingitis, ruptured ovarian cyst, ectopic pregnancy, tubo-ovarian abscess, musculoskeletal disorders, endometriosis, pelvic inflammatory disease, gastroenteritis, right-sided colitis, renal colic, kidney stones, irritable bowel disease, testicular torsion, ovarian torsion, round ligament syndrome, and epididymitis." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- source locator removed: spAPP: History and Physical
- source locator added: spAPP: Differential Diagnosis

### acute-appendicitis:41
Why: Added a saved sentence for a listed source.
- evidence added: "The differential diagnosis of acute appendicitis includes but is not limited to Crohn ileitis, mesenteric adenitis, complicated cecal diverticulum, mittelschmerz, salpingitis, ruptured ovarian cyst, ectopic pregnancy, tubo-ovarian abscess, musculoskeletal disorders, endometriosis, pelvic inflammatory disease, gastroenteritis, right-sided colitis, renal colic, kidney stones, irritable bowel disease, testicular torsion, ovarian torsion, round ligament syndrome, and epididymitis." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)

### acute-appendicitis:17
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Diagnosis basis: no single finding diagnoses appendicitis. Probability is built from history, examination, blood markers and a score, then imaging where needed. In children WSES recommends routine blood tests.
- diagnosis_basis after: Diagnosis basis: WSES recommends a stepwise diagnostic pathway tailored to the patient's age, sex, symptoms and signs. In children it recommends routine laboratory tests and inflammatory markers.
- evidence added: "Recommendation 1.1 We recommend to adopt a tailored individualized diagnostic approach for stratifying the risk and disease probability and planning an appropriate stepwise diagnostic pathway in patients with suspected acute appendicitis, depending on age, sex and clinical signs and symptoms of the patient [QoE: Moderate; Strength of recommendation: Strong; 1B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 1.6.1 In evaluating children with suspected appendicitis, we recommend to request routinely laboratory tests and serum inflammatory biomarkers [QoE: Very Low; Strength of recommendation: Strong: 1D]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:18
Why: Restored a condition or caveat the earlier wording had dropped. (children only, leucocytosis level)
- diagnosis_basis before: Supports probability, especially in children; CRP of 10 mg per litre or more on admission with leucocytosis is predictive.
- diagnosis_basis after: In children, white cell tests and CRP help predict appendicitis; CRP of 10 mg per litre or more on admission with leucocytosis of 16,000 per mL or more is strongly predictive.
- evidence added: "Statement 1.7 White blood cell count, the differential with the calculation of the absolute neutrophil count, and the CRP are useful lab tests in predicting acute appendicitis in children; moreover, CRP level on admission ≥ 10 mg/L and leucocytosis ≥ 16,000/mL are strong predictive factors for appendicitis in pediatric patients." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:19
Why: Added saved source sentences; text unchanged.
- evidence added: "Recommendation 1.10 We recommend POCUS as the most appropriate first-line diagnostic tool in both adults and children, if an imaging investigation is indicated based on clinical assessment [QoE: Moderate; Strength of recommendation: Strong; 1B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 1.14.1 In pediatric patients with suspected appendicitis, we suggest the use of US as first-line imaging." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 1.13.1 We suggest graded compression trans-abdominal ultrasound as the preferred initial imaging method for suspected acute appendicitis during pregnancy [QoE: Very Low; Strength of Recommendation: Weak; 2C]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:20
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Diagnosis basis on imaging: an enlarged, thick-walled, enhancing appendix with fat stranding or fluid, read with the clinical probability. Contrast low-dose CT is preferred after negative ultrasound in adolescents and young adults; it is not routine first line in children.
- diagnosis_basis after: Diagnosis basis on imaging: an enlarged appendix with wall thickening and enhancement and surrounding fat stranding. After negative ultrasound in adolescents and young adults, WSES recommends low-dose rather than standard-dose contrast CT. It suggests against routine CT as first-line imaging in children with right iliac fossa pain.
- evidence added: "These criteria encompass an enlarged appendix with an outer diameter of >6 mm to 8 or 9 mm, thickening of the appendiceal wall measuring >2 mm to 3 mm, periappendiceal fat stranding, enhancement of the appendiceal wall, the presence of inflamed soft tissue at the appendiceal base separating the appendix from the cecum, and the existence of an appendicolith." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "Recommendation 1.11 We recommend the use of contrast-enhanced low-dose CT scan over contrast-enhanced standard-dose CT scan for adolescents and young adults with suspected acute appendicitis and negative US findings [QoE: High; Strength of recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 1.14.2 Since in pediatric patients with equivocal CT finding the prevalence of true acute appendicitis is not negligible, we suggest against the routine use of CT as first-line imaging in children with right iliac fossa pain [QoE: Moderate; Strength of recommendation: Weak; 2B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- source locator added: spAPP: History and Physical

### acute-appendicitis:21
Why: Restored a condition or caveat the earlier wording had dropped. (after inconclusive ultrasound)
- diagnosis_basis before: WSES suggests MRI in pregnancy where available. A negative or inconclusive MRI does not exclude appendicitis.
- diagnosis_basis after: WSES suggests MRI in pregnancy, where available, after inconclusive ultrasound. A negative or inconclusive MRI does not exclude appendicitis.
- evidence added: "Recommendation 1.13.2 We suggest MRI in pregnant patients with suspected appendicitis, if this resource is available, after inconclusive US [QoE: Moderate; Strength of recommendation: Weak; 2B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "However, a negative or inconclusive MRI does not exclude appendicitis and surgery should be still considered if high clinical suspicion." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:22
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: For persistent or progressive right iliac fossa pain despite negative imaging, laparoscopy establishes or excludes the diagnosis and treats it. A normal-looking serosa does not exclude it.
- diagnosis_basis after: For persistent or progressive right iliac fossa pain despite negative imaging, WSES recommends exploratory laparoscopy to establish or exclude appendicitis or another diagnosis.
- evidence added: "However, in patients with progressive or persistent pain, explorative laparoscopy is recommended to establish/exclude the diagnosis of acute appendicitis or alternative diagnoses [QoE: High; Strength of recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:23
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Ectopic pregnancy is a key alternative in women of reproductive age.
- diagnosis_basis after: In women of reproductive age, be aware they may be pregnant and think about a pregnancy test even when symptoms are non-specific; ectopic pregnancy can resemble other conditions, for example gastrointestinal ones.
- evidence added: "• they may be pregnant, and think about offering a pregnancy test even when symptoms are non-specific and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• the symptoms and signs of ectopic pregnancy can resemble the common symptoms and signs of other conditions – for example, gastrointestinal conditions or urinary tract infection. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### acute-appendicitis:24
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Looks for infection or stone as alternatives; dysuria or haematuria can also occur with appendicitis.
- diagnosis_basis after: Dysuria or haematuria can occur because the appendix lies near the urinary tract. In children urinalysis is typically normal but may show pyuria.
- evidence added: "Dysuria or hematuria can occur due to the appendix’s proximity to the urinary tract." (https://www.ncbi.nlm.nih.gov/books/NBK441864/)
- evidence added: "Urinalysis is typically normal but may show pyuria in 7% to 25% of pediatric cases.[18] This finding may be due to an inflamed appendix irritating the adjacent ureter or bladder." (https://www.ncbi.nlm.nih.gov/books/NBK441864/)
- source locator added: spPAPP: Evaluation

### acute-appendicitis:25
Why: Added saved source sentences; text unchanged.
- evidence added: "2 points each: tenderness in the right lower quadrant and leukocytosis" (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "1 point each: migratory right lower quadrant pain, rebound tenderness in the right lower quadrant, fever, nausea or vomiting, and anorexia" (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "The highest score an individual with suspected acute appendicitis can receive is 9 points." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "An Alvarado score of 7 points or higher is significantly associated with acute appendicitis." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "Recommendation 1.3 We suggest against the use of Alvarado score to positively confirm the clinical suspicion of acute appendicitis in adults [QoE: Moderate; Strength of recommendation: Weak; 2B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- source locator removed: spAPP: Modified Alvarado
- source locator added: spAPP: History and Physical

### acute-appendicitis:26
Why: Added saved source sentences; text unchanged.
- evidence added: "Recommendation 1.4 We recommend the use of AIR score and AAS score as clinical predictors of acute appendicitis [QoE: High; Strength of recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Statement 1.4 The AIR score and the AAS score seem currently to be the best performing clinical prediction scores and have the highest discriminating power in adults with suspected acute appendicitis." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 1.2.1 We recommend the use of clinical scores to exclude acute appendicitis and identify intermediate-risk patients needing of imaging diagnostics [QoE: High; Strength of recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- source locator added: WSES2020: Statement 1.4

### acute-appendicitis:27
Why: Added saved source sentences; text unchanged.
- evidence added: "Statement 1.5 In pediatric patients with suspected acute appendicitis, the Alvarado score and Pediatric Appendicitis Score are useful tools in excluding acute appendicitis." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 1.5 In pediatric patients with suspected acute appendicitis, we suggest against making a diagnosis based on clinical scores alone [QoE: Low; Strength of recommendation: Weak: 2C]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:34
Why: Added saved source sentences; text unchanged.
- evidence added: "Recommendation 2.1.1 We recommend discussing NOM with antibiotics as a safe alternative to surgery in selected patients with uncomplicated acute appendicitis and absence of appendicolith, advising of the possibility of failure and misdiagnosing complicated appendicitis [QoE: High; Strength of Recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Patients who wish to avoid surgery must be aware of a risk of recurrence of up to 39% after 5 years." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:35
Why: Added saved source sentences; text unchanged.
- evidence added: "Recommendation 2.2 We suggest discussing NOM with antibiotics as a safe and effective alternative to surgery in children with uncomplicated acute appendicitis in the absence of an appendicolith, advising of the possibility of failure and misdiagnosing complicated appendicitis [QoE: Moderate; Strength of recommendation: Weak; 2B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:37
Why: Added saved source sentences; text unchanged.
- evidence added: "Recommendation 4.1 We recommend laparoscopic appendectomy as the preferred approach over open appendectomy for both uncomplicated and complicated acute appendicitis, where laparoscopic equipment and expertise are available [QoE: High; Strength of recommendation: Strong; 1A]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 4.2 We recommend laparoscopic appendectomy should be preferred over open appendectomy in children where laparoscopic equipment and expertise are available [QoE: Moderate; Strength of recommendation: Strong; 1B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 4.6 We suggest laparoscopic appendectomy in obese patients, older patients and patients with high peri- and postoperative risk factors [QoE: Moderate; Strength of recommendation: Weak; 2B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 4.7 We suggest laparoscopic appendectomy should be preferred to open appendectomy in pregnant patients when surgery is indicated." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)

### acute-appendicitis:38
Why: Added saved source sentences; text unchanged.
- evidence added: "Recommendation 3.1 We recommend planning laparoscopic appendectomy for the next available operating list within 24 h in case of uncomplicated acute appendicitis, minimizing the delay wherever possible [QoE: Moderate; Strength of recommendation: Strong; 1B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Recommendation 3.2 We recommend against delaying appendectomy for acute appendicitis needing surgery beyond 24 h from the admission [QoE: Moderate; Strength of recommendation: Strong; 1B]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- evidence added: "Early appendectomy within 8 h should be performed in case of complicated appendicitis [QoE: Low; Strength of Recommendation: Weak; 2C]." (https://pmc.ncbi.nlm.nih.gov/articles/PMC7386163/)
- source locator removed: WSES2020: Recommendation 3.1-3.3
- source locator added: WSES2020: Recommendation 3.1; WSES2020: Recommendation 3.2; WSES2020: Recommendation 3.3

### acute-appendicitis:30
Why: Removed a listed source that had no saved sentence behind it, or normalised an evidence URL to the reference URL.
- source locator removed: spAPP: Complications

### acute-appendicitis:32
Why: Added saved source sentences; text unchanged.
- evidence added: "In a global observational study, the overall mortality rate for appendicitis was 0.28%." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "[53] The mortality rate for appendicitis is higher in under-industrialized countries and ranges from 1% to 4%, whereas in industrialized countries, the mortality rate is 0.24%." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "The following factors are associated with increased mortality rates in appendicitis: age greater than 80 years, immunosuppression, severe cardiovascular disease or the presence of other comorbidities, previous episodes of suspected appendicitis, and prior antimicrobial therapy." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)

### acute-appendicitis:33
Why: Restored a condition or caveat the earlier wording had dropped.
- evidence added: "If acute appendicitis is diagnosed and definitively treated early in the course of the disease, recovery is expected within 24 to 48 hours." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- evidence added: "However, patients that present with advanced abscesses, peritonitis, or sepsis may have a more prolonged and complicated course, possibly requiring additional surgery." (https://www.ncbi.nlm.nih.gov/books/NBK493193/)
- explanation before: With early treatment, recovery is expected within 24 to 48 hours; abscess, peritonitis or sepsis prolong it.
- explanation after: With early diagnosis and definitive treatment, recovery is expected within 24 to 48 hours; advanced abscess, peritonitis or sepsis may mean a longer, complicated course.

## bacterial-meningitis: 28 changed, 10 added
old sha256 2d61e14a1657eb085548d7be24763eb59f2b03a9a4a9dafc6f794462b0133026
new sha256 1d303d93784acc7bbfdf0a9ed40e41c9f9e629ed024b8dea6a2ed50a0d43b05b

Gap list rewritten (full new list is in the JSON and CONFLICTS-AND-GAPS.md).

### bacterial-meningitis:45 (new)
Why: closes a declared gap. Risk factors for bacterial meningitis
- explanation: Missed immunisations, reduced or absent spleen function, complement deficiency, being a student in shared accommodation, family history or contact with disease, a previous episode, CSF leak or cochlear implant.
- evidence: "Be on heightened alert to the possibility of bacterial meningitis (including meningococcal meningitis) in people with any of these risk factors:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "missed relevant immunisations, such as meningococcal, Haemophilus influenzae type b (Hib) or pneumococcal vaccines" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "reduced or absent spleen function" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "congenital complement deficiency or acquired inhibition" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "they are a student in further or higher education, particularly if they are in large shared accommodation (such as halls of residence)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "a family history of meningococcal disease" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "they have been in contact with someone with Hib disease or meningococcal disease, or have been in an area with an outbreak of meningococcal disease" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "a previous episode of bacterial meningitis or meningococcal disease" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "a cerebrospinal fluid leak" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "a cochlear implant." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.1.8

### bacterial-meningitis:46 (new)
Why: closes a declared gap. CSF suggests bacterial meningitis but cultures and PCR are negative
- explanation: Continue antibiotics for 10 days, then stop if the person has recovered or get advice from an infection specialist if they have not.
- evidence: "If the cerebrospinal fluid results suggest bacterial meningitis, but the blood culture and whole-blood diagnostic polymerase chain reaction are negative:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "continue antibiotics for 10 days" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "after 10 days, stop antibiotics if the person has recovered, or get advice from an infection specialist if they have not." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.6.9

### bacterial-meningitis:47 (new)
Why: closes a declared gap. Risk factors for Listeria
- explanation: Give intravenous amoxicillin in addition to ceftriaxone or cefotaxime to people with risk factors for Listeria monocytogenes.
- evidence: "Give intravenous amoxicillin in addition to ceftriaxone or cefotaxime for people with risk factors for Listeria monocytogenes." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.6.6

### bacterial-meningitis:48 (new)
Why: closes a declared gap. Pneumococcal meningitis
- explanation: Ceftriaxone, or consider cefotaxime if ceftriaxone is contraindicated. Stop after 10 days if recovered; otherwise get infection specialist advice.
- evidence: "For Streptococcus pneumoniae meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "give ceftriaxone (use the highest doses recommended by the BNF or BNFC or refer to local antimicrobial guidance)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "if ceftriaxone is contraindicated, consider cefotaxime (see the BNFC for contraindications to ceftriaxone for pre-term babies under 41 weeks corrected gestational age)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "after 10 days, stop antibiotics if the person has recovered, or get advice from an infection specialist if they have not." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.6.10

### bacterial-meningitis:49 (new)
Why: closes a declared gap. Haemophilus influenzae type b meningitis
- explanation: Ceftriaxone, or consider cefotaxime if contraindicated, with specialist advice at the start. Stop after 7 days if recovered, otherwise continue to 10 days; still not recovered then, get advice.
- evidence: "For Haemophilus influenzae type b meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "give ceftriaxone (use the highest doses recommended by the BNF or BNFC or refer to local antimicrobial guidance)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "if ceftriaxone is contraindicated, consider cefotaxime (see the BNFC for contraindications to ceftriaxone for pre-term babies under 41 weeks corrected gestational age)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "get advice from an infection specialist when starting treatment" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "after 7 days, stop antibiotics if the person has recovered, or continue for a total of 10 days if they have not" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "get further advice from an infection specialist if the person has not recovered after 10 days." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.6.11

### bacterial-meningitis:50 (new)
Why: closes a declared gap. Group B streptococcal meningitis
- explanation: Ceftriaxone, or consider cefotaxime if contraindicated, with infection specialist advice at the start. Stop after 14 days if recovered; otherwise get further advice.
- evidence: "For group B streptococcal meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "give ceftriaxone (use the highest doses recommended by the BNF or BNFC or refer to local antimicrobial guidance)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "if ceftriaxone is contraindicated, consider cefotaxime (see the BNFC for contraindications to ceftriaxone for pre-term babies under 41 weeks corrected gestational age)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "get advice from an infection specialist when starting treatment" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "after 14 days, stop antibiotics if the person has recovered, or get further advice from an infection specialist if they have not." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.6.12

### bacterial-meningitis:51 (new)
Why: closes a declared gap. Enterobacterales (coliform) meningitis
- explanation: Ceftriaxone, or consider cefotaxime if contraindicated; get specialist advice on meropenem while awaiting sensitivities and review on results. Stop after 21 days if recovered.
- evidence: "For meningitis caused by Enterobacterales (coliforms):" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "give ceftriaxone (use the highest doses recommended by the BNF or BNFC or refer to local antimicrobial guidance)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "if ceftriaxone is contraindicated, consider cefotaxime (see the BNFC for contraindications to ceftriaxone for pre-term babies under 41 weeks corrected gestational age)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "get advice from an infection specialist on using meropenem as an alternative to ceftriaxone and cefotaxime, while awaiting antibiotic sensitivities" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "review treatment once antibiotic sensitivities are available" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "after 21 days, stop antibiotics if the person has recovered, or get further advice from an infection specialist if they have not." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.6.13

### bacterial-meningitis:52 (new)
Why: closes a declared gap. Listeria meningitis
- explanation: Intravenous amoxicillin or ampicillin for 21 days, with specialist advice on adding intravenous co-trimoxazole for the first 7 days. Stop after 21 days if recovered; otherwise get advice.
- evidence: "For meningitis caused by Listeria monocytogenes:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "give intravenous amoxicillin or ampicillin for 21 days" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "get advice from an infection specialist on adding intravenous co-trimoxazole for the first 7 days" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "after 21 days, stop antibiotics if the person has recovered, or get advice from an infection specialist if they have not." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.6.14

### bacterial-meningitis:53 (new)
Why: closes a declared gap. Meningococcal meningitis
- explanation: Ceftriaxone, or consider cefotaxime if ceftriaxone is contraindicated. Stop after 5 days if recovered; otherwise get infection specialist advice.
- evidence: "For Neisseria meningitidis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "give ceftriaxone (use the highest doses recommended by the BNF or BNFC or refer to local antimicrobial guidance)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "if ceftriaxone is contraindicated, consider cefotaxime (see the BNFC for contraindications to ceftriaxone for pre-term babies under 41 weeks corrected gestational age)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "after 5 days, stop antibiotics if the person has recovered, or get advice from an infection specialist if they have not." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.6.15

### bacterial-meningitis:54 (new)
Why: closes a declared gap. Fluids
- explanation: Do not routinely restrict fluid to below routine maintenance needs; give maintenance fluids by mouth or enteral tube if tolerated.
- evidence: "Do not routinely restrict fluid intake to below routine maintenance needs in people with bacterial meningitis." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence: "Give maintenance fluids orally or by enteral tube, if tolerated." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- locators: NG240: 1.9.1; NG240: 1.9.2

### bacterial-meningitis:01
Why: Added saved source sentences; text unchanged.
- evidence added: "Group B Streptococcus is common in infants less than 2 months of age while Streptococcus pneumoniae is the most common in all other age groups, with the exception of 11 - 17 year old, where Neisseria meningitidis is still the most common cause." (https://www.ncbi.nlm.nih.gov/books/NBK470351/)

### bacterial-meningitis:06
Why: Added saved source sentences; text unchanged.
- evidence added: "Strongly suspect bacterial meningitis in people with all the symptoms in the red flag combination:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "fever" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "headache" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "neck stiffness" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "altered level of consciousness or cognition (including confusion or delirium)." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Bacterial meningitis can still be strongly suspected based on clinical assessment, even in people who do not have all the symptoms in the red flag combination." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.1.4-1.1.5
- source locator added: NG240: 1.1.4; NG240: 1.1.5

### bacterial-meningitis:07
Why: Added saved source sentences; text unchanged.
- evidence added: "they can present with non-specific symptoms and signs (without the red flag combination for bacterial meningitis in recommendation 1.1.4 or any of the red flag symptoms for meningococcal disease in recommendation 1.1.9), particularly in young babies and older adults" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "meningitis and sepsis can occur at the same time, particularly in people with a rash." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)

### bacterial-meningitis:09
Why: Dropped "absence does not rule it out", which the source does not say; added the figure it gives.
- evidence added: "A physical exam may reveal nuchal rigidity or positive Kernig's or Brudzinski's signs." (https://www.ncbi.nlm.nih.gov/books/NBK470351/)
- evidence added: "Fever, neck stiffness, and altered mental status are the classic triad of symptoms for meningitis; however, all three are only present in 41% of cases of bacterial meningitis." (https://www.ncbi.nlm.nih.gov/books/NBK470351/)
- explanation before: Neck stiffness, Kernig and Brudzinski signs. Their absence does not rule it out.
- explanation after: Examination may show neck rigidity or a positive Kernig or Brudzinski sign. Fever, neck stiffness and altered mental status are all present in only 41% of bacterial cases.

### bacterial-meningitis:14
Why: Added a saved sentence for a listed source.
- evidence added: "Stroke" (https://www.ncbi.nlm.nih.gov/books/NBK470351/)

### bacterial-meningitis:40
Why: Added a saved sentence for a listed source.
- evidence added: "Subdural empyema" (https://www.ncbi.nlm.nih.gov/books/NBK470351/)

### bacterial-meningitis:41
Why: Added a saved sentence for a listed source.
- evidence added: "Central nervous system (CNS) vasculitis" (https://www.ncbi.nlm.nih.gov/books/NBK470351/)

### bacterial-meningitis:42
Why: Removed a listed source that had no saved sentence behind it.
- source locator removed: spMEN: Differential Diagnosis

### bacterial-meningitis:43
Why: Removed a listed source that had no saved sentence behind it.
- source locator removed: spMEN: Differential Diagnosis

### bacterial-meningitis:44
Why: Added a saved sentence for a listed source.
- evidence added: "Delirium Tremens (DTs)" (https://www.ncbi.nlm.nih.gov/books/NBK470351/)

### bacterial-meningitis:15
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Diagnosis basis: clinical suspicion confirmed by CSF (white cells above the age-specific range, protein and glucose pattern) with culture or PCR identifying the organism, read with blood results. Perform before antibiotics only if safe and without significant delay. Do not perform with the contraindications in NG240 1.4.12.
- diagnosis_basis after: Diagnosis basis: NG240 confirms bacterial meningitis on clinical features, blood test results and lumbar puncture results. CSF is examined for cell counts, protein, glucose, Gram stain, culture and PCR. Puncture before antibiotics unless it is unsafe or would significantly delay them, and not where NG240 1.4.12 lists a contraindication.
- evidence added: "Confirm a diagnosis of bacterial meningitis based on:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "clinical features and" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "blood test results and" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "lumbar puncture results." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "red and white cell count and cell type (including differential white cell count)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "total protein" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "glucose concentration (to calculate cerebrospinal fluid to blood glucose ratio)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "microscopy for bacteria (using gram stain)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "microbiological culture and sensitivities" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "PCR for relevant pathogens." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Perform the lumbar puncture before starting antibiotics, unless it is not safe to do so or it will cause a clinically significant delay to starting antibiotics." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Do not perform lumbar puncture if there is:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.4.9-1.4.13; NG240: 1.6.2
- source locator added: NG240: 1.4.2; NG240: 1.4.14; NG240: 1.4.9; NG240: 1.4.12

### bacterial-meningitis:16
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Take blood samples before antibiotics; culture can identify the organism.
- diagnosis_basis after: NG240 lists blood culture among the blood tests for suspected bacterial meningitis and asks for blood samples to be taken before antibiotics are given.
- evidence added: "Perform the following blood tests for people with suspected bacterial meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "blood culture" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Take blood samples before giving antibiotics (see the section on blood tests)." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.6.9
- source locator added: NG240: 1.4.4

### bacterial-meningitis:17
Why: Corrected: the earlier entry cited the meningococcal disease section (1.5.3-1.5.4); now cites bacterial meningitis (1.4.4-1.4.5).
- diagnosis_basis before: Normal white cells do not rule out meningococcal disease.
- diagnosis_basis after: NG240 includes white cell count with neutrophils; a normal white cell count alone does not rule out bacterial meningitis.
- evidence added: "Perform the following blood tests for people with suspected bacterial meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "white blood cell count (including neutrophils)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Do not rule out bacterial meningitis based only on a normal CRP, PCT, or white blood cell count." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.5.3-1.5.4
- source locator added: NG240: 1.4.4; NG240: 1.4.5

### bacterial-meningitis:18
Why: Corrected: moved from the meningococcal disease section to the bacterial meningitis section (1.4.4-1.4.5).
- diagnosis_basis before: Supportive; a normal value does not rule out meningococcal disease.
- diagnosis_basis after: CRP is among the NG240 blood tests for suspected bacterial meningitis; a normal value alone does not rule the disease out.
- evidence added: "Perform the following blood tests for people with suspected bacterial meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "blood C-reactive protein (CRP), or procalcitonin (PCT) if CRP is not available" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Do not rule out bacterial meningitis based only on a normal CRP, PCT, or white blood cell count." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.5.3-1.5.4
- source locator added: NG240: 1.4.4; NG240: 1.4.5

### bacterial-meningitis:19
Why: Corrected: moved from the meningococcal disease section to the bacterial meningitis section (1.4.4-1.4.5).
- diagnosis_basis before: Same role as CRP.
- diagnosis_basis after: NG240 asks for procalcitonin if CRP is not available; a normal value alone does not rule out bacterial meningitis.
- evidence added: "Perform the following blood tests for people with suspected bacterial meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "blood C-reactive protein (CRP), or procalcitonin (PCT) if CRP is not available" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Do not rule out bacterial meningitis based only on a normal CRP, PCT, or white blood cell count." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.5.3
- source locator added: NG240: 1.4.4; NG240: 1.4.5

### bacterial-meningitis:20
Why: Corrected: the earlier wording gave lactate a sepsis role the source does not state, and it is not in the bacterial meningitis list.
- diagnosis_basis before: Assesses associated sepsis.
- diagnosis_basis after: NG240 lists lactate among the blood tests for suspected meningococcal disease. Its blood test list for suspected bacterial meningitis (1.4.4) does not include lactate.
- evidence added: "Perform the following blood tests for people with suspected meningococcal disease:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "lactate" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Perform the following blood tests for people with suspected bacterial meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator added: NG240: 1.4.4

### bacterial-meningitis:21
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Needed to calculate the CSF to blood glucose ratio.
- diagnosis_basis after: Measure blood glucose immediately before lumbar puncture, so that the CSF to blood glucose ratio can be calculated.
- evidence added: "Measure blood glucose in people immediately before lumbar puncture, so that the cerebrospinal fluid to blood glucose ratio can be calculated." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)

### bacterial-meningitis:22
Why: Corrected section (1.4.4 rather than the meningococcal 1.5.3).
- diagnosis_basis before: Meningococcal and pneumococcal PCR on blood.
- diagnosis_basis after: NG240 lists whole-blood diagnostic PCR, including meningococcal and pneumococcal, among the blood tests for suspected bacterial meningitis.
- evidence added: "Perform the following blood tests for people with suspected bacterial meningitis:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "whole-blood diagnostic polymerase chain reaction (PCR), including meningococcal and pneumococcal" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.5.3
- source locator added: NG240: 1.4.4

### bacterial-meningitis:23
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not routinely perform neuroimaging before lumbar puncture." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Perform imaging if the person has:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "risk factors for an evolving space-occupying lesion or" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "new focal neurological features (including seizures or posturing)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "abnormal pupillary reactions" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "a Glasgow Coma Scale (GCS) score of 9 or less, or a progressive and sustained or rapid fall in level of consciousness." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Take bloods, give antibiotics and stabilise the person before imaging." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.4.6-1.4.8
- source locator added: NG240: 1.4.6; NG240: 1.4.7; NG240: 1.4.8

### bacterial-meningitis:24
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "a Glasgow Coma Scale (GCS) score of 9 or less, or a progressive and sustained or rapid fall in level of consciousness." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Do not perform a lumbar puncture until these factors have been resolved." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- explanation before: Used by NG240 as a safety threshold, not as a diagnostic score: 9 or less, or a sustained or rapid fall, means image and do not puncture until resolved.
- explanation after: NG240 uses it as a safety threshold: a score of 9 or less, or a progressive and sustained or rapid fall in consciousness, means imaging, with no lumbar puncture until resolved.

### bacterial-meningitis:32
Why: Restored a condition or caveat the earlier wording had dropped. ("consider")
- evidence added: "For suspected bacterial meningitis when the causative organism has not been identified:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "give ceftriaxone (use the highest doses recommended by the BNF or BNFC or refer to local antimicrobial guidance)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "if ceftriaxone is contraindicated, consider cefotaxime (see the BNFC for contraindications to ceftriaxone for pre-term babies under 41 weeks corrected gestational age)." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- explanation before: Cefotaxime if ceftriaxone is contraindicated. Dosing per BNF, BNFC or local guidance.
- explanation after: Consider cefotaxime if ceftriaxone is contraindicated. Take dosing from the BNF, BNFC or local antimicrobial guidance.

### bacterial-meningitis:34
Why: Restored a condition or caveat the earlier wording had dropped.
- evidence added: "For people over 3 months with strongly suspected or confirmed bacterial meningitis, give intravenous dexamethasone." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "For babies between 28 days and 3 months old with strongly suspected or confirmed bacterial meningitis, get infection specialist advice on using dexamethasone." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "continue dexamethasone if it is pneumococcus or Haemophilus influenzae type b" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "stop dexamethasone for all other organisms." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "If no causative organism is found, get advice from an infection specialist on whether or not to continue dexamethasone." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "give the first dose with or before the first dose of antibiotics if possible" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "however, do not delay antibiotics to wait for dexamethasone to be started" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- explanation before: Intravenous for people over 3 months with strongly suspected or confirmed disease; specialist advice from 28 days to 3 months. First dose with or before antibiotics without delaying them. Continue only for pneumococcus or H. influenzae type b.
- explanation after: Intravenous for people over 3 months with strongly suspected or confirmed disease; specialist advice from 28 days to 3 months. Give the first dose with or before antibiotics if possible, without delaying them. Continue only for pneumococcus or H. influenzae type b; if no organism is found, get specialist advice.
- source locator removed: NG240: 1.8.1-1.8.5
- source locator added: NG240: 1.8.1; NG240: 1.8.2; NG240: 1.8.3; NG240: 1.8.4; NG240: 1.8.5

### bacterial-meningitis:36
Why: Restored a condition or caveat the earlier wording had dropped.
- evidence added: "Do not delay transfer to hospital to give antibiotics to people with suspected or strongly suspected bacterial meningitis or meningococcal disease." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "If there is likely to be a clinically significant delay in transfer to hospital for people with strongly suspected bacterial meningitis, give intravenous or intramuscular ceftriaxone or benzylpenicillin outside of hospital." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- explanation before: Ceftriaxone or benzylpenicillin when a significant delay is likely in strongly suspected disease.
- explanation after: Do not delay transfer to give antibiotics. If a clinically significant delay is likely in strongly suspected disease, give ceftriaxone or benzylpenicillin outside hospital.
- source locator removed: NG240: 1.2.3-1.2.4
- source locator added: NG240: 1.2.3; NG240: 1.2.4

### bacterial-meningitis:38
Why: Added saved source sentences; text unchanged.
- evidence added: "Transfer people with suspected bacterial meningitis or meningococcal disease to hospital as an emergency." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Tell the hospital that a person with suspected bacterial meningitis or meningococcal disease is being transferred and that they will need assessment by a senior clinical decision maker." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- source locator removed: NG240: 1.2.1-1.2.2
- source locator added: NG240: 1.2.1; NG240: 1.2.2

### bacterial-meningitis:25
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "Offer an audiological assessment within 4 weeks of the person being well enough for testing (and preferably before discharge)." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Offer children, young people and adults with severe or profound deafness an urgent assessment for cochlear implants." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- explanation before: A long-term complication that NG240 screens for in everyone. Test within 4 weeks of being well enough, preferably before discharge; severe or profound deafness needs urgent cochlear implant assessment.
- explanation after: NG240 asks for an audiological assessment within 4 weeks of being well enough (preferably before discharge); children, young people and adults with severe or profound deafness need urgent cochlear implant assessment.
- source locator removed: NG240: 1.12.7-1.12.8
- source locator added: NG240: 1.12.7; NG240: 1.12.8

### bacterial-meningitis:27
Why: Removed a listed source that had no saved sentence behind it, or normalised an evidence URL to the reference URL.
- evidence added: "Identify follow-up needs for people who have had bacterial meningitis or meningococcal disease, taking into account potential cognitive, neurological, developmental, orthopaedic, skin, hearing, psychosocial, education, and renal complications." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence removed or URL changed: "Identify follow-up needs for people who have had bacterial meningitis or meningococcal disease, taking into account potential cognitive, neurological, developmental, orthopaedic, skin, hearing, psychosocial, education, and renal complications." (https://www.nice.org.uk/guidance/ng240/chapter/Recommendations)

### bacterial-meningitis:30
Why: Added saved source sentences; text unchanged.
- evidence added: "For babies, children and young people who have had bacterial meningitis or meningococcal disease, arrange for a review with a paediatrician at 4 to 6 weeks after discharge from hospital. As part of this review, cover:" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "the results of their audiological assessment, and whether cochlear implants are needed" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "damage to bones and joints" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "skin complications (including scarring from necrosis)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "psychosocial problems (if relevant, see the NICE guideline on post-traumatic stress disorder)" (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "neurological and developmental problems, in liaison with community child development services." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)

### bacterial-meningitis:31
Why: Restored a condition or caveat the earlier wording had dropped.
- evidence added: "Refer babies, children and young people for community neurodevelopmental follow-up." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- evidence added: "Refer children, young people and adults to psychological services for cognitive and psychological support if follow-up needs have been identified." (https://www.nice.org.uk/guidance/ng240/chapter/recommendations)
- explanation before: Community neurodevelopmental follow-up for babies and children; psychology if needs are identified.
- explanation after: Refer babies, children and young people for community neurodevelopmental follow-up; refer children, young people and adults to psychological services if follow-up needs are identified.
- source locator removed: NG240: 1.12.2-1.12.3
- source locator added: NG240: 1.12.2; NG240: 1.12.3

## bronchiolitis: 24 changed, 0 added
old sha256 082f49d47ba3ba46716821b465712914c6b9fdc93a9092bbaad066c156402470
new sha256 02fa7a07cb653c0193d4d84e4e3c21d564661d69525c0a21d62aba437e431eb3

Gap list rewritten (full new list is in the JSON and CONFLICTS-AND-GAPS.md).

### bronchiolitis:01
Why: Added saved source sentences; text unchanged.
- evidence added: "RSV is the leading infectious agent in acute bronchiolitis among children, accounting for up to two-thirds of cases." (https://www.ncbi.nlm.nih.gov/books/NBK519506/)
- evidence added: "The virus-induced inflammation triggers the release of cytokines and chemokines, resulting in edema, increased mucus production, and the recruitment of additional inflammatory cells to the respiratory tract." (https://www.ncbi.nlm.nih.gov/books/NBK519506/)
- evidence added: "Dead bronchial epithelial and inflammatory cells slough into the inflamed, mucus-filled airways, further exacerbating small airway obstruction." (https://www.ncbi.nlm.nih.gov/books/NBK519506/)
- source locator added: spBRON: Pathophysiology

### bronchiolitis:04
Why: Added saved source sentences; text unchanged.
- evidence added: "chronic lung disease (including bronchopulmonary dysplasia)" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "haemodynamically significant congenital heart disease" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "age in young infants (under 3 months)" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "premature birth, particularly under 32 weeks" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "neuromuscular disorders" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "immunodeficiency. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:05
Why: Added saved source sentences; text unchanged.
- evidence added: "Diagnose bronchiolitis if the baby or child has a coryzal prodrome lasting 1 to 3 days, followed by:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "persistent cough and" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "either tachypnoea or chest recession (or both) and" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "either wheeze or crackles on chest auscultation (or both). [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:06
Why: Added saved source sentences; text unchanged.
- evidence added: "When diagnosing bronchiolitis, take into account that it occurs in babies and children under 2 years of age and most commonly in the first year of life, peaking between 3 and 6 months. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "When diagnosing bronchiolitis, take into account that symptoms usually peak between 3 and 5 days, and that cough resolves in 90% of infants within 3 weeks. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- source locator removed: NG9: 1.1.1-1.1.2
- source locator added: NG9: 1.1.1; NG9: 1.1.2

### bronchiolitis:07
Why: Added saved source sentences; text unchanged.
- evidence added: "fever (in around 30% of cases, usually of less than 39°C)" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "poor feeding (typically after 3 to 5 days of illness). [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:10
Why: Added saved source sentences; text unchanged.
- evidence added: "Immediately refer babies and children with bronchiolitis for emergency hospital care (usually by 999 ambulance) if they have any of the following:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "apnoea (observed or reported)" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "baby or child looks seriously unwell to a healthcare professional" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "severe respiratory distress, for example grunting, marked chest recession, or a respiratory rate of over 70 breaths/minute" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "central cyanosis. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:13
Why: Added a saved sentence for a listed source.
- evidence added: "When diagnosing bronchiolitis, take into account that young infants with this disease (in particular those under 6 weeks of age) may present with apnoea without other clinical signs. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:14
Why: Added a saved sentence for a listed source.
- evidence added: "Diagnose bronchiolitis if the baby or child has a coryzal prodrome lasting 1 to 3 days, followed by:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "persistent cough and" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "either tachypnoea or chest recession (or both) and" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "either wheeze or crackles on chest auscultation (or both). [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:15
Why: Added a saved sentence for a listed source.
- evidence added: "Congenital malformations, such as vascular rings or slings" (https://www.ncbi.nlm.nih.gov/books/NBK519506/)

### bronchiolitis:16
Why: Added a saved sentence for a listed source.
- evidence added: "Gastroesophageal reflux" (https://www.ncbi.nlm.nih.gov/books/NBK519506/)

### bronchiolitis:37
Why: Added a saved sentence for a listed source.
- evidence added: "Aspiration pneumonia" (https://www.ncbi.nlm.nih.gov/books/NBK519506/)

### bronchiolitis:38
Why: Added a saved sentence for a listed source.
- evidence added: "Acute anaphylaxis" (https://www.ncbi.nlm.nih.gov/books/NBK519506/)

### bronchiolitis:17
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Diagnosis basis: bronchiolitis is a clinical diagnosis (age, coryzal prodrome, cough, tachypnoea or recession, wheeze or crackles). Oximetry grades severity and drives referral, admission, oxygen and discharge; it does not make the diagnosis. Persistent saturation under 90% (6 weeks and over) or under 92% (under 6 weeks or underlying condition) calls for admission and oxygen.
- diagnosis_basis after: Diagnosis basis: bronchiolitis is diagnosed clinically (coryzal prodrome, then cough with tachypnoea or recession and wheeze or crackles). Measure oxygen saturation in every suspected case. Persistent saturation in air under 90% (6 weeks and over) or under 92% (under 6 weeks or underlying condition) is a reason to admit.
- evidence added: "Measure oxygen saturation in every baby and child presenting with suspected bronchiolitis, including those presenting to primary care if pulse oximetry is available. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "persistent oxygen saturation (when breathing air) of:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "less than 90%, for children aged 6 weeks and over" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "less than 92%, for babies under 6 weeks or children of any age with underlying health conditions [2021]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "Diagnose bronchiolitis if the baby or child has a coryzal prodrome lasting 1 to 3 days, followed by:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- source locator removed: NG9: 1.4.4

### bronchiolitis:18
Why: Cut or narrowed: the earlier wording went beyond the cited source. The source difference is listed in CONFLICTS.
- diagnosis_basis before: Identifies RSV. A positive test supports the cause; diagnosis remains clinical. NG9 sections read give no instruction to test routinely.
- diagnosis_basis after: StatPearls says laboratory investigations should include viral identification when possible. NG9 diagnoses bronchiolitis on clinical features.
- evidence added: "Laboratory investigations for patients with bronchiolitis should include viral identification when possible." (https://www.ncbi.nlm.nih.gov/books/NBK519506/)
- evidence added: "Diagnose bronchiolitis if the baby or child has a coryzal prodrome lasting 1 to 3 days, followed by:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:19
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not routinely perform a chest X‑ray in babies or children with bronchiolitis, because changes on X‑ray may mimic pneumonia and should not be used to determine the need for antibiotics. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "Consider performing a chest X‑ray if intensive care is being proposed for a baby or child. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- source locator removed: NG9: 1.3.7-1.3.8
- source locator added: NG9: 1.3.7; NG9: 1.3.8

### bronchiolitis:20
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not routinely carry out blood gas testing in babies or children with bronchiolitis. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "Consider carrying out capillary blood gas testing in babies and children with severe worsening respiratory distress (when supplemental oxygen concentration is greater than 50%) or suspected impending respiratory failure (see recommendation 1.1.10). [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- source locator removed: NG9: 1.4.9-1.4.10
- source locator added: NG9: 1.4.9; NG9: 1.4.10

### bronchiolitis:21
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not routinely perform blood tests in the assessment of a baby or child with bronchiolitis. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:30
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not use any of the following to treat bronchiolitis in babies or children:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "antibiotics" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "hypertonic saline" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "adrenaline (nebulised)" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "salbutamol" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "montelukast" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "ipratropium bromide" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "systemic or inhaled corticosteroids" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "a combination of systemic corticosteroids and nebulised adrenaline. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:34
Why: Added saved source sentences; text unchanged.
- evidence added: "Give oxygen supplementation to babies and children with bronchiolitis if their oxygen saturation is:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "persistently less than 90%, for children aged 6 weeks and over" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "persistently less than 92%, for babies under 6 weeks or children of any age with underlying health conditions. [2021]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:35
Why: Added saved source sentences; text unchanged.
- evidence added: "Give fluids by nasogastric or orogastric tube in babies and children with bronchiolitis if they cannot take enough fluid by mouth. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "Give intravenous isotonic fluids (see the NICE guideline on intravenous fluid therapy in children) to babies and children who:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "do not tolerate nasogastric or orogastric fluids or" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "have impending respiratory failure. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- source locator removed: NG9: 1.4.11-1.4.12
- source locator added: NG9: 1.4.11; NG9: 1.4.12

### bronchiolitis:36
Why: Added saved source sentences; text unchanged.
- evidence added: "worsening work of breathing (for example grunting, nasal flaring, marked chest recession)" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "fluid intake is 50% to 75% of normal or no wet nappy for 12 hours" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "apnoea or cyanosis" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "exhaustion (for example, not responding normally to social cues, wakes only with prolonged stimulation)." (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "that people should not smoke in the baby or child's home because it increases the risk of more severe symptoms in bronchiolitis" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

### bronchiolitis:26
Why: Restored a condition or caveat the earlier wording had dropped. (90%)
- evidence added: "The prognosis of bronchiolitis is generally favorable, with most infants recovering within 5 to 7 days." (https://www.ncbi.nlm.nih.gov/books/NBK519506/)
- evidence added: "When diagnosing bronchiolitis, take into account that symptoms usually peak between 3 and 5 days, and that cough resolves in 90% of infants within 3 weeks. [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- explanation before: Generally favourable; most infants recover in 5 to 7 days, while cough can last up to 3 weeks.
- explanation after: Generally favourable; most infants recover within 5 to 7 days. Cough resolves within 3 weeks in 90% of infants.

### bronchiolitis:27
Why: Added saved source sentences; text unchanged.
- evidence added: "Although some studies suggest an increased risk of asthma following bronchiolitis, only a small percentage of affected children develop asthma." (https://www.ncbi.nlm.nih.gov/books/NBK519506/)
- evidence added: "A history of recurrent wheezing and a positive family history of asthma, allergies, or atopic dermatitis may increase the likelihood of asthma development in these patients in the future." (https://www.ncbi.nlm.nih.gov/books/NBK519506/)

### bronchiolitis:28
Why: Added saved source sentences; text unchanged.
- evidence added: "are clinically stable [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "are taking adequate oral fluids [2015]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "have maintained an oxygen saturation in air at the following levels for 4 hours, including a period of sleep:" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "over 90%, for children aged 6 weeks and over" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)
- evidence added: "over 92%, for babies under 6 weeks or children of any age with underlying health conditions. [2021]" (https://www.nice.org.uk/guidance/ng9/chapter/Recommendations)

## chronic-heart-failure: 45 changed, 2 added
old sha256 0ed0a5873ee07ef51053088b28ee486e3f2668675ca5202b3214d41d61b92f0a
new sha256 890b8640b64df08cfd49246cfb237bd7a4de52f847dfb6ef2c5ab4a0cd3d552c

Gap list rewritten (full new list is in the JSON and CONFLICTS-AND-GAPS.md).

### chronic-heart-failure:56 (new)
Why: closes a declared gap. Mildly reduced ejection fraction
- explanation: Consider an ACE inhibitor, a beta-blocker, a mineralocorticoid receptor antagonist and an SGLT2 inhibitor. If ACE inhibitors are not tolerated, consider an ARB in place of the ACE inhibitor.
- evidence: "Consider an angiotensin-converting enzyme (ACE) inhibitor, a beta-blocker, a mineralocorticoid receptor antagonist (MRA) and a sodium-glucose cotransporter-2 (SGLT2) inhibitor for treating heart failure with mildly reduced ejection fraction. See recommendations 1.5.3 and 1.5.4 for relevant technology appraisal guidance. [2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence: "For people who have symptoms of intolerance to ACE inhibitors, consider an angiotensin-receptor blocker (ARB), a beta-blocker, an MRA and an SGLT2 inhibitor. See recommendations 1.5.3 and 1.5.4 for relevant technology appraisal guidance. [2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- locators: NG106: 1.5.1; NG106: 1.5.2

### chronic-heart-failure:57 (new)
Why: closes a declared gap. Preserved ejection fraction
- explanation: Consider a mineralocorticoid receptor antagonist and an SGLT2 inhibitor; NICE technology appraisal guidance covers the specific medicines.
- evidence: "Consider an MRA and a sodium-glucose cotransporter-2 (SGLT2) inhibitor for treating heart failure with preserved ejection fraction. See recommendations 1.5.6 and 1.5.7 for relevant technology appraisal guidance. [2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- locators: NG106: 1.5.5

### chronic-heart-failure:01
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "Ischemic heart disease is by far the most common cause of HF worldwide." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Ischemia leads to a lack of blood flow to heart muscles, reducing the EF." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- explanation before: The most common cause. Ischaemia and infarction damage the muscle so the ventricle pumps poorly. It should be looked for in every new diagnosis because it changes management.
- explanation after: The most common cause of heart failure worldwide. Ischaemia reduces blood flow to the heart muscle and lowers the ejection fraction.
- source locator removed: spHF: Etiology
- source locator added: spHF: Introduction

### chronic-heart-failure:02
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "Hypertension causes HF even in the absence of CAD or ischemic heart disease." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "High blood pressure causes mechanical stress by increased afterload and neurohormonal changes that increase ventricular mass." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- explanation before: Long-standing high pressure increases afterload. The ventricle hypertrophies, fills less well and can later fail. It is also a risk factor for coronary disease.
- explanation after: High blood pressure increases afterload and ventricular mass, and can cause heart failure even without coronary artery disease.
- source locator removed: spHF: Etiology
- source locator added: spHF: Introduction

### chronic-heart-failure:03
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "Valvular heart disease is another common intrinsic heart condition that can cause HF." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "The 4 most common etiologies responsible for about two-thirds of HF cases are ischemic heart disease, chronic obstructive pulmonary disease (COPD), hypertensive heart disease, and rheumatic heart disease." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Higher-income countries have higher rates of ischemic heart disease and COPD; lower-income countries have higher rates of hypertensive heart disease, cardiomyopathy, rheumatic heart disease, and myocarditis." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Refer people with heart failure caused by valve disease for specialist assessment and advice regarding follow-up. See the section on referral for echocardiography and specialist assessment in NICE's guideline on heart valve disease. [2003]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- explanation before: Valve lesions overload the ventricle with pressure or volume. StatPearls lists rheumatic heart disease among the four commonest causes, and it matters more in lower-income settings. NG106 sends heart failure due to valve disease for specialist assessment.
- explanation after: Valve disease is another common intrinsic cause. Rheumatic heart disease is one of the four commonest causes of heart failure and is seen more in lower-income countries. NG106 asks for specialist assessment when heart failure is due to valve disease.
- source locator removed: spHF: Etiology
- source locator added: spHF: Introduction

### chronic-heart-failure:04
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "The 4 most common etiologies responsible for about two-thirds of HF cases are ischemic heart disease, chronic obstructive pulmonary disease (COPD), hypertensive heart disease, and rheumatic heart disease." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- explanation before: StatPearls counts COPD among the four commonest causes. It can also mimic heart failure, so it appears under differentials too.
- explanation after: StatPearls counts COPD among the four commonest causes of heart failure. It also appears among the differentials in this graph.
- source locator removed: spHF: Etiology
- source locator added: spHF: Introduction

### chronic-heart-failure:05
Why: Reworded to the source groups.
- evidence added: "The etiologies can be broadly classified as intrinsic heart disease and pathologies that are infiltrative, congenital, valvular, myocarditis-related, high-output failure, and secondary to systemic disease." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Cardiomyopathy is a heterogeneous group of diseases characterized by enlarged ventricles with impaired function not related to secondary causes such as ischemic heart disease, valvular heart disease, hypertension, or congenital heart disease." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "When a diagnosis of heart failure has been made, assess severity, aetiology, precipitating factors, type of cardiac dysfunction and correctable causes. [2010]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- explanation before: Less common groups that overlap. NG106 asks that aetiology, precipitating factors and correctable causes are assessed once the diagnosis is made.
- explanation after: Infiltrative, congenital, myocarditis-related, high-output and systemic causes, with significant overlap between groups; cardiomyopathy is a further group. NG106 asks that aetiology, precipitating factors and correctable causes are assessed once heart failure is diagnosed.
- source locator removed: spHF: Etiology
- source locator added: spHF: Introduction

### chronic-heart-failure:06
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "Breathlessness (on exertion, at rest, on lying flat [orthopnoea], nocturnal cough, or waking from sleep with breathlessness [paroxysmal nocturnal dyspnoea])." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)
- explanation before: On exertion, at rest, lying flat (orthopnoea) or waking the person at night (paroxysmal nocturnal dyspnoea), sometimes with nocturnal cough. It reflects pulmonary congestion.
- explanation after: On exertion, at rest, on lying flat (orthopnoea), or waking from sleep (paroxysmal nocturnal dyspnoea), sometimes with nocturnal cough.

### chronic-heart-failure:08
Why: Added saved source sentences; text unchanged.
- evidence added: "Fatigue, reduced exercise tolerance, or prolonged recovery time after exercise." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)
- evidence added: "Light-headedness or a history of syncope." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)

### chronic-heart-failure:09
Why: Added saved source sentences; text unchanged.
- evidence added: "Tachycardia (heart rate greater than 100 beats per minute) or an irregular pulse rhythm." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)
- evidence added: "A laterally displaced apex beat, heart murmurs, and third or fourth heart sounds (gallop rhythm)." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)

### chronic-heart-failure:10
Why: Added saved source sentences; text unchanged.
- evidence added: "Raised jugular venous pressure." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)
- evidence added: "Hepatomegaly due to venous congestion." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)
- evidence added: "Respiratory signs, such as tachypnoea, basal crepitations, and pleural effusions." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)
- evidence added: "Peripheral oedema (including the legs and sacrum) and ascites." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)
- evidence added: "Cachexia (unintentional weight loss and muscle wasting), particularly in advanced heart failure." (https://cks.nice.org.uk/topics/heart-failure-chronic/diagnosis/when-to-suspect/)

### chronic-heart-failure:11
Why: Removed a listed source that had no saved sentence behind it, or normalised an evidence URL to the reference URL.
- source locator removed: CKS-HF: Typical signs

### chronic-heart-failure:12
Why: Added a saved sentence for a listed source.
- evidence added: "Differential diagnoses for HF include:" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Nephrotic syndrome" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- source locator removed: NG106: 1.2.8

### chronic-heart-failure:14
Why: Added a saved sentence for a listed source.
- evidence added: "Differential diagnoses for HF include:" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Pulmonary embolism" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)

### chronic-heart-failure:15
Why: Added a saved sentence for a listed source.
- evidence added: "Differential diagnoses for HF include:" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Renal failure" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)

### chronic-heart-failure:53
Why: Added a saved sentence for a listed source.
- evidence added: "Differential diagnoses for HF include:" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Pericardial diseases" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)

### chronic-heart-failure:54
Why: Added a saved sentence for a listed source.
- evidence added: "Differential diagnoses for HF include:" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Pulmonary fibrosis" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)

### chronic-heart-failure:55
Why: Added a saved sentence for a listed source.
- evidence added: "Differential diagnoses for HF include:" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Valvular heart diseases" (https://www.ncbi.nlm.nih.gov/books/NBK430873/)

### chronic-heart-failure:16
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Diagnosis basis: NT-proBNP decides who needs specialist assessment and echocardiography and how fast (over 2,000 ng per litre within 2 weeks; 400 to 2,000 within 6 weeks). Below 400 in an untreated person makes heart failure less likely but does not exclude it, and the level does not separate the ejection fraction types.
- diagnosis_basis after: Diagnosis basis: NT-proBNP guides referral for specialist assessment and echocardiography (over 2,000 ng per litre within 2 weeks; 400 to 2,000 within 6 weeks). Below 400 in an untreated person makes heart failure less likely; if concern remains, discuss with a heart failure subspecialist. The level does not separate the ejection fraction types.
- evidence added: "Measure N-terminal pro-B-type natriuretic peptide (NT‑proBNP) in people with suspected heart failure. [2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "Because very high levels of NT‑proBNP carry a poor prognosis, refer people with suspected heart failure and an NT‑proBNP level more than 2,000 nanogram per litre (236 picomole per litre) urgently, to have specialist assessment and transthoracic echocardiography within 2 weeks. [2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "Refer people with suspected heart failure and an NT‑proBNP level between 400 and 2,000 nanogram per litre (47 to 236 pmol per litre) to have specialist assessment and transthoracic echocardiography within 6 weeks. [2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "an NT‑proBNP level of less than 400 nanogram per litre (47 pmol per litre) in an untreated person makes a diagnosis of heart failure less likely" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "the level of serum natriuretic peptide does not differentiate between heart failure with preserved, mildly reduced and reduced ejection fraction. [2018, amended 2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "Review alternative causes for symptoms of heart failure in people with NT-proBNP levels of less than 400 nanogram per litre. If there is still concern that the symptoms might be related to heart failure, discuss with a physician with subspeciality training in heart failure. [2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- source locator removed: NG106: 1.2.2-1.2.7
- source locator added: NG106: 1.2.2; NG106: 1.2.3; NG106: 1.2.4; NG106: 1.2.5; NG106: 1.2.6

### chronic-heart-failure:17
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Diagnosis basis: heart failure is a clinical syndrome confirmed by history, examination and tests; echocardiography shows the cardiac abnormality, left ventricular function, valves and shunts. A historical diagnosis is only accepted when confirmed by cardiac imaging.
- diagnosis_basis after: Diagnosis basis: history, examination and tests confirm heart failure. Transthoracic echocardiography excludes important valve disease, assesses left ventricular systolic (and diastolic) function and detects shunts. A historical diagnosis is accepted only when confirmed by cardiac imaging.
- evidence added: "Take a history and perform a clinical examination and tests to confirm the presence of heart failure. [2010]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "Perform transthoracic echocardiography to exclude important valve disease, assess the systolic (and diastolic) function of the left ventricle and detect intracardiac shunts. See the section on referral for echocardiography and specialist assessment in NICE's guideline on heart valve disease. [2003, amended 2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "Review the basis for a historical diagnosis of heart failure and manage care in accordance with this guideline only if the diagnosis is confirmed with cardiac imaging. [2003]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- role before: Confirms the diagnosis and classifies it
- role after: Cardiac imaging for function, valves and shunts

### chronic-heart-failure:18
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Supports the diagnosis through cardiac enlargement and congestion and looks for lung causes. It cannot confirm or exclude heart failure on its own.
- diagnosis_basis after: NG106 lists a chest X-ray among the tests to consider for aggravating factors or other diagnoses. StatPearls uses it to assess pulmonary congestion and heart size.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "chest X-ray" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "Chest radiographs are used to assess the degree of pulmonary congestion and cardiac contour (to determine the presence of cardiomegaly)." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- source locator added: spHF: Evaluation

### chronic-heart-failure:19
Why: Reworded to the source.
- diagnosis_basis before: NG106 asks for an ECG to find aggravating factors or another diagnosis.
- diagnosis_basis after: NG106 asks for an ECG to evaluate possible aggravating factors or alternative diagnoses.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:20
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Aggravating factor or alternative diagnosis, and baseline and monitoring for medicines.
- diagnosis_basis after: NG106 lists a renal function profile among tests to consider for aggravating factors or other diagnoses, and asks for renal function to be assessed at clinical review.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "renal function profile" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "an assessment of renal function" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:21
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Thyroid disease can cause or aggravate heart failure.
- diagnosis_basis after: NG106 lists a thyroid function profile among tests to consider for possible aggravating factors or alternative diagnoses.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "thyroid function profile" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:22
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Alternative diagnosis or congestion.
- diagnosis_basis after: NG106 lists a liver function profile among tests to consider for possible aggravating factors or alternative diagnoses.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "liver function profile" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:23
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Anaemia can aggravate symptoms; haemoglobin is monitored.
- diagnosis_basis after: NG106 lists a full blood count among tests for aggravating factors or other diagnoses; it asks for anaemia to be checked in reduced ejection fraction, and for haemoglobin at clinical review.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "full blood count" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "In people with heart failure with reduced ejection fraction, assess iron status and check for anaemia with all of the following blood tests:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "iron status and haemoglobin measurement." (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- source locator added: NG106: 1.8.1

### chronic-heart-failure:24
Why: Restored a condition or caveat the earlier wording had dropped. (reduced ejection fraction)
- diagnosis_basis before: NG106 asks for transferrin saturation, ferritin and haemoglobin.
- diagnosis_basis after: In reduced ejection fraction NG106 asks for transferrin saturation, serum ferritin and haemoglobin to assess iron status and check for anaemia.
- evidence added: "In people with heart failure with reduced ejection fraction, assess iron status and check for anaemia with all of the following blood tests:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "transferrin saturation (TSAT)" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "serum ferritin" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "haemoglobin. [2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- source locator removed: NG106: 1.4.5-1.4.6
- source locator added: NG106: 1.4.5

### chronic-heart-failure:25
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Cardiovascular risk and aetiology.
- diagnosis_basis after: NG106 lists a lipid profile among tests to consider for possible aggravating factors or alternative diagnoses.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "lipid profile" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:26
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Diabetes as an aggravating factor.
- diagnosis_basis after: NG106 lists HbA1c among tests to consider for possible aggravating factors or alternative diagnoses.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "glycosylated haemoglobin (HbA1c)" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:27
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Looks for renal disease as an alternative.
- diagnosis_basis after: NG106 lists urinalysis among tests to consider for possible aggravating factors or alternative diagnoses.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "urinalysis" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:28
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Looks for lung disease as an alternative.
- diagnosis_basis after: NG106 lists peak flow or spirometry among tests to consider for possible aggravating factors or alternative diagnoses.
- evidence added: "Perform an ECG and consider the following tests to evaluate possible aggravating factors or alternative diagnoses:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "peak flow or spirometry. [2010, amended 2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:29
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "| I | No limitation of physical activity. Ordinary physical activity does not cause undue fatigue, palpitation, or dyspnea (shortness of breath). |" (https://www.ncbi.nlm.nih.gov/books/NBK572289/table/cl4.tab8/)
- evidence added: "| II | Slight limitation of physical activity. Comfortable at rest. Ordinary physical activity results in fatigue, palpitation, or dyspnea (shortness of breath). |" (https://www.ncbi.nlm.nih.gov/books/NBK572289/table/cl4.tab8/)
- evidence added: "| III | Marked limitation of physical activity. Comfortable at rest. Less than ordinary activity causes fatigue, palpitation, or dyspnea. |" (https://www.ncbi.nlm.nih.gov/books/NBK572289/table/cl4.tab8/)
- evidence added: "| IV | Unable to carry on any physical activity without discomfort. Symptoms of heart failure at rest. If any physical activity is undertaken, discomfort increases. |" (https://www.ncbi.nlm.nih.gov/books/NBK572289/table/cl4.tab8/)
- explanation before: Grades symptoms, not the diagnosis. I: no limitation. II: slight limitation, comfortable at rest. III: marked limitation, comfortable at rest only. IV: symptoms at rest or with any activity.
- explanation after: Grades patient symptoms. I: no limitation. II: slight limitation, comfortable at rest. III: marked limitation, comfortable at rest. IV: unable to do any physical activity without discomfort, with symptoms at rest.

### chronic-heart-failure:30
Why: Restored a condition or caveat the earlier wording had dropped.
- evidence added: "Stage A: At risk for HF." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "No current or past symptoms, structural heart disease, or evidence of elevated cardiac biomarkers, but risk factors are present." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Patients have no signs or symptoms of HF but have risk factors and structural heart disease, evidence of elevated filling pressures (by invasive or noninvasive assessment), or persistently elevated cardiomarkers in the absence of other reasons for elevated markers, like chronic kidney disease or myocarditis." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Stage C: Symptomatic HF." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Patients with current or past history of HF symptoms." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Stage D: Advanced HF." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "Patients with refractory symptoms that interfere with daily life or recurrent hospitalization despite targeted guideline-directed medical therapy." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- explanation before: A: at risk, no structural disease. B: structural disease or raised filling pressures without symptoms. C: current or past symptoms. D: advanced refractory symptoms.
- explanation after: A: at risk, with no symptoms, structural disease or raised markers. B: no signs or symptoms, but structural disease, raised filling pressures or persistently raised cardiac markers. C: current or past symptoms. D: advanced, with refractory symptoms or recurrent admission despite therapy.
- source locator removed: spHF: Staging
- source locator added: spHF: Introduction

### chronic-heart-failure:31
Why: Reworded to the source outcomes.
- evidence added: "The Ottawa Heart Failure Risk Score is a useful tool for determining prognosis in patients presenting to the emergency department with HF." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "[49] This score is used to determine the 14-day mortality risk, hospital readmission, and acute coronary syndrome to help arrive at safe disposition planning." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- explanation before: Emergency department risk score for short-term death and serious events. Components are not reproduced here.
- explanation after: Emergency department score used to determine 14-day mortality risk, hospital readmission and acute coronary syndrome. Components are not reproduced here.

### chronic-heart-failure:40
Why: Added saved source sentences; text unchanged.
- evidence added: "Offer an angiotensin-converting enzyme (ACE) inhibitor, a beta-blocker, a mineralocorticoid receptor antagonist (MRA) and a sodium-glucose cotransporter-2 (SGLT2) inhibitor to people with heart failure with reduced ejection fraction. [2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "the order and timing for introducing each medicine" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "Use the person's medical history and findings from their clinical assessment, their frailty status, prognosis and preferences when deciding:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:41
Why: Added saved source sentences; text unchanged.
- evidence added: "For people on the maximum tolerated dose of each of the 4 medicines who continue to have symptoms of heart failure, consider switching the ACE inhibitor to an angiotensin receptor-neprilysin inhibitor (ARNI). [2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:42
Why: Added saved source sentences; text unchanged.
- evidence added: "For people with heart failure with reduced ejection fraction who have symptoms of intolerance to ACE inhibitors (other than angioedema), offer an ARNI, beta-blocker, MRA and SGLT2 inhibitor. [2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "For people with angioedema after taking an ACE inhibitor, or who have symptoms of intolerance to ARNIs:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "offer a beta-blocker, MRA and SGLT2 inhibitor and" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "consider an ARB. [2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- source locator removed: NG106: 1.4.3-1.4.4
- source locator added: NG106: 1.4.3; NG106: 1.4.4

### chronic-heart-failure:44
Why: Added saved source sentences; text unchanged.
- evidence added: "Use diuretics for the relief of congestive symptoms and fluid retention in people with heart failure and titrate (up and down) according to need using the lowest dose required. [2003]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:46
Why: Restored a condition or caveat the earlier wording had dropped. (eGFR thresholds)
- evidence added: "If the person's eGFR is [dose omitted] per minute per 1.73 m2 or less, consider lower starting doses and smaller dose increments for the medicine combinations covered by recommendations 1.4.1, 1.4.3, 1.4.4, and 1.5.1 to 1.5.7. [2018, amended 2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "If the person's eGFR is less than [dose omitted] per minute per 1.73 m2, the specialist heart failure multidisciplinary team (MDT) should consider liaising with a renal physician. [2018, amended 2025]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- explanation before: With reduced eGFR consider lower starting doses and smaller steps; involve a renal physician when severe.
- explanation after: With eGFR [dose omitted]/min/1.73 m2 or less, consider lower starting doses and smaller steps; below 30, the specialist heart failure team should consider liaising with a renal physician.
- source locator removed: NG106: 1.6.1-1.6.2
- source locator added: NG106: 1.6.1; NG106: 1.6.2

### chronic-heart-failure:47
Why: Reworded to the source.
- evidence added: "Implantable cardioverter defibrillators and cardiac resynchronisation therapy are recommended as options for treating heart failure with reduced ejection fraction. For full details, see NICE's technology appraisal guidance on implantable cardioverter defibrillators and cardiac resynchronisation therapy (TA314, 2014)." (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- explanation before: Options in reduced ejection fraction, selected using NICE technology appraisal criteria.
- explanation after: Recommended as options for treating heart failure with reduced ejection fraction; NG106 refers to NICE technology appraisal guidance for the details.

### chronic-heart-failure:49
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not routinely offer coronary revascularisation to people with heart failure with reduced ejection fraction and coronary artery disease. [2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:50
Why: Added saved source sentences; text unchanged.
- evidence added: "Offer people with heart failure a personalised, exercise-based cardiac rehabilitation programme. The programme:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "should be preceded by an assessment to ensure that it is suitable for the person" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "should include a psychological and educational component" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:52
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not routinely advise people with heart failure to restrict their sodium or fluid consumption. Ask about salt and fluid consumption and, if needed, advise as follows:" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "restricting fluids for people with dilutional hyponatraemia" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "reducing intake for people with high levels of salt or fluid consumption." (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "Advise people with heart failure to avoid salt substitutes that contain potassium. [2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- source locator removed: NG106: 1.9.10-1.9.11
- source locator added: NG106: 1.9.10; NG106: 1.9.11

### chronic-heart-failure:36
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "The mortality rate following hospitalization for HF is estimated at around 10% at 30 days, 22% at 1 year, and 42% at 5 years." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- evidence added: "This can increase to >50% for patients with stage D HF." (https://www.ncbi.nlm.nih.gov/books/NBK430873/)
- explanation before: StatPearls quotes mortality after hospitalisation of about 10% at 30 days, 22% at 1 year and 42% at 5 years, above 50% in stage D. These are figures from its own cited population.
- explanation after: StatPearls quotes mortality after hospitalisation for heart failure of about 10% at 30 days, 22% at 1 year and 42% at 5 years, which can exceed 50% in stage D.

### chronic-heart-failure:37
Why: Added saved source sentences; text unchanged.
- evidence added: "Discuss the person's prognosis in a sensitive, open and honest manner. Be frank about the uncertainty in predicting the course of their heart failure. Revisit this discussion as the person's condition evolves. [2018]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:38
Why: Added saved source sentences; text unchanged.
- evidence added: "a clinical assessment of functional capacity, fluid status, cardiac rhythm (minimum of examining the pulse), cognitive status and nutritional status" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "a review of medication, including need for changes and possible side effects" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "an assessment of renal function" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)
- evidence added: "iron status and haemoglobin measurement." (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

### chronic-heart-failure:39
Why: Added saved source sentences; text unchanged.
- evidence added: "Determine the frequency of monitoring based on the person's clinical status and the stability of their condition. If the person's clinical condition or medication has changed, use a short timeframe for monitoring (days to every 2 weeks). For stable people with proven heart failure, monitor at least every 6 months. [2003]" (https://www.nice.org.uk/guidance/ng106/chapter/Recommendations)

## ectopic-pregnancy: 25 changed, 0 added
old sha256 85ea723327e6325d7d17e79636a253be8cd319a21b502cab97631354bd767ce8
new sha256 f1cf4b8e77cf0001fd5aa4f1d6298eee81c01cfbece8deb7fa34fbff4277d7a2

Gap list rewritten (full new list is in the JSON and CONFLICTS-AND-GAPS.md).

### ectopic-pregnancy:02
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- evidence added: "Fallopian tube damage: Due to infections (gonorrhea, chlamydia), prior pelvic or tubal surgery, or endometriosis" (https://www.ncbi.nlm.nih.gov/books/NBK539860/)
- evidence added: "[1] Most ectopic pregnancies (approximately 97%) occur within the fallopian tube, commonly linked to underlying fallopian tube abnormalities." (https://www.ncbi.nlm.nih.gov/books/NBK539860/)
- explanation before: From gonorrhoea or chlamydia, pelvic inflammatory disease, prior pelvic or tubal surgery including sterilisation, or endometriosis. A damaged tube holds back the embryo, which then implants there.
- explanation after: Fallopian tube damage from infection (gonorrhoea, chlamydia), prior pelvic or tubal surgery including sterilisation, or endometriosis. Most ectopic pregnancies are tubal and commonly linked to underlying tubal abnormalities.
- source locator added: spECT: Introduction

### ectopic-pregnancy:04
Why: Added saved source sentences; text unchanged.
- evidence added: "Exclude the possibility of ectopic pregnancy, even in the absence of risk factors (such as previous ectopic pregnancy), because about a third of women with an ectopic pregnancy will have no known risk factors. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:05
Why: Added saved source sentences; text unchanged.
- evidence added: "－ abdominal or pelvic pain" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ amenorrhoea or missed period" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ vaginal bleeding with or without clots" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:06
Why: Added saved source sentences; text unchanged.
- evidence added: "－ breast tenderness" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ gastrointestinal symptoms" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ dizziness, fainting or syncope" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ shoulder tip pain" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ urinary symptoms" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ passage of tissue" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ rectal pressure or pain on defecation. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "Be aware that atypical presentation for ectopic pregnancy is common. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator removed: NG126: 1.4.2-1.4.3
- source locator added: NG126: 1.4.3; NG126: 1.4.2

### ectopic-pregnancy:08
Why: Restored a condition or caveat the earlier wording had dropped.
- evidence added: "－ rebound tenderness or peritoneal signs" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ pallor" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ abdominal distension" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ tachycardia (more than 100 beats per minute) or hypotension (less than 100/60 mmHg)" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ shock or collapse" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ orthostatic hypotension. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "Refer women who are haemodynamically unstable, or in whom there is significant concern about the degree of pain or bleeding, directly to A&E. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- explanation before: Peritonism, distension, pallor, heart rate over 100, blood pressure under 100/60, orthostatic hypotension, shock. Send directly to emergency care if unstable.
- explanation after: Peritonism, distension, pallor, heart rate over 100, blood pressure under 100/60, orthostatic hypotension, shock. Refer directly to A&E if haemodynamically unstable or there is significant concern about pain or bleeding.
- name before: Signs of rupture or instability
- name after: Signs, including haemodynamic instability

### ectopic-pregnancy:09
Why: Added a saved sentence for a listed source.
- evidence added: "Be aware that women with a pregnancy of unknown location could have an ectopic pregnancy until the location is determined. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:11
Why: Added a saved sentence for a listed source.
- evidence added: "Ovarian cyst rupture" (https://www.ncbi.nlm.nih.gov/books/NBK539860/)
- evidence added: "• they may be pregnant, and think about offering a pregnancy test even when symptoms are non-specific and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:12
Why: Added a saved sentence for a listed source.
- evidence added: "－ amenorrhoea or missed period" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "－ vaginal bleeding with or without clots" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:14
Why: Added a saved sentence for a listed source.
- evidence added: "－ cervical motion tenderness" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• they may be pregnant, and think about offering a pregnancy test even when symptoms are non-specific and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator added: NG126: 1.4.5

### ectopic-pregnancy:16
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Diagnosis basis: a positive test establishes pregnancy; location is determined by ultrasound, never by the hCG value. In pregnancy of unknown location, two serum hCG levels about 48 hours apart guide management, and symptoms outweigh the numbers.
- diagnosis_basis after: Diagnosis basis: serum hCG is not used to locate the pregnancy. In pregnancy of unknown location, two serum hCG levels about 48 hours apart guide further management, and clinical symptoms count for more than the hCG results.
- evidence added: "Do not use serum hCG measurements to determine the location of the pregnancy. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "In a woman with a pregnancy of unknown location, place more importance on clinical symptoms than on serum hCG results, and review the woman's condition if any of her symptoms change, regardless of previous results and assessments. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "Take 2 serum hCG measurements as near as possible to 48 hours apart (but no earlier) to determine subsequent management of a pregnancy of unknown location. Take further measurements only after review by a senior healthcare professional. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• they may be pregnant, and think about offering a pregnancy test even when symptoms are non-specific and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator removed: NG126: 1.8.2-1.8.5
- source locator added: NG126: 1.8.2; NG126: 1.8.3; NG126: 1.8.5

### ectopic-pregnancy:17
Why: Added saved source sentences; text unchanged.
- evidence added: "Offer women who attend an early pregnancy assessment service (or out-of-hours gynaecology service if the early pregnancy assessment service is not available) a transvaginal ultrasound scan to identify the location of the pregnancy and whether there is a fetal pole and heartbeat. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "When carrying out a transvaginal ultrasound scan in early pregnancy, look for these signs indicating there is a tubal ectopic pregnancy:" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• an adnexal mass, moving separate to the ovary (sometimes called the 'sliding sign'), comprising a gestational sac containing a yolk sac or" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• an adnexal mass, moving separately to the ovary, comprising a gestational sac and fetal pole (with or without fetal heartbeat). [2019]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "When carrying out a transvaginal ultrasound scan in early pregnancy, look for these signs indicating a high probability of a tubal ectopic pregnancy:" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• an adnexal mass, moving separately to the ovary (sometimes called the 'sliding sign'), with an empty gestational sac (sometimes described as a 'tubal ring' or 'bagel sign') or" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• a complex, inhomogeneous adnexal mass, moving separate to the ovary. If these features are present, take into account other intrauterine and adnexal features on the scan, the woman's clinical presentation and serum hCG levels before making a diagnosis. [2019]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• an empty uterus or" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• a collection of fluid within the uterine cavity (sometimes described as a pseudo-sac; this collection of fluid must be differentiated from an early intrauterine sac, which is identified by the presence of an eccentrically located hypoechoic structure with a double decidual sign [gestational sac surrounded by 2 concentric echogenic rings] in the endometrium). If these features are present, take into account other intrauterine and adnexal features on the scan, the woman's clinical presentation and serum hCG levels before making a diagnosis. (See also recommendations on human chorionic gonadotrophin measurements in women with pregnancy of unknown location.) [2019]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "When carrying out a transabdominal or transvaginal ultrasound scan in early pregnancy, look for a moderate to large amount of free fluid in the peritoneal cavity or Pouch of Douglas, which might represent haemoperitoneum. If this is present, take into account other intrauterine and adnexal features on the scan, the woman's clinical presentation and hCG levels before making a diagnosis. [2019]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "When carrying out a transabdominal or transvaginal ultrasound scan during early pregnancy, scan the uterus and adnexae to see if there is a heterotopic" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator removed: NG126: 1.7.1-1.7.5
- source locator added: NG126: 1.7.1; NG126: 1.7.2; NG126: 1.7.3; NG126: 1.7.4; NG126: 1.7.5

### ectopic-pregnancy:18
Why: Cut or narrowed: the earlier wording went beyond the cited source.
- diagnosis_basis before: Used when surgery is indicated; the tube is seen directly and treated.
- diagnosis_basis after: When surgery is indicated, it should be performed laparoscopically whenever possible, taking account of the woman's condition and the complexity of the procedure.
- evidence added: "When surgical treatment is indicated for women with an ectopic pregnancy, it should be performed laparoscopically whenever possible, taking into account the condition of the woman and the complexity of the surgical procedure. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- role before: Surgical confirmation and treatment
- role after: Route for surgical treatment

### ectopic-pregnancy:19
Why: Added saved source sentences; text unchanged.
- evidence added: "Consider a transabdominal ultrasound scan for women with an enlarged uterus or other pelvic pathology, such as fibroids or an ovarian cyst. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:20
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not offer anti-D immunoglobulin prophylaxis as a treatment for ectopic pregnancy or miscarriage to women, trans men and non-binary people for an ectopic pregnancy, miscarriage or threatened miscarriage up to and including 11+6 weeks' gestation. If there is a discrepancy between length of gestation as measured from ultrasound and that calculated from last menstrual period, use the findings from ultrasound to guide management. [2026]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "Offer anti-D immunoglobulin prophylaxis at a dose of at least [dose omitted] ([dose omitted]) to women, trans men and non-binary people who are RhDnegative and are at 12+0 to 12+6 completed weeks of pregnancy and having medical management or a surgical procedure to manage ectopic pregnancy or miscarriage. [2026]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator removed: NG126: 1.18.1-1.18.2
- source locator added: NG126: 1.18.1; NG126: 1.18.2

### ectopic-pregnancy:28
Why: Added saved source sentences; text unchanged.
- evidence added: "Offer systemic methotrexate to women who:" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• have no significant pain and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• have an unruptured tubal ectopic pregnancy with an adnexal mass smaller than 35 mm with no visible heartbeat and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• have a serum hCG level less than 1,500 IU/litre and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• do not have an intrauterine pregnancy (as confirmed on an ultrasound scan) and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• are able to return for follow-up. Methotrexate should only be offered on a first visit when there is a definitive diagnosis of an ectopic pregnancy, and a viable intrauterine pregnancy has been excluded. Offer surgery where treatment with methotrexate is not acceptable to the woman. [2012, amended 2019]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "1.15 Medical and surgical management In April 2019, the use of methotrexate in recommendations 1.15.1 to 1.15.4 was off label. See NICE's information on prescribing medicines." (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator added: NG126: 1.15 (prescribing note)

### ectopic-pregnancy:29
Why: Added saved source sentences; text unchanged.
- evidence added: "Offer the choice of either methotrexate or surgical management to women with an ectopic pregnancy who have a serum hCG level of at least 1,500 IU/litre and less than 5,000 IU/litre, who are able to return for follow‑up and who meet all of the following criteria:" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:30
Why: Added saved source sentences; text unchanged.
- evidence added: "Do not offer anti-D immunoglobulin prophylaxis as a treatment for ectopic pregnancy or miscarriage to women, trans men and non-binary people for an ectopic pregnancy, miscarriage or threatened miscarriage up to and including 11+6 weeks' gestation. If there is a discrepancy between length of gestation as measured from ultrasound and that calculated from last menstrual period, use the findings from ultrasound to guide management. [2026]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "Offer anti-D immunoglobulin prophylaxis at a dose of at least [dose omitted] ([dose omitted]) to women, trans men and non-binary people who are RhDnegative and are at 12+0 to 12+6 completed weeks of pregnancy and having medical management or a surgical procedure to manage ectopic pregnancy or miscarriage. [2026]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator removed: NG126: 1.18.1-1.18.2
- source locator added: NG126: 1.18.1; NG126: 1.18.2

### ectopic-pregnancy:31
Why: Added saved source sentences; text unchanged.
- evidence added: "Offer surgery as a first-line treatment to women who are unable to return for follow-up after methotrexate treatment or who have any of the following:" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• an ectopic pregnancy and significant pain" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• an ectopic pregnancy with an adnexal mass of 35 mm or larger" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• an ectopic pregnancy with a fetal heartbeat visible on an ultrasound scan" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• an ectopic pregnancy and a serum hCG level of 5,000 IU/litre or more. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:33
Why: Added saved source sentences; text unchanged.
- evidence added: "Offer a salpingectomy to women undergoing surgery for an ectopic pregnancy unless they have other risk factors for infertility. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "Consider salpingotomy as an alternative to salpingectomy for women with risk factors for infertility such as contralateral tube damage. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "Inform women having a salpingotomy that up to 1 in 5 women may need further treatment. This treatment may include methotrexate and/or a salpingectomy. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator removed: NG126: 1.17.1-1.17.3
- source locator added: NG126: 1.17.1; NG126: 1.17.2; NG126: 1.17.3

### ectopic-pregnancy:34
Why: Added saved source sentences; text unchanged.
- evidence added: "Offer expectant management as an option to women who:" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• are clinically stable and pain free and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• have a tubal ectopic pregnancy measuring less than 35 mm with no visible heartbeat on transvaginal ultrasound scan and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• have serum hCG levels of 1,000 IU/L or less and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• have serum hCG levels above 1,000 IU/L and below 1,500 IU/L and" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• are able to return for follow-up. [2019]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator removed: NG126: 1.14.1-1.14.2
- source locator added: NG126: 1.14.1; NG126: 1.14.2

### ectopic-pregnancy:35
Why: Added saved source sentences; text unchanged.
- evidence added: "Give all women with an ectopic pregnancy oral and written information about:" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• the treatment options and what to expect during and after treatment" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• how they can contact a healthcare professional for advice after treatment if needed, and who this will be" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• where and when to get help in an emergency. See also recommendation 1.2.1 for details of further information that should be provided. [2012, amended 2019]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:24
Why: Added saved source sentences; text unchanged.
- evidence added: "For women with a tubal ectopic pregnancy being managed expectantly, repeat hCG levels on days 2, 4 and 7 after the original test and:" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• if hCG levels drop by 15% or more from the previous value on days 2, 4 and 7, then repeat weekly until a negative result (less than 20 IU/L) is obtained or" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "• if hCG levels do not fall by 15%, stay the same or rise from the previous value, review the woman's clinical condition and seek senior advice to help decide further management. [2019]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:25
Why: Added saved source sentences; text unchanged.
- evidence added: "For women with ectopic pregnancy who have had methotrexate, take 2 serum hCG measurements in the first week (days 4 and 7) after treatment and then 1 serum hCG measurement per week until a negative result is obtained. If hCG levels plateau or rise, reassess the woman's condition for further treatment. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

### ectopic-pregnancy:26
Why: Added saved source sentences; text unchanged.
- evidence added: "For women who have had a salpingotomy, take 1 serum hCG measurement at 7 days after surgery, then 1 serum hCG measurement per week until a negative result is obtained. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- evidence added: "Advise women who have had a salpingectomy that they should take a urine pregnancy test after 3 weeks. Advise women to return for further assessment if the test is positive. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)
- source locator removed: NG126: 1.17.4-1.17.5
- source locator added: NG126: 1.17.4; NG126: 1.17.5

### ectopic-pregnancy:27
Why: Added saved source sentences; text unchanged.
- evidence added: "The rate of recurrence is about 18.5% [Elson, 2016]." (https://cks.nice.org.uk/topics/ectopic-pregnancy/background-information/prognosis/)
- evidence added: "About 64–76% of women are able to have a subsequent spontaneous intrauterine pregnancy [de Bennetot, 2012; Fernandez, 2013]." (https://cks.nice.org.uk/topics/ectopic-pregnancy/background-information/prognosis/)
- evidence added: "Inform women who have had an ectopic pregnancy that they can self-refer to an early pregnancy assessment service in future pregnancies if they have any early concerns. [2012]" (https://www.nice.org.uk/guidance/ng126/resources/ectopic-pregnancy-and-miscarriage-diagnosis-and-initial-management-pdf-66141662244037)

package com.example.data.model

data class LiteratureCitation(
    val authors: String,
    val year: Int,
    val title: String,
    val journal: String,
    val citationDetails: String,
    val identifier: String, // DOI or PMID
    val studyDesign: String,
    val keyFinding: String
)

data class PopularCommunication(
    val authorOrOrganization: String,
    val titleOrPlatform: String,
    val reachAndFormat: String,
    val practicalTranslation: String
)

data class BibliographyTopic(
    val id: String,
    val topicTitle: String,
    val category: String,
    val summary: String,
    val primaryLiterature: List<LiteratureCitation>,
    val popularCommunications: List<PopularCommunication>,
    val clinicalSafetyNotes: String
)

object AnnotatedBibliography {

    val topics: List<BibliographyTopic> = listOf(
        BibliographyTopic(
            id = "bib_magnesium",
            topicTitle = "Magnesium Forms, Bioavailability & Neuromuscular Signaling",
            category = "Neuromuscular & Sleep",
            summary = "Elemental magnesium serves as an essential cofactor for over 300 enzymatic reactions, including ATP synthesis, neuromuscular transmission, and muscle contraction. Chelated forms (glycinate, malate, L-threonate) exhibit superior GI tolerance and tissue targeting compared to inorganic oxide or sulfate.",
            primaryLiterature = listOf(
                LiteratureCitation(
                    authors = "Abbasi B, Kimiagar M, Sadeghniiat K, Shirazi MM, Hedayati M, Rashidkhani B.",
                    year = 2012,
                    title = "The effect of magnesium supplementation on primary insomnia in elderly: A double-blind placebo-controlled clinical trial",
                    journal = "Journal of Research in Medical Sciences",
                    citationDetails = "17(12): 1161–1169",
                    identifier = "PMID: 23853635",
                    studyDesign = "Double-blind, placebo-controlled RCT (n=46)",
                    keyFinding = "500 mg elemental magnesium daily produced statistically significant increases in sleep time, sleep efficiency, and serum melatonin, alongside decreases in serum cortisol and Sleep Onset Latency."
                ),
                LiteratureCitation(
                    authors = "Garrison SR, Allan GM, O'Neill B, Korownyk C, Kolber MR.",
                    year = 2020,
                    title = "Magnesium for skeletal muscle cramps",
                    journal = "Cochrane Database of Systematic Reviews",
                    citationDetails = "2020(9): CD009402",
                    identifier = "DOI: 10.1002/14651858.CD009402.pub3",
                    studyDesign = "Systematic review and meta-analysis of 11 RCTs (n=735)",
                    keyFinding = "Magnesium therapy significantly decreased the frequency and intensity of nocturnal leg cramps in pregnancy cohorts, with individualized benefits in chronic neuromuscular spasm."
                ),
                LiteratureCitation(
                    authors = "Slutsky I, Abumaria N, Wu LJ, Huang C, Zhang L, Li B, Zhao X, Govindarajan A, Zhao MG, Zhuo M, Tonegawa S, Liu G.",
                    year = 2010,
                    title = "Enhancement of learning and memory by elevating brain magnesium",
                    journal = "Neuron",
                    citationDetails = "65(2): 165–177",
                    identifier = "DOI: 10.1016/j.neuron.2009.12.026",
                    studyDesign = "Preclinical and synaptic physiology investigation",
                    keyFinding = "Magnesium L-threonate (MgT) elevates cerebrospinal fluid magnesium concentrations by cross-blood-brain barrier transport, enhancing NMDA receptor signaling, synaptic plasticity, and spatial memory."
                ),
                LiteratureCitation(
                    authors = "Russell IJ, Michalek JE, Flechas JD, Abraham GE.",
                    year = 1995,
                    title = "Treatment of fibromyalgia syndrome with Super Malic: a randomized, double blind, placebo controlled, crossover pilot study",
                    journal = "Journal of Rheumatology",
                    citationDetails = "22(5): 953–958",
                    identifier = "PMID: 7674247",
                    studyDesign = "Double-blind, placebo-controlled crossover trial (n=24)",
                    keyFinding = "Dosing magnesium with malic acid (a Krebs cycle intermediate) demonstrated substantial reductions in fibromyalgia tender point pain and subjective fatigue at escalated doses."
                )
            ),
            popularCommunications = listOf(
                PopularCommunication(
                    authorOrOrganization = "Cort Johnson / Health Rising",
                    titleOrPlatform = "Magnesium in ME/CFS and Fibromyalgia: Forms, Dosing, and the Blood-Brain Barrier (2018)",
                    reachAndFormat = "Leading neuro-immune patient journalism portal; read by >200,000 monthly chronic illness patients",
                    practicalTranslation = "Synthesized clinical distinctions between sedating evening glycinate (glycine acts as an inhibitory neurotransmitter in the brainstem) versus daytime energizing malate, giving patients structured titration protocols."
                ),
                PopularCommunication(
                    authorOrOrganization = "Reddit Chronic Illness Communities (r/cfs, r/Fibromyalgia, r/ehlersdanlos)",
                    titleOrPlatform = "Aggregated User Titration Logs & GI Tolerance Surveys (2019–2024)",
                    reachAndFormat = "Community megathreads across >150,000 members",
                    practicalTranslation = "Identified widespread gastrointestinal intolerance to magnesium citrate and oxide, promoting chelated glycinate and malate as the community standard for chronic myofascial spasm and sleep maintenance."
                )
            ),
            clinicalSafetyNotes = "Caution in renal impairment (creatinine clearance <30 mL/min) due to hypermagnesemia risk. Space at least 2 hours away from bisphosphonates, levothyroxine, and tetracycline/quinolone antibiotics."
        ),
        BibliographyTopic(
            id = "bib_pots_autonomic",
            topicTitle = "POTS Hemodynamics, Volume Loading & Splanchnic Compression",
            category = "Autonomic & Cardiovascular",
            summary = "Postural Orthostatic Tachycardia Syndrome involves neuropathic, hyperadrenergic, or hypovolemic etiologies resulting in orthostatic intolerance. Intravascular volume expansion through sodium loading and mechanical counter-pressure mitigate venous pooling.",
            primaryLiterature = listOf(
                LiteratureCitation(
                    authors = "Sheldon RS, Grubb BP 2nd, Olshansky B, Shen WK, Calkins H, Brignole M, Raj SR, Krahn AD, Morillo CA, Stewart JM, Sutton R, Sandroni P.",
                    year = 2015,
                    title = "2015 Heart Rhythm Society Expert Consensus Statement on the Diagnosis and Treatment of Postural Tachycardia Syndrome, Inappropriate Sinus Tachycardia, and Vasovagal Syncope",
                    journal = "Heart Rhythm",
                    citationDetails = "12(6): e41–e63",
                    identifier = "DOI: 10.1016/j.hrthm.2015.03.029",
                    studyDesign = "Multi-society international expert clinical consensus statement",
                    keyFinding = "Defined POTS criteria (heart rate surge ≥30 bpm within 10 minutes of standing without orthostatic hypotension). Strongly recommended 8–10 g sodium/day, 2–3 L oral fluid, and compression garments."
                ),
                LiteratureCitation(
                    authors = "Bourne KM, Sheldon RS, Hall J, Lloyd M, Kogut K, Sheikh N, Jorge JG, Raj SR.",
                    year = 2021,
                    title = "Compression Garments Reduce Postural Tachycardia in Patients With Postural Tachycardia Syndrome",
                    journal = "Journal of the American College of Cardiology (JACC)",
                    citationDetails = "77(3): 285–296",
                    identifier = "DOI: 10.1016/j.jacc.2020.11.040",
                    studyDesign = "Randomized, sham-controlled, crossover trial (n=20)",
                    keyFinding = "Body compression encompassing the calves, thighs, and abdomen reduced standing heart rate by 17 bpm and significantly lowered orthostatic symptoms. Splanchnic/abdominal compression demonstrated superior hemodynamic benefit over lower-leg garments alone."
                ),
                LiteratureCitation(
                    authors = "Raj SR, Guzman JC, Harvey P, Shen WK, Morillo CA, Brignole M, Sutton R.",
                    year = 2020,
                    title = "Postural orthostatic tachycardia syndrome (POTS): Priorities for POTS care and research from a 2019 National Institutes of Health Expert Consensus Meeting",
                    journal = "Autonomic Neuroscience: Basic and Clinical",
                    citationDetails = "235: 102836",
                    identifier = "DOI: 10.1016/j.autneu.2021.102836",
                    studyDesign = "NIH-sponsored multi-disciplinary expert consensus report",
                    keyFinding = "Identified hypovolemia as a key pathophysiologic mechanism in >50% of POTS patients, validating acute oral volume loading (500 mL water ingested over 5 minutes) as an immediate pressor mechanism."
                )
            ),
            popularCommunications = listOf(
                PopularCommunication(
                    authorOrOrganization = "Dysautonomia International (dysautonomiainternational.org)",
                    titleOrPlatform = "POTS Lifestyle & Non-Pharmacological Management Patient Guidelines",
                    reachAndFormat = "Global non-profit reaching >500,000 patients and clinicians annually",
                    practicalTranslation = "Translated hemodynamic research into daily practical regimens: high-sodium electrolyte packets (1000 mg Na+ per 500 mL), abdominal shapewear, shower chairs to eliminate warm-bath vasodilation, and counter-maneuvers."
                ),
                PopularCommunication(
                    authorOrOrganization = "POTS UK & Standing Up to POTS",
                    titleOrPlatform = "Hydration, Sodium Titration & Exercise safely in POTS (Recumbent Pacing)",
                    reachAndFormat = "Patient charity publications, clinician guides, and peer-to-peer educational webinars",
                    practicalTranslation = "Popularized horizontal/recumbent conditioning (rowing, recumbent bike, floor Pilates) to protect against upright tachycardia and secondary deconditioning."
                )
            ),
            clinicalSafetyNotes = "High sodium protocols (5–10 g/day) require physician supervision and monitoring. Contraindicated in primary hypertension, renal failure, or congestive heart failure."
        ),
        BibliographyTopic(
            id = "bib_mcas_histamine",
            topicTitle = "Mast Cell Activation Syndrome & Dual Histamine Blockade",
            category = "Immunology & Mast Cells",
            summary = "Mast Cell Activation Syndrome (MCAS) involves aberrant episodic release of inflammatory mediators (histamine, tryptase, prostaglandins, leukotrienes). First-line stabilization centers on dual H1/H2 histamine receptor blockade and bioflavonoid mast-cell stabilization.",
            primaryLiterature = listOf(
                LiteratureCitation(
                    authors = "Afrin LB, Ackerley MB, Bluestein LS, Beer JH, Charlton P, Dempsey TT, Hermanson B, Joseph G, Molderings GJ, Mulder K, Novak N, O'Hara K, Page S, Pokharel AK, Schofield JR, Settle DC, Sullivan B, Weinstock LB, Wengenroth M, Zwönitzer R.",
                    year = 2020,
                    title = "Diagnosis of mast cell activation syndrome: a revisited proposal",
                    journal = "Diagnosis",
                    citationDetails = "8(1): 3–18",
                    identifier = "DOI: 10.1515/dx-2020-0005",
                    studyDesign = "Consensus criteria and clinical diagnostic proposal",
                    keyFinding = "Codified Consensus-2 criteria for MCAS: multi-system episodic mediator release (dermatologic, GI, respiratory, neurologic), laboratory mediator elevation, and clinical response to targeted mast cell stabilizers and antihistamines."
                ),
                LiteratureCitation(
                    authors = "Valent P, Akin C, Bonadonna P, Hartmann K, Brockow K, Niedoszytko M, Nedoszytko B, Siebenhaar F, Sperr WR, Oude Elberink HNG, Sotlar K, Schwaab J, Triggiani M, Horny HP, Metcalfe DD, Arock M.",
                    year = 2019,
                    title = "Proposed Diagnostic Algorithm for Patients with Suspected Mast Cell Activation Syndrome",
                    journal = "The Journal of Allergy and Clinical Immunology: In Practice",
                    citationDetails = "7(4): 1125–1133",
                    identifier = "DOI: 10.1016/j.jaip.2019.01.006",
                    studyDesign = "Consensus-1 diagnostic algorithm formulation",
                    keyFinding = "Defined baseline serum tryptase formula (20% + 2 ng/mL rise within 1–4 hours of acute event) and established trial responses to H1/H2 antihistamines, leukotriene inhibitors, and cromolyn."
                ),
                LiteratureCitation(
                    authors = "Weng Z, Zhang B, Asadi S, Sismanopoulos N, Butcher A, Fu X, Katsarou-Katsari A, Antoniou C, Theoharides TC.",
                    year = 2012,
                    title = "Quercetin is more effective than cromolyn in blocking human mast cell cytokine release and inhibits contact dermatitis and photosensitivity in humans",
                    journal = "PLoS ONE",
                    citationDetails = "7(3): e33805",
                    identifier = "DOI: 10.1371/journal.pone.0033805",
                    studyDesign = "In vitro and ex vivo cellular comparative study",
                    keyFinding = "Quercetin demonstrated superior potency compared to sodium cromoglicate in inhibiting secretion of histamine, IL-6, and IL-8 from activated human mast cells, stabilizing cell membranes."
                ),
                LiteratureCitation(
                    authors = "Maintz L, Novak N.",
                    year = 2007,
                    title = "Histamine and histamine intolerance",
                    journal = "The American Journal of Clinical Nutrition",
                    citationDetails = "85(5): 1185–1196",
                    identifier = "DOI: 10.1093/ajcn/85.5.1185",
                    studyDesign = "Comprehensive biochemical and clinical review",
                    keyFinding = "Characterized diamine oxidase (DAO) deficiency leading to biogenic amine accumulation from aged, fermented, or leftover foods, triggering systemic flushing, tachycardia, and headaches."
                )
            ),
            popularCommunications = listOf(
                PopularCommunication(
                    authorOrOrganization = "The Mast Cell Disease Society (TMS)",
                    titleOrPlatform = "Patient Emergency Preparedness & Treatment Protocol Reference Guides",
                    reachAndFormat = "Primary patient advocacy organization across USA and international chapters",
                    practicalTranslation = "Popularized dual H1 (e.g. cetirizine/fexofenadine) and H2 (famotidine) dosing, compounding dyes/fillers warnings, and acute flare protocols."
                ),
                PopularCommunication(
                    authorOrOrganization = "Swiss Interest Group Histamine Intolerance (SIGHI)",
                    titleOrPlatform = "The SIGHI Food Compatibility List & Cooking Protocols (histaminintoleranz.ch)",
                    reachAndFormat = "Worldwide standard reference downloaded by >1,000,000 patients and dietitians",
                    practicalTranslation = "Standardized 0–3 compatibility scoring of foods, advising immediate freezing of leftovers to prevent biogenic amine formation by microbial decarboxylation."
                )
            ),
            clinicalSafetyNotes = "H2 blockers (e.g. famotidine) decrease gastric acidity; long-term use can affect B12 and iron absorption. Quercetin inhibits CYP3A4 and can interact with cyclosporine and anticoagulants."
        ),
        BibliographyTopic(
            id = "bib_mecfs_pacing",
            topicTitle = "ME/CFS Energy Pacing & Post-Exertional Malaise (PEM)",
            category = "Neuroimmune & Energy",
            summary = "Myalgic Encephalomyelitis / Chronic Fatigue Syndrome involves cellular metabolic dysregulation and neuroinflammation. Post-Exertional Malaise (PEM)—a delayed pathological exacerbation of symptoms following exertion—is prevented primarily through pacing and horizontal rest.",
            primaryLiterature = listOf(
                LiteratureCitation(
                    authors = "Institute of Medicine (IOM) Committee on the Diagnostic Criteria for Myalgic Encephalomyelitis/Chronic Fatigue Syndrome.",
                    year = 2015,
                    title = "Beyond Myalgic Encephalomyelitis/Chronic Fatigue Syndrome: Redefining an Illness",
                    journal = "The National Academies Press",
                    citationDetails = "Washington, DC. 282 pages",
                    identifier = "DOI: 10.17226/19018",
                    studyDesign = "Congressionally mandated scientific consensus report reviewing >9,000 published studies",
                    keyFinding = "Formally renamed ME/CFS as a serious systemic neuro-immune condition. Identified Post-Exertional Malaise (PEM)—delayed worsening 24–72 hours after minor physical/cognitive exertion—as mandatory for diagnosis."
                ),
                LiteratureCitation(
                    authors = "National Institute for Health and Care Excellence (NICE).",
                    year = 2021,
                    title = "Myalgic encephalomyelitis (or encephalopathy)/chronic fatigue syndrome: diagnosis and management",
                    journal = "NICE Guideline",
                    citationDetails = "NG206",
                    identifier = "NICE Guideline NG206",
                    studyDesign = "Systematic guideline review and consensus",
                    keyFinding = "Explicitly rejected Graded Exercise Therapy (GET) and Lightning Process as ineffective and potentially harmful. Endorsed energy management and pacing within personal limits."
                ),
                LiteratureCitation(
                    authors = "Castro-Marrero J, Sáez-Francàs N, Segundo MJ, Calvo N, Faro M, Aliste L, de Sevilla TF, Alegre J.",
                    year = 2015,
                    title = "Does oral coenzyme Q10 plus NADH supplementation improve fatigue and biochemical parameters in chronic fatigue syndrome?",
                    journal = "Antioxidants & Redox Signaling",
                    citationDetails = "22(8): 679–685",
                    identifier = "DOI: 10.1089/ars.2014.6181",
                    studyDesign = "Randomized, double-blind, placebo-controlled clinical trial (n=73)",
                    keyFinding = "CoQ10 (200 mg) + NADH (20 mg) for 8 weeks produced statistically significant reductions in fatigue impact scores and improved peripheral cellular ATP levels."
                ),
                LiteratureCitation(
                    authors = "Davis HE, McCorkell L, Vogel JM, Topol EJ.",
                    year = 2023,
                    title = "Long COVID: major findings, mechanisms and recommendations",
                    journal = "Nature Reviews Microbiology",
                    citationDetails = "21(3): 133–146",
                    identifier = "DOI: 10.1038/s41579-022-00846-2",
                    studyDesign = "Comprehensive mechanistic and epidemiological review",
                    keyFinding = "Identified shared pathophysiology between Long COVID and ME/CFS, including endothelial damage, viral persistence, immune dysregulation, and PEM occurring in up to 75% of cohorts."
                )
            ),
            popularCommunications = listOf(
                PopularCommunication(
                    authorOrOrganization = "Bateman Horne Center (batemanhornecenter.org)",
                    titleOrPlatform = "Clinician Coalition Management Guide: 'Stop. Rest. Pace.' Protocols",
                    reachAndFormat = "Primary clinical training center for ME/CFS and Long COVID worldwide",
                    practicalTranslation = "Developed the Heart Rate Pacing protocol (calculating anaerobic threshold at (220 - age) * 0.55 to 0.60) to prevent cellular lactic acid spikes and subsequent delayed PEM crashes."
                ),
                PopularCommunication(
                    authorOrOrganization = "Christine Miserandino (butyoudontlooksick.com)",
                    titleOrPlatform = "The Spoon Theory (2003)",
                    reachAndFormat = "Viral sociological metaphor across millions of patients worldwide",
                    practicalTranslation = "Created the foundational vocabulary ('spoons') enabling patients to quantify discrete daily energy units and negotiate pacing boundaries with clinicians, employers, and family."
                )
            ),
            clinicalSafetyNotes = "Graded exercise programs that push through fatigue risk triggering severe, prolonged PEM relapses. Pacing requires tracking 24–72h delayed lag windows."
        ),
        BibliographyTopic(
            id = "bib_eds_hypermobility",
            topicTitle = "Ehlers-Danlos Syndromes: 2017 Criteria, 13 Subtypes & Joint Stability",
            category = "Connective Tissue & Hypermobility",
            summary = "Ehlers-Danlos Syndromes (EDS) are a group of heritable connective tissue disorders characterized by joint hypermobility, tissue fragility, and skin hyperextensibility. Management focuses on proprioceptive stabilization, closed-chain isometrics, and bracing.",
            primaryLiterature = listOf(
                LiteratureCitation(
                    authors = "Malfait F, Francomano C, Byers P, Belmont J, Berglund B, Black J, Bloom L, Bowen JM, Brady AF, Burrows NP, Castori M, Cohen H, Colombi M, Demirdas S, De Backer J, De Paepe A, Fournel-Gigleux S, Frank M, Ghali N, Giunta C, Grahame R, Hakim A, Jeunemaitre X, Keen R, Lavallee M, Miller RH, Pope FM, Hakim A.",
                    year = 2017,
                    title = "The 2017 international classification of the Ehlers-Danlos syndromes",
                    journal = "American Journal of Medical Genetics Part C: Seminars in Medical Genetics",
                    citationDetails = "175(1): 8–26",
                    identifier = "DOI: 10.1002/ajmg.c.31552",
                    studyDesign = "International Consortium Consensus Classification",
                    keyFinding = "Classified all 13 distinct EDS subtypes with their causative genetic markers (e.g., COL5A1/COL5A2 for cEDS, COL3A1 for vEDS, TNXB for clEDS, PLOD1 for kEDS, ADAMTS2 for dEDS), establishing strict clinical criteria for hEDS."
                ),
                LiteratureCitation(
                    authors = "Engelbert RHH, Juul-Kristensen B, Pacey V, de Wandele I, Smeenk S, Woinarosky N, Sabo S, Scheper MC, Russek L, Simmonds JV.",
                    year = 2017,
                    title = "The evidence-based rationale for physical therapy in Ehlers-Danlos syndromes—hypermobility type and hypermobility spectrum disorders",
                    journal = "American Journal of Medical Genetics Part C",
                    citationDetails = "175(1): 158–167",
                    identifier = "DOI: 10.1002/ajmg.c.31542",
                    studyDesign = "Systematic literature review and clinical guidelines",
                    keyFinding = "Advocated for closed-chain isometric resistance, neutral-joint proprioceptive training, and postural correction. Warned against passive end-range stretching and high-velocity spinal manipulation."
                ),
                LiteratureCitation(
                    authors = "Castori M, Tinkle B, Levy H, Grahame R, Malfait F, Hakim A.",
                    year = 2017,
                    title = "A framework for the classification of joint hypermobility and related conditions",
                    journal = "American Journal of Medical Genetics Part C",
                    citationDetails = "175(1): 148–157",
                    identifier = "DOI: 10.1002/ajmg.c.31539",
                    studyDesign = "Classification framework and diagnostic methodology",
                    keyFinding = "Bridged the diagnostic continuum between asymptomatic generalized joint hypermobility, Hypermobility Spectrum Disorders (HSD), and hypermobile EDS (hEDS)."
                )
            ),
            popularCommunications = listOf(
                PopularCommunication(
                    authorOrOrganization = "The Ehlers-Danlos Society (ehlers-danlos.com)",
                    titleOrPlatform = "Ehlers-Danlos Global Registry, Patient Diagnostic Checklists & ECHO Webinars",
                    reachAndFormat = "Global leading charity for EDS and HSD",
                    practicalTranslation = "Disseminated the 2017 hEDS diagnostic checklist directly to patients, empowering informed clinical consultations with geneticists and rheumatologists."
                ),
                PopularCommunication(
                    authorOrOrganization = "Jeannie Di Bon / The Zebra Club",
                    titleOrPlatform = "Hypermobility-Safe Movement: Integral Movement Method (IMM)",
                    reachAndFormat = "Mobile rehabilitation community with >50,000 hypermobile members",
                    practicalTranslation = "Pioneered micro-movement and somatic interoception exercises designed specifically to avoid micro-trauma, subluxations, and sensory nervous system panic in hypermobile bodies."
                )
            ),
            clinicalSafetyNotes = "High-velocity spinal manipulation (chiropractic adjustments) is contraindicated in craniocervical instability (CCI) or severe hypermobility. Patch-test all tape/bracing adhesives prior to prolonged use due to MCAS and fragile skin overlap."
        ),
        BibliographyTopic(
            id = "bib_ibs_gi",
            topicTitle = "IBS Smooth Muscle Relaxation, FODMAP Fermentation & Soluble Fiber",
            category = "Gastrointestinal",
            summary = "Irritable Bowel Syndrome involves visceral hypersensitivity, altered motility, and gut-brain axis signaling. Targeted interventions include enteric-coated peppermint oil for calcium-channel blockade, soluble non-fermentable fiber, and short-term FODMAP exclusion.",
            primaryLiterature = listOf(
                LiteratureCitation(
                    authors = "Ford AC, Sperber AD, Corsetti M, Camilleri M.",
                    year = 2020,
                    title = "American College of Gastroenterology (ACG) Monograph on the Management of Irritable Bowel Syndrome",
                    journal = "The American Journal of Gastroenterology",
                    citationDetails = "116(1): 17–44",
                    identifier = "DOI: 10.14309/ajg.0000000000001036",
                    studyDesign = "Clinical practice guideline with GRADE systematic evidence review",
                    keyFinding = "Formally recommended soluble fiber (psyllium) and enteric-coated peppermint oil as first-line therapies for global IBS symptom relief, abdominal pain, and bowel habit normalization."
                ),
                LiteratureCitation(
                    authors = "Khanna R, MacDonald JK, Levesque BG.",
                    year = 2014,
                    title = "Peppermint oil for the treatment of irritable bowel syndrome: a systematic review and meta-analysis",
                    journal = "Journal of Clinical Gastroenterology",
                    citationDetails = "48(6): 505–512",
                    identifier = "DOI: 10.1097/MCG.0b013e3182a88357",
                    studyDesign = "Systematic review and meta-analysis of 9 RCTs (n=726)",
                    keyFinding = "Peppermint oil was significantly superior to placebo with a Relative Risk of 2.23 for symptom improvement and Number Needed to Treat (NNT) of 4. Enteric coating prevented premature gastric release and reflux."
                ),
                LiteratureCitation(
                    authors = "Halmos EP, Power VA, Shepherd SJ, Gibson PR, Muir JG.",
                    year = 2014,
                    title = "A diet low in FODMAPs reduces symptoms in patients with irritable bowel syndrome",
                    journal = "Gastroenterology",
                    citationDetails = "146(1): 67–75",
                    identifier = "DOI: 10.1053/j.gastro.2013.09.046",
                    studyDesign = "Randomized, controlled, crossover feeding study (n=30)",
                    keyFinding = "A low-FODMAP diet reduced overall gastrointestinal symptom scores by >50% compared to typical Western diet, demonstrating direct mechanisms of luminal distension and gas production."
                )
            ),
            popularCommunications = listOf(
                PopularCommunication(
                    authorOrOrganization = "Monash University Department of Gastroenterology",
                    titleOrPlatform = "The Monash FODMAP App & Certification Laboratory (monashfodmap.com)",
                    reachAndFormat = "Pioneering laboratory used by millions of patients and registered dietitians globally",
                    practicalTranslation = "Laboratory-tested hundreds of raw and cooked ingredients for fermentable oligosaccharides, disaccharides, monosaccharides, and polyols, establishing the 3-phase elimination-reintroduction framework."
                )
            ),
            clinicalSafetyNotes = "Peppermint oil must be enteric-coated to prevent relaxation of the lower esophageal sphincter (LES) which exacerbates GERD. Psyllium requires ingestion with at least 250 mL of water to avoid esophageal obstruction."
        ),
        BibliographyTopic(
            id = "bib_metabolic_diabetes",
            topicTitle = "Metabolic Health: Postprandial Glucose & Myo-Inositol Signaling",
            category = "Metabolic & Endocrine",
            summary = "Postprandial glycemic spikes contribute to vascular oxidative stress, fatigue, and autonomic instability. Gentle muscular contractions stimulate non-insulin dependent GLUT4 glucose transport, while inositol isoforms regulate downstream insulin cascades.",
            primaryLiterature = listOf(
                LiteratureCitation(
                    authors = "Reynolds AN, Mann JI, Williams S, Venn BJ.",
                    year = 2016,
                    title = "Advice to walk after meals is more effective for lowering postprandial glycaemia in type 2 diabetes mellitus than advice to walk at any other time: a randomized crossover trial",
                    journal = "Diabetologia",
                    citationDetails = "59(12): 2572–2578",
                    identifier = "DOI: 10.1007/s00125-016-4085-2",
                    studyDesign = "Randomized crossover trial (n=41)",
                    keyFinding = "A 10-minute walk starting 5 minutes after dinner reduced postprandial glucose levels by 22% compared with walking at random intervals throughout the day."
                ),
                LiteratureCitation(
                    authors = "Unfer V, Facchinetti F, Orrù B, Giordani B, Nestler J.",
                    year = 2017,
                    title = "Myo-inositol effects in women with PCOS: a meta-analysis of randomized controlled trials",
                    journal = "Endocrine Connections",
                    citationDetails = "6(8): 647–658",
                    identifier = "DOI: 10.1530/EC-17-0243",
                    studyDesign = "Systematic review and meta-analysis of 9 RCTs (n=247)",
                    keyFinding = "Myo-inositol supplementation significantly lowered fasting insulin, HOMA-IR index, and improved cycle regularity and metabolic parameters in PCOS patients with negligible adverse events."
                )
            ),
            popularCommunications = listOf(
                PopularCommunication(
                    authorOrOrganization = "Beyond Type 1 / Beyond Type 2 (beyondtype1.org)",
                    titleOrPlatform = "Post-Meal Movement & Low-Impact Exercise Pacing for Glycemic Steadiness",
                    reachAndFormat = "International diabetes patient advocacy network",
                    practicalTranslation = "Published non-strenuous movement alternatives (seated calf raises, light dishwashing, post-meal stretches) enabling patients with autonomic or joint comorbidities to flatten glycemic spikes."
                )
            ),
            clinicalSafetyNotes = "In patients taking exogenous insulin or sulfonylureas, post-meal movement can accelerate hypoglycemia onset; blood glucose monitoring before and after trials is essential."
        ),
        BibliographyTopic(
            id = "bib_neurology_pain",
            topicTitle = "Mitochondrial & Cellular Energy: Riboflavin, CoQ10 & ALA in Neuropathy and Migraine",
            category = "Peripheral Nerve & Pain",
            summary = "Mitochondrial dysfunction and oxidative stress play causative roles in migraine aura, small fiber neuropathic burning, and fibromyalgia. Targeted nutraceuticals support mitochondrial electron transport chain (ETC) complex activity.",
            primaryLiterature = listOf(
                LiteratureCitation(
                    authors = "Holland S, Silberstein SD, Freitag F, Dodick DW, Argoff C, Ashman E.",
                    year = 2012,
                    title = "Evidence-based guideline update: NSAIDs and other complementary treatments for episodic migraine prevention in adults: Report of the Quality Standards Subcommittee of the AAN and the AHS",
                    journal = "Neurology",
                    citationDetails = "78(17): 1346–1353",
                    identifier = "DOI: 10.1212/WNL.0b013e3182535d0c",
                    studyDesign = "American Academy of Neurology Evidence-Based Clinical Guideline",
                    keyFinding = "Riboflavin (Vitamin B2, 400 mg daily) achieved Level B recommendation ('probably effective') for reducing migraine frequency and severity via mitochondrial ETC augmentation."
                ),
                LiteratureCitation(
                    authors = "Ziegler D, Ametov A, Barinov A, Dyck PJ, Gurieva I, Low PA, Munzel U, Yakhno N, Raz I, Novosadova M, Maus J, Samigullin R.",
                    year = 2006,
                    title = "Oral treatment with alpha-lipoic acid improves symptomatic diabetic polyneuropathy: The SYDNEY 2 trial",
                    journal = "Diabetes Care",
                    citationDetails = "29(11): 2365–2370",
                    identifier = "DOI: 10.2337/dc06-1216",
                    studyDesign = "Multicenter, randomized, double-blind, placebo-controlled trial (n=181)",
                    keyFinding = "Oral alpha-lipoic acid (600 mg once daily) significantly improved Total Symptom Scores for burning, lancinating nerve pain, and paresthesias over a 5-week trial."
                ),
                LiteratureCitation(
                    authors = "Porpora MG, Brunelli R, Costa G, Imperiale L, Krasnowska EK, Lundeberg T, Nofroni I, Piccioni MG, Pittaluga E, Ticino A, Parasassi T.",
                    year = 2013,
                    title = "A promise in the treatment of endometriosis: an observational cohort study on ovarian endometrioma reduction by N-acetylcysteine",
                    journal = "Evidence-Based Complementary and Alternative Medicine",
                    citationDetails = "2013: 240702",
                    identifier = "DOI: 10.1155/2013/240702",
                    studyDesign = "Prospective observational cohort study (n=92)",
                    keyFinding = "N-acetylcysteine (600 mg TID for 3 consecutive days/week) significantly reduced endometrioma cyst volume, pelvic pain, and need for laparoscopy."
                )
            ),
            popularCommunications = listOf(
                PopularCommunication(
                    authorOrOrganization = "American Migraine Foundation (AMF)",
                    titleOrPlatform = "Complementary and Alternative Medicine in Migraine Prevention (americanmigrainefoundation.org)",
                    reachAndFormat = "Leading migraine medical society educational foundation",
                    practicalTranslation = "Educated millions of migraine patients on the 'Green Light' evidence-based supplements: Magnesium (400–600 mg), Riboflavin (400 mg), and CoQ10 (100–300 mg), emphasizing multi-week trial horizons."
                ),
                PopularCommunication(
                    authorOrOrganization = "The Endometriosis Foundation of America (EndoFound)",
                    titleOrPlatform = "Patient Research Updates on NAC, Pelvic PT, and Systemic Anti-Inflammatory Nutrition",
                    reachAndFormat = "Worldwide clinical research and patient advocacy platform",
                    practicalTranslation = "Popularized pulsed NAC protocols for reducing pelvic pain and inflammatory flares in patient-led tracking cohorts."
                )
            ),
            clinicalSafetyNotes = "Alpha-lipoic acid can increase insulin sensitivity and lower blood glucose; monitor glucose when initiating. Riboflavin causes benign intense neon-yellow urine discoloration."
        )
    )

    fun generateFullTextDump(): String = buildString {
        appendLine("================================================================================")
        appendLine("SOMATRIX ANNOTATED EVIDENCE BIBLIOGRAPHY & PRIMARY SOURCE POOL")
        appendLine("================================================================================")
        appendLine("Generated directly from the Somatrix Evidence Vault.")
        appendLine("Contains fully cited peer-reviewed medical literature, clinical consensus guidelines,")
        appendLine("and popular patient-advocacy communications of those primary sources.")
        appendLine("All data stored 100% offline. Zero tracking. Zero cloud dependencies.")
        appendLine("================================================================================")
        appendLine()

        topics.forEachIndexed { index, topic ->
            appendLine("--------------------------------------------------------------------------------")
            appendLine("${index + 1}. ${topic.topicTitle.uppercase()}")
            appendLine("Category: ${topic.category}")
            appendLine("--------------------------------------------------------------------------------")
            appendLine(topic.summary)
            appendLine()
            appendLine("A. PRIMARY SCIENTIFIC & MEDICAL LITERATURE:")
            topic.primaryLiterature.forEachIndexed { pIdx, lit ->
                appendLine("   [${index + 1}.${pIdx + 1}] ${lit.authors} (${lit.year}).")
                appendLine("         \"${lit.title}\"")
                appendLine("         ${lit.journal}, ${lit.citationDetails}. ${lit.identifier}.")
                appendLine("         Study Design: ${lit.studyDesign}")
                appendLine("         Key Finding: ${lit.keyFinding}")
                appendLine()
            }
            appendLine("B. POPULAR COMMUNICATION & PATIENT ADVOCACY TRANSLATIONS:")
            topic.popularCommunications.forEachIndexed { cIdx, pop ->
                appendLine("   [${index + 1}.C${cIdx + 1}] Source: ${pop.authorOrOrganization}")
                appendLine("         Title / Platform: ${pop.titleOrPlatform}")
                appendLine("         Reach / Community: ${pop.reachAndFormat}")
                appendLine("         Translation & Implementation: ${pop.practicalTranslation}")
                appendLine()
            }
            appendLine("C. CLINICAL CAUTIONS & SAFETY NOTES:")
            appendLine("   ${topic.clinicalSafetyNotes}")
            appendLine()
            appendLine()
        }

        appendLine("================================================================================")
        appendLine("END OF SOMATRIX ANNOTATED BIBLIOGRAPHY DUMP")
        appendLine("================================================================================")
    }
}

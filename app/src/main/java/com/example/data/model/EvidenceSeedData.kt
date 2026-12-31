package com.example.data.model

object EvidenceSeedData {

    val entries: List<EvidenceEntry> = listOf(
        // MAGNESIUM FORMS (explicitly requested by user)
        EvidenceEntry(
            id = "ev_mag_glycinate",
            title = "Magnesium Glycinate for Cramps & Sleep",
            itemName = "Magnesium Glycinate",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "FIBRO,hEDS,HSD,ME_CFS,MIGRAINE,POTS",
            symptomTags = "Muscle Cramping,Joint Pain,Unrefreshing Sleep,Brain Fog",
            summary = "Chelated glycine-bound magnesium shows strong bioavailability and lower GI laxative risk. Clinical studies and community logs associate evening dosing with reduced nocturnal leg cramps, muscle tension, and improved sleep onset.",
            practicalNote = "Common trial range: 200–400 mg elemental magnesium 60–90 min before bed. Separate from thyroid meds and certain antibiotics by 2–4 hours.",
            sourceOrigin = "PubMed RCTs on sleep/cramps + chronic illness community consensus (r/eds, r/Fibromyalgia, public Discord)"
        ),
        EvidenceEntry(
            id = "ev_mag_malate",
            title = "Magnesium Malate for Daytime Muscle Pain",
            itemName = "Magnesium Malate",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.COMMUNITY_SIGNAL.name,
            conditionTags = "FIBRO,ME_CFS,hEDS,HSD",
            symptomTags = "Joint Pain,Muscle Cramping,Fatigue / Low Energy,Brain Fog",
            summary = "Frequently reported across fibromyalgia and ME/CFS communities as less sedating than glycinate, pairing magnesium with malic acid (involved in cellular ATP production) for daytime aching and myofascial tightness.",
            practicalNote = "Common trial range: 150–300 mg in the morning with food. Track onset within 45–120 minutes and watch for GI loosening.",
            sourceOrigin = "Aggregated Reddit (r/Fibromyalgia, r/cfs), Facebook support groups & Tumblr chronic pain logs"
        ),
        EvidenceEntry(
            id = "ev_mag_threonate",
            title = "Magnesium L-Threonate for Brain Fog",
            itemName = "Magnesium L-Threonate",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "ME_CFS,LONG_COVID,FIBRO,POTS,MIGRAINE",
            symptomTags = "Brain Fog,Unrefreshing Sleep",
            summary = "Formulated to cross the blood-brain barrier more efficiently than oxide or citrate. Small human trials show modest cognitive/executive-function and sleep-quality gains; mixed cost-benefit reports online.",
            practicalNote = "Typically split AM/PM (1–2 g compound / ~144 mg elemental). Check if worth the higher cost during your 7-day trial.",
            sourceOrigin = "Small clinical trials + patient forums (r/LongCovid, r/cfs)"
        ),

        // POTS & AUTONOMIC
        EvidenceEntry(
            id = "ev_pots_electrolytes",
            title = "Sodium + Fluid Volume Loading",
            itemName = "Electrolyte Solution (1000mg Na+)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "POTS,ME_CFS,hEDS,HSD,LONG_COVID",
            symptomTags = "Tachycardia / Racing HR,Dizziness / Presyncope,Orthostatic Intolerance,Brain Fog",
            summary = "Increasing intravascular volume via oral sodium and water measurably lowers standing heart-rate surges and presyncope in hypovolemic POTS cohorts. Often produces rapid relief.",
            practicalNote = "Typical onset: 15–45 minutes. Clinicians often advise 3–10 g salt/day with 2–3 L water unless contraindicated by hypertension or kidney disease.",
            sourceOrigin = "Heart Rhythm Society & Dysautonomia International consensus guidelines"
        ),
        EvidenceEntry(
            id = "ev_pots_compression",
            title = "Abdominal & Waist-High Compression",
            itemName = "Waist-High Compression (20–30 mmHg)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "POTS,hEDS,HSD,LIPEDEMA,ME_CFS",
            symptomTags = "Orthostatic Intolerance,Tachycardia / Racing HR,Dizziness / Presyncope,Fatigue / Low Energy",
            summary = "Abdominal/pelvic compression outperforms calf-only socks by reducing splanchnic blood pooling, directly improving orthostatic tolerance and cognitive clarity during upright tasks.",
            practicalNote = "Apply before rising or after brief horizontal rest. Track onset of calmer standing HR.",
            sourceOrigin = "JACC clinical trials + POTS specialist consensus"
        ),
        EvidenceEntry(
            id = "ev_trig_heat_shower",
            title = "Heat & Hot Showers Trigger Orthostatic Dip",
            itemName = "Heat / Hot Shower",
            direction = EvidenceDirection.TRIGGER.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "POTS,ME_CFS,MCAS,hEDS,MS",
            symptomTags = "Dizziness / Presyncope,Tachycardia / Racing HR,Fatigue / Low Energy,Flushing / Hives",
            summary = "Peripheral vasodilation in warm water drops venous return and triggers tachycardia, presyncope, and mast cell degranulation. Shower chairs and lukewarm water markedly reduce crashes.",
            practicalNote = "Watch for delayed 2–24h fatigue dip after hot bathing.",
            sourceOrigin = "Autonomic neurology guidelines + widespread community reports"
        ),

        // MCAS & HISTAMINE
        EvidenceEntry(
            id = "ev_mcas_h1h2",
            title = "Dual H1 + H2 Antihistamine Blockade",
            itemName = "H1 + H2 Antihistamine Protocol",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "MCAS,POTS,hEDS,LONG_COVID,ENDO",
            symptomTags = "Flushing / Hives,Nausea / GI Bloating,Brain Fog,Tachycardia / Racing HR",
            summary = "Combining non-sedating H1 blockers (e.g., cetirizine/fexofenadine) with H2 blockers (e.g., famotidine) dampens multisystem mast-cell flares across skin, gut, and vascular tone.",
            practicalNote = "Discuss dosing with your clinician. Many users log flare onset relief in 30–90 min during acute triggers.",
            sourceOrigin = "AAAAl / Mast Cell Society clinician papers + r/MCAS community reports"
        ),
        EvidenceEntry(
            id = "ev_mcas_quercetin",
            title = "Quercetin + Vitamin C Mast Cell Stabilizer",
            itemName = "Quercetin (500 mg) + Vit C",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "MCAS,LONG_COVID,ENDO,MIGRAINE",
            symptomTags = "Flushing / Hives,Nausea / GI Bloating,Brain Fog",
            summary = "In-vitro and small human studies suggest quercetin inhibits mast cell mediator release and stabilizes membranes when paired with buffered vitamin C. Community reviews report gradual multi-week benefit.",
            practicalNote = "Usually requires 1–4 weeks of consistent daily dosing; note any headaches or GI sensitivity.",
            sourceOrigin = "PLoS One mast cell study + patient logs (r/MCAS, Facebook groups)"
        ),
        EvidenceEntry(
            id = "ev_trig_histamine",
            title = "Leftovers & Fermented Foods Trigger Flares",
            itemName = "High-Histamine Food",
            direction = EvidenceDirection.TRIGGER.name,
            tier = EvidenceTier.COMMUNITY_SIGNAL.name,
            conditionTags = "MCAS,MIGRAINE,IBS,ENDO",
            symptomTags = "Flushing / Hives,Nausea / GI Bloating,Migraine / Light Sensitivity,Tachycardia / Racing HR",
            summary = "Aged cheeses, cured meats, fermented foods, and multi-day leftovers accumulate biogenic amines. Frequently linked to flushing, tachycardia, headaches, and delayed overnight insomnia.",
            practicalNote = "Check 0–24h lag correlation in My Patterns after eating leftovers or fermented drinks.",
            sourceOrigin = "Community aggregation across r/MCAS, Tumblr, Facebook Histamine groups"
        ),

        // ME/CFS & PACING
        EvidenceEntry(
            id = "ev_mecfs_pacing",
            title = "Aggressive Pre-Emptive Rest & HR Pacing",
            itemName = "Scheduled Horizontal Rest (15–20m)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "ME_CFS,LONG_COVID,POTS,FIBRO",
            symptomTags = "PEM / Crash,Fatigue / Low Energy,Brain Fog,Orthostatic Intolerance",
            summary = "Staying inside the personal energy envelope—resting horizontally in low-sensory quiet *before* exhaustion hits—remains the primary non-pharmacologic defense against Post-Exertional Malaise (PEM).",
            practicalNote = "Use Somatrix's 24h, 48h, and 72h lag analyzer to identify delayed PEM triggers.",
            sourceOrigin = "NICE NG206 ME/CFS guideline + CDC ME/CFS clinical guidance"
        ),
        EvidenceEntry(
            id = "ev_mecfs_coq10",
            title = "CoQ10 / Ubiquinol for Mitochondrial Support",
            itemName = "CoQ10 (Ubiquinol 100–200 mg)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "ME_CFS,FIBRO,LONG_COVID,MIGRAINE",
            symptomTags = "Fatigue / Low Energy,Brain Fog,Migraine / Light Sensitivity",
            summary = "Randomized studies in fibromyalgia and migraine show modest improvements in fatigue scores and headache frequency; ME/CFS and Long COVID patient reports describe subtle stamina gains over 4–8 weeks.",
            practicalNote = "Take with fat-containing food in the morning (can feel mildly activating if taken late).",
            sourceOrigin = "PubMed clinical trials + r/cfs & r/LongCovid community logs"
        ),
        EvidenceEntry(
            id = "ev_trig_overexertion",
            title = "Delayed PEM Crash (24–72h Lag)",
            itemName = "Physical Overexertion",
            direction = EvidenceDirection.TRIGGER.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "ME_CFS,LONG_COVID,FIBRO,POTS",
            symptomTags = "PEM / Crash,Brain Fog,Fatigue / Low Energy,Widespread Pain",
            summary = "Unlike healthy soreness, PEM characteristically spikes 24–72 hours after physical, cognitive, or emotional exertion, often accompanied by flu-like malaise, sore throat, and sensory intolerance.",
            practicalNote = "Compare 24h, 48h, and 72h lags in Patterns—same-day tracking alone misses PEM.",
            sourceOrigin = "IOM/NAM ME/CFS diagnostic criteria + patient-led research collaborative"
        ),

        // EDS / HYPERMOBILITY
        EvidenceEntry(
            id = "ev_eds_isometrics",
            title = "Low-Load Isometric Stability & KT Tape",
            itemName = "Joint Bracing / KT Tape / Isometrics",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "hEDS,HSD,cEDS,clEDS,kEDS,aEDS,mEDS",
            symptomTags = "Joint Pain,Subluxation,Muscle Cramping",
            summary = "Proprioceptive taping and gentle closed-chain isometric holds reduce micro-instability without stretching lax ligaments. Community logs stress adhesive testing first for MCAS/fragile skin subtypes (e.g., cEDS/dEDS).",
            practicalNote = "Caution: patch-test adhesives on fragile skin; skip rigid stretch regimens.",
            sourceOrigin = "EDS physical therapy literature + r/ehlersdanlos consensus"
        ),
        EvidenceEntry(
            id = "ev_eds_heat_ice",
            title = "Contrast Heat Pad vs. Cold Pack for Spasms",
            itemName = "Heat Pad / Cold Pack",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.COMMUNITY_SIGNAL.name,
            conditionTags = "hEDS,HSD,FIBRO,ENDO,CRPS",
            symptomTags = "Joint Pain,Muscle Cramping,Pelvic Pain,Widespread Pain",
            summary = "Warm compresses ease compensatory myofascial spasms around unstable joints and pelvic cramping, while brief cold packs calm acute subluxation inflammation. Widely cited for fast 10–20 min relief.",
            practicalNote = "Avoid extreme cold/heat in CRPS, Raynaud's, or Small Fiber Neuropathy with sensory loss.",
            sourceOrigin = "Community aggregation (r/ehlersdanlos, r/endometriosis, Tumblr spoonie logs)"
        ),

        // IBS & GI
        EvidenceEntry(
            id = "ev_ibs_peppermint",
            title = "Enteric-Coated Peppermint Oil",
            itemName = "Peppermint Oil (Enteric-Coated)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "IBS,ENDO,hEDS",
            symptomTags = "Abdominal Cramping,Nausea / GI Bloating",
            summary = "Meta-analyses consistently show enteric-coated peppermint oil relaxes intestinal smooth muscle via calcium-channel blockade, reducing cramping and urgency faster than many dietary changes.",
            practicalNote = "Take 30–60 min before meals; skip if prone to severe acid reflux.",
            sourceOrigin = "ACG Clinical Guideline for IBS + Cochrane/BMJ meta-analyses"
        ),
        EvidenceEntry(
            id = "ev_ibs_psyllium",
            title = "Soluble Fiber (Psyllium Husk)",
            itemName = "Psyllium Husk (Start Low)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "IBS,T2D,PCOS",
            symptomTags = "Nausea / GI Bloating,Abdominal Cramping,Blood Glucose Swing",
            summary = "Soluble, non-fermenting gel-forming fiber stabilizes stool consistency in IBS-C/M and flattens post-meal glucose spikes in Type 2 Diabetes and PCOS.",
            practicalNote = "Start tiny (1/2 tsp with full glass of water). Space 2 hours away from medications.",
            sourceOrigin = "ACG IBS guidelines + ADA nutrition consensus"
        ),
        EvidenceEntry(
            id = "ev_trig_fodmap",
            title = "High-FODMAP Fermentable Carbs",
            itemName = "High-FODMAP Food",
            direction = EvidenceDirection.TRIGGER.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "IBS,ENDO,hEDS",
            symptomTags = "Nausea / GI Bloating,Abdominal Cramping,Fatigue / Low Energy",
            summary = "Garlic, onion, apples, wheat, and legumes rapidly ferment in sensitive GI tracts, pulling water in and driving bloating, gas, and cramping—often 4–24 hours later.",
            practicalNote = "Short-term elimination followed by structured reintroduction identifies exact groups.",
            sourceOrigin = "Monash University clinical trials"
        ),

        // DIABETES T1D / T2D & METABOLIC
        EvidenceEntry(
            id = "ev_dm_postmeal_walk",
            title = "10-Minute Gentle Post-Meal Movement",
            itemName = "Gentle 10m Walk / Leg Shifts",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "T1D,T2D,PCOS",
            symptomTags = "Blood Glucose Swing,Fatigue / Low Energy",
            summary = "Light post-meal muscle contraction stimulates insulin-independent glucose uptake (GLUT4), flattening glycemic peaks. ME/CFS or POTS overlap users often substitute seated calf pumps.",
            practicalNote = "Caution: skip upright walking during acute PEM crashes or severe POTS tachycardia.",
            sourceOrigin = "Sports Medicine meta-analysis + ADA standards of care"
        ),

        // WEATHER & HORMONAL TRIGGERS
        EvidenceEntry(
            id = "ev_trig_baro_drop",
            title = "Falling Barometric Pressure & Flare Onset",
            itemName = "Barometric Drop",
            direction = EvidenceDirection.TRIGGER.name,
            tier = EvidenceTier.COMMUNITY_SIGNAL.name,
            conditionTags = "MIGRAINE,FIBRO,hEDS,HSD,POTS,CRPS,ME_CFS",
            symptomTags = "Joint Pain,Migraine / Light Sensitivity,Brain Fog,Widespread Pain",
            summary = "Drops exceeding 4–6 hPa in 6–12 hours are among the most widely logged community triggers for migraine aura, joint aching, cranial pressure, and autonomic heaviness.",
            practicalNote = "Enable Somatrix's Hybrid Barometer to correlate real hPa swings with your symptom log.",
            sourceOrigin = "Migraine clinical observational studies + r/migraine, r/fibromyalgia, Discord logs"
        ),
        EvidenceEntry(
            id = "ev_trig_luteal",
            title = "Late Luteal / Menstrual Hormone Dip",
            itemName = "Menstrual / Luteal Shift",
            direction = EvidenceDirection.TRIGGER.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "POTS,MCAS,hEDS,HSD,ENDO,PCOS,MIGRAINE,ME_CFS",
            symptomTags = "Joint Pain,Subluxation,Flushing / Hives,Tachycardia / Racing HR,Migraine / Light Sensitivity,Pelvic Pain",
            summary = "Progesterone shifts increase ligament laxity and baseline heart rate, while estrogen drops can heighten mast-cell reactivity, menstrual migraine, and pelvic inflammation.",
            practicalNote = "Compare luteal-week Stability Scores across 2–3 cycles to prepare extra pacing/electrolytes.",
            sourceOrigin = "Gynecologic/autonomic case series + extensive patient tracking cohorts"
        ),

        // UNDERSERVED CONDITIONS HIGHLIGHTS
        EvidenceEntry(
            id = "ev_endo_nac",
            title = "N-Acetylcysteine (NAC) for Endometriosis & Inflammation",
            itemName = "NAC (600 mg)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "ENDO,PCOS,LONG_COVID,ME_CFS",
            symptomTags = "Pelvic Pain,Fatigue / Low Energy,Brain Fog",
            summary = "Small Italian observational and clinical studies report reduced endometrioma volume and pelvic pain with pulsed NAC protocols; also widely trialed as a glutathione precursor.",
            practicalNote = "Check with your clinician—some regimens pulse 3 days on / 4 days off.",
            sourceOrigin = "PubMed observational cohort + r/Endo community experiences"
        ),
        EvidenceEntry(
            id = "ev_mig_b2",
            title = "Riboflavin (Vitamin B2) for Migraine Prevention",
            itemName = "Vitamin B2 / Riboflavin (400 mg)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "MIGRAINE,ME_CFS",
            symptomTags = "Migraine / Light Sensitivity,Fatigue / Low Energy",
            summary = "Supported by American Academy of Neurology guidelines for lowering monthly migraine frequency via mitochondrial energy support. Harmless bright-yellow urine is expected.",
            practicalNote = "Typically evaluated over 4–12 weeks; log weekly check-ins to spot gradual trend shifts.",
            sourceOrigin = "AAN migraine prevention guideline + RCTs"
        ),
        EvidenceEntry(
            id = "ev_sfn_ala",
            title = "Alpha-Lipoic Acid (ALA) for Nerve Burning",
            itemName = "R-Alpha Lipoic Acid",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "SFN,T1D,T2D,CRPS",
            symptomTags = "Nerve Burning / Tingling,Widespread Pain",
            summary = "Clinical trials in diabetic neuropathy show antioxidant protection reducing burning, tingling, and electric-shock discomfort over consistent multi-week use.",
            practicalNote = "Can lower blood glucose slightly in diabetes—monitor closely when starting.",
            sourceOrigin = "Neurology & diabetes clinical trials"
        ),
        EvidenceEntry(
            id = "ev_sjogren_xyli",
            title = "Preservative-Free Drops & Xylitol Melts",
            itemName = "PF Lubricating Drops / Xylitol Discs",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "SJOGREN,hEDS,MCAS",
            symptomTags = "Dry Eyes / Mouth,Unrefreshing Sleep",
            summary = "Preservative-free tear vials prevent corneal irritation from daily use, while overnight xylitol discs maintain moisture and reduce dental decay risk.",
            practicalNote = "Fast relief (5–15 min onset). Keep xylitol strictly away from pets.",
            sourceOrigin = "Sjögren's Foundation clinical care guidelines"
        ),
        EvidenceEntry(
            id = "ev_pcos_inositol",
            title = "Myo-Inositol for Metabolic Balance",
            itemName = "Myo-Inositol (2000 mg)",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.PEER_REVIEWED.name,
            conditionTags = "PCOS,T2D",
            symptomTags = "Blood Glucose Swing,Fatigue / Low Energy",
            summary = "Strong RCT evidence supports myo-inositol for improving insulin sensitivity, cycle regularity, and energy steadiness in PCOS with fewer GI effects than metformin.",
            practicalNote = "Mix in water with breakfast/dinner; evaluate across 4–8 weekly check-ins.",
            sourceOrigin = "International PCOS guideline meta-analyses"
        ),
        EvidenceEntry(
            id = "ev_trig_sensory",
            title = "Fluorescent Light & Noise Overload",
            itemName = "Stress / Sensory Load",
            direction = EvidenceDirection.TRIGGER.name,
            tier = EvidenceTier.COMMUNITY_SIGNAL.name,
            conditionTags = "ME_CFS,MIGRAINE,FIBRO,POTS,CRPS",
            symptomTags = "Migraine / Light Sensitivity,Brain Fog,PEM / Crash,Tachycardia / Racing HR",
            summary = "High sensory load consumes cognitive energy rapidly in neuro-autonomic illnesses. Sunglasses, ear filtering, and Somatrix's OLED True-Black theme reduce strain during flares.",
            practicalNote = "Track whether early sensory breaks shorten afternoon dips.",
            sourceOrigin = "Public Discord pacing communities, r/cfs, r/migraine"
        ),
        EvidenceEntry(
            id = "ev_lipedema_mld",
            title = "Manual Lymphatic Drainage / Elevation",
            itemName = "Legs-Up Elevation / Gentle MLD",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.CLINICAL_CONSENSUS.name,
            conditionTags = "LIPEDEMA,POTS,hEDS,HS",
            symptomTags = "Joint Pain,Widespread Pain,Dizziness / Presyncope,Orthostatic Intolerance",
            summary = "Gentle skin-stretch lymphatic flow and 10–15 min leg elevation relieve tissue heaviness and tenderness in lipedema while boosting venous return in POTS.",
            practicalNote = "Typical onset: 15–30 min of lighter limb sensation.",
            sourceOrigin = "Lipedema & vascular rehabilitation consensus"
        ),
        EvidenceEntry(
            id = "ev_electrolyte_salt_cap",
            title = "Buffered Salt Capsules (Stomach-Safe)",
            itemName = "Buffered Salt Capsules",
            direction = EvidenceDirection.INTERVENTION.name,
            tier = EvidenceTier.COMMUNITY_SIGNAL.name,
            conditionTags = "POTS,hEDS,ME_CFS",
            symptomTags = "Dizziness / Presyncope,Tachycardia / Racing HR,Nausea / GI Bloating",
            summary = "Patients who experience nausea from straight salt tablets frequently tolerate buffered capsules taken alongside 250–500 mL of water for rapid morning volume support.",
            practicalNote = "Always pair with ample water; check sodium limits with your clinician.",
            sourceOrigin = "r/POTS, Dysautonomia Facebook & Tumblr logs"
        )
    )
}

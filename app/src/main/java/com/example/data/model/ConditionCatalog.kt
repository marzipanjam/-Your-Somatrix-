package com.example.data.model

data class ConditionDefinition(
    val code: String,
    val name: String,
    val category: String,
    val geneticMarker: String = "",
    val shortCode: String = code
)

object ConditionCatalog {

    val allConditions: List<ConditionDefinition> = listOf(
        // Hypermobility & All 13 EDS Subtypes (2017 International Classification + genetic markers)
        ConditionDefinition("HSD", "Hypermobility Spectrum Disorder (HSD)", "Connective Tissue", "Clinical spectrum"),
        ConditionDefinition("hEDS", "Hypermobile EDS (hEDS)", "EDS Subtypes (All 13)", "Unknown (clinical)"),
        ConditionDefinition("cEDS", "Classical EDS (cEDS)", "EDS Subtypes (All 13)", "COL5A1, COL5A2 (rare COL1A1)"),
        ConditionDefinition("vEDS", "Vascular EDS (vEDS)", "EDS Subtypes (All 13)", "COL3A1 (rare COL1A1)"),
        ConditionDefinition("clEDS", "Classical-like EDS (clEDS)", "EDS Subtypes (All 13)", "TNXB"),
        ConditionDefinition("dEDS", "Dermatosparaxis EDS (dEDS)", "EDS Subtypes (All 13)", "ADAMTS2"),
        ConditionDefinition("kEDS", "Kyphoscoliotic EDS (kEDS)", "EDS Subtypes (All 13)", "PLOD1, FKBP14"),
        ConditionDefinition("aEDS", "Arthrochalasia EDS (aEDS)", "EDS Subtypes (All 13)", "COL1A1, COL1A2"),
        ConditionDefinition("cvEDS", "Cardiac-valvular EDS (cvEDS)", "EDS Subtypes (All 13)", "COL1A2"),
        ConditionDefinition("pEDS", "Periodontal EDS (pEDS)", "EDS Subtypes (All 13)", "C1R, C1S"),
        ConditionDefinition("BCS", "Brittle Cornea Syndrome (BCS)", "EDS Subtypes (All 13)", "ZNF469, PRDM5"),
        ConditionDefinition("spEDS", "Spondylodysplastic EDS (spEDS)", "EDS Subtypes (All 13)", "B4GALT7, B3GALT6, SLC39A13"),
        ConditionDefinition("mcEDS", "Musculocontractural EDS (mcEDS)", "EDS Subtypes (All 13)", "CHST14, DSE"),
        ConditionDefinition("mEDS", "Myopathic EDS (mEDS)", "EDS Subtypes (All 13)", "COL12A1"),

        // Core Multisystem Conditions
        ConditionDefinition("POTS", "POTS (Postural Orthostatic Tachycardia)", "Core Conditions"),
        ConditionDefinition("MCAS", "MCAS (Mast Cell Activation Syndrome)", "Core Conditions"),
        ConditionDefinition("ME_CFS", "ME/CFS (Myalgic Encephalomyelitis / Chronic Fatigue Syndrome)", "Core Conditions", shortCode = "ME/CFS"),
        ConditionDefinition("FIBRO", "Fibromyalgia", "Core Conditions"),
        ConditionDefinition("IBS", "IBS (Irritable Bowel Syndrome)", "Core Conditions"),
        ConditionDefinition("T1D", "Type 1 Diabetes", "Core Conditions"),
        ConditionDefinition("T2D", "Type 2 Diabetes", "Core Conditions"),

        // Suggested Underserved Chronic Conditions
        ConditionDefinition("LONG_COVID", "Long COVID / Post-Viral Syndrome", "Underserved Conditions"),
        ConditionDefinition("ENDO", "Endometriosis & Adenomyosis", "Underserved Conditions"),
        ConditionDefinition("PCOS", "PCOS (Polycystic Ovary Syndrome)", "Underserved Conditions"),
        ConditionDefinition("SJOGREN", "Sjögren's Disease", "Underserved Conditions"),
        ConditionDefinition("SFN", "Small Fiber Neuropathy", "Underserved Conditions"),
        ConditionDefinition("CRPS", "CRPS (Complex Regional Pain Syndrome)", "Underserved Conditions"),
        ConditionDefinition("MIGRAINE", "Migraine & Vestibular Migraine", "Underserved Conditions"),
        ConditionDefinition("HS", "Hidradenitis Suppurativa", "Underserved Conditions"),
        ConditionDefinition("LIPEDEMA", "Lipedema", "Underserved Conditions")
    )

    val symptomPresets: List<Pair<String, String>> = listOf(
        "Brain Fog" to "Neuro",
        "Fatigue / Low Energy" to "Energy",
        "PEM / Crash" to "Energy",
        "Muscle Cramping" to "Musculoskeletal",
        "Joint Pain" to "Musculoskeletal",
        "Subluxation" to "Musculoskeletal",
        "Tachycardia / Racing HR" to "Autonomic",
        "Dizziness / Presyncope" to "Autonomic",
        "Orthostatic Intolerance" to "Autonomic",
        "Flushing / Hives" to "Immune / Mast Cell",
        "Nausea / GI Bloating" to "GI",
        "Abdominal Cramping" to "GI",
        "Blood Glucose Swing" to "Metabolic",
        "Migraine / Light Sensitivity" to "Neuro",
        "Nerve Burning / Tingling" to "Neuro",
        "Unrefreshing Sleep" to "Sleep",
        "Temperature Dysregulation" to "Autonomic",
        "Widespread Pain" to "Musculoskeletal",
        "Pelvic Pain" to "Gynecologic",
        "Dry Eyes / Mouth" to "Autoimmune"
    )

    val triggerPresets: List<Pair<String, String>> = listOf(
        "Prolonged Standing" to "Posture / Heat",
        "Heat / Hot Shower" to "Posture / Heat",
        "Mental Overexertion" to "Exertion",
        "Physical Overexertion" to "Exertion",
        "Poor Sleep" to "Sleep",
        "High-Histamine Food" to "Food",
        "High-FODMAP Food" to "Food",
        "Carb / Sugar Spike" to "Food",
        "Dehydration / Low Salt" to "Hydration",
        "Barometric Drop" to "Weather",
        "Strong Fragrance / Smoke" to "Environment",
        "Stress / Sensory Load" to "Stress",
        "Menstrual / Luteal Shift" to "Hormonal",
        "Missed Dose" to "Medication",
        "Viral / Immune Stress" to "Immune"
    )

    val somaticCheckTags: List<String> = listOf(
        "Jaw clenched",
        "Shoulders raised",
        "Thirsty / need salt",
        "Temp shift",
        "Need horizontal rest",
        "Shallow breathing",
        "Eye / sensory strain",
        "Hunger cue muted"
    )

    val edsCriteriaTransparencyNote: String =
        "Somatrix includes Hypermobility Spectrum Disorder (HSD) and all 13 Ehlers-Danlos Syndrome subtypes with their published genetic markers regardless of ongoing debates surrounding diagnostic cutoffs and clinical criteria revisions from the Ehlers-Danlos Society. " +
        "Patient-facing tracking should document what you actually experience—including suspected, overlapping, or clinically disputed presentations—so you and your clinician have longitudinal evidence rather than being excluded by shifting gatekeeping criteria."
}

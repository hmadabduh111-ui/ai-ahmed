package com.electromind.ai.data

enum class KbSection(val key: String, val labelEn: String, val labelAr: String) {
    COMPONENTS("COMPONENTS", "Components", "المكونات"),
    CIRCUITS("CIRCUITS", "Circuits", "الدوائر"),
    DEVICES("DEVICES", "Devices", "الأجهزة"),
    MEASUREMENTS("MEASUREMENTS", "Measurements", "القياسات"),
    FAULTS("FAULTS", "Faults", "الأعطال"),
    THEORY("THEORY", "Laws & Theory", "القوانين");

    companion object {
        fun fromKey(raw: String?): KbSection {
            val normalized = raw?.trim()?.uppercase() ?: ""
            return entries.firstOrNull { it.key == normalized } ?: COMPONENTS
        }
    }
}

enum class KbCategory(
    val key: String,
    val section: KbSection,
    val labelEn: String,
    val labelAr: String
) {
    PASSIVES("PASSIVES", KbSection.COMPONENTS, "Resistors & Capacitors", "المقاومات والمكثفات"),
    MAGNETICS("MAGNETICS", KbSection.COMPONENTS, "Inductors & Transformers", "الملفات والمحولات"),
    SEMICONDUCTORS("SEMICONDUCTORS", KbSection.COMPONENTS, "Diodes & Transistors", "الدايودات والترانزستورات"),
    ICS("ICS", KbSection.COMPONENTS, "Integrated Circuits (IC)", "الدوائر المتكاملة IC"),
    ELECTROMECH_SENSORS("ELECTROMECH_SENSORS", KbSection.COMPONENTS, "Relays, Fuses & Sensors", "الحماية والريليهات والحساسات"),
    CIRCUITS("CIRCUITS", KbSection.CIRCUITS, "Electronic Circuits", "الدوائر الإلكترونية"),
    DEVICES("DEVICES", KbSection.DEVICES, "Devices & Appliances", "الأجهزة الإلكترونية"),
    TOOLS_MEASUREMENTS("TOOLS_MEASUREMENTS", KbSection.MEASUREMENTS, "Tools & Measurements", "أجهزة القياس والفحص"),
    FAULTS("FAULTS", KbSection.FAULTS, "Faults & Diagnostics", "الأعطال والتشخيص"),
    LAWS_THEORY("LAWS_THEORY", KbSection.THEORY, "Laws & Theories", "القوانين والنظريات");

    companion object {
        fun fromKey(raw: String?): KbCategory {
            val normalized = raw?.trim()?.uppercase() ?: ""
            return entries.firstOrNull { it.key == normalized } ?: when (normalized) {
                "PASSIVE" -> PASSIVES
                "POWER_BATTERY" -> DEVICES
                "FUNDAMENTALS" -> LAWS_THEORY
                "MEASUREMENTS" -> TOOLS_MEASUREMENTS
                else -> PASSIVES
            }
        }
    }
}

enum class LibraryFilterMode(val labelEn: String, val labelAr: String) {
    ALL("All", "الكل"),
    FAVORITES("Favorites", "المفضلة"),
    RECENT("Recent", "المتصفحة حديثاً")
}

data class KnowledgeArticle(
    val id: Long = 0L,
    val slug: String,
    val section: KbSection,
    val category: KbCategory,
    val titleEn: String,
    val titleAr: String,
    val symbolText: String = "",
    val illustrationKey: String = "ic",
    val aliases: String = "",
    val summaryEn: String,
    val summaryAr: String,
    val principleEn: String = "",
    val principleAr: String = "",
    val typesEn: String = "",
    val typesAr: String = "",
    val pinsEn: String = "",
    val pinsAr: String = "",
    val specsEn: String = "",
    val specsAr: String = "",
    val usesEn: String = "",
    val usesAr: String = "",
    val faultsEn: String = "",
    val faultsAr: String = "",
    val testingEn: String = "",
    val testingAr: String = "",
    val examplesEn: String = "",
    val examplesAr: String = "",
    val similarEn: String = "",
    val similarAr: String = "",
    val sources: String = "",
    val confidenceNoteEn: String = "",
    val confidenceNoteAr: String = "",
    val isCustomImported: Boolean = false
)

data class ChatSession(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val messageCount: Int = 0
)

data class ChatMessage(
    val id: Long = 0L,
    val sessionId: Long,
    val role: String, // "user" or "assistant"
    val content: String,
    val references: List<String> = emptyList(),
    val isSafetyWarning: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

package com.nithyan.japacounter.domain.model

data class SadhanaTask(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val targetValue: Int = 1,
    val unit: String = "Yes/No",
    val category: String = "General",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class SadhanaRecord(
    val id: Long = 0,
    val sadhanaTaskId: Long,
    val date: String, // "yyyy-MM-dd"
    val isCompleted: Boolean = false,
    val achievedValue: Int = 0,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class SadhanaItem(
    val task: SadhanaTask,
    val record: SadhanaRecord?
) {
    val isCompleted: Boolean
        get() = record?.isCompleted == true

    val achievedValue: Int
        get() = record?.achievedValue ?: 0
}

data class SadhanaSuggestion(
    val title: String,
    val description: String,
    val category: String,
    val defaultTarget: Int = 1,
    val defaultUnit: String = "Yes/No"
)

val DEFAULT_SADHANA_SUGGESTIONS = listOf(
    SadhanaSuggestion(
        title = "Bhagavad Gita Reading",
        description = "Daily reading of Srimad Bhagavad Gita chapters or verses",
        category = "Reading",
        defaultTarget = 1,
        defaultUnit = "Yes/No"
    ),
    SadhanaSuggestion(
        title = "Bhagavatham Reading",
        description = "Daily study of Srimad Bhagavatham cantos and purports",
        category = "Reading",
        defaultTarget = 1,
        defaultUnit = "Yes/No"
    ),
    SadhanaSuggestion(
        title = "Mangala Harathi",
        description = "Attending or performing morning Mangala Aarti",
        category = "Worship",
        defaultTarget = 1,
        defaultUnit = "Yes/No"
    ),
    SadhanaSuggestion(
        title = "Tulsi Puja & Aarti",
        description = "Worship and offering obeisances to Tulsi Maharani",
        category = "Worship",
        defaultTarget = 1,
        defaultUnit = "Yes/No"
    ),
    SadhanaSuggestion(
        title = "Sandhyavandanam & Gayatri",
        description = "Traditional tri-sandhya prayers and Gayatri recitation",
        category = "Traditional",
        defaultTarget = 3,
        defaultUnit = "Times"
    ),
    SadhanaSuggestion(
        title = "Morning Meditation / Dhyana",
        description = "Quiet japa meditation and mindfulness practice",
        category = "Meditation",
        defaultTarget = 20,
        defaultUnit = "Minutes"
    ),
    SadhanaSuggestion(
        title = "Vishnu Sahasranamam Reading",
        description = "Recitation or listening of 1000 names of Lord Vishnu",
        category = "Chanting",
        defaultTarget = 1,
        defaultUnit = "Yes/No"
    ),
    SadhanaSuggestion(
        title = "Hanuman Chalisa",
        description = "Daily recitation of Hanuman Chalisa",
        category = "Chanting",
        defaultTarget = 1,
        defaultUnit = "Times"
    ),
    SadhanaSuggestion(
        title = "Brahma Muhurta Wakeup",
        description = "Rising early before sunrise for spiritual practice",
        category = "Routine",
        defaultTarget = 1,
        defaultUnit = "Yes/No"
    ),
    SadhanaSuggestion(
        title = "Temple Visit / Darshan",
        description = "Visiting temple for deity darshan and parikrama",
        category = "Worship",
        defaultTarget = 1,
        defaultUnit = "Yes/No"
    ),
    SadhanaSuggestion(
        title = "Gita Sloka Memorization",
        description = "Reciting or memorizing Sanskrit slokas",
        category = "Chanting",
        defaultTarget = 5,
        defaultUnit = "Slokas"
    ),
    SadhanaSuggestion(
        title = "Ekadashi / Fasting Vrata",
        description = "Observing grain fast and increased spiritual activity on Ekadashi",
        category = "Vrata",
        defaultTarget = 1,
        defaultUnit = "Yes/No"
    )
)

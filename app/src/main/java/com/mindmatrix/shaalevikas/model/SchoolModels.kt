package com.mindmatrix.shaalevikas.model

// Data model for a school repair need
data class Need(
    val id: Int,
    val title: String,
    val description: String,
    val category: String, // e.g., "Infrastructure", "Furniture", "Electronics"
    val costEstimate: Double,
    val amountCollected: Double = 0.0,
    val photoUrl: String? = null,
    val beforePhotoUrl: String? = null,
    val afterPhotoUrl: String? = null,
    val priority: String = "Medium", // High, Medium, Low
    val status: String = "Open", // Open, InProgress, Completed
    val createdDate: String,
    val completedDate: String? = null
)

// Data model for a donor
data class Donor(
    val id: Int,
    val name: String,
    val donationType: String, // "Funds" or "Items"
    val amountOrItems: String, // "₹5000" or "5 sets of paints"
    val needId: Int, // Which need they contributed to
    val date: String,
    val photoUrl: String? = null,
    val message: String? = null
)

// Data model for school information
data class School(
    val name: String,
    val location: String,
    val headmaster: String,
    val contactEmail: String,
    val contactPhone: String,
    val description: String
)

// Collection wrapper
data class SchoolData(
    val school: School,
    val needs: List<Need>,
    val donors: List<Donor>
)

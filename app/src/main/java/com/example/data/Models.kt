package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CategoryKey(val key: String, val displayName: String, val zoneTitle: String) {
    FARMER("farmer", "Farmers & Agriculture", "Farmer Zone"),
    WOMEN("women", "Women Empowerment", "Shakti Zone"),
    BUSINESS("business", "Small Business & MSME", "MSME & Biz HUD"),
    LABOUR("labour", "Labour & Workers Welfare", "Shramik Shield");

    companion object {
        fun fromKey(raw: String?): CategoryKey? =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) }
    }
}

enum class AppLanguage(val code: String, val nativeLabel: String, val shortLabel: String, val localeTag: String) {
    ENGLISH("en", "English", "EN", "en-IN"),
    KANNADA("kn", "ಕನ್ನಡ", "ಕನ್ನಡ", "kn-IN"),
    HINDI("hi", "हिन्दी", "हिन्दी", "hi-IN");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: ENGLISH
    }
}

enum class SchemeStatus(val key: String, val label: String) {
    OPEN("open", "Open"),
    UPCOMING("upcoming", "Upcoming"),
    CLOSED("closed", "Closed"),
    VERIFICATION_PENDING("verification_pending", "Verify Status");

    companion object {
        fun fromKey(raw: String?): SchemeStatus =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: VERIFICATION_PENDING
    }
}

enum class CategoryTab {
    HOME,
    SCHEMES,
    CHATBOT,
    EXPERT_HELP
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val age: Long = 30L,
    val gender: String = "prefer_not",
    val occupation: String = "farmer",
    val state: String = "Karnataka",
    val district: String = "",
    val preferredLanguage: String = "en",
    val selectedCategory: String = "",
    val profileComplete: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedScheme(
    @DocumentId val docId: String = "",
    val schemeId: String = "",
    val category: String = "",
    val title: String = "",
    val officialUrl: String = "",
    @ServerTimestamp val savedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val docId: String = "",
    val category: String = "",
    val role: String = "user",
    val text: String = "",
    val language: String = "en",
    val sourceDomain: String = "",
    val sourceUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchemeItem(
    @DocumentId val docId: String = "",
    val seedId: String = "",
    val category: String = "",
    val subCategory: String = "",
    val title: String = "",
    val department: String = "",
    val description: String = "",
    val eligibility: String = "",
    val benefits: String = "",
    val documents: String = "",
    val datesInfo: String = "",
    val instructions: String = "",
    val officialUrl: String = "",
    val sourceDomain: String = "",
    val status: String = "open",
    val lastVerifiedDate: String = "2026-12-20",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val stableId: String get() = docId.ifBlank { seedId }
}

@Keep
@IgnoreExtraProperties
data class ExpertItem(
    @DocumentId val docId: String = "",
    val category: String = "",
    val name: String = "",
    val designation: String = "",
    val department: String = "",
    val expertise: String = "",
    val serviceArea: String = "",
    val phone: String = "",
    val verifiedSource: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchemeUpdateProposal(
    @DocumentId val docId: String = "",
    val category: String = "",
    val schemeTitle: String = "",
    val summary: String = "",
    val sourceUrl: String = "",
    val status: String = "pending",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CitizenInquiry(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val userName: String = "",
    val category: String = "",
    val question: String = "",
    val draftReply: String = "",
    val approvedReply: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val docId: String = "",
    val category: String = "all",
    val title: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLogItem(
    @DocumentId val docId: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val target: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

const val BOOTSTRAPPED_ADMIN_EMAIL = "adilpashaa066@gmail.com"

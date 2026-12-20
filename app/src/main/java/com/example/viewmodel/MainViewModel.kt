package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AuditLogItem
import com.example.data.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.CategoryKey
import com.example.data.CategoryTab
import com.example.data.ChatMessage
import com.example.data.CitizenInquiry
import com.example.data.ExpertItem
import com.example.data.GeminiAiRepository
import com.example.data.JanasevaRepository
import com.example.data.LocalPrefsStore
import com.example.data.NotificationItem
import com.example.data.SavedScheme
import com.example.data.SchemeItem
import com.example.data.SchemeUpdateProposal
import com.example.data.UserProfile
import com.example.data.VerifiedSeedData
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppRoute {
    data object ProfileSetup : AppRoute
    data object CategorySelection : AppRoute
    data class CategoryWorkspace(val category: CategoryKey, val tab: CategoryTab = CategoryTab.HOME) : AppRoute
    data object AdminCentre : AppRoute
}

data class ChatUiState(
    val isStreaming: Boolean = false,
    val streamingText: String = "",
    val error: String? = null
)

class MainViewModel(
    private val uid: String,
    private val repository: JanasevaRepository,
    private val aiRepository: GeminiAiRepository,
    private val localPrefs: LocalPrefsStore
) : ViewModel() {

    private val authUser = Firebase.auth.currentUser
    val isAdminUser: Boolean =
        authUser?.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)

    private val _currentRoute = MutableStateFlow<AppRoute?>(null)
    val currentRoute: StateFlow<AppRoute?> = _currentRoute.asStateFlow()

    private val _activeLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val activeLanguage: StateFlow<AppLanguage> = _activeLanguage.asStateFlow()

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _profileLoaded = MutableStateFlow(false)
    val profileLoaded: StateFlow<Boolean> = _profileLoaded.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _chatUiState = MutableStateFlow(ChatUiState())
    val chatUiState: StateFlow<ChatUiState> = _chatUiState.asStateFlow()

    private val _adminBusy = MutableStateFlow(false)
    val adminBusy: StateFlow<Boolean> = _adminBusy.asStateFlow()

    private val _adminMessage = MutableStateFlow<String?>(null)
    val adminMessage: StateFlow<String?> = _adminMessage.asStateFlow()

    private fun <T> safeFlow(
        stream: kotlinx.coroutines.flow.Flow<T>,
        fallback: T
    ): StateFlow<T> = stream
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w("MainViewModel", "Stream fallback triggered: ${firestoreError?.message ?: error.message}")
            emit(fallback)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), fallback)

    val cloudSchemes: StateFlow<List<SchemeItem>> = safeFlow(repository.observeSchemes(uid), emptyList())
    val cloudExperts: StateFlow<List<ExpertItem>> = safeFlow(repository.observeExperts(uid), emptyList())
    val cloudNotifications: StateFlow<List<NotificationItem>> = safeFlow(repository.observeNotifications(uid), emptyList())
    val savedSchemes: StateFlow<List<SavedScheme>> = safeFlow(repository.observeSavedSchemes(uid), emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = safeFlow(repository.observeChatMessages(uid), emptyList())
    val myInquiries: StateFlow<List<CitizenInquiry>> = safeFlow(repository.observeMyInquiries(uid), emptyList())

    // Admin streams (active only if signed-in user matches admin role)
    val adminUsers: StateFlow<List<UserProfile>> =
        if (isAdminUser) safeFlow(repository.observeAllUsersForAdmin(uid), emptyList())
        else MutableStateFlow(emptyList())

    val adminInquiries: StateFlow<List<CitizenInquiry>> =
        if (isAdminUser) safeFlow(repository.observeAllInquiriesForAdmin(uid), emptyList())
        else MutableStateFlow(emptyList())

    val adminSchemeUpdates: StateFlow<List<SchemeUpdateProposal>> =
        if (isAdminUser) safeFlow(repository.observeSchemeUpdatesForAdmin(uid), emptyList())
        else MutableStateFlow(emptyList())

    val adminAuditLogs: StateFlow<List<AuditLogItem>> =
        if (isAdminUser) safeFlow(repository.observeAuditLogsForAdmin(uid), emptyList())
        else MutableStateFlow(emptyList())

    init {
        viewModelScope.launch {
            val savedLang = localPrefs.preferredLanguage.first()
            _activeLanguage.value = savedLang
            val localCat = localPrefs.selectedCategory.first()

            repository.observeProfile(uid)
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    Log.e("MainViewModel", "Failed to load profile", error)
                    emit(null)
                }
                .collect { prof ->
                    _profile.value = prof
                    if (!_profileLoaded.value) {
                        _profileLoaded.value = true
                        if (prof != null) {
                            _activeLanguage.value = AppLanguage.fromCode(prof.preferredLanguage)
                            localPrefs.savePreferredLanguage(_activeLanguage.value)
                        }
                        val cat = CategoryKey.fromKey(prof?.selectedCategory?.ifBlank { localCat })
                        _currentRoute.value = when {
                            cat != null && (prof?.profileComplete == true || localCat.isNotBlank()) ->
                                AppRoute.CategoryWorkspace(cat, CategoryTab.HOME)
                            prof?.profileComplete == true -> AppRoute.CategorySelection
                            else -> AppRoute.ProfileSetup
                        }
                    }
                }
        }
    }

    fun schemesFor(category: CategoryKey): List<SchemeItem> {
        val remote = cloudSchemes.value.filter { it.category == category.key }
        return if (remote.isNotEmpty()) remote else VerifiedSeedData.schemesFor(category)
    }

    fun expertsFor(category: CategoryKey): List<ExpertItem> {
        val remote = cloudExperts.value.filter { it.category == category.key }
        return if (remote.isNotEmpty()) remote else VerifiedSeedData.expertsFor(category)
    }

    fun notificationsFor(category: CategoryKey): List<NotificationItem> {
        val remote = cloudNotifications.value.filter {
            it.category == "all" || it.category == category.key
        }
        return if (remote.isNotEmpty()) remote else VerifiedSeedData.defaultNotificationsFor(category)
    }

    fun setLanguage(language: AppLanguage) {
        _activeLanguage.value = language
        viewModelScope.launch {
            localPrefs.savePreferredLanguage(language)
            repository.updatePreferredLanguage(language, _profile.value != null)
        }
    }

    fun saveProfileAndContinue(
        fullName: String,
        age: Long,
        gender: String,
        occupation: String,
        state: String,
        district: String,
        language: AppLanguage,
        returnToWorkspace: Boolean
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            _activeLanguage.value = language
            localPrefs.savePreferredLanguage(language)
            val result = repository.saveProfile(
                fullName = fullName,
                age = age,
                gender = gender,
                occupation = occupation,
                state = state,
                district = district,
                language = language,
                selectedCategory = _profile.value?.selectedCategory,
                profileExists = _profile.value != null
            )
            _isSaving.value = false
            result.onSuccess {
                _statusBanner.value = "Profile saved."
                val existingCat = CategoryKey.fromKey(_profile.value?.selectedCategory)
                _currentRoute.value = if (returnToWorkspace && existingCat != null) {
                    AppRoute.CategoryWorkspace(existingCat, CategoryTab.HOME)
                } else {
                    AppRoute.CategorySelection
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to save profile."
            }
        }
    }

    fun selectCategory(category: CategoryKey) {
        viewModelScope.launch {
            localPrefs.saveSelectedCategory(category.key)
            _currentRoute.value = AppRoute.CategoryWorkspace(category, CategoryTab.HOME)
            repository.updateSelectedCategory(category, _profile.value != null)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not sync category."
                }
        }
    }

    fun switchTab(category: CategoryKey, tab: CategoryTab) {
        _chatUiState.value = ChatUiState()
        _currentRoute.value = AppRoute.CategoryWorkspace(category, tab)
    }

    fun navigateToProfileSetup() {
        _currentRoute.value = AppRoute.ProfileSetup
    }

    fun navigateToCategorySelection() {
        _currentRoute.value = AppRoute.CategorySelection
    }

    fun navigateToAdminCentre() {
        _currentRoute.value = AppRoute.AdminCentre
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun clearAdminMessage() {
        _adminMessage.value = null
    }

    fun toggleSaveScheme(scheme: SchemeItem) {
        viewModelScope.launch {
            val isSaved = savedSchemes.value.any { it.schemeId == scheme.stableId }
            repository.toggleSaveScheme(scheme, isSaved)
                .onSuccess {
                    _statusBanner.value = if (isSaved) "Removed from saved schemes." else "Scheme saved to your profile."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Unable to update saved scheme."
                }
        }
    }

    fun sendChatMessage(category: CategoryKey, question: String) {
        val clean = question.trim()
        if (clean.isEmpty() || _chatUiState.value.isStreaming) return
        val lang = _activeLanguage.value
        val categorySchemes = schemesFor(category)
        val categoryExperts = expertsFor(category)
        val historySnapshot = chatMessages.value.filter { it.category == category.key }

        viewModelScope.launch {
            _chatUiState.value = ChatUiState(isStreaming = true, streamingText = "", error = null)
            repository.saveChatMessage(category, "user", clean, lang)
                .onFailure { err -> Log.w("MainViewModel", "User chat save skipped: ${err.message}") }

            val replyResult = aiRepository.streamCategoryReply(
                category = category,
                language = lang,
                history = historySnapshot,
                userQuestion = clean,
                schemes = categorySchemes,
                experts = categoryExperts,
                onChunk = { partial ->
                    _chatUiState.value = ChatUiState(isStreaming = true, streamingText = partial, error = null)
                }
            )

            replyResult.onSuccess { reply ->
                val matchedScheme = categorySchemes.firstOrNull {
                    reply.contains(it.sourceDomain, ignoreCase = true) ||
                        reply.contains(it.title, ignoreCase = true)
                }
                repository.saveChatMessage(
                    category = category,
                    role = "model",
                    text = reply,
                    language = lang,
                    sourceDomain = matchedScheme?.sourceDomain.orEmpty(),
                    sourceUrl = matchedScheme?.officialUrl.orEmpty()
                )
                _chatUiState.value = ChatUiState(isStreaming = false, streamingText = "", error = null)
            }.onFailure { err ->
                _chatUiState.value = ChatUiState(
                    isStreaming = false,
                    streamingText = "",
                    error = err.localizedMessage ?: "Unable to reach Gemini AI right now."
                )
            }
        }
    }

    fun clearChatError() {
        _chatUiState.value = _chatUiState.value.copy(error = null)
    }

    fun submitInquiry(category: CategoryKey, question: String) {
        viewModelScope.launch {
            val name = _profile.value?.fullName ?: authUser?.displayName ?: "Citizen"
            repository.submitInquiry(name, category, question)
                .onSuccess { _statusBanner.value = "Inquiry sent for admin review." }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Could not send inquiry." }
        }
    }

    // ---- Admin Operations ----

    fun adminSeedCatalog() {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminSeedInitialCatalog()
                .onSuccess { _adminMessage.value = "Synced verified schemes & helplines to Firestore." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Sync failed." }
            _adminBusy.value = false
        }
    }

    fun adminSaveScheme(scheme: SchemeItem) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminSaveScheme(scheme)
                .onSuccess { _adminMessage.value = "Scheme saved & published." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Failed to save scheme." }
            _adminBusy.value = false
        }
    }

    fun adminSaveExpert(expert: ExpertItem) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminSaveExpert(expert)
                .onSuccess { _adminMessage.value = "Verified expert desk saved." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Failed to save expert." }
            _adminBusy.value = false
        }
    }

    fun adminRunAiSchemeMonitor(category: CategoryKey) {
        viewModelScope.launch {
            _adminBusy.value = true
            val aiRes = aiRepository.generateSchemeReviewSummary(category, schemesFor(category))
            aiRes.onSuccess { summary ->
                val targetScheme = schemesFor(category).firstOrNull()
                repository.adminCreateUpdateProposal(
                    category = category,
                    schemeTitle = targetScheme?.title ?: category.displayName,
                    summary = summary,
                    sourceUrl = targetScheme?.officialUrl.orEmpty()
                ).onSuccess {
                    _adminMessage.value = "AI submitted a pending verification proposal for review."
                }.onFailure { err ->
                    _adminMessage.value = err.localizedMessage ?: "Failed to queue AI proposal."
                }
            }.onFailure { err ->
                _adminMessage.value = err.localizedMessage ?: "AI monitoring failed."
            }
            _adminBusy.value = false
        }
    }

    fun adminReviewProposal(updateId: String, approved: Boolean) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminReviewUpdateProposal(updateId, approved)
                .onSuccess {
                    _adminMessage.value = if (approved) "Proposal approved & logged." else "Proposal rejected."
                }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Review action failed." }
            _adminBusy.value = false
        }
    }

    fun adminDraftInquiryReply(inquiry: CitizenInquiry) {
        viewModelScope.launch {
            _adminBusy.value = true
            val allSchemes = CategoryKey.entries.flatMap { schemesFor(it) }
            aiRepository.draftAdminInquiryReply(inquiry, allSchemes)
                .onSuccess { draft ->
                    repository.adminUpdateInquiryReply(inquiry.docId, draft, null, "draft_ready")
                        .onSuccess { _adminMessage.value = "AI reply drafted. Review & approve before sending." }
                        .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Failed to store draft." }
                }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "AI draft failed." }
            _adminBusy.value = false
        }
    }

    fun adminApproveInquiryReply(inquiryId: String, finalReply: String) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminUpdateInquiryReply(inquiryId, finalReply, finalReply, "replied")
                .onSuccess { _adminMessage.value = "Approved reply sent to citizen." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Approval failed." }
            _adminBusy.value = false
        }
    }

    fun adminPublishNotification(category: String, title: String, body: String) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminPublishNotification(category, title, body)
                .onSuccess { _adminMessage.value = "Notification published." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Publish failed." }
            _adminBusy.value = false
        }
    }

    fun adminUpdateNotification(notificationId: String, category: String, title: String, body: String) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminUpdateNotification(notificationId, category, title, body)
                .onSuccess { _adminMessage.value = "Bulletin updated." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Update failed." }
            _adminBusy.value = false
        }
    }

    fun adminDeleteScheme(scheme: SchemeItem) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminDeleteScheme(scheme.stableId)
                .onSuccess {
                    _adminMessage.value = "Scheme deleted."
                    _statusBanner.value = "Scheme deleted by admin."
                }
                .onFailure { err ->
                    _adminMessage.value = err.localizedMessage ?: "Delete failed."
                    _statusBanner.value = err.localizedMessage ?: "Delete failed."
                }
            _adminBusy.value = false
        }
    }

    fun adminDeleteExpert(expert: ExpertItem) {
        viewModelScope.launch {
            _adminBusy.value = true
            val id = expert.docId.ifBlank { expert.name }
            repository.adminDeleteExpert(id)
                .onSuccess { _adminMessage.value = "Helpline desk deleted." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Delete failed." }
            _adminBusy.value = false
        }
    }

    fun adminDeleteNotification(notificationId: String) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminDeleteNotification(notificationId)
                .onSuccess { _adminMessage.value = "Bulletin deleted." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Delete failed." }
            _adminBusy.value = false
        }
    }

    fun adminDeleteProposal(updateId: String) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminDeleteProposal(updateId)
                .onSuccess { _adminMessage.value = "AI proposal deleted." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Delete failed." }
            _adminBusy.value = false
        }
    }

    fun adminDeleteInquiry(inquiryId: String) {
        viewModelScope.launch {
            _adminBusy.value = true
            repository.adminDeleteInquiry(inquiryId)
                .onSuccess { _adminMessage.value = "Inquiry deleted." }
                .onFailure { err -> _adminMessage.value = err.localizedMessage ?: "Delete failed." }
            _adminBusy.value = false
        }
    }
}

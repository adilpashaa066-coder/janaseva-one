package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class JanasevaRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud data.")

    private fun currentUserEmail(): String = auth.currentUser?.email.orEmpty()

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun safeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { UUID.randomUUID().toString() }

    private fun <T> Flow<T>.handleStreamError(
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // ---- Citizen Profile ----

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "Blank UID" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamError(OperationType.GET, path, uid)
        )
    }

    suspend fun saveProfile(
        fullName: String,
        age: Long,
        gender: String,
        occupation: String,
        state: String,
        district: String,
        language: AppLanguage,
        selectedCategory: String?,
        profileExists: Boolean
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val safeName = fullName.trim().take(100)
            val safeState = state.trim().take(80)
            val safeDistrict = district.trim().take(80)
            val safeAge = age.coerceIn(14L, 120L)
            val safeGender = gender.takeIf { it in listOf("prefer_not", "male", "female", "other") } ?: "prefer_not"
            val safeOcc = occupation.takeIf { it in listOf("farmer", "women_shg", "msme", "labour") } ?: "farmer"
            require(safeName.isNotEmpty()) { "Full name is required." }
            require(safeState.length >= 2) { "State is required." }
            require(safeDistrict.isNotEmpty()) { "District is required." }

            if (profileExists) {
                val updates = mutableMapOf<String, Any?>(
                    "fullName" to safeName,
                    "age" to safeAge,
                    "gender" to safeGender,
                    "occupation" to safeOcc,
                    "state" to safeState,
                    "district" to safeDistrict,
                    "preferredLanguage" to language.code,
                    "profileComplete" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (selectedCategory != null) {
                    updates["selectedCategory"] = selectedCategory
                }
                docRef.update(updates.filterValues { it != null }).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to safeName,
                    "email" to currentUserEmail().take(160),
                    "age" to safeAge,
                    "gender" to safeGender,
                    "occupation" to safeOcc,
                    "state" to safeState,
                    "district" to safeDistrict,
                    "preferredLanguage" to language.code,
                    "selectedCategory" to (selectedCategory ?: ""),
                    "profileComplete" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (profileExists) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSelectedCategory(category: CategoryKey, profileExists: Boolean): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            if (profileExists) {
                docRef.update(
                    mapOf(
                        "selectedCategory" to category.key,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to (auth.currentUser?.displayName?.take(100)?.ifBlank { "Citizen" } ?: "Citizen"),
                        "email" to currentUserEmail().take(160),
                        "age" to 30L,
                        "gender" to "prefer_not",
                        "occupation" to when (category) {
                            CategoryKey.FARMER -> "farmer"
                            CategoryKey.WOMEN -> "women_shg"
                            CategoryKey.BUSINESS -> "msme"
                            CategoryKey.LABOUR -> "labour"
                        },
                        "state" to "Karnataka",
                        "district" to "Bengaluru",
                        "preferredLanguage" to "en",
                        "selectedCategory" to category.key,
                        "profileComplete" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(language: AppLanguage, profileExists: Boolean): Result<Unit> {
        if (!profileExists) return Result.success(Unit)
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "preferredLanguage" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // ---- Saved Schemes ----

    fun observeSavedSchemes(uid: String): Flow<List<SavedScheme>> = flow {
        val path = "users/$uid/savedSchemes"
        emitAll(
            db.collection("users").document(uid).collection("savedSchemes")
                .snapshots()
                .map { snap -> snap.toObjects(SavedScheme::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    suspend fun toggleSaveScheme(scheme: SchemeItem, currentlySaved: Boolean): Result<Unit> {
        var docPath = "users/unknown/savedSchemes"
        return try {
            val uid = requireUserId()
            val id = safeDocId(scheme.stableId)
            val docRef = db.collection("users").document(uid).collection("savedSchemes").document(id)
            docPath = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "schemeId" to id,
                        "category" to scheme.category,
                        "title" to scheme.title.take(160),
                        "officialUrl" to scheme.officialUrl.take(500),
                        "savedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlySaved) OperationType.DELETE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ---- Chat History ----

    fun observeChatMessages(uid: String): Flow<List<ChatMessage>> = flow {
        val path = "users/$uid/chatMessages"
        emitAll(
            db.collection("users").document(uid).collection("chatMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    suspend fun saveChatMessage(
        category: CategoryKey,
        role: String,
        text: String,
        language: AppLanguage,
        sourceDomain: String = "",
        sourceUrl: String = ""
    ): Result<Unit> {
        var docPath = "users/unknown/chatMessages"
        return try {
            val uid = requireUserId()
            val id = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val docRef = db.collection("users").document(uid).collection("chatMessages").document(id)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "category" to category.key,
                "role" to role,
                "text" to text.trim().take(6000),
                "language" to language.code,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (sourceDomain.isNotBlank()) payload["sourceDomain"] = sourceDomain.take(120)
            if (sourceUrl.isNotBlank()) payload["sourceUrl"] = sourceUrl.take(500)
            docRef.set(payload.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ---- Public (Signed-in Read) Catalogs ----

    fun observeSchemes(uid: String): Flow<List<SchemeItem>> = flow {
        val path = "schemes"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(SchemeItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    fun observeExperts(uid: String): Flow<List<ExpertItem>> = flow {
        val path = "experts"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(ExpertItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> = flow {
        val path = "notifications"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    // ---- Citizen Inquiries ----

    fun observeMyInquiries(uid: String): Flow<List<CitizenInquiry>> = flow {
        val path = "inquiries"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(CitizenInquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    suspend fun submitInquiry(
        userName: String,
        category: CategoryKey,
        question: String
    ): Result<Unit> {
        var docPath = "inquiries"
        return try {
            val uid = requireUserId()
            val cleanQ = question.trim().take(1500)
            require(cleanQ.length >= 3) { "Please enter your question." }
            val id = "inq_${System.currentTimeMillis()}"
            val docRef = db.collection("inquiries").document(id)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.trim().take(100).ifBlank { "Citizen" },
                    "category" to category.key,
                    "question" to cleanQ,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ---- Admin-Only Streams & Operations ----

    fun observeAllUsersForAdmin(uid: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    fun observeAllInquiriesForAdmin(uid: String): Flow<List<CitizenInquiry>> = flow {
        val path = "inquiries"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(CitizenInquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    fun observeSchemeUpdatesForAdmin(uid: String): Flow<List<SchemeUpdateProposal>> = flow {
        val path = "schemeUpdates"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(SchemeUpdateProposal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    fun observeAuditLogsForAdmin(uid: String): Flow<List<AuditLogItem>> = flow {
        val path = "auditLogs"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(AuditLogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamError(OperationType.LIST, path, uid)
        )
    }

    suspend fun adminSeedInitialCatalog(): Result<Unit> {
        return try {
            val uid = requireUserId()
            VerifiedSeedData.allSchemes.forEach { s ->
                val id = safeDocId(s.seedId)
                val payload = mapOf(
                    "category" to s.category,
                    "subCategory" to s.subCategory,
                    "title" to s.title,
                    "department" to s.department,
                    "description" to s.description,
                    "eligibility" to s.eligibility,
                    "benefits" to s.benefits,
                    "documents" to s.documents,
                    "datesInfo" to s.datesInfo,
                    "instructions" to s.instructions,
                    "officialUrl" to s.officialUrl,
                    "sourceDomain" to s.sourceDomain,
                    "status" to s.status,
                    "lastVerifiedDate" to s.lastVerifiedDate,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("schemes").document(id).set(payload).await()
            }
            VerifiedSeedData.allExperts.forEach { e ->
                val id = safeDocId(e.docId)
                db.collection("experts").document(id).set(
                    mapOf(
                        "category" to e.category,
                        "name" to e.name,
                        "designation" to e.designation,
                        "department" to e.department,
                        "expertise" to e.expertise,
                        "serviceArea" to e.serviceArea,
                        "phone" to e.phone,
                        "verifiedSource" to e.verifiedSource,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAdminAction(uid, "SEED_VERIFIED_CATALOG", "schemes+experts")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "schemes/experts")
            Result.failure(e)
        }
    }

    suspend fun adminSaveScheme(scheme: SchemeItem): Result<Unit> {
        var docPath = "schemes"
        return try {
            val uid = requireUserId()
            val id = safeDocId(scheme.stableId.ifBlank { scheme.title.lowercase(Locale.US) })
            val docRef = db.collection("schemes").document(id)
            docPath = docRef.path
            val payload = mapOf(
                "category" to scheme.category,
                "subCategory" to scheme.subCategory.trim().take(80),
                "title" to scheme.title.trim().take(160),
                "department" to scheme.department.trim().take(200),
                "description" to scheme.description.trim().take(1200),
                "eligibility" to scheme.eligibility.trim().take(1200),
                "benefits" to scheme.benefits.trim().take(1200),
                "documents" to scheme.documents.trim().take(1000),
                "datesInfo" to scheme.datesInfo.trim().take(600),
                "instructions" to scheme.instructions.trim().take(1200),
                "officialUrl" to scheme.officialUrl.trim().take(500),
                "sourceDomain" to scheme.sourceDomain.trim().take(120),
                "status" to scheme.status,
                "lastVerifiedDate" to todayDateString(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            logAdminAction(uid, "UPSERT_SCHEME", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminSaveExpert(expert: ExpertItem): Result<Unit> {
        var docPath = "experts"
        return try {
            val uid = requireUserId()
            val id = safeDocId(expert.docId.ifBlank { expert.name.lowercase(Locale.US) })
            val docRef = db.collection("experts").document(id)
            docPath = docRef.path
            val payload = mapOf(
                "category" to expert.category,
                "name" to expert.name.trim().take(140),
                "designation" to expert.designation.trim().take(140),
                "department" to expert.department.trim().take(200),
                "expertise" to expert.expertise.trim().take(400),
                "serviceArea" to expert.serviceArea.trim().take(200),
                "phone" to expert.phone.trim().take(30),
                "verifiedSource" to expert.verifiedSource.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            logAdminAction(uid, "UPSERT_EXPERT", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminCreateUpdateProposal(
        category: CategoryKey,
        schemeTitle: String,
        summary: String,
        sourceUrl: String
    ): Result<Unit> {
        var docPath = "schemeUpdates"
        return try {
            val uid = requireUserId()
            val id = "upd_${System.currentTimeMillis()}"
            val docRef = db.collection("schemeUpdates").document(id)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "category" to category.key,
                "schemeTitle" to schemeTitle.trim().take(160),
                "summary" to summary.trim().take(2000),
                "status" to "pending",
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (sourceUrl.isNotBlank()) payload["sourceUrl"] = sourceUrl.trim().take(500)
            docRef.set(payload.filterValues { it != null }).await()
            logAdminAction(uid, "PROPOSE_AI_UPDATE", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminReviewUpdateProposal(updateId: String, approved: Boolean): Result<Unit> {
        var docPath = "schemeUpdates/$updateId"
        return try {
            val uid = requireUserId()
            val newStatus = if (approved) "approved" else "rejected"
            db.collection("schemeUpdates").document(updateId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAdminAction(uid, if (approved) "APPROVE_UPDATE" else "REJECT_UPDATE", updateId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateInquiryReply(
        inquiryId: String,
        draftReply: String?,
        approvedReply: String?,
        status: String
    ): Result<Unit> {
        var docPath = "inquiries/$inquiryId"
        return try {
            val uid = requireUserId()
            val updates = mutableMapOf<String, Any?>(
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (draftReply != null) updates["draftReply"] = draftReply.trim().take(3000)
            if (approvedReply != null) updates["approvedReply"] = approvedReply.trim().take(3000)
            db.collection("inquiries").document(inquiryId)
                .update(updates.filterValues { it != null })
                .await()
            logAdminAction(uid, if (status == "replied") "APPROVE_INQUIRY_REPLY" else "SAVE_DRAFT_REPLY", inquiryId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminPublishNotification(category: String, title: String, body: String): Result<Unit> {
        var docPath = "notifications"
        return try {
            val uid = requireUserId()
            val id = "notif_${System.currentTimeMillis()}"
            val docRef = db.collection("notifications").document(id)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "category" to category,
                    "title" to title.trim().take(160),
                    "body" to body.trim().take(1000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAdminAction(uid, "PUBLISH_NOTIFICATION", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateNotification(
        notificationId: String,
        category: String,
        title: String,
        body: String
    ): Result<Unit> {
        var docPath = "notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val id = safeDocId(notificationId)
            val docRef = db.collection("notifications").document(id)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "category" to category,
                    "title" to title.trim().take(160),
                    "body" to body.trim().take(1000)
                )
            ).await()
            logAdminAction(uid, "UPDATE_NOTIFICATION", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteScheme(schemeId: String): Result<Unit> {
        var docPath = "schemes/$schemeId"
        return try {
            val uid = requireUserId()
            val id = safeDocId(schemeId)
            val docRef = db.collection("schemes").document(id)
            docPath = docRef.path
            docRef.delete().await()
            logAdminAction(uid, "DELETE_SCHEME", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteExpert(expertId: String): Result<Unit> {
        var docPath = "experts/$expertId"
        return try {
            val uid = requireUserId()
            val id = safeDocId(expertId)
            val docRef = db.collection("experts").document(id)
            docPath = docRef.path
            docRef.delete().await()
            logAdminAction(uid, "DELETE_EXPERT", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteNotification(notificationId: String): Result<Unit> {
        var docPath = "notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val id = safeDocId(notificationId)
            val docRef = db.collection("notifications").document(id)
            docPath = docRef.path
            docRef.delete().await()
            logAdminAction(uid, "DELETE_NOTIFICATION", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteProposal(updateId: String): Result<Unit> {
        var docPath = "schemeUpdates/$updateId"
        return try {
            val uid = requireUserId()
            val id = safeDocId(updateId)
            val docRef = db.collection("schemeUpdates").document(id)
            docPath = docRef.path
            docRef.delete().await()
            logAdminAction(uid, "DELETE_UPDATE_PROPOSAL", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteInquiry(inquiryId: String): Result<Unit> {
        var docPath = "inquiries/$inquiryId"
        return try {
            val uid = requireUserId()
            val id = safeDocId(inquiryId)
            val docRef = db.collection("inquiries").document(id)
            docPath = docRef.path
            docRef.delete().await()
            logAdminAction(uid, "DELETE_INQUIRY", id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun logAdminAction(uid: String, action: String, target: String) {
        try {
            val id = "log_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
            db.collection("auditLogs").document(id).set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to currentUserEmail().take(160),
                    "action" to action.take(120),
                    "target" to target.take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Do not break primary admin flow if logging fails
        }
    }
}

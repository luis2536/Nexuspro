package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.AppConfigEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.SocialCampaignEntity
import com.example.data.local.TransactionEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val PAGE_LIMIT = 50L

class FirestoreSyncRepository(context: Context) {

    private val databaseId = context.getString(R.string.firestore_database_id)
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)
    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Usuario no autenticado en Firebase")

    fun currentUidOrNull(): String? = auth.currentUser?.uid

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> {
        if (userId.isBlank()) return flowOf(null)
        val ref = db.collection("users").document(userId)
        return ref.snapshots(MetadataChanges.INCLUDE)
            .map { snap ->
                snap.toObject(
                    UserProfileDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { cause ->
                unwrapFirestoreException(cause)?.let {
                    FirestoreErrorHandler.handleFirestoreError(it, OperationType.GET, ref.path, auth)
                }
                emit(null)
            }
    }

    fun observeSectors(userId: String): Flow<List<SectorSyncDoc>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val ref = db.collection("users").document(userId).collection("sectors").limit(PAGE_LIMIT)
        return ref.snapshots(MetadataChanges.INCLUDE)
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(SectorSyncDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { cause ->
                unwrapFirestoreException(cause)?.let {
                    FirestoreErrorHandler.handleFirestoreError(it, OperationType.LIST, "users/$userId/sectors", auth)
                }
                emit(emptyList())
            }
    }

    fun observeAiLogs(userId: String): Flow<List<AiSessionLogDoc>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val ref = db.collection("users").document(userId)
            .collection("aiLogs")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(30)
        return ref.snapshots(MetadataChanges.INCLUDE)
            .map { snap ->
                snap.documents.mapNotNull {
                    it.toObject(AiSessionLogDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { cause ->
                unwrapFirestoreException(cause)?.let {
                    FirestoreErrorHandler.handleFirestoreError(it, OperationType.LIST, "users/$userId/aiLogs", auth)
                }
                emit(emptyList())
            }
    }

    suspend fun upsertUserProfile(
        displayName: String,
        email: String,
        photoUrl: String,
        companyName: String,
        roleLabel: String,
        config: AppConfigEntity
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid)
        val doc = UserProfileDoc(
            uid = uid,
            email = email,
            displayName = displayName,
            photoUrl = photoUrl,
            companyName = companyName,
            roleLabel = roleLabel,
            nicheCode = config.activeNicheCode,
            activeGovLevel = config.activeGovLevel,
            activeStateId = config.activeStateId,
            activeMunicipalityId = config.activeMunicipalityId,
            exchangeRateBs = config.exchangeRateBs,
            proLicensed = config.isProLicensed,
            licenseCode = config.licenseCode
        )
        val exists = ref.get().await().exists()
        if (exists) {
            ref.update(doc.toUpdateMap()).await()
        } else {
            ref.set(doc.toCreateMap()).await()
        }
        Unit
    }.onFailure { e ->
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}", auth)
    }

    suspend fun syncSector(sector: MunicipalSectorEntity): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid).collection("sectors").document(sector.id)
        val doc = SectorSyncDoc(
            zoneCode = sector.zoneCode,
            name = sector.name,
            lat = sector.lat,
            lng = sector.lng,
            supervisorName = sector.supervisorName,
            totalWorkers = sector.totalWorkers,
            activeWorkersNow = sector.activeWorkersNow,
            wasteStatus = sector.wasteStatus,
            wasteProgressPct = sector.wasteProgressPct,
            householdsCensused = sector.householdsCensused,
            activeWorksCount = sector.activeWorksCount,
            openFaultsCount = sector.openFaultsCount,
            latestReportTitle = sector.latestReportTitle
        )
        if (ref.get().await().exists()) {
            ref.update(doc.toUpdateMap()).await()
        } else {
            ref.set(doc.toCreateMap()).await()
        }
        Unit
    }.onFailure { e ->
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/sectors/${sector.id}", auth)
    }

    suspend fun syncTask(task: MunicipalTaskEntity): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid).collection("tasks").document(task.id)
        val doc = TaskSyncDoc(
            category = task.category,
            sectorId = task.sectorId,
            sectorName = task.sectorName,
            title = task.title,
            description = task.description,
            priority = task.priority,
            status = task.status,
            progressPct = task.progressPct,
            budgetUsd = task.budgetUsd
        )
        if (ref.get().await().exists()) {
            ref.update(doc.toUpdateMap()).await()
        } else {
            ref.set(doc.toCreateMap()).await()
        }
        Unit
    }.onFailure { e ->
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/tasks/${task.id}", auth)
    }

    suspend fun syncTransaction(tx: TransactionEntity, paymentSummary: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid).collection("transactions").document(tx.id)
        if (!ref.get().await().exists()) {
            val doc = TransactionSyncDoc(
                ticketNumber = tx.ticketNumber,
                nicheCode = tx.nicheCode,
                customerName = tx.customerName,
                totalUsd = tx.totalUsd,
                totalBs = tx.totalBs,
                exchangeRate = tx.exchangeRate,
                paymentSummary = paymentSummary
            )
            ref.set(doc.toCreateMap()).await()
        }
    }.onFailure { e ->
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/transactions/${tx.id}", auth)
    }

    suspend fun syncCampaign(campaign: SocialCampaignEntity): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid).collection("campaigns").document(campaign.id)
        val doc = CampaignSyncDoc(
            nicheCode = campaign.nicheCode,
            title = campaign.title,
            message = campaign.message,
            discountBadge = campaign.discountBadge,
            targetNetwork = campaign.targetNetwork,
            activeCampaign = campaign.isActive,
            sharesCount = campaign.sharesCount
        )
        if (ref.get().await().exists()) {
            ref.update(doc.toUpdateMap()).await()
        } else {
            ref.set(doc.toCreateMap()).await()
        }
        Unit
    }.onFailure { e ->
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/campaigns/${campaign.id}", auth)
    }

    suspend fun deleteCampaign(campaignId: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        db.collection("users").document(uid).collection("campaigns").document(campaignId).delete().await()
        Unit
    }.onFailure { e ->
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/campaigns/$campaignId", auth)
    }

    suspend fun logAiSession(
        mode: String,
        modelName: String,
        prompt: String,
        responsePreview: String
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid).collection("aiLogs").document()
        val doc = AiSessionLogDoc(
            mode = mode,
            modelName = modelName,
            prompt = prompt,
            responsePreview = responsePreview
        )
        ref.set(doc.toCreateMap()).await()
        Unit
    }.onFailure { e ->
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/aiLogs", auth)
    }

    suspend fun syncWorkspaceSnapshot(
        sectors: List<MunicipalSectorEntity>,
        tasks: List<MunicipalTaskEntity>,
        campaigns: List<SocialCampaignEntity>
    ): Result<Int> = runCatching {
        var synced = 0
        sectors.take(12).forEach { s ->
            if (syncSector(s).isSuccess) synced++
        }
        tasks.take(12).forEach { t ->
            if (syncTask(t).isSuccess) synced++
        }
        campaigns.take(10).forEach { c ->
            if (syncCampaign(c).isSuccess) synced++
        }
        synced
    }

    private fun unwrapFirestoreException(cause: Throwable): FirebaseFirestoreException? {
        var curr: Throwable? = cause
        while (curr != null) {
            if (curr is FirebaseFirestoreException) return curr
            if (curr is CancellationException && curr.cause == null) return null
            curr = curr.cause
        }
        return null
    }
}

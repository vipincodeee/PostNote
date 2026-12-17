package com.example.data

import android.content.Context
import android.net.Uri
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class WorkspaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun personalWorkspaceIdFor(uid: String): String {
        val clean = uid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        return "ws_$clean"
    }

    private fun <T> Flow<T>.unwrapFirestoreErrors(path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(exceptionToLog, OperationType.LIST, path)
            }
            throw error
        }

    fun observeWorkspaces(): Flow<List<Workspace>> = flow {
        val uid = requireUserId()
        val path = "workspaces"
        emitAll(
            db.collection("workspaces")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Workspace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.id == personalWorkspaceIdFor(uid) }
                }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    fun observeWorkspace(workspaceId: String): Flow<Workspace?> = flow {
        val uid = requireUserId()
        require(workspaceId.isNotBlank())
        val path = "workspaces/$workspaceId"
        emitAll(
            db.collection("workspaces").document(workspaceId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(Workspace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) else null
                }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    fun observeMembers(workspaceId: String): Flow<List<TeamMember>> = flow {
        val uid = requireUserId()
        val path = "workspaces/$workspaceId/members"
        emitAll(
            db.collection("workspaces").document(workspaceId).collection("members")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(TeamMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    fun observeClients(workspaceId: String): Flow<List<Client>> = flow {
        val uid = requireUserId()
        val path = "workspaces/$workspaceId/clients"
        emitAll(
            db.collection("workspaces").document(workspaceId).collection("clients")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Client::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    fun observePosts(workspaceId: String): Flow<List<Post>> = flow {
        val uid = requireUserId()
        val path = "workspaces/$workspaceId/posts"
        emitAll(
            db.collection("workspaces").document(workspaceId).collection("posts")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.date }
                }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    fun observeCampaigns(workspaceId: String): Flow<List<Campaign>> = flow {
        val uid = requireUserId()
        val path = "workspaces/$workspaceId/campaigns"
        emitAll(
            db.collection("workspaces").document(workspaceId).collection("campaigns")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(Campaign::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    fun observeIdeas(workspaceId: String): Flow<List<Idea>> = flow {
        val uid = requireUserId()
        val path = "workspaces/$workspaceId/ideas"
        emitAll(
            db.collection("workspaces").document(workspaceId).collection("ideas")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(Idea::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    fun observeMedia(workspaceId: String): Flow<List<MediaAsset>> = flow {
        val uid = requireUserId()
        val path = "workspaces/$workspaceId/media"
        emitAll(
            db.collection("workspaces").document(workspaceId).collection("media")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(MediaAsset::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    fun observeNotifications(workspaceId: String): Flow<List<StudioNotification>> = flow {
        val uid = requireUserId()
        val path = "workspaces/$workspaceId/notifications"
        emitAll(
            db.collection("workspaces").document(workspaceId).collection("notifications")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudioNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .unwrapFirestoreErrors(path, uid)
        )
    }

    suspend fun ensurePersonalWorkspaceAndClaimInvites(): Result<String> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = user.uid
        val rawEmail = user.email?.trim().orEmpty().ifBlank { "$uid@postnote.local" }
        val emailLower = rawEmail.lowercase()
        val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: rawEmail.substringBefore("@")
        val personalWsId = personalWorkspaceIdFor(uid)
        val wsRef = db.collection("workspaces").document(personalWsId)

        return try {
            // 1. Claim any pending workspace invitations for this user's verified email
            if (user.isEmailVerified && !user.email.isNullOrBlank()) {
                try {
                    val invitedSnaps = db.collection("workspaces")
                        .whereArrayContains("invitedEmails", emailLower)
                        .get()
                        .await()
                    for (doc in invitedSnaps.documents) {
                        val currentUids = (doc.get("memberUids") as? List<*>)
                            ?.mapNotNull { it as? String } ?: emptyList()
                        if (uid !in currentUids) {
                            doc.reference.update(
                                mapOf(
                                    "memberUids" to (currentUids + uid).distinct().take(50),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    }
                } catch (_: Exception) {
                    // Do not block personal workspace boot if invite scan has no matches or network hiccup
                }
            }

            // 2. Ensure personal workspace exists and seed initial studio workspace if newly created
            val existingWs = wsRef.get().await()
            if (!existingWs.exists()) {
                val memberUids = listOf(uid)
                val now = FieldValue.serverTimestamp()
                val wsPayload = mapOf(
                    "name" to "${displayName.take(70)}'s Studio",
                    "ownerId" to uid,
                    "ownerEmail" to rawEmail,
                    "ownerName" to displayName.take(100),
                    "memberUids" to memberUids,
                    "invitedEmails" to emptyList<String>(),
                    "planId" to "solo",
                    "billingInterval" to "monthly",
                    "currency" to "USD",
                    "trialActive" to true,
                    "foundingMember" to true,
                    "createdAt" to now,
                    "updatedAt" to now
                )
                wsRef.set(wsPayload).await()

                val initials = displayName.split(" ")
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    .joinToString("")
                    .take(2)
                    .ifBlank { "ST" }

                val batch = db.batch()
                val ownerMemberRef = wsRef.collection("members").document(uid)
                batch.set(
                    ownerMemberRef,
                    mapOf(
                        "workspaceId" to personalWsId,
                        "ownerId" to uid,
                        "userId" to uid,
                        "email" to rawEmail,
                        "name" to displayName.take(100),
                        "avatar" to initials,
                        "role" to "Owner",
                        "status" to "active",
                        "addedByUid" to uid,
                        "memberUids" to memberUids,
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                )

                InitialStudioSeed.buildSeedClients(personalWsId, uid, memberUids).forEach { (id, map) ->
                    batch.set(wsRef.collection("clients").document(id), map)
                }
                InitialStudioSeed.buildSeedCampaigns(personalWsId, uid, memberUids).forEach { (id, map) ->
                    batch.set(wsRef.collection("campaigns").document(id), map)
                }
                InitialStudioSeed.buildSeedPosts(personalWsId, uid, displayName, rawEmail, memberUids).forEach { (id, map) ->
                    batch.set(wsRef.collection("posts").document(id), map)
                }
                InitialStudioSeed.buildSeedIdeas(personalWsId, uid, memberUids).forEach { (id, map) ->
                    batch.set(wsRef.collection("ideas").document(id), map)
                }
                InitialStudioSeed.buildSeedMedia(personalWsId, uid, memberUids).forEach { (id, map) ->
                    batch.set(wsRef.collection("media").document(id), map)
                }
                batch.commit().await()
            }

            Result.success(personalWsId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, wsRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateWorkspaceSettings(
        workspaceId: String,
        name: String? = null,
        ownerName: String? = null,
        planId: String? = null,
        billingInterval: String? = null,
        currency: String? = null,
        trialActive: Boolean? = null,
        foundingMember: Boolean? = null
    ): Result<Unit> {
        val path = "workspaces/$workspaceId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (name != null) updates["name"] = name.trim().take(100)
            if (ownerName != null) updates["ownerName"] = ownerName.trim().take(100)
            if (planId != null) updates["planId"] = planId
            if (billingInterval != null) updates["billingInterval"] = billingInterval
            if (currency != null) updates["currency"] = currency
            if (trialActive != null) updates["trialActive"] = trialActive
            if (foundingMember != null) updates["foundingMember"] = foundingMember
            db.collection("workspaces").document(workspaceId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveClient(
        workspace: Workspace,
        clientId: String?,
        name: String,
        handle: String,
        color: String,
        notes: String,
        socialUrl: String?,
        socialLinks: List<ClientSocialLink>
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val targetId = clientId?.takeIf { it.isNotBlank() } ?: "client_${System.currentTimeMillis()}"
        val docRef = db.collection("workspaces").document(workspace.id).collection("clients").document(targetId)
        return try {
            val cleanName = name.trim().take(100)
            require(cleanName.isNotBlank()) { "Client name is required" }
            val cleanHandle = handle.trim().take(100)
            val cleanNotes = notes.trim().take(1000)
            val serializedLinks = socialLinks.take(20).map {
                mapOf("platform" to it.platform, "url" to it.url.take(2000), "label" to it.label.take(100))
            }
            val cleanPrimaryUrl = socialUrl?.trim()?.takeIf { it.isNotBlank() }?.take(2000)

            if (clientId.isNullOrBlank()) {
                val payload = mapOf(
                    "workspaceId" to workspace.id,
                    "ownerId" to workspace.ownerId,
                    "authorId" to uid,
                    "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                    "name" to cleanName,
                    "handle" to cleanHandle,
                    "color" to color.take(20),
                    "notes" to cleanNotes,
                    "socialUrl" to cleanPrimaryUrl,
                    "socialLinks" to serializedLinks,
                    "sortOrder" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to cleanName,
                    "handle" to cleanHandle,
                    "color" to color.take(20),
                    "notes" to cleanNotes,
                    "socialLinks" to serializedLinks,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPrimaryUrl != null) updates["socialUrl"] = cleanPrimaryUrl
                docRef.update(updates).await()
            }
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (clientId == null) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteClient(workspaceId: String, clientId: String): Result<Unit> {
        val docRef = db.collection("workspaces").document(workspaceId).collection("clients").document(clientId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun savePost(
        workspace: Workspace,
        postId: String?,
        client: Client,
        campaignId: String?,
        campaignName: String?,
        date: String,
        status: PostStatus,
        category: PostCategory,
        platform: SocialPlatform,
        title: String,
        caption: String,
        media: List<PostMediaAttachment>,
        activityLog: List<PostActivityEntry>,
        actorRole: WorkspaceRole
    ): Result<String> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = user.uid
        val actorName = user.displayName?.takeIf { it.isNotBlank() } ?: user.email?.substringBefore("@") ?: "Studio Member"
        val actorEmail = user.email.orEmpty().ifBlank { "$uid@postnote.local" }
        val targetId = postId?.takeIf { it.isNotBlank() } ?: "post_${System.currentTimeMillis()}"
        val docRef = db.collection("workspaces").document(workspace.id).collection("posts").document(targetId)

        return try {
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotBlank()) { "Post title is required" }
            require(date.length == 10) { "Date must be YYYY-MM-DD" }
            val cleanCaption = caption.trim().take(5000)
            val serializedMedia = media.take(20).map {
                mapOf(
                    "id" to it.id,
                    "title" to it.title.take(200),
                    "type" to it.type,
                    "url" to it.url.take(2000),
                    "thumbnailUrl" to it.thumbnailUrl.take(2000),
                    "duration" to it.duration.take(20)
                )
            }
            val firstMedia = media.firstOrNull()
            val primaryMediaUrl = (firstMedia?.url?.ifBlank { firstMedia.thumbnailUrl }).orEmpty().take(2000)
            val primaryMediaType = firstMedia?.type?.takeIf { it == "image" || it == "video" }
            val serializedActivity = activityLog.takeLast(100).map {
                mapOf(
                    "id" to it.id,
                    "type" to it.type,
                    "actorName" to it.actorName.take(100),
                    "actorEmail" to it.actorEmail.take(150),
                    "actorRole" to it.actorRole.take(40),
                    "timestamp" to it.timestamp,
                    "comment" to it.comment.take(1000),
                    "details" to it.details.take(300)
                )
            }

            if (postId.isNullOrBlank()) {
                val payload = mapOf(
                    "workspaceId" to workspace.id,
                    "ownerId" to workspace.ownerId,
                    "authorId" to uid,
                    "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                    "clientId" to client.id,
                    "clientName" to client.name.take(100),
                    "campaignId" to campaignId?.takeIf { it.isNotBlank() },
                    "campaign" to campaignName?.takeIf { it.isNotBlank() }?.take(150),
                    "date" to date,
                    "status" to status.label,
                    "category" to category.label,
                    "platform" to platform.label,
                    "title" to cleanTitle,
                    "caption" to cleanCaption,
                    "mediaUrl" to primaryMediaUrl,
                    "mediaType" to primaryMediaType,
                    "media" to serializedMedia,
                    "createdByName" to actorName.take(100),
                    "createdByEmail" to actorEmail.take(150),
                    "createdByRole" to actorRole.label,
                    "submittedByName" to if (status == PostStatus.IN_REVIEW) actorName.take(100) else null,
                    "submittedByEmail" to if (status == PostStatus.IN_REVIEW) actorEmail.take(150) else null,
                    "submittedByRole" to if (status == PostStatus.IN_REVIEW) actorRole.label else null,
                    "activityLog" to serializedActivity,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "clientId" to client.id,
                    "clientName" to client.name.take(100),
                    "date" to date,
                    "status" to status.label,
                    "category" to category.label,
                    "platform" to platform.label,
                    "title" to cleanTitle,
                    "caption" to cleanCaption,
                    "mediaUrl" to primaryMediaUrl,
                    "media" to serializedMedia,
                    "activityLog" to serializedActivity,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!campaignId.isNullOrBlank()) updates["campaignId"] = campaignId
                if (!campaignName.isNullOrBlank()) updates["campaign"] = campaignName.take(150)
                if (primaryMediaType != null) updates["mediaType"] = primaryMediaType
                if (status == PostStatus.IN_REVIEW) {
                    updates["submittedByName"] = actorName.take(100)
                    updates["submittedByEmail"] = actorEmail.take(150)
                    updates["submittedByRole"] = actorRole.label
                }
                docRef.update(updates).await()
            }
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (postId == null) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updatePostStatusAndActivity(
        workspaceId: String,
        postId: String,
        newStatus: PostStatus,
        updatedActivity: List<PostActivityEntry>
    ): Result<Unit> {
        val docRef = db.collection("workspaces").document(workspaceId).collection("posts").document(postId)
        return try {
            requireUserId()
            val serialized = updatedActivity.takeLast(100).map {
                mapOf(
                    "id" to it.id,
                    "type" to it.type,
                    "actorName" to it.actorName.take(100),
                    "actorEmail" to it.actorEmail.take(150),
                    "actorRole" to it.actorRole.take(40),
                    "timestamp" to it.timestamp,
                    "comment" to it.comment.take(1000),
                    "details" to it.details.take(300)
                )
            }
            docRef.update(
                mapOf(
                    "status" to newStatus.label,
                    "activityLog" to serialized,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun appendPostActivity(
        workspaceId: String,
        postId: String,
        updatedActivity: List<PostActivityEntry>
    ): Result<Unit> {
        val docRef = db.collection("workspaces").document(workspaceId).collection("posts").document(postId)
        return try {
            requireUserId()
            val serialized = updatedActivity.takeLast(100).map {
                mapOf(
                    "id" to it.id,
                    "type" to it.type,
                    "actorName" to it.actorName.take(100),
                    "actorEmail" to it.actorEmail.take(150),
                    "actorRole" to it.actorRole.take(40),
                    "timestamp" to it.timestamp,
                    "comment" to it.comment.take(1000),
                    "details" to it.details.take(300)
                )
            }
            docRef.update(
                mapOf(
                    "activityLog" to serialized,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(workspaceId: String, postId: String): Result<Unit> {
        val docRef = db.collection("workspaces").document(workspaceId).collection("posts").document(postId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCampaign(
        workspace: Workspace,
        campaignId: String?,
        name: String,
        client: Client?,
        description: String,
        startDate: String?,
        endDate: String?,
        metaAdLink: String?,
        externalLinks: List<CampaignExternalLink>
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val targetId = campaignId?.takeIf { it.isNotBlank() } ?: "camp_${System.currentTimeMillis()}"
        val docRef = db.collection("workspaces").document(workspace.id).collection("campaigns").document(targetId)
        return try {
            val cleanName = name.trim().take(150)
            require(cleanName.isNotBlank()) { "Campaign name is required" }
            val serializedLinks = externalLinks.take(20).map {
                mapOf("label" to it.label.take(100), "url" to it.url.take(2000))
            }
            if (campaignId.isNullOrBlank()) {
                val payload = mapOf(
                    "workspaceId" to workspace.id,
                    "ownerId" to workspace.ownerId,
                    "authorId" to uid,
                    "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                    "name" to cleanName,
                    "clientId" to client?.id,
                    "clientName" to client?.name?.take(100),
                    "description" to description.trim().take(2000),
                    "startDate" to startDate?.takeIf { it.length == 10 },
                    "endDate" to endDate?.takeIf { it.length == 10 },
                    "metaAdLink" to metaAdLink?.trim()?.takeIf { it.isNotBlank() }?.take(2000),
                    "externalLinks" to serializedLinks,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to cleanName,
                    "description" to description.trim().take(2000),
                    "externalLinks" to serializedLinks,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (client != null) {
                    updates["clientId"] = client.id
                    updates["clientName"] = client.name.take(100)
                }
                if (!startDate.isNullOrBlank() && startDate.length == 10) updates["startDate"] = startDate
                if (!endDate.isNullOrBlank() && endDate.length == 10) updates["endDate"] = endDate
                if (!metaAdLink.isNullOrBlank()) updates["metaAdLink"] = metaAdLink.trim().take(2000)
                docRef.update(updates).await()
            }
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (campaignId == null) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveIdea(
        workspace: Workspace,
        ideaId: String?,
        title: String,
        description: String,
        client: Client,
        category: PostCategory
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val targetId = ideaId?.takeIf { it.isNotBlank() } ?: "idea_${System.currentTimeMillis()}"
        val docRef = db.collection("workspaces").document(workspace.id).collection("ideas").document(targetId)
        return try {
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotBlank())
            if (ideaId.isNullOrBlank()) {
                val payload = mapOf(
                    "workspaceId" to workspace.id,
                    "ownerId" to workspace.ownerId,
                    "authorId" to uid,
                    "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                    "title" to cleanTitle,
                    "description" to description.trim().take(2000),
                    "clientId" to client.id,
                    "clientName" to client.name.take(100),
                    "category" to category.label,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "description" to description.trim().take(2000),
                        "clientId" to client.id,
                        "clientName" to client.name.take(100),
                        "category" to category.label,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (ideaId == null) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteIdea(workspaceId: String, ideaId: String): Result<Unit> {
        val docRef = db.collection("workspaces").document(workspaceId).collection("ideas").document(ideaId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveMediaAsset(
        workspace: Workspace,
        title: String,
        type: String,
        url: String,
        client: Client?
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val targetId = "media_${System.currentTimeMillis()}"
        val docRef = db.collection("workspaces").document(workspace.id).collection("media").document(targetId)
        return try {
            val payload = mapOf(
                "workspaceId" to workspace.id,
                "ownerId" to workspace.ownerId,
                "authorId" to uid,
                "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                "title" to title.trim().take(200).ifBlank { "Studio Asset" },
                "type" to if (type == "video") "video" else "image",
                "url" to url.take(2000),
                "thumbnailUrl" to url.take(2000),
                "clientId" to client?.id,
                "clientName" to client?.name?.take(100),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun pushNotification(
        workspace: Workspace,
        postId: String,
        postTitle: String,
        clientName: String,
        type: String,
        message: String,
        comment: String?,
        targetSummary: String?
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = user.uid
        val actorName = user.displayName?.takeIf { it.isNotBlank() } ?: user.email?.substringBefore("@") ?: "Team"
        val actorEmail = user.email.orEmpty().ifBlank { "$uid@postnote.local" }
        val notifId = "notif_${System.currentTimeMillis()}"
        val docRef = db.collection("workspaces").document(workspace.id).collection("notifications").document(notifId)
        return try {
            val payload = mapOf(
                "workspaceId" to workspace.id,
                "ownerId" to workspace.ownerId,
                "authorId" to uid,
                "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                "postId" to postId,
                "postTitle" to postTitle.take(200),
                "clientName" to clientName.take(100),
                "type" to type,
                "message" to message.take(500),
                "comment" to comment?.take(1000),
                "actorName" to actorName.take(100),
                "actorEmail" to actorEmail.take(150),
                "targetSummary" to targetSummary?.take(200),
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(workspaceId: String, notifications: List<StudioNotification>): Result<Unit> {
        return try {
            requireUserId()
            val unread = notifications.filter { !it.read }
            if (unread.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            unread.forEach { n ->
                val ref = db.collection("workspaces").document(workspaceId).collection("notifications").document(n.id)
                batch.update(ref, mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "workspaces/$workspaceId/notifications")
            Result.failure(e)
        }
    }

    suspend fun inviteMember(
        workspace: Workspace,
        inviteEmail: String,
        inviteName: String?,
        role: WorkspaceRole
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanEmail = inviteEmail.trim().lowercase()
        val displayName = inviteName?.trim()?.takeIf { it.isNotBlank() } ?: cleanEmail.substringBefore("@")
        val memberId = "mem_${System.currentTimeMillis()}"
        val memberRef = db.collection("workspaces").document(workspace.id).collection("members").document(memberId)
        return try {
            require(cleanEmail.contains("@")) { "Enter a valid email address" }
            val initials = displayName.split(" ")
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                .joinToString("").take(2).ifBlank { "TM" }

            val batch = db.batch()
            val updatedEmails = (workspace.invitedEmails + cleanEmail).distinct().take(50)
            batch.update(
                db.collection("workspaces").document(workspace.id),
                mapOf("invitedEmails" to updatedEmails, "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.set(
                memberRef,
                mapOf(
                    "workspaceId" to workspace.id,
                    "ownerId" to workspace.ownerId,
                    "userId" to memberId,
                    "email" to cleanEmail.take(150),
                    "name" to displayName.take(100),
                    "avatar" to initials,
                    "role" to role.label,
                    "status" to "invited",
                    "addedByUid" to uid,
                    "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, memberRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateMemberRole(workspaceId: String, memberId: String, role: WorkspaceRole): Result<Unit> {
        val docRef = db.collection("workspaces").document(workspaceId).collection("members").document(memberId)
        return try {
            requireUserId()
            docRef.update(mapOf("role" to role.label, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun removeMember(workspaceId: String, memberId: String): Result<Unit> {
        val docRef = db.collection("workspaces").document(workspaceId).collection("members").document(memberId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun copyPickedMediaToInternalStorage(context: Context, uri: Uri): Result<Pair<String, String>> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mime = resolver.getType(uri).orEmpty()
                val isVideo = mime.startsWith("video/")
                val ext = when {
                    mime.contains("png") -> "png"
                    mime.contains("webp") -> "webp"
                    isVideo -> "mp4"
                    else -> "jpg"
                }
                val dir = File(context.filesDir, "postnote_media").apply { mkdirs() }
                val dest = File(dir, "asset_${UUID.randomUUID()}.$ext")
                resolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Could not read selected media")
                Result.success(Uri.fromFile(dest).toString() to (if (isVideo) "video" else "image"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}

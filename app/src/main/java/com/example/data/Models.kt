package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PostStatus(val label: String) {
    PLANNED("Planned"),
    IN_REVIEW("In review"),
    APPROVED("Approved"),
    SCHEDULED("Scheduled");

    companion object {
        fun fromRaw(raw: String?): PostStatus {
            return when (raw?.trim()) {
                "Planned" -> PLANNED
                "In review" -> IN_REVIEW
                "Approved" -> APPROVED
                "Scheduled", "Published" -> SCHEDULED
                else -> entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                    ?: PLANNED
            }
        }
    }
}

enum class PostCategory(val label: String) {
    POST("POST"),
    TIPS("TIPS"),
    BEHIND_THE_SCENES("BEHIND THE SCENES"),
    QUOTE("QUOTE"),
    EDUCATE("EDUCATE"),
    ENGAGE("ENGAGE"),
    RELAX("RELAX");

    companion object {
        fun fromRaw(raw: String?): PostCategory =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: POST
    }
}

enum class SocialPlatform(val label: String) {
    INSTAGRAM("Instagram"),
    FACEBOOK("Facebook"),
    LINKEDIN("LinkedIn"),
    TWITTER("Twitter"),
    TIKTOK("TikTok"),
    YOUTUBE("YouTube"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): SocialPlatform =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: INSTAGRAM
    }
}

enum class WorkspaceRole(val label: String) {
    OWNER("Owner"),
    ADMIN("Admin"),
    MANAGER("Manager"),
    EDITOR("Editor"),
    VIEWER("Viewer");

    fun canManageTeam(): Boolean = this == OWNER || this == ADMIN
    fun canApprove(): Boolean = this == OWNER || this == ADMIN || this == MANAGER
    fun canEdit(): Boolean = this != VIEWER
    fun canDelete(): Boolean = this == OWNER || this == ADMIN

    companion object {
        fun fromRaw(raw: String?): WorkspaceRole =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: EDITOR
    }
}

@Keep
@IgnoreExtraProperties
data class Workspace(
    @DocumentId val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val ownerEmail: String = "",
    val ownerName: String = "",
    val memberUids: List<String> = emptyList(),
    val invitedEmails: List<String> = emptyList(),
    val planId: String = "solo",
    val billingInterval: String = "monthly",
    val currency: String = "USD",
    val trialActive: Boolean = true,
    val foundingMember: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeamMember(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val userId: String = "",
    val email: String = "",
    val name: String = "",
    val avatar: String = "ST",
    val role: String = "Editor",
    val status: String = "active",
    val addedByUid: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val workspaceRole: WorkspaceRole get() = WorkspaceRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class ClientSocialLink(
    val platform: String = "Instagram",
    val url: String = "",
    val label: String = ""
)

@Keep
@IgnoreExtraProperties
data class Client(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val authorId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val handle: String = "",
    val color: String = "#C44D34",
    val notes: String = "",
    val socialUrl: String? = null,
    val socialLinks: List<Map<String, Any>> = emptyList(),
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedSocialLinks(): List<ClientSocialLink> {
        val parsed = socialLinks.mapNotNull { m ->
            val u = m["url"] as? String ?: return@mapNotNull null
            if (u.isBlank()) return@mapNotNull null
            ClientSocialLink(
                platform = m["platform"] as? String ?: "Instagram",
                url = u,
                label = (m["label"] as? String) ?: (m["handle"] as? String) ?: ""
            )
        }
        return if (parsed.isNotEmpty()) parsed
        else if (!socialUrl.isNullOrBlank()) listOf(ClientSocialLink(platform = "Instagram", url = socialUrl, label = handle))
        else emptyList()
    }
}

@Keep
@IgnoreExtraProperties
data class PostMediaAttachment(
    val id: String = "",
    val title: String = "",
    val type: String = "image",
    val url: String = "",
    val thumbnailUrl: String = "",
    val duration: String = ""
)

@Keep
@IgnoreExtraProperties
data class PostActivityEntry(
    val id: String = "",
    val type: String = "created",
    val actorName: String = "",
    val actorEmail: String = "",
    val actorRole: String = "",
    val timestamp: String = "",
    val comment: String = "",
    val details: String = ""
)

@Keep
@IgnoreExtraProperties
data class Post(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val authorId: String = "",
    val memberUids: List<String> = emptyList(),
    val clientId: String = "",
    val clientName: String = "",
    val campaignId: String? = null,
    val campaign: String? = null,
    val date: String = "",
    val status: String = "Planned",
    val category: String = "POST",
    val platform: String = "Instagram",
    val title: String = "",
    val caption: String = "",
    val mediaUrl: String = "",
    val mediaType: String? = null,
    val media: List<Map<String, Any>> = emptyList(),
    val createdByName: String? = null,
    val createdByEmail: String? = null,
    val createdByRole: String? = null,
    val submittedByName: String? = null,
    val submittedByEmail: String? = null,
    val submittedByRole: String? = null,
    val activityLog: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val postStatus: PostStatus get() = PostStatus.fromRaw(status)
    val postCategory: PostCategory get() = PostCategory.fromRaw(category)
    val postPlatform: SocialPlatform get() = SocialPlatform.fromRaw(platform)

    fun parsedMedia(): List<PostMediaAttachment> {
        val list = media.mapNotNull { m ->
            val u = (m["url"] as? String).orEmpty()
            val t = (m["thumbnailUrl"] as? String).orEmpty()
            if (u.isBlank() && t.isBlank()) return@mapNotNull null
            PostMediaAttachment(
                id = (m["id"] as? String).orEmpty().ifBlank { "media-${u.hashCode()}" },
                title = (m["title"] as? String).orEmpty().ifBlank { title },
                type = (m["type"] as? String).orEmpty().ifBlank { "image" },
                url = u.ifBlank { t },
                thumbnailUrl = t.ifBlank { u },
                duration = (m["duration"] as? String).orEmpty()
            )
        }
        return if (list.isNotEmpty()) list
        else if (mediaUrl.isNotBlank()) listOf(
            PostMediaAttachment(
                id = "media-$id",
                title = title.ifBlank { "Attached Media" },
                type = mediaType ?: "image",
                url = mediaUrl,
                thumbnailUrl = mediaUrl
            )
        ) else emptyList()
    }

    fun parsedActivityLog(): List<PostActivityEntry> {
        return activityLog.map { m ->
            PostActivityEntry(
                id = (m["id"] as? String).orEmpty(),
                type = (m["type"] as? String).orEmpty().ifBlank { "comment" },
                actorName = (m["actorName"] as? String).orEmpty().ifBlank { "Studio Member" },
                actorEmail = (m["actorEmail"] as? String).orEmpty(),
                actorRole = (m["actorRole"] as? String).orEmpty(),
                timestamp = (m["timestamp"] as? String).orEmpty(),
                comment = (m["comment"] as? String).orEmpty(),
                details = (m["details"] as? String).orEmpty()
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class CampaignExternalLink(
    val label: String = "",
    val url: String = ""
)

@Keep
@IgnoreExtraProperties
data class Campaign(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val authorId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val clientId: String? = null,
    val clientName: String? = null,
    val description: String = "",
    val startDate: String? = null,
    val endDate: String? = null,
    val metaAdLink: String? = null,
    val externalLinks: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedExternalLinks(): List<CampaignExternalLink> =
        externalLinks.mapNotNull { m ->
            val u = (m["url"] as? String).orEmpty()
            if (u.isBlank()) return@mapNotNull null
            CampaignExternalLink(
                label = (m["label"] as? String).orEmpty().ifBlank { "Campaign Resource" },
                url = u
            )
        }
}

@Keep
@IgnoreExtraProperties
data class Idea(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val authorId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val description: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val category: String = "POST",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val postCategory: PostCategory get() = PostCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class MediaAsset(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val authorId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val type: String = "image",
    val url: String? = null,
    val thumbnailUrl: String? = null,
    val clientId: String? = null,
    val clientName: String? = null,
    val duration: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudioNotification(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val authorId: String = "",
    val memberUids: List<String> = emptyList(),
    val postId: String = "",
    val postTitle: String = "",
    val clientName: String = "",
    val type: String = "comment",
    val message: String = "",
    val comment: String? = null,
    val actorName: String = "",
    val actorEmail: String = "",
    val targetSummary: String? = null,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

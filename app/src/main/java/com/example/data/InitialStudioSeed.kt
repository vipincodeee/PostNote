package com.example.data

import com.google.firebase.firestore.FieldValue
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object InitialStudioSeed {
    private val fmt = DateTimeFormatter.ISO_LOCAL_DATE

    private fun dateOffset(days: Long): String = LocalDate.now().plusDays(days).format(fmt)

    fun buildSeedClients(
        workspaceId: String,
        ownerId: String,
        memberUids: List<String>
    ): List<Pair<String, Map<String, Any>>> {
        val now = FieldValue.serverTimestamp()
        return listOf(
            "client_cordori" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "name" to "Cordori",
                "handle" to "@cordori.atelier",
                "color" to "#C44D34",
                "notes" to "Refined tailoring & seasonal luxury knitwear lookbooks.",
                "socialUrl" to "https://instagram.com/cordori",
                "socialLinks" to listOf(
                    mapOf("platform" to "Instagram", "url" to "https://instagram.com/cordori", "label" to "@cordori.atelier"),
                    mapOf("platform" to "LinkedIn", "url" to "https://linkedin.com/company/cordori", "label" to "Cordori")
                ),
                "sortOrder" to 1L,
                "createdAt" to now,
                "updatedAt" to now
            ),
            "client_kudoli" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "name" to "Kudoli",
                "handle" to "@kudoli.studio",
                "color" to "#2563EB",
                "notes" to "Creator photography gear, visual storytelling & short-form hooks.",
                "socialUrl" to "https://instagram.com/kudoli",
                "socialLinks" to listOf(
                    mapOf("platform" to "Instagram", "url" to "https://instagram.com/kudoli", "label" to "@kudoli.studio"),
                    mapOf("platform" to "TikTok", "url" to "https://tiktok.com/@kudoli", "label" to "@kudoli")
                ),
                "sortOrder" to 2L,
                "createdAt" to now,
                "updatedAt" to now
            ),
            "client_cloudsync" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "name" to "CloudSync",
                "handle" to "@cloudsync_dev",
                "color" to "#15803D",
                "notes" to "Developer SaaS workflows, engineering humor & product releases.",
                "socialUrl" to "https://linkedin.com/company/cloudsync",
                "socialLinks" to listOf(
                    mapOf("platform" to "LinkedIn", "url" to "https://linkedin.com/company/cloudsync", "label" to "CloudSync"),
                    mapOf("platform" to "Twitter", "url" to "https://x.com/cloudsync_dev", "label" to "@cloudsync_dev")
                ),
                "sortOrder" to 3L,
                "createdAt" to now,
                "updatedAt" to now
            ),
            "client_lumen" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "name" to "Lumen Labs",
                "handle" to "@lumenlabs",
                "color" to "#9333EA",
                "notes" to "Minimalist architectural lighting & warm interior design.",
                "socialUrl" to "https://instagram.com/lumenlabs",
                "socialLinks" to listOf(
                    mapOf("platform" to "Instagram", "url" to "https://instagram.com/lumenlabs", "label" to "@lumenlabs")
                ),
                "sortOrder" to 4L,
                "createdAt" to now,
                "updatedAt" to now
            )
        )
    }

    fun buildSeedCampaigns(
        workspaceId: String,
        ownerId: String,
        memberUids: List<String>
    ): List<Pair<String, Map<String, Any>>> {
        val now = FieldValue.serverTimestamp()
        return listOf(
            "camp_winter" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "name" to "Winter Collection Launch",
                "clientId" to "client_cordori",
                "clientName" to "Cordori",
                "description" to "Seasonal cashmere lookbook, atelier reels, and styling guides.",
                "startDate" to dateOffset(-5),
                "endDate" to dateOffset(21),
                "metaAdLink" to "https://adsmanager.facebook.com",
                "externalLinks" to listOf(
                    mapOf("label" to "Lookbook Brief", "url" to "https://postnote.studio/briefs/cordori")
                ),
                "createdAt" to now,
                "updatedAt" to now
            ),
            "camp_creator" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "name" to "Creator Spotlight",
                "clientId" to "client_kudoli",
                "clientName" to "Kudoli",
                "description" to "Tokyo shoot behind-the-scenes, LUT color grading tips, and gear debates.",
                "startDate" to dateOffset(-2),
                "endDate" to dateOffset(18),
                "externalLinks" to emptyList<Map<String, Any>>(),
                "createdAt" to now,
                "updatedAt" to now
            ),
            "camp_dev" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "name" to "v4.2 Developer Release",
                "clientId" to "client_cloudsync",
                "clientName" to "CloudSync",
                "description" to "Release notes carousel, deployment tips, and Friday community check-ins.",
                "startDate" to dateOffset(0),
                "endDate" to dateOffset(14),
                "externalLinks" to emptyList<Map<String, Any>>(),
                "createdAt" to now,
                "updatedAt" to now
            )
        )
    }

    fun buildSeedPosts(
        workspaceId: String,
        ownerId: String,
        ownerName: String,
        ownerEmail: String,
        memberUids: List<String>
    ): List<Pair<String, Map<String, Any>>> {
        val now = FieldValue.serverTimestamp()
        val imgTokyo = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?w=800&auto=format&fit=crop&q=80"
        val imgCordori = "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=800&auto=format&fit=crop&q=80"
        val imgLighting = "https://images.unsplash.com/photo-1513694203232-719a280e022f?w=800&auto=format&fit=crop&q=80"
        val imgSetup = "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=800&auto=format&fit=crop&q=80"

        return listOf(
            "post_today_1" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "clientId" to "client_kudoli",
                "clientName" to "Kudoli",
                "campaignId" to "camp_creator",
                "campaign" to "Creator Spotlight",
                "date" to dateOffset(0),
                "status" to "In review",
                "category" to "BEHIND THE SCENES",
                "platform" to "Instagram",
                "title" to "Behind the Scenes: Tokyo Creative Shoot",
                "caption" to "From storyboard to final frame in Shibuya. Our creative team takes you behind the camera on our newest lifestyle campaign.",
                "mediaUrl" to imgTokyo,
                "mediaType" to "image",
                "media" to listOf(
                    mapOf("id" to "m_kudoli_1", "title" to "Tokyo Street Frame", "type" to "image", "url" to imgTokyo, "thumbnailUrl" to imgTokyo)
                ),
                "createdByName" to ownerName,
                "createdByEmail" to ownerEmail,
                "createdByRole" to "Owner",
                "submittedByName" to ownerName,
                "submittedByEmail" to ownerEmail,
                "submittedByRole" to "Owner",
                "activityLog" to listOf(
                    mapOf(
                        "id" to "act_seed_1",
                        "type" to "submitted_for_review",
                        "actorName" to ownerName,
                        "actorEmail" to ownerEmail,
                        "actorRole" to "Owner",
                        "timestamp" to dateOffset(0),
                        "comment" to "Ready for final lookbook review before scheduling.",
                        "details" to "Submitted post for approval"
                    )
                ),
                "createdAt" to now,
                "updatedAt" to now
            ),
            "post_today_2" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "clientId" to "client_cordori",
                "clientName" to "Cordori",
                "campaignId" to "camp_winter",
                "campaign" to "Winter Collection Launch",
                "date" to dateOffset(0),
                "status" to "Approved",
                "category" to "POST",
                "platform" to "Instagram",
                "title" to "Winter Collection Lookbook Drop",
                "caption" to "Warm tailoring meets timeless silhouettes. Explore our traceable cashmere drop now.",
                "mediaUrl" to imgCordori,
                "mediaType" to "image",
                "media" to listOf(
                    mapOf("id" to "m_cordori_1", "title" to "Cordori Lookbook", "type" to "image", "url" to imgCordori, "thumbnailUrl" to imgCordori)
                ),
                "createdByName" to ownerName,
                "createdByEmail" to ownerEmail,
                "createdByRole" to "Owner",
                "activityLog" to emptyList<Map<String, Any>>(),
                "createdAt" to now,
                "updatedAt" to now
            ),
            "post_upcoming_1" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "clientId" to "client_cloudsync",
                "clientName" to "CloudSync",
                "campaignId" to "camp_dev",
                "campaign" to "v4.2 Developer Release",
                "date" to dateOffset(2),
                "status" to "Scheduled",
                "category" to "TIPS",
                "platform" to "LinkedIn",
                "title" to "Zero-Downtime Edge Sync Checklist",
                "caption" to "Five habits top engineering teams use to keep distributed mobile apps fast offline and online.",
                "mediaUrl" to imgSetup,
                "mediaType" to "image",
                "media" to listOf(
                    mapOf("id" to "m_cloudsync_1", "title" to "Developer Desk", "type" to "image", "url" to imgSetup, "thumbnailUrl" to imgSetup)
                ),
                "createdByName" to ownerName,
                "createdByEmail" to ownerEmail,
                "createdByRole" to "Owner",
                "activityLog" to emptyList<Map<String, Any>>(),
                "createdAt" to now,
                "updatedAt" to now
            ),
            "post_upcoming_2" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "clientId" to "client_cordori",
                "clientName" to "Cordori",
                "campaignId" to "camp_winter",
                "campaign" to "Winter Collection Launch",
                "date" to dateOffset(4),
                "status" to "In review",
                "category" to "EDUCATE",
                "platform" to "LinkedIn",
                "title" to "Sustainable Cashmere Sourcing Story",
                "caption" to "How Cordori partners directly with heritage family mills for 100% traceable knitwear.",
                "mediaUrl" to "",
                "createdByName" to ownerName,
                "createdByEmail" to ownerEmail,
                "createdByRole" to "Owner",
                "submittedByName" to ownerName,
                "submittedByEmail" to ownerEmail,
                "submittedByRole" to "Owner",
                "activityLog" to emptyList<Map<String, Any>>(),
                "createdAt" to now,
                "updatedAt" to now
            ),
            "post_upcoming_3" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "clientId" to "client_lumen",
                "clientName" to "Lumen Labs",
                "date" to dateOffset(6),
                "status" to "Planned",
                "category" to "QUOTE",
                "platform" to "Instagram",
                "title" to "Warm Light Shapes Quiet Spaces",
                "caption" to "Design note for autumn living rooms: layer 2700K indirect glow instead of harsh overhead spots.",
                "mediaUrl" to imgLighting,
                "mediaType" to "image",
                "media" to listOf(
                    mapOf("id" to "m_lumen_1", "title" to "Warm Architectural Glow", "type" to "image", "url" to imgLighting, "thumbnailUrl" to imgLighting)
                ),
                "createdByName" to ownerName,
                "createdByEmail" to ownerEmail,
                "createdByRole" to "Owner",
                "activityLog" to emptyList<Map<String, Any>>(),
                "createdAt" to now,
                "updatedAt" to now
            ),
            "post_delayed_1" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "clientId" to "client_kudoli",
                "clientName" to "Kudoli",
                "campaignId" to "camp_creator",
                "campaign" to "Creator Spotlight",
                "date" to dateOffset(-1),
                "status" to "Planned",
                "category" to "ENGAGE",
                "platform" to "TikTok",
                "title" to "Creator Gear Showdown: 35mm vs 50mm",
                "caption" to "If you could only pack one prime lens for a 48-hour travel shoot, which one makes the bag?",
                "mediaUrl" to "",
                "createdByName" to ownerName,
                "createdByEmail" to ownerEmail,
                "createdByRole" to "Owner",
                "activityLog" to emptyList<Map<String, Any>>(),
                "createdAt" to now,
                "updatedAt" to now
            )
        )
    }

    fun buildSeedIdeas(
        workspaceId: String,
        ownerId: String,
        memberUids: List<String>
    ): List<Pair<String, Map<String, Any>>> {
        val now = FieldValue.serverTimestamp()
        return listOf(
            "idea_1" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "title" to "3 Ways to Style Cashmere for Travel",
                "description" to "Fast transition reel showing airport lounge, client coffee, and evening dinner looks.",
                "clientId" to "client_cordori",
                "clientName" to "Cordori",
                "category" to "TIPS",
                "createdAt" to now,
                "updatedAt" to now
            ),
            "idea_2" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "title" to "Founder Desk Setup Tour",
                "description" to "Cozy studio tour featuring camera rig, color calibration monitor, and lighting diagram.",
                "clientId" to "client_kudoli",
                "clientName" to "Kudoli",
                "category" to "BEHIND THE SCENES",
                "createdAt" to now,
                "updatedAt" to now
            ),
            "idea_3" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "title" to "Offline-First Architecture Breakdown",
                "description" to "Carousel explaining conflict resolution and instant UI feedback for mobile engineers.",
                "clientId" to "client_cloudsync",
                "clientName" to "CloudSync",
                "category" to "EDUCATE",
                "createdAt" to now,
                "updatedAt" to now
            )
        )
    }

    fun buildSeedMedia(
        workspaceId: String,
        ownerId: String,
        memberUids: List<String>
    ): List<Pair<String, Map<String, Any>>> {
        val now = FieldValue.serverTimestamp()
        val imgTokyo = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?w=800&auto=format&fit=crop&q=80"
        val imgCordori = "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=800&auto=format&fit=crop&q=80"
        val imgLighting = "https://images.unsplash.com/photo-1513694203232-719a280e022f?w=800&auto=format&fit=crop&q=80"
        val imgSetup = "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=800&auto=format&fit=crop&q=80"
        return listOf(
            "media_1" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "title" to "Tokyo Street Photography",
                "type" to "image",
                "url" to imgTokyo,
                "thumbnailUrl" to imgTokyo,
                "clientId" to "client_kudoli",
                "clientName" to "Kudoli",
                "createdAt" to now,
                "updatedAt" to now
            ),
            "media_2" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "title" to "Cordori Winter Lookbook",
                "type" to "image",
                "url" to imgCordori,
                "thumbnailUrl" to imgCordori,
                "clientId" to "client_cordori",
                "clientName" to "Cordori",
                "createdAt" to now,
                "updatedAt" to now
            ),
            "media_3" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "title" to "Lumen Interior Lighting",
                "type" to "image",
                "url" to imgLighting,
                "thumbnailUrl" to imgLighting,
                "clientId" to "client_lumen",
                "clientName" to "Lumen Labs",
                "createdAt" to now,
                "updatedAt" to now
            ),
            "media_4" to mapOf(
                "workspaceId" to workspaceId,
                "ownerId" to ownerId,
                "authorId" to ownerId,
                "memberUids" to memberUids,
                "title" to "CloudSync Engineering Desk",
                "type" to "image",
                "url" to imgSetup,
                "thumbnailUrl" to imgSetup,
                "clientId" to "client_cloudsync",
                "clientName" to "CloudSync",
                "createdAt" to now,
                "updatedAt" to now
            )
        )
    }
}

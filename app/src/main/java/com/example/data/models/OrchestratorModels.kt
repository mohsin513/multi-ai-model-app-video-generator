package com.example.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DetailedModelResult(
    val modelName: String,
    val responseText: String,
    val qualityScore: Float,
    val speedMs: Long,
    val tokensUsed: Int,
    val cost: Double,
    val confidenceScore: Float
)

@JsonClass(generateAdapter = true)
data class ComparisonCard(
    val modelName: String,
    val quality: String,
    val speed: String,
    val tokens: String,
    val cost: String,
    val confidence: String
)

@JsonClass(generateAdapter = true)
data class OrchestrationResult(
    val masterStatus: String,
    val mergedAnswer: String,
    val bestFacts: String,
    val bestLogic: String,
    val bestCode: String,
    val bestWriting: String,
    val confidenceScore: Float,
    val sources: List<String>,
    val citations: List<String>,
    val modelResults: List<DetailedModelResult>,
    val comparisonCards: List<ComparisonCard>
)

data class ChatSession(
    val id: String,
    val prompt: String,
    val timestamp: Long,
    val modelsSelected: List<String>,
    val result: OrchestrationResult? = null
)

data class TeamAgent(
    val id: String,
    val name: String,
    val role: String,
    val description: String,
    val systemPrompt: String,
    val isEnabled: Boolean = true
)

data class UsageStats(
    val totalRequests: Int = 12,
    val requestsLimit: Int = 30,
    val tokensSaved: Int = 42800,
    val costSavedDollars: Double = 1.24
)

enum class UserRole {
    GUEST, FREE_USER, PRO_USER, ENTERPRISE
}

enum class DashboardTab {
    DASHBOARD, WORKSPACE, VIDEO_GEN, VOICE_STUDIO, PHOTO_STUDIO, TEAM_AGENTS, HISTORY, SETTINGS
}

@JsonClass(generateAdapter = true)
data class VideoScene(
    val sceneNumber: Int,
    val title: String,
    val durationSeconds: Int,
    val scenePrompt: String,
    val style: String,
    val voiceoverText: String
)

@JsonClass(generateAdapter = true)
data class LongVideoJob(
    val id: String,
    val title: String,
    val scenes: List<VideoScene>,
    val audioTrack: String,
    val aspectRatio: String,
    val fps: Int,
    val status: String, // "QUEUED", "STORYBOARDING", "RENDERING_SCENES", "AUDIO_SYNTHESIS", "MERGING", "COMPLETED", "FAILED"
    val progress: Float,
    val currentRenderingScene: Int,
    val renderedFilePath: String?,
    val timestamp: Long,
    val gptsUsed: List<String>,
    val totalCost: Double,
    val renderingTimeSeconds: Int
)

data class ClonedVoice(
    val id: String,
    val name: String,
    val gender: String, // "MALE", "FEMALE", "NEUTRAL"
    val accuracy: Float,
    val sampleDurationSeconds: Int,
    val voiceNotes: String,
    val isSystemDefault: Boolean = false,
    val timestamp: Long
)

data class GenerativePhoto(
    val id: String,
    val title: String,
    val prompt: String,
    val style: String,
    val aspectRatio: String,
    val engine: String,
    // parameters that are editable in real-time
    val brightness: Float = 0f, // -100 to 100
    val contrast: Float = 0f,   // -100 to 100
    val saturation: Float = 0f, // -100 to 100
    val blur: Float = 0f,       // 0 to 50
    val hueRotation: Float = 0f, // 0 to 360
    val filterShader: String = "None", // e.g., "Cyan Matrix Glow", "Infrared Thermal"
    val stickerText: String = "",
    val timestamp: Long
)


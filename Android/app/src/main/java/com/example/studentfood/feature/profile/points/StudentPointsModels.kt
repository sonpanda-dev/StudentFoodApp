package com.example.studentfood.feature.profile.points

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Immutable
data class PointTitleUi(
    val titleId: String,
    val code: String,
    val name: String,
    val description: String,
    val minPoints: Int,
    val badgeIcon: String,
    val badgeColorHex: String,
    val unlocked: Boolean,
    val isEquipped: Boolean,
    val isHighest: Boolean,
    val pointsRemaining: Int
)

@Immutable
data class PointTransactionUi(
    val transactionId: String,
    val pointsDelta: Int,
    val balanceAfter: Int,
    val actionType: String,
    val description: String,
    val createdAt: String
)

@Immutable
data class PointEarnRuleUi(
    val action: String,
    val points: Int
)

@Immutable
data class StudentPointsSummaryUi(
    val userId: String = "",
    val rewardPoints: Int = 0,
    val totalReviews: Int = 0,
    val reviewerBadge: String = "Tân binh sành ăn",
    val currentTitle: PointTitleUi? = null,
    val nextTitle: PointTitleUi? = null,
    val pointsToNextTitle: Int = 0,
    val progressPercent: Float = 0f,
    val titles: List<PointTitleUi> = emptyList(),
    val recentTransactions: List<PointTransactionUi> = emptyList(),
    val earnRules: List<PointEarnRuleUi> = emptyList()
)

@Suppress("UNCHECKED_CAST")
fun parseStudentPointsSummary(raw: Map<String, Any?>?): StudentPointsSummaryUi? {
    if (raw == null) return null

    fun parseInt(v: Any?, default: Int = 0): Int = when (v) {
        is Number -> v.toInt()
        is String -> v.toDoubleOrNull()?.toInt() ?: default
        else -> default
    }

    fun parseFloat(v: Any?, default: Float = 0f): Float = when (v) {
        is Number -> v.toFloat()
        is String -> v.toFloatOrNull() ?: default
        else -> default
    }

    fun parseTitle(map: Map<String, Any?>?): PointTitleUi? {
        if (map == null) return null
        val id = map["titleId"]?.toString().orEmpty()
        if (id.isBlank()) return null
        return PointTitleUi(
            titleId = id,
            code = map["code"]?.toString().orEmpty(),
            name = map["name"]?.toString().orEmpty(),
            description = map["description"]?.toString().orEmpty(),
            minPoints = parseInt(map["minPoints"]),
            badgeIcon = map["badgeIcon"]?.toString() ?: "STAR",
            badgeColorHex = map["badgeColor"]?.toString() ?: "#2E7D32",
            unlocked = map["unlocked"] == true,
            isEquipped = map["isEquipped"] == true,
            isHighest = map["isHighest"] == true,
            pointsRemaining = parseInt(map["pointsRemaining"])
        )
    }

    val titlesRaw = raw["titles"] as? List<*> ?: emptyList<Any>()
    val titles = titlesRaw.mapNotNull { parseTitle(it as? Map<String, Any?>) }

    val txRaw = raw["recentTransactions"] as? List<*> ?: emptyList<Any>()
    val transactions = txRaw.mapNotNull { item ->
        val m = item as? Map<String, Any?> ?: return@mapNotNull null
        PointTransactionUi(
            transactionId = m["transactionId"]?.toString().orEmpty(),
            pointsDelta = parseInt(m["pointsDelta"]),
            balanceAfter = parseInt(m["balanceAfter"]),
            actionType = m["actionType"]?.toString().orEmpty(),
            description = m["description"]?.toString()?.takeIf { it.isNotBlank() } ?: "Cập nhật điểm thưởng",
            createdAt = formatIsoTimeShort(m["createdAt"]?.toString().orEmpty())
        )
    }

    val rulesRaw = raw["earnRules"] as? List<*> ?: emptyList<Any>()
    val earnRules = rulesRaw.mapNotNull { item ->
        val m = item as? Map<String, Any?> ?: return@mapNotNull null
        val action = m["action"]?.toString().orEmpty()
        if (action.isBlank()) return@mapNotNull null
        PointEarnRuleUi(action = action, points = parseInt(m["points"]))
    }

    return StudentPointsSummaryUi(
        userId = raw["userId"]?.toString().orEmpty(),
        rewardPoints = parseInt(raw["rewardPoints"]),
        totalReviews = parseInt(raw["totalReviews"]),
        reviewerBadge = raw["reviewerBadge"]?.toString().orEmpty().ifBlank { "Tân binh sành ăn" },
        currentTitle = parseTitle(raw["currentTitle"] as? Map<String, Any?>),
        nextTitle = parseTitle(raw["nextTitle"] as? Map<String, Any?>),
        pointsToNextTitle = parseInt(raw["pointsToNextTitle"]),
        progressPercent = parseFloat(raw["progressPercent"]).coerceIn(0f, 1f),
        titles = titles,
        recentTransactions = transactions,
        earnRules = earnRules
    )
}

fun resolvePointTitleIcon(iconCode: String?): ImageVector = when (iconCode?.trim()?.uppercase(Locale.ROOT)) {
    "SPROUT", "ECO" -> Icons.Rounded.Eco
    "LOCAL_DINING" -> Icons.Rounded.LocalDining
    "EXPLORE" -> Icons.Rounded.Explore
    "WORKSPACE_PREMIUM" -> Icons.Rounded.WorkspacePremium
    "MILITARY_TECH" -> Icons.Rounded.MilitaryTech
    "DIAMOND" -> Icons.Rounded.Diamond
    "AUTO_AWESOME" -> Icons.Rounded.AutoAwesome
    else -> Icons.Rounded.Star
}

fun parseBadgeHexColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}

private fun formatIsoTimeShort(iso: String): String {
    if (iso.isBlank()) return ""
    val formats = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss"
    )
    val out = SimpleDateFormat("HH:mm • dd/MM/yyyy", Locale.getDefault())
    for (pattern in formats) {
        try {
            val parser = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = parser.parse(iso.take(24))
            if (parsed != null) return out.format(parsed)
        } catch (_: Exception) {
        }
    }
    return iso.take(16).replace("T", " ")
}

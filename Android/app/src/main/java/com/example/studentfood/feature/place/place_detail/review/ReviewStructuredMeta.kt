package com.example.studentfood.feature.place.place_detail.review

import com.example.studentfood.domain.model.place.Review
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Nguồn chân lý thống nhất phía Android cho Review thực tế sinh viên:
 * - Mã hóa/giải mã 6 tiêu chí cấu trúc & ngữ cảnh trải nghiệm (tương thích 100% Backend + Render)
 * - Đánh giá độ tin cậy (Trust Score + Badges)
 * - Chống spam, chống link quảng cáo / SĐT rác / seeding ngay trên client
 * - Danh mục lý do báo cáo review khớp MySQL ENUM reports.report_type
 */
object ReviewStructuredMeta {

    const val META_PREFIX = "__sf_meta__:"

    data class DiningModeOption(val code: String, val label: String)
    data class TimeSlotOption(val code: String, val label: String)
    data class CriterionMeta(val key: String, val label: String, val shortLabel: String, val hint: String)
    data class ReportReasonOption(
        val reportType: String,
        val reportTypeCustom: String,
        val label: String,
        val description: String
    )

    data class ParsedMeta(
        val cleanDishes: MutableList<String>,
        val portionRating: Float?,
        val hygieneRating: Float?,
        val diningMode: String?,
        val visitTimeSlot: String?,
        val visitedAt: String?
    )

    data class TrustResult(
        val score: Int,
        val level: String,
        val badges: MutableList<String>
    )

    val CRITERIA = listOf(
        CriterionMeta("taste", "Hương vị", "Hương vị", "Đậm đà, hợp khẩu vị"),
        CriterionMeta("portion", "Khẩu phần", "Khẩu phần", "Đầy đặn, ăn no"),
        CriterionMeta("hygiene", "Vệ sinh", "Vệ sinh", "Sạch sẽ, an toàn"),
        CriterionMeta("price", "Giá cả", "Giá cả", "Hợp túi tiền SV"),
        CriterionMeta("service", "Thái độ phục vụ", "Phục vụ", "Nhanh nhẹn, thân thiện"),
        CriterionMeta("space", "Không gian", "Không gian", "Thoáng mát, chỗ ngồi")
    )

    val DINING_MODES = listOf(
        DiningModeOption("DINE_IN", "Ăn tại quán"),
        DiningModeOption("TAKEAWAY", "Mang về"),
        DiningModeOption("DELIVERY", "Giao hàng")
    )

    val VISIT_TIME_SLOTS = listOf(
        TimeSlotOption("MORNING", "Bữa sáng"),
        TimeSlotOption("NOON", "Bữa trưa"),
        TimeSlotOption("EVENING", "Bữa tối"),
        TimeSlotOption("LATE_NIGHT", "Ăn đêm")
    )

    val QUICK_PRICE_PRESETS = listOf(20000L, 25000L, 32000L, 40000L, 50000L)

    val REPORT_REASONS = listOf(
        ReportReasonOption(
            reportType = "FAKE_ACCOUNT",
            reportTypeCustom = "Đánh giá giả / Seeding",
            label = "Đánh giá giả / Seeding",
            description = "Nghi ngờ chủ quán tự chấm điểm, tài khoản ảo hoặc buff sao không trung thực"
        ),
        ReportReasonOption(
            reportType = "SPAM",
            reportTypeCustom = "Spam / Quảng cáo",
            label = "Spam / Quảng cáo rác",
            description = "Chứa link quảng cáo, lặp nội dung vô nghĩa hoặc tuyển dụng lừa đảo"
        ),
        ReportReasonOption(
            reportType = "INCORRECT_INFO",
            reportTypeCustom = "Sai giá tiền / thông tin món",
            label = "Sai giá tiền hoặc thông tin món ăn",
            description = "Giá thực trả, tên món hoặc nhận xét sai lệch rõ rệt so với thực tế"
        ),
        ReportReasonOption(
            reportType = "SCAM",
            reportTypeCustom = "Ảnh không đúng thực tế",
            label = "Ảnh món ăn không đúng thực tế",
            description = "Sử dụng ảnh mạng, ảnh quán khác hoặc nội dung dàn dựng"
        ),
        ReportReasonOption(
            reportType = "INAPPROPRIATE_CONTENT",
            reportTypeCustom = "Ngôn từ không phù hợp",
            label = "Ngôn từ thô tục / Xúc phạm",
            description = "Công kích cá nhân hoặc vi phạm chuẩn mực cộng đồng sinh viên"
        ),
        ReportReasonOption(
            reportType = "OTHER",
            reportTypeCustom = "Lý do khác",
            label = "Lý do khác",
            description = "Mô tả cụ thể để Ban Quản trị kiểm tra nhanh hơn"
        )
    )

    private val REPEATED_CHAR_REGEX = Regex("(.)\\1{4,}")
    private val REPEATED_WORD_REGEX = Regex("\\b([\\p{L}]{2,})\\b(?:\\s+\\1\\b){3,}", RegexOption.IGNORE_CASE)
    private val SPAM_LINK_REGEX = Regex(
        "(https?://|www\\.|\\b[a-z0-9-]+\\.(com|vn|net|org|io|xyz|shop|click)\\b|zalo\\.me|bit\\.ly|t\\.me)",
        RegexOption.IGNORE_CASE
    )
    private val PHONE_SPAM_REGEX = Regex("(?<!\\d)(?:\\+84|0)[35789](?:[\\s.-]?\\d){8}(?!\\d)")
    private val SEEDING_PHRASES = listOf(
        "nhận booking",
        "nhận viết review",
        "dịch vụ review",
        "tăng đánh giá",
        "mua đánh giá",
        "seeding uy tín",
        "liên hệ zalo",
        "ib zalo",
        "inbox zalo",
        "tuyển ctv",
        "việc nhẹ lương cao"
    )

    @JvmStatic
    fun roundHalfStep(value: Float): Float {
        val clamped = value.coerceIn(1.0f, 5.0f)
        return (clamped * 2f).roundToInt() / 2f
    }

    @JvmStatic
    fun todayIso(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    @JvmStatic
    fun defaultTimeSlot(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..9 -> "MORNING"
            in 10..14 -> "NOON"
            in 15..20 -> "EVENING"
            else -> "LATE_NIGHT"
        }
    }

    @JvmStatic
    fun formatScore(score: Float?): String {
        if (score == null || score <= 0f) return "—"
        val rounded = (score * 10f).roundToInt() / 10f
        return if (rounded % 1f == 0f) {
            rounded.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
    }

    @JvmStatic
    fun formatVnd(amount: Long?): String {
        if (amount == null || amount <= 0L) return ""
        val nf = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${nf.format(amount)}đ"
    }

    @JvmStatic
    fun diningModeLabel(code: String?): String? {
        if (code.isNullOrBlank()) return null
        return DINING_MODES.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }?.label
    }

    @JvmStatic
    fun visitTimeSlotLabel(code: String?): String? {
        if (code.isNullOrBlank()) return null
        return VISIT_TIME_SLOTS.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }?.label
    }

    @JvmStatic
    fun formatVisitedDate(isoDate: String?): String? {
        if (isoDate.isNullOrBlank()) return null
        val trimmed = isoDate.trim().take(10)
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmed)) return null
        if (trimmed == todayIso()) return "Hôm nay"
        val parts = trimmed.split("-")
        return "${parts[2]}/${parts[1]}/${parts[0]}"
    }

    @JvmStatic
    fun encodeOrderedItemsWithMeta(
        dishes: List<String>?,
        portionRating: Float?,
        hygieneRating: Float?,
        diningMode: String?,
        visitTimeSlot: String?,
        visitedAt: String?
    ): List<String> {
        val result = ArrayList<String>()
        dishes?.forEach { raw ->
            val trimmed = raw.trim()
            if (trimmed.isNotEmpty() && !trimmed.startsWith(META_PREFIX)) {
                val clipped = trimmed.take(80)
                if (!result.contains(clipped) && result.size < 8) {
                    result.add(clipped)
                }
            }
        }
        val json = JSONObject()
        if (portionRating != null && portionRating >= 1f) {
            json.put("portionRating", roundHalfStep(portionRating).toDouble())
        }
        if (hygieneRating != null && hygieneRating >= 1f) {
            json.put("hygieneRating", roundHalfStep(hygieneRating).toDouble())
        }
        if (!diningMode.isNullOrBlank()) {
            json.put("diningMode", diningMode.trim().uppercase(Locale.ROOT))
        }
        if (!visitTimeSlot.isNullOrBlank()) {
            json.put("visitTimeSlot", visitTimeSlot.trim().uppercase(Locale.ROOT))
        }
        if (!visitedAt.isNullOrBlank()) {
            json.put("visitedAt", visitedAt.trim().take(10))
        }
        if (json.length() > 0) {
            result.add(META_PREFIX + json.toString())
        }
        return result
    }

    @JvmStatic
    fun extractFromOrderedItems(rawItems: List<String>?): ParsedMeta {
        val dishes = ArrayList<String>()
        var portion: Float? = null
        var hygiene: Float? = null
        var mode: String? = null
        var slot: String? = null
        var date: String? = null

        rawItems?.forEach { raw ->
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return@forEach
            if (trimmed.startsWith(META_PREFIX)) {
                try {
                    val obj = JSONObject(trimmed.substring(META_PREFIX.length))
                    if (obj.has("portionRating") && !obj.isNull("portionRating")) {
                        portion = roundHalfStep(obj.optDouble("portionRating", 0.0).toFloat())
                    }
                    if (obj.has("hygieneRating") && !obj.isNull("hygieneRating")) {
                        hygiene = roundHalfStep(obj.optDouble("hygieneRating", 0.0).toFloat())
                    }
                    if (obj.has("diningMode") && !obj.isNull("diningMode")) {
                        mode = obj.optString("diningMode").takeIf { it.isNotBlank() }
                    }
                    if (obj.has("visitTimeSlot") && !obj.isNull("visitTimeSlot")) {
                        slot = obj.optString("visitTimeSlot").takeIf { it.isNotBlank() }
                    }
                    if (obj.has("visitedAt") && !obj.isNull("visitedAt")) {
                        date = obj.optString("visitedAt").takeIf { it.isNotBlank() }
                    }
                } catch (_: Exception) {
                }
            } else if (!dishes.contains(trimmed)) {
                dishes.add(trimmed)
            }
        }
        return ParsedMeta(dishes, portion, hygiene, mode, slot, date)
    }

    @JvmStatic
    fun evaluateTrust(
        isVerifiedCheckin: Boolean,
        mediaCount: Int,
        spentAmount: Long?,
        dishesCount: Int,
        criteriaCount: Int,
        hasContext: Boolean,
        contentLength: Int,
        hasUniversity: Boolean
    ): TrustResult {
        var score = 15
        val badges = ArrayList<String>()
        val hasPhoto = mediaCount > 0
        val hasPrice = spentAmount != null && spentAmount >= 5000L

        if (isVerifiedCheckin) {
            score += 25
            badges.add("VERIFIED_CHECKIN")
        }
        if (hasPhoto) {
            score += 22
            badges.add("REAL_PHOTO")
        }
        if (hasPrice) {
            score += 12
            badges.add("VERIFIED_PRICE")
        }
        if (dishesCount > 0) score += 4
        if (criteriaCount >= 4) {
            score += 10
            badges.add("DETAILED_CRITERIA")
        }
        if (hasContext) score += 4
        if (contentLength >= 50) score += 5
        if (hasUniversity) score += 3

        val finalScore = score.coerceAtMost(100)
        val verifiedExp = isVerifiedCheckin || (hasPhoto && hasPrice && criteriaCount >= 4)
        if (verifiedExp && !badges.contains("VERIFIED_EXPERIENCE")) {
            badges.add(0, "VERIFIED_EXPERIENCE")
        }
        val level = when {
            finalScore >= 75 -> "HIGH"
            finalScore >= 45 -> "MEDIUM"
            else -> "STANDARD"
        }
        return TrustResult(finalScore, level, badges)
    }

    @JvmStatic
    fun evaluateReviewTrust(review: Review): TrustResult {
        val criteriaCount = listOfNotNull(
            review.tasteRating,
            review.portionRating,
            review.hygieneRating,
            review.priceRating,
            review.serviceRating,
            review.spaceRating
        ).count { it > 0f }

        return evaluateTrust(
            isVerifiedCheckin = review.isVerifiedCheckin,
            mediaCount = review.imageUrls.size,
            spentAmount = review.spentAmount,
            dishesCount = review.orderedItems?.size ?: 0,
            criteriaCount = criteriaCount,
            hasContext = !review.diningMode.isNullOrBlank() || !review.visitTimeSlot.isNullOrBlank(),
            contentLength = review.getReviewText()?.trim()?.length ?: 0,
            hasUniversity = !review.authorUniversity.isNullOrBlank()
        )
    }

    @JvmStatic
    fun validateReviewDraft(title: String?, content: String, spentAmount: Long?): String? {
        val trimmed = content.trim()
        if (trimmed.length < 15) {
            return "Nhận xét thực tế cần tối thiểu 15 ký tự để giúp sinh viên khác tham khảo chính xác hơn."
        }
        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size < 4) {
            return "Vui lòng chia sẻ ít nhất 4 từ về hương vị, khẩu phần hoặc giá cả của món ăn."
        }
        val fullText = "${title.orEmpty()} $trimmed".lowercase(Locale.ROOT)
        if (REPEATED_CHAR_REGEX.containsMatchIn(fullText) || REPEATED_WORD_REGEX.containsMatchIn(fullText)) {
            return "Nội dung có ký tự hoặc từ lặp bất thường (dấu hiệu spam). Vui lòng viết tự nhiên hơn."
        }
        if (SPAM_LINK_REGEX.containsMatchIn(fullText)) {
            return "Không được chèn đường dẫn quảng cáo hoặc liên kết ngoài vào bài đánh giá."
        }
        if (PHONE_SPAM_REGEX.containsMatchIn(fullText)) {
            return "Không được chèn số điện thoại quảng cáo vào bài đánh giá sinh viên."
        }
        for (phrase in SEEDING_PHRASES) {
            if (fullText.contains(phrase)) {
                return "Nội dung có dấu hiệu quảng cáo hoặc đánh giá giả (seeding)."
            }
        }
        if (spentAmount != null && (spentAmount < 5000L || spentAmount > 5000000L)) {
            return "Giá tiền thực tế đã trả cần nằm trong khoảng 5.000đ – 5.000.000đ."
        }
        return null
    }
}

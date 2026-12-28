package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Dịch vụ kiểm duyệt nội dung (Content Moderation & Anti-Spam / Anti-Fake Review) phía Server:
 * - Kiểm tra spam ký tự lặp lại, từ lặp lại liên tiếp, chuỗi vô nghĩa (gibberish)
 * - Phát hiện link quảng cáo, số điện thoại spam, mẫu seeding đánh giá giả
 * - Kiểm tra từ ngữ thô tục, xúc phạm
 * - Kiểm tra độ dài hợp lệ và tính hợp lý của giá tiền thực trả trong review sinh viên
 */
@Service
@Slf4j
public class ContentModerationService {

    // Regex phát hiện ký tự lặp liên tục vô nghĩa: aaaaa, 11111, .....
    private static final Pattern REPEATED_CHAR_PATTERN = Pattern.compile("(.)\\1{4,}");
    // Regex phát hiện chuỗi chỉ toàn 1 ký tự lặp lại (>= 4 ký tự): aaaa, bbbb
    private static final Pattern ALL_SAME_CHAR_PATTERN = Pattern.compile("^(.)\\1{3,}$");
    // Regex phát hiện lặp nguyên 1 từ >= 4 lần liên tiếp: "ngon ngon ngon ngon"
    private static final Pattern REPEATED_WORD_PATTERN = Pattern.compile("(?iu)\\b(\\p{L}{2,})\\b(?:\\s+\\1\\b){3,}");
    // Regex phát hiện URL / link quảng cáo
    private static final Pattern SPAM_LINK_PATTERN = Pattern.compile(
            "(?i)(https?://|www\\.|\\b[a-z0-9-]+\\.(com|vn|net|org|io|xyz|shop|click)\\b|zalo\\.me|bit\\.ly|tinyurl\\.com|t\\.me)"
    );
    // Regex phát hiện số điện thoại Việt Nam dùng để spam/quảng cáo
    private static final Pattern PHONE_SPAM_PATTERN = Pattern.compile("(?<!\\d)(?:\\+84|0)[35789](?:[\\s.-]?\\d){8}(?!\\d)");

    // Mẫu seeding / mua bán đánh giá giả
    private static final List<String> SEEDING_PHRASES = Arrays.asList(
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
            "việc nhẹ lương cao",
            "cờ bạc",
            "nhà cái",
            "nổ hũ",
            "tài xỉu"
    );

    // Danh sách từ cấm / thô tục / xúc phạm cơ bản
    private static final Set<String> PROFANITY_SET = new HashSet<>(Arrays.asList(
            "đụ", "địt", "đm", "đkm", "dm", "dkm", "vcl", "vl", "vkl", "clgt",
            "chó chết", "lồn", "buồi", "cặc", "thằng chó", "đồ chó", "ngu lồn", "óc chó",
            "fuck", "bitch", "shit", "asshole", "motherfucker", "cunt", "dick"
    ));

    private static final BigDecimal MIN_REASONABLE_SPENT = new BigDecimal("5000");
    private static final BigDecimal MAX_REASONABLE_SPENT = new BigDecimal("5000000");

    /**
     * Kiểm duyệt nội dung bình luận / đánh giá cơ bản.
     */
    public void validateContent(String title, String content) {
        if (content == null || content.trim().length() < 5) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Nội dung quá ngắn, vui lòng nhập ít nhất 5 ký tự.");
        }
        checkCommonModerationRules(title, content);
    }

    /**
     * Kiểm duyệt chặt chẽ dành riêng cho Review quán ăn sinh viên (chống spam, chống seeding, kiểm tra giá hợp lý).
     */
    public void validateReviewContent(String title, String content, BigDecimal spentAmount) {
        if (content == null || content.trim().length() < 15) {
            throw new AppException(
                    ErrorCode.VALIDATION_ERROR,
                    "Nhận xét thực tế cần tối thiểu 15 ký tự để giúp sinh viên khác tham khảo chính xác hơn."
            );
        }

        String trimmed = content.trim();
        String[] words = trimmed.split("\\s+");
        if (words.length < 4) {
            throw new AppException(
                    ErrorCode.VALIDATION_ERROR,
                    "Vui lòng chia sẻ ít nhất 4 từ về trải nghiệm món ăn, khẩu phần hoặc giá cả của bạn."
            );
        }

        // Kiểm tra tỷ lệ chữ cái thực tế (chống nhập toàn ký tự đặc biệt hoặc số vô nghĩa)
        long letterCount = trimmed.chars().filter(Character::isLetter).count();
        if (letterCount < 10) {
            throw new AppException(
                    ErrorCode.VALIDATION_ERROR,
                    "Nội dung đánh giá chưa đủ thông tin rõ ràng. Vui lòng mô tả trải nghiệm ăn uống thực tế."
            );
        }

        checkCommonModerationRules(title, trimmed);

        String fullText = ((title != null ? title + " " : "") + trimmed).toLowerCase(Locale.ROOT);

        // Chống lặp từ liên tiếp (VD: "ngon ngon ngon ngon")
        if (REPEATED_WORD_PATTERN.matcher(fullText).find()) {
            log.warn("Phát hiện spam lặp từ trong đánh giá: {}", trimmed);
            throw new AppException(
                    ErrorCode.VALIDATION_ERROR,
                    "Nội dung đánh giá có dấu hiệu lặp từ spam. Vui lòng viết nhận xét tự nhiên hơn."
            );
        }

        // Chặn link quảng cáo & số điện thoại rác
        if (SPAM_LINK_PATTERN.matcher(fullText).find()) {
            log.warn("Phát hiện link quảng cáo trong đánh giá");
            throw new AppException(
                    ErrorCode.VALIDATION_ERROR,
                    "Không được chèn đường dẫn quảng cáo hoặc liên kết ngoài vào bài đánh giá."
            );
        }
        if (PHONE_SPAM_PATTERN.matcher(fullText).find()) {
            log.warn("Phát hiện số điện thoại spam trong đánh giá");
            throw new AppException(
                    ErrorCode.VALIDATION_ERROR,
                    "Không được chèn số điện thoại quảng cáo vào bài đánh giá sinh viên."
            );
        }

        // Chặn mẫu seeding / spam thương mại
        for (String phrase : SEEDING_PHRASES) {
            if (fullText.contains(phrase)) {
                log.warn("Phát hiện mẫu seeding '{}' trong đánh giá", phrase);
                throw new AppException(
                        ErrorCode.VALIDATION_ERROR,
                        "Nội dung có dấu hiệu quảng cáo hoặc đánh giá giả (seeding), không được phép đăng."
                );
            }
        }

        // Kiểm tra giá thực trả hợp lý để không làm lệch thống kê giá sinh viên
        if (spentAmount != null) {
            if (spentAmount.compareTo(MIN_REASONABLE_SPENT) < 0 || spentAmount.compareTo(MAX_REASONABLE_SPENT) > 0) {
                throw new AppException(
                        ErrorCode.VALIDATION_ERROR,
                        "Giá tiền thực tế đã trả cần nằm trong khoảng từ 5.000đ đến 5.000.000đ."
                );
            }
        }
    }

    private void checkCommonModerationRules(String title, String content) {
        String fullText = (title != null ? title + " " : "") + content;
        String normalized = fullText.trim().toLowerCase(Locale.ROOT);

        // 1. Kiểm tra spam chuỗi ký tự lặp lại
        if (ALL_SAME_CHAR_PATTERN.matcher(content.trim()).matches() ||
                REPEATED_CHAR_PATTERN.matcher(normalized).find()) {
            log.warn("Phát hiện spam ký tự lặp lại trong nội dung: {}", content);
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Nội dung chứa ký tự lặp lại bất thường hoặc có dấu hiệu spam.");
        }

        // 2. Kiểm tra từ ngữ thô tục / xúc phạm
        for (String badWord : PROFANITY_SET) {
            if (containsBadWord(normalized, badWord)) {
                log.warn("Phát hiện từ ngữ không phù hợp '{}' trong nội dung", badWord);
                throw new AppException(ErrorCode.VALIDATION_ERROR, "Nội dung chứa từ ngữ không phù hợp với chuẩn mực cộng đồng.");
            }
        }
    }

    private boolean containsBadWord(String text, String badWord) {
        if (badWord.contains(" ")) {
            return text.contains(badWord);
        }
        Pattern wordPattern = Pattern.compile("(?U)\\b" + Pattern.quote(badWord) + "\\b", Pattern.CASE_INSENSITIVE);
        return wordPattern.matcher(text).find()
                || text.contains(" " + badWord + " ")
                || text.startsWith(badWord + " ")
                || text.endsWith(" " + badWord);
    }
}

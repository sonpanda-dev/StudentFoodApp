package com.pandafood.service;

import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Dịch vụ kiểm duyệt nội dung (Content Moderation & Anti-Spam) phía Server:
 * - Kiểm tra spam ký tự lặp lại / gibberish vô nghĩa
 * - Kiểm tra từ ngữ thô tục, xúc phạm
 * - Kiểm tra độ dài hợp lệ của bài đánh giá và bình luận
 */
@Service
@Slf4j
public class ContentModerationService {

    // Regex phát hiện ký tự lặp liên tục vô nghĩa: aaaaa, 11111, .....
    private static final Pattern REPEATED_CHAR_PATTERN = Pattern.compile("(.)\\1{4,}");
    // Regex phát hiện chuỗi chỉ toàn 1 ký tự lặp lại (>= 4 ký tự) như client: aaaa, bbbb
    private static final Pattern ALL_SAME_CHAR_PATTERN = Pattern.compile("^(.)\\1{3,}$");

    // Danh sách từ cấm / thô tục / xúc phạm cơ bản
    private static final Set<String> PROFANITY_SET = new HashSet<>(Arrays.asList(
            "đụ", "địt", "đm", "đkm", "dm", "dkm", "vcl", "vl", "vkl", "clgt",
            "chó chết", "lồn", "buồi", "cặc", "thằng chó", "đồ chó", "ngu lồn", "óc chó",
            "fuck", "bitch", "shit", "asshole", "motherfucker", "cunt", "dick"
    ));

    /**
     * Kiểm duyệt nội dung đánh giá hoặc bình luận.
     * @param title Tiêu đề bài đánh giá (có thể null)
     * @param content Nội dung chi tiết
     */
    public void validateContent(String title, String content) {
        if (content == null || content.trim().length() < 5) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Nội dung đánh giá quá ngắn, vui lòng nhập ít nhất 5 ký tự.");
        }

        String fullText = (title != null ? title + " " : "") + content;
        String normalized = fullText.trim().toLowerCase();

        // 1. Kiểm tra spam chuỗi lặp lại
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
        return wordPattern.matcher(text).find() || text.contains(" " + badWord + " ") || text.startsWith(badWord + " ") || text.endsWith(" " + badWord);
    }
}

package com.example.studentfood.core.media.video;

import android.content.Context;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;

import java.io.File;
import java.io.InputStream;
import java.util.Locale;

/**
 * Tiện ích kiểm tra tính hợp lệ của video:
 * - Giới hạn thời lượng: 3s – 60s (chuẩn Reels / TikTok).
 * - Giới hạn dung lượng: Tối đa 35 MB.
 * - Trích xuất kích thước và độ phân giải hiển thị.
 */
public class VideoValidationHelper {

    private static final String TAG = "VideoValidationHelper";

    public static final long MIN_DURATION_MS = 3_000;       // 3 giây
    public static final long MAX_DURATION_MS = 60_000;      // 60 giây (1 phút)
    public static final long MAX_SIZE_BYTES = 35 * 1024 * 1024; // 35 MB

    public static class ValidationResult {
        public final boolean isValid;
        public final String errorMessage;
        public final long durationMs;
        public final long sizeBytes;
        public final int width;
        public final int height;

        public ValidationResult(boolean isValid, String errorMessage, long durationMs, long sizeBytes, int width, int height) {
            this.isValid = isValid;
            this.errorMessage = errorMessage;
            this.durationMs = durationMs;
            this.sizeBytes = sizeBytes;
            this.width = width;
            this.height = height;
        }

        public String getFormattedDuration() {
            long seconds = durationMs / 1000;
            long minutes = seconds / 60;
            long remSeconds = seconds % 60;
            if (minutes > 0) {
                return String.format(Locale.getDefault(), "%d:%02d", minutes, remSeconds);
            }
            return String.format(Locale.getDefault(), "%ds", seconds);
        }

        public String getFormattedSize() {
            if (sizeBytes <= 0) return "0 MB";
            double mb = (double) sizeBytes / (1024 * 1024);
            return String.format(Locale.getDefault(), "%.1f MB", mb);
        }

        public String getSummaryInfo() {
            return getFormattedDuration() + " • " + getFormattedSize();
        }
    }

    public static ValidationResult validate(Context context, Uri uri) {
        if (context == null || uri == null) {
            return new ValidationResult(false, "Đường dẫn video không hợp lệ", 0, 0, 0, 0);
        }

        long durationMs = 0;
        long sizeBytes = getFileSize(context, uri);
        int width = 0;
        int height = 0;

        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(context, uri);
            String durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (durStr != null) durationMs = Long.parseLong(durStr);

            String wStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
            if (wStr != null) width = Integer.parseInt(wStr);

            String hStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
            if (hStr != null) height = Integer.parseInt(hStr);

            String rotStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
            if ("90".equals(rotStr) || "270".equals(rotStr)) {
                int temp = width;
                width = height;
                height = temp;
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi đọc metadata video", e);
        } finally {
            try {
                retriever.release();
            } catch (Exception ignored) {}
        }

        if (durationMs > 0 && durationMs < MIN_DURATION_MS) {
            return new ValidationResult(false, "Video quá ngắn (tối thiểu 3 giây). Vui lòng chọn video dài hơn.", durationMs, sizeBytes, width, height);
        }

        if (durationMs > MAX_DURATION_MS) {
            long sec = durationMs / 1000;
            return new ValidationResult(false,
                    String.format(Locale.getDefault(), "Video dài %d giây. Giới hạn video ngắn là tối đa 60 giây.", sec),
                    durationMs, sizeBytes, width, height);
        }

        if (sizeBytes > MAX_SIZE_BYTES) {
            double mb = (double) sizeBytes / (1024 * 1024);
            return new ValidationResult(false,
                    String.format(Locale.getDefault(), "Video có dung lượng %.1f MB (vượt quá giới hạn 35 MB). Vui lòng chọn video nhẹ hơn.", mb),
                    durationMs, sizeBytes, width, height);
        }

        return new ValidationResult(true, null, durationMs, sizeBytes, width, height);
    }

    public static long getFileSize(Context context, Uri uri) {
        if ("file".equalsIgnoreCase(uri.getScheme()) && uri.getPath() != null) {
            File f = new File(uri.getPath());
            if (f.exists()) return f.length();
        }

        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                    return cursor.getLong(sizeIndex);
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }

        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            if (is != null) {
                return is.available();
            }
        } catch (Exception ignored) {}

        return 0;
    }
}

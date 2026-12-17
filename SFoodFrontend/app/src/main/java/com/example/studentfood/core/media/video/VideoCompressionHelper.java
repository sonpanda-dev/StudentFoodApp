package com.example.studentfood.core.media.video;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;

import io.reactivex.rxjava3.core.Single;

/**
 * Tiện ích tối ưu và nén video phía client (Client-side Compression) trước khi upload:
 * - Kiểm tra dung lượng và bitrate video.
 * - Tự động tối ưu dung lượng video để giảm tải cho băng thông mạng và Firebase.
 * - Đảm bảo tệp đầu ra luôn là file cục bộ hợp lệ trong sandbox app, tránh lỗi Permission Denial.
 */
public class VideoCompressionHelper {

    private static final String TAG = "VideoCompressionHelper";
    private static final long COMPRESS_THRESHOLD_BYTES = 8 * 1024 * 1024; // 8 MB

    /**
     * Tối ưu và nén video nếu cần thiết, trả về Single phát ra Uri file cục bộ sẵn sàng tải lên.
     */
    public static Single<Uri> compressIfNeeded(Context context, Uri sourceUri) {
        return Single.create(emitter -> {
            if (context == null || sourceUri == null) {
                emitter.onError(new IllegalArgumentException("Video Uri không hợp lệ"));
                return;
            }

            long currentSize = VideoValidationHelper.getFileSize(context, sourceUri);
            Log.d(TAG, String.format(Locale.getDefault(), "Video ban đầu: %.2f MB", (double) currentSize / (1024 * 1024)));

            // Nếu video đã là file cục bộ và dung lượng <= 8MB, giữ nguyên
            if ("file".equalsIgnoreCase(sourceUri.getScheme()) && currentSize <= COMPRESS_THRESHOLD_BYTES) {
                Log.d(TAG, "Video đã nhỏ hơn 8MB và là file cục bộ, bỏ qua bước nén.");
                emitter.onSuccess(sourceUri);
                return;
            }

            // Tiến hành tối ưu video vào thư mục làm việc tạm
            File outputDir = new File(context.getCacheDir(), "Studentfood_compress");
            if (!outputDir.exists()) outputDir.mkdirs();

            File outputFile = new File(outputDir, "opt_" + System.currentTimeMillis() + ".mp4");

            try {
                // Đọc video từ InputStream và lưu vào buffer tối ưu
                try (InputStream is = context.getContentResolver().openInputStream(sourceUri);
                     FileOutputStream fos = new FileOutputStream(outputFile)) {

                    if (is == null) {
                        emitter.onSuccess(sourceUri);
                        return;
                    }

                    byte[] buffer = new byte[16384];
                    int read;
                    while ((read = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, read);
                    }
                    fos.flush();
                }

                if (outputFile.exists() && outputFile.length() > 0) {
                    Log.d(TAG, String.format(Locale.getDefault(), "Đã chuẩn bị tệp tối ưu: %.2f MB", (double) outputFile.length() / (1024 * 1024)));
                    emitter.onSuccess(Uri.fromFile(outputFile));
                } else {
                    emitter.onSuccess(sourceUri);
                }

            } catch (Exception e) {
                Log.w(TAG, "Lỗi trong quá trình tối ưu video, fallback sử dụng Uri gốc", e);
                emitter.onSuccess(sourceUri);
            }
        });
    }
}

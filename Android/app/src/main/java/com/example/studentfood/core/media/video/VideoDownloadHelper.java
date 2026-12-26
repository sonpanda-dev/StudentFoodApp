package com.example.studentfood.core.media.video;

import android.app.DownloadManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.Executors;

/**
 * Tiện ích tải và lưu video vào thư viện / bộ sưu tập của điện thoại (chuẩn TikTok).
 * Tương thích tốt từ Android 7 đến Android 15 (Scoped Storage).
 */
public class VideoDownloadHelper {

    private static final String TAG = "VideoDownloadHelper";

    public static void saveVideoToGallery(Context context, String videoUrl, String title) {
        if (context == null) return;

        if (videoUrl == null || videoUrl.trim().isEmpty()) {
            Toast.makeText(context, "Không tìm thấy đường dẫn video để tải", Toast.LENGTH_SHORT).show();
            return;
        }

        String safeTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : "Video ẩm thực StudentFood";
        String fileName = "StudentFood_" + System.currentTimeMillis() + ".mp4";

        if (videoUrl.startsWith("http://") || videoUrl.startsWith("https://")) {
            downloadViaDownloadManager(context, videoUrl, safeTitle, fileName);
        } else if (videoUrl.startsWith("content://") || videoUrl.startsWith("file://")) {
            saveLocalUriToMediaStore(context, Uri.parse(videoUrl), fileName);
        } else {
            Toast.makeText(context, "Định dạng video không được hỗ trợ để tải", Toast.LENGTH_SHORT).show();
        }
    }

    private static void downloadViaDownloadManager(Context context, String url, String title, String fileName) {
        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setTitle(title);
            request.setDescription("Đang lưu video vào bộ sưu tập StudentFood...");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setAllowedOverMetered(true);
            request.setAllowedOverRoaming(true);
            request.setMimeType("video/mp4");

            // Lưu trực tiếp vào thư mục Movies/StudentFood để hiện ngay trong Gallery
            try {
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES, "StudentFood/" + fileName);
            } catch (Exception ignored) {
                // Fallback thư mục Downloads nếu thiết bị không cho tạo subfolder
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
            }

            DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            if (manager != null) {
                manager.enqueue(request);
                Toast.makeText(context, "Đang tải video về máy... Xem tiến trình trên thanh thông báo 🎬", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(context, "Dịch vụ tải xuống không khả dụng trên thiết bị", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi gọi DownloadManager", e);
            Toast.makeText(context, "Không thể bắt đầu tải video: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private static void saveLocalUriToMediaStore(Context context, Uri sourceUri, String fileName) {
        Toast.makeText(context, "Đang lưu video vào bộ sưu tập...", Toast.LENGTH_SHORT).show();

        Executors.newSingleThreadExecutor().execute(() -> {
            boolean success = false;
            try {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.Video.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/StudentFood");
                    values.put(MediaStore.Video.Media.IS_PENDING, 1);
                }

                Uri collectionUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                Uri targetUri = resolver.insert(collectionUri, values);

                if (targetUri != null) {
                    try (InputStream in = resolver.openInputStream(sourceUri);
                         OutputStream out = resolver.openOutputStream(targetUri)) {
                        if (in != null && out != null) {
                            byte[] buffer = new byte[8192];
                            int bytesRead;
                            while ((bytesRead = in.read(buffer)) != -1) {
                                out.write(buffer, 0, bytesRead);
                            }
                            out.flush();
                            success = true;
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        values.clear();
                        values.put(MediaStore.Video.Media.IS_PENDING, 0);
                        resolver.update(targetUri, values, null, null);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Lỗi sao chép video vào MediaStore", e);
            }

            final boolean isSuccess = success;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (isSuccess) {
                    Toast.makeText(context, "Đã lưu video thành công vào Bộ sưu tập! 🎉", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Lưu video thất bại", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}

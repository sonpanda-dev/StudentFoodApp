package com.example.studentfood.data.remote.datasource;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.example.studentfood.BuildConfig;
import com.example.studentfood.domain.service.VideoStorageService;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Triển khai lưu trữ ảnh và video trực tiếp lên Cloudflare R2
 * thông qua presigned PUT URL cấp bởi Cloudflare Worker.
 */
@Singleton
public class R2StorageDataSource implements StorageDataSource, VideoStorageService {

    private static final String TAG = "R2StorageDS";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    private final Context context;
    private final OkHttpClient httpClient;
    private final BackendStorageDataSource backendStorageDataSource;

    @Inject
    public R2StorageDataSource(
            @ApplicationContext Context context,
            BackendStorageDataSource backendStorageDataSource
    ) {
        this.context = context;
        this.backendStorageDataSource = backendStorageDataSource;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .build();
    }

    @Override
    public Single<String> uploadImage(String path, Uri fileUri) {
        return uploadToR2(path, fileUri, "images", "image/jpeg")
                .onErrorResumeNext(err -> {
                    Log.w(TAG, "Upload R2 lỗi (" + err.getMessage() + "), tự động chuyển sang Backend /api/v1/media/upload");
                    return backendStorageDataSource.uploadImage(path, fileUri);
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public Single<String> uploadVideo(String storagePath, Uri localUri) {
        return uploadToR2(storagePath, localUri, "videos", "video/mp4")
                .onErrorResumeNext(err -> {
                    Log.w(TAG, "Upload video R2 lỗi (" + err.getMessage() + "), tự động chuyển sang Backend /api/v1/media/upload");
                    return backendStorageDataSource.uploadVideo(storagePath, localUri);
                })
                .subscribeOn(Schedulers.io());
    }

    @Override
    public String getProviderName() {
        return "Cloudflare R2";
    }

    private Single<String> uploadToR2(
            String rawPath,
            Uri fileUri,
            String defaultFolder,
            String fallbackMimeType
    ) {
        return Single.fromCallable(() -> {
            if (fileUri == null) {
                throw new IllegalArgumentException("File URI không hợp lệ");
            }

            String workerUrl = BuildConfig.R2_WORKER_URL != null ? BuildConfig.R2_WORKER_URL.trim() : "";
            String appToken = BuildConfig.R2_APP_TOKEN != null ? BuildConfig.R2_APP_TOKEN.trim() : "";
            if (workerUrl.isEmpty() || appToken.isEmpty()) {
                throw new IllegalStateException("Chưa cấu hình R2_WORKER_URL hoặc R2_APP_TOKEN");
            }

            String mimeType = resolveMimeType(fileUri, rawPath, fallbackMimeType);
            String objectPath = sanitizeObjectPath(rawPath, defaultFolder, mimeType);
            byte[] fileBytes = readBytesFromUri(fileUri);
            if (fileBytes.length == 0) {
                throw new IllegalArgumentException("Tệp tải lên rỗng");
            }

            // Bước 1: Xin presigned PUT URL từ Cloudflare Worker
            String presignUrl = workerUrl.replaceAll("/+$", "");
            if (!presignUrl.endsWith("/presign")) {
                presignUrl = presignUrl + "/presign";
            }

            JSONObject presignPayload = new JSONObject();
            presignPayload.put("path", objectPath);
            presignPayload.put("contentType", mimeType);

            Request presignRequest = new Request.Builder()
                    .url(presignUrl)
                    .header("Authorization", "Bearer " + appToken)
                    .post(RequestBody.create(presignPayload.toString(), JSON_MEDIA_TYPE))
                    .build();

            String uploadUrl;
            String publicUrl;
            try (Response presignResponse = httpClient.newCall(presignRequest).execute()) {
                String responseText = readBodySafely(presignResponse.body());
                if (!presignResponse.isSuccessful()) {
                    Log.e(TAG, "R2 presign lỗi HTTP " + presignResponse.code() + ": " + responseText);
                    throw new IOException("Không thể tạo link tải lên R2 (HTTP " + presignResponse.code() + ")");
                }

                JSONObject json = new JSONObject(responseText);
                uploadUrl = json.optString("uploadUrl", "").trim();
                publicUrl = json.optString("publicUrl", "").trim();
                if (uploadUrl.isEmpty() || publicUrl.isEmpty()) {
                    throw new IOException("Phản hồi R2 Worker thiếu uploadUrl hoặc publicUrl");
                }
            }

            // Bước 2: PUT dữ liệu nhị phân trực tiếp lên Cloudflare R2 với Content-Type khớp chữ ký
            MediaType uploadMediaType = MediaType.parse(mimeType);
            RequestBody binaryBody = RequestBody.create(fileBytes, uploadMediaType);
            Request putRequest = new Request.Builder()
                    .url(uploadUrl)
                    .header("Content-Type", mimeType)
                    .put(binaryBody)
                    .build();

            try (Response putResponse = httpClient.newCall(putRequest).execute()) {
                if (!putResponse.isSuccessful()) {
                    String errBody = readBodySafely(putResponse.body());
                    Log.e(TAG, "R2 PUT lỗi HTTP " + putResponse.code() + ": " + errBody);
                    throw new IOException("Tải tệp lên Cloudflare R2 thất bại (HTTP " + putResponse.code() + ")");
                }
            }

            Log.d(TAG, "Đã tải tệp lên Cloudflare R2 thành công: " + publicUrl);
            return publicUrl;
        });
    }

    private String resolveMimeType(Uri uri, String rawPath, String fallbackMimeType) {
        String detected = null;
        try {
            detected = context.getContentResolver().getType(uri);
        } catch (Exception ignored) {
        }
        if (detected != null && !detected.trim().isEmpty()) {
            // Bỏ tham số phụ (nếu có) để khớp tuyệt đối với AWSv4 signature
            int semi = detected.indexOf(';');
            String clean = (semi >= 0 ? detected.substring(0, semi) : detected).trim().toLowerCase(Locale.US);
            if (!clean.isEmpty() && !clean.equals("application/octet-stream")) {
                return clean;
            }
        }

        String probe = (rawPath != null && !rawPath.isEmpty()) ? rawPath : uri.toString();
        String lower = probe.toLowerCase(Locale.US);
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".mp4")) return "video/mp4";
        if (lower.endsWith(".mov")) return "video/quicktime";
        if (lower.endsWith(".webm")) return "video/webm";
        return fallbackMimeType;
    }

    private String sanitizeObjectPath(String rawPath, String defaultFolder, String mimeType) {
        String ext = extensionForMime(mimeType);
        String sanitized = rawPath != null ? rawPath.trim() : "";
        sanitized = sanitized.replace("\\", "/");
        sanitized = sanitized.replace("..", "_");
        while (sanitized.startsWith("/")) {
            sanitized = sanitized.substring(1);
        }
        while (sanitized.contains("//")) {
            sanitized = sanitized.replace("//", "/");
        }

        if (sanitized.isEmpty()) {
            return defaultFolder + "/upload_" + System.currentTimeMillis() + ext;
        }

        int lastSlash = sanitized.lastIndexOf('/');
        int lastDot = sanitized.lastIndexOf('.');
        if (lastDot > lastSlash) {
            // Đồng bộ đuôi file với MIME type thực tế (vd ảnh PNG nhưng path mặc định .jpg)
            String currentExt = sanitized.substring(lastDot).toLowerCase(Locale.US);
            if (!currentExt.equals(ext) && isReplaceableImageExt(currentExt) && mimeType.startsWith("image/")) {
                sanitized = sanitized.substring(0, lastDot) + ext;
            }
        } else {
            sanitized = sanitized + ext;
        }
        return sanitized;
    }

    private boolean isReplaceableImageExt(String ext) {
        return ".jpg".equals(ext) || ".jpeg".equals(ext) || ".png".equals(ext) || ".webp".equals(ext);
    }

    private String extensionForMime(String mimeType) {
        if ("image/png".equals(mimeType)) return ".png";
        if ("image/webp".equals(mimeType)) return ".webp";
        if ("image/gif".equals(mimeType)) return ".gif";
        if ("video/mp4".equals(mimeType)) return ".mp4";
        if ("video/quicktime".equals(mimeType)) return ".mov";
        if ("video/webm".equals(mimeType)) return ".webm";
        return ".jpg";
    }

    private byte[] readBytesFromUri(Uri uri) throws IOException {
        InputStream inputStream = null;
        try {
            inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream == null && "file".equalsIgnoreCase(uri.getScheme()) && uri.getPath() != null) {
                inputStream = new FileInputStream(new File(uri.getPath()));
            }
            if (inputStream == null) {
                throw new IOException("Không thể mở tệp từ URI: " + uri);
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
            return output.toByteArray();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private String readBodySafely(ResponseBody body) {
        if (body == null) return "";
        try {
            return body.string();
        } catch (IOException e) {
            return "";
        }
    }
}

package com.example.studentfood.core.cache;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Quản lý bộ nhớ đệm (Video Cache) cho luồng video cộng đồng:
 * - Lưu video tạm thời vào thư mục cache riêng của ứng dụng (Internal Cache).
 * - Sử dụng thuật toán LRU (Least Recently Used) với ngưỡng tối đa 150 MB.
 * - Khi phát video đã cache: Tải tức thì từ bộ nhớ máy (0ms độ trễ, không tốn 1 byte băng thông Firebase nào).
 */
public class VideoCacheManager {

    private static final String TAG = "VideoCacheManager";
    private static final String CACHE_DIR_NAME = "Studentfood_video_cache";
    private static final long MAX_CACHE_SIZE_BYTES = 150 * 1024 * 1024; // 150 MB

    private static volatile VideoCacheManager instance;
    private final File cacheDir;
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);
    private final Set<String> activeDownloads = ConcurrentHashMap.newKeySet();

    private VideoCacheManager(Context context) {
        File baseDir = context.getApplicationContext().getCacheDir();
        this.cacheDir = new File(baseDir, CACHE_DIR_NAME);
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }
    }

    public static VideoCacheManager getInstance(Context context) {
        if (instance == null) {
            synchronized (VideoCacheManager.class) {
                if (instance == null) {
                    instance = new VideoCacheManager(context);
                }
            }
        }
        return instance;
    }

    /**
     * Lấy đường dẫn file cục bộ nếu video đã được lưu trong bộ nhớ đệm.
     * @param videoUrl Đường dẫn video trên mạng
     * @return File path cục bộ hoặc null nếu chưa cache
     */
    public String getCachePath(String videoUrl) {
        if (videoUrl == null || videoUrl.trim().isEmpty() || !videoUrl.startsWith("http")) {
            return null;
        }

        File cachedFile = getFileForUrl(videoUrl);
        if (cachedFile.exists() && cachedFile.length() >= 64 * 1024) {
            // Cập nhật timestamp để phục vụ thuật toán LRU
            cachedFile.setLastModified(System.currentTimeMillis());
            return cachedFile.getAbsolutePath();
        }

        return null;
    }

    /**
     * Tải trước hoặc lưu video vào bộ nhớ đệm trong luồng phụ.
     * @param videoUrl URL video cần tải đệm
     */
    public void prefetchOrCache(String videoUrl) {
        if (videoUrl == null || videoUrl.trim().isEmpty() || !videoUrl.startsWith("http")) {
            return;
        }

        File targetFile = getFileForUrl(videoUrl);
        if (targetFile.exists() && targetFile.length() > 0) {
            return; // Đã có trong cache
        }

        if (!activeDownloads.add(videoUrl)) {
            return; // Đang được tải bởi tác vụ khác
        }

        executorService.execute(() -> {
            File tempFile = new File(cacheDir, targetFile.getName() + ".temp");
            HttpURLConnection connection = null;
            InputStream in = null;
            FileOutputStream out = null;

            try {
                URL url = new URL(videoUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(10_000);
                connection.setReadTimeout(20_000);
                connection.connect();

                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    in = connection.getInputStream();
                    out = new FileOutputStream(tempFile);

                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = in.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }
                    out.flush();

                    // Đổi tên tệp tạm thành tệp cache hoàn chỉnh
                    if (tempFile.length() >= 64 * 1024 && tempFile.renameTo(targetFile)) {
                        Log.d(TAG, "Đã lưu video vào cache thành công: " + targetFile.getName() + " (" + targetFile.length() + " bytes)");
                        trimCacheIfNeeded();
                    } else {
                        tempFile.delete();
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Lỗi khi tải video vào cache: " + videoUrl, e);
                if (tempFile.exists()) {
                    tempFile.delete();
                }
            } finally {
                try {
                    if (in != null) in.close();
                    if (out != null) out.close();
                    if (connection != null) connection.disconnect();
                } catch (Exception ignored) {}
                activeDownloads.remove(videoUrl);
            }
        });
    }

    /**
     * Kiểm tra dung lượng cache và xóa bớt các video cũ nhất theo thuật toán LRU nếu vượt 150 MB.
     */
    private synchronized void trimCacheIfNeeded() {
        File[] files = cacheDir.listFiles((dir, name) -> name.endsWith(".mp4"));
        if (files == null || files.length == 0) return;

        long totalSize = 0;
        for (File f : files) {
            totalSize += f.length();
        }

        if (totalSize > MAX_CACHE_SIZE_BYTES) {
            // Sắp xếp theo thời gian truy cập gần nhất (cũ nhất lên đầu)
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));

            for (File f : files) {
                long size = f.length();
                if (f.delete()) {
                    totalSize -= size;
                    Log.d(TAG, "LRU Eviction: Xóa video cache cũ: " + f.getName());
                }
                if (totalSize <= MAX_CACHE_SIZE_BYTES * 0.8) { // Giảm về mức an toàn 80%
                    break;
                }
            }
        }
    }

    private File getFileForUrl(String url) {
        String hash = md5(url);
        return new File(cacheDir, hash + ".mp4");
    }

    private String md5(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }

    public void clearCache() {
        executorService.execute(() -> {
            File[] files = cacheDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    f.delete();
                }
            }
            Log.d(TAG, "Đã dọn dẹp sạch video cache");
        });
    }

    public long getCacheSizeBytes() {
        File[] files = cacheDir.listFiles();
        if (files == null) return 0;
        long total = 0;
        for (File f : files) {
            total += f.length();
        }
        return total;
    }
}

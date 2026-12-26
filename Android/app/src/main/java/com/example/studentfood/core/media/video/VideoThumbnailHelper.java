package com.example.studentfood.core.media.video;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lấy frame đầu tiên của video làm thumbnail (MediaMetadataRetriever, chạy nền).
 * Hỗ trợ URL http(s), content://, file:// và đường dẫn local.
 * Kết quả được cache theo URL; callback luôn trả về trên main thread.
 */
public final class VideoThumbnailHelper {

    private VideoThumbnailHelper() {
    }

    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(40);
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onThumbnail(@Nullable Bitmap bitmap);
    }

    public static void load(@NonNull Context context, @NonNull String url, @NonNull Callback callback) {
        Bitmap cached = CACHE.get(url);
        if (cached != null) {
            callback.onThumbnail(cached);
            return;
        }
        EXECUTOR.execute(() -> {
            Bitmap bmp = null;
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            try {
                String u = url.trim();
                if (u.startsWith("http://") || u.startsWith("https://")) {
                    mmr.setDataSource(u, new HashMap<>());
                } else if (u.startsWith("content://") || u.startsWith("android.resource://") || u.startsWith("file://")) {
                    mmr.setDataSource(context, Uri.parse(u));
                } else {
                    mmr.setDataSource(u);
                }
                bmp = mmr.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                if (bmp == null) {
                    bmp = mmr.getFrameAtTime(1_000_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                }
                if (bmp == null) {
                    bmp = mmr.getFrameAtTime();
                }
            } catch (Exception ignored) {
            } finally {
                try {
                    mmr.release();
                } catch (Exception ignored) {
                }
            }
            if (bmp != null) {
                CACHE.put(url, bmp);
            }
            final Bitmap result = bmp;
            MAIN.post(() -> callback.onThumbnail(result));
        });
    }

    private static Uri toUri(String url) {
        String u = url.trim();
        if (u.startsWith("http") || u.startsWith("content") || u.startsWith("file")) {
            return Uri.parse(u);
        }
        // Đường dẫn local thuần (/storage/...) -> file://
        return Uri.parse("file://" + u);
    }
}

package com.example.studentfood.core.media.image;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.studentfood.feature.student.nearby.map.MarkerType;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tạo và cache icon marker dạng Pin (`marker_*`) kết hợp ảnh đại diện bo tròn của địa điểm.
 * Vẽ trực tiếp lên Canvas (software ARGB_8888) để tránh lỗi hardware bitmap / View chưa attach.
 */
public final class MapBitmapUtils {
    private MapBitmapUtils() {}

    private static final float BASE_WIDTH_DP = 50f;
    private static final float BASE_HEIGHT_DP = 60f;
    private static final float SELECTED_SCALE = 1.16f;

    private static final Map<String, BitmapDescriptor> markerCache = new ConcurrentHashMap<>();
    private static final Map<String, List<OnBitmapReadyListener>> pendingRequests = new ConcurrentHashMap<>();

    public interface OnBitmapReadyListener {
        void onBitmapReady(BitmapDescriptor descriptor);
    }

    public static String buildCacheKey(@Nullable String imageUrl, @NonNull MarkerType type) {
        return buildCacheKey(imageUrl, 0, type, false);
    }

    public static String buildCacheKey(
            @Nullable String imageUrl,
            @DrawableRes int placeholder,
            @NonNull MarkerType type,
            boolean isSelected
    ) {
        String normalizedUrl = (imageUrl == null || imageUrl.trim().isEmpty())
                ? "__placeholder_" + placeholder
                : imageUrl.trim();
        return normalizedUrl + "_" + type.name() + (isSelected ? "_sel" : "");
    }

    @Nullable
    public static BitmapDescriptor getCachedMarker(@Nullable String imageUrl, @NonNull MarkerType type) {
        return markerCache.get(buildCacheKey(imageUrl, type));
    }

    @Nullable
    public static BitmapDescriptor getCachedMarker(
            @Nullable String imageUrl,
            @DrawableRes int placeholder,
            @NonNull MarkerType type,
            boolean isSelected
    ) {
        return markerCache.get(buildCacheKey(imageUrl, placeholder, type, isSelected));
    }

    @NonNull
    public static BitmapDescriptor getDefaultMarker(
            @NonNull Context context,
            @DrawableRes int placeholder,
            @NonNull MarkerType type
    ) {
        return getDefaultMarker(context, placeholder, type, false);
    }

    @NonNull
    public static BitmapDescriptor getDefaultMarker(
            @NonNull Context context,
            @DrawableRes int placeholder,
            @NonNull MarkerType type,
            boolean isSelected
    ) {
        String defaultKey = buildCacheKey(null, placeholder, type, isSelected);
        BitmapDescriptor cached = markerCache.get(defaultKey);
        if (cached != null) {
            return cached;
        }

        Bitmap avatarBitmap = decodeDrawableToBitmap(context, placeholder, isSelected);
        BitmapDescriptor descriptor = renderMarker(context, type, avatarBitmap, isSelected);
        recycleSafely(avatarBitmap);
        markerCache.put(defaultKey, descriptor);
        return descriptor;
    }

    public static void createCustomMarker(
            @NonNull Context context,
            @Nullable String imageUrl,
            @DrawableRes int placeholder,
            @NonNull MarkerType type,
            @Nullable OnBitmapReadyListener listener
    ) {
        createCustomMarker(context, imageUrl, placeholder, type, false, listener);
    }

    public static void createCustomMarker(
            @NonNull Context context,
            @Nullable String imageUrl,
            @DrawableRes int placeholder,
            @NonNull MarkerType type,
            boolean isSelected,
            @Nullable OnBitmapReadyListener listener
    ) {
        String trimmedUrl = imageUrl != null ? imageUrl.trim() : "";

        // Nếu không có URL ảnh, dùng ngay marker mặc định với ảnh đại diện theo loại quán
        if (trimmedUrl.isEmpty()) {
            BitmapDescriptor fallback = getDefaultMarker(context, placeholder, type, isSelected);
            if (listener != null) {
                listener.onBitmapReady(fallback);
            }
            return;
        }

        String cacheKey = buildCacheKey(trimmedUrl, placeholder, type, isSelected);
        BitmapDescriptor cached = markerCache.get(cacheKey);
        if (cached != null) {
            if (listener != null) {
                listener.onBitmapReady(cached);
            }
            return;
        }

        // Hỗ trợ ảnh cục bộ lưu theo tên drawable (VD: "img_banner1" hoặc "@drawable/img_banner1")
        if (!isRemoteOrUri(trimmedUrl)) {
            int localResId = resolveLocalDrawableRes(context, trimmedUrl);
            int targetRes = localResId != 0 ? localResId : placeholder;
            Bitmap localBitmap = decodeDrawableToBitmap(context, targetRes, isSelected);
            BitmapDescriptor descriptor = renderMarker(context, type, localBitmap, isSelected);
            recycleSafely(localBitmap);
            markerCache.put(cacheKey, descriptor);
            if (listener != null) {
                listener.onBitmapReady(descriptor);
            }
            return;
        }

        synchronized (pendingRequests) {
            if (pendingRequests.containsKey(cacheKey)) {
                if (listener != null) {
                    pendingRequests.get(cacheKey).add(listener);
                }
                return;
            }
            List<OnBitmapReadyListener> listeners = new ArrayList<>();
            if (listener != null) {
                listeners.add(listener);
            }
            pendingRequests.put(cacheKey, listeners);
        }

        float density = context.getResources().getDisplayMetrics().density;
        float scale = isSelected ? SELECTED_SCALE : 1f;
        int avatarPx = Math.max(48, Math.round(36f * scale * density));

        RequestOptions options = new RequestOptions()
                .override(avatarPx, avatarPx)
                .centerCrop()
                .disallowHardwareConfig()
                .diskCacheStrategy(DiskCacheStrategy.ALL);

        Glide.with(context.getApplicationContext())
                .asBitmap()
                .load(trimmedUrl)
                .apply(options)
                .into(new CustomTarget<Bitmap>(avatarPx, avatarPx) {
                    @Override
                    public void onResourceReady(
                            @NonNull Bitmap resource,
                            @Nullable Transition<? super Bitmap> transition
                    ) {
                        Bitmap softwareBitmap = ensureSoftwareBitmap(resource);
                        BitmapDescriptor descriptor = renderMarker(context, type, softwareBitmap, isSelected);
                        if (softwareBitmap != resource) {
                            recycleSafely(softwareBitmap);
                        }
                        finish(cacheKey, descriptor);
                    }

                    @Override
                    public void onLoadFailed(@Nullable Drawable errorDrawable) {
                        BitmapDescriptor fallback = getDefaultMarker(context, placeholder, type, isSelected);
                        finish(cacheKey, fallback);
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholderDrawable) {}
                });
    }

    @NonNull
    private static BitmapDescriptor renderMarker(
            @NonNull Context context,
            @NonNull MarkerType type,
            @Nullable Bitmap avatarBitmap,
            boolean isSelected
    ) {
        float density = context.getResources().getDisplayMetrics().density;
        float scale = isSelected ? SELECTED_SCALE : 1f;

        int width = Math.max(1, Math.round(BASE_WIDTH_DP * scale * density));
        int height = Math.max(1, Math.round(BASE_HEIGHT_DP * scale * density));

        Bitmap output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        // 1. Vẽ bóng mềm dưới chân pin
        float shadowHeight = 6f * scale * density;
        float shadowWidth = 24f * scale * density;
        float shadowCx = width / 2f;
        float shadowCy = height - shadowHeight / 2f;
        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setShader(new RadialGradient(
                shadowCx,
                shadowCy,
                shadowWidth / 2f,
                new int[] { Color.argb(95, 0, 0, 0), Color.argb(35, 0, 0, 0), Color.TRANSPARENT },
                new float[] { 0f, 0.55f, 1f },
                Shader.TileMode.CLAMP
        ));
        canvas.save();
        canvas.scale(1f, shadowHeight / shadowWidth, shadowCx, shadowCy);
        canvas.drawCircle(shadowCx, shadowCy, shadowWidth / 2f, shadowPaint);
        canvas.restore();

        // 2. Vẽ khung Pin từ drawable marker_* (giữ tỷ lệ chuẩn 24:30 = 4:5)
        float pinBottom = height - shadowHeight * 0.55f;
        float availablePinHeight = pinBottom;
        float pinAspect = 24f / 30f;
        float pinWidth = Math.min(width, availablePinHeight * pinAspect);
        float pinHeight = pinWidth / pinAspect;
        float pinLeft = (width - pinWidth) / 2f;
        float pinTop = pinBottom - pinHeight;

        Drawable pinDrawable = ContextCompat.getDrawable(context, type.iconRes);
        if (pinDrawable != null) {
            Drawable mutated = pinDrawable.mutate();
            mutated.setBounds(
                    Math.round(pinLeft),
                    Math.round(pinTop),
                    Math.round(pinLeft + pinWidth),
                    Math.round(pinTop + pinHeight)
            );
            mutated.draw(canvas);
        }

        // 3. Tâm & bán kính vùng ảnh đại diện bên trong đầu tròn của Pin (tâm đầu pin nằm ở y = 12/30 = 40% chiều cao pin)
        float centerX = width / 2f;
        float centerY = pinTop + pinHeight * (12f / 30f);
        float pinHeadRadius = pinWidth / 2f;
        float ringWidth = (isSelected ? 2.2f : 1.6f) * density;
        float avatarRadius = pinHeadRadius * 0.78f;

        // Nền trắng sau ảnh đại diện để ảnh PNG/trong suốt không bị chìm
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.WHITE);
        canvas.drawCircle(centerX, centerY, avatarRadius + ringWidth * 0.5f, bgPaint);

        // 4. Vẽ ảnh đại diện của địa điểm (centerCrop hình tròn)
        if (avatarBitmap != null && !avatarBitmap.isRecycled()) {
            drawCircularBitmap(canvas, avatarBitmap, centerX, centerY, avatarRadius);
        }

        // 5. Viền trắng mảnh sắc nét tách ảnh đại diện khỏi nền pin màu
        Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(ringWidth);
        ringPaint.setColor(Color.WHITE);
        canvas.drawCircle(centerX, centerY, avatarRadius, ringPaint);

        BitmapDescriptor descriptor = BitmapDescriptorFactory.fromBitmap(output);
        recycleSafely(output);
        return descriptor;
    }

    private static void drawCircularBitmap(
            @NonNull Canvas canvas,
            @NonNull Bitmap source,
            float cx,
            float cy,
            float radius
    ) {
        int bmpW = source.getWidth();
        int bmpH = source.getHeight();
        if (bmpW <= 0 || bmpH <= 0) return;

        float diameter = radius * 2f;
        float scale = Math.max(diameter / bmpW, diameter / bmpH);
        float dx = cx - (bmpW * scale) / 2f;
        float dy = cy - (bmpH * scale) / 2f;

        Matrix matrix = new Matrix();
        matrix.setScale(scale, scale);
        matrix.postTranslate(dx, dy);

        BitmapShader shader = new BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        shader.setLocalMatrix(matrix);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setShader(shader);
        canvas.drawCircle(cx, cy, radius, paint);
    }

    @Nullable
    private static Bitmap decodeDrawableToBitmap(
            @NonNull Context context,
            @DrawableRes int resId,
            boolean isSelected
    ) {
        if (resId == 0) return null;
        Drawable drawable = ContextCompat.getDrawable(context, resId);
        if (drawable == null) return null;

        float density = context.getResources().getDisplayMetrics().density;
        float scale = isSelected ? SELECTED_SCALE : 1f;
        int targetSize = Math.max(48, Math.round(36f * scale * density));

        if (drawable instanceof BitmapDrawable) {
            Bitmap existing = ((BitmapDrawable) drawable).getBitmap();
            if (existing != null && !existing.isRecycled()) {
                return ensureSoftwareBitmap(
                        Bitmap.createScaledBitmap(existing, targetSize, targetSize, true)
                );
            }
        }

        Bitmap bitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Drawable mutated = drawable.mutate();
        mutated.setBounds(0, 0, targetSize, targetSize);
        mutated.draw(canvas);
        return bitmap;
    }

    @NonNull
    private static Bitmap ensureSoftwareBitmap(@NonNull Bitmap bitmap) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O
                && bitmap.getConfig() == Bitmap.Config.HARDWARE) {
            Bitmap copy = bitmap.copy(Bitmap.Config.ARGB_8888, false);
            if (copy != null) {
                return copy;
            }
        }
        return bitmap;
    }

    private static boolean isRemoteOrUri(@NonNull String value) {
        return value.startsWith("http://")
                || value.startsWith("https://")
                || value.startsWith("content://")
                || value.startsWith("file://");
    }

    @DrawableRes
    private static int resolveLocalDrawableRes(@NonNull Context context, @NonNull String raw) {
        String cleanName = raw.startsWith("@drawable/") ? raw.substring("@drawable/".length()) : raw;
        return context.getResources().getIdentifier(cleanName, "drawable", context.getPackageName());
    }

    private static void finish(String cacheKey, BitmapDescriptor descriptor) {
        markerCache.put(cacheKey, descriptor);
        List<OnBitmapReadyListener> listeners;
        synchronized (pendingRequests) {
            listeners = pendingRequests.remove(cacheKey);
        }
        if (listeners == null) return;
        for (OnBitmapReadyListener listener : listeners) {
            if (listener != null) {
                listener.onBitmapReady(descriptor);
            }
        }
    }

    private static void recycleSafely(@Nullable Bitmap bitmap) {
        if (bitmap != null && !bitmap.isRecycled()) {
            bitmap.recycle();
        }
    }

    public static void clearCache() {
        markerCache.clear();
    }

    public static void clearPendingRequests() {
        pendingRequests.clear();
    }

    public static void clearAll() {
        clearCache();
        clearPendingRequests();
    }
}

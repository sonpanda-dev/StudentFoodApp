package com.example.studentfood.core.media.image;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import androidx.annotation.NonNull;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tạo và cache các Bitmap marker cho MapLibre GL Android, đồng bộ 1:1 với Web MapLibre GL:
 * - Ghim giá Price-Pill ("20K", "25K", "4.8★") kèm chấm xanh khi quán đang mở tin cậy
 * - Ghim tâm trường đại học (Campus Mode) màu xanh lam
 * - Ghim giọt nước đỏ chuẩn thương hiệu SFood cho màn hình chọn vị trí
 */
public final class MapBitmapUtils {
    private MapBitmapUtils() {}

    private static final Map<String, Bitmap> bitmapCache = new ConcurrentHashMap<>();

    /**
     * Marker dạng Price-Pill đồng bộ 1:1 với bản đồ MapLibre trên Web (VD: "25K", "4.8★")
     * kèm chấm xanh khi quán có dữ liệu giờ mở cửa tin cậy đang mở.
     */
    @NonNull
    public static Bitmap getPricePillBitmap(
            @NonNull Context context,
            @NonNull String label,
            boolean isSelected,
            boolean isStreetFood,
            boolean isVerifiedOpen
    ) {
        String safeLabel = label.trim().isEmpty() ? "Quán" : label.trim();
        String cacheKey = "pill_" + safeLabel + "_" + isSelected + "_" + isStreetFood + "_" + isVerifiedOpen;
        Bitmap cached = bitmapCache.get(cacheKey);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }

        float density = context.getResources().getDisplayMetrics().density;
        float scale = isSelected ? 1.12f : 1.0f;

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(11.5f * scale * density);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        float textWidth = textPaint.measureText(safeLabel);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textHeight = fm.descent - fm.ascent;

        float dotRadius = isVerifiedOpen ? 3.2f * scale * density : 0f;
        float dotGap = isVerifiedOpen ? 4.5f * scale * density : 0f;
        float padH = 9.5f * scale * density;
        float padV = 5.5f * scale * density;
        float strokeW = 2.0f * density;
        float pointerH = 6.0f * scale * density;
        float pointerHalfW = 5.2f * scale * density;
        float shadowPad = 4.0f * density;

        float pillW = padH * 2f + textWidth + (isVerifiedOpen ? (dotRadius * 2f + dotGap) : 0f);
        float pillH = Math.max(24f * scale * density, textHeight + padV * 2f);

        int bmpW = Math.max(1, Math.round(pillW + strokeW * 2f + shadowPad * 2f));
        int bmpH = Math.max(1, Math.round(pillH + pointerH + strokeW * 2f + shadowPad * 2f));

        Bitmap bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        int bgColor;
        if (isSelected) {
            bgColor = Color.parseColor("#DC2626");
        } else if (isStreetFood) {
            bgColor = Color.parseColor("#D97706");
        } else {
            bgColor = Color.parseColor("#111827");
        }

        float left = shadowPad + strokeW;
        float top = shadowPad * 0.5f + strokeW;
        float right = left + pillW;
        float bottom = top + pillH;
        float radius = pillH / 2f;
        float cx = bmpW / 2f;

        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setColor(Color.argb(72, 15, 23, 42));
        canvas.drawOval(
                cx - pillW * 0.28f,
                bottom + pointerH - 2f * density,
                cx + pillW * 0.28f,
                bottom + pointerH + 3.5f * density,
                shadowPaint
        );

        RectF pillRect = new RectF(left, top, right, bottom);

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(Color.WHITE);
        strokePaint.setStyle(Paint.Style.FILL);
        RectF outerRect = new RectF(left - strokeW, top - strokeW, right + strokeW, bottom + strokeW);
        canvas.drawRoundRect(outerRect, radius + strokeW, radius + strokeW, strokePaint);

        Path outerTip = new Path();
        outerTip.moveTo(cx - pointerHalfW - strokeW * 0.8f, bottom - 1f);
        outerTip.lineTo(cx + pointerHalfW + strokeW * 0.8f, bottom - 1f);
        outerTip.lineTo(cx, bottom + pointerH + strokeW);
        outerTip.close();
        canvas.drawPath(outerTip, strokePaint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(bgColor);
        fillPaint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(pillRect, radius, radius, fillPaint);

        Path innerTip = new Path();
        innerTip.moveTo(cx - pointerHalfW, bottom - 1.5f);
        innerTip.lineTo(cx + pointerHalfW, bottom - 1.5f);
        innerTip.lineTo(cx, bottom + pointerH);
        innerTip.close();
        canvas.drawPath(innerTip, fillPaint);

        float contentStartX = left + padH;
        float midY = (top + bottom) / 2f;
        if (isVerifiedOpen) {
            Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            dotPaint.setColor(Color.parseColor("#34D399"));
            canvas.drawCircle(contentStartX + dotRadius, midY, dotRadius, dotPaint);
            contentStartX += dotRadius * 2f + dotGap;
        }

        float textBaseline = midY - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(safeLabel, contentStartX, textBaseline, textPaint);

        bitmapCache.put(cacheKey, bitmap);
        return bitmap;
    }

    /**
     * Marker tâm Trường đại học (Campus Mode) màu xanh lam đồng bộ 1:1 với Web MapLibre GL.
     */
    @NonNull
    public static Bitmap getCampusAnchorBitmap(
            @NonNull Context context,
            @NonNull String shortName
    ) {
        String safeName = shortName.trim().isEmpty() ? "Trường" : shortName.trim();
        if (safeName.length() > 14) {
            safeName = safeName.substring(0, 14);
        }
        String cacheKey = "campus_" + safeName;
        Bitmap cached = bitmapCache.get(cacheKey);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }

        float density = context.getResources().getDisplayMetrics().density;
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(11.5f * density);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        float textWidth = textPaint.measureText(safeName);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textHeight = fm.descent - fm.ascent;

        float padH = 11f * density;
        float padV = 6f * density;
        float strokeW = 2.2f * density;
        float pointerH = 6.5f * density;
        float pointerHalfW = 5.5f * density;
        float shadowPad = 4f * density;

        float pillW = padH * 2f + textWidth;
        float pillH = Math.max(26f * density, textHeight + padV * 2f);

        int bmpW = Math.max(1, Math.round(pillW + strokeW * 2f + shadowPad * 2f));
        int bmpH = Math.max(1, Math.round(pillH + pointerH + strokeW * 2f + shadowPad * 2f));

        Bitmap bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        int blue = Color.parseColor("#2563EB");
        float left = shadowPad + strokeW;
        float top = shadowPad * 0.5f + strokeW;
        float right = left + pillW;
        float bottom = top + pillH;
        float radius = pillH / 2f;
        float cx = bmpW / 2f;

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(Color.WHITE);
        canvas.drawRoundRect(
                new RectF(left - strokeW, top - strokeW, right + strokeW, bottom + strokeW),
                radius + strokeW,
                radius + strokeW,
                strokePaint
        );

        Path outerTip = new Path();
        outerTip.moveTo(cx - pointerHalfW - strokeW * 0.8f, bottom - 1f);
        outerTip.lineTo(cx + pointerHalfW + strokeW * 0.8f, bottom - 1f);
        outerTip.lineTo(cx, bottom + pointerH + strokeW);
        outerTip.close();
        canvas.drawPath(outerTip, strokePaint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(blue);
        canvas.drawRoundRect(new RectF(left, top, right, bottom), radius, radius, fillPaint);

        Path innerTip = new Path();
        innerTip.moveTo(cx - pointerHalfW, bottom - 1.5f);
        innerTip.lineTo(cx + pointerHalfW, bottom - 1.5f);
        innerTip.lineTo(cx, bottom + pointerH);
        innerTip.close();
        canvas.drawPath(innerTip, fillPaint);

        float midY = (top + bottom) / 2f;
        float baseline = midY - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(safeName, left + padH, baseline, textPaint);

        bitmapCache.put(cacheKey, bitmap);
        return bitmap;
    }

    /**
     * Ghim giọt nước đỏ SFood chuẩn thương hiệu dùng cho Map Picker / Link Place.
     */
    @NonNull
    public static Bitmap getBrandPinBitmap(@NonNull Context context) {
        String cacheKey = "brand_pin_red";
        Bitmap cached = bitmapCache.get(cacheKey);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }

        float density = context.getResources().getDisplayMetrics().density;
        int w = Math.round(36f * density);
        int h = Math.round(46f * density);
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        float cx = w / 2f;
        float headR = 14f * density;
        float headCy = 16.5f * density;
        float tipY = h - 2f * density;

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(Color.WHITE);
        strokePaint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, headCy, headR + 2f * density, strokePaint);

        Path outerTail = new Path();
        outerTail.moveTo(cx - headR * 0.88f, headCy + headR * 0.45f);
        outerTail.lineTo(cx + headR * 0.88f, headCy + headR * 0.45f);
        outerTail.lineTo(cx, tipY + 1.5f * density);
        outerTail.close();
        canvas.drawPath(outerTail, strokePaint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(Color.parseColor("#DC2626"));
        canvas.drawCircle(cx, headCy, headR, fillPaint);

        Path innerTail = new Path();
        innerTail.moveTo(cx - headR * 0.78f, headCy + headR * 0.35f);
        innerTail.lineTo(cx + headR * 0.78f, headCy + headR * 0.35f);
        innerTail.lineTo(cx, tipY - 0.5f * density);
        innerTail.close();
        canvas.drawPath(innerTail, fillPaint);

        Paint innerWhite = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerWhite.setColor(Color.WHITE);
        canvas.drawCircle(cx, headCy, 5.5f * density, innerWhite);

        Paint centerDot = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerDot.setColor(Color.parseColor("#DC2626"));
        canvas.drawCircle(cx, headCy, 2.5f * density, centerDot);

        bitmapCache.put(cacheKey, bitmap);
        return bitmap;
    }

    public static void clearCache() {
        bitmapCache.clear();
    }

    public static void clearAll() {
        clearCache();
    }
}

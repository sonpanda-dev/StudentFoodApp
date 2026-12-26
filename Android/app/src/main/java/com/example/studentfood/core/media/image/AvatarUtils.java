package com.example.studentfood.core.media.image;

import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.studentfood.R;

/**
 * AvatarUtils - Tiện ích load avatar an toàn và đồng bộ trên toàn bộ ứng dụng.
 * Giải quyết triệt để lỗi Glide không load được Android VectorDrawable XML
 * khi lưu dưới dạng String URI "android.resource://...".
 */
public class AvatarUtils {

    @DrawableRes
    public static final int DEFAULT_AVATAR = R.drawable.ic_user_bg;

    /**
     * Tải avatar người dùng vào ImageView với Glide và bo tròn (circleCrop).
     *
     * @param context   Android Context
     * @param avatarUrl Đường dẫn avatar (HTTP/HTTPS, android.resource://, content://, file://, hoặc tên resource)
     * @param target    ImageView hiển thị
     */
    public static void loadAvatar(Context context, @Nullable String avatarUrl, ImageView target) {
        if (context == null || target == null) return;

        Object source = resolveAvatarSource(context, avatarUrl);

        Glide.with(context)
                .load(source)
                .placeholder(DEFAULT_AVATAR)
                .error(DEFAULT_AVATAR)
                .circleCrop()
                .into(target);
    }

    /**
     * Phân giải avatar source phù hợp cho Glide:
     * - VectorDrawable dạng "android.resource://..." -> Chuyển thành int Resource ID
     * - Tên resource (ví dụ "ic_avt1") -> Chuyển thành int Resource ID
     * - Link mạng (HTTP/HTTPS) -> Giữ nguyên chuỗi URL
     * - URI thiết bị (content://, file://) -> Chuyển thành Uri
     * - Null / Rỗng -> Trả về DEFAULT_AVATAR
     */
    public static Object resolveAvatarSource(Context context, @Nullable String avatarUrl) {
        if (context == null || avatarUrl == null || avatarUrl.trim().isEmpty()) {
            return DEFAULT_AVATAR;
        }

        String url = avatarUrl.trim();

        // 1. Trường hợp là android.resource:// URI
        if (url.startsWith("android.resource://")) {
            int lastSlash = url.lastIndexOf('/');
            if (lastSlash != -1 && lastSlash < url.length() - 1) {
                String possibleName = url.substring(lastSlash + 1);

                // Thử parse nếu là resource id số nguyên
                try {
                    int id = Integer.parseInt(possibleName);
                    return id;
                } catch (NumberFormatException ignored) {}

                // Tìm identifier theo tên drawable (ví dụ "ic_avt1")
                int resId = context.getResources().getIdentifier(possibleName, "drawable", context.getPackageName());
                if (resId != 0) {
                    return resId;
                }
            }
            return Uri.parse(url);
        }

        // 2. Trường hợp là tên resource trực tiếp (ví dụ: "ic_avt1", "ic_user", ...)
        if (url.startsWith("ic_avt") || url.startsWith("ic_user") || !url.contains("/")) {
            int resId = context.getResources().getIdentifier(url, "drawable", context.getPackageName());
            if (resId != 0) {
                return resId;
            }
        }

        // 3. Trường hợp URL mạng (Firebase Storage, Cloudinary, Imgur, ...)
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }

        // 4. Trường hợp URI nội bộ điện thoại (Ảnh chụp từ Camera, Thư viện)
        if (url.startsWith("content://") || url.startsWith("file://")) {
            return Uri.parse(url);
        }

        // 5. Fallback cuối cùng: Thử tìm trong drawable
        int resId = context.getResources().getIdentifier(url, "drawable", context.getPackageName());
        if (resId != 0) {
            return resId;
        }

        return url;
    }
}

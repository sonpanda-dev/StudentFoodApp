package com.example.studentfood.data.remote.fcm;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.studentfood.R;
import com.example.studentfood.domain.model.common.Notification;

import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/** Hiện push notification trên thanh trạng thái (kể cả khi app đang mở). */
@Singleton
public class NotificationHelper {

    public static final String CHANNEL_SOCIAL = "social_notifications";
    public static final String EXTRA_NOTIFICATION_TYPE = "extra_notification_type";
    public static final String EXTRA_FROM_USER_ID = "extra_from_user_id";
    public static final String EXTRA_REF_ID = "extra_ref_id";
    public static final String EXTRA_ACTION_TYPE = "extra_action_type";

    public static volatile String activeChatPartnerId = null;

    private final Context context;

    @Inject
    public NotificationHelper(@ApplicationContext Context context) {
        this.context = context;
    }

    public void showNotification(@Nullable Notification n) {
        if (n == null) return;
        show(n.getTypeValue(), n.getTitle(), n.getContent(), n.getRefId(), n.getActionType());
    }

    public void show(@Nullable String type, @Nullable String title, @Nullable String body,
                     @Nullable String fromUserId) {
        show(type, title, body, fromUserId, null);
    }

    @SuppressLint("MissingPermission") // đã kiểm tra areNotificationsEnabled() bên dưới
    public void show(@Nullable String type, @Nullable String title, @Nullable String body,
                     @Nullable String refId, @Nullable String actionType) {
        NotificationManagerCompat manager = NotificationManagerCompat.from(context);
        // Android 13+: người dùng chưa cấp POST_NOTIFICATIONS thì bỏ qua, không crash
        if (!manager.areNotificationsEnabled()) return;

        createChannelIfNeeded();

        // Bấm vào notification: mở app, kèm dữ liệu để Activity điều hướng
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent == null) return;
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(EXTRA_NOTIFICATION_TYPE, type);
        intent.putExtra(EXTRA_FROM_USER_ID, refId);
        intent.putExtra(EXTRA_REF_ID, refId);
        intent.putExtra(EXTRA_ACTION_TYPE, actionType);

        int notificationId = ((type != null ? type : "") + (refId != null ? refId : "")).hashCode();
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, notificationId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        int smallIcon = R.drawable.ic_notification;
        if (type != null) {
            String upper = type.toUpperCase(Locale.ROOT);
            if (upper.contains("FRIEND")) {
                smallIcon = R.drawable.ic_user;
            } else if (upper.contains("CHAT") || upper.contains("MESSAGE")) {
                smallIcon = R.drawable.ic_comment;
            } else if (upper.contains("GROUP") || upper.contains("SQUAD")) {
                smallIcon = R.drawable.ic_group;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_SOCIAL)
                .setSmallIcon(smallIcon)
                .setContentTitle(title != null ? title : "Thông báo mới")
                .setContentText(body != null ? body : "")
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body != null ? body : ""))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_SOCIAL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        manager.notify(notificationId, builder.build());
    }

    private void createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm == null || nm.getNotificationChannel(CHANNEL_SOCIAL) != null) return;

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_SOCIAL, "Bạn bè & cộng đồng", NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("Lời mời kết bạn và các hoạt động trong cộng đồng");
        nm.createNotificationChannel(channel);
    }
}

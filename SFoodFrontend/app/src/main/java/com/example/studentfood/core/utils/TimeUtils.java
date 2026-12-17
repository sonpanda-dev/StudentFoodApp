package com.example.studentfood.core.utils;

import java.util.Calendar;

public class TimeUtils {

    public static String getTimeAgo(long timeMillis) {
        long now = System.currentTimeMillis();
        long diff = now - timeMillis;

        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (seconds < 60) {
            return "Vừa xong";
        } else if (minutes < 60) {
            return minutes + " phút trước";
        } else if (hours < 24) {
            return hours + " giờ trước";
        } else if (days < 7) {
            return days + " ngày trước";
        } else {
            long weeks = days / 7;
            return weeks + " tuần trước";
        }
    }

    /**
     * Lấy mốc thời gian bắt đầu của chu kỳ tuần hiện tại (Thứ Hai 00:00:00).
     */
    public static long getStartOfWeekTimestamp() {
        Calendar cal = Calendar.getInstance();
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int daysFromMonday = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
        cal.add(Calendar.DAY_OF_MONTH, -daysFromMonday);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Lấy mốc thời gian kết thúc của chu kỳ tuần hiện tại (Chủ Nhật 23:59:59.999).
     * Bảng xếp hạng chốt dữ liệu vào 23:59 Chủ Nhật hàng tuần.
     */
    public static long getEndOfWeekTimestamp() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(getStartOfWeekTimestamp());
        cal.add(Calendar.DAY_OF_MONTH, 6);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }
}

package com.example.forumapp.utils;

import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FormatUtils {

    public static final int[] AVATAR_COLORS = new int[]{
            0xFF4F46E5, // Индиго
            0xFF0EA5E9, // Голубой
            0xFF10B981, // Изумрудный
            0xFFF59E0B, // Янтарный
            0xFFEF4444, // Коралловый
            0xFF8B5CF6, // Фиолетовый
            0xFFEC4899, // Розовый
            0xFF14B8A6  // Бирюзовый
    };

    public static int getRandomAvatarColor() {
        int index = (int) (Math.random() * AVATAR_COLORS.length);
        return AVATAR_COLORS[index];
    }

    public static String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String trimmed = name.trim();
        String[] parts = trimmed.split("\\s+");
        if (parts.length >= 2) {
            return (String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
        }
        return String.valueOf(trimmed.charAt(0)).toUpperCase(Locale.ROOT);
    }

    public static void bindAvatar(TextView avatarView, String name, int color) {
        if (avatarView == null) return;
        avatarView.setText(getInitials(name));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color != 0 ? color : AVATAR_COLORS[0]);
        avatarView.setBackground(circle);
    }

    public static String formatRelativeTime(long timestampMillis) {
        long now = System.currentTimeMillis();
        long diff = now - timestampMillis;

        if (diff < 60_000L) {
            return "только что";
        } else if (diff < 3_600_000L) {
            long mins = diff / 60_000L;
            return mins + " мин. назад";
        } else if (diff < 86_400_000L) {
            long hours = diff / 3_600_000L;
            return hours + " ч. назад";
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("ru"));
            return sdf.format(new Date(timestampMillis));
        }
    }

    public static String formatFullDate(long timestampMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy 'в' HH:mm", new Locale("ru"));
        return sdf.format(new Date(timestampMillis));
    }
}
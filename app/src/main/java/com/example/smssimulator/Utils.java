package com.example.smssimulator;

import android.text.format.DateUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

/** Hàm tiện ích: chuẩn hóa số điện thoại và định dạng giờ. */
public final class Utils {

    private static final Pattern VALID = Pattern.compile("^\\+?[0-9]{3,15}$");

    private Utils() {}

    /** Bỏ khoảng trắng, dấu gạch, ngoặc...; giữ dấu + ở đầu và các chữ số. */
    public static String normalizePhone(String raw) {
        String t = raw == null ? "" : raw.trim();
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char ch = t.charAt(i);
            if (ch >= '0' && ch <= '9') digits.append(ch);
        }
        return t.startsWith("+") ? "+" + digits : digits.toString();
    }

    public static boolean isValidPhone(String normalized) {
        return VALID.matcher(normalized).matches();
    }

    /** Hôm nay: "19:43". Ngày khác: "09/12 19:43". */
    public static String formatTime(long ts) {
        Date d = new Date(ts);
        String pattern = DateUtils.isToday(ts) ? "HH:mm" : "dd/MM HH:mm";
        return new SimpleDateFormat(pattern, Locale.getDefault()).format(d);
    }
}

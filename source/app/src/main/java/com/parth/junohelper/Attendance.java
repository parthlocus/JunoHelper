package com.parth.junohelper;

import java.util.List;

/** Finds Present, Absent and Total in the screen text, and works out the 75% advice. */
final class Attendance {
    /** Returns {present, total}, or null if the numbers are not found or do not add up. */
    static int[] parse(List<String> words) {
        String all = String.join(" ", words);
        int p = after(all, "present"), a = after(all, "absent"), t = after(all, "total classes");
        if (p < 0 || a < 0 || t <= 0 || p + a != t) return null;
        return new int[]{p, t};
    }

    private static int after(String all, String label) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?i)\\b" + label + "[\\s:,]+(\\d{1,4})\\b").matcher(all);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    static String advice(int p, int t) {
        if (4 * p >= 3 * t) {
            int miss = (4 * p - 3 * t) / 3;
            return "You can miss " + miss + (miss == 1 ? " lecture" : " lectures");
        }
        int need = 3 * t - 4 * p;
        return "Attend the next " + need + (need == 1 ? " lecture" : " lectures");
    }
}

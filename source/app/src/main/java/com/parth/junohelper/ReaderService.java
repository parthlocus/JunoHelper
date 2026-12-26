package com.parth.junohelper;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class ReaderService extends AccessibilityService {
    private static final String JUNO = "com.gems";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable check = new Runnable() { @Override public void run() { refresh(); } };
    private TextView banner;

    @Override protected void onServiceConnected() {
        getSharedPreferences("a", MODE_PRIVATE).edit().putBoolean("started", true).remove("unread").remove("count").apply();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { refresh(); }
    @Override public void onInterrupt() { hide(); }
    @Override public void onDestroy() { hide(); super.onDestroy(); }

    private void refresh() {
        handler.removeCallbacks(check);
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null || !JUNO.contentEquals(String.valueOf(root.getPackageName()))) { hide(); return; }
        List<String> words = new ArrayList<>();
        collect(root, words);
        boolean onAttendance = false;
        for (String w : words) if (w.toLowerCase(java.util.Locale.ROOT).contains("attendance")) onAttendance = true;
        getSharedPreferences("a", MODE_PRIVATE).edit().putInt("count", words.size()).apply();
        if (!onAttendance) { hide(); return; }
        int[] n = Attendance.parse(words);
        if (n == null) {
            hide();
        } else {
            getSharedPreferences("a", MODE_PRIVATE).edit().putInt("p", n[0]).putInt("t", n[1]).apply();
            show(Attendance.advice(n[0], n[1]) + "  (" + n[0] + "/" + n[1] + ")");
        }
        // Leaving Juno sends no event to us, so look again shortly.
        handler.postDelayed(check, 1000);
    }

    private void collect(AccessibilityNodeInfo node, List<String> out) {
        if (node == null) return;
        if (node.isVisibleToUser()) {
            CharSequence s = node.getText();
            if (s == null || s.length() == 0) s = node.getContentDescription();
            if (s != null) for (String line : s.toString().split("\n")) if (!line.trim().isEmpty()) out.add(line.trim());
        }
        for (int i = 0; i < node.getChildCount(); i++) collect(node.getChild(i), out);
    }

    private void show(String text) {
        if (banner == null) {
            banner = new TextView(this);
            banner.setTextColor(Color.WHITE);
            banner.setBackgroundColor(Color.rgb(35, 70, 120));
            banner.setTextSize(16);
            banner.setPadding(36, 24, 36, 24);
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            lp.y = 160;
            getSystemService(WindowManager.class).addView(banner, lp);
        }
        banner.setText(text);
    }

    private void hide() {
        handler.removeCallbacks(check);
        if (banner != null) {
            getSystemService(WindowManager.class).removeView(banner);
            banner = null;
        }
    }
}

package com.parth.junohelper;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView info;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 96, 48, 48);
        info = new TextView(this);
        info.setTextSize(18);
        Button open = new Button(this);
        open.setText("Open accessibility settings");
        open.setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
        });
        box.addView(info);
        box.addView(open);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
    }

    @Override protected void onResume() {
        super.onResume();
        SharedPreferences s = getSharedPreferences("a", MODE_PRIVATE);
        int p = s.getInt("p", 0), t = s.getInt("t", 0);
        String text = "Juno Helper\nMade by Parth\n\n";
        text += t == 0 ? "Turn on Juno Helper in accessibility settings, then open Attendance in Juno."
                : "Last read: " + p + "/" + t + "\n" + Attendance.advice(p, t);
        int count = s.getInt("count", -1);
        text += "\n\nStatus (version 3)\nReader started: " + (s.getBoolean("started", false) ? "yes" : "no")
                + "\nJuno screen seen: " + (count < 0 ? "no" : "yes, " + count + " text items");
        s.edit().remove("unread").apply();
        text += "\n\nPrivacy: Juno Helper uses Android accessibility to read text on Juno screens, only to find your attendance numbers. "
                + "It saves your present and total counts and basic status on this phone. It has no internet permission.";
        info.setText(text + "\n");
    }
}

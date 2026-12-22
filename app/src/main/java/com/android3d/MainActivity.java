package com.android3d;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    static { System.loadLibrary("android_runtime"); }
    private static native String getRuntimeReport();

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setPadding(0, dp(4), 0, dp(4));
        return view;
    }

    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(16), dp(18), dp(16));
        box.setBackgroundColor(Color.rgb(25, 30, 45));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        box.setLayoutParams(lp);
        return box;
    }

    private void addLine(LinearLayout parent, String value, int color) {
        parent.addView(text(value, 14, color, false));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(10, 12, 22));
        scroll.setVerticalScrollBarEnabled(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(22), dp(22), dp(24));

        TextView brand = text("GAMEHUB", 30, Color.WHITE, true);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);

        TextView tagline = text("PC GAMING RUNTIME FOR ANDROID", 12,
            Color.rgb(80, 210, 235), true);
        tagline.setGravity(Gravity.CENTER);
        tagline.setPadding(0, dp(5), 0, dp(22));
        root.addView(tagline);

        LinearLayout engine = panel();
        engine.addView(text("RUNTIME STATUS", 13, Color.rgb(190, 145, 255), true));
        addLine(engine, "ARM64 native bridge: READY", Color.rgb(110, 235, 160));
        addLine(engine, "Box64: NOT INTEGRATED", Color.rgb(255, 190, 100));
        addLine(engine, "Wine: NOT INTEGRATED", Color.rgb(255, 190, 100));
        addLine(engine, "DXVK / VKD3D: NOT INTEGRATED", Color.LTGRAY);
        root.addView(engine);

        LinearLayout graphics = panel();
        graphics.addView(text("LIVE DEVICE DIAGNOSTICS", 13, Color.rgb(190, 145, 255), true));
        TextView report = text(getRuntimeReport(), 14, Color.rgb(225, 230, 240), false);
        report.setPadding(0, dp(8), 0, 0);
        graphics.addView(report);
        root.addView(graphics);

        LinearLayout roadmap = panel();
        roadmap.addView(text("ENGINE ROADMAP", 13, Color.rgb(190, 145, 255), true));
        addLine(roadmap, "1. Vulkan device initialization", Color.WHITE);
        addLine(roadmap, "2. Box64 x86-64 translation layer", Color.WHITE);
        addLine(roadmap, "3. Wine Windows compatibility", Color.WHITE);
        addLine(roadmap, "4. DXVK / VKD3D graphics translation", Color.WHITE);
        addLine(roadmap, "5. Game library, profiles and launch controls", Color.WHITE);
        root.addView(roadmap);

        TextView note = text("No PC games are playable yet. GameHub currently runs diagnostics only.",
            12, Color.rgb(255, 190, 100), false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(dp(8), dp(4), dp(8), dp(14));
        root.addView(note);

        TextView footer = text("GAMEHUB 0.4 • DEVELOPMENT BUILD",
            11, Color.GRAY, true);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        scroll.addView(root);
        setContentView(scroll);
    }
}

package com.android3d;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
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

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(20));
        root.setBackgroundColor(Color.rgb(10, 12, 22));

        TextView brand = text("GAMEHUB", 30, Color.WHITE, true);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);

        TextView tagline = text("PC GAMING RUNTIME FOR ANDROID", 12,
            Color.rgb(80, 210, 235), true);
        tagline.setGravity(Gravity.CENTER);
        tagline.setPadding(0, dp(5), 0, dp(24));
        root.addView(tagline);

        LinearLayout engine = panel();
        engine.addView(text("RUNTIME STATUS", 13, Color.rgb(190, 145, 255), true));
        engine.addView(text("ARM64 native foundation: READY", 17, Color.WHITE, true));
        engine.addView(text("Box64 engine: NOT INTEGRATED YET", 14,
            Color.rgb(255, 190, 100), true));
        engine.addView(text("Windows compatibility: NOT AVAILABLE YET", 13,
            Color.LTGRAY, false));
        root.addView(engine);

        LinearLayout graphics = panel();
        graphics.addView(text("DEVICE GRAPHICS", 13, Color.rgb(190, 145, 255), true));
        TextView report = text(getRuntimeReport(), 14, Color.rgb(225, 230, 240), false);
        report.setPadding(0, dp(8), 0, 0);
        graphics.addView(report);
        root.addView(graphics);

        TextView footer = text("BUILD 0.3  •  ENGINE DEVELOPMENT IN PROGRESS",
            11, Color.GRAY, true);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        setContentView(root);
    }
}

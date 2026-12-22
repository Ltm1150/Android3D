package com.android3d;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    static { System.loadLibrary("android_runtime"); }

    private static native String getRuntimeReport();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.rgb(12, 16, 24));

        TextView title = new TextView(this);
        title.setText("ANDROID PC RUNTIME");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 18);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("ARM64 compatibility foundation");
        subtitle.setTextColor(Color.rgb(80, 210, 190));
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 24);
        root.addView(subtitle);

        TextView report = new TextView(this);
        report.setText(getRuntimeReport());
        report.setTextColor(Color.rgb(220, 225, 235));
        report.setTextSize(15);
        report.setLineSpacing(7, 1.0f);
        root.addView(report);

        TextView note = new TextView(this);
        note.setText("\nSTATUS: FOUNDATION TEST\nThis does not run Windows games yet.");
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(13);
        note.setPadding(0, 28, 0, 0);
        root.addView(note);

        setContentView(root);
    }
}

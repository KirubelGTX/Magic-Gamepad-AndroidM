// StickModeMenu: MODE button (top center) with LS/RS Trigger switches.
// Switch on = Trigger mode, off = Toggle mode. Choices are saved.
package com.technosaurus.MagicGamepad.input;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.technosaurus.MagicGamepad.screens.CustomLayout;

final class StickModeMenu {

    private StickModeMenu() {}

    // prefs: opens the saved switches, calls getSharedPreferences.
    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("StickModes", Context.MODE_PRIVATE);
    }

    // isTriggerMode: true if that stick button is in Trigger mode, calls prefs.
    static boolean isTriggerMode(Context context, boolean isLeft) {
        return prefs(context).getBoolean(isLeft ? "lsTrigger" : "rsTrigger", false);
    }

    // attach: puts the MODE button at top center of the layout, calls show.
    static void attach(View root, Activity activity, Runnable releaseLs, Runnable releaseRs) {
        Button button = new Button(activity);
        button.setText("MODE");
        button.setOnClickListener(v -> show(activity, releaseLs, releaseRs));
        int margin = (int) (20 * activity.getResources().getDisplayMetrics().density);
        int wrap = ViewGroup.LayoutParams.WRAP_CONTENT;
        if (root instanceof CustomLayout) {
            CustomLayout layout = (CustomLayout) root;
            layout.addView(button, new CustomLayout.LayoutParams(wrap, wrap));
            layout.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if (b - t != ob - ot) button.post(() -> layout.setViewPosition(button, 0,
                        -(layout.getHeight() / 2) + button.getHeight() / 2 + margin));
            });
        } else {
            ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(wrap, wrap);
            params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
            params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
            params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
            params.topMargin = margin;
            ((ViewGroup) root).addView(button, params);
        }
    }

    // show: opens the popup with two switches, calls addSwitch.
    private static void show(Activity activity, Runnable releaseLs, Runnable releaseRs) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (24 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        addSwitch(box, activity, "LS Trigger mode", "lsTrigger", releaseLs);
        addSwitch(box, activity, "RS Trigger mode", "rsTrigger", releaseRs);
        new AlertDialog.Builder(activity).setTitle("Stick buttons").setView(box).show();
    }

    // addSwitch: adds one saved switch, calls prefs and release.
    private static void addSwitch(LinearLayout box, Activity activity, String label,
                                  String key, Runnable release) {
        Switch toggle = new Switch(activity);
        toggle.setText(label);
        toggle.setChecked(prefs(activity).getBoolean(key, false));
        toggle.setOnCheckedChangeListener((v, checked) -> {
            prefs(activity).edit().putBoolean(key, checked).apply();
            release.run();
        });
        box.addView(toggle);
    }
}

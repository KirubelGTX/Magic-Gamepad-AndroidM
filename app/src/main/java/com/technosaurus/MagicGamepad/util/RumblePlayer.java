// RumblePlayer: turns a PC rumble message into phone vibration.
// Strength follows the Vibration Strength slider.
package com.technosaurus.MagicGamepad.util;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

public final class RumblePlayer {

    private static final int MAX_MS = 5000; // safety stop if the "off" message is lost

    private RumblePlayer() {}

    // play: vibrates if the message is for this player, calls Vibrator.vibrate.
    public static void play(Context context, String message, int myPlayer) {
        try {
            String[] part = message.trim().split(":");
            int player = Integer.parseInt(part[1]);
            if (player != 0 && player != myPlayer) return;
            int motor = Math.max(Integer.parseInt(part[2]), Integer.parseInt(part[3]));
            if (motor == 0) {
                stop(context);
                return;
            }
            int percent = context.getSharedPreferences(
                    "com.technosaurus.MagicGamepad.preferences", Context.MODE_PRIVATE)
                    .getInt("vibration_strength_key", 50);
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int amplitude = vibrator.hasAmplitudeControl()
                        ? Math.max(1, Math.min(255, motor * percent / 100))
                        : VibrationEffect.DEFAULT_AMPLITUDE;
                vibrator.vibrate(VibrationEffect.createOneShot(MAX_MS, amplitude));
            } else {
                vibrator.vibrate(MAX_MS);
            }
        } catch (RuntimeException ignored) {
            // bad message: skip it
        }
    }

    // stop: stops the vibration, calls Vibrator.cancel.
    public static void stop(Context context) {
        ((Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE)).cancel();
    }
}

package com.example.famous_camera;

import android.app.Activity;
import android.os.Build;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/** Navigation only. Camera and marker recognition remain owned by the AR screen. */
public final class ShellNavigation {
    private ShellNavigation() {}

    public static void header(AppCompatActivity activity, String title, String subtitle) {
        if (activity.getSupportActionBar() != null) activity.getSupportActionBar().hide();
        ((TextView) activity.findViewById(R.id.shell_title)).setText(title);
        ((TextView) activity.findViewById(R.id.shell_subtitle)).setText(subtitle);
        activity.findViewById(R.id.shell_home).setOnClickListener(v -> ShellNavigationStart.home(activity));
    }

    public static void bind(Activity activity, View navigation, int selected) {
        bind(activity, navigation, selected, false);
    }

    public static void bindField(Activity activity, View navigation, int selected) {
        if (Build.VERSION.SDK_INT >= 21) {
            activity.getWindow().setStatusBarColor(0xFF0B1727);
            activity.getWindow().setNavigationBarColor(0xFF0B1727);
        }
        bind(activity, navigation, selected, true);
    }

    private static void bind(Activity activity, View navigation, int selected, boolean fieldStyle) {
        bindButton(activity, navigation, R.id.nav_capture, CaptureActivity.class, selected, fieldStyle);
        bindButton(activity, navigation, R.id.nav_mission, MissionActivity.class, selected, fieldStyle);
        bindButton(activity, navigation, R.id.nav_collection, CollectionActivity.class, selected, fieldStyle);
    }

    private static void bindButton(Activity activity, View navigation, int id,
                                   Class<? extends Activity> target, int selected, boolean fieldStyle) {
        Button button = navigation.findViewById(id);
        button.setSelected(id == selected);
        int activeText = fieldStyle ? 0xFF142B32 : 0xFFFFFFFF;
        int idleText = fieldStyle ? 0xFFE9FCF5 : 0xFF51483A;
        button.setTextColor(id == selected ? activeText : idleText);
        button.setOnClickListener(v -> {
            if (id != selected) {
                activity.startActivity(new Intent(activity, target));
                activity.finish();
            }
        });
    }
}

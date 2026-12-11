package com.example.famous_camera;

import android.app.Activity;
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
        activity.findViewById(R.id.shell_home).setOnClickListener(v -> {
            Intent intent = new Intent(activity, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.finish();
        });
    }

    public static void bind(Activity activity, View navigation, int selected) {
        bindButton(activity, navigation, R.id.nav_capture, CaptureActivity.class, selected);
        bindButton(activity, navigation, R.id.nav_mission, MissionActivity.class, selected);
        bindButton(activity, navigation, R.id.nav_collection, CollectionActivity.class, selected);
    }

    private static void bindButton(Activity activity, View navigation, int id,
                                   Class<? extends Activity> target, int selected) {
        Button button = navigation.findViewById(id);
        button.setSelected(id == selected);
        button.setTextColor(id == selected ? 0xFFFFFFFF : 0xFF51483A);
        button.setOnClickListener(v -> {
            if (id != selected) {
                activity.startActivity(new Intent(activity, target));
                activity.finish();
            }
        });
    }
}


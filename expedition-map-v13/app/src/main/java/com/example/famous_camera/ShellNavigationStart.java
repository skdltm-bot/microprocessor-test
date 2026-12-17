package com.example.famous_camera;

import android.app.Activity;
import android.content.Intent;

/** Leave HomeActivity below the selected mode in the back stack. */
final class ShellNavigationStart {
    private ShellNavigationStart() {}

    static void home(Activity activity) {
        Intent intent = new Intent(activity, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
        activity.finish();
    }

    static void capture(Activity activity) {
        activity.startActivity(new Intent(activity, CaptureActivity.class));
        activity.finish();
    }
}

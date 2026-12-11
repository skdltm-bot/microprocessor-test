package com.example.famous_camera;

import android.app.Activity;
import android.content.Intent;

/** Leave HomeActivity below the selected mode in the back stack. */
final class ShellNavigationStart {
    private ShellNavigationStart() {}
    static void capture(Activity activity) {
        activity.startActivity(new Intent(activity, CaptureActivity.class));
        activity.finish();
    }
}


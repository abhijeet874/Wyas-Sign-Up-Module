package com.fastor7.wyas.signup.driver;

import com.fastor7.wyas.signup.config.Config;
import io.appium.java_client.android.AndroidDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AppController {

    private static final Logger LOG = LoggerFactory.getLogger("wyas");
    private static final String[] RUNTIME_PERMISSIONS = {
            "android.permission.POST_NOTIFICATIONS",
            "android.permission.RECORD_AUDIO",
            "android.permission.BLUETOOTH_SCAN",
            "android.permission.BLUETOOTH_CONNECT",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION"};

    private AppController() {
    }

    public static void openFresh(AndroidDriver driver) {
        String app = Config.get("app.package");
        LOG.info("Clearing {} so the run starts signed out", app);
        Adb.run("shell", "pm", "clear", app);
        for (String permission : RUNTIME_PERMISSIONS) {
            Adb.run("shell", "pm", "grant", app, permission);
        }
        driver.activateApp(app);
    }
}

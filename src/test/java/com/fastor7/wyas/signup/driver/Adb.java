package com.fastor7.wyas.signup.driver;

import com.fastor7.wyas.signup.config.Config;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class Adb {

    private Adb() {
    }

    public static String run(String... args) {
        List<String> command = new ArrayList<>();
        command.add(path());
        String udid = Config.get("device.udid");
        if (!udid.isEmpty()) {
            command.add("-s");
            command.add(udid);
        }
        command.addAll(List.of(args));
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            process.waitFor();
            return output.trim();
        } catch (Exception e) {
            throw new IllegalStateException("adb " + String.join(" ", args) + " failed", e);
        }
    }

    private static String path() {
        for (String home : new String[]{System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT")}) {
            if (home == null) {
                continue;
            }
            for (String name : new String[]{"adb.exe", "adb"}) {
                File adb = new File(home, "platform-tools" + File.separator + name);
                if (adb.canExecute()) {
                    return adb.getPath();
                }
            }
        }
        return "adb";
    }
}

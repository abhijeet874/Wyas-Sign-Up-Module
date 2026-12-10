package com.fastor7.wyas.signup.driver;

import com.fastor7.wyas.signup.config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.json.Json;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger("wyas");
    private static AndroidDriver driver;

    private DriverFactory() {
    }

    public static synchronized AndroidDriver get() {
        if (driver != null && isAlive()) {
            return driver;
        }
        endStaleSessions();
        LOG.info("Starting the Appium session");
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(Config.get("device.name"))
                .setAppPackage(Config.get("app.package"))
                .setAppActivity(Config.get("app.activity"))
                .setNoReset(true)
                .setAutoGrantPermissions(false)
                .setNewCommandTimeout(Duration.ofSeconds(120));
        options.setCapability("appium:autoLaunch", false);
        options.setCapability("appium:shouldTerminateApp", false);
        options.setCapability("appium:forceAppLaunch", false);
        options.setCapability("appium:waitForIdleTimeout", 0);
        options.setCapability("appium:disableWindowAnimation", true);
        options.setCapability("appium:skipLogcatCapture", true);
        options.setCapability("appium:ignoreHiddenApiPolicyError", true);
        String udid = Config.get("device.udid");
        if (!udid.isEmpty()) {
            options.setUdid(udid);
        }
        try {
            driver = new AndroidDriver(URI.create(Config.get("appium.url")).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalStateException("appium.url is not a valid URL", e);
        }
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.setSetting("waitForIdleTimeout", 0);
        driver.setSetting("waitForSelectorTimeout", 0);
        return driver;
    }

    public static synchronized void quit() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException ignored) {
            }
            driver = null;
        }
    }

    private static boolean isAlive() {
        try {
            driver.getCurrentPackage();
            return true;
        } catch (RuntimeException e) {
            driver = null;
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static void endStaleSessions() {
        HttpClient http = HttpClient.newHttpClient();
        String base = Config.get("appium.url");
        for (String path : new String[]{"/appium/sessions", "/sessions"}) {
            try {
                HttpResponse<String> response = http.send(HttpRequest.newBuilder(URI.create(base + path)).build(),
                        HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 200) {
                    continue;
                }
                Map<String, Object> reply = new Json().toType(response.body(), Json.MAP_TYPE);
                for (Map<String, Object> session : (List<Map<String, Object>>) reply.getOrDefault("value", List.of())) {
                    LOG.info("Ending a stale Appium session left by an earlier run");
                    http.send(HttpRequest.newBuilder(URI.create(base + "/session/" + session.get("id"))).DELETE().build(),
                            HttpResponse.BodyHandlers.discarding());
                }
                return;
            } catch (Exception e) {
                LOG.debug("Could not list Appium sessions at {}: {}", path, e.getMessage());
            }
        }
    }
}

package com.fastor7.wyas.signup.hooks;

import com.fastor7.wyas.signup.driver.DriverFactory;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;

import java.nio.charset.StandardCharsets;

public class Hooks {

    @After(order = 100)
    public void attachEvidenceOnFailure(Scenario scenario) {
        if (!scenario.isFailed()) {
            return;
        }
        try {
            AndroidDriver driver = DriverFactory.get();
            scenario.attach(driver.getScreenshotAs(OutputType.BYTES), "image/png", "Screen at failure");
            scenario.attach(driver.getPageSource().getBytes(StandardCharsets.UTF_8), "text/xml", "Page source at failure");
        } catch (RuntimeException e) {
            scenario.log("Evidence could not be captured: " + e.getMessage());
        }
    }

    @AfterAll
    public static void endSession() {
        DriverFactory.quit();
    }
}

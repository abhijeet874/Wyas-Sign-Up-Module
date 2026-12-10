package com.fastor7.wyas.signup.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriverException;

public class OnboardingPage extends BasePage {

    private static final By START_FREE_TRIAL = textOrLabel("Start free trial");
    private static final By ALLOW_PERMISSION = AppiumBy.xpath(
            "//*[@resource-id='com.android.permissioncontroller:id/permission_allow_button'"
                    + " or @resource-id='com.android.permissioncontroller:id/permission_allow_foreground_only_button']");
    private static final By ENTER_APP = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"Enter (WYAS|Oneverse)\")");
    private static final By ONBOARDING_STARTED = AppiumBy.xpath(
            "//*[@content-desc='Skip intro' or @content-desc='Skip this step' or @text='Meet WYAS.'"
                    + " or @text='What do you mainly do?' or @content-desc='Speech & Typing'"
                    + " or @resource-id='com.android.permissioncontroller:id/permission_allow_button']");
    private static final By CONTINUE = accessibilityId("Continue");
    private static final By CLOSE = AppiumBy.xpath("(//*[@content-desc='Close' and @clickable='true'])[last()]");
    private static final int MAX_SCREENS = 30;

    public OnboardingPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean hasStarted() {
        return appears(ONBOARDING_STARTED, 30);
    }

    public boolean isFreeTrialOfferShown() {
        return appears(START_FREE_TRIAL, 10);
    }

    public void closeFreeTrialOffer() {
        visible(START_FREE_TRIAL);
        LOG.info("Free trial offer: Close");
        tap(CLOSE);
        if (!disappears(START_FREE_TRIAL, 5)) {
            throw new IllegalStateException("The free trial offer stayed open after Close");
        }
    }

    public void completeUntilFreeTrial(String role) {
        for (int screen = 0; screen < MAX_SCREENS; screen++) {
            String source = driver.getPageSource();
            if (source.contains("Start free trial")) {
                LOG.info("Onboarding reached the free trial offer");
                return;
            }
            if (source.contains("permission_allow_button") || source.contains("permission_allow_foreground_only_button")) {
                press(ALLOW_PERMISSION, "Allow");
            } else if (source.contains("Allow Accessibility for the bubble?")) {
                press(textOrLabel("No thanks"), "No thanks");
            } else if (has(source, "Speech &amp; Typing") && has(source, "Device &amp; Recording")) {
                press(accessibilityId("Speech & Typing"), "Speech & Typing");
                press(CONTINUE, "Continue");
            } else if (has(source, "Skip intro")) {
                press(accessibilityId("Skip intro"), "Skip intro");
            } else if (has(source, "Skip this step")) {
                press(accessibilityId("Skip this step"), "Skip this step");
            } else if (source.contains("do it later")) {
                press(accessibilityId("I'll do it later"), "I'll do it later");
            } else if (source.matches("(?s).*content-desc=\"Enter (WYAS|Oneverse)\".*")) {
                press(ENTER_APP, "Enter WYAS");
            } else if (source.contains("What do you mainly do?") && has(source, role)) {
                press(accessibilityId(role), role);
                press(CONTINUE, "Continue");
            } else if (has(source, "Continue")) {
                press(CONTINUE, "Continue");
            } else {
                pause();
            }
        }
        throw new IllegalStateException("Onboarding did not reach the free trial offer within " + MAX_SCREENS + " screens");
    }

    private static boolean has(String source, String label) {
        return source.contains("content-desc=\"" + label + "\"");
    }

    private void press(By locator, String name) {
        LOG.info("Onboarding: {}", name);
        try {
            driver.findElement(locator).click();
        } catch (WebDriverException e) {
            LOG.info("'{}' moved before the tap, reading the screen again", name);
        }
    }

    private static void pause() {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

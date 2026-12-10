package com.fastor7.wyas.signup.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class HomePage extends BasePage {

    private static final By ACCESSIBILITY_PROMPT = textOrLabel("Allow Accessibility for the bubble?");
    private static final By NO_THANKS = textOrLabel("No thanks");
    private static final By HOME_TAB = accessibilityId("Home");
    private static final By CONVERSATIONS_TAB = accessibilityId("Conversations");

    public HomePage(AndroidDriver driver) {
        super(driver);
    }

    public void declineAccessibilityBubble() {
        visible(ACCESSIBILITY_PROMPT, 20);
        LOG.info("Accessibility bubble prompt: No thanks");
        tap(NO_THANKS);
        if (!disappears(ACCESSIBILITY_PROMPT, 10)) {
            throw new IllegalStateException("The accessibility prompt stayed open after No thanks");
        }
    }

    public boolean isDashboardShown() {
        return appears(HOME_TAB, 15) && appears(CONVERSATIONS_TAB, 5);
    }

    public boolean greets(String firstName) {
        return appears(AppiumBy.androidUIAutomator(
                "new UiSelector().textMatches(\"Good (morning|afternoon|evening), " + firstName + "\")"), 5);
    }
}

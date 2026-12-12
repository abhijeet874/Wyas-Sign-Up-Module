package com.fastor7.wyas.signup.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class HomePage extends BasePage {

    private static final By ACCESSIBILITY_PROMPT = textOrLabel("Allow Accessibility for the bubble?");
    private static final By NO_THANKS = textOrLabel("No thanks");
    private static final By HOME_TAB = accessibilityId("Home");
    private static final By CONVERSATIONS_TAB = accessibilityId("Conversations");
    private static final By CONNECT_DEVICE = textOrLabel("Connect Oneverse Device");
    private static final By AVATAR = AppiumBy.androidUIAutomator(
            "new UiSelector().clickable(true).descriptionMatches(\"^(Account and settings.*|[A-Z])$\")");
    private static final By MY_PROFILE = text("My Profile");
    private static final By PROFILE_EMAIL = AppiumBy.xpath("(//android.widget.TextView[contains(@text,'@')])[1]");
    private static final By PROFILE_NAME = AppiumBy.xpath(
            "(//android.widget.TextView[contains(@text,'@')])[1]/preceding-sibling::android.widget.TextView[1]");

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

    public boolean offersDeviceConnection() {
        return appears(CONNECT_DEVICE, 5);
    }

    public void openMyProfile() {
        LOG.info("Opening My Profile from the avatar");
        tap(AVATAR);
        visible(MY_PROFILE);
    }

    public String profileName() {
        return visible(PROFILE_NAME).getText();
    }

    public String profileEmail() {
        return visible(PROFILE_EMAIL).getText();
    }

    public boolean greets(String firstName) {
        return appears(AppiumBy.androidUIAutomator(
                "new UiSelector().textMatches(\"Good (morning|afternoon|evening), " + firstName + "\")"), 5);
    }
}

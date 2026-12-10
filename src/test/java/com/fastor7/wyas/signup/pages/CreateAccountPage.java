package com.fastor7.wyas.signup.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CreateAccountPage extends BasePage {

    private static final By FULL_NAME_LABEL = text("Full Name");
    private static final By SIGN_UP = accessibilityId("Sign Up");
    private static final By TERMS_TICK_BOX = AppiumBy.xpath(
            "//android.widget.TextView[@text='I Agree to the']/preceding-sibling::android.view.ViewGroup[1]");

    public CreateAccountPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isShown() {
        return appears(FULL_NAME_LABEL, 15) && isPresent(SIGN_UP);
    }

    public void fill(String fullName, String email, String password) {
        LOG.info("Filling the form for {}", email);
        List<WebElement> fields = textFields();
        typeInto(fields.get(0), fullName);
        typeInto(fields.get(1), email);
        typeInto(fields.get(2), password);
        typeInto(fields.get(3), password);
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }

    public void acceptTerms() {
        tap(TERMS_TICK_BOX);
    }

    public boolean isSignUpEnabled() {
        return Boolean.parseBoolean(visible(SIGN_UP).getAttribute("enabled"));
    }

    public void submit() {
        tap(SIGN_UP);
    }
}

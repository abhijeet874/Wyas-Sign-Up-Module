package com.fastor7.wyas.signup.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class SignInOptionsPage extends BasePage {

    private static final By GET_STARTED = accessibilityId("Get Started");
    private static final By CONTINUE_WITH_EMAIL = accessibilityId("Continue with Email");
    private static final By CREATE_AN_ACCOUNT = accessibilityId("Create an Account");
    private static final int APP_START_SECONDS = 30;

    public SignInOptionsPage(AndroidDriver driver) {
        super(driver);
    }

    public void openCreateAccountForm() {
        if (firstShown(APP_START_SECONDS, CONTINUE_WITH_EMAIL, GET_STARTED) == GET_STARTED) {
            tap(GET_STARTED);
        }
        LOG.info("Sign-in options: Continue with Email, then Create an Account");
        for (int attempt = 1; attempt <= 3; attempt++) {
            tap(CONTINUE_WITH_EMAIL);
            if (appears(CREATE_AN_ACCOUNT, 5)) {
                break;
            }
            LOG.info("Continue with Email did not open the email form, tapping again");
        }
        tap(CREATE_AN_ACCOUNT);
    }
}

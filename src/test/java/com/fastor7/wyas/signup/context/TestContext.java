package com.fastor7.wyas.signup.context;

import com.fastor7.wyas.signup.driver.DriverFactory;
import com.fastor7.wyas.signup.mail.TempMailbox;
import com.fastor7.wyas.signup.pages.CreateAccountPage;
import com.fastor7.wyas.signup.pages.HomePage;
import com.fastor7.wyas.signup.pages.OnboardingPage;
import com.fastor7.wyas.signup.pages.OtpVerificationPage;
import com.fastor7.wyas.signup.pages.SignInOptionsPage;
import io.appium.java_client.android.AndroidDriver;

public class TestContext {

    private TempMailbox mailbox;

    public AndroidDriver driver() {
        return DriverFactory.get();
    }

    public SignInOptionsPage signInOptions() {
        return new SignInOptionsPage(driver());
    }

    public CreateAccountPage createAccount() {
        return new CreateAccountPage(driver());
    }

    public OtpVerificationPage otpVerification() {
        return new OtpVerificationPage(driver());
    }

    public OnboardingPage onboarding() {
        return new OnboardingPage(driver());
    }

    public HomePage home() {
        return new HomePage(driver());
    }

    public TempMailbox mailbox() {
        if (mailbox == null) {
            throw new IllegalStateException("No temporary inbox yet: sign up with a new email address first");
        }
        return mailbox;
    }

    public TempMailbox newMailbox() {
        mailbox = TempMailbox.create();
        return mailbox;
    }
}

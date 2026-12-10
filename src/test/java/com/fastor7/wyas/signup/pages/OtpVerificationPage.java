package com.fastor7.wyas.signup.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class OtpVerificationPage extends BasePage {

    private static final By TITLE = AppiumBy.xpath(
            "//*[@text='Verify your email' or @content-desc='Verify your email' or @text='OTP Verification']");
    private static final By CONTINUE = accessibilityId("Continue");

    public OtpVerificationPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isShown() {
        return appears(TITLE, 20);
    }

    public void enter(String code) {
        visible(TITLE);
        LOG.info("Entering the OTP");
        List<WebElement> boxes = textFields();
        if (boxes.size() >= code.length()) {
            for (int i = 0; i < code.length(); i++) {
                boxes.get(i).sendKeys(String.valueOf(code.charAt(i)));
            }
        } else {
            boxes.get(0).sendKeys(code);
        }
        if (isPresent(CONTINUE)) {
            driver.findElement(CONTINUE).click();
        }
    }
}

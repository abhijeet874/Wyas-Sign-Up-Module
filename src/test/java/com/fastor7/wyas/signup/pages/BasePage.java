package com.fastor7.wyas.signup.pages;

import com.fastor7.wyas.signup.config.Config;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

public abstract class BasePage {

    protected static final Logger LOG = LoggerFactory.getLogger("wyas");
    private static final Duration POLL = Duration.ofMillis(200);

    protected final AndroidDriver driver;

    protected BasePage(AndroidDriver driver) {
        this.driver = driver;
    }

    protected static By accessibilityId(String label) {
        return AppiumBy.accessibilityId(label);
    }

    protected static By text(String visibleText) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + visibleText + "\")");
    }

    protected static By textOrLabel(String value) {
        return AppiumBy.xpath("//*[@text='" + value + "' or @content-desc='" + value + "']");
    }

    protected WebDriverWait waitUpTo(int seconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(seconds));
        wait.pollingEvery(POLL);
        return wait;
    }

    protected WebElement visible(By locator) {
        return visible(locator, Config.getInt("timeout.seconds"));
    }

    protected WebElement visible(By locator, int seconds) {
        return waitUpTo(seconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void tap(By locator) {
        visible(locator).click();
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected boolean appears(By locator, int seconds) {
        try {
            visible(locator, seconds);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean disappears(By locator, int seconds) {
        try {
            return waitUpTo(seconds).until(d -> d.findElements(locator).isEmpty());
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected By firstShown(int seconds, By... locators) {
        return waitUpTo(seconds).until(d -> {
            for (By locator : locators) {
                if (!d.findElements(locator).isEmpty()) {
                    return locator;
                }
            }
            return null;
        });
    }

    protected List<WebElement> textFields() {
        By fields = By.className("android.widget.EditText");
        visible(fields);
        return driver.findElements(fields);
    }

    protected void typeInto(WebElement field, String value) {
        field.click();
        field.clear();
        field.sendKeys(value);
    }
}

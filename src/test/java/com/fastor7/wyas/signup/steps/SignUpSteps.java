package com.fastor7.wyas.signup.steps;

import com.fastor7.wyas.signup.config.Config;
import com.fastor7.wyas.signup.context.TestContext;
import com.fastor7.wyas.signup.driver.AppController;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class SignUpSteps {

    private final TestContext context;

    public SignUpSteps(TestContext context) {
        this.context = context;
    }

    @Given("the app is opened fresh with no account signed in")
    public void theAppIsOpenedFresh() {
        AppController.openFresh(context.driver());
    }

    @Given("I am on the Create an Account form")
    public void iAmOnTheCreateAccountForm() {
        context.signInOptions().openCreateAccountForm();
        Assert.assertTrue(context.createAccount().isShown(), "The Create an Account form did not open");
    }

    @When("I sign up with a new email address")
    public void iSignUpWithANewEmailAddress() {
        String email = context.newMailbox().address();
        context.createAccount().fill(Config.get("signup.full.name"), email, Config.get("signup.password"));
        context.createAccount().acceptTerms();
        Assert.assertTrue(context.createAccount().isSignUpEnabled(), "Sign Up stayed disabled with every field filled");
        context.createAccount().submit();
    }

    @Then("TC29: the OTP verification screen is shown")
    public void theOtpVerificationScreenIsShown() {
        Assert.assertTrue(context.otpVerification().isShown(), "TC29: the OTP verification screen did not open");
    }

    @When("I enter the OTP from the verification email")
    public void iEnterTheOtpFromTheVerificationEmail() {
        String otp = context.mailbox().waitForOtp(Config.get("otp.mail.subject"), Config.getInt("otp.wait.seconds"));
        context.otpVerification().enter(otp);
    }

    @Then("TC30: the onboarding starts")
    public void theOnboardingStarts() {
        Assert.assertTrue(context.onboarding().hasStarted(), "TC30: the onboarding did not start after the OTP");
    }

    @When("I complete the onboarding choosing Speech & Typing and skipping the rest")
    public void iCompleteTheOnboarding() {
        context.onboarding().completeUntilFreeTrial(Config.get("onboarding.role"));
    }

    @Then("TC31: the Start free trial offer is shown")
    public void theStartFreeTrialOfferIsShown() {
        Assert.assertTrue(context.onboarding().isFreeTrialOfferShown(), "TC31: Start free trial was not shown");
    }

    @When("I close the free trial offer")
    public void iCloseTheFreeTrialOffer() {
        context.onboarding().closeFreeTrialOffer();
    }

    @When("I decline the accessibility bubble with No thanks")
    public void iDeclineTheAccessibilityBubble() {
        context.home().declineAccessibilityBubble();
    }

    @Then("TC33: the Home dashboard is shown")
    public void theHomeDashboardIsShown() {
        Assert.assertTrue(context.home().isDashboardShown(), "TC33: the Home dashboard did not open");
        String firstName = Config.get("signup.full.name").split(" ")[0];
        Assert.assertTrue(context.home().greets(firstName), "TC33: Home does not greet the new account as " + firstName);
    }
}

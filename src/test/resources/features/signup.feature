@signup
Feature: Sign up with email and OTP
  Create Account cases from the Automation Scope sheet, run on the Prod build as one journey.
  The app opens once, signs up a new mail.tm address, reads the OTP from that inbox and goes on to Home.
  Each "TCnn:" step is the checkpoint of that sheet case.

  @TC29 @TC30 @TC31 @TC32 @TC33 @TC34 @TC35
  Scenario: New account from sign up to the Home dashboard
    Given the app is opened fresh with no account signed in
    And I am on the Create an Account form
    When I sign up with an email that already has an account
    Then TC35: the existing-email error is shown
    When I change the email to a new email address and tap Sign Up
    Then TC29: the OTP verification screen is shown
    When I enter the OTP from the verification email
    Then TC30: the onboarding starts
    When I complete the onboarding choosing Speech & Typing and skipping the rest
    Then TC31: the Start free trial offer is shown
    When I close the free trial offer
    And I decline the accessibility bubble with No thanks
    Then TC33: the Home dashboard is shown
    And TC32: Home still offers to connect a Oneverse device, so the device setup was skipped
    When I open My Profile
    Then TC34: My Profile shows the new account's name and email

# WYAS Sign Up Automation (Test)

End-to-end UI tests for the sign-up flow of the WYAS Android app (Prod build `com.fastor7.one`).

Stack: Java 17, Maven, Appium 2 (UiAutomator2), Cucumber 7 (BDD), TestNG, PicoContainer, Allure.

## Scope

One end-to-end scenario opens the app once and walks the whole sign-up journey. Each case of the Automation Scope sheet is a checkpoint step named after its ID, so the Cucumber and Allure reports show every case as its own passed or failed step.

| Checkpoint | Scope sheet case |
|---|---|
| `TC35` | An email that already has an account shows "User already exists with this email"; the email is then changed to a new one on the same form |
| `TC29` | Sign Up with name, email and password opens OTP Verification |
| `TC30` | 6-digit OTP from the email is accepted and the onboarding starts |
| `TC31` | Onboarding with Speech & Typing first and every optional step skipped reaches "Start free trial" |
| `TC33` | After closing the free trial offer and tapping No thanks on the accessibility prompt, the new account lands on Home and is greeted by name |
| `TC32` | Home still offers Connect Oneverse Device, so the device setup was skipped |
| `TC34` | My Profile shows the new account's name and email |

The sign-up uses a new [mail.tm](https://docs.mail.tm) inbox and the OTP is read from that inbox, so no person is needed in the loop. When a checkpoint fails, the checkpoints after it are reported as skipped.

## Prerequisites

- JDK 17 or newer, Maven 3.9+, Node.js 18+
- Android SDK platform-tools (`ANDROID_HOME`, default `D:\Android\Sdk`)
- An Android phone with USB debugging on and the WYAS Prod app installed
- Appium: `npm.cmd install` in this folder (or any Appium 2 server with the UiAutomator2 driver on port 4723)

## Run

```powershell
.\run.ps1
```

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1 -Udid 4f2314f50721
```

Use the second form when PowerShell blocks scripts. `run.ps1` checks the phone, starts Appium if it is not running, and runs `mvn clean test` for the given tags (default `@signup`).

Any key of `src/test/resources/config.properties` can be overridden with `-D`, for example `mvn test -Dapp.package=com.fastor7.one.uat`.

## Reports

- Allure: `mvn allure:serve` after a run (results in `target/allure-results`). A failed scenario carries a screenshot and the page source.
- Cucumber HTML: `target/cucumber-report.html`

## Layout

```
src/test/java/com/fastor7/wyas/signup/
  config/    Config: config.properties, overridable by -D and environment variables
  driver/    DriverFactory (one Appium session per run), AppController (clean app start), Adb
  pages/     Page objects: SignInOptions, CreateAccount, OtpVerification, Onboarding, Home
  mail/      TempMailbox: mail.tm inbox that returns the OTP
  context/   TestContext shared by steps through PicoContainer
  steps/     Cucumber step definitions
  hooks/     Failure evidence for Allure, session shutdown
  runners/   TestNG runner for Cucumber
src/test/resources/
  features/signup.feature
  config.properties
```

## Design notes

- One Appium session is opened for the whole run and closed at the end; `shouldTerminateApp` is off, and stale sessions left by an aborted run are ended before a new one starts, so nothing closes the app in the middle of a scenario.
- The app is cleared with `pm clear` and the runtime permissions are granted once at the start of the journey, so system permission dialogs do not appear and the app opens only once.
- No implicit waits: explicit waits poll every 200 ms, and the onboarding reads the screen once per step.

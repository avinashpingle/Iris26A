# Iris26A — Java Selenium Automation Framework

A teaching-oriented UI test automation project for the [OrangeHRM demo application](https://opensource-demo.orangehrmlive.com/web/index.php/auth/login). It demonstrates **Selenium WebDriver 4**, **TestNG**, **Cucumber BDD**, **Page Object Model (POM)**, **PageFactory**, **reusable keyword-driven actions**, **configuration/property files**, **explicit waits**, **ThreadLocal WebDriver storage**, **Selenium Grid**, and **Allure Cucumber reporting**.

> **Repository:** https://github.com/avinashpingle/Iris26A  
> **Documented branch:** `master` (inspected December 2, 2026)  
> **Important:** The README documents the checked-in implementation, including its limitations. The existing configuration is **not** a fully plug-and-play parallel/Grid setup; read [Known issues and improvements](#known-issues-and-improvements) before running.

## Contents

1. [Technology stack](#technology-stack)
2. [Prerequisites](#prerequisites)
3. [Clone and import](#clone-and-import)
4. [Project structure](#project-structure)
5. [Architecture and execution flow](#architecture-and-execution-flow)
6. [Package-by-package and file-by-file explanation](#package-by-package-and-file-by-file-explanation)
7. [Configuration reference](#configuration-reference)
8. [Run the framework](#run-the-framework)
9. [Understanding the implementation with examples](#understanding-the-implementation-with-examples)
10. [Reports](#reports)
11. [Known issues and improvements](#known-issues-and-improvements)
12. [Extending the framework](#extending-the-framework)

## Technology stack

Versions below are **declared in the current root `pom.xml`** (not necessarily the only versions available or installed):

| Technology / dependency | Declared version | Purpose |
|---|---|---|
| Java | Not specified by Maven | Implementation language. Use a recent JDK compatible with all dependencies; JDK 17+ is a sensible starting point. |
| Apache Maven | Not pinned | Builds the project, downloads dependencies, and starts test execution. |
| Selenium Java | `4.45.0` | Browser automation, local WebDriver and remote Selenium Grid execution. |
| TestNG | `7.10.2` | Test annotations/assertions and suite-based execution. |
| Cucumber Java | `7.33.0` | Gherkin step definitions and BDD scenarios. |
| Cucumber TestNG | `7.33.0` | Cucumber runner integrated with TestNG. |
| Maven Surefire Plugin | `3.5.2` | Runs the root `testng.xml` suite when `mvn test` is called. |
| Allure BOM | `3.0.0` | Manages the declared Allure dependency version. |
| `allure-cucumber7-jvm` | Version from BOM | Connects Cucumber events/results with Allure. |
| Selenium Shutterbug | `1.6` | Screenshot/comparison library included as a dependency; not used in the inspected framework classes. |
| Apache POI / POI OOXML | `5.5.1` | Excel handling libraries included in the build; no Excel data-reader class was found in the inspected source. |

**Not configured in `pom.xml`:** Java source/target release, a Maven Wrapper (`mvnw`), an explicit Allure Maven plugin, and dedicated unit/integration test profiles.

## Prerequisites

- Install a JDK and make `java` / `javac` available on your `PATH`.
- Install Maven and Git.
- Install a supported browser (Chrome, Firefox, or Safari on macOS). Modern Selenium Manager can usually resolve browser drivers automatically; internet/browser-driver compatibility may still matter.
- Ensure the OrangeHRM demo site is reachable.
- For Allure HTML reports, install the **Allure CLI** separately.
- For Selenium Grid mode, start a compatible Selenium Grid Hub/standalone server that is reachable from the machine running the tests.

Verify local tools:

```bash
java -version
javac -version
mvn -version
git --version
```

## Clone and import

```bash
git clone https://github.com/avinashpingle/Iris26A.git
cd Iris26A
mvn -U clean test-compile
```

To use IntelliJ IDEA, select **Open**, choose the cloned `Iris26A` directory (or `pom.xml`), and let Maven import its dependencies. In Eclipse, choose **Import → Existing Maven Projects**. Set a JDK supported by your environment.

> The initial Maven build can surface source/dependency issues; `test-compile` checks compilation without deliberately starting the suite. Do not mistake a successful dependency download for a successful test run.

## Project structure

The following tree reproduces the meaningful tracked source/configuration files from `master`. Generated Allure files and most IDE metadata are grouped for readability.

```text
Iris26A/
├── pom.xml                                # Maven build, dependencies, Surefire configuration
├── testng.xml                             # TestNG suite: Runner, parallel=methods, 4 threads
├── .gitignore                             # Maven build output, IDE and OS ignore patterns
├── .idea/                                 # Committed IntelliJ configuration/metadata
│   ├── .gitignore
│   ├── encodings.xml
│   ├── misc.xml
│   └── vcs.xml
├── allure-results/                        # Committed example/generated Allure JSON & CSV files
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── com/skillio/
    │   │   │   ├── base/
    │   │   │   │   ├── Keyword.java
    │   │   │   │   └── Setup.java
    │   │   │   ├── com/skillio/utils/      # Note unusual duplicated package segments
    │   │   │   │   ├── Config.java
    │   │   │   │   ├── Locator.java
    │   │   │   │   ├── PageClass.java
    │   │   │   │   ├── PropFile.java
    │   │   │   │   └── WaitFor.java
    │   │   │   ├── exceptions/
    │   │   │   │   ├── NoSuchBrowserError.java
    │   │   │   │   └── NoSuchLocatorException.java
    │   │   │   └── stepdefinitions/
    │   │   │       ├── LoginSteps.java
    │   │   │       └── Parameterization.java
    │   │   └── pages/
    │   │       ├── ForgotPasswordPage.java
    │   │       └── LoginPage.java
    │   └── resources/
    │       ├── Config.properties
    │       ├── META-INF/maven/archetype.xml
    │       └── archetype-resources/
    │           ├── pom.xml
    │           ├── src/main/java/App.java
    │           └── src/test/java/AppTest.java
    └── test/
        ├── java/
        │   ├── LoginPageTestCases.java
        │   └── Runner.java
        └── resources/
            ├── OR.properties
            └── Features/
                ├── Login.feature
                └── Parameterization.feature
```

**Java package note:** The utility files really declare package `com.skillio.com.skillio.utils`, stored under `src/main/java/com/skillio/com/skillio/utils/`. This is a valid but redundant naming choice. The test classes `Runner` and `LoginPageTestCases` have **no package declaration**, so they belong to the default package.

## Architecture and execution flow

The framework combines two distinct test-authoring styles: **Cucumber BDD** and **direct TestNG tests**. Both depend on shared Selenium infrastructure.

```mermaid
flowchart TD
    A["mvn test"] --> B["Maven Surefire"]
    B --> C["testng.xml"]
    C --> D["Runner extends AbstractTestNGCucumberTests"]
    D --> E["Features/*.feature"]
    E --> F["Step definitions"]
    D --> G["Cucumber hooks: Setup"]
    G --> H["Config / PropFile"]
    G --> I["Keyword: open browser and URL"]
    F --> J["Page objects: LoginPage etc."]
    J --> I
    I --> K["WaitFor / locator parsing"]
    I --> L["Local browser or Selenium Grid"]
    D --> M["Allure Cucumber adapter"]
    M --> N["allure-results/"]
```

### Cucumber path, in execution order

1. Maven Surefire reads `testng.xml`.
2. The configured suite launches `Runner`, which extends `AbstractTestNGCucumberTests`.
3. `@CucumberOptions` discovers feature files in `src/test/resources/Features` and glue classes under `com.skillio`.
4. The Cucumber `@Before` hook in `Setup` reads configuration, opens a browser using `Keyword.openBrowser(...)`, and navigates to `Config.getUrl("dev")`.
5. A feature step binds to a `@Given`, `@When` or `@Then` method in `LoginSteps` or `Parameterization`.
6. Login steps use `LoginPage`, which uses Selenium locators and keyword functions.
7. The Cucumber `@After` hook calls `Keyword.unload()` to quit the current thread's browser and remove its ThreadLocal reference.
8. The configured Allure adapter publishes Cucumber test information to `allure-results/`.

**Important lifecycle issue:** `LoginSteps.openBrowserAndLaunchApp` also opens a browser in its `@Given` step, while `Setup.@Before` already opened one. As currently written, the login scenario can launch **two** WebDriver sessions per scenario, overwriting the tracked driver. Choose one browser setup strategy before depending on the suite.

### Direct TestNG path

`LoginPageTestCases` illustrates three ways of expressing the same negative-login test. It is **not included in the current `testng.xml`** and has no TestNG `@BeforeMethod` or `@AfterMethod` of its own. It therefore needs browser setup/teardown to run reliably. The `Setup` class's methods are Cucumber hooks, **not** active TestNG hooks, even though it imports the TestNG annotations.

## Package-by-package and file-by-file explanation

### 1. `com.skillio.base` — WebDriver and scenario lifecycle

#### `Keyword.java`

Central static helper for browser creation, browser/session access, element lookup, and common actions. This is the framework's keyword-driven layer.

| Member | What it does | Notes |
|---|---|---|
| `public static RemoteWebDriver driver` | Stores the most recently assigned driver in a global static field. | Shared across threads; not itself thread-safe. |
| `private static ThreadLocal<RemoteWebDriver> driverLocal` | Holds one driver reference per Java thread. | The primary driver access pattern should be `getDriver()`. |
| `setDriver(RemoteWebDriver)` | Sets the driver for the current thread. | Does not update global `driver`. |
| `getDriver()` | Returns the current thread's driver. | Returns `null` until a driver is assigned. |
| `unload()` | Quits the current thread's driver, then removes its ThreadLocal entry. | Calling it before setup can throw a `NullPointerException`; teardown should be defensive. |
| `openBrowser(String)` | Creates Chrome, Firefox or Safari locally, or connects to Grid depending on `Config.isOnGrid()`. Stores the result in ThreadLocal and returns it. | Grid mode always uses **FirefoxOptions** and hard-codes `http://192.168.1.4:4444`; it ignores the requested browser for Grid capabilities. |
| `openUrl(String)` | Navigates current WebDriver to a URL. | Requires initialized driver. |
| `enterText(String, String)` | Converts `type>>value` into a `By`, waits for presence/clickability, then types. | Relies on `WaitFor` static initialization. |
| `autoWait(By)` | Waits for presence and clickability. | Helper method. |
| `enterText(WebElement, String)` | Attempts to extract a locator from `WebElement.toString()`, waits, then types. | Brittle; not valid for all WebElement implementations or string formats. |
| `clickOn(String)` | Clicks an element resolved from a string locator. | Does **not** explicitly wait in this overload. |
| `getText(String)` | Waits for presence and visibility, then reads text. | Useful for assertions. |
| `getBy(String)` | Converts a `type>>value` locator into Selenium `By`. | Supports `id`, `name`, `xpath`, `class`, `css`, `tagName`, `linkText`, `partialLinkText`. |
| `getWebElement(String)` | Calls `findElement` with a parsed locator. | Throws a Selenium exception if no element matches. |
| `enterText(By, String)` | Types directly using a Selenium `By`. | No explicit wait. |
| `clickOn(By)` | Clicks directly using a Selenium `By`. | No explicit wait. |

**Locator convention:** `xpath>>//input[@name="username"]`, `name>>password`, `css>>button[type='submit']`. An unknown locator type causes `NoSuchLocatorException`. Missing `>>` produces an array-index error rather than a descriptive validation error.

**Selenium Grid:** Although the framework has ThreadLocal storage, `Keyword.driver` is globally shared, and the hard-coded Grid URL is a **private LAN address**, not a public/Internet URL. For students joining from home, use a reachable private-network solution such as Tailscale, and move the Hub URL to configuration (e.g. `grid.url`). Never expose an unauthenticated Grid to the public Internet.

#### `Setup.java`

Cucumber lifecycle hook class:

- `@Before setup()` instantiates `PropFile`, launches `Config.getBrowserName()`, then opens `Config.getUrl("dev")`. The local `PropFile` instance is unused.
- `@After tearDown()` quits/unloads the driver and prints a completion message.
- `@BeforeMethod` and `@AfterMethod` are imported but **never annotated on methods**; this class currently does not supply a TestNG lifecycle.
- The `Runner` glue package `com.skillio` includes this class, so Cucumber discovers its hooks.

### 2. `com.skillio.com.skillio.utils` — Configuration, locator metadata and waits

#### `Config.java`

A facade over `PropFile` and `src/main/resources/Config.properties`:

| Method | Reads | Purpose |
|---|---|---|
| `getBrowserName()` | `browser_name` | Chooses local browser in `Keyword.openBrowser`. |
| `getTimeout()` | `timeout` | Parses an integer, interpreted as **milliseconds** by `WaitFor`. |
| `getUrl(String env)` | `<env>.url` | Selects environment-specific application URL; currently called with `dev`. |
| `getUrl()` | `qa.url` | Defaults to the QA application URL. |
| `isOnGrid()` | `isOnGrid` | Switches between local browser and Grid. |

`Config` builds the file path from `System.getProperty("user.dir") + "/src/main/resources/Config.properties"`; execution from outside the repository root can fail. Missing keys can return `null`, and invalid timeout values fail at integer parsing. The boolean is read twice in `isOnGrid()`.

#### `PropFile.java`

`getValue(String filePath, String key)` uses `FileInputStream` and `java.util.Properties` to load a `.properties` file and return the requested key. `FileNotFoundException`/`IOException` are wrapped in `RuntimeException`. The stream is not closed with try-with-resources in the checked-in code (recommended improvement). This helper is also used to read the test-side Object Repository file.

#### `Locator.java`

An **interface used as a constants holder** for four login-page locators:

- `usernameTxtBx` — XPath for username input.
- `passwordTxtBx` — `name>>password`.
- `loginBtn` — XPath for the submit button.
- `loginErrMsg` — XPath for the invalid-login alert.

The constants use the `Keyword.getBy()` format and are demonstrated in the keyword-driven TestNG test. They are **not** the same objects as the `@FindBy` fields declared in `LoginPage`.

#### `PageClass.java`

Custom marker annotation `@PageClass` intended to identify a Page Object class. `ForgotPasswordPage` is marked with it. The annotation currently has no declared `@Retention` or `@Target`, so Java defaults apply (CLASS retention, broadly applicable targets). No runtime scanning or behavior is implemented based on this marker.

#### `WaitFor.java`

Reusable Selenium **explicit wait** functions:

- Static `WebDriverWait wait` is constructed in a class initializer using `Keyword.getDriver()` and `Duration.ofMillis(Config.getTimeout())`, with a custom timeout message, 500 ms polling and ignored `NoSuchElementException`.
- `elementToBePresent(By)` uses `presenceOfElementLocated`.
- `elementToBeInteractable(By)` uses `elementToBeClickable`.
- `elementToBeVisible(By)` uses `visibilityOfElementLocated`.
- `autoWait(By)` combines presence, visibility and clickability.
- `elementToBePresent(WebElement)` is a teaching/experimental implementation: it ignores its argument, finds a **hard-coded CSS selector**, extracts a CSS locator from the element string using regex, and waits for it. It is not a general-purpose WebElement wait.

**Parallel caution:** `wait` is static and created once with the driver visible when `WaitFor` is first loaded. It is **not** isolated per thread, even though `Keyword` has ThreadLocal. For parallel scenarios, construct a `WebDriverWait` against `Keyword.getDriver()` per call (or per thread).

### 3. `com.skillio.exceptions` — Custom errors

#### `NoSuchBrowserError.java`

Extends Java `Error`; accepts the requested browser name and returns `Enter valid browser name: <name>` from `getMessage()`. Raised in `Keyword.openBrowser()` for an unsupported local browser. Conventionally, a configuration problem should use `IllegalArgumentException` or a custom `RuntimeException`, rather than `Error`.

#### `NoSuchLocatorException.java`

Extends `RuntimeException`; accepts the locator type and returns `Invalid locator type: <name>`. Raised when `Keyword.getBy(...)` receives an unsupported prefix.

### 4. `com.skillio.stepdefinitions` — Cucumber BDD glue

#### `LoginSteps.java`

Implements the Gherkin phrases in `Login.feature`:

| Step annotation | Method | Behavior |
|---|---|---|
| `@Given("{word} is opened and login page is launched")` | `openBrowserAndLaunchApp(String browserName)` | Opens the specified browser and the `dev` URL. **Duplicates** `Setup.@Before` browser initialization. |
| `@When("User enters invalid credentials")` | `enterInvalidCredentials()` | Creates `LoginPage`, enters `invalid` as username and password, clicks Login. |
| `@Then("User should get error message")` | `verifyErrorMsg()` | Delegates to `LoginPage.verifyErrorMessage()`. |

An SLF4J logger is declared (`LoggerFactory`) but not used in the current methods.

#### `Parameterization.java`

Teaching examples of Cucumber parameters and data tables. It retains per-scenario fields `x`, `y`, `result`, `fruitList`, `pincode`, and `cityName`:

| Step method | Concept demonstrated |
|---|---|
| `iHaveTwoNumberAnd(int, int)` | `{int}` capture parameters. |
| `addNumbers()` | Simple test-step computation. |
| `checkResult()` | Checks parity and **prints** result, but does not fail the test if odd. |
| `acceptFruits(List)` | One-column list data table. |
| `printListOfFruits()` | Iterates over fruits and prints each twice. |
| `acceptFruitTable(DataTable)` | Row/column iteration example, **not annotated**, so no active step binding. |
| `acceptFruitsTable(DataTable)` | Attempts to read a table as `Map<String,List>` and prints keys. This conversion may be inappropriate for the supplied three-column table. |
| `acceptPincode(String,String)` | `{string}` capture parameters for a scenario outline. |
| `printPincode()` | Prints the captured pincode. |

These examples are intentionally instructional, but the accompanying `Parameterization.feature` is **unfinished** (see [Known issues](#known-issues-and-improvements)).

### 5. `pages` — Page Object Model

#### `LoginPage.java`

Represents the OrangeHRM login page using `@FindBy` annotations and Selenium PageFactory:

- `userNameTxtBx` — username input, XPath.
- `passwordTxtBx` — password input, name.
- `loginBtn` — submit button, XPath.
- `loginErrMsg` — invalid-credentials error paragraph, XPath.
- `LoginPage()` — calls `PageFactory.initElements(Keyword.driver, this)`; **uses the global static driver**, not `Keyword.getDriver()`.
- `enterUserName(String)` — delegates to `Keyword.enterText(WebElement,String)` (the string-parsing/wait version).
- `clearUserName()` — clears username input.
- `enterPassword(String)` — types password directly.
- `clickOnLoginBtn()` — clicks login directly.
- `verifyErrorMessage()` — extracts XPath from the PageFactory element's string representation, calls `WaitFor.elementToBePresent(...)`, then asserts that actual text equals `Invalid credentials` using `TestNG Assert`.

This class illustrates POM and PageFactory. For robust cross-browser/parallel work, use `Keyword.getDriver()` for initialization, store `By` locators directly or use stable waits around PageFactory elements, and avoid parsing locator strings out of `WebElement.toString()`.

#### `ForgotPasswordPage.java`

Page Object for the forgot-password workflow, annotated with custom `@PageClass`:

- `usernameTxtBx` — XPath username locator.
- `resetBtn` — XPath matching a reset-class button.
- `cancelBtn` — XPath matching a cancel-class button.
- `enterUsername(String)` — calls `Keyword.enterText(By,String)`.
- `clickOnResetBtn()` / `clickOnCancelBtn()` — call `Keyword.clickOn(By)`.

No accompanying forgot-password test/feature is in the inspected repository.

### 6. Test Java files (default package)

#### `src/test/java/Runner.java`

Cucumber/TestNG runner:

```java
@CucumberOptions(
    features = "src/test/resources/Features",
    glue = "com.skillio",
    dryRun = false,
    plugin = {"io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"}
)
public class Runner extends AbstractTestNGCucumberTests { }
```

- `features` covers **both** `.feature` files; no specific tags are filtered.
- `glue` discovers Cucumber steps **and hooks** in `com.skillio` packages.
- `dryRun = false` means Cucumber attempts actual execution rather than only checking step bindings.
- The Allure adapter records test execution data.
- Because `Runner` extends `AbstractTestNGCucumberTests`, it is executed by TestNG in `testng.xml`.

#### `src/test/java/LoginPageTestCases.java`

Three TestNG `@Test` methods demonstrating progression in code structure:

| Test method | Test style | Description |
|---|---|---|
| `verifyErrorMsgWhenUserEntersInvalidCredentials()` | Raw Selenium | Finds username/password/button/error with inline `By.xpath`, submits invalid credentials, asserts error text. |
| `verifyErrorMsgWhenUserEntersInvalidCredentialsUsingKeyword()` | Keyword-driven + Object Repository | Uses `Locator` constants, reads password locator from `OR.properties`, calls `Keyword` actions and asserts message. |
| `verifyErrorMsgWhenUserEntersInvalidCredentialsUsingPOM()` | Page Object Model | Creates `LoginPage`, calls semantic page methods and the page-level assertion. |

**Execution caveat:** This class is not listed in `testng.xml`, has no browser setup hooks, and does not extend `Setup`. Running the class in isolation without first creating a WebDriver session leads to an uninitialized driver. Prefer adding a dedicated TestNG `@BeforeMethod` / `@AfterMethod` base class and a separate suite for it.

### 7. Feature files (`src/test/resources/Features`)

#### `Login.feature`

Contains one negative-login scenario:

```gherkin
Feature: This feauture tests Login page for all its scenarios
  Scenario: Verify error message when user enters invalid credentials
    Given Firefox is opened and login page is launched
    When User enters invalid credentials
    Then User should get error message
```

The `Given` binds to `LoginSteps`; `When` enters invalid credentials; `Then` verifies the error. The scenario uses the Firefox word while the shared Cucumber `Setup` hook reads `browser_name` (currently `Chrome`); this inconsistency contributes to duplicate browser initialization.

#### `Parameterization.feature`

Teaching scenarios for parameter capture, list tables, three-column tables, tags (`@Regression @Smoke`), and a scenario outline. **This file is not runnable as a complete correct test suite in its present state.** Specific issues:

- `Background` has bare `Given`, `When`, `Then` without step text.
- The fruit-list scenario includes `And print the fruit qty`, but no matching step implementation was found.
- The scenario outline references `<pincode>` / `<cityname>` but its Examples table contains only a single unnamed column with values 1–9, not the required two-column header and data.
- The data-table conversion in the step definition may not match the three-column fruit table.
- The parity step only prints a result instead of asserting expected behavior.

For a clean Cucumber demo, temporarily **move this file outside the configured feature directory** (or modify `Runner.features` to target `Login.feature`), then repair it before re-enabling.

### 8. Properties files

#### `src/main/resources/Config.properties`

Current checked-in values:

```properties
browser_name=Chrome
isMaximized = false
timeout=80000
qa.url=https://opensource-demo.orangehrmlive.com/web/index.php/auth/login
dev.url=https://opensource-demo.orangehrmlive.com/web/index.php/auth/login
stage.url=https://opensource-demo.orangehrmlive.com/web/index.php/auth/login
qa.username=Admin
qa.password=admin123
isOnGrid=true
dev.username=root
dev.password=root123
```

`isMaximized` and the username/password settings are **not consumed by any inspected implementation class**. `timeout=80000` means **80 seconds**, not 80 milliseconds, because `WaitFor` uses `Duration.ofMillis(...)`. The environment URL helper supports `qa`, `dev`, and `stage` by key convention, but `Setup` and `LoginSteps` currently select `dev` explicitly.

#### `src/test/resources/OR.properties`

Object Repository that stores string locators in the `locatorType>>locatorValue` format:

```properties
usernameTxtBx = xpath>>//input[@name="username"]
passwordTxtBx = name>>password
loginBtn = xpath>>//button[@type="submit"]
loginErrMsg = xpath>>//p[@class="oxd-text oxd-text--p oxd-alert-content-text"]
```

`LoginPageTestCases.verifyErrorMsgWhenUserEntersInvalidCredentialsUsingKeyword()` demonstrates reading the `passwordTxtBx` key via `PropFile`, then passing it to `Keyword.enterText`.

### 9. Build, suite, IDE and archetype metadata

#### `pom.xml`

Sets Maven coordinates `com.skillio:Iris26A:1.0-SNAPSHOT`, lists Selenium/TestNG/Cucumber/Allure/POI/Shutterbug dependencies, manages Allure through `allure-bom`, and configures `maven-surefire-plugin` to use **`testng.xml`**. It does not set a Java compiler release or configure test profiles.

#### `testng.xml`

```xml
<suite name="All Test Suite" parallel="methods" thread-count="4">
    <test verbose="2" preserve-order="true" name="/Users/avinashpingale/Iris26A/Iris26A">
        <classes>
            <class name="Runner"></class>
        </classes>
    </test>
</suite>
```

- Runs only class `Runner`.
- Requests TestNG **method-level parallelism with four threads**, but that **does not automatically guarantee scenario-level parallelism** for Cucumber: `AbstractTestNGCucumberTests` uses its own data-provider behavior unless overridden.
- The `<test name>` is a machine-specific label, **not** a test path that Maven accesses. It can be changed to a portable descriptive label.

#### `.gitignore`

Ignores `target/`, common IntelliJ/Eclipse/NetBeans/VS Code generated files, and `.DS_Store`. It does **not** currently ignore `allure-results/`, which is tracked with previous test artifacts.

#### `.idea/` files

- `.idea/.gitignore` — local IDE ignore settings.
- `.idea/encodings.xml` — IntelliJ encoding configuration.
- `.idea/misc.xml` — IntelliJ project/module configuration.
- `.idea/vcs.xml` — IntelliJ version-control mapping.

These files are IDE metadata, **not executable test framework code**.

#### `allure-results/`

Contains generated Allure `*-result.json`, `*-container.json`, other JSON metadata, and CSV attachments from previous executions. These are **not Java packages or authored test cases**. To avoid mixing test runs, archive/clear results before producing a fresh report. Prefer adding this generated directory to `.gitignore` in a future cleanup.

#### Archetype scaffold files

These are Maven archetype/template artifacts, **not part of the main OrangeHRM test flow**:

| File | Purpose |
|---|---|
| `src/main/resources/META-INF/maven/archetype.xml` | Maven archetype descriptor listing sample app and test source paths. |
| `src/main/resources/archetype-resources/pom.xml` | Template Maven POM (contains placeholder-like `$...` values and JUnit 3.8.1). Not the project's root build POM. |
| `src/main/resources/archetype-resources/src/main/java/App.java` | Hello World example template, not a real app entry point for this Selenium framework. |
| `src/main/resources/archetype-resources/src/test/java/AppTest.java` | JUnit-style sample template test. Not compiled as part of the normal `src/test/java` test source directory. |

These could be removed if this project is not intended to publish a Maven archetype.

## Configuration reference

| Key / setting | Current value | Effective behavior |
|---|---|---|
| `browser_name` | `Chrome` | Used by `Setup` when running locally. |
| `isOnGrid` | `true` | Selects `RemoteWebDriver` branch instead of local browser. |
| Grid URL in `Keyword.java` | `http://192.168.1.4:4444` | **Hard-coded**; not controlled by properties. |
| Grid browser capabilities | `FirefoxOptions` | All Grid sessions request Firefox regardless of `browser_name`. |
| `timeout` | `80000` | Used as 80,000 ms = 80 seconds. |
| `dev.url` | OrangeHRM demo login URL | Used by Cucumber setup and login step. |
| `qa.url` | OrangeHRM demo login URL | Used by the no-arg `Config.getUrl()`, not current Cucumber setup. |
| `stage.url` | OrangeHRM demo login URL | Available through `Config.getUrl("stage")`. |
| `isMaximized` | `false` | Present but not wired to browser options. |
| credential properties | Sample values | Present but not used by the test code. Avoid storing real secrets in Git. |

## Run the framework

### Option A — Local browser (simplest for a student)

1. Open `src/main/resources/Config.properties` and set:

   ```properties
   browser_name=Chrome
   isOnGrid=false
   ```

2. Make the runner select only the valid login feature while `Parameterization.feature` remains incomplete:

   ```java
   @CucumberOptions(
       features = "src/test/resources/Features/Login.feature",
       glue = "com.skillio",
       dryRun = false,
       plugin = {"io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"}
   )
   ```

3. **Fix the duplicate browser creation:** in `LoginSteps.openBrowserAndLaunchApp(...)`, remove its `Keyword.openBrowser(...)` and `Keyword.openUrl(...)` calls (or remove those actions from `Setup.setup()` and adopt the step-managed approach consistently). Prefer the **Cucumber hook** to own session initialization and teardown.
4. Ensure the requested local browser is installed and run:

   ```bash
   mvn clean test
   ```

5. Look for results under `target/surefire-reports/` and `allure-results/`.

> In the checked-in `Login.feature`, the `Given` says `Firefox`; if you use the hook-managed approach, it can be changed to wording such as `Given the login page is launched` **only if you also update its matching step definition**. Alternatively keep the existing Given text as an instructional phrase and let the hook manage the configured browser.

### Option B — Selenium Grid

Grid execution is supported by the `RemoteWebDriver` branch in `Keyword.openBrowser`, but the checked-in Hub URL is specific to the original local network.

1. Start Selenium Grid on a machine reachable from the test runner and ensure nodes are registered. For example, with a compatible Selenium Server JAR:

   ```bash
   java -jar selenium-server-<version>.jar standalone
   ```

2. Visit `http://localhost:4444/ui` **on the Grid machine** and confirm a matching browser is available. For students connecting from another network, `localhost` means their **own** machine, not the instructor's. Use a securely reachable host/IP such as one from a shared Tailscale network.
3. Keep `isOnGrid=true` and update the hard-coded Hub address in `Keyword.java`:

   ```java
   driver = new RemoteWebDriver(
       new URL("http://YOUR_REACHABLE_GRID_HOST:4444"),
       new FirefoxOptions()
   );
   ```

4. Ensure your Grid has a **Firefox** node (because the current code requests `FirefoxOptions`), apply the same feature/lifecycle fixes as Option A, then run:

   ```bash
   mvn clean test
   ```

5. Observe sessions on the Grid UI. For multi-node teaching, ensure nodes can reach the Grid's event bus and that the test runner can reach the Grid router. Do **not** publicly expose Selenium Grid without access controls.

**Recommended future configuration change (illustration, not currently implemented):** add `grid.url=http://YOUR_GRID_HOST:4444` to `Config.properties`, implement `Config.getGridUrl()`, and switch Grid capabilities according to `browser_name` instead of always requesting Firefox.

### Option C — Standalone TestNG example tests

The standalone class is omitted from the root suite. To run it, first add TestNG setup/teardown, then use a dedicated TestNG suite. An illustrative local lifecycle in the test class is:

```java
@BeforeMethod
public void startBrowser() {
    Keyword.openBrowser(Config.getBrowserName());
    Keyword.openUrl(Config.getUrl("dev"));
}

@AfterMethod(alwaysRun = true)
public void stopBrowser() {
    if (Keyword.getDriver() != null) {
        Keyword.unload();
    }
}
```

This requires imports for `com.skillio.com.skillio.utils.Config`, `org.testng.annotations.BeforeMethod` and `org.testng.annotations.AfterMethod`, plus `isOnGrid=false` for local execution. Use a separate suite file such as `testng-pom.xml`:

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="POM Tests">
    <test name="Login Page Tests">
        <classes>
            <class name="LoginPageTestCases"/>
        </classes>
    </test>
</suite>
```

Execute it with Surefire's suite override:

```bash
mvn clean test -Dsurefire.suiteXmlFiles=testng-pom.xml
```

The `testng-pom.xml` file and TestNG hook methods above are **suggested additions**; they are not currently checked in. You may also update the existing root `testng.xml` instead, if you want to run both the runner and direct TestNG tests.

### Quick command reference

```bash
mvn -U clean test-compile          # Resolve/compile without starting tests
mvn clean test                     # Execute the checked-in Surefire suite
mvn test                           # Repeat tests without a clean build
mvn -DskipTests package            # Build artifact without executing tests
mvn clean test -Dsurefire.suiteXmlFiles=testng-pom.xml  # Proposed alternate TestNG suite
```

**Do not run the unmodified Cucumber feature folder expecting all scenarios to pass:** `Parameterization.feature` is incomplete, and the login setup duplicates WebDriver sessions.

## Understanding the implementation with examples

### Example 1 — Raw Selenium vs keyword-driven vs POM

The three `LoginPageTestCases` tests show an architectural progression:

**Raw Selenium** couples the test to UI locators:

```java
Keyword.getDriver()
       .findElement(By.xpath("//input[@name=\"username\"]"))
       .sendKeys("invalid");
```

**Keyword-driven** moves common operations into `Keyword` and locator definitions into `Locator` / `OR.properties`:

```java
Keyword.enterText(Locator.usernameTxtBx, "invalid");
Keyword.clickOn(Locator.loginBtn);
```

**Page Object Model** expresses user intent rather than locators:

```java
LoginPage login = new LoginPage();
login.enterUserName("invalid");
login.enterPassword("invalid");
login.clickOnLoginBtn();
login.verifyErrorMessage();
```

The last form is more readable and reduces repeated locators, but this repository's specific PageFactory driver initialization and WebElement-string parsing require refactoring before robust parallel use.

### Example 2 — Locator parsing

`Keyword.getBy("name>>password")` splits at `>>`, checks `name`, and returns `By.name("password")`. Similarly, `Keyword.getBy("xpath>>//button[@type='submit']")` produces a Selenium XPath locator. A malformed string without `>>` is not currently validated.

### Example 3 — ThreadLocal driver

The intended browser context is thread-scoped:

```java
Keyword.openBrowser("Chrome");          // creates a driver and stores it in ThreadLocal
Keyword.getDriver().get("https://example.com");
Keyword.unload();                         // quit and remove current thread's driver
```

However, `Keyword.driver`, `LoginPage.PageFactory.initElements(Keyword.driver, ...)`, and the static `WaitFor.wait` mean isolation is **incomplete**. Parallel-safe design should retrieve the current thread's driver everywhere, avoid mutable global driver state, and create each wait against the current driver.

### Example 4 — Negative-login BDD

```gherkin
Scenario: Verify error message when user enters invalid credentials
  Given Firefox is opened and login page is launched
  When User enters invalid credentials
  Then User should get error message
```

The scenario maps to `LoginSteps`, whose actions delegate to `LoginPage`. The assertion ultimately compares OrangeHRM's displayed text with `Invalid credentials` using TestNG.

## Reports

### TestNG/Surefire

After an actual test execution, inspect:

```text
target/surefire-reports/
```

Surefire can produce XML and text summaries; report details depend on configuration and whether the run reached execution.

### Allure Cucumber report

The runner configures `io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm`, which writes Allure test result files in `allure-results/` during supported executions. Install the Allure CLI separately, then use:

```bash
allure serve allure-results
```

To generate static report files instead:

```bash
allure generate allure-results --clean -o allure-report
allure open allure-report
```

A pre-existing `allure-results/` directory is committed. For a clean report, archive or remove old generated result files before re-running; otherwise old and new runs can be combined. No Allure Maven reporting plugin is declared in the root POM, so `mvn allure:serve` is **not** an established project command.

## Known issues and improvements

These observations refer to the inspected code; suggested changes are **not already present**.

| Priority | Issue in checked-in code | Why it matters / recommended fix |
|---|---|---|
| Critical | `Parameterization.feature` contains empty Background steps, a missing `print the fruit qty` step, and an invalid Examples table. | Fix all Gherkin syntax, provide missing step definitions, and use proper Examples headers before running all features. |
| Critical | Browser starts in both `Setup.@Before` and `LoginSteps.@Given`. | Creates duplicate sessions; assign creation/teardown exclusively to hooks or steps. |
| High | `Config.properties` sets `isOnGrid=true`, while `Keyword` uses fixed `http://192.168.1.4:4444`. | First-time local runs will try an inaccessible Hub; set `isOnGrid=false` or configure a reachable Grid. |
| High | Grid mode always uses `FirefoxOptions`. | Browser property / feature wording does not determine Grid browser; select capabilities based on requested browser. |
| High | `Keyword.driver` is static/global and `LoginPage` uses it. | Parallel threads may overwrite each other's browser; use ThreadLocal driver consistently. |
| High | `WaitFor.wait` is static and bound to one driver at class initialization. | Not parallel-safe; create a wait using current thread's WebDriver in each operation. |
| High | `Keyword.enterText(WebElement, ...)` and `LoginPage.verifyErrorMessage()` parse `WebElement.toString()`. | Not a Selenium API guarantee; wait on known `By` or use WebElement-based expected conditions. |
| Medium | Standalone TestNG tests lack browser setup/teardown and are absent from `testng.xml`. | Add TestNG lifecycle hooks and include the desired test class in an appropriate suite. |
| Medium | `testng.xml` requests `parallel="methods"`; default Cucumber data provider behavior may still serialize scenarios. | If scenario-level parallelism is required, explicitly override Cucumber runner's data provider with `@DataProvider(parallel = true)` and tune Surefire/TestNG concurrency. |
| Medium | `checkResult()` only prints even/odd. | Use a real assertion for a pass/fail expectation. |
| Medium | `PropFile` does not close `FileInputStream`. | Use try-with-resources; optionally cache config safely. |
| Medium | `Config` uses a working-directory-relative file path. | Prefer classpath resources so execution is portable. |
| Medium | `timeout=80000` uses milliseconds. | Document unit or rename key (`timeoutMs`) to avoid confusion. |
| Medium | Test-only packages/classes are partly under `src/main/java`. | Consider moving BDD glue/hooks to `src/test/java` if they are not reusable library code. |
| Medium | `NoSuchBrowserError` extends `Error`. | Use an exception type for invalid user configuration. |
| Low | `PageClass` marker has no active consumer. | Document as illustrative or add meaningful annotation retention/processing. |
| Low | Maven archetype scaffolding remains committed. | Remove if no archetype publishing is intended. |
| Low | `allure-results/` is tracked, not ignored. | Stop committing generated reports; add to `.gitignore` after removing tracked artifacts. |
| Low | `testng.xml` uses a local workstation path as the test name. | Rename to a portable label such as `Cucumber BDD Tests`. |
| Low | Library dependencies (POI, Shutterbug) are present without corresponding implementation. | Keep for upcoming lessons, or remove unused dependencies from a lean build. |

## Extending the framework

For a new application flow:

1. **Create a Page Object** in `src/main/java/pages/` with stable locators and intent-oriented methods; use the per-thread driver.
2. **Add a Cucumber feature** under `src/test/resources/Features/`, ensuring every step has implementation and every outline has a correct Examples header.
3. **Add step definitions** in `com.skillio.stepdefinitions` and connect them to the new Page Object. Keep browser setup inside the single Cucumber hook.
4. **Use `Keyword` and `WaitFor` consistently**, but refactor the static wait/global driver issues before running scenarios concurrently.
5. **Add TestNG examples** in `src/test/java` when teaching raw Selenium or keyword-driven testing; give those tests their own TestNG hooks/suite.
6. **Configure execution and reporting** through Maven/Surefire and Allure, keeping environment-specific addresses and credentials outside committed code where practical.

---

**Maintained as a learning framework.** This README describes the actual repository as inspected, distinguishes example code from production-ready behavior, and highlights changes needed for reproducible local, Grid and parallel execution.

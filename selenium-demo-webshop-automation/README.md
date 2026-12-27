# Selenium UI Test Automation Framework

A Java UI test automation framework built with **Selenium WebDriver 4**, **TestNG** and **Maven**, using the
**Page Object Model**. It automates the main customer journeys of an e-commerce demo site: login (valid and
invalid), product search and checkout with payment. Tests are data-driven from JSON, CSV and Excel files, run in
parallel, write an Extent HTML report and keep a Log4j2 execution log.

## Table of contents

1. [Highlights](#highlights)
2. [Tech stack](#tech-stack)
3. [Application under test](#application-under-test)
4. [Project structure](#project-structure)
5. [Architecture](#architecture)
6. [Test scenarios](#test-scenarios)
7. [Data-driven testing](#data-driven-testing)
8. [Configuration](#configuration)
9. [Getting started](#getting-started) (setup, run commands, IDE, CI)
10. [Reports and logs](#reports-and-logs)
11. [Extending the framework](#extending-the-framework)
12. [Known limitations and improvement ideas](#known-limitations-and-improvement-ideas)

---

## Highlights

- **Page Object Model** with fluent navigation: each page action returns the next page object, so a test reads as
  one chain, e.g. `homePage.goToLoginPage().doLoginWith(...).getUserName()`.
- **Thread-safe parallel execution**: TestNG runs test methods on 4 threads; the `WebDriver` is held in a
  `ThreadLocal`, so every test method gets its own browser.
- **Three data sources** for the same login test: JSON (Gson), CSV (OpenCSV) and Excel (Apache POI).
- **Explicit waits** (30 s) wrapped in one reusable base class; no implicit waits.
- **Reporting**: ExtentReports Spark HTML report plus a Log4j2 console and file log.
- **Retry** support through a TestNG `IRetryAnalyzer`.
- **Random test data** for addresses and card details using JavaFaker.
- **Environment configuration** read from `config/config.json` (QA / UAT / REG URLs).

## Tech stack

| Area | Library | Version |
|---|---|---|
| Language / build | Java, Maven | 17, 3.x |
| Browser automation | `selenium-java` | 4.55.0 |
| Test runner | TestNG (test scope) | 7.12.0 |
| JSON test data / config | Gson | 2.15.0 |
| CSV test data | OpenCSV | 5.12.0 |
| Excel test data | Apache POI (`poi`, `poi-ooxml`) | 6.0.1 |
| Logging | Log4j2 (`log4j-core`) | 2.26.1 |
| HTML report | ExtentReports | 5.1.2 |
| Fake data | JavaFaker | 1.0.2 |
| Maven plugins | compiler 3.16.0, surefire 3.5.0 | |

Browser drivers are downloaded automatically by Selenium Manager (built into Selenium 4), so no driver setup is
needed.

## Application under test

The tests currently run against **https://automationexercise.com/**. The URL comes from the `REG` entry of
`config/config.json` and `HomePage` selects that environment in code (`JSONUtility.readJson(Env.REG)`).

Some login locators are written as union XPaths that also match the Tricentis Demo Web Shop
(`https://demowebshop.tricentis.com`, the `QA` entry in `config.json`). The remaining page objects are written for
automationexercise.com. `AddressPage` uses element ids of the Demo Web Shop address form and belongs to
`AddNewAddressTest`, which is not part of the default suite.

## Project structure

```
selenium-demo-webshop-automation
|-- pom.xml                      Maven build, dependencies, surefire config
|-- testng.xml                   Suite definition (parallel="methods", thread-count=4)
|-- config/
|   |-- config.json              Base URL per environment (REG, QA, UAT)
|   `-- QA.properties            Per-environment properties file (URL)
|-- testdata/
|   |-- logindata.json           Login data for the JSON data provider
|   |-- loginData.csv            Login data for the CSV data provider
|   `-- LoginData.xlsx           Login data (sheet "LoginTestData") for the Excel data provider
|-- src/test/
|   |-- resources/log4j2.xml     Console + file logging (logs/automation.log)
|   `-- java/com/
|       |-- constants/           Browser (CHROME, FIREFOX, EDGE) and Env (QA, UAT, REG) enums
|       |-- ui/
|       |   |-- pages/           Page objects: HomePage, LoginPage, MyAccountPage, SearchResultPage,
|       |   |                    ProductDetailsPage, ShoppingCartPage, PaymentPage, AddressPage
|       |   |-- tests/           TestBase + LoginTest, InvalidCredLoginTest, SearchProductTest,
|       |   |                    ProductCheckoutTest, AddNewAddressTest
|       |   |-- dataproviders/   LoginDataProvider (JSON, CSV, Excel)
|       |   |-- listeners/       TestListener (reporting), MyRetryAnalyzer (retry)
|       |   `-- pojo/            User, TestData, Config, Environment, AddressPOJO
|       `-- utility/             BrowserUtility, JSONUtility, CSVReaderUtility, ExcelReaderUtility,
|                                PropertiesUtil, FakeAddressUtility, ExtentReportUtility, LoggerUtility
|-- logs/                        automation.log (generated)
|-- report.html                  Extent report (generated)
`-- test-output/                 Default TestNG reports (generated)
```

## Architecture

```
  testng.xml
      |
      v
  Test classes (com.ui.tests)  --extends-->  TestBase  (@BeforeMethod starts a browser / @AfterMethod quits it)
      |
      v
  Page objects (com.ui.pages)  --extends-->  BrowserUtility  (waits, click, type, read text, dropdown, screenshot)
      |
      v
  Selenium WebDriver (one per thread, stored in a ThreadLocal)

  Cross-cutting:  TestListener -> ExtentReportUtility   |  LoggerUtility -> log4j2.xml
                  LoginDataProvider -> JSON / CSV / Excel readers  |  JSONUtility -> config/config.json
```

### Layers

**Tests (`com.ui.tests`)** hold only the scenario and its assertion. `TestBase` starts a new browser before every
test method and quits it afterwards, so tests never share a session or cart. It builds the `HomePage`, which opens
the site.

**Page objects (`com.ui.pages`)** hold locators as `private static final By` constants and expose user actions.
Every page extends `BrowserUtility`, and actions return the next page object (fluent navigation).

**`BrowserUtility`** is the Selenium wrapper and base class of all pages. It starts the browser, keeps the driver
in a `ThreadLocal<WebDriver>`, and provides `clickOn`, `enterText`, `clearText`, `selectFromDropdown`,
`getVisibleText`, `getAllVisibleText`, `getAllElements`, `goToWebsite`, `maximizeWindow` and `takeScreenShot`.
Clicks and typing use a 30 s `WebDriverWait`; `clickOn` falls back to scrolling the element into view when it is
not interactable, and `clickOn(WebElement)` clicks through JavaScript. The page objects also remove Google ad
iframes (`aswift_*`, `.adsbygoogle`) with JavaScript, because they overlay the page and intercept clicks.

**Data layer** reads test data and configuration:

| Class | Reads | Returns |
|---|---|---|
| `JSONUtility` | `config/config.json` | base URL for an `Env` |
| `PropertiesUtil` | `config/<ENV>.properties` | a property value |
| `CSVReaderUtility` | `testdata/<file>.csv` | `Iterator<User>` |
| `ExcelReaderUtility` | `testdata/<file>.xlsx`, sheet `LoginTestData` | `Iterator<User>` |
| `FakeAddressUtility` | JavaFaker | random `AddressPOJO` (address or card details) |
| `LoginDataProvider` | JSON / CSV / Excel | TestNG `@DataProvider`s |

**Listeners**
- `TestListener` (registered with `@Listeners` on the test classes) creates the Extent report when the suite
  starts, creates one `ExtentTest` per test method, logs pass / fail / skip, and on failure tries to attach a
  screenshot. `ExtentReportUtility` keeps the current `ExtentTest` in a `ThreadLocal`, so parallel tests do not mix
  up their log entries.
- `MyRetryAnalyzer` re-runs a failed test. It is currently attached to `loginExcelTest` only.

## Test scenarios

Default suite (`testng.xml`): `LoginTest`, `InvalidCredLoginTest`, `SearchProductTest`, `ProductCheckoutTest`.

| Class | Test | What it verifies | Data |
|---|---|---|---|
| `LoginTest` | `loginTest` | A valid user can log in; the header shows the expected user name | `logindata.json` (1 row) |
| `LoginTest` | `loginCSVTest` | Same check | `loginData.csv` (1 row) |
| `LoginTest` | `loginExcelTest` | Same check, with retry | `LoginData.xlsx` (1 row) |
| `InvalidCredLoginTest` | `invalidCredentialsLoginTest` | A wrong password shows "Your email or password is incorrect!" | credentials file (`INVALID_PASSWORD`) |
| `SearchProductTest` | `verifyProductSearchTest` | A logged-in user searches "Dress" and the results contain it | constant |
| `ProductCheckoutTest` | `productCheckoutTest` | Search, open a product, add to cart, view cart, checkout, pay with fake card details, order confirmed | constant + Faker |
| `AddNewAddressTest` | `addNewAddress` | A logged-in user saves a fake address (not in the default suite) | Faker |

Tests are tagged with the TestNG groups `e2e`, `sanity` and `smoke`. The suite file does not filter by group yet.

## Data-driven testing

`LoginTest` runs the same check three times, once per data source, which shows each reader in action:

| Source | File | Provider name |
|---|---|---|
| JSON | `testdata/logindata.json` (`{"data":[{"emailAddress":"...","password":"..."}]}`) | `LoginTestDataProvider` |
| CSV | `testdata/loginData.csv` (header `emailAddress,password`) | `LoginTestCSVDataProvider` |
| Excel | `testdata/LoginData.xlsx`, sheet `LoginTestData`, header row then email / password | `LoginTestExcelDataProvider` |

To add a case, add a row to the file; the test runs once more per row. The files hold the credentials of a test
account on the application under test. Replace them with your own account and do not commit real credentials.

## Configuration

| Setting | Where | Notes |
|---|---|---|
| Base URL per environment | `config/config.json` | Keys `REG`, `QA`, `UAT`. Select with `-Denv=QA`, `UAT` or `REG` (default `REG`). |
| Per-environment properties | `config/<ENV>.properties` | `PropertiesUtil.readProperty(Env, key)`; the file has a `URL` key |
| Browser | `-Dbrowser=...` / `browser` suite parameter | Passed to `TestBase`; `chrome` (default), `firefox` or `edge` |
| Headless mode | `-DisHeadless=true` | Default `false` |
| Log pattern / file | `src/test/resources/log4j2.xml` | Writes `logs/automation.log` (overwritten each run) |
| Report file | `TestListener.onStart` | `report.html` in the project root |

**Credentials:** copy `config/credentials.properties.example` to `config/credentials.properties` (git-ignored) and set
`VALID_EMAIL`, `VALID_PASSWORD`, `VALID_USERNAME` and `INVALID_PASSWORD`. On CI, set the environment variables
`WEBSHOP_VALID_EMAIL`, `WEBSHOP_VALID_PASSWORD`, and so on instead. Test data files use `{{VALID_EMAIL}}`-style placeholders.

Paths are resolved from `user.dir`, so run Maven from the project root.

## Getting started

### Setup (first time)

**Prerequisites**

| Tool | Version | Check with |
|---|---|---|
| JDK | 17 | `java -version` |
| Maven | 3.x | `mvn -version` |
| Browser | Google Chrome (default), or Firefox / Edge | open the browser once |
| Internet access | needed for Maven dependencies, browser drivers and the site under test | |

Browser drivers are downloaded automatically by Selenium Manager, so no manual driver setup is needed.

**Steps**

1. **Get the code**
   ```bash
   git clone https://github.com/debkaran/selenium-demo-webshop-automation.git
   cd selenium-demo-webshop-automation
   ```
2. **Create your credentials file.** Tests log in with a test account, and the account details are never stored
   in the code. Copy the template and fill it in:
   ```bash
   cp config/credentials.properties.example config/credentials.properties
   ```
   On Windows PowerShell use `Copy-Item config\credentials.properties.example config\credentials.properties`.
   Then edit `config/credentials.properties`:

   | Key | Meaning |
   |---|---|
   | `VALID_EMAIL` | email of a registered test account |
   | `VALID_PASSWORD` | password of that account |
   | `VALID_USERNAME` | the user name the site shows in its header after login (the tests compare against it) |
   | `INVALID_PASSWORD` | optional; any wrong password for the invalid-login test |

   `config/credentials.properties` is git-ignored. Use a throwaway test account, never a personal one. Instead
   of the file you can set environment variables named `WEBSHOP_<KEY>` (for example `WEBSHOP_VALID_EMAIL`) or
   pass `-Dwebshop.<KEY>=value`. Environment variables take priority over the file.
3. **Download dependencies and check that it builds**
   ```bash
   mvn clean test-compile
   ```
4. **Choose what to run.** `testng.xml` lists the test classes that run. Remove or add `<class>` lines to
   change the set.
5. **Run the tests** with the commands below, then open `report.html`.

If a login test fails with "Credential '...' is not set", step 2 is incomplete.

### Run commands

Run these from the project root.

```bash
# run the suite defined in testng.xml (Chrome, visible browser)
mvn clean test

# headless
mvn clean test -DisHeadless=true

# another browser
mvn clean test -Dbrowser=firefox

# another environment from config/config.json
mvn clean test -Denv=UAT

# compile only
mvn clean test-compile
```

**In an IDE (Eclipse / IntelliJ):** import as an existing Maven project, then right-click `testng.xml` and run it
as a TestNG suite. To run a single class, edit the `<classes>` list in `testng.xml`. Create
`config/credentials.properties` first (see Setup), because the IDE does not read GitHub secrets.

### Continuous integration (GitHub Actions)

The workflow runs the suite headless and needs the same credentials as GitHub secrets.

1. In the repository open **Settings > Secrets and variables > Actions > New repository secret**. Each secret has
   a **Name** and a **Secret** (the value). Create:

   | Name | Secret (value) |
   |---|---|
   | `WEBSHOP_VALID_EMAIL` | the test account email |
   | `WEBSHOP_VALID_PASSWORD` | the test account password |
   | `WEBSHOP_VALID_USERNAME` | the user name shown after login |
   | `WEBSHOP_INVALID_PASSWORD` | optional wrong password |

2. Pass them to the Maven step of the workflow file:
   ```yaml
   - name: Running Test Automation Framework with Maven
     working-directory: selenium-demo-webshop-automation
     run: mvn test -Dbrowser=chrome -DisHeadless=true
     env:
       WEBSHOP_VALID_EMAIL: ${{ secrets.WEBSHOP_VALID_EMAIL }}
       WEBSHOP_VALID_PASSWORD: ${{ secrets.WEBSHOP_VALID_PASSWORD }}
       WEBSHOP_VALID_USERNAME: ${{ secrets.WEBSHOP_VALID_USERNAME }}
       WEBSHOP_INVALID_PASSWORD: ${{ secrets.WEBSHOP_INVALID_PASSWORD }}
   ```
3. Run the workflow from the **Actions** tab. Pull requests from forks do not receive secrets, so the login tests
   cannot pass there.

**Viewing the report from a CI run**

- **Artifacts:** open the workflow run, scroll to **Artifacts** and download `html-report` (also `screenshots` and
  `Test logs`).
- **GitHub Pages:** if the workflow deploys the report, enable it under **Settings > Pages** (source: branch
  `gh-pages`, folder `/ (root)`). The report is then at
  `https://<github-user>.github.io/<repository>/report.html`.
- A published Pages site can be public. Failure screenshots may show the logged-in page, so use a throwaway
  test account.

## Reports and logs

| Output | Location | Content |
|---|---|---|
| Extent HTML report | `report.html` | One entry per test with pass / fail / skip and the failure message |
| Execution log | `logs/automation.log` | Browser launch, every locator used, test start / result. Also printed to the console |
| TestNG default reports | `test-output/` | `index.html`, `emailable-report.html`, JUnit XML |
| Surefire reports | `target/surefire-reports/` | Maven's own results |

Open `report.html` in a browser after a run. Each test method logs under its own thread name in the log file, which
makes parallel runs traceable.

## Extending the framework

**Add a page**
1. Create `XxxPage extends BrowserUtility` in `com.ui.pages` with a constructor taking `WebDriver` and calling `super(driver)`.
2. Declare locators as `private static final By`, then write action methods using the `BrowserUtility` helpers.
3. Return the next page object from methods that navigate.

**Add a test**
1. Create a class extending `TestBase`; use the inherited `homePage` to start.
2. Keep the test short: a navigation chain plus one assertion. Put preconditions (such as login) in a `@BeforeMethod`.
3. Add the class to `testng.xml`.

**Add a data source row or a new environment**
- Add a row to the JSON / CSV / Excel file.
- Add an entry under `environments` in `config/config.json`, add the name to the `Env` enum, and read it with `JSONUtility.readJson(Env.X)`.

## Known limitations and improvement ideas

These come from reading the code and the last recorded run (`logs/automation.log`, which shows a mix of passed,
failed and skipped tests). They are listed so they are easy to pick up.

| # | Area | Observation | Suggested fix |
|---|---|---|---|
| 1 | Browser selection | **Fixed.** `TestBase.setup` now passes the `browser` parameter to `HomePage`; `BrowserUtility` supports Chrome, Firefox and Edge. An empty / unresolved value (such as a literal `${browser}`) falls back to Chrome with a warning; an unsupported browser throws `IllegalArgumentException`. | Not yet run on Firefox / Edge in this project; verify with `-Dbrowser=firefox` |
| 2 | Failure screenshots | **Fixed.** `takeScreenShot` now uses the current thread's driver, returns `null` when no browser is open, and `TestListener.onTestFailure` catches capture errors. Files are written to `screenshots/`. | Confirm by forcing a failure |
| 3 | Retry counter | **Fixed.** `MyRetryAnalyzer` now keeps its counter per test (instance field), so each test gets its own three retries. | Confirm with a deliberately failing `loginExcelTest` |
| 4 | Log dates | **Fixed.** `log4j2.xml` now uses `yyyy` (calendar year) instead of `YYYY`. | None |
| 5 | Headless | **Fixed.** Chrome and Edge now use `--headless=new` (the old mode is no longer available in recent Chrome); Firefox uses `-headless`. | Verify with `-DisHeadless=true` |
| 5a | Browser left open | **Fixed.** `TestBase.tearDown` is `@AfterMethod(alwaysRun = true)` and `HomePage.quit()` is null-safe, so a failing `@BeforeMethod` (e.g. the login step) no longer leaves Chrome / chromedriver running and the console hanging. | If a run was killed earlier, end leftover `chrome.exe` / `chromedriver.exe` processes |
| 6 | Credentials | **Fixed.** Credentials are no longer in the code or test data. Tests read them through `com.utility.Credentials` (env var `WEBSHOP_<KEY>`, `-Dwebshop.<KEY>`, or git-ignored `config/credentials.properties`). The JSON / CSV / Excel data files contain `{{VALID_EMAIL}}` / `{{VALID_PASSWORD}}` placeholders. Typed passwords are masked in the log. | Copy `config/credentials.properties.example` to `config/credentials.properties` and fill it in |
| 7 | Environment selection | **Fixed (selection).** `HomePage` reads `-Denv=QA\|UAT\|REG` (default `REG`; an unknown value falls back to `REG` with a warning). `QA.properties` and `PropertiesUtil` are still unused by the tests. Note that the `QA` URL is a different site, and only the login and home locators support both sites. | Remove or use `QA.properties`; adapt locators before running other pages on `QA` |
| 8 | Waits | **Fixed.** `getVisibleText(By)` now waits up to 30 s for the element to be visible. The `login-email` timeouts in the old log came from the page not being ready; re-run to confirm they are gone. | `getAllVisibleText` still does not wait |
| 9 | Suite coverage | `AddNewAddressTest` is not in `testng.xml` and uses locators of another site. Groups are defined but unused. | Add to the suite when the target site supports it; use group filters |
| 10 | Repository hygiene | Generated folders (`target/`, `test-output/`, `logs/`, `report.html`) and `.DS_Store` files are present. | Add a `.gitignore` |
| 11 | Housekeeping | **Fixed.** The `pom.xml` description now names automationexercise.com and the stray `>` after `testng.xml` is removed. | None |

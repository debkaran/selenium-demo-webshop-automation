# Selenium Assignment - Demo Web Shop

Selenium WebDriver + TestNG + Maven (Java 17) test framework using the Page Object Model.

**Site under test:** https://demowebshop.tricentis.com
The suggested site `automationpractice.pl` is no longer a shop (the domain now redirects to a
domain-parking page), so this similar public demo shop is used instead. It has login, search, cart
and a full checkout.

## What is covered

| Scenario | Test class | Data file |
|---|---|---|
| 1. User login (valid + invalid) | `LoginTest` | `testdata/login.csv` |
| 2. Product search, results, select correct product | `ProductSearchTest` | `testdata/search.csv` |
| 3. Add to cart, cart updates | `AddToCartTest` | `testdata/cart.csv` |
| 4. Checkout: shipping info, payment method, confirm order | `CheckoutTest` | `testdata/checkout.csv` |

- **Data-driven:** every scenario reads its rows from a CSV file with a TestNG `@DataProvider`. Adding a
  row adds a test run - no code change.
- **Cross-browser + parallel:** `testng.xml` has three `<test>` blocks (Chrome, Firefox, Edge) with
  `parallel="tests" thread-count="3"`, so all browsers run at the same time. `DriverManager` keeps one
  WebDriver per thread in a `ThreadLocal`.
- **Custom report:** `HtmlReportListener` writes `reports/test-report.html` (summary, per-browser table,
  every result, stack traces and a screenshot for each failure). Set-up failures such as a browser that
  cannot start are shown too.
- **No `Thread.sleep`:** all waiting goes through explicit waits in `BasePage`.
- **Login account:** the demo shop has no permanent test account, so tests register a throw-away customer
  (`qa.<browser>.<number>@example.com`) through the UI. In `login.csv` the word `REGISTERED` stands for it.

## Project layout

```
pom.xml
src/test/java/com/assignment/
    config/      ConfigReader            reads config.properties (+ -D overrides)
    driver/      DriverManager           creates Chrome/Firefox/Edge, ThreadLocal per thread
    pages/       BasePage, HeaderComponent, HomePage, LoginPage, RegisterPage,
                 SearchResultsPage, ProductPage, CartPage, CheckoutPage
    tests/       BaseTest, LoginTest, ProductSearchTest, AddToCartTest, CheckoutTest
    utils/       CsvReader, TestUser
    reporting/   HtmlReportListener      custom HTML report + failure screenshots
src/test/resources/
    config.properties   testng.xml (3 browsers in parallel)   testng-chrome.xml (1 browser)
    testdata/*.csv
reports/                test-report.html + screenshots/ from the last run
```

## How to run

Requirements: JDK 17, Maven 3.8+, internet access. Chrome and Edge must be installed; Firefox is
downloaded automatically by Selenium Manager if it is missing. Drivers are downloaded automatically too.

```
cd D:\projects\SeleniumAssignment

mvn test                                  # all 3 browsers in parallel, visible windows
mvn test -Dheadless=true                  # same, without browser windows
mvn test -Dsuite=testng-chrome.xml        # Chrome only (quicker while developing)
mvn test -DbaseUrl=https://demowebshop.tricentis.com
```

Open `reports/test-report.html` afterwards. Maven's own results are in `target/surefire-reports`.
The build does not fail on test failures (`testFailureIgnore`) so the report is always produced;
check the report or the "Tests run" line.

## Eclipse

File > Import > Maven > **Existing Maven Projects** > browse to `D:\projects\SeleniumAssignment` > Finish.
Run `testng.xml` with Run As > TestNG Suite (needs the TestNG plug-in), or run `mvn test` from the terminal.

## Latest result

Full run, all three browsers in parallel: **54 tests, 0 failures** (18 per browser, ~3.3 minutes).

## Notes

- Selenium 4.43 is used on purpose: older releases (e.g. 4.25) could not download `msedgedriver`
  because Microsoft retired the host they used.
- Payment methods covered by `checkout.csv`: Cash On Delivery and Check / Money Order. The Credit Card
  method needs card-detail fields and is not automated.
- The demo shop is shared and public. Every run creates a few throw-away customers and demo orders there.
# selenium-demo-webshop-automation

# 🚀 E2E Selenium Automation Framework

Java-based end-to-end automation framework for UI and API testing. It combines Selenium, Cucumber BDD, TestNG, Maven, Rest Assured, Allure, and GitHub Actions for parallel execution and CI/CD reporting.

## 📊 Latest Reports

| Execution | Report |
|---|---|
| 🧪 Normal automation | [Open latest normal report](https://Hemanthvk18.github.io/E2EAutomation/latest/) |
| 🐳 Docker automation | [Open latest Docker report](https://Hemanthvk18.github.io/E2EAutomation/dockerLatest/) |

Reports are published to the `gh-pages` branch. GitHub Actions run summaries and generated artifacts provide links and downloadable reports for individual executions.

## ✨ Key Features

- Selenium UI automation for Chrome, Firefox, and Edge
- Cucumber BDD feature files with TestNG parallel scenario execution
- Rest Assured API testing with request builders, validators, and JSON schemas
- Combined API and UI end-to-end flows
- Three-worker Maven TestNG configuration and thread-safe user pool management
- Automatic retries and rerun workflow for failed Cucumber scenarios
- Allure reports with screenshots, logs, attachments, environment data, and history trends
- GitHub Pages publishing and downloadable GitHub Actions artifacts
- Docker and Docker Compose execution with Chrome and Allure support
- Excel and JSON test data, Log4j2 logging, WebDriverManager, network capture, and OTP utilities

## 🛠️ Technology Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| UI | Selenium WebDriver 4 |
| BDD | Cucumber 7 |
| Test execution | TestNG 7 |
| Build | Maven |
| API | Rest Assured 5 |
| Reporting | Allure 3 Maven plugin, Extent Reports |
| Data | Apache POI, JSON |
| CI/CD | GitHub Actions, GitHub Pages |
| Container | Docker, Docker Compose |

## 📋 Prerequisites

- JDK 21
- Maven 3.9 or later
- Google Chrome, Firefox, or Microsoft Edge
- Docker Desktop (for Docker execution)
- Git

## ⚙️ Configuration

Framework defaults are in `src/main/resources/config.properties`:

| Property | Default | Description |
|---|---|---|
| `env` | `dev` | Execution environment |
| `url` | Rahulshetty Academy client URL | Application under test |
| `baseUrl` | Rahulshetty Academy base URL | API base URL |
| `browser` | `chrome` | Chrome, Firefox, or Edge |
| `headless` | `true` | Run browser without a visible window |
| `execution` | `local` | Local execution mode |

These values can be overridden through Maven system properties or environment variables, for example:

```text
-Denv=staging
-Dbrowser=chrome
-Dheadless=true
```

For Docker, environment values can also be supplied with a `.env` file in the project root:

```text
TEST_ADMIN1_EMAILID=<email>
TEST_ADMIN1_PASS=<password>
TEST_ADMIN2_EMAILID=<email>
TEST_ADMIN2_PASS=<password>
TEST_ADMIN3_EMAILID=<email>
TEST_ADMIN3_PASS=<password>
```

The `.env` file is excluded by Git. Do not commit credentials or expose secret values in logs.

## 💻 Local Execution

Run the complete configured suite:

```powershell
mvn clean test
```

Run a Cucumber tag:

```powershell
mvn clean test "-Dcucumber.filter.tags=@Regression"
```

Common overrides:

```powershell
mvn clean test "-Denv=dev" "-Durl=https://rahulshettyacademy.com/client" "-Dbrowser=chrome" "-Dheadless=true"
```

Supported browsers are Chrome, Firefox, and Edge. Chrome is used by default.

## 🐳 Docker Execution

Create the `.env` file, then build the image:

```powershell
docker build -t qa-automation:phase1 .
```

Run with Docker Compose:

```powershell
docker compose up
```

Run in the background:

```powershell
docker compose up -d
docker compose logs -f
docker compose ps
```

Or use the included PowerShell helper:

```powershell
.\docker-commands.ps1 build
.\docker-commands.ps1 run
.\docker-commands.ps1 build-run
```

Docker Compose runs with 2 GB shared memory and stores Allure results, reports, and history in `docker-reports/`.

Rebuild the image after source, feature, dependency, or Dockerfile changes:

```powershell
docker build -t qa-automation:phase1 .
docker compose up
```

See [Docker-Compose-Quick-Reference.md](Docker-Compose-Quick-Reference.md) for more container commands.

## 📈 Allure Reports

Generate the Allure report after a local Maven execution:

```powershell
mvn io.qameta.allure:allure-maven:report
```

Open `target/site/allure-report/index.html`, or serve it:

```powershell
allure serve target/allure-results
```

Docker report files are written to:

- `docker-reports/allure-results/`
- `docker-reports/allure-reports/`
- `docker-reports/history/`

## 🔄 GitHub Actions

The repository includes:

| Workflow | Purpose |
|---|---|
| `Cucumber Automation` | Normal Selenium/API execution, rerun-data artifact, Allure report, and GitHub Pages deployment |
| `Docker Selenium Automation` | Docker Compose execution and Docker-specific Allure report deployment |
| `Rerun Failed Scenarios` | Reruns scenarios saved by an earlier normal automation run and updates the existing report directory |

The normal workflow supports environment, URL, browser, Cucumber tags, and report directory inputs.

Required GitHub repository secrets:

- `TEST_ADMIN1_EMAILID`
- `TEST_ADMIN1_PASS`
- `TEST_ADMIN2_EMAILID`
- `TEST_ADMIN2_PASS`
- `TEST_ADMIN3_EMAILID`
- `TEST_ADMIN3_PASS`

Configure them under **Settings → Secrets and variables → Actions**. The workflows also require repository Actions permissions for writing contents and publishing Pages.

## ♻️ Rerunning Failed Scenarios

After a normal automation run, open **Actions → Rerun Failed Scenarios** and provide:

- The original numeric GitHub Actions run ID
- The same report directory used by the original run, such as `latest`

The rerun workflow downloads the saved failed-scenario and Allure artifacts, reruns only those scenarios, and republishes the updated Allure report.

## 📁 Project Structure

```text
src/main/java/
  auth/          Authentication context and providers
  data/          Scenario data normalization
  managers/      Driver, page object, and test context managers
  pages/         Selenium page objects
  utilities/     Configuration, waits, files, Excel, network, and user pools

src/test/java/
  api/           REST clients, models, builders, validators, and schemas
  features/      Cucumber feature files
  stepdefinitions/ Cucumber step definitions and hooks
  testrunner/    Parallel and failed-scenario runners

src/main/resources/
  config.properties
  log4j2.xml

src/test/resources/
  test-data/     Excel and JSON test data
  schemas/       API JSON schemas
  images/        Image comparison assets
```

## 🧩 Troubleshooting

- **Browser not found:** Verify Chrome, Firefox, or Edge is installed and the `browser` value is valid.
- **Missing credentials:** Confirm all six repository secrets or `.env` variables are set.
- **Port or Chrome issues in Docker:** Rebuild the image and ensure Docker Desktop has enough memory and 2 GB shared memory.
- **Stale Docker image:** Run `docker build -t qa-automation:phase1 .` after code or Dockerfile changes.
- **Report not updated:** Check Allure result generation, `target/site/allure-report/index.html`, and the workflow/Pages permissions.
- **Failed rerun not starting:** Confirm the source run ID contains `automation-rerun-data` and pass the original report directory.

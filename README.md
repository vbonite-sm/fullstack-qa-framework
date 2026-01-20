# Fullstack QA Framework

A comprehensive test automation framework for Web UI, API, and Mobile testing using Java, Selenium, RestAssured, Appium, and TestNG.

## Tech Stack

- **Java 17**
- **Maven** - Build and dependency management
- **TestNG** - Test execution framework
- **Selenium WebDriver** - Web UI automation
- **RestAssured** - API testing
- **Appium** - Mobile automation (Android/iOS)
- **Allure** - Test reporting
- **AssertJ** - Fluent assertions
- **Log4j2** - Logging

## Project Structure

```
src/
├── main/java/com/qa/
│   ├── api/              # API client and models
│   ├── config/           # Configuration reader (multi-environment)
│   ├── pages/
│   │   ├── ctflearn/     # Web page objects
│   │   └── mobile/       # Mobile page objects
│   └── utils/            # Driver factories and utilities
└── test/
    ├── java/com/qa/tests/
    │   ├── api/          # API tests
    │   ├── base/         # Base test classes
    │   ├── mobile/       # Mobile tests
    │   └── web/          # Web UI tests
    └── resources/
        ├── config.properties
        ├── config-dev.properties
        ├── config-qa.properties
        ├── config-staging.properties
        ├── api-tests.xml
        ├── web-tests.xml
        ├── mobile-tests.xml
        └── regression-suite.xml
```

## Running Tests

### Web Tests
```bash
mvn clean test -DsuiteXmlFile=src/test/resources/web-tests.xml
```

### API Tests
```bash
mvn clean test -DsuiteXmlFile=src/test/resources/api-tests.xml
```

### Mobile Tests
```bash
mvn clean test -DsuiteXmlFile=src/test/resources/mobile-tests.xml
```

### Full Regression Suite
```bash
mvn clean test -DsuiteXmlFile=src/test/resources/regression-suite.xml
```

### Run with Specific Environment
```bash
mvn clean test -Denv=dev -DsuiteXmlFile=src/test/resources/api-tests.xml
mvn clean test -Denv=qa -DsuiteXmlFile=src/test/resources/api-tests.xml
mvn clean test -Denv=staging -DsuiteXmlFile=src/test/resources/api-tests.xml
```

### Generate Allure Report
```bash
mvn allure:serve
```

---

## Configuration Setup

### Step 1: Create Config File

Copy the example config and add your credentials:

```bash
cp src/test/resources/config.properties.example src/test/resources/config.properties
```

### Step 2: Update Credentials

Edit `config.properties` with your actual values:

```properties
# CTFlearn Credentials
test.user.email=your_ctflearn_username
test.user.password=your_ctflearn_password

# Reqres API Key (get from https://reqres.in)
api.key=your_api_key

# BrowserStack (get from https://app-automate.browserstack.com)
browserstack.username=your_browserstack_username
browserstack.accesskey=your_browserstack_access_key
browserstack.android.app=bs://your_uploaded_app_id
```

### Step 3: Environment-Specific Configs (Optional)

Create separate config files for each environment:

| File | Purpose |
|------|---------|
| `config.properties` | Default (staging) |
| `config-dev.properties` | Development environment |
| `config-qa.properties` | QA environment |
| `config-staging.properties` | Staging environment |

**Example `config-dev.properties`:**
```properties
environment=dev
web.base.url=https://dev.ctflearn.com
api.base.url=https://dev-api.reqres.in/api
```

### Step 4: Run Tests with Environment

```bash
# Default (staging)
mvn test -DsuiteXmlFile=src/test/resources/api-tests.xml

# Development
mvn test -Denv=dev -DsuiteXmlFile=src/test/resources/api-tests.xml

# QA
mvn test -Denv=qa -DsuiteXmlFile=src/test/resources/api-tests.xml
```

### Configuration Properties Reference

| Property | Description | Example |
|----------|-------------|---------|
| `environment` | Current environment name | `staging` |
| `web.base.url` | Web application URL | `https://ctflearn.com` |
| `api.base.url` | API base URL | `https://reqres.in/api` |
| `api.key` | API authentication key | `reqres_xxx` |
| `browser` | Browser for web tests | `chrome`, `firefox` |
| `headless` | Run browser headless | `true`, `false` |
| `implicit.wait` | Implicit wait (seconds) | `20` |
| `explicit.wait` | Explicit wait (seconds) | `30` |
| `browserstack.enabled` | Use BrowserStack for mobile | `true`, `false` |
| `browserstack.username` | BrowserStack username | `user_xxx` |
| `browserstack.accesskey` | BrowserStack access key | `xxx` |
| `browserstack.android.app` | Uploaded app URL | `bs://xxx` |

> ⚠️ **Note:** Never commit `config.properties` with real credentials. Use `config.properties.example` as a template.

---

## Multi-Environment Support

The framework supports multiple environments (dev, qa, staging). Set via `-Denv` parameter:

| Environment | Config File | Description |
|-------------|-------------|-------------|
| dev | config-dev.properties | Development environment |
| qa | config-qa.properties | QA environment |
| staging | config-staging.properties | Staging (default) |

---

## Test Cases

### Web UI Tests (CTFlearn)

| Test ID | Test Name | Description | Severity |
|---------|-----------|-------------|----------|
| TC1.01 | testValidLogin | Verify successful login with valid credentials | Critical |
| TC1.02 | testInvalidLoginWrongPassword | Verify login fails with invalid password | Critical |
| TC1.03 | testLoginWithEmptyFields | Verify validation errors for empty login form | Normal |
| - | testPasswordFieldIsMasked | Verify password field masks input characters | Normal |
| - | testLoginPageLoads | Verify login page elements display correctly | Normal |
| TC1.04 | testCreateChallengeWithValidData | Verify challenge creation with valid data | Critical |
| TC1.05 | testCreateChallengeWithMissingFields | Verify validation for missing required fields | Critical |
| TC1.06 | testViewCreatedChallenge | Verify created challenge appears in My Challenges | Critical |
| TC1.08 | testLogout | Verify logout functionality | Normal |
| TC1.10 | testXSSPreventionInChallengeFields | Verify XSS payloads are sanitized | Critical |
| - | testNavigateToChallenges | Verify navigation to Challenges page | Normal |
| - | testCreateChallengePageLoads | Verify Create Challenge page loads correctly | Normal |

### API Tests (Reqres)

#### Authentication API

| Test ID | Test Name | Description | Severity |
|---------|-----------|-------------|----------|
| TC2.01 | testLoginWithValidCredentials | Verify POST /login returns token for valid credentials | Blocker |
| TC2.02 | testLoginWithMissingPassword | Verify POST /login returns error when password is missing | Critical |
| TC2.03 | testLoginWithMissingEmail | Verify POST /login returns error when email is missing | Critical |
| TC2.04 | testLoginWithInvalidUser | Verify POST /login returns error for non-existent user | Normal |
| TC2.05 | testRegisterWithValidCredentials | Verify POST /register creates user and returns token | Critical |
| TC2.06 | testRegisterWithoutPassword | Verify POST /register returns error when password is missing | Normal |

#### User Management API

| Test ID | Test Name | Description | Severity |
|---------|-----------|-------------|----------|
| TC2.07 | testGetSingleUser | Verify GET /users/{id} returns correct user data | Critical |
| TC2.08 | testGetUserList | Verify GET /users returns paginated list | Critical |
| TC2.09 | testGetNonExistentUser | Verify GET /users/{id} returns 404 for non-existent user | Normal |
| TC2.10 | testCreateUser | Verify POST /users creates new user | Critical |
| TC2.11 | testUpdateUserWithPut | Verify PUT /users/{id} updates user data | Critical |
| TC2.12 | testUpdateUserWithPatch | Verify PATCH /users/{id} partially updates user | Normal |
| TC2.13 | testDeleteUser | Verify DELETE /users/{id} removes user | Critical |
| TC2.14 | testDelayedResponse | Verify GET /users with delay parameter works | Minor |
| TC2.15 | testGetUserListPage2 | Verify GET /users?page=2 returns second page | Normal |

#### API E2E Tests

| Test ID | Test Name | Description | Severity |
|---------|-----------|-------------|----------|
| E2E | testApiE2EFlow | Complete flow: Login → Get User → Update User | Blocker |

### Mobile Tests

| Test ID | Test Name | Description | Severity |
|---------|-----------|-------------|----------|
| TC3.01 | testLoginPageLoads | Verify mobile login page loads | Blocker |
| TC3.02 | testSuccessfulLogin | Verify login with valid credentials | Blocker |
| TC3.03 | testLoginWithInvalidCredentials | Verify login fails with invalid credentials | Critical |
| TC3.04 | testLoginWithEmptyFields | Verify login fails with empty fields | Normal |
| TC3.05 | testLogout | Verify logout functionality | Critical |
| E2E | testMobileE2EFlow | Complete flow: Login → Portfolio → Logout | Blocker |

---

## Mobile Testing Setup

### Option 1: BrowserStack (Recommended)

No local setup required! Run tests on real devices in the cloud.

1. **Get BrowserStack credentials** from [browserstack.com](https://www.browserstack.com/)

2. **Upload your app** to BrowserStack:
   ```bash
   curl -u "USERNAME:ACCESS_KEY" -X POST "https://api-cloud.browserstack.com/app-automate/upload" -F "file=@/path/to/app.apk"
   ```

3. **Update config.properties**:
   ```properties
   browserstack.enabled=true
   browserstack.username=YOUR_USERNAME
   browserstack.accesskey=YOUR_ACCESS_KEY
   browserstack.android.app=bs://YOUR_APP_ID
   ```

4. **Run tests**:
   ```bash
   mvn test -DsuiteXmlFile=src/test/resources/mobile-tests.xml
   ```

### Option 2: Local Appium

1. Install Appium: `npm install -g appium`
2. Install drivers:
   - Android: `appium driver install uiautomator2`
   - iOS: `appium driver install xcuitest`
3. Start Appium: `appium`
4. Set `browserstack.enabled=false` in config.properties

### Test App

Use the [BrowserStack Sample App](https://www.browserstack.com/app-automate/sample-apps/android) or upload your own app.

| Platform | BrowserStack Sample |
|----------|---------------------|
| Android | `bs://sample.app` (pre-uploaded) |
| iOS | `bs://sample.app` (pre-uploaded) |

**Test Credentials:**
- Username: `bob@example.com`
- Password: `10203040`

---

## Configuration

Test configuration is stored in `src/test/resources/config.properties`:

- **Web Tests**: CTFlearn credentials and URLs
- **API Tests**: Reqres API key and test data
- **Mobile Tests**: Appium server, device and app settings

---

## Jenkins CI/CD Integration

The framework includes a `Jenkinsfile` for CI/CD execution.

### Pipeline Parameters

| Parameter | Options | Description |
|-----------|---------|-------------|
| `TEST_SUITE` | all, web, api, mobile | Select which tests to run |
| `ENVIRONMENT` | staging, qa, dev | Target environment |
| `RUN_BROWSERSTACK` | true, false | Run mobile tests on BrowserStack |

### Setup in Jenkins

1. Install plugins: `Allure`, `Pipeline`, `Git`, `Maven Integration`
2. Configure tools: JDK17, Maven, Allure
3. Create Pipeline job pointing to this repository
4. Run with parameters

---

## Test Design Patterns

- **Page Object Model (POM)** - Web and Mobile UI test organization
- **API Client Pattern** - Centralized HTTP request handling
- **Configuration Reader** - Multi-environment support
- **Base Test Classes** - Common setup/teardown logic
- **Factory Pattern** - Driver initialization (Web + Mobile)

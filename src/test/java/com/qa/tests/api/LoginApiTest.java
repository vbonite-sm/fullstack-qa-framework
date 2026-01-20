package com.qa.tests.api;

import com.qa.api.models.LoginRequest;
import com.qa.api.models.LoginResponse;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Reqres API Testing")
@Feature("Authentication API")
public class LoginApiTest extends BaseApiTest {

    private static final String LOGIN_ENDPOINT = "/login";
    private static final String REGISTER_ENDPOINT = "/register";

    @Test(priority = 1, description = "TC2.01 - Verify successful login with valid credentials")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify that POST /login returns token for valid credentials")
    public void testLoginWithValidCredentials() {
        LoginRequest loginRequest = new LoginRequest(config.getApiTestEmail(), config.getApiTestPassword());

        Response response = apiClient.post(LOGIN_ENDPOINT, loginRequest);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(200);

        LoginResponse loginResponse = response.as(LoginResponse.class);
        assertThat(loginResponse.getToken())
                .as("Token should not be empty")
                .isNotEmpty();

        log.info("Login successful, token received: {}", loginResponse.getToken());
    }

    @Test(priority = 2, description = "TC2.02 - Verify login fails with missing password")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that POST /login returns error when password is missing")
    public void testLoginWithMissingPassword() {
        LoginRequest loginRequest = new LoginRequest(config.getApiTestEmail(), null);

        Response response = apiClient.post(LOGIN_ENDPOINT, loginRequest);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 400")
                .isEqualTo(400);

        LoginResponse loginResponse = response.as(LoginResponse.class);
        assertThat(loginResponse.getError())
                .as("Error message should indicate missing password")
                .isEqualTo("Missing password");
    }

    @Test(priority = 3, description = "TC2.03 - Verify login fails with missing email")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that POST /login returns error when email is missing")
    public void testLoginWithMissingEmail() {
        LoginRequest loginRequest = new LoginRequest(null, config.getApiTestPassword());

        Response response = apiClient.post(LOGIN_ENDPOINT, loginRequest);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 400")
                .isEqualTo(400);

        LoginResponse loginResponse = response.as(LoginResponse.class);
        assertThat(loginResponse.getError())
                .as("Error message should indicate missing email")
                .isEqualTo("Missing email or username");
    }

    @Test(priority = 4, description = "TC2.04 - Verify login fails with invalid user")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that POST /login returns error for non-existent user")
    public void testLoginWithInvalidUser() {
        LoginRequest loginRequest = new LoginRequest(config.getApiInvalidEmail(), config.getApiInvalidPassword());

        Response response = apiClient.post(LOGIN_ENDPOINT, loginRequest);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 400")
                .isEqualTo(400);

        LoginResponse loginResponse = response.as(LoginResponse.class);
        assertThat(loginResponse.getError())
                .as("Error message should be present")
                .isNotEmpty();
    }

    @Test(priority = 5, description = "TC2.05 - Verify successful registration")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that POST /register creates new user and returns token")
    public void testRegisterWithValidCredentials() {
        LoginRequest registerRequest = new LoginRequest(config.getApiTestEmail(), config.getApiRegisterPassword());

        Response response = apiClient.post(REGISTER_ENDPOINT, registerRequest);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(200);

        assertThat(response.jsonPath().getInt("id"))
                .as("User ID should be present")
                .isGreaterThan(0);

        assertThat(response.jsonPath().getString("token"))
                .as("Token should be present")
                .isNotEmpty();
    }

    @Test(priority = 6, description = "TC2.06 - Verify registration fails without password")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that POST /register returns error when password is missing")
    public void testRegisterWithoutPassword() {
        LoginRequest registerRequest = new LoginRequest(config.getApiIncompleteEmail(), null);

        Response response = apiClient.post(REGISTER_ENDPOINT, registerRequest);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 400")
                .isEqualTo(400);

        assertThat(response.jsonPath().getString("error"))
                .as("Error message should indicate missing password")
                .isEqualTo("Missing password");
    }
}
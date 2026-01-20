package com.qa.tests.api;

import com.qa.api.models.LoginRequest;
import com.qa.api.models.LoginResponse;
import com.qa.api.models.User;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Reqres API Testing")
@Feature("API E2E Flow")
public class ApiE2ETest extends BaseApiTest {

    private static final String LOGIN_ENDPOINT = "/login";
    private static final String USERS_ENDPOINT = "/users";

    @Test(description = "E2E - Login, Get User, Update User flow")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Complete E2E flow: Login via API → Get user details → Update user details")
    public void testApiE2EFlow() {
        // Step 1: Login via API
        loginAndGetToken();

        // Step 2: Get user details
        User user = getUserDetails();

        // Step 3: Update user details
        updateUserDetails(user);
    }

    @Step("Step 1: Login via API (POST /login)")
    private String loginAndGetToken() {
        LoginRequest loginRequest = new LoginRequest(
                config.getApiTestEmail(),
                config.getApiTestPassword());

        Response response = apiClient.post(LOGIN_ENDPOINT, loginRequest);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Login should return 200")
                .isEqualTo(200);

        LoginResponse loginResponse = response.as(LoginResponse.class);
        String token = loginResponse.getToken();

        assertThat(token)
                .as("Token should not be empty")
                .isNotEmpty();

        log.info("Login successful, token: {}", token);
        return token;
    }

    @Step("Step 2: Get user details (GET /users/{id})")
    private User getUserDetails() {
        int userId = config.getApiTestUserId();
        Response response = apiClient.get(USERS_ENDPOINT + "/" + userId);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Get user should return 200")
                .isEqualTo(200);

        User user = response.jsonPath().getObject("data", User.class);

        assertThat(user.getId())
                .as("User ID should match")
                .isEqualTo(userId);

        assertThat(user.getEmail())
                .as("Email should not be empty")
                .isNotEmpty();

        log.info("Retrieved user: {} {} ({})",
                user.getFirstName(), user.getLastName(), user.getEmail());

        return user;
    }

    @Step("Step 3: Update user details (PUT /users/{id})")
    private void updateUserDetails(User user) {
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("name", config.getApiTestUserUpdatedName());
        updateData.put("job", config.getApiTestUserUpdatedJob());

        Response response = apiClient.put(USERS_ENDPOINT + "/" + user.getId(), updateData);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Update should return 200")
                .isEqualTo(200);

        String updatedName = response.jsonPath().getString("name");
        String updatedJob = response.jsonPath().getString("job");
        String updatedAt = response.jsonPath().getString("updatedAt");

        assertThat(updatedName)
                .as("Name should be updated")
                .isEqualTo(config.getApiTestUserUpdatedName());

        assertThat(updatedJob)
                .as("Job should be updated")
                .isEqualTo(config.getApiTestUserUpdatedJob());

        assertThat(updatedAt)
                .as("UpdatedAt timestamp should be present")
                .isNotEmpty();

        log.info("User updated successfully: {} - {}", updatedName, updatedJob);
    }
}

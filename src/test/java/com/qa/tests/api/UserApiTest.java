package com.qa.tests.api;

import com.qa.api.models.User;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Reqres API Testing")
@Feature("User Management API")
public class UserApiTest extends BaseApiTest {

    private static final String USERS_ENDPOINT = "/users";

    @Test(priority = 1, description = "TC2.07 - Verify GET single user returns correct data")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that GET /users/{id} returns correct user data")
    public void testGetSingleUser() {
        int userId = config.getApiTestUserId();
        Response response = apiClient.get(USERS_ENDPOINT + "/" + userId);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(200);

        User user = response.jsonPath().getObject("data", User.class);
        assertThat(user.getId())
                .as("User ID should match requested ID")
                .isEqualTo(userId);

        assertThat(user.getEmail())
                .as("Email should not be empty")
                .isNotEmpty();

        assertThat(user.getFirstName())
                .as("First name should not be empty")
                .isNotEmpty();

        assertThat(user.getLastName())
                .as("Last name should not be empty")
                .isNotEmpty();
    }

    @Test(priority = 2, description = "TC2.08 - Verify GET user list returns paginated data")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that GET /users returns paginated list of users")
    public void testGetUserList() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);

        Response response = apiClient.get(USERS_ENDPOINT, params);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(200);

        int page = response.jsonPath().getInt("page");
        assertThat(page)
                .as("Page should be 1")
                .isEqualTo(1);

        int perPage = response.jsonPath().getInt("per_page");
        assertThat(perPage)
                .as("Per page should be greater than 0")
                .isGreaterThan(0);

        int total = response.jsonPath().getInt("total");
        assertThat(total)
                .as("Total should be greater than 0")
                .isGreaterThan(0);

        List<User> users = response.jsonPath().getList("data", User.class);
        assertThat(users)
                .as("Users list should not be empty")
                .isNotEmpty();
    }

    @Test(priority = 3, description = "TC2.09 - Verify GET non-existent user returns 404")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that GET /users/{id} returns 404 for non-existent user")
    public void testGetNonExistentUser() {
        Response response = apiClient.get(USERS_ENDPOINT + "/" + config.getApiNonExistentUserId());
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 404")
                .isEqualTo(404);
    }

    @Test(priority = 4, description = "TC2.10 - Verify POST creates new user")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that POST /users creates a new user and returns created data")
    public void testCreateUser() {
        String userName = config.getApiTestUserName();
        String userJob = config.getApiTestUserJob();
        User newUser = new User(userName, userJob);

        Response response = apiClient.post(USERS_ENDPOINT, newUser);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 201")
                .isEqualTo(201);

        String name = response.jsonPath().getString("name");
        assertThat(name)
                .as("Name should match input")
                .isEqualTo(userName);

        String job = response.jsonPath().getString("job");
        assertThat(job)
                .as("Job should match input")
                .isEqualTo(userJob);

        String id = response.jsonPath().getString("id");
        assertThat(id)
                .as("ID should be generated")
                .isNotEmpty();

        String createdAt = response.jsonPath().getString("createdAt");
        assertThat(createdAt)
                .as("CreatedAt timestamp should be present")
                .isNotEmpty();
    }

    @Test(priority = 5, description = "TC2.11 - Verify PUT updates user")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that PUT /users/{id} updates user data")
    public void testUpdateUserWithPut() {
        String updatedName = config.getApiTestUserUpdatedName();
        String updatedJob = config.getApiTestUserUpdatedJob();
        
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("name", updatedName);
        updateData.put("job", updatedJob);

        Response response = apiClient.put(USERS_ENDPOINT + "/" + config.getApiTestUserId(), updateData);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(200);

        assertThat(response.jsonPath().getString("name"))
                .as("Name should be updated")
                .isEqualTo(updatedName);

        assertThat(response.jsonPath().getString("job"))
                .as("Job should be updated")
                .isEqualTo(updatedJob);

        assertThat(response.jsonPath().getString("updatedAt"))
                .as("UpdatedAt timestamp should be present")
                .isNotEmpty();
    }

    @Test(priority = 6, description = "TC2.12 - Verify PATCH partially updates user")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that PATCH /users/{id} partially updates user data")
    public void testUpdateUserWithPatch() {
        String patchJob = config.getApiTestUserPatchJob();
        
        Map<String, Object> patchData = new HashMap<>();
        patchData.put("job", patchJob);

        Response response = apiClient.patch(USERS_ENDPOINT + "/" + config.getApiTestUserId(), patchData);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(200);

        assertThat(response.jsonPath().getString("job"))
                .as("Job should be updated")
                .isEqualTo(patchJob);

        assertThat(response.jsonPath().getString("updatedAt"))
                .as("UpdatedAt timestamp should be present")
                .isNotEmpty();
    }

    @Test(priority = 7, description = "TC2.13 - Verify DELETE removes user")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that DELETE /users/{id} removes user successfully")
    public void testDeleteUser() {
        Response response = apiClient.delete(USERS_ENDPOINT + "/" + config.getApiTestUserId());
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 204 (No Content)")
                .isEqualTo(204);
    }

    @Test(priority = 8, description = "TC2.14 - Verify delayed response")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify that GET /users with delay parameter works correctly")
    public void testDelayedResponse() {
        Map<String, Object> params = new HashMap<>();
        params.put("delay", 1);

        long startTime = System.currentTimeMillis();
        Response response = apiClient.get(USERS_ENDPOINT, params);
        long duration = System.currentTimeMillis() - startTime;

        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(200);

        assertThat(duration)
                .as("Response should be delayed by approximately 1 second")
                .isGreaterThanOrEqualTo(1000);
    }

    @Test(priority = 9, description = "TC2.15 - Verify pagination on page 2")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that GET /users?page=2 returns second page of users")
    public void testGetUserListPage2() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 2);

        Response response = apiClient.get(USERS_ENDPOINT, params);
        logResponse(response);

        assertThat(response.getStatusCode())
                .as("Status code should be 200")
                .isEqualTo(200);

        assertThat(response.jsonPath().getInt("page"))
                .as("Page should be 2")
                .isEqualTo(2);

        List<User> users = response.jsonPath().getList("data", User.class);
        assertThat(users)
                .as("Users list should not be empty")
                .isNotEmpty();
    }
}
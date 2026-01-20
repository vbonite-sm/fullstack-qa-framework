package com.qa.api;

import com.qa.config.ConfigReader;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

public class ApiClient {

    private static final Logger log = LogManager.getLogger(ApiClient.class);
    private final String baseUrl;
    private final String apiKey;
    private String authToken;

    public ApiClient() {
        ConfigReader config = ConfigReader.getInstance();
        this.baseUrl = config.getApiBaseUrl();
        this.apiKey = config.getApiKey();
        RestAssured.baseURI = baseUrl;
        RestAssured.filters(new AllureRestAssured());
    }

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.apiKey = ConfigReader.getInstance().getApiKey();
        RestAssured.baseURI = baseUrl;
        RestAssured.filters(new AllureRestAssured());
    }

    private RequestSpecification getRequestSpec() {
        RequestSpecification spec = RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");

        if (apiKey != null && !apiKey.isEmpty()) {
            spec.header("x-api-key", apiKey);
        }

        if (authToken != null && !authToken.isEmpty()) {
            spec.header("Authorization", "Bearer " + authToken);
        }

        return spec;
    }

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public void clearAuthToken() {
        this.authToken = null;
    }

    // GET Requests

    @Step("GET request to: {endpoint}")
    public Response get(String endpoint) {
        log.info("GET request to: {}", endpoint);
        return getRequestSpec()
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    @Step("GET request to: {endpoint} with query params")
    public Response get(String endpoint, Map<String, Object> queryParams) {
        log.info("GET request to: {} with params: {}", endpoint, queryParams);
        return getRequestSpec()
                .queryParams(queryParams)
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    // POST Requests

    @Step("POST request to: {endpoint}")
    public Response post(String endpoint, Object body) {
        log.info("POST request to: {} with body: {}", endpoint, body);
        return getRequestSpec()
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    @Step("POST request to: {endpoint} with Map body")
    public Response post(String endpoint, Map<String, Object> body) {
        log.info("POST request to: {} with body: {}", endpoint, body);
        return getRequestSpec()
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    private boolean isAuthEndpoint(String endpoint) {
        return endpoint.contains("/login") || endpoint.contains("/register");
    }

    // PUT Requests

    @Step("PUT request to: {endpoint}")
    public Response put(String endpoint, Object body) {
        log.info("PUT request to: {} with body: {}", endpoint, body);
        return getRequestSpec()
                .body(body)
                .when()
                .put(endpoint)
                .then()
                .extract()
                .response();
    }

    @Step("PUT request to: {endpoint} with Map body")
    public Response put(String endpoint, Map<String, Object> body) {
        log.info("PUT request to: {} with body: {}", endpoint, body);
        return getRequestSpec()
                .body(body)
                .when()
                .put(endpoint)
                .then()
                .extract()
                .response();
    }

    // PATCH Requests

    @Step("PATCH request to: {endpoint}")
    public Response patch(String endpoint, Object body) {
        log.info("PATCH request to: {} with body: {}", endpoint, body);
        return getRequestSpec()
                .body(body)
                .when()
                .patch(endpoint)
                .then()
                .extract()
                .response();
    }

    // DELETE Requests

    @Step("DELETE request to: {endpoint}")
    public Response delete(String endpoint) {
        log.info("DELETE request to: {}", endpoint);
        return getRequestSpec()
                .when()
                .delete(endpoint)
                .then()
                .extract()
                .response();
    }

    // Utility Methods

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getAuthToken() {
        return authToken;
    }
}
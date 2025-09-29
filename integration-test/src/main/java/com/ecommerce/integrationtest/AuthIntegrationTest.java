package com.ecommerce.integrationtests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.notNullValue;

public class AuthIntegrationTest {

	@BeforeAll
	static void setUp() {
		RestAssured.baseURI = "http://localhost:8084";
	}

	@Test
	public void shouldReturnOKWithValidToken() {
		String loginRequest = """
				  {
				    "email": "email@test.com",
				    "password": "PASSword"
				  }
				""";

		Response response = RestAssured.given().contentType("application/json").body(loginRequest).when()
				.post("/auth/login").then().statusCode(HttpStatus.SC_OK).body("token", notNullValue()).extract().response();

		System.out.println("Generated Token: " + response.asPrettyString());
	}

	@Test
	public void shouldReturnUnauthorizedOnInvalidLogin() {
		String loginRequest = """
				  {
				    "email": "invalid@test.com",
				    "password": "invalidpassword"
				  }
				""";
		RestAssured.given().contentType("application/json").body((loginRequest)).when().post("/auth/login").then()
				.statusCode(HttpStatus.SC_UNAUTHORIZED);
	}
}

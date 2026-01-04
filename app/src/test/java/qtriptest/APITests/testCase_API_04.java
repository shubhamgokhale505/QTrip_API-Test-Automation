package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.UUID;

public class testCase_API_04 {

    private static final String BASE_URL = "https://qtrip-backend.labs.crio.do/api/v1";

    @Test(groups = {"API Tests"})
    public void testCase_API_04() {
        System.out.println("========================================");
        System.out.println("TEST CASE 4: Duplicate User Registration");
        System.out.println("========================================\n");

        // Generate unique email for this test
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        String testEmail = "testuser_" + uniqueId + "@gmail.com";
        String testPassword = "Test@123456"; // Valid password (6+ characters)

        System.out.println("Test Email: " + testEmail);
        System.out.println("Password: " + testPassword);
        System.out.println();

        // STEP 1: Register a new user (First time - should succeed)
        System.out.println("--- STEP 1: Register New User (First Time) ---");

        JSONObject registerRequest1 = new JSONObject();
        registerRequest1.put("email", testEmail);
        registerRequest1.put("password", testPassword);
        registerRequest1.put("confirmpassword", testPassword);

        System.out.println("Request Body:");
        System.out.println(registerRequest1.toString(2));
        System.out.println();

        Response firstResponse =
                RestAssured.given().baseUri(BASE_URL).header("Content-Type", "application/json")
                        .body(registerRequest1.toString()).log().all() // Log request details
                        .post("/register").then().log().all() // Log response details
                        .extract().response();

        System.out.println("\nFirst Registration Response:");
        System.out.println("Status Code: " + firstResponse.getStatusCode());
        System.out.println("Response Body: " + firstResponse.getBody().asString());

        // Validate first registration succeeded
        Assert.assertEquals(firstResponse.getStatusCode(), 201,
                "First registration should succeed with status 201");

        JSONObject firstResponseJson = new JSONObject(firstResponse.getBody().asString());
        Assert.assertTrue(firstResponseJson.getBoolean("success"),
                "First registration should have success=true");

        System.out.println("✅ PASS: First registration successful");
        System.out.println("----------------------------------------\n");

        // STEP 2: Try to register again with the SAME email (should fail)
        System.out.println("--- STEP 2: Try to Register Again with Same Email ---");

        JSONObject registerRequest2 = new JSONObject();
        registerRequest2.put("email", testEmail); // SAME EMAIL
        registerRequest2.put("password", testPassword);
        registerRequest2.put("confirmpassword", testPassword);

        System.out.println("Request Body (Same Email):");
        System.out.println(registerRequest2.toString(2));
        System.out.println();

        Response secondResponse =
                RestAssured.given().baseUri(BASE_URL).header("Content-Type", "application/json")
                        .body(registerRequest2.toString()).log().all() // Log request details
                        .post("/register").then().log().all() // Log response details
                        .extract().response();

        System.out.println("\nSecond Registration Response:");
        System.out.println("Status Code: " + secondResponse.getStatusCode());
        System.out.println("Response Body: " + secondResponse.getBody().asString());

        // VALIDATION: Second registration should FAIL

        // Validation 1: Status code should be 400 (Bad Request)
        Assert.assertEquals(secondResponse.getStatusCode(), 400,
                "Duplicate registration should return status 400");
        System.out.println("✅ PASS: Status code is 400 (duplicate rejected)");

        // Validation 2: Parse response and check for error
        JSONObject secondResponseJson = new JSONObject(secondResponse.getBody().asString());

        // Check if success is false
        if (secondResponseJson.has("success")) {
            Assert.assertFalse(secondResponseJson.getBoolean("success"),
                    "Success should be false for duplicate registration");
            System.out.println("✅ PASS: Response has success=false");
        }

        // Validation 3: Check for appropriate error message
        if (secondResponseJson.has("message")) {
            String errorMessage = secondResponseJson.getString("message");
            System.out.println("Error Message: " + errorMessage);

            // Message should indicate email already exists
            Assert.assertTrue(
                    errorMessage.toLowerCase().contains("email")
                            || errorMessage.toLowerCase().contains("already")
                            || errorMessage.toLowerCase().contains("exists")
                            || errorMessage.toLowerCase().contains("duplicate"),
                    "Error message should indicate email already exists");
            System.out.println("✅ PASS: Appropriate error message received");
        }

        System.out.println("\n========================================");
        System.out.println("TEST CASE 4: COMPLETED SUCCESSFULLY ✅");
        System.out.println("========================================");
        System.out.println("Result: Duplicate user registration was properly rejected");
        System.out.println("========================================\n");
    }
}

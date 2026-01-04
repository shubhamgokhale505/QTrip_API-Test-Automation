package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.UUID;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class testCase_API_01 {
    
    // Base URL for all API requests
    private static final String BASE_URL = "https://qtrip-backend.labs.crio.do/api/v1";
    
    // Test data variables
    private String uniqueEmail;
    private String password;
    private String token;
    private String userId;
    
    @BeforeClass
    public void setup() {
        // Set base URI for Rest Assured
        RestAssured.baseURI = BASE_URL;
        
        // Generate unique email using UUID to avoid conflicts
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        uniqueEmail = "testuser_" + uniqueId + "@gmail.com";
        password = "Test@123";
        
        System.out.println("========================================");
        System.out.println("TEST CASE 1: User Registration & Login");
        System.out.println("========================================");
        System.out.println("Generated Email: " + uniqueEmail);
        System.out.println("Password: " + password);
        System.out.println("========================================\n");
    }
    
    /**
     * Test 1.1: Register a new user
     * Expected: Status Code 201
     */
    @Test(priority = 1, groups = {"API Tests"}, 
          description = "Register a new user")
    public void testRegisterUser() {
        System.out.println("\n--- STEP 1: Register New User ---");
        
        // Method 1: Using JSONObject (Recommended)
        JSONObject requestBody = new JSONObject();
        requestBody.put("email", uniqueEmail);
        requestBody.put("password", password);
        requestBody.put("confirmpassword", password);
        
        // Send POST request to register endpoint
        Response response = given()
                .contentType(ContentType.JSON)  
                .body(requestBody.toString())   
            .when()
                .post("/register")              
            .then()
                .extract()
                .response();                    
        
        // Log response details
        System.out.println("Request URL: " + BASE_URL + "/register");
        System.out.println("Request Body: " + requestBody.toString());
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Time: " + response.getTime() + " ms");
        System.out.println("Response Body: " + response.asString());
        
        // VALIDATION 1: Status code should be 201
        Assert.assertEquals(response.getStatusCode(), 201, 
            "Register API should return status code 201 for successful registration");
        
        System.out.println("✅ PASS: User registered successfully with status 201");
        System.out.println("----------------------------------------\n");
    }
    
    
    @Test(priority = 2, groups = {"API Tests"}, 
          description = "Login with registered user",
          dependsOnMethods = {"testRegisterUser"})
    public void testLoginUser() {
        System.out.println("\n--- STEP 2: Login with Registered User ---");
        
        // Create login request body
        JSONObject requestBody = new JSONObject();
        requestBody.put("email", uniqueEmail);
        requestBody.put("password", password);
        
        // Send POST request to login endpoint
        Response response = given()
                .contentType(ContentType.JSON)
                .body(requestBody.toString())
            .when()
                .post("/login")
            .then()
                .extract()
                .response();
        
        // Log response details
        System.out.println("Request URL: " + BASE_URL + "/login");
        System.out.println("Request Body: " + requestBody.toString());
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Time: " + response.getTime() + " ms");
        System.out.println("Response Body: " + response.asString());
        
        // VALIDATION 2: Status code should be 201
        Assert.assertEquals(response.getStatusCode(), 201, 
            "Login API should return status code 201 for successful login");
        System.out.println("✅ PASS: Status code is 201");
        
        // VALIDATION 3: Response should contain success = true
        boolean success = response.jsonPath().getBoolean("success");
        Assert.assertTrue(success, 
            "Response should contain 'success' field with value true");
        System.out.println("✅ PASS: Response contains success = " + success);
        
        // VALIDATION 4: Extract and verify token
        token = response.jsonPath().getString("data.token");
        Assert.assertNotNull(token, "Token should not be null");
        Assert.assertFalse(token.isEmpty(), "Token should not be empty");
        System.out.println("✅ PASS: Token extracted successfully");
        System.out.println("Token (first 20 chars): " + token.substring(0, Math.min(20, token.length())) + "...");
        
        // VALIDATION 5: Extract and verify userId
        userId = response.jsonPath().getString("data.id");
        Assert.assertNotNull(userId, "User ID should not be null");
        Assert.assertFalse(userId.isEmpty(), "User ID should not be empty");
        System.out.println("✅ PASS: User ID extracted successfully");
        System.out.println("User ID: " + userId);
        
        System.out.println("----------------------------------------\n");
    }
    
    /**
     * Test 1.3: Validate login response structure using Rest Assured matchers
     */
    @Test(priority = 3, groups = {"API Tests"}, 
          description = "Validate login response structure",
          dependsOnMethods = {"testLoginUser"})
    public void testLoginResponseValidation() {
        System.out.println("\n--- STEP 3: Validate Response Structure ---");
        
        // Create login request body
        JSONObject requestBody = new JSONObject();
        requestBody.put("email", uniqueEmail);
        requestBody.put("password", password);
        
        // Send request and validate using Rest Assured built-in matchers
        given()
                .contentType(ContentType.JSON)
                .body(requestBody.toString())
            .when()
                .post("/login")
            .then()
                .statusCode(201)                        // Validate status code
                .body("success", equalTo(true))         // Validate success field
                .body("data", notNullValue())           // Validate data object exists
                .body("data.token", notNullValue())     // Validate token exists
                .body("data.token", not(emptyString())) // Validate token is not empty
                .body("data.id", notNullValue())        // Validate user id exists
                .body("data.id", not(emptyString()));   // Validate user id is not empty
        
        System.out.println("PASS: All response structure validations passed");
        System.out.println("========================================");
        System.out.println("TEST CASE 1: COMPLETED SUCCESSFULLY");
        System.out.println("========================================\n");
    }
}
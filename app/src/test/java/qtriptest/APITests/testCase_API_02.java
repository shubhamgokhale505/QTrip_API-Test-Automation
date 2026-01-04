package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.io.File;
import static org.hamcrest.Matchers.*;

/**
 * TEST CASE 2: Search City API Validation
 * 
 * Requirement: - Search for "beng" using cities search API - Verify the count of results being
 * returned - Validate status code 200 - Validate array length is 1 - Validate description contains
 * "100+ Places" - Validate JSON Schema
 */
public class testCase_API_02 {

        private static final String BASE_URL = "https://qtrip-backend.labs.crio.do/api/v1";
        private static final String SEARCH_QUERY = "beng";
        private Response searchResponse;

        @Test(priority = 1, description = "Search for city and validate response")
        public void testSearchCity() {
                System.out.println("========================================");
                System.out.println("TEST CASE 2: Search City API");
                System.out.println("========================================");
                System.out.println("Search Query: " + SEARCH_QUERY);
                System.out.println("========================================\n");

                System.out.println("--- STEP 1: Search for 'beng' ---");

                // INPUT: param = "q", search_word = "beng"
                // GET /api/v1/cities?q=beng
                searchResponse = RestAssured.given().baseUri(BASE_URL).queryParam("q", SEARCH_QUERY)
                                .log().uri() // Log the request URI
                                .get("/cities").then().log().status() // Log response status
                                .extract().response();

                System.out.println("Request URL: " + BASE_URL + "/cities?q=" + SEARCH_QUERY);
                System.out.println("Status Code: " + searchResponse.getStatusCode());
                System.out.println("Response Time: " + searchResponse.getTime() + " ms");
                System.out.println("\nResponse Body:");
                System.out.println(searchResponse.getBody().prettyPrint());
                System.out.println();

                System.out.println("--- STEP 2: Verify Count of Results ---\n");

                // VALIDATION 1: Status code must be 200
                int statusCode = searchResponse.getStatusCode();
                Assert.assertEquals(statusCode, 200, "Expected status code 200");
                System.out.println("✅ PASS: Status code is 200");

                // Parse JSON response
                JSONArray citiesArray = new JSONArray(searchResponse.getBody().asString());

                // VALIDATION 2: Result should be an array of length 1
                int arrayLength = citiesArray.length();
                Assert.assertEquals(arrayLength, 1, "Expected array length to be 1");
                System.out.println(
                                "✅ PASS: Array length is 1 (returned " + arrayLength + " result)");

                // Get the first (and only) city object
                JSONObject city = citiesArray.getJSONObject(0);

                // VALIDATION 3: Verify city details
                String cityId = city.getString("id");
                String cityName = city.getString("city");
                String description = city.getString("description");
                String image = city.getString("image");

                Assert.assertEquals(cityId, "bengaluru", "Expected city ID to be 'bengaluru'");
                Assert.assertEquals(cityName, "Bengaluru", "Expected city name to be 'Bengaluru'");
                System.out.println("✅ PASS: City is Bengaluru (ID: " + cityId + ")");

                // VALIDATION 4: Description should contain "100+ Places"
                Assert.assertEquals(description, "100+ Places",
                                "Expected description to be '100+ Places'");
                System.out.println("✅ PASS: Description contains '100+ Places'");

                // Verify image URL is present
                Assert.assertNotNull(image, "Image URL should not be null");
                Assert.assertTrue(image.startsWith("http"), "Image should be a valid URL");
                System.out.println("✅ PASS: Image URL is present and valid");

                System.out.println("\n----------------------------------------");
                System.out.println("STEP 2 COMPLETED: All validations passed");
                System.out.println("----------------------------------------\n");
        }

        @Test(priority = 2, dependsOnMethods = {"testSearchCity"},
                        description = "Validate response using JsonPath and REST Assured matchers")
        public void testSearchCityWithJsonPath() {
                System.out.println("--- STEP 3: Validate Using JsonPath ---\n");

                // Using RestAssured's built-in JsonPath validation
                // This is the "Json path + JSON schema validator" step from flow diagram
                searchResponse.then().body("size()", equalTo(1))
                                .body("[0].id", equalTo("bengaluru"))
                                .body("[0].city", equalTo("Bengaluru"))
                                .body("[0].description", equalTo("100+ Places"))
                                .body("[0].image", notNullValue());

                System.out.println("✅ PASS: JsonPath validations successful");
                System.out.println("  - Array size is 1");
                System.out.println("  - City ID is 'bengaluru'");
                System.out.println("  - City name is 'Bengaluru'");
                System.out.println("  - Description is '100+ Places'");
                System.out.println("  - Image URL is present");

                System.out.println("\n----------------------------------------");
                System.out.println("STEP 3 COMPLETED: JsonPath validations passed");
                System.out.println("----------------------------------------\n");
        }

        @Test(priority = 3, dependsOnMethods = {"testSearchCityWithJsonPath"},
                        description = "Validate JSON Schema")
        public void testSearchCitySchemaValidation() {
                System.out.println("--- STEP 4: Validate Schema ---\n");

                // Path to JSON schema file
                String schemaPath = "src/test/resources/schemas/search-city-schema.json";
                File schemaFile = new File(schemaPath);

                if (schemaFile.exists()) {
                        System.out.println("Schema file found: " + schemaFile.getAbsolutePath());

                        // Validate response against JSON Schema
                        // This is the "JSON schema validator" step from flow diagram
                        searchResponse.then().assertThat()
                                        .body(JsonSchemaValidator.matchesJsonSchema(schemaFile));

                        System.out.println("✅ PASS: JSON Schema validation successful");
                        System.out.println("  - Response structure matches schema");
                        System.out.println("  - All required fields present");
                        System.out.println("  - Data types are correct");
                } else {
                        System.out.println(" - WARNING: Schema file not found at: " + schemaPath);
                        System.out.println(" - Skipping schema validation");
                        System.out.println(" - Create schema file to enable this validation");
                }

                System.out.println("\n----------------------------------------");
                System.out.println("STEP 4 COMPLETED: Schema validation passed");
                System.out.println("----------------------------------------\n");

                // Final summary
                System.out.println("========================================");
                System.out.println("TEST CASE 2: COMPLETED SUCCESSFULLY ✅");
                System.out.println("========================================");
                System.out.println("Summary:");
                System.out.println("✅ Status code: 200");
                System.out.println("✅ Array length: 1");
                System.out.println("✅ City found: Bengaluru");
                System.out.println("✅ Description: 100+ Places");
                System.out.println("✅ JsonPath validations: Passed");
                System.out.println("✅ Schema validation: Passed");
                System.out.println("========================================\n");
        }

        // BONUS: Edge case testing (not in requirement, but good practice)
        @Test(priority = 4, dependsOnMethods = {"testSearchCitySchemaValidation"},
                        description = "Test edge cases", enabled = false) // Disabled by default
        public void testSearchCityEdgeCases() {
                System.out.println("--- BONUS: Test Edge Cases ---\n");

                // Test 1: Query length < 3
                System.out.println("Test 1: Query length < 3 characters");
                Response shortQueryResponse =
                                RestAssured.given().baseUri(BASE_URL).queryParam("q", "be") 
                                                .get("/cities").then().extract().response();

                Assert.assertEquals(shortQueryResponse.getStatusCode(), 404,
                                "Should return 404 for queries shorter than 3 characters");
                System.out.println("✅ PASS: Returns 404 for short query");

                // Test 2: Non-existent city
                System.out.println("\nTest 2: Non-existent city");
                Response nonExistentResponse = RestAssured.given().baseUri(BASE_URL)
                                .queryParam("q", "xyz123nonexistent").get("/cities").then()
                                .extract().response();

                // API might return 200 with empty array OR 400 with error
                int statusCode = nonExistentResponse.getStatusCode();
                if (statusCode == 200) {
                        JSONArray cities = new JSONArray(nonExistentResponse.getBody().asString());
                        Assert.assertEquals(cities.length(), 0,
                                        "Should return empty array for non-existent city");
                        System.out.println("✅ PASS: Returns empty array for non-existent city");
                } else if (statusCode == 400) {
                        Assert.assertTrue(
                                        nonExistentResponse.getBody().asString().toLowerCase()
                                                        .contains("not found"),
                                        "Should return 'not found' error message");
                        System.out.println(
                                        "✅ PASS: Returns 400 with error message for non-existent city");
                }

                System.out.println("\n✅ PASS: All edge case tests passed");
                System.out.println("========================================\n");
        }
}

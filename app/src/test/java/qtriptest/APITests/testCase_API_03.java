package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.util.UUID;

public class testCase_API_03 {

        private static final String BASE_URL = "https://qtrip-backend.labs.crio.do/api/v1";
        private String testEmail;
        private String testPassword;
        private String authToken;
        private String userId;
        private String bookingId;
        private String bookingDate;
        private String adventureId;

        @BeforeClass
        public void setUp() {
                // Generate unique email for this test
                String uniqueId = UUID.randomUUID().toString().substring(0, 8);
                testEmail = "booking_" + uniqueId + "@gmail.com";
                testPassword = "Test@123";
                bookingDate = "2026-01-11"; // Future date
                adventureId = "2447910730"; // Niaboytown adventure

                System.out.println("========================================");
                System.out.println("TEST CASE 3: Booking Flow");
                System.out.println("========================================");
                System.out.println("Test Email: " + testEmail);
                System.out.println("Booking Date: " + bookingDate);
                System.out.println("Adventure ID: " + adventureId);
                System.out.println("========================================\n");
        }

        @Test(priority = 1)
        public void testRegisterUser() {
                System.out.println("--- STEP 1: Register User ---");

                JSONObject registerRequest = new JSONObject();
                registerRequest.put("email", testEmail);
                registerRequest.put("password", testPassword);
                registerRequest.put("confirmpassword", testPassword);

                Response response = RestAssured.given().baseUri(BASE_URL)
                                .header("Content-Type", "application/json")
                                .body(registerRequest.toString()).post("/register").then().extract()
                                .response();

                System.out.println("Status Code: " + response.getStatusCode());
                System.out.println("Response: " + response.getBody().asString());

                Assert.assertEquals(response.getStatusCode(), 201,
                                "Expected status code 201 for registration");
                System.out.println("✅ PASS: User registered successfully");
                System.out.println("----------------------------------------\n");
        }

        @Test(dependsOnMethods = {"testRegisterUser"}, priority = 2)
        public void testLoginUser() {
                System.out.println("--- STEP 2: Login User ---");

                JSONObject loginRequest = new JSONObject();
                loginRequest.put("email", testEmail);
                loginRequest.put("password", testPassword);

                Response response = RestAssured.given().baseUri(BASE_URL)
                                .header("Content-Type", "application/json")
                                .body(loginRequest.toString()).post("/login").then().extract()
                                .response();

                System.out.println("Status Code: " + response.getStatusCode());
                System.out.println("Response: " + response.getBody().asString());

                Assert.assertEquals(response.getStatusCode(), 201,
                                "Expected status code 201 for login");

                // Extract token and user ID
                JSONObject responseJson = new JSONObject(response.getBody().asString());
                authToken = responseJson.getJSONObject("data").getString("token");
                userId = responseJson.getJSONObject("data").getString("id");

                Assert.assertNotNull(authToken, "Auth token should not be null");
                Assert.assertNotNull(userId, "User ID should not be null");

                System.out.println("✅ PASS: Login successful");
                System.out.println("Token: " + authToken.substring(0, 20) + "...");
                System.out.println("User ID: " + userId);
                System.out.println("----------------------------------------\n");
        }

        @Test(dependsOnMethods = {"testLoginUser"}, priority = 3)
        public void testCreateBooking() {
                System.out.println("--- STEP 3: Create Booking ---");

                // Prepare booking request
                JSONObject bookingRequest = new JSONObject();
                bookingRequest.put("userId", userId);
                bookingRequest.put("name", "Test User");
                bookingRequest.put("date", bookingDate);
                bookingRequest.put("person", "2");
                bookingRequest.put("adventure", adventureId);

                System.out.println("Booking Request:");
                System.out.println(bookingRequest.toString(2));
                System.out.println();

                // Make booking request
                Response bookingResponse = RestAssured.given().baseUri(BASE_URL)
                                .header("Authorization", "Bearer " + authToken)
                                .header("Content-Type", "application/json")
                                .body(bookingRequest.toString()).post("/reservations/new").then()
                                .extract().response();

                System.out.println("Status Code: " + bookingResponse.getStatusCode());
                System.out.println("Response:");
                System.out.println(bookingResponse.getBody().prettyPrint());

                // Validate status code
                Assert.assertEquals(bookingResponse.getStatusCode(), 200,
                                "Expected status code 200 for booking");
                System.out.println("✅ PASS: Status code is 200");

                // Parse response - UPDATED LOGIC to handle {"success": true} response
                try {
                        String responseBody = bookingResponse.getBody().asString();
                        JSONObject responseJson = new JSONObject(responseBody);

                        // Check if response has the booking ID directly
                        if (responseJson.has("id")) {
                                bookingId = responseJson.getString("id");
                                System.out.println("✅ Booking ID found in response: " + bookingId);
                        }
                        // Or if it's nested in a data object
                        else if (responseJson.has("data")
                                        && responseJson.getJSONObject("data").has("id")) {
                                bookingId = responseJson.getJSONObject("data").getString("id");
                                System.out.println("✅ Booking ID found in data: " + bookingId);
                        }
                        // If we only get success, we need to fetch reservations to get the booking
                        else if (responseJson.has("success")
                                        && responseJson.getBoolean("success")) {
                                System.out.println(
                                                "⚠️  Response doesn't contain booking ID directly");
                                System.out.println(
                                                "📋 Retrieving booking ID from reservations list...");

                                // Wait a moment for booking to be saved
                                Thread.sleep(1000);

                                // Get all reservations and find the most recent one
                                Response reservationsResponse = RestAssured.given()
                                                .baseUri(BASE_URL)
                                                .header("Authorization", "Bearer " + authToken)
                                                .queryParam("id", userId).get("/reservations")
                                                .then().extract().response();

                                if (reservationsResponse.getStatusCode() == 200) {
                                        JSONArray reservations = new JSONArray(
                                                        reservationsResponse.getBody().asString());

                                        if (reservations.length() > 0) {
                                                // Find the booking that matches our details
                                                for (int i = reservations.length()
                                                                - 1; i >= 0; i--) {
                                                        JSONObject booking = reservations
                                                                        .getJSONObject(i);

                                                        if (booking.getString("adventure")
                                                                        .equals(adventureId)
                                                                        && booking.getString("date")
                                                                                        .equals(bookingDate)
                                                                        && !booking.getBoolean(
                                                                                        "isCancelled")) {

                                                                bookingId = booking.getString("id");
                                                                System.out.println(
                                                                                "✅ Found matching booking ID: "
                                                                                                + bookingId);
                                                                break;
                                                        }
                                                }
                                        }
                                }
                        }

                        Assert.assertNotNull(bookingId, "Booking ID should not be null");
                        System.out.println("✅ PASS: Booking created successfully");
                        System.out.println("Booking ID: " + bookingId);

                } catch (Exception e) {
                        System.err.println("❌ Error processing booking: " + e.getMessage());
                        e.printStackTrace();
                        Assert.fail("Failed to create or retrieve booking ID: " + e.getMessage());
                }

                System.out.println("----------------------------------------\n");
        }

        @Test(dependsOnMethods = {"testCreateBooking"}, priority = 4)
        public void testVerifyBookingInReservations() {
                System.out.println("--- STEP 4: Verify Booking in Reservations ---");

                // Get all reservations
                Response response = RestAssured.given().baseUri(BASE_URL)
                                .header("Authorization", "Bearer " + authToken)
                                .queryParam("id", userId).get("/reservations").then().extract()
                                .response();

                System.out.println("Status Code: " + response.getStatusCode());

                // Validate status code
                Assert.assertEquals(response.getStatusCode(), 200, "Expected status code 200");
                System.out.println("✅ PASS: Status code is 200");

                // Parse response
                JSONArray reservations = new JSONArray(response.getBody().asString());
                System.out.println("Total reservations: " + reservations.length());

                // Validate at least one reservation exists
                Assert.assertTrue(reservations.length() > 0,
                                "User should have at least one reservation");
                System.out.println("✅ PASS: User has " + reservations.length() + " reservation(s)");

                // Find our booking
                boolean bookingFound = false;
                JSONObject ourBooking = null;

                for (int i = 0; i < reservations.length(); i++) {
                        JSONObject reservation = reservations.getJSONObject(i);
                        if (reservation.getString("id").equals(bookingId)) {
                                bookingFound = true;
                                ourBooking = reservation;
                                break;
                        }
                }

                Assert.assertTrue(bookingFound,
                                "Booking ID " + bookingId + " should be in reservations list");
                System.out.println("✅ PASS: Booking found in reservations list");

                // Verify booking details
                Assert.assertFalse(ourBooking.getBoolean("isCancelled"),
                                "Booking should not be cancelled");
                System.out.println("✅ PASS: Booking is active (not cancelled)");

                Assert.assertEquals(ourBooking.getString("adventure"), adventureId,
                                "Adventure ID should match");
                System.out.println("✅ PASS: Correct adventure booked");

                System.out.println("\nBooking Details:");
                System.out.println("  ID: " + ourBooking.getString("id"));
                System.out.println("  Adventure: " + ourBooking.getString("adventureName"));
                System.out.println("  Date: " + ourBooking.getString("date"));
                System.out.println("  Person: " + ourBooking.getString("person"));
                System.out.println("  Price: " + ourBooking.getInt("price"));

                System.out.println("\n========================================");
                System.out.println("TEST CASE 3: COMPLETED SUCCESSFULLY ✅");
                System.out.println("========================================\n");
        }
}
